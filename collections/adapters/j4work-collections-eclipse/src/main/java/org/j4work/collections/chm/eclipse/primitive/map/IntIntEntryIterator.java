// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import org.eclipse.collections.api.tuple.primitive.IntIntPair;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;
import org.jspecify.annotations.Nullable;

/**
 * A weakly consistent iterator over the entries of an {@link EclipseIntIntConcurrentHashMap}, as pairs: it walks
 * the keys of the map and reads the value of each key once, so a pair is an entry the map held at some moment, and a
 * key that was removed meanwhile is skipped. {@code remove} throws {@code UnsupportedOperationException}.
 *
 * <p>Kind: pair class. It reads a key of the key type and the value of that key, of the value type.
 */
class IntIntEntryIterator implements Iterator<IntIntPair> {

    private final EclipseIntIntConcurrentHashMap map;

    private final PrimitiveIterator.OfInt keys;

    @Nullable
    private IntIntPair following;

    IntIntEntryIterator(EclipseIntIntConcurrentHashMap map) {
        this.map = map;
        this.keys = map.keyIterator();
    }

    @Override
    public boolean hasNext() {
        return peek() != null;
    }

    @Override
    public IntIntPair next() {
        final IntIntPair pair = peek();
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
    private IntIntPair peek() {
        while (following == null && keys.hasNext()) {
            final int key = keys.nextInt();
            final OptionalInt value = map.valueOfKey(key);
            if (value.isPresent()) {
                following = PrimitiveTuples.pair(key, value.getAsInt());
            }
        }
        return following;
    }
}
