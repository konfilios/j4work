// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import java.util.NoSuchElementException;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;

/**
 * The weakly consistent walk over the entries of a {@link FastutilLong2DoubleConcurrentHashMap} that the iterators of
 * its views are made of. It walks the keys of the table and reads the value of each key once, so an entry it shows is
 * one that the map held at some moment, and a key that was removed meanwhile is skipped. It never throws
 * {@code ConcurrentModificationException}. {@link #removeCurrent()} removes the key of the entry last moved to,
 * whatever its value is by then, in one atomic call of the map, as the iterators of
 * {@code java.util.concurrent.ConcurrentHashMap} do.
 *
 * <p>Kind: pair class. It reads a key of the key type and the value of that key, of the value type, and removes by
 * the key.
 */
class Long2DoubleMapCursor {

    private final FastutilLong2DoubleConcurrentHashMap map;

    private final PrimitiveIterator.OfLong keys;

    private boolean peeked;

    private long peekedKey;

    private double peekedValue;

    private boolean removable;

    private long currentKey;

    private double currentValue;

    Long2DoubleMapCursor(FastutilLong2DoubleConcurrentHashMap map) {
        this.map = map;
        this.keys = map.keyIterator();
    }

    /**
     * Returns whether there is another entry, reading ahead to the next key that is still in the map.
     */
    boolean hasNext() {
        while (!peeked && keys.hasNext()) {
            final long key = keys.nextLong();
            final OptionalDouble value = map.valueOfKey(key);
            if (value.isPresent()) {
                peekedKey = key;
                peekedValue = value.getAsDouble();
                peeked = true;
            }
        }
        return peeked;
    }

    /**
     * Moves to the next entry; its key and value are then {@link #key()} and {@link #value()}.
     *
     * @throws NoSuchElementException if there is no further entry
     */
    void moveNext() {
        if (!hasNext()) {
            throw new NoSuchElementException("The map has no more entries");
        }
        peeked = false;
        currentKey = peekedKey;
        currentValue = peekedValue;
        removable = true;
    }

    long key() {
        return currentKey;
    }

    double value() {
        return currentValue;
    }

    /**
     * Removes the key of the entry last moved to, whatever its value is by then, in one atomic call of the map. A key
     * that another thread removed in the meantime is not an error, and a value that another thread wrote in the
     * meantime, or that was written through {@code setValue} of the entry, is removed with the key.
     *
     * @throws IllegalStateException if there was no {@code moveNext()} since the start or since the last removal
     */
    void removeCurrent() {
        if (!removable) {
            throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
        }
        removable = false;
        map.removeKeyIfPresent(currentKey);
    }
}
