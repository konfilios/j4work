// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.LongConsumer;
import org.j4work.collections.chm.fastutil.ParallelRun;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one set and the outcome is exact: {@code add}, {@code remove}, {@code rem} and the
 * boxed methods have one winner per element. Iterators and views that run beside writers never throw, also the whole
 * traversals of a view that shrinks meanwhile.
 */
class FastutilLongConcurrentSkipListSetAtomicityTest {

    private static final int THREADS = 8;
    private static final int ELEMENT_COUNT = 200;
    private static final int WRITING_THREADS = 4;
    private static final int ROUNDS = 300;
    private static final long VIEW_START = 20;
    private static final long VIEW_END = 180;

    private static FastutilLongConcurrentSkipListSet filled() {
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet();
        fill(set);
        return set;
    }

    private static void fill(FastutilLongConcurrentSkipListSet set) {
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            set.add((long) index);
        }
    }

    private static void assertOneWinnerPerElement(AtomicIntegerArray winners) {
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            assertEquals(1, winners.get(index), "winners of element " + index);
        }
    }

    @Test
    void addHasExactlyOneWinnerPerElement() {
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                if (set.add((long) index)) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(winners);
        assertEquals(ELEMENT_COUNT, set.size());
    }

    @Test
    void removeAndRemHaveExactlyOneWinnerPerElement() {
        final FastutilLongConcurrentSkipListSet set = filled();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                final long element = (long) index;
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
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet();
        final AtomicIntegerArray added = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                if (set.add(Long.valueOf((long) index))) {
                    added.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(added);
        final AtomicIntegerArray removed = new AtomicIntegerArray(ELEMENT_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < ELEMENT_COUNT; index++) {
                final Object boxed = Long.valueOf((long) index);
                if (set.remove(boxed)) {
                    removed.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerElement(removed);
        assertTrue(set.isEmpty());
    }

    private static void write(FastutilLongConcurrentSkipListSet set, int thread) {
        for (int round = 0; round < ROUNDS; round++) {
            for (int index = thread; index < ELEMENT_COUNT; index += WRITING_THREADS) {
                if (round % 2 == 0) {
                    set.remove((long) index);
                } else {
                    set.add((long) index);
                }
            }
        }
    }

    private static void walkBothWaysAndRemove(LongBidirectionalIterator iterator) {
        while (iterator.hasNext()) {
            iterator.nextLong();
            if (iterator.hasPrevious()) {
                iterator.previousLong();
                // Another writer may have removed everything above meanwhile, so the step back is asked for again.
                if (iterator.hasNext()) {
                    iterator.nextLong();
                }
            }
            iterator.remove();
        }
        while (iterator.hasPrevious()) {
            iterator.previousLong();
        }
    }

    @Test
    void iteratorsBesideWritersNeverThrow() {
        final FastutilLongConcurrentSkipListSet set = filled();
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
        final FastutilLongConcurrentSkipListSet set = filled();
        final LongSortedSet view = set.subSet(VIEW_START, VIEW_END);
        ParallelRun.run(THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(set, thread);
                return;
            }
            final LongConsumer ignore = element -> { };
            for (int round = 0; round < ROUNDS; round++) {
                assertTrue(view.toString().startsWith("{"));
                final int unusedHashCode = view.hashCode();
                assertTrue(view.toLongArray().length <= VIEW_END - VIEW_START);
                assertTrue(view.toArray(new long[0]).length <= VIEW_END - VIEW_START);
                assertTrue(view.toArray().length <= VIEW_END - VIEW_START);
                assertTrue(view.toArray(new Long[0]).length <= VIEW_END - VIEW_START);
                view.spliterator().forEachRemaining(ignore);
                final boolean unusedEquality = view.equals(set);
            }
        });
    }
}
