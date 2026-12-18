package org.j4work.collections.jackson2;

import java.io.IOException;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import org.junit.jupiter.api.Test;

/**
 * The viewless object map and the object set are not handled by this module:
 * Jackson reads and writes them as a {@code java.util.Map} and a {@code java.util.Set}. They behave the same with the
 * module registered and without it, and a duplicate key in the input is not refused: the last value wins.
 */
class ObjectCollectionsJsonTest {

    private final JsonMapper withModule = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();

    private final JsonMapper withoutModule = JsonMapper.builder().build();

    @Test
    void theViewlessMapRoundTripsWithAndWithoutTheModule() throws IOException {
        final TypeReference<ViewlessConcurrentHashMap<String, Integer>> type = new TypeReference<>() {
        };
        final String json = "{\"a\":1,\"b\":2}";
        final ViewlessConcurrentHashMap<String, Integer> expected = new ViewlessConcurrentHashMap<>();
        expected.put("a", 1);
        expected.put("b", 2);
        for (final JsonMapper mapper : new JsonMapper[] {withModule, withoutModule}) {
            final ViewlessConcurrentHashMap<String, Integer> read = mapper.readValue(json, type);
            assertEquals(expected, read);
            assertEquals(withoutModule.writeValueAsString(expected), mapper.writeValueAsString(read));
        }
    }

    @Test
    void theObjectSetRoundTripsWithAndWithoutTheModule() throws IOException {
        final TypeReference<ObjectConcurrentHashSet<String>> type = new TypeReference<>() {
        };
        final String json = "[\"a\",\"b\"]";
        final ObjectConcurrentHashSet<String> expected = new ObjectConcurrentHashSet<>();
        expected.add("a");
        expected.add("b");
        for (final JsonMapper mapper : new JsonMapper[] {withModule, withoutModule}) {
            final ObjectConcurrentHashSet<String> read = mapper.readValue(json, type);
            assertEquals(expected, read);
            assertEquals(withoutModule.writeValueAsString(expected), mapper.writeValueAsString(read));
        }
    }

    @Test
    void aDuplicateKeyIsNotRefusedAndTheLastValueWins() throws IOException {
        final TypeReference<ViewlessConcurrentHashMap<String, Integer>> type = new TypeReference<>() {
        };
        for (final JsonMapper mapper : new JsonMapper[] {withModule, withoutModule}) {
            final ViewlessConcurrentHashMap<String, Integer> read = mapper.readValue("{\"a\":1,\"a\":2}", type);
            assertEquals(1, read.size());
            assertEquals(2, read.get("a"));
        }
    }
}
