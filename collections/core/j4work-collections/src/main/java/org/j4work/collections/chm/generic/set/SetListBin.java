package org.j4work.collections.chm.generic.set;

import org.j4work.collections.chm.internal.table.BinUpdate;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.bin.ListBin;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The updates of a set's bucket that is a plain chain, run under the bucket lock by {@code ObjectConcurrentHashSet}:
 * add and remove, each also in a form that reports the stored element. Each walks the chain once and reports what it
 * did as a {@link BinUpdate} (the plain forms have no result value, so the update's size delta says whether the set
 * changed).
 *
 * <p>All methods run with the monitor of the bucket's first node held, after the caller has re-checked that the node
 * is still the bucket's first.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (readers do not lock).</li>
 *   <li><b>Write path:</b> O(length of the chain) under the bucket lock.</li>
 *   <li><b>Memory:</b> a new 24-byte node per added element; removing allocates nothing.</li>
 *   <li><b>Ordering:</b> links are volatile writes: a reader sees a node only fully constructed. New nodes are only
 *       ever appended.</li>
 *   <li><b>Iteration consistency:</b> an unlinked node still points to its old successor, so a traversal standing
 *       on it carries on.</li>
 *   <li><b>size():</b> reported as {@code sizeDelta}; the caller applies it after releasing the lock.</li>
 *   <li><b>Resize behaviour:</b> a chain is never changed once its bucket has moved (a forwarding node is there).</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The first node of a locked bucket is the lock; the caller re-checks it is still first after acquiring it.</li>
 * </ul>
 */
final class SetListBin {

    private SetListBin() {
    }

    /**
     * add: appends a new node unless the element is already in the chain.
     */
    public static <E> BinUpdate<Void> add(HashNode first, int hash, E element) {
        SetNode<E> node = SetNodes.boundary(first);
        int visited = 1;
        while (true) {
            if (node.matches(hash, element)) {
                return BinUpdate.unchanged(visited);
            }
            // caller holds the bin lock: the chain cannot change under this walk, and the loop ends at a match or at
            // the last node
            final SetNode<E> following = SetNodes.boundaryOrNull(node.next); // volatile: read exactly once
            if (following == null) {
                node.next = new SetNode<>(hash, element);
                return new BinUpdate<>(null, 1, visited);
            }
            node = following;
            visited++;
        }
    }

    /**
     * remove: unlinks the node of the element if it is in the chain.
     */
    public static <E> BinUpdate<Void> remove(@Nullable HashNode[] table, int index, HashNode first, int hash,
            Object element) {
        SetNode<E> predecessor = null;
        SetNode<E> node = SetNodes.boundary(first);
        while (node != null) {
            if (node.matches(hash, element)) {
                ListBin.unlink(table, index, predecessor, node);
                return new BinUpdate<>(null, -1, 0);
            }
            predecessor = node;
            node = SetNodes.boundaryOrNull(node.next); // volatile: read exactly once
        }
        return BinUpdate.unchanged(0);
    }

    /**
     * addOrGet: as {@link #add}, but the update's result is the stored element: the argument if it was appended, the
     * equal element of the chain if there was one. Walks the chain as {@link #add} does.
     */
    public static <E> BinUpdate<E> addOrGet(HashNode first, int hash, E element) {
        SetNode<E> node = SetNodes.boundary(first);
        int visited = 1;
        while (true) {
            if (node.matches(hash, element)) {
                return new BinUpdate<>(node.key, 0, visited);
            }
            // caller holds the bin lock: the chain cannot change under this walk, and the loop ends at a match or at
            // the last node
            final SetNode<E> following = SetNodes.boundaryOrNull(node.next); // volatile: read exactly once
            if (following == null) {
                node.next = new SetNode<>(hash, element);
                return new BinUpdate<>(element, 1, visited);
            }
            node = following;
            visited++;
        }
    }

    /**
     * removeAndGet: as {@link #remove}, but returns the element that was stored in the unlinked node, or null if the
     * chain held no equal element. It creates no {@link BinUpdate}: a removal that found an element changed the size
     * by exactly -1 and left a bin length of 0, so the element alone tells the caller everything.
     */
    @Nullable
    public static <E> E removeAndGet(@Nullable HashNode[] table, int index, HashNode first, int hash,
            Object element) {
        SetNode<E> predecessor = null;
        SetNode<E> node = SetNodes.boundary(first);
        while (node != null) {
            if (node.matches(hash, element)) {
                ListBin.unlink(table, index, predecessor, node);
                return node.key;
            }
            predecessor = node;
            node = SetNodes.boundaryOrNull(node.next); // volatile: read exactly once
        }
        return null;
    }
}
