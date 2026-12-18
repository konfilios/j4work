// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.eclipse.collections.api.factory.primitive.IntObjectMaps;
import org.eclipse.collections.api.map.primitive.ImmutableIntObjectMap;
import org.eclipse.collections.api.map.primitive.MutableIntObjectMap;
import org.eclipse.collections.impl.map.mutable.primitive.UnmodifiableIntObjectMap;
import org.jspecify.annotations.Nullable;

/**
 * The read-only view that {@code asUnmodifiable()} of {@link EclipseIntObjectConcurrentHashMap} returns: Eclipse's own
 * wrapper, which forwards every read to the map and throws on every write, with the two methods overridden that are
 * unsafe over a map that other threads write. Eclipse's wrappers were written for maps that one thread writes at a
 * time, and every other method of this one is a forwarding call or a throw, with no read that depends on an earlier
 * read of the map.
 *
 * <p>Kind: key class. It wraps a map of the key type with object values.
 *
 * @param <V> the value type of the map
 */
class UnmodifiableLiveIntObjectMap<V extends @Nullable Object> extends UnmodifiableIntObjectMap<V> {

    private static final long serialVersionUID = 1L;

    UnmodifiableLiveIntObjectMap(MutableIntObjectMap<V> map) {
        super(map);
    }

    /**
     * Copies the entries into a private map first: Eclipse's factory reads the size of the map it is given and then
     * reads its entries, and a concurrent write between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableIntObjectMap<V> toImmutable() {
        final MutableIntObjectMap<V> copy = IntObjectMaps.mutable.withAll(this);
        return copy.toImmutable();
    }

    /**
     * Returns the synchronized wrapper of this package over this view, so that its {@code toImmutable} copies first.
     */
    @Override
    public MutableIntObjectMap<V> asSynchronized() {
        return new SynchronizedLiveIntObjectMap<>(this);
    }
}
