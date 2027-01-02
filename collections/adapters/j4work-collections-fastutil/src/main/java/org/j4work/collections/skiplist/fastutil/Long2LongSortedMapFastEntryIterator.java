// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator that {@code fastIterator()} of a sorted entry set returns: each call returns the same entry object,
 * reset to the key and value of the step.
 */
class Long2LongSortedMapFastEntryIterator implements ObjectBidirectionalIterator<Long2LongMap.Entry> {

    private final Long2LongSkipListMapWalk walk;

    private final Long2LongSortedMapEntry entry;

    Long2LongSortedMapFastEntryIterator(FastutilLong2LongConcurrentSkipListMap map,
            Long2LongSkipListMapWalk walk) {
        this.walk = walk;
        this.entry = new Long2LongSortedMapEntry(map, Long.MIN_VALUE, 0L);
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
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public Long2LongMap.Entry previous() {
        walk.movePrevious();
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
