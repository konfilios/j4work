// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;

/**
 * The iterator over the keys of a sorted map view, a facade of its walk.
 */
class Int2IntSortedMapKeyIterator implements IntBidirectionalIterator {

    private final Int2IntSkipListMapWalk walk;

    Int2IntSortedMapKeyIterator(Int2IntSkipListMapWalk walk) {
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
    public int nextInt() {
        walk.moveNext();
        return walk.key();
    }

    @Override
    public int previousInt() {
        walk.movePrevious();
        return walk.key();
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
