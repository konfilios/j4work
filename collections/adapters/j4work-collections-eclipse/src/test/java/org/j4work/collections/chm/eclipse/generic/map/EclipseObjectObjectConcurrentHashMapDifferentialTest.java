package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.function.Function3;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.primitive.DoubleObjectToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.FloatObjectToFloatFunction;
import org.eclipse.collections.api.block.function.primitive.IntObjectToIntFunction;
import org.eclipse.collections.api.block.function.primitive.LongObjectToLongFunction;
import org.eclipse.collections.api.block.predicate.Predicate2;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.block.procedure.Procedure2;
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
import org.eclipse.collections.api.map.ConcurrentMutableMap;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.multimap.MutableMultimap;
import org.eclipse.collections.api.tuple.Pair;
import org.j4work.collections.chm.eclipse.OrderedResult;
import org.j4work.collections.chm.eclipse.ResultForms;
import org.j4work.collections.chm.eclipse.ZippedWithIndex;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against Eclipse's own map, which the API factory {@code Maps.mutable} builds: seeded random sequences of
 * calls over small key and value ranges, each call made on both maps with the same arguments, the adapter through a
 * proxy that records which method of the interface was called. A step passes when the results agree (compared as a
 * sorted bag where Eclipse does not define an order, a copy by its contents, an exception by its class) and the two
 * maps are then equal both ways with the same hash code and size. What is compared is the contents of each result and
 * its kind, the Eclipse interface it implements (map, list, set, bag, multimap, lazy view, mutable or immutable, and
 * for a primitive collection its list, set, bag or stack interface), which must be that of the result of Eclipse's own
 * map in the same step, not the concrete class. A second test proves that the recorded calls cover every public method
 * of the interface. What is not compared is the liveness of the views, which the live-views tests cover.
 */
class EclipseObjectObjectConcurrentHashMapDifferentialTest {

    private static final int STEPS = 1000;
    private static final int KEY_RANGE = 64;
    private static final int VALUE_RANGE = 16;
    private static final String ABSENT = "absent";

    private static final Predicate<Integer> ODD = each -> each % 2 == 1;
    private static final Predicate<Integer> BIG = each -> each > 7;
    private static final Predicate2<Integer, Integer> BELOW = (each, limit) -> each < limit;
    private static final Predicate2<Integer, Integer> PAIRED = (key, value) -> (key + value) % 2 == 0;
    private static final Function<Integer, Integer> DOUBLE = each -> each * 2;
    private static final Function<Integer, Integer> NEGATE = each -> -each;
    private static final Function<Integer, Integer> MODULO = each -> each % 3;
    private static final Function<Integer, Iterable<Integer>> TWICE = each -> Lists.mutable.with(each, each + 100);
    private static final Function2<Integer, Integer, Iterable<Integer>> PLUS_LIST =
            (each, plus) -> Lists.mutable.with(each + plus);
    private static final Function2<Integer, Integer, Integer> ADD = (left, right) -> left + right;
    private static final Function0<Integer> ZERO = () -> 0;
    private static final Comparator<Integer> REVERSE = Comparator.reverseOrder();
    private static final List<String> CONSTANTS = Collections.nCopies(VALUE_RANGE * KEY_RANGE, "x");

    final Map<String, BiFunction<Random, MutableMap<Integer, Integer>, Object>> actions = new LinkedHashMap<>();

    /**
     * The labels of the actions that write to the map they are called on.
     */
    final Set<String> writeLabels = new LinkedHashSet<>();

    EclipseObjectObjectConcurrentHashMapDifferentialTest() {
        registerAsWrites(this::registerWrites);
        registerReadsByKey();
        registerViewsAndTraversals();
        registerQuestions();
        registerCopiesOfValues();
        registerPrimitiveCopies();
        registerFolds();
        registerConversions();
        registerMapResults();
        registerAsWrites(this::registerMapWrites);
    }

    private void registerAsWrites(Runnable registration) {
        final Set<String> before = new HashSet<>(actions.keySet());
        registration.run();
        final Set<String> added = new LinkedHashSet<>(actions.keySet());
        added.removeAll(before);
        writeLabels.addAll(added);
    }

    private static int key(Random random) {
        return random.nextInt(KEY_RANGE);
    }

    private static int value(Random random) {
        return random.nextInt(VALUE_RANGE);
    }

    private static Pair<Integer, Integer> pair(int first, int second) {
        return Maps.mutable.with(first, second).keyValuesView().getFirst();
    }

    private static MutableMap<Integer, Integer> someEntries(Random random) {
        return Maps.mutable.with(key(random), value(random), key(random), value(random), key(random), value(random));
    }

    private static MutableMultimap<Integer, Integer> emptyMultimap() {
        return Bags.mutable.<Integer>empty().groupBy(each -> each);
    }

    private void register(String label, BiFunction<Random, MutableMap<Integer, Integer>, Object> action) {
        if (actions.put(label, action) != null) {
            throw new IllegalStateException("label registered twice: " + label);
        }
    }

    private void registerWrites() {
        register("put", (random, map) -> map.put(key(random), value(random)));
        register("putAll", (random, map) -> {
            map.putAll(someEntries(random));
            return null;
        });
        register("putAllMapIterable", (random, map) -> {
            map.putAllMapIterable(someEntries(random));
            return null;
        });
        register("remove(key)", (random, map) -> map.remove(key(random)));
        register("remove(key,value)", (random, map) -> map.remove(key(random), value(random)));
        register("removeKey", (random, map) -> map.removeKey(key(random)));
        register("clear", (random, map) -> {
            map.clear();
            return null;
        });
        register("putIfAbsent", (random, map) -> map.putIfAbsent(key(random), value(random)));
        register("replace(key,old,new)", (random, map) -> map.replace(key(random), value(random), value(random)));
        register("replace(key,value)", (random, map) -> map.replace(key(random), value(random)));
        register("merge", (random, map) -> map.merge(key(random), value(random), (old, added) -> old + added));
        register("compute", (random, map) -> map.compute(key(random), (each, old) -> old == null ? 1 : old + each));
        register("computeIfAbsent", (random, map) -> map.computeIfAbsent(key(random), each -> each + 100));
        register("computeIfPresent", (random, map) -> map.computeIfPresent(key(random), (each, old) -> old + 1));
        register("replaceAll", (random, map) -> {
            map.replaceAll((each, old) -> (old + each) % VALUE_RANGE);
            return null;
        });
        register("putPair", (random, map) -> map.putPair(pair(key(random), value(random))));
        register("add(pair)", (random, map) -> map.add(pair(key(random), value(random))));
        register("removeAllKeys", (random, map) -> map.removeAllKeys(Sets.mutable.with(key(random), key(random))));
        register("removeIf", (random, map) -> map.removeIf(PAIRED));
    }

    private void registerReadsByKey() {
        register("get", (random, map) -> map.get(key(random)));
        register("containsKey", (random, map) -> map.containsKey(key(random)));
        register("containsValue", (random, map) -> map.containsValue(value(random)));
        register("getOrDefault", (random, map) -> map.getOrDefault(key(random), value(random)));
        register("getIfAbsent", (random, map) -> map.getIfAbsent(key(random), () -> value(random)));
        register("getIfAbsentValue", (random, map) -> map.getIfAbsentValue(key(random), value(random)));
        register("getIfAbsentWith",
                (random, map) -> map.getIfAbsentWith(key(random), DOUBLE, value(random)));
        register("ifPresentApply", (random, map) -> map.ifPresentApply(key(random), DOUBLE));
        register("getIfAbsentPut(key,function0)",
                (random, map) -> map.getIfAbsentPut(key(random), () -> value(random)));
        register("getIfAbsentPut(key,value)", (random, map) -> map.getIfAbsentPut(key(random), value(random)));
        register("getIfAbsentPutWithKey", (random, map) -> map.getIfAbsentPutWithKey(key(random), DOUBLE));
        register("getIfAbsentPutWith",
                (random, map) -> map.getIfAbsentPutWith(key(random), DOUBLE, value(random)));
        register("updateValue", (random, map) -> map.updateValue(key(random), ZERO, each -> each + 1));
        register("updateValueWith", (random, map) -> map.updateValueWith(key(random), ZERO, ADD, value(random)));
        register("size", (random, map) -> map.size());
        register("isEmpty", (random, map) -> map.isEmpty());
        register("notEmpty", (random, map) -> map.notEmpty());
        register("contains", (random, map) -> map.contains(value(random)));
        register("containsBy", (random, map) -> map.containsBy(DOUBLE, value(random) * 2));
    }

    private void registerViewsAndTraversals() {
        register("keySet", (random, map) -> map.keySet());
        register("values", (random, map) -> map.values());
        register("entrySet", (random, map) -> map.entrySet());
        register("iterator", (random, map) -> {
            final List<Integer> seen = new ArrayList<>();
            map.iterator().forEachRemaining(seen::add);
            return seen;
        });
        register("spliterator", (random, map) -> map.spliterator());
        register("stream", (random, map) -> map.stream());
        register("parallelStream", (random, map) -> map.parallelStream());
        register("keysView", (random, map) -> map.keysView());
        register("valuesView", (random, map) -> map.valuesView());
        register("keyValuesView", (random, map) -> map.keyValuesView());
        register("asLazy", (random, map) -> map.asLazy());
        register("each", (random, map) -> {
            final List<Integer> seen = new ArrayList<>();
            final Procedure<Integer> procedure = seen::add;
            map.each(procedure);
            return seen;
        });
        register("forEach(procedure)", (random, map) -> {
            final List<Integer> seen = new ArrayList<>();
            final Procedure<Integer> procedure = seen::add;
            map.forEach(procedure);
            return seen;
        });
        register("forEach(consumer)", (random, map) -> {
            final List<Integer> seen = new ArrayList<>();
            final Consumer<Integer> consumer = seen::add;
            map.forEach(consumer);
            return seen;
        });
        register("forEach(biConsumer)", (random, map) -> {
            final List<String> seen = new ArrayList<>();
            final BiConsumer<Integer, Integer> consumer = (each, mapped) -> seen.add(each + "=" + mapped);
            map.forEach(consumer);
            return seen;
        });
        register("forEachValue", (random, map) -> {
            final List<Integer> seen = new ArrayList<>();
            final Procedure<Integer> procedure = seen::add;
            map.forEachValue(procedure);
            return seen;
        });
        register("forEachKey", (random, map) -> {
            final List<Integer> seen = new ArrayList<>();
            final Procedure<Integer> procedure = seen::add;
            map.forEachKey(procedure);
            return seen;
        });
        register("forEachKeyValue", (random, map) -> {
            final List<String> seen = new ArrayList<>();
            final Procedure2<Integer, Integer> procedure = (each, mapped) -> seen.add(each + "=" + mapped);
            map.forEachKeyValue(procedure);
            return seen;
        });
        register("forEachWith", (random, map) -> {
            final List<Integer> seen = new ArrayList<>();
            final Procedure2<Integer, Integer> procedure = (each, parameter) -> seen.add(each + parameter);
            map.forEachWith(procedure, 1000);
            return seen;
        });
        register("forEachWithIndex", (random, map) -> {
            final List<Integer> values = new ArrayList<>();
            final List<Integer> indexes = new ArrayList<>();
            final ObjectIntProcedure<Integer> procedure = (each, index) -> {
                values.add(each);
                indexes.add(index);
            };
            map.forEachWithIndex(procedure);
            return Arrays.asList(values, indexes);
        });
        register("tap", (random, map) -> {
            final List<Integer> seen = new ArrayList<>();
            final Procedure<Integer> procedure = seen::add;
            map.tap(procedure);
            return seen;
        });
        register("injectIntoKeyValue", (random, map) -> {
            final Function3<Integer, Integer, Integer, Integer> sum = (total, each, mapped) -> total + each * mapped;
            return map.injectIntoKeyValue(0, sum);
        });
    }

    private void registerQuestions() {
        register("count", (random, map) -> map.count(ODD));
        register("countWith", (random, map) -> map.countWith(BELOW, value(random)));
        register("containsAllIterable", (random, map) -> map.containsAllIterable(Lists.mutable.with(value(random))));
        register("containsAll", (random, map) -> map.containsAll(Lists.mutable.with(value(random), value(random))));
        register("containsAllArguments", (random, map) -> map.containsAllArguments(value(random), value(random)));
        register("containsAnyIterable", (random, map) -> map.containsAnyIterable(Sets.mutable.with(value(random))));
        register("containsAny", (random, map) -> map.containsAny(Sets.mutable.with(value(random), value(random))));
        register("containsNoneIterable", (random, map) -> map.containsNoneIterable(Sets.mutable.with(value(random))));
        register("containsNone", (random, map) -> map.containsNone(Sets.mutable.with(value(random), value(random))));
        register("anySatisfy", (random, map) -> map.anySatisfy(BIG));
        register("anySatisfyWith", (random, map) -> map.anySatisfyWith(BELOW, value(random)));
        register("allSatisfy", (random, map) -> map.allSatisfy(BIG));
        register("allSatisfyWith", (random, map) -> map.allSatisfyWith(BELOW, value(random)));
        register("noneSatisfy", (random, map) -> map.noneSatisfy(BIG));
        register("noneSatisfyWith", (random, map) -> map.noneSatisfyWith(BELOW, value(random)));
        register("getFirst", (random, map) -> presence(map, map.getFirst()));
        register("getLast", (random, map) -> presence(map, map.getLast()));
        register("getAny", (random, map) -> presence(map, map.getAny()));
        register("getOnly", (random, map) -> map.getOnly());
        register("detect(predicate)", (random, map) -> {
            final int wanted = value(random);
            return map.detect(each -> each == wanted);
        });
        register("detect(predicate2)", (random, map) -> {
            final int wanted = key(random);
            return map.detect((each, mapped) -> each == wanted);
        });
        register("detectWith", (random, map) -> map.detectWith((each, wanted) -> each.equals(wanted), value(random)));
        register("detectOptional(predicate)", (random, map) -> {
            final int wanted = value(random);
            return map.detectOptional(each -> each == wanted);
        });
        register("detectOptional(predicate2)", (random, map) -> {
            final int wanted = key(random);
            return map.detectOptional((each, mapped) -> each == wanted);
        });
        register("detectWithOptional",
                (random, map) -> map.detectWithOptional((each, wanted) -> each.equals(wanted), value(random)));
        register("detectIfNone", (random, map) -> {
            final int wanted = value(random);
            return map.detectIfNone(each -> each == wanted, () -> -1);
        });
        register("detectWithIfNone", (random, map) -> map.detectWithIfNone(
                (each, wanted) -> each.equals(wanted), value(random), () -> -1));
        register("min()", (random, map) -> map.min());
        register("max()", (random, map) -> map.max());
        register("min(comparator)", (random, map) -> map.min(REVERSE));
        register("max(comparator)", (random, map) -> map.max(REVERSE));
        register("minBy", (random, map) -> map.minBy(NEGATE));
        register("maxBy", (random, map) -> map.maxBy(NEGATE));
        register("minOptional()", (random, map) -> map.minOptional());
        register("maxOptional()", (random, map) -> map.maxOptional());
        register("minOptional(comparator)", (random, map) -> map.minOptional(REVERSE));
        register("maxOptional(comparator)", (random, map) -> map.maxOptional(REVERSE));
        register("minByOptional", (random, map) -> map.minByOptional(NEGATE));
        register("maxByOptional", (random, map) -> map.maxByOptional(NEGATE));
        register("chunk", (random, map) -> map.chunk(1 + random.nextInt(5)));
    }

    private static Object presence(MutableMap<Integer, Integer> map, Integer found) {
        if (found == null) {
            return "none";
        }
        return map.containsValue(found) ? "present" : ABSENT;
    }

    private void registerCopiesOfValues() {
        register("select(predicate)", (random, map) -> map.select(ODD));
        register("select(predicate,target)", (random, map) -> map.select(ODD, Bags.mutable.empty()));
        register("selectWith", (random, map) -> map.selectWith(BELOW, value(random)));
        register("selectWith(target)", (random, map) -> map.selectWith(BELOW, value(random), Lists.mutable.empty()));
        register("reject(predicate)", (random, map) -> map.reject(ODD));
        register("reject(predicate,target)", (random, map) -> map.reject(ODD, Bags.mutable.empty()));
        register("rejectWith", (random, map) -> map.rejectWith(BELOW, value(random)));
        register("rejectWith(target)", (random, map) -> map.rejectWith(BELOW, value(random), Lists.mutable.empty()));
        register("selectInstancesOf", (random, map) -> map.selectInstancesOf(Integer.class));
        register("partition", (random, map) -> map.partition(ODD));
        register("partitionWith", (random, map) -> map.partitionWith(BELOW, value(random)));
        register("collect(function)", (random, map) -> map.collect(DOUBLE));
        register("collect(function,target)", (random, map) -> map.collect(DOUBLE, Lists.mutable.empty()));
        register("collectWith", (random, map) -> map.collectWith(ADD, value(random)));
        register("collectWith(target)", (random, map) -> map.collectWith(ADD, value(random), Lists.mutable.empty()));
        register("collectIf", (random, map) -> map.collectIf(ODD, DOUBLE));
        register("collectIf(target)", (random, map) -> map.collectIf(ODD, DOUBLE, Lists.mutable.empty()));
        register("flatCollect", (random, map) -> map.flatCollect(TWICE));
        register("flatCollect(target)", (random, map) -> map.flatCollect(TWICE, Lists.mutable.empty()));
        register("flatCollectWith", (random, map) -> map.flatCollectWith(PLUS_LIST, value(random)));
        register("flatCollectWith(target)",
                (random, map) -> map.flatCollectWith(PLUS_LIST, value(random), Lists.mutable.empty()));
        register("zip", (random, map) -> map.zip(CONSTANTS));
        register("zip(target)", (random, map) -> map.zip(CONSTANTS, Lists.mutable.empty()));
        register("zipWithIndex", (random, map) -> new ZippedWithIndex(map.zipWithIndex()));
        register("zipWithIndex(target)", (random, map) -> new ZippedWithIndex(map.zipWithIndex(Lists.mutable.empty())));
        register("groupBy", (random, map) -> map.groupBy(MODULO));
        register("groupBy(target)", (random, map) -> map.groupBy(MODULO, emptyMultimap()));
        register("groupByEach", (random, map) -> map.groupByEach(TWICE));
        register("groupByEach(target)", (random, map) -> map.groupByEach(TWICE, emptyMultimap()));
        register("groupByUniqueKey", (random, map) -> map.groupByUniqueKey(DOUBLE));
        register("groupByUniqueKey(target)", (random, map) -> map.groupByUniqueKey(DOUBLE, Maps.mutable.empty()));
        register("groupByAndCollect", (random, map) -> map.groupByAndCollect(MODULO, DOUBLE, emptyMultimap()));
        register("countBy", (random, map) -> map.countBy(MODULO));
        register("countBy(target)", (random, map) -> map.countBy(MODULO, Bags.mutable.empty()));
        register("countByWith", (random, map) -> map.countByWith(ADD, value(random)));
        register("countByWith(target)", (random, map) -> map.countByWith(ADD, value(random), Bags.mutable.empty()));
        register("countByEach", (random, map) -> map.countByEach(TWICE));
        register("countByEach(target)", (random, map) -> map.countByEach(TWICE, Bags.mutable.empty()));
        register("into", (random, map) -> map.into(Lists.mutable.empty()));
        register("aggregateBy(group,zero,function)", (random, map) -> map.aggregateBy(MODULO, ZERO, ADD));
        register("aggregateBy(group,zero,function,target)",
                (random, map) -> map.aggregateBy(MODULO, ZERO, ADD, Maps.mutable.empty()));
        register("aggregateBy(key,value,zero,function)",
                (random, map) -> map.aggregateBy(each -> each % 4, DOUBLE, ZERO, ADD));
        register("aggregateInPlaceBy", (random, map) -> map.aggregateInPlaceBy(
                MODULO, () -> Lists.mutable.<Integer>empty(), (list, each) -> list.add(each)));
        register("reduceBy(group,function)", (random, map) -> map.reduceBy(MODULO, ADD));
        register("reduceBy(group,function,target)", (random, map) -> map.reduceBy(MODULO, ADD, Maps.mutable.empty()));
    }

    private void registerPrimitiveCopies() {
        register("collectBoolean", (random, map) -> map.collectBoolean(each -> each % 2 == 0));
        register("collectByte", (random, map) -> map.collectByte(each -> (byte) (each * 3)));
        register("collectChar", (random, map) -> map.collectChar(each -> (char) ('a' + each)));
        register("collectDouble", (random, map) -> map.collectDouble(each -> each * 1.5));
        register("collectFloat", (random, map) -> map.collectFloat(each -> each * 2.5f));
        register("collectInt", (random, map) -> map.collectInt(each -> each + 1));
        register("collectLong", (random, map) -> map.collectLong(each -> each * 1000L));
        register("collectShort", (random, map) -> map.collectShort(each -> (short) (each - 5)));
        register("collectBoolean(target)",
                (random, map) -> map.collectBoolean(each -> each % 2 == 0, BooleanBags.mutable.empty()));
        register("collectByte(target)",
                (random, map) -> map.collectByte(each -> (byte) (each * 3), ByteBags.mutable.empty()));
        register("collectChar(target)",
                (random, map) -> map.collectChar(each -> (char) ('a' + each), CharBags.mutable.empty()));
        register("collectDouble(target)",
                (random, map) -> map.collectDouble(each -> each * 1.5, DoubleBags.mutable.empty()));
        register("collectFloat(target)",
                (random, map) -> map.collectFloat(each -> each * 2.5f, FloatBags.mutable.empty()));
        register("collectInt(target)", (random, map) -> map.collectInt(each -> each + 1, IntBags.mutable.empty()));
        register("collectLong(target)",
                (random, map) -> map.collectLong(each -> each * 1000L, LongBags.mutable.empty()));
        register("collectShort(target)",
                (random, map) -> map.collectShort(each -> (short) (each - 5), ShortBags.mutable.empty()));
        register("flatCollectBoolean",
                (random, map) -> map.flatCollectBoolean(each -> BooleanLists.mutable.with(each > 3),
                        BooleanBags.mutable.empty()));
        register("flatCollectByte",
                (random, map) -> map.flatCollectByte(each -> ByteLists.mutable.with((byte) (each + 1)),
                        ByteBags.mutable.empty()));
        register("flatCollectChar",
                (random, map) -> map.flatCollectChar(each -> CharLists.mutable.with((char) ('a' + each)),
                        CharBags.mutable.empty()));
        register("flatCollectDouble",
                (random, map) -> map.flatCollectDouble(each -> DoubleLists.mutable.with(each * 0.5),
                        DoubleBags.mutable.empty()));
        register("flatCollectFloat",
                (random, map) -> map.flatCollectFloat(each -> FloatLists.mutable.with(each * 0.5f),
                        FloatBags.mutable.empty()));
        register("flatCollectInt",
                (random, map) -> map.flatCollectInt(each -> IntLists.mutable.with(each, each + 1),
                        IntBags.mutable.empty()));
        register("flatCollectLong",
                (random, map) -> map.flatCollectLong(each -> LongLists.mutable.with(each),
                        LongBags.mutable.empty()));
        register("flatCollectShort",
                (random, map) -> map.flatCollectShort(each -> ShortLists.mutable.with((short) (each + 1)),
                        ShortBags.mutable.empty()));
    }

    private void registerFolds() {
        register("injectInto(object)", (random, map) -> map.injectInto(0, ADD));
        register("injectInto(int)", (random, map) -> {
            final IntObjectToIntFunction<Integer> function = (total, each) -> total + each;
            return map.injectInto(0, function);
        });
        register("injectInto(long)", (random, map) -> {
            final LongObjectToLongFunction<Integer> function = (total, each) -> total + each;
            return map.injectInto(0L, function);
        });
        register("injectInto(float)", (random, map) -> {
            final FloatObjectToFloatFunction<Integer> function = (total, each) -> total + each;
            return map.injectInto(0.0f, function);
        });
        register("injectInto(double)", (random, map) -> {
            final DoubleObjectToDoubleFunction<Integer> function = (total, each) -> total + each;
            return map.injectInto(0.0, function);
        });
        register("injectIntoInt", (random, map) -> map.injectIntoInt(0, (total, each) -> total + each));
        register("injectIntoLong", (random, map) -> map.injectIntoLong(0L, (total, each) -> total + each));
        register("injectIntoFloat", (random, map) -> map.injectIntoFloat(0.0f, (total, each) -> total + each));
        register("injectIntoDouble", (random, map) -> map.injectIntoDouble(0.0, (total, each) -> total + each));
        register("sumOfInt", (random, map) -> map.sumOfInt(each -> each));
        register("sumOfLong", (random, map) -> map.sumOfLong(each -> each * 3L));
        register("sumOfFloat", (random, map) -> map.sumOfFloat(each -> each * 0.5f));
        register("sumOfDouble", (random, map) -> map.sumOfDouble(each -> each * 0.25));
        register("sumByInt", (random, map) -> map.sumByInt(MODULO, each -> each));
        register("sumByLong", (random, map) -> map.sumByLong(MODULO, each -> each * 3L));
        register("sumByFloat", (random, map) -> map.sumByFloat(MODULO, each -> each * 0.5f));
        register("sumByDouble", (random, map) -> map.sumByDouble(MODULO, each -> each * 0.25));
        register("summarizeInt", (random, map) -> map.summarizeInt(each -> each));
        register("summarizeLong", (random, map) -> map.summarizeLong(each -> each * 3L));
        register("summarizeFloat", (random, map) -> map.summarizeFloat(each -> each * 0.5f));
        register("summarizeDouble", (random, map) -> map.summarizeDouble(each -> each * 0.25));
        register("reduce", (random, map) -> map.reduce((left, right) -> left + right));
        register("reduceInPlace(collector)",
                (random, map) -> map.reduceInPlace(java.util.stream.Collectors.counting()));
        register("reduceInPlace(supplier,accumulator)", (random, map) -> map.reduceInPlace(
                () -> new int[1], (total, each) -> total[0] += each)[0]);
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
            final Function<Integer, Object> function = each -> "v" + each;
            final String text = map.makeString(function, "<", ";", ">");
            return tokens(text.substring(1, text.length() - 1), ";");
        });
    }

    private static List<String> tokens(String text, String separator) {
        if (text.isEmpty()) {
            return List.of();
        }
        final List<String> parts = new ArrayList<>(Arrays.asList(text.split(java.util.regex.Pattern.quote(separator))));
        Collections.sort(parts);
        return parts;
    }

    private void registerConversions() {
        register("toList", (random, map) -> map.toList());
        register("toSet", (random, map) -> map.toSet());
        register("toBag", (random, map) -> map.toBag());
        register("toSortedList()", (random, map) -> new OrderedResult(map.toSortedList()));
        register("toSortedList(comparator)", (random, map) -> new OrderedResult(map.toSortedList(REVERSE)));
        register("toSortedListBy", (random, map) -> new OrderedResult(map.toSortedListBy(NEGATE)));
        register("toSortedSet()", (random, map) -> new OrderedResult(map.toSortedSet()));
        register("toSortedSet(comparator)", (random, map) -> new OrderedResult(map.toSortedSet(REVERSE)));
        register("toSortedSetBy", (random, map) -> new OrderedResult(map.toSortedSetBy(NEGATE)));
        register("toSortedBag()", (random, map) -> new OrderedResult(map.toSortedBag()));
        register("toSortedBag(comparator)", (random, map) -> new OrderedResult(map.toSortedBag(REVERSE)));
        register("toSortedBagBy", (random, map) -> new OrderedResult(map.toSortedBagBy(NEGATE)));
        register("toMap(key,value)", (random, map) -> map.toMap(DOUBLE, NEGATE));
        register("toMap(key,value,target)", (random, map) -> map.toMap(DOUBLE, NEGATE, Maps.mutable.empty()));
        register("toSortedMap(key,value)", (random, map) -> map.toSortedMap(DOUBLE, NEGATE));
        register("toSortedMap(comparator,key,value)", (random, map) -> map.toSortedMap(REVERSE, DOUBLE, NEGATE));
        register("toSortedMapBy", (random, map) -> map.toSortedMapBy(NEGATE, DOUBLE, NEGATE));
        register("toBiMap", (random, map) -> map.toBiMap(DOUBLE, NEGATE));
        register("toArray()", (random, map) -> map.toArray());
        register("toArray(array)", (random, map) -> map.toArray(new Integer[random.nextInt(8)]));
        register("toImmutable", (random, map) -> map.toImmutable());
        register("toImmutableList", (random, map) -> map.toImmutableList());
        register("toImmutableSet", (random, map) -> map.toImmutableSet());
        register("toImmutableBag", (random, map) -> map.toImmutableBag());
        register("toImmutableSortedList()", (random, map) -> new OrderedResult(map.toImmutableSortedList()));
        register("toImmutableSortedList(comparator)", 
                (random, map) -> new OrderedResult(map.toImmutableSortedList(REVERSE)));
        register("toImmutableSortedListBy", (random, map) -> new OrderedResult(map.toImmutableSortedListBy(NEGATE)));
        register("toImmutableSortedSet()", (random, map) -> new OrderedResult(map.toImmutableSortedSet()));
        register("toImmutableSortedSet(comparator)", 
                (random, map) -> new OrderedResult(map.toImmutableSortedSet(REVERSE)));
        register("toImmutableSortedSetBy", (random, map) -> new OrderedResult(map.toImmutableSortedSetBy(NEGATE)));
        register("toImmutableSortedBag()", (random, map) -> new OrderedResult(map.toImmutableSortedBag()));
        register("toImmutableSortedBag(comparator)", 
                (random, map) -> new OrderedResult(map.toImmutableSortedBag(REVERSE)));
        register("toImmutableSortedBagBy", (random, map) -> new OrderedResult(map.toImmutableSortedBagBy(NEGATE)));
        register("toImmutableMap", (random, map) -> map.toImmutableMap(DOUBLE, NEGATE));
        register("toImmutableBiMap", (random, map) -> map.toImmutableBiMap(DOUBLE, NEGATE));
    }

    private void registerMapResults() {
        register("select(predicate2)", (random, map) -> map.select(PAIRED));
        register("reject(predicate2)", (random, map) -> map.reject(PAIRED));
        register("collect(function2)", (random, map) -> map.collect((each, mapped) -> pair(each, mapped + 1)));
        register("collectValues", (random, map) -> map.collectValues((each, mapped) -> each + mapped));
        register("collectKeysUnique", (random, map) -> map.collectKeysUnique((each, mapped) -> each + 1000));
        register("flipUniqueValues", (random, map) -> map.flipUniqueValues());
        register("flip", (random, map) -> map.flip());
        register("clone", (random, map) -> map.clone());
        register("newEmpty", (random, map) -> map.newEmpty());
        register("asSynchronized", (random, map) -> map.asSynchronized());
        register("asUnmodifiable", (random, map) -> map.asUnmodifiable());
    }

    private void registerMapWrites() {
        register("withKeyValue", (random, map) -> map.withKeyValue(key(random), value(random)));
        register("withAllKeyValues", (random, map) -> map.withAllKeyValues(
                Lists.mutable.with(pair(key(random), value(random)), pair(key(random), value(random)))));
        register("withAllKeyValueArguments", (random, map) -> map.withAllKeyValueArguments(
                pair(key(random), value(random)), pair(key(random), value(random))));
        register("withoutKey", (random, map) -> map.withoutKey(key(random)));
        register("withoutAllKeys", (random, map) -> map.withoutAllKeys(Sets.mutable.with(key(random), key(random))));
        register("collectKeysAndValues", (random, map) -> map.collectKeysAndValues(
                Lists.mutable.with(key(random), key(random)), each -> each, each -> each % VALUE_RANGE));
        register("withMap", (random, map) -> {
            final MutableMap<Integer, Integer> entries = someEntries(random);
            if (map instanceof ConcurrentMutableMap<Integer, Integer> concurrent) {
                return concurrent.withMap(entries);
            }
            map.putAll(entries);
            return map;
        });
        register("withMapIterable", (random, map) -> {
            final MutableMap<Integer, Integer> entries = someEntries(random);
            if (map instanceof ConcurrentMutableMap<Integer, Integer> concurrent) {
                return concurrent.withMapIterable(entries);
            }
            map.putAllMapIterable(entries);
            return map;
        });
    }

    static String outcome(
            BiFunction<Random, MutableMap<Integer, Integer>, Object> action, long stepSeed,
            MutableMap<Integer, Integer> map) {
        try {
            return ResultForms.canonical(action.apply(new Random(stepSeed), map));
        } catch (RuntimeException failure) {
            return "throws " + failure.getClass().getName();
        }
    }

    static String signature(Method method) {
        final List<String> types = new ArrayList<>();
        for (Class<?> type : method.getParameterTypes()) {
            types.add(type.getSimpleName());
        }
        return method.getName() + "(" + String.join(",", types) + ")";
    }

    /**
     * Returns a view of the map as the interface that records the signature of every method called on it.
     */
    @SuppressWarnings("unchecked")
    static ConcurrentMutableMap<Integer, Integer> recording(Object target, Set<String> recorded) {
        return (ConcurrentMutableMap<Integer, Integer>) Proxy.newProxyInstance(
                ConcurrentMutableMap.class.getClassLoader(), new Class<?>[] {ConcurrentMutableMap.class},
                (proxy, method, arguments) -> {
                    recorded.add(signature(method));
                    try {
                        return method.invoke(target, arguments);
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657})
    void everyStepAgreesWithEclipsesOwnMap(long seed) {
        final Random random = new Random(seed);
        final List<Map.Entry<String, BiFunction<Random, MutableMap<Integer, Integer>, Object>>> calls =
                new ArrayList<>(actions.entrySet());
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> adapter =
                new EclipseObjectObjectConcurrentHashMap<>();
        final MutableMap<Integer, Integer> viaProxy = recording(adapter, new TreeSet<>());
        final MutableMap<Integer, Integer> reference = Maps.mutable.empty();
        for (int step = 0; step < STEPS; step++) {
            final Map.Entry<String, BiFunction<Random, MutableMap<Integer, Integer>, Object>> call =
                    calls.get(random.nextInt(calls.size()));
            final long stepSeed = random.nextLong();
            final String where = "seed " + seed + ", step " + step + ", " + call.getKey();
            final String expected = outcome(call.getValue(), stepSeed, reference);
            assertEquals(expected, outcome(call.getValue(), stepSeed, viaProxy), where);
            assertEquals(reference, adapter, where + ": reference.equals(adapter)");
            assertEquals(adapter, reference, where + ": adapter.equals(reference)");
            assertEquals(reference.hashCode(), adapter.hashCode(), where + ": hashCode");
            assertEquals(reference.size(), adapter.size(), where + ": size");
        }
    }

    @Test
    void theActionsCallEveryPublicMethodOfTheInterface() {
        final Set<String> recorded = new TreeSet<>();
        for (long seed = 1; seed <= 4; seed++) {
            final Random random = new Random(seed);
            final MutableMap<Integer, Integer> viaProxy =
                    recording(new EclipseObjectObjectConcurrentHashMap<>(), recorded);
            for (int fill = 0; fill < 20; fill++) {
                viaProxy.put(key(random), value(random));
            }
            for (BiFunction<Random, MutableMap<Integer, Integer>, Object> action : actions.values()) {
                outcome(action, random.nextLong(), viaProxy);
            }
        }
        final Set<String> expected = new TreeSet<>();
        for (Method method : ConcurrentMutableMap.class.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) {
                expected.add(signature(method));
            }
        }
        expected.removeAll(Set.of("equals(Object)", "hashCode()", "toString()"));
        final Set<String> missing = new TreeSet<>(expected);
        missing.removeAll(recorded);
        assertEquals(new TreeSet<String>(), missing, "methods of the interface that no action called");
    }

    @Test
    void theMapsThatMethodsReturnAreOurAdapter() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        map.put(1, 10);
        map.put(2, 20);
        final Class<?> adapter = EclipseObjectObjectConcurrentHashMap.class;
        assertInstanceOf(adapter, map.select(PAIRED));
        assertInstanceOf(adapter, map.reject(PAIRED));
        assertInstanceOf(adapter, map.collect((key, value) -> pair(key, value)));
        assertInstanceOf(adapter, map.collectValues((key, value) -> key + value));
        assertInstanceOf(adapter, map.collectKeysUnique((key, value) -> key + 100));
        assertInstanceOf(adapter, map.flipUniqueValues());
        assertInstanceOf(adapter, map.clone());
        assertInstanceOf(adapter, map.newEmpty());
        assertEquals(map, map.clone());
        assertEquals(map.policy(), map.newEmpty().policy());
    }

    @Test
    void withMapAndWithMapIterableReturnTheSameAdapterAndAddTheEntries() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        final Map<Integer, Integer> plain = new LinkedHashMap<>();
        plain.put(1, 10);
        plain.put(2, 20);
        assertSame(map, map.withMap(plain));
        assertEquals(plain, map);
        final MutableMap<Integer, Integer> eclipse = Maps.mutable.empty();
        eclipse.put(3, 30);
        assertSame(map, map.withMapIterable(eclipse));
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(30), map.get(3));
    }

    @Test
    void withMapRejectsANullKeyOrValueOfTheArgument() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        final Map<Integer, Integer> nullValue = new HashMap<>();
        nullValue.put(1, null);
        assertThrows(NullPointerException.class, () -> map.withMap(nullValue));
        final MutableMap<Integer, Integer> nullKey = Maps.mutable.empty();
        nullKey.put(null, 1);
        assertThrows(NullPointerException.class, () -> map.withMapIterable(nullKey));
    }

    @Test
    void aNullKeyOrValueGivenToAWritingMethodThrowsNullPointerException() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> adapter =
                new EclipseObjectObjectConcurrentHashMap<>();
        final MutableMap<Integer, Integer> map = adapter;
        assertThrows(NullPointerException.class, () -> map.put(null, 1));
        assertThrows(NullPointerException.class, () -> map.put(1, null));
        assertThrows(NullPointerException.class, () -> map.withKeyValue(null, 1));
        assertThrows(NullPointerException.class, () -> map.withKeyValue(1, null));
        assertThrows(NullPointerException.class, () -> map.getIfAbsentPut(1, (Integer) null));
        assertThrows(NullPointerException.class, () -> map.getIfAbsentPut(1, () -> null));
        assertThrows(NullPointerException.class, () -> map.updateValue(1, ZERO, each -> null));
        assertThrows(NullPointerException.class, () -> map.putIfAbsent(null, 1));
        assertEquals(0, adapter.size());
    }

    @Test
    void asSynchronizedReturnsAWrapperOverThisMapThatWritesThrough() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        final MutableMap<Integer, Integer> wrapper = map.asSynchronized();
        assertTrue(wrapper != map);
        wrapper.put(1, 10);
        assertEquals(10, map.get(1));
    }

    @Test
    void theViewsAreLiveAndANewOneIsReturnedPerCall() {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        final Set<Integer> keys = map.keySet();
        final java.util.Collection<Integer> values = map.values();
        map.put(1, 10);
        assertEquals(Set.of(1), keys);
        assertEquals(List.of(10), new ArrayList<>(values));
        assertTrue(map.keySet() != map.keySet());
        keys.remove(1);
        assertEquals(0, map.size());
        final MutableBag<Integer> bag = map.toBag();
        assertEquals(0, bag.size());
        final RichIterable<Integer> view = map.valuesView();
        assertEquals(0, view.size());
    }
}
