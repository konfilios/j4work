// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.objects.AbstractObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterators;
import org.jspecify.annotations.Nullable;

/**
 * The live collection of the values that {@code values()} of a {@link FastutilLong2ObjectConcurrentHashMap} returns,
 * backed by the map. {@code contains} scans the table, as {@code containsValue} does, and finds a null value.
 * {@code remove(value)} removes one entry that has an equal value, in one atomic call that removes the entry only if
 * its key still has the value, and tries the next entry with the value if another thread changed that one first;
 * {@code clear} is not atomic as a whole. Its iterators are weakly consistent, never throw
 * {@code ConcurrentModificationException}, and remove the key of the entry last returned, whatever its value is by
 * then; so are its {@code spliterator} and {@code toString}, which reflect the map at some moment during the call and
 * do not claim an exact size. {@code add} throws {@code UnsupportedOperationException}, as it does for fastutil's own
 * collection of values.
 *
 * <p>Kind: key class. It works on the values only, but it removes by key and value, so it is built on the map.
 *
 * @param <V> the value type of the map
 */
class Long2ObjectMapValues<V extends @Nullable Object> extends AbstractObjectCollection<V> {

    /**
     * The characteristics of the spliterator: none, as the elements may repeat, may be null and have no order.
     */
    private static final int NO_CHARACTERISTICS = 0;

    private final FastutilLong2ObjectConcurrentHashMap<V> map;

    Long2ObjectMapValues(FastutilLong2ObjectConcurrentHashMap<V> map) {
        this.map = map;
    }

    @Override
    public ObjectIterator<V> iterator() {
        return new Long2ObjectMapValueIterator<>(map);
    }

    /**
     * Returns a spliterator over the values that does not claim to know the size, because the size changes while other
     * threads write; a value may be null, so the elements are not declared non-null.
     */
    @Override
    public ObjectSpliterator<V> spliterator() {
        return ObjectSpliterators.asSpliteratorUnknownSize(iterator(), NO_CHARACTERISTICS);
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
    public boolean contains(@Nullable Object value) {
        return map.containsValue(value);
    }

    /**
     * Removes one entry that has a value equal to the given one; returns whether it removed one. Each attempt is one
     * atomic call that removes the entry of a key only if the key still has the value, so a value that another thread
     * changed in the meantime is not removed.
     */
    @Override
    public boolean remove(@Nullable Object value) {
        final Object stored = StoredNull.stored(value);
        final Long2ObjectMapCursor cursor = new Long2ObjectMapCursor(map);
        while (cursor.hasNext()) {
            cursor.moveNext();
            if (cursor.storedValue().equals(stored) && map.removeKeyIfStored(cursor.key(), cursor.storedValue())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void clear() {
        map.clear();
    }

    /**
     * Returns {@code {value, value}}, the format of fastutil's collections, by one weakly consistent traversal; the
     * version of the abstract collection counts the values first and fails if the map shrinks meanwhile.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final ObjectIterator<V> values = iterator();
        while (values.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            final Object value = values.next();
            text.append(value == this ? "(this collection)" : String.valueOf(value));
        }
        return text.append('}').toString();
    }
}
