// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unimi.dsi.fastutil.longs.Long2DoubleFunction;
import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongToDoubleFunction;
import java.util.function.LongFunction;
import java.util.function.DoubleBinaryOperator;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against fastutil's own {@code Long2DoubleOpenHashMap}: seeded random sequences of every method of the
 * map interface, the boxed methods of {@code java.util.Map} with a null and a foreign argument among them, and of
 * {@code addTo}, each call made on both maps with the same arguments, with the default return value at its initial
 * value and at another one. A step passes when the results agree (an exception by its class) and the two maps are then
 * equal both ways with the same hash code, size, keys, values and entries. The keys are spread over every range of a
 * table.
 */
class FastutilLong2DoubleConcurrentHashMapDifferentialTest {

    private static final int STEPS = 3000;
    private static final int KEY_COUNT = 80;
    private static final int KEY_FIRST_INDEX = 60;
    private static final int VALUE_RANGE = 21;
    private static final int ADD_TO_ONE_IN = 12;
    private static final int NULL_ONE_IN = 8;
    private static final Object FOREIGN = "not a number";
    @Nullable
    private static final Long NULL_KEY = null;
    @Nullable
    private static final Double NULL_VALUE = null;

    /**
     * Every call of the map interface, by name; each takes the random source that makes its arguments and the map.
     */
    private final Map<String, BiFunction<Random, Long2DoubleMap, Object>> actions = new LinkedHashMap<>();

    FastutilLong2DoubleConcurrentHashMapDifferentialTest() {
        registerReads();
        registerPrimitiveWrites();
        registerPrimitiveComputes();
        registerBoxedMethods();
        registerBoxedComputes();
    }

    private static long key(Random random) {
        return Long2DoubleEntryData.keyAt(KEY_FIRST_INDEX + random.nextInt(KEY_COUNT));
    }

    private static double value(Random random) {
        return Long2DoubleEntryData.plainValueAt(random.nextInt(VALUE_RANGE) - VALUE_RANGE / 2);
    }

    private static Long boxedKey(Random random) {
        return Long.valueOf(key(random));
    }

    private static Double boxedValue(Random random) {
        return Double.valueOf(value(random));
    }

    /**
     * A key argument of a method that takes an Object: mostly a key, sometimes a null or a value of a foreign type.
     */
    @Nullable
    private static Object looseKey(Random random) {
        final int dice = random.nextInt(NULL_ONE_IN);
        if (dice == 0) {
            return null;
        }
        if (dice == 1) {
            return FOREIGN;
        }
        return boxedKey(random);
    }

    @Nullable
    private static Object looseValue(Random random) {
        final int dice = random.nextInt(NULL_ONE_IN);
        if (dice == 0) {
            return null;
        }
        if (dice == 1) {
            return FOREIGN;
        }
        return boxedValue(random);
    }

    @Nullable
    private static Long nullableKey(Random random) {
        return random.nextInt(NULL_ONE_IN) == 0 ? NULL_KEY : boxedKey(random);
    }

    @Nullable
    private static Double nullableValue(Random random) {
        return random.nextInt(NULL_ONE_IN) == 0 ? NULL_VALUE : boxedValue(random);
    }

    private void registerReads() {
        actions.put("get", (random, map) -> map.get(key(random)));
        actions.put("getOrDefault", (random, map) -> map.getOrDefault(key(random), value(random)));
        actions.put("containsKey", (random, map) -> map.containsKey(key(random)));
        actions.put("containsValue", (random, map) -> map.containsValue(value(random)));
        actions.put("defaultReturnValue", (random, map) -> map.defaultReturnValue());
        actions.put("size", (random, map) -> map.size());
        actions.put("isEmpty", (random, map) -> map.isEmpty());
    }

    private void registerPrimitiveWrites() {
        actions.put("put", (random, map) -> map.put(key(random), value(random)));
        actions.put("putIfAbsent", (random, map) -> map.putIfAbsent(key(random), value(random)));
        actions.put("remove", (random, map) -> map.remove(key(random)));
        actions.put("removeEntry", (random, map) -> map.remove(key(random), value(random)));
        actions.put("replace", (random, map) -> map.replace(key(random), value(random)));
        actions.put("replaceExpected", (random, map) -> map.replace(key(random), value(random), value(random)));
        actions.put("putAll", (random, map) -> {
            final Map<Long, Double> other = new HashMap<>();
            other.put(boxedKey(random), boxedValue(random));
            other.put(boxedKey(random), boxedValue(random));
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

    private void registerPrimitiveComputes() {
        actions.put("computeIfAbsentOperator", (random, map) -> {
            final LongToDoubleFunction function = given -> Long2DoubleEntryData.derivedFrom(given);
            return map.computeIfAbsent(key(random), function);
        });
        actions.put("computeIfAbsentFastutil", (random, map) -> {
            final Long2DoubleFunction function = given -> Long2DoubleEntryData.derivedFrom(given);
            return map.computeIfAbsent(key(random), function);
        });
        actions.put("computeIfAbsentNullable", (random, map) -> {
            final boolean none = random.nextBoolean();
            final LongFunction<Double> function = given -> none ? NULL_VALUE
                    : Double.valueOf(Long2DoubleEntryData.derivedFrom(given));
            return map.computeIfAbsentNullable(key(random), function);
        });
        actions.put("computeIfPresent", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<Long, Double, Double> function = (given, old) -> none ? NULL_VALUE : old;
            return map.computeIfPresent(key(random), function);
        });
        actions.put("compute", (random, map) -> {
            final boolean none = random.nextInt(3) == 0;
            final Double result = boxedValue(random);
            final BiFunction<Long, Double, Double> function = (given, old) -> none ? NULL_VALUE : result;
            return map.compute(key(random), function);
        });
        actions.put("merge", (random, map) -> {
            final boolean none = random.nextInt(3) == 0;
            final BiFunction<Double, Double, Double> function = (old, given) -> none ? NULL_VALUE : old;
            return map.merge(key(random), value(random), function);
        });
        actions.put("mergeTyped", (random, map) -> {
            final DoubleBinaryOperator function = (old, given) -> Long2DoubleEntryData.plainValueAt(1);
            return map.mergeDouble(key(random), value(random), function);
        });
        actions.put("replaceAll", (random, map) -> {
            final BiFunction<Long, Double, Double> function = (given, old) -> old;
            map.replaceAll(function);
            return null;
        });
    }

    private void registerBoxedMethods() {
        actions.put("boxedGet", (random, map) -> attempt(() -> map.get(looseKey(random))));
        actions.put("boxedGetOrDefault",
                (random, map) -> attempt(() -> map.getOrDefault(looseKey(random), nullableValue(random))));
        actions.put("boxedRemove", (random, map) -> attempt(() -> map.remove(looseKey(random))));
        actions.put("boxedPut", (random, map) -> attempt(() -> map.put(nullableKey(random), nullableValue(random))));
        actions.put("boxedPutIfAbsent",
                (random, map) -> attempt(() -> map.putIfAbsent(nullableKey(random), nullableValue(random))));
        actions.put("boxedRemoveEntry",
                (random, map) -> attempt(() -> map.remove(looseKey(random), looseValue(random))));
        actions.put("boxedReplace",
                (random, map) -> attempt(() -> map.replace(nullableKey(random), nullableValue(random))));
        actions.put("boxedReplaceExpected", (random, map) -> attempt(
                () -> map.replace(nullableKey(random), nullableValue(random), nullableValue(random))));
    }

    private void registerBoxedComputes() {
        actions.put("boxedComputeIfAbsent", (random, map) -> {
            final boolean none = random.nextBoolean();
            final Function<Long, @Nullable Double> function = given -> none ? NULL_VALUE : boxedValueFor(given);
            return attempt(() -> map.computeIfAbsent(nullableKey(random), function));
        });
        actions.put("boxedComputeIfPresent", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<Long, Double, Double> function = (given, old) -> none ? NULL_VALUE : old;
            return attempt(() -> map.computeIfPresent(nullableKey(random), function));
        });
        actions.put("boxedCompute", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<Long, Double, Double> function =
                    (given, old) -> none ? NULL_VALUE : boxedValueFor(given);
            return attempt(() -> map.compute(nullableKey(random), function));
        });
        actions.put("boxedMerge", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<Double, Double, Double> function = (old, given) -> none ? NULL_VALUE : old;
            return attempt(() -> map.merge(nullableKey(random), nullableValue(random), function));
        });
    }

    private static Double boxedValueFor(Long given) {
        return Double.valueOf(Long2DoubleEntryData.derivedFrom(given));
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

    private static <T> List<T> sorted(Collection<T> source) {
        final List<T> copy = new ArrayList<>(source);
        Collections.sort(copy, (first, second) -> first.toString().compareTo(second.toString()));
        return copy;
    }

    private void compare(long seed, double defaultReturnValue) {
        final Random master = new Random(seed);
        final FastutilLong2DoubleConcurrentHashMap adapter = new FastutilLong2DoubleConcurrentHashMap();
        final Long2DoubleOpenHashMap reference = new Long2DoubleOpenHashMap();
        adapter.defaultReturnValue(defaultReturnValue);
        reference.defaultReturnValue(defaultReturnValue);
        final List<Map.Entry<String, BiFunction<Random, Long2DoubleMap, Object>>> chosen =
                new ArrayList<>(actions.entrySet());
        for (int step = 0; step < STEPS; step++) {
            final long stepSeed = master.nextLong();
            if (step % ADD_TO_ONE_IN == 0) {
                compareAddTo(stepSeed, adapter, reference);
            } else {
                final Map.Entry<String, BiFunction<Random, Long2DoubleMap, Object>> entry =
                        chosen.get(master.nextInt(chosen.size()));
                final String name = entry.getKey();
                final BiFunction<Random, Long2DoubleMap, Object> action = entry.getValue();
                assertEquals(action.apply(new Random(stepSeed), reference), action.apply(new Random(stepSeed), adapter),
                        "step " + step + " " + name + " with the seed " + seed);
            }
            assertSameState(adapter, reference, "after step " + step + " with the seed " + seed);
        }
    }

    private static void compareAddTo(long stepSeed, FastutilLong2DoubleConcurrentHashMap adapter,
            Long2DoubleOpenHashMap reference) {
        final Random random = new Random(stepSeed);
        final long key = key(random);
        final double increment = value(random);
        assertEquals(reference.addTo(key, increment), adapter.addTo(key, increment), "addTo");
    }

    private static void assertSameState(FastutilLong2DoubleConcurrentHashMap adapter,
            Long2DoubleOpenHashMap reference, String message) {
        assertEquals(reference, adapter, message);
        assertEquals(adapter, reference, message);
        assertEquals(reference.hashCode(), adapter.hashCode(), message);
        assertEquals(reference.size(), adapter.size(), message);
        assertEquals(new HashSet<>(reference.keySet()), new HashSet<>(adapter.keySet()), message);
        assertEquals(sorted(reference.values()), sorted(adapter.values()), message);
        assertEquals(new HashMap<>(reference), new HashMap<>(adapter), message);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L, 3L})
    void everyMethodAgreesWithFastutilUnderTheInitialDefaultReturnValue(long seed) {
        compare(seed, 0);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L, 3L})
    void everyMethodAgreesWithFastutilUnderAnotherDefaultReturnValue(long seed) {
        compare(seed, Long2DoubleEntryData.plainValueAt(1000));
    }

    @Test
    void aSingleEntryMapPrintsAsFastutilsDoes() {
        final FastutilLong2DoubleConcurrentHashMap adapter = new FastutilLong2DoubleConcurrentHashMap();
        final Long2DoubleOpenHashMap reference = new Long2DoubleOpenHashMap();
        adapter.put(Long2DoubleEntryData.keyAt(3), Long2DoubleEntryData.plainValueAt(4));
        reference.put(Long2DoubleEntryData.keyAt(3), Long2DoubleEntryData.plainValueAt(4));
        assertEquals(reference.toString(), adapter.toString());
        assertEquals("{}", new FastutilLong2DoubleConcurrentHashMap().toString());
    }

    @Test
    void theHashCodeOfAMapAcrossTheKeyRangeIsFastutils() {
        final FastutilLong2DoubleConcurrentHashMap adapter = new FastutilLong2DoubleConcurrentHashMap();
        final Long2DoubleOpenHashMap reference = new Long2DoubleOpenHashMap();
        for (int index = 0; index < KEY_COUNT; index++) {
            adapter.put(Long2DoubleEntryData.keyAt(index), Long2DoubleEntryData.plainValueAt(index));
            reference.put(Long2DoubleEntryData.keyAt(index), Long2DoubleEntryData.plainValueAt(index));
        }
        assertEquals(reference.hashCode(), adapter.hashCode());
    }

    @Test
    void theHashCodeWithANotANumberOfANonCanonicalBitPatternIsFastutils() {
        final double oddNan = Double.longBitsToDouble(0x7ff8000000000001L);
        final FastutilLong2DoubleConcurrentHashMap adapter = new FastutilLong2DoubleConcurrentHashMap();
        final Long2DoubleOpenHashMap reference = new Long2DoubleOpenHashMap();
        adapter.put(Long2DoubleEntryData.keyAt(1), oddNan);
        reference.put(Long2DoubleEntryData.keyAt(1), oddNan);
        adapter.put(Long2DoubleEntryData.keyAt(2), 1.5);
        reference.put(Long2DoubleEntryData.keyAt(2), 1.5);
        assertEquals(reference.hashCode(), adapter.hashCode());
    }
}
