// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import org.jspecify.annotations.Nullable;

/**
 * An ascending, weakly consistent iterator over the base list of a skip list, from a first node to the end of the list
 * or to an inclusive upper bound. It reads the list without writing: deleted nodes and markers are stepped over, so the
 * iterator shows an element that is deleted after the iterator has passed it, or one that is inserted ahead of it, or
 * not, and never throws for a change made by another thread.
 *
 * <p>The iterator is for one thread. {@code remove} deletes the element last returned from the list, which is its own
 * operation and is atomic like {@code remove} of the set; it does nothing if another thread removed the element first.
 */
class LongSkipListIterator implements PrimitiveIterator.OfLong {

    private final AbstractLongConcurrentSkipListSet list;

    private final boolean bounded;

    /**
     * The inclusive upper bound; of no meaning unless {@code bounded}.
     */
    private final long upperBound;

    /**
     * The node whose element the next call to {@code nextLong} returns, or null when there is none.
     */
    @Nullable
    private LongSetNode upcoming;

    /**
     * The node whose element {@code nextLong} returned last, or null before the first call and after a {@code remove}.
     */
    @Nullable
    private LongSetNode lastReturned;

    /**
     * Creates an iterator from the given node to the end of the list.
     *
     * @param list the list, which {@code remove} deletes from
     * @param first the first live node to show, or null for an empty walk
     */
    LongSkipListIterator(AbstractLongConcurrentSkipListSet list, @Nullable LongSetNode first) {
        this.list = list;
        this.bounded = false;
        this.upperBound = 0L;
        this.upcoming = first;
    }

    /**
     * Creates an iterator from the given node to the elements up to the upper bound.
     *
     * @param list the list, which {@code remove} deletes from
     * @param first the first live node to show, or null for an empty walk
     * @param upperBound the greatest element to show
     */
    LongSkipListIterator(AbstractLongConcurrentSkipListSet list, @Nullable LongSetNode first, long upperBound) {
        this.list = list;
        this.bounded = true;
        this.upperBound = upperBound;
        this.upcoming = withinBound(first);
    }

    /**
     * Returns the node if its element is at most the upper bound (or there is none), otherwise null.
     */
    @Nullable
    private LongSetNode withinBound(@Nullable LongSetNode node) {
        if (node == null) {
            return null;
        }
        if (bounded && node.key > upperBound) {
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
        lastReturned = node;
        upcoming = withinBound(AbstractLongConcurrentSkipListSet.nextLive(node));
        return node.key;
    }

    @Override
    public void remove() {
        final LongSetNode node = lastReturned;
        if (node == null) {
            throw new IllegalStateException("nextLong has not been called, or remove has been called since");
        }
        lastReturned = null;
        list.removeElement(node.key);
    }
}
