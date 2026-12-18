// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.LazyDoubleIterable;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.bag.primitive.ImmutableDoubleBag;
import org.eclipse.collections.api.bag.primitive.ImmutableLongBag;
import org.eclipse.collections.api.bag.primitive.MutableDoubleBag;
import org.eclipse.collections.api.bag.primitive.MutableLongBag;
import org.eclipse.collections.api.block.function.primitive.DoubleFunction;
import org.eclipse.collections.api.block.function.primitive.LongFunction;
import org.eclipse.collections.api.collection.primitive.MutableDoubleCollection;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.factory.primitive.LongDoubleMaps;
import org.eclipse.collections.api.factory.primitive.DoubleLists;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.DoubleSets;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.iterator.MutableDoubleIterator;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.list.primitive.ImmutableDoubleList;
import org.eclipse.collections.api.list.primitive.ImmutableLongList;
import org.eclipse.collections.api.list.primitive.MutableDoubleList;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.map.primitive.ImmutableLongDoubleMap;
import org.eclipse.collections.api.map.primitive.LongDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.primitive.ImmutableDoubleSet;
import org.eclipse.collections.api.set.primitive.ImmutableLongSet;
import org.eclipse.collections.api.set.primitive.MutableDoubleSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.j4work.collections.chm.eclipse.OrderedResult;
import org.j4work.collections.chm.eclipse.ResultForms;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against Eclipse's own {@code LongDoubleHashMap}, which the API factory builds: seeded random sequences of
 * calls over a small key range, each call made on both maps with the same arguments. A step passes when the results
 * agree (compared as a sorted bag where Eclipse does not define an order, a copy by its contents, an exception by its
 * class) and the two maps are then equal both ways with the same hash code and size.
 *
 * <p>What is compared is the contents of each result and its kind: the Eclipse interface that the result implements
 * (map, list, set, bag, lazy view, primitive or object collection, mutable or immutable), which must be that of the
 * result of Eclipse's own map in the same step, not the concrete class.
 *
 * <p>Where Eclipse's own result depends on the order in which its hash map is walked (a floating-point sum or mean, a
 * fold with a function that is not associative, the first of several elements that a predicate accepts and are not
 * identical), the two maps cannot be compared directly, because they walk in different orders. For such an action the
 * expected result is computed by Eclipse's own code over the adapter's order: the adapter is walked once into an
 * Eclipse list, and the same method is called on that list. The two results are compared exactly, as text, so that a
 * NaN equals a NaN and {@code -0.0} differs from {@code 0.0}, with no tolerance and no value left out. Every other
 * action is compared with Eclipse's own map directly. A second test records the methods of
 * {@code MutableLongDoubleMap} that the actions call through a proxy and fails naming every method that no action
 * called.
 * What is not compared is the liveness of the views: a result is read after the call, and that a view follows later
 * writes is the business of the live-views tests.
 */
class EclipseLongDoubleConcurrentHashMapDifferentialTest {

    private static final int STEPS = 2500;
    private static final int KEY_RANGE = 64;
    private static final int VALUE_RANGE = 41;
    private static final int VALUE_LOW = -20;
    private static final int ABSENT_MARKER = -999;
    private static final int FILL = 20;
    private static final long COVERAGE_SEEDS = 4;
    /**
     * Added to a key or a value of type long in some steps, so that it lies beyond the range of an int; a power of two,
     * so that casting a sum of it back to int keeps the low part.
     */
    private static final long BEYOND_INT = 4_294_967_296L;
    private static final int BEYOND_INT_ONE_IN = 3;
    /**
     * Values of type double that integers cannot stand for: the not-a-number, both zeros, both infinities and
     * fractions that a sum or a median keeps exact whatever the order of the additions.
     */
    private static final double[] SPECIAL_VALUES = {Double.NaN, 0.0, -0.0, Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY, 0.5, -1.5, 2.25};

    /**
     * Every call the test exercises, by signature; each takes the random source that makes its arguments and the map.
     */
    private final Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> actions = new LinkedHashMap<>();

    /**
     * For each action whose result depends on the iteration order, by signature, the action as it is called on an
     * Eclipse list that holds the values in the order in which the adapter walks them. It is called with the adapter.
     */
    private final Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> overAdapterOrder =
            new LinkedHashMap<>();

    EclipseLongDoubleConcurrentHashMapDifferentialTest() {
        registerMapWrites();
        registerMapReads();
        registerValueViews();
        registerValueStatistics();
        registerDefaults();
        registerOrderDependent(actions, map -> map);
        final Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> onLists = new LinkedHashMap<>();
        registerOrderDependent(onLists, map -> valuesInAdapterOrder(map));
        DoubleIterableActions.register(onLists, map -> valuesInAdapterOrder(map));
        onLists.forEach((signature, action) -> {
            if (DoubleIterableActions.dependsOnOrder(signature)) {
                overAdapterOrder.put(signature, action);
            }
        });
        overAdapterOrder.put("injectIntoKeyValue(Object,ObjectLongDoubleToObjectFunction)", (random, map) -> map
                .keyValuesView().toList().injectInto(Double.valueOf(0L),
                        (total, pair) -> plusProduct(total, pair.getOne(), pair.getTwo())));
    }

    private static MutableDoubleList valuesInAdapterOrder(MutableLongDoubleMap map) {
        return DoubleLists.mutable.of(map.toArray());
    }

    private static Double plusProduct(Double total, long key, double value) {
        return total + key * value;
    }

    /**
     * The actions that depend on the iteration order, each called on the source: the map itself, or the list that
     * holds its values in the order of the adapter.
     */
    private void registerOrderDependent(
            Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> target,
            Function<MutableLongDoubleMap, ? extends DoubleIterable> source) {
        target.put("sum()", (random, map) -> source.apply(map).sum());
        target.put("average()", (random, map) -> source.apply(map).average());
        target.put("averageIfEmpty(double)", (random, map) -> source.apply(map).averageIfEmpty(value(random)));
        target.put("reduceIfEmpty(DoubleDoubleToDoubleFunction,long)",
                (random, map) -> source.apply(map).reduceIfEmpty((total, each) -> total + each, 77L));
        target.put("injectInto(Object,ObjectDoubleToObjectFunction)", (random, map) -> source.apply(map)
                .injectInto(Double.valueOf(0L), (total, each) -> total + each));
        target.put("detectIfNone(DoublePredicate,double)", (random, map) -> {
            final double wanted = value(random);
            return source.apply(map).detectIfNone(each -> each == wanted, ABSENT_MARKER);
        });
    }

    private static long key(Random random) {
        return random.nextInt(KEY_RANGE) + (random.nextInt(BEYOND_INT_ONE_IN) == 0 ? BEYOND_INT : 0L);
    }

    private static double value(Random random) {
        final int pick = random.nextInt(VALUE_RANGE + SPECIAL_VALUES.length);
        return pick < VALUE_RANGE ? pick + VALUE_LOW : SPECIAL_VALUES[pick - VALUE_RANGE];
    }

    private static LongDoubleMap someEntries(Random random) {
        final MutableLongDoubleMap entries = LongDoubleMaps.mutable.empty();
        for (int count = 0; count < 3; count++) {
            entries.put(key(random), value(random));
        }
        return entries;
    }

    private void register(String signature, BiFunction<Random, MutableLongDoubleMap, Object> action) {
        actions.put(signature, action);
    }

    private void registerMapWrites() {
        register("put(long,double)", (random, map) -> {
            map.put(key(random), value(random));
            return null;
        });
        register("putAll(LongDoubleMap)", (random, map) -> {
            map.putAll(someEntries(random));
            return null;
        });
        register("updateValues(LongDoubleToDoubleFunction)", (random, map) -> {
            map.updateValues((key, value) -> (double) (value + key + 1));
            return null;
        });
        register("removeKey(long)", (random, map) -> {
            map.removeKey(key(random));
            return null;
        });
        register("remove(long)", (random, map) -> {
            map.remove(key(random));
            return null;
        });
        register("doubleIterator().remove()", (random, map) -> {
            final MutableDoubleIterator iterator = map.doubleIterator();
            while (iterator.hasNext()) {
                if (iterator.next() % 2 == 0) {
                    iterator.remove();
                }
            }
            return null;
        });
        register("removeKeyIfAbsent(long,double)", (random, map) -> map.removeKeyIfAbsent(key(random), value(random)));
        register("getIfAbsentPut(long,double)", (random, map) -> map.getIfAbsentPut(key(random), value(random)));
        register("getIfAbsentPut(long,DoubleFunction0)", (random, map) -> {
            final double supplied = value(random);
            return map.getIfAbsentPut(key(random), () -> supplied);
        });
        register("getIfAbsentPutWithKey(long,LongToDoubleFunction)",
                (random, map) -> map.getIfAbsentPutWithKey(key(random), each -> (double) (each * 3 + 1)));
        register("getIfAbsentPutWith(long,DoubleFunction,Object)", (random, map) -> {
            final DoubleFunction<Double> function = parameter -> parameter + 5;
            return map.getIfAbsentPutWith(key(random), function, value(random));
        });
        register("updateValue(long,double,DoubleToDoubleFunction)",
                (random, map) -> map.updateValue(key(random), value(random), each -> each * 2 + 1));
        register("flipUniqueValues()", (random, map) -> map.flipUniqueValues());
        register("select(LongDoublePredicate)", (random, map) -> map.select((key, value) -> (key + value) % 2 == 0));
        register("reject(LongDoublePredicate)", (random, map) -> map.reject((key, value) -> (key + value) % 2 == 0));
        register("withKeyValue(long,double)", (random, map) -> map.withKeyValue(key(random), value(random)));
        register("withoutKey(long)", (random, map) -> map.withoutKey(key(random)));
        register("withoutAllKeys(LongIterable)",
                (random, map) -> map.withoutAllKeys(LongSets.mutable.of(key(random), key(random), key(random))));
        register("asSynchronized()", (random, map) -> map.asSynchronized());
        register("asUnmodifiable()", (random, map) -> map.asUnmodifiable());
        register("addToValue(long,double)", (random, map) -> map.addToValue(key(random), value(random)));
        register("putPair(LongDoublePair)", (random, map) -> {
            map.putPair(someEntries(random).keyValuesView().getFirst());
            return null;
        });
        register("withAllKeyValues(Iterable)",
                (random, map) -> map.withAllKeyValues(someEntries(random).keyValuesView()));
        register("clear()", (random, map) -> {
            map.clear();
            return null;
        });
    }

    private void registerMapReads() {
        register("get(long)", (random, map) -> map.get(key(random)));
        register("getIfAbsent(long,double)", (random, map) -> map.getIfAbsent(key(random), value(random)));
        register("getOrThrow(long)", (random, map) -> map.getOrThrow(key(random)));
        register("containsKey(long)", (random, map) -> map.containsKey(key(random)));
        register("forEachKey(DoubleProcedure)", (random, map) -> {
            final MutableLongList seen = LongLists.mutable.empty();
            map.forEachKey(seen::add);
            return seen;
        });
        register("forEachKeyValue(LongDoubleProcedure)", (random, map) -> {
            final MutableLongDoubleMap seen = LongDoubleMaps.mutable.empty();
            map.forEachKeyValue(seen::put);
            return seen;
        });
        register("keySet()", (random, map) -> map.keySet());
        register("values()", (random, map) -> map.values());
        register("keysView()", (random, map) -> map.keysView());
        register("keyValuesView()", (random, map) -> map.keyValuesView());
        register("toImmutable()", (random, map) -> map.toImmutable());
        register("allSatisfyKeyValue(LongDoublePredicate)",
                (random, map) -> map.allSatisfyKeyValue((key, value) -> key + value < KEY_RANGE));
        register("getAndPut(long,double,double)",
                (random, map) -> map.getAndPut(key(random), value(random), value(random)));
        register("injectIntoKeyValue(Object,ObjectLongDoubleToObjectFunction)",
                (random, map) -> map.injectIntoKeyValue(
                        Double.valueOf(0L), (total, key, value) -> plusProduct(total, key, value)));
    }

    private void registerValueViews() {
        register("select(DoublePredicate)", (random, map) -> map.select(each -> each > 0));
        register("reject(DoublePredicate)", (random, map) -> map.reject(each -> each > 0));
        register("collect(DoubleToObjectFunction)", (random, map) -> map.collect(each -> Double.valueOf(each * 2)));
        register("doubleIterator()", (random, map) -> {
            final MutableDoubleList seen = DoubleLists.mutable.empty();
            final MutableDoubleIterator iterator = map.doubleIterator();
            while (iterator.hasNext()) {
                seen.add(iterator.next());
            }
            return seen;
        });
        register("containsValue(double)", (random, map) -> map.containsValue(value(random)));
        register("forEachValue(DoubleProcedure)", (random, map) -> {
            final MutableDoubleList seen = DoubleLists.mutable.empty();
            map.forEachValue(seen::add);
            return seen;
        });
        register("toArray()", (random, map) -> map.toArray());
        register("contains(double)", (random, map) -> map.contains(value(random)));
        register("each(DoubleProcedure)", (random, map) -> {
            final MutableDoubleList seen = DoubleLists.mutable.empty();
            map.each(seen::add);
            return seen;
        });
        register("count(DoublePredicate)", (random, map) -> map.count(each -> each > 0));
        register("anySatisfy(DoublePredicate)", (random, map) -> map.anySatisfy(each -> each > 15));
        register("allSatisfy(DoublePredicate)", (random, map) -> map.allSatisfy(each -> each < 15));
        register("toList()", (random, map) -> map.toList());
        register("toSet()", (random, map) -> map.toSet());
        register("toBag()", (random, map) -> map.toBag());
        register("asLazy()", (random, map) -> map.asLazy());
        register("toSortedArray()", (random, map) -> new OrderedResult(map.toSortedArray()));
        register("toSortedList()", (random, map) -> new OrderedResult(map.toSortedList()));
        register("toArray(double[])", (random, map) -> map.toArray(new double[random.nextInt(8)]));
        register("containsAll(double[])", (random, map) -> map.containsAll(value(random), value(random)));
        register("containsAll(DoubleIterable)",
                (random, map) -> map.containsAll(DoubleSets.mutable.of(value(random), value(random))));
        register("containsAny(double[])", (random, map) -> map.containsAny(value(random), value(random)));
        register("containsAny(DoubleIterable)",
                (random, map) -> map.containsAny(DoubleSets.mutable.of(value(random), value(random))));
        register("containsNone(double[])", (random, map) -> map.containsNone(value(random), value(random)));
        register("containsNone(DoubleIterable)",
                (random, map) -> map.containsNone(DoubleSets.mutable.of(value(random), value(random))));
    }

    private void registerValueStatistics() {
        register("max()", (random, map) -> map.max());
        register("maxIfEmpty(double)", (random, map) -> map.maxIfEmpty(value(random)));
        register("min()", (random, map) -> map.min());
        register("minIfEmpty(double)", (random, map) -> map.minIfEmpty(value(random)));
        register("median()", (random, map) -> map.median());
        register("size()", (random, map) -> map.size());
        register("appendString(Appendable,String,String,String)", (random, map) -> {
            final StringBuilder text = new StringBuilder();
            map.appendString(text, "[", ",", "]");
            final String inner = text.substring(1, text.length() - 1);
            return Arrays.stream(inner.split(",")).sorted().toList();
        });
    }

    private void registerDefaults() {
        register("medianIfEmpty(double)", (random, map) -> map.medianIfEmpty(value(random)));
        DoubleIterableActions.register(actions, map -> map);
    }

    static String canonical(Object result) {
        return ResultForms.canonical(result);
    }

    static String outcome(
            BiFunction<Random, MutableLongDoubleMap, Object> action, long stepSeed, MutableLongDoubleMap map) {
        try {
            return canonical(action.apply(new Random(stepSeed), map));
        } catch (RuntimeException failure) {
            return "throws " + failure.getClass().getName();
        }
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657, 46368, 75025, 121393})
    void everyStepAgreesWithEclipsesOwnMap(long seed) {
        final Random random = new Random(seed);
        final List<Map.Entry<String, BiFunction<Random, MutableLongDoubleMap, Object>>> calls =
                new ArrayList<>(actions.entrySet());
        final EclipseLongDoubleConcurrentHashMap adapter = new EclipseLongDoubleConcurrentHashMap();
        final MutableLongDoubleMap reference = LongDoubleMaps.mutable.empty();
        for (int step = 0; step < STEPS; step++) {
            final Map.Entry<String, BiFunction<Random, MutableLongDoubleMap, Object>> call =
                    calls.get(random.nextInt(calls.size()));
            final long stepSeed = random.nextLong();
            final String where = "seed " + seed + ", step " + step + ", " + call.getKey();
            final BiFunction<Random, MutableLongDoubleMap, Object> overOrder = overAdapterOrder.get(call.getKey());
            final String expected = overOrder == null
                    ? outcome(call.getValue(), stepSeed, reference)
                    : outcome(overOrder, stepSeed, adapter);
            assertEquals(expected, outcome(call.getValue(), stepSeed, adapter), where);
            assertEquals(reference, adapter, where + ": reference.equals(adapter)");
            assertEquals(adapter, reference, where + ": adapter.equals(reference)");
            assertEquals(reference.hashCode(), adapter.hashCode(), where + ": hashCode");
            assertEquals(reference.size(), adapter.size(), where + ": size");
        }
    }

    @Test
    void theActionsCallEveryPublicMethodOfTheInterface() {
        final Set<String> recorded = new TreeSet<>();
        for (long seed = 1; seed <= COVERAGE_SEEDS; seed++) {
            final Random random = new Random(seed);
            final MutableLongDoubleMap viaProxy = RecordingProxy.recording(
                    MutableLongDoubleMap.class, new EclipseLongDoubleConcurrentHashMap(), recorded);
            for (int fill = 0; fill < FILL; fill++) {
                viaProxy.put(key(random), value(random));
            }
            for (BiFunction<Random, MutableLongDoubleMap, Object> action : actions.values()) {
                outcome(action, random.nextLong(), viaProxy);
            }
        }
        final Set<String> missing = RecordingProxy.interfaceSignatures(MutableLongDoubleMap.class);
        missing.removeAll(recorded);
        assertEquals(new TreeSet<String>(), missing, "methods of the interface that no action called");
    }

    @Test
    void toStringOfOneEntryIsEclipsesText() {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        final MutableLongDoubleMap reference = LongDoubleMaps.mutable.empty();
        map.put(5, 7);
        reference.put(5, 7);
        assertEquals(reference.toString(), map.toString());
        assertEquals("{5=7.0}", map.toString());
    }

    @Test
    void hashCodeAndEqualsAgreeWithEclipseForManyEntries() {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        final MutableLongDoubleMap reference = LongDoubleMaps.mutable.empty();
        for (int key = -500; key < 500; key++) {
            map.put(key, key * 7);
            reference.put(key, key * 7);
        }
        assertEquals(reference.hashCode(), map.hashCode());
        assertEquals(reference, map);
        assertEquals(map, reference);
        reference.put(0, 1);
        assertEquals(false, map.equals(reference));
        assertEquals(false, reference.equals(map));
    }
}
