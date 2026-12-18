package org.j4work.collections.chm.eclipse.internal;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToLongFunction;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.function.primitive.DoubleObjectToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.FloatObjectToFloatFunction;
import org.eclipse.collections.api.block.function.primitive.IntObjectToIntFunction;
import org.eclipse.collections.api.block.function.primitive.LongObjectToLongFunction;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.bimap.MutableBiMap;
import org.eclipse.collections.api.factory.BiMaps;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.primitive.ObjectDoubleMaps;
import org.eclipse.collections.api.factory.primitive.ObjectLongMaps;
import org.eclipse.collections.api.collection.MutableCollection;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableMapIterable;
import org.eclipse.collections.api.map.primitive.MutableObjectDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableObjectLongMap;
import org.eclipse.collections.api.multimap.MutableMultimap;
import org.eclipse.collections.api.multimap.bag.MutableBagMultimap;
import org.eclipse.collections.api.partition.bag.PartitionMutableBag;
import org.eclipse.collections.api.partition.set.PartitionMutableSet;
import org.eclipse.collections.api.set.SetIterable;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.api.tuple.Twin;
import org.eclipse.collections.impl.multimap.bag.HashBagMultimap;
import org.eclipse.collections.impl.partition.bag.PartitionHashBag;
import org.eclipse.collections.impl.partition.set.PartitionUnifiedSet;
import org.eclipse.collections.impl.tuple.Tuples;
import org.eclipse.collections.impl.utility.LazyIterate;
import org.jspecify.annotations.Nullable;

/**
 * Operations over the values that an iterator of the map yields. Every method walks the iterator once, from its
 * current position, and the iterator is weakly consistent, so under concurrent writes a result reflects the map at
 * some moments during the call, not at one moment. A method that fills a target leaves the writing to the target.
 */
public class ValueTraversals {

    private static final String NO_VALUES = "the map has no values";

    private ValueTraversals() {
    }

    public static <V extends @Nullable Object> int count(Iterator<V> values, Predicate<? super V> predicate) {
        int count = 0;
        while (values.hasNext()) {
            if (predicate.accept(values.next())) {
                count++;
            }
        }
        return count;
    }

    public static <V extends @Nullable Object> boolean anySatisfy(Iterator<V> values, Predicate<? super V> predicate) {
        while (values.hasNext()) {
            if (predicate.accept(values.next())) {
                return true;
            }
        }
        return false;
    }

    public static <V extends @Nullable Object> boolean allSatisfy(Iterator<V> values, Predicate<? super V> predicate) {
        while (values.hasNext()) {
            if (!predicate.accept(values.next())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the first value the predicate accepts, which may be null, or the result of {@code ifNone} if the
     * iterator has none.
     */
    public static <V extends @Nullable Object> V detectIfNone(
            Iterator<V> values, Predicate<? super V> predicate, Function0<? extends V> ifNone) {
        while (values.hasNext()) {
            final V value = values.next();
            if (predicate.accept(value)) {
                return value;
            }
        }
        return ifNone.value();
    }

    /**
     * Returns the first value the predicate accepts, or null if there is none.
     */
    @Nullable
    public static <V extends @Nullable Object> V detect(Iterator<V> values, Predicate<? super V> predicate) {
        while (values.hasNext()) {
            final V value = values.next();
            if (predicate.accept(value)) {
                return value;
            }
        }
        return null;
    }

    /**
     * Returns the first value the predicate accepts in an {@code Optional}, or an empty one if the iterator has none.
     *
     * @throws NullPointerException if the first value the predicate accepts is null, which an {@code Optional} cannot
     *     hold, as Eclipse's {@code UnifiedSet} does
     */
    public static <V extends @Nullable Object> Optional<V> detectOptional(
            Iterator<V> values, Predicate<? super V> predicate) {
        while (values.hasNext()) {
            final V value = values.next();
            if (predicate.accept(value)) {
                if (value == null) {
                    throw new NullPointerException("the detected value is null, which an Optional cannot hold");
                }
                return Optional.of(value);
            }
        }
        return Optional.empty();
    }

    @Nullable
    public static <V extends @Nullable Object> V getFirst(Iterator<V> values) {
        if (values.hasNext()) {
            return values.next();
        }
        return null;
    }

    /**
     * Folds the values with the accumulator as Eclipse's {@code AbstractMutableCollection.reduce} does, which is what
     * {@code UnifiedSet} inherits: a null result so far is replaced by the next value without a call of the
     * accumulator, and any other result is combined with the next value. A null value that comes first is therefore
     * passed over, and one that comes later reaches the accumulator. No value gives an empty {@code Optional}.
     *
     * @throws NullPointerException if the fold ends in null, which an {@code Optional} cannot hold, as Eclipse's does
     */
    public static <V extends @Nullable Object> Optional<V> reduce(Iterator<V> values, BinaryOperator<V> accumulator) {
        if (!values.hasNext()) {
            return Optional.empty();
        }
        V result = values.next();
        while (values.hasNext()) {
            final V value = values.next();
            result = result == null ? value : accumulator.apply(result, value);
        }
        if (result == null) {
            throw new NullPointerException("the reduction of the values is null, which an Optional cannot hold");
        }
        return Optional.of(result);
    }

    @Nullable
    public static <V extends @Nullable Object> V getLast(Iterator<V> values) {
        V last = null;
        while (values.hasNext()) {
            last = values.next();
        }
        return last;
    }

    /**
     * Returns the only value, in one traversal.
     *
     * @throws IllegalStateException if the iterator yields no value or more than one
     */
    public static <V extends @Nullable Object> V getOnly(Iterator<V> values) {
        if (!values.hasNext()) {
            throw new IllegalStateException("Size must be 1 but was 0");
        }
        final V only = values.next();
        int size = 1;
        while (values.hasNext()) {
            values.next();
            size++;
        }
        if (size != 1) {
            throw new IllegalStateException("Size must be 1 but was " + size);
        }
        return only;
    }

    /**
     * Returns whether any value is equal to an element of the source, with one traversal against a hash set of the
     * source.
     */
    public static <V extends @Nullable Object> boolean containsAny(Iterator<V> values, Iterable<?> source) {
        final Set<Object> wanted = new HashSet<>();
        for (final Object element : source) {
            wanted.add(element);
        }
        while (values.hasNext()) {
            if (wanted.contains(values.next())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the smallest value by the comparator, asking it once per value after the first, as {@code compare(value,
     * smallestSoFar)} in the order of the traversal, as Eclipse's collections do. The first of equal values wins.
     *
     * @throws NoSuchElementException if the iterator yields no value
     */
    public static <V extends @Nullable Object> V min(Iterator<V> values, Comparator<? super V> comparator) {
        if (!values.hasNext()) {
            throw new NoSuchElementException(NO_VALUES);
        }
        V best = values.next();
        while (values.hasNext()) {
            final V candidate = values.next();
            if (comparator.compare(candidate, best) < 0) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Returns the largest value by the comparator, asking it once per value after the first, as {@code compare(value,
     * largestSoFar)} in the order of the traversal, as Eclipse's collections do. The first of equal values wins.
     *
     * @throws NoSuchElementException if the iterator yields no value
     */
    public static <V extends @Nullable Object> V max(Iterator<V> values, Comparator<? super V> comparator) {
        if (!values.hasNext()) {
            throw new NoSuchElementException(NO_VALUES);
        }
        V best = values.next();
        while (values.hasNext()) {
            final V candidate = values.next();
            if (comparator.compare(candidate, best) > 0) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Returns the smallest value by the comparator, asking it once per value after the first, as {@code
     * compare(smallestSoFar, value)}. This is the argument order of Eclipse's maps of primitive keys and object values;
     * Eclipse's maps of object keys use the other order, which {@link #min} follows, so there are two helpers. The
     * first of equal values wins.
     *
     * @throws NoSuchElementException if the iterator yields no value
     */
    public static <V extends @Nullable Object> V minBestFirst(Iterator<V> values, Comparator<? super V> comparator) {
        if (!values.hasNext()) {
            throw new NoSuchElementException(NO_VALUES);
        }
        V best = values.next();
        while (values.hasNext()) {
            final V candidate = values.next();
            if (comparator.compare(best, candidate) > 0) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Returns the largest value by the comparator, asking it once per value after the first, as {@code
     * compare(largestSoFar, value)}. This is the argument order of Eclipse's maps of primitive keys and object values;
     * Eclipse's maps of object keys use the other order, which {@link #max} follows, so there are two helpers. The
     * first of equal values wins.
     *
     * @throws NoSuchElementException if the iterator yields no value
     */
    public static <V extends @Nullable Object> V maxBestFirst(Iterator<V> values, Comparator<? super V> comparator) {
        if (!values.hasNext()) {
            throw new NoSuchElementException(NO_VALUES);
        }
        V best = values.next();
        while (values.hasNext()) {
            final V candidate = values.next();
            if (comparator.compare(best, candidate) < 0) {
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Returns the value with the smallest result of the function, which is called once per value and whose result for
     * the smallest so far is kept, as Eclipse's collections do. The first of equal values wins.
     *
     * @throws NoSuchElementException if the iterator yields no value
     */
    public static <V extends @Nullable Object, C extends Comparable<? super C>> V minBy(
            Iterator<V> values, Function<? super V, ? extends C> function) {
        if (!values.hasNext()) {
            throw new NoSuchElementException(NO_VALUES);
        }
        V best = values.next();
        C bestKey = function.valueOf(best);
        while (values.hasNext()) {
            final V candidate = values.next();
            final C candidateKey = function.valueOf(candidate);
            if (candidateKey.compareTo(bestKey) < 0) {
                best = candidate;
                bestKey = candidateKey;
            }
        }
        return best;
    }

    /**
     * Returns the value with the largest result of the function, which is called once per value and whose result for
     * the largest so far is kept, as Eclipse's collections do. The first of equal values wins.
     *
     * @throws NoSuchElementException if the iterator yields no value
     */
    public static <V extends @Nullable Object, C extends Comparable<? super C>> V maxBy(
            Iterator<V> values, Function<? super V, ? extends C> function) {
        if (!values.hasNext()) {
            throw new NoSuchElementException(NO_VALUES);
        }
        V best = values.next();
        C bestKey = function.valueOf(best);
        while (values.hasNext()) {
            final V candidate = values.next();
            final C candidateKey = function.valueOf(candidate);
            if (candidateKey.compareTo(bestKey) > 0) {
                best = candidate;
                bestKey = candidateKey;
            }
        }
        return best;
    }

    /**
     * Returns the values compared by their natural order. The values are cast to {@code Comparable}, so a value that
     * is not one fails with a {@code ClassCastException}, as Eclipse's collections do.
     */
    public static <V extends @Nullable Object> Comparator<V> naturalOrder() {
        @SuppressWarnings("unchecked") final Comparator<V> natural = (Comparator<V>) Comparator.naturalOrder();
        return natural;
    }

    public static <V extends @Nullable Object, R> R injectInto(
            Iterator<V> values, R injected, Function2<? super R, ? super V, ? extends R> function) {
        R result = injected;
        while (values.hasNext()) {
            result = function.value(result, values.next());
        }
        return result;
    }

    public static <V extends @Nullable Object> int injectIntoInt(
            Iterator<V> values, int injected, IntObjectToIntFunction<? super V> function) {
        int result = injected;
        while (values.hasNext()) {
            result = function.intValueOf(result, values.next());
        }
        return result;
    }

    public static <V extends @Nullable Object> long injectIntoLong(Iterator<V> values, long injected,
            LongObjectToLongFunction<? super V> function) {
        long result = injected;
        while (values.hasNext()) {
            result = function.longValueOf(result, values.next());
        }
        return result;
    }

    public static <V extends @Nullable Object> float injectIntoFloat(
            Iterator<V> values, float injected, FloatObjectToFloatFunction<? super V> function) {
        float result = injected;
        while (values.hasNext()) {
            result = function.floatValueOf(result, values.next());
        }
        return result;
    }

    public static <V extends @Nullable Object> double injectIntoDouble(
            Iterator<V> values, double injected, DoubleObjectToDoubleFunction<? super V> function) {
        double result = injected;
        while (values.hasNext()) {
            result = function.doubleValueOf(result, values.next());
        }
        return result;
    }

    public static <V extends @Nullable Object> long sumLong(Iterator<V> values, ToLongFunction<? super V> function) {
        long sum = 0L;
        while (values.hasNext()) {
            sum += function.applyAsLong(values.next());
        }
        return sum;
    }

    /**
     * Returns the sum with the compensation of Kahan's algorithm, as Eclipse's collections add floating point
     * numbers, so that the rounding error does not grow with the number of values.
     */
    public static <V extends @Nullable Object> double sumDouble(
            Iterator<V> values, ToDoubleFunction<? super V> function) {
        double sum = 0.0;
        double compensation = 0.0;
        while (values.hasNext()) {
            final double adjusted = function.applyAsDouble(values.next()) - compensation;
            final double next = sum + adjusted;
            compensation = next - sum - adjusted;
            sum = next;
        }
        return sum;
    }

    public static <V extends @Nullable Object, G> MutableObjectLongMap<G> sumByLong(
            Iterator<V> values, Function<? super V, ? extends G> groupBy, ToLongFunction<? super V> function) {
        final MutableObjectLongMap<G> sums = ObjectLongMaps.mutable.empty();
        while (values.hasNext()) {
            final V value = values.next();
            sums.addToValue(groupBy.valueOf(value), function.applyAsLong(value));
        }
        return sums;
    }

    public static <V extends @Nullable Object, G> MutableObjectDoubleMap<G> sumByDouble(
            Iterator<V> values, Function<? super V, ? extends G> groupBy, ToDoubleFunction<? super V> function) {
        final MutableObjectDoubleMap<G> sums = ObjectDoubleMaps.mutable.empty();
        final MutableObjectDoubleMap<G> compensations = ObjectDoubleMaps.mutable.empty();
        while (values.hasNext()) {
            final V value = values.next();
            final G group = groupBy.valueOf(value);
            final double sum = sums.get(group);
            final double adjusted = function.applyAsDouble(value) - compensations.get(group);
            final double next = sum + adjusted;
            compensations.put(group, next - sum - adjusted);
            sums.put(group, next);
        }
        return sums;
    }

    public static <V extends @Nullable Object, R extends Collection<V>> R select(
            Iterator<V> values, Predicate<? super V> predicate, R target) {
        while (values.hasNext()) {
            final V value = values.next();
            if (predicate.accept(value)) {
                target.add(value);
            }
        }
        return target;
    }

    public static <V extends @Nullable Object, R extends Collection<V>> R reject(
            Iterator<V> values, Predicate<? super V> predicate, R target) {
        while (values.hasNext()) {
            final V value = values.next();
            if (!predicate.accept(value)) {
                target.add(value);
            }
        }
        return target;
    }

    /**
     * Adds every value that is an instance of the type, as that type, to the target.
     */
    public static <V extends @Nullable Object, S, R extends Collection<S>> R selectInstancesOf(
            Iterator<V> values, Class<S> type, R target) {
        while (values.hasNext()) {
            final V value = values.next();
            if (type.isInstance(value)) {
                target.add(type.cast(value));
            }
        }
        return target;
    }

    /**
     * Returns the values the predicate accepts and the values it rejects, each in a bag, asking the predicate once per
     * value, so that a value that occurs several times is asked about several times, as Eclipse's collections do.
     */
    public static <V extends @Nullable Object> PartitionMutableBag<V> partition(
            Iterator<V> values, Predicate<? super V> predicate) {
        final PartitionMutableBag<V> partition = new PartitionHashBag<>();
        while (values.hasNext()) {
            final V value = values.next();
            if (predicate.accept(value)) {
                partition.getSelected().add(value);
            } else {
                partition.getRejected().add(value);
            }
        }
        return partition;
    }

    public static <V extends @Nullable Object, T, R extends Collection<T>> R collect(
            Iterator<V> values, Function<? super V, ? extends T> function, R target) {
        while (values.hasNext()) {
            target.add(function.valueOf(values.next()));
        }
        return target;
    }

    public static <V extends @Nullable Object, T, R extends Collection<T>> R collectIf(
            Iterator<V> values, Predicate<? super V> predicate, Function<? super V, ? extends T> function, R target) {
        while (values.hasNext()) {
            final V value = values.next();
            if (predicate.accept(value)) {
                target.add(function.valueOf(value));
            }
        }
        return target;
    }

    public static <V extends @Nullable Object, T, R extends Collection<T>> R flatCollect(
            Iterator<V> values, Function<? super V, ? extends Iterable<T>> function, R target) {
        while (values.hasNext()) {
            for (final T element : function.valueOf(values.next())) {
                target.add(element);
            }
        }
        return target;
    }

    public static <V extends @Nullable Object, G, R extends MutableMultimap<G, V>> R groupBy(
            Iterator<V> values, Function<? super V, ? extends G> function, R target) {
        while (values.hasNext()) {
            final V value = values.next();
            target.put(function.valueOf(value), value);
        }
        return target;
    }

    /**
     * Returns the values grouped by the function in a bag multimap, asking the function once per value.
     */
    public static <V extends @Nullable Object, G> MutableBagMultimap<G, V> groupByInBagMultimap(
            Iterator<V> values, Function<? super V, ? extends G> function) {
        final MutableBagMultimap<G, V> target = HashBagMultimap.newMultimap();
        return groupBy(values, function, target);
    }

    /**
     * Returns the values grouped by every group the function names for them in a bag multimap, asking the function once
     * per value.
     */
    public static <V extends @Nullable Object, G> MutableBagMultimap<G, V> groupByEachInBagMultimap(
            Iterator<V> values, Function<? super V, ? extends Iterable<G>> function) {
        final MutableBagMultimap<G, V> target = HashBagMultimap.newMultimap();
        return groupByEach(values, function, target);
    }

    public static <V extends @Nullable Object, G, R extends MutableMultimap<G, V>> R groupByEach(
            Iterator<V> values, Function<? super V, ? extends Iterable<G>> function, R target) {
        while (values.hasNext()) {
            final V value = values.next();
            for (final G group : function.valueOf(value)) {
                target.put(group, value);
            }
        }
        return target;
    }

    /**
     * Puts every value into the target under the key the function gives it.
     *
     * @throws IllegalStateException if two values give the same key
     */
    public static <V extends @Nullable Object, G, R extends MutableMapIterable<G, V>> R groupByUniqueKey(
            Iterator<V> values, Function<? super V, ? extends G> function, R target) {
        while (values.hasNext()) {
            final V value = values.next();
            final G key = function.valueOf(value);
            if (target.put(key, value) != null) {
                throw new IllegalStateException("Key " + key + " already exists in map!");
            }
        }
        return target;
    }

    public static <V extends @Nullable Object, NK, NV, R extends Map<NK, NV>> R toMap(
            Iterator<V> values, Function<? super V, ? extends NK> keyFunction,
            Function<? super V, ? extends NV> valueFunction, R target) {
        while (values.hasNext()) {
            final V value = values.next();
            target.put(keyFunction.valueOf(value), valueFunction.valueOf(value));
        }
        return target;
    }

    /**
     * Returns a bimap from the keys the function makes to the values the other function makes, as Eclipse's
     * collections build one.
     *
     * @throws IllegalArgumentException if a key or a value is made twice
     */
    public static <V extends @Nullable Object, NK, NV> MutableBiMap<NK, NV> toBiMap(
            Iterator<V> values, Function<? super V, ? extends NK> keyFunction,
            Function<? super V, ? extends NV> valueFunction) {
        final MutableBiMap<NK, NV> biMap = BiMaps.mutable.empty();
        while (values.hasNext()) {
            final V value = values.next();
            final NK key = keyFunction.valueOf(value);
            final NV mapped = valueFunction.valueOf(value);
            if (biMap.containsKey(key)) {
                throw new IllegalArgumentException("Key " + key + " already exists in map!");
            }
            if (biMap.inverse().containsKey(mapped)) {
                throw new IllegalArgumentException("Value " + mapped + " already exists in map!");
            }
            biMap.put(key, mapped);
        }
        return biMap;
    }

    /**
     * Adds every value to the target, in the order of the traversal, and returns the target.
     */
    public static <V extends @Nullable Object, R extends Collection<V>> R into(Iterator<V> values, R target) {
        while (values.hasNext()) {
            target.add(values.next());
        }
        return target;
    }

    /**
     * Returns the values as an array of {@code Object}, by one traversal into a growing list and one copy out of it.
     * The number of values is never asked for beforehand, because under concurrent writes it is an estimate that the
     * traversal could outgrow.
     */
    public static <V extends @Nullable Object> Object[] toArray(Iterator<V> values) {
        final ArrayList<V> list = into(values, new ArrayList<>());
        return list.toArray();
    }

    /**
     * Returns the values in the target array if they fit in it, with a null after the last one if the array is longer,
     * and otherwise in a new array of the target's type, by one traversal as {@link #toArray(Iterator)} does.
     *
     * @throws ArrayStoreException if a value is not an instance of the component type of the target
     */
    public static <V extends @Nullable Object, E> E[] toArray(Iterator<V> values, E[] target) {
        final ArrayList<V> list = into(values, new ArrayList<>());
        return list.toArray(target);
    }

    /**
     * Returns the values the predicate accepts and the values it rejects, each in a set, asking the predicate once per
     * value.
     */
    public static <V extends @Nullable Object> PartitionMutableSet<V> partitionToSets(
            Iterator<V> values, Predicate<? super V> predicate) {
        final PartitionMutableSet<V> partition = new PartitionUnifiedSet<>();
        while (values.hasNext()) {
            final V value = values.next();
            if (predicate.accept(value)) {
                partition.getSelected().add(value);
            } else {
                partition.getRejected().add(value);
            }
        }
        return partition;
    }

    /**
     * Returns the values the predicate accepts and the values it rejects, each in a list, as the first and the second
     * of a twin, asking the predicate once per value, by one traversal.
     */
    public static <V extends @Nullable Object> Twin<MutableList<V>> selectAndReject(
            Iterator<V> values, Predicate<? super V> predicate) {
        final MutableList<V> selected = Lists.mutable.empty();
        final MutableList<V> rejected = Lists.mutable.empty();
        while (values.hasNext()) {
            final V value = values.next();
            if (predicate.accept(value)) {
                selected.add(value);
            } else {
                rejected.add(value);
            }
        }
        return Tuples.twin(selected, rejected);
    }

    /**
     * Returns a list of the values in groups of at most {@code size}, in the order of the traversal, each group a new
     * collection from {@code emptyChunks} (the last group holds the rest), by one traversal. An empty traversal gives
     * an empty list.
     *
     * @throws IllegalArgumentException if {@code size} is not positive
     */
    public static <V extends @Nullable Object> MutableList<RichIterable<V>> chunk(
            Iterator<V> values, int size, Supplier<? extends MutableCollection<V>> emptyChunks) {
        if (size <= 0) {
            throw new IllegalArgumentException("Size for groups must be positive but was: " + size);
        }
        final MutableList<RichIterable<V>> chunks = Lists.mutable.empty();
        while (values.hasNext()) {
            final MutableCollection<V> chunk = emptyChunks.get();
            for (int count = 0; count < size && values.hasNext(); count++) {
                chunk.add(values.next());
            }
            chunks.add(chunk);
        }
        return chunks;
    }

    /**
     * Adds to the target a pair of each value and the element of the other iterable at the same position, and stops
     * when either is exhausted.
     */
    public static <V extends @Nullable Object, S, R extends Collection<Pair<V, S>>> R zip(
            Iterator<V> values, Iterable<S> that, R target) {
        final Iterator<S> others = that.iterator();
        while (values.hasNext() && others.hasNext()) {
            target.add(Tuples.pair(values.next(), others.next()));
        }
        return target;
    }

    /**
     * Adds to the target a pair of each value and its position in the traversal, counted from 0.
     */
    public static <V extends @Nullable Object, R extends Collection<Pair<V, Integer>>> R zipWithIndex(
            Iterator<V> values, R target) {
        int index = 0;
        while (values.hasNext()) {
            target.add(Tuples.pair(values.next(), index));
            index++;
        }
        return target;
    }

    /**
     * Returns a lazy iterable of the pairs of a value of this traversal and an element of the set. The values are
     * copied once, by one traversal, into a list that the iterable walks again each time it is used; the set is walked
     * live, each time.
     */
    public static <V extends @Nullable Object, B> LazyIterable<Pair<V, B>> cartesianProduct(
            Iterator<V> values, SetIterable<B> that) {
        final MutableList<V> copy = into(values, Lists.mutable.empty());
        return LazyIterate.cartesianProduct(copy, that);
    }

    /**
     * Applies the step to every value, without stopping at the first value that the step accepts, and returns whether
     * the step accepted any of them. It serves the whole-collection writes that are a sequence of atomic steps and
     * answer whether anything changed.
     */
    public static <V extends @Nullable Object> boolean changeEach(Iterator<V> values, Predicate<? super V> step) {
        boolean changed = false;
        while (values.hasNext()) {
            changed |= step.accept(values.next());
        }
        return changed;
    }

    /**
     * Writes each value as a boolean true and the object, then a boolean false, which is the stream form of the
     * elements of a collection that may hold a null: a null is written as a real null and does not end the list.
     *
     * @throws IOException if the stream fails
     */
    public static <V extends @Nullable Object> void writeFlagged(Iterator<V> values, ObjectOutputStream stream)
            throws IOException {
        while (values.hasNext()) {
            stream.writeBoolean(true);
            stream.writeObject(values.next());
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@link #writeFlagged} wrote and gives each object to the consumer, in the order of the stream.
     *
     * @throws IOException if the stream fails
     * @throws ClassNotFoundException if the class of an object is not found
     */
    public static void readFlagged(ObjectInputStream stream, Consumer<@Nullable Object> consumer)
            throws IOException, ClassNotFoundException {
        while (stream.readBoolean()) {
            consumer.accept(stream.readObject());
        }
    }

    /**
     * Appends the start, the values separated by the separator, and the end.
     *
     * @throws UncheckedIOException if the appendable fails
     */
    public static <V extends @Nullable Object> void appendString(
            Iterator<V> values, Appendable appendable, String start, String separator, String end) {
        try {
            appendable.append(start);
            boolean first = true;
            while (values.hasNext()) {
                if (!first) {
                    appendable.append(separator);
                }
                first = false;
                appendable.append(String.valueOf(values.next()));
            }
            appendable.append(end);
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }
}
