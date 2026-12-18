// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Pattern;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.impl.map.mutable.primitive.LongObjectHashMap;
import org.j4work.collections.chm.eclipse.OrderedResult;
import org.j4work.collections.chm.eclipse.StoredNullGuard;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The live {@code keySet()} and {@code values()} of the adapter against those of Eclipse's own
 * {@code LongObjectHashMap}: seeded random sequences in which each step is one method of the key set, of the values
 * collection or of the map, made with the same arguments on both maps through their views. The values of the map are
 * strings and nulls. A step passes when the results agree (compared as in
 * {@link EclipseLongObjectConcurrentHashMapDifferentialTest}: by contents and by the Eclipse interface of the result,
 * not by its concrete class, and, for a key set action whose result depends on the iteration order, against Eclipse's
 * own list over the adapter's order) and the two maps and their key sets are then equal. The actions on the values
 * collection are those of {@code java.util.Collection}, each compared with Eclipse's own values collection, among them
 * the removal through the iterator, which removes the entry that the iterator last returned. A removal of one value
 * through {@code remove(Object)} is made only after all but one entry of that value are removed, because Eclipse's
 * collection removes the first entry that it meets and the two maps meet entries in different orders. The removal by
 * value ({@code remove(Object)} and {@code removeAll(Collection)} of the values collection) is held to a reference
 * written in the test instead, because Eclipse's own collection may throw for a stored null; one more test builds a
 * state in which it does. Two more tests
 * record, through proxies of the map, of its key set and of its values collection, which methods of
 * {@code MutableLongSet} and {@code Collection} the actions call, and fail naming every method that none called.
 * What is not compared is the liveness of the views beyond the writes made through them, which the live-views tests
 * cover.
 */
class EclipseLongObjectKeySetAndValuesDifferentialTest {

    private static final int STEPS = 1500;
    private static final int KEY_RANGE = 64;
    private static final int VALUE_RANGE = 16;
    private static final int NULL_ONE_IN = 6;
    private static final int ABSENT_MARKER = -999;
    private static final int FILL = 20;
    private static final long COVERAGE_SEEDS = 32;
    private static final int SOME_KEYS = 8;
    private static final int ACTION_KINDS = 4;
    private static final int REMOVE_ONE = 0;
    private static final int REMOVE_EACH = 1;
    /**
     * The actions of the values collection that Eclipse's own collection fails on when a null is stored (see the test
     * of the removal by value), kept out of the general test, which compares with Eclipse's collection.
     */
    private static final Set<String> REMOVAL_BY_VALUE = Set.of("remove(Object)", "removeAll(Collection)");
    /**
     * Added to a key in some steps, so that it lies beyond the range of an int.
     */
    private static final long BEYOND_INT = 4_294_967_296L;
    private static final int BEYOND_INT_ONE_IN = 3;

    private final Map<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> keySetActions =
            new LinkedHashMap<>();
    private final Map<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> valuesActions =
            new LinkedHashMap<>();
    private final Map<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> mapActions =
            new LinkedHashMap<>();

    /**
     * The key set actions as they are called on an Eclipse list that holds the keys in the order in which the adapter
     * walks them, for the actions whose result depends on that order.
     */
    private final Map<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>
            keySetOverAdapterOrder = new LinkedHashMap<>();

    private static long keyElement(Random random, int range) {
        return random.nextInt(range) + (random.nextInt(BEYOND_INT_ONE_IN) == 0 ? BEYOND_INT : 0L);
    }

    @Nullable
    private static String valueElement(Random random) {
        return random.nextInt(NULL_ONE_IN) == 0 ? null : "v" + random.nextInt(VALUE_RANGE);
    }

    private static MutableLongList keysInAdapterOrder(MutableLongObjectMap<? extends @Nullable String> map) {
        return LongLists.mutable.of(map.keySet().toArray());
    }

    private static boolean isEqual(@Nullable String each, @Nullable String wanted) {
        StoredNullGuard.check(each);
        return Objects.equals(each, wanted);
    }

    private static boolean isOdd(@Nullable String each) {
        StoredNullGuard.check(each);
        return each != null && Math.floorMod(each.hashCode(), 2) == 1;
    }

    EclipseLongObjectKeySetAndValuesDifferentialTest() {
        registerKeyView(keySetActions, MutableLongObjectMap::keySet, KEY_RANGE);
        registerKeyView(keySetOverAdapterOrder, map -> keysInAdapterOrder(map), KEY_RANGE);
        LongIterableActions.register(keySetActions, MutableLongObjectMap::keySet);
        LongIterableActions.register(keySetOverAdapterOrder, map -> keysInAdapterOrder(map));
        registerSetOperations();
        keySetActions.put("boxed()", (random, map) -> map.keySet().boxed());
        keySetActions.put("freeze()", (random, map) -> map.keySet().freeze());
        keySetActions.put("cartesianProduct(LongSet)", (random, map) -> map.keySet()
                .cartesianProduct(LongSets.mutable.of(keyElement(random, KEY_RANGE), keyElement(random, KEY_RANGE))));
        registerValuesActions();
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
            mapActions.put("put(long,Object)" + copy, (random, map) -> {
                map.put(keyElement(random, KEY_RANGE), valueElement(random));
                return null;
            });
        }
        mapActions.put("removeKey(long)", (random, map) -> {
            map.removeKey(keyElement(random, KEY_RANGE));
            return null;
        });
    }

    /**
     * The actions on the values collection, which is a {@code java.util.Collection}: each takes the collection from the
     * map it is called on, so that the proxy of the map records the calls.
     */
    private void registerValuesActions() {
        valuesActions.put("iterator()", (random, map) -> readAll(map.values().iterator()));
        valuesActions.put("iterator().remove()", (random, map) -> {
            final int divisor = random.nextInt(VALUE_RANGE / 2) + 2;
            return removeSome(map.values().iterator(), valueElement(random), divisor);
        });
        valuesActions.put("size()", (random, map) -> map.values().size());
        valuesActions.put("isEmpty()", (random, map) -> map.values().isEmpty());
        valuesActions.put("contains(Object)", (random, map) -> map.values().contains(valueElement(random)));
        valuesActions.put("containsAll(Collection)", (random, map) -> map.values()
                .containsAll(Lists.mutable.with(valueElement(random), valueElement(random))));
        valuesActions.put("toArray()", (random, map) -> map.values().toArray());
        valuesActions.put("toArray(Object[])",
                (random, map) -> map.values().toArray(new @Nullable String[random.nextInt(8)]));
        valuesActions.put("toArray(IntFunction)",
                (random, map) -> map.values().toArray(size -> new @Nullable String[size]));
        valuesActions.put("stream()", (random, map) -> map.values().stream());
        valuesActions.put("parallelStream()", (random, map) -> map.values().parallelStream());
        valuesActions.put("spliterator()", (random, map) -> map.values().spliterator());
        valuesActions.put("forEach(Consumer)", (random, map) -> {
            final List<@Nullable String> seen = new ArrayList<>();
            map.values().forEach(each -> seen.add(StoredNullGuard.check(each)));
            return seen;
        });
        valuesActions.put("add(Object)", (random, map) -> map.values().add(valueElement(random)));
        valuesActions.put("addAll(Collection)", (random, map) -> map.values().addAll(Lists.mutable.with("x")));
        valuesActions.put("remove(Object)", (random, map) -> {
            final String wanted = valueElement(random);
            removeAllButOneEntryWithTheValue(map, wanted);
            return map.values().remove(wanted);
        });
        valuesActions.put("removeAll(Collection)", (random, map) -> map.values()
                .removeAll(Lists.mutable.with(valueElement(random), valueElement(random))));
        valuesActions.put("retainAll(Collection)", (random, map) -> {
            if (random.nextInt(4) != 0) {
                return false;
            }
            return map.values().retainAll(Lists.mutable.with(valueElement(random), valueElement(random),
                    valueElement(random), valueElement(random)));
        });
        valuesActions.put("removeIf(Predicate)", (random, map) -> map.values().removeIf(each -> isOdd(each)));
        valuesActions.put("clear()", (random, map) -> {
            if (random.nextInt(8) == 0) {
                map.values().clear();
            }
            return null;
        });
    }

    private static List<@Nullable String> readAll(Iterator<? extends @Nullable String> iterator) {
        final List<@Nullable String> seen = new ArrayList<>();
        while (iterator.hasNext()) {
            seen.add(StoredNullGuard.check(iterator.next()));
        }
        return seen;
    }

    /**
     * Removes through the iterator every element that equals the wanted one or whose length is a multiple of the
     * divisor, and returns how many it removed.
     */
    private static int removeSome(Iterator<? extends @Nullable String> iterator, @Nullable String wanted, int divisor) {
        int removed = 0;
        while (iterator.hasNext()) {
            final String each = iterator.next();
            if (isEqual(each, wanted) || (each != null && each.length() % divisor == 0)) {
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    /**
     * Removes every entry whose value is the wanted one except the entry with the smallest key, so that the value is
     * held by one entry at most and a removal of that value removes the same entry from either map.
     */
    private static void removeAllButOneEntryWithTheValue(
            MutableLongObjectMap<? extends @Nullable String> map, @Nullable String wanted) {
        final MutableLongList keys = LongLists.mutable.empty();
        map.forEachKeyValue((key, each) -> {
            if (isEqual(each, wanted)) {
                keys.add(key);
            }
        });
        keys.sortThis();
        for (int index = 1; index < keys.size(); index++) {
            map.removeKey(keys.get(index));
        }
    }

    private static void registerKeyView(
            Map<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> actions,
            Function<MutableLongObjectMap<? extends @Nullable String>, MutableLongCollection> view, int range) {
        actions.put("longIterator()", (random, map) -> {
            final MutableLongList seen = LongLists.mutable.empty();
            final MutableLongIterator iterator = view.apply(map).longIterator();
            while (iterator.hasNext()) {
                seen.add(iterator.next());
            }
            return seen;
        });
        actions.put("toArray()", (random, map) -> view.apply(map).toArray());
        registerKeyDefaults(actions, view, range);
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
        registerKeyWrites(actions, view, range);
    }

    private static void registerKeyDefaults(
            Map<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> actions,
            Function<MutableLongObjectMap<? extends @Nullable String>, MutableLongCollection> view, int range) {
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

    private static void registerKeyWrites(
            Map<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> actions,
            Function<MutableLongObjectMap<? extends @Nullable String>, MutableLongCollection> view, int range) {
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

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657, 46368, 75025, 121393})
    void everyStepAgreesWithEclipsesOwnViews(long seed) {
        final List<Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>> valueCalls =
                valuesActions.entrySet().stream().filter(call -> !REMOVAL_BY_VALUE.contains(call.getKey())).toList();
        assertSteps(seed, new ArrayList<>(keySetActions.entrySet()), valueCalls,
                new ArrayList<>(mapActions.entrySet()));
    }

    /**
     * The removal by value from the values collection against a reference written here, because Eclipse's own
     * collection compares by {@code element.equals(argument)} and throws for a stored null that it meets first. The
     * adapter skips a stored null and removes one entry per argument that some entry holds. The reference is the
     * multiset of the values before the step: each argument that is in it removes one occurrence and counts as one
     * removal. A step passes when the answer is true exactly when some argument removed an occurrence, exactly that
     * many entries left, the values of the entries that left are those arguments, and the values that remain are the
     * reference multiset. Eclipse's map is the model of the content: it then loses the entries with the same keys as
     * the adapter, because which of several equal values is removed may differ between the two tables. Writes to the
     * map are made on both and compared as in the general test.
     */
    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657, 46368, 75025, 121393})
    void everyStepOfTheRemovalByValueAgreesWithEclipsesOwnValues(long seed) {
        final List<Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>> writes =
                new ArrayList<>(mapActions.entrySet());
        final Random random = new Random(seed);
        final EclipseLongObjectConcurrentHashMap<@Nullable String> adapter =
                new EclipseLongObjectConcurrentHashMap<>();
        final MutableLongObjectMap<@Nullable String> reference = new LongObjectHashMap<>();
        for (int step = 0; step < STEPS; step++) {
            final int kind = random.nextInt(ACTION_KINDS);
            final String where = "seed " + seed + ", step " + step + ", kind " + kind;
            if (kind == REMOVE_ONE || kind == REMOVE_EACH) {
                assertRemovalByValue(kind == REMOVE_EACH, random, where, adapter, reference);
            } else {
                final Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> write =
                        writes.get(random.nextInt(writes.size()));
                final long stepSeed = random.nextLong();
                assertEquals(
                        EclipseLongObjectConcurrentHashMapDifferentialTest.outcome(
                                write.getValue(), stepSeed, reference),
                        EclipseLongObjectConcurrentHashMapDifferentialTest.outcome(
                                write.getValue(), stepSeed, adapter),
                        where + ", map." + write.getKey());
            }
            assertEquals(reference, adapter, where + ": reference.equals(adapter)");
            assertEquals(adapter, reference, where + ": adapter.equals(reference)");
        }
    }

    private static void assertRemovalByValue(
            boolean removeEach, Random random, String where,
            EclipseLongObjectConcurrentHashMap<@Nullable String> adapter,
            MutableLongObjectMap<@Nullable String> reference) {
        final MutableLongObjectMap<@Nullable String> before = new LongObjectHashMap<>();
        before.putAll(adapter);
        final List<@Nullable String> arguments = new ArrayList<>();
        arguments.add(valueElement(random));
        if (removeEach) {
            arguments.add(valueElement(random));
        }
        final MutableBag<@Nullable String> expectedRemaining = Bags.mutable.empty();
        expectedRemaining.addAll(before.values());
        final MutableBag<@Nullable String> expectedRemoved = Bags.mutable.empty();
        for (final String argument : arguments) {
            if (expectedRemaining.remove(argument)) {
                expectedRemoved.add(argument);
            }
        }
        final boolean answer = removeEach
                ? adapter.values().removeAll(arguments)
                : adapter.values().remove(arguments.get(0));
        assertEquals(!expectedRemoved.isEmpty(), answer, where + ": answer for " + arguments + " over " + before);
        final MutableLongSet removedKeys = LongSets.mutable.withAll(before.keySet());
        removedKeys.removeAll(adapter.keySet());
        assertEquals(expectedRemoved.size(), removedKeys.size(), where + ": entries that left");
        final MutableBag<@Nullable String> removed = Bags.mutable.empty();
        final MutableLongIterator keys = removedKeys.longIterator();
        while (keys.hasNext()) {
            final long key = keys.next();
            removed.add(before.get(key));
            reference.removeKey(key);
        }
        assertEquals(expectedRemoved, removed, where + ": values of the entries that left");
        final MutableBag<@Nullable String> remaining = Bags.mutable.empty();
        remaining.addAll(adapter.values());
        assertEquals(expectedRemaining, remaining, where + ": values that remain");
        assertEquals(before.size() - expectedRemoved.size(), adapter.size(), where + ": size");
    }

    /**
     * Eclipse's own values collection throws a {@code NullPointerException} when {@code remove(Object)} meets a stored
     * null before the value, and so does its {@code removeAll(Collection)}. Two keys hold a null and a string; one of
     * the two ways to place them puts the null first in Eclipse's walk, which the test finds by reading that walk,
     * and fails if neither does. There Eclipse throws and the adapter removes the entry and answers true.
     */
    @Test
    void eclipsesOwnValuesThrowWhereTheAdapterRemovesAndAnswers() {
        int nullFirst = 0;
        for (int candidate = 1; candidate <= 2; candidate++) {
            final int nullKey = candidate;
            final MutableLongObjectMap<@Nullable String> eclipse = new LongObjectHashMap<>();
            putTwoEntries(eclipse, nullKey);
            if (eclipse.values().iterator().next() != null) {
                continue;
            }
            nullFirst++;
            assertThrows(NullPointerException.class, () -> eclipse.values().remove("x"));
            final MutableLongObjectMap<@Nullable String> otherEclipse = new LongObjectHashMap<>();
            putTwoEntries(otherEclipse, nullKey);
            assertThrows(NullPointerException.class, () -> otherEclipse.values().removeAll(List.of("x")));
            final EclipseLongObjectConcurrentHashMap<@Nullable String> single =
                    new EclipseLongObjectConcurrentHashMap<>();
            putTwoEntries(single, nullKey);
            assertTrue(single.values().remove("x"));
            assertEquals(1, single.size());
            assertTrue(single.containsKey(nullKey));
            assertNull(single.get(nullKey));
            final EclipseLongObjectConcurrentHashMap<@Nullable String> each =
                    new EclipseLongObjectConcurrentHashMap<>();
            putTwoEntries(each, nullKey);
            assertTrue(each.values().removeAll(List.of("x")));
            assertEquals(1, each.size());
            assertTrue(each.containsKey(nullKey));
        }
        assertTrue(nullFirst > 0, "no placement of the null put it first in Eclipse's walk");
    }

    private static void putTwoEntries(MutableLongObjectMap<@Nullable String> map, int nullKey) {
        map.put(nullKey, null);
        map.put(3 - nullKey, "x");
    }

    private void assertSteps(
            long seed,
            List<Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>> keyCalls,
            List<Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>> valueCalls,
            List<Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>> mapCalls) {
        final Random random = new Random(seed);
        final EclipseLongObjectConcurrentHashMap<@Nullable String> adapter =
                new EclipseLongObjectConcurrentHashMap<>();
        final MutableLongObjectMap<@Nullable String> reference = new LongObjectHashMap<>();
        for (int step = 0; step < STEPS; step++) {
            final int pool = random.nextInt(5);
            final List<Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>>
                    calls = pool < 2 ? keyCalls : pool < 4 ? valueCalls : mapCalls;
            final Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> call =
                    calls.get(random.nextInt(calls.size()));
            final long stepSeed = random.nextLong();
            final String where = "seed " + seed + ", step " + step + ", "
                    + (pool < 2 ? "keySet()." : pool < 4 ? "values()." : "map.") + call.getKey();
            final BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object> overOrder =
                    pool < 2 ? keySetOverAdapterOrder.get(call.getKey()) : null;
            final String expected = overOrder != null && LongIterableActions.dependsOnOrder(call.getKey())
                    ? EclipseLongObjectConcurrentHashMapDifferentialTest.outcome(overOrder, stepSeed, adapter)
                    : EclipseLongObjectConcurrentHashMapDifferentialTest.outcome(
                            call.getValue(), stepSeed, reference);
            final String actual = EclipseLongObjectConcurrentHashMapDifferentialTest.outcome(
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

    private static MutableLongObjectMap<@Nullable String> recordingMap(
            Object target, Set<String> mapRecorded, Set<String> keySetRecorded, Set<String> valuesRecorded) {
        // the proxy implements the raw interface; it forwards to a map that holds strings and nulls
        @SuppressWarnings("unchecked") final MutableLongObjectMap<@Nullable String> viaProxy =
                RecordingProxy.recording(MutableLongObjectMap.class, target, mapRecorded, (method, result) -> {
                    if (method.getName().equals("keySet")) {
                        return RecordingProxy.recording(MutableLongSet.class, result, keySetRecorded);
                    }
                    if (method.getName().equals("values")) {
                        return RecordingProxy.recording(Collection.class, result, valuesRecorded);
                    }
                    return result;
                });
        return viaProxy;
    }

    private void callEveryActionOnRecordingProxies(Set<String> keySetRecorded, Set<String> valuesRecorded) {
        final Set<String> mapRecorded = new TreeSet<>();
        for (long seed = 1; seed <= COVERAGE_SEEDS; seed++) {
            final Random random = new Random(seed);
            final EclipseLongObjectConcurrentHashMap<@Nullable String> adapter =
                    new EclipseLongObjectConcurrentHashMap<>();
            final MutableLongObjectMap<@Nullable String> viaProxy =
                    recordingMap(adapter, mapRecorded, keySetRecorded, valuesRecorded);
            for (int fill = 0; fill < FILL; fill++) {
                viaProxy.put(keyElement(random, KEY_RANGE), valueElement(random));
            }
            for (Map<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> actions
                    : List.of(keySetActions, valuesActions, mapActions)) {
                for (BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object> action : actions.values()) {
                    EclipseLongObjectConcurrentHashMapDifferentialTest.outcome(action, random.nextLong(), viaProxy);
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
    void theValuesActionsCallEveryPublicMethodOfCollection() {
        final Set<String> valuesRecorded = new TreeSet<>();
        callEveryActionOnRecordingProxies(new TreeSet<>(), valuesRecorded);
        final Set<String> missing = RecordingProxy.interfaceSignatures(Collection.class);
        missing.removeAll(valuesRecorded);
        assertEquals(new TreeSet<String>(), missing, "methods of Collection that no action called");
    }

    @Test
    void theKeyIteratorRejectsARemoveBeforeNextAndASecondRemove() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = new EclipseLongObjectConcurrentHashMap<>();
        map.put(1, "a");
        map.put(2, "b");
        final MutableLongIterator iterator = map.keySet().longIterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(1, map.size());
    }

    @Test
    void theValuesIteratorRejectsARemoveBeforeNextAndASecondRemove() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = new EclipseLongObjectConcurrentHashMap<>();
        map.put(1, "a");
        map.put(2, null);
        final Iterator<@Nullable String> iterator = map.values().iterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        iterator.next();
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(1, map.size());
    }

    @Test
    void theValuesIteratorRemovesExactlyTheEntryItLastReturned() {
        final @Nullable String[] values = {"a", "a", "a", null, null, "b"};
        for (int position = 0; position < values.length; position++) {
            assertRemovalOfTheEntryAtThePosition(new EclipseLongObjectConcurrentHashMap<>(), values, position);
            assertRemovalOfTheEntryAtThePosition(new LongObjectHashMap<>(), values, position);
        }
    }

    private static void assertRemovalOfTheEntryAtThePosition(
            MutableLongObjectMap<@Nullable String> map, @Nullable String[] values, int position) {
        for (int index = 0; index < values.length; index++) {
            map.put(index, values[index]);
        }
        final MutableBag<@Nullable String> expected = Bags.mutable.empty();
        expected.addAll(Arrays.asList(values));
        final Iterator<@Nullable String> iterator = map.values().iterator();
        for (int index = 0; index <= position; index++) {
            final String returned = iterator.next();
            if (index == position) {
                expected.remove(returned);
            }
        }
        iterator.remove();
        final MutableBag<@Nullable String> remaining = Bags.mutable.empty();
        remaining.addAll(map.values());
        assertEquals(values.length - 1, map.size());
        assertEquals(expected, remaining);
    }

    @Test
    void theViewsAreLiveAndNewPerCall() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = new EclipseLongObjectConcurrentHashMap<>();
        final MutableLongSet keys = map.keySet();
        final Collection<@Nullable String> values = map.values();
        map.put(1, "a");
        map.put(2, "a");
        map.put(3, null);
        assertEquals(3, keys.size());
        assertEquals(3, values.size());
        assertEquals(true, values.remove(null));
        assertEquals(2, map.size());
        assertEquals(true, keys.remove(keys.toArray()[0]));
        assertEquals(1, map.size());
        assertNotSame(map.keySet(), map.keySet());
        assertNotSame(map.values(), map.values());
    }
}
