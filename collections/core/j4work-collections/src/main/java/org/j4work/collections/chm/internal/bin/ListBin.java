package org.j4work.collections.chm.internal.bin;

import static org.j4work.collections.chm.internal.bin.TableAccess.setNodeAt;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>What every update of a bucket that is a plain chain has in common, whatever the nodes carry: unlinking a
 * node and rebuilding a chain from tree nodes. The updates that touch a payload are {@code MapListBin} (and the
 * set's counterpart).
 *
 * <p>All methods run with the monitor of the bucket's first node held, after the caller has re-checked that
 * the node is still the bucket's first.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (readers do not lock).</li>
 *   <li><b>Write path:</b> O(length of the chain) under the bucket lock; a long-running user function in a
 *       compute method stalls every other writer of the bucket.</li>
 *   <li><b>Memory:</b> a new node per inserted mapping; replacing a value allocates nothing.</li>
 *   <li><b>Ordering:</b> values and links are volatile writes: a reader sees a node only fully constructed,
 *       and sees a new value as soon as it is written. New nodes are only ever appended.</li>
 *   <li><b>Iteration consistency:</b> appending and in-place replacement keep concurrent traversals valid; an
 *       unlinked node still points to its old successor, so a traversal standing on it carries on.</li>
 *   <li><b>size():</b> reported as {@code sizeDelta}; the caller applies it after releasing the lock.</li>
 *   <li><b>Resize behaviour:</b> a chain is never changed once its bucket has moved (a forwarding node is there).</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The first node of a locked bucket is the lock; the caller re-checks it is still first after acquiring it.</li>
 *   <li>A compute function that adds a mapping to the same bucket is detected (the chain's last node grew) and
 *       fails with "Recursive update".</li>
 * </ul>
 */
public final class ListBin {

    public static final String RECURSIVE_UPDATE = "Recursive update";

    private ListBin() {
    }

    /**
     * Unlinks {@code node}; {@code predecessor} is the node before it, null if it is the bucket's first.
     */
    public static void unlink(@Nullable HashNode[] table, int index, @Nullable ElementNode predecessor,
            ElementNode node) {
        final ElementNode following = node.next;
        if (predecessor != null) {
            // callers hold the bin lock; a lock-free reader either still sees the node or already skips it, and a
            // removed node keeps its own next, so a reader standing on it can continue
            predecessor.next = following;
        } else {
            // removing the head publishes the new head with a release write
            setNodeAt(table, index, following);
        }
    }

    /**
     * Returns a chain of plain nodes holding copies of the elements of a chain of tree nodes.
     */
    @Nullable
    public static ElementNode untreeify(@Nullable ElementNode first) {
        ElementNode head = null;
        ElementNode tail = null;
        for (ElementNode node = first; node != null; node = node.next) {
            final ElementNode copy = node.copyWithNext(null);
            if (tail == null) {
                head = copy;
            } else {
                tail.next = copy;
            }
            tail = copy;
        }
        return head;
    }
}
