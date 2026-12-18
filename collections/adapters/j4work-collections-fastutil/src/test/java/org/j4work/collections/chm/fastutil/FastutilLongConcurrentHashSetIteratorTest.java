// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSpliterator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.LongConsumer;
import org.junit.jupiter.api.Test;

/**
 * The iterator, the spliterator and the traversals of the long set adapter: on a set that nobody else writes the
 * iterator returns each element once, its {@code remove} removes the element last returned and refuses a second call,
 * the spliterator claims no size; while other threads write, no traversal throws and every element a traversal returns
 * is one that was in the set at some time. An element is not asserted to be seen only once, because a weakly
 * consistent iterator may return an element that is removed and added again twice.
 */
class FastutilLongConcurrentHashSetIteratorTest {

    private static final int ELEMENT_COUNT = 100;
    private static final int WRITING_THREADS = 3;
    private static final int TRAVERSING_THREADS = 3;
    private static final int WRITER_ROUNDS = 3000;
    private static final int TRAVERSAL_ROUNDS = 150;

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

    private static Set<Long> universe() {
        final Set<Long> universe = new HashSet<>();
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            universe.add(Long.valueOf(element(index)));
        }
        return universe;
    }

    @Test
    void theIteratorOfAQuietSetReturnsEachElementOnce() {
        final FastutilLongConcurrentHashSet set = filled();
        final List<Long> seen = new ArrayList<>();
        final LongIterator iterator = set.iterator();
        while (iterator.hasNext()) {
            seen.add(iterator.nextLong());
        }
        assertEquals(ELEMENT_COUNT, seen.size());
        assertEquals(universe(), new HashSet<>(seen));
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::nextLong);
    }

    @Test
    void theIteratorOfAnEmptySetHasNothing() {
        final LongIterator iterator = new FastutilLongConcurrentHashSet().iterator();
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::nextLong);
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    void removeRemovesTheElementLastReturnedAndNoOther() {
        final FastutilLongConcurrentHashSet set = filled();
        final LongIterator iterator = set.iterator();
        final long removed = iterator.nextLong();
        iterator.remove();
        assertFalse(set.contains(removed));
        assertEquals(ELEMENT_COUNT - 1, set.size());
        final long kept = iterator.nextLong();
        assertTrue(set.contains(kept));
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void aSecondRemoveWithoutANextIsRefused() {
        final FastutilLongConcurrentHashSet set = filled();
        final LongIterator iterator = set.iterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.nextLong();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void removingThroughTheIteratorEmptiesTheSet() {
        final FastutilLongConcurrentHashSet set = filled();
        final LongIterator iterator = set.iterator();
        while (iterator.hasNext()) {
            iterator.nextLong();
            iterator.remove();
        }
        assertTrue(set.isEmpty());
    }

    @Test
    void removeOfAnElementThatAnotherWriterRemovedFirstIsNotAnError() {
        final FastutilLongConcurrentHashSet set = filled();
        final LongIterator iterator = set.iterator();
        final long element = iterator.nextLong();
        assertTrue(set.remove(element));
        iterator.remove();
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void theSpliteratorClaimsNoSizeAndReturnsEveryElement() {
        final FastutilLongConcurrentHashSet set = filled();
        final LongSpliterator spliterator = set.spliterator();
        assertFalse(spliterator.hasCharacteristics(Spliterator.SIZED));
        final List<Long> seen = new ArrayList<>();
        final LongConsumer consumer = given -> seen.add(given);
        spliterator.forEachRemaining(consumer);
        assertEquals(universe(), new HashSet<>(seen));
    }

    @Test
    void theStreamsReturnEveryElement() {
        final FastutilLongConcurrentHashSet set = filled();
        assertEquals(ELEMENT_COUNT, set.longStream().count());
        assertEquals(ELEMENT_COUNT, set.longParallelStream().count());
        assertEquals(universe(), new HashSet<>(set.longStream().boxed().toList()));
    }

    @Test
    void twoIteratorsOfOneSetAreIndependent() {
        final FastutilLongConcurrentHashSet set = filled();
        assertNotSame(set.iterator(), set.iterator());
        final LongIterator first = set.iterator();
        final LongIterator second = set.iterator();
        first.nextLong();
        first.remove();
        assertThrows(IllegalStateException.class, second::remove);
    }

    @Test
    void traversalsNeverThrowAndReturnOnlyElementsThatWereInTheSetWhileThreadsWrite() {
        final FastutilLongConcurrentHashSet set = filled();
        final Set<Long> universe = universe();
        ParallelRun.run(WRITING_THREADS + TRAVERSING_THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(set, thread);
            } else {
                traverse(set, universe);
            }
        });
    }

    private static void write(FastutilLongConcurrentHashSet set, int thread) {
        for (int round = 0; round < WRITER_ROUNDS; round++) {
            final long element = element((round * 7 + thread) % ELEMENT_COUNT);
            if (round % 2 == 0) {
                set.add(element);
            } else {
                set.remove(element);
            }
        }
    }

    private static void traverse(FastutilLongConcurrentHashSet set, Set<Long> universe) {
        for (int round = 0; round < TRAVERSAL_ROUNDS; round++) {
            final LongIterator iterator = set.iterator();
            while (iterator.hasNext()) {
                assertTrue(universe.contains(Long.valueOf(iterator.nextLong())));
            }
            final LongConsumer check = given -> assertTrue(universe.contains(Long.valueOf(given)));
            set.forEach(check);
            set.spliterator().forEachRemaining(check);
            for (final long element : set.toLongArray()) {
                assertTrue(universe.contains(Long.valueOf(element)));
            }
            for (final Object element : set.toArray()) {
                assertTrue(universe.contains(element));
            }
            callTheOtherTraversals(set);
        }
    }

    private static void callTheOtherTraversals(FastutilLongConcurrentHashSet set) {
        assertTrue(set.toString().startsWith("{"));
        assertTrue(set.longStream().count() >= 0);
        assertNotNull(set.clone());
        assertNotNull(Boolean.valueOf(set.equals(set.clone())));
        assertNotNull(Integer.valueOf(set.hashCode()));
        assertNotNull(Integer.valueOf(set.size()));
    }
}
