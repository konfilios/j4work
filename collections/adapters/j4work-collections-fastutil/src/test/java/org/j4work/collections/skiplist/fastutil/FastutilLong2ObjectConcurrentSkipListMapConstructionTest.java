// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2ObjectRBTreeMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the long to object sorted map adapter against fastutil's tree map, null values among the
 * entries, the natural order of a map made from a source with another order, {@code clone}, the ends of an empty map
 * and a plain subclass.
 */
class FastutilLong2ObjectConcurrentSkipListMapConstructionTest {

    private static final long[] KEYS = {3, 1, Long.MAX_VALUE, -7, 1, Long.MIN_VALUE, 12};
    private static final @Nullable String[] VALUES = {"a", "b", null, "d", "e", null, "g"};
    private static final String OTHER_DEFAULT = "the default";

    private static Long2ObjectRBTreeMap<@Nullable String> reference() {
        return new Long2ObjectRBTreeMap<@Nullable String>(KEYS, VALUES);
    }

    private static void assertSameAsReference(FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map) {
        assertEquals(Long2ObjectSortedMapData.contents(reference()), Long2ObjectSortedMapData.contents(map));
        assertEquals(reference().size(), map.size());
        assertNull(map.defaultReturnValue());
    }

    @Test
    void theEmptyConstructorGivesAnEmptyMapThatCanBeWrittenTo() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        assertTrue(map.isEmpty());
        for (int index = 0; index < KEYS.length; index++) {
            map.put(KEYS[index], VALUES[index]);
        }
        assertSameAsReference(map);
    }

    @Test
    void theMapConstructorsCopyTheEntriesAndNotTheDefaultReturnValue() {
        final Long2ObjectRBTreeMap<@Nullable String> source = reference();
        source.defaultReturnValue(OTHER_DEFAULT);
        assertSameAsReference(new FastutilLong2ObjectConcurrentSkipListMap<>(source));
        final Map<Long, @Nullable String> boxed = new HashMap<>(source);
        assertSameAsReference(new FastutilLong2ObjectConcurrentSkipListMap<>(boxed));
    }

    @Test
    void theArrayConstructorKeepsTheLastValueOfAKeyAndRefusesOtherLengths() {
        assertSameAsReference(new FastutilLong2ObjectConcurrentSkipListMap<@Nullable String>(KEYS, VALUES));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2ObjectConcurrentSkipListMap<String>(KEYS, new String[1]));
    }

    @Test
    void theOrderIsTheNaturalOrderAlsoForASourceInAnotherOrder() {
        final Map<Long, @Nullable String> reversed = new TreeMap<>(Collections.reverseOrder());
        reversed.putAll(reference());
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>(reversed);
        assertSameAsReference(map);
        assertNull(map.comparator());
        assertEquals(Long.MIN_VALUE, map.firstLongKey());
        assertEquals(Long.MAX_VALUE, map.lastLongKey());
    }

    @Test
    void theEndsOfAnEmptyMapAreRefusedWithAMessage() {
        final FastutilLong2ObjectConcurrentSkipListMap<String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::firstLongKey).getMessage());
        assertEquals("the map is empty",
                assertThrows(NoSuchElementException.class, map::lastLongKey).getMessage());
    }

    @Test
    void cloneCopiesTheEntriesAndTheDefaultReturnValueAndIsIndependent() {
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentSkipListMap<@Nullable String>(KEYS, VALUES);
        map.defaultReturnValue(OTHER_DEFAULT);
        final FastutilLong2ObjectConcurrentSkipListMap<@Nullable String> copy = map.clone();
        assertEquals(FastutilLong2ObjectConcurrentSkipListMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(OTHER_DEFAULT, copy.defaultReturnValue());
        copy.put((long) 100, OTHER_DEFAULT);
        assertNotEquals(map, copy);
        assertEquals(reference().size(), map.size());
    }

    @Test
    void cloneDoesNotCopyTheValueObjects() {
        final FastutilLong2ObjectConcurrentSkipListMap<StringBuilder> map =
                new FastutilLong2ObjectConcurrentSkipListMap<>();
        final StringBuilder value = new StringBuilder("value");
        map.put((long) 1, value);
        assertSame(value, map.clone().get((long) 1));
    }

    @Test
    void aPlainSubclassWorksAsAMap() {
        final PlainFastutilLong2ObjectSkipListMapSubclass<@Nullable String> map =
                new PlainFastutilLong2ObjectSkipListMapSubclass<>();
        map.putAll(reference());
        assertSameAsReference(map);
    }
}
