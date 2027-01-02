// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;

/**
 * The iterator over the entries of a sorted map view, a facade of its walk: each call returns a new entry.
 */
class Int2IntSortedMapEntryIterator implements ObjectBidirectionalIterator<Int2IntMap.Entry> {

    private final FastutilInt2IntConcurrentSkipListMap map;

    private final Int2IntSkipListMapWalk walk;

    Int2IntSortedMapEntryIterator(FastutilInt2IntConcurrentSkipListMap map,
            Int2IntSkipListMapWalk walk) {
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
    public Int2IntMap.Entry next() {
        walk.moveNext();
        return new Int2IntSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public Int2IntMap.Entry previous() {
        walk.movePrevious();
        return new Int2IntSortedMapEntry(map, walk.key(), walk.value());
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
