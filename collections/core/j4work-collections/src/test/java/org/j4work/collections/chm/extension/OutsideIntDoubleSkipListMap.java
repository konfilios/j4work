package org.j4work.collections.chm.extension;

import org.j4work.collections.skiplist.primitive.map.AbstractIntDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntDoubleSkipListCursor;

/**
 * A subclass of {@link AbstractIntDoubleConcurrentSkipListMap} written outside its package: it proves that the base can
 * be extended from a package that is not its own.
 */
public class OutsideIntDoubleSkipListMap extends AbstractIntDoubleConcurrentSkipListMap {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideIntDoubleSkipListMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public double probe() {
        putEntry(1, 2.5, false);
        return findEntryValue(1, 0.0);
    }

    /**
     * Puts two entries, takes a cursor over the full range, steps forward twice and back once.
     *
     * @return the key the cursor then stands on
     */
    public int cursorProbe() {
        putEntry(1, 1.5, false);
        putEntry(2, 2.5, false);
        final IntDoubleSkipListCursor cursor = newEntryCursor(Integer.MIN_VALUE, Integer.MAX_VALUE);
        cursor.moveNext();
        cursor.moveNext();
        cursor.movePrevious();
        return cursor.key();
    }
}
