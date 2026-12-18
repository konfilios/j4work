// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.jspecify.annotations.Nullable;

/**
 * The iterator over the values that {@code values()} of a {@link FastutilLong2ObjectConcurrentHashMap} returns: it
 * walks the entries, a key and the value that the key has at that moment, so a value is one the map held at some
 * moment, and it never throws {@code ConcurrentModificationException}. A null value is returned as null. Its
 * {@code remove()} removes the key of the entry that {@code next()} returned last, whatever its value is by then, in
 * one atomic call.
 *
 * <p>Kind: key class. It reads a key of the key type and the value of that key, and removes by the key.
 *
 * @param <V> the value type of the map
 */
class Long2ObjectMapValueIterator<V extends @Nullable Object> implements ObjectIterator<V> {

    private final Long2ObjectMapCursor cursor;

    Long2ObjectMapValueIterator(FastutilLong2ObjectConcurrentHashMap<V> map) {
        this.cursor = new Long2ObjectMapCursor(map);
    }

    @Override
    public boolean hasNext() {
        return cursor.hasNext();
    }

    @Override
    public V next() {
        cursor.moveNext();
        return StoredNull.value(cursor.storedValue());
    }

    /**
     * Removes the entry last returned by {@code next()}, whatever its value is by then.
     *
     * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
     */
    @Override
    public void remove() {
        cursor.removeCurrent();
    }
}
