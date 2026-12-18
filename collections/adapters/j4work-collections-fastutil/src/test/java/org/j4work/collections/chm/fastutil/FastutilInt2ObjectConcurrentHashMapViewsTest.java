// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The three views of the object-valued adapter, on a map that holds a null value: each is live both ways, its iterator
 * removes the entry it last returned, an entry's {@code setValue} writes through, the fast iterator of the entry set
 * returns the same entry object each time and the plain iterator a new one, and a traversal, a stream, a spliterator,
 * a hash code or a text of a view never throws while other threads write and remove.
 */
class FastutilInt2ObjectConcurrentHashMapViewsTest {

    private static final int ENTRY_COUNT = 50;
    private static final int NULL_VALUE_INDEX = 7;
    private static final int TRAVERSING_THREADS = 3;
    private static final int WRITING_THREADS = 2;
    private static final int WRITER_ROUNDS = 3000;
    private static final int TRAVERSAL_ROUNDS = 300;

    private static FastutilInt2ObjectConcurrentHashMap<@Nullable String> filled() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentHashMap<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(Int2ObjectEntryData.keyAt(index),
                    index == NULL_VALUE_INDEX ? null : Int2ObjectEntryData.valueAt(index));
        }
        return map;
    }

    @Test
    void theKeySetIsLiveBothWays() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map = filled();
        final Set<Integer> keys = map.keySet();
        final int added = Int2ObjectEntryData.keyAt(ENTRY_COUNT + 5);
        assertFalse(keys.contains(Integer.valueOf(added)));
        map.put(added, "added");
        assertTrue(keys.contains(Integer.valueOf(added)));
        assertEquals(ENTRY_COUNT + 1, keys.size());
        assertTrue(keys.contains(Integer.valueOf(Int2ObjectEntryData.keyAt(NULL_VALUE_INDEX))));
        assertTrue(map.keySet().remove(Integer.valueOf(Int2ObjectEntryData.keyAt(0))));
        assertFalse(map.containsKey(Int2ObjectEntryData.keyAt(0)));
        keys.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theValuesCollectionIsLiveBothWaysAndHoldsTheNull() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map = filled();
        final Collection<@Nullable String> values = map.values();
        assertTrue(values.contains(null));
        assertFalse(values.contains("added"));
        map.put(Int2ObjectEntryData.keyAt(ENTRY_COUNT + 5), "added");
        assertTrue(values.contains("added"));
        assertEquals(ENTRY_COUNT + 1, values.size());
        assertTrue(values.remove("added"));
        assertFalse(map.containsKey(Int2ObjectEntryData.keyAt(ENTRY_COUNT + 5)));
        assertTrue(values.remove(null));
        assertFalse(map.containsKey(Int2ObjectEntryData.keyAt(NULL_VALUE_INDEX)));
        values.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theEntrySetIsLiveBothWays() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map = filled();
        final Set<Map.Entry<Integer, @Nullable String>> entries = map.entrySet();
        final Integer addedKey = Integer.valueOf(Int2ObjectEntryData.keyAt(ENTRY_COUNT + 5));
        final Map.Entry<Integer, @Nullable String> entry = new AbstractMap.SimpleEntry<>(addedKey, "added");
        assertFalse(entries.contains(entry));
        map.put(addedKey, "added");
        assertTrue(entries.contains(entry));
        assertFalse(entries.contains(new AbstractMap.SimpleEntry<>(addedKey, "other")));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<Integer, @Nullable String>(
                Integer.valueOf(Int2ObjectEntryData.keyAt(NULL_VALUE_INDEX)), null)));
        assertTrue(entries.remove(entry));
        assertFalse(map.containsKey(addedKey));
        entries.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theIteratorsRemoveTheEntryTheyLastReturned() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> keyed = filled();
        final Iterator<Integer> keys = keyed.keySet().iterator();
        keys.next();
        keys.remove();
        assertEquals(ENTRY_COUNT - 1, keyed.size());
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> valued = filled();
        final Iterator<@Nullable String> values = valued.values().iterator();
        int removedNulls = 0;
        while (values.hasNext()) {
            if (values.next() == null) {
                values.remove();
                removedNulls++;
            }
        }
        assertEquals(1, removedNulls);
        assertEquals(ENTRY_COUNT - 1, valued.size());
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> fast = filled();
        final ObjectIterator<Int2ObjectMap.Entry<@Nullable String>> entries =
                fast.int2ObjectEntrySet().fastIterator();
        entries.next();
        entries.remove();
        assertEquals(ENTRY_COUNT - 1, fast.size());
    }

    @Test
    void setValueOnAnEntryWritesThroughAndReturnsTheEntrysPreviousValue() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map = filled();
        for (final Int2ObjectMap.Entry<@Nullable String> entry : map.int2ObjectEntrySet()) {
            final int key = entry.getIntKey();
            final String before = entry.getValue();
            assertEquals(before, entry.setValue("replaced"));
            assertEquals("replaced", map.get(key));
            assertEquals("replaced", entry.getValue());
        }
        final int nullKey = Int2ObjectEntryData.keyAt(NULL_VALUE_INDEX);
        for (final Int2ObjectMap.Entry<@Nullable String> entry : map.int2ObjectEntrySet()) {
            if (entry.getIntKey() == nullKey) {
                assertEquals("replaced", entry.setValue(null));
                assertNull(entry.getValue());
            }
        }
        assertTrue(map.containsKey(nullKey));
        assertNull(map.get(nullKey));
    }

    @Test
    void theFastIteratorReturnsTheSameEntryObjectEachTimeAndThePlainOneANewOne() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map = filled();
        final ObjectIterator<Int2ObjectMap.Entry<@Nullable String>> fast = map.int2ObjectEntrySet().fastIterator();
        assertSame(fast.next(), fast.next());
        final ObjectIterator<Int2ObjectMap.Entry<@Nullable String>> plain = map.int2ObjectEntrySet().iterator();
        assertNotSame(plain.next(), plain.next());
    }

    @Test
    void fastForEachHandsTheSameEntryObjectToEveryElementAndShowsEveryEntry() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map = filled();
        final Set<Int2ObjectMap.Entry<@Nullable String>> seenEntries =
                Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Integer> seenKeys = new HashSet<>();
        map.int2ObjectEntrySet().fastForEach(entry -> {
            seenEntries.add(entry);
            seenKeys.add(Integer.valueOf(entry.getIntKey()));
            assertEquals(map.get(entry.getIntKey()), entry.getValue());
        });
        assertEquals(1, seenEntries.size());
        assertEquals(ENTRY_COUNT, seenKeys.size());
    }

    @Test
    void removeAfterSetValueOnAnEntryRemovesTheKeyForTheFastAndThePlainIterator() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> fastMap = filled();
        final ObjectIterator<Int2ObjectMap.Entry<@Nullable String>> fast =
                fastMap.int2ObjectEntrySet().fastIterator();
        final Int2ObjectMap.Entry<@Nullable String> fastEntry = fast.next();
        final int fastKey = fastEntry.getIntKey();
        fastEntry.setValue("replacement");
        fast.remove();
        assertFalse(fastMap.containsKey(fastKey));
        assertEquals(ENTRY_COUNT - 1, fastMap.size());
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> plainMap = filled();
        final ObjectIterator<Int2ObjectMap.Entry<@Nullable String>> plain =
                plainMap.int2ObjectEntrySet().iterator();
        final Int2ObjectMap.Entry<@Nullable String> plainEntry = plain.next();
        final int plainKey = plainEntry.getIntKey();
        plainEntry.setValue("replacement");
        plain.remove();
        assertFalse(plainMap.containsKey(plainKey));
        assertEquals(ENTRY_COUNT - 1, plainMap.size());
    }

    @Test
    void traversalsAndViewMethodsNeverThrowWhileThreadsWriteAndRemove() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map = filled();
        ParallelRun.run(WRITING_THREADS + TRAVERSING_THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(map, thread);
            } else {
                traverse(map);
            }
        });
    }

    private static void write(FastutilInt2ObjectConcurrentHashMap<@Nullable String> map, int thread) {
        for (int round = 0; round < WRITER_ROUNDS; round++) {
            final int key = Int2ObjectEntryData.keyAt((round * 7 + thread) % ENTRY_COUNT);
            if (round % 2 == 0) {
                map.put(key, round % 3 == 0 ? null : Int2ObjectEntryData.valueAt(round % 11));
            } else {
                map.remove(key);
            }
        }
    }

    private static void traverse(FastutilInt2ObjectConcurrentHashMap<@Nullable String> map) {
        final Set<Integer> universe = new HashSet<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            universe.add(Integer.valueOf(Int2ObjectEntryData.keyAt(index)));
        }
        for (int round = 0; round < TRAVERSAL_ROUNDS; round++) {
            for (final Integer key : map.keySet()) {
                assertTrue(universe.contains(key), "a key outside the written ones: " + key);
            }
            for (final @Nullable String value : map.values()) {
                StoredNullGuard.check(value);
            }
            final ObjectIterator<Int2ObjectMap.Entry<@Nullable String>> fast =
                    map.int2ObjectEntrySet().fastIterator();
            while (fast.hasNext()) {
                final Int2ObjectMap.Entry<@Nullable String> entry = fast.next();
                assertTrue(universe.contains(Integer.valueOf(entry.getIntKey())));
                StoredNullGuard.check(entry.getValue());
            }
            callTheOtherViewMethods(map);
        }
    }

    private static void callTheOtherViewMethods(FastutilInt2ObjectConcurrentHashMap<@Nullable String> map) {
        consume(map.keySet().hashCode());
        consume(map.values().hashCode());
        consume(map.int2ObjectEntrySet().hashCode());
        assertTrue(map.keySet().toString().startsWith("{"));
        assertTrue(map.values().toString().startsWith("{"));
        assertTrue(map.int2ObjectEntrySet().toString().startsWith("{"));
        assertTrue(map.keySet().stream().count() >= 0);
        assertTrue(map.values().stream().count() >= 0);
        assertTrue(map.entrySet().stream().count() >= 0);
        map.values().spliterator().forEachRemaining(value -> StoredNullGuard.check(value));
        map.keySet().spliterator().forEachRemaining(key -> assertNotNull(key));
        consume(map.toString().length());
        consume(map.hashCode());
    }

    /**
     * Takes a result that the test only needs to have been computed without an exception.
     */
    private static void consume(int ignored) {
        assertNotNull(Integer.valueOf(ignored));
    }
}
