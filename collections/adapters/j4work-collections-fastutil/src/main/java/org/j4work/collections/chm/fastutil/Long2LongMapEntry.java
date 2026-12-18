// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * An entry of a {@link FastutilLong2LongConcurrentHashMap} as its iterators and entry set return it: a snapshot of
 * a key and the value the key had when the entry was made. {@code setValue} writes the new value through to the map
 * with one {@code put} and returns the value this entry held before, which is not necessarily the value the map held
 * just before the write. The entry that {@code fastIterator()} returns is one object that the iterator resets for each
 * element, as fastutil documents.
 *
 * <p>{@code equals}, {@code hashCode} and {@code toString} are those of the entries of fastutil's open hash map: it
 * equals any {@code Map.Entry} with the same key and value, its hash code is the hash code of the key XOR that of the
 * value, and its text is {@code key=>value}.
 *
 * <p>Kind: pair class. It holds a key of the key type and a value of the value type.
 */
class Long2LongMapEntry implements Long2LongMap.Entry {

    private final FastutilLong2LongConcurrentHashMap map;

    private long key;

    private long value;

    Long2LongMapEntry(FastutilLong2LongConcurrentHashMap map, long key, long value) {
        this.map = map;
        this.key = key;
        this.value = value;
    }

    /**
     * Makes this entry the snapshot of another key and value; what {@code fastIterator()} does between two elements.
     */
    void reset(long newKey, long newValue) {
        key = newKey;
        value = newValue;
    }

    @Override
    public long getLongKey() {
        return key;
    }

    @Override
    public long getLongValue() {
        return value;
    }

    /**
     * Puts the new value for the key into the map, in one atomic call, and returns the value this entry held; the key
     * is entered again if it was removed from the map meanwhile.
     */
    @Override
    public long setValue(long newValue) {
        final long previous = value;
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
        if (!(otherKey instanceof Long typedKey) || !(otherValue instanceof Long typedValue)) {
            return false;
        }
        return key == typedKey && FastutilLong2LongConcurrentHashMap.sameValue(value, typedValue);
    }

    @Override
    public int hashCode() {
        return FastutilLong2LongConcurrentHashMap.entryHashCode(key, value);
    }

    @Override
    public String toString() {
        return key + "=>" + value;
    }
}
