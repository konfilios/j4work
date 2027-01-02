// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.BiFunction;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The range views of the sorted map adapter with object values by hand: the empty ranges, the two ends of the type,
 * the views of a view that fastutil's tree map rejects, keys outside the range, the default return value of a view, the
 * ends of an empty entry set, and that a view and its map see each other's writes, null values among them.
 */
class FastutilLong2ObjectConcurrentSkipListMapViewTest {

    private static final long FIVE = 5;
    private static final long TEN = 10;
    private static final long FIFTEEN = 15;
    private static final long TWENTY = 20;
    private static final long THIRTY = 30;
    private static final String SEVEN = "seven";
    private static final String OTHER_DEFAULT = "the default";

    private static FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> filled() {
        return Long2ObjectSortedMapData.derivedMap(
                Long.MIN_VALUE, FIVE, TEN, FIFTEEN, TWENTY, THIRTY, Long.MAX_VALUE);
    }

    private static void assertNothingIn(Long2ObjectSortedMap<@Nullable String> view) {
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertEquals(List.of(), Long2ObjectSortedMapData.contents(view));
        assertEquals(0, view.hashCode());
        assertEquals("{}", view.toString());
        assertEquals(0, view.keySet().toLongArray().length);
        assertEquals(0, view.values().toArray().length);
        assertThrows(NoSuchElementException.class, view::firstLongKey);
        assertThrows(NoSuchElementException.class, view::lastLongKey);
    }

    /**
     * fastutil's tree map returns null for the ends of an empty entry set; the adapter throws, as {@code SortedSet}
     * asks and as fastutil's linked map does.
     */
    @Test
    void theEndsOfAnEmptyEntrySetAreRefused() {
        final ObjectSortedSet<Long2ObjectMap.Entry<String>> ofTheMap =
                new FastutilLong2ObjectConcurrentSkipListMap<String>().long2ObjectEntrySet();
        assertThrows(NoSuchElementException.class, ofTheMap::first);
        assertThrows(NoSuchElementException.class, ofTheMap::last);
        final ObjectSortedSet<Long2ObjectMap.Entry<@Nullable String>> ofAView =
                filled().subMap(TEN, TEN).long2ObjectEntrySet();
        assertThrows(NoSuchElementException.class, ofAView::first);
        assertThrows(NoSuchElementException.class, ofAView::last);
    }

    @Test
    void theEmptyRangesHoldNothingAndTakeNothing() {
        assertNothingIn(filled().headMap(Long.MIN_VALUE));
        assertNothingIn(filled().subMap(Long.MIN_VALUE, Long.MIN_VALUE));
        final Long2ObjectSortedMap<@Nullable String> view = filled().subMap(TEN, TEN);
        assertNothingIn(view);
        assertFalse(view.containsKey(TEN));
        assertThrows(IllegalArgumentException.class, () -> view.put(TEN, SEVEN));
        assertThrows(IllegalArgumentException.class, () -> view.put(TEN, null));
    }

    @Test
    void theEndsOfTheTypeAreReached() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
        assertEquals(Long.MIN_VALUE, map.headMap(Long.MIN_VALUE + 1).lastLongKey());
        assertEquals(Long.MAX_VALUE, map.tailMap(Long.MAX_VALUE).firstLongKey());
        assertTrue(map.tailMap(TEN).containsKey(Long.MAX_VALUE));
        assertFalse(map.subMap(TEN, Long.MAX_VALUE).containsKey(Long.MAX_VALUE));
    }

    @Test
    void aViewOfAViewIsCutToItAndRefusedWhenItLiesBeyond() {
        final Long2ObjectSortedMap<@Nullable String> view = filled().subMap(TEN, TWENTY);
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
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
        final Long2ObjectSortedMap<@Nullable String> view = map.subMap(TEN, TWENTY);
        final long outside = TWENTY + 1;
        final BiFunction<@Nullable String, @Nullable String, @Nullable String> merging = (old, given) -> given;
        final BiFunction<Long, @Nullable String, @Nullable String> computing = (given, old) -> SEVEN;
        final String message = String.valueOf(
                assertThrows(IllegalArgumentException.class, () -> view.put(outside, SEVEN)).getMessage());
        assertTrue(message.contains("21") && message.contains("[10, 20)"), message);
        assertThrows(IllegalArgumentException.class, () -> view.putIfAbsent(outside, SEVEN));
        assertThrows(IllegalArgumentException.class, () -> view.merge(outside, SEVEN, merging));
        assertThrows(IllegalArgumentException.class, () -> view.compute(outside, computing));
        assertFalse(map.containsKey(outside));
    }

    @Test
    void aKeyOutsideTheRangeIsAbsentForReadsAndRemovals() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
        final Long2ObjectSortedMap<@Nullable String> view = map.subMap(TEN, TWENTY);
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
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
        map.defaultReturnValue(SEVEN);
        final Long2ObjectSortedMap<@Nullable String> view = map.headMap(TWENTY);
        assertEquals(SEVEN, view.defaultReturnValue());
        view.defaultReturnValue(OTHER_DEFAULT);
        assertEquals(SEVEN, map.defaultReturnValue());
        map.defaultReturnValue(null);
        assertEquals(OTHER_DEFAULT, view.get((long) 1));
    }

    @Test
    void aViewAndItsMapSeeEachOthersWrites() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
        final Long2ObjectSortedMap<@Nullable String> view = map.subMap(TEN, TWENTY);
        final long eleven = TEN + 1;
        map.put(eleven, null);
        assertNull(view.get(eleven));
        assertTrue(view.containsKey(eleven));
        assertEquals(3, view.size());
        view.remove(TEN);
        assertFalse(map.containsKey(TEN));
        view.long2ObjectEntrySet().first().setValue(OTHER_DEFAULT);
        assertEquals(OTHER_DEFAULT, map.get(eleven));
        view.clear();
        assertNothingIn(view);
        assertEquals(List.of(Long.MIN_VALUE, Long.valueOf(FIVE), Long.valueOf(TWENTY),
                Long.valueOf(THIRTY), Long.MAX_VALUE), LongSortedSetData.contents(map.keySet()));
    }

    @Test
    void setValueOfAnEntryEntersTheKeyAgainWhenItWasRemovedMeanwhile() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map = filled();
        final Long2ObjectMap.Entry<@Nullable String> entry =
                map.subMap(TEN, TWENTY).long2ObjectEntrySet().first();
        map.remove(TEN);
        entry.setValue(null);
        assertTrue(map.containsKey(TEN));
        assertNull(map.get(TEN));
    }

    /**
     * fastutil builds these methods from {@code size()} followed by that many steps of an iterator, so a map that
     * shrinks in between would fail or give nulls at the end of an array.
     */
    @Test
    void theTraversalsOfAViewReturnWhatTheWalkMeetsAlthoughTheCountWasHigher() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> plain =
                Long2ObjectSortedMapData.derivedMap(TEN, FIFTEEN);
        final Long2ObjectSortedMap<@Nullable String> view =
                new OvercountingLong2ObjectSkipListMap<@Nullable String>(plain).headMap(TWENTY);
        assertEquals(2 + OvercountingLong2ObjectSkipListMap.SURPLUS, view.size());
        assertEquals(plain.toString(), view.toString());
        assertEquals(plain.hashCode(), view.hashCode());
        assertEquals(plain.keySet().toString(), view.keySet().toString());
        assertEquals(plain.keySet().hashCode(), view.keySet().hashCode());
        assertArrayEquals(new long[] {TEN, FIFTEEN}, view.keySet().toLongArray());
        assertArrayEquals(new long[] {TEN, FIFTEEN}, view.keySet().toArray(new long[0]));
        assertEquals(2, view.keySet().toArray().length);
        assertEquals(2, view.keySet().toArray(new Long[0]).length);
        assertEquals(plain.long2ObjectEntrySet().toString(), view.long2ObjectEntrySet().toString());
        assertEquals(plain.long2ObjectEntrySet().hashCode(), view.long2ObjectEntrySet().hashCode());
        assertEquals(2, view.long2ObjectEntrySet().toArray().length);
        assertEquals(plain.values().toString(), view.values().toString());
        assertArrayEquals(plain.values().toArray(), view.values().toArray());
        assertEquals(2, view.values().toArray(new String[0]).length);
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> copy =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        copy.putAll(view);
        assertEquals(plain, copy);
    }

    /**
     * fastutil's tree map returns the default return value of the map here, and that of the view in every other case.
     */
    @Test
    void putThroughAViewOfAnEmptyMapReturnsTheDefaultOfTheView() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        final Long2ObjectSortedMap<@Nullable String> view = map.tailMap(FIVE);
        view.defaultReturnValue(OTHER_DEFAULT);
        assertEquals(OTHER_DEFAULT, view.put(TEN, "a"));
        assertEquals("a", view.put(TEN, "b"));
    }
}
