// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.primitive.LongKeyedNode;
import org.jspecify.annotations.Nullable;

/**
 * A {@code long}-keyed element with a {@code double} value: {@link LongKeyedNode} plus a volatile {@code value}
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
 *   <li>Every {@code double} is a storable value: the node has no absent marker.</li>
 * </ul>
 */
final class LongDoubleNode extends LongKeyedNode {

    public volatile double value;

    public LongDoubleNode(int hash, long key, double value, @Nullable ElementNode next) {
        super(hash, key, next);
        this.value = value;
    }

    @Override
    public LongDoubleNode copyWithNext(@Nullable ElementNode following) {
        return new LongDoubleNode(hash, key, value, following);
    }

    /**
     * The boundary cast of a chain: views a node the core handed to the layer as the {@code LongDoubleNode} it is.
     * Every normal node of a {@code LongDoubleConcurrentHashMap} is one.
     */
    static LongDoubleNode boundary(HashNode node) {
        return (LongDoubleNode) node;
    }

    /**
     * As {@link #boundary}, for the link to the next node of a chain: null (the end of the chain) stays null.
     */
    @Nullable
    static LongDoubleNode boundaryOrNull(@Nullable HashNode node) {
        return (LongDoubleNode) node;
    }
}
