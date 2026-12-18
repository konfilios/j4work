// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against fastutil's own {@code Int2ObjectOpenHashMap}: seeded random sequences of every method of the
 * map interface, the boxed methods of {@code java.util.Map} with a null and a foreign argument among them, with null
 * values stored and handed to the functions, each call made on both maps with the same arguments and the default
 * return value initial and another. A step passes when the results agree (an exception by its class) and the maps are
 * then equal both ways with the same hash code, size, keys, values and entries. A second test sets a key to a null
 * value and calls each method that treats a null value in its own way on both maps.
 */
class FastutilInt2ObjectConcurrentHashMapDifferentialTest {

    private static final int STEPS = 3000;
    private static final int KEY_COUNT = 80;
    private static final int KEY_FIRST_INDEX = 60;
    private static final int VALUE_COUNT = 12;
    private static final int NULL_ONE_IN = 4;
    private static final Object FOREIGN = new StringBuilder("foreign");
    @Nullable
    private static final Integer NULL_KEY = null;
    @Nullable
    private static final String NULL_VALUE = null;
    private static final String DEFAULT_VALUE = "the default";
    private static final String COMPUTED = "computed";

    private final Map<String, BiFunction<Random, Int2ObjectMap<@Nullable String>, Object>> actions =
            new LinkedHashMap<>();

    FastutilInt2ObjectConcurrentHashMapDifferentialTest() {
        registerReadsAndWrites();
        registerComputes();
        registerBoxedMethods();
        registerBoxedComputes();
    }

    private static int key(Random random) {
        return Int2ObjectEntryData.keyAt(KEY_FIRST_INDEX + random.nextInt(KEY_COUNT));
    }

    private static Integer boxedKey(Random random) {
        return Integer.valueOf(key(random));
    }

    @Nullable
    private static String value(Random random) {
        if (random.nextInt(NULL_ONE_IN) == 0) {
            return NULL_VALUE;
        }
        return Int2ObjectEntryData.valueAt(random.nextInt(VALUE_COUNT));
    }

    @Nullable
    private static Integer nullableKey(Random random) {
        return random.nextInt(NULL_ONE_IN * 2) == 0 ? NULL_KEY : boxedKey(random);
    }

    @Nullable
    private static Object looseKey(Random random) {
        final int dice = random.nextInt(NULL_ONE_IN * 2);
        if (dice == 0) {
            return null;
        }
        return dice == 1 ? FOREIGN : boxedKey(random);
    }

    @Nullable
    private static Object looseValue(Random random) {
        final int dice = random.nextInt(NULL_ONE_IN * 2);
        if (dice == 0) {
            return null;
        }
        return dice == 1 ? FOREIGN : value(random);
    }

    private void registerReadsAndWrites() {
        actions.put("get", (random, map) -> attempt(() -> map.get(key(random))));
        actions.put("getOrDefault", (random, map) -> attempt(() -> map.getOrDefault(key(random), value(random))));
        actions.put("containsKey", (random, map) -> map.containsKey(key(random)));
        actions.put("containsValue", (random, map) -> map.containsValue(value(random)));
        actions.put("defaultReturnValue", (random, map) -> map.defaultReturnValue());
        actions.put("size", (random, map) -> map.size());
        actions.put("put", (random, map) -> attempt(() -> map.put(key(random), value(random))));
        actions.put("putIfAbsent", (random, map) -> attempt(() -> map.putIfAbsent(key(random), value(random))));
        actions.put("remove", (random, map) -> attempt(() -> map.remove(key(random))));
        actions.put("removeEntry", (random, map) -> attempt(() -> map.remove(key(random), value(random))));
        actions.put("replace", (random, map) -> attempt(() -> map.replace(key(random), value(random))));
        actions.put("replaceExpected",
                (random, map) -> attempt(() -> map.replace(key(random), value(random), value(random))));
        actions.put("putAll", (random, map) -> {
            final Map<Integer, @Nullable String> other = new HashMap<>();
            other.put(boxedKey(random), value(random));
            other.put(boxedKey(random), value(random));
            map.putAll(other);
            return other.size();
        });
        actions.put("clear", (random, map) -> {
            if (random.nextInt(KEY_COUNT) == 0) {
                map.clear();
            }
            return null;
        });
    }

    private void registerComputes() {
        actions.put("computeIfAbsentJdk", (random, map) -> {
            final boolean none = random.nextBoolean();
            final IntFunction<@Nullable String> function = given -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> map.computeIfAbsent(key(random), function));
        });
        actions.put("computeIfAbsentFastutil", (random, map) -> {
            final boolean none = random.nextBoolean();
            final Int2ObjectFunction<@Nullable String> function = given -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> map.computeIfAbsent(key(random), function));
        });
        actions.put("computeIfPresent", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<Integer, @Nullable String, @Nullable String> function =
                    (given, old) -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> map.computeIfPresent(key(random), function));
        });
        actions.put("compute", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<Integer, @Nullable String, @Nullable String> function =
                    (given, old) -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> map.compute(key(random), function));
        });
        actions.put("merge", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> function =
                    (old, given) -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> map.merge(key(random), value(random), function));
        });
        actions.put("replaceAll", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<Integer, @Nullable String, @Nullable String> function =
                    (given, old) -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> {
                map.replaceAll(function);
                return null;
            });
        });
    }

    private void registerBoxedMethods() {
        actions.put("boxedGet", (random, map) -> attempt(() -> map.get(looseKey(random))));
        actions.put("boxedGetOrDefault",
                (random, map) -> attempt(() -> map.getOrDefault(looseKey(random), value(random))));
        actions.put("boxedRemove", (random, map) -> attempt(() -> map.remove(looseKey(random))));
        actions.put("boxedPut", (random, map) -> attempt(() -> map.put(nullableKey(random), value(random))));
        actions.put("boxedPutIfAbsent",
                (random, map) -> attempt(() -> map.putIfAbsent(nullableKey(random), value(random))));
        actions.put("boxedRemoveEntry",
                (random, map) -> attempt(() -> map.remove(looseKey(random), looseValue(random))));
        actions.put("boxedReplace",
                (random, map) -> attempt(() -> map.replace(nullableKey(random), value(random))));
        actions.put("boxedReplaceExpected",
                (random, map) -> attempt(() -> map.replace(nullableKey(random), value(random), value(random))));
    }

    private void registerBoxedComputes() {
        actions.put("boxedComputeIfAbsent", (random, map) -> {
            final boolean none = random.nextBoolean();
            final Function<Integer, @Nullable String> function = given -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> map.computeIfAbsent(nullableKey(random), function));
        });
        actions.put("boxedComputeIfPresent", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<Integer, @Nullable String, @Nullable String> function =
                    (given, old) -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> map.computeIfPresent(nullableKey(random), function));
        });
        actions.put("boxedCompute", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<Integer, @Nullable String, @Nullable String> function =
                    (given, old) -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> map.compute(nullableKey(random), function));
        });
        actions.put("boxedMerge", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> function =
                    (old, given) -> none ? NULL_VALUE : COMPUTED;
            return attempt(() -> map.merge(nullableKey(random), value(random), function));
        });
    }

    /**
     * The result of a call, or the class of the exception it threw, so that two maps are compared by either.
     */
    @Nullable
    private static Object attempt(Supplier<@Nullable Object> call) {
        try {
            return call.get();
        } catch (RuntimeException thrown) {
            return thrown.getClass();
        }
    }

    private static List<String> sortedValues(Int2ObjectMap<@Nullable String> map) {
        final List<String> texts = new ArrayList<>();
        for (final String each : map.values()) {
            texts.add(String.valueOf(each));
        }
        Collections.sort(texts);
        return texts;
    }

    private static void assertSameState(FastutilInt2ObjectConcurrentHashMap<@Nullable String> adapter,
            Int2ObjectOpenHashMap<@Nullable String> reference, String message) {
        assertEquals(reference, adapter, message);
        assertEquals(adapter, reference, message);
        assertEquals(reference.hashCode(), adapter.hashCode(), message);
        assertEquals(reference.size(), adapter.size(), message);
        assertEquals(new HashSet<>(reference.keySet()), new HashSet<>(adapter.keySet()), message);
        assertEquals(sortedValues(reference), sortedValues(adapter), message);
        assertEquals(new HashMap<>(reference), new HashMap<>(adapter), message);
    }

    private void compare(long seed, @Nullable String defaultReturnValue) {
        final Random master = new Random(seed);
        final FastutilInt2ObjectConcurrentHashMap<@Nullable String> adapter =
                new FastutilInt2ObjectConcurrentHashMap<>();
        final Int2ObjectOpenHashMap<@Nullable String> reference = new Int2ObjectOpenHashMap<>();
        adapter.defaultReturnValue(defaultReturnValue);
        reference.defaultReturnValue(defaultReturnValue);
        final List<Map.Entry<String, BiFunction<Random, Int2ObjectMap<@Nullable String>, Object>>> chosen =
                new ArrayList<>(actions.entrySet());
        for (int step = 0; step < STEPS; step++) {
            final long stepSeed = master.nextLong();
            final Map.Entry<String, BiFunction<Random, Int2ObjectMap<@Nullable String>, Object>> entry =
                    chosen.get(master.nextInt(chosen.size()));
            final String name = entry.getKey();
            final BiFunction<Random, Int2ObjectMap<@Nullable String>, Object> action = entry.getValue();
            assertEquals(action.apply(new Random(stepSeed), reference), action.apply(new Random(stepSeed), adapter),
                    "step " + step + " " + name + " with the seed " + seed);
            assertSameState(adapter, reference, "after step " + step + " with the seed " + seed);
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L, 3L})
    void everyMethodAgreesWithFastutilUnderTheInitialDefaultReturnValue(long seed) {
        compare(seed, NULL_VALUE);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L, 3L})
    void everyMethodAgreesWithFastutilUnderAnotherDefaultReturnValue(long seed) {
        compare(seed, DEFAULT_VALUE);
    }

    @Test
    void aKeyWithANullValueIsTreatedAsFastutilTreatsIt() {
        final int key = Int2ObjectEntryData.keyAt(1);
        final Integer boxed = Integer.valueOf(key);
        final Map<String, Function<Int2ObjectMap<@Nullable String>, Object>> operations = new LinkedHashMap<>();
        operations.put("get", map -> map.get(key));
        operations.put("getOrDefault", map -> map.getOrDefault(key, DEFAULT_VALUE));
        operations.put("boxedGet", map -> map.get((Object) boxed));
        operations.put("boxedGetOrDefault", map -> map.getOrDefault((Object) boxed, DEFAULT_VALUE));
        operations.put("containsKey", map -> map.containsKey(key));
        operations.put("containsNullValue", map -> map.containsValue(NULL_VALUE));
        operations.put("putIfAbsent", map -> map.putIfAbsent(key, COMPUTED));
        operations.put("boxedPutIfAbsent", map -> map.putIfAbsent(boxed, COMPUTED));
        operations.put("computeIfAbsent", map -> {
            final IntFunction<@Nullable String> function = given -> COMPUTED;
            return map.computeIfAbsent(key, function);
        });
        operations.put("boxedComputeIfAbsent", map -> map.computeIfAbsent(boxed, given -> COMPUTED));
        operations.put("computeIfPresent", map -> map.computeIfPresent(key, (given, old) -> COMPUTED));
        operations.put("compute", map -> map.compute(key, (given, old) -> old == null ? COMPUTED : null));
        operations.put("merge", map -> map.merge(key, COMPUTED, (old, given) -> given));
        operations.put("replaceAll", map -> {
            map.replaceAll((given, old) -> COMPUTED);
            return null;
        });
        operations.put("replace", map -> map.replace(key, COMPUTED));
        operations.put("removeEntry", map -> map.remove(key, NULL_VALUE));
        operations.put("remove", map -> map.remove(key));
        for (final Map.Entry<String, Function<Int2ObjectMap<@Nullable String>, Object>> operation
                : operations.entrySet()) {
            final FastutilInt2ObjectConcurrentHashMap<@Nullable String> adapter =
                    new FastutilInt2ObjectConcurrentHashMap<>();
            final Int2ObjectOpenHashMap<@Nullable String> reference = new Int2ObjectOpenHashMap<>();
            adapter.defaultReturnValue(DEFAULT_VALUE);
            reference.defaultReturnValue(DEFAULT_VALUE);
            adapter.put(key, NULL_VALUE);
            reference.put(key, NULL_VALUE);
            final Object expected = attempt(() -> operation.getValue().apply(reference));
            final Object actual = attempt(() -> operation.getValue().apply(adapter));
            assertEquals(expected, actual, operation.getKey());
            assertSameState(adapter, reference, "after " + operation.getKey());
        }
    }
}
