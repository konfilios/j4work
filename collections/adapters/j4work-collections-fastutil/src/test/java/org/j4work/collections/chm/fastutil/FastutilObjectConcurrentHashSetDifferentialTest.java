package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against fastutil's own {@code ObjectOpenHashSet}: seeded random sequences of every method of the set
 * interface chain, a null element among the arguments of every method, each call made on both sets with the same
 * arguments. A step passes when the results agree (an exception by its class, an unordered result in sorted form) and
 * the sets are then equal both ways with the same hash code, size, elements and text. {@code addOrGet} and
 * {@code get}, which the interface does not have, are compared in a sequence of their own.
 */
class FastutilObjectConcurrentHashSetDifferentialTest {

    private static final int STEPS = 3000;
    private static final int ELEMENT_COUNT = 80;
    private static final int ELEMENT_FIRST_INDEX = 60;
    private static final int COLLECTION_LIMIT = 12;
    private static final int LOOSE_ONE_IN = 8;
    private static final int DIVISOR_RANGE = 3;
    private static final String SENTINEL = "sentinel";
    private static final int EXTRA_LENGTH = 3;
    private static final int TARGET_KINDS = 4;
    private static final Object FOREIGN = new StringBuilder("foreign");

    private final Map<String, BiFunction<Random, ObjectSet<@Nullable String>, Object>> actions =
            new LinkedHashMap<>();

    FastutilObjectConcurrentHashSetDifferentialTest() {
        registerSingleElementMethods();
        registerBulkMethods();
        registerArrayMethods();
        registerTraversals();
        registerObjectMethods();
    }

    private static String element(Random random) {
        return Int2ObjectEntryData.valueAt(ELEMENT_FIRST_INDEX + random.nextInt(ELEMENT_COUNT));
    }

    @Nullable
    private static String nullableElement(Random random) {
        return random.nextInt(LOOSE_ONE_IN) == 0 ? null : element(random);
    }

    @Nullable
    private static Object looseElement(Random random) {
        final int dice = random.nextInt(LOOSE_ONE_IN);
        if (dice == 0) {
            return null;
        }
        return dice == 1 ? FOREIGN : element(random);
    }

    private static List<@Nullable String> nullableCollection(Random random) {
        final List<@Nullable String> elements = new ArrayList<>();
        final int length = random.nextInt(COLLECTION_LIMIT);
        for (int index = 0; index < length; index++) {
            elements.add(nullableElement(random));
        }
        return elements;
    }

    private static ObjectArrayList<@Nullable String> fastutilCollection(Random random) {
        return new ObjectArrayList<>(nullableCollection(random));
    }

    private static List<@Nullable Object> looseCollection(Random random) {
        final List<@Nullable Object> elements = new ArrayList<>();
        final int length = random.nextInt(COLLECTION_LIMIT);
        for (int index = 0; index < length; index++) {
            elements.add(looseElement(random));
        }
        return elements;
    }

    private static Predicate<@Nullable String> filter(Random random) {
        final int divisor = 2 + random.nextInt(DIVISOR_RANGE);
        return element -> element == null || element.hashCode() % divisor == 0;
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

    private static List<String> sorted(Iterable<?> elements) {
        final List<String> texts = texts(elements);
        Collections.sort(texts);
        return texts;
    }

    /**
     * Describes an array, given as a list, that holds {@code size} elements in no particular order at its start: its
     * length, the elements in sorted form, and what follows them, which the method that filled the array must have
     * left alone.
     */
    private static List<Object> describe(List<?> array, int size) {
        final int filled = Math.min(size, array.size());
        return List.of(array.size(), sorted(array.subList(0, filled)), texts(array.subList(filled, array.size())));
    }

    private static List<String> texts(Iterable<?> elements) {
        final List<String> texts = new ArrayList<>();
        for (final Object element : elements) {
            texts.add(String.valueOf(element));
        }
        return texts;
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
        actions.put("add", (random, set) -> set.add(nullableElement(random)));
        actions.put("add again", (random, set) -> set.add(element(random)));
        actions.put("contains", (random, set) -> set.contains(looseElement(random)));
        actions.put("remove", (random, set) -> set.remove(looseElement(random)));
        actions.put("size", (random, set) -> set.size());
        actions.put("isEmpty", (random, set) -> set.isEmpty());
        actions.put("clear", (random, set) -> {
            set.clear();
            return "cleared";
        });
    }

    private void registerBulkMethods() {
        actions.put("addAll", (random, set) -> set.addAll(nullableCollection(random)));
        actions.put("addAllFastutil", (random, set) -> set.addAll(fastutilCollection(random)));
        actions.put("containsAll", (random, set) -> set.containsAll(nullableCollection(random)));
        actions.put("containsAllLoose", (random, set) -> set.containsAll(looseCollection(random)));
        actions.put("containsAllFastutil", (random, set) -> set.containsAll(fastutilCollection(random)));
        actions.put("removeAll", (random, set) -> set.removeAll(nullableCollection(random)));
        actions.put("removeAllLoose", (random, set) -> set.removeAll(looseCollection(random)));
        actions.put("removeAllFastutil", (random, set) -> set.removeAll(fastutilCollection(random)));
        actions.put("retainAll", (random, set) -> set.retainAll(nullableCollection(random)));
        actions.put("retainAllLoose", (random, set) -> set.retainAll(looseCollection(random)));
        actions.put("retainAllFastutil", (random, set) -> set.retainAll(fastutilCollection(random)));
        actions.put("removeIf", (random, set) -> set.removeIf(filter(random)));
    }

    private void registerArrayMethods() {
        actions.put("toArray", (random, set) -> describe(Arrays.asList(set.toArray()), set.size()));
        actions.put("toArrayGeneric", (random, set) -> {
            final int size = set.size();
            final @Nullable String[] target = target(random.nextInt(TARGET_KINDS), size);
            final @Nullable String[] result = set.toArray(target);
            return List.of(result == target, describe(Arrays.asList(result), size));
        });
        actions.put("toArrayOfAFunction", (random, set) -> {
            final @Nullable String[] result = set.toArray(String[]::new);
            return describe(Arrays.asList(result), set.size());
        });
    }

    @Nullable
    private static String[] target(int kind, int size) {
        final @Nullable String[] target = new String[targetLength(kind, size)];
        Arrays.fill(target, SENTINEL);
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
            final List<@Nullable String> seen = new ArrayList<>();
            final Consumer<@Nullable String> consumer = given -> seen.add(given);
            set.forEach(consumer);
            return sorted(seen);
        });
        actions.put("iterator", (random, set) -> {
            final List<@Nullable String> seen = new ArrayList<>();
            final ObjectIterator<String> iterator = set.iterator();
            while (iterator.hasNext()) {
                seen.add(iterator.next());
            }
            return sorted(seen);
        });
        actions.put("iteratorRemove", (random, set) -> {
            final Predicate<@Nullable String> filter = filter(random);
            final ObjectIterator<String> iterator = set.iterator();
            int removed = 0;
            while (iterator.hasNext()) {
                if (filter.test(iterator.next())) {
                    iterator.remove();
                    removed++;
                }
            }
            return removed;
        });
        actions.put("spliterator", (random, set) -> {
            final List<@Nullable String> seen = new ArrayList<>();
            final Consumer<@Nullable String> consumer = given -> seen.add(given);
            set.spliterator().forEachRemaining(consumer);
            return sorted(seen);
        });
        actions.put("stream", (random, set) -> sorted(set.stream().toList()));
    }

    private void registerObjectMethods() {
        actions.put("hashCode", (random, set) -> set.hashCode());
        actions.put("toString", (random, set) -> sortedTokens(set.toString()));
        actions.put("equalsHashSet", (random, set) -> {
            final Set<@Nullable String> other = new HashSet<>(set);
            vary(random, other);
            return set.equals(other);
        });
        actions.put("equalsFastutilSet", (random, set) -> {
            final Set<@Nullable String> other = new ObjectOpenHashSet<>(set);
            vary(random, other);
            return set.equals(other);
        });
        actions.put("equalsForeign", (random, set) -> set.equals(FOREIGN));
        actions.put("equalsAnElement", (random, set) -> set.equals(nullableElement(random)));
    }

    /**
     * Leaves the set as it is, or removes an element from it, or adds one, or both, by the dice of the step.
     */
    private static void vary(Random random, Set<@Nullable String> other) {
        final int dice = random.nextInt(TARGET_KINDS);
        if (dice == 1 || dice == 3) {
            other.remove(nullableElement(random));
        }
        if (dice >= 2) {
            other.add(nullableElement(random));
        }
    }

    private static void assertSameState(FastutilObjectConcurrentHashSet<@Nullable String> adapter,
            ObjectOpenHashSet<@Nullable String> reference, String message) {
        assertEquals(reference, adapter, message);
        assertEquals(adapter, reference, message);
        assertEquals(reference.hashCode(), adapter.hashCode(), message);
        assertEquals(reference.size(), adapter.size(), message);
        assertEquals(sorted(reference), sorted(adapter), message);
        assertEquals(sortedTokens(reference.toString()), sortedTokens(adapter.toString()), message);
    }

    private void compare(long seed) {
        final Random master = new Random(seed);
        final FastutilObjectConcurrentHashSet<@Nullable String> adapter = new FastutilObjectConcurrentHashSet<>();
        final ObjectOpenHashSet<@Nullable String> reference = new ObjectOpenHashSet<>();
        final List<Map.Entry<String, BiFunction<Random, ObjectSet<@Nullable String>, Object>>> chosen =
                new ArrayList<>(actions.entrySet());
        for (int step = 0; step < STEPS; step++) {
            final long stepSeed = master.nextLong();
            final Map.Entry<String, BiFunction<Random, ObjectSet<@Nullable String>, Object>> entry =
                    chosen.get(master.nextInt(chosen.size()));
            final BiFunction<Random, ObjectSet<@Nullable String>, Object> action = entry.getValue();
            assertEquals(attempt(() -> action.apply(new Random(stepSeed), reference)),
                    attempt(() -> action.apply(new Random(stepSeed), adapter)),
                    "step " + step + " " + entry.getKey() + " with the seed " + seed);
            assertSameState(adapter, reference, "after step " + step + " with the seed " + seed);
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L, 3L, 4L})
    void everyMethodAgreesWithFastutil(long seed) {
        compare(seed);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 2L})
    void addOrGetAndGetAgreeWithFastutil(long seed) {
        final Random random = new Random(seed);
        final FastutilObjectConcurrentHashSet<@Nullable String> adapter = new FastutilObjectConcurrentHashSet<>();
        final ObjectOpenHashSet<@Nullable String> reference = new ObjectOpenHashSet<>();
        for (int step = 0; step < STEPS; step++) {
            final String message = "step " + step + " with the seed " + seed;
            final @Nullable String added = nullableElement(random);
            assertEquals(reference.addOrGet(added), adapter.addOrGet(added), message);
            final @Nullable Object asked = looseElement(random);
            assertEquals(attempt(() -> reference.get(asked)), attempt(() -> adapter.get(asked)), message);
            if (random.nextInt(LOOSE_ONE_IN) == 0) {
                final @Nullable String removed = nullableElement(random);
                assertEquals(reference.remove(removed), adapter.remove(removed), message);
            }
            assertSameState(adapter, reference, message);
        }
    }

    @Test
    void aSetThatHoldsItselfPrintsAndHashesAsFastutilDoes() {
        final FastutilObjectConcurrentHashSet<Object> adapter = new FastutilObjectConcurrentHashSet<>();
        final ObjectOpenHashSet<Object> reference = new ObjectOpenHashSet<>();
        for (final Set<Object> each : List.of(adapter, reference)) {
            each.add("a");
            each.add("b");
            each.add(each);
        }
        assertEquals(reference.hashCode(), adapter.hashCode());
        assertEquals(sortedTokens(reference.toString()), sortedTokens(adapter.toString()));
        assertTrue(adapter.toString().contains("(this collection)"));
    }
}
