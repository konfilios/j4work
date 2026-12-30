// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import org.jspecify.annotations.Nullable;

/**
 * An index node of a skip list: a stop on a higher level that leads down to the same element one level below, and
 * across to the next stop on its own level. The tower of one element is a chain of these through {@code down}, whose
 * lowest one has no {@code down} and holds the element's node of the base list.
 *
 * <p>The {@code right} field is written only by compare-and-set, through the variable handle of
 * {@code AbstractIntConcurrentSkipListSet}.
 */
class IntSetIndex {

    /**
     * The node of the base list that this index leads to; for the head index of a level, the head of the list.
     */
    final IntSetNode node;

    /**
     * The index of the same element one level below, or null on the lowest index level.
     */
    @Nullable
    final IntSetIndex down;

    /**
     * The next index on this level, or null at its end.
     */
    @Nullable
    IntSetIndex right;

    IntSetIndex(IntSetNode node, @Nullable IntSetIndex down, @Nullable IntSetIndex right) {
        this.node = node;
        this.down = down;
        this.right = right;
    }
}
