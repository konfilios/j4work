package org.j4work.collections.chm.generic.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * The copy constructor and the serial form, which build tables without the normal insertion path.
 */
@RunWith(Parameterized.class)
public class CopyAndSerializationTest {

    @Parameters(name = "{0}")
    public static List<MapSibling> siblings() {
        return List.of(MapSibling.values());
    }

    private final MapSibling sibling;

    public CopyAndSerializationTest(MapSibling sibling) {
        this.sibling = sibling;
    }

    /**
     * A comparable key whose hash code collides with every other, so buckets of these become tree bins.
     */
    private static final class CollidingKey implements Comparable<CollidingKey>, Serializable {
        private static final long serialVersionUID = 1L;
        private final int id;

        CollidingKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 3;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof CollidingKey that && that.id == id;
        }

        @Override
        public int compareTo(CollidingKey other) {
            return Integer.compare(id, other.id);
        }
    }

    @Test
    public void copyConstructorCopiesManyMappings() {
        Map<Integer, String> source = new HashMap<>();
        for (int key = 0; key < 20_000; key++) {
            source.put(key, "v" + key);
        }
        AbstractJavaUtilConcurrentHashMap<Integer, String> copy = sibling.create(source);
        assertEquals(source, copy);
        assertEquals(source.size(), copy.size());
        copy.put(-1, "after");
        assertEquals("after", copy.get(-1));
    }

    @Test
    public void copyConstructorKeepsCollidingKeysFindableAndTheMapUsable() {
        Map<CollidingKey, Integer> source = new HashMap<>();
        for (int id = 0; id < 300; id++) {
            source.put(new CollidingKey(id), id);
        }
        AbstractJavaUtilConcurrentHashMap<CollidingKey, Integer> copy = sibling.create(source);
        assertEquals(source, copy);
        for (int id = 0; id < 300; id++) {
            assertEquals(Integer.valueOf(id), copy.get(new CollidingKey(id)));
        }
        for (int id = 300; id < 600; id++) {
            copy.put(new CollidingKey(id), id);
        }
        assertEquals(600, copy.size());
        assertEquals(600, copy.keySet().size());
    }

    @Test(expected = NullPointerException.class)
    public void copyConstructorRejectsNullValues() {
        Map<String, String> source = new HashMap<>();
        source.put("key", null);
        sibling.create(source);
    }

    @Test
    public void serialRoundTripKeepsEveryMappingIncludingTreeBins() throws IOException, ClassNotFoundException {
        AbstractJavaUtilConcurrentHashMap<Object, Integer> map = sibling.create();
        for (int id = 0; id < 400; id++) {
            map.put(new CollidingKey(id), id);
        }
        for (int plain = 0; plain < 5_000; plain++) {
            map.put("plain" + plain, plain);
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(map);
        }
        Object read;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            read = in.readObject();
        }
        assertEquals(map, read);
        @SuppressWarnings("unchecked") AbstractJavaUtilConcurrentHashMap<Object, Integer> restored =
                (AbstractJavaUtilConcurrentHashMap<Object, Integer>) read;
        assertEquals(map.size(), restored.size());
        restored.put("late", 1);
        assertEquals(map.size() + 1, restored.size());
    }

    @Test
    public void keySetViewSurvivesSerializationWithItsMappedValue() throws IOException, ClassNotFoundException {
        ConcurrentHashMapKeySetView<String, Boolean> set = ViewlessConcurrentHashMap.newKeySet();
        set.add("a");
        set.add("b");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(set);
        }
        Object read;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            read = in.readObject();
        }
        assertTrue(read instanceof Set<?>);
        assertEquals(set, read);
        @SuppressWarnings("unchecked") ConcurrentHashMapKeySetView<String, Boolean> restored =
                (ConcurrentHashMapKeySetView<String, Boolean>) read;
        assertEquals(Boolean.TRUE, restored.getMappedValue());
        assertTrue(restored.add("c"));
    }
}
