// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongRBTreeSet;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import it.unimi.dsi.fastutil.longs.LongSpliterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Spliterator;
import org.junit.jupiter.api.Test;

/**
 * The iterator of the sorted set adapter and of its views: random walks in both directions against the iterator of
 * fastutil's tree set, and by hand the cases that a set with other writers adds: what {@code hasNext} or
 * {@code hasPrevious} promised is returned although the element is removed meanwhile.
 */
class FastutilLongConcurrentSkipListSetIteratorTest {

    private static final int SEEDS = 200;
    private static final int STEPS = 120;
    private static final int OPERATIONS = 9;
    private static final int STRIDE = 4;
    private static final long ONE = 1;
    private static final long TWO = 2;
    private static final long THREE = 3;

    private static FastutilLongConcurrentSkipListSet oneTwoThree() {
        return new FastutilLongConcurrentSkipListSet(new long[] {ONE, TWO, THREE});
    }

    /**
     * One step of a walk; {@code remove} is asked only once an element has been returned.
     */
    private static Object step(LongBidirectionalIterator iterator, int operation, int stride) {
        return LongSortedSetData.attempt(() -> switch (operation) {
            case 0 -> iterator.hasNext();
            case 1, 2 -> iterator.nextLong();
            case 3 -> iterator.hasPrevious();
            case 4, 5 -> iterator.previousLong();
            case 6 -> iterator.skip(stride);
            case 7 -> iterator.back(stride);
            default -> {
                iterator.remove();
                yield "removed";
            }
        });
    }

    private static boolean returnsElements(int operation) {
        return operation == 1 || operation == 2 || operation >= 4 && operation <= 7;
    }

    /**
     * Whether a call that returns elements passed over one: it did not throw, and a skip moved at all.
     */
    private static boolean movedPast(Object result) {
        return !(result instanceof Class<?>) && !Integer.valueOf(0).equals(result);
    }

    private static void walk(String scope, int seed) {
        final Random random = new Random(seed);
        final long[] start = LongSortedSetData.someValues(random);
        final FastutilLongConcurrentSkipListSet adapter = new FastutilLongConcurrentSkipListSet(start);
        final LongRBTreeSet reference = new LongRBTreeSet(start);
        final LongSortedSet target = LongSortedSetData.scope(scope).apply(adapter);
        final LongSortedSet expected = LongSortedSetData.scope(scope).apply(reference);
        final boolean fromElement = random.nextBoolean();
        final long from = LongSortedSetData.value(random);
        final LongBidirectionalIterator iterator = fromElement ? target.iterator(from) : target.iterator();
        final LongBidirectionalIterator model = fromElement ? expected.iterator(from) : expected.iterator();
        boolean returned = false;
        for (int count = 0; count < STEPS; count++) {
            final int operation = random.nextInt(returned ? OPERATIONS : OPERATIONS - 1);
            final int stride = random.nextInt(STRIDE);
            final String message = scope + ", seed " + seed + ", step " + count + ", operation " + operation;
            final Object wanted = step(model, operation, stride);
            assertEquals(wanted, step(iterator, operation, stride), message);
            assertEquals(LongSortedSetData.contents(reference), LongSortedSetData.contents(adapter), message);
            returned |= returnsElements(operation) && movedPast(wanted);
        }
    }

    @Test
    void randomWalksAgreeOnTheSetAndOnEveryView() {
        for (final String scope : LongSortedSetData.scopes().keySet()) {
            for (int seed = 0; seed < SEEDS; seed++) {
                walk(scope, seed);
            }
        }
    }

    @Test
    void iteratorFromAnElementStandsAfterIt() {
        final LongBidirectionalIterator iterator = oneTwoThree().iterator(TWO);
        assertEquals(THREE, iterator.nextLong());
        assertEquals(THREE, iterator.previousLong());
        assertEquals(TWO, iterator.previousLong());
    }

    @Test
    void removeAfterNextDropsTheElementThatHasPreviousFound() {
        final FastutilLongConcurrentSkipListSet set = oneTwoThree();
        final LongBidirectionalIterator iterator = set.iterator();
        assertEquals(ONE, iterator.nextLong());
        assertTrue(iterator.hasPrevious());
        iterator.remove();
        assertFalse(iterator.hasPrevious());
        assertThrows(NoSuchElementException.class, iterator::previousLong);
        assertEquals(TWO, iterator.nextLong());
    }

    @Test
    void removeAfterPreviousDropsTheElementThatHasNextFound() {
        final FastutilLongConcurrentSkipListSet set = oneTwoThree();
        final LongBidirectionalIterator iterator = set.iterator(THREE);
        assertEquals(THREE, iterator.previousLong());
        assertTrue(iterator.hasNext());
        iterator.remove();
        assertFalse(iterator.hasNext());
        assertEquals(TWO, iterator.previousLong());
    }

    @Test
    void whatHasNextPromisedIsReturnedAlthoughAnotherWriterRemovedIt() {
        final FastutilLongConcurrentSkipListSet set = oneTwoThree();
        final LongBidirectionalIterator iterator = set.iterator();
        assertTrue(iterator.hasNext());
        assertTrue(set.remove(ONE));
        assertEquals(ONE, iterator.nextLong());
        assertEquals(TWO, iterator.nextLong());
    }

    @Test
    void whatHasNextPromisedSurvivesHasPreviousAskedBetween() {
        final FastutilLongConcurrentSkipListSet set = oneTwoThree();
        final LongBidirectionalIterator iterator = set.iterator();
        assertEquals(ONE, iterator.nextLong());
        assertTrue(iterator.hasNext());
        assertTrue(set.remove(TWO));
        assertTrue(iterator.hasPrevious());
        assertEquals(TWO, iterator.nextLong());
    }

    @Test
    void whatHasPreviousPromisedSurvivesHasNextAskedBetween() {
        final FastutilLongConcurrentSkipListSet set = oneTwoThree();
        final LongBidirectionalIterator iterator = set.iterator(TWO);
        assertTrue(iterator.hasPrevious());
        assertTrue(set.remove(TWO));
        assertTrue(iterator.hasNext());
        assertEquals(TWO, iterator.previousLong());
        assertEquals(ONE, iterator.previousLong());
    }

    @Test
    void whatHasNextPromisedSurvivesTheRemovalOfTheElementBeforeIt() {
        final FastutilLongConcurrentSkipListSet set = oneTwoThree();
        final LongBidirectionalIterator iterator = set.iterator();
        assertEquals(ONE, iterator.nextLong());
        assertTrue(iterator.hasNext());
        iterator.remove();
        assertTrue(set.remove(TWO));
        assertEquals(TWO, iterator.nextLong());
        assertFalse(set.contains(ONE));
    }

    @Test
    void whatHasPreviousPromisedSurvivesTheRemovalOfTheElementAfterIt() {
        final FastutilLongConcurrentSkipListSet set = oneTwoThree();
        final LongBidirectionalIterator iterator = set.iterator(THREE);
        assertEquals(THREE, iterator.previousLong());
        assertTrue(iterator.hasPrevious());
        iterator.remove();
        assertTrue(set.remove(TWO));
        assertEquals(TWO, iterator.previousLong());
        assertFalse(set.contains(THREE));
    }

    @Test
    void removeNeedsAReturnedElementAndRefusesASecondCall() {
        final LongBidirectionalIterator iterator = oneTwoThree().iterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertTrue(iterator.hasNext());
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.nextLong();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    void removeOfAnElementThatIsAlreadyGoneDoesNothing() {
        final FastutilLongConcurrentSkipListSet set = oneTwoThree();
        final LongBidirectionalIterator iterator = set.iterator();
        assertEquals(ONE, iterator.nextLong());
        assertTrue(set.remove(ONE));
        iterator.remove();
        assertEquals(List.of(Long.valueOf(TWO), Long.valueOf(THREE)), LongSortedSetData.contents(set));
        assertEquals(TWO, iterator.nextLong());
    }

    private static void assertSortedAndOfUnknownSize(LongSpliterator spliterator) {
        assertTrue(spliterator.hasCharacteristics(Spliterator.ORDERED | Spliterator.SORTED | Spliterator.DISTINCT));
        assertFalse(spliterator.hasCharacteristics(Spliterator.SIZED));
        assertNull(spliterator.getComparator());
    }

    @Test
    void theSpliteratorOfTheSetAndOfAViewIsSortedAndClaimsNoSize() {
        assertSortedAndOfUnknownSize(oneTwoThree().spliterator());
        assertSortedAndOfUnknownSize(oneTwoThree().headSet(THREE).spliterator());
    }
}
