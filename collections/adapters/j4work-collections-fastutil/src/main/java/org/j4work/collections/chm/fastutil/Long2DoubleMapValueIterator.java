// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.doubles.DoubleIterator;

/**
 * The iterator over the values that {@code values()} of a {@link FastutilLong2DoubleConcurrentHashMap} returns: it
 * walks the entries, a key and the value that the key has at that moment, so a value is one the map held at some
 * moment, and it never throws {@code ConcurrentModificationException}. Its {@code remove()} removes the key of the
 * entry that {@code nextDouble()} returned last, whatever its value is by then, in one atomic call.
 *
 * <p>Kind: pair class. It reads a key of the key type and the value of that key, of the value type, and removes by
 * the key.
 */
class Long2DoubleMapValueIterator implements DoubleIterator {

    private final Long2DoubleMapCursor cursor;

    Long2DoubleMapValueIterator(FastutilLong2DoubleConcurrentHashMap map) {
        this.cursor = new Long2DoubleMapCursor(map);
    }

    @Override
    public boolean hasNext() {
        return cursor.hasNext();
    }

    @Override
    public double nextDouble() {
        cursor.moveNext();
        return cursor.value();
    }

    /**
     * Removes the entry last returned by {@code nextDouble()}, whatever its value is by then.
     *
     * @throws IllegalStateException if {@code nextDouble()} was not called, or {@code remove()} was already called
     *     since
     */
    @Override
    public void remove() {
        cursor.removeCurrent();
    }
}
