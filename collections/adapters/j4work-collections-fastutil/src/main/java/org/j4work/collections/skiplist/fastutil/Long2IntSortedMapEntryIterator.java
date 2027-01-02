// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator over the entries of a sorted map view, a facade of its walk: each call returns a new entry.
 */
class Long2IntSortedMapEntryIterator implements ObjectBidirectionalIterator<Long2IntMap.Entry> {

    private final FastutilLong2IntConcurrentSkipListMap map;

    private final Long2IntSkipListMapWalk walk;

    Long2IntSortedMapEntryIterator(FastutilLong2IntConcurrentSkipListMap map,
            Long2IntSkipListMapWalk walk) {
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
    public Long2IntMap.Entry next() {
        walk.moveNext();
        return new Long2IntSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public Long2IntMap.Entry previous() {
        walk.movePrevious();
        return new Long2IntSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
