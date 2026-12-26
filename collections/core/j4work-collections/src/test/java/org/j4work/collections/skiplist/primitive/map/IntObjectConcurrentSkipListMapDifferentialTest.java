// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.OptionalInt;
import java.util.Random;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Random operation sequences, applied to a {@code IntObjectConcurrentSkipListMap} of {@code String} values and to
 * the JDK's {@code ConcurrentSkipListMap} of boxed {@code int} keys and {@code String} values, comparing every
 * result and, after each batch of steps, the whole content and every navigation. A bound of zero draws the keys from
 * the extremes of {@code int} and a few small values.
 */
class IntObjectConcurrentSkipListMapDifferentialTest {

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
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final ConcurrentSkipListMap<Integer, String> model = new ConcurrentSkipListMap<>();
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

    private static String value(Random random) {
        return String.valueOf(random.nextInt(9) - 4);
    }

    private static OptionalInt optionalKey(Integer boxedOrNull) {
        if (boxedOrNull == null) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(boxedOrNull);
    }

    private static int orAbsentKey(Integer boxedOrNull) {
        return optionalKey(boxedOrNull).orElse(ABSENT_KEY);
    }

    private static String remapped(int key, String old) {
        if (old == null) {
            return String.valueOf(key * 2);
        }
        if (old.length() > 3) {
            return null;
        }
        return old + "7";
    }

    private static void applyRandomOperation(Random random, long bound, IntObjectConcurrentSkipListMap<String> map,
            ConcurrentSkipListMap<Integer, String> model) {
        final int choice = random.nextInt(OPERATIONS);
        final int key = key(random, bound);
        final String value = value(random);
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

    private static void applyPointOperation(int choice, int key, String value,
            IntObjectConcurrentSkipListMap<String> map, ConcurrentSkipListMap<Integer, String> model) {
        switch (choice) {
            case 0 -> assertEquals(model.put(key, value), map.put(key, value), "put");
            case 1 -> assertEquals(model.putIfAbsent(key, value), map.putIfAbsent(key, value), "putIfAbsent");
            case 2 -> assertEquals(model.remove(key), map.remove(key), "remove " + key);
            case 3 -> assertEquals(model.remove(key, value), map.remove(key, copyOf(value)),
                    "remove " + key + " " + value);
            case 4 -> assertEquals(model.replace(key, value), map.replace(key, value), "replace");
            case 5 -> assertEquals(model.replace(key, value, value + "1"),
                    map.replace(key, copyOf(value), value + "1"));
            case 6 -> assertEquals(model.get(key), map.get(key), "get");
            case 7 -> assertEquals(model.getOrDefault(key, "none"), map.getOrDefault(key, "none"), "getOrDefault");
            case 8 -> assertEquals(model.containsKey(key), map.containsKey(key), "containsKey");
            default -> assertEquals(model.containsValue(value), map.containsValue(copyOf(value)), "containsValue");
        }
    }

    private static String copyOf(String text) {
        return new StringBuilder(text).toString();
    }

    private static void applyComputeOperation(int choice, int key, String value,
            IntObjectConcurrentSkipListMap<String> map, ConcurrentSkipListMap<Integer, String> model) {
        switch (choice) {
            case 12 -> assertEquals(model.computeIfAbsent(key, k -> String.valueOf(k * 3 + 1)),
                    map.computeIfAbsent(key, k -> String.valueOf(k * 3 + 1)), "computeIfAbsent");
            case 13 -> assertEquals(model.computeIfAbsent(key, k -> null), map.computeIfAbsent(key, k -> null),
                    "computeIfAbsent of null");
            case 14, 15 -> assertEquals(model.merge(key, value, (old, added) -> mergedOrNull(old, added)),
                    map.merge(key, value, (old, added) -> mergedOrNull(old, added)), "merge");
            case 16, 17 -> assertEquals(model.compute(key, (k, old) -> remapped(k, old)),
                    map.compute(key, (k, old) -> remapped(k, old)), "compute");
            case 18, 19 -> assertEquals(model.computeIfPresent(key, (k, old) -> remapped(k, old)),
                    map.computeIfPresent(key, (k, old) -> remapped(k, old)), "computeIfPresent");
            default -> assertEquals(model.compute(key, (k, old) -> null), map.compute(key, (k, old) -> null),
                    "compute to null");
        }
    }

    private static String mergedOrNull(String old, String added) {
        if (old.length() > 5) {
            return null;
        }
        return old + added;
    }

    private static void applyPollOrNavigation(int choice, int key, IntObjectConcurrentSkipListMap<String> map,
            ConcurrentSkipListMap<Integer, String> model) {
        if (choice < 24) {
            assertNavigation(key, map, model);
            return;
        }
        final Map.Entry<Integer, String> expected;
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
            IntObjectConcurrentSkipListMap<String> map, ConcurrentSkipListMap<Integer, String> model) {
        final int first = key(random, bound);
        final int second = key(random, bound);
        final int from = Math.min(first, second);
        final int to = Math.max(first, second);
        final NavigableMap<Integer, String> range = model.subMap(from, true, to, true);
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

    private static void assertDescendingRange(int from, int to, IntObjectConcurrentSkipListMap<String> map,
            NavigableMap<Integer, String> descending) {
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

    private static void assertNavigation(int key, IntObjectConcurrentSkipListMap<String> map,
            ConcurrentSkipListMap<Integer, String> model) {
        assertEquals(optionalKey(model.floorKey(key)), map.findFloorKey(key), "floor " + key);
        assertEquals(optionalKey(model.ceilingKey(key)), map.findCeilingKey(key), "ceiling " + key);
        assertEquals(optionalKey(model.lowerKey(key)), map.findLowerKey(key), "lower " + key);
        assertEquals(optionalKey(model.higherKey(key)), map.findHigherKey(key), "higher " + key);
        assertEquals(orAbsentKey(model.floorKey(key)), map.floorKeyOrDefault(key, ABSENT_KEY));
        assertEquals(orAbsentKey(model.ceilingKey(key)), map.ceilingKeyOrDefault(key, ABSENT_KEY));
        assertEquals(orAbsentKey(model.lowerKey(key)), map.lowerKeyOrDefault(key, ABSENT_KEY));
        assertEquals(orAbsentKey(model.higherKey(key)), map.higherKeyOrDefault(key, ABSENT_KEY));
    }

    private static void assertSameContent(IntObjectConcurrentSkipListMap<String> map,
            ConcurrentSkipListMap<Integer, String> model, Random random, long bound) {
        assertArrayEquals(model.keySet().stream().mapToInt(Integer::intValue).toArray(), map.keysToArray(), "keys");
        assertArrayEquals(model.values().toArray(new String[0]), map.valuesToArray(new String[0]), "values");
        assertEquals(model.size(), map.size(), "size");
        assertEquals(model.isEmpty(), map.isEmpty(), "isEmpty");
        assertArrayEquals(model.keySet().stream().mapToInt(Integer::intValue).toArray(), map.keyStream().toArray());
        assertEquals(new ArrayList<>(model.values()), map.valueStream().toList(), "valueStream");
        final List<String> iterated = new ArrayList<>();
        map.valueIterator().forEachRemaining(iterated::add);
        assertEquals(new ArrayList<>(model.values()), iterated, "valueIterator");
        assertEquals(model.toString(), map.toString(), "toString");
        assertEquals(model.hashCode(), map.hashCode(), "hashCode");
        assertEquals(optionalKey(model.isEmpty() ? null : model.firstKey()), map.findFirstKey(), "first");
        assertEquals(optionalKey(model.isEmpty() ? null : model.lastKey()), map.findLastKey(), "last");
        assertEquals(orAbsentKey(model.isEmpty() ? null : model.firstKey()), map.firstKeyOrDefault(ABSENT_KEY));
        assertEquals(orAbsentKey(model.isEmpty() ? null : model.lastKey()), map.lastKeyOrDefault(ABSENT_KEY));
        assertEquals(model.entrySet().stream().map(entry -> entry.getKey() + ":" + entry.getValue()).toList(),
                map.stream((k, v) -> k + ":" + v).toList(), "stream of entries");
        final IntObjectConcurrentSkipListMap<String> copy = new IntObjectConcurrentSkipListMap<>(model);
        assertEquals(copy, map, "equals");
        assertEquals(map, copy, "equals the other way");
        for (final int key : EXTREMES) {
            assertNavigation(key, map, model);
        }
        for (int count = 0; count < 12; count++) {
            assertNavigation(key(random, bound), map, model);
        }
        assertWholeMapUpdates(map, model);
    }

    private static void assertWholeMapUpdates(IntObjectConcurrentSkipListMap<String> map,
            ConcurrentSkipListMap<Integer, String> model) {
        model.replaceAll((k, v) -> v + k);
        map.replaceAll((k, v) -> v + k);
        assertEquals(model.toString(), map.toString(), "replaceAll");
        final boolean expected = model.entrySet().removeIf(entry -> entry.getValue().length() % 5 == 0);
        assertEquals(expected, map.removeIf((k, v) -> v.length() % 5 == 0), "removeIf");
        assertEquals(model.toString(), map.toString(), "after removeIf");
    }
}
