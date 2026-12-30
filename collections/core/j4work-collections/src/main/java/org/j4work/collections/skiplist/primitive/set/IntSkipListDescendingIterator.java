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
class IntSkipListDescendingIterator implements PrimitiveIterator.OfInt {

    private final AbstractIntConcurrentSkipListSet list;

    /**
     * The inclusive lower bound: no element below it is shown.
     */
    private final int lowerBound;

    /**
     * The node whose element the next call to {@code nextInt} returns, or null when there is none.
     */
    @Nullable
    private IntSetNode upcoming;

    /**
     * Creates an iterator from the given node down to the lower bound.
     *
     * @param list the list to search for each step
     * @param greatest the live node of the greatest element to show, or null for an empty walk
     * @param lowerBound the least element to show
     */
    IntSkipListDescendingIterator(
            AbstractIntConcurrentSkipListSet list, @Nullable IntSetNode greatest, int lowerBound) {
        this.list = list;
        this.lowerBound = lowerBound;
        this.upcoming = withinBound(greatest);
    }

    /**
     * Returns the node if its element is at least the lower bound (or there is none), otherwise null.
     */
    @Nullable
    private IntSetNode withinBound(@Nullable IntSetNode node) {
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
    public int nextInt() {
        final IntSetNode node = upcoming;
        if (node == null) {
            throw new NoSuchElementException("the iterator has no more elements");
        }
        upcoming = withinBound(list.floorNode(node.key, false));
        return node.key;
    }
}
