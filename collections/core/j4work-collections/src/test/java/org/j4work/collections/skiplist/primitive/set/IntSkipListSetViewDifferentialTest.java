// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;
import org.j4work.collections.primitive.set.ConcurrentSortedIntSet;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Random operation sequences, applied to a view of a {@code IntConcurrentSkipListSet} and to the corresponding view
 * of the JDK's {@code ConcurrentSkipListSet}, comparing every result and, after every step, the content of both views
 * and of both sets. The view under test is narrowed as the sequence runs. Where the JDK refuses to narrow past the
 * bounds of its view, the intersection is taken here; an empty intersection is modelled by an empty set that no
 * insertion reaches. A bound of zero draws the keys from the extremes of {@code int} and a few small values.
 */
class IntSkipListSetViewDifferentialTest {

    private static final int ABSENT = 424_242;

    private static final int[] EXTREMES = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, -1, 0, 1, Integer.MAX_VALUE - 1,
        Integer.MAX_VALUE};

    private static final int BATCHES = 60;

    private static final int STEPS_PER_BATCH = 50;

    private final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();

    private final ConcurrentSkipListSet<Integer> model = new ConcurrentSkipListSet<>();

    private ConcurrentSortedIntSet view = set.range(Integer.MIN_VALUE, Integer.MAX_VALUE);

    private NavigableSet<Integer> modelView = model;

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
            narrow(set);
            for (int step = 0; step < STEPS_PER_BATCH; step++) {
                applyRandomOperation();
                assertSameContent();
            }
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

    private int[] keys(int count) {
        final int[] keys = new int[count];
        for (int index = 0; index < count; index++) {
            keys[index] = key();
        }
        return keys;
    }

    /**
     * Makes the view under test a view of the source, and the model the intersection of the bounds asked for so far.
     */
    private void narrow(ConcurrentSortedIntSet source) {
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
            modelView = new ConcurrentSkipListSet<>();
        } else {
            modelView = model.subSet(viewFirst, true, viewLast, true);
        }
    }

    private void applyRandomOperation() {
        final int choice = random.nextInt(24);
        if (choice < 6) {
            applyToTheSets(choice, key());
        } else if (choice < 14) {
            applyPointOperation(choice, key());
        } else if (choice < 17) {
            applyBulkOperation(choice);
        } else if (choice < 23) {
            applyRangeOperation(choice);
        } else {
            narrow(view);
        }
    }

    private void applyToTheSets(int choice, int key) {
        if (choice < 4) {
            assertEquals(model.add(key), set.add(key), "add to the set " + key);
        } else {
            assertEquals(model.remove(key), set.remove(key), "remove from the set " + key);
        }
    }

    private void applyPointOperation(int choice, int key) {
        switch (choice) {
            case 6, 7 -> assertAdd(key);
            case 8 -> assertEquals(modelView.remove(key), view.remove(key), "remove " + key);
            case 9 -> assertEquals(modelView.contains(key), view.contains(key), "contains " + key);
            case 10 -> assertEquals(optional(modelView.pollFirst()), view.pollFirst(), "pollFirst");
            case 11 -> assertEquals(optional(modelView.pollLast()), view.pollLast(), "pollLast");
            default -> assertNavigation(key);
        }
    }

    private static OptionalInt optional(@Nullable Integer boxedOrNull) {
        return Stream.ofNullable(boxedOrNull).mapToInt(Integer::intValue).findFirst();
    }

    private boolean isInside(int key) {
        return viewFirst <= key && key <= viewLast;
    }

    private String refusal(int key) {
        if (viewFirst > viewLast) {
            return "element (" + key + ") is outside this view, which is empty";
        }
        return "element (" + key + ") is outside the range [" + viewFirst + ", " + viewLast + "] of this view";
    }

    private void assertAdd(int key) {
        if (isInside(key)) {
            assertEquals(modelView.add(key), view.add(key), "add " + key);
        } else {
            final IllegalArgumentException refused =
                    assertThrows(IllegalArgumentException.class, () -> view.add(key));
            assertEquals(refusal(key), refused.getMessage());
        }
    }

    private void assertAddAll(int[] elements) {
        boolean changed = false;
        for (final int element : elements) {
            if (!isInside(element)) {
                final IllegalArgumentException refused =
                        assertThrows(IllegalArgumentException.class, () -> view.addAll(elements));
                assertEquals(refusal(element), refused.getMessage());
                return;
            }
            changed |= modelView.add(element);
        }
        assertEquals(changed, view.addAll(elements), "addAll");
    }

    private void applyBulkOperation(int choice) {
        final int[] elements = keys(1 + random.nextInt(4));
        if (choice == 14) {
            assertAddAll(elements);
        } else if (choice == 15) {
            assertEquals(modelView.removeAll(boxed(elements)), view.removeAll(elements), "removeAll");
        } else {
            applyRareBulkOperation();
        }
    }

    private void applyRareBulkOperation() {
        final int choice = random.nextInt(8);
        if (choice == 0) {
            final int[] retained = keys(1 + random.nextInt(30));
            assertEquals(modelView.retainAll(boxed(retained)), view.retainAll(retained), "retainAll");
        } else if (choice == 1) {
            modelView.clear();
            view.clear();
        } else {
            assertEquals(modelView.removeIf(value -> Math.floorMod(value, 3) == 0),
                    view.removeIf(value -> Math.floorMod(value, 3) == 0), "removeIf");
        }
    }

    private static Set<Integer> boxed(int[] elements) {
        final Set<Integer> result = new HashSet<>();
        for (final int element : elements) {
            result.add(element);
        }
        return result;
    }

    private void applyRangeOperation(int choice) {
        final int one = key();
        final int other = key();
        final int lower = Math.min(one, other);
        final int upper = Math.max(one, other);
        final List<Integer> ascending = within(modelView, lower, upper);
        final List<Integer> descending = within(modelView.descendingSet(), lower, upper);
        switch (choice) {
            case 17 -> assertArrayEquals(primitive(ascending), view.toArray(lower, upper), "toArray");
            case 18 -> assertArrayEquals(primitive(ascending), view.stream(lower, upper).toArray(), "stream");
            case 19 -> assertForEachRange(lower, upper, ascending);
            case 20 -> assertDescendingArrays(lower, upper, descending);
            case 21 -> assertForEachDescendingRange(lower, upper, descending);
            default -> assertEquals(modelView.removeIf(value -> value >= lower && value <= upper),
                    view.removeRange(lower, upper), "removeRange " + lower + " " + upper);
        }
    }

    private static List<Integer> within(NavigableSet<Integer> elements, int lower, int upper) {
        final List<Integer> result = new ArrayList<>();
        for (final Integer element : elements) {
            if (element >= lower && element <= upper) {
                result.add(element);
            }
        }
        return result;
    }

    private static int[] primitive(Collection<Integer> elements) {
        return elements.stream().mapToInt(Integer::intValue).toArray();
    }

    private void assertForEachRange(int lower, int upper, List<Integer> expected) {
        final List<Integer> seen = new ArrayList<>();
        view.forEach(lower, upper, seen::add);
        assertEquals(expected, seen, "forEach " + lower + " " + upper);
        final List<Integer> prefix = new ArrayList<>();
        final int limit = 2;
        final boolean ranToEnd = view.forEachWhile(lower, upper, value -> {
            prefix.add(value);
            return prefix.size() <= limit;
        });
        assertEquals(expected.size() <= limit, ranToEnd, "forEachWhile result " + lower + " " + upper);
        assertEquals(expected.subList(0, Math.min(expected.size(), limit + 1)), prefix);
    }

    private void assertDescendingArrays(int lower, int upper, List<Integer> expected) {
        assertArrayEquals(primitive(expected), view.toArrayDescending(lower, upper), "toArrayDescending");
        assertArrayEquals(primitive(expected), view.streamDescending(lower, upper).toArray(), "streamDescending");
    }

    private void assertForEachDescendingRange(int lower, int upper, List<Integer> expected) {
        final List<Integer> seen = new ArrayList<>();
        view.forEachDescending(lower, upper, seen::add);
        assertEquals(expected, seen, "forEachDescending " + lower + " " + upper);
        final List<Integer> prefix = new ArrayList<>();
        final int limit = 2;
        final boolean ranToEnd = view.forEachWhileDescending(lower, upper, value -> {
            prefix.add(value);
            return prefix.size() <= limit;
        });
        assertEquals(expected.size() <= limit, ranToEnd, "forEachWhileDescending result " + lower + " " + upper);
        assertEquals(expected.subList(0, Math.min(expected.size(), limit + 1)), prefix);
    }

    private void assertNavigation(int key) {
        assertEquals(optional(modelView.floor(key)), view.findFloor(key), "floor " + key);
        assertEquals(optional(modelView.ceiling(key)), view.findCeiling(key), "ceiling " + key);
        assertEquals(optional(modelView.lower(key)), view.findLower(key), "lower " + key);
        assertEquals(optional(modelView.higher(key)), view.findHigher(key), "higher " + key);
        assertEquals(optional(modelView.floor(key)).orElse(ABSENT), view.floorOrDefault(key, ABSENT));
        assertEquals(optional(modelView.ceiling(key)).orElse(ABSENT), view.ceilingOrDefault(key, ABSENT));
        assertEquals(optional(modelView.lower(key)).orElse(ABSENT), view.lowerOrDefault(key, ABSENT));
        assertEquals(optional(modelView.higher(key)).orElse(ABSENT), view.higherOrDefault(key, ABSENT));
    }

    private static OptionalInt firstOf(Iterator<Integer> iterator) {
        if (iterator.hasNext()) {
            return OptionalInt.of(iterator.next());
        }
        return OptionalInt.empty();
    }

    private void assertSameContent() {
        assertArrayEquals(primitive(model), set.toArray(), "the sets");
        assertArrayEquals(primitive(modelView), view.toArray(), "the views");
        assertEquals(modelView.size(), view.size(), "size");
        assertEquals(modelView.isEmpty(), view.isEmpty(), "isEmpty");
        final OptionalInt first = firstOf(modelView.iterator());
        final OptionalInt last = firstOf(modelView.descendingIterator());
        assertEquals(first, view.findFirst(), "first");
        assertEquals(last, view.findLast(), "last");
        assertEquals(first.orElse(ABSENT), view.firstOrDefault(ABSENT), "firstOrDefault");
        assertEquals(last.orElse(ABSENT), view.lastOrDefault(ABSENT), "lastOrDefault");
        assertEquals(modelView.toString(), view.toString(), "toString");
        assertEquals(modelView.stream().mapToInt(value -> Integer.hashCode(value)).sum(), view.hashCode(), "hashCode");
    }
}
