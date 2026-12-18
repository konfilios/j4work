// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.PrimitiveIterator;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.bag.primitive.MutableIntBag;
import org.eclipse.collections.api.block.function.primitive.IntToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.IntPredicate;
import org.eclipse.collections.api.collection.MutableCollection;
import org.eclipse.collections.api.collection.primitive.ImmutableIntCollection;
import org.eclipse.collections.api.collection.primitive.MutableIntCollection;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.primitive.IntBags;
import org.eclipse.collections.api.factory.primitive.IntLists;
import org.eclipse.collections.api.iterator.MutableIntIterator;
import org.eclipse.collections.impl.collection.mutable.primitive.SynchronizedIntCollection;
import org.eclipse.collections.impl.collection.mutable.primitive.UnmodifiableIntCollection;
import org.j4work.collections.chm.eclipse.internal.IntTraversals;

/**
 * The live values collection that {@code values()} of {@link EclipseLongIntConcurrentHashMap} returns: a collection
 * of the values, with repeats, that is backed by the map. Reads walk the map and are weakly consistent.
 * {@code remove(value)}, {@code removeAll}, {@code retainAll} and {@code removeIf} remove every matching entry one by
 * one, each removal atomic per entry and the call not atomic as a whole; {@code clear()} is not atomic. {@code add} and
 * {@code addAll} throw {@code UnsupportedOperationException}. The results that are bags or lists are copies, not views;
 * {@code asLazy()} is a lazy view of the map, and {@code asSynchronized()} wraps this collection.
 *
 * <p>{@code equals}, {@code hashCode} and {@code toString} are not overridden, as in Eclipse's own values collection
 * of {@code LongIntHashMap}: two collections are equal only when they are the same object.
 *
 * <p>Kind: pair class. It works on the values only, but it is built on the map, which carries both types; its
 * elements are of the value type and it extends the element class {@code IntMapView} of that type.
 */
class LongIntMapValues extends IntMapView {

    private final EclipseLongIntConcurrentHashMap map;

    LongIntMapValues(EclipseLongIntConcurrentHashMap map) {
        super(map.viewBacking());
        this.map = map;
    }

    @Override
    PrimitiveIterator.OfInt iterate() {
        return map.valueIterator();
    }

    @Override
    public boolean contains(int value) {
        return map.containsValue(value);
    }

    /**
     * Returns an iterator whose {@code remove} removes the entry that {@code next()} returned last, atomically and
     * only while the key still has that value; it throws {@code IllegalStateException} before the first
     * {@code next()} and on a second call after one.
     */
    @Override
    public MutableIntIterator intIterator() {
        return new LongIntValueIterator(map);
    }

    /**
     * Removes every entry that has the value, as Eclipse's own values collection does, and returns whether it removed
     * at least one. Each entry found by the traversal is removed only if it still holds the value, atomically per
     * entry; the call is not atomic as a whole, so an entry put with that value during the call may stay.
     */
    @Override
    public boolean remove(int value) {
        return map.removeValuesIf(each -> each == value);
    }

    @Override
    public boolean removeIf(IntPredicate predicate) {
        return map.removeValuesIf(predicate);
    }

    /**
     * Returns a bag that is a copy of the values that the predicate accepts, not a view.
     */
    @Override
    public MutableIntBag select(IntPredicate predicate) {
        return IntTraversals.valuesMatching(iterate(), predicate, true, IntBags.mutable.empty());
    }

    /**
     * Returns a bag that is a copy of the values that the predicate rejects, not a view.
     */
    @Override
    public MutableIntBag reject(IntPredicate predicate) {
        return IntTraversals.valuesMatching(iterate(), predicate, false, IntBags.mutable.empty());
    }

    /**
     * Returns a bag of the function's results for the values, a copy and not a view.
     */
    @Override
    public <V> MutableCollection<V> collect(IntToObjectFunction<? extends V> function) {
        final MutableBag<V> collected = Bags.mutable.withInitialCapacity(size());
        return IntTraversals.collectValues(iterate(), function, collected);
    }

    /**
     * Returns a live read-only view of this values collection: reads show the values of the map as they are, and every
     * write throws {@code UnsupportedOperationException}.
     */
    @Override
    public MutableIntCollection asUnmodifiable() {
        return UnmodifiableIntCollection.of(this);
    }

    /**
     * Returns an immutable list that is a copy of the values. The values are copied into a private list first:
     * Eclipse's factory reads the size of the collection it is given and then reads its elements, and a concurrent
     * write between the two makes it throw.
     */
    @Override
    public ImmutableIntCollection toImmutable() {
        return IntLists.mutable.withAll(this).toImmutable();
    }

    /**
     * Returns Eclipse's synchronized wrapper over this collection: it excludes only the callers of the wrapper, the
     * writers of the map itself are not excluded.
     */
    @Override
    public MutableIntCollection asSynchronized() {
        return SynchronizedIntCollection.of(this);
    }

    @Override
    public MutableIntCollection newEmpty() {
        return IntBags.mutable.empty();
    }
}
