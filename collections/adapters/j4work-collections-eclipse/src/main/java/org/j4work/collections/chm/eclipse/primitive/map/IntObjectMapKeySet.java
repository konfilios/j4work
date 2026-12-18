// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.PrimitiveIterator;
import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.block.function.primitive.IntToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.IntPredicate;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.factory.primitive.IntSets;
import org.eclipse.collections.api.iterator.IntIterator;
import org.eclipse.collections.api.iterator.MutableIntIterator;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.primitive.ImmutableIntSet;
import org.eclipse.collections.api.set.primitive.IntSet;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.api.tuple.primitive.IntIntPair;
import org.eclipse.collections.impl.set.mutable.primitive.SynchronizedIntSet;
import org.eclipse.collections.impl.set.mutable.primitive.UnmodifiableIntSet;
import org.j4work.collections.chm.eclipse.internal.IntTraversals;
import org.jspecify.annotations.Nullable;

/**
 * The live key set that {@code keySet()} of {@link EclipseIntObjectConcurrentHashMap} returns: a set of the keys that
 * is backed by the map. Reads walk the map and are weakly consistent. {@code remove(key)} removes the entry of the key,
 * atomically; {@code removeAll}, {@code retainAll} and {@code removeIf} remove the matching entries one by one, each
 * removal atomic per key and the call not atomic as a whole; {@code clear()} is not atomic. The iterator's
 * {@code remove()} removes the key last returned. {@code add} and {@code addAll} throw
 * {@code UnsupportedOperationException}. The results that are sets, lists or bags are copies, not views;
 * {@code asLazy()} is a lazy view of the map, and {@code asSynchronized()} wraps this set.
 *
 * <p>{@code equals}, {@code hashCode} and {@code toString} repeat the definitions of Eclipse's own key set of
 * {@code IntObjectHashMap}: it equals any {@code IntSet} of the same size that contains all of its keys, its hash
 * code is the sum of the keys, and its text is {@code [key, key]}.
 *
 * <p>The key set is {@code Serializable} as Eclipse's own key set is: it is written as a copy of its keys, an Eclipse
 * {@code IntHashSet} that does not follow the map, and it is read back as that set.
 *
 * <p>Kind: key class. It depends on the key type only; the values of the map are not touched, and the class extends the
 * element class {@code IntMapView} of the key type.
 *
 * @param <V> the value type of the map behind the view
 */
class IntObjectMapKeySet<V extends @Nullable Object> extends IntMapView implements MutableIntSet, Serializable {

    private static final long serialVersionUID = 1L;

    private final EclipseIntObjectConcurrentHashMap<V> map;

    IntObjectMapKeySet(EclipseIntObjectConcurrentHashMap<V> map) {
        super(map.viewBacking());
        this.map = map;
    }

    @Override
    PrimitiveIterator.OfInt iterate() {
        return map.keyIterator();
    }

    @Override
    public boolean contains(int value) {
        return map.containsKey(value);
    }

    /**
     * Returns an iterator whose {@code remove} removes the entry of the key last returned by {@code next()},
     * atomically; it throws {@code IllegalStateException} before the first {@code next()} and on a second call after
     * one.
     */
    @Override
    public MutableIntIterator intIterator() {
        return new IntKeyIterator(map::removeKeyIfPresent, iterate());
    }

    @Override
    public boolean remove(int key) {
        return map.removeKeyIfPresent(key);
    }

    @Override
    public boolean removeIf(IntPredicate predicate) {
        return map.removeKeysIf(predicate);
    }

    /**
     * Removes the entry of every key of the source, one by one; each removal is atomic, the call is not.
     */
    @Override
    public boolean removeAll(IntIterable source) {
        boolean changed = false;
        final IntIterator keys = source.intIterator();
        while (keys.hasNext()) {
            changed |= map.removeKeyIfPresent(keys.next());
        }
        return changed;
    }

    /**
     * Returns a set that is a copy of the keys that the predicate accepts, not a view.
     */
    @Override
    public MutableIntSet select(IntPredicate predicate) {
        return IntTraversals.valuesMatching(iterate(), predicate, true, IntSets.mutable.empty());
    }

    /**
     * Returns a set that is a copy of the keys that the predicate rejects, not a view.
     */
    @Override
    public MutableIntSet reject(IntPredicate predicate) {
        return IntTraversals.valuesMatching(iterate(), predicate, false, IntSets.mutable.empty());
    }

    /**
     * Returns a set of the function's results for the keys, a copy and not a view.
     */
    @Override
    public <R> MutableSet<R> collect(IntToObjectFunction<? extends R> function) {
        final MutableSet<R> collected = Sets.mutable.withInitialCapacity(size());
        return IntTraversals.collectValues(iterate(), function, collected);
    }

    @Override
    public MutableIntSet with(int element) {
        throw new UnsupportedOperationException("Cannot call with() on " + getClass().getSimpleName());
    }

    @Override
    public MutableIntSet without(int element) {
        throw new UnsupportedOperationException("Cannot call without() on " + getClass().getSimpleName());
    }

    @Override
    public MutableIntSet withAll(IntIterable elements) {
        throw new UnsupportedOperationException("Cannot call withAll() on " + getClass().getSimpleName());
    }

    @Override
    public MutableIntSet withoutAll(IntIterable elements) {
        throw new UnsupportedOperationException("Cannot call withoutAll() on " + getClass().getSimpleName());
    }

    /**
     * Returns a live read-only view of this key set: reads show the keys of the map as they are, and every write
     * throws {@code UnsupportedOperationException}.
     */
    @Override
    public MutableIntSet asUnmodifiable() {
        return UnmodifiableIntSet.of(this);
    }

    /**
     * Returns Eclipse's synchronized wrapper over this set: it excludes only the callers of the wrapper, the writers
     * of the map itself are not excluded.
     */
    @Override
    public MutableIntSet asSynchronized() {
        return new SynchronizedIntSet(this);
    }

    /**
     * Returns an immutable copy of the keys.
     */
    @Override
    public ImmutableIntSet toImmutable() {
        return IntSets.immutable.withAll(this);
    }

    /**
     * Returns an immutable copy of the keys; the keys are copied, not shared with the map.
     */
    @Override
    public IntSet freeze() {
        return toImmutable();
    }

    /**
     * Returns the keys boxed, in a set that is a copy.
     */
    @Override
    public MutableSet<Integer> boxed() {
        return collect(Integer::valueOf);
    }

    /**
     * Returns every pair of a key of this set and an int of the other set, as a lazy iterable over a list that is a
     * copy, not a view.
     */
    @Override
    public LazyIterable<IntIntPair> cartesianProduct(IntSet set) {
        return IntTraversals.cartesianProduct(iterate(), set);
    }

    @Override
    public MutableIntSet newEmpty() {
        return IntSets.mutable.empty();
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        return other instanceof IntSet that && size() == that.size() && containsAll(that.toArray());
    }

    @Override
    public int hashCode() {
        return (int) sum();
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
