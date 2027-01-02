// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongSortedMap;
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
class FastutilLong2LongConcurrentSkipListMapViewTest {

    private static final long FIVE = 5;
    private static final long TEN = 10;
    private static final long FIFTEEN = 15;
    private static final long TWENTY = 20;
    private static final long THIRTY = 30;
    private static final long SEVEN = 7;
    private static final long OTHER_DEFAULT = -9;

    private static FastutilLong2LongConcurrentSkipListMap filled() {
        return Long2LongSortedMapData.derivedMap(
                Long.MIN_VALUE, FIVE, TEN, FIFTEEN, TWENTY, THIRTY, Long.MAX_VALUE);
    }

    private static void assertNothingIn(Long2LongSortedMap view) {
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertEquals(List.of(), Long2LongSortedMapData.contents(view));
        assertEquals(0, view.hashCode());
        assertEquals("{}", view.toString());
        assertEquals(0, view.keySet().toLongArray().length);
        assertEquals(0, view.values().toLongArray().length);
        assertThrows(NoSuchElementException.class, view::firstLongKey);
        assertThrows(NoSuchElementException.class, view::lastLongKey);
    }

    /**
     * fastutil's tree map returns null for the ends of an empty entry set; the adapter throws, as {@code SortedSet}
     * asks and as fastutil's linked map does.
     */
    @Test
    void theEndsOfAnEmptyEntrySetAreRefused() {
        final ObjectSortedSet<Long2LongMap.Entry> ofTheMap =
                new FastutilLong2LongConcurrentSkipListMap().long2LongEntrySet();
        assertThrows(NoSuchElementException.class, ofTheMap::first);
        assertThrows(NoSuchElementException.class, ofTheMap::last);
        final ObjectSortedSet<Long2LongMap.Entry> ofAView = filled().subMap(TEN, TEN).long2LongEntrySet();
        assertThrows(NoSuchElementException.class, ofAView::first);
        assertThrows(NoSuchElementException.class, ofAView::last);
    }

    @Test
    void theEmptyRangesHoldNothingAndTakeNothing() {
        assertNothingIn(filled().headMap(Long.MIN_VALUE));
        assertNothingIn(filled().subMap(Long.MIN_VALUE, Long.MIN_VALUE));
        final Long2LongSortedMap view = filled().subMap(TEN, TEN);
        assertNothingIn(view);
        assertFalse(view.containsKey(TEN));
        assertThrows(IllegalArgumentException.class, () -> view.put(TEN, SEVEN));
    }

    @Test
    void theEndsOfTheTypeAreReached() {
        final FastutilLong2LongConcurrentSkipListMap map = filled();
        assertEquals(Long.MIN_VALUE, map.headMap(Long.MIN_VALUE + 1).lastLongKey());
        assertEquals(Long.MAX_VALUE, map.tailMap(Long.MAX_VALUE).firstLongKey());
        assertTrue(map.tailMap(TEN).containsKey(Long.MAX_VALUE));
        assertFalse(map.subMap(TEN, Long.MAX_VALUE).containsKey(Long.MAX_VALUE));
    }

    @Test
    void aViewOfAViewIsCutToItAndRefusedWhenItLiesBeyond() {
        final Long2LongSortedMap view = filled().subMap(TEN, TWENTY);
        assertEquals("{10}", view.subMap(FIVE, FIFTEEN).keySet().toString());
        assertEquals("{10, 15}", view.headMap(THIRTY).keySet().toString());
        assertEquals("{10, 15}", view.tailMap(FIVE).keySet().toString());
        assertThrows(IllegalArgumentException.class, () -> view.subMap(THIRTY, Long.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> view.headMap(FIVE));
        assertThrows(IllegalArgumentException.class, () -> view.tailMap(THIRTY));
        assertThrows(IllegalArgumentException.class, () -> view.keySet().headSet(FIVE));
        assertNothingIn(view.tailMap(TWENTY));
    }

    @Test
    void aStoreOutsideTheRangeIsRefusedWithTheKeyAndTheRange() {
        final FastutilLong2LongConcurrentSkipListMap map = filled();
        final Long2LongSortedMap view = map.subMap(TEN, TWENTY);
        final long outside = TWENTY + 1;
        final LongBinaryOperator typed = (old, given) -> given;
        final BiFunction<Long, Long, Long> boxed = (given, old) -> Long.valueOf(SEVEN);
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
        final FastutilLong2LongConcurrentSkipListMap map = filled();
        final Long2LongSortedMap view = map.subMap(TEN, TWENTY);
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
        final FastutilLong2LongConcurrentSkipListMap map = filled();
        map.defaultReturnValue(SEVEN);
        final Long2LongSortedMap view = map.headMap(TWENTY);
        assertEquals(SEVEN, view.defaultReturnValue());
        view.defaultReturnValue(OTHER_DEFAULT);
        assertEquals(SEVEN, map.defaultReturnValue());
        map.defaultReturnValue(0);
        assertEquals(OTHER_DEFAULT, view.get((long) 1));
    }

    @Test
    void aViewAndItsMapSeeEachOthersWrites() {
        final FastutilLong2LongConcurrentSkipListMap map = filled();
        final Long2LongSortedMap view = map.subMap(TEN, TWENTY);
        final long eleven = TEN + 1;
        map.put(eleven, SEVEN);
        assertEquals(SEVEN, view.get(eleven));
        assertEquals(3, view.size());
        view.remove(TEN);
        assertFalse(map.containsKey(TEN));
        view.long2LongEntrySet().first().setValue(OTHER_DEFAULT);
        assertEquals(OTHER_DEFAULT, map.get(eleven));
        view.clear();
        assertNothingIn(view);
        assertEquals(List.of(Long.MIN_VALUE, Long.valueOf(FIVE), Long.valueOf(TWENTY),
                Long.valueOf(THIRTY), Long.MAX_VALUE), LongSortedSetData.contents(map.keySet()));
    }

    @Test
    void setValueOfAnEntryEntersTheKeyAgainWhenItWasRemovedMeanwhile() {
        final FastutilLong2LongConcurrentSkipListMap map = filled();
        final Long2LongMap.Entry entry = map.subMap(TEN, TWENTY).long2LongEntrySet().first();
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
        final FastutilLong2LongConcurrentSkipListMap plain = Long2LongSortedMapData.derivedMap(TEN, FIFTEEN);
        final Long2LongSortedMap view = new OvercountingLong2LongSkipListMap(plain).headMap(TWENTY);
        assertEquals(2 + OvercountingLong2LongSkipListMap.SURPLUS, view.size());
        assertEquals(plain.toString(), view.toString());
        assertEquals(plain.hashCode(), view.hashCode());
        assertEquals(plain.keySet().toString(), view.keySet().toString());
        assertEquals(plain.keySet().hashCode(), view.keySet().hashCode());
        assertArrayEquals(new long[] {TEN, FIFTEEN}, view.keySet().toLongArray());
        assertArrayEquals(new long[] {TEN, FIFTEEN}, view.keySet().toArray(new long[0]));
        assertEquals(2, view.keySet().toArray().length);
        assertEquals(2, view.keySet().toArray(new Long[0]).length);
        assertEquals(plain.long2LongEntrySet().toString(), view.long2LongEntrySet().toString());
        assertEquals(plain.long2LongEntrySet().hashCode(), view.long2LongEntrySet().hashCode());
        assertEquals(2, view.long2LongEntrySet().toArray().length);
        assertEquals(plain.values().toString(), view.values().toString());
        assertArrayEquals(plain.values().toLongArray(), view.values().toLongArray());
        assertArrayEquals(plain.values().toLongArray(), view.values().toArray(new long[0]));
        assertEquals(2, view.values().toArray().length);
        assertEquals(2, view.values().toArray(new Long[0]).length);
        final FastutilLong2LongConcurrentSkipListMap copy = new FastutilLong2LongConcurrentSkipListMap();
        copy.putAll(view);
        assertEquals(plain, copy);
    }

    /**
     * fastutil's tree map returns the default return value of the map here, and that of the view in every other case.
     */
    @Test
    void putThroughAViewOfAnEmptyMapReturnsTheDefaultOfTheView() {
        final FastutilLong2LongConcurrentSkipListMap map = new FastutilLong2LongConcurrentSkipListMap();
        final Long2LongSortedMap view = map.tailMap(FIVE);
        view.defaultReturnValue(77);
        assertEquals(77, view.put(TEN, 1));
        assertEquals(1, view.put(TEN, 2));
    }
}
