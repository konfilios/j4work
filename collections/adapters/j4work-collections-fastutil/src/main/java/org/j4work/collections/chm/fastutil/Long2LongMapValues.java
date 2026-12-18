// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.AbstractLongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSpliterator;
import it.unimi.dsi.fastutil.longs.LongSpliterators;
import java.util.Spliterator;

/**
 * The live collection of the values that {@code values()} of a {@link FastutilLong2LongConcurrentHashMap}
 * returns, backed by the map. {@code contains} scans the table, as {@code containsValue} does. {@code rem(value)}
 * removes one entry that has that value, in one atomic call that removes the entry only if its key still has the value,
 * and tries the next entry with the value if another thread changed that one first; {@code clear} is not atomic as a
 * whole. Its iterators are weakly consistent, never throw {@code ConcurrentModificationException}, and remove the key
 * of the entry last returned, whatever its value is by then; so are its {@code spliterator} and
 * {@code toString}, which reflect the map at some moment during the call and do not claim an exact size. {@code add}
 * throws {@code UnsupportedOperationException}, as it does for fastutil's own collection of values.
 *
 * <p>Kind: pair class. It works on the values only, but it removes by key and value, so it is built on the map, which
 * carries both types.
 */
class Long2LongMapValues extends AbstractLongCollection {

    private final FastutilLong2LongConcurrentHashMap map;

    Long2LongMapValues(FastutilLong2LongConcurrentHashMap map) {
        this.map = map;
    }

    @Override
    public LongIterator iterator() {
        return new Long2LongMapValueIterator(map);
    }

    /**
     * Returns a spliterator over the values that does not claim to know the size, because the size changes while other
     * threads write.
     */
    @Override
    public LongSpliterator spliterator() {
        return LongSpliterators.asSpliteratorUnknownSize(iterator(), Spliterator.NONNULL);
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
    public boolean contains(long value) {
        return map.containsValue(value);
    }

    /**
     * Removes one entry that has the value; returns whether it removed one. Each attempt is one atomic call that
     * removes the entry of a key only if the key still has the value, so a value that another thread changed in the
     * meantime is not removed.
     */
    @Override
    public boolean rem(long value) {
        final Long2LongMapCursor cursor = new Long2LongMapCursor(map);
        while (cursor.hasNext()) {
            cursor.moveNext();
            if (FastutilLong2LongConcurrentHashMap.sameValue(cursor.value(), value)
                    && map.removeKeyIfValue(cursor.key(), value)) {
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
        final LongIterator values = iterator();
        while (values.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(values.nextLong());
        }
        return text.append('}').toString();
    }
}
