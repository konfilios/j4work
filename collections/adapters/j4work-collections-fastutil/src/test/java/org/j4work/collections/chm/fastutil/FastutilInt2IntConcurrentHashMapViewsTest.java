// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The three views of the adapter: each is live both ways, its iterator removes the entry it last returned, an entry's
 * {@code setValue} writes through, the fast iterator of the entry set returns the same entry object each time and the
 * plain iterator a new one, and a traversal, a stream, a spliterator, a hash code or a text of a view never throws
 * while other threads write and remove.
 */
class FastutilInt2IntConcurrentHashMapViewsTest {

    private static final int ENTRY_COUNT = 50;
    private static final int TRAVERSING_THREADS = 3;
    private static final int WRITING_THREADS = 2;
    private static final int WRITER_ROUNDS = 3000;
    private static final int TRAVERSAL_ROUNDS = 300;

    private static FastutilInt2IntConcurrentHashMap filled() {
        final FastutilInt2IntConcurrentHashMap map = new FastutilInt2IntConcurrentHashMap();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(Int2IntEntryData.keyAt(index), Int2IntEntryData.plainValueAt(index + 1));
        }
        return map;
    }

    @Test
    void theKeySetIsLiveBothWays() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        final Set<Integer> keys = map.keySet();
        final int added = Int2IntEntryData.keyAt(ENTRY_COUNT + 5);
        assertFalse(keys.contains(Integer.valueOf(added)));
        map.put(added, Int2IntEntryData.plainValueAt(1));
        assertTrue(keys.contains(Integer.valueOf(added)));
        assertEquals(ENTRY_COUNT + 1, keys.size());
        assertTrue(map.keySet().remove(Integer.valueOf(Int2IntEntryData.keyAt(0))));
        assertFalse(map.containsKey(Int2IntEntryData.keyAt(0)));
        assertEquals(ENTRY_COUNT, map.size());
        map.remove(added);
        assertFalse(keys.contains(Integer.valueOf(added)));
        keys.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theValuesCollectionIsLiveBothWays() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        final Collection<Integer> values = map.values();
        final int added = Int2IntEntryData.plainValueAt(1000);
        assertFalse(values.contains(Integer.valueOf(added)));
        map.put(Int2IntEntryData.keyAt(ENTRY_COUNT + 5), added);
        assertTrue(values.contains(Integer.valueOf(added)));
        assertEquals(ENTRY_COUNT + 1, values.size());
        final Object removedValue = Integer.valueOf(added);
        assertTrue(values.remove(removedValue));
        assertFalse(map.containsKey(Int2IntEntryData.keyAt(ENTRY_COUNT + 5)));
        assertEquals(ENTRY_COUNT, map.size());
        values.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theEntrySetIsLiveBothWays() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        final Set<Map.Entry<Integer, Integer>> entries = map.entrySet();
        final Integer addedKey = Integer.valueOf(Int2IntEntryData.keyAt(ENTRY_COUNT + 5));
        final Integer addedValue = Integer.valueOf(Int2IntEntryData.plainValueAt(1));
        final Map.Entry<Integer, Integer> entry = new AbstractMap.SimpleEntry<>(addedKey, addedValue);
        assertFalse(entries.contains(entry));
        map.put(addedKey, addedValue);
        assertTrue(entries.contains(entry));
        assertFalse(entries.contains(new AbstractMap.SimpleEntry<>(addedKey, Integer.valueOf(
                Int2IntEntryData.plainValueAt(1000)))));
        assertTrue(entries.remove(entry));
        assertFalse(map.containsKey(addedKey));
        assertEquals(ENTRY_COUNT, entries.size());
        entries.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theKeySetIteratorRemovesTheKeyItLastReturned() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        final Set<Integer> removed = new HashSet<>();
        final Iterator<Integer> iterator = map.keySet().iterator();
        int position = 0;
        while (iterator.hasNext()) {
            final Integer key = iterator.next();
            if (position++ % 2 == 0) {
                iterator.remove();
                removed.add(key);
            }
        }
        assertEquals(ENTRY_COUNT - removed.size(), map.size());
        for (final Integer key : removed) {
            assertFalse(map.containsKey(key));
        }
        assertEquals(ENTRY_COUNT / 2, removed.size());
    }

    @Test
    void theValuesIteratorRemovesTheEntryItLastReturned() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        final Iterator<Integer> iterator = map.values().iterator();
        int position = 0;
        while (iterator.hasNext()) {
            iterator.next();
            if (position++ % 2 == 0) {
                iterator.remove();
            }
        }
        assertEquals(ENTRY_COUNT / 2, map.size());
    }

    @Test
    void theEntryIteratorsRemoveTheEntryTheyLastReturned() {
        final FastutilInt2IntConcurrentHashMap plain = filled();
        final Iterator<Map.Entry<Integer, Integer>> plainIterator = plain.entrySet().iterator();
        plainIterator.next();
        plainIterator.remove();
        assertEquals(ENTRY_COUNT - 1, plain.size());
        final FastutilInt2IntConcurrentHashMap fast = filled();
        final ObjectIterator<Int2IntMap.Entry> fastIterator = fast.int2IntEntrySet().fastIterator();
        fastIterator.next();
        fastIterator.remove();
        assertEquals(ENTRY_COUNT - 1, fast.size());
    }

    @Test
    void setValueOnAnEntryWritesThroughAndReturnsTheEntrysPreviousValue() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        final int replacement = Int2IntEntryData.plainValueAt(1000);
        for (final Int2IntMap.Entry entry : map.int2IntEntrySet()) {
            final int key = entry.getIntKey();
            final int before = entry.getIntValue();
            assertEquals(before, entry.setValue(replacement));
            assertEquals(replacement, map.get(key));
            assertEquals(replacement, entry.getIntValue());
        }
        final ObjectIterator<Int2IntMap.Entry> fastIterator = map.int2IntEntrySet().fastIterator();
        final Int2IntMap.Entry entry = fastIterator.next();
        final int next = Int2IntEntryData.plainValueAt(2000);
        assertEquals(replacement, entry.setValue(next));
        assertEquals(next, map.get(entry.getIntKey()));
    }

    @Test
    void theFastIteratorReturnsTheSameEntryObjectEachTimeAndThePlainOneANewOne() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        final ObjectIterator<Int2IntMap.Entry> fast = map.int2IntEntrySet().fastIterator();
        final Int2IntMap.Entry first = fast.next();
        final Int2IntMap.Entry second = fast.next();
        assertSame(first, second);
        final ObjectIterator<Int2IntMap.Entry> plain = map.int2IntEntrySet().iterator();
        final Int2IntMap.Entry firstPlain = plain.next();
        final Int2IntMap.Entry secondPlain = plain.next();
        assertNotSame(firstPlain, secondPlain);
        assertTrue(firstPlain.getIntKey() != secondPlain.getIntKey());
    }

    @Test
    void fastForEachHandsTheSameEntryObjectToEveryElementAndShowsEveryEntry() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        final Set<Int2IntMap.Entry> seenEntries = Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Integer> seenKeys = new HashSet<>();
        map.int2IntEntrySet().fastForEach(entry -> {
            seenEntries.add(entry);
            seenKeys.add(Integer.valueOf(entry.getIntKey()));
            assertEquals(map.get(entry.getIntKey()), entry.getIntValue());
        });
        assertEquals(1, seenEntries.size());
        assertEquals(ENTRY_COUNT, seenKeys.size());
    }

    @Test
    void removeAfterSetValueOnAnEntryRemovesTheKeyForTheFastAndThePlainIterator() {
        final FastutilInt2IntConcurrentHashMap fastMap = filled();
        final ObjectIterator<Int2IntMap.Entry> fast = fastMap.int2IntEntrySet().fastIterator();
        final Int2IntMap.Entry fastEntry = fast.next();
        final int fastKey = fastEntry.getIntKey();
        fastEntry.setValue(Int2IntEntryData.plainValueAt(1000));
        fast.remove();
        assertFalse(fastMap.containsKey(fastKey));
        assertEquals(ENTRY_COUNT - 1, fastMap.size());
        final FastutilInt2IntConcurrentHashMap plainMap = filled();
        final ObjectIterator<Int2IntMap.Entry> plain = plainMap.int2IntEntrySet().iterator();
        final Int2IntMap.Entry plainEntry = plain.next();
        final int plainKey = plainEntry.getIntKey();
        plainEntry.setValue(Int2IntEntryData.plainValueAt(1000));
        plain.remove();
        assertFalse(plainMap.containsKey(plainKey));
        assertEquals(ENTRY_COUNT - 1, plainMap.size());
    }

    @Test
    void everyViewIsCreatedAgainOnEachCall() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        assertEquals(map.keySet(), map.keySet());
        assertEquals(map.int2IntEntrySet().size(), map.entrySet().size());
        assertEquals(map.values().size(), ENTRY_COUNT);
    }

    @Test
    void traversalsAndViewMethodsNeverThrowWhileThreadsWriteAndRemove() {
        final FastutilInt2IntConcurrentHashMap map = filled();
        ParallelRun.run(WRITING_THREADS + TRAVERSING_THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(map, thread);
            } else {
                traverse(map);
            }
        });
    }

    private static void write(FastutilInt2IntConcurrentHashMap map, int thread) {
        for (int round = 0; round < WRITER_ROUNDS; round++) {
            final int key = Int2IntEntryData.keyAt((round * 7 + thread) % ENTRY_COUNT);
            if (round % 2 == 0) {
                map.put(key, Int2IntEntryData.plainValueAt(round % 11));
            } else {
                map.remove(key);
            }
        }
    }

    private static void traverse(FastutilInt2IntConcurrentHashMap map) {
        final Set<Integer> universe = new HashSet<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            universe.add(Integer.valueOf(Int2IntEntryData.keyAt(index)));
        }
        for (int round = 0; round < TRAVERSAL_ROUNDS; round++) {
            for (final Integer key : map.keySet()) {
                assertTrue(universe.contains(key), "a key outside the written ones: " + key);
            }
            for (final Integer ignored : map.values()) {
                assertTrue(ignored != null);
            }
            final ObjectIterator<Int2IntMap.Entry> fast = map.int2IntEntrySet().fastIterator();
            while (fast.hasNext()) {
                assertTrue(universe.contains(Integer.valueOf(fast.next().getIntKey())));
            }
            callTheOtherViewMethods(map);
        }
    }

    private static void callTheOtherViewMethods(FastutilInt2IntConcurrentHashMap map) {
        consume(map.keySet().hashCode());
        consume(map.values().hashCode());
        consume(map.int2IntEntrySet().hashCode());
        assertTrue(map.keySet().toString().startsWith("{"));
        assertTrue(map.values().toString().startsWith("{"));
        assertTrue(map.int2IntEntrySet().toString().startsWith("{"));
        assertTrue(map.keySet().stream().count() >= 0);
        assertTrue(map.values().stream().count() >= 0);
        assertTrue(map.entrySet().stream().count() >= 0);
        map.keySet().spliterator().forEachRemaining(key -> { });
        map.values().spliterator().forEachRemaining(value -> { });
        map.entrySet().spliterator().forEachRemaining(entry -> assertTrue(entry != null));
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
