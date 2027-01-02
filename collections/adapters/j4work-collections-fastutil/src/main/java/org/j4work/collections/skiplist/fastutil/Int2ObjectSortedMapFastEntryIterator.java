// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import org.jspecify.annotations.Nullable;

/**
 * The iterator that {@code fastIterator()} of a sorted entry set returns: each call returns the same entry object,
 * reset to the key and value of the step.
 *
 * @param <V> the value type of the map
 */
class Int2ObjectSortedMapFastEntryIterator<V extends @Nullable Object>
        implements ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> {

    private final Int2ObjectSkipListMapWalk walk;

    private final Int2ObjectSortedMapEntry<V> entry;

    Int2ObjectSortedMapFastEntryIterator(FastutilInt2ObjectConcurrentSkipListMap<V> map,
            Int2ObjectSkipListMapWalk walk) {
        this.walk = walk;
        this.entry = new Int2ObjectSortedMapEntry<>(map, Integer.MIN_VALUE, StoredNull.stored(null));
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
    public Int2ObjectMap.Entry<V> next() {
        walk.moveNext();
        entry.reset(walk.key(), walk.storedValue());
        return entry;
    }

    @Override
    public Int2ObjectMap.Entry<V> previous() {
        walk.movePrevious();
        entry.reset(walk.key(), walk.storedValue());
        return entry;
    }

    @Override
    public void remove() {
        walk.removeCurrent();
    }
}
