// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Random;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Random operation sequences, applied to a {@code LongIntConcurrentSkipListMap} and to the JDK's
 * {@code ConcurrentSkipListMap} of boxed {@code long} keys and {@code int} values, comparing every result and,
 * after each batch of steps, the whole content and every navigation. A bound of zero draws the keys from the extremes
 * of {@code long} and a few small values.
 */
class LongIntConcurrentSkipListMapDifferentialTest {

    private static final int ABSENT = 424_242;

    private static final long ABSENT_KEY = 424_242;

    private static final long[] EXTREMES = {Long.MIN_VALUE, Long.MIN_VALUE + 1, -1, 0, 1,
        Long.MAX_VALUE - 1, Long.MAX_VALUE};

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
        final LongIntConcurrentSkipListMap map = new LongIntConcurrentSkipListMap();
        final ConcurrentSkipListMap<Long, Integer> model = new ConcurrentSkipListMap<>();
        for (int batch = 0; batch < BATCHES; batch++) {
            for (int step = 0; step < STEPS_PER_BATCH; step++) {
                applyRandomOperation(random, bound, map, model);
            }
            assertSameContent(map, model, random, bound);
        }
    }

    private static long key(Random random, long bound) {
        if (bound == 0) {
            if (random.nextBoolean()) {
                return EXTREMES[random.nextInt(EXTREMES.length)];
            }
            return random.nextInt(11) - 5;
        }
        return random.nextLong(-bound, bound + 1);
    }

    private static int value(Random random) {
        return random.nextInt(9) - 4;
    }

    private static OptionalLong optionalKey(Long boxedOrNull) {
        if (boxedOrNull == null) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(boxedOrNull);
    }

    private static OptionalInt optionalValue(Integer boxedOrNull) {
        if (boxedOrNull == null) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(boxedOrNull);
    }

    private static long orAbsentKey(Long boxedOrNull) {
        return optionalKey(boxedOrNull).orElse(ABSENT_KEY);
    }

    private static int orAbsent(Integer boxedOrNull) {
        return optionalValue(boxedOrNull).orElse(ABSENT);
    }

    private static int remapped(long key, int old) {
        if (old == ABSENT) {
            return (int) (key * 2);
        }
        if (old % 3 == 0) {
            return ABSENT;
        }
        return old + 1;
    }

    private static OptionalInt remappedOptional(long key, OptionalInt old) {
        if (old.isEmpty()) {
            return OptionalInt.of((int) key);
        }
        if (old.getAsInt() % 2 == 0) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(old.getAsInt() + 7);
    }

    private static void applyRandomOperation(Random random, long bound, LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
        final int choice = random.nextInt(OPERATIONS);
        final long key = key(random, bound);
        final int value = value(random);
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

    private static void applyPointOperation(int choice, long key, int value, LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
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

    private static void assertLookups(long key, int value, LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
        assertEquals(model.containsKey(key), map.containsKey(key), "containsKey");
        assertEquals(optionalValue(model.get(key)), map.find(key), "find");
        assertEquals(model.containsValue(value), map.containsValue(value), "containsValue");
    }

    private static void applyComputeOperation(int choice, long key, int value, LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
        switch (choice) {
            case 12 -> assertEquals(model.computeIfAbsent(key, k -> (int) (k * 3 + 1)),
                    map.computeIfAbsent(key, k -> (int) (k * 3 + 1)), "computeIfAbsent");
            case 13 -> assertEquals(model.merge(key, value, (old, added) -> old * 31 + added),
                    map.merge(key, value, (old, added) -> old * 31 + added), "merge");
            case 14 -> assertEquals(model.merge(key, value, Integer::sum), map.addAndGet(key, value), "addAndGet");
            case 15 -> {
                final int previous = model.getOrDefault(key, 0);
                model.merge(key, value, Integer::sum);
                assertEquals(previous, map.getAndAdd(key, value), "getAndAdd");
            }
            case 16, 17 -> assertEquals(model.compute(key, (k, old) -> (int) ((old == null ? value : old) * 2 + k)),
                    map.updateValue(key, value, (k, old) -> (int) (old * 2 + k)), "updateValue");
            case 18, 19 -> assertCompute(key, map, model);
            case 20 -> assertComputeIfPresent(key, map, model);
            default -> assertComputeOptional(key, map, model);
        }
    }

    private static void assertCompute(long key, LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
        final Integer expected = model.compute(key, (k, old) -> {
            final int result = remapped(k, old == null ? ABSENT : old);
            return result == ABSENT ? null : result;
        });
        assertEquals(orAbsent(expected), map.compute(key, ABSENT, (k, old) -> remapped(k, old)), "compute");
    }

    private static void assertComputeIfPresent(long key, LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
        final Integer expected = model.computeIfPresent(key, (k, old) -> {
            final int result = remapped(k, old);
            return result == ABSENT ? null : result;
        });
        assertEquals(orAbsent(expected), map.computeIfPresent(key, ABSENT, (k, old) -> remapped(k, old)),
                "computeIfPresent");
    }

    private static void assertComputeOptional(long key, LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
        final Integer expected = model.compute(key, (k, old) -> {
            final OptionalInt result = remappedOptional(k, optionalValue(old));
            return result.isPresent() ? Integer.valueOf(result.getAsInt()) : null;
        });
        assertEquals(optionalValue(expected), map.computeOptional(key, (k, old) -> remappedOptional(k, old)),
                "computeOptional");
    }

    private static void applyPollOrNavigation(int choice, long key, LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
        if (choice < 24) {
            assertNavigation(key, map, model);
            return;
        }
        final Map.Entry<Long, Integer> expected;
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
            LongIntConcurrentSkipListMap map, ConcurrentSkipListMap<Long, Integer> model) {
        final long first = key(random, bound);
        final long second = key(random, bound);
        final long from = Math.min(first, second);
        final long to = Math.max(first, second);
        final NavigableMap<Long, Integer> range = model.subMap(from, true, to, true);
        assertDescendingRange(from, to, map, range.descendingMap());
        switch (choice) {
            case 26 -> assertArrayEquals(range.keySet().stream().mapToLong(Long::longValue).toArray(),
                    map.keysToArray(from, to));
            case 27 -> assertArrayEquals(range.keySet().stream().mapToLong(Long::longValue).toArray(),
                    map.keyStream(from, to).toArray());
            case 28 -> {
                final List<Object> seen = new ArrayList<>();
                map.forEach(from, to, (k, v) -> seen.addAll(List.of(k, v)));
                final List<Object> expected = new ArrayList<>();
                range.forEach((k, v) -> expected.addAll(List.of(k, v)));
                assertEquals(expected, seen, "forEach " + from + " " + to);
                final List<Long> prefix = new ArrayList<>();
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

    private static void assertDescendingRange(long from, long to, LongIntConcurrentSkipListMap map,
            NavigableMap<Long, Integer> descending) {
        final long[] expectedKeys = descending.keySet().stream().mapToLong(Long::longValue).toArray();
        assertArrayEquals(expectedKeys, map.keysToArrayDescending(from, to),
                "keysToArrayDescending " + from + " " + to);
        assertArrayEquals(expectedKeys, map.keyStreamDescending(from, to).toArray(),
                "keyStreamDescending " + from + " " + to);
        final List<Object> seen = new ArrayList<>();
        map.forEachDescending(from, to, (k, v) -> seen.addAll(List.of(k, v)));
        final List<Object> expected = new ArrayList<>();
        descending.forEach((k, v) -> expected.addAll(List.of(k, v)));
        assertEquals(expected, seen, "forEachDescending " + from + " " + to);
        final List<Long> prefix = new ArrayList<>();
        final boolean ranToEnd = map.forEachWhileDescending(from, to, (k, v) -> {
            prefix.add(k);
            return prefix.size() <= 2;
        });
        assertEquals(descending.size() <= 2, ranToEnd, "forEachWhileDescending result");
        assertEquals(new ArrayList<>(descending.keySet()).subList(0, Math.min(descending.size(), 3)), prefix);
    }

    private static void assertNavigation(long key, LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
        assertEquals(optionalKey(model.floorKey(key)), map.findFloorKey(key), "floor " + key);
        assertEquals(optionalKey(model.ceilingKey(key)), map.findCeilingKey(key), "ceiling " + key);
        assertEquals(optionalKey(model.lowerKey(key)), map.findLowerKey(key), "lower " + key);
        assertEquals(optionalKey(model.higherKey(key)), map.findHigherKey(key), "higher " + key);
        assertEquals(orAbsentKey(model.floorKey(key)), map.floorKeyOrDefault(key, ABSENT_KEY));
        assertEquals(orAbsentKey(model.ceilingKey(key)), map.ceilingKeyOrDefault(key, ABSENT_KEY));
        assertEquals(orAbsentKey(model.lowerKey(key)), map.lowerKeyOrDefault(key, ABSENT_KEY));
        assertEquals(orAbsentKey(model.higherKey(key)), map.higherKeyOrDefault(key, ABSENT_KEY));
    }

    private static void assertSameContent(LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model, Random random, long bound) {
        assertArrayEquals(model.keySet().stream().mapToLong(Long::longValue).toArray(), map.keysToArray(), "keys");
        assertArrayEquals(model.values().stream().mapToInt(Integer::intValue).toArray(), map.valuesToArray(),
                "values");
        assertEquals(model.size(), map.size(), "size");
        assertEquals(model.isEmpty(), map.isEmpty(), "isEmpty");
        assertArrayEquals(model.keySet().stream().mapToLong(Long::longValue).toArray(), map.keyStream().toArray());
        assertArrayEquals(
                model.values().stream().mapToInt(Integer::intValue).toArray(), map.valueStream().toArray());
        assertEquals(model.toString(), map.toString(), "toString");
        assertEquals(model.hashCode(), map.hashCode(), "hashCode");
        assertEquals(optionalKey(model.isEmpty() ? null : model.firstKey()), map.findFirstKey(), "first");
        assertEquals(optionalKey(model.isEmpty() ? null : model.lastKey()), map.findLastKey(), "last");
        assertEquals(orAbsentKey(model.isEmpty() ? null : model.firstKey()), map.firstKeyOrDefault(ABSENT_KEY));
        assertEquals(orAbsentKey(model.isEmpty() ? null : model.lastKey()), map.lastKeyOrDefault(ABSENT_KEY));
        assertEquals(model.entrySet().stream().map(entry -> entry.getKey() + ":" + entry.getValue()).toList(),
                map.stream((k, v) -> k + ":" + v).toList(), "stream of entries");
        assertEquals(new LongIntConcurrentSkipListMap(model), map, "equals");
        for (final long key : EXTREMES) {
            assertNavigation(key, map, model);
        }
        for (int count = 0; count < 12; count++) {
            assertNavigation(key(random, bound), map, model);
        }
        assertWholeMapUpdates(map, model);
    }

    private static void assertWholeMapUpdates(LongIntConcurrentSkipListMap map,
            ConcurrentSkipListMap<Long, Integer> model) {
        model.replaceAll((k, v) -> (int) (v + k));
        map.replaceAll((k, v) -> (int) (v + k));
        assertEquals(model.toString(), map.toString(), "replaceAll");
        final boolean expected = model.entrySet().removeIf(entry -> entry.getValue() % 5 == 0);
        assertEquals(expected, map.removeIf((k, v) -> v % 5 == 0), "removeIf");
        assertEquals(model.toString(), map.toString(), "after removeIf");
    }
}
