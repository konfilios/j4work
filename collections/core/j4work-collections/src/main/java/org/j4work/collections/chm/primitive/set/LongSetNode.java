// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.set;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.primitive.LongKeyedNode;
import org.jspecify.annotations.Nullable;

/**
 * An element of a {@code long} set: {@link LongKeyedNode} and nothing else, because a set has no payload. The class
 * is empty on purpose: it gives the set layer a cast to a final class at its boundary, as {@code SetNode} does for the
 * object set, and the copy of a resize a final receiver.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> a hit is a hash and a key comparison with {@code ==}, with no value to load.</li>
 *   <li><b>Memory:</b> header + hash + next + key; the node layout rule has the sizes under each model.</li>
 *   <li><b>Write path, ordering, iteration consistency, size(), resize behaviour:</b> as for
 *       {@code ElementNode}.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The key (the element) is any {@code long}: the node has no absent marker.</li>
 * </ul>
 */
final class LongSetNode extends LongKeyedNode {

    public LongSetNode(int hash, long key, @Nullable ElementNode next) {
        super(hash, key, next);
    }

    @Override
    public LongSetNode copyWithNext(@Nullable ElementNode following) {
        return new LongSetNode(hash, key, following);
    }

    /**
     * The boundary cast of a chain: views a node the core handed to the layer as the {@code LongSetNode} it is.
     * Every normal node of a {@code LongConcurrentHashSet} is one.
     */
    static LongSetNode boundary(HashNode node) {
        return (LongSetNode) node;
    }

    /**
     * As {@link #boundary}, for the link to the next node of a chain: null (the end of the chain) stays null.
     */
    @Nullable
    static LongSetNode boundaryOrNull(@Nullable HashNode node) {
        return (LongSetNode) node;
    }
}
