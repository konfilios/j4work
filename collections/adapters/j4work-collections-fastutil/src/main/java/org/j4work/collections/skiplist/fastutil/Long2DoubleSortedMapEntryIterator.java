// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator over the entries of a sorted map view, a facade of its walk: each call returns a new entry.
 */
class Long2DoubleSortedMapEntryIterator implements ObjectBidirectionalIterator<Long2DoubleMap.Entry> {

    private final FastutilLong2DoubleConcurrentSkipListMap map;

    private final Long2DoubleSkipListMapWalk walk;

    Long2DoubleSortedMapEntryIterator(FastutilLong2DoubleConcurrentSkipListMap map,
            Long2DoubleSkipListMapWalk walk) {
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
    public Long2DoubleMap.Entry next() {
        walk.moveNext();
        return new Long2DoubleSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public Long2DoubleMap.Entry previous() {
        walk.movePrevious();
        return new Long2DoubleSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
