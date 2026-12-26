// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;

/**
 * An iterator over the values of a skip list map in the ascending order of their keys, without boxing; weakly
 * consistent, and it cannot remove. Each value is read when {@code nextInt} is called.
 */
class LongIntSkipListValueIterator implements PrimitiveIterator.OfInt {

    private final LongIntSkipListWalker walker;

    LongIntSkipListValueIterator(LongIntSkipListWalker walker) {
        this.walker = walker;
    }

    @Override
    public boolean hasNext() {
        return walker.hasNext();
    }

    @Override
    public int nextInt() {
        return walker.nextNode().value;
    }
}
