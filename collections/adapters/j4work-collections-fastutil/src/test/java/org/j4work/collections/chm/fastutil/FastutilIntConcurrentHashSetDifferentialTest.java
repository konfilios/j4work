// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against fastutil's own {@code IntOpenHashSet}: seeded random sequences of every method of the set
 * interface chain, the boxed methods with a null and a foreign argument among them, each call made on both sets with
 * the same arguments. A step passes when the results agree (an exception by its class, an unordered result in sorted
 * form) and the sets are then equal both ways with the same hash code, size, elements and text.
 */
class FastutilIntConcurrentHashSetDifferentialTest {

    private static final int STEPS = 3000;
    private static final int ELEMENT_COUNT = 80;
    private static final int ELEMENT_FIRST_INDEX = 60;
    private static final int COLLECTION_LIMIT = 12;
    private static final int LOOSE_ONE_IN = 8;
    private static final int DIVISOR_RANGE = 3;
    private static final int SENTINEL = 7;
    private static final int EXTRA_LENGTH = 3;
    private static final int TARGET_KINDS = 4;
    private static final Object FOREIGN = new StringBuilder("foreign");
    @Nullable
    private static final Integer NULL_ELEMENT = null;

    private final Map<String, BiFunction<Random, IntSet, Object>> actions = new LinkedHashMap<>();

    FastutilIntConcurrentHashSetDifferentialTest() {
        registerSingleElementMethods();
        registerBulkMethods();
        registerArrayMethods();
        registerTraversals();
        registerObjectMethods();
    }

    private static int element(Random random) {
        return Int2ObjectEntryData.keyAt(ELEMENT_FIRST_INDEX + random.nextInt(ELEMENT_COUNT));
    }

    private static Integer boxedElement(Random random) {
        return Integer.valueOf(element(random));
    }

    @Nullable
    private static Integer nullableBoxedElement(Random random) {
        return random.nextInt(LOOSE_ONE_IN) == 0 ? NULL_ELEMENT : boxedElement(random);
    }

    @Nullable
    private static Object looseElement(Random random) {
        final int dice = random.nextInt(LOOSE_ONE_IN);
        if (dice == 0) {
            return null;
        }
        return dice == 1 ? FOREIGN : boxedElement(random);
    }

    private static IntArrayList typedCollection(Random random) {
        final IntArrayList elements = new IntArrayList();
        final int length = random.nextInt(COLLECTION_LIMIT);
        for (int index = 0; index < length; index++) {
            elements.add(element(random));
        }
        return elements;
    }

    private static List<Integer> boxedCollection(Random random) {
        final List<Integer> elements = new ArrayList<>();
        final int length = random.nextInt(COLLECTION_LIMIT);
        for (int index = 0; index < length; index++) {
            elements.add(boxedElement(random));
        }
        return elements;
    }

    private static List<@Nullable Object> looseCollection(Random random) {
        final List<@Nullable Object> elements = new ArrayList<>();
        final int length = random.nextInt(COLLECTION_LIMIT);
        for (int index = 0; index < length; index++) {
            elements.add(looseElement(random));
        }
        return elements;
    }

    private static IntPredicate filter(Random random) {
        final int divisor = 2 + random.nextInt(DIVISOR_RANGE);
        return element -> element % divisor == 0;
    }

    /**
     * The result of a call, or the class of the exception it threw, so that two sets are compared by either.
     */
    private static Object attempt(Supplier<Object> call) {
        try {
            return call.get();
        } catch (RuntimeException thrown) {
            return thrown.getClass();
        }
    }

    private static List<Integer> sorted(List<Integer> elements) {
        Collections.sort(elements);
        return elements;
    }

    private static Object[] boxed(int[] elements) {
        final Object[] boxed = new Object[elements.length];
        for (int index = 0; index < elements.length; index++) {
            boxed[index] = Integer.valueOf(elements[index]);
        }
        return boxed;
    }

    /**
     * Describes an array that holds {@code size} elements in no particular order at its start: its length, the
     * elements in sorted form, and what follows them, which the method that filled the array must have left alone.
     */
    private static List<Object> describe(Object[] array, int size) {
        final int filled = Math.min(size, array.length);
        final Object[] prefix = Arrays.copyOfRange(array, 0, filled);
        final Comparator<Object> byText = Comparator.comparing(given -> String.valueOf(given));
        Arrays.sort(prefix, byText);
        final Object[] tail = Arrays.copyOfRange(array, filled, array.length);
        return List.of(array.length, Arrays.asList(prefix), Arrays.asList(tail));
    }

    private static List<String> sortedTokens(String text) {
        final String inner = text.substring(1, text.length() - 1);
        final List<String> tokens = new ArrayList<>();
        if (!inner.isEmpty()) {
            tokens.addAll(Arrays.asList(inner.split(", ")));
        }
        Collections.sort(tokens);
        return List.of(text.substring(0, 1), text.substring(text.length() - 1), tokens.toString());
    }

    private void registerSingleElementMethods() {
        actions.put("add", (random, set) -> set.add(element(random)));
        actions.put("add again", (random, set) -> set.add(element(random)));
        actions.put("contains", (random, set) -> set.contains(element(random)));
        actions.put("remove", (random, set) -> set.remove(element(random)));
        actions.put("rem", (random, set) -> set.rem(element(random)));
        actions.put("size", (random, set) -> set.size());
        actions.put("isEmpty", (random, set) -> set.isEmpty());
        actions.put("boxedAdd", (random, set) -> attempt(() -> set.add(nullableBoxedElement(random))));
        actions.put("boxedContains", (random, set) -> attempt(() -> set.contains(looseElement(random))));
        actions.put("boxedRemove", (random, set) -> attempt(() -> set.remove(looseElement(random))));
        actions.put("clear", (random, set) -> {
            set.clear();
            return "cleared";
        });
    }

    private void registerBulkMethods() {
        actions.put("addAllTyped", (random, set) -> set.addAll(typedCollection(random)));
        actions.put("addAllBoxed", (random, set) -> set.addAll(boxedCollection(random)));
        actions.put("containsAllTyped", (random, set) -> set.containsAll(typedCollection(random)));
        actions.put("containsAllBoxed", (random, set) -> set.containsAll(boxedCollection(random)));
        actions.put("containsAllLoose", (random, set) -> attempt(() -> set.containsAll(looseCollection(random))));
        actions.put("removeAllTyped", (random, set) -> set.removeAll(typedCollection(random)));
        actions.put("removeAllBoxed", (random, set) -> set.removeAll(boxedCollection(random)));
        actions.put("removeAllLoose", (random, set) -> attempt(() -> set.removeAll(looseCollection(random))));
        actions.put("retainAllTyped", (random, set) -> set.retainAll(typedCollection(random)));
        actions.put("retainAllBoxed", (random, set) -> set.retainAll(boxedCollection(random)));
        actions.put("retainAllLoose", (random, set) -> attempt(() -> set.retainAll(looseCollection(random))));
        actions.put("removeIf", (random, set) -> {
            final IntPredicate filter = filter(random);
            return set.removeIf(filter);
        });
        actions.put("removeIfBoxed", (random, set) -> {
            final IntPredicate filter = filter(random);
            final Predicate<Integer> boxedFilter = given -> filter.test(given);
            return set.removeIf(boxedFilter);
        });
    }

    private void registerArrayMethods() {
        actions.put("toIntArray", (random, set) -> {
            final int[] elements = set.toIntArray();
            return describe(boxed(elements), elements.length);
        });
        actions.put("toArrayTyped", (random, set) -> {
            final int size = set.size();
            final int[] target = typedTarget(random.nextInt(TARGET_KINDS), size);
            final int[] result = set.toArray(target);
            return List.of(result == target, describe(boxed(result), size));
        });
        actions.put("toArrayNull", (random, set) -> {
            final int[] result = set.toArray((int[]) null);
            return describe(boxed(result), set.size());
        });
        actions.put("toArray", (random, set) -> describe(set.toArray(), set.size()));
        actions.put("toArrayGeneric", (random, set) -> {
            final int size = set.size();
            final Integer[] target = boxedTarget(random.nextInt(TARGET_KINDS), size);
            final Integer[] result = set.toArray(target);
            return List.of(result == target, describe(result, size));
        });
    }

    private static int[] typedTarget(int kind, int size) {
        final int[] target = new int[targetLength(kind, size)];
        Arrays.fill(target, SENTINEL);
        return target;
    }

    private static Integer[] boxedTarget(int kind, int size) {
        final Integer[] target = new Integer[targetLength(kind, size)];
        Arrays.fill(target, Integer.valueOf(SENTINEL));
        return target;
    }

    private static int targetLength(int kind, int size) {
        if (kind == 0) {
            return 0;
        }
        return kind == 1 ? size : size + EXTRA_LENGTH;
    }

    private void registerTraversals() {
        actions.put("forEach", (random, set) -> {
            final List<Integer> seen = new ArrayList<>();
            final IntConsumer consumer = given -> seen.add(given);
            set.forEach(consumer);
            return sorted(seen);
        });
        actions.put("iterator", (random, set) -> {
            final List<Integer> seen = new ArrayList<>();
            final IntIterator iterator = set.iterator();
            while (iterator.hasNext()) {
                seen.add(iterator.nextInt());
            }
            return sorted(seen);
        });
        actions.put("iteratorRemove", (random, set) -> {
            final IntPredicate filter = filter(random);
            final IntIterator iterator = set.iterator();
            int removed = 0;
            while (iterator.hasNext()) {
                if (filter.test(iterator.nextInt())) {
                    iterator.remove();
                    removed++;
                }
            }
            return removed;
        });
        actions.put("spliterator", (random, set) -> {
            final List<Integer> seen = new ArrayList<>();
            final IntConsumer consumer = given -> seen.add(given);
            set.spliterator().forEachRemaining(consumer);
            return sorted(seen);
        });
        actions.put("stream", (random, set) -> set.intStream().boxed().sorted().toList());
    }

    private void registerObjectMethods() {
        actions.put("hashCode", (random, set) -> set.hashCode());
        actions.put("toString", (random, set) -> sortedTokens(set.toString()));
        actions.put("equalsBoxedSet", (random, set) -> {
            final Set<Integer> other = new HashSet<>(set);
            vary(random, other);
            return set.equals(other);
        });
        actions.put("equalsTypedSet", (random, set) -> {
            final Set<Integer> other = new IntOpenHashSet(set);
            vary(random, other);
            return set.equals(other);
        });
        actions.put("equalsForeign", (random, set) -> set.equals(FOREIGN));
        actions.put("equalsBoxedOrNull", (random, set) -> set.equals(nullableBoxedElement(random)));
    }

    /**
     * Leaves the set as it is, or removes an element from it, or adds one, or both, by the dice of the step.
     */
    private static void vary(Random random, Set<Integer> other) {
        final int dice = random.nextInt(TARGET_KINDS);
        if (dice == 1 || dice == 3) {
            other.remove(boxedElement(random));
        }
        if (dice >= 2) {
            other.add(boxedElement(random));
        }
    }

    private static void assertSameState(FastutilIntConcurrentHashSet adapter, IntOpenHashSet reference,
            String message) {
        assertEquals(reference, adapter, message);
        assertEquals(adapter, reference, message);
        assertEquals(reference.hashCode(), adapter.hashCode(), message);
        assertEquals(reference.size(), adapter.size(), message);
        assertEquals(sorted(new ArrayList<>(reference)), sorted(new ArrayList<>(adapter)), message);
        assertEquals(sortedTokens(reference.toString()), sortedTokens(adapter.toString()), message);
    }

    private void compare(long seed) {
        final Random master = new Random(seed);
        final FastutilIntConcurrentHashSet adapter = new FastutilIntConcurrentHashSet();
        final IntOpenHashSet reference = new IntOpenHashSet();
        final List<Map.Entry<String, BiFunction<Random, IntSet, Object>>> chosen =
                new ArrayList<>(actions.entrySet());
        for (int step = 0; step < STEPS; step++) {
            final long stepSeed = master.nextLong();
            final Map.Entry<String, BiFunction<Random, IntSet, Object>> entry =
                    chosen.get(master.nextInt(chosen.size()));
            final BiFunction<Random, IntSet, Object> action = entry.getValue();
            assertEquals(action.apply(new Random(stepSeed), reference), action.apply(new Random(stepSeed), adapter),
                    "step " + step + " " + entry.getKey() + " with the seed " + seed);
            assertSameState(adapter, reference, "after step " + step + " with the seed " + seed);
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L, 3L, 4L})
    void everyMethodAgreesWithFastutil(long seed) {
        compare(seed);
    }
}
