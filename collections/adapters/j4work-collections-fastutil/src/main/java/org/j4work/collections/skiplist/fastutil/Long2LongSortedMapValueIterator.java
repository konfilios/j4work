// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.LongIterator;

/**
 * The iterator over the values of a sorted map view, in the order of the keys, a facade of its walk.
 */
class Long2LongSortedMapValueIterator implements LongIterator {

    private final Long2LongSkipListMapWalk walk;

    Long2LongSortedMapValueIterator(Long2LongSkipListMapWalk walk) {
        this.walk = walk;
    }

    @Override
    public boolean hasNext() {
        return walk.hasNext();
    }

    @Override
    public long nextLong() {
        walk.moveNext();
        return walk.value();
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
