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
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.j4work.collections.primitive.set.LongSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * The contract of the views of the sorted set, {@code range}, {@code rangeFrom} and {@code rangeUpTo}: a view is live,
 * both of its bounds are inclusive, it refuses an insertion outside them, and every read, removal and traversal is
 * confined to them.
 */
class LongSkipListSetViewContractTest {

    private static final long ABSENT = -777;

    private static final int THREADS = 4;

    private static final int KEYS = 4_000;

    private static final String INVERTED = "firstElement (5) is greater than lastElement (3)";

    private static LongConcurrentSkipListSet oneToNine() {
        return LongConcurrentSkipListSet.of(9, 1, 5, 3, 7, 2, 8, 4, 6);
    }

    private static LongConcurrentSkipListSet extremes() {
        return LongConcurrentSkipListSet.of(Long.MIN_VALUE, -1, 0, 1, Long.MAX_VALUE);
    }

    private static ConcurrentSortedLongSet emptyView(LongConcurrentSkipListSet set) {
        return set.range(2, 4).range(6, 8);
    }

    private static void assertRefused(String message, Executable executable) {
        assertEquals(message, assertThrows(IllegalArgumentException.class, executable).getMessage());
    }

    @Test
    void aViewSeesTheChangesOfItsSetAndTheSetSeesTheChangesOfTheView() {
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        final ConcurrentSortedLongSet view = set.range(2, 5);
        assertTrue(view.isEmpty());
        set.add(3);
        set.add(8);
        assertArrayEquals(new long[] {3}, view.toArray());
        assertTrue(view.add(4));
        assertFalse(view.add(4));
        assertArrayEquals(new long[] {3, 4, 8}, set.toArray());
        set.remove(3);
        assertFalse(view.contains(3));
        assertTrue(view.remove(4));
        assertArrayEquals(new long[] {8}, set.toArray());
        assertTrue(view.isEmpty());
    }

    @Test
    void aViewIncludesBothOfItsBounds() {
        final LongConcurrentSkipListSet set = oneToNine();
        assertArrayEquals(new long[] {3, 4, 5}, set.range(3, 5).toArray());
        assertArrayEquals(new long[] {3}, set.range(3, 3).toArray());
        assertArrayEquals(new long[] {7, 8, 9}, set.rangeFrom(7).toArray());
        assertArrayEquals(new long[] {1, 2, 3}, set.rangeUpTo(3).toArray());
    }

    @Test
    void aViewTakesTheTwoEndsOfTheTypeAsBoundsAndAsElements() {
        final LongConcurrentSkipListSet set = extremes();
        assertArrayEquals(set.toArray(), set.range(Long.MIN_VALUE, Long.MAX_VALUE).toArray());
        assertArrayEquals(new long[] {Long.MAX_VALUE}, set.rangeFrom(Long.MAX_VALUE).toArray());
        assertArrayEquals(new long[] {Long.MIN_VALUE}, set.rangeUpTo(Long.MIN_VALUE).toArray());
        final ConcurrentSortedLongSet upper = set.rangeFrom(1);
        assertEquals(OptionalLong.of(Long.MAX_VALUE), upper.findLast());
        assertTrue(upper.remove(Long.MAX_VALUE));
        assertTrue(upper.add(Long.MAX_VALUE));
        final ConcurrentSortedLongSet lower = set.rangeUpTo(-1);
        assertEquals(OptionalLong.of(Long.MIN_VALUE), lower.pollFirst());
        assertTrue(lower.add(Long.MIN_VALUE));
        assertEquals(5, set.size());
    }

    @Test
    void anInvertedRangeIsRefusedByTheSetAndByAViewAndNamesTheBounds() {
        final LongConcurrentSkipListSet set = oneToNine();
        assertRefused(INVERTED, () -> set.range(5, 3));
        assertRefused(INVERTED, () -> set.range(2, 8).range(5, 3));
        assertRefused(INVERTED, () -> emptyView(set).range(5, 3));
    }

    @Test
    void aViewOfAViewHoldsTheIntersection() {
        final LongConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedLongSet view = set.range(3, 7);
        assertArrayEquals(new long[] {3, 4, 5}, view.range(1, 5).toArray());
        assertArrayEquals(new long[] {5, 6, 7}, view.range(5, 9).toArray());
        assertArrayEquals(new long[] {3, 4, 5, 6, 7}, view.range(1, 9).toArray());
        assertArrayEquals(new long[] {6, 7}, view.rangeFrom(6).toArray());
        assertArrayEquals(new long[] {3, 4, 5, 6, 7}, view.rangeFrom(1).toArray());
        assertArrayEquals(new long[] {3, 4}, view.rangeUpTo(4).toArray());
        assertArrayEquals(new long[] {3, 4, 5, 6, 7}, view.rangeUpTo(9).toArray());
        assertRefused("element (2) is outside the range [3, 5] of this view", () -> view.range(1, 5).add(2));
    }

    @Test
    void aCutThatLeavesNothingGivesAViewThatStaysEmpty() {
        final LongConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedLongSet view = emptyView(set);
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertFalse(view.contains(3));
        assertFalse(view.contains(7));
        assertFalse(view.remove(7));
        assertEquals(OptionalLong.empty(), view.findFirst());
        assertEquals(OptionalLong.empty(), view.findLast());
        assertEquals(OptionalLong.empty(), view.findFloor(9));
        assertEquals(OptionalLong.empty(), view.findCeiling(1));
        assertEquals(OptionalLong.empty(), view.pollFirst());
        assertEquals(OptionalLong.empty(), view.pollLast());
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
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        final ConcurrentSortedLongSet view = emptyView(set);
        assertRefused("element (3) is outside this view, which is empty", () -> view.add(3));
        assertRefused("element (7) is outside this view, which is empty", () -> view.add(7));
        assertRefused("element (5) is outside this view, which is empty", () -> view.addAll(new long[] {5}));
        assertTrue(set.isEmpty());
    }

    @Test
    void anElementOutsideTheBoundsIsAbsentToReadsAndRemovals() {
        final LongConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedLongSet view = set.range(3, 7);
        assertFalse(view.contains(2));
        assertFalse(view.contains(8));
        assertFalse(view.remove(2));
        assertFalse(view.remove(8));
        assertFalse(view.containsAll(new long[] {3, 8}));
        assertFalse(view.containsAll(LongConcurrentSkipListSet.of(2, 3)));
        assertTrue(view.containsAll(new long[] {3, 7}));
        assertEquals(9, set.size());
    }

    @Test
    void anInsertionOutsideTheBoundsIsRefusedAndNamesTheElementAndTheBounds() {
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        final ConcurrentSortedLongSet view = set.range(3, 7);
        assertRefused("element (2) is outside the range [3, 7] of this view", () -> view.add(2));
        assertRefused("element (8) is outside the range [3, 7] of this view", () -> view.add(8));
        assertTrue(set.isEmpty());
    }

    @Test
    void addingAllAddsTheElementsBeforeTheFirstOneOutsideTheBounds() {
        final String message = "element (9) is outside the range [2, 5] of this view";
        final LongConcurrentSkipListSet fromArray = new LongConcurrentSkipListSet();
        assertRefused(message, () -> fromArray.range(2, 5).addAll(new long[] {3, 9, 4}));
        assertArrayEquals(new long[] {3}, fromArray.toArray());
        final LongConcurrentSkipListSet fromSet = new LongConcurrentSkipListSet();
        final LongSet source = LongConcurrentSkipListSet.of(2, 3, 9);
        assertRefused(message, () -> fromSet.range(2, 5).addAll(source));
        assertArrayEquals(new long[] {2, 3}, fromSet.toArray());
        final LongConcurrentSkipListSet fromCollection = new LongConcurrentSkipListSet();
        final List<Long> boxed = new ArrayList<>();
        boxed.add(Long.valueOf(4));
        boxed.add(Long.valueOf(9));
        boxed.add(Long.valueOf(5));
        assertRefused(message, () -> fromCollection.range(2, 5).addAll(boxed));
        assertArrayEquals(new long[] {4}, fromCollection.toArray());
    }

    @Test
    void sizeAndIsEmptyCountTheElementsOfTheViewOnly() {
        final LongConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedLongSet view = set.range(3, 5);
        assertEquals(3, view.size());
        assertFalse(view.isEmpty());
        set.removeRange(3, 5);
        assertEquals(0, view.size());
        assertTrue(view.isEmpty());
        assertEquals(6, set.size());
    }

    @Test
    void theEndsOfAViewAreTheEndsOfItsElements() {
        final LongConcurrentSkipListSet set = LongConcurrentSkipListSet.of(1, 3, 5, 7, 9);
        final ConcurrentSortedLongSet view = set.range(2, 8);
        assertEquals(OptionalLong.of(3), view.findFirst());
        assertEquals(OptionalLong.of(7), view.findLast());
        assertEquals(3, view.firstOrDefault(ABSENT));
        assertEquals(7, view.lastOrDefault(ABSENT));
        final ConcurrentSortedLongSet gap = set.range(4, 4);
        assertEquals(OptionalLong.empty(), gap.findFirst());
        assertEquals(OptionalLong.empty(), gap.findLast());
        assertEquals(ABSENT, gap.firstOrDefault(ABSENT));
        assertEquals(ABSENT, gap.lastOrDefault(ABSENT));
    }

    @Test
    void aNeighbourIsLookedForAmongTheElementsOfTheViewOnly() {
        final ConcurrentSortedLongSet view = LongConcurrentSkipListSet.of(1, 3, 5, 7, 9).range(2, 8);
        assertEquals(OptionalLong.of(7), view.findFloor(100));
        assertEquals(OptionalLong.of(7), view.findLower(100));
        assertEquals(OptionalLong.of(3), view.findCeiling(-100));
        assertEquals(OptionalLong.of(3), view.findHigher(-100));
        assertEquals(OptionalLong.empty(), view.findFloor(1));
        assertEquals(OptionalLong.empty(), view.findLower(3));
        assertEquals(OptionalLong.empty(), view.findCeiling(9));
        assertEquals(OptionalLong.empty(), view.findHigher(7));
        assertEquals(OptionalLong.of(5), view.findFloor(6));
        assertEquals(OptionalLong.of(5), view.findCeiling(4));
        assertEquals(OptionalLong.of(3), view.findLower(5));
        assertEquals(OptionalLong.of(7), view.findHigher(5));
    }

    @Test
    void aNeighbourOrDefaultIsLookedForAmongTheElementsOfTheViewOnly() {
        final ConcurrentSortedLongSet view = LongConcurrentSkipListSet.of(1, 3, 5, 7, 9).range(2, 8);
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
        final LongConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedLongSet view = set.range(3, 6);
        assertEquals(OptionalLong.of(3), view.pollFirst());
        assertEquals(OptionalLong.of(6), view.pollLast());
        assertEquals(OptionalLong.of(4), view.pollFirst());
        assertEquals(OptionalLong.of(5), view.pollLast());
        assertEquals(OptionalLong.empty(), view.pollFirst());
        assertEquals(OptionalLong.empty(), view.pollLast());
        assertArrayEquals(new long[] {1, 2, 7, 8, 9}, set.toArray());
    }

    @Test
    void threadsPollingThroughAViewGetEachElementOfTheViewExactlyOnce() throws Exception {
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        for (long key = 0; key < KEYS; key++) {
            set.add(key);
        }
        final ConcurrentSortedLongSet view = set.range(10, KEYS - 11);
        final List<Callable<List<Long>>> tasks = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            final boolean ascending = thread % 2 == 0;
            tasks.add(() -> pollAll(view, ascending));
        }
        final ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        final List<Long> polled = new ArrayList<>();
        try {
            for (final Future<List<Long>> future : executor.invokeAll(tasks)) {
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

    private static List<Long> pollAll(ConcurrentSortedLongSet view, boolean ascending) {
        final List<Long> polled = new ArrayList<>();
        OptionalLong result = ascending ? view.pollFirst() : view.pollLast();
        while (result.isPresent() && polled.size() <= KEYS) {
            polled.add(result.getAsLong());
            result = ascending ? view.pollFirst() : view.pollLast();
        }
        return polled;
    }

    @Test
    void aRangeOperationRefusesAnInvertedPairOnAViewAndOnAnEmptyView() {
        final LongConcurrentSkipListSet set = oneToNine();
        assertEveryRangeOperationRefusesAnInvertedPair(set.range(2, 8));
        assertEveryRangeOperationRefusesAnInvertedPair(emptyView(set));
        assertEquals(9, set.size());
    }

    private static void assertEveryRangeOperationRefusesAnInvertedPair(ConcurrentSortedLongSet view) {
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
        final ConcurrentSortedLongSet view = oneToNine().range(3, 7);
        assertArrayEquals(new long[] {3, 4, 5}, view.toArray(1, 5));
        assertArrayEquals(new long[] {5, 6, 7}, view.stream(5, 9).toArray());
        final List<Long> seen = new ArrayList<>();
        view.forEach(1, 9, seen::add);
        assertEquals(Arrays.stream(new long[] {3, 4, 5, 6, 7}).boxed().toList(), seen);
        final List<Long> tested = new ArrayList<>();
        assertFalse(view.forEachWhile(1, 9, value -> {
            tested.add(value);
            return value < 4;
        }));
        assertEquals(Arrays.stream(new long[] {3, 4}).boxed().toList(), tested);
    }

    @Test
    void aDescendingRangeOperationWorksOnTheIntersectionWithTheView() {
        final ConcurrentSortedLongSet view = oneToNine().range(3, 7);
        assertArrayEquals(new long[] {5, 4, 3}, view.toArrayDescending(1, 5));
        assertArrayEquals(new long[] {7, 6, 5}, view.streamDescending(5, 9).toArray());
        final List<Long> seen = new ArrayList<>();
        view.forEachDescending(1, 9, seen::add);
        assertEquals(Arrays.stream(new long[] {7, 6, 5, 4, 3}).boxed().toList(), seen);
        final List<Long> tested = new ArrayList<>();
        assertFalse(view.forEachWhileDescending(1, 9, value -> {
            tested.add(value);
            return value > 6;
        }));
        assertEquals(Arrays.stream(new long[] {7, 6}).boxed().toList(), tested);
    }

    @Test
    void aRangeOperationThatMissesTheViewDoesNothing() {
        final LongConcurrentSkipListSet set = oneToNine();
        assertRangeOperationsFindNothing(set.range(3, 5), 7, 9);
        assertRangeOperationsFindNothing(set.range(5, 7), 1, 3);
        assertRangeOperationsFindNothing(emptyView(set), 1, 9);
        assertEquals(9, set.size());
    }

    private static void assertRangeOperationsFindNothing(ConcurrentSortedLongSet view, long first, long last) {
        final List<Long> seen = new ArrayList<>();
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
        final LongConcurrentSkipListSet set = oneToNine();
        assertTrue(set.range(3, 7).removeRange(1, 4));
        assertArrayEquals(new long[] {1, 2, 5, 6, 7, 8, 9}, set.toArray());
        assertTrue(set.range(3, 7).removeRange(6, 9));
        assertArrayEquals(new long[] {1, 2, 5, 8, 9}, set.toArray());
    }

    @Test
    void theTraversalsOfAViewShowItsElementsAscending() {
        final ConcurrentSortedLongSet view = oneToNine().range(3, 5);
        final long[] expected = {3, 4, 5};
        assertArrayEquals(expected, view.toArray());
        assertArrayEquals(expected, view.stream().toArray());
        assertArrayEquals(expected, view.stream().parallel().toArray());
        final List<Long> seen = new ArrayList<>();
        view.forEach(seen::add);
        assertEquals(Arrays.stream(expected).boxed().toList(), seen);
        assertFalse(view.forEachWhile(value -> value < 4));
        assertTrue(view.forEachWhile(value -> value < 6));
        final long[] longer = new long[5];
        Arrays.fill(longer, -1);
        assertSame(longer, view.toArray(longer));
        assertArrayEquals(new long[] {3, 4, 5, -1, -1}, longer);
        assertArrayEquals(expected, view.toArray(new long[1]));
    }

    @Test
    void theIteratorOfAViewRemovesFromTheSet() {
        final LongConcurrentSkipListSet set = oneToNine();
        final PrimitiveIterator.OfLong iterator = set.range(3, 4).iterator();
        assertEquals(3, iterator.nextLong());
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(4, iterator.nextLong());
        assertFalse(iterator.hasNext());
        assertArrayEquals(new long[] {1, 2, 4, 5, 6, 7, 8, 9}, set.toArray());
    }

    @Test
    void clearingAViewRemovesItsElementsOnly() {
        final LongConcurrentSkipListSet set = oneToNine();
        set.range(3, 7).clear();
        assertArrayEquals(new long[] {1, 2, 8, 9}, set.toArray());
    }

    @Test
    void theBulkRemovalsOfAViewTouchItsElementsOnly() {
        final LongConcurrentSkipListSet set = oneToNine();
        final ConcurrentSortedLongSet view = set.range(3, 7);
        assertTrue(view.removeIf(value -> value == 3 || value == 8));
        assertArrayEquals(new long[] {1, 2, 4, 5, 6, 7, 8, 9}, set.toArray());
        assertTrue(view.removeAll(new long[] {4, 9}));
        assertTrue(view.removeAll(LongConcurrentSkipListSet.of(1, 5)));
        assertFalse(view.removeAll(new long[] {1, 9}));
        assertArrayEquals(new long[] {1, 2, 6, 7, 8, 9}, set.toArray());
        assertTrue(view.retainAll(new long[] {6}));
        assertArrayEquals(new long[] {1, 2, 6, 8, 9}, set.toArray());
        assertTrue(view.retainAll(new LongConcurrentSkipListSet()));
        assertArrayEquals(new long[] {1, 2, 8, 9}, set.toArray());
        assertFalse(view.retainAll(new long[0]));
    }

    @Test
    void aViewEqualsASetWithTheSameElementsInBothDirections() {
        final ConcurrentSortedLongSet view = oneToNine().range(3, 5);
        final LongConcurrentSkipListSet same = LongConcurrentSkipListSet.of(3, 4, 5);
        assertTrue(view.equals(same));
        assertTrue(same.equals(view));
        assertTrue(view.equals(oneToNine().range(3, 5)));
        assertFalse(view.equals(LongConcurrentSkipListSet.of(3, 4)));
        assertFalse(view.equals(LongConcurrentSkipListSet.of(3, 4, 5, 6)));
        assertFalse(LongConcurrentSkipListSet.of(3, 4, 5, 6).equals(view));
        assertTrue(emptyView(oneToNine()).equals(new LongConcurrentSkipListSet()));
    }

    @Test
    void theHashCodeAndTheStringOfAViewAreThoseOfItsElements() {
        final ConcurrentSortedLongSet view = extremes().rangeFrom(0);
        assertEquals(LongConcurrentSkipListSet.of(0, 1, Long.MAX_VALUE).hashCode(), view.hashCode());
        assertEquals("[0, 1, " + Long.MAX_VALUE + "]", view.toString());
        assertEquals(0, emptyView(oneToNine()).hashCode());
        assertEquals("[]", emptyView(oneToNine()).toString());
    }

    @Test
    void aViewIsAConcurrentSortedSetAndIsNotSerializable() {
        final ConcurrentSortedLongSet view = oneToNine().range(2, 8);
        final ConcurrentSortedLongSet narrower = view.range(3, 7);
        final ConcurrentSortedLongSet from = narrower.rangeFrom(4);
        final ConcurrentSortedLongSet upTo = from.rangeUpTo(6);
        assertArrayEquals(new long[] {4, 5, 6}, upTo.toArray());
        assertFalse(Serializable.class.isInstance(view));
        assertFalse(Serializable.class.isInstance(upTo));
    }
}
