// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;

/**
 * An ascending, weakly consistent iterator over the keys of a skip list map, without boxing. It cannot remove.
 */
class LongIntSkipListKeyIterator implements PrimitiveIterator.OfLong {

    private final LongIntSkipListWalker walker;

    LongIntSkipListKeyIterator(LongIntSkipListWalker walker) {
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
