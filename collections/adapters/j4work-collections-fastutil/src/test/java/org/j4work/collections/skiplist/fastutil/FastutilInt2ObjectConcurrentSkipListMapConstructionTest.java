// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2ObjectRBTreeMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the int to object sorted map adapter against fastutil's tree map, null values among the
 * entries, the natural order of a map made from a source with another order, {@code clone}, the ends of an empty map
 * and a plain subclass.
 */
class FastutilInt2ObjectConcurrentSkipListMapConstructionTest {

    private static final int[] KEYS = {3, 1, Integer.MAX_VALUE, -7, 1, Integer.MIN_VALUE, 12};
    private static final @Nullable String[] VALUES = {"a", "b", null, "d", "e", null, "g"};
    private static final String OTHER_DEFAULT = "the default";

    private static Int2ObjectRBTreeMap<@Nullable String> reference() {
        return new Int2ObjectRBTreeMap<@Nullable String>(KEYS, VALUES);
    }

    private static void assertSameAsReference(FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map) {
        assertEquals(Int2ObjectSortedMapData.contents(reference()), Int2ObjectSortedMapData.contents(map));
        assertEquals(reference().size(), map.size());
        assertNull(map.defaultReturnValue());
    }

    @Test
    void theEmptyConstructorGivesAnEmptyMapThatCanBeWrittenTo() {
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentSkipListMap<>();
        assertTrue(map.isEmpty());
        for (int index = 0; index < KEYS.length; index++) {
            map.put(KEYS[index], VALUES[index]);
        }
        assertSameAsReference(map);
    }

    @Test
    void theMapConstructorsCopyTheEntriesAndNotTheDefaultReturnValue() {
        final Int2ObjectRBTreeMap<@Nullable String> source = reference();
        source.defaultReturnValue(OTHER_DEFAULT);
        assertSameAsReference(new FastutilInt2ObjectConcurrentSkipListMap<>(source));
        final Map<Integer, @Nullable String> boxed = new HashMap<>(source);
        assertSameAsReference(new FastutilInt2ObjectConcurrentSkipListMap<>(boxed));
    }

    @Test
    void theArrayConstructorKeepsTheLastValueOfAKeyAndRefusesOtherLengths() {
        assertSameAsReference(new FastutilInt2ObjectConcurrentSkipListMap<@Nullable String>(KEYS, VALUES));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2ObjectConcurrentSkipListMap<String>(KEYS, new String[1]));
    }

    @Test
    void theOrderIsTheNaturalOrderAlsoForASourceInAnotherOrder() {
        final Map<Integer, @Nullable String> reversed = new TreeMap<>(Collections.reverseOrder());
        reversed.putAll(reference());
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentSkipListMap<>(reversed);
        assertSameAsReference(map);
        assertNull(map.comparator());
        assertEquals(Integer.MIN_VALUE, map.firstIntKey());
        assertEquals(Integer.MAX_VALUE, map.lastIntKey());
    }

    @Test
    void theEndsOfAnEmptyMapAreRefusedWithAMessage() {
        final FastutilInt2ObjectConcurrentSkipListMap<String> map =
                new FastutilInt2ObjectConcurrentSkipListMap<>();
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::firstIntKey).getMessage());
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::lastIntKey).getMessage());
    }

    @Test
    void cloneCopiesTheEntriesAndTheDefaultReturnValueAndIsIndependent() {
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentSkipListMap<@Nullable String>(KEYS, VALUES);
        map.defaultReturnValue(OTHER_DEFAULT);
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> copy = map.clone();
        assertEquals(FastutilInt2ObjectConcurrentSkipListMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(OTHER_DEFAULT, copy.defaultReturnValue());
        copy.put((int) 100, OTHER_DEFAULT);
        assertNotEquals(map, copy);
        assertEquals(reference().size(), map.size());
    }

    @Test
    void cloneDoesNotCopyTheValueObjects() {
        final FastutilInt2ObjectConcurrentSkipListMap<StringBuilder> map =
                new FastutilInt2ObjectConcurrentSkipListMap<>();
        final StringBuilder value = new StringBuilder("value");
        map.put((int) 1, value);
        assertSame(value, map.clone().get((int) 1));
    }

    @Test
    void aPlainSubclassWorksAsAMap() {
        final PlainFastutilInt2ObjectSkipListMapSubclass<@Nullable String> map =
                new PlainFastutilInt2ObjectSkipListMapSubclass<>();
        map.putAll(reference());
        assertSameAsReference(map);
    }
}
