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
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.primitive.BooleanLists;
import org.eclipse.collections.api.factory.primitive.ByteLists;
import org.eclipse.collections.api.factory.primitive.CharLists;
import org.eclipse.collections.api.factory.primitive.DoubleLists;
import org.eclipse.collections.api.factory.primitive.FloatLists;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.IntLists;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.ShortLists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.list.primitive.MutableBooleanList;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.j4work.collections.chm.eclipse.OrderedResult;

/**
 * The actions of the differential tests for the methods that {@code LongIterable} and {@code PrimitiveIterable}
 * declare as defaults (the collect forms into a target, the folds by type, the string forms, the sorted forms),
 * registered for any view of the map that is an {@code LongIterable}: the map itself, its key set or its values.
 * The result of an action does not depend on the iteration order, which the two maps do not share, except for the
 * actions that {@link #dependsOnOrder} names; the tests compute the expected result of those over the adapter's order.
 */
public final class LongIterableActions {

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

    private LongIterableActions() {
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
            Function<M, ? extends LongIterable> view) {
        registerTargets(actions, view);
        registerFolds(actions, view);
        registerStrings(actions, view);
        registerOthers(actions, view);
    }

    private static <M> void registerTargets(
            Map<String, BiFunction<Random, M, Object>> actions,
            Function<M, ? extends LongIterable> view) {
        actions.put("select(LongPredicate,R)",
                (random, map) -> view.apply(map).select(each -> each % 2 == 0, LongLists.mutable.empty()));
        actions.put("reject(LongPredicate,R)",
                (random, map) -> view.apply(map).reject(each -> each % 2 == 0, LongLists.mutable.empty()));
        actions.put("collect(LongToObjectFunction,Collection)", (random, map) -> {
            final MutableList<Long> target = Lists.mutable.empty();
            return view.apply(map).collect(each -> Long.valueOf(each * 2), target);
        });
        actions.put("flatCollect(LongToObjectFunction,Collection)", (random, map) -> {
            final MutableList<Long> target = Lists.mutable.empty();
            return view.apply(map).flatCollect(each -> Lists.mutable.of(each, each + 1), target);
        });
        actions.put("collectBoolean(LongToBooleanFunction,R)", (random, map) -> {
            return view.apply(map).collectBoolean(each -> each > 0, BooleanLists.mutable.empty());
        });
        actions.put("collectByte(LongToByteFunction,R)",
                (random, map) -> view.apply(map).collectByte(each -> (byte) each, ByteLists.mutable.empty()));
        actions.put("collectChar(LongToCharFunction,R)",
                (random, map) -> view.apply(map).collectChar(each -> (char) (each + 100), CharLists.mutable.empty()));
        actions.put("collectShort(LongToShortFunction,R)",
                (random, map) -> view.apply(map).collectShort(each -> (short) each, ShortLists.mutable.empty()));
        actions.put("collectInt(LongToIntFunction,R)",
                (random, map) -> view.apply(map).collectInt(each -> (int) (each * 3), IntLists.mutable.empty()));
        actions.put("collectFloat(LongToFloatFunction,R)",
                (random, map) -> view.apply(map).collectFloat(each -> each / 2.0f, FloatLists.mutable.empty()));
        actions.put("collectLong(LongToLongFunction,R)",
                (random, map) -> view.apply(map).collectLong(each -> each * 5L, LongLists.mutable.empty()));
        actions.put("collectDouble(LongToDoubleFunction,R)",
                (random, map) -> view.apply(map).collectDouble(each -> each / 4.0, DoubleLists.mutable.empty()));
    }

    private static <M> void registerFolds(
            Map<String, BiFunction<Random, M, Object>> actions,
            Function<M, ? extends LongIterable> view) {
        actions.put("noneSatisfy(LongPredicate)", (random, map) -> view.apply(map).noneSatisfy(each -> each > 15));
        actions.put("injectIntoBoolean(boolean,BooleanIntToBooleanFunction)", (random, map) -> view.apply(map)
                .injectIntoBoolean(false, (accumulator, each) -> accumulator || each > 5));
        actions.put("injectIntoByte(byte,ByteIntToByteFunction)", (random, map) -> view.apply(map)
                .injectIntoByte((byte) 0, (accumulator, each) -> (byte) (accumulator + each)));
        actions.put("injectIntoChar(char,CharIntToCharFunction)", (random, map) -> view.apply(map)
                .injectIntoChar('a', (accumulator, each) -> (char) (accumulator + each)));
        actions.put("injectIntoShort(short,ShortIntToShortFunction)", (random, map) -> view.apply(map)
                .injectIntoShort((short) 0, (accumulator, each) -> (short) (accumulator + each)));
        actions.put("injectIntoInt(long,IntLongToIntFunction)", (random, map) -> view.apply(map)
                .injectIntoInt(7, (accumulator, each) -> (int) (accumulator + each)));
        actions.put("injectIntoFloat(float,FloatIntToFloatFunction)",
                (random, map) -> view.apply(map).injectIntoFloat(0.5f, (accumulator, each) -> accumulator + each));
        actions.put("injectIntoLong(long,LongIntToLongFunction)",
                (random, map) -> view.apply(map).injectIntoLong(3L, (accumulator, each) -> accumulator + each));
        actions.put("injectIntoDouble(double,DoubleIntToDoubleFunction)",
                (random, map) -> view.apply(map).injectIntoDouble(0.25, (accumulator, each) -> accumulator + each));
        actions.put("reduce(LongIntToLongFunction)",
                (random, map) -> view.apply(map).reduce((total, each) -> total + each));
    }

    private static <M> void registerStrings(
            Map<String, BiFunction<Random, M, Object>> actions,
            Function<M, ? extends LongIterable> view) {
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
            Function<M, ? extends LongIterable> view) {
        actions.put("forEach(LongProcedure)", (random, map) -> {
            final MutableLongList seen = LongLists.mutable.empty();
            view.apply(map).forEach(seen::add);
            return seen;
        });
        actions.put("tap(LongProcedure)", (random, map) -> {
            final MutableLongList seen = LongLists.mutable.empty();
            view.apply(map).tap(seen::add);
            return seen;
        });
        actions.put("isEmpty()", (random, map) -> view.apply(map).isEmpty());
        actions.put("notEmpty()", (random, map) -> view.apply(map).notEmpty());
        actions.put("chunk(long)", (random, map) -> view.apply(map).chunk(random.nextInt(5) + 1));
        actions.put("summaryStatistics()", (random, map) -> view.apply(map).summaryStatistics());
        actions.put("toSortedList(LongComparator)", (random, map) -> new OrderedResult(
                view.apply(map).toSortedList((left, right) -> Long.compare(right, left))));
        actions.put("toSortedListBy(LongToObjectFunction)", (random, map) -> new OrderedResult(
                view.apply(map).toSortedListBy(each -> Long.valueOf(-each))));
        actions.put("toSortedListBy(LongToObjectFunction,Comparator)", (random, map) -> {
            final Comparator<Long> descending = Comparator.reverseOrder();
            return new OrderedResult(view.apply(map).toSortedListBy(each -> Long.valueOf(each), descending));
        });
    }
}
