// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.NavigableSet;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Random operation sequences, applied to a {@code IntConcurrentSkipListSet} and to the JDK's
 * {@code ConcurrentSkipListSet} of boxed {@code int}s, comparing every result and, after each batch of steps, the
 * whole content and every navigation. A bound of zero draws the keys from the extremes of {@code int} and a few
 * small values.
 */
class IntConcurrentSkipListSetDifferentialTest {

    private static final int ABSENT = 424_242;

    private static final int[] EXTREMES = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -1, 0, 1, Integer.MAX_VALUE - 1,
        Integer.MAX_VALUE};

    private static final int BATCHES = 60;

    private static final int STEPS_PER_BATCH = 50;

    static Stream<Arguments> seedsAndBounds() {
        return Stream.of(
                Arguments.of(1L, 20L), Arguments.of(2L, 20L), Arguments.of(3L, 200L), Arguments.of(4L, 1000L),
                Arguments.of(5L, 5L), Arguments.of(6L, 0L), Arguments.of(7L, 0L), Arguments.of(8L, 100_000L));
    }

    @ParameterizedTest(name = "seed {0}, bound {1}")
    @MethodSource("seedsAndBounds")
    void randomOperationsGiveTheResultsOfTheJdkSet(long seed, long bound) {
        final Random random = new Random(seed);
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        final ConcurrentSkipListSet<Integer> model = new ConcurrentSkipListSet<>();
        for (int batch = 0; batch < BATCHES; batch++) {
            for (int step = 0; step < STEPS_PER_BATCH; step++) {
                applyRandomOperation(random, bound, set, model);
            }
            assertSameContent(set, model, random, bound);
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

    private static int[] keys(Random random, long bound, int count) {
        final int[] keys = new int[count];
        for (int index = 0; index < count; index++) {
            keys[index] = key(random, bound);
        }
        return keys;
    }

    private static Set<Integer> boxed(int[] elements) {
        final Set<Integer> result = new HashSet<>();
        for (final int element : elements) {
            result.add(element);
        }
        return result;
    }

    private static int[] primitive(Collection<Integer> elements) {
        return elements.stream().mapToInt(Integer::intValue).toArray();
    }

    private static OptionalInt optional(Integer boxedOrNull) {
        if (boxedOrNull == null) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(boxedOrNull);
    }

    private static void applyRandomOperation(Random random, long bound, IntConcurrentSkipListSet set,
            ConcurrentSkipListSet<Integer> model) {
        final int choice = random.nextInt(16);
        if (choice < 9) {
            applyPointOperation(choice, key(random, bound), set, model);
        } else if (choice < 12) {
            applyBulkOperation(random, bound, set, model);
        } else {
            applyRangeOperation(choice, random, bound, set, model);
        }
    }

    private static void applyPointOperation(int choice, int key, IntConcurrentSkipListSet set,
            ConcurrentSkipListSet<Integer> model) {
        switch (choice) {
            case 0, 1, 2 -> assertEquals(model.add(key), set.add(key), "add " + key);
            case 3, 4 -> assertEquals(model.remove(key), set.remove(key), "remove " + key);
            case 5 -> assertEquals(model.contains(key), set.contains(key), "contains " + key);
            case 6 -> assertEquals(optional(model.pollFirst()), set.pollFirst(), "pollFirst");
            case 7 -> assertEquals(optional(model.pollLast()), set.pollLast(), "pollLast");
            default -> assertNavigation(key, set, model);
        }
    }

    private static void applyBulkOperation(Random random, long bound, IntConcurrentSkipListSet set,
            ConcurrentSkipListSet<Integer> model) {
        final int[] elements = keys(random, bound, 1 + random.nextInt(4));
        final int choice = random.nextInt(8);
        if (choice < 3) {
            assertEquals(model.addAll(boxed(elements)), set.addAll(elements), "addAll");
        } else if (choice < 5) {
            assertEquals(model.removeAll(boxed(elements)), set.removeAll(elements), "removeAll");
        } else if (choice == 5) {
            final int[] retained = keys(random, bound, 1 + random.nextInt(30));
            assertEquals(model.retainAll(boxed(retained)), set.retainAll(retained), "retainAll");
        } else if (choice == 6) {
            assertEquals(model.removeIf(value -> Math.floorMod(value, 3) == 0),
                    set.removeIf(value -> Math.floorMod(value, 3) == 0), "removeIf");
        } else {
            assertEquals(model.add(elements[0]), set.add(elements[0]), "add " + elements[0]);
        }
    }

    private static void applyRangeOperation(int choice, Random random, long bound, IntConcurrentSkipListSet set,
            ConcurrentSkipListSet<Integer> model) {
        final int first = key(random, bound);
        final int second = key(random, bound);
        final int from = Math.min(first, second);
        final int to = Math.max(first, second);
        final NavigableSet<Integer> range = model.subSet(from, true, to, true);
        assertDescendingRange(from, to, set, range.descendingSet());
        switch (choice) {
            case 12 -> assertEquals(Arrays.toString(primitive(range)), Arrays.toString(set.toArray(from, to)));
            case 13 -> assertEquals(Arrays.toString(primitive(range)),
                    Arrays.toString(set.stream(from, to).toArray()));
            case 14 -> assertForEachRange(from, to, set, range);
            default -> {
                final boolean expected = !range.isEmpty();
                range.clear();
                assertEquals(expected, set.removeRange(from, to), "removeRange " + from + " " + to);
            }
        }
    }

    private static void assertDescendingRange(int from, int to, IntConcurrentSkipListSet set,
            NavigableSet<Integer> descending) {
        final int[] expected = primitive(descending);
        assertArrayEquals(expected, set.toArrayDescending(from, to), "toArrayDescending " + from + " " + to);
        assertArrayEquals(expected, set.streamDescending(from, to).toArray(), "streamDescending " + from + " " + to);
        final List<Integer> seen = new ArrayList<>();
        set.forEachDescending(from, to, seen::add);
        assertEquals(new ArrayList<>(descending), seen, "forEachDescending " + from + " " + to);
        final List<Integer> prefix = new ArrayList<>();
        final int limit = 2;
        final boolean ranToEnd = set.forEachWhileDescending(from, to, value -> {
            prefix.add(value);
            return prefix.size() <= limit;
        });
        assertEquals(descending.size() <= limit, ranToEnd, "forEachWhileDescending result " + from + " " + to);
        assertEquals(new ArrayList<>(descending).subList(0, Math.min(descending.size(), limit + 1)), prefix);
    }

    private static void assertForEachRange(int from, int to, IntConcurrentSkipListSet set,
            NavigableSet<Integer> range) {
        final List<Integer> seen = new ArrayList<>();
        set.forEach(from, to, seen::add);
        assertEquals(new ArrayList<>(range), seen, "forEach " + from + " " + to);
        final List<Integer> prefix = new ArrayList<>();
        final int limit = 2;
        final boolean ranToEnd = set.forEachWhile(from, to, value -> {
            prefix.add(value);
            return prefix.size() <= limit;
        });
        assertEquals(range.size() <= limit, ranToEnd, "forEachWhile result " + from + " " + to);
        assertEquals(new ArrayList<>(range).subList(0, Math.min(range.size(), limit + 1)), prefix);
    }

    private static void assertNavigation(int key, IntConcurrentSkipListSet set, ConcurrentSkipListSet<Integer> model) {
        assertEquals(optional(model.floor(key)), set.findFloor(key), "floor " + key);
        assertEquals(optional(model.ceiling(key)), set.findCeiling(key), "ceiling " + key);
        assertEquals(optional(model.lower(key)), set.findLower(key), "lower " + key);
        assertEquals(optional(model.higher(key)), set.findHigher(key), "higher " + key);
        assertEquals(optional(model.floor(key)).orElse(ABSENT), set.floorOrDefault(key, ABSENT));
        assertEquals(optional(model.ceiling(key)).orElse(ABSENT), set.ceilingOrDefault(key, ABSENT));
        assertEquals(optional(model.lower(key)).orElse(ABSENT), set.lowerOrDefault(key, ABSENT));
        assertEquals(optional(model.higher(key)).orElse(ABSENT), set.higherOrDefault(key, ABSENT));
    }

    private static void assertSameContent(IntConcurrentSkipListSet set, ConcurrentSkipListSet<Integer> model,
            Random random, long bound) {
        final int[] expected = primitive(model);
        assertArrayEquals(expected, set.toArray(), "toArray");
        assertEquals(model.size(), set.size(), "size");
        assertEquals(model.isEmpty(), set.isEmpty(), "isEmpty");
        assertArrayEquals(expected, set.stream().toArray(), "stream");
        assertArrayEquals(expected, drain(set.iterator()), "iterator");
        assertEquals(model.toString(), set.toString(), "toString");
        assertEquals(model.stream().mapToInt(value -> Integer.hashCode(value)).sum(), set.hashCode(), "hashCode");
        assertEquals(optional(model.isEmpty() ? null : model.first()), set.findFirst(), "first");
        assertEquals(optional(model.isEmpty() ? null : model.last()), set.findLast(), "last");
        assertEquals(optional(model.isEmpty() ? null : model.first()).orElse(ABSENT), set.firstOrDefault(ABSENT));
        assertEquals(optional(model.isEmpty() ? null : model.last()).orElse(ABSENT), set.lastOrDefault(ABSENT));
        for (final int key : keys(random, bound, 12)) {
            assertNavigation(key, set, model);
        }
        for (final int key : EXTREMES) {
            assertNavigation(key, set, model);
        }
    }

    private static int[] drain(PrimitiveIterator.OfInt iterator) {
        final List<Integer> seen = new ArrayList<>();
        while (iterator.hasNext()) {
            seen.add(iterator.nextInt());
        }
        return primitive(seen);
    }
}
