package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The iterator, the spliterator and the traversals of the object set adapter: on a set that nobody else writes the
 * iterator returns each element once, a null element as a null, its {@code remove} removes the element last returned
 * and refuses a second call, the spliterator claims no size; while other threads write, no traversal throws and every
 * element a traversal returns is one that was in the set at some time. An element is not asserted to be seen only
 * once, because a weakly consistent iterator may return an element that is removed and added again twice.
 */
class FastutilObjectConcurrentHashSetIteratorTest {

    private static final int ELEMENT_COUNT = 100;
    private static final int WRITING_THREADS = 3;
    private static final int TRAVERSING_THREADS = 3;
    private static final int WRITER_ROUNDS = 3000;
    private static final int TRAVERSAL_ROUNDS = 150;
    private static final int NULL_INDEX = 7;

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

    private static Set<@Nullable String> universe() {
        final Set<@Nullable String> universe = new HashSet<>();
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            universe.add(element(index));
        }
        return universe;
    }

    @Test
    void theIteratorOfAQuietSetReturnsEachElementOnceAndTheNullAsNull() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        final List<@Nullable String> seen = new ArrayList<>();
        final ObjectIterator<@Nullable String> iterator = set.iterator();
        while (iterator.hasNext()) {
            seen.add(iterator.next());
        }
        assertEquals(ELEMENT_COUNT, seen.size());
        assertEquals(universe(), new HashSet<>(seen));
        assertTrue(seen.contains(null));
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    void theIteratorOfAnEmptySetHasNothing() {
        final ObjectIterator<@Nullable String> iterator = new FastutilObjectConcurrentHashSet<@Nullable String>()
                .iterator();
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    void removeRemovesTheElementLastReturnedAndNoOther() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        final ObjectIterator<@Nullable String> iterator = set.iterator();
        final String removed = iterator.next();
        iterator.remove();
        assertFalse(set.contains(removed));
        assertEquals(ELEMENT_COUNT - 1, set.size());
        final String kept = iterator.next();
        assertTrue(set.contains(kept));
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void removeRemovesTheNullElementWhenTheNullWasLastReturned() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        final ObjectIterator<@Nullable String> iterator = set.iterator();
        boolean removedNull = false;
        while (iterator.hasNext() && !removedNull) {
            if (iterator.next() == null) {
                iterator.remove();
                removedNull = true;
            }
        }
        assertTrue(removedNull);
        assertFalse(set.contains(null));
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void aSecondRemoveWithoutANextIsRefused() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        final ObjectIterator<@Nullable String> iterator = set.iterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void removingThroughTheIteratorEmptiesTheSet() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        final ObjectIterator<@Nullable String> iterator = set.iterator();
        while (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
        assertTrue(set.isEmpty());
        assertFalse(set.contains(null));
    }

    @Test
    void removeOfAnElementThatAnotherWriterRemovedFirstIsNotAnError() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        final ObjectIterator<@Nullable String> iterator = set.iterator();
        final String element = iterator.next();
        assertTrue(set.remove(element));
        iterator.remove();
        assertEquals(ELEMENT_COUNT - 1, set.size());
    }

    @Test
    void theSpliteratorClaimsNoSizeAndReturnsEveryElement() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        final ObjectSpliterator<@Nullable String> spliterator = set.spliterator();
        assertFalse(spliterator.hasCharacteristics(Spliterator.SIZED));
        assertFalse(spliterator.hasCharacteristics(Spliterator.NONNULL));
        final List<@Nullable String> seen = new ArrayList<>();
        final Consumer<@Nullable String> consumer = given -> seen.add(given);
        spliterator.forEachRemaining(consumer);
        assertEquals(universe(), new HashSet<>(seen));
        assertTrue(seen.contains(null));
    }

    @Test
    void theStreamsReturnEveryElement() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        assertEquals(ELEMENT_COUNT, set.stream().count());
        assertEquals(ELEMENT_COUNT, set.parallelStream().count());
        assertEquals(universe(), new HashSet<>(set.stream().toList()));
    }

    @Test
    void twoIteratorsOfOneSetAreIndependent() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        assertNotSame(set.iterator(), set.iterator());
        final ObjectIterator<@Nullable String> first = set.iterator();
        final ObjectIterator<@Nullable String> second = set.iterator();
        first.next();
        first.remove();
        assertThrows(IllegalStateException.class, second::remove);
    }

    @Test
    void traversalsNeverThrowAndReturnOnlyElementsThatWereInTheSetWhileThreadsWrite() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = filled();
        final Set<@Nullable String> universe = universe();
        ParallelRun.run(WRITING_THREADS + TRAVERSING_THREADS, thread -> {
            if (thread < WRITING_THREADS) {
                write(set, thread);
            } else {
                traverse(set, universe);
            }
        });
    }

    private static void write(FastutilObjectConcurrentHashSet<@Nullable String> set, int thread) {
        for (int round = 0; round < WRITER_ROUNDS; round++) {
            final @Nullable String element = element((round * 7 + thread) % ELEMENT_COUNT);
            if (round % 2 == 0) {
                set.add(element);
            } else {
                set.remove(element);
            }
        }
    }

    private static void traverse(FastutilObjectConcurrentHashSet<@Nullable String> set,
            Set<@Nullable String> universe) {
        for (int round = 0; round < TRAVERSAL_ROUNDS; round++) {
            final ObjectIterator<@Nullable String> iterator = set.iterator();
            while (iterator.hasNext()) {
                assertTrue(universe.contains(iterator.next()));
            }
            final Consumer<@Nullable String> check = given -> assertTrue(universe.contains(given));
            set.forEach(check);
            set.spliterator().forEachRemaining(check);
            for (final Object element : set.toArray()) {
                assertTrue(universe.contains(element));
            }
            callTheOtherTraversals(set);
        }
    }

    private static void callTheOtherTraversals(FastutilObjectConcurrentHashSet<@Nullable String> set) {
        assertTrue(set.toString().startsWith("{"));
        assertTrue(set.stream().count() >= 0);
        assertNotNull(set.clone());
        assertNotNull(Boolean.valueOf(set.equals(set.clone())));
        assertNotNull(Integer.valueOf(set.hashCode()));
        assertNotNull(Integer.valueOf(set.size()));
        assertNull(set.get(null));
    }
}
