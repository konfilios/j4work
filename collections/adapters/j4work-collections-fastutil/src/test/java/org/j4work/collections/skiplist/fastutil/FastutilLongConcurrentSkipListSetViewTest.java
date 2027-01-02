// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.LongSortedSet;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

/**
 * The range views of the sorted set adapter by hand: the empty ranges, the two ends of the type, the views of a view
 * that fastutil's tree set rejects, elements outside the range, and that a view and its set see each other's writes.
 */
class FastutilLongConcurrentSkipListSetViewTest {

    private static final long FIVE = 5;
    private static final long TEN = 10;
    private static final long FIFTEEN = 15;
    private static final long TWENTY = 20;
    private static final long THIRTY = 30;

    private static FastutilLongConcurrentSkipListSet filled() {
        return new FastutilLongConcurrentSkipListSet(
                new long[] {Long.MIN_VALUE, FIVE, TEN, FIFTEEN, TWENTY, THIRTY, Long.MAX_VALUE});
    }

    private static void assertNothingIn(LongSortedSet view) {
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertFalse(view.iterator().hasNext());
        assertFalse(view.iterator(TEN).hasPrevious());
        assertEquals(0, view.toLongArray().length);
        assertEquals(0, view.hashCode());
        assertEquals("{}", view.toString());
        assertThrows(NoSuchElementException.class, view::firstLong);
        assertThrows(NoSuchElementException.class, view::lastLong);
    }

    @Test
    void aRangeFromAnElementToItselfHoldsNothingAndTakesNothing() {
        final LongSortedSet view = filled().subSet(TEN, TEN);
        assertNothingIn(view);
        assertFalse(view.contains(TEN));
        assertFalse(view.remove(TEN));
        assertThrows(IllegalArgumentException.class, () -> view.add(TEN));
    }

    @Test
    void aRangeThatEndsBelowTheSmallestElementHoldsNothing() {
        assertNothingIn(filled().headSet(Long.MIN_VALUE));
        assertNothingIn(filled().subSet(Long.MIN_VALUE, Long.MIN_VALUE));
    }

    @Test
    void theEndsOfTheTypeAreReached() {
        final FastutilLongConcurrentSkipListSet set = filled();
        assertEquals("{" + Long.MIN_VALUE + "}", set.headSet(Long.MIN_VALUE + 1).toString());
        assertEquals("{" + Long.MAX_VALUE + "}", set.tailSet(Long.MAX_VALUE).toString());
        assertTrue(set.tailSet(TEN).contains(Long.MAX_VALUE));
        assertFalse(set.subSet(TEN, Long.MAX_VALUE).contains(Long.MAX_VALUE));
        assertEquals(Long.MAX_VALUE, set.tailSet(TEN).lastLong());
    }

    @Test
    void anInvertedRangeIsRefusedWithBothBoundsAndAOneSidedRangeNever() {
        final FastutilLongConcurrentSkipListSet set = filled();
        final IllegalArgumentException refused =
                assertThrows(IllegalArgumentException.class, () -> set.subSet(TWENTY, TEN));
        final String message = String.valueOf(refused.getMessage());
        assertTrue(message.contains(String.valueOf(TWENTY)), message);
        assertTrue(message.contains(String.valueOf(TEN)), message);
        set.headSet(Long.MIN_VALUE);
        set.tailSet(Long.MAX_VALUE);
        assertNull(set.subSet(TEN, TWENTY).comparator());
    }

    @Test
    void aViewOfAViewThatLiesBeyondItIsRefused() {
        final LongSortedSet view = filled().subSet(TEN, TWENTY);
        assertThrows(IllegalArgumentException.class, () -> view.subSet(THIRTY, Long.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> view.headSet(FIVE));
        assertThrows(IllegalArgumentException.class, () -> view.tailSet(THIRTY));
        assertNothingIn(view.tailSet(TWENTY));
    }

    @Test
    void theBoundsOfAViewOfAViewAreCutToTheView() {
        final LongSortedSet view = filled().subSet(TEN, TWENTY);
        assertEquals("{10}", view.subSet(FIVE, FIFTEEN).toString());
        assertEquals("{10, 15}", view.headSet(THIRTY).toString());
        assertEquals("{10, 15}", view.tailSet(FIVE).toString());
    }

    @Test
    void elementsOutsideTheRangeAreRefusedByAddAndAbsentOtherwise() {
        final FastutilLongConcurrentSkipListSet set = filled();
        final LongSortedSet view = set.subSet(TEN, TWENTY);
        assertThrows(IllegalArgumentException.class, () -> view.add(FIVE));
        assertThrows(IllegalArgumentException.class, () -> view.add(TWENTY));
        assertFalse(view.contains(TWENTY));
        assertFalse(view.remove(FIVE));
        assertTrue(set.contains(FIVE));
    }

    @Test
    void aViewAndItsSetSeeEachOthersWrites() {
        final FastutilLongConcurrentSkipListSet set = filled();
        final LongSortedSet view = set.subSet(TEN, TWENTY);
        final long eleven = TEN + 1;
        assertTrue(set.add(eleven));
        assertTrue(view.contains(eleven));
        assertEquals(3, view.size());
        assertTrue(view.remove(TEN));
        assertFalse(set.contains(TEN));
        assertTrue(view.add(TEN));
        assertTrue(set.contains(TEN));
        view.clear();
        assertNothingIn(view);
        assertEquals(List.of(Long.MIN_VALUE, Long.valueOf(FIVE), Long.valueOf(TWENTY),
                Long.valueOf(THIRTY), Long.MAX_VALUE), LongSortedSetData.contents(set));
    }

    @Test
    void theSizeOfAViewIsThatOfItsWalk() {
        final FastutilLongConcurrentSkipListSet set = filled();
        for (final LongSortedSet view : List.of(set.subSet(FIVE, TWENTY), set.headSet(TEN), set.tailSet(TEN))) {
            assertEquals(LongSortedSetData.contents(view).size(), view.size());
        }
    }

    @Test
    void anIteratorFromOutsideTheRangeStartsAtTheNearerEnd() {
        final LongSortedSet view = filled().subSet(TEN, TWENTY);
        assertEquals(TEN, view.iterator(FIVE).nextLong());
        assertFalse(view.iterator(FIVE).hasPrevious());
        assertFalse(view.iterator(THIRTY).hasNext());
        assertEquals(FIFTEEN, view.iterator(THIRTY).previousLong());
    }

    /**
     * fastutil's own array methods make an array of {@code size()} elements and fill what the walk meets, so a set
     * that shrinks in between would give an array with zeros at its end.
     */
    @Test
    void theTraversalsOfAViewReturnWhatTheWalkMeetsAlthoughTheCountWasHigher() {
        final long[] elements = {TEN, FIFTEEN};
        final LongSortedSet view = new OvercountingLongSkipListSet(elements).headSet(TWENTY);
        final Object[] boxed = {Long.valueOf(TEN), Long.valueOf(FIFTEEN)};
        assertEquals(elements.length + OvercountingLongSkipListSet.SURPLUS, view.size());
        assertArrayEquals(elements, view.toLongArray());
        assertArrayEquals(elements, view.toArray(new long[0]));
        assertArrayEquals(boxed, view.toArray());
        assertArrayEquals(boxed, view.toArray(new Long[0]));
        assertEquals("{10, 15}", view.toString());
        assertEquals(Long.hashCode(TEN) + Long.hashCode(FIFTEEN), view.hashCode());
    }
}
