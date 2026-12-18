// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.internal;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import java.util.function.Supplier;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
import org.eclipse.collections.api.block.function.primitive.LongLongToLongFunction;
import org.eclipse.collections.api.block.function.primitive.ObjectLongToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.block.procedure.primitive.LongProcedure;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.tuple.primitive.LongLongPair;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;

/**
 * Operations over the longs that an iterator of the table yields (the keys or the values of a map, the elements of a
 * set). Every method walks the iterator once, from its current position, and the iterator is weakly consistent, so
 * under concurrent writes a result reflects the collection at some moments during the call, not at one moment.
 *
 * <p>Kind: element class. It depends on one primitive type only and is used for the keys and the values of that type
 * alike, by the adapters of the maps and of the sets; it is public because those live in packages of their own, and the
 * package is not exported.
 */
public class LongTraversals {

    /**
     * The length an long array starts with when a traversal does not know how many longs will come.
     */
    private static final int INITIAL_ARRAY_LENGTH = 16;

    private LongTraversals() {
    }

    public static void forEach(PrimitiveIterator.OfLong ints, LongProcedure procedure) {
        while (ints.hasNext()) {
            procedure.value(ints.nextLong());
        }
    }

    /**
     * Adds every long to the target and returns the target.
     */
    public static <R extends MutableLongCollection> R valuesInto(PrimitiveIterator.OfLong ints, R target) {
        while (ints.hasNext()) {
            target.add(ints.nextLong());
        }
        return target;
    }

    /**
     * Returns the longs cut into consecutive batches of at most {@code size} longs each, every batch a new
     * collection from the factory; the last batch holds the rest, and no long gives no batch.
     *
     * @throws IllegalArgumentException if the size is below 1
     */
    public static RichIterable<LongIterable> chunks(
            PrimitiveIterator.OfLong ints, int size, Supplier<? extends MutableLongCollection> newBatch) {
        if (size < 1) {
            throw new IllegalArgumentException("Size for groups must be positive but was: " + size);
        }
        final MutableList<LongIterable> batches = Lists.mutable.empty();
        while (ints.hasNext()) {
            final MutableLongCollection batch = newBatch.get();
            for (int count = 0; count < size && ints.hasNext(); count++) {
                batch.add(ints.nextLong());
            }
            batches.add(batch);
        }
        return batches;
    }

    /**
     * Returns the longs in an array of exactly their number. The traversal does not know the number in advance,
     * because the size of the map is an estimate while other threads write.
     */
    public static long[] toArray(PrimitiveIterator.OfLong ints) {
        long[] array = new long[INITIAL_ARRAY_LENGTH];
        int length = 0;
        while (ints.hasNext()) {
            if (length == array.length) {
                array = Arrays.copyOf(array, array.length * 2);
            }
            array[length] = ints.nextLong();
            length++;
        }
        return Arrays.copyOf(array, length);
    }

    /**
     * Copies the longs into the target array when it is long enough, else into a new array of exactly their number,
     * and returns the array that holds them.
     */
    public static long[] toArray(PrimitiveIterator.OfLong ints, long[] target) {
        final long[] found = toArray(ints);
        if (target.length < found.length) {
            return found;
        }
        System.arraycopy(found, 0, target, 0, found.length);
        return target;
    }

    public static long[] sortedArray(PrimitiveIterator.OfLong ints) {
        final long[] array = toArray(ints);
        Arrays.sort(array);
        return array;
    }

    /**
     * Returns the median of an array that is sorted and not empty: the middle long, or the mean of the two middle
     * ones.
     */
    public static double median(long[] sorted) {
        final int middle = sorted.length / 2;
        if (sorted.length % 2 == 0) {
            final double lower = sorted[middle - 1];
            final double upper = sorted[middle];
            return (lower + upper) / 2;
        }
        return sorted[middle];
    }

    /**
     * Adds to the target every long whose test by the predicate equals {@code accept}, and returns the target.
     */
    public static <R extends MutableLongCollection> R valuesMatching(
            PrimitiveIterator.OfLong ints, LongPredicate predicate, boolean accept, R target) {
        while (ints.hasNext()) {
            final long each = ints.nextLong();
            if (predicate.accept(each) == accept) {
                target.add(each);
            }
        }
        return target;
    }

    /**
     * Adds the function's result for every long to the target and returns the target.
     */
    public static <V, R extends Collection<V>> R collectValues(
            PrimitiveIterator.OfLong ints, LongToObjectFunction<? extends V> function, R target) {
        while (ints.hasNext()) {
            target.add(function.valueOf(ints.nextLong()));
        }
        return target;
    }

    /**
     * Returns the first long the predicate accepts, or {@code ifNone}; stops at the first match.
     */
    public static long detect(PrimitiveIterator.OfLong ints, LongPredicate predicate, long ifNone) {
        while (ints.hasNext()) {
            final long each = ints.nextLong();
            if (predicate.accept(each)) {
                return each;
            }
        }
        return ifNone;
    }

    public static int count(PrimitiveIterator.OfLong ints, LongPredicate predicate) {
        int matching = 0;
        while (ints.hasNext()) {
            if (predicate.accept(ints.nextLong())) {
                matching++;
            }
        }
        return matching;
    }

    /**
     * Returns whether the predicate accepts some long; stops at the first match.
     */
    public static boolean anyMatches(PrimitiveIterator.OfLong ints, LongPredicate predicate) {
        while (ints.hasNext()) {
            if (predicate.accept(ints.nextLong())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Folds the longs into one result, starting from {@code initial}, in the order of the traversal.
     */
    public static <T> T fold(
            PrimitiveIterator.OfLong ints, T initial, ObjectLongToObjectFunction<? super T, ? extends T> function) {
        T result = initial;
        while (ints.hasNext()) {
            result = function.valueOf(result, ints.nextLong());
        }
        return result;
    }

    /**
     * Reduces the longs with the accumulator, the first long being the first result, in one traversal; returns
     * {@code defaultValue} if there is no long.
     */
    public static long reduce(
            PrimitiveIterator.OfLong ints, LongLongToLongFunction accumulator, long defaultValue) {
        if (!ints.hasNext()) {
            return defaultValue;
        }
        long result = ints.nextLong();
        while (ints.hasNext()) {
            result = accumulator.valueOf(result, ints.nextLong());
        }
        return result;
    }

    /**
     * Returns the sum of the longs in the order of the array. For longs that are integers it is plain addition,
     * which wraps around on overflow. For {@code double}s it is a compensated summation: each addend is first reduced
     * by the rounding error left over from the previous addition, so the error of a long sum stays small, and an
     * infinity or a NaN among the addends makes the compensation NaN, so the sum is then NaN, not the infinity.
     */
    public static long sum(long[] values) {
        long total = 0L;
        for (final long each : values) {
            total += each;
        }
        return total;
    }

    public static long sum(PrimitiveIterator.OfLong ints) {
        return sum(toArray(ints));
    }

    /**
     * Returns the mean of the longs: their {@link #sum} divided by their number, both from one traversal.
     *
     * @throws ArithmeticException if there is no long, naming the owner
     */
    public static double average(PrimitiveIterator.OfLong ints, String owner) {
        final long[] values = toArray(ints);
        if (values.length == 0) {
            throw new ArithmeticException("The " + owner + " is empty, so it has no average");
        }
        final long total = sum(values);
        return total / (double) values.length;
    }

    /**
     * Returns the smallest long, the first of equals in the order of the traversal. A {@code double} is compared as
     * {@link Double#compare} does: {@code -0.0} is smaller than {@code 0.0}, and a NaN is larger than everything, so
     * a NaN is the smallest only if every long is a NaN.
     *
     * @throws NoSuchElementException if there is no long, naming the owner
     */
    public static long min(PrimitiveIterator.OfLong ints, String owner) {
        failIfEmpty(ints, owner);
        return smallest(ints);
    }

    public static long minIfEmpty(PrimitiveIterator.OfLong ints, long ifNone) {
        return ints.hasNext() ? smallest(ints) : ifNone;
    }

    /**
     * Returns the largest long, compared as {@link #min} compares, so a NaN among the {@code double}s is the largest.
     *
     * @throws NoSuchElementException if there is no long, naming the owner
     */
    public static long max(PrimitiveIterator.OfLong ints, String owner) {
        failIfEmpty(ints, owner);
        return largest(ints);
    }

    public static long maxIfEmpty(PrimitiveIterator.OfLong ints, long ifNone) {
        return ints.hasNext() ? largest(ints) : ifNone;
    }

    private static void failIfEmpty(PrimitiveIterator.OfLong ints, String owner) {
        if (!ints.hasNext()) {
            throw new NoSuchElementException("The " + owner + " is empty");
        }
    }

    /**
     * Returns the smallest long of a traversal that has at least one.
     */
    private static long smallest(PrimitiveIterator.OfLong ints) {
        long result = ints.nextLong();
        while (ints.hasNext()) {
            final long each = ints.nextLong();
            if (Long.compare(each, result) < 0) {
                result = each;
            }
        }
        return result;
    }

    /**
     * Returns the largest long of a traversal that has at least one.
     */
    private static long largest(PrimitiveIterator.OfLong ints) {
        long result = ints.nextLong();
        while (ints.hasNext()) {
            final long each = ints.nextLong();
            if (Long.compare(result, each) < 0) {
                result = each;
            }
        }
        return result;
    }

    /**
     * Returns the source itself when it is a set, else a set of its longs, so that a membership test is cheap.
     */
    public static LongSet asSet(LongIterable source) {
        if (source instanceof LongSet set) {
            return set;
        }
        return source.toSet();
    }

    /**
     * Returns whether every long of {@code wanted} occurs among the longs; stops when all have been seen. The
     * wanted set is consumed.
     */
    public static boolean containsAll(PrimitiveIterator.OfLong ints, MutableLongSet wanted) {
        while (wanted.notEmpty() && ints.hasNext()) {
            wanted.remove(ints.nextLong());
        }
        return wanted.isEmpty();
    }

    public static boolean containsAny(PrimitiveIterator.OfLong ints, LongSet wanted) {
        return anyMatches(ints, wanted::contains);
    }

    /**
     * Returns every pair of a long of the traversal and a long of the other set, as a lazy iterable over a list
     * that is a copy, not a view: the traversal is walked once, and the other set once for each long of it.
     */
    public static LazyIterable<LongLongPair> cartesianProduct(PrimitiveIterator.OfLong ints, LongSet other) {
        final MutableList<LongLongPair> pairs = Lists.mutable.empty();
        while (ints.hasNext()) {
            final long first = ints.nextLong();
            other.each(second -> pairs.add(PrimitiveTuples.pair(first, second)));
        }
        return pairs.asLazy();
    }

    /**
     * Writes the longs between {@code start} and {@code end}, separated by {@code separator}.
     */
    public static void appendValues(
            PrimitiveIterator.OfLong ints, Appendable appendable, String start, String separator, String end) {
        try {
            appendable.append(start);
            boolean first = true;
            while (ints.hasNext()) {
                if (!first) {
                    appendable.append(separator);
                }
                appendable.append(String.valueOf(ints.nextLong()));
                first = false;
            }
            appendable.append(end);
        } catch (IOException failure) {
            throw new RuntimeException(failure);
        }
    }
}
