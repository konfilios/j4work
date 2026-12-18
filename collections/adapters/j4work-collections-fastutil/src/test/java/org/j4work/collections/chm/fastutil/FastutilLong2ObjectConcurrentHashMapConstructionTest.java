// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the object-valued adapter against fastutil's own, with a null value among the entries: the same
 * entries, the default return value of the new map the initial one, a load factor inside the range of the table policy
 * and refused outside it, arrays of different length refused, a null source refused; {@code clone} and
 * {@code ensureCapacity}.
 */
class FastutilLong2ObjectConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 40;
    private static final int NULL_VALUE_INDEX = 5;
    private static final float LOAD_FACTOR = 0.5f;

    private static long[] keys() {
        final long[] keys = new long[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            keys[index] = Long2ObjectEntryData.keyAt(index);
        }
        return keys;
    }

    private static @Nullable String[] values() {
        final @Nullable String[] values = new String[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            values[index] = index == NULL_VALUE_INDEX ? null : Long2ObjectEntryData.valueAt(index);
        }
        return values;
    }

    private static Long2ObjectOpenHashMap<@Nullable String> reference() {
        return new Long2ObjectOpenHashMap<>(keys(), values());
    }

    private static void assertSameAsReference(FastutilLong2ObjectConcurrentHashMap<@Nullable String> map) {
        assertEquals(reference(), map);
        assertEquals(map, reference());
        assertEquals(reference().hashCode(), map.hashCode());
        assertEquals(ENTRY_COUNT, map.size());
        assertTrue(map.containsKey(Long2ObjectEntryData.keyAt(NULL_VALUE_INDEX)));
        assertNull(map.get(Long2ObjectEntryData.keyAt(NULL_VALUE_INDEX)));
    }

    @Test
    void theFourConstructorsOfTheBaseGiveUsableMaps() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final List<FastutilLong2ObjectConcurrentHashMap<@Nullable String>> maps = List.of(
                new FastutilLong2ObjectConcurrentHashMap<>(),
                new FastutilLong2ObjectConcurrentHashMap<>(ENTRY_COUNT),
                new FastutilLong2ObjectConcurrentHashMap<>(policy),
                new FastutilLong2ObjectConcurrentHashMap<>(ENTRY_COUNT, policy));
        for (final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map : maps) {
            assertTrue(map.isEmpty());
            assertNull(map.defaultReturnValue());
            for (int index = 0; index < ENTRY_COUNT; index++) {
                map.put(keys()[index], values()[index]);
            }
            assertSameAsReference(map);
        }
        assertEquals(policy.initialTableLength(), maps.get(2).policy().initialTableLength());
    }

    @Test
    void theExpectedSizeAndLoadFactorConstructorSetsTheGrowthLoadFactor() {
        final FastutilLong2ObjectConcurrentHashMap<String> map =
                new FastutilLong2ObjectConcurrentHashMap<>(ENTRY_COUNT, LOAD_FACTOR);
        assertEquals(LOAD_FACTOR, map.policy().growthLoadFactor());
        assertTrue(map.isEmpty());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2ObjectConcurrentHashMap<String>(1, 0.25f));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2ObjectConcurrentHashMap<String>(1, 1.5f));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2ObjectConcurrentHashMap<String>(1, Float.NaN));
        final FastutilLong2ObjectConcurrentHashMap<String> atTheLimit =
                new FastutilLong2ObjectConcurrentHashMap<>(1, 1.0f);
        assertEquals(1.0f, atTheLimit.policy().growthLoadFactor());
    }

    @Test
    void theConstructorsOfAJavaMapCopyItsEntries() {
        final Map<Long, @Nullable String> source = new HashMap<>(reference());
        assertSameAsReference(new FastutilLong2ObjectConcurrentHashMap<>(source));
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> withFactor =
                new FastutilLong2ObjectConcurrentHashMap<>(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> withPolicy =
                new FastutilLong2ObjectConcurrentHashMap<>(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theConstructorsOfAFastutilMapCopyItsEntriesButNotItsDefaultReturnValue() {
        final Long2ObjectOpenHashMap<@Nullable String> source = reference();
        source.defaultReturnValue("the default");
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> plain =
                new FastutilLong2ObjectConcurrentHashMap<>(source);
        assertSameAsReference(plain);
        assertNull(plain.defaultReturnValue());
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> withFactor =
                new FastutilLong2ObjectConcurrentHashMap<>(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> withPolicy =
                new FastutilLong2ObjectConcurrentHashMap<>(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theArrayConstructorsPairTheKeysWithTheValues() {
        assertSameAsReference(new FastutilLong2ObjectConcurrentHashMap<>(keys(), values()));
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> withFactor =
                new FastutilLong2ObjectConcurrentHashMap<>(keys(), values(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
    }

    @Test
    void aKeyGivenTwiceInTheArraysKeepsTheLastValue() {
        final long key = Long2ObjectEntryData.keyAt(1);
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentHashMap<>(new long[] {key, key},
                        new String[] {"first", "second"});
        assertEquals(1, map.size());
        assertEquals("second", map.get(key));
    }

    @Test
    void arraysOfDifferentLengthAreRefused() {
        final long[] shortKeys = {Long2ObjectEntryData.keyAt(1)};
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2ObjectConcurrentHashMap<@Nullable String>(shortKeys, values()));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilLong2ObjectConcurrentHashMap<@Nullable String>(shortKeys, values(), LOAD_FACTOR));
        assertThrows(IllegalArgumentException.class,
                () -> new Long2ObjectOpenHashMap<@Nullable String>(shortKeys, values()));
    }

    @Test
    void cloneCopiesTheEntriesThePolicyAndTheDefaultReturnValueAndIsIndependent() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentHashMap<>(policy);
        map.defaultReturnValue("the default");
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(keys()[index], values()[index]);
        }
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> copy = map.clone();
        assertEquals(FastutilLong2ObjectConcurrentHashMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals("the default", copy.defaultReturnValue());
        assertEquals(policy.initialTableLength(), copy.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), copy.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), copy.policy().growthLoadFactor());
        copy.put(Long2ObjectEntryData.keyAt(ENTRY_COUNT + 1), "more");
        assertNotEquals(map, copy);
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void ensureCapacityIsAHintThatChangesNothing() {
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentHashMap<>(keys(), values());
        map.ensureCapacity(0);
        map.ensureCapacity(100_000);
        assertSameAsReference(map);
    }
}
