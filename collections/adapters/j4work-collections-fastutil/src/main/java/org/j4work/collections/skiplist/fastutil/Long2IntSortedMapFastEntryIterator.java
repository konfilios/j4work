// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator that {@code fastIterator()} of a sorted entry set returns: each call returns the same entry object,
 * reset to the key and value of the step.
 */
class Long2IntSortedMapFastEntryIterator implements ObjectBidirectionalIterator<Long2IntMap.Entry> {

    private final Long2IntSkipListMapWalk walk;

    private final Long2IntSortedMapEntry entry;

    Long2IntSortedMapFastEntryIterator(FastutilLong2IntConcurrentSkipListMap map,
            Long2IntSkipListMapWalk walk) {
        this.walk = walk;
        this.entry = new Long2IntSortedMapEntry(map, Long.MIN_VALUE, 0);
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
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public Long2IntMap.Entry previous() {
        walk.movePrevious();
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
