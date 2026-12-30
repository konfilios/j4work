// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import org.jspecify.annotations.Nullable;

/**
 * A descending, weakly consistent iterator over a skip list, from a first node down to an inclusive lower bound. The
 * list is linked one way, so each step is one search of the list for the greatest element strictly below the one just
 * returned, O(log n). The iterator reads the list without writing the elements: it shows an element that is deleted
 * after the iterator has passed it, or one that is inserted below it, or not, never shows an element twice, shows the
 * elements in strictly descending order, and never throws for a change made by another thread.
 *
 * <p>The iterator is for one thread and cannot remove.
 */
class LongSkipListDescendingIterator implements PrimitiveIterator.OfLong {

    private final AbstractLongConcurrentSkipListSet list;

    /**
     * The inclusive lower bound: no element below it is shown.
     */
    private final long lowerBound;

    /**
     * The node whose element the next call to {@code nextLong} returns, or null when there is none.
     */
    @Nullable
    private LongSetNode upcoming;

    /**
     * Creates an iterator from the given node down to the lower bound.
     *
     * @param list the list to search for each step
     * @param greatest the live node of the greatest element to show, or null for an empty walk
     * @param lowerBound the least element to show
     */
    LongSkipListDescendingIterator(
            AbstractLongConcurrentSkipListSet list, @Nullable LongSetNode greatest, long lowerBound) {
        this.list = list;
        this.lowerBound = lowerBound;
        this.upcoming = withinBound(greatest);
    }

    /**
     * Returns the node if its element is at least the lower bound (or there is none), otherwise null.
     */
    @Nullable
    private LongSetNode withinBound(@Nullable LongSetNode node) {
        if (node == null) {
            return null;
        }
        if (node.key < lowerBound) {
            return null;
        }
        return node;
    }

    @Override
    public boolean hasNext() {
        return upcoming != null;
    }

    @Override
    public long nextLong() {
        final LongSetNode node = upcoming;
        if (node == null) {
            throw new NoSuchElementException("the iterator has no more elements");
        }
        upcoming = withinBound(list.floorNode(node.key, false));
        return node.key;
    }
}
