// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the adapter against fastutil's own: the same entries, the default return value of the new map
 * the initial one, a load factor inside the range of the table policy and refused outside it, arrays of different
 * length refused, a null source refused; {@code clone} and {@code ensureCapacity}.
 */
class FastutilInt2DoubleConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 40;
    private static final float LOAD_FACTOR = 0.5f;

    private static int[] keys() {
        final int[] keys = new int[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            keys[index] = Int2DoubleEntryData.keyAt(index);
        }
        return keys;
    }

    private static double[] values() {
        final double[] values = new double[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            values[index] = Int2DoubleEntryData.plainValueAt(index + 1);
        }
        return values;
    }

    private static Int2DoubleOpenHashMap reference() {
        return new Int2DoubleOpenHashMap(keys(), values());
    }

    private static Map<Integer, Double> boxedReference() {
        return new HashMap<>(reference());
    }

    private static void assertSameAsReference(FastutilInt2DoubleConcurrentHashMap map) {
        assertEquals(reference(), map);
        assertEquals(map, reference());
        assertEquals(reference().hashCode(), map.hashCode());
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void theFourConstructorsOfTheBaseGiveUsableMaps() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilInt2DoubleConcurrentHashMap[] maps = {new FastutilInt2DoubleConcurrentHashMap(),
            new FastutilInt2DoubleConcurrentHashMap(ENTRY_COUNT), new FastutilInt2DoubleConcurrentHashMap(policy),
            new FastutilInt2DoubleConcurrentHashMap(ENTRY_COUNT, policy)};
        for (final FastutilInt2DoubleConcurrentHashMap map : maps) {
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
        final FastutilInt2DoubleConcurrentHashMap map =
                new FastutilInt2DoubleConcurrentHashMap(ENTRY_COUNT, LOAD_FACTOR);
        assertEquals(LOAD_FACTOR, map.policy().growthLoadFactor());
        assertTrue(map.isEmpty());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilInt2DoubleConcurrentHashMap(1, 0.25f));
        assertThrows(IllegalArgumentException.class, () -> new FastutilInt2DoubleConcurrentHashMap(1, 1.5f));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2DoubleConcurrentHashMap(1, Float.NaN));
        assertEquals(1.0f, new FastutilInt2DoubleConcurrentHashMap(1, 1.0f).policy().growthLoadFactor());
    }

    @Test
    void theConstructorsOfAJavaMapCopyItsEntries() {
        final Map<Integer, Double> source = boxedReference();
        assertSameAsReference(new FastutilInt2DoubleConcurrentHashMap(source));
        final FastutilInt2DoubleConcurrentHashMap withFactor =
                new FastutilInt2DoubleConcurrentHashMap(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilInt2DoubleConcurrentHashMap withPolicy =
                new FastutilInt2DoubleConcurrentHashMap(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theConstructorsOfAFastutilMapCopyItsEntriesButNotItsDefaultReturnValue() {
        final Int2DoubleOpenHashMap source = reference();
        source.defaultReturnValue(Int2DoubleEntryData.plainValueAt(1000));
        final FastutilInt2DoubleConcurrentHashMap plain = new FastutilInt2DoubleConcurrentHashMap(source);
        assertSameAsReference(plain);
        assertEquals(0, plain.defaultReturnValue());
        final FastutilInt2DoubleConcurrentHashMap withFactor =
                new FastutilInt2DoubleConcurrentHashMap(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilInt2DoubleConcurrentHashMap withPolicy =
                new FastutilInt2DoubleConcurrentHashMap(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theArrayConstructorsPairTheKeysWithTheValues() {
        assertSameAsReference(new FastutilInt2DoubleConcurrentHashMap(keys(), values()));
        final FastutilInt2DoubleConcurrentHashMap withFactor =
                new FastutilInt2DoubleConcurrentHashMap(keys(), values(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
    }

    @Test
    void aKeyGivenTwiceInTheArraysKeepsTheLastValue() {
        final int key = Int2DoubleEntryData.keyAt(1);
        final int[] twice = {key, key};
        final double[] values = {Int2DoubleEntryData.plainValueAt(1), Int2DoubleEntryData.plainValueAt(2)};
        final FastutilInt2DoubleConcurrentHashMap map = new FastutilInt2DoubleConcurrentHashMap(twice, values);
        assertEquals(1, map.size());
        assertEquals(Int2DoubleEntryData.plainValueAt(2), map.get(key));
        assertEquals(new Int2DoubleOpenHashMap(twice, values), map);
    }

    @Test
    void arraysOfDifferentLengthAreRefused() {
        final int[] shortKeys = {Int2DoubleEntryData.keyAt(1)};
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2DoubleConcurrentHashMap(shortKeys, values()));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2DoubleConcurrentHashMap(shortKeys, values(), LOAD_FACTOR));
        assertThrows(IllegalArgumentException.class, () -> new Int2DoubleOpenHashMap(shortKeys, values()));
    }

    @Test
    void cloneCopiesTheEntriesThePolicyAndTheDefaultReturnValueAndIsIndependent() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final FastutilInt2DoubleConcurrentHashMap map = new FastutilInt2DoubleConcurrentHashMap(policy);
        map.defaultReturnValue(Int2DoubleEntryData.plainValueAt(1000));
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(keys()[index], values()[index]);
        }
        final FastutilInt2DoubleConcurrentHashMap copy = map.clone();
        assertEquals(FastutilInt2DoubleConcurrentHashMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(Int2DoubleEntryData.plainValueAt(1000), copy.defaultReturnValue());
        assertEquals(policy.initialTableLength(), copy.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), copy.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), copy.policy().growthLoadFactor());
        copy.put(Int2DoubleEntryData.keyAt(ENTRY_COUNT + 1), Int2DoubleEntryData.plainValueAt(1));
        assertNotEquals(map, copy);
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void cloneOfASubclassHasTheEntriesOfTheOriginal() {
        final PlainFastutilInt2DoubleSubclass subclass = new PlainFastutilInt2DoubleSubclass();
        subclass.put(Int2DoubleEntryData.keyAt(1), Int2DoubleEntryData.plainValueAt(1));
        assertEquals(subclass, subclass.clone());
    }

    @Test
    void ensureCapacityIsAHintThatChangesNothing() {
        final FastutilInt2DoubleConcurrentHashMap map = new FastutilInt2DoubleConcurrentHashMap(keys(), values());
        map.ensureCapacity(0);
        map.ensureCapacity(100_000);
        assertSameAsReference(map);
    }
}
