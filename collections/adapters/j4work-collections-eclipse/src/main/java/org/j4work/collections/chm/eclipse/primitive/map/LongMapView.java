// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.PrimitiveIterator;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.primitive.MutableLongBag;
import org.eclipse.collections.api.block.function.primitive.ObjectLongToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.block.procedure.primitive.LongProcedure;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.factory.primitive.LongBags;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.impl.lazy.primitive.LazyLongIterableAdapter;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.j4work.collections.chm.eclipse.internal.LongTraversals;

/**
 * What the live key set and the live values collection of a map have in common: they hold no longs of their own,
 * every read walks the weakly consistent iterator of the table that the subclass names, and the removals write
 * through to the map. A read reflects the map at some moments during the call; the removals of one call are each
 * atomic per entry and the call as a whole is not atomic. The results that are collections are copies, filled by a
 * traversal; they are not views, and {@code asLazy()} is a lazy view of the map.
 *
 * <p>Kind: element class. It knows one primitive type, that of the longs it walks, and reaches the map only through
 * the iterator of its subclass and a {@link ViewBacking}. It serves the key set of every map with long keys and
 * the values collection of every map with long values.
 */
abstract class LongMapView implements MutableLongCollection {

    private final ViewBacking backing;

    LongMapView(ViewBacking backing) {
        this.backing = backing;
    }

    /**
     * Returns a new weakly consistent iterator over the longs of this view.
     */
    abstract PrimitiveIterator.OfLong iterate();

    /**
     * Removes every entry of the map whose long of this view the predicate accepts; returns whether any was removed.
     */
    @Override
    public abstract boolean removeIf(LongPredicate predicate);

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
    public void each(LongProcedure procedure) {
        LongTraversals.forEach(iterate(), procedure);
    }

    @Override
    public long[] toArray() {
        return LongTraversals.toArray(iterate());
    }

    @Override
    public long[] toArray(long[] target) {
        return LongTraversals.toArray(iterate(), target);
    }

    @Override
    public long detectIfNone(LongPredicate predicate, long ifNone) {
        return LongTraversals.detect(iterate(), predicate, ifNone);
    }

    @Override
    public int count(LongPredicate predicate) {
        return LongTraversals.count(iterate(), predicate);
    }

    @Override
    public boolean anySatisfy(LongPredicate predicate) {
        return LongTraversals.anyMatches(iterate(), predicate);
    }

    @Override
    public boolean allSatisfy(LongPredicate predicate) {
        return !LongTraversals.anyMatches(iterate(), each -> !predicate.accept(each));
    }

    /**
     * Returns the longs cut into collections of {@link #newEmpty()}'s kind with at most {@code size} longs each, a
     * copy filled by a weakly consistent traversal, as Eclipse's own views do.
     *
     * @throws IllegalArgumentException if {@code size} is below 1
     */
    @Override
    public RichIterable<LongIterable> chunk(int size) {
        return LongTraversals.chunks(iterate(), size, this::newEmpty);
    }

    /**
     * Returns a list that is a copy of the longs, not a view.
     */
    @Override
    public MutableLongList toList() {
        return LongTraversals.valuesInto(iterate(), LongLists.mutable.withInitialCapacity(size()));
    }

    /**
     * Returns a set that is a copy of the longs, not a view.
     */
    @Override
    public MutableLongSet toSet() {
        return LongTraversals.valuesInto(iterate(), LongSets.mutable.withInitialCapacity(size()));
    }

    /**
     * Returns a bag that is a copy of the longs, not a view.
     */
    @Override
    public MutableLongBag toBag() {
        return LongTraversals.valuesInto(iterate(), LongBags.mutable.empty());
    }

    /**
     * Returns a lazy iterable over this view: each traversal of it walks the map again and is weakly consistent.
     */
    @Override
    public LazyLongIterable asLazy() {
        return new LazyLongIterableAdapter(this);
    }

    @Override
    public <T> T injectInto(T injectedValue, ObjectLongToObjectFunction<? super T, ? extends T> function) {
        return LongTraversals.fold(iterate(), injectedValue, function);
    }

    @Override
    public long sum() {
        return LongTraversals.sum(iterate());
    }

    @Override
    public long max() {
        return LongTraversals.max(iterate(), "view");
    }

    @Override
    public long maxIfEmpty(long defaultValue) {
        return LongTraversals.maxIfEmpty(iterate(), defaultValue);
    }

    @Override
    public long min() {
        return LongTraversals.min(iterate(), "view");
    }

    @Override
    public long minIfEmpty(long defaultValue) {
        return LongTraversals.minIfEmpty(iterate(), defaultValue);
    }

    /**
     * Returns the mean of the longs, from one traversal.
     *
     * @throws ArithmeticException if there is no long, as Eclipse's views do
     */
    @Override
    public double average() {
        return LongTraversals.average(iterate(), "view");
    }

    /**
     * Returns the median of the longs, from one traversal.
     *
     * @throws ArithmeticException if there is no long, as Eclipse's views do
     */
    @Override
    public double median() {
        final long[] sorted = toSortedArray();
        if (sorted.length == 0) {
            throw new ArithmeticException("The view is empty, so it has no median");
        }
        return LongTraversals.median(sorted);
    }

    @Override
    public long[] toSortedArray() {
        return LongTraversals.sortedArray(iterate());
    }

    /**
     * Returns a sorted list that is a copy of the longs, not a view.
     */
    @Override
    public MutableLongList toSortedList() {
        return LongLists.mutable.of(toSortedArray());
    }

    @Override
    public void appendString(Appendable appendable, String start, String separator, String end) {
        LongTraversals.appendValues(iterate(), appendable, start, separator, end);
    }

    /**
     * Always throws: the view holds no longs of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public boolean add(long element) {
        throw new UnsupportedOperationException("Cannot call add() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no longs of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public boolean addAll(long... source) {
        throw new UnsupportedOperationException("Cannot call addAll() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no longs of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public boolean addAll(LongIterable source) {
        throw new UnsupportedOperationException("Cannot call addAll() on " + getClass().getSimpleName());
    }

    /**
     * Removes every entry of the map that has one of the longs; each removal is atomic per entry, the call is not
     * atomic as a whole.
     */
    @Override
    public boolean removeAll(LongIterable source) {
        final LongSet wanted = LongTraversals.asSet(source);
        return removeIf(wanted::contains);
    }

    @Override
    public boolean removeAll(long... source) {
        return removeAll(LongSets.mutable.of(source));
    }

    /**
     * Removes every entry of the map that has none of the longs; each removal is atomic per entry, the call is not
     * atomic as a whole.
     */
    @Override
    public boolean retainAll(LongIterable source) {
        final LongSet wanted = LongTraversals.asSet(source);
        return removeIf(each -> !wanted.contains(each));
    }

    @Override
    public boolean retainAll(long... source) {
        return retainAll(LongSets.mutable.of(source));
    }

    /**
     * Removes every entry of the map; not atomic, as {@code clear()} of the map.
     */
    @Override
    public void clear() {
        backing.clear();
    }

    /**
     * Always throws: the view holds no longs of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableLongCollection with(long element) {
        throw new UnsupportedOperationException("Cannot call with() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no longs of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableLongCollection without(long element) {
        throw new UnsupportedOperationException("Cannot call without() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no longs of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableLongCollection withAll(LongIterable elements) {
        throw new UnsupportedOperationException("Cannot call withAll() on " + getClass().getSimpleName());
    }

    /**
     * Always throws: the view holds no longs of its own.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public MutableLongCollection withoutAll(LongIterable elements) {
        throw new UnsupportedOperationException("Cannot call withoutAll() on " + getClass().getSimpleName());
    }
}
