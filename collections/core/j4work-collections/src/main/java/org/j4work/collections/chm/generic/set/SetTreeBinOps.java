package org.j4work.collections.chm.generic.set;

import static org.j4work.collections.chm.internal.table.BinUpdate.TREE_BIN_LENGTH;

import org.j4work.collections.chm.internal.table.BinUpdate;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.internal.table.TreeNode;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The updates of a set's bucket that is a {@link TreeBin}, mirroring {@link SetListBin}: add and remove, each also
 * in a form that reports the stored element. Each looks the element up in the tree, changes the tree through the
 * bin's own operations, and reports what it did as a {@link BinUpdate}.
 *
 * <p>All methods run with the monitor of the bin held, after the caller has re-checked that it is still the bucket's
 * first node. The read-write lock inside the {@link TreeBin} is taken by the bin only for the rebalancing step.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (readers do not take the bucket lock).</li>
 *   <li><b>Write path:</b> O(log n) under the bucket lock, plus a short wait for readers when rebalancing.</li>
 *   <li><b>Memory:</b> a new tree node per added element; {@code add} builds the candidate node before the descent,
 *       so an element that is already there costs one dropped allocation, on the rare path of a tree bucket.</li>
 *   <li><b>Ordering:</b> as {@link SetListBin}; the list form that readers may walk is kept consistent by the bin.</li>
 *   <li><b>Iteration consistency:</b> as {@link SetListBin}: iterators walk the list form.</li>
 *   <li><b>size():</b> reported as {@code sizeDelta}.</li>
 *   <li><b>Resize behaviour:</b> as {@link SetListBin}.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>When removing a node leaves a tree that is too small, the bucket is replaced by a plain chain of copies
 *       (untreeified).</li>
 * </ul>
 */
final class SetTreeBinOps {

    private SetTreeBinOps() {
    }

    /**
     * add: inserts a new node unless the element is already in the tree.
     */
    public static <E> BinUpdate<Void> add(TreeBin<E> bin, int hash, E element) {
        final TreeNode<E> existing = bin.putTreeVal(new SetTreeNode<>(hash, element));
        if (existing != null) {
            return BinUpdate.unchanged(TREE_BIN_LENGTH);
        }
        return new BinUpdate<>(null, 1, TREE_BIN_LENGTH);
    }

    /**
     * remove: removes the node of the element if it is in the tree.
     */
    public static <E> BinUpdate<Void> remove(@Nullable HashNode[] table, int index, TreeBin<E> bin, int hash,
            Object element) {
        final TreeNode<E> treeRoot = bin.root;
        final TreeNode<E> found = treeRoot == null ? null : treeRoot.findTreeNode(hash, element, null);
        if (found == null) {
            return BinUpdate.unchanged(0);
        }
        bin.removeAndUntreeifyIfSmall(table, index, found);
        return new BinUpdate<>(null, -1, 0);
    }

    /**
     * addOrGet: as {@link #add}, but the update's result is the stored element: the argument if it was inserted, the
     * equal element of the tree if there was one.
     */
    public static <E> BinUpdate<E> addOrGet(TreeBin<E> bin, int hash, E element) {
        final TreeNode<E> existing = bin.putTreeVal(new SetTreeNode<>(hash, element));
        if (existing != null) {
            return new BinUpdate<>(existing.key, 0, TREE_BIN_LENGTH);
        }
        return new BinUpdate<>(element, 1, TREE_BIN_LENGTH);
    }

    /**
     * removeAndGet: as {@link #remove}, but returns the element that was stored in the removed node, or null if the
     * tree held no equal element. It creates no {@link BinUpdate}: a removal that found an element changed the size by
     * exactly -1 and left a bin length of 0, so the element alone tells the caller everything.
     */
    @Nullable
    public static <E> E removeAndGet(@Nullable HashNode[] table, int index, TreeBin<E> bin, int hash,
            Object element) {
        final TreeNode<E> treeRoot = bin.root;
        final TreeNode<E> found = treeRoot == null ? null : treeRoot.findTreeNode(hash, element, null);
        if (found == null) {
            return null;
        }
        final E stored = found.key;
        bin.removeAndUntreeifyIfSmall(table, index, found);
        return stored;
    }
}
