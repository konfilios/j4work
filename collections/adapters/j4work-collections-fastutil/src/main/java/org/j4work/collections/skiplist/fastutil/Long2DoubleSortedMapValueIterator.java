// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.doubles.DoubleIterator;

/**
 * The iterator over the values of a sorted map view, in the order of the keys, a facade of its walk.
 */
class Long2DoubleSortedMapValueIterator implements DoubleIterator {

    private final Long2DoubleSkipListMapWalk walk;

    Long2DoubleSortedMapValueIterator(Long2DoubleSkipListMapWalk walk) {
        this.walk = walk;
    }

    @Override
    public boolean hasNext() {
        return walk.hasNext();
    }

    @Override
    public double nextDouble() {
        walk.moveNext();
        return walk.value();
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
