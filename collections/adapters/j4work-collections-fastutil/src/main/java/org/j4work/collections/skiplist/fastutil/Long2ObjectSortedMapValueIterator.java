// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.jspecify.annotations.Nullable;

/**
 * The iterator over the values of a sorted map view, in the order of the keys, a facade of its walk.
 *
 * @param <V> the value type of the map
 */
class Long2ObjectSortedMapValueIterator<V extends @Nullable Object> implements ObjectIterator<V> {

    private final Long2ObjectSkipListMapWalk walk;

    Long2ObjectSortedMapValueIterator(Long2ObjectSkipListMapWalk walk) {
        this.walk = walk;
    }

    @Override
    public boolean hasNext() {
        return walk.hasNext();
    }

    @Override
    public V next() {
        walk.moveNext();
        return StoredNull.value(walk.storedValue());
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
