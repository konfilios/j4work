package org.j4work.collections.benchmarks.jmh.sorted;

import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import org.j4work.collections.skiplist.primitive.set.LongSkipListCursor;

/**
 * The library's long skip list set, with the protected cursor over a range of elements made reachable: it is the walk
 * the fastutil adapter is built on, which {@link LibrarySortedArm} measures. It overrides nothing.
 */
public class LongCursorSet extends LongConcurrentSkipListSet {

    private static final long serialVersionUID = 1L;

    /**
     * Returns a new cursor over the elements from {@code firstElement} to {@code lastElement}, both inclusive.
     *
     * @param firstElement the first element of the range
     * @param lastElement the last element of the range
     * @return a cursor that stands before the first element
     */
    public LongSkipListCursor cursor(long firstElement, long lastElement) {
        return newElementCursor(firstElement, lastElement);
    }
}
