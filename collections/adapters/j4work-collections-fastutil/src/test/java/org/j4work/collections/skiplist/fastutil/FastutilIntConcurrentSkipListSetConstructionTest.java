// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the int sorted set adapter against fastutil's tree set, the slices of an array that fastutil
 * refuses, the natural order of a set made from a source with another order, {@code clone}, the ends of an empty set
 * and a plain subclass.
 */
class FastutilIntConcurrentSkipListSetConstructionTest {

    private static final int[] ELEMENTS = {3, 1, Integer.MAX_VALUE, -7, 1, Integer.MIN_VALUE, 12};
    private static final int DISTINCT_ELEMENTS = 6;
    private static final int OFFSET = 2;
    private static final int LENGTH = 3;

    private static void assertSameAsReference(FastutilIntConcurrentSkipListSet set) {
        assertEquals(IntSortedSetData.contents(new IntRBTreeSet(ELEMENTS)), IntSortedSetData.contents(set));
        assertEquals(DISTINCT_ELEMENTS, set.size());
    }

    @Test
    void theEmptyConstructorGivesAnEmptySetThatCanBeWrittenTo() {
        final FastutilIntConcurrentSkipListSet set = new FastutilIntConcurrentSkipListSet();
        assertTrue(set.isEmpty());
        for (final int element : ELEMENTS) {
            set.add(element);
        }
        assertSameAsReference(set);
    }

    @Test
    void theCollectionConstructorsCopyTheElements() {
        final List<Integer> boxed = new ArrayList<>(new IntArrayList(ELEMENTS));
        assertSameAsReference(new FastutilIntConcurrentSkipListSet(boxed));
        assertSameAsReference(new FastutilIntConcurrentSkipListSet(new IntArrayList(ELEMENTS)));
    }

    @Test
    void theIteratorConstructorsCopyTheElements() {
        final IntArrayList source = new IntArrayList(ELEMENTS);
        assertSameAsReference(new FastutilIntConcurrentSkipListSet(source.iterator()));
        final List<Integer> boxed = new ArrayList<>(source);
        assertSameAsReference(new FastutilIntConcurrentSkipListSet(boxed.iterator()));
    }

    @Test
    void anIteratorOfForeignObjectsIsRefused() {
        final List<Object> foreign = List.of("text");
        assertThrows(ClassCastException.class, () -> new FastutilIntConcurrentSkipListSet(foreign.iterator()));
    }

    @Test
    void theArrayConstructorsCopyTheElementsOrASlice() {
        assertSameAsReference(new FastutilIntConcurrentSkipListSet(ELEMENTS));
        assertEquals(IntSortedSetData.contents(new IntRBTreeSet(ELEMENTS, OFFSET, LENGTH)),
                IntSortedSetData.contents(new FastutilIntConcurrentSkipListSet(ELEMENTS, OFFSET, LENGTH)));
        assertTrue(new FastutilIntConcurrentSkipListSet(ELEMENTS, ELEMENTS.length, 0).isEmpty());
    }

    @Test
    void aSliceThatDoesNotFitTheArrayIsRefusedAsFastutilRefusesIt() {
        assertSliceRefused(ArrayIndexOutOfBoundsException.class, -1, 1);
        assertSliceRefused(ArrayIndexOutOfBoundsException.class, ELEMENTS.length, 1);
        assertSliceRefused(IllegalArgumentException.class, 0, -1);
    }

    private static void assertSliceRefused(Class<? extends RuntimeException> expected, int offset, int length) {
        assertThrows(expected, () -> new IntRBTreeSet(ELEMENTS, offset, length));
        assertThrows(expected, () -> new FastutilIntConcurrentSkipListSet(ELEMENTS, offset, length));
    }

    @Test
    void theOrderIsTheNaturalOrderAlsoForASourceInAnotherOrder() {
        final Set<Integer> reversed = new TreeSet<>(Collections.reverseOrder());
        reversed.addAll(new IntArrayList(ELEMENTS));
        final FastutilIntConcurrentSkipListSet set = new FastutilIntConcurrentSkipListSet(reversed);
        assertSameAsReference(set);
        assertNull(set.comparator());
        assertEquals(Integer.MIN_VALUE, set.firstInt());
        assertEquals(Integer.MAX_VALUE, set.lastInt());
    }

    @Test
    void theEndsOfAnEmptySetAreRefusedWithAMessage() {
        final FastutilIntConcurrentSkipListSet set = new FastutilIntConcurrentSkipListSet();
        assertEquals("the set is empty",
                assertThrows(NoSuchElementException.class, set::firstInt).getMessage());
        assertEquals("the set is empty",
                assertThrows(NoSuchElementException.class, set::lastInt).getMessage());
    }

    @Test
    void cloneCopiesTheElementsAndIsIndependent() {
        final FastutilIntConcurrentSkipListSet set = new FastutilIntConcurrentSkipListSet(ELEMENTS);
        final FastutilIntConcurrentSkipListSet copy = set.clone();
        assertEquals(FastutilIntConcurrentSkipListSet.class, copy.getClass());
        assertEquals(set, copy);
        copy.add((int) 100);
        assertNotEquals(set, copy);
        assertSameAsReference(set);
    }

    @Test
    void aPlainSubclassWorksAsASet() {
        final PlainFastutilIntSkipListSetSubclass set = new PlainFastutilIntSkipListSetSubclass();
        for (final int element : ELEMENTS) {
            set.add(element);
        }
        assertSameAsReference(set);
    }
}
