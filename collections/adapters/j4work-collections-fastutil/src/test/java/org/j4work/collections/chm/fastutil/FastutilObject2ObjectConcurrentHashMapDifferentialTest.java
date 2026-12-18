package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unimi.dsi.fastutil.objects.Object2ObjectFunction;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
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
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against fastutil's own {@code Object2ObjectOpenHashMap}: seeded random sequences of every method of the
 * map interface, with null keys and null values among the data and handed to the functions, each call made on both
 * maps with the same arguments and the default return value initial and another. A step passes when the results agree
 * (an exception by its class) and the maps are then equal both ways with the same hash code, size, keys, values and
 * entries. A second test sets a key to a null value, and a null key to a value, and calls each method that treats a
 * null value in its own way on both maps.
 */
class FastutilObject2ObjectConcurrentHashMapDifferentialTest {

    private static final int STEPS = 3000;
    private static final int KEY_COUNT = 40;
    private static final int VALUE_COUNT = 12;
    private static final int NULL_ONE_IN = 4;
    private static final Object FOREIGN = new StringBuilder("foreign");
    private static final String DEFAULT_VALUE = "the default";
    private static final String COMPUTED = "computed";

    private final Map<String, BiFunction<Random, Object2ObjectMap<@Nullable String, @Nullable String>, Object>>
            actions = new LinkedHashMap<>();

    FastutilObject2ObjectConcurrentHashMapDifferentialTest() {
        registerReadsAndWrites();
        registerComputes();
    }

    @Nullable
    private static String key(Random random) {
        if (random.nextInt(NULL_ONE_IN * 2) == 0) {
            return null;
        }
        return "key-" + random.nextInt(KEY_COUNT);
    }

    @Nullable
    private static String value(Random random) {
        if (random.nextInt(NULL_ONE_IN) == 0) {
            return null;
        }
        return "value-" + random.nextInt(VALUE_COUNT);
    }

    @Nullable
    private static Object looseKey(Random random) {
        return random.nextInt(NULL_ONE_IN * 2) == 0 ? FOREIGN : key(random);
    }

    private void registerReadsAndWrites() {
        actions.put("get", (random, map) -> map.get(looseKey(random)));
        actions.put("getOrDefault", (random, map) -> map.getOrDefault(looseKey(random), value(random)));
        actions.put("containsKey", (random, map) -> map.containsKey(looseKey(random)));
        actions.put("containsValue", (random, map) -> map.containsValue(value(random)));
        actions.put("defaultReturnValue", (random, map) -> map.defaultReturnValue());
        actions.put("size", (random, map) -> map.size());
        actions.put("put", (random, map) -> map.put(key(random), value(random)));
        actions.put("putIfAbsent", (random, map) -> map.putIfAbsent(key(random), value(random)));
        actions.put("remove", (random, map) -> map.remove(looseKey(random)));
        actions.put("removeEntry", (random, map) -> map.remove(looseKey(random), value(random)));
        actions.put("replace", (random, map) -> map.replace(key(random), value(random)));
        actions.put("replaceExpected", (random, map) -> map.replace(key(random), value(random), value(random)));
        actions.put("putAll", (random, map) -> {
            final Map<@Nullable String, @Nullable String> other = new HashMap<>();
            other.put(key(random), value(random));
            other.put(key(random), value(random));
            map.putAll(other);
            return other.size();
        });
        actions.put("forEach", (random, map) -> {
            final List<String> seen = new ArrayList<>();
            map.forEach((given, old) -> seen.add(given + "=" + old));
            Collections.sort(seen);
            return seen;
        });
        actions.put("clear", (random, map) -> {
            if (random.nextInt(KEY_COUNT) == 0) {
                map.clear();
            }
            return map.size();
        });
    }

    private void registerComputes() {
        actions.put("computeIfAbsentJdk", (random, map) -> {
            final boolean none = random.nextBoolean();
            final Function<@Nullable String, @Nullable String> function = given -> none ? null : COMPUTED;
            return attempt(() -> map.computeIfAbsent(key(random), function));
        });
        actions.put("computeIfAbsentFastutil", (random, map) -> {
            final Object2ObjectMap<@Nullable String, @Nullable String> source = new Object2ObjectOpenHashMap<>();
            final String chosenKey = key(random);
            final int dice = random.nextInt(3);
            if (dice > 0) {
                source.put(chosenKey, dice == 1 ? COMPUTED : null);
            }
            final Object2ObjectFunction<@Nullable String, @Nullable String> function = source;
            return attempt(() -> map.computeIfAbsent(chosenKey, function));
        });
        actions.put("computeIfPresent", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> function =
                    (given, old) -> none ? null : COMPUTED + old;
            return attempt(() -> map.computeIfPresent(key(random), function));
        });
        actions.put("compute", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> function =
                    (given, old) -> none ? null : COMPUTED + old;
            return attempt(() -> map.compute(key(random), function));
        });
        actions.put("merge", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> function =
                    (old, given) -> none ? null : old + given;
            return attempt(() -> map.merge(key(random), value(random), function));
        });
        actions.put("replaceAll", (random, map) -> {
            final boolean none = random.nextBoolean();
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> function =
                    (given, old) -> none ? null : COMPUTED + given;
            return attempt(() -> {
                map.replaceAll(function);
                return map.size();
            });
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

    private static List<String> sortedValues(Object2ObjectMap<@Nullable String, @Nullable String> map) {
        final List<String> texts = new ArrayList<>();
        for (final String each : map.values()) {
            texts.add(String.valueOf(each));
        }
        Collections.sort(texts);
        return texts;
    }

    private static void assertSameState(
            FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> adapter,
            Object2ObjectOpenHashMap<@Nullable String, @Nullable String> reference, String message) {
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
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> adapter =
                new FastutilObject2ObjectConcurrentHashMap<>();
        final Object2ObjectOpenHashMap<@Nullable String, @Nullable String> reference =
                new Object2ObjectOpenHashMap<>();
        adapter.defaultReturnValue(defaultReturnValue);
        reference.defaultReturnValue(defaultReturnValue);
        final List<Map.Entry<String, BiFunction<Random, Object2ObjectMap<@Nullable String, @Nullable String>, Object>>>
                chosen = new ArrayList<>(actions.entrySet());
        for (int step = 0; step < STEPS; step++) {
            final long stepSeed = master.nextLong();
            final Map.Entry<String, BiFunction<Random, Object2ObjectMap<@Nullable String, @Nullable String>, Object>>
                    entry = chosen.get(master.nextInt(chosen.size()));
            final String name = entry.getKey();
            assertEquals(entry.getValue().apply(new Random(stepSeed), reference),
                    entry.getValue().apply(new Random(stepSeed), adapter),
                    "step " + step + " " + name + " with the seed " + seed);
            assertSameState(adapter, reference, "after step " + step + " with the seed " + seed);
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L, 3L})
    void everyMethodAgreesWithFastutilUnderTheInitialDefaultReturnValue(long seed) {
        compare(seed, null);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L, 3L})
    void everyMethodAgreesWithFastutilUnderAnotherDefaultReturnValue(long seed) {
        compare(seed, DEFAULT_VALUE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"key-1", "null key"})
    void aKeyWithANullValueIsTreatedAsFastutilTreatsIt(String keyName) {
        final String key = keyName.equals("null key") ? null : keyName;
        final Map<String, Function<Object2ObjectMap<@Nullable String, @Nullable String>, Object>> operations =
                new LinkedHashMap<>();
        operations.put("get", map -> map.get(key));
        operations.put("getOrDefault", map -> map.getOrDefault(key, DEFAULT_VALUE));
        operations.put("containsKey", map -> map.containsKey(key));
        operations.put("containsNullValue", map -> map.containsValue(null));
        operations.put("putIfAbsent", map -> map.putIfAbsent(key, COMPUTED));
        operations.put("computeIfAbsentJdk", map -> {
            final Function<@Nullable String, @Nullable String> function = given -> COMPUTED;
            return map.computeIfAbsent(key, function);
        });
        operations.put("computeIfAbsentJdkNull", map -> {
            final Function<@Nullable String, @Nullable String> function = given -> null;
            return map.computeIfAbsent(key, function);
        });
        operations.put("computeIfAbsentFastutil", map -> {
            final Object2ObjectFunction<@Nullable String, @Nullable String> function = new Object2ObjectOpenHashMap<>();
            return map.computeIfAbsent(key, function);
        });
        operations.put("computeIfPresent", map -> map.computeIfPresent(key, (given, old) -> COMPUTED));
        operations.put("compute", map -> map.compute(key, (given, old) -> old == null ? COMPUTED : null));
        operations.put("merge", map -> map.merge(key, COMPUTED, (old, given) -> given));
        operations.put("replaceAll", map -> {
            map.replaceAll((given, old) -> COMPUTED);
            return map.size();
        });
        operations.put("replace", map -> map.replace(key, COMPUTED));
        operations.put("removeEntry", map -> map.remove(key, null));
        operations.put("remove", map -> map.remove(key));
        for (final Map.Entry<String, Function<Object2ObjectMap<@Nullable String, @Nullable String>, Object>> operation
                : operations.entrySet()) {
            for (final boolean withDefault : new boolean[] {true, false}) {
                final String defaultReturnValue = withDefault ? DEFAULT_VALUE : null;
                final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> adapter =
                        new FastutilObject2ObjectConcurrentHashMap<>();
                final Object2ObjectOpenHashMap<@Nullable String, @Nullable String> reference =
                        new Object2ObjectOpenHashMap<>();
                adapter.defaultReturnValue(defaultReturnValue);
                reference.defaultReturnValue(defaultReturnValue);
                adapter.put(key, null);
                reference.put(key, null);
                final Object expected = attempt(() -> operation.getValue().apply(reference));
                final Object actual = attempt(() -> operation.getValue().apply(adapter));
                assertEquals(expected, actual, operation.getKey() + " with the default " + defaultReturnValue);
                assertSameState(adapter, reference, "after " + operation.getKey());
            }
        }
    }

    @Test
    void anAbsentKeyUnderANonNullDefaultReturnValueIsTreatedAsFastutilTreatsIt() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> adapter =
                new FastutilObject2ObjectConcurrentHashMap<>();
        final Object2ObjectOpenHashMap<@Nullable String, @Nullable String> reference =
                new Object2ObjectOpenHashMap<>();
        adapter.defaultReturnValue(DEFAULT_VALUE);
        reference.defaultReturnValue(DEFAULT_VALUE);
        final Function<@Nullable String, @Nullable String> function = given -> COMPUTED;
        assertEquals(reference.computeIfAbsent("absent", function), adapter.computeIfAbsent("absent", function));
        assertEquals(reference.containsKey("absent"), adapter.containsKey("absent"));
        assertSameState(adapter, reference, "after computeIfAbsent of an absent key");
    }
}
