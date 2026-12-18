// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.LongIterator;

/**
 * The iterator over the values that {@code values()} of a {@link FastutilLong2LongConcurrentHashMap} returns: it
 * walks the entries, a key and the value that the key has at that moment, so a value is one the map held at some
 * moment, and it never throws {@code ConcurrentModificationException}. Its {@code remove()} removes the key of the
 * entry that {@code nextLong()} returned last, whatever its value is by then, in one atomic call.
 *
 * <p>Kind: pair class. It reads a key of the key type and the value of that key, of the value type, and removes by
 * the key.
 */
class Long2LongMapValueIterator implements LongIterator {

    private final Long2LongMapCursor cursor;

    Long2LongMapValueIterator(FastutilLong2LongConcurrentHashMap map) {
        this.cursor = new Long2LongMapCursor(map);
    }

    @Override
    public boolean hasNext() {
        return cursor.hasNext();
    }

    @Override
    public long nextLong() {
        cursor.moveNext();
        return cursor.value();
    }

    /**
     * Removes the entry last returned by {@code nextLong()}, whatever its value is by then.
     *
     * @throws IllegalStateException if {@code nextLong()} was not called, or {@code remove()} was already called
     *     since
     */
    @Override
    public void remove() {
        cursor.removeCurrent();
    }
}
