// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.eclipse.collections.api.factory.primitive.LongIntMaps;
import org.eclipse.collections.api.map.primitive.ImmutableLongIntMap;
import org.eclipse.collections.api.map.primitive.MutableLongIntMap;
import org.eclipse.collections.impl.map.mutable.primitive.SynchronizedLongIntMap;

/**
 * The synchronized wrapper that {@code asSynchronized()} of {@link EclipseLongIntConcurrentHashMap} returns:
 * Eclipse's own wrapper, which runs every call of the wrapper under one lock, with the two methods overridden that are
 * unsafe over a map that other threads write. The lock excludes only the callers of the wrapper; the writers of the map
 * itself are not excluded.
 *
 * <p>Kind: pair class. It wraps a map of both types.
 */
class SynchronizedLiveLongIntMap extends SynchronizedLongIntMap {

    private static final long serialVersionUID = 1L;

    SynchronizedLiveLongIntMap(MutableLongIntMap map) {
        super(map);
    }

    /**
     * Copies the entries into a private map first, through the locked traversal of this wrapper: Eclipse's factory
     * reads the size of the map it is given and then reads its entries, and a concurrent write of the map itself
     * between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableLongIntMap toImmutable() {
        return LongIntMaps.mutable.withAll(this).toImmutable();
    }

    /**
     * Returns the read-only wrapper of this package over this wrapper, so that its {@code toImmutable} copies first.
     */
    @Override
    public MutableLongIntMap asUnmodifiable() {
        return new UnmodifiableLiveLongIntMap(this);
    }
}
