// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import org.eclipse.collections.api.tuple.primitive.LongObjectPair;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;
import org.j4work.collections.chm.eclipse.internal.StoredNull;
import org.jspecify.annotations.Nullable;

/**
 * A weakly consistent iterator over the entries of an {@link EclipseLongObjectConcurrentHashMap}, as pairs: it walks
 * the keys of the map and reads the value of each key once, so a pair is an entry the map held at some moment, with a
 * null value as null, and a key that was removed meanwhile is skipped. {@code remove} throws
 * {@code UnsupportedOperationException}.
 *
 * <p>Kind: key class. It reads a key of the key type and the value of that key.
 *
 * @param <V> the value type
 */
class LongObjectEntryIterator<V extends @Nullable Object> implements Iterator<LongObjectPair<V>> {

    private final EclipseLongObjectConcurrentHashMap<V> map;

    private final PrimitiveIterator.OfLong keys;

    @Nullable
    private LongObjectPair<V> following;

    LongObjectEntryIterator(EclipseLongObjectConcurrentHashMap<V> map) {
        this.map = map;
        this.keys = map.keyIterator();
    }

    @Override
    public boolean hasNext() {
        return peek() != null;
    }

    @Override
    public LongObjectPair<V> next() {
        final LongObjectPair<V> pair = peek();
        if (pair == null) {
            throw new NoSuchElementException("The map has no more entries");
        }
        following = null;
        return pair;
    }

    /**
     * Returns the pair that {@code next()} returns, reading ahead if it is not read yet, or null at the end.
     */
    @Nullable
    private LongObjectPair<V> peek() {
        while (following == null && keys.hasNext()) {
            final long key = keys.nextLong();
            final Object stored = map.findStored(key);
            if (stored != null) {
                final V value = StoredNull.value(stored);
                following = PrimitiveTuples.pair(key, value);
            }
        }
        return following;
    }
}
