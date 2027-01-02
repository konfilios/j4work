// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import java.util.NoSuchElementException;
import org.j4work.collections.skiplist.primitive.map.IntObjectSkipListCursor;

/**
 * The walk in both directions over the entries of a {@link FastutilInt2ObjectConcurrentSkipListMap} that the
 * iterators of its views are made of. The position is a gap, directly before or directly after a key, which only
 * {@link #moveNext()} and {@link #movePrevious()} move. {@code hasNext} and {@code hasPrevious} look ahead with the
 * cursor and keep the key and the value they found, so that the following move returns them also when another thread
 * removes the key between; the two look-aheads do not disturb each other. A plain forward walk costs one link per
 * entry; a step backwards costs one search. Weakly consistent; {@link #removeCurrent()} removes the key last moved
 * over.
 */
class Int2ObjectSkipListMapWalk {

    private final FastutilInt2ObjectConcurrentSkipListMap<?> map;

    private final IntObjectSkipListCursor<Object> cursor;

    private int gapKey;

    private boolean afterGapKey;

    /**
     * Where the cursor stands, which is elsewhere than the gap after a look-ahead.
     */
    private int cursorKey;

    private boolean cursorAfterKey;

    private boolean nextFound;

    private int nextKey;

    private Object nextValue = StoredNull.stored(null);

    private boolean previousFound;

    private int previousKey;

    private Object previousValue = StoredNull.stored(null);

    private boolean removable;

    private int currentKey;

    private Object currentValue = StoredNull.stored(null);

    Int2ObjectSkipListMapWalk(FastutilInt2ObjectConcurrentSkipListMap<?> map,
            IntObjectSkipListCursor<Object> cursor,
            int gapKey, boolean afterGapKey) {
        this.map = map;
        this.cursor = cursor;
        this.gapKey = gapKey;
        this.afterGapKey = afterGapKey;
        moveCursorToGap();
    }

    private void moveCursorToGap() {
        if (afterGapKey) {
            cursor.positionAfter(gapKey);
        } else {
            cursor.positionBefore(gapKey);
        }
        cursorKey = gapKey;
        cursorAfterKey = afterGapKey;
    }

    private void bringCursorBack() {
        if (cursorKey != gapKey || cursorAfterKey != afterGapKey) {
            moveCursorToGap();
        }
    }

    boolean hasNext() {
        if (nextFound) {
            return true;
        }
        bringCursorBack();
        if (!cursor.moveNext()) {
            return false;
        }
        nextKey = cursor.key();
        nextValue = cursor.value();
        nextFound = true;
        cursorKey = nextKey;
        cursorAfterKey = true;
        return true;
    }

    boolean hasPrevious() {
        if (previousFound) {
            return true;
        }
        bringCursorBack();
        if (!cursor.movePrevious()) {
            return false;
        }
        previousKey = cursor.key();
        previousValue = cursor.value();
        previousFound = true;
        cursorKey = previousKey;
        cursorAfterKey = false;
        return true;
    }

    /**
     * Moves over the next entry; its key and value are then {@link #key()} and {@link #storedValue()}.
     *
     * @throws NoSuchElementException if there is no next entry
     */
    void moveNext() {
        if (!hasNext()) {
            throw new NoSuchElementException("there is no next element");
        }
        passOver(nextKey, nextValue, true);
    }

    /**
     * Moves back over the previous entry; its key and value are then {@link #key()} and {@link #storedValue()}.
     *
     * @throws NoSuchElementException if there is no previous entry
     */
    void movePrevious() {
        if (!hasPrevious()) {
            throw new NoSuchElementException("there is no previous element");
        }
        passOver(previousKey, previousValue, false);
    }

    /**
     * Moves the gap to the far side of the key and drops both look-aheads.
     */
    private void passOver(int key, Object value, boolean forward) {
        gapKey = key;
        afterGapKey = forward;
        nextFound = false;
        previousFound = false;
        currentKey = key;
        currentValue = value;
        removable = true;
    }

    int key() {
        return currentKey;
    }

    /**
     * The value last moved over, in the stored form of the map.
     */
    Object storedValue() {
        return currentValue;
    }

    /**
     * Removes the key last moved over, whatever its value is by then; it does nothing if another thread removed it
     * first. A look-ahead that holds that key is dropped, and the position does not change.
     *
     * @throws IllegalStateException if no entry was returned since the start or since the last remove
     */
    void removeCurrent() {
        if (!removable) {
            throw new IllegalStateException("remove() needs a next() or previous() since the last remove()");
        }
        removable = false;
        map.removeKeyIfPresent(currentKey);
        if (nextKey == currentKey) {
            nextFound = false;
        }
        if (previousKey == currentKey) {
            previousFound = false;
        }
    }
}
