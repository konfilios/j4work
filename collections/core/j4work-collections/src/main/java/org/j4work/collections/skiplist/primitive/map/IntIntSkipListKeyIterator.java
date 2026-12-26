// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;

/**
 * An ascending, weakly consistent iterator over the keys of a skip list map, without boxing. It cannot remove.
 */
class IntIntSkipListKeyIterator implements PrimitiveIterator.OfInt {

    private final IntIntSkipListWalker walker;

    IntIntSkipListKeyIterator(IntIntSkipListWalker walker) {
        this.walker = walker;
    }

    @Override
    public boolean hasNext() {
        return walker.hasNext();
    }

    @Override
    public int nextInt() {
        return walker.nextNode().key;
    }
}
