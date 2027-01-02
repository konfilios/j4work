// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.Int2IntMap;

/**
 * A sorted map adapter that counts more entries in a range than a walk of the range meets. A view of it is in the state
 * of a view whose map shrinks between the count and the walk, but always and without a second thread.
 */
class OvercountingInt2IntSkipListMap extends FastutilInt2IntConcurrentSkipListMap {

    static final int SURPLUS = 5;

    private static final long serialVersionUID = 1L;

    OvercountingInt2IntSkipListMap(Int2IntMap entries) {
        super(entries);
    }

    @Override
    long countBetween(int firstKey, int lastKey) {
        return super.countBetween(firstKey, lastKey) + SURPLUS;
    }
}
