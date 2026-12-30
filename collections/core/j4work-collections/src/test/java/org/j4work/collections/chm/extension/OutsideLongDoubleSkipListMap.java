package org.j4work.collections.chm.extension;

import org.j4work.collections.skiplist.primitive.map.AbstractLongDoubleConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongDoubleSkipListCursor;

/**
 * A subclass of {@link AbstractLongDoubleConcurrentSkipListMap} written outside its package: it proves that the base
 * can be extended from a package that is not its own.
 */
public class OutsideLongDoubleSkipListMap extends AbstractLongDoubleConcurrentSkipListMap {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideLongDoubleSkipListMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public double probe() {
        putEntry(1L, 2.5, false);
        return findEntryValue(1L, 0.0);
    }

    /**
     * Puts two entries, takes a cursor over the full range, steps forward twice and back once.
     *
     * @return the key the cursor then stands on
     */
    public long cursorProbe() {
        putEntry(1L, 1.5, false);
        putEntry(2L, 2.5, false);
        final LongDoubleSkipListCursor cursor = newEntryCursor(Long.MIN_VALUE, Long.MAX_VALUE);
        cursor.moveNext();
        cursor.moveNext();
        cursor.movePrevious();
        return cursor.key();
    }
}
