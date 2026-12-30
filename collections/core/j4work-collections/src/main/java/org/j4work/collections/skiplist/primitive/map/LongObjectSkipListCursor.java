// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * A cursor over the mappings of a skip list map from {@code long} keys to {@code V} values whose keys lie
 * between two inclusive bounds. It steps forward and backward, and it can replace the value or remove the mapping of
 * the key it has just stepped over. A subclass of {@link AbstractLongObjectConcurrentSkipListMap} obtains one from
 * {@code newEntryCursor}.
 *
 * <p><b>Position.</b> A cursor stands at a boundary: directly before the place of some key, or directly after it,
 * whether or not the map holds that key. A new cursor stands before its lower bound. {@link #moveNext()} steps over
 * the mapping after the position, the one of the least key there, and {@link #movePrevious()} over the mapping before
 * it, the one of the greatest key there. A step returns false, and changes nothing, when there is no such mapping
 * within the bounds. After {@code moveNext()} the same key is what {@code movePrevious()} steps over next if the map
 * still holds it, as with {@code java.util.ListIterator}. {@link #positionBefore} and {@link #positionAfter} move the
 * boundary; a key below the lower bound stands for the position before that bound, and a key above the upper bound
 * for the position after it. So a walk backwards from the end starts with {@code positionAfter} of the upper bound.
 *
 * <p><b>The current mapping.</b> The mapping of the last successful step is the current one until the next successful
 * step or positioning. Its key and value are those read when the cursor stepped over it: the pair is one mapping that
 * the map held at one moment, and it does not follow later changes that are made other than through
 * {@link #replaceValue}. Before the first step, and after a positioning, there is no current mapping.
 *
 * <p><b>Cost.</b>
 * <ul>
 *   <li>{@code moveNext()} after {@code moveNext()}: one link, plus the deleted nodes passed.</li>
 *   <li>{@code movePrevious()} after {@code movePrevious()}: one search, logarithmic in the number of mappings.</li>
 *   <li>The first step after a positioning or the creation: one search.</li>
 *   <li>{@code movePrevious()} directly after {@code moveNext()}, and the reverse: no search while the current node is
 *       still in the list.</li>
 *   <li>{@code replaceValue}: no search while the current node is still in the list, otherwise one.</li>
 *   <li>{@code remove}: one search, as every removal.</li>
 * </ul>
 *
 * <p><b>Concurrency.</b> A cursor is for one thread. The map may be changed by any thread meanwhile: the cursor is
 * weakly consistent and never throws for such a change. A key within the bounds that the map holds for a whole walk in
 * one direction is met exactly once in that walk; a key that is added or removed meanwhile may or may not be met. The
 * keys of successive calls of {@code moveNext()} that return true strictly increase, and those of
 * {@code movePrevious()} strictly decrease.
 *
 * @param <V> the value type; a stored value is never null
 */
public class LongObjectSkipListCursor<V> {

    private final AbstractLongObjectConcurrentSkipListMap<V> list;

    /**
     * The inclusive lower bound.
     */
    private final long lowerBound;

    /**
     * The inclusive upper bound.
     */
    private final long upperBound;

    /**
     * The key of the boundary the cursor stands at. It is a key and not a node, so the position is defined whatever
     * happens to the list. While there is a current mapping it is that mapping's key.
     */
    private long boundaryKey;

    /**
     * Whether the cursor stands directly after the place of {@code boundaryKey}, rather than directly before it.
     */
    private boolean afterBoundaryKey;

    /**
     * The node the cursor stepped over to get the current mapping, or null when there is no current mapping. It gives
     * the current key, and while the node is live it saves searches.
     */
    @Nullable
    private LongObjectMapNode<V> currentNode;

    /**
     * The value read from {@code currentNode} by the step, or the one {@code replaceValue} has written since; null
     * exactly when there is no current mapping.
     */
    @Nullable
    private V currentValue;

    /**
     * Creates a cursor that stands before the lower bound.
     *
     * @param list the list the cursor walks
     * @param firstKey the inclusive lower bound
     * @param lastKey the inclusive upper bound, at least {@code firstKey}
     */
    LongObjectSkipListCursor(AbstractLongObjectConcurrentSkipListMap<V> list, long firstKey, long lastKey) {
        this.list = list;
        this.lowerBound = firstKey;
        this.upperBound = lastKey;
        this.boundaryKey = firstKey;
        this.afterBoundaryKey = false;
    }

    /**
     * Steps forward over the mapping of the least key after the position and makes it the current one; the position is
     * then directly after that key.
     *
     * @return false, changing nothing, if there is no such mapping up to the upper bound
     */
    // A node may be deleted after it was found; the step then looks again from the position, which has not moved, and
    // cannot meet that node a second time, because no search and no link leads to a deleted node
    public boolean moveNext() {
        LongObjectMapNode<V> node = nodeAfterPosition();
        while (node != null && node.key <= upperBound) {
            if (takeAsCurrent(node)) {
                afterBoundaryKey = true;
                return true;
            }
            node = nodeAfterPosition();
        }
        return false;
    }

    /**
     * Steps backward over the mapping of the greatest key before the position and makes it the current one; the
     * position is then directly before that key.
     *
     * @return false, changing nothing, if there is no such mapping down to the lower bound
     */
    // A node may be deleted after it was found; the step then looks again from the position, which has not moved, and
    // cannot meet that node a second time, because no search and no link leads to a deleted node
    public boolean movePrevious() {
        LongObjectMapNode<V> node = nodeBeforePosition();
        while (node != null && node.key >= lowerBound) {
            if (takeAsCurrent(node)) {
                afterBoundaryKey = false;
                return true;
            }
            node = nodeBeforePosition();
        }
        return false;
    }

    /**
     * Puts the position directly before the place of the key, whether or not the map holds it, and leaves no current
     * mapping. A key below the lower bound stands for the position before that bound, a key above the upper bound for
     * the position after it.
     *
     * @param key the key to stand before
     */
    public void positionBefore(long key) {
        positionBeside(key, false);
    }

    /**
     * Puts the position directly after the place of the key, whether or not the map holds it, and leaves no current
     * mapping. A key below the lower bound stands for the position before that bound, a key above the upper bound for
     * the position after it.
     *
     * @param key the key to stand after
     */
    public void positionAfter(long key) {
        positionBeside(key, true);
    }

    /**
     * Returns the key of the current mapping.
     *
     * @throws IllegalStateException if there is no current mapping
     */
    public long key() {
        return requireCurrentNode().key;
    }

    /**
     * Returns the value of the current mapping, as read by the step or as written by {@code replaceValue} since.
     *
     * @throws IllegalStateException if there is no current mapping
     */
    public V value() {
        final V value = currentValue;
        if (value == null) {
            throw noCurrentMapping();
        }
        return value;
    }

    /**
     * Replaces the value of the mapping of the current key, if the map holds one now; {@code value()} then returns the
     * new value. A mapping of that key that was removed and entered again is replaced too.
     *
     * @param newValue the value to store
     * @return whether the value was replaced
     * @throws IllegalStateException if there is no current mapping
     * @throws NullPointerException if {@code newValue} is null
     */
    // The node of the step is written first, which needs no search; only when it is deleted is the key looked up
    public boolean replaceValue(V newValue) {
        Objects.requireNonNull(newValue, "newValue");
        final LongObjectMapNode<V> node = requireCurrentNode();
        if (list.swapValue(node, newValue, false) == null && list.replaceEntry(node.key, newValue) == null) {
            return false;
        }
        currentValue = newValue;
        return true;
    }

    /**
     * Removes the mapping of the current key. The position and the current mapping stay, so the cursor can step on in
     * either direction.
     *
     * @return whether this call removed a mapping
     * @throws IllegalStateException if there is no current mapping
     */
    public boolean remove() {
        return list.removeEntry(requireCurrentNode().key) != null;
    }

    /**
     * Puts the position beside the place of the key, taking a key outside the bounds as the nearer bound.
     */
    private void positionBeside(long key, boolean after) {
        if (key < lowerBound) {
            boundaryKey = lowerBound;
            afterBoundaryKey = false;
        } else if (key > upperBound) {
            boundaryKey = upperBound;
            afterBoundaryKey = true;
        } else {
            boundaryKey = key;
            afterBoundaryKey = after;
        }
        currentNode = null;
        currentValue = null;
    }

    /**
     * Returns the node the next step forward starts from, or null when there is none: the current node or its
     * successor while it is live, otherwise the result of a search from the boundary.
     */
    @Nullable
    private LongObjectMapNode<V> nodeAfterPosition() {
        final LongObjectMapNode<V> node = currentNode;
        if (node != null && AbstractLongObjectConcurrentSkipListMap.isLive(node)) {
            if (afterBoundaryKey) {
                return AbstractLongObjectConcurrentSkipListMap.nextLive(node);
            }
            return node;
        }
        return ceilingOf(boundaryKey, !afterBoundaryKey);
    }

    /**
     * Returns the node the next step backward starts from, or null when there is none: the current node while it is
     * live and the cursor stands after it, otherwise the result of a search from the boundary, because the list is
     * linked one way.
     */
    @Nullable
    private LongObjectMapNode<V> nodeBeforePosition() {
        final LongObjectMapNode<V> node = currentNode;
        if (node != null && afterBoundaryKey && AbstractLongObjectConcurrentSkipListMap.isLive(node)) {
            return node;
        }
        return floorOf(boundaryKey, afterBoundaryKey);
    }

    /**
     * Returns the live node of the least key above the given one, or equal to it if {@code inclusive}; null if there is
     * none. No search is made above the greatest {@code long}.
     */
    @Nullable
    private LongObjectMapNode<V> ceilingOf(long key, boolean inclusive) {
        if (!inclusive && key == Long.MAX_VALUE) {
            return null;
        }
        return list.ceilingNode(key, inclusive);
    }

    /**
     * Returns the live node of the greatest key below the given one, or equal to it if {@code inclusive}; null if there
     * is none. No search is made below the least {@code long}.
     */
    @Nullable
    private LongObjectMapNode<V> floorOf(long key, boolean inclusive) {
        if (!inclusive && key == Long.MIN_VALUE) {
            return null;
        }
        return list.floorNode(key, inclusive);
    }

    /**
     * Makes the mapping of the node the current one and takes its key as the boundary; returns false, changing nothing,
     * if the node has been deleted.
     */
    // The value is read once: null means deleted, and a second read could find the null of a later removal
    private boolean takeAsCurrent(LongObjectMapNode<V> node) {
        final V value = node.value;
        if (value == null) {
            return false;
        }
        currentNode = node;
        currentValue = value;
        boundaryKey = node.key;
        return true;
    }

    /**
     * Returns the node of the current mapping.
     *
     * @throws IllegalStateException if there is no current mapping
     */
    private LongObjectMapNode<V> requireCurrentNode() {
        final LongObjectMapNode<V> node = currentNode;
        if (node == null) {
            throw noCurrentMapping();
        }
        return node;
    }

    private static IllegalStateException noCurrentMapping() {
        return new IllegalStateException("the cursor has not stepped over a mapping");
    }
}
