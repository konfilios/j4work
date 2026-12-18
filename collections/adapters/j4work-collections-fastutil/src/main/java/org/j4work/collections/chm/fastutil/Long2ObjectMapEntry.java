// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * An entry of a {@link FastutilLong2ObjectConcurrentHashMap} as its iterators and entry set return it: a snapshot of
 * a key and the value the key had when the entry was made. {@code setValue} writes the new value through to the map
 * with one {@code put} and returns the value this entry held before, which is not necessarily the value the map held
 * just before the write. The entry that {@code fastIterator()} returns is one object that the iterator resets for each
 * element, as fastutil documents.
 *
 * <p>{@code equals}, {@code hashCode} and {@code toString} are those of the entries of fastutil's open hash map: it
 * equals any {@code Map.Entry} with the same key and an equal value, its hash code is the hash code of the key XOR that
 * of the value, where a null value counts as 0, and its text is {@code key=>value}.
 *
 * <p>Kind: key class. It holds a key of the key type and a value of the map's value type.
 *
 * @param <V> the value type of the map
 */
class Long2ObjectMapEntry<V extends @Nullable Object> implements Long2ObjectMap.Entry<V> {

    private final FastutilLong2ObjectConcurrentHashMap<V> map;

    private long key;

    // the value in the stored form of the table, in which a null value is the marker of the module
    private Object storedValue;

    Long2ObjectMapEntry(FastutilLong2ObjectConcurrentHashMap<V> map, long key, Object storedValue) {
        this.map = map;
        this.key = key;
        this.storedValue = storedValue;
    }

    /**
     * Makes this entry the snapshot of another key and value, the value in the stored form of the table; what
     * {@code fastIterator()} does between two elements.
     */
    void reset(long newKey, Object newStoredValue) {
        key = newKey;
        storedValue = newStoredValue;
    }

    @Override
    public long getLongKey() {
        return key;
    }

    @Override
    public V getValue() {
        return StoredNull.value(storedValue);
    }

    /**
     * Puts the new value for the key into the map, in one atomic call, and returns the value this entry held; the key
     * is entered again if it was removed from the map meanwhile.
     */
    @Override
    public V setValue(V newValue) {
        final Object previous = storedValue;
        map.put(key, newValue);
        storedValue = StoredNull.stored(newValue);
        return StoredNull.value(previous);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof Map.Entry<?, ?> entry)) {
            return false;
        }
        return entry.getKey() instanceof Long otherKey && key == otherKey
                && Objects.equals(getValue(), entry.getValue());
    }

    @Override
    public int hashCode() {
        return Long.hashCode(key) ^ storedValue.hashCode();
    }

    @Override
    public String toString() {
        return key + "=>" + getValue();
    }
}
