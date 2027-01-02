// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

/**
 * A sorted set adapter that counts more elements in a range than a walk of the range meets. A view of it is in the
 * state of a view whose set shrinks between the count and the walk, but always and without a second thread.
 */
class OvercountingLongSkipListSet extends FastutilLongConcurrentSkipListSet {

    static final int SURPLUS = 5;

    private static final long serialVersionUID = 1L;

    OvercountingLongSkipListSet(long[] elements) {
        super(elements);
    }

    @Override
    long countBetween(long firstElement, long lastElement) {
        return super.countBetween(firstElement, lastElement) + SURPLUS;
    }
}
