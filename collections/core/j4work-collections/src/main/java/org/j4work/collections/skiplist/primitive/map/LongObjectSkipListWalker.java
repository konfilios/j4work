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
 *
 * <p>The value of a node is null once its mapping is deleted, and a node may be deleted after the walk has found it.
 * So the walk reads the value of a node once, when it positions itself on the node, skips a node whose value is null,
 * and hands the value it read to the caller through {@code takenValue}: a value is never read twice, and a mapping
 * that is shown has had that value at the moment of the read.
 *
 * @param <V> the value type
 */
class LongObjectSkipListWalker<V> {

    private final boolean bounded;

    /**
     * The inclusive upper bound; of no meaning unless {@code bounded}.
     */
    private final long upperBound;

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
     * Creates a walk from the given node to the end of the list.
     *
     * @param first the first live node to show, or null for an empty walk
     */
    LongObjectSkipListWalker(@Nullable LongObjectMapNode<V> first) {
        this.bounded = false;
        this.upperBound = 0L;
        settle(first);
    }

    /**
     * Creates a walk from the given node to the keys up to the upper bound.
     *
     * @param first the first live node to show, or null for an empty walk
     * @param upperBound the greatest key to show
     */
    LongObjectSkipListWalker(@Nullable LongObjectMapNode<V> first, long upperBound) {
        this.bounded = true;
        this.upperBound = upperBound;
        settle(first);
    }

    /**
     * Positions the walk on the first node from {@code start} on (the node itself included) whose key is within the
     * bound and whose value is not null, and keeps the value that was read; positions it on nothing if there is none.
     * A node that was live when it was found may have been deleted since, so its value is read here, once, and a node
     * whose value is null is passed over to the next live node.
     */
    private void settle(@Nullable LongObjectMapNode<V> start) {
        LongObjectMapNode<V> node = start;
        while (node != null && !(bounded && node.key > upperBound)) {
            final V value = node.value;
            if (value != null) {
                upcoming = node;
                upcomingValue = value;
                return;
            }
            node = AbstractLongObjectConcurrentSkipListMap.nextLive(node);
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
        settle(AbstractLongObjectConcurrentSkipListMap.nextLive(node));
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
