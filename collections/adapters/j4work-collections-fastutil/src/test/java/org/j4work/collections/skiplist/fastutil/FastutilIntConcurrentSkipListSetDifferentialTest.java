// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The adapter against fastutil's own {@code IntRBTreeSet}: seeded random sequences of every method of the sorted
 * set interface chain, the boxed methods among them, each call made on both sets with the same arguments, on the whole
 * set, on views and on views of views. A step passes when the results agree (an exception by its class) and both the
 * whole sets and the two targets are then equal, in order.
 */
class FastutilIntConcurrentSkipListSetDifferentialTest {

    private static final int SEEDS = 20;
    private static final int STEPS = 500;
    private static final int COLLECTION_LIMIT = 6;
    private static final int LOOSE_ONE_IN = 8;
    private static final int DIVISOR_RANGE = 3;
    private static final int TARGET_KINDS = 4;
    private static final int EXTRA_LENGTH = 3;
    private static final int SENTINEL = 7;
    private static final Object FOREIGN = new StringBuilder("foreign");
    @Nullable
    private static final Integer NULL_ELEMENT = null;

    private final Map<String, BiFunction<Random, IntSortedSet, Object>> actions = new LinkedHashMap<>();

    FastutilIntConcurrentSkipListSetDifferentialTest() {
        registerSingleElementMethods();
        registerBulkMethods();
        registerArrayMethods();
        registerTraversals();
        registerSortedMethods();
        registerObjectMethods();
    }

    private static int element(Random random) {
        return IntSortedSetData.value(random);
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
        return new ArrayList<>(typedCollection(random));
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

    private void registerSingleElementMethods() {
        actions.put("add", (random, set) -> set.add(element(random)));
        actions.put("add again", (random, set) -> set.add(element(random)));
        actions.put("add once more", (random, set) -> set.add(element(random)));
        actions.put("contains", (random, set) -> set.contains(element(random)));
        actions.put("remove", (random, set) -> set.remove(element(random)));
        actions.put("rem", (random, set) -> set.rem(element(random)));
        actions.put("size", (random, set) -> set.size());
        actions.put("isEmpty", (random, set) -> set.isEmpty());
        actions.put("boxedAdd", (random, set) -> set.add(nullableBoxedElement(random)));
        actions.put("boxedContains", (random, set) -> set.contains(looseElement(random)));
        actions.put("boxedRemove", (random, set) -> set.remove(looseElement(random)));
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
        actions.put("containsAllLoose", (random, set) -> set.containsAll(looseCollection(random)));
        actions.put("removeAllTyped", (random, set) -> set.removeAll(typedCollection(random)));
        actions.put("removeAllBoxed", (random, set) -> set.removeAll(boxedCollection(random)));
        actions.put("removeAllLoose", (random, set) -> set.removeAll(looseCollection(random)));
        actions.put("retainAllTyped", (random, set) -> set.retainAll(typedCollection(random)));
        actions.put("retainAllBoxed", (random, set) -> set.retainAll(boxedCollection(random)));
        actions.put("retainAllLoose", (random, set) -> set.retainAll(looseCollection(random)));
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
        actions.put("toIntArray", (random, set) -> boxed(set.toIntArray()));
        actions.put("toArrayTyped", (random, set) -> {
            final int[] target = new int[targetLength(random.nextInt(TARGET_KINDS), set.size())];
            Arrays.fill(target, SENTINEL);
            final int[] result = set.toArray(target);
            return List.of(result == target, boxed(result));
        });
        actions.put("toArrayNull", (random, set) -> boxed(set.toArray((int[]) null)));
        actions.put("toArray", (random, set) -> Arrays.asList(set.toArray()));
        actions.put("toArrayGeneric", (random, set) -> {
            final Integer[] target = new Integer[targetLength(random.nextInt(TARGET_KINDS), set.size())];
            Arrays.fill(target, Integer.valueOf(SENTINEL));
            final Integer[] result = set.toArray(target);
            return List.of(result == target, Arrays.asList(result).toString());
        });
    }

    private static List<Integer> boxed(int[] elements) {
        final List<Integer> boxed = new ArrayList<>();
        for (final int element : elements) {
            boxed.add(Integer.valueOf(element));
        }
        return boxed;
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
            return seen;
        });
        actions.put("iteratorFrom", (random, set) -> {
            final int from = element(random);
            final IntBidirectionalIterator forward = set.iterator(from);
            final List<Integer> seen = IntSortedSetData.drain(forward);
            while (forward.hasPrevious()) {
                seen.add(forward.previousInt());
            }
            final IntBidirectionalIterator backward = set.iterator(from);
            while (backward.hasPrevious()) {
                seen.add(backward.previousInt());
            }
            return seen;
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
            return seen;
        });
        actions.put("stream", (random, set) -> set.intStream().boxed().toList());
        actions.put("boxedStream", (random, set) -> set.stream().toList());
    }

    private void registerSortedMethods() {
        actions.put("comparator", (random, set) -> String.valueOf(set.comparator()));
        actions.put("firstInt", (random, set) -> set.firstInt());
        actions.put("lastInt", (random, set) -> set.lastInt());
        actions.put("first", (random, set) -> set.first());
        actions.put("last", (random, set) -> set.last());
        actions.put("subSet", (random, set) -> describe(set.subSet(element(random), element(random))));
        actions.put("headSet", (random, set) -> describe(set.headSet(element(random))));
        actions.put("tailSet", (random, set) -> describe(set.tailSet(element(random))));
        actions.put("boxedSubSet", (random, set) -> describe(set.subSet(boxedElement(random), boxedElement(random))));
        actions.put("boxedHeadSet", (random, set) -> describe(set.headSet(boxedElement(random))));
        actions.put("boxedTailSet", (random, set) -> describe(set.tailSet(boxedElement(random))));
        actions.put("headOfSubSet", (random, set) -> describe(
                set.subSet(element(random), element(random)).headSet(element(random))));
        actions.put("subSetOfTailSet", (random, set) -> describe(
                set.tailSet(element(random)).subSet(element(random), element(random))));
        actions.put("tailOfHeadSet", (random, set) -> describe(
                set.headSet(element(random)).tailSet(element(random))));
    }

    private static List<Object> describe(IntSortedSet view) {
        return List.of(IntSortedSetData.contents(view), view.size(), view.isEmpty(), view.hashCode(),
                view.toString(), IntSortedSetData.attempt(() -> view.firstInt()),
                IntSortedSetData.attempt(() -> view.lastInt()));
    }

    private void registerObjectMethods() {
        actions.put("hashCode", (random, set) -> set.hashCode());
        actions.put("toString", (random, set) -> set.toString());
        actions.put("equalsBoxedSet", (random, set) -> {
            final Set<Integer> other = new HashSet<>(set);
            vary(random, other);
            return set.equals(other);
        });
        actions.put("equalsTypedSet", (random, set) -> {
            final Set<Integer> other = new IntRBTreeSet(set.iterator());
            vary(random, other);
            return set.equals(other);
        });
        actions.put("equalsForeign", (random, set) -> set.equals(FOREIGN));
    }

    private static void vary(Random random, Set<Integer> other) {
        final int dice = random.nextInt(TARGET_KINDS);
        if (dice == 1 || dice == 3) {
            other.remove(boxedElement(random));
        }
        if (dice >= 2) {
            other.add(boxedElement(random));
        }
    }

    private void compare(String scope) {
        for (int seed = 0; seed < SEEDS; seed++) {
            compare(scope, seed);
        }
    }

    private void compare(String scope, int seed) {
        final Random master = new Random(seed);
        final int[] start = IntSortedSetData.someValues(master);
        final FastutilIntConcurrentSkipListSet adapter = new FastutilIntConcurrentSkipListSet(start);
        final IntRBTreeSet reference = new IntRBTreeSet(start);
        final IntSortedSet target = IntSortedSetData.scope(scope).apply(adapter);
        final IntSortedSet expected = IntSortedSetData.scope(scope).apply(reference);
        final List<String> names = new ArrayList<>(actions.keySet());
        for (int step = 0; step < STEPS; step++) {
            final String name = names.get(master.nextInt(names.size()));
            final long stepSeed = master.nextLong();
            final String message = scope + ", seed " + seed + ", step " + step + ", " + name;
            assertEquals(apply(name, stepSeed, expected), apply(name, stepSeed, target), message);
            assertEquals(IntSortedSetData.contents(reference), IntSortedSetData.contents(adapter), message);
            assertEquals(IntSortedSetData.contents(expected), IntSortedSetData.contents(target), message);
            assertEquals(expected.size(), target.size(), message);
        }
    }

    private Object apply(String name, long stepSeed, IntSortedSet set) {
        final BiFunction<Random, IntSortedSet, Object> action = actions.get(name);
        if (action == null) {
            throw new IllegalArgumentException("name must be that of an action, but was " + name);
        }
        return IntSortedSetData.attempt(() -> action.apply(new Random(stepSeed), set));
    }

    @Test
    void theWholeSetAgrees() {
        compare("whole set");
    }

    @Test
    void aSubSetAgrees() {
        compare("sub set");
    }

    @Test
    void aHeadSetAgrees() {
        compare("head set");
    }

    @Test
    void aTailSetAgrees() {
        compare("tail set");
    }

    @Test
    void aViewOfAViewAgrees() {
        compare("view of a view");
        compare("view of a tail view");
    }

    @Test
    void theViewsAtTheEndsOfTheTypeAgree() {
        compare("tail from the largest");
        compare("head below the smallest");
    }

    @Test
    void anEmptyViewAgrees() {
        compare("empty sub set");
    }
}
