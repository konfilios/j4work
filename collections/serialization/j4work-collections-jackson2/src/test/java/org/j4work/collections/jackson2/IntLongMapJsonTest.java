package org.j4work.collections.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.List;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.function.IntLongConsumer;
import org.j4work.collections.primitive.map.ConcurrentIntLongMap;
import org.j4work.collections.primitive.map.IntLongMap;
import org.junit.jupiter.api.Test;

class IntLongMapJsonTest {

    private static final List<Class<? extends IntLongMap>> NAMED_TYPES =
            List.of(IntLongMap.class, ConcurrentIntLongMap.class, IntLongConcurrentHashMap.class);

    private final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();

    record Holder(@JsonInclude(JsonInclude.Include.NON_EMPTY) IntLongMap map) {
    }

    record Tagged(
            @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "@type")
            @JsonSubTypes(@JsonSubTypes.Type(value = IntLongConcurrentHashMap.class, name = "chm"))
            IntLongMap map) {
    }

    @Test
    void everyNamedTypeIsReadIntoTheConcurrentHashClass() throws IOException {
        for (final Class<? extends IntLongMap> type : NAMED_TYPES) {
            final IntLongMap map = mapper.readValue("{\"1\":10,\"2\":20}", type);
            assertInstanceOf(IntLongConcurrentHashMap.class, map, type.getName());
            assertEquals(2, map.size());
            assertEquals(10L, map.getOrDefault(1, -1L));
            assertEquals(20L, map.getOrDefault(2, -1L));
        }
    }

    @Test
    void everyNamedTypeRoundTrips() throws IOException {
        for (final Class<? extends IntLongMap> type : NAMED_TYPES) {
            final IntLongMap original = new IntLongConcurrentHashMap();
            original.put(-5, Long.MIN_VALUE);
            original.put(0, 0L);
            original.put(Integer.MAX_VALUE, Long.MAX_VALUE);
            assertEquals(original, mapper.readValue(mapper.writeValueAsString(original), type), type.getName());
        }
    }

    @Test
    void writesTheKeysAsFieldNames() throws IOException {
        final IntLongMap map = new IntLongConcurrentHashMap();
        map.put(7, 70L);
        assertEquals("{\"7\":70}", mapper.writeValueAsString(map));
        map.put(8, 80L);
        assertEquals(mapper.readTree("{\"7\":70,\"8\":80}"), mapper.readTree(mapper.writeValueAsString(map)));
    }

    @Test
    void writesAForeignImplementation() throws IOException {
        final InvocationHandler handler = (proxy, method, arguments) -> {
            if (method.getName().equals("forEach")) {
                ((IntLongConsumer) arguments[0]).accept(3, 30L);
                return null;
            }
            throw new UnsupportedOperationException(method.getName());
        };
        final IntLongMap foreign = (IntLongMap) Proxy.newProxyInstance(
                IntLongMapJsonTest.class.getClassLoader(), new Class<?>[] {IntLongMap.class}, handler);
        assertEquals("{\"3\":30}", mapper.writeValueAsString(foreign));
    }

    @Test
    void aSubclassIsWrittenButNotRead() throws IOException {
        final IntLongMap subclass = new IntLongConcurrentHashMap() {
        };
        subclass.put(1, 2L);
        assertEquals("{\"1\":2}", mapper.writeValueAsString(subclass));
    }

    @Test
    void refusesADuplicateKey() throws IOException {
        final IOException exception =
                assertThrows(IOException.class, () -> mapper.readValue("{\"1\":1,\"1\":2}", IntLongMap.class));
        assertTrue(exception.getMessage().contains("Duplicate key 1"), exception.getMessage());
    }

    @Test
    void refusesTwoNamesOfOneNumber() throws IOException {
        final IOException exception =
                assertThrows(IOException.class, () -> mapper.readValue("{\"1\":1,\"01\":2}", IntLongMap.class));
        assertTrue(exception.getMessage().contains("Duplicate key 1"), exception.getMessage());
    }

    @Test
    void refusesAKeyThatIsNotAnInt() throws IOException {
        for (final String json : List.of("{\"x\":1}", "{\"\":1}", "{\"3000000000\":1}", "{\"1.5\":1}")) {
            assertThrows(IOException.class, () -> mapper.readValue(json, IntLongMap.class), json);
        }
    }

    @Test
    void refusesTheWrongToken() throws IOException {
        for (final String json : List.of("[1]", "\"a\"", "5")) {
            assertThrows(IOException.class, () -> mapper.readValue(json, IntLongMap.class), json);
        }
    }

    @Test
    void refusesAValueOutOfRange() throws IOException {
        assertThrows(IOException.class, () -> mapper.readValue("{\"1\":9223372036854775808}", IntLongMap.class));
    }

    @Test
    void theMapIsAFieldOfARecord() throws IOException {
        final IntLongMap map = new IntLongConcurrentHashMap();
        map.put(1, 2L);
        final String json = mapper.writeValueAsString(new Holder(map));
        assertEquals("{\"map\":{\"1\":2}}", json);
        assertEquals(map, mapper.readValue(json, Holder.class).map());
    }

    @Test
    void anEmptyMapIsLeftOutByNonEmpty() throws IOException {
        assertEquals("{}", mapper.writeValueAsString(new Holder(new IntLongConcurrentHashMap())));
    }

    @Test
    void aTypeIdOnTheFieldRoundTrips() throws IOException {
        final IntLongMap map = new IntLongConcurrentHashMap();
        map.put(4, 40L);
        final String json = mapper.writeValueAsString(new Tagged(map));
        final JsonNode tree = mapper.readTree(json);
        assertEquals("chm", tree.get("map").get("@type").asText());
        assertEquals(map, mapper.readValue(json, Tagged.class).map());
    }

    @Test
    void updatesAnExistingMap() throws IOException {
        final IntLongMap existing = new IntLongConcurrentHashMap();
        existing.put(1, 10L);
        final IntLongMap result = mapper.readerForUpdating(existing).readValue("{\"2\":20}");
        assertEquals(existing, result);
        assertEquals(2, existing.size());
        assertEquals(20L, existing.getOrDefault(2, -1L));
    }

    @Test
    void updatingRefusesADuplicateInsideTheInput() throws IOException {
        final IntLongMap existing = new IntLongConcurrentHashMap();
        assertThrows(IOException.class, () -> mapper.readerForUpdating(existing).readValue("{\"1\":1,\"1\":2}"));
    }
}
