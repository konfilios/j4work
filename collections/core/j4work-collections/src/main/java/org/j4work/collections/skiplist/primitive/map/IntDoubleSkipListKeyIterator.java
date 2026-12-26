// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.PrimitiveIterator;

/**
 * An ascending, weakly consistent iterator over the keys of a skip list map, without boxing. It cannot remove.
 */
class IntDoubleSkipListKeyIterator implements PrimitiveIterator.OfInt {

    private final IntDoubleSkipListWalker walker;

    IntDoubleSkipListKeyIterator(IntDoubleSkipListWalker walker) {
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
