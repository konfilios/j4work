// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;

/**
 * A descending, weakly consistent iterator over the keys of a skip list map, without boxing. It cannot remove.
 */
class LongObjectSkipListDescendingKeyIterator<V> implements PrimitiveIterator.OfLong {

    private final LongObjectSkipListDescendingWalker<V> walker;

    LongObjectSkipListDescendingKeyIterator(LongObjectSkipListDescendingWalker<V> walker) {
        this.walker = walker;
    }

    @Override
    public boolean hasNext() {
        return walker.hasNext();
    }

    @Override
    public long nextLong() {
        return walker.nextNode().key;
    }
}
