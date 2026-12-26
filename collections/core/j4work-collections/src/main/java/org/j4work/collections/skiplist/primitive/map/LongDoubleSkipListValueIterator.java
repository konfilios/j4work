// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;

/**
 * An iterator over the values of a skip list map in the ascending order of their keys, without boxing; weakly
 * consistent, and it cannot remove. Each value is read when {@code nextDouble} is called.
 */
class LongDoubleSkipListValueIterator implements PrimitiveIterator.OfDouble {

    private final LongDoubleSkipListWalker walker;

    LongDoubleSkipListValueIterator(LongDoubleSkipListWalker walker) {
        this.walker = walker;
    }

    @Override
    public boolean hasNext() {
        return walker.hasNext();
    }

    @Override
    public double nextDouble() {
        return walker.nextNode().value;
    }
}
