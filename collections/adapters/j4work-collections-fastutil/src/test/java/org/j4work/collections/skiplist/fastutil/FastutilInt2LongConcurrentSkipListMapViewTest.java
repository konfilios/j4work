// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.ints.Int2LongSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.BiFunction;
import java.util.function.LongBinaryOperator;
import org.junit.jupiter.api.Test;

/**
 * The range views of the sorted map adapter by hand: the empty ranges, the two ends of the type, the views of a view
 * that fastutil's tree map rejects, keys outside the range, the default return value of a view, the ends of an empty
 * entry set, and that a view and its map see each other's writes.
 */
class FastutilInt2LongConcurrentSkipListMapViewTest {

    private static final int FIVE = 5;
    private static final int TEN = 10;
    private static final int FIFTEEN = 15;
    private static final int TWENTY = 20;
    private static final int THIRTY = 30;
    private static final long SEVEN = 7;
    private static final long OTHER_DEFAULT = -9;

    private static FastutilInt2LongConcurrentSkipListMap filled() {
        return Int2LongSortedMapData.derivedMap(
                Integer.MIN_VALUE, FIVE, TEN, FIFTEEN, TWENTY, THIRTY, Integer.MAX_VALUE);
    }

    private static void assertNothingIn(Int2LongSortedMap view) {
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertEquals(List.of(), Int2LongSortedMapData.contents(view));
        assertEquals(0, view.hashCode());
        assertEquals("{}", view.toString());
        assertEquals(0, view.keySet().toIntArray().length);
        assertEquals(0, view.values().toLongArray().length);
        assertThrows(NoSuchElementException.class, view::firstIntKey);
        assertThrows(NoSuchElementException.class, view::lastIntKey);
    }

    /**
     * fastutil's tree map returns null for the ends of an empty entry set; the adapter throws, as {@code SortedSet}
     * asks and as fastutil's linked map does.
     */
    @Test
    void theEndsOfAnEmptyEntrySetAreRefused() {
        final ObjectSortedSet<Int2LongMap.Entry> ofTheMap =
                new FastutilInt2LongConcurrentSkipListMap().int2LongEntrySet();
        assertThrows(NoSuchElementException.class, ofTheMap::first);
        assertThrows(NoSuchElementException.class, ofTheMap::last);
        final ObjectSortedSet<Int2LongMap.Entry> ofAView = filled().subMap(TEN, TEN).int2LongEntrySet();
        assertThrows(NoSuchElementException.class, ofAView::first);
        assertThrows(NoSuchElementException.class, ofAView::last);
    }

    @Test
    void theEmptyRangesHoldNothingAndTakeNothing() {
        assertNothingIn(filled().headMap(Integer.MIN_VALUE));
        assertNothingIn(filled().subMap(Integer.MIN_VALUE, Integer.MIN_VALUE));
        final Int2LongSortedMap view = filled().subMap(TEN, TEN);
        assertNothingIn(view);
        assertFalse(view.containsKey(TEN));
        assertThrows(IllegalArgumentException.class, () -> view.put(TEN, SEVEN));
    }

    @Test
    void theEndsOfTheTypeAreReached() {
        final FastutilInt2LongConcurrentSkipListMap map = filled();
        assertEquals(Integer.MIN_VALUE, map.headMap(Integer.MIN_VALUE + 1).lastIntKey());
        assertEquals(Integer.MAX_VALUE, map.tailMap(Integer.MAX_VALUE).firstIntKey());
        assertTrue(map.tailMap(TEN).containsKey(Integer.MAX_VALUE));
        assertFalse(map.subMap(TEN, Integer.MAX_VALUE).containsKey(Integer.MAX_VALUE));
    }

    @Test
    void aViewOfAViewIsCutToItAndRefusedWhenItLiesBeyond() {
        final Int2LongSortedMap view = filled().subMap(TEN, TWENTY);
        assertEquals("{10}", view.subMap(FIVE, FIFTEEN).keySet().toString());
        assertEquals("{10, 15}", view.headMap(THIRTY).keySet().toString());
        assertEquals("{10, 15}", view.tailMap(FIVE).keySet().toString());
        assertThrows(IllegalArgumentException.class, () -> view.subMap(THIRTY, Integer.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> view.headMap(FIVE));
        assertThrows(IllegalArgumentException.class, () -> view.tailMap(THIRTY));
        assertThrows(IllegalArgumentException.class, () -> view.keySet().headSet(FIVE));
        assertNothingIn(view.tailMap(TWENTY));
    }

    @Test
    void aStoreOutsideTheRangeIsRefusedWithTheKeyAndTheRange() {
        final FastutilInt2LongConcurrentSkipListMap map = filled();
        final Int2LongSortedMap view = map.subMap(TEN, TWENTY);
        final int outside = TWENTY + 1;
        final LongBinaryOperator typed = (old, given) -> given;
        final BiFunction<Integer, Long, Long> boxed = (given, old) -> Long.valueOf(SEVEN);
        final String message = String.valueOf(
                assertThrows(IllegalArgumentException.class, () -> view.put(outside, SEVEN)).getMessage());
        assertTrue(message.contains("21") && message.contains("[10, 20)"), message);
        assertThrows(IllegalArgumentException.class, () -> view.putIfAbsent(outside, SEVEN));
        assertThrows(IllegalArgumentException.class, () -> view.mergeLong(outside, SEVEN, typed));
        assertThrows(IllegalArgumentException.class, () -> view.compute(outside, boxed));
        assertFalse(map.containsKey(outside));
    }

    @Test
    void aKeyOutsideTheRangeIsAbsentForReadsAndRemovals() {
        final FastutilInt2LongConcurrentSkipListMap map = filled();
        final Int2LongSortedMap view = map.subMap(TEN, TWENTY);
        view.defaultReturnValue(OTHER_DEFAULT);
        assertEquals(OTHER_DEFAULT, view.get(FIVE));
        assertEquals(OTHER_DEFAULT, view.remove(TWENTY));
        assertEquals(OTHER_DEFAULT, view.replace(FIVE, SEVEN));
        assertFalse(view.keySet().remove(FIVE));
        assertTrue(map.containsKey(FIVE));
        assertTrue(map.containsKey(TWENTY));
    }

    @Test
    void theDefaultReturnValueOfAViewStartsAsThatOfItsMapAndIsThenItsOwn() {
        final FastutilInt2LongConcurrentSkipListMap map = filled();
        map.defaultReturnValue(SEVEN);
        final Int2LongSortedMap view = map.headMap(TWENTY);
        assertEquals(SEVEN, view.defaultReturnValue());
        view.defaultReturnValue(OTHER_DEFAULT);
        assertEquals(SEVEN, map.defaultReturnValue());
        map.defaultReturnValue(0);
        assertEquals(OTHER_DEFAULT, view.get((int) 1));
    }

    @Test
    void aViewAndItsMapSeeEachOthersWrites() {
        final FastutilInt2LongConcurrentSkipListMap map = filled();
        final Int2LongSortedMap view = map.subMap(TEN, TWENTY);
        final int eleven = TEN + 1;
        map.put(eleven, SEVEN);
        assertEquals(SEVEN, view.get(eleven));
        assertEquals(3, view.size());
        view.remove(TEN);
        assertFalse(map.containsKey(TEN));
        view.int2LongEntrySet().first().setValue(OTHER_DEFAULT);
        assertEquals(OTHER_DEFAULT, map.get(eleven));
        view.clear();
        assertNothingIn(view);
        assertEquals(List.of(Integer.MIN_VALUE, Integer.valueOf(FIVE), Integer.valueOf(TWENTY),
                Integer.valueOf(THIRTY), Integer.MAX_VALUE), IntSortedSetData.contents(map.keySet()));
    }

    @Test
    void setValueOfAnEntryEntersTheKeyAgainWhenItWasRemovedMeanwhile() {
        final FastutilInt2LongConcurrentSkipListMap map = filled();
        final Int2LongMap.Entry entry = map.subMap(TEN, TWENTY).int2LongEntrySet().first();
        map.remove(TEN);
        entry.setValue(SEVEN);
        assertTrue(map.containsKey(TEN));
        assertEquals(SEVEN, map.get(TEN));
    }

    /**
     * fastutil builds these methods from {@code size()} followed by that many steps of an iterator, so a map that
     * shrinks in between would fail or give zeros at the end of an array.
     */
    @Test
    void theTraversalsOfAViewReturnWhatTheWalkMeetsAlthoughTheCountWasHigher() {
        final FastutilInt2LongConcurrentSkipListMap plain = Int2LongSortedMapData.derivedMap(TEN, FIFTEEN);
        final Int2LongSortedMap view = new OvercountingInt2LongSkipListMap(plain).headMap(TWENTY);
        assertEquals(2 + OvercountingInt2LongSkipListMap.SURPLUS, view.size());
        assertEquals(plain.toString(), view.toString());
        assertEquals(plain.hashCode(), view.hashCode());
        assertEquals(plain.keySet().toString(), view.keySet().toString());
        assertEquals(plain.keySet().hashCode(), view.keySet().hashCode());
        assertArrayEquals(new int[] {TEN, FIFTEEN}, view.keySet().toIntArray());
        assertArrayEquals(new int[] {TEN, FIFTEEN}, view.keySet().toArray(new int[0]));
        assertEquals(2, view.keySet().toArray().length);
        assertEquals(2, view.keySet().toArray(new Integer[0]).length);
        assertEquals(plain.int2LongEntrySet().toString(), view.int2LongEntrySet().toString());
        assertEquals(plain.int2LongEntrySet().hashCode(), view.int2LongEntrySet().hashCode());
        assertEquals(2, view.int2LongEntrySet().toArray().length);
        assertEquals(plain.values().toString(), view.values().toString());
        assertArrayEquals(plain.values().toLongArray(), view.values().toLongArray());
        assertArrayEquals(plain.values().toLongArray(), view.values().toArray(new long[0]));
        assertEquals(2, view.values().toArray().length);
        assertEquals(2, view.values().toArray(new Long[0]).length);
        final FastutilInt2LongConcurrentSkipListMap copy = new FastutilInt2LongConcurrentSkipListMap();
        copy.putAll(view);
        assertEquals(plain, copy);
    }

    /**
     * fastutil's tree map returns the default return value of the map here, and that of the view in every other case.
     */
    @Test
    void putThroughAViewOfAnEmptyMapReturnsTheDefaultOfTheView() {
        final FastutilInt2LongConcurrentSkipListMap map = new FastutilInt2LongConcurrentSkipListMap();
        final Int2LongSortedMap view = map.tailMap(FIVE);
        view.defaultReturnValue(77);
        assertEquals(77, view.put(TEN, 1));
        assertEquals(1, view.put(TEN, 2));
    }
}
