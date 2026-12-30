package org.j4work.collections.chm.extension;

import org.j4work.collections.skiplist.primitive.map.AbstractLongObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectSkipListCursor;
import org.jspecify.annotations.Nullable;

/**
 * A subclass of {@link AbstractLongObjectConcurrentSkipListMap} written outside its package: it proves that the base
 * can be extended from a package that is not its own.
 */
public class OutsideLongObjectSkipListMap extends AbstractLongObjectConcurrentSkipListMap<String> {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideLongObjectSkipListMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    @Nullable
    public String probe() {
        putEntry(1L, "one", false);
        return findEntryValue(1L);
    }

    /**
     * Puts two entries, takes a cursor over the full range, steps forward twice and back once.
     *
     * @return the key the cursor then stands on
     */
    public long cursorProbe() {
        putEntry(1L, "one", false);
        putEntry(2L, "two", false);
        final LongObjectSkipListCursor<String> cursor = newEntryCursor(Long.MIN_VALUE, Long.MAX_VALUE);
        cursor.moveNext();
        cursor.moveNext();
        cursor.movePrevious();
        return cursor.key();
    }
}
