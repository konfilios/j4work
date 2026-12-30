// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import org.jspecify.annotations.Nullable;

/**
 * A cursor over the elements of a skip list of {@code long} elements that lie within two inclusive bounds: a position
 * between two elements, which steps in either direction and can be moved to any element. A subclass of
 * {@link AbstractLongConcurrentSkipListSet} gets one from {@code newElementCursor}, which also sets the bounds.
 *
 * <p><b>The position.</b> The cursor stands directly before the place of some value of the element type, or directly
 * after it, whether or not the list holds that value. A new cursor stands before its lower bound.
 * {@code positionBefore} and {@code positionAfter} move it; a value below the lower bound is taken as the position
 * before the lower bound, and a value above the upper bound as the position after the upper bound, by either method.
 * So a walk from the end backwards starts with {@code positionAfter} of the upper bound.
 *
 * <p><b>Steps.</b> {@code moveNext} steps over the least element after the position that is within the bounds, and
 * {@code movePrevious} over the greatest element before it. The element stepped over becomes the current element, and
 * the position moves to its other side: after {@code moveNext} returned true, {@code movePrevious} steps over the same
 * element if it is still in the list, as with {@link java.util.ListIterator}. A step that finds no element returns
 * false and changes nothing, neither the position nor the current element.
 *
 * <p><b>The current element.</b> {@code element} is the element the cursor stepped over, and it does not follow later
 * changes of the list: it stays the answer after that element has been removed, by this cursor or by another thread.
 * There is no current element before the first successful step and after a positioning.
 *
 * <p><b>Cost.</b> With n elements in the list:
 *
 * <ul>
 * <li>{@code moveNext} after {@code moveNext} follows one link, plus the deleted nodes it passes;
 * <li>{@code movePrevious} after {@code movePrevious} is one search, O(log n), because the list is linked one way;
 * <li>the first step after the creation or after a positioning is one search, O(log n);
 * <li>{@code movePrevious} directly after {@code moveNext}, and the reverse, needs no search while the current element
 * has not been removed;
 * <li>{@code remove} is one search, as every removal.
 * </ul>
 *
 * <p><b>Concurrency.</b> The cursor is weakly consistent and never throws for a change made by another thread. An
 * element that is in the range for the whole of a walk in one direction is met exactly once in that walk; one that is
 * added or removed meanwhile may or may not be. The elements of successive calls of {@code moveNext} strictly ascend,
 * and those of successive calls of {@code movePrevious} strictly descend. The cursor itself is for one thread.
 */
public class LongSkipListCursor {

    private final AbstractLongConcurrentSkipListSet list;

    /**
     * The inclusive lower bound: no element below it is stepped over.
     */
    private final long lowerBound;

    /**
     * The inclusive upper bound: no element above it is stepped over.
     */
    private final long upperBound;

    /**
     * The value the position is next to, always within the bounds. The position is kept as a value and a side, not as
     * a node, so that it stays defined whatever happens to the list.
     */
    private long boundary;

    /**
     * Whether the position is directly after the place of {@code boundary}; otherwise it is directly before it.
     */
    private boolean afterBoundary;

    /**
     * The node of the current element, or null when there is none. Its element is then {@code boundary}. The node may
     * have been deleted since the cursor stepped over it: its element is still the answer, and only a node that is
     * still live saves a step its search.
     */
    @Nullable
    private LongSetNode current;

    /**
     * Creates a cursor that stands before its lower bound.
     *
     * @param list the list, which the cursor searches and {@code remove} deletes from
     * @param firstElement the least element to step over
     * @param lastElement the greatest element to step over, not less than {@code firstElement}
     */
    LongSkipListCursor(AbstractLongConcurrentSkipListSet list, long firstElement, long lastElement) {
        this.list = list;
        this.lowerBound = firstElement;
        this.upperBound = lastElement;
        this.boundary = firstElement;
        this.afterBoundary = false;
    }

    /**
     * Steps over the element after the position and makes it the current one.
     *
     * @return whether there was such an element within the bounds; if not, nothing has changed
     */
    public boolean moveNext() {
        final LongSetNode node = nextNode();
        if (node == null || node.key > upperBound) {
            return false;
        }
        stepOver(node, true);
        return true;
    }

    /**
     * Steps over the element before the position and makes it the current one.
     *
     * @return whether there was such an element within the bounds; if not, nothing has changed
     */
    public boolean movePrevious() {
        final LongSetNode node = previousNode();
        if (node == null || node.key < lowerBound) {
            return false;
        }
        stepOver(node, false);
        return true;
    }

    /**
     * Returns the live node of the least element after the position, or null if the list has none. A live current node
     * answers without a search: it is the answer itself if the position is before it, and its link leads to the answer
     * if the position is after it. After the greatest value of the type there is nothing to search for.
     */
    @Nullable
    private LongSetNode nextNode() {
        final LongSetNode node = current;
        if (node != null && AbstractLongConcurrentSkipListSet.isLive(node)) {
            if (afterBoundary) {
                return AbstractLongConcurrentSkipListSet.nextLive(node);
            }
            return node;
        }
        if (afterBoundary && boundary == Long.MAX_VALUE) {
            return null;
        }
        return list.ceilingNode(boundary, !afterBoundary);
    }

    /**
     * Returns the live node of the greatest element before the position, or null if the list has none. A live current
     * node is the answer without a search if the position is after it; every other case is one search, because a node
     * has no link to the one before it. Before the least value of the type there is nothing to search for.
     */
    @Nullable
    private LongSetNode previousNode() {
        final LongSetNode node = current;
        if (afterBoundary && node != null && AbstractLongConcurrentSkipListSet.isLive(node)) {
            return node;
        }
        if (!afterBoundary && boundary == Long.MIN_VALUE) {
            return null;
        }
        return list.floorNode(boundary, afterBoundary);
    }

    /**
     * Makes the node's element the current one and puts the position on the given side of it.
     */
    private void stepOver(LongSetNode node, boolean forward) {
        current = node;
        boundary = node.key;
        afterBoundary = forward;
    }

    /**
     * Puts the position directly before the place of the element, whether or not the list holds it, and leaves no
     * current element. An element outside the bounds is taken as the nearer bound: below the lower bound the position
     * is before the lower bound, above the upper bound it is after the upper bound.
     */
    public void positionBefore(long element) {
        positionAt(element, false);
    }

    /**
     * Puts the position directly after the place of the element, whether or not the list holds it, and leaves no
     * current element. An element outside the bounds is taken as the nearer bound: below the lower bound the position
     * is before the lower bound, above the upper bound it is after the upper bound.
     */
    public void positionAfter(long element) {
        positionAt(element, true);
    }

    /**
     * Puts the position on the given side of the element, or at the end of the range that the element lies beyond.
     */
    private void positionAt(long element, boolean after) {
        current = null;
        if (element < lowerBound) {
            boundary = lowerBound;
            afterBoundary = false;
        } else if (element > upperBound) {
            boundary = upperBound;
            afterBoundary = true;
        } else {
            boundary = element;
            afterBoundary = after;
        }
    }

    /**
     * Returns the current element.
     *
     * @throws IllegalStateException if the cursor has no current element
     */
    public long element() {
        return currentNode().key;
    }

    /**
     * Removes the current element from the list; the position and the current element stay, so the cursor can step on
     * in either direction. One search, as every removal.
     *
     * @return whether this call removed it; false if it was no longer in the list
     * @throws IllegalStateException if the cursor has no current element
     */
    public boolean remove() {
        return list.removeElement(currentNode().key);
    }

    private LongSetNode currentNode() {
        final LongSetNode node = current;
        if (node == null) {
            throw new IllegalStateException("the cursor has not stepped over an element");
        }
        return node;
    }
}
