package org.j4work.collections.chm.extension;

import org.j4work.collections.skiplist.primitive.map.AbstractIntIntConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntIntSkipListCursor;

/**
 * A subclass of {@link AbstractIntIntConcurrentSkipListMap} written outside its package: it proves that the base can
 * be extended from a package that is not its own.
 */
public class OutsideIntIntSkipListMap extends AbstractIntIntConcurrentSkipListMap {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideIntIntSkipListMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public int probe() {
        putEntry(1, 2, false);
        return findEntryValue(1, 0);
    }

    /**
     * Puts two entries, takes a cursor over the full range, steps forward twice and back once.
     *
     * @return the key the cursor then stands on
     */
    public int cursorProbe() {
        putEntry(1, 1, false);
        putEntry(2, 2, false);
        final IntIntSkipListCursor cursor = newEntryCursor(Integer.MIN_VALUE, Integer.MAX_VALUE);
        cursor.moveNext();
        cursor.moveNext();
        cursor.movePrevious();
        return cursor.key();
    }
}
