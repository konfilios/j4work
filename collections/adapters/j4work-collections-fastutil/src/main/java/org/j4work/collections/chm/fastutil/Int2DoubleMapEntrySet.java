// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterators;
import java.util.Map;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * The live entry set that {@code int2DoubleEntrySet()} of a {@link FastutilInt2DoubleConcurrentHashMap}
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
class Int2DoubleMapEntrySet extends AbstractObjectSet<Int2DoubleMap.Entry>
        implements Int2DoubleMap.FastEntrySet {

    private final FastutilInt2DoubleConcurrentHashMap map;

    Int2DoubleMapEntrySet(FastutilInt2DoubleConcurrentHashMap map) {
        this.map = map;
    }

    /**
     * Returns an iterator whose {@code next()} returns a new entry each time.
     */
    @Override
    public ObjectIterator<Int2DoubleMap.Entry> iterator() {
        return new Int2DoubleMapEntryIterator(map);
    }

    /**
     * Returns an iterator whose {@code next()} returns the same entry object each time, reset to the next key and
     * value; the entry is valid only until the next call.
     */
    @Override
    public ObjectIterator<Int2DoubleMap.Entry> fastIterator() {
        return new Int2DoubleMapFastEntryIterator(map);
    }

    /**
     * Passes every entry to the consumer, the same entry object each time, reset to the next key and value, as
     * {@code fastIterator()} does; the entry is valid only until the consumer returns.
     */
    @Override
    public void fastForEach(Consumer<? super Int2DoubleMap.Entry> consumer) {
        final ObjectIterator<Int2DoubleMap.Entry> entries = fastIterator();
        while (entries.hasNext()) {
            consumer.accept(entries.next());
        }
    }

    /**
     * Returns a spliterator over the entries that does not claim to know the size, because the size changes while other
     * threads write.
     */
    @Override
    public ObjectSpliterator<Int2DoubleMap.Entry> spliterator() {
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
        final Int2DoubleMapEntry entry = typedEntryOf(object);
        return entry != null && map.containsKeyWithValue(entry.getIntKey(), entry.getDoubleValue());
    }

    @Override
    public boolean remove(@Nullable Object object) {
        final Int2DoubleMapEntry entry = typedEntryOf(object);
        return entry != null && map.removeKeyIfValue(entry.getIntKey(), entry.getDoubleValue());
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
    private Int2DoubleMapEntry typedEntryOf(@Nullable Object object) {
        if (!(object instanceof Map.Entry<?, ?> entry)) {
            return null;
        }
        final Object key = entry.getKey();
        final Object value = entry.getValue();
        if (!(key instanceof Integer typedKey) || !(value instanceof Double typedValue)) {
            return null;
        }
        return new Int2DoubleMapEntry(map, typedKey, typedValue);
    }

    /**
     * Returns the sum of the hash codes of the entries, by one weakly consistent traversal; the version of the abstract
     * set counts the entries first and fails if the map shrinks meanwhile.
     */
    @Override
    public int hashCode() {
        int total = 0;
        final ObjectIterator<Int2DoubleMap.Entry> entries = fastIterator();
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
        final ObjectIterator<Int2DoubleMap.Entry> entries = fastIterator();
        while (entries.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(entries.next());
        }
        return text.append('}').toString();
    }
}
