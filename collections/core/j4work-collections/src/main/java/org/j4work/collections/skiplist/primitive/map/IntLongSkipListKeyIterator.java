// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;

/**
 * An ascending, weakly consistent iterator over the keys of a skip list map, without boxing. It cannot remove.
 */
class IntLongSkipListKeyIterator implements PrimitiveIterator.OfInt {

    private final IntLongSkipListWalker walker;

    IntLongSkipListKeyIterator(IntLongSkipListWalker walker) {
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
