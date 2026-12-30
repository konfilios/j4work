// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Serializable;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.j4work.collections.primitive.map.ConcurrentSortedLongObjectMap;
import org.j4work.collections.primitive.map.LongObjectMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * The contract of the views of the sorted map, {@code range}, {@code rangeFrom} and {@code rangeUpTo}: a view is live,
 * both of its bounds are inclusive bounds on the key, it refuses an insertion outside them, and every read, removal,
 * replacement and traversal is confined to them.
 */
class LongObjectSkipListMapViewContractTest {

    private static final long ABSENT_KEY = -777;

    private static final int THREADS = 4;

    private static final int KEYS = 4_000;

    private static final String INVERTED = "firstKey (5) is greater than lastKey (3)";

    private static final String NOT_CALLED = "the function must not run";

    private static String value(long number) {
        return String.valueOf(number);
    }

    private static LongObjectConcurrentSkipListMap<String> mapOf(long... keys) {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        for (final long key : keys) {
            map.put(key, value(key * 10));
        }
        return map;
    }

    private static LongObjectConcurrentSkipListMap<String> oneToNine() {
        return mapOf(9, 1, 5, 3, 7, 2, 8, 4, 6);
    }

    private static LongObjectConcurrentSkipListMap<String> extremes() {
        return mapOf(Long.MIN_VALUE, -1, 0, 1, Long.MAX_VALUE);
    }

    private static ConcurrentSortedLongObjectMap<String> emptyView(LongObjectConcurrentSkipListMap<String> map) {
        return map.range(2, 4).range(6, 8);
    }

    private static void assertRefused(String message, Executable executable) {
        assertEquals(message, assertThrows(IllegalArgumentException.class, executable).getMessage());
    }

    private static String outside(long key) {
        return "key (" + key + ") is outside the range [3, 7] of this view";
    }

    @Test
    void aViewSeesTheChangesOfItsMapAndTheMapSeesTheChangesOfTheView() {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        final ConcurrentSortedLongObjectMap<String> view = map.range(2, 5);
        assertTrue(view.isEmpty());
        map.put(3, value(30));
        map.put(8, value(80));
        assertArrayEquals(new long[] {3}, view.keysToArray());
        view.put(4, value(40));
        assertEquals("{3=" + value(30) + ", 4=" + value(40) + ", 8=" + value(80) + "}", map.toString());
        map.put(3, value(31));
        assertEquals("{3=" + value(31) + ", 4=" + value(40) + "}", view.toString());
        map.remove(3);
        assertFalse(view.containsKey(3));
        view.remove(4);
        assertArrayEquals(new long[] {8}, map.keysToArray());
        assertTrue(view.isEmpty());
    }

    @Test
    void aViewIncludesBothOfItsBounds() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        assertArrayEquals(new long[] {3, 4, 5}, map.range(3, 5).keysToArray());
        assertArrayEquals(new long[] {3}, map.range(3, 3).keysToArray());
        assertArrayEquals(new long[] {7, 8, 9}, map.rangeFrom(7).keysToArray());
        assertArrayEquals(new long[] {1, 2, 3}, map.rangeUpTo(3).keysToArray());
    }

    @Test
    void aViewTakesTheTwoEndsOfTheKeyTypeAsBoundsAndAsKeys() {
        final LongObjectConcurrentSkipListMap<String> map = extremes();
        assertArrayEquals(map.keysToArray(), map.range(Long.MIN_VALUE, Long.MAX_VALUE).keysToArray());
        assertArrayEquals(new long[] {Long.MAX_VALUE}, map.rangeFrom(Long.MAX_VALUE).keysToArray());
        assertArrayEquals(new long[] {Long.MIN_VALUE}, map.rangeUpTo(Long.MIN_VALUE).keysToArray());
        final ConcurrentSortedLongObjectMap<String> upper = map.rangeFrom(1);
        assertEquals(OptionalLong.of(Long.MAX_VALUE), upper.findLastKey());
        upper.remove(Long.MAX_VALUE);
        assertFalse(map.containsKey(Long.MAX_VALUE));
        upper.put(Long.MAX_VALUE, value(2));
        final ConcurrentSortedLongObjectMap<String> lower = map.rangeUpTo(-1);
        assertTrue(lower.pollFirst((key, polled) -> { }));
        assertFalse(map.containsKey(Long.MIN_VALUE));
        lower.put(Long.MIN_VALUE, value(3));
        assertEquals(5, map.size());
    }

    @Test
    void anInvertedRangeIsRefusedByTheMapAndByAViewAndNamesTheBounds() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        assertRefused(INVERTED, () -> map.range(5, 3));
        assertRefused(INVERTED, () -> map.range(2, 8).range(5, 3));
        assertRefused(INVERTED, () -> emptyView(map).range(5, 3));
    }

    @Test
    void aViewOfAViewHoldsTheIntersection() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 7);
        assertArrayEquals(new long[] {3, 4, 5}, view.range(1, 5).keysToArray());
        assertArrayEquals(new long[] {5, 6, 7}, view.range(5, 9).keysToArray());
        assertArrayEquals(new long[] {3, 4, 5, 6, 7}, view.range(1, 9).keysToArray());
        assertArrayEquals(new long[] {6, 7}, view.rangeFrom(6).keysToArray());
        assertArrayEquals(new long[] {3, 4, 5, 6, 7}, view.rangeFrom(1).keysToArray());
        assertArrayEquals(new long[] {3, 4}, view.rangeUpTo(4).keysToArray());
        assertArrayEquals(new long[] {3, 4, 5, 6, 7}, view.rangeUpTo(9).keysToArray());
        assertRefused("key (2) is outside the range [3, 5] of this view", () -> view.range(1, 5).put(2, value(1)));
    }

    @Test
    void aCutThatLeavesNothingGivesAViewThatStaysEmpty() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = emptyView(map);
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertFalse(view.containsKey(3));
        assertFalse(view.containsKey(7));
        view.remove(7);
        assertEquals(OptionalLong.empty(), view.findFirstKey());
        assertEquals(OptionalLong.empty(), view.findLastKey());
        assertEquals(OptionalLong.empty(), view.findFloorKey(9));
        assertEquals(OptionalLong.empty(), view.findCeilingKey(1));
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
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        final ConcurrentSortedLongObjectMap<String> view = emptyView(map);
        assertRefused("key (3) is outside this view, which is empty", () -> view.put(3, value(1)));
        assertRefused("key (7) is outside this view, which is empty", () -> view.putIfAbsent(7, value(1)));
        assertRefused("key (5) is outside this view, which is empty",
                () -> view.computeIfAbsent(5, key -> value(1)));
        assertTrue(map.isEmpty());
    }

    @Test
    void aKeyOutsideTheBoundsIsAbsentToReads() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 7);
        assertNull(view.get(2));
        assertNull(view.get(8));
        assertEquals("none", view.getOrDefault(2, "none"));
        assertEquals("none", view.getOrDefault(8, "none"));
        assertFalse(view.containsKey(2));
        assertFalse(view.containsKey(8));
        assertEquals(value(30), view.get(3));
        assertEquals(value(70), view.getOrDefault(7, "none"));
        assertTrue(view.containsKey(3));
    }

    @Test
    void aRemovalOfAKeyOutsideTheBoundsChangesNothing() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
        assertNull(view.remove(2));
        assertNull(view.remove(8));
        assertFalse(view.remove(2, value(20)));
        assertFalse(view.remove(8, value(80)));
        assertEquals(9, map.size());
        assertEquals(value(30), view.remove(3));
        assertTrue(view.remove(7, value(70)));
        assertEquals(7, map.size());
    }

    @Test
    void aReplacementOfAKeyOutsideTheBoundsChangesNothing() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
        final String unchanged = map.toString();
        assertNull(view.replace(2, value(1)));
        assertNull(view.replace(8, value(1)));
        assertFalse(view.replace(2, value(20), value(1)));
        assertFalse(view.replace(8, value(80), value(1)));
        assertEquals(unchanged, map.toString());
        assertEquals(value(30), view.replace(3, value(1)));
        assertTrue(view.replace(7, value(70), value(2)));
        assertEquals(value(2), map.get(7));
    }

    @Test
    void computeIfPresentOutsideTheBoundsDoesNotCallItsFunction() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
        final String unchanged = map.toString();
        assertNull(view.computeIfPresent(2, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertNull(view.computeIfPresent(8, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertEquals(unchanged, map.toString());
        assertEquals("30!", view.computeIfPresent(3, (key, old) -> old + "!"));
    }

    @Test
    void putOutsideTheBoundsIsRefusedAndNamesTheKeyAndTheBounds() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.put(2, value(1)));
        assertRefused(outside(8), () -> view.put(8, value(1)));
        assertRefused(outside(-100), () -> view.put(-100, value(1)));
        assertEquals(unchanged, map.toString());
    }


    @Test
    void putIfAbsentOutsideTheBoundsIsRefused() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.putIfAbsent(2, value(1)));
        assertRefused(outside(8), () -> view.putIfAbsent(8, value(1)));
        assertRefused(outside(-100), () -> view.putIfAbsent(-100, value(1)));
        assertEquals(unchanged, map.toString());
    }


    @Test
    void computeIfAbsentOutsideTheBoundsIsRefusedWithoutACallOfItsFunction() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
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
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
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
    void computeOutsideTheBoundsIsRefusedWithoutACallOfItsFunction() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
        final String unchanged = map.toString();
        assertRefused(outside(2), () -> view.compute(2, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(8), () -> view.compute(8, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertRefused(outside(-100), () -> view.compute(-100, (key, old) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertEquals(unchanged, map.toString());
    }


    @Test
    void aNullArgumentIsReportedBeforeAKeyOutsideTheBounds() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 7);
        assertThrows(NullPointerException.class, () -> view.put(2, null));
        assertThrows(NullPointerException.class, () -> view.putIfAbsent(2, null));
        assertThrows(NullPointerException.class, () -> view.computeIfAbsent(2, null));
        assertThrows(NullPointerException.class, () -> view.compute(2, null));
        assertThrows(NullPointerException.class, () -> view.merge(2, null, (old, added) -> added));
        assertThrows(NullPointerException.class, () -> view.merge(2, value(1), null));
    }

    @Test
    void theInsertingOperationsWorkInsideTheBounds() {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
        assertNull(view.put(3, value(1)));
        assertNull(view.putIfAbsent(4, value(2)));
        assertEquals(value(3), view.computeIfAbsent(5, key -> value(3)));
        assertEquals(value(4), view.compute(6, (key, old) -> value(4)));
        assertEquals(value(5), view.merge(7, value(5), (old, added) -> added));
        assertArrayEquals(new long[] {3, 4, 5, 6, 7}, map.keysToArray());
    }

    @Test
    void puttingAllOfArraysPutsTheMappingsBeforeTheFirstKeyOutsideTheBounds() {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        assertRefused("key (9) is outside the range [2, 5] of this view",
                () -> map.range(2, 5).putAll(new long[] {3, 9, 4}, new String[] {"30", "90", "40"}));
        assertEquals("{3=30}", map.toString());
    }

    @Test
    void puttingAllOfAPrimitiveMapPutsTheMappingsBeforeTheFirstKeyOutsideTheBounds() {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        final LongObjectMap<String> source = mapOf(2, 3, 9);
        assertRefused("key (9) is outside the range [2, 5] of this view", () -> map.range(2, 5).putAll(source));
        assertArrayEquals(new long[] {2, 3}, map.keysToArray());
    }

    @Test
    void puttingAllOfABoxedMapPutsTheMappingsBeforeTheFirstKeyOutsideTheBounds() {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        final Map<Long, String> source = new LinkedHashMap<>();
        source.put(Long.valueOf(4), value(40));
        source.put(Long.valueOf(9), value(90));
        source.put(Long.valueOf(5), value(50));
        assertRefused("key (9) is outside the range [2, 5] of this view", () -> map.range(2, 5).putAll(source));
        assertArrayEquals(new long[] {4}, map.keysToArray());
    }

    @Test
    void sizeAndIsEmptyCountTheMappingsOfTheViewOnly() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 5);
        assertEquals(3, view.size());
        assertFalse(view.isEmpty());
        map.removeRange(3, 5);
        assertEquals(0, view.size());
        assertTrue(view.isEmpty());
        assertEquals(6, map.size());
    }

    @Test
    void containsValueLooksAtTheValuesOfTheViewOnly() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 7);
        assertTrue(view.containsValue(value(30)));
        assertTrue(view.containsValue(value(70)));
        assertFalse(view.containsValue(value(20)));
        assertFalse(view.containsValue(value(80)));
        assertFalse(emptyView(oneToNine()).containsValue(value(30)));
    }

    @Test
    void theEndsOfAViewAreTheEndsOfItsKeys() {
        final LongObjectConcurrentSkipListMap<String> map = mapOf(1, 3, 5, 7, 9);
        final ConcurrentSortedLongObjectMap<String> view = map.range(2, 8);
        assertEquals(OptionalLong.of(3), view.findFirstKey());
        assertEquals(OptionalLong.of(7), view.findLastKey());
        assertEquals(3, view.firstKeyOrDefault(ABSENT_KEY));
        assertEquals(7, view.lastKeyOrDefault(ABSENT_KEY));
        final ConcurrentSortedLongObjectMap<String> gap = map.range(4, 4);
        assertEquals(OptionalLong.empty(), gap.findFirstKey());
        assertEquals(OptionalLong.empty(), gap.findLastKey());
        assertEquals(ABSENT_KEY, gap.firstKeyOrDefault(ABSENT_KEY));
        assertEquals(ABSENT_KEY, gap.lastKeyOrDefault(ABSENT_KEY));
    }

    @Test
    void aNeighbourIsLookedForAmongTheKeysOfTheViewOnly() {
        final ConcurrentSortedLongObjectMap<String> view = mapOf(1, 3, 5, 7, 9).range(2, 8);
        assertEquals(OptionalLong.of(7), view.findFloorKey(100));
        assertEquals(OptionalLong.of(7), view.findLowerKey(100));
        assertEquals(OptionalLong.of(3), view.findCeilingKey(-100));
        assertEquals(OptionalLong.of(3), view.findHigherKey(-100));
        assertEquals(OptionalLong.empty(), view.findFloorKey(1));
        assertEquals(OptionalLong.empty(), view.findLowerKey(3));
        assertEquals(OptionalLong.empty(), view.findCeilingKey(9));
        assertEquals(OptionalLong.empty(), view.findHigherKey(7));
        assertEquals(OptionalLong.of(5), view.findFloorKey(6));
        assertEquals(OptionalLong.of(5), view.findCeilingKey(4));
        assertEquals(OptionalLong.of(3), view.findLowerKey(5));
        assertEquals(OptionalLong.of(7), view.findHigherKey(5));
    }

    @Test
    void aNeighbourOrDefaultIsLookedForAmongTheKeysOfTheViewOnly() {
        final ConcurrentSortedLongObjectMap<String> view = mapOf(1, 3, 5, 7, 9).range(2, 8);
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
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 6);
        map.put(3, value(33));
        map.put(6, value(66));
        final List<Object> handed = new ArrayList<>();
        assertTrue(view.pollFirst((key, polled) -> handed.addAll(List.of(key, polled))));
        assertTrue(view.pollLast((key, polled) -> handed.addAll(List.of(key, polled))));
        assertTrue(view.pollFirst((key, polled) -> handed.addAll(List.of(key, polled))));
        assertTrue(view.pollLast((key, polled) -> handed.addAll(List.of(key, polled))));
        assertEquals(List.of(Long.valueOf(3), value(33), Long.valueOf(6), value(66),
                Long.valueOf(4), value(40), Long.valueOf(5), value(50)), handed);
        assertFalse(view.pollFirst((key, polled) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertFalse(view.pollLast((key, polled) -> {
            throw new AssertionError(NOT_CALLED);
        }));
        assertArrayEquals(new long[] {1, 2, 7, 8, 9}, map.keysToArray());
    }

    @Test
    void threadsPollingThroughAViewGetEachMappingOfTheViewExactlyOnce() throws Exception {
        final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
        for (long key = 0; key < KEYS; key++) {
            map.put(key, value(key * 3));
        }
        final ConcurrentSortedLongObjectMap<String> view = map.range(10, KEYS - 11);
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
        assertEquals(20, map.size());
    }

    private static List<Long> pollAll(ConcurrentSortedLongObjectMap<String> view, boolean ascending) {
        final List<Long> keys = new ArrayList<>();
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

    private static void record(List<Long> keys, long key, String polled) {
        assertEquals(value(key * 3), polled, "a polled key came with another mapping's value");
        keys.add(key);
    }

    @Test
    void aRangeOperationRefusesAnInvertedPairOnAViewAndOnAnEmptyView() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        assertEveryRangeOperationRefusesAnInvertedPair(map.range(2, 8));
        assertEveryRangeOperationRefusesAnInvertedPair(emptyView(map));
        assertEquals(9, map.size());
    }

    private static void assertEveryRangeOperationRefusesAnInvertedPair(ConcurrentSortedLongObjectMap<String> view) {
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
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 7);
        assertArrayEquals(new long[] {3, 4, 5}, view.keysToArray(1, 5));
        assertArrayEquals(new long[] {5, 6, 7}, view.keyStream(5, 9).toArray());
        final List<Object> seen = new ArrayList<>();
        view.forEach(1, 4, (key, met) -> seen.addAll(List.of(key, met)));
        assertEquals(List.of(Long.valueOf(3), value(30), Long.valueOf(4), value(40)), seen);
        final List<Long> tested = new ArrayList<>();
        assertFalse(view.forEachWhile(1, 9, (key, met) -> {
            tested.add(key);
            return key < 4;
        }));
        assertEquals(Arrays.stream(new long[] {3, 4}).boxed().toList(), tested);
    }

    @Test
    void aDescendingRangeOperationWorksOnTheIntersectionWithTheView() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 7);
        assertArrayEquals(new long[] {5, 4, 3}, view.keysToArrayDescending(1, 5));
        assertArrayEquals(new long[] {7, 6, 5}, view.keyStreamDescending(5, 9).toArray());
        final List<Long> seen = new ArrayList<>();
        view.forEachDescending(1, 9, (key, met) -> seen.add(key));
        assertEquals(Arrays.stream(new long[] {7, 6, 5, 4, 3}).boxed().toList(), seen);
        final List<Long> tested = new ArrayList<>();
        assertFalse(view.forEachWhileDescending(1, 9, (key, met) -> {
            tested.add(key);
            return key > 6;
        }));
        assertEquals(Arrays.stream(new long[] {7, 6}).boxed().toList(), tested);
    }

    @Test
    void aRangeOperationThatMissesTheViewDoesNothing() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        assertRangeOperationsFindNothing(map.range(3, 5), 7, 9);
        assertRangeOperationsFindNothing(map.range(5, 7), 1, 3);
        assertRangeOperationsFindNothing(emptyView(map), 1, 9);
        assertEquals(9, map.size());
    }

    private static void assertRangeOperationsFindNothing(
            ConcurrentSortedLongObjectMap<String> view, long first, long last) {
        final List<Long> seen = new ArrayList<>();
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
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        assertTrue(map.range(3, 7).removeRange(1, 4));
        assertArrayEquals(new long[] {1, 2, 5, 6, 7, 8, 9}, map.keysToArray());
        assertTrue(map.range(3, 7).removeRange(6, 9));
        assertArrayEquals(new long[] {1, 2, 5, 8, 9}, map.keysToArray());
    }

    @Test
    void forEachAndForEachWhileOfAViewShowItsMappingsAscending() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 5);
        final List<Object> seen = new ArrayList<>();
        view.forEach((key, met) -> seen.addAll(List.of(key, met)));
        assertEquals(List.of(Long.valueOf(3), value(30), Long.valueOf(4), value(40),
                Long.valueOf(5), value(50)), seen);
        assertFalse(view.forEachWhile((key, met) -> key < 4));
        assertTrue(view.forEachWhile((key, met) -> key < 6 && key > 2));
    }

    @Test
    void theKeyTraversalsOfAViewShowItsKeysAscending() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 5);
        final long[] expected = {3, 4, 5};
        assertArrayEquals(expected, view.keysToArray());
        assertArrayEquals(expected, view.keyStream().toArray());
        assertArrayEquals(expected, view.keyStream().parallel().toArray());
        final PrimitiveIterator.OfLong keys = view.keyIterator();
        for (final long key : expected) {
            assertEquals(key, keys.nextLong());
        }
        assertFalse(keys.hasNext());
    }

    @Test
    void theValueTraversalsOfAViewShowTheValuesOfItsMappingsInKeyOrder() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 5);
        final List<String> expected = List.of(value(30), value(40), value(50));
        final Iterator<String> values = view.valueIterator();
        for (final String met : expected) {
            assertEquals(met, values.next());
        }
        assertFalse(values.hasNext());
        assertEquals(expected, view.valueStream().toList());
        assertEquals(expected, view.stream((key, met) -> met).toList());
        final String[] longer = {"a", "b", "c", "d", "e"};
        assertSame(longer, view.valuesToArray(longer));
        assertArrayEquals(new String[] {"30", "40", "50", null, "e"}, longer);
        assertArrayEquals(expected.toArray(new String[0]), view.valuesToArray(new String[1]));
    }

    @Test
    void clearingAViewRemovesItsMappingsOnly() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        map.range(3, 7).clear();
        assertArrayEquals(new long[] {1, 2, 8, 9}, map.keysToArray());
    }

    @Test
    void removeIfThroughAViewTouchesItsMappingsOnly() {
        final LongObjectConcurrentSkipListMap<String> map = oneToNine();
        final ConcurrentSortedLongObjectMap<String> view = map.range(3, 7);
        assertTrue(view.removeIf((key, met) -> key == 2 || key == 3 || key == 8));
        assertArrayEquals(new long[] {1, 2, 4, 5, 6, 7, 8, 9}, map.keysToArray());
        assertFalse(view.removeIf((key, met) -> key < 3 || key > 7));
        assertEquals(8, map.size());
    }

    @Test
    void replaceAllThroughAViewTouchesItsMappingsOnly() {
        final LongObjectConcurrentSkipListMap<String> map = mapOf(1, 2, 3, 4);
        map.range(2, 3).replaceAll((key, old) -> old + "!");
        assertEquals("{1=10, 2=20!, 3=30!, 4=40}", map.toString());
    }

    @Test
    void aViewEqualsAMapWithTheSameMappingsInBothDirections() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 5);
        final LongObjectConcurrentSkipListMap<String> same = mapOf(3, 4, 5);
        assertTrue(view.equals(same));
        assertTrue(same.equals(view));
        assertTrue(view.equals(oneToNine().range(3, 5)));
        assertFalse(view.equals(mapOf(3, 4)));
        assertFalse(view.equals(mapOf(3, 4, 5, 6)));
        assertFalse(mapOf(3, 4, 5, 6).equals(view));
        same.put(4, value(41));
        assertFalse(view.equals(same));
        assertFalse(same.equals(view));
        assertTrue(emptyView(oneToNine()).equals(new LongObjectConcurrentSkipListMap<>()));
    }

    @Test
    void theHashCodeAndTheStringOfAViewAreThoseOfItsMappings() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(3, 4);
        assertEquals(mapOf(3, 4).hashCode(), view.hashCode());
        assertEquals("{3=" + value(30) + ", 4=" + value(40) + "}", view.toString());
        assertEquals(0, emptyView(oneToNine()).hashCode());
        assertEquals("{}", emptyView(oneToNine()).toString());
    }

    @Test
    void aViewIsAConcurrentSortedMapThatIsNeitherPublicNorSerializable() {
        final ConcurrentSortedLongObjectMap<String> view = oneToNine().range(2, 8);
        final ConcurrentSortedLongObjectMap<String> narrower = view.range(3, 7);
        final ConcurrentSortedLongObjectMap<String> from = narrower.rangeFrom(4);
        final ConcurrentSortedLongObjectMap<String> upTo = from.rangeUpTo(6);
        assertArrayEquals(new long[] {4, 5, 6}, upTo.keysToArray());
        assertFalse(Serializable.class.isInstance(view));
        assertFalse(Serializable.class.isInstance(upTo));
        assertFalse(Modifier.isPublic(view.getClass().getModifiers()));
    }
}
