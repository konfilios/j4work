// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.collection.primitive.MutableIntCollection;
import org.eclipse.collections.api.factory.primitive.IntLists;
import org.eclipse.collections.api.factory.primitive.IntSets;
import org.eclipse.collections.api.iterator.MutableIntIterator;
import org.eclipse.collections.api.list.primitive.MutableIntList;
import org.eclipse.collections.api.set.primitive.IntSet;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
import org.j4work.collections.chm.eclipse.OrderedResult;
import org.j4work.collections.chm.eclipse.ResultForms;
import org.j4work.collections.chm.eclipse.primitive.map.IntIterableActions;
import org.j4work.collections.chm.eclipse.primitive.map.RecordingProxy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against Eclipse's own {@code IntHashSet}, which the API factory builds: seeded random sequences of
 * calls over a small element range, each call made on both sets with the same arguments. A step passes when the
 * results agree (compared as a sorted bag where Eclipse does not define an order, a copy by its contents, an exception
 * by its class) and the two sets are then equal both ways with the same hash code, size, sorted elements and text of
 * the elements.
 *
 * <p>What differs on purpose, and only that, is compared by contents: the iteration order of the two sets, so that
 * {@code toArray}, {@code toList}, the text of {@code toString} and the batches of {@code chunk} hold the same
 * elements in another order; and the class that {@code with}, {@code without}, {@code withAll} and {@code withoutAll}
 * return, which is the adapter itself. The result of an action is compared by its contents and by the Eclipse
 * interface that it implements, never by its concrete class. Where Eclipse's own result depends on the order in which
 * its set is walked (a fold with a function that is not associative, a sum in floating point, the first of several
 * elements that a predicate accepts), the expected result is computed by Eclipse's own code over a list of the
 * adapter's elements in the adapter's order, so that no tolerance is needed. A second test records the methods of
 * {@code MutableIntSet} that the actions call through a proxy and fails naming every method that no action called.
 */
class EclipseIntConcurrentHashSetDifferentialTest {

    private static final int STEPS = 2500;
    private static final int RANGE = 64;
    private static final int ABSENT_MARKER = -999;
    private static final int FILL = 20;
    private static final long COVERAGE_SEEDS = 32;
    private static final int SOME_ELEMENTS = 8;
    private static final int SPREAD_COUNT = 1000;
    private static final int SPREAD_STEP = 7;

    /**
     * Every call the test exercises, by signature; each takes the random source that makes its arguments and the set.
     */
    private final Map<String, BiFunction<Random, MutableIntSet, Object>> actions = new LinkedHashMap<>();

    /**
     * The same calls as they are made on an Eclipse list that holds the elements in the order in which the adapter
     * walks them, for the actions whose result depends on that order.
     */
    private final Map<String, BiFunction<Random, MutableIntSet, Object>> overAdapterOrder = new LinkedHashMap<>();

    EclipseIntConcurrentHashSetDifferentialTest() {
        registerOnCollection(actions, set -> set);
        registerOnCollection(overAdapterOrder, set -> elementsInAdapterOrder(set));
        IntIterableActions.register(actions, set -> set);
        IntIterableActions.register(overAdapterOrder, set -> elementsInAdapterOrder(set));
        registerSetChanges();
        registerSetCopies();
        registerSetOperations();
    }

    private static int element(Random random) {
        return random.nextInt(RANGE);
    }

    private static MutableIntList elementsInAdapterOrder(MutableIntSet set) {
        return IntLists.mutable.of(set.toArray());
    }

    private static IntSet someElements(Random random) {
        final MutableIntSet elements = IntSets.mutable.empty();
        for (int count = 0; count < SOME_ELEMENTS; count++) {
            elements.add(element(random));
        }
        return elements;
    }

    /**
     * The actions that read the set through the interface of a collection of the type, called on the set or on the
     * list that holds its elements in the order of the adapter.
     */
    private void registerOnCollection(
            Map<String, BiFunction<Random, MutableIntSet, Object>> target,
            Function<MutableIntSet, MutableIntCollection> view) {
        target.put("intIterator()", (random, set) -> {
            final MutableIntList seen = IntLists.mutable.empty();
            final MutableIntIterator iterator = view.apply(set).intIterator();
            while (iterator.hasNext()) {
                seen.add(iterator.next());
            }
            return seen;
        });
        target.put("toArray()", (random, set) -> view.apply(set).toArray());
        target.put("toArray(int[])", (random, set) -> view.apply(set).toArray(new int[random.nextInt(8)]));
        target.put("contains(int)", (random, set) -> view.apply(set).contains(element(random)));
        target.put("each(IntProcedure)", (random, set) -> {
            final MutableIntList seen = IntLists.mutable.empty();
            view.apply(set).each(seen::add);
            return seen;
        });
        target.put("detectIfNone(IntPredicate,int)", (random, set) -> {
            final int wanted = element(random);
            return view.apply(set).detectIfNone(each -> each == wanted, ABSENT_MARKER);
        });
        target.put("count(IntPredicate)", (random, set) -> view.apply(set).count(each -> each > RANGE / 2));
        target.put("anySatisfy(IntPredicate)", (random, set) -> view.apply(set).anySatisfy(each -> each > RANGE - 2));
        target.put("allSatisfy(IntPredicate)", (random, set) -> view.apply(set).allSatisfy(each -> each < RANGE - 2));
        registerConversions(target, view);
        registerStatistics(target, view);
        registerContainment(target, view);
        registerWrites(target, view);
    }

    private void registerConversions(
            Map<String, BiFunction<Random, MutableIntSet, Object>> target,
            Function<MutableIntSet, MutableIntCollection> view) {
        target.put("toList()", (random, set) -> view.apply(set).toList());
        target.put("toSet()", (random, set) -> view.apply(set).toSet());
        target.put("toBag()", (random, set) -> view.apply(set).toBag());
        target.put("asLazy()", (random, set) -> view.apply(set).asLazy());
        target.put("toSortedArray()", (random, set) -> new OrderedResult(view.apply(set).toSortedArray()));
        target.put("toSortedList()", (random, set) -> new OrderedResult(view.apply(set).toSortedList()));
        target.put("collect(IntToObjectFunction)",
                (random, set) -> view.apply(set).collect(each -> Integer.valueOf(each * 2)));
        target.put("size()", (random, set) -> view.apply(set).size());
        target.put("appendString(Appendable,String,String,String)", (random, set) -> {
            final StringBuilder text = new StringBuilder();
            view.apply(set).appendString(text, "[", ",", "]");
            final String inner = text.substring(1, text.length() - 1);
            return Arrays.stream(inner.split(",")).sorted().toList();
        });
    }

    private void registerStatistics(
            Map<String, BiFunction<Random, MutableIntSet, Object>> target,
            Function<MutableIntSet, MutableIntCollection> view) {
        target.put("injectInto(Object,ObjectIntToObjectFunction)",
                (random, set) -> view.apply(set).injectInto(Long.valueOf(0L), (total, each) -> total + each));
        target.put("sum()", (random, set) -> view.apply(set).sum());
        target.put("max()", (random, set) -> view.apply(set).max());
        target.put("maxIfEmpty(int)", (random, set) -> view.apply(set).maxIfEmpty(element(random)));
        target.put("min()", (random, set) -> view.apply(set).min());
        target.put("minIfEmpty(int)", (random, set) -> view.apply(set).minIfEmpty(element(random)));
        target.put("average()", (random, set) -> view.apply(set).average());
        target.put("median()", (random, set) -> view.apply(set).median());
        target.put("reduceIfEmpty(LongIntToLongFunction,long)",
                (random, set) -> view.apply(set).reduceIfEmpty((total, each) -> total + each, 77L));
        target.put("averageIfEmpty(double)", (random, set) -> view.apply(set).averageIfEmpty(element(random)));
        target.put("medianIfEmpty(double)", (random, set) -> view.apply(set).medianIfEmpty(element(random)));
    }

    private void registerContainment(
            Map<String, BiFunction<Random, MutableIntSet, Object>> target,
            Function<MutableIntSet, MutableIntCollection> view) {
        target.put("containsAll(int[])",
                (random, set) -> view.apply(set).containsAll(element(random), element(random)));
        target.put("containsAll(IntIterable)", (random, set) -> view.apply(set)
                .containsAll(IntSets.mutable.of(element(random), element(random))));
        target.put("containsAny(int[])",
                (random, set) -> view.apply(set).containsAny(element(random), element(random)));
        target.put("containsAny(IntIterable)", (random, set) -> view.apply(set)
                .containsAny(IntSets.mutable.of(element(random), element(random))));
        target.put("containsNone(int[])",
                (random, set) -> view.apply(set).containsNone(element(random), element(random)));
        target.put("containsNone(IntIterable)", (random, set) -> view.apply(set)
                .containsNone(IntSets.mutable.of(element(random), element(random))));
    }

    private void registerWrites(
            Map<String, BiFunction<Random, MutableIntSet, Object>> target,
            Function<MutableIntSet, MutableIntCollection> view) {
        target.put("add(int)", (random, set) -> view.apply(set).add(element(random)));
        target.put("addAll(int[])", (random, set) -> view.apply(set).addAll(element(random), element(random)));
        target.put("addAll(IntIterable)", (random, set) -> view.apply(set).addAll(someElements(random)));
        target.put("remove(int)", (random, set) -> view.apply(set).remove(element(random)));
        target.put("removeAll(IntIterable)", (random, set) -> view.apply(set)
                .removeAll(IntSets.mutable.of(element(random), element(random))));
        target.put("removeAll(int[])",
                (random, set) -> view.apply(set).removeAll(element(random), element(random)));
        target.put("retainAll(IntIterable)", (random, set) -> view.apply(set)
                .retainAll(IntSets.mutable.of(element(random), element(random), RANGE / 2, RANGE - 1)));
        target.put("retainAll(int[])", (random, set) -> view.apply(set)
                .retainAll(element(random), element(random), RANGE / 3, RANGE - 2, RANGE - 1));
        target.put("removeIf(IntPredicate)", (random, set) -> {
            final int divisor = random.nextInt(RANGE / 2) + 2;
            return view.apply(set).removeIf(each -> each % divisor == 0);
        });
        target.put("clear()", (random, set) -> {
            if (random.nextInt(8) == 0) {
                view.apply(set).clear();
            }
            return null;
        });
        target.put("newEmpty()", (random, set) -> view.apply(set).newEmpty());
    }

    /**
     * The methods that change the set and return it, and the iterator that removes, called through the interface of the
     * set: the adapter returns itself where Eclipse's set returns its own, and the results are compared by contents.
     */
    private void registerSetChanges() {
        actions.put("with(int)", (random, set) -> set.with(element(random)));
        actions.put("without(int)", (random, set) -> set.without(element(random)));
        actions.put("withAll(IntIterable)", (random, set) -> set.withAll(someElements(random)));
        actions.put("withoutAll(IntIterable)", (random, set) -> set.withoutAll(someElements(random)));
        actions.put("intIterator().remove()", (random, set) -> {
            final int divisor = random.nextInt(RANGE / 2) + 2;
            final MutableIntIterator iterator = set.intIterator();
            while (iterator.hasNext()) {
                if (iterator.next() % divisor == 0) {
                    iterator.remove();
                }
            }
            return null;
        });
    }

    /**
     * The methods that return a collection of their own, through the interface of the set so that the result types
     * of the set's declarations are the ones called.
     */
    private void registerSetCopies() {
        actions.put("select(IntPredicate)", (random, set) -> set.select(each -> each % 2 == 0));
        actions.put("reject(IntPredicate)", (random, set) -> set.reject(each -> each % 2 == 0));
        actions.put("asSynchronized()", (random, set) -> set.asSynchronized());
        actions.put("asUnmodifiable()", (random, set) -> set.asUnmodifiable());
        actions.put("toImmutable()", (random, set) -> set.toImmutable());
        actions.put("freeze()", (random, set) -> set.freeze());
        actions.put("boxed()", (random, set) -> set.boxed());
        actions.put("cartesianProduct(IntSet)", (random, set) -> set.cartesianProduct(someElements(random)));
    }

    private void registerSetOperations() {
        actions.put("union(IntSet)", (random, set) -> set.union(someElements(random)));
        actions.put("intersect(IntSet)", (random, set) -> set.intersect(someElements(random)));
        actions.put("difference(IntSet)", (random, set) -> set.difference(someElements(random)));
        actions.put("symmetricDifference(IntSet)", (random, set) -> set.symmetricDifference(someElements(random)));
        actions.put("isSubsetOf(IntSet)", (random, set) -> set.isSubsetOf(someElements(random)));
        actions.put("isProperSubsetOf(IntSet)", (random, set) -> set.isProperSubsetOf(someElements(random)));
    }

    private static String outcome(
            BiFunction<Random, MutableIntSet, Object> action, long stepSeed, MutableIntSet set) {
        try {
            return ResultForms.canonical(action.apply(new Random(stepSeed), set));
        } catch (RuntimeException failure) {
            return "throws " + failure.getClass().getName();
        }
    }

    private static List<String> textTokens(String text) {
        return Arrays.stream(text.substring(1, text.length() - 1).split(", ")).sorted().toList();
    }

    private static int spread(int index) {
        return index * SPREAD_STEP;
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657, 46368, 75025, 121393})
    void everyStepAgreesWithEclipsesOwnSet(long seed) {
        final Random random = new Random(seed);
        final List<Map.Entry<String, BiFunction<Random, MutableIntSet, Object>>> calls =
                new ArrayList<>(actions.entrySet());
        final EclipseIntConcurrentHashSet adapter = new EclipseIntConcurrentHashSet();
        final MutableIntSet reference = IntSets.mutable.empty();
        for (int step = 0; step < STEPS; step++) {
            final Map.Entry<String, BiFunction<Random, MutableIntSet, Object>> call =
                    calls.get(random.nextInt(calls.size()));
            final long stepSeed = random.nextLong();
            final String where = "seed " + seed + ", step " + step + ", " + call.getKey();
            final BiFunction<Random, MutableIntSet, Object> overOrder = overAdapterOrder.get(call.getKey());
            final String expected = overOrder != null && IntIterableActions.dependsOnOrder(call.getKey())
                    ? outcome(overOrder, stepSeed, adapter)
                    : outcome(call.getValue(), stepSeed, reference);
            assertEquals(expected, outcome(call.getValue(), stepSeed, adapter), where);
            assertEquals(reference, adapter, where + ": reference.equals(adapter)");
            assertEquals(adapter, reference, where + ": adapter.equals(reference)");
            assertEquals(reference.hashCode(), adapter.hashCode(), where + ": hashCode");
            assertEquals(reference.size(), adapter.size(), where + ": size");
            assertArrayEquals(reference.toSortedArray(), adapter.toSortedArray(), where + ": elements");
            assertEquals(textTokens(reference.toString()), textTokens(adapter.toString()), where + ": toString");
        }
    }

    @Test
    void theActionsCallEveryPublicMethodOfTheInterface() {
        final Set<String> recorded = new TreeSet<>();
        for (long seed = 1; seed <= COVERAGE_SEEDS; seed++) {
            final Random random = new Random(seed);
            final MutableIntSet viaProxy = RecordingProxy.recording(
                    MutableIntSet.class, new EclipseIntConcurrentHashSet(), recorded);
            for (int fill = 0; fill < FILL; fill++) {
                viaProxy.add(element(random));
            }
            for (BiFunction<Random, MutableIntSet, Object> action : actions.values()) {
                outcome(action, random.nextLong(), viaProxy);
            }
        }
        final Set<String> missing = RecordingProxy.interfaceSignatures(MutableIntSet.class);
        missing.removeAll(recorded);
        assertEquals(new TreeSet<String>(), missing, "methods of MutableIntSet that no action called");
    }

    @Test
    void theTextOfOneElementAndOfNoneIsEclipsesAndOfManyHasEclipsesElements() {
        final EclipseIntConcurrentHashSet adapter = new EclipseIntConcurrentHashSet();
        final IntHashSet reference = new IntHashSet();
        assertEquals(reference.toString(), adapter.toString());
        assertEquals("[]", adapter.toString());
        adapter.add(5);
        reference.add(5);
        assertEquals(reference.toString(), adapter.toString());
        assertEquals("[5]", adapter.toString());
        for (int index = 0; index < SPREAD_COUNT; index++) {
            adapter.add(spread(index));
            reference.add(spread(index));
        }
        assertEquals(textTokens(reference.toString()), textTokens(adapter.toString()));
    }

    @Test
    void theHashCodeIsTheOneOfEclipsesIntHashSetForManyElementsAlsoBeyondTheRangeOfAnInt() {
        final EclipseIntConcurrentHashSet adapter = new EclipseIntConcurrentHashSet();
        final MutableIntSet reference = new IntHashSet();
        for (int index = -SPREAD_COUNT; index < SPREAD_COUNT; index++) {
            adapter.add(spread(index));
            reference.add(spread(index));
        }
        assertEquals(reference.hashCode(), adapter.hashCode());
        assertEquals(reference, adapter);
        assertEquals(adapter, reference);
        reference.add(1);
        assertFalse(adapter.equals(reference));
        assertFalse(reference.equals(adapter));
    }

    @Test
    void equalityIsSymmetricWithEveryKindOfSetAndFalseWithOtherObjects() {
        final EclipseIntConcurrentHashSet adapter = EclipseIntConcurrentHashSet.newSetWith(1, 2, 3);
        final IntSet immutable = IntSets.immutable.of(1, 2, 3);
        assertEquals(immutable, adapter);
        assertEquals(adapter, immutable);
        assertEquals(immutable.hashCode(), adapter.hashCode());
        assertEquals(adapter, EclipseIntConcurrentHashSet.newSetWith(3, 2, 1));
        assertEquals(adapter, adapter);
        assertNotEquals(adapter, IntSets.mutable.of(1, 2, 4));
        assertNotEquals(IntSets.mutable.of(1, 2, 4), adapter);
        assertNotEquals(adapter, IntSets.mutable.of(1, 2));
        assertNotEquals(IntSets.mutable.of(1, 2, 3, 4), adapter);
        assertNotEquals(adapter, IntLists.mutable.of(1, 2, 3));
    }

    @Test
    void theBatchesOfChunkTogetherHoldEveryElementOnceAndNoBatchIsLargerThanTheSize() {
        final EclipseIntConcurrentHashSet adapter = new EclipseIntConcurrentHashSet();
        for (int index = 0; index < SOME_ELEMENTS + 1; index++) {
            adapter.add(spread(index));
        }
        for (int size = 1; size <= SOME_ELEMENTS + 2; size++) {
            final int batchSize = size;
            final RichIterable<IntIterable> batches = adapter.chunk(batchSize);
            final MutableIntSet union = IntSets.mutable.empty();
            final List<Integer> counts = new ArrayList<>();
            batches.each(batch -> {
                union.addAll(batch);
                counts.add(batch.size());
            });
            assertEquals(adapter, union, "union of the batches of size " + batchSize);
            assertEquals(adapter.size(), counts.stream().mapToInt(Integer::intValue).sum());
            assertTrue(counts.stream().allMatch(count -> count <= batchSize), "batch larger than " + batchSize);
            assertEquals((adapter.size() + batchSize - 1) / batchSize, counts.size(), "batches of size " + batchSize);
        }
    }

    @Test
    void theMethodsThatChangeTheSetReturnTheSetItself() {
        final EclipseIntConcurrentHashSet adapter = new EclipseIntConcurrentHashSet();
        assertSame(adapter, adapter.with(1));
        assertSame(adapter, adapter.withAll(IntSets.mutable.of(2, 3)));
        assertSame(adapter, adapter.without(1));
        assertSame(adapter, adapter.withoutAll(IntSets.mutable.of(2)));
        assertEquals(IntSets.mutable.of(3), adapter);
    }
}
