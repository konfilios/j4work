// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.internal;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import java.util.function.Supplier;
import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.block.function.primitive.DoubleToObjectFunction;
import org.eclipse.collections.api.block.function.primitive.DoubleDoubleToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.ObjectDoubleToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.DoublePredicate;
import org.eclipse.collections.api.block.procedure.primitive.DoubleProcedure;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.collection.primitive.MutableDoubleCollection;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.primitive.DoubleSet;
import org.eclipse.collections.api.set.primitive.MutableDoubleSet;
import org.eclipse.collections.api.tuple.primitive.DoubleDoublePair;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;

/**
 * Operations over the doubles that an iterator of the table yields (the keys or the values of a map, the elements of a
 * set). Every method walks the iterator once, from its current position, and the iterator is weakly consistent, so
 * under concurrent writes a result reflects the collection at some moments during the call, not at one moment.
 *
 * <p>Kind: element class. It depends on one primitive type only and is used for the keys and the values of that type
 * alike, by the adapters of the maps and of the sets; it is public because those live in packages of their own, and the
 * package is not exported.
 */
public class DoubleTraversals {

    /**
     * The length an double array starts with when a traversal does not know how many doubles will come.
     */
    private static final int INITIAL_ARRAY_LENGTH = 16;

    private DoubleTraversals() {
    }

    public static void forEach(PrimitiveIterator.OfDouble ints, DoubleProcedure procedure) {
        while (ints.hasNext()) {
            procedure.value(ints.nextDouble());
        }
    }

    /**
     * Adds every double to the target and returns the target.
     */
    public static <R extends MutableDoubleCollection> R valuesInto(PrimitiveIterator.OfDouble ints, R target) {
        while (ints.hasNext()) {
            target.add(ints.nextDouble());
        }
        return target;
    }

    /**
     * Returns the doubles cut into consecutive batches of at most {@code size} doubles each, every batch a new
     * collection from the factory; the last batch holds the rest, and no double gives no batch.
     *
     * @throws IllegalArgumentException if the size is below 1
     */
    public static RichIterable<DoubleIterable> chunks(
            PrimitiveIterator.OfDouble ints, int size, Supplier<? extends MutableDoubleCollection> newBatch) {
        if (size < 1) {
            throw new IllegalArgumentException("Size for groups must be positive but was: " + size);
        }
        final MutableList<DoubleIterable> batches = Lists.mutable.empty();
        while (ints.hasNext()) {
            final MutableDoubleCollection batch = newBatch.get();
            for (int count = 0; count < size && ints.hasNext(); count++) {
                batch.add(ints.nextDouble());
            }
            batches.add(batch);
        }
        return batches;
    }

    /**
     * Returns the doubles in an array of exactly their number. The traversal does not know the number in advance,
     * because the size of the map is an estimate while other threads write.
     */
    public static double[] toArray(PrimitiveIterator.OfDouble ints) {
        double[] array = new double[INITIAL_ARRAY_LENGTH];
        int length = 0;
        while (ints.hasNext()) {
            if (length == array.length) {
                array = Arrays.copyOf(array, array.length * 2);
            }
            array[length] = ints.nextDouble();
            length++;
        }
        return Arrays.copyOf(array, length);
    }

    /**
     * Copies the doubles into the target array when it is long enough, else into a new array of exactly their number,
     * and returns the array that holds them.
     */
    public static double[] toArray(PrimitiveIterator.OfDouble ints, double[] target) {
        final double[] found = toArray(ints);
        if (target.length < found.length) {
            return found;
        }
        System.arraycopy(found, 0, target, 0, found.length);
        return target;
    }

    public static double[] sortedArray(PrimitiveIterator.OfDouble ints) {
        final double[] array = toArray(ints);
        Arrays.sort(array);
        return array;
    }

    /**
     * Returns the median of an array that is sorted and not empty: the middle double, or the mean of the two middle
     * ones.
     */
    public static double median(double[] sorted) {
        final int middle = sorted.length / 2;
        if (sorted.length % 2 == 0) {
            final double lower = sorted[middle - 1];
            final double upper = sorted[middle];
            return (lower + upper) / 2;
        }
        return sorted[middle];
    }

    /**
     * Adds to the target every double whose test by the predicate equals {@code accept}, and returns the target.
     */
    public static <R extends MutableDoubleCollection> R valuesMatching(
            PrimitiveIterator.OfDouble ints, DoublePredicate predicate, boolean accept, R target) {
        while (ints.hasNext()) {
            final double each = ints.nextDouble();
            if (predicate.accept(each) == accept) {
                target.add(each);
            }
        }
        return target;
    }

    /**
     * Adds the function's result for every double to the target and returns the target.
     */
    public static <V, R extends Collection<V>> R collectValues(
            PrimitiveIterator.OfDouble ints, DoubleToObjectFunction<? extends V> function, R target) {
        while (ints.hasNext()) {
            target.add(function.valueOf(ints.nextDouble()));
        }
        return target;
    }

    /**
     * Returns the first double the predicate accepts, or {@code ifNone}; stops at the first match.
     */
    public static double detect(PrimitiveIterator.OfDouble ints, DoublePredicate predicate, double ifNone) {
        while (ints.hasNext()) {
            final double each = ints.nextDouble();
            if (predicate.accept(each)) {
                return each;
            }
        }
        return ifNone;
    }

    public static int count(PrimitiveIterator.OfDouble ints, DoublePredicate predicate) {
        int matching = 0;
        while (ints.hasNext()) {
            if (predicate.accept(ints.nextDouble())) {
                matching++;
            }
        }
        return matching;
    }

    /**
     * Returns whether the predicate accepts some double; stops at the first match.
     */
    public static boolean anyMatches(PrimitiveIterator.OfDouble ints, DoublePredicate predicate) {
        while (ints.hasNext()) {
            if (predicate.accept(ints.nextDouble())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Folds the doubles into one result, starting from {@code initial}, in the order of the traversal.
     */
    public static <T> T fold(
            PrimitiveIterator.OfDouble ints, T initial, ObjectDoubleToObjectFunction<? super T, ? extends T> function) {
        T result = initial;
        while (ints.hasNext()) {
            result = function.valueOf(result, ints.nextDouble());
        }
        return result;
    }

    /**
     * Reduces the doubles with the accumulator, the first double being the first result, in one traversal; returns
     * {@code defaultValue} if there is no double.
     */
    public static double reduce(
            PrimitiveIterator.OfDouble ints, DoubleDoubleToDoubleFunction accumulator, double defaultValue) {
        if (!ints.hasNext()) {
            return defaultValue;
        }
        double result = ints.nextDouble();
        while (ints.hasNext()) {
            result = accumulator.valueOf(result, ints.nextDouble());
        }
        return result;
    }

    /**
     * Returns the sum of the doubles in the order of the array. For doubles that are integers it is plain addition,
     * which wraps around on overflow. For {@code double}s it is a compensated summation: each addend is first reduced
     * by the rounding error left over from the previous addition, so the error of a long sum stays small, and an
     * infinity or a NaN among the addends makes the compensation NaN, so the sum is then NaN, not the infinity.
     */
    public static double sum(double[] values) {
        double total = 0.0d;
        double compensation = 0.0d;
        for (final double each : values) {
            final double adjusted = each - compensation;
            final double next = total + adjusted;
            compensation = next - total - adjusted;
            total = next;
        }
        return total;
    }

    public static double sum(PrimitiveIterator.OfDouble ints) {
        return sum(toArray(ints));
    }

    /**
     * Returns the mean of the doubles: their {@link #sum} divided by their number, both from one traversal.
     *
     * @throws ArithmeticException if there is no double, naming the owner
     */
    public static double average(PrimitiveIterator.OfDouble ints, String owner) {
        final double[] values = toArray(ints);
        if (values.length == 0) {
            throw new ArithmeticException("The " + owner + " is empty, so it has no average");
        }
        final double total = sum(values);
        return total / (double) values.length;
    }

    /**
     * Returns the smallest double, the first of equals in the order of the traversal. A {@code double} is compared as
     * {@link Double#compare} does: {@code -0.0} is smaller than {@code 0.0}, and a NaN is larger than everything, so
     * a NaN is the smallest only if every double is a NaN.
     *
     * @throws NoSuchElementException if there is no double, naming the owner
     */
    public static double min(PrimitiveIterator.OfDouble ints, String owner) {
        failIfEmpty(ints, owner);
        return smallest(ints);
    }

    public static double minIfEmpty(PrimitiveIterator.OfDouble ints, double ifNone) {
        return ints.hasNext() ? smallest(ints) : ifNone;
    }

    /**
     * Returns the largest double, compared as {@link #min} compares, so a NaN among the {@code double}s is the largest.
     *
     * @throws NoSuchElementException if there is no double, naming the owner
     */
    public static double max(PrimitiveIterator.OfDouble ints, String owner) {
        failIfEmpty(ints, owner);
        return largest(ints);
    }

    public static double maxIfEmpty(PrimitiveIterator.OfDouble ints, double ifNone) {
        return ints.hasNext() ? largest(ints) : ifNone;
    }

    private static void failIfEmpty(PrimitiveIterator.OfDouble ints, String owner) {
        if (!ints.hasNext()) {
            throw new NoSuchElementException("The " + owner + " is empty");
        }
    }

    /**
     * Returns the smallest double of a traversal that has at least one.
     */
    private static double smallest(PrimitiveIterator.OfDouble ints) {
        double result = ints.nextDouble();
        while (ints.hasNext()) {
            final double each = ints.nextDouble();
            if (Double.compare(each, result) < 0) {
                result = each;
            }
        }
        return result;
    }

    /**
     * Returns the largest double of a traversal that has at least one.
     */
    private static double largest(PrimitiveIterator.OfDouble ints) {
        double result = ints.nextDouble();
        while (ints.hasNext()) {
            final double each = ints.nextDouble();
            if (Double.compare(result, each) < 0) {
                result = each;
            }
        }
        return result;
    }

    /**
     * Returns the source itself when it is a set, else a set of its doubles, so that a membership test is cheap.
     */
    public static DoubleSet asSet(DoubleIterable source) {
        if (source instanceof DoubleSet set) {
            return set;
        }
        return source.toSet();
    }

    /**
     * Returns whether every double of {@code wanted} occurs among the doubles; stops when all have been seen. The
     * wanted set is consumed.
     */
    public static boolean containsAll(PrimitiveIterator.OfDouble ints, MutableDoubleSet wanted) {
        while (wanted.notEmpty() && ints.hasNext()) {
            wanted.remove(ints.nextDouble());
        }
        return wanted.isEmpty();
    }

    public static boolean containsAny(PrimitiveIterator.OfDouble ints, DoubleSet wanted) {
        return anyMatches(ints, wanted::contains);
    }

    /**
     * Returns every pair of a double of the traversal and a double of the other set, as a lazy iterable over a list
     * that is a copy, not a view: the traversal is walked once, and the other set once for each double of it.
     */
    public static LazyIterable<DoubleDoublePair> cartesianProduct(PrimitiveIterator.OfDouble ints, DoubleSet other) {
        final MutableList<DoubleDoublePair> pairs = Lists.mutable.empty();
        while (ints.hasNext()) {
            final double first = ints.nextDouble();
            other.each(second -> pairs.add(PrimitiveTuples.pair(first, second)));
        }
        return pairs.asLazy();
    }

    /**
     * Writes the doubles between {@code start} and {@code end}, separated by {@code separator}.
     */
    public static void appendValues(
            PrimitiveIterator.OfDouble ints, Appendable appendable, String start, String separator, String end) {
        try {
            appendable.append(start);
            boolean first = true;
            while (ints.hasNext()) {
                if (!first) {
                    appendable.append(separator);
                }
                appendable.append(String.valueOf(ints.nextDouble()));
                first = false;
            }
            appendable.append(end);
        } catch (IOException failure) {
            throw new RuntimeException(failure);
        }
    }
}
