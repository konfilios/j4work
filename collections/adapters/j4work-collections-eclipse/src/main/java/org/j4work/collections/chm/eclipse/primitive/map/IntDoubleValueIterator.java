// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.Iterator;
import org.eclipse.collections.api.iterator.MutableDoubleIterator;
import org.eclipse.collections.api.tuple.primitive.IntDoublePair;

/**
 * The {@code MutableDoubleIterator} that {@code doubleIterator()} of an {@link EclipseIntDoubleConcurrentHashMap}
 * and of its {@code values()} return, as Eclipse's own iterator of {@code IntDoubleHashMap} removes: it walks the
 * entries, a key and the value that the key has at that moment, so a value is one the map held at some moment and a key
 * that was removed meanwhile is skipped. Its {@code remove} removes the entry, key and value, that {@code next()}
 * returned last, atomically: an entry that another thread removed or changed in the meantime stays or is gone, and is
 * not an error.
 *
 * <p>Kind: pair class. It reads a key of the key type and the value of that key, of the value type, and removes by
 * both.
 */
class IntDoubleValueIterator implements MutableDoubleIterator {

    private final EclipseIntDoubleConcurrentHashMap map;

    private final Iterator<IntDoublePair> entries;

    private boolean removable;

    private int lastKey;

    private double lastValue;

    IntDoubleValueIterator(EclipseIntDoubleConcurrentHashMap map) {
        this.map = map;
        this.entries = new IntDoubleEntryIterator(map);
    }

    @Override
    public boolean hasNext() {
        return entries.hasNext();
    }

    @Override
    public double next() {
        final IntDoublePair pair = entries.next();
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
