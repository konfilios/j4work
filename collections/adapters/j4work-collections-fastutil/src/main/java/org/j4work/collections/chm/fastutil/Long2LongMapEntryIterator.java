// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

/**
 * The iterator over the entries of a {@link FastutilLong2LongConcurrentHashMap} that its entry set returns: weakly
 * consistent, it shows entries the map held at some moment and never throws {@code ConcurrentModificationException}.
 * Each {@code next()} returns a new entry that stays valid after the iterator has moved on. {@code remove()} removes
 * the key of the entry last returned, whatever its value is by then, in one atomic call.
 *
 * <p>Kind: pair class. It walks entries of the key type and the value type.
 */
class Long2LongMapEntryIterator implements ObjectIterator<Long2LongMap.Entry> {

    private final FastutilLong2LongConcurrentHashMap map;

    private final Long2LongMapCursor cursor;

    Long2LongMapEntryIterator(FastutilLong2LongConcurrentHashMap map) {
        this.map = map;
        this.cursor = new Long2LongMapCursor(map);
    }

    @Override
    public boolean hasNext() {
        return cursor.hasNext();
    }

    @Override
    public Long2LongMap.Entry next() {
        cursor.moveNext();
        return new Long2LongMapEntry(map, cursor.key(), cursor.value());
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
