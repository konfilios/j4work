// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

/**
 * The iterator over the entries of a {@link FastutilInt2IntConcurrentHashMap} that its entry set returns: weakly
 * consistent, it shows entries the map held at some moment and never throws {@code ConcurrentModificationException}.
 * Each {@code next()} returns a new entry that stays valid after the iterator has moved on. {@code remove()} removes
 * the key of the entry last returned, whatever its value is by then, in one atomic call.
 *
 * <p>Kind: pair class. It walks entries of the key type and the value type.
 */
class Int2IntMapEntryIterator implements ObjectIterator<Int2IntMap.Entry> {

    private final FastutilInt2IntConcurrentHashMap map;

    private final Int2IntMapCursor cursor;

    Int2IntMapEntryIterator(FastutilInt2IntConcurrentHashMap map) {
        this.map = map;
        this.cursor = new Int2IntMapCursor(map);
    }

    @Override
    public boolean hasNext() {
        return cursor.hasNext();
    }

    @Override
    public Int2IntMap.Entry next() {
        cursor.moveNext();
        return new Int2IntMapEntry(map, cursor.key(), cursor.value());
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
