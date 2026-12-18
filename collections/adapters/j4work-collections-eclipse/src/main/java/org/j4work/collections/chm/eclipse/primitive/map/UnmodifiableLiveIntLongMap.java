// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.eclipse.collections.api.factory.primitive.IntLongMaps;
import org.eclipse.collections.api.map.primitive.ImmutableIntLongMap;
import org.eclipse.collections.api.map.primitive.MutableIntLongMap;
import org.eclipse.collections.impl.map.mutable.primitive.UnmodifiableIntLongMap;

/**
 * The read-only view that {@code asUnmodifiable()} of {@link EclipseIntLongConcurrentHashMap} returns: Eclipse's own
 * wrapper, which forwards every read to the map and throws on every write, with the two methods overridden that are
 * unsafe over a map that other threads write. Eclipse's wrappers were written for maps that one thread writes at a
 * time, and every other method of this one is a forwarding call or a throw, with no read that depends on an earlier
 * read of the map.
 *
 * <p>Kind: pair class. It wraps a map of both types.
 */
class UnmodifiableLiveIntLongMap extends UnmodifiableIntLongMap {

    private static final long serialVersionUID = 1L;

    UnmodifiableLiveIntLongMap(MutableIntLongMap map) {
        super(map);
    }

    /**
     * Copies the entries into a private map first: Eclipse's factory reads the size of the map it is given and then
     * reads its entries, and a concurrent write between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableIntLongMap toImmutable() {
        return IntLongMaps.mutable.withAll(this).toImmutable();
    }

    /**
     * Returns the synchronized wrapper of this package over this view, so that its {@code toImmutable} copies first.
     */
    @Override
    public MutableIntLongMap asSynchronized() {
        return new SynchronizedLiveIntLongMap(this);
    }
}
