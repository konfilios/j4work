package org.j4work.collections.chm.extension;

import org.j4work.collections.skiplist.primitive.map.AbstractIntObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntObjectSkipListCursor;
import org.jspecify.annotations.Nullable;

/**
 * A subclass of {@link AbstractIntObjectConcurrentSkipListMap} written outside its package: it proves that the base can
 * be extended from a package that is not its own.
 */
public class OutsideIntObjectSkipListMap extends AbstractIntObjectConcurrentSkipListMap<String> {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideIntObjectSkipListMap() {
        super();
    }

    /**
     * Calls {@code putEntry} and then {@code findEntryValue} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    @Nullable
    public String probe() {
        putEntry(1, "one", false);
        return findEntryValue(1);
    }

    /**
     * Puts two entries, takes a cursor over the full range, steps forward twice and back once.
     *
     * @return the key the cursor then stands on
     */
    public int cursorProbe() {
        putEntry(1, "one", false);
        putEntry(2, "two", false);
        final IntObjectSkipListCursor<String> cursor = newEntryCursor(Integer.MIN_VALUE, Integer.MAX_VALUE);
        cursor.moveNext();
        cursor.moveNext();
        cursor.movePrevious();
        return cursor.key();
    }
}
