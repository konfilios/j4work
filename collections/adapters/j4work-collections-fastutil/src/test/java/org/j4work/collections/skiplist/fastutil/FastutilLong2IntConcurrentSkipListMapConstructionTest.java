// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2IntRBTreeMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the long to int sorted map adapter against fastutil's tree map, the natural order of a map
 * made from a source with another order, {@code clone}, the ends of an empty map and a plain subclass.
 */
class FastutilLong2IntConcurrentSkipListMapConstructionTest {

    private static final long[] KEYS = {3, 1, Long.MAX_VALUE, -7, 1, Long.MIN_VALUE, 12};
    private static final int[] VALUES = {10, 20, 30, 40, 50, 60, 70};
    private static final int OTHER_DEFAULT = -9;

    private static Long2IntRBTreeMap reference() {
        return new Long2IntRBTreeMap(KEYS, VALUES);
    }

    private static void assertSameAsReference(FastutilLong2IntConcurrentSkipListMap map) {
        assertEquals(Long2IntSortedMapData.contents(reference()), Long2IntSortedMapData.contents(map));
        assertEquals(reference().size(), map.size());
        assertEquals(0, map.defaultReturnValue());
    }

    @Test
    void theEmptyConstructorGivesAnEmptyMapThatCanBeWrittenTo() {
        final FastutilLong2IntConcurrentSkipListMap map = new FastutilLong2IntConcurrentSkipListMap();
        assertTrue(map.isEmpty());
        for (int index = 0; index < KEYS.length; index++) {
            map.put(KEYS[index], VALUES[index]);
        }
        assertSameAsReference(map);
    }

    @Test
    void theMapConstructorsCopyTheEntriesAndNotTheDefaultReturnValue() {
        final Long2IntRBTreeMap source = reference();
        source.defaultReturnValue(OTHER_DEFAULT);
        assertSameAsReference(new FastutilLong2IntConcurrentSkipListMap(source));
        final Map<Long, Integer> boxed = new HashMap<>(source);
        assertSameAsReference(new FastutilLong2IntConcurrentSkipListMap(boxed));
    }

    @Test
    void theArrayConstructorKeepsTheLastValueOfAKeyAndRefusesOtherLengths() {
        assertSameAsReference(new FastutilLong2IntConcurrentSkipListMap(KEYS, VALUES));
        assertThrows(IllegalArgumentException.class, () -> new Long2IntRBTreeMap(KEYS, new int[1]));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2IntConcurrentSkipListMap(KEYS, new int[1]));
    }

    @Test
    void theOrderIsTheNaturalOrderAlsoForASourceInAnotherOrder() {
        final Map<Long, Integer> reversed = new TreeMap<>(Collections.reverseOrder());
        reversed.putAll(reference());
        final FastutilLong2IntConcurrentSkipListMap map =
                new FastutilLong2IntConcurrentSkipListMap(reversed);
        assertSameAsReference(map);
        assertNull(map.comparator());
        assertEquals(Long.MIN_VALUE, map.firstLongKey());
        assertEquals(Long.MAX_VALUE, map.lastLongKey());
    }

    @Test
    void theEndsOfAnEmptyMapAreRefusedWithAMessage() {
        final FastutilLong2IntConcurrentSkipListMap map = new FastutilLong2IntConcurrentSkipListMap();
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::firstLongKey).getMessage());
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::lastLongKey).getMessage());
    }

    @Test
    void cloneCopiesTheEntriesAndTheDefaultReturnValueAndIsIndependent() {
        final FastutilLong2IntConcurrentSkipListMap map =
                new FastutilLong2IntConcurrentSkipListMap(KEYS, VALUES);
        map.defaultReturnValue(OTHER_DEFAULT);
        final FastutilLong2IntConcurrentSkipListMap copy = map.clone();
        assertEquals(FastutilLong2IntConcurrentSkipListMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(OTHER_DEFAULT, copy.defaultReturnValue());
        copy.put((long) 100, OTHER_DEFAULT);
        assertNotEquals(map, copy);
        assertEquals(reference().size(), map.size());
    }

    @Test
    void aPlainSubclassWorksAsAMap() {
        final PlainFastutilLong2IntSkipListMapSubclass map = new PlainFastutilLong2IntSkipListMapSubclass();
        map.putAll(reference());
        assertSameAsReference(map);
    }
}
