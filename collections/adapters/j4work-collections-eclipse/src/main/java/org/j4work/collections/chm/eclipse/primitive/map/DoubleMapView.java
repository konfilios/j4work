// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.PrimitiveIterator;
import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.LazyDoubleIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.primitive.MutableDoubleBag;
import org.eclipse.collections.api.block.function.primitive.ObjectDoubleToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.DoublePredicate;
import org.eclipse.collections.api.block.procedure.primitive.DoubleProcedure;
import org.eclipse.collections.api.collection.primitive.MutableDoubleCollection;
import org.eclipse.collections.api.factory.primitive.DoubleBags;
import org.eclipse.collections.api.factory.primitive.DoubleLists;
import org.eclipse.collections.api.factory.primitive.DoubleSets;
import org.eclipse.collections.api.list.primitive.MutableDoubleList;
import org.eclipse.collections.api.set.primitive.DoubleSet;
import org.eclipse.collections.impl.lazy.primitive.LazyDoubleIterableAdapter;
import org.eclipse.collections.api.set.primitive.MutableDoubleSet;
import org.j4work.collections.chm.eclipse.internal.DoubleTraversals;

/**
 * What the live key set and the live values collection of a map have in common: they hold no doubles of their own,
 * every read walks the weakly consistent iterator of the table that the subclass names, and the removals write
 * through to the map. A read reflects the map at some moments during the call; the removals of one call are each
 * atomic per entry and the call as a whole is not atomic. The results that are collections are copies, filled by a
 * traversal; they are not views, and {@code asLazy()} is a lazy view of the map.
 *
 * <p>Kind: element class. It knows one primitive type, that of the doubles it walks, and reaches the map only through
 * the iterator of its subclass and a {@link ViewBacking}. It serves the key set of every map with double keys and
 * the values collection of every map with double values.
 */
abstract class DoubleMapView implements MutableDoubleCollection {

    private final ViewBacking backing;

    DoubleMapView(ViewBacking backing) {
        this.backing = backing;
    }

    /**
     * Returns a new weakly consistent iterator over the doubles of this view.
     */
    abstract PrimitiveIterator.OfDouble iterate();

    /**
     * Removes every entry of the map whose double of this view the predicate accepts; returns whether any was removed.
     */
    @Override
    public abstract boolean removeIf(DoublePredicate predicate);

    @Override
    public int size() {
        return backing.size();
    }

    @Override
    public boolean isEmpty() {
        return backing.isEmpty();
    }

    @Override
    public boolean notEmpty() {
        return backing.notEmpty();
    }

    @Override
    public void each(DoubleProcedure procedure) {
        DoubleTraversals.forEach(iterate(), procedure);
    }

    @Override
    public double[] toArray() {
        return DoubleTraversals.toArray(iterate());
    }

    @Override
    public double[] toArray(double[] target) {
        return DoubleTraversals.toArray(iterate(), target);
    }

    @Override
    public double detectIfNone(DoublePredicate predicate, double ifNone) {
        return DoubleTraversals.detect(iterate(), predicate, ifNone);
    }

    @Override
    public int count(DoublePredicate predicate) {
        return DoubleTraversals.count(iterate(), predicate);
    }

    @Override
    public boolean anySatisfy(DoublePredicate predicate) {
        return DoubleTraversals.anyMatches(iterate(), predicate);
    }

    @Override
    public boolean allSatisfy(DoublePredicate predicate) {
        return !DoubleTraversals.anyMatches(iterate(), each -> !predicate.accept(each));
    }

    /**
     * Returns the doubles cut into collections of {@link #newEmpty()}'s kind with at most {@code size} doubles each, a
     * copy filled by a weakly consistent traversal, as Eclipse's own views do.
     *
     * @throws IllegalArgumentException if {@code size} is below 1
     */
    @Override
    public RichIterable<DoubleIterable> chunk(int size) {
        return DoubleTraversals.chunks(iterate(), size, this::newEmpty);
    }

    /**
     * Returns a list that is a copy of the doubles, not a view.
     */
    @Override
    public MutableDoubleList toList() {
        return DoubleTraversals.valuesInto(iterate(), DoubleLists.mutable.withInitialCapacity(size()));
    }

    /**
     * Returns a set that is a copy of the doubles, not a view.
     */
    @Override
    public MutableDoubleSet toSet() {
        return DoubleTraversals.valuesInto(iterate(), DoubleSets.mutable.withInitialCapacity(size()));
    }

    /**
     * Returns a bag that is a copy of the doubles, not a view.
     */
    @Override
    public MutableDoubleBag toBag() {
        return DoubleTraversals.valuesInto(iterate(), DoubleBags.mutable.empty());
    }

    /**
     * Returns a lazy iterable over this view: each traversal of it walks the map again and is weakly consistent.
     */
    @Override
    public LazyDoubleIterable asLazy() {
        return new LazyDoubleIterableAdapter(this);
    }

    @Override
    public <T> T injectInto(T injectedValue, ObjectDoubleToObjectFunction<? super T, ? extends T> function) {
        return DoubleTraversals.fold(iterate(), injectedValue, function);
    }

    @Override
    public double sum() {
        return DoubleTraversals.sum(iterate());
    }

    @Override
    public double max() {
        return DoubleTraversals.max(iterate(), "view");
    }

    @Override
    public double maxIfEmpty(double defaultValue) {
        return DoubleTraversals.maxIfEmpty(iterate(), defaultValue);
    }

    @Override
    public double min() {
        return DoubleTraversals.min(iterate(), "view");
    }

    @Override
    public double minIfEmpty(double defaultValue) {
        return DoubleTraversals.minIfEmpty(iterate(), defaultValue);
    }

    /**
     * Returns the mean of the doubles, from one traversal.
     *
     * @throws ArithmeticException if there is no double, as Eclipse's views do
     */
    @Override
    public double average() {
        return DoubleTraversals.average(iterate(), "view");
    }

    /**
     * Returns the median of the doubles, from one traversal.
     *
     * @throws ArithmeticException if there is no double, as Eclipse's views do
     */
    @Override
    public double median() {
        final double[] sorted = toSortedArray();
        if (sorted.length == 0) {
            throw new ArithmeticException("The view is empty, so it has no median");
        }
        return DoubleTraversals.median(sorted);
    }

    @Override
    public double[] toSortedArray() {
        return DoubleTraversals.sortedArray(iterate());
    }

    /**
     * Returns a sorted list that is a copy of the doubles, not a view.
     */
    @Override
    public MutableDoubleList toSortedList() {
        return DoubleLists.mutable.of(toSortedArray());
    }

    @Override
    public void appendString(Appendable appendable, String start, String separator, String end) {
        DoubleTraversals.appendValues(iterate(), appendable, start, separator, end);
    }

    /**
     * Always throws: the view holds no doubles of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public boolean add(double element) {
        throw new UnsupportedOperationException("Cannot call add() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no doubles of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public boolean addAll(double... source) {
        throw new UnsupportedOperationException("Cannot call addAll() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no doubles of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public boolean addAll(DoubleIterable source) {
        throw new UnsupportedOperationException("Cannot call addAll() on " + getClass().getSimpleName());
    }

    /**
     * Removes every entry of the map that has one of the doubles; each removal is atomic per entry, the call is not
     * atomic as a whole.
     */
    @Override
    public boolean removeAll(DoubleIterable source) {
        final DoubleSet wanted = DoubleTraversals.asSet(source);
        return removeIf(wanted::contains);
    }

    @Override
    public boolean removeAll(double... source) {
        return removeAll(DoubleSets.mutable.of(source));
    }

    /**
     * Removes every entry of the map that has none of the doubles; each removal is atomic per entry, the call is not
     * atomic as a whole.
     */
    @Override
    public boolean retainAll(DoubleIterable source) {
        final DoubleSet wanted = DoubleTraversals.asSet(source);
        return removeIf(each -> !wanted.contains(each));
    }

    @Override
    public boolean retainAll(double... source) {
        return retainAll(DoubleSets.mutable.of(source));
    }

    /**
     * Removes every entry of the map; not atomic, as {@code clear()} of the map.
     */
    @Override
    public void clear() {
        backing.clear();
    }

    /**
     * Always throws: the view holds no doubles of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableDoubleCollection with(double element) {
        throw new UnsupportedOperationException("Cannot call with() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no doubles of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableDoubleCollection without(double element) {
        throw new UnsupportedOperationException("Cannot call without() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no doubles of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableDoubleCollection withAll(DoubleIterable elements) {
        throw new UnsupportedOperationException("Cannot call withAll() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no doubles of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableDoubleCollection withoutAll(DoubleIterable elements) {
        throw new UnsupportedOperationException("Cannot call withoutAll() on " + getClass().getSimpleName());
    }
}
