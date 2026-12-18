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
import org.eclipse.collections.api.collection.primitive.MutableIntCollection;
import org.eclipse.collections.api.factory.primitive.IntIntMaps;
import org.eclipse.collections.api.factory.primitive.IntLists;
import org.eclipse.collections.api.factory.primitive.IntSets;
import org.eclipse.collections.api.iterator.MutableIntIterator;
import org.eclipse.collections.api.list.primitive.MutableIntList;
import org.eclipse.collections.api.map.primitive.MutableIntIntMap;
import org.eclipse.collections.api.set.primitive.IntSet;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.j4work.collections.chm.eclipse.OrderedResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The live {@code keySet()} and {@code values()} of the adapter against those of Eclipse's own
 * {@code IntIntHashMap}: seeded random sequences in which each step is one method of the key set, of the values
 * collection or of the map, made with the same arguments on both maps through their views. A step passes when the
 * results agree (compared as in {@link EclipseIntIntConcurrentHashMapDifferentialTest}: by contents and by the
 * Eclipse interface of the result, not by its concrete class, and, for an action whose result depends on the
 * iteration order, against Eclipse's own list over the adapter's order, as that class describes) and the two maps and
 * their key sets are then equal. Two more tests record, through proxies of the map and of its two views, which methods
 * of {@code MutableIntSet} and {@code MutableIntCollection} the actions call, and fail naming every method that
 * none called. What is not compared is the liveness of the views beyond the writes made through them, which the
 * live-views tests cover.
 */
class EclipseIntIntKeySetAndValuesDifferentialTest {

    private static final int STEPS = 1500;
    private static final int KEY_RANGE = 64;
    private static final int VALUE_RANGE = 16;
    private static final int ABSENT_MARKER = -999;
    private static final int FILL = 20;
    private static final long COVERAGE_SEEDS = 32;
    private static final int SOME_KEYS = 8;

    private final Map<String, BiFunction<Random, MutableIntIntMap, Object>> keySetActions = new LinkedHashMap<>();
    private final Map<String, BiFunction<Random, MutableIntIntMap, Object>> valuesActions = new LinkedHashMap<>();
    private final Map<String, BiFunction<Random, MutableIntIntMap, Object>> mapActions = new LinkedHashMap<>();

    /**
     * The key set actions and the values actions as they are called on an Eclipse list that holds the elements in the
     * order in which the adapter walks them, for the actions whose result depends on that order.
     */
    private final Map<String, BiFunction<Random, MutableIntIntMap, Object>> keySetOverAdapterOrder =
            new LinkedHashMap<>();
    private final Map<String, BiFunction<Random, MutableIntIntMap, Object>> valuesOverAdapterOrder =
            new LinkedHashMap<>();

    private static int keyElement(Random random, int range) {
        return random.nextInt(range);
    }

    private static int valueElement(Random random, int range) {
        return random.nextInt(range);
    }

    private static MutableIntList keysInAdapterOrder(MutableIntIntMap map) {
        return IntLists.mutable.of(map.keySet().toArray());
    }

    private static MutableIntList valuesInAdapterOrder(MutableIntIntMap map) {
        return IntLists.mutable.of(map.values().toArray());
    }

    EclipseIntIntKeySetAndValuesDifferentialTest() {
        registerView(keySetActions, MutableIntIntMap::keySet, KEY_RANGE);
        registerView(keySetOverAdapterOrder, map -> keysInAdapterOrder(map), KEY_RANGE);
        registerView(valuesActions, MutableIntIntMap::values, VALUE_RANGE);
        registerView(valuesOverAdapterOrder, map -> valuesInAdapterOrder(map), VALUE_RANGE);
        IntIterableActions.register(keySetActions, MutableIntIntMap::keySet);
        IntIterableActions.register(valuesActions, MutableIntIntMap::values);
        IntIterableActions.register(keySetOverAdapterOrder, map -> keysInAdapterOrder(map));
        IntIterableActions.register(valuesOverAdapterOrder, map -> valuesInAdapterOrder(map));
        registerSetOperations();
        keySetActions.put("boxed()", (random, map) -> map.keySet().boxed());
        keySetActions.put("freeze()", (random, map) -> map.keySet().freeze());
        keySetActions.put("cartesianProduct(IntSet)", (random, map) -> map.keySet()
                .cartesianProduct(IntSets.mutable.of(keyElement(random, KEY_RANGE), keyElement(random, KEY_RANGE))));
        registerMapWrites();
        mapActions.put("keySet().intIterator().remove()", (random, map) -> {
            final int divisor = random.nextInt(KEY_RANGE / 2) + 2;
            final int remainder = random.nextInt(divisor);
            final MutableIntIterator iterator = map.keySet().intIterator();
            while (iterator.hasNext()) {
                if (iterator.next() % divisor == remainder) {
                    iterator.remove();
                }
            }
            return null;
        });
        mapActions.put("values().intIterator().remove()", (random, map) -> {
            final MutableIntIterator iterator = map.values().intIterator();
            while (iterator.hasNext()) {
                if (iterator.next() % 2 == 0) {
                    iterator.remove();
                }
            }
            return null;
        });
    }

    private void registerSetOperations() {
        keySetActions.put("union(IntSet)", (random, map) -> map.keySet().union(someKeys(random)));
        keySetActions.put("intersect(IntSet)", (random, map) -> map.keySet().intersect(someKeys(random)));
        keySetActions.put("difference(IntSet)", (random, map) -> map.keySet().difference(someKeys(random)));
        keySetActions.put("symmetricDifference(IntSet)",
                (random, map) -> map.keySet().symmetricDifference(someKeys(random)));
        keySetActions.put("isSubsetOf(IntSet)", (random, map) -> map.keySet().isSubsetOf(someKeys(random)));
        keySetActions.put("isProperSubsetOf(IntSet)",
                (random, map) -> map.keySet().isProperSubsetOf(someKeys(random)));
    }

    private static IntSet someKeys(Random random) {
        final MutableIntSet keys = IntSets.mutable.empty();
        for (int count = 0; count < SOME_KEYS; count++) {
            keys.add(keyElement(random, KEY_RANGE));
        }
        return keys;
    }

    private void registerMapWrites() {
        for (int copy = 0; copy < 4; copy++) {
            mapActions.put("put(int,int)" + copy, (random, map) -> {
                map.put(keyElement(random, KEY_RANGE), valueElement(random, VALUE_RANGE));
                return null;
            });
        }
        mapActions.put("addToValue(int,int)",
                (random, map) -> map.addToValue(keyElement(random, KEY_RANGE), valueElement(random, VALUE_RANGE)));
        mapActions.put("removeKey(int)", (random, map) -> {
            map.removeKey(keyElement(random, KEY_RANGE));
            return null;
        });
    }

    private static void registerView(
            Map<String, BiFunction<Random, MutableIntIntMap, Object>> actions,
            Function<MutableIntIntMap, MutableIntCollection> view, int range) {
        actions.put("intIterator()", (random, map) -> {
            final MutableIntList seen = IntLists.mutable.empty();
            final MutableIntIterator iterator = view.apply(map).intIterator();
            while (iterator.hasNext()) {
                seen.add(iterator.next());
            }
            return seen;
        });
        actions.put("toArray()", (random, map) -> view.apply(map).toArray());
        registerDefaults(actions, view, range);
        actions.put("newEmpty()", (random, map) -> view.apply(map).newEmpty());
        actions.put("contains(int)", (random, map) -> view.apply(map).contains(keyElement(random, range)));
        actions.put("each(IntProcedure)", (random, map) -> {
            final MutableIntList seen = IntLists.mutable.empty();
            view.apply(map).each(seen::add);
            return seen;
        });
        actions.put("select(IntPredicate)", (random, map) -> view.apply(map).select(each -> each % 2 == 0));
        actions.put("reject(IntPredicate)", (random, map) -> view.apply(map).reject(each -> each % 2 == 0));
        actions.put("collect(IntToObjectFunction)",
                (random, map) -> view.apply(map).collect(each -> Integer.valueOf(each * 2)));
        actions.put("detectIfNone(IntPredicate,int)", (random, map) -> {
            final int wanted = keyElement(random, range);
            return view.apply(map).detectIfNone(each -> each == wanted, ABSENT_MARKER);
        });
        actions.put("count(IntPredicate)", (random, map) -> view.apply(map).count(each -> each > range / 2));
        actions.put("anySatisfy(IntPredicate)",
                (random, map) -> view.apply(map).anySatisfy(each -> each > range - 2));
        actions.put("allSatisfy(IntPredicate)",
                (random, map) -> view.apply(map).allSatisfy(each -> each < range - 2));
        actions.put("toList()", (random, map) -> view.apply(map).toList());
        actions.put("toSet()", (random, map) -> view.apply(map).toSet());
        actions.put("toBag()", (random, map) -> view.apply(map).toBag());
        actions.put("asLazy()", (random, map) -> view.apply(map).asLazy());
        actions.put("injectInto(Object,ObjectIntToObjectFunction)",
                (random, map) -> view.apply(map).injectInto(Long.valueOf(0L), (total, each) -> total + each));
        actions.put("sum()", (random, map) -> view.apply(map).sum());
        actions.put("max()", (random, map) -> view.apply(map).max());
        actions.put("maxIfEmpty(int)", (random, map) -> view.apply(map).maxIfEmpty(keyElement(random, range)));
        actions.put("min()", (random, map) -> view.apply(map).min());
        actions.put("minIfEmpty(int)", (random, map) -> view.apply(map).minIfEmpty(keyElement(random, range)));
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
            Map<String, BiFunction<Random, MutableIntIntMap, Object>> actions,
            Function<MutableIntIntMap, MutableIntCollection> view, int range) {
        actions.put("toArray(int[])", (random, map) -> view.apply(map).toArray(new int[random.nextInt(8)]));
        actions.put("reduceIfEmpty(LongIntToLongFunction,long)",
                (random, map) -> view.apply(map).reduceIfEmpty((total, each) -> total + each, 77L));
        actions.put("averageIfEmpty(double)",
                (random, map) -> view.apply(map).averageIfEmpty(keyElement(random, range)));
        actions.put("medianIfEmpty(double)",
                (random, map) -> view.apply(map).medianIfEmpty(keyElement(random, range)));
        actions.put("containsAll(int[])",
                (random, map) -> view.apply(map).containsAll(keyElement(random, range), keyElement(random, range)));
        actions.put("containsAll(IntIterable)", (random, map) -> view.apply(map)
                .containsAll(IntSets.mutable.of(keyElement(random, range), keyElement(random, range))));
        actions.put("containsAny(int[])",
                (random, map) -> view.apply(map).containsAny(keyElement(random, range), keyElement(random, range)));
        actions.put("containsAny(IntIterable)", (random, map) -> view.apply(map)
                .containsAny(IntSets.mutable.of(keyElement(random, range), keyElement(random, range))));
        actions.put("containsNone(int[])",
                (random, map) ->
                        view.apply(map).containsNone(keyElement(random, range), keyElement(random, range)));
        actions.put("containsNone(IntIterable)", (random, map) -> view.apply(map)
                .containsNone(IntSets.mutable.of(keyElement(random, range), keyElement(random, range))));
    }

    private static void registerWrites(
            Map<String, BiFunction<Random, MutableIntIntMap, Object>> actions,
            Function<MutableIntIntMap, MutableIntCollection> view, int range) {
        actions.put("add(int)", (random, map) -> view.apply(map).add(keyElement(random, range)));
        actions.put("addAll(int[])", (random, map) -> view.apply(map).addAll(keyElement(random, range)));
        actions.put("addAll(IntIterable)", (random, map) -> view.apply(map).addAll(IntSets.mutable.of(1, 2)));
        actions.put("remove(int)", (random, map) -> view.apply(map).remove(keyElement(random, range)));
        actions.put("removeAll(IntIterable)", (random, map) -> view.apply(map)
                .removeAll(IntSets.mutable.of(keyElement(random, range), keyElement(random, range))));
        actions.put("removeAll(int[])",
                (random, map) -> view.apply(map).removeAll(keyElement(random, range), keyElement(random, range)));
        actions.put("retainAll(IntIterable)", (random, map) -> view.apply(map)
                .retainAll(IntSets.mutable.of(
                        keyElement(random, range), keyElement(random, range), range / 2, range - 1)));
        actions.put("retainAll(int[])", (random, map) -> view.apply(map)
                .retainAll(keyElement(random, range), keyElement(random, range), range / 3, range - 2, range - 1));
        actions.put("removeIf(IntPredicate)", (random, map) -> {
            final int divisor = random.nextInt(range / 2) + 2;
            return view.apply(map).removeIf(each -> each % divisor == 0);
        });
        actions.put("clear()", (random, map) -> {
            if (random.nextInt(8) == 0) {
                view.apply(map).clear();
            }
            return null;
        });
        actions.put("with(int)", (random, map) -> view.apply(map).with(1));
        actions.put("without(int)", (random, map) -> view.apply(map).without(1));
        actions.put("withAll(IntIterable)", (random, map) -> view.apply(map).withAll(IntSets.mutable.of(1)));
        actions.put("withoutAll(IntIterable)",
                (random, map) -> view.apply(map).withoutAll(IntSets.mutable.of(1)));
        actions.put("asSynchronized()", (random, map) -> view.apply(map).asSynchronized());
        actions.put("asUnmodifiable()", (random, map) -> view.apply(map).asUnmodifiable());
        actions.put("toImmutable()", (random, map) -> view.apply(map).toImmutable());
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657, 46368, 75025, 121393})
    void everyStepAgreesWithEclipsesOwnViews(long seed) {
        final Random random = new Random(seed);
        final List<Map.Entry<String, BiFunction<Random, MutableIntIntMap, Object>>> keyCalls =
                new ArrayList<>(keySetActions.entrySet());
        final List<Map.Entry<String, BiFunction<Random, MutableIntIntMap, Object>>> valueCalls =
                new ArrayList<>(valuesActions.entrySet());
        final List<Map.Entry<String, BiFunction<Random, MutableIntIntMap, Object>>> mapCalls =
                new ArrayList<>(mapActions.entrySet());
        final EclipseIntIntConcurrentHashMap adapter = new EclipseIntIntConcurrentHashMap();
        final MutableIntIntMap reference = IntIntMaps.mutable.empty();
        for (int step = 0; step < STEPS; step++) {
            final int pool = random.nextInt(5);
            final List<Map.Entry<String, BiFunction<Random, MutableIntIntMap, Object>>> calls =
                    pool < 2 ? keyCalls : pool < 4 ? valueCalls : mapCalls;
            final Map.Entry<String, BiFunction<Random, MutableIntIntMap, Object>> call =
                    calls.get(random.nextInt(calls.size()));
            final long stepSeed = random.nextLong();
            final String where = "seed " + seed + ", step " + step + ", "
                    + (pool < 2 ? "keySet()." : pool < 4 ? "values()." : "map.") + call.getKey();
            final BiFunction<Random, MutableIntIntMap, Object> overOrder = pool < 2
                    ? keySetOverAdapterOrder.get(call.getKey())
                    : pool < 4 ? valuesOverAdapterOrder.get(call.getKey()) : null;
            final String expected = overOrder != null && IntIterableActions.dependsOnOrder(call.getKey())
                    ? EclipseIntIntConcurrentHashMapDifferentialTest.outcome(overOrder, stepSeed, adapter)
                    : EclipseIntIntConcurrentHashMapDifferentialTest.outcome(call.getValue(), stepSeed, reference);
            final String actual = EclipseIntIntConcurrentHashMapDifferentialTest.outcome(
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

    private static MutableIntIntMap recordingMap(
            Object target, Set<String> mapRecorded, Set<String> keySetRecorded, Set<String> valuesRecorded) {
        return RecordingProxy.recording(MutableIntIntMap.class, target, mapRecorded, (method, result) -> {
            if (method.getName().equals("keySet")) {
                return RecordingProxy.recording(MutableIntSet.class, result, keySetRecorded);
            }
            if (method.getName().equals("values")) {
                return RecordingProxy.recording(MutableIntCollection.class, result, valuesRecorded);
            }
            return result;
        });
    }

    private void callEveryActionOnRecordingProxies(Set<String> keySetRecorded, Set<String> valuesRecorded) {
        final Set<String> mapRecorded = new TreeSet<>();
        for (long seed = 1; seed <= COVERAGE_SEEDS; seed++) {
            final Random random = new Random(seed);
            final MutableIntIntMap viaProxy = recordingMap(
                    new EclipseIntIntConcurrentHashMap(), mapRecorded, keySetRecorded, valuesRecorded);
            for (int fill = 0; fill < FILL; fill++) {
                viaProxy.put(keyElement(random, KEY_RANGE), valueElement(random, VALUE_RANGE));
            }
            for (Map<String, BiFunction<Random, MutableIntIntMap, Object>> actions
                    : List.of(keySetActions, valuesActions, mapActions)) {
                for (BiFunction<Random, MutableIntIntMap, Object> action : actions.values()) {
                    EclipseIntIntConcurrentHashMapDifferentialTest.outcome(action, random.nextLong(), viaProxy);
                }
            }
        }
    }

    @Test
    void theKeySetActionsCallEveryPublicMethodOfMutableIntSet() {
        final Set<String> keySetRecorded = new TreeSet<>();
        callEveryActionOnRecordingProxies(keySetRecorded, new TreeSet<>());
        final Set<String> missing = RecordingProxy.interfaceSignatures(MutableIntSet.class);
        missing.removeAll(keySetRecorded);
        assertEquals(new TreeSet<String>(), missing, "methods of MutableIntSet that no action called");
    }

    @Test
    void theValuesActionsCallEveryPublicMethodOfMutableIntCollection() {
        final Set<String> valuesRecorded = new TreeSet<>();
        callEveryActionOnRecordingProxies(new TreeSet<>(), valuesRecorded);
        final Set<String> missing = RecordingProxy.interfaceSignatures(MutableIntCollection.class);
        missing.removeAll(valuesRecorded);
        assertEquals(new TreeSet<String>(), missing, "methods of MutableIntCollection that no action called");
    }

    @Test
    void theKeyIteratorRejectsARemoveBeforeNextAndASecondRemove() {
        final EclipseIntIntConcurrentHashMap map = new EclipseIntIntConcurrentHashMap();
        map.put(1, 10);
        map.put(2, 20);
        final MutableIntIterator iterator = map.keySet().intIterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(1, map.size());
    }

    @Test
    void theViewsAreLiveAndNewPerCall() {
        final EclipseIntIntConcurrentHashMap map = new EclipseIntIntConcurrentHashMap();
        final MutableIntSet keys = map.keySet();
        final MutableIntCollection values = map.values();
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
