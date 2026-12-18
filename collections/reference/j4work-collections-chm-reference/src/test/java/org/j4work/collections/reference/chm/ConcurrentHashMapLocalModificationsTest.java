package org.j4work.collections.reference.chm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.Test;

/**
 * Behaviour of the compile-enabling local modifications (see LOCAL-MODIFICATIONS.md) that the JSR166 TCK does not
 * exercise.
 */
public class ConcurrentHashMapLocalModificationsTest {

    /**
     * Hashes every instance to the same bin, forcing a tree bin; ordered, so the tree compares.
     */
    private static final class Colliding implements Comparable<Colliding>, java.io.Serializable {
        private static final long serialVersionUID = 1L;
        private final int id;

        Colliding(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Colliding && ((Colliding) o).id == id;
        }

        @Override
        public int compareTo(Colliding o) {
            return Integer.compare(id, o.id);
        }
    }

    private static final class NullToString {
        @Override
        public String toString() {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static <K, V> ConcurrentHashMap<K, V> roundTrip(ConcurrentHashMap<K, V> map)
            throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(map);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (ConcurrentHashMap<K, V>) in.readObject();
        }
    }

    @Test
    public void serialFormRoundTripsEmptyMap() throws Exception {
        ConcurrentHashMap<String, String> copy = roundTrip(new ConcurrentHashMap<>());
        assertTrue(copy.isEmpty());
        copy.put("a", "b");
        assertEquals("b", copy.get("a"));
    }

    @Test
    public void serialFormRoundTripsPopulatedMap() throws Exception {
        ConcurrentHashMap<Integer, String> map = new ConcurrentHashMap<>();
        for (int i = 0; i < 5000; i++) {
            map.put(i, "v" + i);
        }
        ConcurrentHashMap<Integer, String> copy = roundTrip(map);
        assertEquals(map, copy);
        assertEquals(5000, copy.size());
        assertEquals(5000L, copy.mappingCount());
    }

    @Test
    public void serialFormRoundTripsTreeBins() throws Exception {
        ConcurrentHashMap<Colliding, Integer> map = new ConcurrentHashMap<>();
        for (int i = 0; i < 200; i++) {
            map.put(new Colliding(i), i);
        }
        ConcurrentHashMap<Colliding, Integer> copy = roundTrip(map);
        assertEquals(map, copy);
        assertEquals(Integer.valueOf(77), copy.get(new Colliding(77)));
    }

    @Test
    public void serialFormIsThePlainFormWithoutSegments() throws Exception {
        ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();
        map.put("k", "v");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(map);
        }
        String stream = new String(bytes.toByteArray(), StandardCharsets.ISO_8859_1);
        assertFalse(stream.contains("Segment"));
        assertTrue(stream.contains("org.j4work.collections.reference.chm.ConcurrentHashMap"));
    }

    @Test
    public void entryToStringMatchesStringConcatenation() {
        ConcurrentHashMap<Object, Object> map = new ConcurrentHashMap<>();
        Object key = new NullToString();
        Object value = new NullToString();
        map.put(key, value);
        map.put("k", "v");
        map.put(1, new NullToString());
        for (Map.Entry<Object, Object> entry : map.entrySet()) {
            String expected = String.valueOf(entry.getKey()) + "=" + String.valueOf(entry.getValue());
            assertEquals(expected, entry.toString());
        }
        assertTrue(map.entrySet().toString().contains("null=null"));
        assertTrue(map.entrySet().toString().contains("k=v"));
    }
}
