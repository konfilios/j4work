// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.jspecify.annotations.Nullable;

/**
 * The iterator over the entries of a {@link FastutilLong2ObjectConcurrentHashMap} that its entry set returns: weakly
 * consistent, it shows entries the map held at some moment and never throws {@code ConcurrentModificationException}.
 * Each {@code next()} returns a new entry that stays valid after the iterator has moved on. {@code remove()} removes
 * the key of the entry last returned, whatever its value is by then, in one atomic call.
 *
 * <p>Kind: key class. It walks entries of the key type and the map's value type.
 *
 * @param <V> the value type of the map
 */
class Long2ObjectMapEntryIterator<V extends @Nullable Object> implements ObjectIterator<Long2ObjectMap.Entry<V>> {

    private final FastutilLong2ObjectConcurrentHashMap<V> map;

    private final Long2ObjectMapCursor cursor;

    Long2ObjectMapEntryIterator(FastutilLong2ObjectConcurrentHashMap<V> map) {
        this.map = map;
        this.cursor = new Long2ObjectMapCursor(map);
    }

    @Override
    public boolean hasNext() {
        return cursor.hasNext();
    }

    @Override
    public Long2ObjectMap.Entry<V> next() {
        cursor.moveNext();
        return new Long2ObjectMapEntry<>(map, cursor.key(), cursor.storedValue());
    }

    /**
     * Removes the key of the entry last returned by {@code next()}, whatever its value is by then, in one atomic call;
     * a value that another thread wrote meanwhile is removed with the key.
     *
     * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
     */
    @Override
    public void remove() {
        cursor.removeCurrent();
    }
}
