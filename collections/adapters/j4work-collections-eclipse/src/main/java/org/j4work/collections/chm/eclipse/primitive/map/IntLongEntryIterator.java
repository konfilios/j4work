// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import org.eclipse.collections.api.tuple.primitive.IntLongPair;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;
import org.jspecify.annotations.Nullable;

/**
 * A weakly consistent iterator over the entries of an {@link EclipseIntLongConcurrentHashMap}, as pairs: it walks
 * the keys of the map and reads the value of each key once, so a pair is an entry the map held at some moment, and a
 * key that was removed meanwhile is skipped. {@code remove} throws {@code UnsupportedOperationException}.
 *
 * <p>Kind: pair class. It reads a key of the key type and the value of that key, of the value type.
 */
class IntLongEntryIterator implements Iterator<IntLongPair> {

    private final EclipseIntLongConcurrentHashMap map;

    private final PrimitiveIterator.OfInt keys;

    @Nullable
    private IntLongPair following;

    IntLongEntryIterator(EclipseIntLongConcurrentHashMap map) {
        this.map = map;
        this.keys = map.keyIterator();
    }

    @Override
    public boolean hasNext() {
        return peek() != null;
    }

    @Override
    public IntLongPair next() {
        final IntLongPair pair = peek();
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
    private IntLongPair peek() {
        while (following == null && keys.hasNext()) {
            final int key = keys.nextInt();
            final OptionalLong value = map.valueOfKey(key);
            if (value.isPresent()) {
                following = PrimitiveTuples.pair(key, value.getAsLong());
            }
        }
        return following;
    }
}
