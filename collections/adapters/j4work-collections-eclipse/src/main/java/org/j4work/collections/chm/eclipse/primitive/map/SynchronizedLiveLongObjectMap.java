// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.eclipse.collections.api.factory.primitive.LongObjectMaps;
import org.eclipse.collections.api.map.primitive.ImmutableLongObjectMap;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.impl.map.mutable.primitive.SynchronizedLongObjectMap;
import org.jspecify.annotations.Nullable;

/**
 * The synchronized wrapper that {@code asSynchronized()} of {@link EclipseLongObjectConcurrentHashMap} returns:
 * Eclipse's own wrapper, which runs every call of the wrapper under one lock, with the two methods overridden that are
 * unsafe over a map that other threads write. The lock excludes only the callers of the wrapper; the writers of the map
 * itself are not excluded.
 *
 * <p>Kind: key class. It wraps a map of the key type with object values.
 *
 * @param <V> the value type of the map
 */
class SynchronizedLiveLongObjectMap<V extends @Nullable Object> extends SynchronizedLongObjectMap<V> {

    private static final long serialVersionUID = 1L;

    SynchronizedLiveLongObjectMap(MutableLongObjectMap<V> map) {
        super(map);
    }

    /**
     * Copies the entries into a private map first, through the locked traversal of this wrapper: Eclipse's factory
     * reads the size of the map it is given and then reads its entries, and a concurrent write of the map itself
     * between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableLongObjectMap<V> toImmutable() {
        final MutableLongObjectMap<V> copy = LongObjectMaps.mutable.withAll(this);
        return copy.toImmutable();
    }

    /**
     * Returns the read-only wrapper of this package over this wrapper, so that its {@code toImmutable} copies first.
     */
    @Override
    public MutableLongObjectMap<V> asUnmodifiable() {
        return new UnmodifiableLiveLongObjectMap<>(this);
    }
}
