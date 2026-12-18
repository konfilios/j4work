package org.j4work.collections.chm.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/**
 * The three iterator operations of {@link AbstractConcurrentHashMap}, on a minimal subclass: each returns every entry
 * of a quiet map exactly once, refuses {@code remove()}, hands out entries that are immutable snapshots, finishes
 * across a resize with every entry that was present throughout, and never throws under concurrent writes.
 */
class MapIteratorOperationsTest {

    private static final int QUIET_ENTRIES = 5_000;
    private static final int VALUE_FACTOR = 3;
    private static final int STABLE_ENTRIES = 1_000;
    private static final int CHURN_RANGE = 1_000;
    private static final int CHURN_OFFSET = 1_000_000;
    private static final int GROWTH_ENTRIES = 100_000;
    private static final int ROUNDS = 300;

    /**
     * A subclass that adds nothing: the base is abstract, and this test is in its package, so it reaches the protected
     * operations directly.
     */
    static class TestMap<K, V> extends AbstractConcurrentHashMap<K, V> {
    }

    private static TestMap<Integer, Integer> filled(int entries) {
        final TestMap<Integer, Integer> map = new TestMap<>();
        for (int key = 0; key < entries; key++) {
            map.putEntry(key, key * VALUE_FACTOR, false);
        }
        return map;
    }

    private static <T> List<T> drained(Iterator<T> iterator) {
        final List<T> returned = new ArrayList<>();
        while (iterator.hasNext()) {
            returned.add(iterator.next());
        }
        return returned;
    }

    @Test
    void theKeyIteratorReturnsEveryKeyOfAQuietMapOnce() {
        final List<Integer> keys = drained(filled(QUIET_ENTRIES).newKeyIterator());

        assertEquals(QUIET_ENTRIES, keys.size());
        assertEquals(QUIET_ENTRIES, new HashSet<>(keys).size());
        for (int key = 0; key < QUIET_ENTRIES; key++) {
            assertTrue(keys.contains(key), "missing key " + key);
        }
    }

    @Test
    void theValueIteratorReturnsEveryValueOfAQuietMapOnce() {
        final List<Integer> values = drained(filled(QUIET_ENTRIES).newValueIterator());

        assertEquals(QUIET_ENTRIES, values.size());
        assertEquals(QUIET_ENTRIES, new HashSet<>(values).size());
        for (int key = 0; key < QUIET_ENTRIES; key++) {
            assertTrue(values.contains(key * VALUE_FACTOR), "missing value of key " + key);
        }
    }

    @Test
    void theEntryIteratorReturnsEveryEntryOfAQuietMapOnce() {
        final List<Map.Entry<Integer, Integer>> entries = drained(filled(QUIET_ENTRIES).newEntryIterator());

        final Set<Integer> keys = new HashSet<>();
        for (final Map.Entry<Integer, Integer> entry : entries) {
            assertEquals(entry.getKey() * VALUE_FACTOR, entry.getValue());
            assertTrue(keys.add(entry.getKey()), "key twice: " + entry.getKey());
        }
        assertEquals(QUIET_ENTRIES, keys.size());
    }

    @Test
    void anIteratorOfAnEmptyMapHasNothingAndRefusesNext() {
        final TestMap<Integer, Integer> map = new TestMap<>();

        assertFalse(map.newKeyIterator().hasNext());
        assertFalse(map.newValueIterator().hasNext());
        assertFalse(map.newEntryIterator().hasNext());
        assertThrows(NoSuchElementException.class, () -> map.newEntryIterator().next());
    }

    @Test
    void removeIsRefusedAndTheMapKeepsItsEntries() {
        final TestMap<Integer, Integer> map = filled(10);
        final List<Iterator<?>> iterators = List.of(map.newKeyIterator(), map.newValueIterator(),
                map.newEntryIterator());

        for (final Iterator<?> iterator : iterators) {
            iterator.next();
            assertThrows(UnsupportedOperationException.class, iterator::remove);
        }
        assertEquals(10, map.entryCount());
    }

    @Test
    void anEntryIsASnapshotThatAWriteDoesNotChangeAndSetValueIsRefused() {
        final TestMap<Integer, Integer> map = filled(1);
        final Map.Entry<Integer, Integer> entry = map.newEntryIterator().next();

        map.putEntry(0, 99, false);

        assertEquals(0, entry.getKey());
        assertEquals(0, entry.getValue());
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(7));
        assertEquals(99, map.findEntryValue(0));
    }

    @Test
    void aValueWrittenBeforeTheIteratorIsReadIsTheOneReturned() {
        final TestMap<Integer, Integer> map = filled(1);
        map.putEntry(0, 99, false);

        assertEquals(99, map.newEntryIterator().next().getValue());
        assertEquals(99, map.newValueIterator().next());
    }

    @Test
    void anIteratorStartedBeforeAResizeFinishesWithEveryEntryPresentThroughout() {
        final TestMap<Integer, Integer> map = filled(STABLE_ENTRIES);
        final Iterator<Map.Entry<Integer, Integer>> iterator = map.newEntryIterator();
        final Iterator<Integer> keyIterator = map.newKeyIterator();
        final Set<Integer> entryKeys = new HashSet<>();
        entryKeys.add(iterator.next().getKey());

        for (int key = STABLE_ENTRIES; key < STABLE_ENTRIES + GROWTH_ENTRIES; key++) {
            map.putEntry(key, key * VALUE_FACTOR, false);
        }
        iterator.forEachRemaining(entry -> entryKeys.add(entry.getKey()));
        final Set<Integer> keys = new HashSet<>(drained(keyIterator));

        for (int key = 0; key < STABLE_ENTRIES; key++) {
            assertTrue(entryKeys.contains(key), "the entry iterator lost key " + key);
            assertTrue(keys.contains(key), "the key iterator lost key " + key);
        }
    }

    @Test
    void underConcurrentPutsAndRemovesNoIteratorThrowsAndOnlyKeysThatWerePresentComeBack() throws InterruptedException {
        final TestMap<Integer, Integer> map = filled(STABLE_ENTRIES);
        final AtomicBoolean running = new AtomicBoolean(true);
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final Thread writer = new Thread(() -> churn(map, running, failure));
        writer.start();
        try {
            for (int round = 0; round < ROUNDS && failure.get() == null; round++) {
                checkOneRound(map);
            }
        } finally {
            running.set(false);
            writer.join();
        }
        assertNull(failure.get());
    }

    private static void churn(TestMap<Integer, Integer> map, AtomicBoolean running,
            AtomicReference<Throwable> failure) {
        try {
            int step = 0;
            while (running.get()) {
                final int key = CHURN_OFFSET + step % CHURN_RANGE;
                map.putEntry(key, key * VALUE_FACTOR, false);
                map.removeEntry(CHURN_OFFSET + (step + CHURN_RANGE / 2) % CHURN_RANGE);
                step++;
            }
        } catch (RuntimeException exception) {
            failure.set(exception);
        }
    }

    private static void checkOneRound(TestMap<Integer, Integer> map) {
        final Set<Integer> keys = new HashSet<>();
        for (final Map.Entry<Integer, Integer> entry : drained(map.newEntryIterator())) {
            assertPossibleKey(entry.getKey());
            assertEquals(entry.getKey() * VALUE_FACTOR, entry.getValue());
            keys.add(entry.getKey());
        }
        for (final Integer key : drained(map.newKeyIterator())) {
            assertPossibleKey(key);
        }
        for (final Integer value : drained(map.newValueIterator())) {
            assertEquals(0, value % VALUE_FACTOR);
        }
        for (int stable = 0; stable < STABLE_ENTRIES; stable++) {
            assertTrue(keys.contains(stable), "a key present throughout was not returned: " + stable);
        }
    }

    private static void assertPossibleKey(int key) {
        final boolean stable = key >= 0 && key < STABLE_ENTRIES;
        final boolean churned = key >= CHURN_OFFSET && key < CHURN_OFFSET + CHURN_RANGE;
        assertTrue(stable || churned, "a key that was never in the map: " + key);
    }
}
