// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * The contract of the cursor of the sorted set: a position between two elements within two inclusive bounds, a current
 * element that is the one stepped over last, and a removal of that element from the set.
 */
class LongSkipListCursorContractTest {

    private static final String INVERTED = "firstElement (5) is greater than lastElement (3)";

    private static final String NOT_STEPPED = "the cursor has not stepped over an element";

    private final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();

    private LongSkipListCursor cursor = set.newElementCursor(Long.MIN_VALUE, Long.MAX_VALUE);

    private void fill(long... elements) {
        for (final long element : elements) {
            set.add(element);
        }
    }

    private void open(long first, long last) {
        cursor = set.newElementCursor(first, last);
    }

    private void openOverAll() {
        open(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private void assertNext(long element) {
        assertTrue(cursor.moveNext(), "no next element, expected " + element);
        assertEquals(element, cursor.element());
    }

    private void assertPrevious(long element) {
        assertTrue(cursor.movePrevious(), "no previous element, expected " + element);
        assertEquals(element, cursor.element());
    }

    private static void assertNotStepped(Executable executable) {
        assertEquals(NOT_STEPPED, assertThrows(IllegalStateException.class, executable).getMessage());
    }

    private void assertNoCurrentElement() {
        assertNotStepped(cursor::element);
        assertNotStepped(cursor::remove);
    }

    @Test
    void aFirstBoundAboveTheLastIsRefused() {
        final IllegalArgumentException refused =
                assertThrows(IllegalArgumentException.class, () -> set.newElementCursor(5, 3));
        assertEquals(INVERTED, refused.getMessage());
    }

    @Test
    void aNewCursorHasNoCurrentElement() {
        fill(10);
        openOverAll();
        assertNoCurrentElement();
        assertArrayEquals(new long[] {10}, set.toArray());
    }

    @Test
    void positioningClearsTheCurrentElement() {
        fill(10, 20);
        openOverAll();
        assertNext(10);
        cursor.positionBefore(20);
        assertNoCurrentElement();
        assertNext(20);
        cursor.positionAfter(10);
        assertNoCurrentElement();
        assertArrayEquals(new long[] {10, 20}, set.toArray());
    }

    @Test
    void aStepThatFindsNothingKeepsTheCurrentElement() {
        fill(10);
        openOverAll();
        assertNext(10);
        assertFalse(cursor.moveNext());
        assertEquals(10, cursor.element());
        assertPrevious(10);
        assertFalse(cursor.movePrevious());
        assertEquals(10, cursor.element());
    }

    @Test
    void removeTakesTheCurrentElementOutOnceAndTheCursorStepsOnToItsNeighbours() {
        fill(10, 20, 30);
        openOverAll();
        assertNext(10);
        assertNext(20);
        assertTrue(cursor.remove());
        assertFalse(cursor.remove());
        assertFalse(set.contains(20));
        assertEquals(20, cursor.element());
        assertNext(30);
        assertPrevious(30);
        assertPrevious(10);

        fill(20);
        openOverAll();
        assertNext(10);
        assertNext(20);
        assertTrue(cursor.remove());
        assertPrevious(10);
    }

    @Test
    void removeAfterTheElementWasPutAgainTakesItOutAgain() {
        fill(10);
        openOverAll();
        assertNext(10);
        assertTrue(cursor.remove());
        fill(10);
        assertTrue(cursor.remove());
        assertTrue(set.isEmpty());
    }

    @Test
    void removeSaysFalseWhenTheSetRemovedTheElementFirst() {
        fill(10, 20, 30);
        openOverAll();
        assertNext(10);
        assertNext(20);
        set.remove(20);
        assertEquals(20, cursor.element());
        assertFalse(cursor.remove());
        assertArrayEquals(new long[] {10, 30}, set.toArray());
        assertNext(30);
    }

    @Test
    void anElementInsertedAheadIsMetAndOneInsertedBehindIsMetOnTheWayBack() {
        fill(10, 30);
        openOverAll();
        assertNext(10);
        fill(5, 20);
        assertNext(20);
        assertNext(30);
        assertFalse(cursor.moveNext());
        assertPrevious(30);
        assertPrevious(20);
        assertPrevious(10);
        assertPrevious(5);
        assertFalse(cursor.movePrevious());
    }

    @Test
    void aPositionOutsideTheBoundsIsTakenAsTheNearerBound() {
        fill(1, 2, 3, 4, 5, 6, 7, 8, 9);
        open(3, 7);
        cursor.positionBefore(-100);
        assertFalse(cursor.movePrevious());
        assertNext(3);
        cursor.positionAfter(-100);
        assertFalse(cursor.movePrevious());
        assertNext(3);
        cursor.positionBefore(100);
        assertFalse(cursor.moveNext());
        assertPrevious(7);
        cursor.positionAfter(100);
        assertFalse(cursor.moveNext());
        assertPrevious(7);
    }

    @Test
    void aWalkFromTheEndBackwardsStartsAfterTheUpperBound() {
        fill(1, 2, 3, 4, 5, 6, 7, 8, 9);
        open(3, 7);
        cursor.positionAfter(7);
        for (long element = 7; element >= 3; element--) {
            assertPrevious(element);
        }
        assertFalse(cursor.movePrevious());
    }
}
