// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;

/**
 * The iterator, the spliterator and the traversals of the int set adapter: on a set that nobody else writes the
 * iterator returns each element once, its {@code remove} removes the element last returned and refuses a second call,
 * the spliterator claims no size; while other threads write, no traversal throws and every element a traversal returns
 * is one that was in the set at some time. An element is not asserted to be seen only once, because a weakly
 * consistent iterator may return an element that is removed and added again twice.
 */
class FastutilIntConcurrentHashSetIteratorTest {

    private static final int ELEMENT_COUNT = 100;
    private static final int WRITING_THREADS = 3;
    private static final int TRAVERSING_THREADS = 3;
    private static final int WRITER_ROUNDS = 3000;
    private static final int TRAVERSAL_ROUNDS = 150;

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

    private static Set<Integer> universe() {
        final Set<Integer> universe = new HashSet<>();
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            universe.add(Integer.valueOf(element(index)));
        }
        return universe;
    }

    @Test
    void theIteratorOfAQuietSetReturnsEachElementOnce() {
        final FastutilIntConcurrentHashSet set = filled();
        final List<Integer> seen = new ArrayList<>();
        final IntIterator iterator = set.iterator();
        while (iterator.hasNext()) {
            seen.add(iterator.nextInt());
        }
        assertEquals(ELEMENT_COUNT, seen.size());
        assertEquals(universe(), new HashSet<>(seen));
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::nextInt);
    }

    @Test
    void theIteratorOfAnEmptySetHasNothing() {
        final IntIterator iterator = new FastutilIntConcurrentHashSet().iterator();
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::nextInt);
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    void removeRemovesTheElementLastReturnedAndNoOther() {
        final FastutilIntConcurrentHashSet set = filled();
        final IntIterator iterator = set.iterator();
        final int removed = iterator.nextInt();
        iterator.remove();
        assertFalse(set.contains(removed));
        assertEquals(ELEMENT_COUNT - 1, set.size());
        final int kept = iterator.nextInt();
        assertTrue(set.contains(kept));
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void aSecondRemoveWithoutANextIsRefused() {
        final FastutilIntConcurrentHashSet set = filled();
        final IntIterator iterator = set.iterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.nextInt();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void removingThroughTheIteratorEmptiesTheSet() {
        final FastutilIntConcurrentHashSet set = filled();
        final IntIterator iterator = set.iterator();
        while (iterator.hasNext()) {
            iterator.nextInt();
            iterator.remove();
        }
        assertTrue(set.isEmpty());
    }

    @Test
    void removeOfAnElementThatAnotherWriterRemovedFirstIsNotAnError() {
        final FastutilIntConcurrentHashSet set = filled();
        final IntIterator iterator = set.iterator();
        final int element = iterator.nextInt();
        assertTrue(set.remove(element));
        iterator.remove();
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void theSpliteratorClaimsNoSizeAndReturnsEveryElement() {
        final FastutilIntConcurrentHashSet set = filled();
        final IntSpliterator spliterator = set.spliterator();
        assertFalse(spliterator.hasCharacteristics(Spliterator.SIZED));
        final List<Integer> seen = new ArrayList<>();
        final IntConsumer consumer = given -> seen.add(given);
        spliterator.forEachRemaining(consumer);
        assertEquals(universe(), new HashSet<>(seen));
    }

    @Test
    void theStreamsReturnEveryElement() {
        final FastutilIntConcurrentHashSet set = filled();
        assertEquals(ELEMENT_COUNT, set.intStream().count());
        assertEquals(ELEMENT_COUNT, set.intParallelStream().count());
        assertEquals(universe(), new HashSet<>(set.intStream().boxed().toList()));
    }

    @Test
    void twoIteratorsOfOneSetAreIndependent() {
        final FastutilIntConcurrentHashSet set = filled();
        assertNotSame(set.iterator(), set.iterator());
        final IntIterator first = set.iterator();
        final IntIterator second = set.iterator();
        first.nextInt();
        first.remove();
        assertThrows(IllegalStateException.class, second::remove);
    }

    @Test
    void traversalsNeverThrowAndReturnOnlyElementsThatWereInTheSetWhileThreadsWrite() {
        final FastutilIntConcurrentHashSet set = filled();
        final Set<Integer> universe = universe();
        ParallelRun.run(WRITING_THREADS + TRAVERSING_THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(set, thread);
            } else {
                traverse(set, universe);
            }
        });
    }

    private static void write(FastutilIntConcurrentHashSet set, int thread) {
        for (int round = 0; round < WRITER_ROUNDS; round++) {
            final int element = element((round * 7 + thread) % ELEMENT_COUNT);
            if (round % 2 == 0) {
                set.add(element);
            } else {
                set.remove(element);
            }
        }
    }

    private static void traverse(FastutilIntConcurrentHashSet set, Set<Integer> universe) {
        for (int round = 0; round < TRAVERSAL_ROUNDS; round++) {
            final IntIterator iterator = set.iterator();
            while (iterator.hasNext()) {
                assertTrue(universe.contains(Integer.valueOf(iterator.nextInt())));
            }
            final IntConsumer check = given -> assertTrue(universe.contains(Integer.valueOf(given)));
            set.forEach(check);
            set.spliterator().forEachRemaining(check);
            for (final int element : set.toIntArray()) {
                assertTrue(universe.contains(Integer.valueOf(element)));
            }
            for (final Object element : set.toArray()) {
                assertTrue(universe.contains(element));
            }
            callTheOtherTraversals(set);
        }
    }

    private static void callTheOtherTraversals(FastutilIntConcurrentHashSet set) {
        assertTrue(set.toString().startsWith("{"));
        assertTrue(set.intStream().count() >= 0);
        assertNotNull(set.clone());
        assertNotNull(Boolean.valueOf(set.equals(set.clone())));
        assertNotNull(Integer.valueOf(set.hashCode()));
        assertNotNull(Integer.valueOf(set.size()));
    }
}
