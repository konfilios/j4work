// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator that {@code fastIterator()} of a sorted entry set returns: each call returns the same entry object,
 * reset to the key and value of the step.
 */
class Int2DoubleSortedMapFastEntryIterator implements ObjectBidirectionalIterator<Int2DoubleMap.Entry> {

    private final Int2DoubleSkipListMapWalk walk;

    private final Int2DoubleSortedMapEntry entry;

    Int2DoubleSortedMapFastEntryIterator(FastutilInt2DoubleConcurrentSkipListMap map,
            Int2DoubleSkipListMapWalk walk) {
        this.walk = walk;
        this.entry = new Int2DoubleSortedMapEntry(map, Integer.MIN_VALUE, 0.0d);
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
    public Int2DoubleMap.Entry next() {
        walk.moveNext();
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public Int2DoubleMap.Entry previous() {
        walk.movePrevious();
        entry.reset(walk.key(), walk.value());
        return entry;
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
