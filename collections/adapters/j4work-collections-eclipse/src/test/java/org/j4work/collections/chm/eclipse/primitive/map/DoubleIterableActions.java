// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.primitive.BooleanLists;
import org.eclipse.collections.api.factory.primitive.ByteLists;
import org.eclipse.collections.api.factory.primitive.CharLists;
import org.eclipse.collections.api.factory.primitive.DoubleLists;
import org.eclipse.collections.api.factory.primitive.FloatLists;
import org.eclipse.collections.api.factory.primitive.DoubleLists;
import org.eclipse.collections.api.factory.primitive.IntLists;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.ShortLists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.list.primitive.MutableBooleanList;
import org.eclipse.collections.api.list.primitive.MutableDoubleList;
import org.j4work.collections.chm.eclipse.OrderedResult;

/**
 * The actions of the differential tests for the methods that {@code DoubleIterable} and {@code PrimitiveIterable}
 * declare as defaults (the collect forms into a target, the folds by type, the string forms, the sorted forms),
 * registered for any view of the map that is an {@code DoubleIterable}: the map itself, its key set or its values.
 * The result of an action does not depend on the iteration order, which the two maps do not share, except for the
 * actions that {@link #dependsOnOrder} names; the tests compute the expected result of those over the adapter's order.
 */
public final class DoubleIterableActions {

    /**
     * The names of the actions, in the signatures that the tests register, whose result depends on the order in which
     * the elements are walked: a floating-point sum or mean, a fold with a function that is not associative or
     * narrows its result after every step, the first of several elements that a predicate accepts and are not
     * identical (such as {@code 0.0} and {@code -0.0}), and the statistics, which hold a sum.
     */
    private static final Set<String> ORDER_DEPENDENT = Set.of("sum", "average", "averageIfEmpty", "reduce",
            "reduceIfEmpty", "injectInto", "injectIntoKeyValue", "injectIntoByte", "injectIntoChar", "injectIntoShort",
            "injectIntoInt", "injectIntoFloat", "injectIntoLong", "injectIntoDouble", "summaryStatistics",
            "detectIfNone");

    private DoubleIterableActions() {
    }

    /**
     * Returns whether the action of the signature has a result that depends on the iteration order, so that a test
     * cannot compare it with the result of another map, which iterates in another order.
     */
    public static boolean dependsOnOrder(String signature) {
        return ORDER_DEPENDENT.contains(signature.substring(0, signature.indexOf('(')));
    }

    private static List<String> tokens(String text, String separator) {
        return Arrays.stream(text.split(separator)).sorted().toList();
    }

    private static String strip(StringBuilder text) {
        return text.substring(1, text.length() - 1);
    }

    /**
     * Registers the actions that the views and the map have in common, each calling the view of the map it is given.
     */
    public static <M> void register(
            Map<String, BiFunction<Random, M, Object>> actions,
            Function<M, ? extends DoubleIterable> view) {
        registerTargets(actions, view);
        registerFolds(actions, view);
        registerStrings(actions, view);
        registerOthers(actions, view);
    }

    private static <M> void registerTargets(
            Map<String, BiFunction<Random, M, Object>> actions,
            Function<M, ? extends DoubleIterable> view) {
        actions.put("select(DoublePredicate,R)",
                (random, map) -> view.apply(map).select(each -> each % 2 == 0, DoubleLists.mutable.empty()));
        actions.put("reject(DoublePredicate,R)",
                (random, map) -> view.apply(map).reject(each -> each % 2 == 0, DoubleLists.mutable.empty()));
        actions.put("collect(DoubleToObjectFunction,Collection)", (random, map) -> {
            final MutableList<Double> target = Lists.mutable.empty();
            return view.apply(map).collect(each -> Double.valueOf(each * 2), target);
        });
        actions.put("flatCollect(DoubleToObjectFunction,Collection)", (random, map) -> {
            final MutableList<Double> target = Lists.mutable.empty();
            return view.apply(map).flatCollect(each -> Lists.mutable.of(each, each + 1), target);
        });
        actions.put("collectBoolean(DoubleToBooleanFunction,R)", (random, map) -> {
            return view.apply(map).collectBoolean(each -> each > 0, BooleanLists.mutable.empty());
        });
        actions.put("collectByte(DoubleToByteFunction,R)",
                (random, map) -> view.apply(map).collectByte(each -> (byte) each, ByteLists.mutable.empty()));
        actions.put("collectChar(DoubleToCharFunction,R)",
                (random, map) -> view.apply(map).collectChar(each -> (char) (each + 100), CharLists.mutable.empty()));
        actions.put("collectShort(DoubleToShortFunction,R)",
                (random, map) -> view.apply(map).collectShort(each -> (short) each, ShortLists.mutable.empty()));
        actions.put("collectInt(DoubleToIntFunction,R)",
                (random, map) -> view.apply(map).collectInt(each -> (int) (each * 3), IntLists.mutable.empty()));
        actions.put("collectFloat(DoubleToFloatFunction,R)",
                (random, map) -> view.apply(map)
                        .collectFloat(each -> (float) (each / 2.0f), FloatLists.mutable.empty()));
        actions.put("collectLong(DoubleToLongFunction,R)",
                (random, map) -> view.apply(map).collectLong(each -> (long) (each * 5L), LongLists.mutable.empty()));
        actions.put("collectDouble(DoubleToDoubleFunction,R)",
                (random, map) -> view.apply(map).collectDouble(each -> each / 4.0, DoubleLists.mutable.empty()));
    }

    private static <M> void registerFolds(
            Map<String, BiFunction<Random, M, Object>> actions,
            Function<M, ? extends DoubleIterable> view) {
        actions.put("noneSatisfy(DoublePredicate)", (random, map) -> view.apply(map).noneSatisfy(each -> each > 15));
        actions.put("injectIntoBoolean(boolean,BooleanIntToBooleanFunction)", (random, map) -> view.apply(map)
                .injectIntoBoolean(false, (accumulator, each) -> accumulator || each > 5));
        actions.put("injectIntoByte(byte,ByteIntToByteFunction)", (random, map) -> view.apply(map)
                .injectIntoByte((byte) 0, (accumulator, each) -> (byte) (accumulator + each)));
        actions.put("injectIntoChar(char,CharIntToCharFunction)", (random, map) -> view.apply(map)
                .injectIntoChar('a', (accumulator, each) -> (char) (accumulator + each)));
        actions.put("injectIntoShort(short,ShortIntToShortFunction)", (random, map) -> view.apply(map)
                .injectIntoShort((short) 0, (accumulator, each) -> (short) (accumulator + each)));
        actions.put("injectIntoInt(double,IntDoubleToIntFunction)", (random, map) -> view.apply(map)
                .injectIntoInt(7, (accumulator, each) -> (int) (accumulator + each)));
        actions.put("injectIntoFloat(float,FloatIntToFloatFunction)",
                (random, map) -> view.apply(map)
                        .injectIntoFloat(0.5f, (accumulator, each) -> (float) (accumulator + each)));
        actions.put("injectIntoLong(long,LongIntToLongFunction)",
                (random, map) -> view.apply(map)
                        .injectIntoLong(3L, (accumulator, each) -> (long) (accumulator + each)));
        actions.put("injectIntoDouble(double,DoubleIntToDoubleFunction)",
                (random, map) -> view.apply(map).injectIntoDouble(0.25, (accumulator, each) -> accumulator + each));
        actions.put("reduce(LongIntToLongFunction)",
                (random, map) -> view.apply(map).reduce((total, each) -> total + each));
    }

    private static <M> void registerStrings(
            Map<String, BiFunction<Random, M, Object>> actions,
            Function<M, ? extends DoubleIterable> view) {
        actions.put("makeString()", (random, map) -> tokens(view.apply(map).makeString(), ", "));
        actions.put("makeString(String)", (random, map) -> tokens(view.apply(map).makeString(";"), ";"));
        actions.put("makeString(String,String,String)", (random, map) -> {
            final StringBuilder text = new StringBuilder(view.apply(map).makeString("[", ",", "]"));
            return tokens(strip(text), ",");
        });
        actions.put("appendString(Appendable)", (random, map) -> {
            final StringBuilder text = new StringBuilder();
            view.apply(map).appendString(text);
            return tokens(text.toString(), ", ");
        });
        actions.put("appendString(Appendable,String)", (random, map) -> {
            final StringBuilder text = new StringBuilder();
            view.apply(map).appendString(text, "|");
            return tokens(text.toString(), "\\|");
        });
    }

    private static <M> void registerOthers(
            Map<String, BiFunction<Random, M, Object>> actions,
            Function<M, ? extends DoubleIterable> view) {
        actions.put("forEach(DoubleProcedure)", (random, map) -> {
            final MutableDoubleList seen = DoubleLists.mutable.empty();
            view.apply(map).forEach(seen::add);
            return seen;
        });
        actions.put("tap(DoubleProcedure)", (random, map) -> {
            final MutableDoubleList seen = DoubleLists.mutable.empty();
            view.apply(map).tap(seen::add);
            return seen;
        });
        actions.put("isEmpty()", (random, map) -> view.apply(map).isEmpty());
        actions.put("notEmpty()", (random, map) -> view.apply(map).notEmpty());
        actions.put("chunk(double)", (random, map) -> view.apply(map).chunk(random.nextInt(5) + 1));
        actions.put("summaryStatistics()", (random, map) -> view.apply(map).summaryStatistics());
        actions.put("toSortedList(DoubleComparator)", (random, map) -> new OrderedResult(
                view.apply(map).toSortedList((left, right) -> Double.compare(right, left))));
        actions.put("toSortedListBy(DoubleToObjectFunction)", (random, map) -> new OrderedResult(
                view.apply(map).toSortedListBy(each -> Double.valueOf(-each))));
        actions.put("toSortedListBy(DoubleToObjectFunction,Comparator)", (random, map) -> {
            final Comparator<Double> descending = Comparator.reverseOrder();
            return new OrderedResult(view.apply(map).toSortedListBy(each -> Double.valueOf(each), descending));
        });
    }
}
