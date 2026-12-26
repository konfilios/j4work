// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.Iterator;

/**
 * An iterator over the values of a skip list map in the ascending order of their keys; weakly consistent, and it
 * cannot remove. Each value is the one the walk read from its node when it positioned itself on it; the walk never
 * shows a value that is null.
 *
 * @param <V> the value type
 */
class LongObjectSkipListValueIterator<V> implements Iterator<V> {

    private final LongObjectSkipListWalker<V> walker;

    LongObjectSkipListValueIterator(LongObjectSkipListWalker<V> walker) {
        this.walker = walker;
    }

    @Override
    public boolean hasNext() {
        return walker.hasNext();
    }

    @Override
    public V next() {
        walker.nextNode();
        return walker.takenValue();
    }
}
