// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator that {@code fastIterator()} of a sorted entry set returns: each call returns the same entry object,
 * reset to the key and value of the step.
 */
class Long2DoubleSortedMapFastEntryIterator implements ObjectBidirectionalIterator<Long2DoubleMap.Entry> {

    private final Long2DoubleSkipListMapWalk walk;

    private final Long2DoubleSortedMapEntry entry;

    Long2DoubleSortedMapFastEntryIterator(FastutilLong2DoubleConcurrentSkipListMap map,
            Long2DoubleSkipListMapWalk walk) {
        this.walk = walk;
        this.entry = new Long2DoubleSortedMapEntry(map, Long.MIN_VALUE, 0.0d);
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
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public Long2DoubleMap.Entry previous() {
        walk.movePrevious();
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
