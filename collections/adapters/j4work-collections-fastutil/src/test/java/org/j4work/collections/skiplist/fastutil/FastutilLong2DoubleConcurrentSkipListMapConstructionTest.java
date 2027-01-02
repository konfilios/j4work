// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2DoubleRBTreeMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the long to double sorted map adapter against fastutil's tree map, the natural order of a map
 * made from a source with another order, {@code clone}, the ends of an empty map and a plain subclass.
 */
class FastutilLong2DoubleConcurrentSkipListMapConstructionTest {

    private static final long[] KEYS = {3, 1, Long.MAX_VALUE, -7, 1, Long.MIN_VALUE, 12};
    private static final double[] VALUES = {10, 20, 30, 40, 50, 60, 70};
    private static final double OTHER_DEFAULT = -9;

    private static Long2DoubleRBTreeMap reference() {
        return new Long2DoubleRBTreeMap(KEYS, VALUES);
    }

    private static void assertSameAsReference(FastutilLong2DoubleConcurrentSkipListMap map) {
        assertEquals(Long2DoubleSortedMapData.contents(reference()), Long2DoubleSortedMapData.contents(map));
        assertEquals(reference().size(), map.size());
        assertEquals(0, map.defaultReturnValue());
    }

    @Test
    void theEmptyConstructorGivesAnEmptyMapThatCanBeWrittenTo() {
        final FastutilLong2DoubleConcurrentSkipListMap map = new FastutilLong2DoubleConcurrentSkipListMap();
        assertTrue(map.isEmpty());
        for (int index = 0; index < KEYS.length; index++) {
            map.put(KEYS[index], VALUES[index]);
        }
        assertSameAsReference(map);
    }

    @Test
    void theMapConstructorsCopyTheEntriesAndNotTheDefaultReturnValue() {
        final Long2DoubleRBTreeMap source = reference();
        source.defaultReturnValue(OTHER_DEFAULT);
        assertSameAsReference(new FastutilLong2DoubleConcurrentSkipListMap(source));
        final Map<Long, Double> boxed = new HashMap<>(source);
        assertSameAsReference(new FastutilLong2DoubleConcurrentSkipListMap(boxed));
    }

    @Test
    void theArrayConstructorKeepsTheLastValueOfAKeyAndRefusesOtherLengths() {
        assertSameAsReference(new FastutilLong2DoubleConcurrentSkipListMap(KEYS, VALUES));
        assertThrows(IllegalArgumentException.class, () -> new Long2DoubleRBTreeMap(KEYS, new double[1]));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2DoubleConcurrentSkipListMap(KEYS, new double[1]));
    }

    @Test
    void theOrderIsTheNaturalOrderAlsoForASourceInAnotherOrder() {
        final Map<Long, Double> reversed = new TreeMap<>(Collections.reverseOrder());
        reversed.putAll(reference());
        final FastutilLong2DoubleConcurrentSkipListMap map =
                new FastutilLong2DoubleConcurrentSkipListMap(reversed);
        assertSameAsReference(map);
        assertNull(map.comparator());
        assertEquals(Long.MIN_VALUE, map.firstLongKey());
        assertEquals(Long.MAX_VALUE, map.lastLongKey());
    }

    @Test
    void theEndsOfAnEmptyMapAreRefusedWithAMessage() {
        final FastutilLong2DoubleConcurrentSkipListMap map = new FastutilLong2DoubleConcurrentSkipListMap();
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::firstLongKey).getMessage());
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::lastLongKey).getMessage());
    }

    @Test
    void cloneCopiesTheEntriesAndTheDefaultReturnValueAndIsIndependent() {
        final FastutilLong2DoubleConcurrentSkipListMap map =
                new FastutilLong2DoubleConcurrentSkipListMap(KEYS, VALUES);
        map.defaultReturnValue(OTHER_DEFAULT);
        final FastutilLong2DoubleConcurrentSkipListMap copy = map.clone();
        assertEquals(FastutilLong2DoubleConcurrentSkipListMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(OTHER_DEFAULT, copy.defaultReturnValue());
        copy.put((long) 100, OTHER_DEFAULT);
        assertNotEquals(map, copy);
        assertEquals(reference().size(), map.size());
    }

    @Test
    void aPlainSubclassWorksAsAMap() {
        final PlainFastutilLong2DoubleSkipListMapSubclass map = new PlainFastutilLong2DoubleSkipListMapSubclass();
        map.putAll(reference());
        assertSameAsReference(map);
    }
}
