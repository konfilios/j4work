// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.primitive.IntKeyedNode;
import org.jspecify.annotations.Nullable;

/**
 * A {@code int}-keyed element with a {@code long} value: {@link IntKeyedNode} plus a volatile {@code value}
 * that is the primitive itself, so a mapping costs no box.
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
 *   <li>Every {@code long} is a storable value: the node has no absent marker.</li>
 * </ul>
 */
final class IntLongNode extends IntKeyedNode {

    public volatile long value;

    public IntLongNode(int hash, int key, long value, @Nullable ElementNode next) {
        super(hash, key, next);
        this.value = value;
    }

    @Override
    public IntLongNode copyWithNext(@Nullable ElementNode following) {
        return new IntLongNode(hash, key, value, following);
    }

    /**
     * The boundary cast of a chain: views a node the core handed to the layer as the {@code IntLongNode} it is.
     * Every normal node of a {@code IntLongConcurrentHashMap} is one.
     */
    static IntLongNode boundary(HashNode node) {
        return (IntLongNode) node;
    }

    /**
     * As {@link #boundary}, for the link to the next node of a chain: null (the end of the chain) stays null.
     */
    @Nullable
    static IntLongNode boundaryOrNull(@Nullable HashNode node) {
        return (IntLongNode) node;
    }
}
