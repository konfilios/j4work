// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.AbstractLongSet;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSpliterator;
import it.unimi.dsi.fastutil.longs.LongSpliterators;
import java.util.Spliterator;

/**
 * The live key set that {@code keySet()} of a {@link FastutilLong2DoubleConcurrentHashMap} returns: a set of the keys
 * that is backed by the map. {@code contains} is one lock-free lookup, {@code remove} removes the entry of the key in
 * one atomic call, whatever its value is, and {@code clear} is not atomic as a whole. Its iterators are weakly
 * consistent, never throw {@code ConcurrentModificationException}, and remove the entry of the key last returned; so
 * are its {@code spliterator}, {@code hashCode} and {@code toString}, which reflect the map at some moment during the
 * call and do not claim an exact size. {@code add} throws {@code UnsupportedOperationException}, as it does for
 * fastutil's own key set.
 *
 * <p>Kind: pair class. It works on the keys only, but it is built on the map, which carries both types.
 */
class Long2DoubleMapKeySet extends AbstractLongSet {

    private final FastutilLong2DoubleConcurrentHashMap map;

    Long2DoubleMapKeySet(FastutilLong2DoubleConcurrentHashMap map) {
        this.map = map;
    }

    @Override
    public LongIterator iterator() {
        return new Long2DoubleMapKeyIterator(map);
    }

    /**
     * Returns a spliterator over the keys that does not claim to know the size, because the size changes while other
     * threads write.
     */
    @Override
    public LongSpliterator spliterator() {
        return LongSpliterators.asSpliteratorUnknownSize(iterator(), Spliterator.DISTINCT | Spliterator.NONNULL);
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
    public boolean contains(long key) {
        return map.containsKey(key);
    }

    @Override
    public boolean remove(long key) {
        return map.removeKeyIfPresent(key);
    }

    @Override
    public void clear() {
        map.clear();
    }

    /**
     * Returns the sum of the keys, by one weakly consistent traversal; the version of the abstract set counts the keys
     * first and fails if the map shrinks meanwhile.
     */
    @Override
    public int hashCode() {
        int total = 0;
        final LongIterator keys = iterator();
        while (keys.hasNext()) {
            total += Long.hashCode(keys.nextLong());
        }
        return total;
    }

    /**
     * Returns {@code {key, key}}, the format of fastutil's collections, by one weakly consistent traversal.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final LongIterator keys = iterator();
        while (keys.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(keys.nextLong());
        }
        return text.append('}').toString();
    }
}
