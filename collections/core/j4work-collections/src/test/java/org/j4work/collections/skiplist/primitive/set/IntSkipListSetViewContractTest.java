// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.j4work.collections.primitive.set.ConcurrentSortedIntSet;
import org.j4work.collections.primitive.set.IntSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * The contract of the views of the sorted set, {@code range}, {@code rangeFrom} and {@code rangeUpTo}: a view is live,
 * both of its bounds are inclusive, it refuses an insertion outside them, and every read, removal and traversal is
 * confined to them.
 */
class IntSkipListSetViewContractTest {

    private static final int ABSENT = -777;

    private static final int THREADS = 4;

    private static final int KEYS = 4_000;

    private static final String INVERTED = "firstElement (5) is greater than lastElement (3)";

    private static IntConcurrentSkipListSet oneToNine() {
        return IntConcurrentSkipListSet.of(9, 1, 5, 3, 7, 2, 8, 4, 6);
    }

    private static IntConcurrentSkipListSet extremes() {
        return IntConcurrentSkipListSet.of(Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE);
    }

    private static ConcurrentSortedIntSet emptyView(IntConcurrentSkipListSet set) {
        return set.range(2, 4).range(6, 8);
    }

    private static void assertRefused(String message, Executable executable) {
        assertEquals(message, assertThrows(IllegalArgumentException.class, executable).getMessage());
    }

    @Test
    void aViewSeesTheChangesOfItsSetAndTheSetSeesTheChangesOfTheView() {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        final ConcurrentSortedIntSet view = set.range(2, 5);
        assertTrue(view.isEmpty());
        set.add(3);
        set.add(8);
        assertArrayEquals(new int[] {3}, view.toArray());
        assertTrue(view.add(4));
        assertFalse(view.add(4));
        assertArrayEquals(new int[] {3, 4, 8}, set.toArray());
        set.remove(3);
        assertFalse(view.contains(3));
        assertTrue(view.remove(4));
        assertArrayEquals(new int[] {8}, set.toArray());
        assertTrue(view.isEmpty());
    }

    @Test
    void aViewIncludesBothOfItsBounds() {
        final IntConcurrentSkipListSet set = oneToNine();
        assertArrayEquals(new int[] {3, 4, 5}, set.range(3, 5).toArray());
        assertArrayEquals(new int[] {3}, set.range(3, 3).toArray());
        assertArrayEquals(new int[] {7, 8, 9}, set.rangeFrom(7).toArray());
        assertArrayEquals(new int[] {1, 2, 3}, set.rangeUpTo(3).toArray());
    }

    @Test
    void aViewTakesTheTwoEndsOfTheTypeAsBoundsAndAsElements() {
        final IntConcurrentSkipListSet set = extremes();
        assertArrayEquals(set.toArray(), set.range(Integer.MIN_VALUE, Integer.MAX_VALUE).toArray());
        assertArrayEquals(new int[] {Integer.MAX_VALUE}, set.rangeFrom(Integer.MAX_VALUE).toArray());
        assertArrayEquals(new int[] {Integer.MIN_VALUE}, set.rangeUpTo(Integer.MIN_VALUE).toArray());
        final ConcurrentSortedIntSet upper = set.rangeFrom(1);
        assertEquals(OptionalInt.of(Integer.MAX_VALUE), upper.findLast());
        assertTrue(upper.remove(Integer.MAX_VALUE));
        assertTrue(upper.add(Integer.MAX_VALUE));
        final ConcurrentSortedIntSet lower = set.rangeUpTo(-1);
        assertEquals(OptionalInt.of(Integer.MIN_VALUE), lower.pollFirst());
        assertTrue(lower.add(Integer.MIN_VALUE));
        assertEquals(5, set.size());
    }

    @Test
    void anInvertedRangeIsRefusedByTheSetAndByAViewAndNamesTheBounds() {
        final IntConcurrentSkipListSet set = oneToNine();
        assertRefused(INVERTED, () -> set.range(5, 3));
        assertRefused(INVERTED, () -> set.range(2, 8).range(5, 3));
        assertRefused(INVERTED, () -> emptyView(set).range(5, 3));
    }

    @Test
    void aViewOfAViewHoldsTheIntersection() {
        final IntConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedIntSet view = set.range(3, 7);
        assertArrayEquals(new int[] {3, 4, 5}, view.range(1, 5).toArray());
        assertArrayEquals(new int[] {5, 6, 7}, view.range(5, 9).toArray());
        assertArrayEquals(new int[] {3, 4, 5, 6, 7}, view.range(1, 9).toArray());
        assertArrayEquals(new int[] {6, 7}, view.rangeFrom(6).toArray());
        assertArrayEquals(new int[] {3, 4, 5, 6, 7}, view.rangeFrom(1).toArray());
        assertArrayEquals(new int[] {3, 4}, view.rangeUpTo(4).toArray());
        assertArrayEquals(new int[] {3, 4, 5, 6, 7}, view.rangeUpTo(9).toArray());
        assertRefused("element (2) is outside the range [3, 5] of this view", () -> view.range(1, 5).add(2));
    }

    @Test
    void aCutThatLeavesNothingGivesAViewThatStaysEmpty() {
        final IntConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedIntSet view = emptyView(set);
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertFalse(view.contains(3));
        assertFalse(view.contains(7));
        assertFalse(view.remove(7));
        assertEquals(OptionalInt.empty(), view.findFirst());
        assertEquals(OptionalInt.empty(), view.findLast());
        assertEquals(OptionalInt.empty(), view.findFloor(9));
        assertEquals(OptionalInt.empty(), view.findCeiling(1));
        assertEquals(OptionalInt.empty(), view.pollFirst());
        assertEquals(OptionalInt.empty(), view.pollLast());
        assertEquals(0, view.toArray().length);
        assertFalse(view.iterator().hasNext());
        view.clear();
        assertTrue(view.range(1, 9).isEmpty());
        assertTrue(view.rangeFrom(1).isEmpty());
        assertTrue(view.rangeUpTo(9).isEmpty());
        assertTrue(set.range(5, 9).rangeUpTo(3).isEmpty());
        assertTrue(set.range(1, 3).rangeFrom(5).isEmpty());
        assertEquals(9, set.size());
    }

    @Test
    void anEmptyViewRefusesEveryInsertion() {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        final ConcurrentSortedIntSet view = emptyView(set);
        assertRefused("element (3) is outside this view, which is empty", () -> view.add(3));
        assertRefused("element (7) is outside this view, which is empty", () -> view.add(7));
        assertRefused("element (5) is outside this view, which is empty", () -> view.addAll(new int[] {5}));
        assertTrue(set.isEmpty());
    }

    @Test
    void anElementOutsideTheBoundsIsAbsentToReadsAndRemovals() {
        final IntConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedIntSet view = set.range(3, 7);
        assertFalse(view.contains(2));
        assertFalse(view.contains(8));
        assertFalse(view.remove(2));
        assertFalse(view.remove(8));
        assertFalse(view.containsAll(new int[] {3, 8}));
        assertFalse(view.containsAll(IntConcurrentSkipListSet.of(2, 3)));
        assertTrue(view.containsAll(new int[] {3, 7}));
        assertEquals(9, set.size());
    }

    @Test
    void anInsertionOutsideTheBoundsIsRefusedAndNamesTheElementAndTheBounds() {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        final ConcurrentSortedIntSet view = set.range(3, 7);
        assertRefused("element (2) is outside the range [3, 7] of this view", () -> view.add(2));
        assertRefused("element (8) is outside the range [3, 7] of this view", () -> view.add(8));
        assertTrue(set.isEmpty());
    }

    @Test
    void addingAllAddsTheElementsBeforeTheFirstOneOutsideTheBounds() {
        final String message = "element (9) is outside the range [2, 5] of this view";
        final IntConcurrentSkipListSet fromArray = new IntConcurrentSkipListSet();
        assertRefused(message, () -> fromArray.range(2, 5).addAll(new int[] {3, 9, 4}));
        assertArrayEquals(new int[] {3}, fromArray.toArray());
        final IntConcurrentSkipListSet fromSet = new IntConcurrentSkipListSet();
        final IntSet source = IntConcurrentSkipListSet.of(2, 3, 9);
        assertRefused(message, () -> fromSet.range(2, 5).addAll(source));
        assertArrayEquals(new int[] {2, 3}, fromSet.toArray());
        final IntConcurrentSkipListSet fromCollection = new IntConcurrentSkipListSet();
        final List<Integer> boxed = new ArrayList<>();
        boxed.add(Integer.valueOf(4));
        boxed.add(Integer.valueOf(9));
        boxed.add(Integer.valueOf(5));
        assertRefused(message, () -> fromCollection.range(2, 5).addAll(boxed));
        assertArrayEquals(new int[] {4}, fromCollection.toArray());
    }

    @Test
    void sizeAndIsEmptyCountTheElementsOfTheViewOnly() {
        final IntConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedIntSet view = set.range(3, 5);
        assertEquals(3, view.size());
        assertFalse(view.isEmpty());
        set.removeRange(3, 5);
        assertEquals(0, view.size());
        assertTrue(view.isEmpty());
        assertEquals(6, set.size());
    }

    @Test
    void theEndsOfAViewAreTheEndsOfItsElements() {
        final IntConcurrentSkipListSet set = IntConcurrentSkipListSet.of(1, 3, 5, 7, 9);
        final ConcurrentSortedIntSet view = set.range(2, 8);
        assertEquals(OptionalInt.of(3), view.findFirst());
        assertEquals(OptionalInt.of(7), view.findLast());
        assertEquals(3, view.firstOrDefault(ABSENT));
        assertEquals(7, view.lastOrDefault(ABSENT));
        final ConcurrentSortedIntSet gap = set.range(4, 4);
        assertEquals(OptionalInt.empty(), gap.findFirst());
        assertEquals(OptionalInt.empty(), gap.findLast());
        assertEquals(ABSENT, gap.firstOrDefault(ABSENT));
        assertEquals(ABSENT, gap.lastOrDefault(ABSENT));
    }

    @Test
    void aNeighbourIsLookedForAmongTheElementsOfTheViewOnly() {
        final ConcurrentSortedIntSet view = IntConcurrentSkipListSet.of(1, 3, 5, 7, 9).range(2, 8);
        assertEquals(OptionalInt.of(7), view.findFloor(100));
        assertEquals(OptionalInt.of(7), view.findLower(100));
        assertEquals(OptionalInt.of(3), view.findCeiling(-100));
        assertEquals(OptionalInt.of(3), view.findHigher(-100));
        assertEquals(OptionalInt.empty(), view.findFloor(1));
        assertEquals(OptionalInt.empty(), view.findLower(3));
        assertEquals(OptionalInt.empty(), view.findCeiling(9));
        assertEquals(OptionalInt.empty(), view.findHigher(7));
        assertEquals(OptionalInt.of(5), view.findFloor(6));
        assertEquals(OptionalInt.of(5), view.findCeiling(4));
        assertEquals(OptionalInt.of(3), view.findLower(5));
        assertEquals(OptionalInt.of(7), view.findHigher(5));
    }

    @Test
    void aNeighbourOrDefaultIsLookedForAmongTheElementsOfTheViewOnly() {
        final ConcurrentSortedIntSet view = IntConcurrentSkipListSet.of(1, 3, 5, 7, 9).range(2, 8);
        assertEquals(7, view.floorOrDefault(100, ABSENT));
        assertEquals(7, view.lowerOrDefault(100, ABSENT));
        assertEquals(3, view.ceilingOrDefault(-100, ABSENT));
        assertEquals(3, view.higherOrDefault(-100, ABSENT));
        assertEquals(ABSENT, view.floorOrDefault(1, ABSENT));
        assertEquals(ABSENT, view.lowerOrDefault(3, ABSENT));
        assertEquals(ABSENT, view.ceilingOrDefault(9, ABSENT));
        assertEquals(ABSENT, view.higherOrDefault(7, ABSENT));
    }

    @Test
    void thePollsRemoveTheEndsOfTheViewAndLeaveTheElementsOutsideIt() {
        final IntConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedIntSet view = set.range(3, 6);
        assertEquals(OptionalInt.of(3), view.pollFirst());
        assertEquals(OptionalInt.of(6), view.pollLast());
        assertEquals(OptionalInt.of(4), view.pollFirst());
        assertEquals(OptionalInt.of(5), view.pollLast());
        assertEquals(OptionalInt.empty(), view.pollFirst());
        assertEquals(OptionalInt.empty(), view.pollLast());
        assertArrayEquals(new int[] {1, 2, 7, 8, 9}, set.toArray());
    }

    @Test
    void threadsPollingThroughAViewGetEachElementOfTheViewExactlyOnce() throws Exception {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        for (int key = 0; key < KEYS; key++) {
            set.add(key);
        }
        final ConcurrentSortedIntSet view = set.range(10, KEYS - 11);
        final List<Callable<List<Integer>>> tasks = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            final boolean ascending = thread % 2 == 0;
            tasks.add(() -> pollAll(view, ascending));
        }
        final ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        final List<Integer> polled = new ArrayList<>();
        try {
            for (final Future<List<Integer>> future : executor.invokeAll(tasks)) {
                polled.addAll(future.get());
            }
        } finally {
            executor.shutdownNow();
        }
        Collections.sort(polled);
        assertEquals(KEYS - 20, polled.size());
        for (int index = 0; index < polled.size(); index++) {
            assertEquals(10 + index, polled.get(index).intValue());
        }
        assertEquals(20, set.size());
    }

    private static List<Integer> pollAll(ConcurrentSortedIntSet view, boolean ascending) {
        final List<Integer> polled = new ArrayList<>();
        OptionalInt result = ascending ? view.pollFirst() : view.pollLast();
        while (result.isPresent() && polled.size() <= KEYS) {
            polled.add(result.getAsInt());
            result = ascending ? view.pollFirst() : view.pollLast();
        }
        return polled;
    }

    @Test
    void aRangeOperationRefusesAnInvertedPairOnAViewAndOnAnEmptyView() {
        final IntConcurrentSkipListSet set = oneToNine();
        assertEveryRangeOperationRefusesAnInvertedPair(set.range(2, 8));
        assertEveryRangeOperationRefusesAnInvertedPair(emptyView(set));
        assertEquals(9, set.size());
    }

    private static void assertEveryRangeOperationRefusesAnInvertedPair(ConcurrentSortedIntSet view) {
        assertRefused(INVERTED, () -> view.forEach(5, 3, value -> { }));
        assertRefused(INVERTED, () -> view.forEachWhile(5, 3, value -> true));
        assertRefused(INVERTED, () -> view.toArray(5, 3));
        assertRefused(INVERTED, () -> view.stream(5, 3));
        assertRefused(INVERTED, () -> view.removeRange(5, 3));
        assertRefused(INVERTED, () -> view.forEachDescending(5, 3, value -> { }));
        assertRefused(INVERTED, () -> view.forEachWhileDescending(5, 3, value -> true));
        assertRefused(INVERTED, () -> view.toArrayDescending(5, 3));
        assertRefused(INVERTED, () -> view.streamDescending(5, 3));
    }

    @Test
    void anAscendingRangeOperationWorksOnTheIntersectionWithTheView() {
        final ConcurrentSortedIntSet view = oneToNine().range(3, 7);
        assertArrayEquals(new int[] {3, 4, 5}, view.toArray(1, 5));
        assertArrayEquals(new int[] {5, 6, 7}, view.stream(5, 9).toArray());
        final List<Integer> seen = new ArrayList<>();
        view.forEach(1, 9, seen::add);
        assertEquals(Arrays.stream(new int[] {3, 4, 5, 6, 7}).boxed().toList(), seen);
        final List<Integer> tested = new ArrayList<>();
        assertFalse(view.forEachWhile(1, 9, value -> {
            tested.add(value);
            return value < 4;
        }));
        assertEquals(Arrays.stream(new int[] {3, 4}).boxed().toList(), tested);
    }

    @Test
    void aDescendingRangeOperationWorksOnTheIntersectionWithTheView() {
        final ConcurrentSortedIntSet view = oneToNine().range(3, 7);
        assertArrayEquals(new int[] {5, 4, 3}, view.toArrayDescending(1, 5));
        assertArrayEquals(new int[] {7, 6, 5}, view.streamDescending(5, 9).toArray());
        final List<Integer> seen = new ArrayList<>();
        view.forEachDescending(1, 9, seen::add);
        assertEquals(Arrays.stream(new int[] {7, 6, 5, 4, 3}).boxed().toList(), seen);
        final List<Integer> tested = new ArrayList<>();
        assertFalse(view.forEachWhileDescending(1, 9, value -> {
            tested.add(value);
            return value > 6;
        }));
        assertEquals(Arrays.stream(new int[] {7, 6}).boxed().toList(), tested);
    }

    @Test
    void aRangeOperationThatMissesTheViewDoesNothing() {
        final IntConcurrentSkipListSet set = oneToNine();
        assertRangeOperationsFindNothing(set.range(3, 5), 7, 9);
        assertRangeOperationsFindNothing(set.range(5, 7), 1, 3);
        assertRangeOperationsFindNothing(emptyView(set), 1, 9);
        assertEquals(9, set.size());
    }

    private static void assertRangeOperationsFindNothing(ConcurrentSortedIntSet view, int first, int last) {
        final List<Integer> seen = new ArrayList<>();
        view.forEach(first, last, seen::add);
        view.forEachDescending(first, last, seen::add);
        assertEquals(List.of(), seen);
        assertTrue(view.forEachWhile(first, last, value -> false));
        assertTrue(view.forEachWhileDescending(first, last, value -> false));
        assertEquals(0, view.toArray(first, last).length);
        assertEquals(0, view.toArrayDescending(first, last).length);
        assertEquals(0L, view.stream(first, last).count());
        assertEquals(0L, view.streamDescending(first, last).count());
        assertFalse(view.removeRange(first, last));
    }

    @Test
    void removingARangeThroughAViewStopsAtTheBoundsOfTheView() {
        final IntConcurrentSkipListSet set = oneToNine();
        assertTrue(set.range(3, 7).removeRange(1, 4));
        assertArrayEquals(new int[] {1, 2, 5, 6, 7, 8, 9}, set.toArray());
        assertTrue(set.range(3, 7).removeRange(6, 9));
        assertArrayEquals(new int[] {1, 2, 5, 8, 9}, set.toArray());
    }

    @Test
    void theTraversalsOfAViewShowItsElementsAscending() {
        final ConcurrentSortedIntSet view = oneToNine().range(3, 5);
        final int[] expected = {3, 4, 5};
        assertArrayEquals(expected, view.toArray());
        assertArrayEquals(expected, view.stream().toArray());
        assertArrayEquals(expected, view.stream().parallel().toArray());
        final List<Integer> seen = new ArrayList<>();
        view.forEach(seen::add);
        assertEquals(Arrays.stream(expected).boxed().toList(), seen);
        assertFalse(view.forEachWhile(value -> value < 4));
        assertTrue(view.forEachWhile(value -> value < 6));
        final int[] longer = new int[5];
        Arrays.fill(longer, -1);
        assertSame(longer, view.toArray(longer));
        assertArrayEquals(new int[] {3, 4, 5, -1, -1}, longer);
        assertArrayEquals(expected, view.toArray(new int[1]));
    }

    @Test
    void theIteratorOfAViewRemovesFromTheSet() {
        final IntConcurrentSkipListSet set = oneToNine();
        final PrimitiveIterator.OfInt iterator = set.range(3, 4).iterator();
        assertEquals(3, iterator.nextInt());
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(4, iterator.nextInt());
        assertFalse(iterator.hasNext());
        assertArrayEquals(new int[] {1, 2, 4, 5, 6, 7, 8, 9}, set.toArray());
    }

    @Test
    void clearingAViewRemovesItsElementsOnly() {
        final IntConcurrentSkipListSet set = oneToNine();
        set.range(3, 7).clear();
        assertArrayEquals(new int[] {1, 2, 8, 9}, set.toArray());
    }

    @Test
    void theBulkRemovalsOfAViewTouchItsElementsOnly() {
        final IntConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedIntSet view = set.range(3, 7);
        assertTrue(view.removeIf(value -> value == 3 || value == 8));
        assertArrayEquals(new int[] {1, 2, 4, 5, 6, 7, 8, 9}, set.toArray());
        assertTrue(view.removeAll(new int[] {4, 9}));
        assertTrue(view.removeAll(IntConcurrentSkipListSet.of(1, 5)));
        assertFalse(view.removeAll(new int[] {1, 9}));
        assertArrayEquals(new int[] {1, 2, 6, 7, 8, 9}, set.toArray());
        assertTrue(view.retainAll(new int[] {6}));
        assertArrayEquals(new int[] {1, 2, 6, 8, 9}, set.toArray());
        assertTrue(view.retainAll(new IntConcurrentSkipListSet()));
        assertArrayEquals(new int[] {1, 2, 8, 9}, set.toArray());
        assertFalse(view.retainAll(new int[0]));
    }

    @Test
    void aViewEqualsASetWithTheSameElementsInBothDirections() {
        final ConcurrentSortedIntSet view = oneToNine().range(3, 5);
        final IntConcurrentSkipListSet same = IntConcurrentSkipListSet.of(3, 4, 5);
        assertTrue(view.equals(same));
        assertTrue(same.equals(view));
        assertTrue(view.equals(oneToNine().range(3, 5)));
        assertFalse(view.equals(IntConcurrentSkipListSet.of(3, 4)));
        assertFalse(view.equals(IntConcurrentSkipListSet.of(3, 4, 5, 6)));
        assertFalse(IntConcurrentSkipListSet.of(3, 4, 5, 6).equals(view));
        assertTrue(emptyView(oneToNine()).equals(new IntConcurrentSkipListSet()));
    }

    @Test
    void theHashCodeAndTheStringOfAViewAreThoseOfItsElements() {
        final ConcurrentSortedIntSet view = extremes().rangeFrom(0);
        assertEquals(IntConcurrentSkipListSet.of(0, 1, Integer.MAX_VALUE).hashCode(), view.hashCode());
        assertEquals("[0, 1, " + Integer.MAX_VALUE + "]", view.toString());
        assertEquals(0, emptyView(oneToNine()).hashCode());
        assertEquals("[]", emptyView(oneToNine()).toString());
    }

    @Test
    void aViewIsAConcurrentSortedSetAndIsNotSerializable() {
        final ConcurrentSortedIntSet view = oneToNine().range(2, 8);
        final ConcurrentSortedIntSet narrower = view.range(3, 7);
        final ConcurrentSortedIntSet from = narrower.rangeFrom(4);
        final ConcurrentSortedIntSet upTo = from.rangeUpTo(6);
        assertArrayEquals(new int[] {4, 5, 6}, upTo.toArray());
        assertFalse(Serializable.class.isInstance(view));
        assertFalse(Serializable.class.isInstance(upTo));
    }
}
