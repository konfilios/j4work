// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.OptionalLong;
import java.util.OptionalDouble;
import java.util.Random;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.j4work.collections.primitive.map.ConcurrentSortedLongDoubleMap;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Random operation sequences, applied to a view of a {@code LongDoubleConcurrentSkipListMap} and to the
 * corresponding view of the JDK's {@code ConcurrentSkipListMap}, comparing every result and, after every step, the
 * mappings of both views and of both maps. The view under test is narrowed as the sequence runs. Where the JDK refuses
 * to narrow past the bounds of its view, the intersection is taken here; an empty intersection is modelled by an empty
 * range that refuses every insertion. A bound of zero draws the keys from the extremes of {@code long} and a few
 * small values.
 */
class LongDoubleSkipListMapViewDifferentialTest {

    private static final double ABSENT = 424_242;

    private static final int INSERTING_OPERATIONS = 11;

    private static final int KEYED_OPERATIONS = 16;

    private static final long ABSENT_KEY = 424_242;

    private static final long[] EXTREMES = {Long.MIN_VALUE, Long.MIN_VALUE + 1, -1, 0, 1, Long.MAX_VALUE - 1,
        Long.MAX_VALUE};

    private static final int BATCHES = 60;

    private static final int STEPS_PER_BATCH = 50;

    private static final String NOT_CALLED = "the function must not run";

    private final LongDoubleConcurrentSkipListMap map = new LongDoubleConcurrentSkipListMap();

    private final ConcurrentSkipListMap<Long, Double> model = new ConcurrentSkipListMap<>();

    private ConcurrentSortedLongDoubleMap view = map.range(Long.MIN_VALUE, Long.MAX_VALUE);

    private NavigableMap<Long, Double> modelView = model;

    private long viewFirst = Long.MIN_VALUE;

    private long viewLast = Long.MAX_VALUE;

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
            viewFirst = Long.MIN_VALUE;
            viewLast = Long.MAX_VALUE;
            narrow(map);
            for (int step = 0; step < STEPS_PER_BATCH; step++) {
                applyRandomOperation();
                assertSameContent();
            }
            assertSameTraversals();
        }
    }

    private long key() {
        if (bound == 0) {
            if (random.nextBoolean()) {
                return EXTREMES[random.nextInt(EXTREMES.length)];
            }
            return random.nextInt(11) - 5;
        }
        return random.nextLong(-bound, bound + 1);
    }

    private double value() {
        return random.nextInt(9) - 4;
    }

    /**
     * Makes the view under test a view of the source, and the model the intersection of the bounds asked for so far.
     */
    private void narrow(ConcurrentSortedLongDoubleMap source) {
        final long one = key();
        final long other = key();
        final long lower = Math.min(one, other);
        final long upper = Math.max(one, other);
        final int choice = random.nextInt(3);
        if (choice == 0) {
            view = source.range(lower, upper);
            cut(lower, upper);
        } else if (choice == 1) {
            view = source.rangeFrom(lower);
            cut(lower, Long.MAX_VALUE);
        } else {
            view = source.rangeUpTo(upper);
            cut(Long.MIN_VALUE, upper);
        }
    }

    private void cut(long lower, long upper) {
        viewFirst = Math.max(viewFirst, lower);
        viewLast = Math.min(viewLast, upper);
        if (viewFirst > viewLast) {
            final ConcurrentSkipListMap<Long, Double> nothing = new ConcurrentSkipListMap<>();
            modelView = nothing.subMap(Long.valueOf(0), true, Long.valueOf(0), false);
        } else if (viewLast == Long.MAX_VALUE) {
            modelView = model.tailMap(viewFirst, true);
        } else if (viewFirst == Long.MIN_VALUE) {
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

    private void applyToTheMaps(int choice, long key) {
        if (choice < 4) {
            final double value = value();
            model.put(key, value);
            map.put(key, value);
        } else {
            assertEquals(model.remove(key) != null, map.remove(key), "remove from the map " + key);
        }
    }

    private boolean isInside(long key) {
        return viewFirst <= key && key <= viewLast;
    }

    private String refusal(long key) {
        if (viewFirst > viewLast) {
            return "key (" + key + ") is outside this view, which is empty";
        }
        return "key (" + key + ") is outside the range [" + viewFirst + ", " + viewLast + "] of this view";
    }

    private void applyKeyedOperation(int operation, long key, double value) {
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

    private void applyInsertion(int operation, long key, double value) {
        if (operation < 4) {
            applyPut(operation, key, value);
        } else {
            applyCompute(operation, key, value);
        }
    }

    private void applyPut(int operation, long key, double value) {
        switch (operation) {
            case 0 -> {
                modelView.put(key, value);
                view.put(key, value);
            }
            case 1 -> assertEquals(orAbsent(modelView.put(key, value)), view.putOrDefault(key, value, ABSENT),
                    "putOrDefault");
            case 2 -> assertEquals(modelView.putIfAbsent(key, value) == null, view.putIfAbsent(key, value),
                    "putIfAbsent");
            default -> assertEquals(orAbsent(modelView.putIfAbsent(key, value)),
                    view.putIfAbsentOrDefault(key, value, ABSENT), "putIfAbsentOrDefault");
        }
    }

    private void applyCompute(int operation, long key, double value) {
        switch (operation) {
            case 4 -> assertEquals(modelView.computeIfAbsent(key, k -> (double) (k * 3 + 1)),
                    view.computeIfAbsent(key, k -> (double) (k * 3 + 1)), "computeIfAbsent");
            case 5 -> assertEquals(modelView.merge(key, value, (old, added) -> old * 31 + added),
                    view.merge(key, value, (old, added) -> old * 31 + added), "merge");
            case 6 -> assertEquals(modelView.merge(key, value, Double::sum), view.addAndGet(key, value),
                    "addAndGet");
            case 7 -> assertGetAndAdd(key, value);
            case 8 -> assertEquals(
                    modelView.compute(key, (k, old) -> (double) ((old == null ? value : old) * 2 + k)),
                    view.updateValue(key, value, (k, old) -> (double) (old * 2 + k)), "updateValue");
            case 9 -> assertCompute(key);
            default -> assertComputeOptional(key);
        }
    }

    private void assertGetAndAdd(long key, double delta) {
        final double previous = modelView.getOrDefault(key, 0.0d);
        modelView.merge(key, delta, Double::sum);
        assertEquals(previous, view.getAndAdd(key, delta), "getAndAdd");
    }

    private void assertCompute(long key) {
        final Double expected = modelView.compute(key, (k, old) -> {
            final double result = remapped(k, old == null ? ABSENT : old);
            return result == ABSENT ? null : result;
        });
        assertEquals(orAbsent(expected), view.compute(key, ABSENT, (k, old) -> remapped(k, old)), "compute");
    }

    private void assertComputeOptional(long key) {
        final Double expected = modelView.compute(key, (k, old) -> {
            final OptionalDouble result = remappedOptional(k, optionalValue(old));
            return result.isPresent() ? Double.valueOf(result.getAsDouble()) : null;
        });
        assertEquals(optionalValue(expected), view.computeOptional(key, (k, old) -> remappedOptional(k, old)),
                "computeOptional");
    }

    private void applyLookupOrRemoval(int operation, long key, double value) {
        switch (operation) {
            case 11 -> assertLookups(key);
            case 12 -> assertRemove(key);
            case 13 -> assertEquals(modelView.remove(key, value), view.remove(key, value),
                    "remove " + key + " " + value);
            case 14 -> assertReplace(key, value);
            default -> assertComputeIfPresent(key);
        }
    }

    private void assertLookups(long key) {
        assertEquals(orAbsent(modelView.get(key)), view.getOrDefault(key, ABSENT), "getOrDefault " + key);
        assertEquals(modelView.containsKey(key), view.containsKey(key), "containsKey " + key);
        assertEquals(optionalValue(modelView.get(key)), view.find(key), "find " + key);
    }

    private void assertRemove(long key) {
        if (random.nextBoolean()) {
            assertEquals(modelView.remove(key) != null, view.remove(key), "remove " + key);
        } else {
            assertEquals(orAbsent(modelView.remove(key)), view.removeOrDefault(key, ABSENT), "removeOrDefault");
        }
    }

    private void assertReplace(long key, double value) {
        final int form = random.nextInt(3);
        if (form == 0) {
            assertEquals(modelView.replace(key, value) != null, view.replace(key, value), "replace");
        } else if (form == 1) {
            assertEquals(orAbsent(modelView.replace(key, value)), view.replaceOrDefault(key, value, ABSENT),
                    "replaceOrDefault");
        } else {
            assertEquals(modelView.replace(key, value, value + 1), view.replace(key, value, value + 1),
                    "replace with the expected value");
        }
    }

    private void assertComputeIfPresent(long key) {
        final Double expected = modelView.computeIfPresent(key, (k, old) -> {
            final double result = remapped(k, old);
            return result == ABSENT ? null : result;
        });
        assertEquals(orAbsent(expected), view.computeIfPresent(key, ABSENT, (k, old) -> remapped(k, old)),
                "computeIfPresent");
    }

    private void assertRefused(int operation, long key, double value) {
        final Executable insertion = operation < 4 ? put(operation, key, value) : compute(operation, key, value);
        assertEquals(refusal(key), assertThrows(IllegalArgumentException.class, insertion).getMessage());
        assertThrows(IllegalArgumentException.class, () -> modelView.put(key, value));
    }

    private Executable put(int operation, long key, double value) {
        return switch (operation) {
            case 0 -> () -> view.put(key, value);
            case 1 -> () -> view.putOrDefault(key, value, ABSENT);
            case 2 -> () -> view.putIfAbsent(key, value);
            default -> () -> view.putIfAbsentOrDefault(key, value, ABSENT);
        };
    }

    private Executable compute(int operation, long key, double value) {
        return switch (operation) {
            case 4 -> () -> view.computeIfAbsent(key, k -> {
                throw new AssertionError(NOT_CALLED);
            });
            case 5 -> () -> view.merge(key, value, (old, added) -> {
                throw new AssertionError(NOT_CALLED);
            });
            case 6 -> () -> view.addAndGet(key, value);
            case 7 -> () -> view.getAndAdd(key, value);
            case 8 -> () -> view.updateValue(key, value, (k, old) -> {
                throw new AssertionError(NOT_CALLED);
            });
            case 9 -> () -> view.compute(key, ABSENT, (k, old) -> {
                throw new AssertionError(NOT_CALLED);
            });
            default -> () -> view.computeOptional(key, (k, old) -> {
                throw new AssertionError(NOT_CALLED);
            });
        };
    }

    private void assertAbsent(int operation, long key, double value) {
        switch (operation) {
            case 11 -> {
                assertEquals(ABSENT, view.getOrDefault(key, ABSENT), "getOrDefault " + key);
                assertFalse(view.containsKey(key), "containsKey " + key);
                assertEquals(OptionalDouble.empty(), view.find(key), "find " + key);
            }
            case 12 -> {
                assertFalse(view.remove(key), "remove " + key);
                assertEquals(ABSENT, view.removeOrDefault(key, ABSENT), "removeOrDefault " + key);
            }
            case 13 -> assertFalse(view.remove(key, value), "remove " + key + " " + value);
            case 14 -> {
                assertFalse(view.replace(key, value), "replace " + key);
                assertEquals(ABSENT, view.replaceOrDefault(key, value, ABSENT), "replaceOrDefault " + key);
                assertFalse(view.replace(key, value, value + 1), "replace " + key);
            }
            default -> assertEquals(ABSENT, view.computeIfPresent(key, ABSENT, (k, old) -> {
                throw new AssertionError(NOT_CALLED);
            }), "computeIfPresent " + key);
        }
    }

    private static double remapped(long key, double old) {
        if (old == ABSENT) {
            return (double) (key * 2);
        }
        if (old % 3 == 0) {
            return ABSENT;
        }
        return old + 1;
    }

    private static OptionalDouble remappedOptional(long key, OptionalDouble old) {
        if (old.isEmpty()) {
            return OptionalDouble.of((double) key);
        }
        if (old.getAsDouble() % 2 == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(old.getAsDouble() + 7);
    }

    private static OptionalDouble optionalValue(@Nullable Double boxedOrNull) {
        if (boxedOrNull == null) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(boxedOrNull);
    }

    private static double orAbsent(@Nullable Double boxedOrNull) {
        return optionalValue(boxedOrNull).orElse(ABSENT);
    }

    private static OptionalLong optionalKey(@Nullable Long boxedOrNull) {
        if (boxedOrNull == null) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(boxedOrNull);
    }

    private void applyPollOrNavigation(int choice, long key) {
        if (choice == 22) {
            assertNavigation(key);
            return;
        }
        final Map.Entry<Long, Double> expected;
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

    private void assertNavigation(long key) {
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
        final long one = key();
        final long other = key();
        final long lower = Math.min(one, other);
        final long upper = Math.max(one, other);
        final NavigableMap<Long, Double> within = new TreeMap<>();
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

    private static long[] keysOf(NavigableMap<Long, Double> entries) {
        return entries.keySet().stream().mapToLong(Long::longValue).toArray();
    }

    private void assertArrays(long lower, long upper, NavigableMap<Long, Double> expected) {
        assertArrayEquals(keysOf(expected), view.keysToArray(lower, upper), "keysToArray");
        assertArrayEquals(keysOf(expected), view.keyStream(lower, upper).toArray(), "keyStream");
    }

    private void assertDescendingArrays(long lower, long upper, NavigableMap<Long, Double> expected) {
        assertArrayEquals(keysOf(expected), view.keysToArrayDescending(lower, upper), "keysToArrayDescending");
        assertArrayEquals(keysOf(expected), view.keyStreamDescending(lower, upper).toArray(), "keyStreamDescending");
    }

    private void assertForEachRange(long lower, long upper, NavigableMap<Long, Double> expected) {
        final List<Object> seen = new ArrayList<>();
        view.forEach(lower, upper, (k, v) -> seen.addAll(List.of(k, v)));
        final List<Object> wanted = new ArrayList<>();
        expected.forEach((k, v) -> wanted.addAll(List.of(k, v)));
        assertEquals(wanted, seen, "forEach " + lower + " " + upper);
        final List<Long> prefix = new ArrayList<>();
        final boolean ranToEnd = view.forEachWhile(lower, upper, (k, v) -> {
            prefix.add(k);
            return prefix.size() <= 2;
        });
        assertEquals(expected.size() <= 2, ranToEnd, "forEachWhile result " + lower + " " + upper);
        assertEquals(new ArrayList<>(expected.keySet()).subList(0, Math.min(expected.size(), 3)), prefix);
    }

    private void assertForEachDescendingRange(long lower, long upper, NavigableMap<Long, Double> expected) {
        final List<Object> seen = new ArrayList<>();
        view.forEachDescending(lower, upper, (k, v) -> seen.addAll(List.of(k, v)));
        final List<Object> wanted = new ArrayList<>();
        expected.forEach((k, v) -> wanted.addAll(List.of(k, v)));
        assertEquals(wanted, seen, "forEachDescending " + lower + " " + upper);
        final List<Long> prefix = new ArrayList<>();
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
            final double value = value();
            assertEquals(modelView.containsValue(value), view.containsValue(value), "containsValue " + value);
        } else if (choice == 33) {
            modelView.replaceAll((k, v) -> (double) (v + k));
            view.replaceAll((k, v) -> (double) (v + k));
        } else {
            applyBulkRemoval();
        }
    }

    private void applyBulkRemoval() {
        if (random.nextInt(8) == 0) {
            modelView.clear();
            view.clear();
        } else {
            assertEquals(modelView.entrySet().removeIf(entry -> entry.getValue() % 3 == 0),
                    view.removeIf((k, v) -> v % 3 == 0), "removeIf");
        }
    }

    /**
     * Puts a few mappings at once: those before the first key outside the bounds enter both models, and the rest none.
     */
    private void assertPutAll() {
        final int count = 1 + random.nextInt(4);
        final long[] keys = new long[count];
        final double[] values = new double[count];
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
        final Map.Entry<Long, Double> firstEntry = modelView.firstEntry();
        final Map.Entry<Long, Double> lastEntry = modelView.lastEntry();
        final OptionalLong first = optionalKey(firstEntry == null ? null : firstEntry.getKey());
        final OptionalLong last = optionalKey(lastEntry == null ? null : lastEntry.getKey());
        assertEquals(first, view.findFirstKey(), "first");
        assertEquals(last, view.findLastKey(), "last");
        assertEquals(first.orElse(ABSENT_KEY), view.firstKeyOrDefault(ABSENT_KEY), "firstKeyOrDefault");
        assertEquals(last.orElse(ABSENT_KEY), view.lastKeyOrDefault(ABSENT_KEY), "lastKeyOrDefault");
    }

    private void assertSameTraversals() {
        assertArrayEquals(keysOf(modelView), view.keysToArray(), "keys");
        assertArrayEquals(keysOf(modelView), view.keyStream().toArray(), "keyStream");
        final double[] values = modelView.values().stream().mapToDouble(Double::doubleValue).toArray();
        assertArrayEquals(values, view.valuesToArray(), "values");
        assertArrayEquals(values, view.valueStream().toArray(), "valueStream");
        assertEquals(modelView.hashCode(), view.hashCode(), "hashCode");
        final LongDoubleConcurrentSkipListMap copy = new LongDoubleConcurrentSkipListMap(modelView);
        assertEquals(copy, view, "equals");
        assertEquals(view, copy, "equals the other way");
    }
}
