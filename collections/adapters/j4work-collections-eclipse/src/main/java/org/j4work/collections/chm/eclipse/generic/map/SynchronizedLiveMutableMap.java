package org.j4work.collections.chm.eclipse.generic.map;

import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.impl.map.mutable.SynchronizedMutableMap;

/**
 * The synchronized wrapper that {@code asSynchronized()} of {@link EclipseObjectObjectConcurrentHashMap} returns:
 * Eclipse's own wrapper, which runs every call of the wrapper under one lock, with the two methods overridden that are
 * unsafe over a map that other threads write. The lock excludes only the callers of the wrapper; the writers of the map
 * itself are not excluded.
 */
class SynchronizedLiveMutableMap<K, V> extends SynchronizedMutableMap<K, V> {

    private static final long serialVersionUID = 1L;

    SynchronizedLiveMutableMap(MutableMap<K, V> map) {
        super(map);
    }

    /**
     * Copies the entries into a private map first, through the locked traversal of this wrapper: Eclipse's factory
     * reads the size of the map it is given and then its entries, and a concurrent write of the map itself between the
     * two makes it throw.
     */
    @Override
    public ImmutableMap<K, V> toImmutable() {
        final MutableMap<K, V> copy = Maps.mutable.withInitialCapacity(size());
        forEachKeyValue(copy::put);
        return copy.toImmutable();
    }

    /**
     * Returns the read-only wrapper of this package over this wrapper, so that its {@code toImmutable} copies first.
     */
    @Override
    public MutableMap<K, V> asUnmodifiable() {
        return new UnmodifiableLiveMutableMap<>(this);
    }
}
