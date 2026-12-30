package org.j4work.collections.chm.extension;

import org.j4work.collections.skiplist.primitive.set.AbstractLongConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.set.LongSkipListCursor;

/**
 * A subclass of {@link AbstractLongConcurrentSkipListSet} written outside its package: it proves that the base can
 * be extended from a package that is not its own.
 */
public class OutsideLongSkipListSet extends AbstractLongConcurrentSkipListSet {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideLongSkipListSet() {
        super();
    }

    /**
     * Calls {@code addElement} and then {@code containsElement} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public boolean probe() {
        addElement(1L);
        return containsElement(1L);
    }

    /**
     * Puts two elements, takes a cursor over the full range, steps forward twice and back once.
     *
     * @return the element the cursor then stands on
     */
    public long cursorProbe() {
        addElement(1L);
        addElement(2L);
        final LongSkipListCursor cursor = newElementCursor(Long.MIN_VALUE, Long.MAX_VALUE);
        cursor.moveNext();
        cursor.moveNext();
        cursor.movePrevious();
        return cursor.element();
    }
}
