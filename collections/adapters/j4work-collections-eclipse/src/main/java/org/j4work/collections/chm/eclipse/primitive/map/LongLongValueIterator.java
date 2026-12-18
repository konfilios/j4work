// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.Iterator;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.tuple.primitive.LongLongPair;

/**
 * The {@code MutableLongIterator} that {@code longIterator()} of an {@link EclipseLongLongConcurrentHashMap}
 * and of its {@code values()} return, as Eclipse's own iterator of {@code LongLongHashMap} removes: it walks the
 * entries, a key and the value that the key has at that moment, so a value is one the map held at some moment and a key
 * that was removed meanwhile is skipped. Its {@code remove} removes the entry, key and value, that {@code next()}
 * returned last, atomically: an entry that another thread removed or changed in the meantime stays or is gone, and is
 * not an error.
 *
 * <p>Kind: pair class. It reads a key of the key type and the value of that key, of the value type, and removes by
 * both.
 */
class LongLongValueIterator implements MutableLongIterator {

    private final EclipseLongLongConcurrentHashMap map;

    private final Iterator<LongLongPair> entries;

    private boolean removable;

    private long lastKey;

    private long lastValue;

    LongLongValueIterator(EclipseLongLongConcurrentHashMap map) {
        this.map = map;
        this.entries = new LongLongEntryIterator(map);
    }

    @Override
    public boolean hasNext() {
        return entries.hasNext();
    }

    @Override
    public long next() {
        final LongLongPair pair = entries.next();
        lastKey = pair.getOne();
        lastValue = pair.getTwo();
        removable = true;
        return lastValue;
    }

    /**
     * Removes the entry last returned by {@code next()}, only if the key still has the value that {@code next()}
     * returned.
     *
     * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
     */
    @Override
    public void remove() {
        if (!removable) {
            throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
        }
        removable = false;
        map.removeKeyIfValue(lastKey, lastValue);
    }
}
