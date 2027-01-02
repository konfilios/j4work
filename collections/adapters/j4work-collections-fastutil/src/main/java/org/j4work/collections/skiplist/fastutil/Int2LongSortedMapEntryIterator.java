// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator over the entries of a sorted map view, a facade of its walk: each call returns a new entry.
 */
class Int2LongSortedMapEntryIterator implements ObjectBidirectionalIterator<Int2LongMap.Entry> {

    private final FastutilInt2LongConcurrentSkipListMap map;

    private final Int2LongSkipListMapWalk walk;

    Int2LongSortedMapEntryIterator(FastutilInt2LongConcurrentSkipListMap map,
            Int2LongSkipListMapWalk walk) {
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
    public Int2LongMap.Entry next() {
        walk.moveNext();
        return new Int2LongSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public Int2LongMap.Entry previous() {
        walk.movePrevious();
        return new Int2LongSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
