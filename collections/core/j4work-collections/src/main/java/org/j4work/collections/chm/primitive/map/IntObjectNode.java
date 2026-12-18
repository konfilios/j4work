// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.primitive.IntKeyedNode;
import org.jspecify.annotations.Nullable;

/**
 * A {@code int}-keyed element with an object value: {@link IntKeyedNode} plus a volatile {@code value}, as
 * {@code MapNode} adds the value to {@code KeyedNode}.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> the key comparison is {@code ==}; the value is a volatile read.</li>
 *   <li><b>Memory:</b> header + hash + next + key + value; the node layout rule has the sizes under each model.</li>
 *   <li><b>Write path, ordering, iteration consistency, size(), resize behaviour:</b> as for
 *       {@code ElementNode}.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The value is never null.</li>
 * </ul>
 *
 * @param <V> the value type
 */
final class IntObjectNode<V> extends IntKeyedNode {

    public volatile V value;

    public IntObjectNode(int hash, int key, V value, @Nullable ElementNode next) {
        super(hash, key, next);
        this.value = value;
    }

    @Override
    public IntObjectNode<V> copyWithNext(@Nullable ElementNode following) {
        return new IntObjectNode<>(hash, key, value, following);
    }

    /**
     * The boundary cast of a chain: views a node the core handed to the layer as the {@code IntObjectNode} it is.
     * Every normal node of a {@code IntObjectConcurrentHashMap} is one, and the value type is not derivable from a
     * node, so the layer states it here once.
     */
    static <V> IntObjectNode<V> boundary(HashNode node) {
        // the value type is not derivable from a node; the layer knows it
        @SuppressWarnings("unchecked") final IntObjectNode<V> typed = (IntObjectNode<V>) node;
        return typed;
    }

    /**
     * As {@link #boundary}, for the link to the next node of a chain: null (the end of the chain) stays null.
     */
    @Nullable
    static <V> IntObjectNode<V> boundaryOrNull(@Nullable HashNode node) {
        // as above
        @SuppressWarnings("unchecked") final IntObjectNode<V> typed = (IntObjectNode<V>) node;
        return typed;
    }
}
