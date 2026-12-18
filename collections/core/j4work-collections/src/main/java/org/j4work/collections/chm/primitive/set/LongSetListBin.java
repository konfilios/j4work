// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.set;

import static org.j4work.collections.chm.primitive.set.LongSetNode.boundary;
import static org.j4work.collections.chm.primitive.set.LongSetNode.boundaryOrNull;

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.bin.ListBin;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>What a {@code LongConcurrentHashSet} shares on one bucket, which is always a chain: this layer never
 * treeifies. The counterpart of {@code SetListBin} for a {@code long} element. {@code add} and {@code remove} are
 * written in the set itself, so that what they found stays in local variables of the operation and no object is
 * created to carry it; this class holds the lock-free {@code contains} and the walk that finds the element or the
 * last node.
 *
 * <p>{@code findOrLast} runs with the monitor of the bucket's first node held, after the caller has
 * re-checked that the node is still the bucket's first. {@code contains} is the lock-free walk of a reader.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code contains} walks the chain without a lock, one cast to {@link LongSetNode} per node
 *       visited.</li>
 *   <li><b>Write path:</b> O(length of the chain) under the bucket lock.</li>
 *   <li><b>Memory:</b> a new node per inserted element; nothing else is allocated.</li>
 *   <li><b>Ordering:</b> links are volatile writes: a reader sees a node only fully constructed. New nodes are only
 *       ever appended.</li>
 *   <li><b>Iteration consistency:</b> appending keeps concurrent traversals valid; an unlinked node still points to
 *       its old successor, so a traversal standing on it carries on.</li>
 *   <li><b>size():</b> a local of the operation; it is applied after the lock is released.</li>
 *   <li><b>Resize behaviour:</b> a chain is never changed once its bucket has moved (a forwarding node is there).</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The first node of a locked bucket is the lock; the caller re-checks it is still first after acquiring it.</li>
 * </ul>
 */
final class LongSetListBin {

    /**
     * The bucket length that asks {@code addCount} for the total only after a chain of two nodes or more.
     */
    static final int LONGER_BIN_LENGTH = 2;

    /**
     * The bucket length reported for an append to a chain of one node: the resize check, but not the total.
     */
    static final int ONE_NODE_BIN_LENGTH = 1;

    /**
     * Returns the bucket length to report to {@code addCount} for an append after a walk of the chain.
     */
    static int appendBinLength(boolean longChain) {
        return longChain ? LONGER_BIN_LENGTH : ONE_NODE_BIN_LENGTH;
    }

    private LongSetListBin() {
    }

    /**
     * Returns whether the chain that starts at {@code first} holds the element; takes no lock.
     */
    static boolean contains(HashNode first, int hash, long element) {
        LongSetNode node = boundary(first);
        while (node != null) {
            if (node.matches(hash, element)) {
                return true;
            }
            node = boundaryOrNull(node.next); // volatile: read exactly once
        }
        return false;
    }

    /**
     * Returns the node that holds the element in the chain that starts at {@code first}, or its last node.
     */
    static LongSetNode findOrLast(HashNode first, int hash, long element) {
        LongSetNode node = boundary(first);
        while (!node.matches(hash, element)) {
            // caller holds the bin lock: the chain cannot change under this walk
            final LongSetNode following = boundaryOrNull(node.next); // volatile: read exactly once
            if (following == null) {
                return node;
            }
            node = following;
        }
        return node;
    }

    /**
     * Appends the element after {@code found} unless {@code found} holds it; returns whether it was appended.
     */
    static boolean appendIfAbsent(LongSetNode found, int hash, long element) {
        if (found.matches(hash, element)) {
            return false;
        }
        found.next = new LongSetNode(hash, element, null);
        return true;
    }

    /**
     * Unlinks the element if the chain holds it; returns whether it did.
     */
    static boolean removeIfPresent(@Nullable HashNode[] table, int index, HashNode first, int hash,
            long element) {
        LongSetNode predecessor = null;
        LongSetNode node = boundary(first);
        while (node != null && !node.matches(hash, element)) {
            predecessor = node;
            node = boundaryOrNull(node.next); // volatile: read exactly once
        }
        if (node == null) {
            return false;
        }
        ListBin.unlink(table, index, predecessor, node);
        return true;
    }
}
