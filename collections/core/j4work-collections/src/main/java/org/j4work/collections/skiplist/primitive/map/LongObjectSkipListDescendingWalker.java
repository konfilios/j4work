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
 *
 * <p>The value of a node is null once its mapping is deleted. The walk reads the value of a node once, when it
 * positions itself on the node, skips a node whose value is null, and hands the value it read to the caller through
 * {@code takenValue}.
 *
 * @param <V> the value type
 */
class LongObjectSkipListDescendingWalker<V> {

    private final AbstractLongObjectConcurrentSkipListMap<V> list;

    /**
     * The inclusive lower bound: no key below it is shown.
     */
    private final long lowerBound;

    /**
     * The node that the next call to {@code nextNode} returns, or null when there is none.
     */
    @Nullable
    private LongObjectMapNode<V> upcoming;

    /**
     * The value that was read from {@code upcoming} when the walk was positioned on it; null exactly when there is no
     * upcoming node.
     */
    @Nullable
    private V upcomingValue;

    /**
     * The value of the node that the last call to {@code nextNode} returned; null before the first call.
     */
    @Nullable
    private V takenValue;

    /**
     * Creates a walk from the given node down to the lower bound.
     *
     * @param list the list to search for each step
     * @param greatest the live node of the greatest key to show, or null for an empty walk
     * @param lowerBound the least key to show
     */
    LongObjectSkipListDescendingWalker(AbstractLongObjectConcurrentSkipListMap<V> list,
            @Nullable LongObjectMapNode<V> greatest, long lowerBound) {
        this.list = list;
        this.lowerBound = lowerBound;
        settle(greatest);
    }

    /**
     * Positions the walk on the first node from {@code start} on, going down, whose key is at least the lower bound
     * and whose value is not null, and keeps the value that was read; positions it on nothing if there is none. A node
     * that was live when it was found may have been deleted since, so its value is read here, once, and a node whose
     * value is null is passed over to the greatest live node below its key.
     */
    private void settle(@Nullable LongObjectMapNode<V> start) {
        LongObjectMapNode<V> node = start;
        while (node != null && node.key >= lowerBound) {
            final V value = node.value;
            if (value != null) {
                upcoming = node;
                upcomingValue = value;
                return;
            }
            node = list.floorNode(node.key, false);
        }
        upcoming = null;
        upcomingValue = null;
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
    LongObjectMapNode<V> nextNode() {
        final LongObjectMapNode<V> node = upcoming;
        if (node == null) {
            throw new NoSuchElementException("the walk has no more mappings");
        }
        takenValue = upcomingValue;
        settle(list.floorNode(node.key, false));
        return node;
    }

    /**
     * Returns the value that was read from the node the last call to {@code nextNode} returned.
     *
     * @throws IllegalStateException if {@code nextNode} has not been called
     */
    V takenValue() {
        final V value = takenValue;
        if (value == null) {
            throw new IllegalStateException("no mapping has been taken from the walk");
        }
        return value;
    }
}
