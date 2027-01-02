// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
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
class FastutilIntConcurrentSkipListSetIteratorTest {

    private static final int SEEDS = 200;
    private static final int STEPS = 120;
    private static final int OPERATIONS = 9;
    private static final int STRIDE = 4;
    private static final int ONE = 1;
    private static final int TWO = 2;
    private static final int THREE = 3;

    private static FastutilIntConcurrentSkipListSet oneTwoThree() {
        return new FastutilIntConcurrentSkipListSet(new int[] {ONE, TWO, THREE});
    }

    /**
     * One step of a walk; {@code remove} is asked only once an element has been returned.
     */
    private static Object step(IntBidirectionalIterator iterator, int operation, int stride) {
        return IntSortedSetData.attempt(() -> switch (operation) {
            case 0 -> iterator.hasNext();
            case 1, 2 -> iterator.nextInt();
            case 3 -> iterator.hasPrevious();
            case 4, 5 -> iterator.previousInt();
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
        final int[] start = IntSortedSetData.someValues(random);
        final FastutilIntConcurrentSkipListSet adapter = new FastutilIntConcurrentSkipListSet(start);
        final IntRBTreeSet reference = new IntRBTreeSet(start);
        final IntSortedSet target = IntSortedSetData.scope(scope).apply(adapter);
        final IntSortedSet expected = IntSortedSetData.scope(scope).apply(reference);
        final boolean fromElement = random.nextBoolean();
        final int from = IntSortedSetData.value(random);
        final IntBidirectionalIterator iterator = fromElement ? target.iterator(from) : target.iterator();
        final IntBidirectionalIterator model = fromElement ? expected.iterator(from) : expected.iterator();
        boolean returned = false;
        for (int count = 0; count < STEPS; count++) {
            final int operation = random.nextInt(returned ? OPERATIONS : OPERATIONS - 1);
            final int stride = random.nextInt(STRIDE);
            final String message = scope + ", seed " + seed + ", step " + count + ", operation " + operation;
            final Object wanted = step(model, operation, stride);
            assertEquals(wanted, step(iterator, operation, stride), message);
            assertEquals(IntSortedSetData.contents(reference), IntSortedSetData.contents(adapter), message);
            returned |= returnsElements(operation) && movedPast(wanted);
        }
    }

    @Test
    void randomWalksAgreeOnTheSetAndOnEveryView() {
        for (final String scope : IntSortedSetData.scopes().keySet()) {
            for (int seed = 0; seed < SEEDS; seed++) {
                walk(scope, seed);
            }
        }
    }

    @Test
    void iteratorFromAnElementStandsAfterIt() {
        final IntBidirectionalIterator iterator = oneTwoThree().iterator(TWO);
        assertEquals(THREE, iterator.nextInt());
        assertEquals(THREE, iterator.previousInt());
        assertEquals(TWO, iterator.previousInt());
    }

    @Test
    void removeAfterNextDropsTheElementThatHasPreviousFound() {
        final FastutilIntConcurrentSkipListSet set = oneTwoThree();
        final IntBidirectionalIterator iterator = set.iterator();
        assertEquals(ONE, iterator.nextInt());
        assertTrue(iterator.hasPrevious());
        iterator.remove();
        assertFalse(iterator.hasPrevious());
        assertThrows(NoSuchElementException.class, iterator::previousInt);
        assertEquals(TWO, iterator.nextInt());
    }

    @Test
    void removeAfterPreviousDropsTheElementThatHasNextFound() {
        final FastutilIntConcurrentSkipListSet set = oneTwoThree();
        final IntBidirectionalIterator iterator = set.iterator(THREE);
        assertEquals(THREE, iterator.previousInt());
        assertTrue(iterator.hasNext());
        iterator.remove();
        assertFalse(iterator.hasNext());
        assertEquals(TWO, iterator.previousInt());
    }

    @Test
    void whatHasNextPromisedIsReturnedAlthoughAnotherWriterRemovedIt() {
        final FastutilIntConcurrentSkipListSet set = oneTwoThree();
        final IntBidirectionalIterator iterator = set.iterator();
        assertTrue(iterator.hasNext());
        assertTrue(set.remove(ONE));
        assertEquals(ONE, iterator.nextInt());
        assertEquals(TWO, iterator.nextInt());
    }

    @Test
    void whatHasNextPromisedSurvivesHasPreviousAskedBetween() {
        final FastutilIntConcurrentSkipListSet set = oneTwoThree();
        final IntBidirectionalIterator iterator = set.iterator();
        assertEquals(ONE, iterator.nextInt());
        assertTrue(iterator.hasNext());
        assertTrue(set.remove(TWO));
        assertTrue(iterator.hasPrevious());
        assertEquals(TWO, iterator.nextInt());
    }

    @Test
    void whatHasPreviousPromisedSurvivesHasNextAskedBetween() {
        final FastutilIntConcurrentSkipListSet set = oneTwoThree();
        final IntBidirectionalIterator iterator = set.iterator(TWO);
        assertTrue(iterator.hasPrevious());
        assertTrue(set.remove(TWO));
        assertTrue(iterator.hasNext());
        assertEquals(TWO, iterator.previousInt());
        assertEquals(ONE, iterator.previousInt());
    }

    @Test
    void whatHasNextPromisedSurvivesTheRemovalOfTheElementBeforeIt() {
        final FastutilIntConcurrentSkipListSet set = oneTwoThree();
        final IntBidirectionalIterator iterator = set.iterator();
        assertEquals(ONE, iterator.nextInt());
        assertTrue(iterator.hasNext());
        iterator.remove();
        assertTrue(set.remove(TWO));
        assertEquals(TWO, iterator.nextInt());
        assertFalse(set.contains(ONE));
    }

    @Test
    void whatHasPreviousPromisedSurvivesTheRemovalOfTheElementAfterIt() {
        final FastutilIntConcurrentSkipListSet set = oneTwoThree();
        final IntBidirectionalIterator iterator = set.iterator(THREE);
        assertEquals(THREE, iterator.previousInt());
        assertTrue(iterator.hasPrevious());
        iterator.remove();
        assertTrue(set.remove(TWO));
        assertEquals(TWO, iterator.previousInt());
        assertFalse(set.contains(THREE));
    }

    @Test
    void removeNeedsAReturnedElementAndRefusesASecondCall() {
        final IntBidirectionalIterator iterator = oneTwoThree().iterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertTrue(iterator.hasNext());
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.nextInt();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
    }

    @Test
    void removeOfAnElementThatIsAlreadyGoneDoesNothing() {
        final FastutilIntConcurrentSkipListSet set = oneTwoThree();
        final IntBidirectionalIterator iterator = set.iterator();
        assertEquals(ONE, iterator.nextInt());
        assertTrue(set.remove(ONE));
        iterator.remove();
        assertEquals(List.of(Integer.valueOf(TWO), Integer.valueOf(THREE)), IntSortedSetData.contents(set));
        assertEquals(TWO, iterator.nextInt());
    }

    private static void assertSortedAndOfUnknownSize(IntSpliterator spliterator) {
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
