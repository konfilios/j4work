package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one set and the outcome is exact: {@code add} has one winner per element and
 * {@code remove} has one winner per element, the null element among them; threads that add and remove the same
 * elements leave every element present exactly when the successful adds exceed the successful removes by one; threads
 * on disjoint elements do not disturb each other; {@code addOrGet} gives every thread the one instance that won;
 * {@code removeIf} running beside writers of other elements removes every element it is meant to and keeps every other;
 * threads that remove through their iterators empty the set without an exception.
 */
class FastutilObjectConcurrentHashSetAtomicityTest {

    private static final int THREADS = 8;
    private static final int ELEMENT_COUNT = 100;
    private static final int ROUNDS = 200;
    private static final int OWN_ELEMENTS = 12;
    private static final int SPLIT = ELEMENT_COUNT / 2;
    private static final int REMOVING_THREADS = 4;
    private static final int NULL_INDEX = 3;

    /**
     * The element at the index; the one at {@code NULL_INDEX} is null.
     */
    @Nullable
    private static String element(int index) {
        return index == NULL_INDEX ? null : Int2ObjectEntryData.valueAt(index);
    }

    private static FastutilObjectConcurrentHashSet<@Nullable String> filled() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = new FastutilObjectConcurrentHashSet<>();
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
        final FastutilObjectConcurrentHashSet<@Nullable String> set = new FastutilObjectConcurrentHashSet<>();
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
        assertTrue(set.contains(null));
    }

    @Test
    void removeHasExactlyOneWinnerPerElement() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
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
        assertFalse(set.contains(null));
    }

    @Test
    void addOrGetGivesEveryThreadTheOneInstanceThatWon() {
        final FastutilObjectConcurrentHashSet<String> set = new FastutilObjectConcurrentHashSet<>();
        final AtomicReferenceArray<String> seen = new AtomicReferenceArray<>(THREADS * ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                // a new instance with the text of the element, so that the winner is the only one stored
                final String mine = new StringBuilder(Int2ObjectEntryData.valueAt(index)).toString();
                seen.set(thread * ELEMENT_COUNT + index, set.addOrGet(mine));
            }
        });
        assertEquals(ELEMENT_COUNT, set.size());
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            final String stored = set.get(Int2ObjectEntryData.valueAt(index));
            for (int thread = 0; thread < THREADS; thread++) {
                assertSame(stored, seen.get(thread * ELEMENT_COUNT + index), "element " + index);
            }
        }
    }

    @Test
    void theSuccessfulAddsAndRemovesOfOverlappingThreadsAddUp() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = new FastutilObjectConcurrentHashSet<>();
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
        final FastutilObjectConcurrentHashSet<String> set = new FastutilObjectConcurrentHashSet<>();
        ParallelRun.run(THREADS, thread -> {
            for (int own = 0; own < OWN_ELEMENTS; own++) {
                assertTrue(set.add(Int2ObjectEntryData.valueAt(thread * OWN_ELEMENTS + own)));
            }
            for (int own = 1; own < OWN_ELEMENTS; own += 2) {
                assertTrue(set.remove(Int2ObjectEntryData.valueAt(thread * OWN_ELEMENTS + own)));
            }
        });
        final ObjectOpenHashSet<String> expected = new ObjectOpenHashSet<>();
        for (int thread = 0; thread < THREADS; thread++) {
            for (int own = 0; own < OWN_ELEMENTS; own += 2) {
                expected.add(Int2ObjectEntryData.valueAt(thread * OWN_ELEMENTS + own));
            }
        }
        assertEquals(expected, set);
    }

    @Test
    void removeIfBesideWritersOfOtherElementsRemovesEveryMatchAndKeepsTheRest() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = new FastutilObjectConcurrentHashSet<>();
        final Set<@Nullable String> doomed = new HashSet<>();
        final ObjectOpenHashSet<@Nullable String> expected = new ObjectOpenHashSet<>();
        for (int index = 0; index < SPLIT; index++) {
            set.add(element(index));
            if (index % 2 == 0) {
                doomed.add(element(index));
            } else {
                expected.add(element(index));
            }
        }
        for (int index = SPLIT; index < ELEMENT_COUNT; index++) {
            expected.add(element(index));
        }
        final Predicate<@Nullable String> isDoomed = given -> doomed.contains(given);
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
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        ParallelRun.run(THREADS, thread -> {
            final ObjectIterator<@Nullable String> iterator = set.iterator();
            while (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        });
        assertTrue(set.isEmpty());
        assertFalse(set.iterator().hasNext());
    }
}
