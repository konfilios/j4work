// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * An entry of a {@link FastutilLong2DoubleConcurrentSkipListMap} as its iterators and entry set return it: a
 * snapshot of a key and the value the key had when the walk met it. {@code setValue} writes the new value through to
 * the map with one {@code put} and returns the value this entry held before, which is not necessarily the value the map
 * held just before the write. The entry that {@code fastIterator()} returns is one object that the iterator resets for
 * each element, as fastutil documents.
 *
 * <p>{@code equals}, {@code hashCode} and {@code toString} are those of the entries of this library's hash maps: it
 * equals any {@code Map.Entry} with the same key and value, its hash code is the hash code of the key XOR that of the
 * value, and its text is {@code key=>value}.
 */
class Long2DoubleSortedMapEntry implements Long2DoubleMap.Entry {

    private final FastutilLong2DoubleConcurrentSkipListMap map;

    private long key;

    private double value;

    Long2DoubleSortedMapEntry(FastutilLong2DoubleConcurrentSkipListMap map, long key, double value) {
        this.map = map;
        this.key = key;
        this.value = value;
    }

    /**
     * Makes this entry the snapshot of another key and value; what {@code fastIterator()} does between two elements.
     */
    void reset(long newKey, double newValue) {
        key = newKey;
        value = newValue;
    }

    @Override
    public long getLongKey() {
        return key;
    }

    @Override
    public double getDoubleValue() {
        return value;
    }

    /**
     * Puts the new value for the key into the map, in one atomic call, and returns the value this entry held; the key
     * is entered again if it was removed from the map meanwhile.
     */
    @Override
    public double setValue(double newValue) {
        final double previous = value;
        map.put(key, newValue);
        value = newValue;
        return previous;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof Map.Entry<?, ?> entry)) {
            return false;
        }
        final Object otherKey = entry.getKey();
        final Object otherValue = entry.getValue();
        if (!(otherKey instanceof Long typedKey) || !(otherValue instanceof Double typedValue)) {
            return false;
        }
        return key == typedKey && FastutilLong2DoubleConcurrentSkipListMap.sameValue(value, typedValue);
    }

    @Override
    public int hashCode() {
        return FastutilLong2DoubleConcurrentSkipListMap.entryHashCode(key, value);
    }

    @Override
    public String toString() {
        return key + "=>" + value;
    }
}
