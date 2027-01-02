// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.AbstractLongSortedSet;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import it.unimi.dsi.fastutil.longs.LongSpliterator;
import it.unimi.dsi.fastutil.longs.LongSpliterators;
import java.util.ArrayList;
import java.util.Spliterator;
import org.jspecify.annotations.Nullable;

/**
 * The live set of the keys of a sorted map, of the whole map or of a range of it, in ascending order. It reads and
 * writes through its view of the map: {@code remove} removes the entry of the key, {@code add} is not supported, and
 * {@code removeFirst} and {@code removeLast} are one atomic poll of the map within the range. Its iterators and its
 * traversals are weakly consistent; {@code size()} of a range walks it.
 */
class Long2ObjectSortedMapKeySet extends AbstractLongSortedSet implements RemovableEnds<Long> {

    private final Long2ObjectSortedMapView<?> view;

    Long2ObjectSortedMapKeySet(Long2ObjectSortedMapView<?> view) {
        super();
        this.view = view;
    }

    @Override
    public boolean contains(long key) {
        return view.containsKey(key);
    }

    @Override
    public boolean remove(long key) {
        return view.removeKeyIfPresent(key);
    }

    @Override
    public int size() {
        return view.size();
    }

    @Override
    public boolean isEmpty() {
        return view.isEmpty();
    }

    @Override
    public void clear() {
        view.clear();
    }

    @Override
    @Nullable
    public LongComparator comparator() {
        return null;
    }

    @Override
    public long firstLong() {
        return view.firstLongKey();
    }

    @Override
    public long lastLong() {
        return view.lastLongKey();
    }

    @Override
    public Long removeFirst() {
        return Long.valueOf(view.removeFirstEntry().getLongKey());
    }

    @Override
    public Long removeLast() {
        return Long.valueOf(view.removeLastEntry().getLongKey());
    }

    @Override
    public LongSortedSet subSet(long fromKey, long toKey) {
        return view.subMap(fromKey, toKey).keySet();
    }

    @Override
    public LongSortedSet headSet(long toKey) {
        return view.headMap(toKey).keySet();
    }

    @Override
    public LongSortedSet tailSet(long fromKey) {
        return view.tailMap(fromKey).keySet();
    }

    @Override
    public LongBidirectionalIterator iterator() {
        return view.keyIterator();
    }

    @Override
    public LongBidirectionalIterator iterator(long fromKey) {
        return view.keyIteratorAfter(fromKey);
    }

    @Override
    public LongSpliterator spliterator() {
        return LongSpliterators.asSpliteratorFromSortedUnknownSize(
                iterator(), Spliterator.DISTINCT | Spliterator.NONNULL, null);
    }

    // The methods below replace those that fastutil builds from size() followed by that many steps of an iterator,
    // which fail or pad with zeros when the set shrinks meanwhile.

    @Override
    public long[] toLongArray() {
        return new LongArrayList(iterator()).toLongArray();
    }

    @Override
    public long[] toArray(long[] target) {
        final long[] found = toLongArray();
        if (target == null || target.length < found.length) {
            return found;
        }
        System.arraycopy(found, 0, target, 0, found.length);
        return target;
    }

    @Override
    public Object[] toArray() {
        return new ArrayList<>(new LongArrayList(iterator())).toArray();
    }

    @Override
    public <T> T[] toArray(T[] target) {
        return new ArrayList<>(new LongArrayList(iterator())).toArray(target);
    }

    @Override
    public int hashCode() {
        int total = 0;
        final LongBidirectionalIterator keys = iterator();
        while (keys.hasNext()) {
            total += Long.hashCode(keys.nextLong());
        }
        return total;
    }

    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final LongBidirectionalIterator keys = iterator();
        while (keys.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(keys.nextLong());
        }
        return text.append('}').toString();
    }
}
