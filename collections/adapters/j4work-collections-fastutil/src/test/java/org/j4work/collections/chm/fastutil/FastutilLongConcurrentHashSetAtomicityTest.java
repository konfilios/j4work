// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.LongPredicate;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one set and the outcome is exact: {@code add} has one winner per element and
 * {@code remove} has one winner per element, also through the boxed methods; threads that add and remove the same
 * elements leave every element present exactly when the successful adds exceed the successful removes by one; threads
 * on disjoint elements do not disturb each other; {@code removeIf} running beside writers of other elements removes
 * every element it is meant to and keeps every other; threads that remove through their iterators empty the set
 * without an exception.
 */
class FastutilLongConcurrentHashSetAtomicityTest {

    private static final int THREADS = 8;
    private static final int ELEMENT_COUNT = 100;
    private static final int ROUNDS = 200;
    private static final int OWN_ELEMENTS = 12;
    private static final int SPLIT = ELEMENT_COUNT / 2;
    private static final int REMOVING_THREADS = 4;

    private static long element(int index) {
        return Long2ObjectEntryData.keyAt(index);
    }

    private static FastutilLongConcurrentHashSet filled() {
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet();
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            set.add(element(index));
        }
        return set;
    }

    private static void assertOneWinnerPerElement(AtomicIntegerArray winners) {
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            assertEquals(1, winners.get(index), "winners of element " + index);
        }
    }

    @Test
    void addHasExactlyOneWinnerPerElement() {
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                if (set.add(element(index))) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(winners);
        assertEquals(ELEMENT_COUNT, set.size());
    }

    @Test
    void removeHasExactlyOneWinnerPerElement() {
        final FastutilLongConcurrentHashSet set = filled();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                if (set.remove(element(index))) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(winners);
        assertTrue(set.isEmpty());
    }

    @Test
    void remHasExactlyOneWinnerPerElement() {
        final FastutilLongConcurrentHashSet set = filled();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                if (set.rem(element(index))) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(winners);
    }

    @Test
    void theBoxedAddAndRemoveHaveExactlyOneWinnerPerElement() {
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet();
        final AtomicIntegerArray added = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                if (set.add(Long.valueOf(element(index)))) {
                    added.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(added);
        final AtomicIntegerArray removed = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                final Object boxed = Long.valueOf(element(index));
                if (set.remove(boxed)) {
                    removed.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(removed);
        assertTrue(set.isEmpty());
    }

    @Test
    void theSuccessfulAddsAndRemovesOfOverlappingThreadsAddUp() {
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet();
        final AtomicIntegerArray adds = new AtomicIntegerArray(ELEMENT_COUNT);
        final AtomicIntegerArray removes = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int round = 0; round < ROUNDS; round++) {
                for (int index = 0; index < ELEMENT_COUNT; index++) {
                    if ((index + round + thread) % 2 == 0) {
                        if (set.add(element(index))) {
                            adds.incrementAndGet(index);
                        }
                    } else if (set.remove(element(index))) {
                        removes.incrementAndGet(index);
                    }
                }
            }
        });
        int present = 0;
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            final int balance = adds.get(index) - removes.get(index);
            assertEquals(set.contains(element(index)) ? 1 : 0, balance, "balance of element " + index);
            present += balance;
        }
        assertEquals(present, set.size());
    }

    @Test
    void threadsOnDisjointElementsDoNotDisturbEachOther() {
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet();
        ParallelRun.run(THREADS, thread -> {
            for (int own = 0; own < OWN_ELEMENTS; own++) {
                assertTrue(set.add(element(thread * OWN_ELEMENTS + own)));
            }
            for (int own = 1; own < OWN_ELEMENTS; own += 2) {
                assertTrue(set.remove(element(thread * OWN_ELEMENTS + own)));
            }
        });
        final LongOpenHashSet expected = new LongOpenHashSet();
        for (int thread = 0; thread < THREADS; thread++) {
            for (int own = 0; own < OWN_ELEMENTS; own += 2) {
                expected.add(element(thread * OWN_ELEMENTS + own));
            }
        }
        assertEquals(expected, set);
    }

    @Test
    void removeIfBesideWritersOfOtherElementsRemovesEveryMatchAndKeepsTheRest() {
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet();
        final Set<Long> doomed = new HashSet<>();
        final LongOpenHashSet expected = new LongOpenHashSet();
        for (int index = 0; index < SPLIT; index++) {
            set.add(element(index));
            if (index % 2 == 0) {
                doomed.add(Long.valueOf(element(index)));
            } else {
                expected.add(element(index));
            }
        }
        for (int index = SPLIT; index < ELEMENT_COUNT; index++) {
            expected.add(element(index));
        }
        final LongPredicate isDoomed = given -> doomed.contains(Long.valueOf(given));
        ParallelRun.run(THREADS, thread -> {
            if (thread < REMOVING_THREADS) {
                set.removeIf(isDoomed);
            } else {
                for (int index = SPLIT; index < ELEMENT_COUNT; index++) {
                    set.add(element(index));
                }
            }
        });
        assertEquals(expected, set);
    }

    @Test
    void threadsThatRemoveThroughTheirIteratorsEmptyTheSetWithoutAnException() {
        final FastutilLongConcurrentHashSet set = filled();
        ParallelRun.run(THREADS, thread -> {
            final LongIterator iterator = set.iterator();
            while (iterator.hasNext()) {
                iterator.nextLong();
                iterator.remove();
            }
        });
        assertTrue(set.isEmpty());
        assertFalse(set.iterator().hasNext());
    }
}
