// Generated; do not edit by hand.

package org.j4work.collections.chm.internal.primitive;

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.Traverser;
import java.util.NoSuchElementException;
import java.util.PrimitiveIterator;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Iterates over the {@code int} keys of a {@code int}-keyed map, in no particular order, without boxing them.
 * It depends on the key type only, so every map keyed by {@code int} uses it whatever its value kind.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, as {@link Traverser}: one node ahead of the caller.</li>
 *   <li><b>Write path:</b> none; {@code remove()} is not supported, because a primitive map has no removal that is
 *       safe against a concurrent replacement of the key's value.</li>
 *   <li><b>Memory:</b> one iterator per call to {@code keyIterator()}.</li>
 *   <li><b>Ordering:</b> as {@link Traverser}.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent: reflects the map at some point at or after the iterator's
 *       creation; never throws {@code ConcurrentModificationException}.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> continues across a resize without repeats or gaps.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>{@code nextInt()} throws {@code NoSuchElementException} exactly when {@code hasNext()} is false.</li>
 * </ul>
 */
public final class IntKeyIterator extends Traverser implements PrimitiveIterator.OfInt {

    public IntKeyIterator(@Nullable HashNode[] table, int size, int index, int limit) {
        super(table, size, index, limit);
        advance();
    }

    @Override
    public boolean hasNext() {
        return nextNode != null;
    }

    @Override
    public int nextInt() {
        // a chain of a int-keyed table links only int-keyed nodes
        final IntKeyedNode node = (IntKeyedNode) nextNode;
        if (node == null) {
            throw new NoSuchElementException("the iterator has no more keys");
        }
        advance();
        return node.key;
    }
}
