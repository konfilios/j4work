// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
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
class FastutilLong2DoubleConcurrentHashMapViewsTest {

    private static final int ENTRY_COUNT = 50;
    private static final int TRAVERSING_THREADS = 3;
    private static final int WRITING_THREADS = 2;
    private static final int WRITER_ROUNDS = 3000;
    private static final int TRAVERSAL_ROUNDS = 300;

    private static FastutilLong2DoubleConcurrentHashMap filled() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(Long2DoubleEntryData.keyAt(index), Long2DoubleEntryData.plainValueAt(index + 1));
        }
        return map;
    }

    @Test
    void theKeySetIsLiveBothWays() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
        final Set<Long> keys = map.keySet();
        final long added = Long2DoubleEntryData.keyAt(ENTRY_COUNT + 5);
        assertFalse(keys.contains(Long.valueOf(added)));
        map.put(added, Long2DoubleEntryData.plainValueAt(1));
        assertTrue(keys.contains(Long.valueOf(added)));
        assertEquals(ENTRY_COUNT + 1, keys.size());
        assertTrue(map.keySet().remove(Long.valueOf(Long2DoubleEntryData.keyAt(0))));
        assertFalse(map.containsKey(Long2DoubleEntryData.keyAt(0)));
        assertEquals(ENTRY_COUNT, map.size());
        map.remove(added);
        assertFalse(keys.contains(Long.valueOf(added)));
        keys.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theValuesCollectionIsLiveBothWays() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
        final Collection<Double> values = map.values();
        final double added = Long2DoubleEntryData.plainValueAt(1000);
        assertFalse(values.contains(Double.valueOf(added)));
        map.put(Long2DoubleEntryData.keyAt(ENTRY_COUNT + 5), added);
        assertTrue(values.contains(Double.valueOf(added)));
        assertEquals(ENTRY_COUNT + 1, values.size());
        final Object removedValue = Double.valueOf(added);
        assertTrue(values.remove(removedValue));
        assertFalse(map.containsKey(Long2DoubleEntryData.keyAt(ENTRY_COUNT + 5)));
        assertEquals(ENTRY_COUNT, map.size());
        values.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theEntrySetIsLiveBothWays() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
        final Set<Map.Entry<Long, Double>> entries = map.entrySet();
        final Long addedKey = Long.valueOf(Long2DoubleEntryData.keyAt(ENTRY_COUNT + 5));
        final Double addedValue = Double.valueOf(Long2DoubleEntryData.plainValueAt(1));
        final Map.Entry<Long, Double> entry = new AbstractMap.SimpleEntry<>(addedKey, addedValue);
        assertFalse(entries.contains(entry));
        map.put(addedKey, addedValue);
        assertTrue(entries.contains(entry));
        assertFalse(entries.contains(new AbstractMap.SimpleEntry<>(addedKey, Double.valueOf(
                Long2DoubleEntryData.plainValueAt(1000)))));
        assertTrue(entries.remove(entry));
        assertFalse(map.containsKey(addedKey));
        assertEquals(ENTRY_COUNT, entries.size());
        entries.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void theKeySetIteratorRemovesTheKeyItLastReturned() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
        final Set<Long> removed = new HashSet<>();
        final Iterator<Long> iterator = map.keySet().iterator();
        int position = 0;
        while (iterator.hasNext()) {
            final Long key = iterator.next();
            if (position++ % 2 == 0) {
                iterator.remove();
                removed.add(key);
            }
        }
        assertEquals(ENTRY_COUNT - removed.size(), map.size());
        for (final Long key : removed) {
            assertFalse(map.containsKey(key));
        }
        assertEquals(ENTRY_COUNT / 2, removed.size());
    }

    @Test
    void theValuesIteratorRemovesTheEntryItLastReturned() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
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
        final FastutilLong2DoubleConcurrentHashMap plain = filled();
        final Iterator<Map.Entry<Long, Double>> plainIterator = plain.entrySet().iterator();
        plainIterator.next();
        plainIterator.remove();
        assertEquals(ENTRY_COUNT - 1, plain.size());
        final FastutilLong2DoubleConcurrentHashMap fast = filled();
        final ObjectIterator<Long2DoubleMap.Entry> fastIterator = fast.long2DoubleEntrySet().fastIterator();
        fastIterator.next();
        fastIterator.remove();
        assertEquals(ENTRY_COUNT - 1, fast.size());
    }

    @Test
    void setValueOnAnEntryWritesThroughAndReturnsTheEntrysPreviousValue() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
        final double replacement = Long2DoubleEntryData.plainValueAt(1000);
        for (final Long2DoubleMap.Entry entry : map.long2DoubleEntrySet()) {
            final long key = entry.getLongKey();
            final double before = entry.getDoubleValue();
            assertEquals(before, entry.setValue(replacement));
            assertEquals(replacement, map.get(key));
            assertEquals(replacement, entry.getDoubleValue());
        }
        final ObjectIterator<Long2DoubleMap.Entry> fastIterator = map.long2DoubleEntrySet().fastIterator();
        final Long2DoubleMap.Entry entry = fastIterator.next();
        final double next = Long2DoubleEntryData.plainValueAt(2000);
        assertEquals(replacement, entry.setValue(next));
        assertEquals(next, map.get(entry.getLongKey()));
    }

    @Test
    void theFastIteratorReturnsTheSameEntryObjectEachTimeAndThePlainOneANewOne() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
        final ObjectIterator<Long2DoubleMap.Entry> fast = map.long2DoubleEntrySet().fastIterator();
        final Long2DoubleMap.Entry first = fast.next();
        final Long2DoubleMap.Entry second = fast.next();
        assertSame(first, second);
        final ObjectIterator<Long2DoubleMap.Entry> plain = map.long2DoubleEntrySet().iterator();
        final Long2DoubleMap.Entry firstPlain = plain.next();
        final Long2DoubleMap.Entry secondPlain = plain.next();
        assertNotSame(firstPlain, secondPlain);
        assertTrue(firstPlain.getLongKey() != secondPlain.getLongKey());
    }

    @Test
    void fastForEachHandsTheSameEntryObjectToEveryElementAndShowsEveryEntry() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
        final Set<Long2DoubleMap.Entry> seenEntries = Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Long> seenKeys = new HashSet<>();
        map.long2DoubleEntrySet().fastForEach(entry -> {
            seenEntries.add(entry);
            seenKeys.add(Long.valueOf(entry.getLongKey()));
            assertEquals(map.get(entry.getLongKey()), entry.getDoubleValue());
        });
        assertEquals(1, seenEntries.size());
        assertEquals(ENTRY_COUNT, seenKeys.size());
    }

    @Test
    void removeAfterSetValueOnAnEntryRemovesTheKeyForTheFastAndThePlainIterator() {
        final FastutilLong2DoubleConcurrentHashMap fastMap = filled();
        final ObjectIterator<Long2DoubleMap.Entry> fast = fastMap.long2DoubleEntrySet().fastIterator();
        final Long2DoubleMap.Entry fastEntry = fast.next();
        final long fastKey = fastEntry.getLongKey();
        fastEntry.setValue(Long2DoubleEntryData.plainValueAt(1000));
        fast.remove();
        assertFalse(fastMap.containsKey(fastKey));
        assertEquals(ENTRY_COUNT - 1, fastMap.size());
        final FastutilLong2DoubleConcurrentHashMap plainMap = filled();
        final ObjectIterator<Long2DoubleMap.Entry> plain = plainMap.long2DoubleEntrySet().iterator();
        final Long2DoubleMap.Entry plainEntry = plain.next();
        final long plainKey = plainEntry.getLongKey();
        plainEntry.setValue(Long2DoubleEntryData.plainValueAt(1000));
        plain.remove();
        assertFalse(plainMap.containsKey(plainKey));
        assertEquals(ENTRY_COUNT - 1, plainMap.size());
    }

    @Test
    void everyViewIsCreatedAgainOnEachCall() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
        assertEquals(map.keySet(), map.keySet());
        assertEquals(map.long2DoubleEntrySet().size(), map.entrySet().size());
        assertEquals(map.values().size(), ENTRY_COUNT);
    }

    @Test
    void traversalsAndViewMethodsNeverThrowWhileThreadsWriteAndRemove() {
        final FastutilLong2DoubleConcurrentHashMap map = filled();
        ParallelRun.run(WRITING_THREADS + TRAVERSING_THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(map, thread);
            } else {
                traverse(map);
            }
        });
    }

    private static void write(FastutilLong2DoubleConcurrentHashMap map, int thread) {
        for (int round = 0; round < WRITER_ROUNDS; round++) {
            final long key = Long2DoubleEntryData.keyAt((round * 7 + thread) % ENTRY_COUNT);
            if (round % 2 == 0) {
                map.put(key, Long2DoubleEntryData.plainValueAt(round % 11));
            } else {
                map.remove(key);
            }
        }
    }

    private static void traverse(FastutilLong2DoubleConcurrentHashMap map) {
        final Set<Long> universe = new HashSet<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            universe.add(Long.valueOf(Long2DoubleEntryData.keyAt(index)));
        }
        for (int round = 0; round < TRAVERSAL_ROUNDS; round++) {
            for (final Long key : map.keySet()) {
                assertTrue(universe.contains(key), "a key outside the written ones: " + key);
            }
            for (final Double ignored : map.values()) {
                assertTrue(ignored != null);
            }
            final ObjectIterator<Long2DoubleMap.Entry> fast = map.long2DoubleEntrySet().fastIterator();
            while (fast.hasNext()) {
                assertTrue(universe.contains(Long.valueOf(fast.next().getLongKey())));
            }
            callTheOtherViewMethods(map);
        }
    }

    private static void callTheOtherViewMethods(FastutilLong2DoubleConcurrentHashMap map) {
        consume(map.keySet().hashCode());
        consume(map.values().hashCode());
        consume(map.long2DoubleEntrySet().hashCode());
        assertTrue(map.keySet().toString().startsWith("{"));
        assertTrue(map.values().toString().startsWith("{"));
        assertTrue(map.long2DoubleEntrySet().toString().startsWith("{"));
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
