package org.j4work.collections.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.util.List;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.primitive.map.ConcurrentIntObjectMap;
import org.j4work.collections.primitive.map.IntObjectMap;
import org.junit.jupiter.api.Test;

class IntObjectMapJsonTest {

    private static final List<Class<?>> NAMED_TYPES =
            List.of(IntObjectMap.class, ConcurrentIntObjectMap.class, IntObjectConcurrentHashMap.class);

    private final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();

    record Point(int horizontal, int vertical) {
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
    @JsonSubTypes({
        @JsonSubTypes.Type(value = Dog.class, name = "dog"),
        @JsonSubTypes.Type(value = Cat.class, name = "cat")
    })
    interface Animal {
    }

    record Dog(String name) implements Animal {
    }

    record Cat(String name) implements Animal {
    }

    record Zoo(IntObjectMap<Animal> animals) {
    }

    record Pointed(@JsonInclude(JsonInclude.Include.NON_EMPTY) IntObjectMap<Point> points) {
    }

    record Skipping(@JsonSetter(contentNulls = Nulls.SKIP) IntObjectMap<String> names) {
    }

    record Emptying(@JsonSetter(contentNulls = Nulls.AS_EMPTY) IntObjectMap<String> names) {
    }

    record Tagged(
            @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "@type")
            @JsonSubTypes(@JsonSubTypes.Type(value = IntObjectConcurrentHashMap.class, name = "chm"))
            IntObjectMap<Point> points) {
    }

    private JavaType mapOf(Class<?> namedType, Class<?> valueClass) {
        return mapper.getTypeFactory().constructParametricType(namedType, valueClass);
    }

    private static IntObjectMap<Point> pointsOf() {
        final IntObjectMap<Point> points = new IntObjectConcurrentHashMap<>();
        points.put(1, new Point(10, 11));
        points.put(2, new Point(20, 21));
        return points;
    }

    @Test
    void everyNamedTypeRoundTripsARecordValue() throws IOException {
        for (final Class<?> type : NAMED_TYPES) {
            final IntObjectMap<Point> original = pointsOf();
            final String json = mapper.writeValueAsString(original);
            assertEquals(mapper.readTree("{\"1\":{\"horizontal\":10,\"vertical\":11},"
                    + "\"2\":{\"horizontal\":20,\"vertical\":21}}"), mapper.readTree(json));
            final IntObjectMap<Point> read = mapper.readValue(json, mapOf(type, Point.class));
            assertInstanceOf(IntObjectConcurrentHashMap.class, read, type.getName());
            assertEquals(original, read, type.getName());
        }
    }

    @Test
    void writesAnUntypedMapByTheClassOfEachValue() throws IOException {
        final IntObjectMap<Object> mixed = new IntObjectConcurrentHashMap<>();
        mixed.put(1, "text");
        mixed.put(2, 5);
        assertEquals(mapper.readTree("{\"1\":\"text\",\"2\":5}"), mapper.readTree(mapper.writeValueAsString(mixed)));
    }

    @Test
    void refusesANullValue() throws IOException {
        final IOException exception = assertThrows(
                IOException.class, () -> mapper.readValue("{\"1\":null}", mapOf(IntObjectMap.class, Point.class)));
        assertTrue(exception.getMessage().contains("Null value for key 1"), exception.getMessage());
    }

    @Test
    void aNullValueIsSkippedWhenTheFieldSaysSo() throws IOException {
        final Skipping read = mapper.readValue("{\"names\":{\"1\":null,\"2\":\"two\"}}", Skipping.class);
        assertEquals(1, read.names().size());
        assertEquals("two", read.names().get(2));
    }

    @Test
    void aNullValueBecomesTheEmptyValueWhenTheFieldSaysSo() throws IOException {
        final Emptying read = mapper.readValue("{\"names\":{\"1\":null}}", Emptying.class);
        assertEquals("", read.names().get(1));
    }

    @Test
    void refusesADuplicateKey() throws IOException {
        final IOException exception = assertThrows(IOException.class,
                () -> mapper.readValue("{\"1\":{},\"01\":{}}", mapOf(IntObjectMap.class, Object.class)));
        assertTrue(exception.getMessage().contains("Duplicate key 1"), exception.getMessage());
    }

    @Test
    void refusesAKeyThatIsNotAnIntAndTheWrongToken() throws IOException {
        for (final String json : List.of("{\"x\":{}}", "{\"\":{}}", "{\"3000000000\":{}}", "[1]", "5")) {
            assertThrows(IOException.class,
                    () -> mapper.readValue(json, mapOf(IntObjectMap.class, Object.class)), json);
        }
    }

    @Test
    void aPolymorphicValueTypeWritesAndReadsItsTypeId() throws IOException {
        final IntObjectMap<Animal> animals = new IntObjectConcurrentHashMap<>();
        animals.put(1, new Dog("rex"));
        animals.put(2, new Cat("tom"));
        final String json = mapper.writeValueAsString(new Zoo(animals));
        assertEquals(mapper.readTree("{\"animals\":{\"1\":{\"kind\":\"dog\",\"name\":\"rex\"},"
                + "\"2\":{\"kind\":\"cat\",\"name\":\"tom\"}}}"), mapper.readTree(json));
        assertEquals(animals, mapper.readValue(json, Zoo.class).animals());
    }

    @Test
    void aTypeIdOnTheFieldRoundTrips() throws IOException {
        final String json = mapper.writeValueAsString(new Tagged(pointsOf()));
        assertTrue(json.contains("\"@type\":\"chm\""), json);
        assertEquals(pointsOf(), mapper.readValue(json, Tagged.class).points());
    }

    @Test
    void anEmptyMapIsLeftOutByNonEmpty() throws IOException {
        assertEquals("{}", mapper.writeValueAsString(new Pointed(new IntObjectConcurrentHashMap<>())));
    }

    @Test
    void updatesAnExistingMap() throws IOException {
        final IntObjectMap<String> existing = new IntObjectConcurrentHashMap<>();
        existing.put(1, "one");
        final IntObjectMap<String> result = mapper.readerForUpdating(existing).readValue("{\"2\":\"two\"}");
        assertEquals(existing, result);
        assertEquals("two", existing.get(2));
        assertEquals(2, existing.size());
    }
}
