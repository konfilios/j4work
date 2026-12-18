package org.j4work.collections.chm.primitive.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.j4work.collections.chm.PlatformThreads;
import org.junit.jupiter.api.Test;

/**
 * The contract of {@link LongConcurrentHashSet} as callers rely on it: {@code forEachWhile} stops where its predicate
 * says and reports whether it ran to the end; {@code removeIf} reports whether it changed anything; the callbacks of
 * a traversal run once per element; and {@code add} and {@code remove} are atomic per element under contention, so
 * the number of calls that report a change is exactly the number of elements that changed, and the final size is
 * exact.
 */
class LongConcurrentHashSetContractTest {

    private static final int THREADS = 8;
    private static final int PER_THREAD = 10_000;
    private static final long JOIN_MILLIS = 120_000L;
    private static final int ELEMENTS = 100;
    private static final int STOP_AT = 7;
    /**
     * Beyond the range of an int, so that both halves of a long take part in the hash.
     */
    private static final long BASE = 4_294_967_296L;

    private static LongConcurrentHashSet filled() {
        final LongConcurrentHashSet set = new LongConcurrentHashSet();
        for (long element = BASE; element < BASE + ELEMENTS; element++) {
            set.add(element);
        }
        return set;
    }

    @Test
    void forEachWhileStopsWhereItsPredicateSaysAndReportsWhetherItRanToTheEnd() {
        final LongConcurrentHashSet set = filled();
        final int[] calls = {0};
        assertFalse(set.forEachWhile(element -> {
            calls[0]++;
            return calls[0] < STOP_AT;
        }));
        assertEquals(STOP_AT, calls[0], "the walk stopped at the call that refused");
        calls[0] = 0;
        assertTrue(set.forEachWhile(element -> {
            calls[0]++;
            return true;
        }));
        assertEquals(ELEMENTS, calls[0], "a predicate that accepts everything sees every element once");
        assertTrue(new LongConcurrentHashSet().forEachWhile(element -> false), "an empty set runs to the end");
    }

    @Test
    void elementCountIsTheSizeAsALongForSmallSets() {
        final LongConcurrentHashSet set = new LongConcurrentHashSet();
        assertEquals(0L, set.elementCount());
        for (int element = 0; element < ELEMENTS; element++) {
            set.add(element);
            assertEquals((long) set.size(), set.elementCount(), "after adding " + element);
        }
        set.remove(0);
        assertEquals((long) set.size(), set.elementCount());
        set.clear();
        assertEquals(0L, set.elementCount());
    }

    @Test
    void forEachVisitsEachElementExactlyOnce() {
        final Set<Long> seen = new HashSet<>();
        filled().forEach(element -> assertTrue(seen.add(element), "visited twice: " + element));
        assertEquals(ELEMENTS, seen.size());
    }

    @Test
    void removeIfReportsWhetherItChangedAnythingAndRemovesExactlyWhatTheFilterAccepts() {
        final LongConcurrentHashSet set = filled();
        assertFalse(set.removeIf(element -> element < 0), "nothing matches, nothing changes");
        assertEquals(ELEMENTS, set.size());
        assertTrue(set.removeIf(element -> element % 2 == 0));
        assertEquals(ELEMENTS / 2, set.size());
        for (long element = BASE; element < BASE + ELEMENTS; element++) {
            assertEquals(element % 2 != 0, set.contains(element));
        }
        assertFalse(set.removeIf(element -> element % 2 == 0), "a second run finds nothing to remove");
        assertFalse(new LongConcurrentHashSet().removeIf(element -> true), "an empty set cannot change");
    }

    @Test
    void theBulkOperationsReportChangedOrNotAsASetDoes() {
        final LongConcurrentHashSet set = new LongConcurrentHashSet();
        assertTrue(set.addAll(new long[] {1, 2, 3}));
        assertFalse(set.addAll(new long[] {1, 2, 3}));
        assertTrue(set.addAll(new long[] {3, 4}), "one new element is a change");
        assertFalse(set.addAll(new long[0]));
        assertTrue(set.containsAll(new long[] {1, 4}));
        assertFalse(set.containsAll(new long[] {1, 5}));
        assertTrue(set.containsAll(new long[0]));
        assertFalse(set.retainAll(new long[] {1, 2, 3, 4, 5}));
        assertTrue(set.retainAll(new long[] {1, 2, 9}));
        assertEquals(2, set.size());
        assertFalse(set.removeAll(new long[] {7, 8}));
        assertTrue(set.removeAll(new long[] {7, 1}));
        assertEquals(1, set.size());
        assertTrue(set.retainAll(new long[0]));
        assertTrue(set.isEmpty());
        assertFalse(set.retainAll(new long[0]), "retaining nothing from an empty set changes nothing");
    }

    @Test
    void addFromEightThreadsOfDistinctThenOverlappingElementsLeavesExactlyTheExpectedSize()
            throws InterruptedException {
        final LongConcurrentHashSet set = new LongConcurrentHashSet();
        final AtomicInteger changes = new AtomicInteger();
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final List<Thread> threads = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            final long base = BASE + (long) thread * PER_THREAD;
            threads.add(PlatformThreads.start(() -> {
                try {
                    // the distinct elements of this thread
                    for (int offset = 0; offset < PER_THREAD; offset++) {
                        if (set.add(base + offset)) {
                            changes.incrementAndGet();
                        }
                    }
                    // then every thread adds the same overlapping elements, which are all present or being added
                    for (long element = BASE; element < BASE + THREADS * PER_THREAD; element++) {
                        if (set.add(element)) {
                            changes.incrementAndGet();
                        }
                    }
                } catch (Throwable thrown) {
                    failure.compareAndSet(null, thrown);
                }
            }));
        }
        join(threads);
        assertEquals(null, failure.get());
        assertEquals(THREADS * PER_THREAD, set.size());
        assertEquals(THREADS * PER_THREAD, changes.get(), "each element was reported as added exactly once");
        for (long element = BASE; element < BASE + THREADS * PER_THREAD; element++) {
            assertTrue(set.contains(element));
        }
    }

    @Test
    void removeFromEightThreadsReportsEachElementRemovedExactlyOnce() throws InterruptedException {
        final LongConcurrentHashSet set = new LongConcurrentHashSet();
        for (long element = BASE; element < BASE + THREADS * PER_THREAD; element++) {
            set.add(element);
        }
        final AtomicInteger changes = new AtomicInteger();
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final List<Thread> threads = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            threads.add(PlatformThreads.start(() -> {
                try {
                    for (long element = BASE; element < BASE + THREADS * PER_THREAD; element++) {
                        if (set.remove(element)) {
                            changes.incrementAndGet();
                        }
                    }
                } catch (Throwable thrown) {
                    failure.compareAndSet(null, thrown);
                }
            }));
        }
        join(threads);
        assertEquals(null, failure.get());
        assertEquals(THREADS * PER_THREAD, changes.get(), "each element was reported as removed exactly once");
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    private static void join(List<Thread> threads) throws InterruptedException {
        for (final Thread thread : threads) {
            thread.join(JOIN_MILLIS);
            assertFalse(thread.isAlive(), "a worker did not finish");
        }
    }
}
