// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.PrimitiveIterator;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.bag.primitive.MutableLongBag;
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.collection.MutableCollection;
import org.eclipse.collections.api.collection.primitive.ImmutableLongCollection;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.primitive.LongBags;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.impl.collection.mutable.primitive.SynchronizedLongCollection;
import org.eclipse.collections.impl.collection.mutable.primitive.UnmodifiableLongCollection;
import org.j4work.collections.chm.eclipse.internal.LongTraversals;

/**
 * The live values collection that {@code values()} of {@link EclipseLongLongConcurrentHashMap} returns: a collection
 * of the values, with repeats, that is backed by the map. Reads walk the map and are weakly consistent.
 * {@code remove(value)}, {@code removeAll}, {@code retainAll} and {@code removeIf} remove every matching entry one by
 * one, each removal atomic per entry and the call not atomic as a whole; {@code clear()} is not atomic. {@code add} and
 * {@code addAll} throw {@code UnsupportedOperationException}. The results that are bags or lists are copies, not views;
 * {@code asLazy()} is a lazy view of the map, and {@code asSynchronized()} wraps this collection.
 *
 * <p>{@code equals}, {@code hashCode} and {@code toString} are not overridden, as in Eclipse's own values collection
 * of {@code LongLongHashMap}: two collections are equal only when they are the same object.
 *
 * <p>Kind: pair class. It works on the values only, but it is built on the map, which carries both types; its
 * elements are of the value type and it extends the element class {@code LongMapView} of that type.
 */
class LongLongMapValues extends LongMapView {

    private final EclipseLongLongConcurrentHashMap map;

    LongLongMapValues(EclipseLongLongConcurrentHashMap map) {
        super(map.viewBacking());
        this.map = map;
    }

    @Override
    PrimitiveIterator.OfLong iterate() {
        return map.valueIterator();
    }

    @Override
    public boolean contains(long value) {
        return map.containsValue(value);
    }

    /**
     * Returns an iterator whose {@code remove} removes the entry that {@code next()} returned last, atomically and
     * only while the key still has that value; it throws {@code IllegalStateException} before the first
     * {@code next()} and on a second call after one.
     */
    @Override
    public MutableLongIterator longIterator() {
        return new LongLongValueIterator(map);
    }

    /**
     * Removes every entry that has the value, as Eclipse's own values collection does, and returns whether it removed
     * at least one. Each entry found by the traversal is removed only if it still holds the value, atomically per
     * entry; the call is not atomic as a whole, so an entry put with that value during the call may stay.
     */
    @Override
    public boolean remove(long value) {
        return map.removeValuesIf(each -> each == value);
    }

    @Override
    public boolean removeIf(LongPredicate predicate) {
        return map.removeValuesIf(predicate);
    }

    /**
     * Returns a bag that is a copy of the values that the predicate accepts, not a view.
     */
    @Override
    public MutableLongBag select(LongPredicate predicate) {
        return LongTraversals.valuesMatching(iterate(), predicate, true, LongBags.mutable.empty());
    }

    /**
     * Returns a bag that is a copy of the values that the predicate rejects, not a view.
     */
    @Override
    public MutableLongBag reject(LongPredicate predicate) {
        return LongTraversals.valuesMatching(iterate(), predicate, false, LongBags.mutable.empty());
    }

    /**
     * Returns a bag of the function's results for the values, a copy and not a view.
     */
    @Override
    public <V> MutableCollection<V> collect(LongToObjectFunction<? extends V> function) {
        final MutableBag<V> collected = Bags.mutable.withInitialCapacity(size());
        return LongTraversals.collectValues(iterate(), function, collected);
    }

    /**
     * Returns a live read-only view of this values collection: reads show the values of the map as they are, and every
     * write throws {@code UnsupportedOperationException}.
     */
    @Override
    public MutableLongCollection asUnmodifiable() {
        return UnmodifiableLongCollection.of(this);
    }

    /**
     * Returns an immutable list that is a copy of the values. The values are copied into a private list first:
     * Eclipse's factory reads the size of the collection it is given and then reads its elements, and a concurrent
     * write between the two makes it throw.
     */
    @Override
    public ImmutableLongCollection toImmutable() {
        return LongLists.mutable.withAll(this).toImmutable();
    }

    /**
     * Returns Eclipse's synchronized wrapper over this collection: it excludes only the callers of the wrapper, the
     * writers of the map itself are not excluded.
     */
    @Override
    public MutableLongCollection asSynchronized() {
        return SynchronizedLongCollection.of(this);
    }

    @Override
    public MutableLongCollection newEmpty() {
        return LongBags.mutable.empty();
    }
}
