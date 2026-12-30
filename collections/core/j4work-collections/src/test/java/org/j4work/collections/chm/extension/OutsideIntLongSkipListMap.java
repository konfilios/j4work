package org.j4work.collections.chm.extension;

import org.j4work.collections.skiplist.primitive.map.AbstractIntLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntLongSkipListCursor;

/**
 * A subclass of {@link AbstractIntLongConcurrentSkipListMap} written outside its package: it proves that the base can
 * be extended from a package that is not its own.
 */
public class OutsideIntLongSkipListMap extends AbstractIntLongConcurrentSkipListMap {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideIntLongSkipListMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public long probe() {
        putEntry(1, 2L, false);
        return findEntryValue(1, 0L);
    }

    /**
     * Puts two entries, takes a cursor over the full range, steps forward twice and back once.
     *
     * @return the key the cursor then stands on
     */
    public int cursorProbe() {
        putEntry(1, 1L, false);
        putEntry(2, 2L, false);
        final IntLongSkipListCursor cursor = newEntryCursor(Integer.MIN_VALUE, Integer.MAX_VALUE);
        cursor.moveNext();
        cursor.moveNext();
        cursor.movePrevious();
        return cursor.key();
    }
}
