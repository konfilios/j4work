// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.IntPredicate;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one set and the outcome is exact: {@code add} has one winner per element and
 * {@code remove} has one winner per element, also through the boxed methods; threads that add and remove the same
 * elements leave every element present exactly when the successful adds exceed the successful removes by one; threads
 * on disjoint elements do not disturb each other; {@code removeIf} running beside writers of other elements removes
 * every element it is meant to and keeps every other; threads that remove through their iterators empty the set
 * without an exception.
 */
class FastutilIntConcurrentHashSetAtomicityTest {

    private static final int THREADS = 8;
    private static final int ELEMENT_COUNT = 100;
    private static final int ROUNDS = 200;
    private static final int OWN_ELEMENTS = 12;
    private static final int SPLIT = ELEMENT_COUNT / 2;
    private static final int REMOVING_THREADS = 4;

    private static int element(int index) {
        return Int2ObjectEntryData.keyAt(index);
    }

    private static FastutilIntConcurrentHashSet filled() {
        final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet();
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
        final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet();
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
        final FastutilIntConcurrentHashSet set = filled();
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
        final FastutilIntConcurrentHashSet set = filled();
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
        final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet();
        final AtomicIntegerArray added = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                if (set.add(Integer.valueOf(element(index)))) {
                    added.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(added);
        final AtomicIntegerArray removed = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                final Object boxed = Integer.valueOf(element(index));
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
        final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet();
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
        final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet();
        ParallelRun.run(THREADS, thread -> {
            for (int own = 0; own < OWN_ELEMENTS; own++) {
                assertTrue(set.add(element(thread * OWN_ELEMENTS + own)));
            }
            for (int own = 1; own < OWN_ELEMENTS; own += 2) {
                assertTrue(set.remove(element(thread * OWN_ELEMENTS + own)));
            }
        });
        final IntOpenHashSet expected = new IntOpenHashSet();
        for (int thread = 0; thread < THREADS; thread++) {
            for (int own = 0; own < OWN_ELEMENTS; own += 2) {
                expected.add(element(thread * OWN_ELEMENTS + own));
            }
        }
        assertEquals(expected, set);
    }

    @Test
    void removeIfBesideWritersOfOtherElementsRemovesEveryMatchAndKeepsTheRest() {
        final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet();
        final Set<Integer> doomed = new HashSet<>();
        final IntOpenHashSet expected = new IntOpenHashSet();
        for (int index = 0; index < SPLIT; index++) {
            set.add(element(index));
            if (index % 2 == 0) {
                doomed.add(Integer.valueOf(element(index)));
            } else {
                expected.add(element(index));
            }
        }
        for (int index = SPLIT; index < ELEMENT_COUNT; index++) {
            expected.add(element(index));
        }
        final IntPredicate isDoomed = given -> doomed.contains(Integer.valueOf(given));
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
        final FastutilIntConcurrentHashSet set = filled();
        ParallelRun.run(THREADS, thread -> {
            final IntIterator iterator = set.iterator();
            while (iterator.hasNext()) {
                iterator.nextInt();
                iterator.remove();
            }
        });
        assertTrue(set.isEmpty());
        assertFalse(set.iterator().hasNext());
    }
}
