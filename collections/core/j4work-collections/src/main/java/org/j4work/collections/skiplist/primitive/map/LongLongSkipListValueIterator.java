// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;

/**
 * An iterator over the values of a skip list map in the ascending order of their keys, without boxing; weakly
 * consistent, and it cannot remove. Each value is read when {@code nextLong} is called.
 */
class LongLongSkipListValueIterator implements PrimitiveIterator.OfLong {

    private final LongLongSkipListWalker walker;

    LongLongSkipListValueIterator(LongLongSkipListWalker walker) {
        this.walker = walker;
    }

    @Override
    public boolean hasNext() {
        return walker.hasNext();
    }

    @Override
    public long nextLong() {
        return walker.nextNode().value;
    }
}
