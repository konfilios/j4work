// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.PrimitiveIterator;
import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.LazyIntIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.primitive.MutableIntBag;
import org.eclipse.collections.api.block.function.primitive.ObjectIntToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.IntPredicate;
import org.eclipse.collections.api.block.procedure.primitive.IntProcedure;
import org.eclipse.collections.api.collection.primitive.MutableIntCollection;
import org.eclipse.collections.api.factory.primitive.IntBags;
import org.eclipse.collections.api.factory.primitive.IntLists;
import org.eclipse.collections.api.factory.primitive.IntSets;
import org.eclipse.collections.api.list.primitive.MutableIntList;
import org.eclipse.collections.api.set.primitive.IntSet;
import org.eclipse.collections.impl.lazy.primitive.LazyIntIterableAdapter;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.j4work.collections.chm.eclipse.internal.IntTraversals;

/**
 * What the live key set and the live values collection of a map have in common: they hold no ints of their own,
 * every read walks the weakly consistent iterator of the table that the subclass names, and the removals write
 * through to the map. A read reflects the map at some moments during the call; the removals of one call are each
 * atomic per entry and the call as a whole is not atomic. The results that are collections are copies, filled by a
 * traversal; they are not views, and {@code asLazy()} is a lazy view of the map.
 *
 * <p>Kind: element class. It knows one primitive type, that of the ints it walks, and reaches the map only through
 * the iterator of its subclass and a {@link ViewBacking}. It serves the key set of every map with int keys and
 * the values collection of every map with int values.
 */
abstract class IntMapView implements MutableIntCollection {

    private final ViewBacking backing;

    IntMapView(ViewBacking backing) {
        this.backing = backing;
    }

    /**
     * Returns a new weakly consistent iterator over the ints of this view.
     */
    abstract PrimitiveIterator.OfInt iterate();

    /**
     * Removes every entry of the map whose int of this view the predicate accepts; returns whether any was removed.
     */
    @Override
    public abstract boolean removeIf(IntPredicate predicate);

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
    public void each(IntProcedure procedure) {
        IntTraversals.forEach(iterate(), procedure);
    }

    @Override
    public int[] toArray() {
        return IntTraversals.toArray(iterate());
    }

    @Override
    public int[] toArray(int[] target) {
        return IntTraversals.toArray(iterate(), target);
    }

    @Override
    public int detectIfNone(IntPredicate predicate, int ifNone) {
        return IntTraversals.detect(iterate(), predicate, ifNone);
    }

    @Override
    public int count(IntPredicate predicate) {
        return IntTraversals.count(iterate(), predicate);
    }

    @Override
    public boolean anySatisfy(IntPredicate predicate) {
        return IntTraversals.anyMatches(iterate(), predicate);
    }

    @Override
    public boolean allSatisfy(IntPredicate predicate) {
        return !IntTraversals.anyMatches(iterate(), each -> !predicate.accept(each));
    }

    /**
     * Returns the ints cut into collections of {@link #newEmpty()}'s kind with at most {@code size} ints each, a
     * copy filled by a weakly consistent traversal, as Eclipse's own views do.
     *
     * @throws IllegalArgumentException if {@code size} is below 1
     */
    @Override
    public RichIterable<IntIterable> chunk(int size) {
        return IntTraversals.chunks(iterate(), size, this::newEmpty);
    }

    /**
     * Returns a list that is a copy of the ints, not a view.
     */
    @Override
    public MutableIntList toList() {
        return IntTraversals.valuesInto(iterate(), IntLists.mutable.withInitialCapacity(size()));
    }

    /**
     * Returns a set that is a copy of the ints, not a view.
     */
    @Override
    public MutableIntSet toSet() {
        return IntTraversals.valuesInto(iterate(), IntSets.mutable.withInitialCapacity(size()));
    }

    /**
     * Returns a bag that is a copy of the ints, not a view.
     */
    @Override
    public MutableIntBag toBag() {
        return IntTraversals.valuesInto(iterate(), IntBags.mutable.empty());
    }

    /**
     * Returns a lazy iterable over this view: each traversal of it walks the map again and is weakly consistent.
     */
    @Override
    public LazyIntIterable asLazy() {
        return new LazyIntIterableAdapter(this);
    }

    @Override
    public <T> T injectInto(T injectedValue, ObjectIntToObjectFunction<? super T, ? extends T> function) {
        return IntTraversals.fold(iterate(), injectedValue, function);
    }

    @Override
    public long sum() {
        return IntTraversals.sum(iterate());
    }

    @Override
    public int max() {
        return IntTraversals.max(iterate(), "view");
    }

    @Override
    public int maxIfEmpty(int defaultValue) {
        return IntTraversals.maxIfEmpty(iterate(), defaultValue);
    }

    @Override
    public int min() {
        return IntTraversals.min(iterate(), "view");
    }

    @Override
    public int minIfEmpty(int defaultValue) {
        return IntTraversals.minIfEmpty(iterate(), defaultValue);
    }

    /**
     * Returns the mean of the ints, from one traversal.
     *
     * @throws ArithmeticException if there is no int, as Eclipse's views do
     */
    @Override
    public double average() {
        return IntTraversals.average(iterate(), "view");
    }

    /**
     * Returns the median of the ints, from one traversal.
     *
     * @throws ArithmeticException if there is no int, as Eclipse's views do
     */
    @Override
    public double median() {
        final int[] sorted = toSortedArray();
        if (sorted.length == 0) {
            throw new ArithmeticException("The view is empty, so it has no median");
        }
        return IntTraversals.median(sorted);
    }

    @Override
    public int[] toSortedArray() {
        return IntTraversals.sortedArray(iterate());
    }

    /**
     * Returns a sorted list that is a copy of the ints, not a view.
     */
    @Override
    public MutableIntList toSortedList() {
        return IntLists.mutable.of(toSortedArray());
    }

    @Override
    public void appendString(Appendable appendable, String start, String separator, String end) {
        IntTraversals.appendValues(iterate(), appendable, start, separator, end);
    }

    /**
     * Always throws: the view holds no ints of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public boolean add(int element) {
        throw new UnsupportedOperationException("Cannot call add() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no ints of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public boolean addAll(int... source) {
        throw new UnsupportedOperationException("Cannot call addAll() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no ints of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public boolean addAll(IntIterable source) {
        throw new UnsupportedOperationException("Cannot call addAll() on " + getClass().getSimpleName());
    }

    /**
     * Removes every entry of the map that has one of the ints; each removal is atomic per entry, the call is not
     * atomic as a whole.
     */
    @Override
    public boolean removeAll(IntIterable source) {
        final IntSet wanted = IntTraversals.asSet(source);
        return removeIf(wanted::contains);
    }

    @Override
    public boolean removeAll(int... source) {
        return removeAll(IntSets.mutable.of(source));
    }

    /**
     * Removes every entry of the map that has none of the ints; each removal is atomic per entry, the call is not
     * atomic as a whole.
     */
    @Override
    public boolean retainAll(IntIterable source) {
        final IntSet wanted = IntTraversals.asSet(source);
        return removeIf(each -> !wanted.contains(each));
    }

    @Override
    public boolean retainAll(int... source) {
        return retainAll(IntSets.mutable.of(source));
    }

    /**
     * Removes every entry of the map; not atomic, as {@code clear()} of the map.
     */
    @Override
    public void clear() {
        backing.clear();
    }

    /**
     * Always throws: the view holds no ints of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableIntCollection with(int element) {
        throw new UnsupportedOperationException("Cannot call with() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no ints of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableIntCollection without(int element) {
        throw new UnsupportedOperationException("Cannot call without() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no ints of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableIntCollection withAll(IntIterable elements) {
        throw new UnsupportedOperationException("Cannot call withAll() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no ints of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableIntCollection withoutAll(IntIterable elements) {
        throw new UnsupportedOperationException("Cannot call withoutAll() on " + getClass().getSimpleName());
    }
}
