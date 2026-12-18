// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the adapter against fastutil's own: the same entries, the default return value of the new map
 * the initial one, a load factor inside the range of the table policy and refused outside it, arrays of different
 * length refused, a null source refused; {@code clone} and {@code ensureCapacity}.
 */
class FastutilLong2IntConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 40;
    private static final float LOAD_FACTOR = 0.5f;

    private static long[] keys() {
        final long[] keys = new long[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            keys[index] = Long2IntEntryData.keyAt(index);
        }
        return keys;
    }

    private static int[] values() {
        final int[] values = new int[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            values[index] = Long2IntEntryData.plainValueAt(index + 1);
        }
        return values;
    }

    private static Long2IntOpenHashMap reference() {
        return new Long2IntOpenHashMap(keys(), values());
    }

    private static Map<Long, Integer> boxedReference() {
        return new HashMap<>(reference());
    }

    private static void assertSameAsReference(FastutilLong2IntConcurrentHashMap map) {
        assertEquals(reference(), map);
        assertEquals(map, reference());
        assertEquals(reference().hashCode(), map.hashCode());
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void theFourConstructorsOfTheBaseGiveUsableMaps() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilLong2IntConcurrentHashMap[] maps = {new FastutilLong2IntConcurrentHashMap(),
            new FastutilLong2IntConcurrentHashMap(ENTRY_COUNT), new FastutilLong2IntConcurrentHashMap(policy),
            new FastutilLong2IntConcurrentHashMap(ENTRY_COUNT, policy)};
        for (final FastutilLong2IntConcurrentHashMap map : maps) {
            assertTrue(map.isEmpty());
            assertEquals(0, map.defaultReturnValue());
            for (int index = 0; index < ENTRY_COUNT; index++) {
                map.put(keys()[index], values()[index]);
            }
            assertSameAsReference(map);
        }
        assertEquals(policy.initialTableLength(), maps[2].policy().initialTableLength());
    }

    @Test
    void theExpectedSizeAndLoadFactorConstructorSetsTheGrowthLoadFactor() {
        final FastutilLong2IntConcurrentHashMap map =
                new FastutilLong2IntConcurrentHashMap(ENTRY_COUNT, LOAD_FACTOR);
        assertEquals(LOAD_FACTOR, map.policy().growthLoadFactor());
        assertTrue(map.isEmpty());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilLong2IntConcurrentHashMap(1, 0.25f));
        assertThrows(IllegalArgumentException.class, () -> new FastutilLong2IntConcurrentHashMap(1, 1.5f));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2IntConcurrentHashMap(1, Float.NaN));
        assertEquals(1.0f, new FastutilLong2IntConcurrentHashMap(1, 1.0f).policy().growthLoadFactor());
    }

    @Test
    void theConstructorsOfAJavaMapCopyItsEntries() {
        final Map<Long, Integer> source = boxedReference();
        assertSameAsReference(new FastutilLong2IntConcurrentHashMap(source));
        final FastutilLong2IntConcurrentHashMap withFactor =
                new FastutilLong2IntConcurrentHashMap(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilLong2IntConcurrentHashMap withPolicy =
                new FastutilLong2IntConcurrentHashMap(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theConstructorsOfAFastutilMapCopyItsEntriesButNotItsDefaultReturnValue() {
        final Long2IntOpenHashMap source = reference();
        source.defaultReturnValue(Long2IntEntryData.plainValueAt(1000));
        final FastutilLong2IntConcurrentHashMap plain = new FastutilLong2IntConcurrentHashMap(source);
        assertSameAsReference(plain);
        assertEquals(0, plain.defaultReturnValue());
        final FastutilLong2IntConcurrentHashMap withFactor =
                new FastutilLong2IntConcurrentHashMap(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilLong2IntConcurrentHashMap withPolicy =
                new FastutilLong2IntConcurrentHashMap(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theArrayConstructorsPairTheKeysWithTheValues() {
        assertSameAsReference(new FastutilLong2IntConcurrentHashMap(keys(), values()));
        final FastutilLong2IntConcurrentHashMap withFactor =
                new FastutilLong2IntConcurrentHashMap(keys(), values(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
    }

    @Test
    void aKeyGivenTwiceInTheArraysKeepsTheLastValue() {
        final long key = Long2IntEntryData.keyAt(1);
        final long[] twice = {key, key};
        final int[] values = {Long2IntEntryData.plainValueAt(1), Long2IntEntryData.plainValueAt(2)};
        final FastutilLong2IntConcurrentHashMap map = new FastutilLong2IntConcurrentHashMap(twice, values);
        assertEquals(1, map.size());
        assertEquals(Long2IntEntryData.plainValueAt(2), map.get(key));
        assertEquals(new Long2IntOpenHashMap(twice, values), map);
    }

    @Test
    void arraysOfDifferentLengthAreRefused() {
        final long[] shortKeys = {Long2IntEntryData.keyAt(1)};
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2IntConcurrentHashMap(shortKeys, values()));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2IntConcurrentHashMap(shortKeys, values(), LOAD_FACTOR));
        assertThrows(IllegalArgumentException.class, () -> new Long2IntOpenHashMap(shortKeys, values()));
    }

    @Test
    void cloneCopiesTheEntriesThePolicyAndTheDefaultReturnValueAndIsIndependent() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final FastutilLong2IntConcurrentHashMap map = new FastutilLong2IntConcurrentHashMap(policy);
        map.defaultReturnValue(Long2IntEntryData.plainValueAt(1000));
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(keys()[index], values()[index]);
        }
        final FastutilLong2IntConcurrentHashMap copy = map.clone();
        assertEquals(FastutilLong2IntConcurrentHashMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(Long2IntEntryData.plainValueAt(1000), copy.defaultReturnValue());
        assertEquals(policy.initialTableLength(), copy.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), copy.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), copy.policy().growthLoadFactor());
        copy.put(Long2IntEntryData.keyAt(ENTRY_COUNT + 1), Long2IntEntryData.plainValueAt(1));
        assertNotEquals(map, copy);
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void cloneOfASubclassHasTheEntriesOfTheOriginal() {
        final PlainFastutilLong2IntSubclass subclass = new PlainFastutilLong2IntSubclass();
        subclass.put(Long2IntEntryData.keyAt(1), Long2IntEntryData.plainValueAt(1));
        assertEquals(subclass, subclass.clone());
    }

    @Test
    void ensureCapacityIsAHintThatChangesNothing() {
        final FastutilLong2IntConcurrentHashMap map = new FastutilLong2IntConcurrentHashMap(keys(), values());
        map.ensureCapacity(0);
        map.ensureCapacity(100_000);
        assertSameAsReference(map);
    }
}
