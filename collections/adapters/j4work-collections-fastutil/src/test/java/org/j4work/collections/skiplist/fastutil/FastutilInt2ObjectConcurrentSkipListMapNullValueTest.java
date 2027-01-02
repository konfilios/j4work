// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Null values of the sorted map adapter by hand, through the map and through a view. The methods with a primitive key
 * count a key with a null value as present, as the default methods of {@code Int2ObjectMap} do; the methods of
 * {@code java.util.Map} with a boxed key count it as absent where the defaults of {@code Map} do.
 */
class FastutilInt2ObjectConcurrentSkipListMapNullValueTest {

    private static final int PRESENT = 1;
    private static final int ABSENT = 2;
    private static final int END = 10;
    private static final String DEFAULT = "the default";
    private static final String GIVEN = "given";
    @Nullable
    private static final Integer NULL_KEY = null;

    /**
     * A map, and a view of another, each with a null value for one key and a default return value.
     */
    private static List<Int2ObjectSortedMap<@Nullable String>> targets() {
        final List<Int2ObjectSortedMap<@Nullable String>> targets = new ArrayList<>();
        targets.add(oneNull());
        targets.add(oneNull().headMap(END));
        for (final Int2ObjectSortedMap<@Nullable String> target : targets) {
            target.defaultReturnValue(DEFAULT);
        }
        return targets;
    }

    private static FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> oneNull() {
        final FastutilInt2ObjectConcurrentSkipListMap<@Nullable String> map =
                new FastutilInt2ObjectConcurrentSkipListMap<>();
        map.put(PRESENT, null);
        return map;
    }

    // ---- null values are values ----

    @Test
    void aKeyWithANullValueIsContainedAndReadAsNull() {
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertTrue(map.containsKey(PRESENT));
            assertTrue(map.containsValue(null));
            assertNull(map.get(PRESENT));
            assertEquals(DEFAULT, map.get(ABSENT));
            assertEquals("{" + PRESENT + "=>null}", map.toString());
        }
    }

    // ---- the compute family with a primitive key: present ----

    @Test
    void computeIfPresentCallsTheFunctionWithANullOldValue() {
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            final List<@Nullable String> seen = new ArrayList<>();
            assertEquals(GIVEN, map.computeIfPresent(PRESENT, (key, old) -> {
                seen.add(old);
                return GIVEN;
            }));
            assertEquals(1, seen.size());
            assertNull(seen.get(0));
            assertEquals(GIVEN, map.get(PRESENT));
        }
    }

    @Test
    void mergeCallsTheFunctionWithANullOldValueAndTheGivenOne() {
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> joined =
                    (old, given) -> old + "+" + given;
            assertEquals("null+" + GIVEN, map.merge(PRESENT, GIVEN, joined));
            assertEquals("null+" + GIVEN, map.get(PRESENT));
        }
    }

    @Test
    void aNullResultRemovesTheKeyAndGivesTheDefaultReturnValue() {
        final BiFunction<Integer, @Nullable String, @Nullable String> toNull = (key, old) -> null;
        final BiFunction<@Nullable String, @Nullable String, @Nullable String> merged = (old, given) -> null;
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertEquals(DEFAULT, map.compute(PRESENT, toNull));
            assertFalse(map.containsKey(PRESENT));
            map.put(PRESENT, null);
            assertEquals(DEFAULT, map.computeIfPresent(PRESENT, toNull));
            assertFalse(map.containsKey(PRESENT));
            map.put(PRESENT, null);
            assertEquals(DEFAULT, map.merge(PRESENT, GIVEN, merged));
            assertFalse(map.containsKey(PRESENT));
        }
    }

    @Test
    void computeIfAbsentWithAnOperatorEntersANullResultAndReturnsNull() {
        final IntFunction<@Nullable String> toNull = key -> null;
        final IntFunction<@Nullable String> toGiven = key -> GIVEN;
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertNull(map.computeIfAbsent(ABSENT, toNull));
            assertTrue(map.containsKey(ABSENT));
            assertNull(map.computeIfAbsent(ABSENT, toGiven));
            assertNull(map.computeIfAbsent(PRESENT, toGiven));
        }
    }

    @Test
    void computeIfAbsentWithAFastutilFunctionThatLacksTheKeyGivesTheDefaultReturnValue() {
        final Int2ObjectFunction<@Nullable String> lacking = new Int2ObjectRBTreeMap<>();
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertEquals(DEFAULT, map.computeIfAbsent(ABSENT, lacking));
            assertFalse(map.containsKey(ABSENT));
        }
    }

    @Test
    void computeIfAbsentWithAFastutilFunctionEntersTheNullItHas() {
        final Int2ObjectRBTreeMap<@Nullable String> holding = new Int2ObjectRBTreeMap<>();
        holding.put(ABSENT, null);
        final Int2ObjectFunction<@Nullable String> function = holding;
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertNull(map.computeIfAbsent(ABSENT, function));
            assertTrue(map.containsKey(ABSENT));
        }
    }

    @Test
    void putIfAbsentLeavesAPresentNullValueAlone() {
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertNull(map.putIfAbsent(PRESENT, GIVEN));
            assertNull(map.get(PRESENT));
        }
    }

    // ---- the methods of java.util.Map with a boxed key: a null value counts as absent ----

    @Test
    void theBoxedPutIfAbsentReplacesANullValue() {
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertNull(map.putIfAbsent(Integer.valueOf(PRESENT), GIVEN));
            assertEquals(GIVEN, map.get(PRESENT));
        }
    }

    @Test
    void theBoxedComputeIfAbsentCallsTheFunctionForANullValue() {
        final Function<Integer, @Nullable String> function = key -> GIVEN;
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertEquals(GIVEN, map.computeIfAbsent(Integer.valueOf(PRESENT), function));
            assertEquals(GIVEN, map.get(PRESENT));
        }
    }

    @Test
    void theBoxedComputeIfPresentDoesNothingForANullValue() {
        final BiFunction<Integer, @Nullable String, @Nullable String> function = (key, old) -> GIVEN;
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertNull(map.computeIfPresent(Integer.valueOf(PRESENT), function));
            assertTrue(map.containsKey(PRESENT));
            assertNull(map.get(PRESENT));
        }
    }

    @Test
    void theBoxedMergeEntersTheValueOverANullOneWithoutCallingTheFunction() {
        final BiFunction<@Nullable String, @Nullable String, @Nullable String> refusing = (old, given) -> {
            throw new AssertionError("the function must not be called");
        };
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertEquals(GIVEN, map.merge(Integer.valueOf(PRESENT), GIVEN, refusing));
            assertEquals(GIVEN, map.get(PRESENT));
        }
    }

    @Test
    void theBoxedComputeGivesTheFunctionNullForANullValueAndANullResultRemoves() {
        final BiFunction<Integer, @Nullable String, @Nullable String> toNull = (key, old) -> old;
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertNull(map.compute(Integer.valueOf(PRESENT), toNull));
            assertFalse(map.containsKey(PRESENT));
        }
    }

    @Test
    void aNullKeyBehavesAsInTheDefaultsOfMap() {
        final Function<Integer, @Nullable String> absentToNull = key -> null;
        final Function<Integer, @Nullable String> absentToValue = key -> GIVEN;
        final BiFunction<Integer, @Nullable String, @Nullable String> computingNull = (key, old) -> null;
        final BiFunction<Integer, @Nullable String, @Nullable String> computingValue = (key, old) -> GIVEN;
        final BiFunction<@Nullable String, @Nullable String, @Nullable String> merging = (old, given) -> given;
        for (final Int2ObjectSortedMap<@Nullable String> map : targets()) {
            assertNull(map.get(NULL_KEY));
            assertNull(map.remove(NULL_KEY));
            assertNull(map.replace(NULL_KEY, GIVEN));
            assertNull(map.computeIfPresent(NULL_KEY, computingValue));
            assertNull(map.computeIfAbsent(NULL_KEY, absentToNull));
            assertNull(map.compute(NULL_KEY, computingNull));
            assertThrows(NullPointerException.class, () -> map.put(NULL_KEY, GIVEN));
            assertThrows(NullPointerException.class, () -> map.putIfAbsent(NULL_KEY, GIVEN));
            assertThrows(NullPointerException.class, () -> map.computeIfAbsent(NULL_KEY, absentToValue));
            assertThrows(NullPointerException.class, () -> map.compute(NULL_KEY, computingValue));
            assertThrows(NullPointerException.class, () -> map.merge(NULL_KEY, GIVEN, merging));
            assertEquals(1, map.size());
        }
    }
}
