package org.j4work.collections.chm.extension;

import org.j4work.collections.skiplist.primitive.map.AbstractLongLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongLongSkipListCursor;

/**
 * A subclass of {@link AbstractLongLongConcurrentSkipListMap} written outside its package: it proves that the base can
 * be extended from a package that is not its own.
 */
public class OutsideLongLongSkipListMap extends AbstractLongLongConcurrentSkipListMap {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideLongLongSkipListMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public long probe() {
        putEntry(1L, 2L, false);
        return findEntryValue(1L, 0L);
    }

    /**
     * Puts two entries, takes a cursor over the full range, steps forward twice and back once.
     *
     * @return the key the cursor then stands on
     */
    public long cursorProbe() {
        putEntry(1L, 1L, false);
        putEntry(2L, 2L, false);
        final LongLongSkipListCursor cursor = newEntryCursor(Long.MIN_VALUE, Long.MAX_VALUE);
        cursor.moveNext();
        cursor.moveNext();
        cursor.movePrevious();
        return cursor.key();
    }
}
