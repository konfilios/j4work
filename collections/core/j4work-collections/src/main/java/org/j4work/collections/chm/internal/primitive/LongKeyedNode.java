// Generated; do not edit by hand.

package org.j4work.collections.chm.internal.primitive;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>An element of a {@code long}-keyed table: the primitive key, linked into the chain of its bucket. It is the
 * {@code long}-keyed counterpart of {@code KeyedNode}: it holds only the key, and extends {@link ElementNode} and
 * not {@code KeyedNode}, because its key is not an object.
 *
 * <p><b>Extender contract.</b> A structure that stores a value with the key subclasses this class: a value kind is a
 * subclass ({@link LongObjectNode} for an object value, {@link LongLongNode} for a {@code long} value, and so
 * on), and a set node adds nothing. Keep {@code hash} the
 * non-negative spread of the key and implement {@link #copyWithNext} so that a copy carries the value.
 *
 * <p><b>Why the copy methods are abstract, and why a set has empty subclasses.</b> The copy methods are abstract so
 * that every node that carries a payload is forced by the compiler to copy it: a resize copies nodes through them
 * without knowing what they hold, and a concrete default would silently drop the value. A payload-free node such as
 * a set element therefore still has its own empty final subclass, which also gives each copy site two final receivers
 * per table kind and gives the layer a cast to a final class at its boundary.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code key} is final and compared with {@code ==}; no boxing, no {@code equals}.</li>
 *   <li><b>Memory:</b> header + hash + next + key; a subclass adds its value, and the node layout rule has the sizes
 *       under each model.</li>
 *   <li><b>Write path, ordering, iteration consistency, size(), resize behaviour:</b> as for {@code ElementNode}.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The hash is the spread of the key and is non-negative.</li>
 * </ul>
 */
public abstract class LongKeyedNode extends ElementNode {

    public final long key;

    protected LongKeyedNode(int hash, long key, @Nullable ElementNode next) {
        super(hash);
        this.key = key;
        this.next = next;
    }

    /**
     * Returns whether this node's key is {@code lookupKey}.
     */
    public final boolean hasKey(long lookupKey) {
        return key == lookupKey;
    }

    /**
     * Returns whether this node has the given spread hash and the given key.
     */
    public final boolean matches(int lookupHash, long lookupKey) {
        return hash == lookupHash && key == lookupKey;
    }

    /**
     * Finds the node for a {@link Long} key in the chain that starts at this node; null means "not found". The key
     * arrives boxed because {@code HashNode.find(int, Object)} is object-keyed: the one boxing point of a
     * {@code long}-keyed map, taken only while a bucket is moving.
     */
    @Override
    @Nullable
    public ElementNode find(int lookupHash, @Nullable Object lookupKey) {
        if (!(lookupKey instanceof Long boxed)) {
            return null;
        }
        final long wanted = boxed;
        LongKeyedNode current = this;
        while (current != null) {
            if (current.matches(lookupHash, wanted)) {
                return current;
            }
            // a chain of a long-keyed table links only long-keyed nodes
            current = (LongKeyedNode) current.next;
        }
        return null;
    }

    @Override
    public abstract LongKeyedNode copyWithNext(@Nullable ElementNode following);
}
