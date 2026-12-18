// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.PrimitiveIterator;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.iterator.LongIterator;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.primitive.ImmutableLongSet;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.tuple.primitive.LongLongPair;
import org.eclipse.collections.impl.set.mutable.primitive.SynchronizedLongSet;
import org.eclipse.collections.impl.set.mutable.primitive.UnmodifiableLongSet;
import org.j4work.collections.chm.eclipse.internal.LongTraversals;
import org.jspecify.annotations.Nullable;

/**
 * The live key set that {@code keySet()} of {@link EclipseLongObjectConcurrentHashMap} returns: a set of the keys that
 * is backed by the map. Reads walk the map and are weakly consistent. {@code remove(key)} removes the entry of the key,
 * atomically; {@code removeAll}, {@code retainAll} and {@code removeIf} remove the matching entries one by one, each
 * removal atomic per key and the call not atomic as a whole; {@code clear()} is not atomic. The iterator's
 * {@code remove()} removes the key last returned. {@code add} and {@code addAll} throw
 * {@code UnsupportedOperationException}. The results that are sets, lists or bags are copies, not views;
 * {@code asLazy()} is a lazy view of the map, and {@code asSynchronized()} wraps this set.
 *
 * <p>{@code equals}, {@code hashCode} and {@code toString} repeat the definitions of Eclipse's own key set of
 * {@code LongObjectHashMap}: it equals any {@code LongSet} of the same size that contains all of its keys, its hash
 * code is the sum of the keys, and its text is {@code [key, key]}.
 *
 * <p>The key set is {@code Serializable} as Eclipse's own key set is: it is written as a copy of its keys, an Eclipse
 * {@code LongHashSet} that does not follow the map, and it is read back as that set.
 *
 * <p>Kind: key class. It depends on the key type only; the values of the map are not touched, and the class extends the
 * element class {@code LongMapView} of the key type.
 *
 * @param <V> the value type of the map behind the view
 */
class LongObjectMapKeySet<V extends @Nullable Object> extends LongMapView implements MutableLongSet, Serializable {

    private static final long serialVersionUID = 1L;

    private final EclipseLongObjectConcurrentHashMap<V> map;

    LongObjectMapKeySet(EclipseLongObjectConcurrentHashMap<V> map) {
        super(map.viewBacking());
        this.map = map;
    }

    @Override
    PrimitiveIterator.OfLong iterate() {
        return map.keyIterator();
    }

    @Override
    public boolean contains(long value) {
        return map.containsKey(value);
    }

    /**
     * Returns an iterator whose {@code remove} removes the entry of the key last returned by {@code next()},
     * atomically; it throws {@code IllegalStateException} before the first {@code next()} and on a second call after
     * one.
     */
    @Override
    public MutableLongIterator longIterator() {
        return new LongKeyIterator(map::removeKeyIfPresent, iterate());
    }

    @Override
    public boolean remove(long key) {
        return map.removeKeyIfPresent(key);
    }

    @Override
    public boolean removeIf(LongPredicate predicate) {
        return map.removeKeysIf(predicate);
    }

    /**
     * Removes the entry of every key of the source, one by one; each removal is atomic, the call is not.
     */
    @Override
    public boolean removeAll(LongIterable source) {
        boolean changed = false;
        final LongIterator keys = source.longIterator();
        while (keys.hasNext()) {
            changed |= map.removeKeyIfPresent(keys.next());
        }
        return changed;
    }

    /**
     * Returns a set that is a copy of the keys that the predicate accepts, not a view.
     */
    @Override
    public MutableLongSet select(LongPredicate predicate) {
        return LongTraversals.valuesMatching(iterate(), predicate, true, LongSets.mutable.empty());
    }

    /**
     * Returns a set that is a copy of the keys that the predicate rejects, not a view.
     */
    @Override
    public MutableLongSet reject(LongPredicate predicate) {
        return LongTraversals.valuesMatching(iterate(), predicate, false, LongSets.mutable.empty());
    }

    /**
     * Returns a set of the function's results for the keys, a copy and not a view.
     */
    @Override
    public <R> MutableSet<R> collect(LongToObjectFunction<? extends R> function) {
        final MutableSet<R> collected = Sets.mutable.withInitialCapacity(size());
        return LongTraversals.collectValues(iterate(), function, collected);
    }

    @Override
    public MutableLongSet with(long element) {
        throw new UnsupportedOperationException("Cannot call with() on " + getClass().getSimpleName());
    }

    @Override
    public MutableLongSet without(long element) {
        throw new UnsupportedOperationException("Cannot call without() on " + getClass().getSimpleName());
    }

    @Override
    public MutableLongSet withAll(LongIterable elements) {
        throw new UnsupportedOperationException("Cannot call withAll() on " + getClass().getSimpleName());
    }

    @Override
    public MutableLongSet withoutAll(LongIterable elements) {
        throw new UnsupportedOperationException("Cannot call withoutAll() on " + getClass().getSimpleName());
    }

    /**
     * Returns a live read-only view of this key set: reads show the keys of the map as they are, and every write
     * throws {@code UnsupportedOperationException}.
     */
    @Override
    public MutableLongSet asUnmodifiable() {
        return UnmodifiableLongSet.of(this);
    }

    /**
     * Returns Eclipse's synchronized wrapper over this set: it excludes only the callers of the wrapper, the writers
     * of the map itself are not excluded.
     */
    @Override
    public MutableLongSet asSynchronized() {
        return new SynchronizedLongSet(this);
    }

    /**
     * Returns an immutable copy of the keys.
     */
    @Override
    public ImmutableLongSet toImmutable() {
        return LongSets.immutable.withAll(this);
    }

    /**
     * Returns an immutable copy of the keys; the keys are copied, not shared with the map.
     */
    @Override
    public LongSet freeze() {
        return toImmutable();
    }

    /**
     * Returns the keys boxed, in a set that is a copy.
     */
    @Override
    public MutableSet<Long> boxed() {
        return collect(Long::valueOf);
    }

    /**
     * Returns every pair of a key of this set and an long of the other set, as a lazy iterable over a list that is a
     * copy, not a view.
     */
    @Override
    public LazyIterable<LongLongPair> cartesianProduct(LongSet set) {
        return LongTraversals.cartesianProduct(iterate(), set);
    }

    @Override
    public MutableLongSet newEmpty() {
        return LongSets.mutable.empty();
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        return other instanceof LongSet that && size() == that.size() && containsAll(that.toArray());
    }

    @Override
    public int hashCode() {
        int total = 0;
        final PrimitiveIterator.OfLong keys = iterate();
        while (keys.hasNext()) {
            total += Long.hashCode(keys.nextLong());
        }
        return total;
    }

    @Override
    public String toString() {
        return makeString("[", ", ", "]");
    }

    /**
     * Replaces this view in a stream by a copy of its keys, as Eclipse's own key set does, so that the map is not
     * written with it.
     */
    private Object writeReplace() {
        return toSet();
    }

    /**
     * Refuses a stream that holds this class itself: it is read only as the copy that replaced it.
     */
    private void readObject(ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("this key set is read as a copy of its keys");
    }
}
