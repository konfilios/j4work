// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2LongRBTreeMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the int to long sorted map adapter against fastutil's tree map, the natural order of a map
 * made from a source with another order, {@code clone}, the ends of an empty map and a plain subclass.
 */
class FastutilInt2LongConcurrentSkipListMapConstructionTest {

    private static final int[] KEYS = {3, 1, Integer.MAX_VALUE, -7, 1, Integer.MIN_VALUE, 12};
    private static final long[] VALUES = {10, 20, 30, 40, 50, 60, 70};
    private static final long OTHER_DEFAULT = -9;

    private static Int2LongRBTreeMap reference() {
        return new Int2LongRBTreeMap(KEYS, VALUES);
    }

    private static void assertSameAsReference(FastutilInt2LongConcurrentSkipListMap map) {
        assertEquals(Int2LongSortedMapData.contents(reference()), Int2LongSortedMapData.contents(map));
        assertEquals(reference().size(), map.size());
        assertEquals(0, map.defaultReturnValue());
    }

    @Test
    void theEmptyConstructorGivesAnEmptyMapThatCanBeWrittenTo() {
        final FastutilInt2LongConcurrentSkipListMap map = new FastutilInt2LongConcurrentSkipListMap();
        assertTrue(map.isEmpty());
        for (int index = 0; index < KEYS.length; index++) {
            map.put(KEYS[index], VALUES[index]);
        }
        assertSameAsReference(map);
    }

    @Test
    void theMapConstructorsCopyTheEntriesAndNotTheDefaultReturnValue() {
        final Int2LongRBTreeMap source = reference();
        source.defaultReturnValue(OTHER_DEFAULT);
        assertSameAsReference(new FastutilInt2LongConcurrentSkipListMap(source));
        final Map<Integer, Long> boxed = new HashMap<>(source);
        assertSameAsReference(new FastutilInt2LongConcurrentSkipListMap(boxed));
    }

    @Test
    void theArrayConstructorKeepsTheLastValueOfAKeyAndRefusesOtherLengths() {
        assertSameAsReference(new FastutilInt2LongConcurrentSkipListMap(KEYS, VALUES));
        assertThrows(IllegalArgumentException.class, () -> new Int2LongRBTreeMap(KEYS, new long[1]));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2LongConcurrentSkipListMap(KEYS, new long[1]));
    }

    @Test
    void theOrderIsTheNaturalOrderAlsoForASourceInAnotherOrder() {
        final Map<Integer, Long> reversed = new TreeMap<>(Collections.reverseOrder());
        reversed.putAll(reference());
        final FastutilInt2LongConcurrentSkipListMap map =
                new FastutilInt2LongConcurrentSkipListMap(reversed);
        assertSameAsReference(map);
        assertNull(map.comparator());
        assertEquals(Integer.MIN_VALUE, map.firstIntKey());
        assertEquals(Integer.MAX_VALUE, map.lastIntKey());
    }

    @Test
    void theEndsOfAnEmptyMapAreRefusedWithAMessage() {
        final FastutilInt2LongConcurrentSkipListMap map = new FastutilInt2LongConcurrentSkipListMap();
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::firstIntKey).getMessage());
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::lastIntKey).getMessage());
    }

    @Test
    void cloneCopiesTheEntriesAndTheDefaultReturnValueAndIsIndependent() {
        final FastutilInt2LongConcurrentSkipListMap map =
                new FastutilInt2LongConcurrentSkipListMap(KEYS, VALUES);
        map.defaultReturnValue(OTHER_DEFAULT);
        final FastutilInt2LongConcurrentSkipListMap copy = map.clone();
        assertEquals(FastutilInt2LongConcurrentSkipListMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(OTHER_DEFAULT, copy.defaultReturnValue());
        copy.put((int) 100, OTHER_DEFAULT);
        assertNotEquals(map, copy);
        assertEquals(reference().size(), map.size());
    }

    @Test
    void aPlainSubclassWorksAsAMap() {
        final PlainFastutilInt2LongSkipListMapSubclass map = new PlainFastutilInt2LongSkipListMapSubclass();
        map.putAll(reference());
        assertSameAsReference(map);
    }
}
