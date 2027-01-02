// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import org.jspecify.annotations.Nullable;

/**
 * The iterator over the entries of a sorted map view, a facade of its walk: each call returns a new entry.
 *
 * @param <V> the value type of the map
 */
class Int2ObjectSortedMapEntryIterator<V extends @Nullable Object>
        implements ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> {

    private final FastutilInt2ObjectConcurrentSkipListMap<V> map;

    private final Int2ObjectSkipListMapWalk walk;

    Int2ObjectSortedMapEntryIterator(FastutilInt2ObjectConcurrentSkipListMap<V> map,
            Int2ObjectSkipListMapWalk walk) {
        this.map = map;
        this.walk = walk;
    }

    @Override
    public boolean hasNext() {
        return walk.hasNext();
    }

    @Override
    public boolean hasPrevious() {
        return walk.hasPrevious();
    }

    @Override
    public Int2ObjectMap.Entry<V> next() {
        walk.moveNext();
        return new Int2ObjectSortedMapEntry<>(map, walk.key(), walk.storedValue());
    }

    @Override
    public Int2ObjectMap.Entry<V> previous() {
        walk.movePrevious();
        return new Int2ObjectSortedMapEntry<>(map, walk.key(), walk.storedValue());
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
