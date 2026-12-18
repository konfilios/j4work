// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
import org.eclipse.collections.api.collection.primitive.MutableDoubleCollection;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.factory.primitive.LongDoubleMaps;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.DoubleLists;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.factory.primitive.DoubleSets;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.iterator.MutableDoubleIterator;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.list.primitive.MutableDoubleList;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.set.primitive.DoubleSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.set.primitive.MutableDoubleSet;
import org.j4work.collections.chm.eclipse.OrderedResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The live {@code keySet()} and {@code values()} of the adapter against those of Eclipse's own
 * {@code LongDoubleHashMap}: seeded random sequences in which each step is one method of the key set, of the values
 * collection or of the map, made with the same arguments on both maps through their views. A step passes when the
 * results agree (compared as in {@link EclipseLongDoubleConcurrentHashMapDifferentialTest}: by contents and by the
 * Eclipse interface of the result, not by its concrete class, and, for an action whose result depends on the
 * iteration order, against Eclipse's own list over the adapter's order, as that class describes) and the two maps and
 * their key sets are then equal. Two more tests record, through proxies of the map and of its two views, which methods
 * of {@code MutableLongSet} and {@code MutableDoubleCollection} the actions call, and fail naming every method that
 * none called. What is not compared is the liveness of the views beyond the writes made through them, which the
 * live-views tests cover.
 */
class EclipseLongDoubleKeySetAndValuesDifferentialTest {

    private static final int STEPS = 1500;
    private static final int KEY_RANGE = 64;
    private static final int VALUE_RANGE = 16;
    private static final int ABSENT_MARKER = -999;
    private static final int FILL = 20;
    private static final long COVERAGE_SEEDS = 32;
    private static final int SOME_KEYS = 8;

    private final Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> keySetActions = new LinkedHashMap<>();
    private final Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> valuesActions = new LinkedHashMap<>();
    private final Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> mapActions = new LinkedHashMap<>();

    /**
     * The key set actions and the values actions as they are called on an Eclipse list that holds the elements in the
     * order in which the adapter walks them, for the actions whose result depends on that order.
     */
    private final Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> keySetOverAdapterOrder =
            new LinkedHashMap<>();
    private final Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> valuesOverAdapterOrder =
            new LinkedHashMap<>();
    /**
     * Added to a key or a value of type long in some steps, so that it lies beyond the range of an int.
     */
    private static final long BEYOND_INT = 4_294_967_296L;
    private static final int BEYOND_INT_ONE_IN = 3;
    /**
     * Values of type double that integers cannot stand for: the not-a-number, both zeros, both infinities and
     * fractions.
     */
    private static final double[] SPECIAL_VALUES = {Double.NaN, 0.0, -0.0, Double.POSITIVE_INFINITY,
        Double.NEGATIVE_INFINITY, 0.5, -1.5, 2.25};
    private static final int SPECIAL_ONE_IN = 4;

    private static long keyElement(Random random, int range) {
        return random.nextInt(range) + (random.nextInt(BEYOND_INT_ONE_IN) == 0 ? BEYOND_INT : 0L);
    }

    private static double valueElement(Random random, int range) {
        return random.nextInt(SPECIAL_ONE_IN) == 0
                ? SPECIAL_VALUES[random.nextInt(SPECIAL_VALUES.length)]
                : random.nextInt(range);
    }

    private static MutableLongList keysInAdapterOrder(MutableLongDoubleMap map) {
        return LongLists.mutable.of(map.keySet().toArray());
    }

    private static MutableDoubleList valuesInAdapterOrder(MutableLongDoubleMap map) {
        return DoubleLists.mutable.of(map.values().toArray());
    }

    EclipseLongDoubleKeySetAndValuesDifferentialTest() {
        registerView(keySetActions, MutableLongDoubleMap::keySet, KEY_RANGE);
        registerView(keySetOverAdapterOrder, map -> keysInAdapterOrder(map), KEY_RANGE);
        registerValueView(valuesActions, MutableLongDoubleMap::values, VALUE_RANGE);
        registerValueView(valuesOverAdapterOrder, map -> valuesInAdapterOrder(map), VALUE_RANGE);
        LongIterableActions.register(keySetActions, MutableLongDoubleMap::keySet);
        DoubleIterableActions.register(valuesActions, MutableLongDoubleMap::values);
        LongIterableActions.register(keySetOverAdapterOrder, map -> keysInAdapterOrder(map));
        DoubleIterableActions.register(valuesOverAdapterOrder, map -> valuesInAdapterOrder(map));
        registerSetOperations();
        keySetActions.put("boxed()", (random, map) -> map.keySet().boxed());
        keySetActions.put("freeze()", (random, map) -> map.keySet().freeze());
        keySetActions.put("cartesianProduct(LongSet)", (random, map) -> map.keySet()
                .cartesianProduct(LongSets.mutable.of(keyElement(random, KEY_RANGE), keyElement(random, KEY_RANGE))));
        registerMapWrites();
        mapActions.put("keySet().longIterator().remove()", (random, map) -> {
            final int divisor = random.nextInt(KEY_RANGE / 2) + 2;
            final int remainder = random.nextInt(divisor);
            final MutableLongIterator iterator = map.keySet().longIterator();
            while (iterator.hasNext()) {
                if (iterator.next() % divisor == remainder) {
                    iterator.remove();
                }
            }
            return null;
        });
        mapActions.put("values().doubleIterator().remove()", (random, map) -> {
            final MutableDoubleIterator iterator = map.values().doubleIterator();
            while (iterator.hasNext()) {
                if (iterator.next() % 2 == 0) {
                    iterator.remove();
                }
            }
            return null;
        });
    }

    private void registerSetOperations() {
        keySetActions.put("union(LongSet)", (random, map) -> map.keySet().union(someKeys(random)));
        keySetActions.put("intersect(LongSet)", (random, map) -> map.keySet().intersect(someKeys(random)));
        keySetActions.put("difference(LongSet)", (random, map) -> map.keySet().difference(someKeys(random)));
        keySetActions.put("symmetricDifference(LongSet)",
                (random, map) -> map.keySet().symmetricDifference(someKeys(random)));
        keySetActions.put("isSubsetOf(LongSet)", (random, map) -> map.keySet().isSubsetOf(someKeys(random)));
        keySetActions.put("isProperSubsetOf(LongSet)",
                (random, map) -> map.keySet().isProperSubsetOf(someKeys(random)));
    }

    private static LongSet someKeys(Random random) {
        final MutableLongSet keys = LongSets.mutable.empty();
        for (int count = 0; count < SOME_KEYS; count++) {
            keys.add(keyElement(random, KEY_RANGE));
        }
        return keys;
    }

    private void registerMapWrites() {
        for (int copy = 0; copy < 4; copy++) {
            mapActions.put("put(long,long)" + copy, (random, map) -> {
                map.put(keyElement(random, KEY_RANGE), valueElement(random, VALUE_RANGE));
                return null;
            });
        }
        mapActions.put("addToValue(long,long)",
                (random, map) -> map.addToValue(keyElement(random, KEY_RANGE), valueElement(random, VALUE_RANGE)));
        mapActions.put("removeKey(long)", (random, map) -> {
            map.removeKey(keyElement(random, KEY_RANGE));
            return null;
        });
    }

    private static void registerView(
            Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> actions,
            Function<MutableLongDoubleMap, MutableLongCollection> view, int range) {
        actions.put("longIterator()", (random, map) -> {
            final MutableLongList seen = LongLists.mutable.empty();
            final MutableLongIterator iterator = view.apply(map).longIterator();
            while (iterator.hasNext()) {
                seen.add(iterator.next());
            }
            return seen;
        });
        actions.put("toArray()", (random, map) -> view.apply(map).toArray());
        registerDefaults(actions, view, range);
        actions.put("newEmpty()", (random, map) -> view.apply(map).newEmpty());
        actions.put("contains(long)", (random, map) -> view.apply(map).contains(keyElement(random, range)));
        actions.put("each(LongProcedure)", (random, map) -> {
            final MutableLongList seen = LongLists.mutable.empty();
            view.apply(map).each(seen::add);
            return seen;
        });
        actions.put("select(LongPredicate)", (random, map) -> view.apply(map).select(each -> each % 2 == 0));
        actions.put("reject(LongPredicate)", (random, map) -> view.apply(map).reject(each -> each % 2 == 0));
        actions.put("collect(LongToObjectFunction)",
                (random, map) -> view.apply(map).collect(each -> Long.valueOf(each * 2)));
        actions.put("detectIfNone(LongPredicate,long)", (random, map) -> {
            final long wanted = keyElement(random, range);
            return view.apply(map).detectIfNone(each -> each == wanted, ABSENT_MARKER);
        });
        actions.put("count(LongPredicate)", (random, map) -> view.apply(map).count(each -> each > range / 2));
        actions.put("anySatisfy(LongPredicate)",
                (random, map) -> view.apply(map).anySatisfy(each -> each > range - 2));
        actions.put("allSatisfy(LongPredicate)",
                (random, map) -> view.apply(map).allSatisfy(each -> each < range - 2));
        actions.put("toList()", (random, map) -> view.apply(map).toList());
        actions.put("toSet()", (random, map) -> view.apply(map).toSet());
        actions.put("toBag()", (random, map) -> view.apply(map).toBag());
        actions.put("asLazy()", (random, map) -> view.apply(map).asLazy());
        actions.put("injectInto(Object,ObjectLongToObjectFunction)",
                (random, map) -> view.apply(map).injectInto(Long.valueOf(0L), (total, each) -> total + each));
        actions.put("sum()", (random, map) -> view.apply(map).sum());
        actions.put("max()", (random, map) -> view.apply(map).max());
        actions.put("maxIfEmpty(long)", (random, map) -> view.apply(map).maxIfEmpty(keyElement(random, range)));
        actions.put("min()", (random, map) -> view.apply(map).min());
        actions.put("minIfEmpty(long)", (random, map) -> view.apply(map).minIfEmpty(keyElement(random, range)));
        actions.put("average()", (random, map) -> view.apply(map).average());
        actions.put("median()", (random, map) -> view.apply(map).median());
        actions.put("toSortedArray()", (random, map) -> new OrderedResult(view.apply(map).toSortedArray()));
        actions.put("toSortedList()", (random, map) -> new OrderedResult(view.apply(map).toSortedList()));
        actions.put("size()", (random, map) -> view.apply(map).size());
        actions.put("appendString(Appendable,String,String,String)", (random, map) -> {
            final StringBuilder text = new StringBuilder();
            view.apply(map).appendString(text, "[", ",", "]");
            final String inner = text.substring(1, text.length() - 1);
            return Arrays.stream(inner.split(",")).sorted().toList();
        });
        registerWrites(actions, view, range);
    }

    private static void registerDefaults(
            Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> actions,
            Function<MutableLongDoubleMap, MutableLongCollection> view, int range) {
        actions.put("toArray(long[])", (random, map) -> view.apply(map).toArray(new long[random.nextInt(8)]));
        actions.put("reduceIfEmpty(LongLongToLongFunction,long)",
                (random, map) -> view.apply(map).reduceIfEmpty((total, each) -> total + each, 77L));
        actions.put("averageIfEmpty(double)",
                (random, map) -> view.apply(map).averageIfEmpty(keyElement(random, range)));
        actions.put("medianIfEmpty(double)",
                (random, map) -> view.apply(map).medianIfEmpty(keyElement(random, range)));
        actions.put("containsAll(long[])",
                (random, map) -> view.apply(map).containsAll(keyElement(random, range), keyElement(random, range)));
        actions.put("containsAll(LongIterable)", (random, map) -> view.apply(map)
                .containsAll(LongSets.mutable.of(keyElement(random, range), keyElement(random, range))));
        actions.put("containsAny(long[])",
                (random, map) -> view.apply(map).containsAny(keyElement(random, range), keyElement(random, range)));
        actions.put("containsAny(LongIterable)", (random, map) -> view.apply(map)
                .containsAny(LongSets.mutable.of(keyElement(random, range), keyElement(random, range))));
        actions.put("containsNone(long[])",
                (random, map) ->
                        view.apply(map).containsNone(keyElement(random, range), keyElement(random, range)));
        actions.put("containsNone(LongIterable)", (random, map) -> view.apply(map)
                .containsNone(LongSets.mutable.of(keyElement(random, range), keyElement(random, range))));
    }

    private static void registerWrites(
            Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> actions,
            Function<MutableLongDoubleMap, MutableLongCollection> view, int range) {
        actions.put("add(long)", (random, map) -> view.apply(map).add(keyElement(random, range)));
        actions.put("addAll(long[])", (random, map) -> view.apply(map).addAll(keyElement(random, range)));
        actions.put("addAll(LongIterable)", (random, map) -> view.apply(map).addAll(LongSets.mutable.of(1, 2)));
        actions.put("remove(long)", (random, map) -> view.apply(map).remove(keyElement(random, range)));
        actions.put("removeAll(LongIterable)", (random, map) -> view.apply(map)
                .removeAll(LongSets.mutable.of(keyElement(random, range), keyElement(random, range))));
        actions.put("removeAll(long[])",
                (random, map) -> view.apply(map).removeAll(keyElement(random, range), keyElement(random, range)));
        actions.put("retainAll(LongIterable)", (random, map) -> view.apply(map)
                .retainAll(LongSets.mutable.of(
                        keyElement(random, range), keyElement(random, range), range / 2, range - 1)));
        actions.put("retainAll(long[])", (random, map) -> view.apply(map)
                .retainAll(keyElement(random, range), keyElement(random, range), range / 3, range - 2, range - 1));
        actions.put("removeIf(LongPredicate)", (random, map) -> {
            final int divisor = random.nextInt(range / 2) + 2;
            return view.apply(map).removeIf(each -> each % divisor == 0);
        });
        actions.put("clear()", (random, map) -> {
            if (random.nextInt(8) == 0) {
                view.apply(map).clear();
            }
            return null;
        });
        actions.put("with(long)", (random, map) -> view.apply(map).with(1));
        actions.put("without(long)", (random, map) -> view.apply(map).without(1));
        actions.put("withAll(LongIterable)", (random, map) -> view.apply(map).withAll(LongSets.mutable.of(1)));
        actions.put("withoutAll(LongIterable)",
                (random, map) -> view.apply(map).withoutAll(LongSets.mutable.of(1)));
        actions.put("asSynchronized()", (random, map) -> view.apply(map).asSynchronized());
        actions.put("asUnmodifiable()", (random, map) -> view.apply(map).asUnmodifiable());
        actions.put("toImmutable()", (random, map) -> view.apply(map).toImmutable());
    }

    private static void registerValueView(
            Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> actions,
            Function<MutableLongDoubleMap, MutableDoubleCollection> view, int range) {
        actions.put("doubleIterator()", (random, map) -> {
            final MutableDoubleList seen = DoubleLists.mutable.empty();
            final MutableDoubleIterator iterator = view.apply(map).doubleIterator();
            while (iterator.hasNext()) {
                seen.add(iterator.next());
            }
            return seen;
        });
        actions.put("toArray()", (random, map) -> view.apply(map).toArray());
        registerValueDefaults(actions, view, range);
        actions.put("newEmpty()", (random, map) -> view.apply(map).newEmpty());
        actions.put("contains(double)", (random, map) -> view.apply(map).contains(valueElement(random, range)));
        actions.put("each(DoubleProcedure)", (random, map) -> {
            final MutableDoubleList seen = DoubleLists.mutable.empty();
            view.apply(map).each(seen::add);
            return seen;
        });
        actions.put("select(DoublePredicate)", (random, map) -> view.apply(map).select(each -> each % 2 == 0));
        actions.put("reject(DoublePredicate)", (random, map) -> view.apply(map).reject(each -> each % 2 == 0));
        actions.put("collect(DoubleToObjectFunction)",
                (random, map) -> view.apply(map).collect(each -> Double.valueOf(each * 2)));
        actions.put("detectIfNone(DoublePredicate,double)", (random, map) -> {
            final double wanted = valueElement(random, range);
            return view.apply(map).detectIfNone(each -> each == wanted, ABSENT_MARKER);
        });
        actions.put("count(DoublePredicate)", (random, map) -> view.apply(map).count(each -> each > range / 2));
        actions.put("anySatisfy(DoublePredicate)",
                (random, map) -> view.apply(map).anySatisfy(each -> each > range - 2));
        actions.put("allSatisfy(DoublePredicate)",
                (random, map) -> view.apply(map).allSatisfy(each -> each < range - 2));
        actions.put("toList()", (random, map) -> view.apply(map).toList());
        actions.put("toSet()", (random, map) -> view.apply(map).toSet());
        actions.put("toBag()", (random, map) -> view.apply(map).toBag());
        actions.put("asLazy()", (random, map) -> view.apply(map).asLazy());
        actions.put("injectInto(Object,ObjectDoubleToObjectFunction)",
                (random, map) -> view.apply(map).injectInto(Double.valueOf(0L), (total, each) -> total + each));
        actions.put("sum()", (random, map) -> view.apply(map).sum());
        actions.put("max()", (random, map) -> view.apply(map).max());
        actions.put("maxIfEmpty(double)", (random, map) -> view.apply(map).maxIfEmpty(valueElement(random, range)));
        actions.put("min()", (random, map) -> view.apply(map).min());
        actions.put("minIfEmpty(double)", (random, map) -> view.apply(map).minIfEmpty(valueElement(random, range)));
        actions.put("average()", (random, map) -> view.apply(map).average());
        actions.put("median()", (random, map) -> view.apply(map).median());
        actions.put("toSortedArray()", (random, map) -> new OrderedResult(view.apply(map).toSortedArray()));
        actions.put("toSortedList()", (random, map) -> new OrderedResult(view.apply(map).toSortedList()));
        actions.put("size()", (random, map) -> view.apply(map).size());
        actions.put("appendString(Appendable,String,String,String)", (random, map) -> {
            final StringBuilder text = new StringBuilder();
            view.apply(map).appendString(text, "[", ",", "]");
            final String inner = text.substring(1, text.length() - 1);
            return Arrays.stream(inner.split(",")).sorted().toList();
        });
        registerValueWrites(actions, view, range);
    }

    private static void registerValueDefaults(
            Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> actions,
            Function<MutableLongDoubleMap, MutableDoubleCollection> view, int range) {
        actions.put("toArray(double[])", (random, map) -> view.apply(map).toArray(new double[random.nextInt(8)]));
        actions.put("reduceIfEmpty(DoubleDoubleToDoubleFunction,long)",
                (random, map) -> view.apply(map).reduceIfEmpty((total, each) -> total + each, 77L));
        actions.put("averageIfEmpty(double)",
                (random, map) -> view.apply(map).averageIfEmpty(valueElement(random, range)));
        actions.put("medianIfEmpty(double)",
                (random, map) -> view.apply(map).medianIfEmpty(valueElement(random, range)));
        actions.put("containsAll(double[])",
                (random, map) -> view.apply(map).containsAll(valueElement(random, range), valueElement(random, range)));
        actions.put("containsAll(DoubleIterable)", (random, map) -> view.apply(map)
                .containsAll(DoubleSets.mutable.of(valueElement(random, range), valueElement(random, range))));
        actions.put("containsAny(double[])",
                (random, map) -> view.apply(map).containsAny(valueElement(random, range), valueElement(random, range)));
        actions.put("containsAny(DoubleIterable)", (random, map) -> view.apply(map)
                .containsAny(DoubleSets.mutable.of(valueElement(random, range), valueElement(random, range))));
        actions.put("containsNone(double[])",
                (random, map) ->
                        view.apply(map).containsNone(valueElement(random, range), valueElement(random, range)));
        actions.put("containsNone(DoubleIterable)", (random, map) -> view.apply(map)
                .containsNone(DoubleSets.mutable.of(valueElement(random, range), valueElement(random, range))));
    }

    private static void registerValueWrites(
            Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> actions,
            Function<MutableLongDoubleMap, MutableDoubleCollection> view, int range) {
        actions.put("add(double)", (random, map) -> view.apply(map).add(valueElement(random, range)));
        actions.put("addAll(double[])", (random, map) -> view.apply(map).addAll(valueElement(random, range)));
        actions.put("addAll(DoubleIterable)", (random, map) -> view.apply(map).addAll(DoubleSets.mutable.of(1, 2)));
        actions.put("remove(double)", (random, map) -> view.apply(map).remove(valueElement(random, range)));
        actions.put("removeAll(DoubleIterable)", (random, map) -> view.apply(map)
                .removeAll(DoubleSets.mutable.of(valueElement(random, range), valueElement(random, range))));
        actions.put("removeAll(double[])",
                (random, map) -> view.apply(map).removeAll(valueElement(random, range), valueElement(random, range)));
        actions.put("retainAll(DoubleIterable)", (random, map) -> view.apply(map)
                .retainAll(DoubleSets.mutable.of(
                        valueElement(random, range), valueElement(random, range), range / 2, range - 1)));
        actions.put("retainAll(double[])", (random, map) -> view.apply(map)
                .retainAll(valueElement(random, range), valueElement(random, range), range / 3, range - 2, range - 1));
        actions.put("removeIf(DoublePredicate)", (random, map) -> {
            final int divisor = random.nextInt(range / 2) + 2;
            return view.apply(map).removeIf(each -> each % divisor == 0);
        });
        actions.put("clear()", (random, map) -> {
            if (random.nextInt(8) == 0) {
                view.apply(map).clear();
            }
            return null;
        });
        actions.put("with(double)", (random, map) -> view.apply(map).with(1));
        actions.put("without(double)", (random, map) -> view.apply(map).without(1));
        actions.put("withAll(DoubleIterable)", (random, map) -> view.apply(map).withAll(DoubleSets.mutable.of(1)));
        actions.put("withoutAll(DoubleIterable)",
                (random, map) -> view.apply(map).withoutAll(DoubleSets.mutable.of(1)));
        actions.put("asSynchronized()", (random, map) -> view.apply(map).asSynchronized());
        actions.put("asUnmodifiable()", (random, map) -> view.apply(map).asUnmodifiable());
        actions.put("toImmutable()", (random, map) -> view.apply(map).toImmutable());
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657, 46368, 75025, 121393})
    void everyStepAgreesWithEclipsesOwnViews(long seed) {
        final Random random = new Random(seed);
        final List<Map.Entry<String, BiFunction<Random, MutableLongDoubleMap, Object>>> keyCalls =
                new ArrayList<>(keySetActions.entrySet());
        final List<Map.Entry<String, BiFunction<Random, MutableLongDoubleMap, Object>>> valueCalls =
                new ArrayList<>(valuesActions.entrySet());
        final List<Map.Entry<String, BiFunction<Random, MutableLongDoubleMap, Object>>> mapCalls =
                new ArrayList<>(mapActions.entrySet());
        final EclipseLongDoubleConcurrentHashMap adapter = new EclipseLongDoubleConcurrentHashMap();
        final MutableLongDoubleMap reference = LongDoubleMaps.mutable.empty();
        for (int step = 0; step < STEPS; step++) {
            final int pool = random.nextInt(5);
            final List<Map.Entry<String, BiFunction<Random, MutableLongDoubleMap, Object>>> calls =
                    pool < 2 ? keyCalls : pool < 4 ? valueCalls : mapCalls;
            final Map.Entry<String, BiFunction<Random, MutableLongDoubleMap, Object>> call =
                    calls.get(random.nextInt(calls.size()));
            final long stepSeed = random.nextLong();
            final String where = "seed " + seed + ", step " + step + ", "
                    + (pool < 2 ? "keySet()." : pool < 4 ? "values()." : "map.") + call.getKey();
            final BiFunction<Random, MutableLongDoubleMap, Object> overOrder = pool < 2
                    ? keySetOverAdapterOrder.get(call.getKey())
                    : pool < 4 ? valuesOverAdapterOrder.get(call.getKey()) : null;
            final String expected = overOrder != null && DoubleIterableActions.dependsOnOrder(call.getKey())
                    ? EclipseLongDoubleConcurrentHashMapDifferentialTest.outcome(overOrder, stepSeed, adapter)
                    : EclipseLongDoubleConcurrentHashMapDifferentialTest.outcome(call.getValue(), stepSeed, reference);
            final String actual = EclipseLongDoubleConcurrentHashMapDifferentialTest.outcome(
                    call.getValue(), stepSeed, adapter);
            assertEquals(expected, actual, where);
            assertEquals(reference, adapter, where + ": reference.equals(adapter)");
            assertEquals(adapter, reference, where + ": adapter.equals(reference)");
            assertEquals(reference.keySet(), adapter.keySet(), where + ": reference.keySet().equals(...)");
            assertEquals(adapter.keySet(), reference.keySet(), where + ": adapter.keySet().equals(...)");
            assertEquals(reference.keySet().hashCode(), adapter.keySet().hashCode(), where + ": keySet hashCode");
            assertEquals(reference.size(), adapter.size(), where + ": size");
        }
    }

    private static MutableLongDoubleMap recordingMap(
            Object target, Set<String> mapRecorded, Set<String> keySetRecorded, Set<String> valuesRecorded) {
        return RecordingProxy.recording(MutableLongDoubleMap.class, target, mapRecorded, (method, result) -> {
            if (method.getName().equals("keySet")) {
                return RecordingProxy.recording(MutableLongSet.class, result, keySetRecorded);
            }
            if (method.getName().equals("values")) {
                return RecordingProxy.recording(MutableDoubleCollection.class, result, valuesRecorded);
            }
            return result;
        });
    }

    private void callEveryActionOnRecordingProxies(Set<String> keySetRecorded, Set<String> valuesRecorded) {
        final Set<String> mapRecorded = new TreeSet<>();
        for (long seed = 1; seed <= COVERAGE_SEEDS; seed++) {
            final Random random = new Random(seed);
            final MutableLongDoubleMap viaProxy = recordingMap(
                    new EclipseLongDoubleConcurrentHashMap(), mapRecorded, keySetRecorded, valuesRecorded);
            for (int fill = 0; fill < FILL; fill++) {
                viaProxy.put(keyElement(random, KEY_RANGE), valueElement(random, VALUE_RANGE));
            }
            for (Map<String, BiFunction<Random, MutableLongDoubleMap, Object>> actions
                    : List.of(keySetActions, valuesActions, mapActions)) {
                for (BiFunction<Random, MutableLongDoubleMap, Object> action : actions.values()) {
                    EclipseLongDoubleConcurrentHashMapDifferentialTest.outcome(action, random.nextLong(), viaProxy);
                }
            }
        }
    }

    @Test
    void theKeySetActionsCallEveryPublicMethodOfMutableLongSet() {
        final Set<String> keySetRecorded = new TreeSet<>();
        callEveryActionOnRecordingProxies(keySetRecorded, new TreeSet<>());
        final Set<String> missing = RecordingProxy.interfaceSignatures(MutableLongSet.class);
        missing.removeAll(keySetRecorded);
        assertEquals(new TreeSet<String>(), missing, "methods of MutableLongSet that no action called");
    }

    @Test
    void theValuesActionsCallEveryPublicMethodOfMutableDoubleCollection() {
        final Set<String> valuesRecorded = new TreeSet<>();
        callEveryActionOnRecordingProxies(new TreeSet<>(), valuesRecorded);
        final Set<String> missing = RecordingProxy.interfaceSignatures(MutableDoubleCollection.class);
        missing.removeAll(valuesRecorded);
        assertEquals(new TreeSet<String>(), missing, "methods of MutableDoubleCollection that no action called");
    }

    @Test
    void theKeyIteratorRejectsARemoveBeforeNextAndASecondRemove() {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        map.put(1, 10);
        map.put(2, 20);
        final MutableLongIterator iterator = map.keySet().longIterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(1, map.size());
    }

    @Test
    void theViewsAreLiveAndNewPerCall() {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        final MutableLongSet keys = map.keySet();
        final MutableDoubleCollection values = map.values();
        map.put(1, 10);
        map.put(2, 10);
        map.put(3, 30);
        assertEquals(3, keys.size());
        assertEquals(3, values.size());
        assertEquals(true, values.remove(10));
        assertEquals(1, map.size());
        assertEquals(true, keys.remove(keys.toArray()[0]));
        assertEquals(0, map.size());
        assertNotSame(map.keySet(), map.keySet());
        assertEquals("[]", keys.toString());
    }
}
