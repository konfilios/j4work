// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.PrimitiveIterator;

/**
 * The iterator over the keys that {@code keySet()} of a {@link FastutilLong2DoubleConcurrentHashMap} returns: it
 * walks the weakly consistent key iterator of the table and never throws {@code ConcurrentModificationException}. Its
 * {@code remove()} removes the entry of the key last returned, whatever its value is by then, in one atomic call; it
 * does nothing if another thread removed the entry first.
 *
 * <p>Kind: pair class. It walks keys of the key type, but removes from the map, which carries both types.
 */
class Long2DoubleMapKeyIterator implements LongIterator {

    private final FastutilLong2DoubleConcurrentHashMap map;

    private final PrimitiveIterator.OfLong keys;

    private boolean removable;

    private long lastKey;

    Long2DoubleMapKeyIterator(FastutilLong2DoubleConcurrentHashMap map) {
        this.map = map;
        this.keys = map.keyIterator();
    }

    @Override
    public boolean hasNext() {
        return keys.hasNext();
    }

    @Override
    public long nextLong() {
        lastKey = keys.nextLong();
        removable = true;
        return lastKey;
    }

    /**
     * Removes the entry of the key last returned by {@code nextLong()}.
     *
     * @throws IllegalStateException if {@code nextLong()} was not called, or {@code remove()} was already called since
     */
    @Override
    public void remove() {
        if (!removable) {
            throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
        }
        removable = false;
        map.removeKeyIfPresent(lastKey);
    }
}
