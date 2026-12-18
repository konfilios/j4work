package org.j4work.collections.chm.readable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;
import org.junit.jupiter.api.Test;

/**
 * A smoke test of the readable map: the basic operations, the cached views that tell it from its viewless sibling, the
 * key set that is a map of its own, and the serial form that keeps the mappings, the class and the table policy.
 */
class ObjectObjectConcurrentHashMapSmokeTest {

    @Test
    void putGetAndRemove() {
        final ObjectObjectConcurrentHashMap<String, Integer> map = new ObjectObjectConcurrentHashMap<>();

        assertNull(map.put("one", 1));
        assertEquals(Integer.valueOf(1), map.put("one", 11));
        assertEquals(Integer.valueOf(11), map.get("one"));
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(11), map.remove("one"));
        assertNull(map.get("one"));
        assertTrue(map.isEmpty());
    }

    @Test
    void viewsAreCached() {
        final ObjectObjectConcurrentHashMap<String, Integer> map = new ObjectObjectConcurrentHashMap<>();

        assertSame(map.keySet(), map.keySet());
        assertSame(map.values(), map.values());
        assertSame(map.entrySet(), map.entrySet());
    }

    @Test
    void newKeySetAddsAndContains() {
        final ConcurrentHashMapKeySetView<String, Boolean> keys = ObjectObjectConcurrentHashMap.newKeySet();

        assertTrue(keys.add("a"));
        assertFalse(keys.add("a"));
        assertTrue(keys.contains("a"));
        assertFalse(keys.contains("b"));
        assertEquals(Boolean.TRUE, keys.getMappedValue());
        assertTrue(ObjectObjectConcurrentHashMap.<String>newKeySet(8).isEmpty());
    }

    @Test
    void serialRoundTripKeepsMappingsClassAndPolicy() throws IOException, ClassNotFoundException {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(4).withoutTreeBins();
        final ObjectObjectConcurrentHashMap<String, Integer> map = new ObjectObjectConcurrentHashMap<>(policy);
        for (int number = 0; number < 1_000; number++) {
            map.put("key" + number, number);
        }

        final Object read = roundTrip(map);

        assertEquals(ObjectObjectConcurrentHashMap.class, read.getClass());
        assertEquals(map, read);
        assertEquals(policy, ((ObjectObjectConcurrentHashMap<?, ?>) read).policy());
    }

    private static Object roundTrip(Object original) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return in.readObject();
        }
    }
}
