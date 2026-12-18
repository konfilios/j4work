package org.j4work.collections.chm.generic.map;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Function;
import org.j4work.collections.chm.internal.bin.KeyedNodes;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.table.Traverser;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Iterates over the mappings of an {@link AbstractConcurrentHashMap}, in no particular order, and hands out what a
 * projection makes of each node: its key, its value or an immutable entry. One class serves the three iterator
 * operations of the base, which differ only in that projection.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, as {@link Traverser}: one node ahead of the caller.</li>
 *   <li><b>Write path:</b> none; {@code remove()} is not supported, a binding removes through the map's
 *       operations.</li>
 *   <li><b>Memory:</b> the traverser's fields and the projection; an entry projection allocates one small immutable
 *       entry per element returned.</li>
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
 *   <li>The projection sees a node only once, when {@code next()} returns it, so an entry is a snapshot of the key and
 *       the value read at that moment.</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <T> the type of what the iterator returns
 */
class MapNodeIterator<K, T> extends Traverser implements Iterator<T> {

    private final Function<KeyedNode<K>, T> projection;

    MapNodeIterator(@Nullable HashNode[] table, Function<KeyedNode<K>, T> projection) {
        super(table, table.length, 0, table.length);
        this.projection = projection;
        advance();
    }

    @Override
    public boolean hasNext() {
        return nextNode != null;
    }

    @Override
    public T next() {
        final KeyedNode<K> returned = KeyedNodes.boundaryOrNull(nextNode);
        if (returned == null) {
            throw new NoSuchElementException("the mappings are exhausted");
        }
        advance();
        return projection.apply(returned);
    }
}
