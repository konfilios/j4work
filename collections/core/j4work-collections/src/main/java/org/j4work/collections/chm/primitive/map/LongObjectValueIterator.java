// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.Traverser;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.jspecify.annotations.Nullable;

/**
 * Iterates over the values of a {@code long}-keyed map, in no particular order; a primitive value is not boxed.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, as {@link Traverser}: one node ahead of the caller. The value returned is the
 *       one the node held when the iterator reached it.</li>
 *   <li><b>Write path:</b> none; {@code remove()} is not supported.</li>
 *   <li><b>Memory:</b> one iterator per call to {@code valueIterator()}.</li>
 *   <li><b>Ordering:</b> as {@link Traverser}.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent: reflects the map at some point at or after the iterator's
 *       creation; never throws {@code ConcurrentModificationException}.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> continues across a resize without repeats or gaps.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>{@code next()} throws {@code NoSuchElementException} exactly when {@code hasNext()} is false.</li>
 * </ul>
 *
 * @param <V> the value type
 */
final class LongObjectValueIterator<V> extends Traverser implements Iterator<V> {

    LongObjectValueIterator(@Nullable HashNode[] table, int size, int index, int limit) {
        super(table, size, index, limit);
        advance();
    }

    @Override
    public boolean hasNext() {
        return nextNode != null;
    }

    @Override
    public V next() {
        final HashNode node = nextNode;
        if (node == null) {
            throw new NoSuchElementException("the iterator has no more values");
        }
        advance();
        final LongObjectNode<V> valued = LongObjectNode.boundary(node);
        return valued.value;
    }
}
