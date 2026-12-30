// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.NoSuchElementException;
import org.jspecify.annotations.Nullable;

/**
 * An ascending, weakly consistent walk over the base list of a skip list map, from a first node to the end of the list
 * or to an inclusive upper bound. It reads the list without writing: deleted nodes and markers are stepped over, so
 * the walk shows a mapping that is deleted after the walk has passed it, or one that is inserted ahead of it, or not,
 * and never throws for a change made by another thread. The key and the value are read from the node when the caller
 * takes it, so the value is the one the mapping had then.
 *
 * <p>A walk is for one thread. The key iterator, the value iterator and the mapped spliterator are built on it.
 */
class IntDoubleSkipListWalker {

    private final boolean bounded;

    /**
     * The inclusive upper bound; of no meaning unless {@code bounded}.
     */
    private final int upperBound;

    /**
     * The node that the next call to {@code nextNode} returns, or null when there is none.
     */
    @Nullable
    private IntDoubleMapNode upcoming;

    /**
     * Creates a walk from the given node to the end of the list.
     *
     * @param first the first live node to show, or null for an empty walk
     */
    IntDoubleSkipListWalker(@Nullable IntDoubleMapNode first) {
        this.bounded = false;
        this.upperBound = 0;
        this.upcoming = first;
    }

    /**
     * Creates a walk from the given node to the keys up to the upper bound.
     *
     * @param first the first live node to show, or null for an empty walk
     * @param upperBound the greatest key to show
     */
    IntDoubleSkipListWalker(@Nullable IntDoubleMapNode first, int upperBound) {
        this.bounded = true;
        this.upperBound = upperBound;
        this.upcoming = withinBound(first);
    }

    /**
     * Returns the node if its key is at most the upper bound (or there is none), otherwise null.
     */
    @Nullable
    private IntDoubleMapNode withinBound(@Nullable IntDoubleMapNode node) {
        if (node == null) {
            return null;
        }
        if (bounded && node.key > upperBound) {
            return null;
        }
        return node;
    }

    /**
     * Returns whether {@code nextNode} has a node to return.
     */
    boolean hasNext() {
        return upcoming != null;
    }

    /**
     * Returns the next node of the walk and moves on.
     *
     * @throws NoSuchElementException if the walk has no more nodes
     */
    IntDoubleMapNode nextNode() {
        final IntDoubleMapNode node = upcoming;
        if (node == null) {
            throw new NoSuchElementException("the walk has no more mappings");
        }
        upcoming = withinBound(AbstractIntDoubleConcurrentSkipListMap.nextLive(node));
        return node;
    }
}
