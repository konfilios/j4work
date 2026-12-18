// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.Iterator;
import org.eclipse.collections.api.tuple.primitive.IntObjectPair;
import org.jspecify.annotations.Nullable;

/**
 * The iterator over the values of an {@link EclipseIntObjectConcurrentHashMap} that {@code iterator()} of the map and
 * of its {@code values()} return, as Eclipse's own iterator of {@code IntObjectHashMap} removes: it walks the
 * entries, a key and the value that the key has at that moment, so a value is one the map held at some moment and a key
 * that was removed meanwhile is skipped. Its {@code remove} removes the entry, key and value, that {@code next()}
 * returned last, atomically: an entry that another thread removed or changed in the meantime stays or is gone, and is
 * not an error.
 *
 * <p>Kind: key class. It reads a key of the key type and removes by it.
 *
 * @param <V> the value type
 */
class IntObjectValueIterator<V extends @Nullable Object> implements Iterator<V> {

    private final EclipseIntObjectConcurrentHashMap<V> map;

    private final Iterator<IntObjectPair<V>> entries;

    private boolean removable;

    private int lastKey;

    @Nullable
    private V lastValue;

    IntObjectValueIterator(EclipseIntObjectConcurrentHashMap<V> map) {
        this.map = map;
        this.entries = new IntObjectEntryIterator<>(map);
    }

    @Override
    public boolean hasNext() {
        return entries.hasNext();
    }

    @Override
    public V next() {
        final IntObjectPair<V> pair = entries.next();
        final V value = pair.getTwo();
        lastKey = pair.getOne();
        lastValue = value;
        removable = true;
        return value;
    }

    /**
     * Removes the entry last returned by {@code next()}.
     *
     * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
     */
    @Override
    public void remove() {
        if (!removable) {
            throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
        }
        removable = false;
        map.removeKeyValue(lastKey, lastValue);
    }
}
