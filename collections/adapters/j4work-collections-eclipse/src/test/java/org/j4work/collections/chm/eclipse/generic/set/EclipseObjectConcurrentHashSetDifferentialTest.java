package org.j4work.collections.chm.eclipse.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.function.Function3;
import org.eclipse.collections.api.block.function.primitive.DoubleObjectToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.FloatObjectToFloatFunction;
import org.eclipse.collections.api.block.function.primitive.IntObjectToIntFunction;
import org.eclipse.collections.api.block.function.primitive.LongObjectToLongFunction;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.block.predicate.Predicate2;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.api.block.procedure.Procedure2;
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
import org.eclipse.collections.api.multimap.MutableMultimap;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.Pool;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.j4work.collections.chm.eclipse.OrderedResult;
import org.j4work.collections.chm.eclipse.ResultForms;
import org.j4work.collections.chm.eclipse.ZippedWithIndex;
import org.j4work.collections.chm.eclipse.primitive.map.RecordingProxy;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The adapter against Eclipse's own {@code UnifiedSet}: seeded random sequences of calls over a small range of elements
 * with null among them, each call made on both sets with the same arguments, the adapter through a proxy that records
 * which method of {@code MutableSet} or {@code Pool} was called. A step passes when the results agree (compared as a
 * sorted bag where Eclipse does not define an order, a collection by its contents, an exception by its class) and the
 * two sets are then equal both ways with the same hash code and size. What is compared is the contents of each result
 * and its kind, the Eclipse interface it implements, not the concrete class. The functions of the calls treat null as
 * a number of their own (1000) and never fail on it, so that a failure of a call is a failure of the set. Functions
 * that Eclipse leaves unordered are chosen so that the result does not depend on the iteration order: a predicate that
 * one element satisfies for {@code detect}, a commutative fold, keys that differ. {@code getFirst}, {@code getLast} and
 * {@code getAny} are compared as "an element of the set". {@code get(null)} is left out because {@code UnifiedSet}
 * returns its own internal stand-in for a null element from it. A second test proves that the recorded calls cover
 * every public method of {@code MutableSet} and of {@code Pool}. What is not compared is the liveness of the views,
 * which the tests of the wrappers and of the traversals under writes cover.
 */
class EclipseObjectConcurrentHashSetDifferentialTest {

    private static final int STEPS = 1000;
    private static final int ELEMENT_RANGE = 24;
    private static final int NULL_NUMBER = 1000;
    private static final int SMALL_FILL = 5;
    private static final int LARGE_FILL = 20;
    private static final int PRELOAD = 8;
    private static final int POWER_SET_LIMIT = 6;
    private static final int MANY_ELEMENTS = 18;
    private static final int MINIMUM_METHODS = 200;

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3, task -> {
        final Thread thread = new Thread(task);
        thread.setDaemon(true);
        return thread;
    });

    private static final Set<String> CONCRETE_LABELS =
            Set.of("with(first,second)", "with(first,second,third)", "with(elements)", "newEmpty(capacity)");

    private static final Predicate<@Nullable Integer> ODD = each -> number(each) % 2 == 1;
    private static final Predicate<@Nullable Integer> BIG = each -> number(each) > 7;
    private static final Predicate2<@Nullable Integer, Integer> BELOW = (each, limit) -> number(each) < limit;
    private static final Function<@Nullable Integer, Integer> DOUBLE = each -> number(each) * 2;
    private static final Function<@Nullable Integer, Integer> NEGATE = each -> -number(each);
    private static final Function<@Nullable Integer, Integer> MODULO = each -> each == null ? -1 : each % 3;
    private static final Function<@Nullable Integer, Iterable<@Nullable Integer>> TWICE =
            each -> Lists.mutable.with(number(each), number(each) + 100);
    private static final Function2<@Nullable Integer, Integer, Iterable<@Nullable Integer>> PLUS_LIST =
            (each, plus) -> Lists.mutable.with(number(each) + plus);
    private static final Function2<@Nullable Integer, Integer, Integer> ADD =
            (left, right) -> number(left) + number(right);
    private static final Function0<@Nullable Integer> ZERO = () -> 0;
    private static final Comparator<@Nullable Integer> REVERSE =
            Comparator.nullsFirst(Comparator.<@Nullable Integer>reverseOrder());
    private static final List<String> CONSTANTS = Collections.nCopies(ELEMENT_RANGE * 2, "x");

    final Map<String, BiFunction<Random, MutableSet<@Nullable Integer>, Object>> actions = new LinkedHashMap<>();

    EclipseObjectConcurrentHashSetDifferentialTest() {
        registerReads();
        registerTraversals();
        registerQuestions();
        registerSetAlgebra();
        registerCopies();
        registerPrimitiveCopies();
        registerFolds();
        registerTexts();
        registerConversions();
        registerWrites();
        registerPoolAndForms();
    }

    private static int number(@Nullable Integer each) {
        return each == null ? NULL_NUMBER : each;
    }

    private static int nullLowest(@Nullable Integer each) {
        return each == null ? -1 : each;
    }

    @Nullable
    private static Integer element(Random random) {
        final int draw = random.nextInt(ELEMENT_RANGE + 1);
        return draw == ELEMENT_RANGE ? null : Integer.valueOf(draw);
    }

    private static Integer present(Random random) {
        return random.nextInt(ELEMENT_RANGE);
    }

    private static MutableSet<@Nullable Integer> someElements(Random random) {
        return Sets.mutable.with(element(random), element(random), element(random));
    }

    private static MutableSet<@Nullable Integer> manyElements(Random random) {
        final MutableSet<@Nullable Integer> elements = Sets.mutable.empty();
        for (int count = 0; count < MANY_ELEMENTS; count++) {
            elements.add(element(random));
        }
        return elements;
    }

    private static MutableMultimap<@Nullable Integer, @Nullable Integer> emptyMultimap() {
        return Bags.mutable.<@Nullable Integer>empty().groupBy(each -> each);
    }

    private static Pool<@Nullable Integer> pool(MutableSet<@Nullable Integer> set) {
        // the subject of a step is a recording proxy of MutableSet and Pool, or UnifiedSet, which implements both
        @SuppressWarnings("unchecked") final Pool<@Nullable Integer> pool = (Pool<@Nullable Integer>) set;
        return pool;
    }

    private static MutableSet<@Nullable Integer> withTwo(
            MutableSet<@Nullable Integer> set, @Nullable Integer first, @Nullable Integer second) {
        if (set instanceof UnifiedSet<@Nullable Integer> unified) {
            return unified.with(first, second);
        }
        return ((EclipseObjectConcurrentHashSet<@Nullable Integer>) set).with(first, second);
    }

    private static MutableSet<@Nullable Integer> withThree(
            MutableSet<@Nullable Integer> set, @Nullable Integer first, @Nullable Integer second,
            @Nullable Integer third) {
        if (set instanceof UnifiedSet<@Nullable Integer> unified) {
            return unified.with(first, second, third);
        }
        return ((EclipseObjectConcurrentHashSet<@Nullable Integer>) set).with(first, second, third);
    }

    private static MutableSet<@Nullable Integer> withFour(
            MutableSet<@Nullable Integer> set, @Nullable Integer first, @Nullable Integer second,
            @Nullable Integer third, @Nullable Integer fourth) {
        if (set instanceof UnifiedSet<@Nullable Integer> unified) {
            return unified.with(first, second, third, fourth);
        }
        return ((EclipseObjectConcurrentHashSet<@Nullable Integer>) set).with(first, second, third, fourth);
    }

    private static MutableSet<@Nullable Integer> newEmptyWithCapacity(
            MutableSet<@Nullable Integer> set, int capacity) {
        if (set instanceof UnifiedSet<@Nullable Integer> unified) {
            return unified.newEmpty(capacity);
        }
        return ((EclipseObjectConcurrentHashSet<@Nullable Integer>) set).newEmpty(capacity);
    }

    /**
     * Compares an element that a method returned from the set: none for an empty set, otherwise present in the set.
     */
    private static Object presence(MutableSet<@Nullable Integer> set, @Nullable Integer found) {
        if (set.isEmpty()) {
            return found == null ? "none" : "an element of an empty set";
        }
        return set.contains(found) ? "present" : "absent";
    }

    private static List<String> tokens(String text, String separator) {
        if (text.isEmpty()) {
            return List.of();
        }
        final List<String> parts = new ArrayList<>(Arrays.asList(text.split(Pattern.quote(separator))));
        Collections.sort(parts);
        return parts;
    }

    private void register(String label, BiFunction<Random, MutableSet<@Nullable Integer>, Object> action) {
        if (actions.put(label, action) != null) {
            throw new IllegalStateException("label registered twice: " + label);
        }
    }

    private void registerReads() {
        register("size", (random, set) -> set.size());
        register("isEmpty", (random, set) -> set.isEmpty());
        register("notEmpty", (random, set) -> set.notEmpty());
        register("contains", (random, set) -> set.contains(element(random)));
        register("contains(object)", (random, set) -> {
            final Object notAnInteger = "not an integer";
            return set.contains(notAnInteger);
        });
        register("containsBy", (random, set) -> set.containsBy(DOUBLE, number(element(random)) * 2));
        register("containsAll", (random, set) -> set.containsAll(someElements(random)));
        register("containsAllIterable",
                (random, set) -> set.containsAllIterable(Lists.mutable.with(element(random), element(random))));
        register("containsAllArguments", (random, set) -> set.containsAllArguments(element(random), element(random)));
        register("containsAny", (random, set) -> set.containsAny(someElements(random)));
        register("containsAnyIterable", (random, set) -> set.containsAnyIterable(someElements(random)));
        register("containsNone", (random, set) -> set.containsNone(someElements(random)));
        register("containsNoneIterable", (random, set) -> set.containsNoneIterable(someElements(random)));
        register("getFirst", (random, set) -> presence(set, set.getFirst()));
        register("getLast", (random, set) -> presence(set, set.getLast()));
        register("getAny", (random, set) -> presence(set, set.getAny()));
        register("getOnly", (random, set) -> set.getOnly());
        register("equals", (random, set) -> set.equals(Sets.mutable.withAll(set)));
        register("equals(other)", (random, set) -> set.equals(someElements(random)));
        register("hashCode", (random, set) -> set.hashCode());
        register("toString", (random, set) -> {
            final String text = set.toString();
            return tokens(text.substring(1, text.length() - 1), ", ");
        });
        register("chunk", (random, set) -> set.chunk(1 + random.nextInt(5)));
        register("detect", (random, set) -> {
            final Integer wanted = element(random);
            return set.detect(each -> Objects.equals(each, wanted));
        });
        register("detectWith", (random, set) -> set.detectWith((each, wanted) -> Objects.equals(each, wanted),
                element(random)));
        register("detectOptional", (random, set) -> {
            final Integer wanted = random.nextBoolean() ? null : element(random);
            return set.detectOptional(each -> Objects.equals(each, wanted));
        });
        register("detectWithOptional", (random, set) -> set.detectWithOptional(
                (each, wanted) -> Objects.equals(each, wanted), random.nextBoolean() ? null : element(random)));
        register("detectIfNone", (random, set) -> {
            final Integer wanted = element(random);
            return set.detectIfNone(each -> Objects.equals(each, wanted), () -> -1);
        });
        register("detectWithIfNone", (random, set) -> set.detectWithIfNone(
                (each, wanted) -> Objects.equals(each, wanted), element(random), () -> -1));
        register("min()", (random, set) -> set.min());
        register("max()", (random, set) -> set.max());
        register("min(comparator)", (random, set) -> set.min(REVERSE));
        register("max(comparator)", (random, set) -> set.max(REVERSE));
        register("minBy", (random, set) -> set.minBy(NEGATE));
        register("maxBy", (random, set) -> set.maxBy(NEGATE));
        register("minOptional()", (random, set) -> set.minOptional());
        register("maxOptional()", (random, set) -> set.maxOptional());
        register("minOptional(comparator)", (random, set) -> set.minOptional(REVERSE));
        register("maxOptional(comparator)", (random, set) -> set.maxOptional(REVERSE));
        register("minByOptional", (random, set) -> set.minByOptional(NEGATE));
        register("maxByOptional", (random, set) -> set.maxByOptional(NEGATE));
    }

    private void registerTraversals() {
        register("iterator", (random, set) -> {
            final List<@Nullable Integer> seen = new ArrayList<>();
            set.iterator().forEachRemaining(seen::add);
            return seen;
        });
        register("spliterator", (random, set) -> set.spliterator());
        register("stream", (random, set) -> set.stream());
        register("parallelStream", (random, set) -> set.parallelStream());
        register("asLazy", (random, set) -> set.asLazy());
        register("asParallel", (random, set) -> set.asParallel(EXECUTOR, 1 + random.nextInt(5)).toList());
        register("each", (random, set) -> {
            final List<@Nullable Integer> seen = new ArrayList<>();
            final Procedure<@Nullable Integer> procedure = seen::add;
            set.each(procedure);
            return seen;
        });
        register("forEach(procedure)", (random, set) -> {
            final List<@Nullable Integer> seen = new ArrayList<>();
            final Procedure<@Nullable Integer> procedure = seen::add;
            set.forEach(procedure);
            return seen;
        });
        register("forEach(consumer)", (random, set) -> {
            final List<@Nullable Integer> seen = new ArrayList<>();
            final Consumer<@Nullable Integer> consumer = seen::add;
            set.forEach(consumer);
            return seen;
        });
        register("forEachWith", (random, set) -> {
            final List<@Nullable Integer> seen = new ArrayList<>();
            final Procedure2<@Nullable Integer, Integer> procedure =
                    (each, parameter) -> seen.add(number(each) + parameter);
            set.forEachWith(procedure, 1000);
            return seen;
        });
        register("forEachWithIndex", (random, set) -> {
            final List<@Nullable Integer> values = new ArrayList<>();
            final List<@Nullable Integer> indexes = new ArrayList<>();
            final ObjectIntProcedure<@Nullable Integer> procedure = (each, index) -> {
                values.add(each);
                indexes.add(index);
            };
            set.forEachWithIndex(procedure);
            return Arrays.asList(values, indexes);
        });
        register("tap", (random, set) -> {
            final List<@Nullable Integer> seen = new ArrayList<>();
            final Procedure<@Nullable Integer> procedure = seen::add;
            set.tap(procedure);
            return seen;
        });
    }

    private void registerQuestions() {
        register("count", (random, set) -> set.count(ODD));
        register("countWith", (random, set) -> set.countWith(BELOW, number(element(random))));
        register("anySatisfy", (random, set) -> set.anySatisfy(BIG));
        register("anySatisfyWith", (random, set) -> set.anySatisfyWith(BELOW, number(element(random))));
        register("allSatisfy", (random, set) -> set.allSatisfy(BIG));
        register("allSatisfyWith", (random, set) -> set.allSatisfyWith(BELOW, number(element(random))));
        register("noneSatisfy", (random, set) -> set.noneSatisfy(BIG));
        register("noneSatisfyWith", (random, set) -> set.noneSatisfyWith(BELOW, number(element(random))));
        register("isSubsetOf", (random, set) -> set.isSubsetOf(manyElements(random)));
        register("isProperSubsetOf", (random, set) -> set.isProperSubsetOf(manyElements(random)));
    }

    private void registerSetAlgebra() {
        register("union", (random, set) -> set.union(someElements(random)));
        register("intersect", (random, set) -> set.intersect(manyElements(random)));
        register("difference", (random, set) -> set.difference(someElements(random)));
        register("symmetricDifference", (random, set) -> set.symmetricDifference(someElements(random)));
        register("unionInto", (random, set) -> {
            final MutableSet<@Nullable Integer> target = Sets.mutable.empty();
            return set.unionInto(someElements(random), target);
        });
        register("intersectInto", (random, set) -> {
            final MutableSet<@Nullable Integer> target = Sets.mutable.empty();
            return set.intersectInto(manyElements(random), target);
        });
        register("differenceInto", (random, set) -> {
            final MutableSet<@Nullable Integer> target = Sets.mutable.empty();
            return set.differenceInto(someElements(random), target);
        });
        register("symmetricDifferenceInto", (random, set) -> {
            final MutableSet<@Nullable Integer> target = Sets.mutable.empty();
            return set.symmetricDifferenceInto(someElements(random), target);
        });
        register("powerSet", (random, set) -> set.size() <= POWER_SET_LIMIT ? set.powerSet() : "too large");
        register("cartesianProduct", (random, set) -> set.cartesianProduct(Sets.mutable.with(1, 2)));
    }

    private void registerCopies() {
        register("select(predicate)", (random, set) -> set.select(ODD));
        register("select(predicate,target)", (random, set) -> set.select(ODD, Bags.mutable.empty()));
        register("selectWith", (random, set) -> set.selectWith(BELOW, number(element(random))));
        register("selectWith(target)",
                (random, set) -> set.selectWith(BELOW, number(element(random)), Lists.mutable.empty()));
        register("reject(predicate)", (random, set) -> set.reject(ODD));
        register("reject(predicate,target)", (random, set) -> set.reject(ODD, Bags.mutable.empty()));
        register("rejectWith", (random, set) -> set.rejectWith(BELOW, number(element(random))));
        register("rejectWith(target)",
                (random, set) -> set.rejectWith(BELOW, number(element(random)), Lists.mutable.empty()));
        register("selectInstancesOf", (random, set) -> set.selectInstancesOf(Integer.class));
        register("partition", (random, set) -> set.partition(ODD));
        register("partitionWith", (random, set) -> set.partitionWith(BELOW, number(element(random))));
        register("selectAndRejectWith", (random, set) -> set.selectAndRejectWith(BELOW, number(element(random))));
        register("collect(function)", (random, set) -> set.collect(DOUBLE));
        register("collect(function,target)", (random, set) -> set.collect(DOUBLE, Lists.mutable.empty()));
        register("collectWith", (random, set) -> set.collectWith(ADD, number(element(random))));
        register("collectWith(target)",
                (random, set) -> set.collectWith(ADD, number(element(random)), Lists.mutable.empty()));
        register("collectIf", (random, set) -> set.collectIf(ODD, DOUBLE));
        register("collectIf(target)", (random, set) -> set.collectIf(ODD, DOUBLE, Lists.mutable.empty()));
        register("flatCollect", (random, set) -> set.flatCollect(TWICE));
        register("flatCollect(target)", (random, set) -> set.flatCollect(TWICE, Lists.mutable.empty()));
        register("flatCollectWith", (random, set) -> set.flatCollectWith(PLUS_LIST, number(element(random))));
        register("flatCollectWith(target)",
                (random, set) -> set.flatCollectWith(PLUS_LIST, number(element(random)), Lists.mutable.empty()));
        register("zip", (random, set) -> set.zip(CONSTANTS));
        register("zip(target)", (random, set) -> set.zip(CONSTANTS, Lists.mutable.empty()));
        register("zipWithIndex", (random, set) -> new ZippedWithIndex(set.zipWithIndex()));
        register("zipWithIndex(target)", (random, set) -> new ZippedWithIndex(set.zipWithIndex(Lists.mutable.empty())));
        register("groupBy", (random, set) -> set.groupBy(MODULO));
        register("groupBy(target)", (random, set) -> set.groupBy(MODULO, emptyMultimap()));
        register("groupByEach", (random, set) -> set.groupByEach(TWICE));
        register("groupByEach(target)", (random, set) -> set.groupByEach(TWICE, emptyMultimap()));
        register("groupByUniqueKey", (random, set) -> set.groupByUniqueKey(DOUBLE));
        register("groupByUniqueKey(target)", (random, set) -> set.groupByUniqueKey(DOUBLE, Maps.mutable.empty()));
        register("groupByAndCollect", (random, set) -> set.groupByAndCollect(MODULO, DOUBLE, emptyMultimap()));
        register("countBy", (random, set) -> set.countBy(MODULO));
        register("countBy(target)", (random, set) -> set.countBy(MODULO, Bags.mutable.empty()));
        register("countByWith", (random, set) -> set.countByWith(ADD, number(element(random))));
        register("countByWith(target)",
                (random, set) -> set.countByWith(ADD, number(element(random)), Bags.mutable.empty()));
        register("countByEach", (random, set) -> set.countByEach(TWICE));
        register("countByEach(target)", (random, set) -> set.countByEach(TWICE, Bags.mutable.empty()));
        register("into", (random, set) -> set.into(Lists.mutable.empty()));
        register("aggregateBy(group,zero,function)", (random, set) -> set.aggregateBy(MODULO, ZERO, ADD));
        register("aggregateBy(group,zero,function,target)",
                (random, set) -> set.aggregateBy(MODULO, ZERO, ADD, Maps.mutable.empty()));
        register("aggregateInPlaceBy", (random, set) -> set.aggregateInPlaceBy(
                MODULO, () -> Lists.mutable.<@Nullable Integer>empty(), (list, each) -> list.add(each)));
        register("reduceBy(group,function)", (random, set) -> set.reduceBy(MODULO, ADD));
        register("reduceBy(group,function,target)", (random, set) -> set.reduceBy(MODULO, ADD, Maps.mutable.empty()));
    }

    private void registerPrimitiveCopies() {
        register("collectBoolean", (random, set) -> set.collectBoolean(each -> number(each) % 2 == 0));
        register("collectByte", (random, set) -> set.collectByte(each -> (byte) (number(each) * 3)));
        register("collectChar", (random, set) -> set.collectChar(each -> (char) ('a' + number(each))));
        register("collectDouble", (random, set) -> set.collectDouble(each -> number(each) * 1.5));
        register("collectFloat", (random, set) -> set.collectFloat(each -> number(each) * 2.5f));
        register("collectInt", (random, set) -> set.collectInt(each -> number(each) + 1));
        register("collectLong", (random, set) -> set.collectLong(each -> number(each) * 1000L));
        register("collectShort", (random, set) -> set.collectShort(each -> (short) (number(each) - 5)));
        register("collectBoolean(target)",
                (random, set) -> set.collectBoolean(each -> number(each) % 2 == 0, BooleanBags.mutable.empty()));
        register("collectByte(target)",
                (random, set) -> set.collectByte(each -> (byte) (number(each) * 3), ByteBags.mutable.empty()));
        register("collectChar(target)",
                (random, set) -> set.collectChar(each -> (char) ('a' + number(each)), CharBags.mutable.empty()));
        register("collectDouble(target)",
                (random, set) -> set.collectDouble(each -> number(each) * 1.5, DoubleBags.mutable.empty()));
        register("collectFloat(target)",
                (random, set) -> set.collectFloat(each -> number(each) * 2.5f, FloatBags.mutable.empty()));
        register("collectInt(target)",
                (random, set) -> set.collectInt(each -> number(each) + 1, IntBags.mutable.empty()));
        register("collectLong(target)",
                (random, set) -> set.collectLong(each -> number(each) * 1000L, LongBags.mutable.empty()));
        register("collectShort(target)",
                (random, set) -> set.collectShort(each -> (short) (number(each) - 5), ShortBags.mutable.empty()));
        register("flatCollectBoolean", (random, set) -> set.flatCollectBoolean(
                each -> BooleanLists.mutable.with(number(each) > 3), BooleanBags.mutable.empty()));
        register("flatCollectByte", (random, set) -> set.flatCollectByte(
                each -> ByteLists.mutable.with((byte) (number(each) + 1)), ByteBags.mutable.empty()));
        register("flatCollectChar", (random, set) -> set.flatCollectChar(
                each -> CharLists.mutable.with((char) ('a' + number(each))), CharBags.mutable.empty()));
        register("flatCollectDouble", (random, set) -> set.flatCollectDouble(
                each -> DoubleLists.mutable.with(number(each) * 0.5), DoubleBags.mutable.empty()));
        register("flatCollectFloat", (random, set) -> set.flatCollectFloat(
                each -> FloatLists.mutable.with(number(each) * 0.5f), FloatBags.mutable.empty()));
        register("flatCollectInt", (random, set) -> set.flatCollectInt(
                each -> IntLists.mutable.with(number(each), number(each) + 1), IntBags.mutable.empty()));
        register("flatCollectLong", (random, set) -> set.flatCollectLong(
                each -> LongLists.mutable.with(number(each)), LongBags.mutable.empty()));
        register("flatCollectShort", (random, set) -> set.flatCollectShort(
                each -> ShortLists.mutable.with((short) (number(each) + 1)), ShortBags.mutable.empty()));
    }

    private void registerFolds() {
        register("injectInto(object)", (random, set) -> set.injectInto(0, ADD));
        register("injectInto(int)", (random, set) -> {
            final IntObjectToIntFunction<@Nullable Integer> function = (total, each) -> total + number(each);
            return set.injectInto(0, function);
        });
        register("injectInto(long)", (random, set) -> {
            final LongObjectToLongFunction<@Nullable Integer> function = (total, each) -> total + number(each);
            return set.injectInto(0L, function);
        });
        register("injectInto(float)", (random, set) -> {
            final FloatObjectToFloatFunction<@Nullable Integer> function = (total, each) -> total + number(each);
            return set.injectInto(0.0f, function);
        });
        register("injectInto(double)", (random, set) -> {
            final DoubleObjectToDoubleFunction<@Nullable Integer> function = (total, each) -> total + number(each);
            return set.injectInto(0.0, function);
        });
        register("injectIntoInt", (random, set) -> set.injectIntoInt(0, (total, each) -> total + number(each)));
        register("injectIntoLong", (random, set) -> set.injectIntoLong(0L, (total, each) -> total + number(each)));
        register("injectIntoFloat",
                (random, set) -> set.injectIntoFloat(0.0f, (total, each) -> total + number(each)));
        register("injectIntoDouble",
                (random, set) -> set.injectIntoDouble(0.0, (total, each) -> total + number(each)));
        register("injectIntoWith", (random, set) -> {
            final Function3<Integer, @Nullable Integer, Integer, Integer> sum =
                    (total, each, parameter) -> total + number(each) * parameter;
            return set.injectIntoWith(0, sum, 3);
        });
        register("sumOfInt", (random, set) -> set.sumOfInt(each -> number(each)));
        register("sumOfLong", (random, set) -> set.sumOfLong(each -> number(each) * 3L));
        register("sumOfFloat", (random, set) -> set.sumOfFloat(each -> number(each) * 0.5f));
        register("sumOfDouble", (random, set) -> set.sumOfDouble(each -> number(each) * 0.25));
        register("sumByInt", (random, set) -> set.sumByInt(MODULO, each -> number(each)));
        register("sumByLong", (random, set) -> set.sumByLong(MODULO, each -> number(each) * 3L));
        register("sumByFloat", (random, set) -> set.sumByFloat(MODULO, each -> number(each) * 0.5f));
        register("sumByDouble", (random, set) -> set.sumByDouble(MODULO, each -> number(each) * 0.25));
        register("summarizeInt", (random, set) -> set.summarizeInt(each -> number(each)));
        register("summarizeLong", (random, set) -> set.summarizeLong(each -> number(each) * 3L));
        register("summarizeFloat", (random, set) -> set.summarizeFloat(each -> number(each) * 0.5f));
        register("summarizeDouble", (random, set) -> set.summarizeDouble(each -> number(each) * 0.25));
        // Eclipse's reduce passes over a null element that comes first and hands one that comes later to the
        // operator, and null comes at a different place in each table: the operator is a maximum in which null is
        // below every element, so the result is the same wherever the null came
        register("reduce", (random, set) -> set.reduce(
                (left, right) -> Math.max(nullLowest(left), nullLowest(right))));
        register("reduceInPlace(collector)", (random, set) -> set.reduceInPlace(Collectors.counting()));
        register("reduceInPlace(supplier,accumulator)", (random, set) -> set.reduceInPlace(
                () -> new int[1], (total, each) -> total[0] += number(each))[0]);
    }

    private void registerTexts() {
        register("appendString(appendable)", (random, set) -> {
            final StringBuilder text = new StringBuilder();
            set.appendString(text);
            return tokens(text.toString(), ", ");
        });
        register("appendString(appendable,separator)", (random, set) -> {
            final StringBuilder text = new StringBuilder();
            set.appendString(text, ";");
            return tokens(text.toString(), ";");
        });
        register("appendString(appendable,start,separator,end)", (random, set) -> {
            final StringBuilder text = new StringBuilder();
            set.appendString(text, "<", ";", ">");
            return tokens(text.substring(1, text.length() - 1), ";");
        });
        register("makeString()", (random, set) -> tokens(set.makeString(), ", "));
        register("makeString(separator)", (random, set) -> tokens(set.makeString(";"), ";"));
        register("makeString(start,separator,end)", (random, set) -> {
            final String text = set.makeString("<", ";", ">");
            return tokens(text.substring(1, text.length() - 1), ";");
        });
        register("makeString(function,start,separator,end)", (random, set) -> {
            final Function<@Nullable Integer, Object> function = each -> "v" + each;
            final String text = set.makeString(function, "<", ";", ">");
            return tokens(text.substring(1, text.length() - 1), ";");
        });
    }

    private void registerConversions() {
        register("toList", (random, set) -> set.toList());
        register("toSet", (random, set) -> set.toSet());
        register("toBag", (random, set) -> set.toBag());
        register("toSortedList()", (random, set) -> new OrderedResult(set.toSortedList()));
        register("toSortedList(comparator)", (random, set) -> new OrderedResult(set.toSortedList(REVERSE)));
        register("toSortedListBy", (random, set) -> new OrderedResult(set.toSortedListBy(NEGATE)));
        register("toSortedSet()", (random, set) -> new OrderedResult(set.toSortedSet()));
        register("toSortedSet(comparator)", (random, set) -> new OrderedResult(set.toSortedSet(REVERSE)));
        register("toSortedSetBy", (random, set) -> new OrderedResult(set.toSortedSetBy(NEGATE)));
        register("toSortedBag()", (random, set) -> new OrderedResult(set.toSortedBag()));
        register("toSortedBag(comparator)", (random, set) -> new OrderedResult(set.toSortedBag(REVERSE)));
        register("toSortedBagBy", (random, set) -> new OrderedResult(set.toSortedBagBy(NEGATE)));
        register("toMap(key,value)", (random, set) -> set.toMap(DOUBLE, NEGATE));
        register("toMap(key,value,target)", (random, set) -> set.toMap(DOUBLE, NEGATE, Maps.mutable.empty()));
        register("toSortedMap(key,value)", (random, set) -> set.toSortedMap(DOUBLE, NEGATE));
        register("toSortedMap(comparator,key,value)", (random, set) -> set.toSortedMap(REVERSE, DOUBLE, NEGATE));
        register("toSortedMapBy", (random, set) -> set.toSortedMapBy(NEGATE, DOUBLE, NEGATE));
        register("toBiMap", (random, set) -> set.toBiMap(DOUBLE, NEGATE));
        register("toArray()", (random, set) -> set.toArray());
        register("toArray(array)", (random, set) -> set.toArray(new Integer[random.nextInt(8)]));
        register("toArray(generator)", (random, set) -> set.toArray(Integer[]::new));
        register("toImmutable", (random, set) -> set.toImmutable());
        register("toImmutableList", (random, set) -> set.toImmutableList());
        register("toImmutableSet", (random, set) -> set.toImmutableSet());
        register("toImmutableBag", (random, set) -> set.toImmutableBag());
        register("toImmutableSortedList()", (random, set) -> new OrderedResult(set.toImmutableSortedList()));
        register("toImmutableSortedList(comparator)",
                (random, set) -> new OrderedResult(set.toImmutableSortedList(REVERSE)));
        register("toImmutableSortedListBy", (random, set) -> new OrderedResult(set.toImmutableSortedListBy(NEGATE)));
        register("toImmutableSortedSet()", (random, set) -> new OrderedResult(set.toImmutableSortedSet()));
        register("toImmutableSortedSet(comparator)",
                (random, set) -> new OrderedResult(set.toImmutableSortedSet(REVERSE)));
        register("toImmutableSortedSetBy", (random, set) -> new OrderedResult(set.toImmutableSortedSetBy(NEGATE)));
        register("toImmutableSortedBag()", (random, set) -> new OrderedResult(set.toImmutableSortedBag()));
        register("toImmutableSortedBag(comparator)",
                (random, set) -> new OrderedResult(set.toImmutableSortedBag(REVERSE)));
        register("toImmutableSortedBagBy", (random, set) -> new OrderedResult(set.toImmutableSortedBagBy(NEGATE)));
        register("toImmutableMap", (random, set) -> set.toImmutableMap(DOUBLE, NEGATE));
        register("toImmutableBiMap", (random, set) -> set.toImmutableBiMap(DOUBLE, NEGATE));
        register("clone", (random, set) -> set.clone());
        register("newEmpty", (random, set) -> set.newEmpty());
        register("newEmpty(capacity)", (random, set) -> newEmptyWithCapacity(set, random.nextInt(40)));
        register("asSynchronized", (random, set) -> set.asSynchronized());
        register("asUnmodifiable", (random, set) -> set.asUnmodifiable());
    }

    private void registerWrites() {
        register("add", (random, set) -> set.add(element(random)));
        register("addAll", (random, set) -> set.addAll(someElements(random)));
        register("addAllIterable",
                (random, set) -> set.addAllIterable(Lists.mutable.with(element(random), element(random))));
        register("remove", (random, set) -> set.remove(element(random)));
        register("removeAll", (random, set) -> set.removeAll(someElements(random)));
        register("removeAllIterable",
                (random, set) -> set.removeAllIterable(Lists.mutable.with(element(random), element(random))));
        register("retainAll", (random, set) -> set.retainAll(manyElements(random)));
        register("retainAllIterable", (random, set) -> set.retainAllIterable(manyElements(random).toList()));
        register("removeIf(eclipse)", (random, set) -> {
            final int divisor = 3 + random.nextInt(5);
            final Predicate<@Nullable Integer> predicate = each -> number(each) % divisor == 0;
            return set.removeIf(predicate);
        });
        register("removeIf(jdk)", (random, set) -> {
            final int divisor = 3 + random.nextInt(5);
            final Collection<@Nullable Integer> collection = set;
            return collection.removeIf(each -> number(each) % divisor == 0);
        });
        register("removeIfWith", (random, set) -> {
            final int divisor = 3 + random.nextInt(5);
            return set.removeIfWith((each, parameter) -> number(each) % parameter == 0, divisor);
        });
        register("clear", (random, set) -> {
            set.clear();
            return null;
        });
        register("with", (random, set) -> set.with(element(random)));
        register("with(first,second)", (random, set) -> withTwo(set, element(random), element(random)));
        register("with(first,second,third)",
                (random, set) -> withThree(set, element(random), element(random), element(random)));
        register("with(elements)",
                (random, set) -> withFour(set, element(random), element(random), element(random), element(random)));
        register("withAll", (random, set) -> set.withAll(Lists.mutable.with(element(random), element(random))));
        register("without", (random, set) -> set.without(element(random)));
        register("withoutAll", (random, set) -> set.withoutAll(Lists.mutable.with(element(random), element(random))));
        register("iterator.remove", (random, set) -> {
            final int divisor = 3 + random.nextInt(5);
            final List<@Nullable Integer> removed = new ArrayList<>();
            final Iterator<@Nullable Integer> iterator = set.iterator();
            while (iterator.hasNext()) {
                final Integer each = iterator.next();
                if (number(each) % divisor == 0) {
                    iterator.remove();
                    removed.add(each);
                }
            }
            return removed;
        });
    }

    private void registerPoolAndForms() {
        register("get", (random, set) -> pool(set).get(present(random)));
        register("put", (random, set) -> pool(set).put(element(random)));
        register("removeFromPool", (random, set) -> pool(set).removeFromPool(element(random)));
    }

    static String outcome(
            BiFunction<Random, MutableSet<@Nullable Integer>, Object> action, long stepSeed,
            MutableSet<@Nullable Integer> set) {
        try {
            return ResultForms.canonical(action.apply(new Random(stepSeed), set));
        } catch (RuntimeException failure) {
            return "throws " + failure.getClass().getName();
        }
    }

    /**
     * Returns the set as the two interfaces that record the signature of every method called on it.
     */
    private static MutableSet<@Nullable Integer> recording(Object target, Set<String> recorded) {
        // the target is an EclipseObjectConcurrentHashSet of Integer, which implements both interfaces
        @SuppressWarnings("unchecked") final MutableSet<@Nullable Integer> proxy =
                (MutableSet<@Nullable Integer>) Proxy.newProxyInstance(
                        MutableSet.class.getClassLoader(), new Class<?>[] {MutableSet.class, Pool.class},
                        (instance, method, arguments) -> {
                            recorded.add(RecordingProxy.signature(method));
                            try {
                                return method.invoke(target, arguments);
                            } catch (InvocationTargetException failure) {
                                throw failure.getCause();
                            }
                        });
        return proxy;
    }

    private static MutableSet<@Nullable Integer> subject(
            String label, MutableSet<@Nullable Integer> adapter, MutableSet<@Nullable Integer> viaProxy) {
        return CONCRETE_LABELS.contains(label) ? adapter : viaProxy;
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89, 144, 233, 377, 610, 987, 1597, 2584, 4181, 6765, 10946,
        17711, 28657})
    void everyStepAgreesWithEclipsesOwnSet(long seed) {
        final Random random = new Random(seed);
        final List<Map.Entry<String, BiFunction<Random, MutableSet<@Nullable Integer>, Object>>> calls =
                new ArrayList<>(actions.entrySet());
        final EclipseObjectConcurrentHashSet<@Nullable Integer> adapter = new EclipseObjectConcurrentHashSet<>();
        final MutableSet<@Nullable Integer> viaProxy = recording(adapter, new TreeSet<>());
        final MutableSet<@Nullable Integer> reference = new UnifiedSet<>();
        for (int count = 0; count < PRELOAD; count++) {
            final Integer preloaded = element(random);
            reference.add(preloaded);
            adapter.add(preloaded);
        }
        for (int step = 0; step < STEPS; step++) {
            final Map.Entry<String, BiFunction<Random, MutableSet<@Nullable Integer>, Object>> call =
                    calls.get(random.nextInt(calls.size()));
            final long stepSeed = random.nextLong();
            final String where = "seed " + seed + ", step " + step + ", " + call.getKey();
            final String expected = outcome(call.getValue(), stepSeed, reference);
            assertEquals(expected, outcome(call.getValue(), stepSeed, subject(call.getKey(), adapter, viaProxy)),
                    where);
            assertEquals(reference, adapter, where + ": reference.equals(adapter)");
            assertEquals(adapter, reference, where + ": adapter.equals(reference)");
            assertEquals(reference.hashCode(), adapter.hashCode(), where + ": hashCode");
            assertEquals(reference.size(), adapter.size(), where + ": size");
        }
    }

    @Test
    void theActionsCallEveryPublicMethodOfMutableSetAndPool() {
        final Set<String> recorded = new TreeSet<>();
        for (long seed = 1; seed <= 4; seed++) {
            for (int fill : new int[] {SMALL_FILL, LARGE_FILL}) {
                final Random random = new Random(seed);
                final EclipseObjectConcurrentHashSet<@Nullable Integer> adapter =
                        new EclipseObjectConcurrentHashSet<>();
                final MutableSet<@Nullable Integer> viaProxy = recording(adapter, recorded);
                for (int count = 0; count < fill; count++) {
                    viaProxy.add(present(random));
                }
                for (Map.Entry<String, BiFunction<Random, MutableSet<@Nullable Integer>, Object>> call :
                        actions.entrySet()) {
                    outcome(call.getValue(), random.nextLong(), subject(call.getKey(), adapter, viaProxy));
                }
            }
        }
        final Set<String> expected = new TreeSet<>(RecordingProxy.interfaceSignatures(MutableSet.class));
        expected.addAll(RecordingProxy.interfaceSignatures(Pool.class));
        assertTrue(expected.size() > MINIMUM_METHODS, "the scan saw only " + expected.size() + " methods");
        final Set<String> missing = new TreeSet<>(expected);
        missing.removeAll(recorded);
        assertEquals(new TreeSet<String>(), missing, "methods of MutableSet or Pool that no action called");
    }

    @Test
    void theSetsThatMethodsReturnAreOurAdapterWithThePolicyOfTheSet() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        set.with(1, 2, 3);
        final Class<?> adapter = EclipseObjectConcurrentHashSet.class;
        final MutableSet<@Nullable Integer> one = Sets.mutable.with(1);
        final List<Object> results = Arrays.asList(set.select(ODD), set.reject(ODD), set.selectWith(BELOW, 3),
                set.rejectWith(BELOW, 3), set.selectInstancesOf(Integer.class), set.collect(DOUBLE),
                set.collectWith(ADD, 1), set.collectIf(ODD, DOUBLE), set.flatCollect(TWICE), set.union(one),
                set.intersect(one), set.difference(one), set.symmetricDifference(one), set.zip(CONSTANTS),
                set.zipWithIndex(), set.clone(), set.newEmpty(), set.newEmpty(10));
        for (Object result : results) {
            assertInstanceOf(adapter, result);
            assertEquals(set.policy(), ((EclipseObjectConcurrentHashSet<?>) result).policy());
        }
        assertEquals(set, set.clone());
        assertTrue(set.newEmpty().isEmpty());
        assertTrue(set.newEmpty(10).isEmpty());
    }

    @Test
    void theWithFormsAddTheElementsAndReturnTheSameSet() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        assertSame(set, set.with(1));
        assertSame(set, set.with(2, 3));
        assertSame(set, set.with(4, 5, 6));
        assertSame(set, set.with(9, null, 10, 9));
        assertSame(set, set.with());
        assertSame(set, set.withAll(Lists.mutable.with(7, 8)));
        assertSame(set, set.without(1));
        assertSame(set, set.withoutAll(Lists.mutable.with(2, 3)));
        assertEquals(new HashSet<>(Arrays.asList(4, 5, 6, 7, 8, 9, null, 10)), set);
    }

    @Test
    void aNullElementIsAcceptedKeptAndRemoved() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        assertTrue(set.add(null));
        assertTrue(!set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        assertNull(set.getFirst());
        assertTrue(set.remove(null));
        assertTrue(!set.contains(null));
        assertTrue(set.isEmpty());
    }

    /**
     * The operator of the reduce action above gives the same result wherever a null comes, so this test holds what it
     * cannot: Eclipse's own set never hands a null that the traversal met first to the accumulator, and neither does
     * the adapter. A set of null and one element is reduced for many elements, so that null comes first in some.
     */
    @Test
    void reduceNeverHandsANullThatComesFirstToTheAccumulatorAsEclipsesOwnSetDoesNot() {
        int adapterSetsWithNullFirst = 0;
        for (int element = 0; element < 1000; element++) {
            final MutableSet<@Nullable Integer> adapter = new EclipseObjectConcurrentHashSet<>();
            final MutableSet<@Nullable Integer> reference = new UnifiedSet<>();
            assertEquals(List.of(), callsWithNullOnTheLeft(reference, element), "Eclipse's set, element " + element);
            assertEquals(List.of(), callsWithNullOnTheLeft(adapter, element), "the adapter, element " + element);
            if (adapter.getFirst() == null) {
                adapterSetsWithNullFirst++;
            }
        }
        assertTrue(adapterSetsWithNullFirst > 0, "null came first in no set of the adapter: the test held nothing");
    }

    private static List<String> callsWithNullOnTheLeft(MutableSet<@Nullable Integer> set, int element) {
        set.add(null);
        set.add(element);
        final List<String> calls = new ArrayList<>();
        assertEquals(Optional.of(element), set.reduce((left, right) -> {
            if (left == null) {
                calls.add("null, " + right);
            }
            return Math.max(nullLowest(left), nullLowest(right));
        }));
        return calls;
    }

    /**
     * The getFirst and getLast actions above can only say that the answer is an element, because the order of the two
     * tables differs; this test holds which element it is.
     */
    @Test
    void getFirstAndGetLastAreTheEndsOfAnIteration() {
        final MutableSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        for (int element = 0; element < 100; element++) {
            set.add(element);
        }
        set.add(null);
        final List<@Nullable Integer> order = new ArrayList<>();
        for (final Integer element : set) {
            order.add(element);
        }
        assertEquals(101, order.size());
        assertEquals(order.get(0), set.getFirst());
        assertEquals(order.get(100), set.getLast());
    }
}
