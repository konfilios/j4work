// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterators;
import java.util.Map;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * The live entry set that {@code long2DoubleEntrySet()} of a {@link FastutilLong2DoubleConcurrentHashMap}
 * returns, backed by the map, in the form fastutil gives it: a set of entries that also offers {@code fastIterator()},
 * whose entry is one object that is reset for each element. {@code contains} is one lock-free lookup, and
 * {@code remove} removes the entry of the key only if the key still has the value, in one atomic call. Both take any
 * {@code Map.Entry}, and an entry whose key or value is null or of another type is not in the set. {@code clear} is not
 * atomic as a whole. Its iterators are weakly consistent, never throw {@code ConcurrentModificationException}, and
 * remove the key of the entry last returned, whatever its value is by then; so are its {@code spliterator},
 * {@code hashCode} and {@code toString}, which reflect the map at some moment during the call and do not claim an exact
 * size. {@code add} throws {@code UnsupportedOperationException}.
 *
 * <p>Kind: pair class. It works on entries of the key type and the value type.
 */
class Long2DoubleMapEntrySet extends AbstractObjectSet<Long2DoubleMap.Entry>
        implements Long2DoubleMap.FastEntrySet {

    private final FastutilLong2DoubleConcurrentHashMap map;

    Long2DoubleMapEntrySet(FastutilLong2DoubleConcurrentHashMap map) {
        this.map = map;
    }

    /**
     * Returns an iterator whose {@code next()} returns a new entry each time.
     */
    @Override
    public ObjectIterator<Long2DoubleMap.Entry> iterator() {
        return new Long2DoubleMapEntryIterator(map);
    }

    /**
     * Returns an iterator whose {@code next()} returns the same entry object each time, reset to the next key and
     * value; the entry is valid only until the next call.
     */
    @Override
    public ObjectIterator<Long2DoubleMap.Entry> fastIterator() {
        return new Long2DoubleMapFastEntryIterator(map);
    }

    /**
     * Passes every entry to the consumer, the same entry object each time, reset to the next key and value, as
     * {@code fastIterator()} does; the entry is valid only until the consumer returns.
     */
    @Override
    public void fastForEach(Consumer<? super Long2DoubleMap.Entry> consumer) {
        final ObjectIterator<Long2DoubleMap.Entry> entries = fastIterator();
        while (entries.hasNext()) {
            consumer.accept(entries.next());
        }
    }

    /**
     * Returns a spliterator over the entries that does not claim to know the size, because the size changes while other
     * threads write.
     */
    @Override
    public ObjectSpliterator<Long2DoubleMap.Entry> spliterator() {
        return ObjectSpliterators.asSpliteratorUnknownSize(iterator(), Spliterator.DISTINCT | Spliterator.NONNULL);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public boolean contains(@Nullable Object object) {
        final Long2DoubleMapEntry entry = typedEntryOf(object);
        return entry != null && map.containsKeyWithValue(entry.getLongKey(), entry.getDoubleValue());
    }

    @Override
    public boolean remove(@Nullable Object object) {
        final Long2DoubleMapEntry entry = typedEntryOf(object);
        return entry != null && map.removeKeyIfValue(entry.getLongKey(), entry.getDoubleValue());
    }

    @Override
    public void clear() {
        map.clear();
    }

    /**
     * Returns a snapshot of the object if it is a {@code Map.Entry} whose key and value are of the boxed types, null
     * otherwise.
     */
    @Nullable
    private Long2DoubleMapEntry typedEntryOf(@Nullable Object object) {
        if (!(object instanceof Map.Entry<?, ?> entry)) {
            return null;
        }
        final Object key = entry.getKey();
        final Object value = entry.getValue();
        if (!(key instanceof Long typedKey) || !(value instanceof Double typedValue)) {
            return null;
        }
        return new Long2DoubleMapEntry(map, typedKey, typedValue);
    }

    /**
     * Returns the sum of the hash codes of the entries, by one weakly consistent traversal; the version of the abstract
     * set counts the entries first and fails if the map shrinks meanwhile.
     */
    @Override
    public int hashCode() {
        int total = 0;
        final ObjectIterator<Long2DoubleMap.Entry> entries = fastIterator();
        while (entries.hasNext()) {
            total += entries.next().hashCode();
        }
        return total;
    }

    /**
     * Returns {@code {key=>value, key=>value}}, by one weakly consistent traversal.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final ObjectIterator<Long2DoubleMap.Entry> entries = fastIterator();
        while (entries.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(entries.next());
        }
        return text.append('}').toString();
    }
}
