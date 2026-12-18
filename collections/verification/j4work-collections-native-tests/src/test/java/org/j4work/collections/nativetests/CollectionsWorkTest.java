package org.j4work.collections.nativetests;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.junit.jupiter.api.Test;

/**
 * The parts of the collections that are not serialization and that depend on the run time: the {@code VarHandle}
 * lookups of the static initializers (every operation), growth through resizes, counter cells under eight threads,
 * tree bins (keys that collide and are comparable, which uses the generic-type inspection of the key ordering), the
 * primitive map and set, and {@code toArray(T[])}. They run on the JVM and as native code, so that a later change of a
 * {@code VarHandle} site or of a reflective step is covered natively.
 */
class CollectionsWorkTest {

    private static final int ENTRY_COUNT = 100_000;
    private static final int THREAD_COUNT = 8;
    private static final int PER_THREAD = 5_000;
    private static final int COLLIDING_COUNT = 64;
    private static final int PRIMITIVE_COUNT = 10_000;

    @Test
    void anObjectMapGrowsThroughManyResizes() {
        final ViewlessConcurrentHashMap<Integer, Integer> map = new ViewlessConcurrentHashMap<>();
        for (int key = 0; key < ENTRY_COUNT; key++) {
            map.put(key, key);
        }

        assertEquals(ENTRY_COUNT, map.size());
        for (int key = 0; key < ENTRY_COUNT; key++) {
            assertEquals(Integer.valueOf(key), map.get(key));
        }
    }

    @Test
    void anObjectMapTakesWritesFromEightThreads() throws Exception {
        final ViewlessConcurrentHashMap<Integer, Integer> map = new ViewlessConcurrentHashMap<>();
        final ExecutorService pool = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            final List<Future<?>> futures = new ArrayList<>();
            for (int thread = 0; thread < THREAD_COUNT; thread++) {
                final int base = thread * PER_THREAD;
                futures.add(pool.submit(() -> {
                    for (int offset = 0; offset < PER_THREAD; offset++) {
                        map.put(base + offset, offset);
                    }
                }));
            }
            for (final Future<?> future : futures) {
                future.get();
            }
        } finally {
            pool.shutdownNow();
        }

        assertEquals(THREAD_COUNT * PER_THREAD, map.size());
    }

    @Test
    void collidingComparableKeysFormTreeBinsThatStillWork() {
        final ViewlessConcurrentHashMap<CollidingKey, Integer> map = new ViewlessConcurrentHashMap<>();
        for (int index = 0; index < COLLIDING_COUNT; index++) {
            map.put(new CollidingKey(index), index);
        }

        assertEquals(COLLIDING_COUNT, map.size());
        for (int index = 0; index < COLLIDING_COUNT; index++) {
            assertEquals(Integer.valueOf(index), map.get(new CollidingKey(index)));
        }
        for (int index = 0; index < COLLIDING_COUNT; index += 2) {
            map.remove(new CollidingKey(index));
        }
        assertEquals(COLLIDING_COUNT / 2, map.size());
    }

    @Test
    void aPrimitiveMapAndSetWork() {
        final IntLongConcurrentHashMap map = new IntLongConcurrentHashMap();
        final IntConcurrentHashSet set = new IntConcurrentHashSet();
        for (int key = 0; key < PRIMITIVE_COUNT; key++) {
            map.put(key, key * 2L);
            set.add(key);
        }

        assertEquals(PRIMITIVE_COUNT, map.size());
        assertEquals(PRIMITIVE_COUNT, set.size());
        assertEquals(2L * (PRIMITIVE_COUNT - 1), map.getOrDefault(PRIMITIVE_COUNT - 1, -1L));
        assertTrue(set.contains(PRIMITIVE_COUNT - 1));
    }

    @Test
    void toArrayWithATypedArrayMakesAnArrayOfThatType() {
        final ViewlessConcurrentHashMap<String, String> map = new ViewlessConcurrentHashMap<>();
        map.put("a", "b");

        assertArrayEquals(new String[] {"a"}, map.keySet().toArray(new String[0]));
        assertArrayEquals(new String[] {"b"}, map.values().toArray(new String[0]));
    }
}
