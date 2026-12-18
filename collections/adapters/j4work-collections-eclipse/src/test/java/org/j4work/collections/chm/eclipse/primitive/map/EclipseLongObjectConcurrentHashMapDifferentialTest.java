// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.block.function.primitive.DoubleObjectToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.FloatObjectToFloatFunction;
import org.eclipse.collections.api.block.function.primitive.IntObjectToIntFunction;
import org.eclipse.collections.api.block.function.primitive.LongObjectToLongFunction;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.api.block.procedure.primitive.ObjectIntProcedure;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.factory.primitive.BooleanBags;
import org.eclipse.collections.api.factory.primitive.BooleanLists;
import org.eclipse.collections.api.factory.primitive.ByteBags;
import org.eclipse.collections.api.factory.primitive.ByteLists;
import org.eclipse.collections.api.factory.primitive.CharBags;
import org.eclipse.collections.api.factory.primitive.CharLists;
import org.eclipse.collections.api.factory.primitive.DoubleBags;
import org.eclipse.collections.api.factory.primitive.DoubleLists;
import org.eclipse.collections.api.factory.primitive.FloatBags;
import org.eclipse.collections.api.factory.primitive.FloatLists;
import org.eclipse.collections.api.factory.primitive.IntBags;
import org.eclipse.collections.api.factory.primitive.IntLists;
import org.eclipse.collections.api.factory.primitive.LongBags;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.ShortBags;
import org.eclipse.collections.api.factory.primitive.ShortLists;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.multimap.bag.MutableBagMultimap;
import org.eclipse.collections.impl.map.mutable.primitive.LongObjectHashMap;
import org.j4work.collections.chm.eclipse.OrderedResult;
import org.j4work.collections.chm.eclipse.ResultForms;
import org.j4work.collections.chm.eclipse.StoredNullGuard;
import org.j4work.collections.chm.eclipse.ZippedWithIndex;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against Eclipse's own {@code LongObjectHashMap}: seeded random sequences of calls over a small key
 * range, each call made on both maps with the same arguments, a third of the steps drawn from the calls that write.
 * The values are strings and a null in about one step in six, as arguments and, through the user functions, as
 * results; the numbers that the functions compute (lengths, sums, counts) are the boxed and primitive numbers of the
 * results. A step passes when the results agree (compared as a sorted bag where Eclipse does not define an order, a
 * copy by its contents, an exception by its class) and the two maps are then equal both ways with the same hash code
 * and size.
 *
 * <p>What is compared is the contents of each result and its kind: the Eclipse interface that the result implements
 * (map, list, set, bag, lazy view, primitive collection, mutable or immutable), which must be that of the result of
 * Eclipse's own map in the same step, not the concrete class.
 *
 * <p>No user function of this test depends on the order in which the map is walked: each is a pure function of the
 * element, so that two elements that a function cannot tell apart are equal, and a sum is of multiples of a quarter,
 * which a floating-point addition keeps exact in any order. A call that returns one element of several (the first, any)
 * is reduced to whether that element is a member. Every argument that a user function receives passes through
 * {@link StoredNullGuard}, and every element of a result through {@link ResultForms}, which has no form for the
 * stand-in that the adapter keeps for a stored null: if the stand-in is ever seen by user code or returned, the step
 * fails. A second test records the methods of {@code MutableLongObjectMap} that the actions call through a proxy
 * and fails naming every method that no action called. What is not compared is the liveness of the views: a result is
 * read after the call, and that a view follows later writes is the business of the live-views tests.
 */
class EclipseLongObjectConcurrentHashMapDifferentialTest {

    private static final int STEPS = 1500;
    private static final int KEY_RANGE = 64;
    private static final int VALUE_RANGE = 16;
    private static final int NULL_ONE_IN = 6;
    private static final int WRITE_ONE_IN = 3;
    private static final int FILL = 20;
    private static final long COVERAGE_SEEDS = 4;
    private static final String ABSENT = "absent";
    private static final String BOUNDARY = "v7";
    /**
     * Added to a key in some steps, so that it lies beyond the range of an int; a power of two, so that casting a
     * sum of it back to int keeps the low part.
     */
    private static final long BEYOND_INT = 4_294_967_296L;
    private static final int BEYOND_INT_ONE_IN = 3;

    private final Map<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> actions =
            new LinkedHashMap<>();

    /**
     * The labels of the actions that write to the map they are called on.
     */
    private final Set<String> writeLabels = new LinkedHashSet<>();

    EclipseLongObjectConcurrentHashMapDifferentialTest() {
        registerAsWrites(this::registerMapWrites);
        registerReadsByKey();
        registerViewsAndTraversals();
        registerQuestions();
        registerCopiesOfValues();
        registerPrimitiveCopies();
        registerFolds();
        registerConversions();
        registerMapResults();
    }

    private void registerAsWrites(Runnable registration) {
        final Set<String> before = new LinkedHashSet<>(actions.keySet());
        registration.run();
        final Set<String> added = new LinkedHashSet<>(actions.keySet());
        added.removeAll(before);
        writeLabels.addAll(added);
    }

    private static long key(Random random) {
        return random.nextInt(KEY_RANGE) + (random.nextInt(BEYOND_INT_ONE_IN) == 0 ? BEYOND_INT : 0L);
    }

    @Nullable
    private static String value(Random random) {
        return random.nextInt(NULL_ONE_IN) == 0 ? null : "v" + random.nextInt(VALUE_RANGE);
    }

    /**
     * A value that is never null, for the argument of a user function that the caller gives to a method of the map.
     */
    private static String parameter(Random random) {
        return "v" + random.nextInt(VALUE_RANGE);
    }

    private static MutableLongObjectMap<@Nullable String> someEntries(Random random) {
        final MutableLongObjectMap<@Nullable String> entries = new LongObjectHashMap<>();
        for (int count = 0; count < 3; count++) {
            entries.put(key(random), value(random));
        }
        return entries;
    }

    // The user functions: each passes its arguments through the guard, and is a pure function of its arguments.

    private static int length(@Nullable String each) {
        StoredNullGuard.check(each);
        return each == null ? 0 : each.length();
    }

    private static boolean isOdd(@Nullable String each) {
        StoredNullGuard.check(each);
        return each != null && Math.floorMod(each.hashCode(), 2) == 1;
    }

    private static boolean isBig(@Nullable String each) {
        StoredNullGuard.check(each);
        return each != null && each.compareTo(BOUNDARY) > 0;
    }

    private static boolean isBelow(@Nullable String each, String limit) {
        StoredNullGuard.check(each);
        return each != null && each.compareTo(limit) < 0;
    }

    private static boolean isEqual(@Nullable String each, @Nullable String wanted) {
        StoredNullGuard.check(each);
        return Objects.equals(each, wanted);
    }

    private static boolean isPaired(long key, @Nullable String each) {
        return (key + length(each)) % 2 == 0;
    }

    @Nullable
    private static String suffixed(@Nullable String each) {
        StoredNullGuard.check(each);
        return each == null || each.endsWith("3") ? null : each + "!";
    }

    @Nullable
    private static String joined(@Nullable String each, String addition) {
        StoredNullGuard.check(each);
        return each == null || each.endsWith("5") ? null : each + addition;
    }

    private static String sortKey(@Nullable String each) {
        StoredNullGuard.check(each);
        return each == null ? "" : each;
    }

    private static MutableList<String> twice(@Nullable String each) {
        final String text = sortKey(each);
        return Lists.mutable.with(text, text + "+");
    }

    @Nullable
    private static String keyText(long each) {
        return each % 6 == 0 ? null : "k" + each;
    }

    private static int compareNullsFirst(@Nullable String left, @Nullable String right) {
        return sortKey(left).compareTo(sortKey(right));
    }

    private static int compareReversed(@Nullable String left, @Nullable String right) {
        return compareNullsFirst(right, left);
    }

    @Nullable
    private static String larger(@Nullable String left, @Nullable String right) {
        return compareNullsFirst(left, right) >= 0 ? left : right;
    }

    private static MutableBag<@Nullable String> valueBag() {
        return Bags.mutable.empty();
    }

    private static MutableList<@Nullable String> valueList() {
        return Lists.mutable.empty();
    }

    private static MutableBagMultimap<String, @Nullable String> emptyMultimap() {
        final MutableBag<@Nullable String> none = Bags.mutable.empty();
        return none.groupBy(each -> sortKey(each));
    }

    private static MutableMap<String, @Nullable String> emptyValueMap() {
        return Maps.mutable.empty();
    }

    private static String presence(MutableLongObjectMap<@Nullable String> map, @Nullable String found) {
        if (found == null && !map.containsValue(null)) {
            return "none";
        }
        return map.containsValue(found) ? "member" : ABSENT;
    }

    private static List<String> tokens(String text, String separator) {
        if (text.isEmpty()) {
            return List.of();
        }
        final List<String> parts = new ArrayList<>(Arrays.asList(text.split(Pattern.quote(separator))));
        Collections.sort(parts);
        return parts;
    }

    private void register(String label, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object> action) {
        if (actions.put(label, action) != null) {
            throw new IllegalStateException("label registered twice: " + label);
        }
    }

    private void registerMapWrites() {
        register("put", (random, map) -> map.put(key(random), value(random)));
        register("putAll", (random, map) -> {
            map.putAll(someEntries(random));
            return null;
        });
        register("putPair", (random, map) -> {
            map.putPair(someEntries(random).keyValuesView().getFirst());
            return null;
        });
        register("removeKey", (random, map) -> map.removeKey(key(random)));
        register("remove", (random, map) -> map.remove(key(random)));
        register("getIfAbsentPut(key,value)", (random, map) -> map.getIfAbsentPut(key(random), value(random)));
        register("getIfAbsentPut(key,function0)", (random, map) -> {
            final String supplied = value(random);
            return map.getIfAbsentPut(key(random), () -> supplied);
        });
        register("getIfAbsentPutWithKey",
                (random, map) -> map.getIfAbsentPutWithKey(key(random), each -> keyText(each)));
        register("getIfAbsentPutWith", (random, map) -> map.getIfAbsentPutWith(
                key(random), argument -> suffixed(argument), parameter(random)));
        register("updateValue", (random, map) -> {
            final String supplied = value(random);
            return map.updateValue(key(random), () -> supplied, each -> suffixed(each));
        });
        register("updateValueWith", (random, map) -> {
            final String supplied = value(random);
            return map.updateValueWith(
                    key(random), () -> supplied, (each, addition) -> joined(each, addition), parameter(random));
        });
        register("withKeyValue", (random, map) -> map.withKeyValue(key(random), value(random)));
        register("withoutKey", (random, map) -> map.withoutKey(key(random)));
        register("withoutAllKeys", (random, map) -> map.withoutAllKeys(
                LongSets.mutable.of(key(random), key(random), key(random))));
        register("withAllKeyValues",
                (random, map) -> map.withAllKeyValues(someEntries(random).keyValuesView()));
        register("removeIf", (random, map) -> map.removeIf((each, mapped) -> isPaired(each, mapped)));
        register("clear", (random, map) -> {
            map.clear();
            return null;
        });
    }

    private void registerReadsByKey() {
        register("get", (random, map) -> map.get(key(random)));
        register("getIfAbsent", (random, map) -> {
            final String supplied = value(random);
            return map.getIfAbsent(key(random), () -> supplied);
        });
        register("containsKey", (random, map) -> map.containsKey(key(random)));
        register("containsValue", (random, map) -> map.containsValue(value(random)));
        register("size", (random, map) -> map.size());
        register("isEmpty", (random, map) -> map.isEmpty());
        register("notEmpty", (random, map) -> map.notEmpty());
        register("contains", (random, map) -> map.contains(value(random)));
    }

    private void registerViewsAndTraversals() {
        register("keySet", (random, map) -> map.keySet());
        register("values", (random, map) -> map.values());
        register("keysView", (random, map) -> map.keysView());
        register("keyValuesView", (random, map) -> map.keyValuesView());
        register("toImmutable", (random, map) -> map.toImmutable());
        register("iterator", (random, map) -> {
            final List<@Nullable String> seen = new ArrayList<>();
            map.iterator().forEachRemaining(each -> seen.add(StoredNullGuard.check(each)));
            return seen;
        });
        register("spliterator", (random, map) -> map.spliterator());
        register("stream", (random, map) -> map.stream());
        register("parallelStream", (random, map) -> map.parallelStream());
        register("asLazy", (random, map) -> map.asLazy());
        register("each", (random, map) -> {
            final List<@Nullable String> seen = new ArrayList<>();
            final Procedure<@Nullable String> procedure = each -> seen.add(StoredNullGuard.check(each));
            map.each(procedure);
            return seen;
        });
        register("forEach(procedure)", (random, map) -> {
            final List<@Nullable String> seen = new ArrayList<>();
            final Procedure<@Nullable String> procedure = each -> seen.add(StoredNullGuard.check(each));
            map.forEach(procedure);
            return seen;
        });
        register("forEach(consumer)", (random, map) -> {
            final List<@Nullable String> seen = new ArrayList<>();
            final Consumer<@Nullable String> consumer = each -> seen.add(StoredNullGuard.check(each));
            map.forEach(consumer);
            return seen;
        });
        register("forEachValue", (random, map) -> {
            final List<@Nullable String> seen = new ArrayList<>();
            final Procedure<@Nullable String> procedure = each -> seen.add(StoredNullGuard.check(each));
            map.forEachValue(procedure);
            return seen;
        });
        register("forEachKey", (random, map) -> {
            final MutableLongList seen = LongLists.mutable.empty();
            map.forEachKey(seen::add);
            return seen;
        });
        register("forEachKeyValue", (random, map) -> {
            final List<String> seen = new ArrayList<>();
            map.forEachKeyValue((each, mapped) -> seen.add(each + "=" + StoredNullGuard.check(mapped)));
            return seen;
        });
        register("forEachWith", (random, map) -> {
            final List<String> seen = new ArrayList<>();
            map.forEachWith((each, addition) -> seen.add(sortKey(each) + addition), parameter(random));
            return seen;
        });
        register("forEachWithIndex", (random, map) -> {
            final List<@Nullable String> values = new ArrayList<>();
            final List<Integer> indexes = new ArrayList<>();
            final ObjectIntProcedure<@Nullable String> procedure = (each, index) -> {
                values.add(StoredNullGuard.check(each));
                indexes.add(index);
            };
            map.forEachWithIndex(procedure);
            return Arrays.asList(values, indexes);
        });
        register("tap", (random, map) -> {
            final List<@Nullable String> seen = new ArrayList<>();
            final Procedure<@Nullable String> procedure = each -> seen.add(StoredNullGuard.check(each));
            return Arrays.asList(map.tap(procedure), seen);
        });
        register("injectIntoKeyValue", (random, map) -> map.injectIntoKeyValue(
                0, (total, each, mapped) -> total + (int) (each % 7) + length(mapped)));
    }

    private void registerQuestions() {
        register("count", (random, map) -> map.count(each -> isOdd(each)));
        register("countWith",
                (random, map) -> map.countWith((each, limit) -> isBelow(each, limit), parameter(random)));
        register("containsAllIterable", (random, map) -> map.containsAllIterable(Lists.mutable.with(value(random))));
        register("containsAll", (random, map) -> map.containsAll(Lists.mutable.with(value(random), value(random))));
        register("containsAllArguments", (random, map) -> map.containsAllArguments(value(random), value(random)));
        register("containsAnyIterable", (random, map) -> map.containsAnyIterable(Sets.mutable.with(value(random))));
        register("containsAny", (random, map) -> map.containsAny(Sets.mutable.with(value(random), value(random))));
        register("containsNoneIterable", (random, map) -> map.containsNoneIterable(Sets.mutable.with(value(random))));
        register("containsNone", (random, map) -> map.containsNone(Sets.mutable.with(value(random), value(random))));
        register("containsBy", (random, map) -> map.containsBy(each -> length(each), 2 + random.nextInt(2)));
        register("anySatisfy", (random, map) -> map.anySatisfy(each -> isBig(each)));
        register("anySatisfyWith",
                (random, map) -> map.anySatisfyWith((each, limit) -> isBelow(each, limit), parameter(random)));
        register("allSatisfy", (random, map) -> map.allSatisfy(each -> isBig(each)));
        register("allSatisfyWith",
                (random, map) -> map.allSatisfyWith((each, limit) -> isBelow(each, limit), parameter(random)));
        register("noneSatisfy", (random, map) -> map.noneSatisfy(each -> isBig(each)));
        register("noneSatisfyWith",
                (random, map) -> map.noneSatisfyWith((each, limit) -> isBelow(each, limit), parameter(random)));
        register("getFirst", (random, map) -> presence(map, map.getFirst()));
        register("getLast", (random, map) -> presence(map, map.getLast()));
        register("getAny", (random, map) -> presence(map, map.getAny()));
        register("getOnly", (random, map) -> map.getOnly());
        register("detect", (random, map) -> {
            final String wanted = value(random);
            return map.detect(each -> isEqual(each, wanted));
        });
        register("detectWith", (random, map) -> map.detectWith(
                (each, wanted) -> isEqual(each, wanted), parameter(random)));
        register("detectOptional", (random, map) -> {
            final String wanted = parameter(random);
            return map.detectOptional(each -> isEqual(each, wanted));
        });
        register("detectWithOptional", (random, map) -> map.detectWithOptional(
                (each, wanted) -> isEqual(each, wanted), parameter(random)));
        register("detectIfNone", (random, map) -> {
            final String wanted = parameter(random);
            return map.detectIfNone(each -> isEqual(each, wanted), () -> "none");
        });
        register("detectWithIfNone", (random, map) -> map.detectWithIfNone(
                (each, wanted) -> isEqual(each, wanted), parameter(random), () -> "none"));
        register("min()", (random, map) -> map.min());
        register("max()", (random, map) -> map.max());
        register("min(comparator)", (random, map) -> map.min((left, right) -> compareNullsFirst(left, right)));
        register("max(comparator)", (random, map) -> map.max((left, right) -> compareReversed(left, right)));
        register("minBy", (random, map) -> map.minBy(each -> sortKey(each)));
        register("maxBy", (random, map) -> map.maxBy(each -> sortKey(each)));
        register("minOptional()", (random, map) -> map.minOptional());
        register("maxOptional()", (random, map) -> map.maxOptional());
        register("minOptional(comparator)",
                (random, map) -> map.minOptional((left, right) -> compareNullsFirst(left, right)));
        register("maxOptional(comparator)",
                (random, map) -> map.maxOptional((left, right) -> compareReversed(left, right)));
        register("minByOptional", (random, map) -> map.minByOptional(each -> sortKey(each)));
        register("maxByOptional", (random, map) -> map.maxByOptional(each -> sortKey(each)));
        register("chunk", (random, map) -> map.chunk(1 + random.nextInt(5)));
    }

    private void registerCopiesOfValues() {
        register("select(predicate)", (random, map) -> map.select(each -> isOdd(each)));
        register("select(predicate,target)", (random, map) -> map.select(each -> isOdd(each), valueBag()));
        register("selectWith",
                (random, map) -> map.selectWith((each, limit) -> isBelow(each, limit), parameter(random)));
        register("selectWith(target)", (random, map) -> map.selectWith(
                (each, limit) -> isBelow(each, limit), parameter(random), valueList()));
        register("select(predicate2)", (random, map) -> map.select((each, mapped) -> isPaired(each, mapped)));
        register("reject(predicate)", (random, map) -> map.reject(each -> isOdd(each)));
        register("reject(predicate,target)", (random, map) -> map.reject(each -> isOdd(each), valueBag()));
        register("rejectWith",
                (random, map) -> map.rejectWith((each, limit) -> isBelow(each, limit), parameter(random)));
        register("rejectWith(target)", (random, map) -> map.rejectWith(
                (each, limit) -> isBelow(each, limit), parameter(random), valueList()));
        register("reject(predicate2)", (random, map) -> map.reject((each, mapped) -> isPaired(each, mapped)));
        register("selectInstancesOf", (random, map) -> map.selectInstancesOf(String.class));
        register("partition", (random, map) -> map.partition(each -> isOdd(each)));
        register("partitionWith",
                (random, map) -> map.partitionWith((each, limit) -> isBelow(each, limit), parameter(random)));
        register("collect(function)", (random, map) -> map.collect(each -> suffixed(each)));
        register("collect(function,target)", (random, map) -> map.collect(each -> suffixed(each), valueList()));
        register("collectWith",
                (random, map) -> map.collectWith((each, addition) -> joined(each, addition), parameter(random)));
        register("collectWith(target)", (random, map) -> map.collectWith(
                (each, addition) -> joined(each, addition), parameter(random), valueList()));
        register("collectIf", (random, map) -> map.collectIf(each -> isOdd(each), each -> suffixed(each)));
        register("collectIf(target)",
                (random, map) -> map.collectIf(each -> isOdd(each), each -> suffixed(each), valueList()));
        register("flatCollect", (random, map) -> map.flatCollect(each -> twice(each)));
        register("flatCollect(target)", (random, map) -> map.flatCollect(each -> twice(each), Lists.mutable.empty()));
        register("flatCollectWith",
                (random, map) -> map.flatCollectWith((each, ignored) -> twice(each), parameter(random)));
        register("flatCollectWith(target)", (random, map) -> map.flatCollectWith(
                (each, ignored) -> twice(each), parameter(random), Lists.mutable.empty()));
        register("zip", (random, map) -> map.zip(Collections.nCopies(VALUE_RANGE * KEY_RANGE, "x")));
        register("zip(target)", (random, map) -> map.zip(
                Collections.nCopies(VALUE_RANGE * KEY_RANGE, "x"), Lists.mutable.empty()));
        register("zipWithIndex", (random, map) -> new ZippedWithIndex(map.zipWithIndex()));
        register("zipWithIndex(target)", (random, map) -> new ZippedWithIndex(map.zipWithIndex(Lists.mutable.empty())));
        register("groupBy", (random, map) -> map.groupBy(each -> sortKey(each)));
        register("groupBy(target)", (random, map) -> map.groupBy(each -> sortKey(each), emptyMultimap()));
        register("groupByEach", (random, map) -> map.groupByEach(each -> twice(each)));
        register("groupByEach(target)", (random, map) -> map.groupByEach(each -> twice(each), emptyMultimap()));
        register("groupByUniqueKey", (random, map) -> map.groupByUniqueKey(each -> sortKey(each)));
        register("groupByUniqueKey(target)",
                (random, map) -> map.groupByUniqueKey(each -> sortKey(each), emptyValueMap()));
        register("groupByAndCollect", (random, map) -> map.groupByAndCollect(
                each -> sortKey(each), each -> suffixed(each), emptyMultimap()));
        register("countBy", (random, map) -> map.countBy(each -> sortKey(each)));
        register("countBy(target)", (random, map) -> map.countBy(each -> sortKey(each), Bags.mutable.empty()));
        register("countByWith", (random, map) -> map.countByWith(
                (each, addition) -> sortKey(each) + addition, parameter(random)));
        register("countByWith(target)", (random, map) -> map.countByWith(
                (each, addition) -> sortKey(each) + addition, parameter(random), Bags.mutable.empty()));
        register("countByEach", (random, map) -> map.countByEach(each -> twice(each)));
        register("countByEach(target)", (random, map) -> map.countByEach(each -> twice(each), Bags.mutable.empty()));
        register("into", (random, map) -> map.into(valueList()));
        register("aggregateBy(group,zero,function)", (random, map) -> map.aggregateBy(
                each -> sortKey(each), () -> 0, (total, each) -> total + length(each)));
        register("aggregateBy(group,zero,function,target)", (random, map) -> map.aggregateBy(
                each -> sortKey(each), () -> 0, (total, each) -> total + length(each), Maps.mutable.empty()));
        register("aggregateInPlaceBy", (random, map) -> map.aggregateInPlaceBy(
                each -> sortKey(each), () -> valueList(), (list, each) -> list.add(each)));
        register("reduceBy(group,function)", (random, map) -> map.reduceBy(
                each -> sortKey(each), (left, right) -> larger(left, right)));
        register("reduceBy(group,function,target)", (random, map) -> map.reduceBy(
                each -> sortKey(each), (left, right) -> larger(left, right), emptyValueMap()));
    }

    private void registerPrimitiveCopies() {
        register("collectBoolean", (random, map) -> map.collectBoolean(each -> isOdd(each)));
        register("collectByte", (random, map) -> map.collectByte(each -> (byte) (length(each) * 3)));
        register("collectChar", (random, map) -> map.collectChar(each -> (char) ('a' + length(each))));
        register("collectDouble", (random, map) -> map.collectDouble(each -> length(each) * 1.5));
        register("collectFloat", (random, map) -> map.collectFloat(each -> length(each) * 2.5f));
        register("collectInt", (random, map) -> map.collectInt(each -> length(each) + 1));
        register("collectLong", (random, map) -> map.collectLong(each -> length(each) * 1000L));
        register("collectShort", (random, map) -> map.collectShort(each -> (short) (length(each) - 5)));
        register("collectBoolean(target)",
                (random, map) -> map.collectBoolean(each -> isOdd(each), BooleanBags.mutable.empty()));
        register("collectByte(target)",
                (random, map) -> map.collectByte(each -> (byte) (length(each) * 3), ByteBags.mutable.empty()));
        register("collectChar(target)",
                (random, map) -> map.collectChar(each -> (char) ('a' + length(each)), CharBags.mutable.empty()));
        register("collectDouble(target)",
                (random, map) -> map.collectDouble(each -> length(each) * 1.5, DoubleBags.mutable.empty()));
        register("collectFloat(target)",
                (random, map) -> map.collectFloat(each -> length(each) * 2.5f, FloatBags.mutable.empty()));
        register("collectInt(target)",
                (random, map) -> map.collectInt(each -> length(each) + 1, IntBags.mutable.empty()));
        register("collectLong(target)",
                (random, map) -> map.collectLong(each -> length(each) * 1000L, LongBags.mutable.empty()));
        register("collectShort(target)",
                (random, map) -> map.collectShort(each -> (short) (length(each) - 5), ShortBags.mutable.empty()));
        register("flatCollectBoolean", (random, map) -> map.flatCollectBoolean(
                each -> BooleanLists.mutable.with(isOdd(each)), BooleanBags.mutable.empty()));
        register("flatCollectByte", (random, map) -> map.flatCollectByte(
                each -> ByteLists.mutable.with((byte) (length(each) + 1)), ByteBags.mutable.empty()));
        register("flatCollectChar", (random, map) -> map.flatCollectChar(
                each -> CharLists.mutable.with((char) ('a' + length(each))), CharBags.mutable.empty()));
        register("flatCollectDouble", (random, map) -> map.flatCollectDouble(
                each -> DoubleLists.mutable.with(length(each) * 0.5), DoubleBags.mutable.empty()));
        register("flatCollectFloat", (random, map) -> map.flatCollectFloat(
                each -> FloatLists.mutable.with(length(each) * 0.5f), FloatBags.mutable.empty()));
        register("flatCollectInt", (random, map) -> map.flatCollectInt(
                each -> IntLists.mutable.with(length(each), length(each) + 1), IntBags.mutable.empty()));
        register("flatCollectLong", (random, map) -> map.flatCollectLong(
                each -> LongLists.mutable.with(length(each)), LongBags.mutable.empty()));
        register("flatCollectShort", (random, map) -> map.flatCollectShort(
                each -> ShortLists.mutable.with((short) (length(each) + 1)), ShortBags.mutable.empty()));
    }

    private void registerFolds() {
        register("injectInto(object)", (random, map) -> map.injectInto(
                Integer.valueOf(0), (total, each) -> total + length(each)));
        register("injectInto(int)", (random, map) -> {
            final IntObjectToIntFunction<@Nullable String> function = (total, each) -> total + length(each);
            return map.injectInto(0, function);
        });
        register("injectInto(long)", (random, map) -> {
            final LongObjectToLongFunction<@Nullable String> function = (total, each) -> total + length(each);
            return map.injectInto(0L, function);
        });
        register("injectInto(float)", (random, map) -> {
            final FloatObjectToFloatFunction<@Nullable String> function = (total, each) -> total + length(each) * 0.5f;
            return map.injectInto(0.0f, function);
        });
        register("injectInto(double)", (random, map) -> {
            final DoubleObjectToDoubleFunction<@Nullable String> function =
                    (total, each) -> total + length(each) * 0.25;
            return map.injectInto(0.0, function);
        });
        register("injectIntoInt", (random, map) -> map.injectIntoInt(0, (total, each) -> total + length(each)));
        register("injectIntoLong", (random, map) -> map.injectIntoLong(0L, (total, each) -> total + length(each)));
        register("injectIntoFloat",
                (random, map) -> map.injectIntoFloat(0.0f, (total, each) -> total + length(each) * 0.5f));
        register("injectIntoDouble",
                (random, map) -> map.injectIntoDouble(0.0, (total, each) -> total + length(each) * 0.25));
        register("sumOfInt", (random, map) -> map.sumOfInt(each -> length(each)));
        register("sumOfLong", (random, map) -> map.sumOfLong(each -> length(each) * 3L));
        register("sumOfFloat", (random, map) -> map.sumOfFloat(each -> length(each) * 0.5f));
        register("sumOfDouble", (random, map) -> map.sumOfDouble(each -> length(each) * 0.25));
        register("sumByInt", (random, map) -> map.sumByInt(each -> sortKey(each), each -> length(each)));
        register("sumByLong", (random, map) -> map.sumByLong(each -> sortKey(each), each -> length(each) * 3L));
        register("sumByFloat", (random, map) -> map.sumByFloat(each -> sortKey(each), each -> length(each) * 0.5f));
        register("sumByDouble", (random, map) -> map.sumByDouble(each -> sortKey(each), each -> length(each) * 0.25));
        register("summarizeInt", (random, map) -> map.summarizeInt(each -> length(each)));
        register("summarizeLong", (random, map) -> map.summarizeLong(each -> length(each) * 3L));
        register("summarizeFloat", (random, map) -> map.summarizeFloat(each -> length(each) * 0.5f));
        register("summarizeDouble", (random, map) -> map.summarizeDouble(each -> length(each) * 0.25));
        register("reduce", (random, map) -> map.reduce((left, right) -> larger(left, right)));
        register("reduceInPlace(collector)", (random, map) -> map.reduceInPlace(Collectors.counting()));
        register("reduceInPlace(supplier,accumulator)", (random, map) -> map.reduceInPlace(
                () -> new int[1], (total, each) -> total[0] += length(each))[0]);
        register("appendString(appendable)", (random, map) -> {
            final StringBuilder text = new StringBuilder();
            map.appendString(text);
            return tokens(text.toString(), ", ");
        });
        register("appendString(appendable,separator)", (random, map) -> {
            final StringBuilder text = new StringBuilder();
            map.appendString(text, ";");
            return tokens(text.toString(), ";");
        });
        register("appendString(appendable,start,separator,end)", (random, map) -> {
            final StringBuilder text = new StringBuilder();
            map.appendString(text, "<", ";", ">");
            return tokens(text.substring(1, text.length() - 1), ";");
        });
        register("makeString()", (random, map) -> tokens(map.makeString(), ", "));
        register("makeString(separator)", (random, map) -> tokens(map.makeString(";"), ";"));
        register("makeString(start,separator,end)", (random, map) -> {
            final String text = map.makeString("<", ";", ">");
            return tokens(text.substring(1, text.length() - 1), ";");
        });
        register("makeString(function,start,separator,end)", (random, map) -> {
            final String text = map.makeString(each -> "v" + sortKey(each), "<", ";", ">");
            return tokens(text.substring(1, text.length() - 1), ";");
        });
    }

    private void registerConversions() {
        register("toList", (random, map) -> map.toList());
        register("toSet", (random, map) -> map.toSet());
        register("toBag", (random, map) -> map.toBag());
        register("toSortedList()", (random, map) -> new OrderedResult(map.toSortedList()));
        register("toSortedList(comparator)",
                (random, map) -> new OrderedResult(map.toSortedList((left, right) -> compareReversed(left, right))));
        register("toSortedListBy", (random, map) -> new OrderedResult(map.toSortedListBy(each -> sortKey(each))));
        register("toSortedSet()", (random, map) -> new OrderedResult(map.toSortedSet()));
        register("toSortedSet(comparator)",
                (random, map) -> new OrderedResult(map.toSortedSet((left, right) -> compareReversed(left, right))));
        register("toSortedSetBy", (random, map) -> new OrderedResult(map.toSortedSetBy(each -> sortKey(each))));
        register("toSortedBag()", (random, map) -> new OrderedResult(map.toSortedBag()));
        register("toSortedBag(comparator)",
                (random, map) -> new OrderedResult(map.toSortedBag((left, right) -> compareReversed(left, right))));
        register("toSortedBagBy", (random, map) -> new OrderedResult(map.toSortedBagBy(each -> sortKey(each))));
        register("toMap(key,value)", (random, map) -> map.toMap(each -> sortKey(each), each -> suffixed(each)));
        register("toMap(key,value,target)", (random, map) -> map.toMap(
                each -> sortKey(each), each -> suffixed(each), Maps.mutable.empty()));
        register("toSortedMap(key,value)",
                (random, map) -> map.toSortedMap(each -> sortKey(each), each -> suffixed(each)));
        register("toSortedMap(comparator,key,value)", (random, map) -> map.toSortedMap(
                (left, right) -> compareReversed(left, right), each -> sortKey(each), each -> suffixed(each)));
        register("toSortedMapBy", (random, map) -> map.toSortedMapBy(
                each -> each, each -> sortKey(each), each -> suffixed(each)));
        register("toBiMap", (random, map) -> map.toBiMap(each -> sortKey(each), each -> suffixed(each)));
        register("toArray()", (random, map) -> map.toArray());
        register("toArray(array)", (random, map) -> map.toArray(new @Nullable String[random.nextInt(8)]));
        register("toImmutableList", (random, map) -> map.toImmutableList());
        register("toImmutableSet", (random, map) -> map.toImmutableSet());
        register("toImmutableBag", (random, map) -> map.toImmutableBag());
        register("toImmutableSortedList()", (random, map) -> new OrderedResult(map.toImmutableSortedList()));
        register("toImmutableSortedList(comparator)", (random, map) -> new OrderedResult(
                map.toImmutableSortedList((left, right) -> compareReversed(left, right))));
        register("toImmutableSortedListBy",
                (random, map) -> new OrderedResult(map.toImmutableSortedListBy(each -> sortKey(each))));
        register("toImmutableSortedSet()", (random, map) -> new OrderedResult(map.toImmutableSortedSet()));
        register("toImmutableSortedSet(comparator)", (random, map) -> new OrderedResult(
                map.toImmutableSortedSet((left, right) -> compareReversed(left, right))));
        register("toImmutableSortedSetBy",
                (random, map) -> new OrderedResult(map.toImmutableSortedSetBy(each -> sortKey(each))));
        register("toImmutableSortedBag()", (random, map) -> new OrderedResult(map.toImmutableSortedBag()));
        register("toImmutableSortedBag(comparator)", (random, map) -> new OrderedResult(
                map.toImmutableSortedBag((left, right) -> compareReversed(left, right))));
        register("toImmutableSortedBagBy",
                (random, map) -> new OrderedResult(map.toImmutableSortedBagBy(each -> sortKey(each))));
        register("toImmutableMap", (random, map) -> map.toImmutableMap(each -> sortKey(each), each -> suffixed(each)));
        register("toImmutableBiMap",
                (random, map) -> map.toImmutableBiMap(each -> sortKey(each), each -> suffixed(each)));
    }

    private void registerMapResults() {
        register("flipUniqueValues", (random, map) -> map.flipUniqueValues());
        register("asSynchronized", (random, map) -> map.asSynchronized());
        register("asUnmodifiable", (random, map) -> map.asUnmodifiable());
    }

    static String outcome(
            BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object> action, long stepSeed,
            MutableLongObjectMap<@Nullable String> map) {
        try {
            return ResultForms.canonical(action.apply(new Random(stepSeed), map));
        } catch (RuntimeException failure) {
            return "throws " + failure.getClass().getName();
        }
    }

    private static MutableLongObjectMap<@Nullable String> recording(Object target, Set<String> recorded) {
        // the proxy implements the raw interface; it forwards to a map that holds strings and nulls
        @SuppressWarnings("unchecked") final MutableLongObjectMap<@Nullable String> viaProxy =
                RecordingProxy.recording(MutableLongObjectMap.class, target, recorded);
        return viaProxy;
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657, 46368, 75025, 121393})
    void everyStepAgreesWithEclipsesOwnMap(long seed) {
        final Random random = new Random(seed);
        final List<Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>> calls =
                new ArrayList<>(actions.entrySet());
        final List<Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>> writes =
                calls.stream().filter(call -> writeLabels.contains(call.getKey())).toList();
        final EclipseLongObjectConcurrentHashMap<@Nullable String> adapter =
                new EclipseLongObjectConcurrentHashMap<>();
        final MutableLongObjectMap<@Nullable String> reference = new LongObjectHashMap<>();
        for (int step = 0; step < STEPS; step++) {
            final List<Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>>>
                    pool = random.nextInt(WRITE_ONE_IN) == 0 ? writes : calls;
            final Map.Entry<String, BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object>> call =
                    pool.get(random.nextInt(pool.size()));
            final long stepSeed = random.nextLong();
            final String where = "seed " + seed + ", step " + step + ", " + call.getKey();
            final String expected = outcome(call.getValue(), stepSeed, reference);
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
            final EclipseLongObjectConcurrentHashMap<@Nullable String> adapter =
                    new EclipseLongObjectConcurrentHashMap<>();
            final MutableLongObjectMap<@Nullable String> viaProxy = recording(adapter, recorded);
            for (int fill = 0; fill < FILL; fill++) {
                viaProxy.put(key(random), value(random));
            }
            for (BiFunction<Random, MutableLongObjectMap<@Nullable String>, Object> action : actions.values()) {
                outcome(action, random.nextLong(), viaProxy);
            }
        }
        final Set<String> missing = RecordingProxy.interfaceSignatures(MutableLongObjectMap.class);
        missing.removeAll(recorded);
        assertEquals(new TreeSet<String>(), missing, "methods of the interface that no action called");
    }

    @Test
    void toStringOfOneEntryWithANullValueIsEclipsesText() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = new EclipseLongObjectConcurrentHashMap<>();
        final MutableLongObjectMap<@Nullable String> reference = new LongObjectHashMap<>();
        map.put(5, null);
        reference.put(5, null);
        assertEquals(reference.toString(), map.toString());
        assertEquals("{5=null}", map.toString());
        map.put(5, "a");
        assertEquals("{5=a}", map.toString());
    }

    @Test
    void hashCodeAndEqualsAgreeWithEclipseForManyEntriesWithNullValues() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = new EclipseLongObjectConcurrentHashMap<>();
        final MutableLongObjectMap<@Nullable String> reference = new LongObjectHashMap<>();
        for (int key = -500; key < 500; key++) {
            final String value = key % NULL_ONE_IN == 0 ? null : "v" + key;
            map.put(key, value);
            reference.put(key, value);
        }
        assertEquals(reference.hashCode(), map.hashCode());
        assertEquals(reference, map);
        assertEquals(map, reference);
        reference.put(0, "other");
        assertFalse(map.equals(reference));
        assertFalse(reference.equals(map));
    }

    @Test
    void aNullValueIsNotAnAbsentKey() {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = new EclipseLongObjectConcurrentHashMap<>();
        map.put(1, null);
        assertEquals(1, map.size());
        assertEquals(true, map.containsKey(1));
        assertEquals(true, map.containsValue(null));
        assertNull(map.get(1));
        assertNull(map.get(2));
        assertFalse(map.containsKey(2));
    }
}
