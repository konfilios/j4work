// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator that {@code fastIterator()} of a sorted entry set returns: each call returns the same entry object,
 * reset to the key and value of the step.
 */
class Int2LongSortedMapFastEntryIterator implements ObjectBidirectionalIterator<Int2LongMap.Entry> {

    private final Int2LongSkipListMapWalk walk;

    private final Int2LongSortedMapEntry entry;

    Int2LongSortedMapFastEntryIterator(FastutilInt2LongConcurrentSkipListMap map,
            Int2LongSkipListMapWalk walk) {
        this.walk = walk;
        this.entry = new Int2LongSortedMapEntry(map, Integer.MIN_VALUE, 0L);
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
    public Int2LongMap.Entry next() {
        walk.moveNext();
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public Int2LongMap.Entry previous() {
        walk.movePrevious();
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
