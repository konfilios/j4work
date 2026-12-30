// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.NoSuchElementException;
import org.jspecify.annotations.Nullable;

/**
 * A descending, weakly consistent walk over a skip list map, from a first node down to an inclusive lower bound. The
 * list is linked one way, so each step is one search of the list for the greatest key strictly below the one just
 * taken, O(log n). The walk reads the list without writing: it shows a mapping that is deleted after the walk has
 * passed it, or one that is inserted below it, or not, never shows a key twice, shows the keys in strictly descending
 * order, and never throws for a change made by another thread. The key and the value are read from the node when the
 * caller takes it, as the ascending walk does.
 *
 * <p>A walk is for one thread.
 */
class LongDoubleSkipListDescendingWalker {

    private final AbstractLongDoubleConcurrentSkipListMap list;

    /**
     * The inclusive lower bound: no key below it is shown.
     */
    private final long lowerBound;

    /**
     * The node that the next call to {@code nextNode} returns, or null when there is none.
     */
    @Nullable
    private LongDoubleMapNode upcoming;

    /**
     * Creates a walk from the given node down to the lower bound.
     *
     * @param list the list to search for each step
     * @param greatest the live node of the greatest key to show, or null for an empty walk
     * @param lowerBound the least key to show
     */
    LongDoubleSkipListDescendingWalker(AbstractLongDoubleConcurrentSkipListMap list,
            @Nullable LongDoubleMapNode greatest, long lowerBound) {
        this.list = list;
        this.lowerBound = lowerBound;
        this.upcoming = withinBound(greatest);
    }

    /**
     * Returns the node if its key is at least the lower bound (or there is none), otherwise null.
     */
    @Nullable
    private LongDoubleMapNode withinBound(@Nullable LongDoubleMapNode node) {
        if (node == null) {
            return null;
        }
        if (node.key < lowerBound) {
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
    LongDoubleMapNode nextNode() {
        final LongDoubleMapNode node = upcoming;
        if (node == null) {
            throw new NoSuchElementException("the walk has no more mappings");
        }
        upcoming = withinBound(list.floorNode(node.key, false));
        return node;
    }
}
