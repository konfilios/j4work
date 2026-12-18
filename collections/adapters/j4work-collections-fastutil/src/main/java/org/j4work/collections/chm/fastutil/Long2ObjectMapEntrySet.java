// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterators;
import java.util.Map;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * The live entry set that {@code long2ObjectEntrySet()} of a {@link FastutilLong2ObjectConcurrentHashMap} returns,
 * backed by the map, in the form fastutil gives it: a set of entries that also offers {@code fastIterator()}, whose
 * entry is one object that is reset for each element. {@code contains} is one lock-free lookup, and {@code remove}
 * removes the entry of the key only if the key still has an equal value, in one atomic call. Both take any
 * {@code Map.Entry}; an entry whose key is null or not a {@code Long} is not in the set, and an entry whose value is
 * null is in it if the key has a null value. {@code clear} is not atomic as a whole. Its iterators are weakly
 * consistent, never throw {@code ConcurrentModificationException}, and remove the key of the entry last returned,
 * whatever its value is by then; so are its {@code spliterator}, {@code hashCode} and {@code toString}, which reflect
 * the map at some moment during the call and do not claim an exact size. {@code add} throws
 * {@code UnsupportedOperationException}.
 *
 * <p>Kind: key class. It works on entries of the key type and the map's value type.
 *
 * @param <V> the value type of the map
 */
class Long2ObjectMapEntrySet<V extends @Nullable Object> extends AbstractObjectSet<Long2ObjectMap.Entry<V>>
        implements Long2ObjectMap.FastEntrySet<V> {

    private final FastutilLong2ObjectConcurrentHashMap<V> map;

    Long2ObjectMapEntrySet(FastutilLong2ObjectConcurrentHashMap<V> map) {
        this.map = map;
    }

    /**
     * Returns an iterator whose {@code next()} returns a new entry each time.
     */
    @Override
    public ObjectIterator<Long2ObjectMap.Entry<V>> iterator() {
        return new Long2ObjectMapEntryIterator<>(map);
    }

    /**
     * Returns an iterator whose {@code next()} returns the same entry object each time, reset to the next key and
     * value; the entry is valid only until the next call.
     */
    @Override
    public ObjectIterator<Long2ObjectMap.Entry<V>> fastIterator() {
        return new Long2ObjectMapFastEntryIterator<>(map);
    }

    /**
     * Passes every entry to the consumer, the same entry object each time, reset to the next key and value, as
     * {@code fastIterator()} does; the entry is valid only until the consumer returns.
     */
    @Override
    public void fastForEach(Consumer<? super Long2ObjectMap.Entry<V>> consumer) {
        final ObjectIterator<Long2ObjectMap.Entry<V>> entries = fastIterator();
        while (entries.hasNext()) {
            consumer.accept(entries.next());
        }
    }

    /**
     * Returns a spliterator over the entries that does not claim to know the size, because the size changes while other
     * threads write.
     */
    @Override
    public ObjectSpliterator<Long2ObjectMap.Entry<V>> spliterator() {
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
        if (!(object instanceof Map.Entry<?, ?> entry) || !(entry.getKey() instanceof Long key)) {
            return false;
        }
        return map.containsKeyWithStored(key, StoredNull.stored(entry.getValue()));
    }

    @Override
    public boolean remove(@Nullable Object object) {
        if (!(object instanceof Map.Entry<?, ?> entry) || !(entry.getKey() instanceof Long key)) {
            return false;
        }
        return map.removeKeyIfStored(key, StoredNull.stored(entry.getValue()));
    }

    @Override
    public void clear() {
        map.clear();
    }

    /**
     * Returns the sum of the hash codes of the entries, by one weakly consistent traversal; the version of the abstract
     * set counts the entries first and fails if the map shrinks meanwhile.
     */
    @Override
    public int hashCode() {
        int total = 0;
        final ObjectIterator<Long2ObjectMap.Entry<V>> entries = fastIterator();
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
        final ObjectIterator<Long2ObjectMap.Entry<V>> entries = fastIterator();
        while (entries.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(entries.next());
        }
        return text.append('}').toString();
    }
}
