// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongRBTreeSet;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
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
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The adapter against fastutil's own {@code LongRBTreeSet}: seeded random sequences of every method of the sorted
 * set interface chain, the boxed methods among them, each call made on both sets with the same arguments, on the whole
 * set, on views and on views of views. A step passes when the results agree (an exception by its class) and both the
 * whole sets and the two targets are then equal, in order.
 */
class FastutilLongConcurrentSkipListSetDifferentialTest {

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
    private static final Long NULL_ELEMENT = null;

    private final Map<String, BiFunction<Random, LongSortedSet, Object>> actions = new LinkedHashMap<>();

    FastutilLongConcurrentSkipListSetDifferentialTest() {
        registerSingleElementMethods();
        registerBulkMethods();
        registerArrayMethods();
        registerTraversals();
        registerSortedMethods();
        registerObjectMethods();
    }

    private static long element(Random random) {
        return LongSortedSetData.value(random);
    }

    private static Long boxedElement(Random random) {
        return Long.valueOf(element(random));
    }

    @Nullable
    private static Long nullableBoxedElement(Random random) {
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

    private static LongArrayList typedCollection(Random random) {
        final LongArrayList elements = new LongArrayList();
        final int length = random.nextInt(COLLECTION_LIMIT);
        for (int index = 0; index < length; index++) {
            elements.add(element(random));
        }
        return elements;
    }

    private static List<Long> boxedCollection(Random random) {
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

    private static LongPredicate filter(Random random) {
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
            final LongPredicate filter = filter(random);
            return set.removeIf(filter);
        });
        actions.put("removeIfBoxed", (random, set) -> {
            final LongPredicate filter = filter(random);
            final Predicate<Long> boxedFilter = given -> filter.test(given);
            return set.removeIf(boxedFilter);
        });
    }

    private void registerArrayMethods() {
        actions.put("toLongArray", (random, set) -> boxed(set.toLongArray()));
        actions.put("toArrayTyped", (random, set) -> {
            final long[] target = new long[targetLength(random.nextInt(TARGET_KINDS), set.size())];
            Arrays.fill(target, SENTINEL);
            final long[] result = set.toArray(target);
            return List.of(result == target, boxed(result));
        });
        actions.put("toArrayNull", (random, set) -> boxed(set.toArray((long[]) null)));
        actions.put("toArray", (random, set) -> Arrays.asList(set.toArray()));
        actions.put("toArrayGeneric", (random, set) -> {
            final Long[] target = new Long[targetLength(random.nextInt(TARGET_KINDS), set.size())];
            Arrays.fill(target, Long.valueOf(SENTINEL));
            final Long[] result = set.toArray(target);
            return List.of(result == target, Arrays.asList(result).toString());
        });
    }

    private static List<Long> boxed(long[] elements) {
        final List<Long> boxed = new ArrayList<>();
        for (final long element : elements) {
            boxed.add(Long.valueOf(element));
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
            final List<Long> seen = new ArrayList<>();
            final LongConsumer consumer = given -> seen.add(given);
            set.forEach(consumer);
            return seen;
        });
        actions.put("iteratorFrom", (random, set) -> {
            final long from = element(random);
            final LongBidirectionalIterator forward = set.iterator(from);
            final List<Long> seen = LongSortedSetData.drain(forward);
            while (forward.hasPrevious()) {
                seen.add(forward.previousLong());
            }
            final LongBidirectionalIterator backward = set.iterator(from);
            while (backward.hasPrevious()) {
                seen.add(backward.previousLong());
            }
            return seen;
        });
        actions.put("iteratorRemove", (random, set) -> {
            final LongPredicate filter = filter(random);
            final LongIterator iterator = set.iterator();
            int removed = 0;
            while (iterator.hasNext()) {
                if (filter.test(iterator.nextLong())) {
                    iterator.remove();
                    removed++;
                }
            }
            return removed;
        });
        actions.put("spliterator", (random, set) -> {
            final List<Long> seen = new ArrayList<>();
            final LongConsumer consumer = given -> seen.add(given);
            set.spliterator().forEachRemaining(consumer);
            return seen;
        });
        actions.put("stream", (random, set) -> set.longStream().boxed().toList());
        actions.put("boxedStream", (random, set) -> set.stream().toList());
    }

    private void registerSortedMethods() {
        actions.put("comparator", (random, set) -> String.valueOf(set.comparator()));
        actions.put("firstLong", (random, set) -> set.firstLong());
        actions.put("lastLong", (random, set) -> set.lastLong());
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

    private static List<Object> describe(LongSortedSet view) {
        return List.of(LongSortedSetData.contents(view), view.size(), view.isEmpty(), view.hashCode(),
                view.toString(), LongSortedSetData.attempt(() -> view.firstLong()),
                LongSortedSetData.attempt(() -> view.lastLong()));
    }

    private void registerObjectMethods() {
        actions.put("hashCode", (random, set) -> set.hashCode());
        actions.put("toString", (random, set) -> set.toString());
        actions.put("equalsBoxedSet", (random, set) -> {
            final Set<Long> other = new HashSet<>(set);
            vary(random, other);
            return set.equals(other);
        });
        actions.put("equalsTypedSet", (random, set) -> {
            final Set<Long> other = new LongRBTreeSet(set.iterator());
            vary(random, other);
            return set.equals(other);
        });
        actions.put("equalsForeign", (random, set) -> set.equals(FOREIGN));
    }

    private static void vary(Random random, Set<Long> other) {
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
        final long[] start = LongSortedSetData.someValues(master);
        final FastutilLongConcurrentSkipListSet adapter = new FastutilLongConcurrentSkipListSet(start);
        final LongRBTreeSet reference = new LongRBTreeSet(start);
        final LongSortedSet target = LongSortedSetData.scope(scope).apply(adapter);
        final LongSortedSet expected = LongSortedSetData.scope(scope).apply(reference);
        final List<String> names = new ArrayList<>(actions.keySet());
        for (int step = 0; step < STEPS; step++) {
            final String name = names.get(master.nextInt(names.size()));
            final long stepSeed = master.nextLong();
            final String message = scope + ", seed " + seed + ", step " + step + ", " + name;
            assertEquals(apply(name, stepSeed, expected), apply(name, stepSeed, target), message);
            assertEquals(LongSortedSetData.contents(reference), LongSortedSetData.contents(adapter), message);
            assertEquals(LongSortedSetData.contents(expected), LongSortedSetData.contents(target), message);
            assertEquals(expected.size(), target.size(), message);
        }
    }

    private Object apply(String name, long stepSeed, LongSortedSet set) {
        final BiFunction<Random, LongSortedSet, Object> action = actions.get(name);
        if (action == null) {
            throw new IllegalArgumentException("name must be that of an action, but was " + name);
        }
        return LongSortedSetData.attempt(() -> action.apply(new Random(stepSeed), set));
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
