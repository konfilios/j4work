// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2DoubleRBTreeMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the int to double sorted map adapter against fastutil's tree map, the natural order of a map
 * made from a source with another order, {@code clone}, the ends of an empty map and a plain subclass.
 */
class FastutilInt2DoubleConcurrentSkipListMapConstructionTest {

    private static final int[] KEYS = {3, 1, Integer.MAX_VALUE, -7, 1, Integer.MIN_VALUE, 12};
    private static final double[] VALUES = {10, 20, 30, 40, 50, 60, 70};
    private static final double OTHER_DEFAULT = -9;

    private static Int2DoubleRBTreeMap reference() {
        return new Int2DoubleRBTreeMap(KEYS, VALUES);
    }

    private static void assertSameAsReference(FastutilInt2DoubleConcurrentSkipListMap map) {
        assertEquals(Int2DoubleSortedMapData.contents(reference()), Int2DoubleSortedMapData.contents(map));
        assertEquals(reference().size(), map.size());
        assertEquals(0, map.defaultReturnValue());
    }

    @Test
    void theEmptyConstructorGivesAnEmptyMapThatCanBeWrittenTo() {
        final FastutilInt2DoubleConcurrentSkipListMap map = new FastutilInt2DoubleConcurrentSkipListMap();
        assertTrue(map.isEmpty());
        for (int index = 0; index < KEYS.length; index++) {
            map.put(KEYS[index], VALUES[index]);
        }
        assertSameAsReference(map);
    }

    @Test
    void theMapConstructorsCopyTheEntriesAndNotTheDefaultReturnValue() {
        final Int2DoubleRBTreeMap source = reference();
        source.defaultReturnValue(OTHER_DEFAULT);
        assertSameAsReference(new FastutilInt2DoubleConcurrentSkipListMap(source));
        final Map<Integer, Double> boxed = new HashMap<>(source);
        assertSameAsReference(new FastutilInt2DoubleConcurrentSkipListMap(boxed));
    }

    @Test
    void theArrayConstructorKeepsTheLastValueOfAKeyAndRefusesOtherLengths() {
        assertSameAsReference(new FastutilInt2DoubleConcurrentSkipListMap(KEYS, VALUES));
        assertThrows(IllegalArgumentException.class, () -> new Int2DoubleRBTreeMap(KEYS, new double[1]));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2DoubleConcurrentSkipListMap(KEYS, new double[1]));
    }

    @Test
    void theOrderIsTheNaturalOrderAlsoForASourceInAnotherOrder() {
        final Map<Integer, Double> reversed = new TreeMap<>(Collections.reverseOrder());
        reversed.putAll(reference());
        final FastutilInt2DoubleConcurrentSkipListMap map =
                new FastutilInt2DoubleConcurrentSkipListMap(reversed);
        assertSameAsReference(map);
        assertNull(map.comparator());
        assertEquals(Integer.MIN_VALUE, map.firstIntKey());
        assertEquals(Integer.MAX_VALUE, map.lastIntKey());
    }

    @Test
    void theEndsOfAnEmptyMapAreRefusedWithAMessage() {
        final FastutilInt2DoubleConcurrentSkipListMap map = new FastutilInt2DoubleConcurrentSkipListMap();
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::firstIntKey).getMessage());
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::lastIntKey).getMessage());
    }

    @Test
    void cloneCopiesTheEntriesAndTheDefaultReturnValueAndIsIndependent() {
        final FastutilInt2DoubleConcurrentSkipListMap map =
                new FastutilInt2DoubleConcurrentSkipListMap(KEYS, VALUES);
        map.defaultReturnValue(OTHER_DEFAULT);
        final FastutilInt2DoubleConcurrentSkipListMap copy = map.clone();
        assertEquals(FastutilInt2DoubleConcurrentSkipListMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(OTHER_DEFAULT, copy.defaultReturnValue());
        copy.put((int) 100, OTHER_DEFAULT);
        assertNotEquals(map, copy);
        assertEquals(reference().size(), map.size());
    }

    @Test
    void aPlainSubclassWorksAsAMap() {
        final PlainFastutilInt2DoubleSkipListMapSubclass map = new PlainFastutilInt2DoubleSkipListMapSubclass();
        map.putAll(reference());
        assertSameAsReference(map);
    }
}
