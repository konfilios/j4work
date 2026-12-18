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
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;
import org.j4work.collections.chm.eclipse.OrderedResult;
import org.j4work.collections.chm.eclipse.ResultForms;
import org.j4work.collections.chm.eclipse.primitive.map.LongIterableActions;
import org.j4work.collections.chm.eclipse.primitive.map.RecordingProxy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against Eclipse's own {@code LongHashSet}, which the API factory builds: seeded random sequences of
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
 * {@code MutableLongSet} that the actions call through a proxy and fails naming every method that no action called.
 */
class EclipseLongConcurrentHashSetDifferentialTest {

    private static final int STEPS = 2500;
    private static final int RANGE = 64;
    private static final int ABSENT_MARKER = -999;
    private static final int FILL = 20;
    private static final long COVERAGE_SEEDS = 32;
    private static final int SOME_ELEMENTS = 8;
    private static final int SPREAD_COUNT = 1000;
    /**
     * Added to an element in some steps, so that it lies beyond the range of an int.
     */
    private static final long BEYOND_INT = 4_294_967_296L;
    private static final int BEYOND_INT_ONE_IN = 3;
    /**
     * Steps the elements of the large-set tests apart by more than the range of an int, with a different upper and
     * lower half for every element.
     */
    private static final long SPREAD_STEP = 4_294_967_311L;

    /**
     * Every call the test exercises, by signature; each takes the random source that makes its arguments and the set.
     */
    private final Map<String, BiFunction<Random, MutableLongSet, Object>> actions = new LinkedHashMap<>();

    /**
     * The same calls as they are made on an Eclipse list that holds the elements in the order in which the adapter
     * walks them, for the actions whose result depends on that order.
     */
    private final Map<String, BiFunction<Random, MutableLongSet, Object>> overAdapterOrder = new LinkedHashMap<>();

    EclipseLongConcurrentHashSetDifferentialTest() {
        registerOnCollection(actions, set -> set);
        registerOnCollection(overAdapterOrder, set -> elementsInAdapterOrder(set));
        LongIterableActions.register(actions, set -> set);
        LongIterableActions.register(overAdapterOrder, set -> elementsInAdapterOrder(set));
        registerSetChanges();
        registerSetCopies();
        registerSetOperations();
    }

    private static long element(Random random) {
        return random.nextInt(RANGE) + (random.nextInt(BEYOND_INT_ONE_IN) == 0 ? BEYOND_INT : 0L);
    }

    private static MutableLongList elementsInAdapterOrder(MutableLongSet set) {
        return LongLists.mutable.of(set.toArray());
    }

    private static LongSet someElements(Random random) {
        final MutableLongSet elements = LongSets.mutable.empty();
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
            Map<String, BiFunction<Random, MutableLongSet, Object>> target,
            Function<MutableLongSet, MutableLongCollection> view) {
        target.put("longIterator()", (random, set) -> {
            final MutableLongList seen = LongLists.mutable.empty();
            final MutableLongIterator iterator = view.apply(set).longIterator();
            while (iterator.hasNext()) {
                seen.add(iterator.next());
            }
            return seen;
        });
        target.put("toArray()", (random, set) -> view.apply(set).toArray());
        target.put("toArray(long[])", (random, set) -> view.apply(set).toArray(new long[random.nextInt(8)]));
        target.put("contains(long)", (random, set) -> view.apply(set).contains(element(random)));
        target.put("each(LongProcedure)", (random, set) -> {
            final MutableLongList seen = LongLists.mutable.empty();
            view.apply(set).each(seen::add);
            return seen;
        });
        target.put("detectIfNone(LongPredicate,long)", (random, set) -> {
            final long wanted = element(random);
            return view.apply(set).detectIfNone(each -> each == wanted, ABSENT_MARKER);
        });
        target.put("count(LongPredicate)", (random, set) -> view.apply(set).count(each -> each > RANGE / 2));
        target.put("anySatisfy(LongPredicate)", (random, set) -> view.apply(set).anySatisfy(each -> each > RANGE - 2));
        target.put("allSatisfy(LongPredicate)", (random, set) -> view.apply(set).allSatisfy(each -> each < RANGE - 2));
        registerConversions(target, view);
        registerStatistics(target, view);
        registerContainment(target, view);
        registerWrites(target, view);
    }

    private void registerConversions(
            Map<String, BiFunction<Random, MutableLongSet, Object>> target,
            Function<MutableLongSet, MutableLongCollection> view) {
        target.put("toList()", (random, set) -> view.apply(set).toList());
        target.put("toSet()", (random, set) -> view.apply(set).toSet());
        target.put("toBag()", (random, set) -> view.apply(set).toBag());
        target.put("asLazy()", (random, set) -> view.apply(set).asLazy());
        target.put("toSortedArray()", (random, set) -> new OrderedResult(view.apply(set).toSortedArray()));
        target.put("toSortedList()", (random, set) -> new OrderedResult(view.apply(set).toSortedList()));
        target.put("collect(LongToObjectFunction)",
                (random, set) -> view.apply(set).collect(each -> Long.valueOf(each * 2)));
        target.put("size()", (random, set) -> view.apply(set).size());
        target.put("appendString(Appendable,String,String,String)", (random, set) -> {
            final StringBuilder text = new StringBuilder();
            view.apply(set).appendString(text, "[", ",", "]");
            final String inner = text.substring(1, text.length() - 1);
            return Arrays.stream(inner.split(",")).sorted().toList();
        });
    }

    private void registerStatistics(
            Map<String, BiFunction<Random, MutableLongSet, Object>> target,
            Function<MutableLongSet, MutableLongCollection> view) {
        target.put("injectInto(Object,ObjectLongToObjectFunction)",
                (random, set) -> view.apply(set).injectInto(Long.valueOf(0L), (total, each) -> total + each));
        target.put("sum()", (random, set) -> view.apply(set).sum());
        target.put("max()", (random, set) -> view.apply(set).max());
        target.put("maxIfEmpty(long)", (random, set) -> view.apply(set).maxIfEmpty(element(random)));
        target.put("min()", (random, set) -> view.apply(set).min());
        target.put("minIfEmpty(long)", (random, set) -> view.apply(set).minIfEmpty(element(random)));
        target.put("average()", (random, set) -> view.apply(set).average());
        target.put("median()", (random, set) -> view.apply(set).median());
        target.put("reduceIfEmpty(LongLongToLongFunction,long)",
                (random, set) -> view.apply(set).reduceIfEmpty((total, each) -> total + each, 77L));
        target.put("averageIfEmpty(double)", (random, set) -> view.apply(set).averageIfEmpty(element(random)));
        target.put("medianIfEmpty(double)", (random, set) -> view.apply(set).medianIfEmpty(element(random)));
    }

    private void registerContainment(
            Map<String, BiFunction<Random, MutableLongSet, Object>> target,
            Function<MutableLongSet, MutableLongCollection> view) {
        target.put("containsAll(long[])",
                (random, set) -> view.apply(set).containsAll(element(random), element(random)));
        target.put("containsAll(LongIterable)", (random, set) -> view.apply(set)
                .containsAll(LongSets.mutable.of(element(random), element(random))));
        target.put("containsAny(long[])",
                (random, set) -> view.apply(set).containsAny(element(random), element(random)));
        target.put("containsAny(LongIterable)", (random, set) -> view.apply(set)
                .containsAny(LongSets.mutable.of(element(random), element(random))));
        target.put("containsNone(long[])",
                (random, set) -> view.apply(set).containsNone(element(random), element(random)));
        target.put("containsNone(LongIterable)", (random, set) -> view.apply(set)
                .containsNone(LongSets.mutable.of(element(random), element(random))));
    }

    private void registerWrites(
            Map<String, BiFunction<Random, MutableLongSet, Object>> target,
            Function<MutableLongSet, MutableLongCollection> view) {
        target.put("add(long)", (random, set) -> view.apply(set).add(element(random)));
        target.put("addAll(long[])", (random, set) -> view.apply(set).addAll(element(random), element(random)));
        target.put("addAll(LongIterable)", (random, set) -> view.apply(set).addAll(someElements(random)));
        target.put("remove(long)", (random, set) -> view.apply(set).remove(element(random)));
        target.put("removeAll(LongIterable)", (random, set) -> view.apply(set)
                .removeAll(LongSets.mutable.of(element(random), element(random))));
        target.put("removeAll(long[])",
                (random, set) -> view.apply(set).removeAll(element(random), element(random)));
        target.put("retainAll(LongIterable)", (random, set) -> view.apply(set)
                .retainAll(LongSets.mutable.of(element(random), element(random), RANGE / 2, RANGE - 1)));
        target.put("retainAll(long[])", (random, set) -> view.apply(set)
                .retainAll(element(random), element(random), RANGE / 3, RANGE - 2, RANGE - 1));
        target.put("removeIf(LongPredicate)", (random, set) -> {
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
        actions.put("with(long)", (random, set) -> set.with(element(random)));
        actions.put("without(long)", (random, set) -> set.without(element(random)));
        actions.put("withAll(LongIterable)", (random, set) -> set.withAll(someElements(random)));
        actions.put("withoutAll(LongIterable)", (random, set) -> set.withoutAll(someElements(random)));
        actions.put("longIterator().remove()", (random, set) -> {
            final int divisor = random.nextInt(RANGE / 2) + 2;
            final MutableLongIterator iterator = set.longIterator();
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
        actions.put("select(LongPredicate)", (random, set) -> set.select(each -> each % 2 == 0));
        actions.put("reject(LongPredicate)", (random, set) -> set.reject(each -> each % 2 == 0));
        actions.put("asSynchronized()", (random, set) -> set.asSynchronized());
        actions.put("asUnmodifiable()", (random, set) -> set.asUnmodifiable());
        actions.put("toImmutable()", (random, set) -> set.toImmutable());
        actions.put("freeze()", (random, set) -> set.freeze());
        actions.put("boxed()", (random, set) -> set.boxed());
        actions.put("cartesianProduct(LongSet)", (random, set) -> set.cartesianProduct(someElements(random)));
    }

    private void registerSetOperations() {
        actions.put("union(LongSet)", (random, set) -> set.union(someElements(random)));
        actions.put("intersect(LongSet)", (random, set) -> set.intersect(someElements(random)));
        actions.put("difference(LongSet)", (random, set) -> set.difference(someElements(random)));
        actions.put("symmetricDifference(LongSet)", (random, set) -> set.symmetricDifference(someElements(random)));
        actions.put("isSubsetOf(LongSet)", (random, set) -> set.isSubsetOf(someElements(random)));
        actions.put("isProperSubsetOf(LongSet)", (random, set) -> set.isProperSubsetOf(someElements(random)));
    }

    private static String outcome(
            BiFunction<Random, MutableLongSet, Object> action, long stepSeed, MutableLongSet set) {
        try {
            return ResultForms.canonical(action.apply(new Random(stepSeed), set));
        } catch (RuntimeException failure) {
            return "throws " + failure.getClass().getName();
        }
    }

    private static List<String> textTokens(String text) {
        return Arrays.stream(text.substring(1, text.length() - 1).split(", ")).sorted().toList();
    }

    private static long spread(int index) {
        return index * SPREAD_STEP;
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657, 46368, 75025, 121393})
    void everyStepAgreesWithEclipsesOwnSet(long seed) {
        final Random random = new Random(seed);
        final List<Map.Entry<String, BiFunction<Random, MutableLongSet, Object>>> calls =
                new ArrayList<>(actions.entrySet());
        final EclipseLongConcurrentHashSet adapter = new EclipseLongConcurrentHashSet();
        final MutableLongSet reference = LongSets.mutable.empty();
        for (int step = 0; step < STEPS; step++) {
            final Map.Entry<String, BiFunction<Random, MutableLongSet, Object>> call =
                    calls.get(random.nextInt(calls.size()));
            final long stepSeed = random.nextLong();
            final String where = "seed " + seed + ", step " + step + ", " + call.getKey();
            final BiFunction<Random, MutableLongSet, Object> overOrder = overAdapterOrder.get(call.getKey());
            final String expected = overOrder != null && LongIterableActions.dependsOnOrder(call.getKey())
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
            final MutableLongSet viaProxy = RecordingProxy.recording(
                    MutableLongSet.class, new EclipseLongConcurrentHashSet(), recorded);
            for (int fill = 0; fill < FILL; fill++) {
                viaProxy.add(element(random));
            }
            for (BiFunction<Random, MutableLongSet, Object> action : actions.values()) {
                outcome(action, random.nextLong(), viaProxy);
            }
        }
        final Set<String> missing = RecordingProxy.interfaceSignatures(MutableLongSet.class);
        missing.removeAll(recorded);
        assertEquals(new TreeSet<String>(), missing, "methods of MutableLongSet that no action called");
    }

    @Test
    void theTextOfOneElementAndOfNoneIsEclipsesAndOfManyHasEclipsesElements() {
        final EclipseLongConcurrentHashSet adapter = new EclipseLongConcurrentHashSet();
        final LongHashSet reference = new LongHashSet();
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
    void theHashCodeIsTheOneOfEclipsesLongHashSetForManyElementsAlsoBeyondTheRangeOfAnInt() {
        final EclipseLongConcurrentHashSet adapter = new EclipseLongConcurrentHashSet();
        final MutableLongSet reference = new LongHashSet();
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
        final EclipseLongConcurrentHashSet adapter = EclipseLongConcurrentHashSet.newSetWith(1, 2, 3);
        final LongSet immutable = LongSets.immutable.of(1, 2, 3);
        assertEquals(immutable, adapter);
        assertEquals(adapter, immutable);
        assertEquals(immutable.hashCode(), adapter.hashCode());
        assertEquals(adapter, EclipseLongConcurrentHashSet.newSetWith(3, 2, 1));
        assertEquals(adapter, adapter);
        assertNotEquals(adapter, LongSets.mutable.of(1, 2, 4));
        assertNotEquals(LongSets.mutable.of(1, 2, 4), adapter);
        assertNotEquals(adapter, LongSets.mutable.of(1, 2));
        assertNotEquals(LongSets.mutable.of(1, 2, 3, 4), adapter);
        assertNotEquals(adapter, LongLists.mutable.of(1, 2, 3));
    }

    @Test
    void theBatchesOfChunkTogetherHoldEveryElementOnceAndNoBatchIsLargerThanTheSize() {
        final EclipseLongConcurrentHashSet adapter = new EclipseLongConcurrentHashSet();
        for (int index = 0; index < SOME_ELEMENTS + 1; index++) {
            adapter.add(spread(index));
        }
        for (int size = 1; size <= SOME_ELEMENTS + 2; size++) {
            final int batchSize = size;
            final RichIterable<LongIterable> batches = adapter.chunk(batchSize);
            final MutableLongSet union = LongSets.mutable.empty();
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
        final EclipseLongConcurrentHashSet adapter = new EclipseLongConcurrentHashSet();
        assertSame(adapter, adapter.with(1));
        assertSame(adapter, adapter.withAll(LongSets.mutable.of(2, 3)));
        assertSame(adapter, adapter.without(1));
        assertSame(adapter, adapter.withoutAll(LongSets.mutable.of(2)));
        assertEquals(LongSets.mutable.of(3), adapter);
    }
}
