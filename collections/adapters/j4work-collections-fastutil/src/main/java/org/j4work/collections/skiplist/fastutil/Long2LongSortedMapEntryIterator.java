// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator over the entries of a sorted map view, a facade of its walk: each call returns a new entry.
 */
class Long2LongSortedMapEntryIterator implements ObjectBidirectionalIterator<Long2LongMap.Entry> {

    private final FastutilLong2LongConcurrentSkipListMap map;

    private final Long2LongSkipListMapWalk walk;

    Long2LongSortedMapEntryIterator(FastutilLong2LongConcurrentSkipListMap map,
            Long2LongSkipListMapWalk walk) {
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
    public Long2LongMap.Entry next() {
        walk.moveNext();
        return new Long2LongSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public Long2LongMap.Entry previous() {
        walk.movePrevious();
        return new Long2LongSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
