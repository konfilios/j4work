// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * The contract of the cursor of the sorted map: a position between two mappings within two inclusive bounds on the key,
 * a current mapping that is the one stepped over last, as it was then, and a replacement of its value and a removal of
 * it in the map.
 */
class LongDoubleSkipListCursorContractTest {

    private static final double ABSENT = -777;

    private static final String INVERTED = "firstKey (5) is greater than lastKey (3)";

    private static final String NOT_STEPPED = "the cursor has not stepped over a mapping";

    private final LongDoubleConcurrentSkipListMap map = new LongDoubleConcurrentSkipListMap();

    private LongDoubleSkipListCursor cursor = map.newEntryCursor(Long.MIN_VALUE, Long.MAX_VALUE);

    private static double value(long number) {
        return (double) number;
    }

    private void fill(long... keys) {
        for (final long key : keys) {
            map.put(key, value(key * 10));
        }
    }

    private void open(long first, long last) {
        cursor = map.newEntryCursor(first, last);
    }

    private void openOverAll() {
        open(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private void assertMapping(long key) {
        assertEquals(key, cursor.key());
        assertEquals(value(key * 10), cursor.value());
    }

    private void assertNext(long key) {
        assertTrue(cursor.moveNext(), "no next mapping, expected " + key);
        assertMapping(key);
    }

    private void assertPrevious(long key) {
        assertTrue(cursor.movePrevious(), "no previous mapping, expected " + key);
        assertMapping(key);
    }

    private void assertStored(double expected, long key) {
        assertEquals(expected, map.getOrDefault(key, ABSENT));
    }

    private static void assertNotStepped(Executable executable) {
        assertEquals(NOT_STEPPED, assertThrows(IllegalStateException.class, executable).getMessage());
    }

    private void assertNoCurrentMapping() {
        assertNotStepped(cursor::key);
        assertNotStepped(cursor::value);
        assertNotStepped(() -> cursor.replaceValue(value(1)));
        assertNotStepped(cursor::remove);
    }

    @Test
    void aFirstBoundAboveTheLastIsRefused() {
        final IllegalArgumentException refused =
                assertThrows(IllegalArgumentException.class, () -> map.newEntryCursor(5, 3));
        assertEquals(INVERTED, refused.getMessage());
    }

    @Test
    void aNewCursorHasNoCurrentMapping() {
        fill(10);
        openOverAll();
        assertNoCurrentMapping();
        assertStored(value(100), 10);
    }

    @Test
    void positioningClearsTheCurrentMapping() {
        fill(10, 20);
        openOverAll();
        assertNext(10);
        cursor.positionBefore(20);
        assertNoCurrentMapping();
        assertNext(20);
        cursor.positionAfter(10);
        assertNoCurrentMapping();
        assertArrayEquals(new long[] {10, 20}, map.keysToArray());
    }

    @Test
    void aStepThatFindsNothingKeepsTheCurrentMapping() {
        fill(10);
        openOverAll();
        assertNext(10);
        assertFalse(cursor.moveNext());
        assertMapping(10);
        assertPrevious(10);
        assertFalse(cursor.movePrevious());
        assertMapping(10);
    }

    @Test
    void theValueIsTheOneReadWhenTheCursorSteppedOverTheMapping() {
        fill(10);
        openOverAll();
        assertNext(10);
        map.put(10, value(1));
        assertEquals(value(100), cursor.value());
        assertStored(value(1), 10);
    }

    @Test
    void removeTakesTheCurrentMappingOutOnceAndTheCursorStepsOnToItsNeighbours() {
        fill(10, 20, 30);
        openOverAll();
        assertNext(10);
        assertNext(20);
        assertTrue(cursor.remove());
        assertFalse(cursor.remove());
        assertFalse(map.containsKey(20));
        assertMapping(20);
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
    void removeAfterTheKeyWasPutAgainTakesItOutAgain() {
        fill(10);
        openOverAll();
        assertNext(10);
        assertTrue(cursor.remove());
        fill(10);
        assertTrue(cursor.remove());
        assertTrue(map.isEmpty());
    }

    @Test
    void removeSaysFalseWhenTheMapRemovedTheKeyFirst() {
        fill(10, 20, 30);
        openOverAll();
        assertNext(10);
        assertNext(20);
        map.remove(20);
        assertMapping(20);
        assertFalse(cursor.remove());
        assertArrayEquals(new long[] {10, 30}, map.keysToArray());
        assertNext(30);
    }

    @Test
    void replaceValueWritesTheMapAndTheValueOfTheCursor() {
        fill(10, 20);
        openOverAll();
        assertNext(10);
        assertTrue(cursor.replaceValue(value(1)));
        assertEquals(value(1), cursor.value());
        assertStored(value(1), 10);
        assertTrue(cursor.replaceValue(value(2)));
        assertEquals(value(2), cursor.value());
        assertStored(value(2), 10);
        assertStored(value(200), 20);
    }

    @Test
    void replaceValueSaysFalseWhenTheMapRemovedTheKey() {
        fill(10, 20);
        openOverAll();
        assertNext(10);
        map.remove(10);
        assertFalse(cursor.replaceValue(value(1)));
        assertFalse(map.containsKey(10));
        assertMapping(10);
    }

    @Test
    void replaceValueReplacesAMappingThatWasRemovedAndPutAgain() {
        fill(10);
        openOverAll();
        assertNext(10);
        map.remove(10);
        map.put(10, value(3));
        assertTrue(cursor.replaceValue(value(1)));
        assertEquals(value(1), cursor.value());
        assertStored(value(1), 10);
    }

    @Test
    void aNotANumberValueIsReplacedAndReadBack() {
        fill(10);
        openOverAll();
        assertNext(10);
        assertTrue(cursor.replaceValue(Double.NaN));
        assertEquals(Double.NaN, cursor.value());
        assertStored(Double.NaN, 10);
        assertTrue(cursor.replaceValue(value(1)));
        assertEquals(value(1), cursor.value());
        assertStored(value(1), 10);
    }

    @Test
    void aKeyInsertedAheadIsMetAndOneInsertedBehindIsMetOnTheWayBack() {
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
        for (long key = 7; key >= 3; key--) {
            assertPrevious(key);
        }
        assertFalse(cursor.movePrevious());
    }
}
