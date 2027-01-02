// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;

/**
 * A sorted map adapter that counts more entries in a range than a walk of the range meets. A view of it is in the state
 * of a view whose map shrinks between the count and the walk, but always and without a second thread.
 */
class OvercountingLong2DoubleSkipListMap extends FastutilLong2DoubleConcurrentSkipListMap {

    static final int SURPLUS = 5;

    private static final long serialVersionUID = 1L;

    OvercountingLong2DoubleSkipListMap(Long2DoubleMap entries) {
        super(entries);
    }

    @Override
    long countBetween(long firstKey, long lastKey) {
        return super.countBetween(firstKey, lastKey) + SURPLUS;
    }
}
