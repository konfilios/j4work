// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import org.eclipse.collections.api.factory.primitive.LongObjectMaps;
import org.eclipse.collections.api.map.primitive.ImmutableLongObjectMap;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.impl.map.mutable.primitive.UnmodifiableLongObjectMap;
import org.jspecify.annotations.Nullable;

/**
 * The read-only view that {@code asUnmodifiable()} of {@link EclipseLongObjectConcurrentHashMap} returns: Eclipse's own
 * wrapper, which forwards every read to the map and throws on every write, with the two methods overridden that are
 * unsafe over a map that other threads write. Eclipse's wrappers were written for maps that one thread writes at a
 * time, and every other method of this one is a forwarding call or a throw, with no read that depends on an earlier
 * read of the map.
 *
 * <p>Kind: key class. It wraps a map of the key type with object values.
 *
 * @param <V> the value type of the map
 */
class UnmodifiableLiveLongObjectMap<V extends @Nullable Object> extends UnmodifiableLongObjectMap<V> {

    private static final long serialVersionUID = 1L;

    UnmodifiableLiveLongObjectMap(MutableLongObjectMap<V> map) {
        super(map);
    }

    /**
     * Copies the entries into a private map first: Eclipse's factory reads the size of the map it is given and then
     * reads its entries, and a concurrent write between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableLongObjectMap<V> toImmutable() {
        final MutableLongObjectMap<V> copy = LongObjectMaps.mutable.withAll(this);
        return copy.toImmutable();
    }

    /**
     * Returns the synchronized wrapper of this package over this view, so that its {@code toImmutable} copies first.
     */
    @Override
    public MutableLongObjectMap<V> asSynchronized() {
        return new SynchronizedLiveLongObjectMap<>(this);
    }
}
