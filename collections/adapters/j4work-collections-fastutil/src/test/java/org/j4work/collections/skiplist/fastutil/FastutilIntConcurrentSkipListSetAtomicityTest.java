// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.IntConsumer;
import org.j4work.collections.chm.fastutil.ParallelRun;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one set and the outcome is exact: {@code add}, {@code remove}, {@code rem} and the
 * boxed methods have one winner per element. Iterators and views that run beside writers never throw, also the whole
 * traversals of a view that shrinks meanwhile.
 */
class FastutilIntConcurrentSkipListSetAtomicityTest {

    private static final int THREADS = 8;
    private static final int ELEMENT_COUNT = 200;
    private static final int WRITING_THREADS = 4;
    private static final int ROUNDS = 300;
    private static final int VIEW_START = 20;
    private static final int VIEW_END = 180;

    private static FastutilIntConcurrentSkipListSet filled() {
        final FastutilIntConcurrentSkipListSet set = new FastutilIntConcurrentSkipListSet();
        fill(set);
        return set;
    }

    private static void fill(FastutilIntConcurrentSkipListSet set) {
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            set.add((int) index);
        }
    }

    private static void assertOneWinnerPerElement(AtomicIntegerArray winners) {
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            assertEquals(1, winners.get(index), "winners of element " + index);
        }
    }

    @Test
    void addHasExactlyOneWinnerPerElement() {
        final FastutilIntConcurrentSkipListSet set = new FastutilIntConcurrentSkipListSet();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                if (set.add((int) index)) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(winners);
        assertEquals(ELEMENT_COUNT, set.size());
    }

    @Test
    void removeAndRemHaveExactlyOneWinnerPerElement() {
        final FastutilIntConcurrentSkipListSet set = filled();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                final int element = (int) index;
                if (thread % 2 == 0 ? set.remove(element) : set.rem(element)) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(winners);
        assertTrue(set.isEmpty());
    }

    @Test
    void theBoxedAddAndRemoveHaveExactlyOneWinnerPerElement() {
        final FastutilIntConcurrentSkipListSet set = new FastutilIntConcurrentSkipListSet();
        final AtomicIntegerArray added = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                if (set.add(Integer.valueOf((int) index))) {
                    added.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(added);
        final AtomicIntegerArray removed = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                final Object boxed = Integer.valueOf((int) index);
                if (set.remove(boxed)) {
                    removed.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(removed);
        assertTrue(set.isEmpty());
    }

    private static void write(FastutilIntConcurrentSkipListSet set, int thread) {
        for (int round = 0; round < ROUNDS; round++) {
            for (int index = thread; index < ELEMENT_COUNT; index += WRITING_THREADS) {
                if (round % 2 == 0) {
                    set.remove((int) index);
                } else {
                    set.add((int) index);
                }
            }
        }
    }

    private static void walkBothWaysAndRemove(IntBidirectionalIterator iterator) {
        while (iterator.hasNext()) {
            iterator.nextInt();
            if (iterator.hasPrevious()) {
                iterator.previousInt();
                // Another writer may have removed everything above meanwhile, so the step back is asked for again.
                if (iterator.hasNext()) {
                    iterator.nextInt();
                }
            }
            iterator.remove();
        }
        while (iterator.hasPrevious()) {
            iterator.previousInt();
        }
    }

    @Test
    void iteratorsBesideWritersNeverThrow() {
        final FastutilIntConcurrentSkipListSet set = filled();
        ParallelRun.run(THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(set, thread);
                return;
            }
            for (int round = 0; round < ROUNDS; round++) {
                walkBothWaysAndRemove(set.subSet(VIEW_START, VIEW_END).iterator());
                walkBothWaysAndRemove(set.iterator(VIEW_START));
            }
        });
    }

    @Test
    void theWholeTraversalsOfAViewThatShrinksNeverThrow() {
        final FastutilIntConcurrentSkipListSet set = filled();
        final IntSortedSet view = set.subSet(VIEW_START, VIEW_END);
        ParallelRun.run(THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(set, thread);
                return;
            }
            final IntConsumer ignore = element -> { };
            for (int round = 0; round < ROUNDS; round++) {
                assertTrue(view.toString().startsWith("{"));
                final int unusedHashCode = view.hashCode();
                assertTrue(view.toIntArray().length <= VIEW_END - VIEW_START);
                assertTrue(view.toArray(new int[0]).length <= VIEW_END - VIEW_START);
                assertTrue(view.toArray().length <= VIEW_END - VIEW_START);
                assertTrue(view.toArray(new Integer[0]).length <= VIEW_END - VIEW_START);
                view.spliterator().forEachRemaining(ignore);
                final boolean unusedEquality = view.equals(set);
            }
        });
    }
}
