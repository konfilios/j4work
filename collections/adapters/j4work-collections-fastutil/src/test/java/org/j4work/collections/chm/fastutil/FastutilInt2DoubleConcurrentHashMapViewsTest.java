// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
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
class FastutilInt2DoubleConcurrentHashMapViewsTest {

    private static final int ENTRY_COUNT = 50;
    private static final int TRAVERSING_THREADS = 3;
    private static final int WRITING_THREADS = 2;
    private static final int WRITER_ROUNDS = 3000;
    private static final int TRAVERSAL_ROUNDS = 300;

    private static FastutilInt2DoubleConcurrentHashMap filled() {
        final FastutilInt2DoubleConcurrentHashMap map = new FastutilInt2DoubleConcurrentHashMap();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(Int2DoubleEntryData.keyAt(index), Int2DoubleEntryData.plainValueAt(index + 1));
        }
        return map;
    }

    @Test
    void theKeySetIsLiveBothWays() {
        final FastutilInt2DoubleConcurrentHashMap map = filled();
        final Set<Integer> keys = map.keySet();
        final int added = Int2DoubleEntryData.keyAt(ENTRY_COUNT + 5);
        assertFalse(keys.contains(Integer.valueOf(added)));
        map.put(added, Int2DoubleEntryData.plainValueAt(1));
        assertTrue(keys.contains(Integer.valueOf(added)));
        assertEquals(ENTRY_COUNT + 1, keys.size());
        assertTrue(map.keySet().remove(Integer.valueOf(Int2DoubleEntryData.keyAt(0))));
        assertFalse(map.containsKey(Int2DoubleEntryData.keyAt(0)));
        assertEquals(ENTRY_COUNT, map.size());
        map.remove(added);
        assertFalse(keys.contains(Integer.valueOf(added)));
        keys.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theValuesCollectionIsLiveBothWays() {
        final FastutilInt2DoubleConcurrentHashMap map = filled();
        final Collection<Double> values = map.values();
        final double added = Int2DoubleEntryData.plainValueAt(1000);
        assertFalse(values.contains(Double.valueOf(added)));
        map.put(Int2DoubleEntryData.keyAt(ENTRY_COUNT + 5), added);
        assertTrue(values.contains(Double.valueOf(added)));
        assertEquals(ENTRY_COUNT + 1, values.size());
        final Object removedValue = Double.valueOf(added);
        assertTrue(values.remove(removedValue));
        assertFalse(map.containsKey(Int2DoubleEntryData.keyAt(ENTRY_COUNT + 5)));
        assertEquals(ENTRY_COUNT, map.size());
        values.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theEntrySetIsLiveBothWays() {
        final FastutilInt2DoubleConcurrentHashMap map = filled();
        final Set<Map.Entry<Integer, Double>> entries = map.entrySet();
        final Integer addedKey = Integer.valueOf(Int2DoubleEntryData.keyAt(ENTRY_COUNT + 5));
        final Double addedValue = Double.valueOf(Int2DoubleEntryData.plainValueAt(1));
        final Map.Entry<Integer, Double> entry = new AbstractMap.SimpleEntry<>(addedKey, addedValue);
        assertFalse(entries.contains(entry));
        map.put(addedKey, addedValue);
        assertTrue(entries.contains(entry));
        assertFalse(entries.contains(new AbstractMap.SimpleEntry<>(addedKey, Double.valueOf(
                Int2DoubleEntryData.plainValueAt(1000)))));
        assertTrue(entries.remove(entry));
        assertFalse(map.containsKey(addedKey));
        assertEquals(ENTRY_COUNT, entries.size());
        entries.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theKeySetIteratorRemovesTheKeyItLastReturned() {
        final FastutilInt2DoubleConcurrentHashMap map = filled();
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
        final FastutilInt2DoubleConcurrentHashMap map = filled();
        final Iterator<Double> iterator = map.values().iterator();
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
        final FastutilInt2DoubleConcurrentHashMap plain = filled();
        final Iterator<Map.Entry<Integer, Double>> plainIterator = plain.entrySet().iterator();
        plainIterator.next();
        plainIterator.remove();
        assertEquals(ENTRY_COUNT - 1, plain.size());
        final FastutilInt2DoubleConcurrentHashMap fast = filled();
        final ObjectIterator<Int2DoubleMap.Entry> fastIterator = fast.int2DoubleEntrySet().fastIterator();
        fastIterator.next();
        fastIterator.remove();
        assertEquals(ENTRY_COUNT - 1, fast.size());
    }

    @Test
    void setValueOnAnEntryWritesThroughAndReturnsTheEntrysPreviousValue() {
        final FastutilInt2DoubleConcurrentHashMap map = filled();
        final double replacement = Int2DoubleEntryData.plainValueAt(1000);
        for (final Int2DoubleMap.Entry entry : map.int2DoubleEntrySet()) {
            final int key = entry.getIntKey();
            final double before = entry.getDoubleValue();
            assertEquals(before, entry.setValue(replacement));
            assertEquals(replacement, map.get(key));
            assertEquals(replacement, entry.getDoubleValue());
        }
        final ObjectIterator<Int2DoubleMap.Entry> fastIterator = map.int2DoubleEntrySet().fastIterator();
        final Int2DoubleMap.Entry entry = fastIterator.next();
        final double next = Int2DoubleEntryData.plainValueAt(2000);
        assertEquals(replacement, entry.setValue(next));
        assertEquals(next, map.get(entry.getIntKey()));
    }

    @Test
    void theFastIteratorReturnsTheSameEntryObjectEachTimeAndThePlainOneANewOne() {
        final FastutilInt2DoubleConcurrentHashMap map = filled();
        final ObjectIterator<Int2DoubleMap.Entry> fast = map.int2DoubleEntrySet().fastIterator();
        final Int2DoubleMap.Entry first = fast.next();
        final Int2DoubleMap.Entry second = fast.next();
        assertSame(first, second);
        final ObjectIterator<Int2DoubleMap.Entry> plain = map.int2DoubleEntrySet().iterator();
        final Int2DoubleMap.Entry firstPlain = plain.next();
        final Int2DoubleMap.Entry secondPlain = plain.next();
        assertNotSame(firstPlain, secondPlain);
        assertTrue(firstPlain.getIntKey() != secondPlain.getIntKey());
    }

    @Test
    void fastForEachHandsTheSameEntryObjectToEveryElementAndShowsEveryEntry() {
        final FastutilInt2DoubleConcurrentHashMap map = filled();
        final Set<Int2DoubleMap.Entry> seenEntries = Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Integer> seenKeys = new HashSet<>();
        map.int2DoubleEntrySet().fastForEach(entry -> {
            seenEntries.add(entry);
            seenKeys.add(Integer.valueOf(entry.getIntKey()));
            assertEquals(map.get(entry.getIntKey()), entry.getDoubleValue());
        });
        assertEquals(1, seenEntries.size());
        assertEquals(ENTRY_COUNT, seenKeys.size());
    }

    @Test
    void removeAfterSetValueOnAnEntryRemovesTheKeyForTheFastAndThePlainIterator() {
        final FastutilInt2DoubleConcurrentHashMap fastMap = filled();
        final ObjectIterator<Int2DoubleMap.Entry> fast = fastMap.int2DoubleEntrySet().fastIterator();
        final Int2DoubleMap.Entry fastEntry = fast.next();
        final int fastKey = fastEntry.getIntKey();
        fastEntry.setValue(Int2DoubleEntryData.plainValueAt(1000));
        fast.remove();
        assertFalse(fastMap.containsKey(fastKey));
        assertEquals(ENTRY_COUNT - 1, fastMap.size());
        final FastutilInt2DoubleConcurrentHashMap plainMap = filled();
        final ObjectIterator<Int2DoubleMap.Entry> plain = plainMap.int2DoubleEntrySet().iterator();
        final Int2DoubleMap.Entry plainEntry = plain.next();
        final int plainKey = plainEntry.getIntKey();
        plainEntry.setValue(Int2DoubleEntryData.plainValueAt(1000));
        plain.remove();
        assertFalse(plainMap.containsKey(plainKey));
        assertEquals(ENTRY_COUNT - 1, plainMap.size());
    }

    @Test
    void everyViewIsCreatedAgainOnEachCall() {
        final FastutilInt2DoubleConcurrentHashMap map = filled();
        assertEquals(map.keySet(), map.keySet());
        assertEquals(map.int2DoubleEntrySet().size(), map.entrySet().size());
        assertEquals(map.values().size(), ENTRY_COUNT);
    }

    @Test
    void traversalsAndViewMethodsNeverThrowWhileThreadsWriteAndRemove() {
        final FastutilInt2DoubleConcurrentHashMap map = filled();
        ParallelRun.run(WRITING_THREADS + TRAVERSING_THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(map, thread);
            } else {
                traverse(map);
            }
        });
    }

    private static void write(FastutilInt2DoubleConcurrentHashMap map, int thread) {
        for (int round = 0; round < WRITER_ROUNDS; round++) {
            final int key = Int2DoubleEntryData.keyAt((round * 7 + thread) % ENTRY_COUNT);
            if (round % 2 == 0) {
                map.put(key, Int2DoubleEntryData.plainValueAt(round % 11));
            } else {
                map.remove(key);
            }
        }
    }

    private static void traverse(FastutilInt2DoubleConcurrentHashMap map) {
        final Set<Integer> universe = new HashSet<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            universe.add(Integer.valueOf(Int2DoubleEntryData.keyAt(index)));
        }
        for (int round = 0; round < TRAVERSAL_ROUNDS; round++) {
            for (final Integer key : map.keySet()) {
                assertTrue(universe.contains(key), "a key outside the written ones: " + key);
            }
            for (final Double ignored : map.values()) {
                assertTrue(ignored != null);
            }
            final ObjectIterator<Int2DoubleMap.Entry> fast = map.int2DoubleEntrySet().fastIterator();
            while (fast.hasNext()) {
                assertTrue(universe.contains(Integer.valueOf(fast.next().getIntKey())));
            }
            callTheOtherViewMethods(map);
        }
    }

    private static void callTheOtherViewMethods(FastutilInt2DoubleConcurrentHashMap map) {
        consume(map.keySet().hashCode());
        consume(map.values().hashCode());
        consume(map.int2DoubleEntrySet().hashCode());
        assertTrue(map.keySet().toString().startsWith("{"));
        assertTrue(map.values().toString().startsWith("{"));
        assertTrue(map.int2DoubleEntrySet().toString().startsWith("{"));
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
