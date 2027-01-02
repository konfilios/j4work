// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.IntIterator;

/**
 * The iterator over the values of a sorted map view, in the order of the keys, a facade of its walk.
 */
class Long2IntSortedMapValueIterator implements IntIterator {

    private final Long2IntSkipListMapWalk walk;

    Long2IntSortedMapValueIterator(Long2IntSkipListMapWalk walk) {
        this.walk = walk;
    }

    @Override
    public boolean hasNext() {
        return walk.hasNext();
    }

    @Override
    public int nextInt() {
        walk.moveNext();
        return walk.value();
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
