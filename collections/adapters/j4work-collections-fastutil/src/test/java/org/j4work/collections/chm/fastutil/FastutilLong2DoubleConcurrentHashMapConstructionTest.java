// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the adapter against fastutil's own: the same entries, the default return value of the new map
 * the initial one, a load factor inside the range of the table policy and refused outside it, arrays of different
 * length refused, a null source refused; {@code clone} and {@code ensureCapacity}.
 */
class FastutilLong2DoubleConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 40;
    private static final float LOAD_FACTOR = 0.5f;

    private static long[] keys() {
        final long[] keys = new long[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            keys[index] = Long2DoubleEntryData.keyAt(index);
        }
        return keys;
    }

    private static double[] values() {
        final double[] values = new double[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            values[index] = Long2DoubleEntryData.plainValueAt(index + 1);
        }
        return values;
    }

    private static Long2DoubleOpenHashMap reference() {
        return new Long2DoubleOpenHashMap(keys(), values());
    }

    private static Map<Long, Double> boxedReference() {
        return new HashMap<>(reference());
    }

    private static void assertSameAsReference(FastutilLong2DoubleConcurrentHashMap map) {
        assertEquals(reference(), map);
        assertEquals(map, reference());
        assertEquals(reference().hashCode(), map.hashCode());
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void theFourConstructorsOfTheBaseGiveUsableMaps() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilLong2DoubleConcurrentHashMap[] maps = {new FastutilLong2DoubleConcurrentHashMap(),
            new FastutilLong2DoubleConcurrentHashMap(ENTRY_COUNT), new FastutilLong2DoubleConcurrentHashMap(policy),
            new FastutilLong2DoubleConcurrentHashMap(ENTRY_COUNT, policy)};
        for (final FastutilLong2DoubleConcurrentHashMap map : maps) {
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
        final FastutilLong2DoubleConcurrentHashMap map =
                new FastutilLong2DoubleConcurrentHashMap(ENTRY_COUNT, LOAD_FACTOR);
        assertEquals(LOAD_FACTOR, map.policy().growthLoadFactor());
        assertTrue(map.isEmpty());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilLong2DoubleConcurrentHashMap(1, 0.25f));
        assertThrows(IllegalArgumentException.class, () -> new FastutilLong2DoubleConcurrentHashMap(1, 1.5f));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2DoubleConcurrentHashMap(1, Float.NaN));
        assertEquals(1.0f, new FastutilLong2DoubleConcurrentHashMap(1, 1.0f).policy().growthLoadFactor());
    }

    @Test
    void theConstructorsOfAJavaMapCopyItsEntries() {
        final Map<Long, Double> source = boxedReference();
        assertSameAsReference(new FastutilLong2DoubleConcurrentHashMap(source));
        final FastutilLong2DoubleConcurrentHashMap withFactor =
                new FastutilLong2DoubleConcurrentHashMap(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilLong2DoubleConcurrentHashMap withPolicy =
                new FastutilLong2DoubleConcurrentHashMap(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theConstructorsOfAFastutilMapCopyItsEntriesButNotItsDefaultReturnValue() {
        final Long2DoubleOpenHashMap source = reference();
        source.defaultReturnValue(Long2DoubleEntryData.plainValueAt(1000));
        final FastutilLong2DoubleConcurrentHashMap plain = new FastutilLong2DoubleConcurrentHashMap(source);
        assertSameAsReference(plain);
        assertEquals(0, plain.defaultReturnValue());
        final FastutilLong2DoubleConcurrentHashMap withFactor =
                new FastutilLong2DoubleConcurrentHashMap(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilLong2DoubleConcurrentHashMap withPolicy =
                new FastutilLong2DoubleConcurrentHashMap(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theArrayConstructorsPairTheKeysWithTheValues() {
        assertSameAsReference(new FastutilLong2DoubleConcurrentHashMap(keys(), values()));
        final FastutilLong2DoubleConcurrentHashMap withFactor =
                new FastutilLong2DoubleConcurrentHashMap(keys(), values(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
    }

    @Test
    void aKeyGivenTwiceInTheArraysKeepsTheLastValue() {
        final long key = Long2DoubleEntryData.keyAt(1);
        final long[] twice = {key, key};
        final double[] values = {Long2DoubleEntryData.plainValueAt(1), Long2DoubleEntryData.plainValueAt(2)};
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap(twice, values);
        assertEquals(1, map.size());
        assertEquals(Long2DoubleEntryData.plainValueAt(2), map.get(key));
        assertEquals(new Long2DoubleOpenHashMap(twice, values), map);
    }

    @Test
    void arraysOfDifferentLengthAreRefused() {
        final long[] shortKeys = {Long2DoubleEntryData.keyAt(1)};
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2DoubleConcurrentHashMap(shortKeys, values()));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2DoubleConcurrentHashMap(shortKeys, values(), LOAD_FACTOR));
        assertThrows(IllegalArgumentException.class, () -> new Long2DoubleOpenHashMap(shortKeys, values()));
    }

    @Test
    void cloneCopiesTheEntriesThePolicyAndTheDefaultReturnValueAndIsIndependent() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap(policy);
        map.defaultReturnValue(Long2DoubleEntryData.plainValueAt(1000));
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(keys()[index], values()[index]);
        }
        final FastutilLong2DoubleConcurrentHashMap copy = map.clone();
        assertEquals(FastutilLong2DoubleConcurrentHashMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(Long2DoubleEntryData.plainValueAt(1000), copy.defaultReturnValue());
        assertEquals(policy.initialTableLength(), copy.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), copy.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), copy.policy().growthLoadFactor());
        copy.put(Long2DoubleEntryData.keyAt(ENTRY_COUNT + 1), Long2DoubleEntryData.plainValueAt(1));
        assertNotEquals(map, copy);
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void cloneOfASubclassHasTheEntriesOfTheOriginal() {
        final PlainFastutilLong2DoubleSubclass subclass = new PlainFastutilLong2DoubleSubclass();
        subclass.put(Long2DoubleEntryData.keyAt(1), Long2DoubleEntryData.plainValueAt(1));
        assertEquals(subclass, subclass.clone());
    }

    @Test
    void ensureCapacityIsAHintThatChangesNothing() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap(keys(), values());
        map.ensureCapacity(0);
        map.ensureCapacity(100_000);
        assertSameAsReference(map);
    }
}
