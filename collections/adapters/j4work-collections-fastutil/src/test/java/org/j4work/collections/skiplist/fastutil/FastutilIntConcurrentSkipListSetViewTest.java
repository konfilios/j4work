// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

/**
 * The range views of the sorted set adapter by hand: the empty ranges, the two ends of the type, the views of a view
 * that fastutil's tree set rejects, elements outside the range, and that a view and its set see each other's writes.
 */
class FastutilIntConcurrentSkipListSetViewTest {

    private static final int FIVE = 5;
    private static final int TEN = 10;
    private static final int FIFTEEN = 15;
    private static final int TWENTY = 20;
    private static final int THIRTY = 30;

    private static FastutilIntConcurrentSkipListSet filled() {
        return new FastutilIntConcurrentSkipListSet(
                new int[] {Integer.MIN_VALUE, FIVE, TEN, FIFTEEN, TWENTY, THIRTY, Integer.MAX_VALUE});
    }

    private static void assertNothingIn(IntSortedSet view) {
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertFalse(view.iterator().hasNext());
        assertFalse(view.iterator(TEN).hasPrevious());
        assertEquals(0, view.toIntArray().length);
        assertEquals(0, view.hashCode());
        assertEquals("{}", view.toString());
        assertThrows(NoSuchElementException.class, view::firstInt);
        assertThrows(NoSuchElementException.class, view::lastInt);
    }

    @Test
    void aRangeFromAnElementToItselfHoldsNothingAndTakesNothing() {
        final IntSortedSet view = filled().subSet(TEN, TEN);
        assertNothingIn(view);
        assertFalse(view.contains(TEN));
        assertFalse(view.remove(TEN));
        assertThrows(IllegalArgumentException.class, () -> view.add(TEN));
    }

    @Test
    void aRangeThatEndsBelowTheSmallestElementHoldsNothing() {
        assertNothingIn(filled().headSet(Integer.MIN_VALUE));
        assertNothingIn(filled().subSet(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void theEndsOfTheTypeAreReached() {
        final FastutilIntConcurrentSkipListSet set = filled();
        assertEquals("{" + Integer.MIN_VALUE + "}", set.headSet(Integer.MIN_VALUE + 1).toString());
        assertEquals("{" + Integer.MAX_VALUE + "}", set.tailSet(Integer.MAX_VALUE).toString());
        assertTrue(set.tailSet(TEN).contains(Integer.MAX_VALUE));
        assertFalse(set.subSet(TEN, Integer.MAX_VALUE).contains(Integer.MAX_VALUE));
        assertEquals(Integer.MAX_VALUE, set.tailSet(TEN).lastInt());
    }

    @Test
    void anInvertedRangeIsRefusedWithBothBoundsAndAOneSidedRangeNever() {
        final FastutilIntConcurrentSkipListSet set = filled();
        final IllegalArgumentException refused =
                assertThrows(IllegalArgumentException.class, () -> set.subSet(TWENTY, TEN));
        final String message = String.valueOf(refused.getMessage());
        assertTrue(message.contains(String.valueOf(TWENTY)), message);
        assertTrue(message.contains(String.valueOf(TEN)), message);
        set.headSet(Integer.MIN_VALUE);
        set.tailSet(Integer.MAX_VALUE);
        assertNull(set.subSet(TEN, TWENTY).comparator());
    }

    @Test
    void aViewOfAViewThatLiesBeyondItIsRefused() {
        final IntSortedSet view = filled().subSet(TEN, TWENTY);
        assertThrows(IllegalArgumentException.class, () -> view.subSet(THIRTY, Integer.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> view.headSet(FIVE));
        assertThrows(IllegalArgumentException.class, () -> view.tailSet(THIRTY));
        assertNothingIn(view.tailSet(TWENTY));
    }

    @Test
    void theBoundsOfAViewOfAViewAreCutToTheView() {
        final IntSortedSet view = filled().subSet(TEN, TWENTY);
        assertEquals("{10}", view.subSet(FIVE, FIFTEEN).toString());
        assertEquals("{10, 15}", view.headSet(THIRTY).toString());
        assertEquals("{10, 15}", view.tailSet(FIVE).toString());
    }

    @Test
    void elementsOutsideTheRangeAreRefusedByAddAndAbsentOtherwise() {
        final FastutilIntConcurrentSkipListSet set = filled();
        final IntSortedSet view = set.subSet(TEN, TWENTY);
        assertThrows(IllegalArgumentException.class, () -> view.add(FIVE));
        assertThrows(IllegalArgumentException.class, () -> view.add(TWENTY));
        assertFalse(view.contains(TWENTY));
        assertFalse(view.remove(FIVE));
        assertTrue(set.contains(FIVE));
    }

    @Test
    void aViewAndItsSetSeeEachOthersWrites() {
        final FastutilIntConcurrentSkipListSet set = filled();
        final IntSortedSet view = set.subSet(TEN, TWENTY);
        final int eleven = TEN + 1;
        assertTrue(set.add(eleven));
        assertTrue(view.contains(eleven));
        assertEquals(3, view.size());
        assertTrue(view.remove(TEN));
        assertFalse(set.contains(TEN));
        assertTrue(view.add(TEN));
        assertTrue(set.contains(TEN));
        view.clear();
        assertNothingIn(view);
        assertEquals(List.of(Integer.MIN_VALUE, Integer.valueOf(FIVE), Integer.valueOf(TWENTY),
                Integer.valueOf(THIRTY), Integer.MAX_VALUE), IntSortedSetData.contents(set));
    }

    @Test
    void theSizeOfAViewIsThatOfItsWalk() {
        final FastutilIntConcurrentSkipListSet set = filled();
        for (final IntSortedSet view : List.of(set.subSet(FIVE, TWENTY), set.headSet(TEN), set.tailSet(TEN))) {
            assertEquals(IntSortedSetData.contents(view).size(), view.size());
        }
    }

    @Test
    void anIteratorFromOutsideTheRangeStartsAtTheNearerEnd() {
        final IntSortedSet view = filled().subSet(TEN, TWENTY);
        assertEquals(TEN, view.iterator(FIVE).nextInt());
        assertFalse(view.iterator(FIVE).hasPrevious());
        assertFalse(view.iterator(THIRTY).hasNext());
        assertEquals(FIFTEEN, view.iterator(THIRTY).previousInt());
    }

    /**
     * fastutil's own array methods make an array of {@code size()} elements and fill what the walk meets, so a set
     * that shrinks in between would give an array with zeros at its end.
     */
    @Test
    void theTraversalsOfAViewReturnWhatTheWalkMeetsAlthoughTheCountWasHigher() {
        final int[] elements = {TEN, FIFTEEN};
        final IntSortedSet view = new OvercountingIntSkipListSet(elements).headSet(TWENTY);
        final Object[] boxed = {Integer.valueOf(TEN), Integer.valueOf(FIFTEEN)};
        assertEquals(elements.length + OvercountingIntSkipListSet.SURPLUS, view.size());
        assertArrayEquals(elements, view.toIntArray());
        assertArrayEquals(elements, view.toArray(new int[0]));
        assertArrayEquals(boxed, view.toArray());
        assertArrayEquals(boxed, view.toArray(new Integer[0]));
        assertEquals("{10, 15}", view.toString());
        assertEquals(Integer.hashCode(TEN) + Integer.hashCode(FIFTEEN), view.hashCode());
    }
}
