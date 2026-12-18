// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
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
class FastutilInt2ObjectConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 40;
    private static final int NULL_VALUE_INDEX = 5;
    private static final float LOAD_FACTOR = 0.5f;

    private static int[] keys() {
        final int[] keys = new int[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            keys[index] = Int2ObjectEntryData.keyAt(index);
        }
        return keys;
    }

    private static @Nullable String[] values() {
        final @Nullable String[] values = new String[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            values[index] = index == NULL_VALUE_INDEX ? null : Int2ObjectEntryData.valueAt(index);
        }
        return values;
    }

    private static Int2ObjectOpenHashMap<@Nullable String> reference() {
        return new Int2ObjectOpenHashMap<>(keys(), values());
    }

    private static void assertSameAsReference(FastutilInt2ObjectConcurrentHashMap<@Nullable String> map) {
        assertEquals(reference(), map);
        assertEquals(map, reference());
        assertEquals(reference().hashCode(), map.hashCode());
        assertEquals(ENTRY_COUNT, map.size());
        assertTrue(map.containsKey(Int2ObjectEntryData.keyAt(NULL_VALUE_INDEX)));
        assertNull(map.get(Int2ObjectEntryData.keyAt(NULL_VALUE_INDEX)));
    }

    @Test
    void theFourConstructorsOfTheBaseGiveUsableMaps() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final List<FastutilInt2ObjectConcurrentHashMap<@Nullable String>> maps = List.of(
                new FastutilInt2ObjectConcurrentHashMap<>(),
                new FastutilInt2ObjectConcurrentHashMap<>(ENTRY_COUNT),
                new FastutilInt2ObjectConcurrentHashMap<>(policy),
                new FastutilInt2ObjectConcurrentHashMap<>(ENTRY_COUNT, policy));
        for (final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map : maps) {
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
        final FastutilInt2ObjectConcurrentHashMap<String> map =
                new FastutilInt2ObjectConcurrentHashMap<>(ENTRY_COUNT, LOAD_FACTOR);
        assertEquals(LOAD_FACTOR, map.policy().growthLoadFactor());
        assertTrue(map.isEmpty());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2ObjectConcurrentHashMap<String>(1, 0.25f));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2ObjectConcurrentHashMap<String>(1, 1.5f));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2ObjectConcurrentHashMap<String>(1, Float.NaN));
        final FastutilInt2ObjectConcurrentHashMap<String> atTheLimit =
                new FastutilInt2ObjectConcurrentHashMap<>(1, 1.0f);
        assertEquals(1.0f, atTheLimit.policy().growthLoadFactor());
    }

    @Test
    void theConstructorsOfAJavaMapCopyItsEntries() {
        final Map<Integer, @Nullable String> source = new HashMap<>(reference());
        assertSameAsReference(new FastutilInt2ObjectConcurrentHashMap<>(source));
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> withFactor =
                new FastutilInt2ObjectConcurrentHashMap<>(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> withPolicy =
                new FastutilInt2ObjectConcurrentHashMap<>(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theConstructorsOfAFastutilMapCopyItsEntriesButNotItsDefaultReturnValue() {
        final Int2ObjectOpenHashMap<@Nullable String> source = reference();
        source.defaultReturnValue("the default");
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> plain =
                new FastutilInt2ObjectConcurrentHashMap<>(source);
        assertSameAsReference(plain);
        assertNull(plain.defaultReturnValue());
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> withFactor =
                new FastutilInt2ObjectConcurrentHashMap<>(source, LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64);
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> withPolicy =
                new FastutilInt2ObjectConcurrentHashMap<>(source, policy);
        assertSameAsReference(withPolicy);
        assertEquals(policy.initialTableLength(), withPolicy.policy().initialTableLength());
    }

    @Test
    void theArrayConstructorsPairTheKeysWithTheValues() {
        assertSameAsReference(new FastutilInt2ObjectConcurrentHashMap<>(keys(), values()));
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> withFactor =
                new FastutilInt2ObjectConcurrentHashMap<>(keys(), values(), LOAD_FACTOR);
        assertSameAsReference(withFactor);
        assertEquals(LOAD_FACTOR, withFactor.policy().growthLoadFactor());
    }

    @Test
    void aKeyGivenTwiceInTheArraysKeepsTheLastValue() {
        final int key = Int2ObjectEntryData.keyAt(1);
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentHashMap<>(new int[] {key, key},
                        new String[] {"first", "second"});
        assertEquals(1, map.size());
        assertEquals("second", map.get(key));
    }

    @Test
    void arraysOfDifferentLengthAreRefused() {
        final int[] shortKeys = {Int2ObjectEntryData.keyAt(1)};
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2ObjectConcurrentHashMap<@Nullable String>(shortKeys, values()));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilInt2ObjectConcurrentHashMap<@Nullable String>(shortKeys, values(), LOAD_FACTOR));
        assertThrows(IllegalArgumentException.class,
                () -> new Int2ObjectOpenHashMap<@Nullable String>(shortKeys, values()));
    }

    @Test
    void cloneCopiesTheEntriesThePolicyAndTheDefaultReturnValueAndIsIndependent() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(64)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentHashMap<>(policy);
        map.defaultReturnValue("the default");
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(keys()[index], values()[index]);
        }
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> copy = map.clone();
        assertEquals(FastutilInt2ObjectConcurrentHashMap.class, copy.getClass());
        assertEquals(map, copy);
        assertEquals("the default", copy.defaultReturnValue());
        assertEquals(policy.initialTableLength(), copy.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), copy.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), copy.policy().growthLoadFactor());
        copy.put(Int2ObjectEntryData.keyAt(ENTRY_COUNT + 1), "more");
        assertNotEquals(map, copy);
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void ensureCapacityIsAHintThatChangesNothing() {
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentHashMap<>(keys(), values());
        map.ensureCapacity(0);
        map.ensureCapacity(100_000);
        assertSameAsReference(map);
    }
}
