package org.j4work.collections.chm.extension;

import org.j4work.collections.skiplist.primitive.set.AbstractIntConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.set.IntSkipListCursor;

/**
 * A subclass of {@link AbstractIntConcurrentSkipListSet} written outside its package: it proves that the base can
 * be extended from a package that is not its own.
 */
public class OutsideIntSkipListSet extends AbstractIntConcurrentSkipListSet {

    /**
     * Creates an empty instance through the protected no-argument constructor of the base.
     */
    public OutsideIntSkipListSet() {
        super();
    }

    /**
     * Calls {@code addElement} and then {@code containsElement} of the base and returns what the second one reads.
     *
     * @return what the write put
     */
    public boolean probe() {
        addElement(1);
        return containsElement(1);
    }

    /**
     * Puts two elements, takes a cursor over the full range, steps forward twice and back once.
     *
     * @return the element the cursor then stands on
     */
    public int cursorProbe() {
        addElement(1);
        addElement(2);
        final IntSkipListCursor cursor = newElementCursor(Integer.MIN_VALUE, Integer.MAX_VALUE);
        cursor.moveNext();
        cursor.moveNext();
        cursor.movePrevious();
        return cursor.element();
    }
}
