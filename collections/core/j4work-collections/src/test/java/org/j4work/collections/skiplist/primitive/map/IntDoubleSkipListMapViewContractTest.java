// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Serializable;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.j4work.collections.primitive.map.ConcurrentSortedIntDoubleMap;
import org.j4work.collections.primitive.map.IntDoubleMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * The contract of the views of the sorted map, {@code range}, {@code rangeFrom} and {@code rangeUpTo}: a view is live,
 * both of its bounds are inclusive bounds on the key, it refuses an insertion outside them, and every read, removal,
 * replacement and traversal is confined to them.
 */
class IntDoubleSkipListMapViewContractTest {

    private static final double ABSENT = -777;

    private static final int ABSENT_KEY = -777;

    private static final int THREADS = 4;

    private static final int KEYS = 4_000;

    private static final String INVERTED = "firstKey (5) is greater than lastKey (3)";

    private static final String NOT_CALLED = "the function must not run";

    private static double value(int number) {
        return (double) number;
    }

    private static IntDoubleConcurrentSkipListMap mapOf(int... keys) {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        for (final int key : keys) {
            map.put(key, value(key * 10));
        }
        return map;
    }

    private static IntDoubleConcurrentSkipListMap oneToNine() {
        return mapOf(9, 1, 5, 3, 7, 2, 8, 4, 6);
    }

    private static IntDoubleConcurrentSkipListMap extremes() {
        return mapOf(Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE);
    }

    private static ConcurrentSortedIntDoubleMap emptyView(IntDoubleConcurrentSkipListMap map) {
        return map.range(2, 4).range(6, 8);
    }

    private static void assertRefused(String message, Executable executable) {
        assertEquals(message, assertThrows(IllegalArgumentException.class, executable).getMessage());
    }

    private static String outside(int key) {
        return "key (" + key + ") is outside the range [3, 7] of this view";
    }

    @Test
    void aViewSeesTheChangesOfItsMapAndTheMapSeesTheChangesOfTheView() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        final ConcurrentSortedIntDoubleMap view = map.range(2, 5);
        assertTrue(view.isEmpty());
        map.put(3, value(30));
        map.put(8, value(80));
        assertArrayEquals(new int[] {3}, view.keysToArray());
        view.put(4, value(40));
        assertEquals("{3=" + value(30) + ", 4=" + value(40) + ", 8=" + value(80) + "}", map.toString());
        map.put(3, value(31));
        assertEquals("{3=" + value(31) + ", 4=" + value(40) + "}", view.toString());
        map.remove(3);
        assertFalse(view.containsKey(3));
        view.remove(4);
        assertArrayEquals(new int[] {8}, map.keysToArray());
        assertTrue(view.isEmpty());
    }

    @Test
    void aViewIncludesBothOfItsBounds() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        assertArrayEquals(new int[] {3, 4, 5}, map.range(3, 5).keysToArray());
        assertArrayEquals(new int[] {3}, map.range(3, 3).keysToArray());
        assertArrayEquals(new int[] {7, 8, 9}, map.rangeFrom(7).keysToArray());
        assertArrayEquals(new int[] {1, 2, 3}, map.rangeUpTo(3).keysToArray());
    }

    @Test
    void aViewTakesTheTwoEndsOfTheKeyTypeAsBoundsAndAsKeys() {
        final IntDoubleConcurrentSkipListMap map = extremes();
        assertArrayEquals(map.keysToArray(), map.range(Integer.MIN_VALUE, Integer.MAX_VALUE).keysToArray());
        assertArrayEquals(new int[] {Integer.MAX_VALUE}, map.rangeFrom(Integer.MAX_VALUE).keysToArray());
        assertArrayEquals(new int[] {Integer.MIN_VALUE}, map.rangeUpTo(Integer.MIN_VALUE).keysToArray());
        final ConcurrentSortedIntDoubleMap upper = map.rangeFrom(1);
        assertEquals(OptionalInt.of(Integer.MAX_VALUE), upper.findLastKey());
        upper.remove(Integer.MAX_VALUE);
        assertFalse(map.containsKey(Integer.MAX_VALUE));
        upper.put(Integer.MAX_VALUE, value(2));
        final ConcurrentSortedIntDoubleMap lower = map.rangeUpTo(-1);
        assertTrue(lower.pollFirst((key, polled) -> { }));
        assertFalse(map.containsKey(Integer.MIN_VALUE));
        lower.put(Integer.MIN_VALUE, value(3));
        assertEquals(5, map.size());
    }

    @Test
    void anInvertedRangeIsRefusedByTheMapAndByAViewAndNamesTheBounds() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        assertRefused(INVERTED, () -> map.range(5, 3));
        assertRefused(INVERTED, () -> map.range(2, 8).range(5, 3));
        assertRefused(INVERTED, () -> emptyView(map).range(5, 3));
    }

    @Test
    void aViewOfAViewHoldsTheIntersection() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 7);
        assertArrayEquals(new int[] {3, 4, 5}, view.range(1, 5).keysToArray());
        assertArrayEquals(new int[] {5, 6, 7}, view.range(5, 9).keysToArray());
        assertArrayEquals(new int[] {3, 4, 5, 6, 7}, view.range(1, 9).keysToArray());
        assertArrayEquals(new int[] {6, 7}, view.rangeFrom(6).keysToArray());
        assertArrayEquals(new int[] {3, 4, 5, 6, 7}, view.rangeFrom(1).keysToArray());
        assertArrayEquals(new int[] {3, 4}, view.rangeUpTo(4).keysToArray());
        assertArrayEquals(new int[] {3, 4, 5, 6, 7}, view.rangeUpTo(9).keysToArray());
        assertRefused("key (2) is outside the range [3, 5] of this view", () -> view.range(1, 5).put(2, value(1)));
    }

    @Test
    void aCutThatLeavesNothingGivesAViewThatStaysEmpty() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = emptyView(map);
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertFalse(view.containsKey(3));
        assertFalse(view.containsKey(7));
        view.remove(7);
        assertEquals(OptionalInt.empty(), view.findFirstKey());
        assertEquals(OptionalInt.empty(), view.findLastKey());
        assertEquals(OptionalInt.empty(), view.findFloorKey(9));
        assertEquals(OptionalInt.empty(), view.findCeilingKey(1));
        assertFalse(view.pollFirst((key, polled) -> { }));
        assertFalse(view.pollLast((key, polled) -> { }));
        assertEquals(0, view.keysToArray().length);
        assertFalse(view.keyIterator().hasNext());
        view.clear();
        assertTrue(view.range(1, 9).isEmpty());
        assertTrue(view.rangeFrom(1).isEmpty());
        assertTrue(view.rangeUpTo(9).isEmpty());
        assertTrue(map.range(5, 9).rangeUpTo(3).isEmpty());
        assertTrue(map.range(1, 3).rangeFrom(5).isEmpty());
        assertEquals(9, map.size());
    }

    @Test
    void anEmptyViewRefusesEveryInsertion() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        final ConcurrentSortedIntDoubleMap view = emptyView(map);
        assertRefused("key (3) is outside this view, which is empty", () -> view.put(3, value(1)));
        assertRefused("key (7) is outside this view, which is empty", () -> view.putIfAbsent(7, value(1)));
        assertRefused("key (5) is outside this view, which is empty",
                () -> view.computeIfAbsent(5, key -> value(1)));
        assertTrue(map.isEmpty());
    }

    @Test
    void aKeyOutsideTheBoundsIsAbsentToReads() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 7);
        assertEquals(ABSENT, view.getOrDefault(2, ABSENT));
        assertEquals(ABSENT, view.getOrDefault(8, ABSENT));
        assertFalse(view.containsKey(2));
        assertFalse(view.containsKey(8));
        assertEquals(OptionalDouble.empty(), view.find(2));
        assertEquals(OptionalDouble.empty(), view.find(8));
        assertEquals(value(30), view.getOrDefault(3, ABSENT));
        assertEquals(OptionalDouble.of(value(70)), view.find(7));
        assertTrue(view.containsKey(3));
    }

    @Test
    void aRemovalOfAKeyOutsideTheBoundsChangesNothing() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        assertFalse(view.remove(2));
        assertFalse(view.remove(8));
        assertEquals(ABSENT, view.removeOrDefault(2, ABSENT));
        assertEquals(ABSENT, view.removeOrDefault(8, ABSENT));
        assertFalse(view.remove(2, value(20)));
        assertFalse(view.remove(8, value(80)));
        assertEquals(9, map.size());
        assertTrue(view.remove(3));
        assertEquals(value(40), view.removeOrDefault(4, ABSENT));
        assertTrue(view.remove(7, value(70)));
        assertEquals(6, map.size());
    }

    @Test
    void aReplacementOfAKeyOutsideTheBoundsChangesNothing() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertFalse(view.replace(2, value(1)));
        assertFalse(view.replace(8, value(1)));
        assertEquals(ABSENT, view.replaceOrDefault(2, value(1), ABSENT));
        assertEquals(ABSENT, view.replaceOrDefault(8, value(1), ABSENT));
        assertFalse(view.replace(2, value(20), value(1)));
        assertFalse(view.replace(8, value(80), value(1)));
        assertEquals(unchanged, map.toString());
        assertTrue(view.replace(3, value(1)));
        assertEquals(value(40), view.replaceOrDefault(4, value(3), ABSENT));
        assertTrue(view.replace(7, value(70), value(2)));
        assertEquals(value(2), map.getOrDefault(7, ABSENT));
    }

    @Test
    void computeIfPresentOutsideTheBoundsDoesNotCallItsFunction() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertEquals(ABSENT, view.computeIfPresent(2, ABSENT, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertEquals(ABSENT, view.computeIfPresent(8, ABSENT, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertEquals(unchanged, map.toString());
        assertEquals(value(31), view.computeIfPresent(3, ABSENT, (key, old) -> old + 1));
    }

    @Test
    void putOutsideTheBoundsIsRefusedAndNamesTheKeyAndTheBounds() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.put(2, value(1)));
        assertRefused(outside(8), () -> view.put(8, value(1)));
        assertRefused(outside(-100), () -> view.put(-100, value(1)));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void putOrDefaultOutsideTheBoundsIsRefused() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.putOrDefault(2, value(1), ABSENT));
        assertRefused(outside(8), () -> view.putOrDefault(8, value(1), ABSENT));
        assertRefused(outside(-100), () -> view.putOrDefault(-100, value(1), ABSENT));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void putIfAbsentOutsideTheBoundsIsRefused() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.putIfAbsent(2, value(1)));
        assertRefused(outside(8), () -> view.putIfAbsent(8, value(1)));
        assertRefused(outside(-100), () -> view.putIfAbsent(-100, value(1)));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void putIfAbsentOrDefaultOutsideTheBoundsIsRefused() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.putIfAbsentOrDefault(2, value(1), ABSENT));
        assertRefused(outside(8), () -> view.putIfAbsentOrDefault(8, value(1), ABSENT));
        assertRefused(outside(-100), () -> view.putIfAbsentOrDefault(-100, value(1), ABSENT));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void computeIfAbsentOutsideTheBoundsIsRefusedWithoutACallOfItsFunction() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.computeIfAbsent(2, key -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(8), () -> view.computeIfAbsent(8, key -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(-100), () -> view.computeIfAbsent(-100, key -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void mergeOutsideTheBoundsIsRefusedWithoutACallOfItsFunction() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.merge(2, value(1), (old, added) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(8), () -> view.merge(8, value(1), (old, added) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(-100), () -> view.merge(-100, value(1), (old, added) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void addAndGetOutsideTheBoundsIsRefused() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.addAndGet(2, value(1)));
        assertRefused(outside(8), () -> view.addAndGet(8, value(1)));
        assertRefused(outside(-100), () -> view.addAndGet(-100, value(1)));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void getAndAddOutsideTheBoundsIsRefused() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.getAndAdd(2, value(1)));
        assertRefused(outside(8), () -> view.getAndAdd(8, value(1)));
        assertRefused(outside(-100), () -> view.getAndAdd(-100, value(1)));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void updateValueOutsideTheBoundsIsRefusedWithoutACallOfItsFunction() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.updateValue(2, value(1), (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(8), () -> view.updateValue(8, value(1), (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(-100), () -> view.updateValue(-100, value(1), (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void computeOutsideTheBoundsIsRefusedWithoutACallOfItsFunction() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.compute(2, ABSENT, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(8), () -> view.compute(8, ABSENT, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(-100), () -> view.compute(-100, ABSENT, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void computeOptionalOutsideTheBoundsIsRefusedWithoutACallOfItsFunction() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.computeOptional(2, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(8), () -> view.computeOptional(8, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(-100), () -> view.computeOptional(-100, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertEquals(unchanged, map.toString());
    }

    @Test
    void aNullArgumentIsReportedBeforeAKeyOutsideTheBounds() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 7);
        assertThrows(NullPointerException.class, () -> view.computeIfAbsent(2, null));
        assertThrows(NullPointerException.class, () -> view.merge(2, value(1), null));
        assertThrows(NullPointerException.class, () -> view.updateValue(2, value(1), null));
        assertThrows(NullPointerException.class, () -> view.compute(2, ABSENT, null));
        assertThrows(NullPointerException.class, () -> view.computeOptional(2, null));
    }

    @Test
    void theInsertingOperationsWorkInsideTheBounds() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        view.put(3, value(1));
        assertTrue(view.putIfAbsent(4, value(2)));
        assertEquals(value(3), view.computeIfAbsent(5, key -> value(3)));
        assertEquals(value(4), view.compute(6, ABSENT, (key, old) -> value(4)));
        assertEquals(value(5), view.merge(7, value(5), (old, added) -> added));
        assertArrayEquals(new int[] {3, 4, 5, 6, 7}, map.keysToArray());
        assertEquals(value(2), view.addAndGet(3, value(1)));
        assertEquals(value(2), view.getAndAdd(3, value(1)));
        assertEquals(value(9), view.updateValue(3, value(0), (key, old) -> value(9)));
        assertEquals(value(9), view.putOrDefault(3, value(1), ABSENT));
        assertEquals(value(1), view.putIfAbsentOrDefault(3, value(8), ABSENT));
        assertEquals(OptionalDouble.of(value(6)),
                view.computeOptional(3, (key, old) -> OptionalDouble.of(value(6))));
    }

    @Test
    void puttingAllOfArraysPutsTheMappingsBeforeTheFirstKeyOutsideTheBounds() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        assertRefused("key (9) is outside the range [2, 5] of this view",
                () -> map.range(2, 5).putAll(new int[] {3, 9, 4}, new double[] {30, 90, 40}));
        assertEquals("{3=" + value(30) + "}", map.toString());
    }

    @Test
    void puttingAllOfAPrimitiveMapPutsTheMappingsBeforeTheFirstKeyOutsideTheBounds() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        final IntDoubleMap source = mapOf(2, 3, 9);
        assertRefused("key (9) is outside the range [2, 5] of this view", () -> map.range(2, 5).putAll(source));
        assertArrayEquals(new int[] {2, 3}, map.keysToArray());
    }

    @Test
    void puttingAllOfABoxedMapPutsTheMappingsBeforeTheFirstKeyOutsideTheBounds() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        final Map<Integer, Double> source = new LinkedHashMap<>();
        source.put(Integer.valueOf(4), Double.valueOf(value(40)));
        source.put(Integer.valueOf(9), Double.valueOf(value(90)));
        source.put(Integer.valueOf(5), Double.valueOf(value(50)));
        assertRefused("key (9) is outside the range [2, 5] of this view", () -> map.range(2, 5).putAll(source));
        assertArrayEquals(new int[] {4}, map.keysToArray());
    }

    @Test
    void sizeAndIsEmptyCountTheMappingsOfTheViewOnly() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 5);
        assertEquals(3, view.size());
        assertFalse(view.isEmpty());
        map.removeRange(3, 5);
        assertEquals(0, view.size());
        assertTrue(view.isEmpty());
        assertEquals(6, map.size());
    }

    @Test
    void containsValueLooksAtTheValuesOfTheViewOnly() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 7);
        assertTrue(view.containsValue(value(30)));
        assertTrue(view.containsValue(value(70)));
        assertFalse(view.containsValue(value(20)));
        assertFalse(view.containsValue(value(80)));
        assertFalse(emptyView(oneToNine()).containsValue(value(30)));
    }

    @Test
    void theEndsOfAViewAreTheEndsOfItsKeys() {
        final IntDoubleConcurrentSkipListMap map = mapOf(1, 3, 5, 7, 9);
        final ConcurrentSortedIntDoubleMap view = map.range(2, 8);
        assertEquals(OptionalInt.of(3), view.findFirstKey());
        assertEquals(OptionalInt.of(7), view.findLastKey());
        assertEquals(3, view.firstKeyOrDefault(ABSENT_KEY));
        assertEquals(7, view.lastKeyOrDefault(ABSENT_KEY));
        final ConcurrentSortedIntDoubleMap gap = map.range(4, 4);
        assertEquals(OptionalInt.empty(), gap.findFirstKey());
        assertEquals(OptionalInt.empty(), gap.findLastKey());
        assertEquals(ABSENT_KEY, gap.firstKeyOrDefault(ABSENT_KEY));
        assertEquals(ABSENT_KEY, gap.lastKeyOrDefault(ABSENT_KEY));
    }

    @Test
    void aNeighbourIsLookedForAmongTheKeysOfTheViewOnly() {
        final ConcurrentSortedIntDoubleMap view = mapOf(1, 3, 5, 7, 9).range(2, 8);
        assertEquals(OptionalInt.of(7), view.findFloorKey(100));
        assertEquals(OptionalInt.of(7), view.findLowerKey(100));
        assertEquals(OptionalInt.of(3), view.findCeilingKey(-100));
        assertEquals(OptionalInt.of(3), view.findHigherKey(-100));
        assertEquals(OptionalInt.empty(), view.findFloorKey(1));
        assertEquals(OptionalInt.empty(), view.findLowerKey(3));
        assertEquals(OptionalInt.empty(), view.findCeilingKey(9));
        assertEquals(OptionalInt.empty(), view.findHigherKey(7));
        assertEquals(OptionalInt.of(5), view.findFloorKey(6));
        assertEquals(OptionalInt.of(5), view.findCeilingKey(4));
        assertEquals(OptionalInt.of(3), view.findLowerKey(5));
        assertEquals(OptionalInt.of(7), view.findHigherKey(5));
    }

    @Test
    void aNeighbourOrDefaultIsLookedForAmongTheKeysOfTheViewOnly() {
        final ConcurrentSortedIntDoubleMap view = mapOf(1, 3, 5, 7, 9).range(2, 8);
        assertEquals(7, view.floorKeyOrDefault(100, ABSENT_KEY));
        assertEquals(7, view.lowerKeyOrDefault(100, ABSENT_KEY));
        assertEquals(3, view.ceilingKeyOrDefault(-100, ABSENT_KEY));
        assertEquals(3, view.higherKeyOrDefault(-100, ABSENT_KEY));
        assertEquals(ABSENT_KEY, view.floorKeyOrDefault(1, ABSENT_KEY));
        assertEquals(ABSENT_KEY, view.lowerKeyOrDefault(3, ABSENT_KEY));
        assertEquals(ABSENT_KEY, view.ceilingKeyOrDefault(9, ABSENT_KEY));
        assertEquals(ABSENT_KEY, view.higherKeyOrDefault(7, ABSENT_KEY));
    }

    @Test
    void thePollsRemoveTheEndsOfTheViewAndHandOverTheRemovedMappings() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 6);
        map.put(3, value(33));
        map.put(6, value(66));
        final List<Object> handed = new ArrayList<>();
        assertTrue(view.pollFirst((key, polled) -> handed.addAll(List.of(key, polled))));
        assertTrue(view.pollLast((key, polled) -> handed.addAll(List.of(key, polled))));
        assertTrue(view.pollFirst((key, polled) -> handed.addAll(List.of(key, polled))));
        assertTrue(view.pollLast((key, polled) -> handed.addAll(List.of(key, polled))));
        assertEquals(List.of(Integer.valueOf(3), value(33), Integer.valueOf(6), value(66),
                Integer.valueOf(4), value(40), Integer.valueOf(5), value(50)), handed);
        assertFalse(view.pollFirst((key, polled) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertFalse(view.pollLast((key, polled) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertArrayEquals(new int[] {1, 2, 7, 8, 9}, map.keysToArray());
    }

    @Test
    void threadsPollingThroughAViewGetEachMappingOfTheViewExactlyOnce() throws Exception {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        for (int key = 0; key < KEYS; key++) {
            map.put(key, value(key * 3));
        }
        final ConcurrentSortedIntDoubleMap view = map.range(10, KEYS - 11);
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
        assertEquals(20, map.size());
    }

    private static List<Integer> pollAll(ConcurrentSortedIntDoubleMap view, boolean ascending) {
        final List<Integer> keys = new ArrayList<>();
        boolean found = true;
        while (found && keys.size() <= KEYS) {
            if (ascending) {
                found = view.pollFirst((key, polled) -> record(keys, key, polled));
            } else {
                found = view.pollLast((key, polled) -> record(keys, key, polled));
            }
        }
        return keys;
    }

    private static void record(List<Integer> keys, int key, double polled) {
        assertEquals(value(key * 3), polled, "a polled key came with another mapping's value");
        keys.add(key);
    }

    @Test
    void aRangeOperationRefusesAnInvertedPairOnAViewAndOnAnEmptyView() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        assertEveryRangeOperationRefusesAnInvertedPair(map.range(2, 8));
        assertEveryRangeOperationRefusesAnInvertedPair(emptyView(map));
        assertEquals(9, map.size());
    }

    private static void assertEveryRangeOperationRefusesAnInvertedPair(ConcurrentSortedIntDoubleMap view) {
        assertRefused(INVERTED, () -> view.forEach(5, 3, (key, met) -> { }));
        assertRefused(INVERTED, () -> view.forEachWhile(5, 3, (key, met) -> true));
        assertRefused(INVERTED, () -> view.keysToArray(5, 3));
        assertRefused(INVERTED, () -> view.keyStream(5, 3));
        assertRefused(INVERTED, () -> view.removeRange(5, 3));
        assertRefused(INVERTED, () -> view.forEachDescending(5, 3, (key, met) -> { }));
        assertRefused(INVERTED, () -> view.forEachWhileDescending(5, 3, (key, met) -> true));
        assertRefused(INVERTED, () -> view.keysToArrayDescending(5, 3));
        assertRefused(INVERTED, () -> view.keyStreamDescending(5, 3));
    }

    @Test
    void anAscendingRangeOperationWorksOnTheIntersectionWithTheView() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 7);
        assertArrayEquals(new int[] {3, 4, 5}, view.keysToArray(1, 5));
        assertArrayEquals(new int[] {5, 6, 7}, view.keyStream(5, 9).toArray());
        final List<Object> seen = new ArrayList<>();
        view.forEach(1, 4, (key, met) -> seen.addAll(List.of(key, met)));
        assertEquals(List.of(Integer.valueOf(3), value(30), Integer.valueOf(4), value(40)), seen);
        final List<Integer> tested = new ArrayList<>();
        assertFalse(view.forEachWhile(1, 9, (key, met) -> {
            tested.add(key);
            return key < 4;
        }));
        assertEquals(Arrays.stream(new int[] {3, 4}).boxed().toList(), tested);
    }

    @Test
    void aDescendingRangeOperationWorksOnTheIntersectionWithTheView() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 7);
        assertArrayEquals(new int[] {5, 4, 3}, view.keysToArrayDescending(1, 5));
        assertArrayEquals(new int[] {7, 6, 5}, view.keyStreamDescending(5, 9).toArray());
        final List<Integer> seen = new ArrayList<>();
        view.forEachDescending(1, 9, (key, met) -> seen.add(key));
        assertEquals(Arrays.stream(new int[] {7, 6, 5, 4, 3}).boxed().toList(), seen);
        final List<Integer> tested = new ArrayList<>();
        assertFalse(view.forEachWhileDescending(1, 9, (key, met) -> {
            tested.add(key);
            return key > 6;
        }));
        assertEquals(Arrays.stream(new int[] {7, 6}).boxed().toList(), tested);
    }

    @Test
    void aRangeOperationThatMissesTheViewDoesNothing() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        assertRangeOperationsFindNothing(map.range(3, 5), 7, 9);
        assertRangeOperationsFindNothing(map.range(5, 7), 1, 3);
        assertRangeOperationsFindNothing(emptyView(map), 1, 9);
        assertEquals(9, map.size());
    }

    private static void assertRangeOperationsFindNothing(
            ConcurrentSortedIntDoubleMap view, int first, int last) {
        final List<Integer> seen = new ArrayList<>();
        view.forEach(first, last, (key, met) -> seen.add(key));
        view.forEachDescending(first, last, (key, met) -> seen.add(key));
        assertEquals(List.of(), seen);
        assertTrue(view.forEachWhile(first, last, (key, met) -> false));
        assertTrue(view.forEachWhileDescending(first, last, (key, met) -> false));
        assertEquals(0, view.keysToArray(first, last).length);
        assertEquals(0, view.keysToArrayDescending(first, last).length);
        assertEquals(0L, view.keyStream(first, last).count());
        assertEquals(0L, view.keyStreamDescending(first, last).count());
        assertFalse(view.removeRange(first, last));
    }

    @Test
    void removingARangeThroughAViewStopsAtTheBoundsOfTheView() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        assertTrue(map.range(3, 7).removeRange(1, 4));
        assertArrayEquals(new int[] {1, 2, 5, 6, 7, 8, 9}, map.keysToArray());
        assertTrue(map.range(3, 7).removeRange(6, 9));
        assertArrayEquals(new int[] {1, 2, 5, 8, 9}, map.keysToArray());
    }

    @Test
    void forEachAndForEachWhileOfAViewShowItsMappingsAscending() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 5);
        final List<Object> seen = new ArrayList<>();
        view.forEach((key, met) -> seen.addAll(List.of(key, met)));
        assertEquals(List.of(Integer.valueOf(3), value(30), Integer.valueOf(4), value(40),
                Integer.valueOf(5), value(50)), seen);
        assertFalse(view.forEachWhile((key, met) -> key < 4));
        assertTrue(view.forEachWhile((key, met) -> key < 6 && key > 2));
    }

    @Test
    void theKeyTraversalsOfAViewShowItsKeysAscending() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 5);
        final int[] expected = {3, 4, 5};
        assertArrayEquals(expected, view.keysToArray());
        assertArrayEquals(expected, view.keyStream().toArray());
        assertArrayEquals(expected, view.keyStream().parallel().toArray());
        final PrimitiveIterator.OfInt keys = view.keyIterator();
        for (final int key : expected) {
            assertEquals(key, keys.nextInt());
        }
        assertFalse(keys.hasNext());
    }

    @Test
    void theValueTraversalsOfAViewShowTheValuesOfItsMappingsInKeyOrder() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 5);
        final double[] expected = {30, 40, 50};
        assertArrayEquals(expected, view.valuesToArray());
        assertArrayEquals(expected, view.valueStream().toArray());
        final PrimitiveIterator.OfDouble values = view.valueIterator();
        for (final double met : expected) {
            assertEquals(met, values.nextDouble());
        }
        assertFalse(values.hasNext());
        assertEquals(List.of(value(30), value(40), value(50)), view.stream((key, met) -> met).toList());
    }

    @Test
    void clearingAViewRemovesItsMappingsOnly() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        map.range(3, 7).clear();
        assertArrayEquals(new int[] {1, 2, 8, 9}, map.keysToArray());
    }

    @Test
    void removeIfThroughAViewTouchesItsMappingsOnly() {
        final IntDoubleConcurrentSkipListMap map = oneToNine();
        final ConcurrentSortedIntDoubleMap view = map.range(3, 7);
        assertTrue(view.removeIf((key, met) -> key == 2 || key == 3 || key == 8));
        assertArrayEquals(new int[] {1, 2, 4, 5, 6, 7, 8, 9}, map.keysToArray());
        assertFalse(view.removeIf((key, met) -> key < 3 || key > 7));
        assertEquals(8, map.size());
    }

    @Test
    void replaceAllThroughAViewTouchesItsMappingsOnly() {
        final IntDoubleConcurrentSkipListMap map = mapOf(1, 2, 3, 4);
        map.range(2, 3).replaceAll((key, old) -> old + 1);
        assertEquals("{1=" + value(10) + ", 2=" + value(21) + ", 3=" + value(31) + ", 4=" + value(40) + "}",
                map.toString());
    }

    @Test
    void aViewEqualsAMapWithTheSameMappingsInBothDirections() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 5);
        final IntDoubleConcurrentSkipListMap same = mapOf(3, 4, 5);
        assertTrue(view.equals(same));
        assertTrue(same.equals(view));
        assertTrue(view.equals(oneToNine().range(3, 5)));
        assertFalse(view.equals(mapOf(3, 4)));
        assertFalse(view.equals(mapOf(3, 4, 5, 6)));
        assertFalse(mapOf(3, 4, 5, 6).equals(view));
        same.put(4, value(41));
        assertFalse(view.equals(same));
        assertFalse(same.equals(view));
        assertTrue(emptyView(oneToNine()).equals(new IntDoubleConcurrentSkipListMap()));
    }

    @Test
    void theHashCodeAndTheStringOfAViewAreThoseOfItsMappings() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(3, 4);
        assertEquals(mapOf(3, 4).hashCode(), view.hashCode());
        assertEquals("{3=" + value(30) + ", 4=" + value(40) + "}", view.toString());
        assertEquals(0, emptyView(oneToNine()).hashCode());
        assertEquals("{}", emptyView(oneToNine()).toString());
    }

    @Test
    void aViewIsAConcurrentSortedMapThatIsNeitherPublicNorSerializable() {
        final ConcurrentSortedIntDoubleMap view = oneToNine().range(2, 8);
        final ConcurrentSortedIntDoubleMap narrower = view.range(3, 7);
        final ConcurrentSortedIntDoubleMap from = narrower.rangeFrom(4);
        final ConcurrentSortedIntDoubleMap upTo = from.rangeUpTo(6);
        assertArrayEquals(new int[] {4, 5, 6}, upTo.keysToArray());
        assertFalse(Serializable.class.isInstance(view));
        assertFalse(Serializable.class.isInstance(upTo));
        assertFalse(Modifier.isPublic(view.getClass().getModifiers()));
    }
}
