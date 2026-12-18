// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.PrimitiveIterator;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.iterator.MutableLongIterator;

/**
 * The {@code MutableLongIterator} that {@code longIterator()} of the key set returns: it walks the keys of the
 * weakly consistent iterator of the table, and its {@code remove} removes the entry of the key last returned by
 * {@code next()}, once per {@code next()}, as {@code java.util.Iterator} says.
 *
 * <p>Kind: element class. It depends on one primitive type only, and takes the removal of a key as a predicate of that
 * type, not the map; a map with long keys uses the rendering of the long type.
 */
class LongKeyIterator implements MutableLongIterator {

    private final LongPredicate removeKey;
    private final PrimitiveIterator.OfLong keys;
    private boolean removable;
    private long lastKey;

    /**
     * Creates an iterator over the keys whose {@code remove} calls {@code removeKey} with the key last returned; the
     * predicate removes the entry of the key from the map and answers whether it did.
     */
    LongKeyIterator(LongPredicate removeKey, PrimitiveIterator.OfLong keys) {
        this.removeKey = removeKey;
        this.keys = keys;
    }

    @Override
    public boolean hasNext() {
        return keys.hasNext();
    }

    @Override
    public long next() {
        lastKey = keys.nextLong();
        removable = true;
        return lastKey;
    }

    /**
     * Removes the entry of the key last returned by {@code next()}; the removal is atomic, and an entry that another
     * thread already removed is not an error.
     *
     * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
     */
    @Override
    public void remove() {
        if (!removable) {
            throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
        }
        removable = false;
        removeKey.accept(lastKey);
    }
}
