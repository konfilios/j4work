// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;

/**
 * The iterator over the keys of a sorted map view, a facade of its walk.
 */
class Long2LongSortedMapKeyIterator implements LongBidirectionalIterator {

    private final Long2LongSkipListMapWalk walk;

    Long2LongSortedMapKeyIterator(Long2LongSkipListMapWalk walk) {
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
    public long nextLong() {
        walk.moveNext();
        return walk.key();
    }

    @Override
    public long previousLong() {
        walk.movePrevious();
        return walk.key();
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
