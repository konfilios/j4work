// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator that {@code fastIterator()} of a sorted entry set returns: each call returns the same entry object,
 * reset to the key and value of the step.
 */
class Int2IntSortedMapFastEntryIterator implements ObjectBidirectionalIterator<Int2IntMap.Entry> {

    private final Int2IntSkipListMapWalk walk;

    private final Int2IntSortedMapEntry entry;

    Int2IntSortedMapFastEntryIterator(FastutilInt2IntConcurrentSkipListMap map,
            Int2IntSkipListMapWalk walk) {
        this.walk = walk;
        this.entry = new Int2IntSortedMapEntry(map, Integer.MIN_VALUE, 0);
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
    public Int2IntMap.Entry next() {
        walk.moveNext();
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public Int2IntMap.Entry previous() {
        walk.movePrevious();
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
