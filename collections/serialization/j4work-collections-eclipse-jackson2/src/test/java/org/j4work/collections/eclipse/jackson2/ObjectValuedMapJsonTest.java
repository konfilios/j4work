package org.j4work.collections.eclipse.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.Nulls;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.json.JsonMapper;

class ObjectValuedMapJsonTest {

    private final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsEclipseModule()).build();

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

    record Zoo(EclipseIntObjectConcurrentHashMap<Animal> animals) {
    }

    record Skipping(@JsonSetter(contentNulls = Nulls.SKIP) EclipseIntObjectConcurrentHashMap<String> names) {
    }

    record Emptying(@JsonSetter(contentNulls = Nulls.AS_EMPTY) EclipseIntObjectConcurrentHashMap<String> names) {
    }

    record Failing(@JsonSetter(contentNulls = Nulls.FAIL) EclipseIntObjectConcurrentHashMap<String> names) {
    }

    @Test
    void aRecordValueRoundTripsWithBothKeyKinds() throws IOException {
        final EclipseIntObjectConcurrentHashMap<Point> intKeyed = new EclipseIntObjectConcurrentHashMap<>();
        intKeyed.put(1, new Point(10, 11));
        final String json = mapper.writeValueAsString(intKeyed);
        assertEquals("{\"1\":{\"horizontal\":10,\"vertical\":11}}", json);
        assertEquals(
                intKeyed, mapper.readValue(json, new TypeReference<EclipseIntObjectConcurrentHashMap<Point>>() { }));
        final EclipseLongObjectConcurrentHashMap<Point> longKeyed = new EclipseLongObjectConcurrentHashMap<>();
        longKeyed.put(3000000000L, new Point(20, 21));
        final String longJson = mapper.writeValueAsString(longKeyed);
        assertEquals("{\"3000000000\":{\"horizontal\":20,\"vertical\":21}}", longJson);
        assertEquals(longKeyed,
                mapper.readValue(longJson, new TypeReference<EclipseLongObjectConcurrentHashMap<Point>>() { }));
    }

    @Test
    void aPolymorphicValueIsWrittenAndReadWithItsTypeId() throws IOException {
        final EclipseIntObjectConcurrentHashMap<Animal> animals = new EclipseIntObjectConcurrentHashMap<>();
        animals.put(1, new Dog("rex"));
        animals.put(2, new Cat("tom"));
        final String json = mapper.writeValueAsString(new Zoo(animals));
        assertEquals(mapper.readTree(
                "{\"animals\":{\"1\":{\"kind\":\"dog\",\"name\":\"rex\"},\"2\":{\"kind\":\"cat\",\"name\":\"tom\"}}}"),
                mapper.readTree(json));
        assertEquals(animals, mapper.readValue(json, Zoo.class).animals());
    }

    @Test
    void aNullValueIsStored() throws IOException {
        final EclipseIntObjectConcurrentHashMap<String> map =
                mapper.readValue("{\"1\":null}", new TypeReference<EclipseIntObjectConcurrentHashMap<String>>() { });
        assertEquals(1, map.size());
        assertTrue(map.containsKey(1));
        assertNull(map.get(1));
        assertEquals("{\"1\":null}", mapper.writeValueAsString(map));
        final EclipseLongObjectConcurrentHashMap<String> longKeyed =
                mapper.readValue("{\"1\":null}", new TypeReference<EclipseLongObjectConcurrentHashMap<String>>() { });
        assertEquals(1, longKeyed.size());
        assertTrue(longKeyed.containsKey(1L));
    }

    @Test
    void aNullValueFollowsTheContentNullsOfTheField() throws IOException {
        assertEquals(0, mapper.readValue("{\"names\":{\"1\":null}}", Skipping.class).names().size());
        assertEquals("", mapper.readValue("{\"names\":{\"1\":null}}", Emptying.class).names().get(1));
        assertThrows(IOException.class, () -> mapper.readValue("{\"names\":{\"1\":null}}", Failing.class));
    }

    @Test
    void aDuplicateKeyKeepsTheLastValueAlsoWithANull() throws IOException {
        final EclipseIntObjectConcurrentHashMap<String> map = mapper.readValue(
                "{\"1\":\"a\",\"1\":null,\"2\":\"b\",\"02\":\"c\"}",
                new TypeReference<EclipseIntObjectConcurrentHashMap<String>>() { });
        assertEquals(2, map.size());
        assertNull(map.get(1));
        assertEquals("c", map.get(2));
    }
}
