// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.OptionalInt;
import java.util.Random;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.j4work.collections.primitive.map.ConcurrentSortedIntObjectMap;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Random operation sequences, applied to a view of a {@code IntObjectConcurrentSkipListMap} and to the
 * corresponding view of the JDK's {@code ConcurrentSkipListMap}, comparing every result and, after every step, the
 * mappings of both views and of both maps. The view under test is narrowed as the sequence runs. Where the JDK refuses
 * to narrow past the bounds of its view, the intersection is taken here; an empty intersection is modelled by an empty
 * range that refuses every insertion. A bound of zero draws the keys from the extremes of {@code int} and a few
 * small values.
 */
class IntObjectSkipListMapViewDifferentialTest {

    private static final int INSERTING_OPERATIONS = 7;

    private static final int KEYED_OPERATIONS = 13;

    private static final int ABSENT_KEY = 424_242;

    private static final int[] EXTREMES = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -1, 0, 1, Integer.MAX_VALUE - 1,
        Integer.MAX_VALUE};

    private static final int BATCHES = 60;

    private static final int STEPS_PER_BATCH = 50;

    private static final String NOT_CALLED = "the function must not run";

    private final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();

    private final ConcurrentSkipListMap<Integer, String> model = new ConcurrentSkipListMap<>();

    private ConcurrentSortedIntObjectMap<String> view = map.range(Integer.MIN_VALUE, Integer.MAX_VALUE);

    private NavigableMap<Integer, String> modelView = model;

    private int viewFirst = Integer.MIN_VALUE;

    private int viewLast = Integer.MAX_VALUE;

    private Random random = new Random(0L);

    private long bound;

    static Stream<Arguments> seedsAndBounds() {
        return Stream.of(
                Arguments.of(1L, 20L), Arguments.of(2L, 20L), Arguments.of(3L, 200L), Arguments.of(4L, 1000L),
                Arguments.of(5L, 5L), Arguments.of(6L, 0L), Arguments.of(7L, 0L), Arguments.of(8L, 100_000L));
    }

    @ParameterizedTest(name = "seed {0}, bound {1}")
    @MethodSource("seedsAndBounds")
    void randomOperationsOnAViewGiveTheResultsOfTheJdkView(long seed, long keyBound) {
        random = new Random(seed);
        bound = keyBound;
        for (int batch = 0; batch < BATCHES; batch++) {
            viewFirst = Integer.MIN_VALUE;
            viewLast = Integer.MAX_VALUE;
            narrow(map);
            for (int step = 0; step < STEPS_PER_BATCH; step++) {
                applyRandomOperation();
                assertSameContent();
            }
            assertSameTraversals();
        }
    }

    private int key() {
        if (bound == 0) {
            if (random.nextBoolean()) {
                return EXTREMES[random.nextInt(EXTREMES.length)];
            }
            return random.nextInt(11) - 5;
        }
        return Math.toIntExact(random.nextLong(-bound, bound + 1));
    }

    private String value() {
        return String.valueOf(random.nextInt(9) - 4);
    }

    /**
     * Makes the view under test a view of the source, and the model the intersection of the bounds asked for so far.
     */
    private void narrow(ConcurrentSortedIntObjectMap<String> source) {
        final int one = key();
        final int other = key();
        final int lower = Math.min(one, other);
        final int upper = Math.max(one, other);
        final int choice = random.nextInt(3);
        if (choice == 0) {
            view = source.range(lower, upper);
            cut(lower, upper);
        } else if (choice == 1) {
            view = source.rangeFrom(lower);
            cut(lower, Integer.MAX_VALUE);
        } else {
            view = source.rangeUpTo(upper);
            cut(Integer.MIN_VALUE, upper);
        }
    }

    private void cut(int lower, int upper) {
        viewFirst = Math.max(viewFirst, lower);
        viewLast = Math.min(viewLast, upper);
        if (viewFirst > viewLast) {
            final ConcurrentSkipListMap<Integer, String> nothing = new ConcurrentSkipListMap<>();
            modelView = nothing.subMap(Integer.valueOf(0), true, Integer.valueOf(0), false);
        } else if (viewLast == Integer.MAX_VALUE) {
            modelView = model.tailMap(viewFirst, true);
        } else if (viewFirst == Integer.MIN_VALUE) {
            modelView = model.headMap(viewLast, true);
        } else {
            modelView = model.subMap(viewFirst, true, viewLast, true);
        }
    }

    private void applyRandomOperation() {
        final int choice = random.nextInt(36);
        if (choice < 6) {
            applyToTheMaps(choice, key());
        } else if (choice < 22) {
            applyKeyedOperation(random.nextInt(KEYED_OPERATIONS), key(), value());
        } else if (choice < 25) {
            applyPollOrNavigation(choice, key());
        } else if (choice < 31) {
            applyRangeOperation(choice);
        } else if (choice < 35) {
            applyWholeViewOperation(choice);
        } else {
            narrow(view);
        }
    }

    private void applyToTheMaps(int choice, int key) {
        if (choice < 4) {
            final String value = value();
            assertEquals(model.put(key, value), map.put(key, value), "put to the map " + key);
        } else {
            assertEquals(model.remove(key), map.remove(key), "remove from the map " + key);
        }
    }

    private boolean isInside(int key) {
        return viewFirst <= key && key <= viewLast;
    }

    private String refusal(int key) {
        if (viewFirst > viewLast) {
            return "key (" + key + ") is outside this view, which is empty";
        }
        return "key (" + key + ") is outside the range [" + viewFirst + ", " + viewLast + "] of this view";
    }

    private void applyKeyedOperation(int operation, int key, String value) {
        final boolean inserting = operation < INSERTING_OPERATIONS;
        if (!isInside(key)) {
            if (inserting) {
                assertRefused(operation, key, value);
            } else {
                assertAbsent(operation, key, value);
            }
        } else if (inserting) {
            applyInsertion(operation, key, value);
        } else {
            applyLookupOrRemoval(operation, key, value);
        }
    }

    private void applyInsertion(int operation, int key, String value) {
        switch (operation) {
            case 0 -> assertEquals(modelView.put(key, value), view.put(key, value), "put");
            case 1 -> assertEquals(modelView.putIfAbsent(key, value), view.putIfAbsent(key, value), "putIfAbsent");
            case 2 -> assertEquals(modelView.computeIfAbsent(key, k -> String.valueOf(k * 3 + 1)),
                    view.computeIfAbsent(key, k -> String.valueOf(k * 3 + 1)), "computeIfAbsent");
            case 3 -> assertEquals(modelView.computeIfAbsent(key, k -> null), view.computeIfAbsent(key, k -> null),
                    "computeIfAbsent of null");
            case 4 -> assertEquals(modelView.merge(key, value, (old, added) -> mergedOrNull(old, added)),
                    view.merge(key, value, (old, added) -> mergedOrNull(old, added)), "merge");
            case 5 -> assertEquals(modelView.compute(key, (k, old) -> remapped(k, old)),
                    view.compute(key, (k, old) -> remapped(k, old)), "compute");
            default -> assertEquals(modelView.compute(key, (k, old) -> null), view.compute(key, (k, old) -> null),
                    "compute to null");
        }
    }

    private void applyLookupOrRemoval(int operation, int key, String value) {
        switch (operation) {
            case 7 -> assertLookups(key, value);
            case 8 -> assertEquals(modelView.remove(key), view.remove(key), "remove " + key);
            case 9 -> assertEquals(modelView.remove(key, value), view.remove(key, value),
                    "remove " + key + " " + value);
            case 10 -> assertEquals(modelView.replace(key, value), view.replace(key, value), "replace");
            case 11 -> assertEquals(modelView.replace(key, value, value + "1"),
                    view.replace(key, value, value + "1"), "replace with the expected value");
            default -> assertEquals(modelView.computeIfPresent(key, (k, old) -> remapped(k, old)),
                    view.computeIfPresent(key, (k, old) -> remapped(k, old)), "computeIfPresent");
        }
    }

    private void assertLookups(int key, String value) {
        assertEquals(modelView.get(key), view.get(key), "get " + key);
        assertEquals(modelView.getOrDefault(key, value), view.getOrDefault(key, value), "getOrDefault " + key);
        assertEquals(modelView.containsKey(key), view.containsKey(key), "containsKey " + key);
    }

    private void assertRefused(int operation, int key, String value) {
        final Executable insertion = switch (operation) {
            case 0 -> () -> view.put(key, value);
            case 1 -> () -> view.putIfAbsent(key, value);
            case 2, 3 -> () -> view.computeIfAbsent(key, k -> {
                throw new AssertionError(NOT_CALLED);
            });
            case 4 -> () -> view.merge(key, value, (old, added) -> {
                throw new AssertionError(NOT_CALLED);
            });
            default -> () -> view.compute(key, (k, old) -> {
                throw new AssertionError(NOT_CALLED);
            });
        };
        assertEquals(refusal(key), assertThrows(IllegalArgumentException.class, insertion).getMessage());
        assertThrows(IllegalArgumentException.class, () -> modelView.put(key, value));
    }

    private void assertAbsent(int operation, int key, String value) {
        switch (operation) {
            case 7 -> {
                assertNull(view.get(key), "get " + key);
                assertEquals(value, view.getOrDefault(key, value), "getOrDefault " + key);
                assertFalse(view.containsKey(key), "containsKey " + key);
            }
            case 8 -> assertNull(view.remove(key), "remove " + key);
            case 9 -> assertFalse(view.remove(key, value), "remove " + key + " " + value);
            case 10 -> assertNull(view.replace(key, value), "replace " + key);
            case 11 -> assertFalse(view.replace(key, value, value + "1"), "replace " + key);
            default -> assertNull(view.computeIfPresent(key, (k, old) -> {
                throw new AssertionError(NOT_CALLED);
            }), "computeIfPresent " + key);
        }
    }

    private static @Nullable String remapped(int key, @Nullable String old) {
        if (old == null) {
            return String.valueOf(key * 2);
        }
        if (old.length() > 3) {
            return null;
        }
        return old + "7";
    }

    private static @Nullable String mergedOrNull(String old, String added) {
        if (old.length() > 5) {
            return null;
        }
        return old + added;
    }

    private static OptionalInt optionalKey(@Nullable Integer boxedOrNull) {
        if (boxedOrNull == null) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(boxedOrNull);
    }

    private void applyPollOrNavigation(int choice, int key) {
        if (choice == 22) {
            assertNavigation(key);
            return;
        }
        final Map.Entry<Integer, String> expected;
        final List<Object> polled = new ArrayList<>();
        final boolean result;
        if (choice == 23) {
            expected = modelView.pollFirstEntry();
            result = view.pollFirst((k, v) -> polled.addAll(List.of(k, v)));
        } else {
            expected = modelView.pollLastEntry();
            result = view.pollLast((k, v) -> polled.addAll(List.of(k, v)));
        }
        assertEquals(expected != null, result, "poll");
        if (expected != null) {
            assertEquals(List.of(expected.getKey(), expected.getValue()), polled, "poll key and value");
        } else {
            assertEquals(List.of(), polled);
        }
    }

    private void assertNavigation(int key) {
        assertEquals(optionalKey(modelView.floorKey(key)), view.findFloorKey(key), "floor " + key);
        assertEquals(optionalKey(modelView.ceilingKey(key)), view.findCeilingKey(key), "ceiling " + key);
        assertEquals(optionalKey(modelView.lowerKey(key)), view.findLowerKey(key), "lower " + key);
        assertEquals(optionalKey(modelView.higherKey(key)), view.findHigherKey(key), "higher " + key);
        assertEquals(optionalKey(modelView.floorKey(key)).orElse(ABSENT_KEY),
                view.floorKeyOrDefault(key, ABSENT_KEY));
        assertEquals(optionalKey(modelView.ceilingKey(key)).orElse(ABSENT_KEY),
                view.ceilingKeyOrDefault(key, ABSENT_KEY));
        assertEquals(optionalKey(modelView.lowerKey(key)).orElse(ABSENT_KEY),
                view.lowerKeyOrDefault(key, ABSENT_KEY));
        assertEquals(optionalKey(modelView.higherKey(key)).orElse(ABSENT_KEY),
                view.higherKeyOrDefault(key, ABSENT_KEY));
    }

    private void applyRangeOperation(int choice) {
        final int one = key();
        final int other = key();
        final int lower = Math.min(one, other);
        final int upper = Math.max(one, other);
        final NavigableMap<Integer, String> within = new TreeMap<>();
        modelView.forEach((k, v) -> {
            if (k >= lower && k <= upper) {
                within.put(k, v);
            }
        });
        switch (choice) {
            case 25 -> assertArrays(lower, upper, within);
            case 26 -> assertForEachRange(lower, upper, within);
            case 27 -> assertDescendingArrays(lower, upper, within.descendingMap());
            case 28 -> assertForEachDescendingRange(lower, upper, within.descendingMap());
            default -> assertEquals(modelView.keySet().removeIf(k -> k >= lower && k <= upper),
                    view.removeRange(lower, upper), "removeRange " + lower + " " + upper);
        }
    }

    private static int[] keysOf(NavigableMap<Integer, String> entries) {
        return entries.keySet().stream().mapToInt(Integer::intValue).toArray();
    }

    private void assertArrays(int lower, int upper, NavigableMap<Integer, String> expected) {
        assertArrayEquals(keysOf(expected), view.keysToArray(lower, upper), "keysToArray");
        assertArrayEquals(keysOf(expected), view.keyStream(lower, upper).toArray(), "keyStream");
    }

    private void assertDescendingArrays(int lower, int upper, NavigableMap<Integer, String> expected) {
        assertArrayEquals(keysOf(expected), view.keysToArrayDescending(lower, upper), "keysToArrayDescending");
        assertArrayEquals(keysOf(expected), view.keyStreamDescending(lower, upper).toArray(), "keyStreamDescending");
    }

    private void assertForEachRange(int lower, int upper, NavigableMap<Integer, String> expected) {
        final List<Object> seen = new ArrayList<>();
        view.forEach(lower, upper, (k, v) -> seen.addAll(List.of(k, v)));
        final List<Object> wanted = new ArrayList<>();
        expected.forEach((k, v) -> wanted.addAll(List.of(k, v)));
        assertEquals(wanted, seen, "forEach " + lower + " " + upper);
        final List<Integer> prefix = new ArrayList<>();
        final boolean ranToEnd = view.forEachWhile(lower, upper, (k, v) -> {
            prefix.add(k);
            return prefix.size() <= 2;
        });
        assertEquals(expected.size() <= 2, ranToEnd, "forEachWhile result " + lower + " " + upper);
        assertEquals(new ArrayList<>(expected.keySet()).subList(0, Math.min(expected.size(), 3)), prefix);
    }

    private void assertForEachDescendingRange(int lower, int upper, NavigableMap<Integer, String> expected) {
        final List<Object> seen = new ArrayList<>();
        view.forEachDescending(lower, upper, (k, v) -> seen.addAll(List.of(k, v)));
        final List<Object> wanted = new ArrayList<>();
        expected.forEach((k, v) -> wanted.addAll(List.of(k, v)));
        assertEquals(wanted, seen, "forEachDescending " + lower + " " + upper);
        final List<Integer> prefix = new ArrayList<>();
        final boolean ranToEnd = view.forEachWhileDescending(lower, upper, (k, v) -> {
            prefix.add(k);
            return prefix.size() <= 2;
        });
        assertEquals(expected.size() <= 2, ranToEnd, "forEachWhileDescending result " + lower + " " + upper);
        assertEquals(new ArrayList<>(expected.keySet()).subList(0, Math.min(expected.size(), 3)), prefix);
    }

    private void applyWholeViewOperation(int choice) {
        if (choice == 31) {
            assertPutAll();
        } else if (choice == 32) {
            final String value = value();
            assertEquals(modelView.containsValue(value), view.containsValue(value), "containsValue " + value);
        } else if (choice == 33) {
            modelView.replaceAll((k, v) -> v + "7");
            view.replaceAll((k, v) -> v + "7");
        } else {
            applyBulkRemoval();
        }
    }

    private void applyBulkRemoval() {
        if (random.nextInt(8) == 0) {
            modelView.clear();
            view.clear();
        } else {
            assertEquals(modelView.entrySet().removeIf(entry -> entry.getValue().length() % 3 == 0),
                    view.removeIf((k, v) -> v.length() % 3 == 0), "removeIf");
        }
    }

    /**
     * Puts a few mappings at once: those before the first key outside the bounds enter both models, and the rest none.
     */
    private void assertPutAll() {
        final int count = 1 + random.nextInt(4);
        final int[] keys = new int[count];
        final String[] values = new String[count];
        for (int index = 0; index < count; index++) {
            keys[index] = key();
            values[index] = value();
        }
        for (int index = 0; index < count; index++) {
            if (!isInside(keys[index])) {
                final IllegalArgumentException refused =
                        assertThrows(IllegalArgumentException.class, () -> view.putAll(keys, values));
                assertEquals(refusal(keys[index]), refused.getMessage());
                return;
            }
            modelView.put(keys[index], values[index]);
        }
        view.putAll(keys, values);
    }

    private void assertSameContent() {
        assertEquals(model.toString(), map.toString(), "the maps");
        assertEquals(modelView.toString(), view.toString(), "the views");
        assertEquals(modelView.size(), view.size(), "size");
        assertEquals(modelView.isEmpty(), view.isEmpty(), "isEmpty");
        final Map.Entry<Integer, String> firstEntry = modelView.firstEntry();
        final Map.Entry<Integer, String> lastEntry = modelView.lastEntry();
        final OptionalInt first = optionalKey(firstEntry == null ? null : firstEntry.getKey());
        final OptionalInt last = optionalKey(lastEntry == null ? null : lastEntry.getKey());
        assertEquals(first, view.findFirstKey(), "first");
        assertEquals(last, view.findLastKey(), "last");
        assertEquals(first.orElse(ABSENT_KEY), view.firstKeyOrDefault(ABSENT_KEY), "firstKeyOrDefault");
        assertEquals(last.orElse(ABSENT_KEY), view.lastKeyOrDefault(ABSENT_KEY), "lastKeyOrDefault");
    }

    private void assertSameTraversals() {
        assertArrayEquals(keysOf(modelView), view.keysToArray(), "keys");
        assertArrayEquals(keysOf(modelView), view.keyStream().toArray(), "keyStream");
        assertArrayEquals(modelView.values().toArray(new String[0]), view.valuesToArray(new String[0]), "values");
        assertEquals(new ArrayList<>(modelView.values()), view.valueStream().toList(), "valueStream");
        assertEquals(modelView.hashCode(), view.hashCode(), "hashCode");
        final IntObjectConcurrentSkipListMap<String> copy = new IntObjectConcurrentSkipListMap<>(modelView);
        assertEquals(copy, view, "equals");
        assertEquals(view, copy, "equals the other way");
    }
}
