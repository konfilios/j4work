// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.OptionalInt;
import java.util.OptionalDouble;
import java.util.Random;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Random operation sequences, applied to a {@code IntDoubleConcurrentSkipListMap} and to the JDK's
 * {@code ConcurrentSkipListMap} of boxed {@code int} keys and {@code double} values, comparing every result and,
 * after each batch of steps, the whole content and every navigation. A bound of zero draws the keys from the extremes
 * of {@code int} and a few small values.
 */
class IntDoubleConcurrentSkipListMapDifferentialTest {

    private static final double ABSENT = 424_242;

    private static final int ABSENT_KEY = 424_242;

    private static final int[] EXTREMES = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -1, 0, 1,
        Integer.MAX_VALUE - 1, Integer.MAX_VALUE};

    private static final int BATCHES = 60;

    private static final int STEPS_PER_BATCH = 50;

    private static final int OPERATIONS = 30;

    static Stream<Arguments> seedsAndBounds() {
        return Stream.of(
                Arguments.of(1L, 20L), Arguments.of(2L, 20L), Arguments.of(3L, 200L), Arguments.of(4L, 1000L),
                Arguments.of(5L, 5L), Arguments.of(6L, 0L), Arguments.of(7L, 0L), Arguments.of(8L, 100_000L));
    }

    @ParameterizedTest(name = "seed {0}, bound {1}")
    @MethodSource("seedsAndBounds")
    void randomOperationsGiveTheResultsOfTheJdkMap(long seed, long bound) {
        final Random random = new Random(seed);
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        final ConcurrentSkipListMap<Integer, Double> model = new ConcurrentSkipListMap<>();
        for (int batch = 0; batch < BATCHES; batch++) {
            for (int step = 0; step < STEPS_PER_BATCH; step++) {
                applyRandomOperation(random, bound, map, model);
            }
            assertSameContent(map, model, random, bound);
        }
    }

    private static int key(Random random, long bound) {
        if (bound == 0) {
            if (random.nextBoolean()) {
                return EXTREMES[random.nextInt(EXTREMES.length)];
            }
            return random.nextInt(11) - 5;
        }
        return Math.toIntExact(random.nextLong(-bound, bound + 1));
    }

    private static double value(Random random) {
        return random.nextInt(9) - 4;
    }

    private static OptionalInt optionalKey(Integer boxedOrNull) {
        if (boxedOrNull == null) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(boxedOrNull);
    }

    private static OptionalDouble optionalValue(Double boxedOrNull) {
        if (boxedOrNull == null) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(boxedOrNull);
    }

    private static int orAbsentKey(Integer boxedOrNull) {
        return optionalKey(boxedOrNull).orElse(ABSENT_KEY);
    }

    private static double orAbsent(Double boxedOrNull) {
        return optionalValue(boxedOrNull).orElse(ABSENT);
    }

    private static double remapped(int key, double old) {
        if (old == ABSENT) {
            return (double) (key * 2);
        }
        if (old % 3 == 0) {
            return ABSENT;
        }
        return old + 1;
    }

    private static OptionalDouble remappedOptional(int key, OptionalDouble old) {
        if (old.isEmpty()) {
            return OptionalDouble.of((double) key);
        }
        if (old.getAsDouble() % 2 == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(old.getAsDouble() + 7);
    }

    private static void applyRandomOperation(Random random, long bound, IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        final int choice = random.nextInt(OPERATIONS);
        final int key = key(random, bound);
        final double value = value(random);
        if (choice < 12) {
            applyPointOperation(choice, key, value, map, model);
        } else if (choice < 22) {
            applyComputeOperation(choice, key, value, map, model);
        } else if (choice < 26) {
            applyPollOrNavigation(choice, key, map, model);
        } else {
            applyRangeOperation(choice, random, bound, map, model);
        }
    }

    private static void applyPointOperation(int choice, int key, double value, IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        switch (choice) {
            case 0 -> {
                model.put(key, value);
                map.put(key, value);
            }
            case 1 -> assertEquals(orAbsent(model.put(key, value)), map.putOrDefault(key, value, ABSENT),
                    "putOrDefault");
            case 2 -> assertEquals(model.putIfAbsent(key, value) == null, map.putIfAbsent(key, value),
                    "putIfAbsent");
            case 3 -> assertEquals(orAbsent(model.putIfAbsent(key, value)),
                    map.putIfAbsentOrDefault(key, value, ABSENT));
            case 4 -> assertEquals(model.remove(key) != null, map.remove(key), "remove " + key);
            case 5 -> assertEquals(model.remove(key, value), map.remove(key, value), "remove " + key + " " + value);
            case 6 -> assertEquals(orAbsent(model.remove(key)), map.removeOrDefault(key, ABSENT), "removeOrDefault");
            case 7 -> assertEquals(model.replace(key, value) != null, map.replace(key, value), "replace");
            case 8 -> assertEquals(model.replace(key, value, value + 1), map.replace(key, value, value + 1));
            case 9 -> assertEquals(orAbsent(model.replace(key, value)), map.replaceOrDefault(key, value, ABSENT));
            case 10 -> assertEquals(orAbsent(model.get(key)), map.getOrDefault(key, ABSENT), "getOrDefault");
            default -> assertLookups(key, value, map, model);
        }
    }

    private static void assertLookups(int key, double value, IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        assertEquals(model.containsKey(key), map.containsKey(key), "containsKey");
        assertEquals(optionalValue(model.get(key)), map.find(key), "find");
        assertEquals(model.containsValue(value), map.containsValue(value), "containsValue");
    }

    private static void applyComputeOperation(int choice, int key, double value, IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        switch (choice) {
            case 12 -> assertEquals(model.computeIfAbsent(key, k -> (double) (k * 3 + 1)),
                    map.computeIfAbsent(key, k -> (double) (k * 3 + 1)), "computeIfAbsent");
            case 13 -> assertEquals(model.merge(key, value, (old, added) -> old * 31 + added),
                    map.merge(key, value, (old, added) -> old * 31 + added), "merge");
            case 14 -> assertEquals(model.merge(key, value, Double::sum), map.addAndGet(key, value), "addAndGet");
            case 15 -> {
                final double previous = model.getOrDefault(key, 0.0d);
                model.merge(key, value, Double::sum);
                assertEquals(previous, map.getAndAdd(key, value), "getAndAdd");
            }
            case 16, 17 -> assertEquals(model.compute(key, (k, old) -> (double) ((old == null ? value : old) * 2 + k)),
                    map.updateValue(key, value, (k, old) -> (double) (old * 2 + k)), "updateValue");
            case 18, 19 -> assertCompute(key, map, model);
            case 20 -> assertComputeIfPresent(key, map, model);
            default -> assertComputeOptional(key, map, model);
        }
    }

    private static void assertCompute(int key, IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        final Double expected = model.compute(key, (k, old) -> {
            final double result = remapped(k, old == null ? ABSENT : old);
            return result == ABSENT ? null : result;
        });
        assertEquals(orAbsent(expected), map.compute(key, ABSENT, (k, old) -> remapped(k, old)), "compute");
    }

    private static void assertComputeIfPresent(int key, IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        final Double expected = model.computeIfPresent(key, (k, old) -> {
            final double result = remapped(k, old);
            return result == ABSENT ? null : result;
        });
        assertEquals(orAbsent(expected), map.computeIfPresent(key, ABSENT, (k, old) -> remapped(k, old)),
                "computeIfPresent");
    }

    private static void assertComputeOptional(int key, IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        final Double expected = model.compute(key, (k, old) -> {
            final OptionalDouble result = remappedOptional(k, optionalValue(old));
            return result.isPresent() ? Double.valueOf(result.getAsDouble()) : null;
        });
        assertEquals(optionalValue(expected), map.computeOptional(key, (k, old) -> remappedOptional(k, old)),
                "computeOptional");
    }

    private static void applyPollOrNavigation(int choice, int key, IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        if (choice < 24) {
            assertNavigation(key, map, model);
            return;
        }
        final Map.Entry<Integer, Double> expected;
        final List<Object> polled = new ArrayList<>();
        final boolean result;
        if (choice == 24) {
            expected = model.pollFirstEntry();
            result = map.pollFirst((k, v) -> polled.addAll(List.of(k, v)));
        } else {
            expected = model.pollLastEntry();
            result = map.pollLast((k, v) -> polled.addAll(List.of(k, v)));
        }
        assertEquals(expected != null, result, "poll");
        if (expected != null) {
            assertEquals(List.of(expected.getKey(), expected.getValue()), polled, "poll key and value");
        } else {
            assertEquals(List.of(), polled);
        }
    }

    private static void applyRangeOperation(int choice, Random random, long bound,
            IntDoubleConcurrentSkipListMap map, ConcurrentSkipListMap<Integer, Double> model) {
        final int first = key(random, bound);
        final int second = key(random, bound);
        final int from = Math.min(first, second);
        final int to = Math.max(first, second);
        final NavigableMap<Integer, Double> range = model.subMap(from, true, to, true);
        assertDescendingRange(from, to, map, range.descendingMap());
        switch (choice) {
            case 26 -> assertArrayEquals(range.keySet().stream().mapToInt(Integer::intValue).toArray(),
                    map.keysToArray(from, to));
            case 27 -> assertArrayEquals(range.keySet().stream().mapToInt(Integer::intValue).toArray(),
                    map.keyStream(from, to).toArray());
            case 28 -> {
                final List<Object> seen = new ArrayList<>();
                map.forEach(from, to, (k, v) -> seen.addAll(List.of(k, v)));
                final List<Object> expected = new ArrayList<>();
                range.forEach((k, v) -> expected.addAll(List.of(k, v)));
                assertEquals(expected, seen, "forEach " + from + " " + to);
                final List<Integer> prefix = new ArrayList<>();
                final boolean ranToEnd = map.forEachWhile(from, to, (k, v) -> {
                    prefix.add(k);
                    return prefix.size() <= 2;
                });
                assertEquals(range.size() <= 2, ranToEnd, "forEachWhile result");
                assertEquals(new ArrayList<>(range.keySet()).subList(0, Math.min(range.size(), 3)), prefix);
            }
            default -> {
                final boolean expected = !range.isEmpty();
                range.clear();
                assertEquals(expected, map.removeRange(from, to), "removeRange " + from + " " + to);
            }
        }
    }

    private static void assertDescendingRange(int from, int to, IntDoubleConcurrentSkipListMap map,
            NavigableMap<Integer, Double> descending) {
        final int[] expectedKeys = descending.keySet().stream().mapToInt(Integer::intValue).toArray();
        assertArrayEquals(expectedKeys, map.keysToArrayDescending(from, to),
                "keysToArrayDescending " + from + " " + to);
        assertArrayEquals(expectedKeys, map.keyStreamDescending(from, to).toArray(),
                "keyStreamDescending " + from + " " + to);
        final List<Object> seen = new ArrayList<>();
        map.forEachDescending(from, to, (k, v) -> seen.addAll(List.of(k, v)));
        final List<Object> expected = new ArrayList<>();
        descending.forEach((k, v) -> expected.addAll(List.of(k, v)));
        assertEquals(expected, seen, "forEachDescending " + from + " " + to);
        final List<Integer> prefix = new ArrayList<>();
        final boolean ranToEnd = map.forEachWhileDescending(from, to, (k, v) -> {
            prefix.add(k);
            return prefix.size() <= 2;
        });
        assertEquals(descending.size() <= 2, ranToEnd, "forEachWhileDescending result");
        assertEquals(new ArrayList<>(descending.keySet()).subList(0, Math.min(descending.size(), 3)), prefix);
    }

    private static void assertNavigation(int key, IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        assertEquals(optionalKey(model.floorKey(key)), map.findFloorKey(key), "floor " + key);
        assertEquals(optionalKey(model.ceilingKey(key)), map.findCeilingKey(key), "ceiling " + key);
        assertEquals(optionalKey(model.lowerKey(key)), map.findLowerKey(key), "lower " + key);
        assertEquals(optionalKey(model.higherKey(key)), map.findHigherKey(key), "higher " + key);
        assertEquals(orAbsentKey(model.floorKey(key)), map.floorKeyOrDefault(key, ABSENT_KEY));
        assertEquals(orAbsentKey(model.ceilingKey(key)), map.ceilingKeyOrDefault(key, ABSENT_KEY));
        assertEquals(orAbsentKey(model.lowerKey(key)), map.lowerKeyOrDefault(key, ABSENT_KEY));
        assertEquals(orAbsentKey(model.higherKey(key)), map.higherKeyOrDefault(key, ABSENT_KEY));
    }

    private static void assertSameContent(IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model, Random random, long bound) {
        assertArrayEquals(model.keySet().stream().mapToInt(Integer::intValue).toArray(), map.keysToArray(), "keys");
        assertArrayEquals(model.values().stream().mapToDouble(Double::doubleValue).toArray(), map.valuesToArray(),
                "values");
        assertEquals(model.size(), map.size(), "size");
        assertEquals(model.isEmpty(), map.isEmpty(), "isEmpty");
        assertArrayEquals(model.keySet().stream().mapToInt(Integer::intValue).toArray(), map.keyStream().toArray());
        assertArrayEquals(
                model.values().stream().mapToDouble(Double::doubleValue).toArray(), map.valueStream().toArray());
        assertEquals(model.toString(), map.toString(), "toString");
        assertEquals(model.hashCode(), map.hashCode(), "hashCode");
        assertEquals(optionalKey(model.isEmpty() ? null : model.firstKey()), map.findFirstKey(), "first");
        assertEquals(optionalKey(model.isEmpty() ? null : model.lastKey()), map.findLastKey(), "last");
        assertEquals(orAbsentKey(model.isEmpty() ? null : model.firstKey()), map.firstKeyOrDefault(ABSENT_KEY));
        assertEquals(orAbsentKey(model.isEmpty() ? null : model.lastKey()), map.lastKeyOrDefault(ABSENT_KEY));
        assertEquals(model.entrySet().stream().map(entry -> entry.getKey() + ":" + entry.getValue()).toList(),
                map.stream((k, v) -> k + ":" + v).toList(), "stream of entries");
        assertEquals(new IntDoubleConcurrentSkipListMap(model), map, "equals");
        for (final int key : EXTREMES) {
            assertNavigation(key, map, model);
        }
        for (int count = 0; count < 12; count++) {
            assertNavigation(key(random, bound), map, model);
        }
        assertWholeMapUpdates(map, model);
    }

    private static void assertWholeMapUpdates(IntDoubleConcurrentSkipListMap map,
            ConcurrentSkipListMap<Integer, Double> model) {
        model.replaceAll((k, v) -> (double) (v + k));
        map.replaceAll((k, v) -> (double) (v + k));
        assertEquals(model.toString(), map.toString(), "replaceAll");
        final boolean expected = model.entrySet().removeIf(entry -> entry.getValue() % 5 == 0);
        assertEquals(expected, map.removeIf((k, v) -> v % 5 == 0), "removeIf");
        assertEquals(model.toString(), map.toString(), "after removeIf");
    }
}
