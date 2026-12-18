// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.eclipse.collections.api.factory.primitive.IntIntMaps;
import org.eclipse.collections.api.map.primitive.ImmutableIntIntMap;
import org.eclipse.collections.api.map.primitive.MutableIntIntMap;
import org.eclipse.collections.impl.map.mutable.primitive.UnmodifiableIntIntMap;

/**
 * The read-only view that {@code asUnmodifiable()} of {@link EclipseIntIntConcurrentHashMap} returns: Eclipse's own
 * wrapper, which forwards every read to the map and throws on every write, with the two methods overridden that are
 * unsafe over a map that other threads write. Eclipse's wrappers were written for maps that one thread writes at a
 * time, and every other method of this one is a forwarding call or a throw, with no read that depends on an earlier
 * read of the map.
 *
 * <p>Kind: pair class. It wraps a map of both types.
 */
class UnmodifiableLiveIntIntMap extends UnmodifiableIntIntMap {

    private static final long serialVersionUID = 1L;

    UnmodifiableLiveIntIntMap(MutableIntIntMap map) {
        super(map);
    }

    /**
     * Copies the entries into a private map first: Eclipse's factory reads the size of the map it is given and then
     * reads its entries, and a concurrent write between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableIntIntMap toImmutable() {
        return IntIntMaps.mutable.withAll(this).toImmutable();
    }

    /**
     * Returns the synchronized wrapper of this package over this view, so that its {@code toImmutable} copies first.
     */
    @Override
    public MutableIntIntMap asSynchronized() {
        return new SynchronizedLiveIntIntMap(this);
    }
}
