// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.jspecify.annotations.Nullable;

/**
 * The iterator that {@code fastIterator()} of the entry set of a {@link FastutilInt2ObjectConcurrentHashMap} returns:
 * as the one of {@link Int2ObjectMapEntryIterator}, but every {@code next()} returns the same entry object, reset to
 * the next key and value, as fastutil documents for its fast iterators. The entry is valid only until the next call of
 * {@code next()}.
 *
 * <p>Kind: key class. It walks entries of the key type and the map's value type.
 *
 * @param <V> the value type of the map
 */
class Int2ObjectMapFastEntryIterator<V extends @Nullable Object>
        implements ObjectIterator<Int2ObjectMap.Entry<V>> {

    private final Int2ObjectMapCursor cursor;

    private final Int2ObjectMapEntry<V> reusedEntry;

    Int2ObjectMapFastEntryIterator(FastutilInt2ObjectConcurrentHashMap<V> map) {
        this.cursor = new Int2ObjectMapCursor(map);
        this.reusedEntry = new Int2ObjectMapEntry<>(map, 0, StoredNull.stored(null));
    }

    @Override
    public boolean hasNext() {
        return cursor.hasNext();
    }

    @Override
    public Int2ObjectMap.Entry<V> next() {
        cursor.moveNext();
        reusedEntry.reset(cursor.key(), cursor.storedValue());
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
