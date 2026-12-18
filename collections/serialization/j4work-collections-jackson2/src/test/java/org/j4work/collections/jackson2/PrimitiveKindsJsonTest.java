package org.j4work.collections.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongIntConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.LongObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.chm.primitive.set.LongConcurrentHashSet;
import org.j4work.collections.primitive.map.ConcurrentIntDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentIntIntMap;
import org.j4work.collections.primitive.map.ConcurrentIntLongMap;
import org.j4work.collections.primitive.map.ConcurrentIntObjectMap;
import org.j4work.collections.primitive.map.ConcurrentLongDoubleMap;
import org.j4work.collections.primitive.map.ConcurrentLongIntMap;
import org.j4work.collections.primitive.map.ConcurrentLongLongMap;
import org.j4work.collections.primitive.map.ConcurrentLongObjectMap;
import org.j4work.collections.primitive.map.IntDoubleMap;
import org.j4work.collections.primitive.map.IntIntMap;
import org.j4work.collections.primitive.map.IntLongMap;
import org.j4work.collections.primitive.map.IntObjectMap;
import org.j4work.collections.primitive.map.LongDoubleMap;
import org.j4work.collections.primitive.map.LongIntMap;
import org.j4work.collections.primitive.map.LongLongMap;
import org.j4work.collections.primitive.map.LongObjectMap;
import org.j4work.collections.primitive.set.ConcurrentIntSet;
import org.j4work.collections.primitive.set.ConcurrentLongSet;
import org.j4work.collections.primitive.set.IntSet;
import org.j4work.collections.primitive.set.LongSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The behaviour that all ten kinds share, read from the same description of each kind: its three named types, the
 * class that is constructed, a JSON text of two entries, whether its keys or elements are {@code long}, and the
 * largest number that its keys or elements and, for a map with primitive values, its values cannot hold.
 */
class PrimitiveKindsJsonTest {

    private static final String BEYOND_INT = "3000000000";

    private static final String BEYOND_LONG = "9223372036854775808";

    private final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();

    /**
     * One row per kind: name, interface, concurrent interface, constructed class, JSON of two entries, whether the
     * keys are {@code long}, and a value that does not fit the value type ("" for a kind without such a value).
     */
    static Stream<Arguments> kinds() {
        return Stream.of(
                Arguments.of("IntIntMap", IntIntMap.class, ConcurrentIntIntMap.class, IntIntConcurrentHashMap.class,
                        "{\"1\":10,\"2\":20}", false, "2147483648"),
                Arguments.of("IntLongMap", IntLongMap.class, ConcurrentIntLongMap.class, IntLongConcurrentHashMap.class,
                        "{\"1\":10,\"2\":20}", false, BEYOND_LONG),
                Arguments.of("IntDoubleMap", IntDoubleMap.class, ConcurrentIntDoubleMap.class,
                        IntDoubleConcurrentHashMap.class, "{\"1\":1.5,\"2\":2.5}", false, "\"x\""),
                Arguments.of("IntObjectMap", IntObjectMap.class, ConcurrentIntObjectMap.class,
                        IntObjectConcurrentHashMap.class, "{\"1\":\"a\",\"2\":\"b\"}", false, ""),
                Arguments.of("LongIntMap", LongIntMap.class, ConcurrentLongIntMap.class, LongIntConcurrentHashMap.class,
                        "{\"1\":10,\"2\":20}", true, "2147483648"),
                Arguments.of("LongLongMap", LongLongMap.class, ConcurrentLongLongMap.class,
                        LongLongConcurrentHashMap.class, "{\"1\":10,\"2\":20}", true, BEYOND_LONG),
                Arguments.of("LongDoubleMap", LongDoubleMap.class, ConcurrentLongDoubleMap.class,
                        LongDoubleConcurrentHashMap.class, "{\"1\":1.5,\"2\":2.5}", true, "\"x\""),
                Arguments.of("LongObjectMap", LongObjectMap.class, ConcurrentLongObjectMap.class,
                        LongObjectConcurrentHashMap.class, "{\"1\":\"a\",\"2\":\"b\"}", true, ""),
                Arguments.of("IntSet", IntSet.class, ConcurrentIntSet.class, IntConcurrentHashSet.class,
                        "[1,2]", false, ""),
                Arguments.of("LongSet", LongSet.class, ConcurrentLongSet.class, LongConcurrentHashSet.class,
                        "[1,2]", true, ""));
    }

    static Stream<Arguments> mapKinds() {
        return kinds().filter(arguments -> arguments.get()[4].toString().startsWith("{"));
    }

    static Stream<Arguments> setKinds() {
        return kinds().filter(arguments -> arguments.get()[4].toString().startsWith("["));
    }

    static Stream<Arguments> kindsWithPrimitiveValues() {
        return mapKinds().filter(arguments -> !arguments.get()[6].toString().isEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void everyNamedTypeIsReadIntoTheConcurrentHashClass(
            String name, Class<?> type, Class<?> concurrentType, Class<?> hashClass, String json, boolean longKey,
            String unfitting) throws IOException {
        for (final Class<?> named : new Class<?>[] {type, concurrentType, hashClass}) {
            final Object read = mapper.readValue(json, named);
            assertInstanceOf(hashClass, read, named.getName());
            assertEquals(sameContentAs(json), sameContentAs(mapper.writeValueAsString(read)), named.getName());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void anEmptyCollectionRoundTrips(
            String name, Class<?> type, Class<?> concurrentType, Class<?> hashClass, String json, boolean longKey,
            String unfitting) throws IOException {
        final String empty = json.startsWith("{") ? "{}" : "[]";
        assertEquals(empty, mapper.writeValueAsString(mapper.readValue(empty, type)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void aKeyBeyondIntIsRefusedByAnIntKeyAndAcceptedByALongKey(
            String name, Class<?> type, Class<?> concurrentType, Class<?> hashClass, String json, boolean longKey,
            String unfitting) throws IOException {
        final String beyond = json.startsWith("{")
                ? json.replace("\"1\"", "\"" + BEYOND_INT + "\"")
                : json.replace("1", BEYOND_INT);
        if (longKey) {
            assertTrue(mapper.writeValueAsString(mapper.readValue(beyond, type)).contains(BEYOND_INT), name);
        } else {
            assertThrows(IOException.class, () -> mapper.readValue(beyond, type), name);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mapKinds")
    void aDuplicateKeyIsRefused(
            String name, Class<?> type, Class<?> concurrentType, Class<?> hashClass, String json, boolean longKey,
            String unfitting) throws IOException {
        final String entry = json.substring(1, json.indexOf(','));
        final String twice = "{" + entry + "," + entry + "}";
        final String twoNames = "{" + entry + "," + entry.replaceFirst("\"1\"", "\"01\"") + "}";
        for (final String duplicate : new String[] {twice, twoNames}) {
            final IOException exception =
                    assertThrows(IOException.class, () -> mapper.readValue(duplicate, type), duplicate);
            assertTrue(exception.getMessage().contains("Duplicate key 1"), exception.getMessage());
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mapKinds")
    void aKeyThatIsNotANumberIsRefused(
            String name, Class<?> type, Class<?> concurrentType, Class<?> hashClass, String json, boolean longKey,
            String unfitting) throws IOException {
        final String value = json.substring(json.indexOf(':') + 1, json.indexOf(','));
        for (final String key : new String[] {"x", "", "1.5"}) {
            final String bad = "{\"" + key + "\":" + value + "}";
            assertThrows(IOException.class, () -> mapper.readValue(bad, type), bad);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void theWrongTokenIsRefused(
            String name, Class<?> type, Class<?> concurrentType, Class<?> hashClass, String json, boolean longKey,
            String unfitting) throws IOException {
        final String wrong = json.startsWith("{") ? "[1]" : "{\"1\":1}";
        for (final String text : new String[] {wrong, "5", "\"a\""}) {
            assertThrows(IOException.class, () -> mapper.readValue(text, type), text);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kindsWithPrimitiveValues")
    void aValueOutOfRangeIsRefused(
            String name, Class<?> type, Class<?> concurrentType, Class<?> hashClass, String json, boolean longKey,
            String unfitting) throws IOException {
        final String text = "{\"1\":" + unfitting + "}";
        assertThrows(IOException.class, () -> mapper.readValue(text, type), text);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void anExistingCollectionIsUpdated(
            String name, Class<?> type, Class<?> concurrentType, Class<?> hashClass, String json, boolean longKey,
            String unfitting) throws IOException {
        final Object existing = mapper.readValue(json, type);
        final String addition = json.startsWith("{") ? json.replace("\"1\"", "\"7\"").replace("\"2\"", "\"8\"")
                : "[7,8]";
        final Object result = mapper.readerForUpdating(existing).readValue(addition);
        assertEquals(existing, result);
        assertEquals(4, mapper.readTree(mapper.writeValueAsString(existing)).size(), name);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("setKinds")
    void aSetAcceptsARepeatedElement(
            String name, Class<?> type, Class<?> concurrentType, Class<?> hashClass, String json, boolean longKey,
            String unfitting) throws IOException {
        assertEquals(2, mapper.readTree(mapper.writeValueAsString(mapper.readValue("[1,2,1]", type))).size());
    }

    @Test
    void doubleValuesRoundTripNotANumberAndTheInfinities() throws IOException {
        final String json = "{\"1\":\"NaN\",\"2\":\"Infinity\",\"3\":\"-Infinity\"}";
        final IntDoubleMap intKeyed = mapper.readValue(json, IntDoubleMap.class);
        assertTrue(Double.isNaN(intKeyed.getOrDefault(1, 0.0)));
        assertEquals(Double.POSITIVE_INFINITY, intKeyed.getOrDefault(2, 0.0));
        assertEquals(Double.NEGATIVE_INFINITY, intKeyed.getOrDefault(3, 0.0));
        assertEquals(mapper.readTree(json), mapper.readTree(mapper.writeValueAsString(intKeyed)));
        final LongDoubleMap longKeyed = mapper.readValue(json, LongDoubleMap.class);
        assertTrue(Double.isNaN(longKeyed.getOrDefault(1L, 0.0)));
        assertEquals(Double.POSITIVE_INFINITY, longKeyed.getOrDefault(2L, 0.0));
        assertEquals(Double.NEGATIVE_INFINITY, longKeyed.getOrDefault(3L, 0.0));
        assertEquals(mapper.readTree(json), mapper.readTree(mapper.writeValueAsString(longKeyed)));
    }

    /**
     * The content of a JSON text without its order: the entries of an object as a map and the elements of an array
     * as a set, so that two texts of the same hash collection compare equal.
     */
    private Object sameContentAs(String json) throws IOException {
        if (json.startsWith("[")) {
            return new HashSet<>(mapper.readValue(json, Set.class));
        }
        return mapper.readTree(json);
    }
}
