// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the adapter against fastutil's own: the same entries, the default return value of the new map
 * the initial one, a load factor inside the range of the table policy and refused outside it, arrays of different
 * length refused, a null source refused; {@code clone} and {@code ensureCapacity}.
 */
class FastutilInt2LongConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 40;
    private static final float LOAD_FACTOR = 0.5f;

    private static int[] keys() {
        final int[] keys = new int[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            keys[index] = Int2LongEntryData.keyAt(index);
        }
        return keys;
    }

    private static long[] values() {
        final long[] values = new long[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            values[index] = Int2LongEntryData.plainValueAt(index + 1);
        }
        return values;
    }

    private static Int2LongOpenHashMap reference() {
        return new Int2LongOpenHashMap(keys(), values());
    }

    private static Map<Integer, Long> boxedReference() {
        return new HashMap<>(reference());
    }

    private static void assertSameAsReference(FastutilInt2LongConcurrentHashMap map) {
        assertEquals(reference(), map);
        assertEquals(map, reference());
        assertEquals(reference().hashCode(), map.hashCode());
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void theFourConstructorsOfTheBaseGiveUsableMaps() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilInt2LongConcurrentHashMap[] maps = {new FastutilInt2LongConcurrentHashMap(),
            new FastutilInt2LongConcurrentHashMap(ENTRY_COUNT), new FastutilInt2LongConcurrentHashMap(policy),
            new FastutilInt2LongConcurrentHashMap(ENTRY_COUNT, policy)};
        for (final FastutilInt2LongConcurrentHashMap map : maps) {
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
        final FastutilInt2LongConcurrentHashMap map =
                new FastutilInt2LongConcurrentHashMap(ENTRY_COUNT, LOAD_FACTOR);
        assertEquals(LOAD_FACTOR, map.policy().growthLoadFactor());
        assertTrue(map.isEmpty());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FastutilInt2LongConcurrentHashMap(1, 0.25f));
        assertThrows(IllegalArgumentException.class, () -> new FastutilInt2LongConcurrentHashMap(1, 1.5f));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2LongConcurrentHashMap(1, Float.NaN));
        assertEquals(1.0f, new FastutilInt2LongConcurrentHashMap(1, 1.0f).policy().growthLoadFactor());
    }

    @Test
    void theConstructorsOfAJavaMapCopyItsEntries() {
        final Map<Integer, Long> source = boxedReference();
        assertSameAsReference(new FastutilInt2LongConcurrentHashMap(source));
        final FastutilInt2LongConcurrentHashMap withFactor =
                new FastutilInt2LongConcurrentHashMap(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilInt2LongConcurrentHashMap withPolicy =
                new FastutilInt2LongConcurrentHashMap(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theConstructorsOfAFastutilMapCopyItsEntriesButNotItsDefaultReturnValue() {
        final Int2LongOpenHashMap source = reference();
        source.defaultReturnValue(Int2LongEntryData.plainValueAt(1000));
        final FastutilInt2LongConcurrentHashMap plain = new FastutilInt2LongConcurrentHashMap(source);
        assertSameAsReference(plain);
        assertEquals(0, plain.defaultReturnValue());
        final FastutilInt2LongConcurrentHashMap withFactor =
                new FastutilInt2LongConcurrentHashMap(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilInt2LongConcurrentHashMap withPolicy =
                new FastutilInt2LongConcurrentHashMap(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theArrayConstructorsPairTheKeysWithTheValues() {
        assertSameAsReference(new FastutilInt2LongConcurrentHashMap(keys(), values()));
        final FastutilInt2LongConcurrentHashMap withFactor =
                new FastutilInt2LongConcurrentHashMap(keys(), values(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
    }

    @Test
    void aKeyGivenTwiceInTheArraysKeepsTheLastValue() {
        final int key = Int2LongEntryData.keyAt(1);
        final int[] twice = {key, key};
        final long[] values = {Int2LongEntryData.plainValueAt(1), Int2LongEntryData.plainValueAt(2)};
        final FastutilInt2LongConcurrentHashMap map = new FastutilInt2LongConcurrentHashMap(twice, values);
        assertEquals(1, map.size());
        assertEquals(Int2LongEntryData.plainValueAt(2), map.get(key));
        assertEquals(new Int2LongOpenHashMap(twice, values), map);
    }

    @Test
    void arraysOfDifferentLengthAreRefused() {
        final int[] shortKeys = {Int2LongEntryData.keyAt(1)};
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2LongConcurrentHashMap(shortKeys, values()));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2LongConcurrentHashMap(shortKeys, values(), LOAD_FACTOR));
        assertThrows(IllegalArgumentException.class, () -> new Int2LongOpenHashMap(shortKeys, values()));
    }

    @Test
    void cloneCopiesTheEntriesThePolicyAndTheDefaultReturnValueAndIsIndependent() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final FastutilInt2LongConcurrentHashMap map = new FastutilInt2LongConcurrentHashMap(policy);
        map.defaultReturnValue(Int2LongEntryData.plainValueAt(1000));
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(keys()[index], values()[index]);
        }
        final FastutilInt2LongConcurrentHashMap copy = map.clone();
        assertEquals(FastutilInt2LongConcurrentHashMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals(Int2LongEntryData.plainValueAt(1000), copy.defaultReturnValue());
        assertEquals(policy.initialTableLength(), copy.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), copy.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), copy.policy().growthLoadFactor());
        copy.put(Int2LongEntryData.keyAt(ENTRY_COUNT + 1), Int2LongEntryData.plainValueAt(1));
        assertNotEquals(map, copy);
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void cloneOfASubclassHasTheEntriesOfTheOriginal() {
        final PlainFastutilInt2LongSubclass subclass = new PlainFastutilInt2LongSubclass();
        subclass.put(Int2LongEntryData.keyAt(1), Int2LongEntryData.plainValueAt(1));
        assertEquals(subclass, subclass.clone());
    }

    @Test
    void ensureCapacityIsAHintThatChangesNothing() {
        final FastutilInt2LongConcurrentHashMap map = new FastutilInt2LongConcurrentHashMap(keys(), values());
        map.ensureCapacity(0);
        map.ensureCapacity(100_000);
        assertSameAsReference(map);
    }
}
