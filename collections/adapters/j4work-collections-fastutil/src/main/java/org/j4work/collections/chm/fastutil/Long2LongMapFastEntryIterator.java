// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

/**
 * The iterator that {@code fastIterator()} of the entry set of a {@link FastutilLong2LongConcurrentHashMap} returns:
 * as the one of {@link Long2LongMapEntryIterator}, but every {@code next()} returns the same entry object, reset to
 * the next key and value, as fastutil documents for its fast iterators. The entry is valid only until the next call of
 * {@code next()}.
 *
 * <p>Kind: pair class. It walks entries of the key type and the value type.
 */
class Long2LongMapFastEntryIterator implements ObjectIterator<Long2LongMap.Entry> {

    private final Long2LongMapCursor cursor;

    private final Long2LongMapEntry reusedEntry;

    Long2LongMapFastEntryIterator(FastutilLong2LongConcurrentHashMap map) {
        this.cursor = new Long2LongMapCursor(map);
        this.reusedEntry = new Long2LongMapEntry(map, 0, 0L);
    }

    @Override
    public boolean hasNext() {
        return cursor.hasNext();
    }

    @Override
    public Long2LongMap.Entry next() {
        cursor.moveNext();
        reusedEntry.reset(cursor.key(), cursor.value());
        return reusedEntry;
    }

    /**
     * Removes the key of the entry last returned by {@code next()}, whatever its value is by then, in one atomic call;
     * a value written through {@code setValue} of the reused entry since then is removed with the key.
     *
     * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
     */
    @Override
    public void remove() {
        cursor.removeCurrent();
    }
}
