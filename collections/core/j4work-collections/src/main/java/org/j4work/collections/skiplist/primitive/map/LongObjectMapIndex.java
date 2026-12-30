// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import org.jspecify.annotations.Nullable;

/**
 * An index node of a skip list: a stop on a higher level that leads down to the same key one level below, and
 * across to the next stop on its own level. The tower of one key is a chain of these through {@code down}, whose
 * lowest one has no {@code down} and holds the key's node of the base list.
 *
 * <p>The {@code right} field is written only by compare-and-set, through the variable handle of
 * {@code AbstractLongObjectConcurrentSkipListMap}.
 */
class LongObjectMapIndex<V> {

    /**
     * The node of the base list that this index leads to; for the head index of a level, the head of the list.
     */
    final LongObjectMapNode<V> node;

    /**
     * The index of the same key one level below, or null on the lowest index level.
     */
    @Nullable
    final LongObjectMapIndex<V> down;

    /**
     * The next index on this level, or null at its end.
     */
    @Nullable
    LongObjectMapIndex<V> right;

    LongObjectMapIndex(
            LongObjectMapNode<V> node, @Nullable LongObjectMapIndex<V> down,
            @Nullable LongObjectMapIndex<V> right) {
        this.node = node;
        this.down = down;
        this.right = right;
    }
}
