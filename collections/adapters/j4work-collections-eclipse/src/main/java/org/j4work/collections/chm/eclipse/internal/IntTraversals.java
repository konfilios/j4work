// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.internal;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import java.util.function.Supplier;
import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.block.function.primitive.IntToObjectFunction;
import org.eclipse.collections.api.block.function.primitive.LongIntToLongFunction;
import org.eclipse.collections.api.block.function.primitive.ObjectIntToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.IntPredicate;
import org.eclipse.collections.api.block.procedure.primitive.IntProcedure;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.collection.primitive.MutableIntCollection;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.primitive.IntSet;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.api.tuple.primitive.IntIntPair;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;

/**
 * Operations over the ints that an iterator of the table yields (the keys or the values of a map, the elements of a
 * set). Every method walks the iterator once, from its current position, and the iterator is weakly consistent, so
 * under concurrent writes a result reflects the collection at some moments during the call, not at one moment.
 *
 * <p>Kind: element class. It depends on one primitive type only and is used for the keys and the values of that type
 * alike, by the adapters of the maps and of the sets; it is public because those live in packages of their own, and the
 * package is not exported.
 */
public class IntTraversals {

    /**
     * The length an int array starts with when a traversal does not know how many ints will come.
     */
    private static final int INITIAL_ARRAY_LENGTH = 16;

    private IntTraversals() {
    }

    public static void forEach(PrimitiveIterator.OfInt ints, IntProcedure procedure) {
        while (ints.hasNext()) {
            procedure.value(ints.nextInt());
        }
    }

    /**
     * Adds every int to the target and returns the target.
     */
    public static <R extends MutableIntCollection> R valuesInto(PrimitiveIterator.OfInt ints, R target) {
        while (ints.hasNext()) {
            target.add(ints.nextInt());
        }
        return target;
    }

    /**
     * Returns the ints cut into consecutive batches of at most {@code size} ints each, every batch a new
     * collection from the factory; the last batch holds the rest, and no int gives no batch.
     *
     * @throws IllegalArgumentException if the size is below 1
     */
    public static RichIterable<IntIterable> chunks(
            PrimitiveIterator.OfInt ints, int size, Supplier<? extends MutableIntCollection> newBatch) {
        if (size < 1) {
            throw new IllegalArgumentException("Size for groups must be positive but was: " + size);
        }
        final MutableList<IntIterable> batches = Lists.mutable.empty();
        while (ints.hasNext()) {
            final MutableIntCollection batch = newBatch.get();
            for (int count = 0; count < size && ints.hasNext(); count++) {
                batch.add(ints.nextInt());
            }
            batches.add(batch);
        }
        return batches;
    }

    /**
     * Returns the ints in an array of exactly their number. The traversal does not know the number in advance,
     * because the size of the map is an estimate while other threads write.
     */
    public static int[] toArray(PrimitiveIterator.OfInt ints) {
        int[] array = new int[INITIAL_ARRAY_LENGTH];
        int length = 0;
        while (ints.hasNext()) {
            if (length == array.length) {
                array = Arrays.copyOf(array, array.length * 2);
            }
            array[length] = ints.nextInt();
            length++;
        }
        return Arrays.copyOf(array, length);
    }

    /**
     * Copies the ints into the target array when it is long enough, else into a new array of exactly their number,
     * and returns the array that holds them.
     */
    public static int[] toArray(PrimitiveIterator.OfInt ints, int[] target) {
        final int[] found = toArray(ints);
        if (target.length < found.length) {
            return found;
        }
        System.arraycopy(found, 0, target, 0, found.length);
        return target;
    }

    public static int[] sortedArray(PrimitiveIterator.OfInt ints) {
        final int[] array = toArray(ints);
        Arrays.sort(array);
        return array;
    }

    /**
     * Returns the median of an array that is sorted and not empty: the middle int, or the mean of the two middle
     * ones.
     */
    public static double median(int[] sorted) {
        final int middle = sorted.length / 2;
        if (sorted.length % 2 == 0) {
            final double lower = sorted[middle - 1];
            final double upper = sorted[middle];
            return (lower + upper) / 2;
        }
        return sorted[middle];
    }

    /**
     * Adds to the target every int whose test by the predicate equals {@code accept}, and returns the target.
     */
    public static <R extends MutableIntCollection> R valuesMatching(
            PrimitiveIterator.OfInt ints, IntPredicate predicate, boolean accept, R target) {
        while (ints.hasNext()) {
            final int each = ints.nextInt();
            if (predicate.accept(each) == accept) {
                target.add(each);
            }
        }
        return target;
    }

    /**
     * Adds the function's result for every int to the target and returns the target.
     */
    public static <V, R extends Collection<V>> R collectValues(
            PrimitiveIterator.OfInt ints, IntToObjectFunction<? extends V> function, R target) {
        while (ints.hasNext()) {
            target.add(function.valueOf(ints.nextInt()));
        }
        return target;
    }

    /**
     * Returns the first int the predicate accepts, or {@code ifNone}; stops at the first match.
     */
    public static int detect(PrimitiveIterator.OfInt ints, IntPredicate predicate, int ifNone) {
        while (ints.hasNext()) {
            final int each = ints.nextInt();
            if (predicate.accept(each)) {
                return each;
            }
        }
        return ifNone;
    }

    public static int count(PrimitiveIterator.OfInt ints, IntPredicate predicate) {
        int matching = 0;
        while (ints.hasNext()) {
            if (predicate.accept(ints.nextInt())) {
                matching++;
            }
        }
        return matching;
    }

    /**
     * Returns whether the predicate accepts some int; stops at the first match.
     */
    public static boolean anyMatches(PrimitiveIterator.OfInt ints, IntPredicate predicate) {
        while (ints.hasNext()) {
            if (predicate.accept(ints.nextInt())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Folds the ints into one result, starting from {@code initial}, in the order of the traversal.
     */
    public static <T> T fold(
            PrimitiveIterator.OfInt ints, T initial, ObjectIntToObjectFunction<? super T, ? extends T> function) {
        T result = initial;
        while (ints.hasNext()) {
            result = function.valueOf(result, ints.nextInt());
        }
        return result;
    }

    /**
     * Reduces the ints with the accumulator, the first int being the first result, in one traversal; returns
     * {@code defaultValue} if there is no int.
     */
    public static long reduce(
            PrimitiveIterator.OfInt ints, LongIntToLongFunction accumulator, long defaultValue) {
        if (!ints.hasNext()) {
            return defaultValue;
        }
        long result = ints.nextInt();
        while (ints.hasNext()) {
            result = accumulator.valueOf(result, ints.nextInt());
        }
        return result;
    }

    /**
     * Returns the sum of the ints in the order of the array. For ints that are integers it is plain addition,
     * which wraps around on overflow. For {@code double}s it is a compensated summation: each addend is first reduced
     * by the rounding error left over from the previous addition, so the error of a long sum stays small, and an
     * infinity or a NaN among the addends makes the compensation NaN, so the sum is then NaN, not the infinity.
     */
    public static long sum(int[] values) {
        long total = 0;
        for (final int each : values) {
            total += each;
        }
        return total;
    }

    public static long sum(PrimitiveIterator.OfInt ints) {
        return sum(toArray(ints));
    }

    /**
     * Returns the mean of the ints: their {@link #sum} divided by their number, both from one traversal.
     *
     * @throws ArithmeticException if there is no int, naming the owner
     */
    public static double average(PrimitiveIterator.OfInt ints, String owner) {
        final int[] values = toArray(ints);
        if (values.length == 0) {
            throw new ArithmeticException("The " + owner + " is empty, so it has no average");
        }
        final long total = sum(values);
        return total / (double) values.length;
    }

    /**
     * Returns the smallest int, the first of equals in the order of the traversal. A {@code double} is compared as
     * {@link Double#compare} does: {@code -0.0} is smaller than {@code 0.0}, and a NaN is larger than everything, so
     * a NaN is the smallest only if every int is a NaN.
     *
     * @throws NoSuchElementException if there is no int, naming the owner
     */
    public static int min(PrimitiveIterator.OfInt ints, String owner) {
        failIfEmpty(ints, owner);
        return smallest(ints);
    }

    public static int minIfEmpty(PrimitiveIterator.OfInt ints, int ifNone) {
        return ints.hasNext() ? smallest(ints) : ifNone;
    }

    /**
     * Returns the largest int, compared as {@link #min} compares, so a NaN among the {@code double}s is the largest.
     *
     * @throws NoSuchElementException if there is no int, naming the owner
     */
    public static int max(PrimitiveIterator.OfInt ints, String owner) {
        failIfEmpty(ints, owner);
        return largest(ints);
    }

    public static int maxIfEmpty(PrimitiveIterator.OfInt ints, int ifNone) {
        return ints.hasNext() ? largest(ints) : ifNone;
    }

    private static void failIfEmpty(PrimitiveIterator.OfInt ints, String owner) {
        if (!ints.hasNext()) {
            throw new NoSuchElementException("The " + owner + " is empty");
        }
    }

    /**
     * Returns the smallest int of a traversal that has at least one.
     */
    private static int smallest(PrimitiveIterator.OfInt ints) {
        int result = ints.nextInt();
        while (ints.hasNext()) {
            final int each = ints.nextInt();
            if (Integer.compare(each, result) < 0) {
                result = each;
            }
        }
        return result;
    }

    /**
     * Returns the largest int of a traversal that has at least one.
     */
    private static int largest(PrimitiveIterator.OfInt ints) {
        int result = ints.nextInt();
        while (ints.hasNext()) {
            final int each = ints.nextInt();
            if (Integer.compare(result, each) < 0) {
                result = each;
            }
        }
        return result;
    }

    /**
     * Returns the source itself when it is a set, else a set of its ints, so that a membership test is cheap.
     */
    public static IntSet asSet(IntIterable source) {
        if (source instanceof IntSet set) {
            return set;
        }
        return source.toSet();
    }

    /**
     * Returns whether every int of {@code wanted} occurs among the ints; stops when all have been seen. The
     * wanted set is consumed.
     */
    public static boolean containsAll(PrimitiveIterator.OfInt ints, MutableIntSet wanted) {
        while (wanted.notEmpty() && ints.hasNext()) {
            wanted.remove(ints.nextInt());
        }
        return wanted.isEmpty();
    }

    public static boolean containsAny(PrimitiveIterator.OfInt ints, IntSet wanted) {
        return anyMatches(ints, wanted::contains);
    }

    /**
     * Returns every pair of a int of the traversal and a int of the other set, as a lazy iterable over a list
     * that is a copy, not a view: the traversal is walked once, and the other set once for each int of it.
     */
    public static LazyIterable<IntIntPair> cartesianProduct(PrimitiveIterator.OfInt ints, IntSet other) {
        final MutableList<IntIntPair> pairs = Lists.mutable.empty();
        while (ints.hasNext()) {
            final int first = ints.nextInt();
            other.each(second -> pairs.add(PrimitiveTuples.pair(first, second)));
        }
        return pairs.asLazy();
    }

    /**
     * Writes the ints between {@code start} and {@code end}, separated by {@code separator}.
     */
    public static void appendValues(
            PrimitiveIterator.OfInt ints, Appendable appendable, String start, String separator, String end) {
        try {
            appendable.append(start);
            boolean first = true;
            while (ints.hasNext()) {
                if (!first) {
                    appendable.append(separator);
                }
                appendable.append(String.valueOf(ints.nextInt()));
                first = false;
            }
            appendable.append(end);
        } catch (IOException failure) {
            throw new RuntimeException(failure);
        }
    }
}
