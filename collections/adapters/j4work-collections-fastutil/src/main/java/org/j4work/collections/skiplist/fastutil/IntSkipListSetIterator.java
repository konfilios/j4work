// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import java.util.NoSuchElementException;
import org.j4work.collections.skiplist.primitive.set.IntSkipListCursor;

/**
 * The iterator of a {@link FastutilIntConcurrentSkipListSet} and of its views, in both directions over a cursor of
 * the set. The iterator's position is a gap, directly before or directly after an element, which only
 * {@code nextInt} and {@code previousInt} move. {@code hasNext} and {@code hasPrevious} look ahead with the
 * cursor and keep what they found, so that the following call returns it also when another thread removes it between;
 * the two look-aheads do not disturb each other. A plain forward walk costs one link per element; a step backwards
 * costs one search. Weakly consistent; {@code remove} removes the element returned last.
 */
class IntSkipListSetIterator implements IntBidirectionalIterator {

    private final FastutilIntConcurrentSkipListSet set;

    private final IntSkipListCursor cursor;

    private int gapElement;

    private boolean afterGapElement;

    /**
     * Where the cursor stands, which is elsewhere than the gap after a look-ahead.
     */
    private int cursorElement;

    private boolean cursorAfterElement;

    private boolean nextFound;

    private int nextElement;

    private boolean previousFound;

    private int previousElement;

    private boolean removable;

    private int lastElement;

    IntSkipListSetIterator(FastutilIntConcurrentSkipListSet set, IntSkipListCursor cursor,
            int gapElement, boolean afterGapElement) {
        this.set = set;
        this.cursor = cursor;
        this.gapElement = gapElement;
        this.afterGapElement = afterGapElement;
        moveCursorToGap();
    }

    private void moveCursorToGap() {
        if (afterGapElement) {
            cursor.positionAfter(gapElement);
        } else {
            cursor.positionBefore(gapElement);
        }
        cursorElement = gapElement;
        cursorAfterElement = afterGapElement;
    }

    private void bringCursorBack() {
        if (cursorElement != gapElement || cursorAfterElement != afterGapElement) {
            moveCursorToGap();
        }
    }

    @Override
    public boolean hasNext() {
        if (nextFound) {
            return true;
        }
        bringCursorBack();
        if (!cursor.moveNext()) {
            return false;
        }
        nextElement = cursor.element();
        nextFound = true;
        cursorElement = nextElement;
        cursorAfterElement = true;
        return true;
    }

    @Override
    public boolean hasPrevious() {
        if (previousFound) {
            return true;
        }
        bringCursorBack();
        if (!cursor.movePrevious()) {
            return false;
        }
        previousElement = cursor.element();
        previousFound = true;
        cursorElement = previousElement;
        cursorAfterElement = false;
        return true;
    }

    @Override
    public int nextInt() {
        if (!hasNext()) {
            throw new NoSuchElementException("there is no next element");
        }
        return passOver(nextElement, true);
    }

    @Override
    public int previousInt() {
        if (!hasPrevious()) {
            throw new NoSuchElementException("there is no previous element");
        }
        return passOver(previousElement, false);
    }

    /**
     * Moves the gap to the far side of the element and drops both look-aheads.
     */
    private int passOver(int element, boolean forward) {
        gapElement = element;
        afterGapElement = forward;
        nextFound = false;
        previousFound = false;
        lastElement = element;
        removable = true;
        return element;
    }

    /**
     * Removes the element last returned; it does nothing if another thread removed it first. A look-ahead that holds
     * that element is dropped, and the position of the iterator does not change.
     *
     * @throws IllegalStateException if no element was returned since the start or since the last remove
     */
    @Override
    public void remove() {
        if (!removable) {
            throw new IllegalStateException("remove() needs a next() or previous() since the last remove()");
        }
        removable = false;
        set.removeReturned(lastElement);
        if (nextElement == lastElement) {
            nextFound = false;
        }
        if (previousElement == lastElement) {
            previousFound = false;
        }
    }
}
