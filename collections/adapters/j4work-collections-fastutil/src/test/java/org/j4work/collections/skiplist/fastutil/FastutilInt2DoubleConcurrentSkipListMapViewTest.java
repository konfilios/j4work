// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.BiFunction;
import java.util.function.DoubleBinaryOperator;
import org.junit.jupiter.api.Test;

/**
 * The range views of the sorted map adapter by hand: the empty ranges, the two ends of the type, the views of a view
 * that fastutil's tree map rejects, keys outside the range, the default return value of a view, the ends of an empty
 * entry set, and that a view and its map see each other's writes.
 */
class FastutilInt2DoubleConcurrentSkipListMapViewTest {

    private static final int FIVE = 5;
    private static final int TEN = 10;
    private static final int FIFTEEN = 15;
    private static final int TWENTY = 20;
    private static final int THIRTY = 30;
    private static final double SEVEN = 7;
    private static final double OTHER_DEFAULT = -9;

    private static FastutilInt2DoubleConcurrentSkipListMap filled() {
        return Int2DoubleSortedMapData.derivedMap(
                Integer.MIN_VALUE, FIVE, TEN, FIFTEEN, TWENTY, THIRTY, Integer.MAX_VALUE);
    }

    private static void assertNothingIn(Int2DoubleSortedMap view) {
        assertTrue(view.isEmpty());
        assertEquals(0, view.size());
        assertEquals(List.of(), Int2DoubleSortedMapData.contents(view));
        assertEquals(0, view.hashCode());
        assertEquals("{}", view.toString());
        assertEquals(0, view.keySet().toIntArray().length);
        assertEquals(0, view.values().toDoubleArray().length);
        assertThrows(NoSuchElementException.class, view::firstIntKey);
        assertThrows(NoSuchElementException.class, view::lastIntKey);
    }

    /**
     * fastutil's tree map returns null for the ends of an empty entry set; the adapter throws, as {@code SortedSet}
     * asks and as fastutil's linked map does.
     */
    @Test
    void theEndsOfAnEmptyEntrySetAreRefused() {
        final ObjectSortedSet<Int2DoubleMap.Entry> ofTheMap =
                new FastutilInt2DoubleConcurrentSkipListMap().int2DoubleEntrySet();
        assertThrows(NoSuchElementException.class, ofTheMap::first);
        assertThrows(NoSuchElementException.class, ofTheMap::last);
        final ObjectSortedSet<Int2DoubleMap.Entry> ofAView = filled().subMap(TEN, TEN).int2DoubleEntrySet();
        assertThrows(NoSuchElementException.class, ofAView::first);
        assertThrows(NoSuchElementException.class, ofAView::last);
    }

    @Test
    void theEmptyRangesHoldNothingAndTakeNothing() {
        assertNothingIn(filled().headMap(Integer.MIN_VALUE));
        assertNothingIn(filled().subMap(Integer.MIN_VALUE, Integer.MIN_VALUE));
        final Int2DoubleSortedMap view = filled().subMap(TEN, TEN);
        assertNothingIn(view);
        assertFalse(view.containsKey(TEN));
        assertThrows(IllegalArgumentException.class, () -> view.put(TEN, SEVEN));
    }

    @Test
    void theEndsOfTheTypeAreReached() {
        final FastutilInt2DoubleConcurrentSkipListMap map = filled();
        assertEquals(Integer.MIN_VALUE, map.headMap(Integer.MIN_VALUE + 1).lastIntKey());
        assertEquals(Integer.MAX_VALUE, map.tailMap(Integer.MAX_VALUE).firstIntKey());
        assertTrue(map.tailMap(TEN).containsKey(Integer.MAX_VALUE));
        assertFalse(map.subMap(TEN, Integer.MAX_VALUE).containsKey(Integer.MAX_VALUE));
    }

    @Test
    void aViewOfAViewIsCutToItAndRefusedWhenItLiesBeyond() {
        final Int2DoubleSortedMap view = filled().subMap(TEN, TWENTY);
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
        final FastutilInt2DoubleConcurrentSkipListMap map = filled();
        final Int2DoubleSortedMap view = map.subMap(TEN, TWENTY);
        final int outside = TWENTY + 1;
        final DoubleBinaryOperator typed = (old, given) -> given;
        final BiFunction<Integer, Double, Double> boxed = (given, old) -> Double.valueOf(SEVEN);
        final String message = String.valueOf(
                assertThrows(IllegalArgumentException.class, () -> view.put(outside, SEVEN)).getMessage());
        assertTrue(message.contains("21") && message.contains("[10, 20)"), message);
        assertThrows(IllegalArgumentException.class, () -> view.putIfAbsent(outside, SEVEN));
        assertThrows(IllegalArgumentException.class, () -> view.mergeDouble(outside, SEVEN, typed));
        assertThrows(IllegalArgumentException.class, () -> view.compute(outside, boxed));
        assertFalse(map.containsKey(outside));
    }

    @Test
    void aKeyOutsideTheRangeIsAbsentForReadsAndRemovals() {
        final FastutilInt2DoubleConcurrentSkipListMap map = filled();
        final Int2DoubleSortedMap view = map.subMap(TEN, TWENTY);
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
        final FastutilInt2DoubleConcurrentSkipListMap map = filled();
        map.defaultReturnValue(SEVEN);
        final Int2DoubleSortedMap view = map.headMap(TWENTY);
        assertEquals(SEVEN, view.defaultReturnValue());
        view.defaultReturnValue(OTHER_DEFAULT);
        assertEquals(SEVEN, map.defaultReturnValue());
        map.defaultReturnValue(0);
        assertEquals(OTHER_DEFAULT, view.get((int) 1));
    }

    @Test
    void aViewAndItsMapSeeEachOthersWrites() {
        final FastutilInt2DoubleConcurrentSkipListMap map = filled();
        final Int2DoubleSortedMap view = map.subMap(TEN, TWENTY);
        final int eleven = TEN + 1;
        map.put(eleven, SEVEN);
        assertEquals(SEVEN, view.get(eleven));
        assertEquals(3, view.size());
        view.remove(TEN);
        assertFalse(map.containsKey(TEN));
        view.int2DoubleEntrySet().first().setValue(OTHER_DEFAULT);
        assertEquals(OTHER_DEFAULT, map.get(eleven));
        view.clear();
        assertNothingIn(view);
        assertEquals(List.of(Integer.MIN_VALUE, Integer.valueOf(FIVE), Integer.valueOf(TWENTY),
                Integer.valueOf(THIRTY), Integer.MAX_VALUE), IntSortedSetData.contents(map.keySet()));
    }

    @Test
    void setValueOfAnEntryEntersTheKeyAgainWhenItWasRemovedMeanwhile() {
        final FastutilInt2DoubleConcurrentSkipListMap map = filled();
        final Int2DoubleMap.Entry entry = map.subMap(TEN, TWENTY).int2DoubleEntrySet().first();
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
        final FastutilInt2DoubleConcurrentSkipListMap plain = Int2DoubleSortedMapData.derivedMap(TEN, FIFTEEN);
        final Int2DoubleSortedMap view = new OvercountingInt2DoubleSkipListMap(plain).headMap(TWENTY);
        assertEquals(2 + OvercountingInt2DoubleSkipListMap.SURPLUS, view.size());
        assertEquals(plain.toString(), view.toString());
        assertEquals(plain.hashCode(), view.hashCode());
        assertEquals(plain.keySet().toString(), view.keySet().toString());
        assertEquals(plain.keySet().hashCode(), view.keySet().hashCode());
        assertArrayEquals(new int[] {TEN, FIFTEEN}, view.keySet().toIntArray());
        assertArrayEquals(new int[] {TEN, FIFTEEN}, view.keySet().toArray(new int[0]));
        assertEquals(2, view.keySet().toArray().length);
        assertEquals(2, view.keySet().toArray(new Integer[0]).length);
        assertEquals(plain.int2DoubleEntrySet().toString(), view.int2DoubleEntrySet().toString());
        assertEquals(plain.int2DoubleEntrySet().hashCode(), view.int2DoubleEntrySet().hashCode());
        assertEquals(2, view.int2DoubleEntrySet().toArray().length);
        assertEquals(plain.values().toString(), view.values().toString());
        assertArrayEquals(plain.values().toDoubleArray(), view.values().toDoubleArray());
        assertArrayEquals(plain.values().toDoubleArray(), view.values().toArray(new double[0]));
        assertEquals(2, view.values().toArray().length);
        assertEquals(2, view.values().toArray(new Double[0]).length);
        final FastutilInt2DoubleConcurrentSkipListMap copy = new FastutilInt2DoubleConcurrentSkipListMap();
        copy.putAll(view);
        assertEquals(plain, copy);
    }

    /**
     * fastutil's tree map returns the default return value of the map here, and that of the view in every other case.
     */
    @Test
    void putThroughAViewOfAnEmptyMapReturnsTheDefaultOfTheView() {
        final FastutilInt2DoubleConcurrentSkipListMap map = new FastutilInt2DoubleConcurrentSkipListMap();
        final Int2DoubleSortedMap view = map.tailMap(FIVE);
        view.defaultReturnValue(77);
        assertEquals(77, view.put(TEN, 1));
        assertEquals(1, view.put(TEN, 2));
    }

    /**
     * fastutil's own {@code rem} compares doubles with {@code ==}; the adapter compares them by their bits, as
     * {@code containsValue} does in both.
     */
    @Test
    void remFindsADoubleByItsBits() {
        final FastutilInt2DoubleConcurrentSkipListMap map = new FastutilInt2DoubleConcurrentSkipListMap();
        map.put(FIVE, Double.NaN);
        map.put(TEN, -0.0);
        assertFalse(map.values().rem(0.0));
        assertTrue(map.values().rem(-0.0));
        assertTrue(map.values().rem(Double.NaN));
        assertTrue(map.isEmpty());
    }
}
