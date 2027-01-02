package org.j4work.collections.benchmarks.jmh.sorted;

import org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.LongLongSkipListCursor;

/**
 * The library's long-to-long skip list map, with the protected cursor over a range of keys made reachable: it is the
 * walk the fastutil adapter is built on, which {@link LibrarySortedArm} measures. It overrides nothing.
 */
public class LongLongCursorMap extends LongLongConcurrentSkipListMap {

    private static final long serialVersionUID = 1L;

    /**
     * Returns a new cursor over the mappings of the keys from {@code firstKey} to {@code lastKey}, both inclusive.
     *
     * @param firstKey the first key of the range
     * @param lastKey the last key of the range
     * @return a cursor that stands before the first key
     */
    public LongLongSkipListCursor cursor(long firstKey, long lastKey) {
        return newEntryCursor(firstKey, lastKey);
    }
}
