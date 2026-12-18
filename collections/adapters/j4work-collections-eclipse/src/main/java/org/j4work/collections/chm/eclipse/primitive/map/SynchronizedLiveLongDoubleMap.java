// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.eclipse.collections.api.factory.primitive.LongDoubleMaps;
import org.eclipse.collections.api.map.primitive.ImmutableLongDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;
import org.eclipse.collections.impl.map.mutable.primitive.SynchronizedLongDoubleMap;

/**
 * The synchronized wrapper that {@code asSynchronized()} of {@link EclipseLongDoubleConcurrentHashMap} returns:
 * Eclipse's own wrapper, which runs every call of the wrapper under one lock, with the two methods overridden that are
 * unsafe over a map that other threads write. The lock excludes only the callers of the wrapper; the writers of the map
 * itself are not excluded.
 *
 * <p>Kind: pair class. It wraps a map of both types.
 */
class SynchronizedLiveLongDoubleMap extends SynchronizedLongDoubleMap {

    private static final long serialVersionUID = 1L;

    SynchronizedLiveLongDoubleMap(MutableLongDoubleMap map) {
        super(map);
    }

    /**
     * Copies the entries into a private map first, through the locked traversal of this wrapper: Eclipse's factory
     * reads the size of the map it is given and then reads its entries, and a concurrent write of the map itself
     * between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableLongDoubleMap toImmutable() {
        return LongDoubleMaps.mutable.withAll(this).toImmutable();
    }

    /**
     * Returns the read-only wrapper of this package over this wrapper, so that its {@code toImmutable} copies first.
     */
    @Override
    public MutableLongDoubleMap asUnmodifiable() {
        return new UnmodifiableLiveLongDoubleMap(this);
    }
}
