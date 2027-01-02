// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongRBTreeSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the long sorted set adapter against fastutil's tree set, the slices of an array that fastutil
 * refuses, the natural order of a set made from a source with another order, {@code clone}, the ends of an empty set
 * and a plain subclass.
 */
class FastutilLongConcurrentSkipListSetConstructionTest {

    private static final long[] ELEMENTS = {3, 1, Long.MAX_VALUE, -7, 1, Long.MIN_VALUE, 12};
    private static final int DISTINCT_ELEMENTS = 6;
    private static final int OFFSET = 2;
    private static final int LENGTH = 3;

    private static void assertSameAsReference(FastutilLongConcurrentSkipListSet set) {
        assertEquals(LongSortedSetData.contents(new LongRBTreeSet(ELEMENTS)), LongSortedSetData.contents(set));
        assertEquals(DISTINCT_ELEMENTS, set.size());
    }

    @Test
    void theEmptyConstructorGivesAnEmptySetThatCanBeWrittenTo() {
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet();
        assertTrue(set.isEmpty());
        for (final long element : ELEMENTS) {
            set.add(element);
        }
        assertSameAsReference(set);
    }

    @Test
    void theCollectionConstructorsCopyTheElements() {
        final List<Long> boxed = new ArrayList<>(new LongArrayList(ELEMENTS));
        assertSameAsReference(new FastutilLongConcurrentSkipListSet(boxed));
        assertSameAsReference(new FastutilLongConcurrentSkipListSet(new LongArrayList(ELEMENTS)));
    }

    @Test
    void theIteratorConstructorsCopyTheElements() {
        final LongArrayList source = new LongArrayList(ELEMENTS);
        assertSameAsReference(new FastutilLongConcurrentSkipListSet(source.iterator()));
        final List<Long> boxed = new ArrayList<>(source);
        assertSameAsReference(new FastutilLongConcurrentSkipListSet(boxed.iterator()));
    }

    @Test
    void anIteratorOfForeignObjectsIsRefused() {
        final List<Object> foreign = List.of("text");
        assertThrows(ClassCastException.class, () -> new FastutilLongConcurrentSkipListSet(foreign.iterator()));
    }

    @Test
    void theArrayConstructorsCopyTheElementsOrASlice() {
        assertSameAsReference(new FastutilLongConcurrentSkipListSet(ELEMENTS));
        assertEquals(LongSortedSetData.contents(new LongRBTreeSet(ELEMENTS, OFFSET, LENGTH)),
                LongSortedSetData.contents(new FastutilLongConcurrentSkipListSet(ELEMENTS, OFFSET, LENGTH)));
        assertTrue(new FastutilLongConcurrentSkipListSet(ELEMENTS, ELEMENTS.length, 0).isEmpty());
    }

    @Test
    void aSliceThatDoesNotFitTheArrayIsRefusedAsFastutilRefusesIt() {
        assertSliceRefused(ArrayIndexOutOfBoundsException.class, -1, 1);
        assertSliceRefused(ArrayIndexOutOfBoundsException.class, ELEMENTS.length, 1);
        assertSliceRefused(IllegalArgumentException.class, 0, -1);
    }

    private static void assertSliceRefused(Class<? extends RuntimeException> expected, int offset, int length) {
        assertThrows(expected, () -> new LongRBTreeSet(ELEMENTS, offset, length));
        assertThrows(expected, () -> new FastutilLongConcurrentSkipListSet(ELEMENTS, offset, length));
    }

    @Test
    void theOrderIsTheNaturalOrderAlsoForASourceInAnotherOrder() {
        final Set<Long> reversed = new TreeSet<>(Collections.reverseOrder());
        reversed.addAll(new LongArrayList(ELEMENTS));
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet(reversed);
        assertSameAsReference(set);
        assertNull(set.comparator());
        assertEquals(Long.MIN_VALUE, set.firstLong());
        assertEquals(Long.MAX_VALUE, set.lastLong());
    }

    @Test
    void theEndsOfAnEmptySetAreRefusedWithAMessage() {
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet();
        assertEquals("the set is empty",
                assertThrows(NoSuchElementException.class, set::firstLong).getMessage());
        assertEquals("the set is empty",
                assertThrows(NoSuchElementException.class, set::lastLong).getMessage());
    }

    @Test
    void cloneCopiesTheElementsAndIsIndependent() {
        final FastutilLongConcurrentSkipListSet set = new FastutilLongConcurrentSkipListSet(ELEMENTS);
        final FastutilLongConcurrentSkipListSet copy = set.clone();
        assertEquals(FastutilLongConcurrentSkipListSet.class, copy.getClass());
        assertEquals(set, copy);
        copy.add((long) 100);
        assertNotEquals(set, copy);
        assertSameAsReference(set);
    }

    @Test
    void aPlainSubclassWorksAsASet() {
        final PlainFastutilLongSkipListSetSubclass set = new PlainFastutilLongSkipListSetSubclass();
        for (final long element : ELEMENTS) {
            set.add(element);
        }
        assertSameAsReference(set);
    }
}
