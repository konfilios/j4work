// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator over the entries of a sorted map view, a facade of its walk: each call returns a new entry.
 */
class Int2DoubleSortedMapEntryIterator implements ObjectBidirectionalIterator<Int2DoubleMap.Entry> {

    private final FastutilInt2DoubleConcurrentSkipListMap map;

    private final Int2DoubleSkipListMapWalk walk;

    Int2DoubleSortedMapEntryIterator(FastutilInt2DoubleConcurrentSkipListMap map,
            Int2DoubleSkipListMapWalk walk) {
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
    public Int2DoubleMap.Entry next() {
        walk.moveNext();
        return new Int2DoubleSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public Int2DoubleMap.Entry previous() {
        walk.movePrevious();
        return new Int2DoubleSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
