package org.j4work.collections.chm.generic.map;

import static org.j4work.collections.chm.internal.table.BinUpdate.TREE_BIN_LENGTH;
import static org.j4work.collections.chm.generic.map.MapNodes.treeBoundary;
import static org.j4work.collections.chm.generic.map.MapNodes.treeBoundaryOrNull;

import org.j4work.collections.chm.internal.table.BinUpdate;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.internal.table.TreeNode;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The updates of a bucket that is a {@link TreeBin}, mirroring {@link MapListBin}: put, replace/remove,
 * computeIfAbsent, computeIfPresent, compute and merge. Each looks the key up in the tree, changes the
 * tree through the bin's own operations, and reports what it did as a {@link BinUpdate}.
 *
 * <p>All methods run with the monitor of the bin held, after the caller has re-checked that it is still the
 * bucket's first node. The read-write lock inside the {@link TreeBin} is taken by the bin only for the
 * rebalancing step, not here.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (readers do not take the bucket lock).</li>
 *   <li><b>Write path:</b> O(log n) under the bucket lock, plus a short wait for readers when rebalancing.</li>
 *   <li><b>Memory:</b> a new tree node per inserted mapping.</li>
 *   <li><b>Ordering:</b> as {@link MapListBin}; the list form that readers may walk is kept consistent by the bin.</li>
 *   <li><b>Iteration consistency:</b> as {@link MapListBin}: iterators walk the list form.</li>
 *   <li><b>size():</b> reported as {@code sizeDelta}.</li>
 *   <li><b>Resize behaviour:</b> as {@link MapListBin}.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>When removing a node leaves a tree that is too small, the bucket is replaced by a plain chain of copies
 *       (untreeified).</li>
 *   <li>The {@code binLength} reported is {@link BinUpdate#TREE_BIN_LENGTH} (a tree is never treeified again),
 *       except that {@link #compute} reports 1, as the upstream implementation does; this only changes how
 *       often a contended add checks the table size.</li>
 * </ul>
 */
final class MapTreeBinOps {

    /**
     * The {@code binLength} that {@link #compute} reports.
     */
    private static final int COMPUTE_BIN_LENGTH = 1;

    private MapTreeBinOps() {
    }

    /**
     * put / putIfAbsent: replaces the value of the key (unless {@code onlyIfAbsent}) or inserts a new node.
     */
    public static <K, V> BinUpdate<V> put(TreeBin<K> bin, int hash, K key, V value, boolean onlyIfAbsent) {
        final TreeNode<K> existing = bin.putTreeVal(new MapTreeNode<>(hash, key, value));
        if (existing == null) {
            return new BinUpdate<>(null, 1, TREE_BIN_LENGTH);
        }
        final MapTreeNode<K, V> mapped = treeBoundary(existing);
        final V previous = mapped.value; // volatile: read exactly once
        if (!onlyIfAbsent) {
            mapped.value = value;
        }
        return new BinUpdate<>(previous, 0, TREE_BIN_LENGTH);
    }

    /**
     * replace / remove, as {@link MapListBin#replaceOrRemove}.
     */
    public static <K, V> BinUpdate<V> replaceOrRemove(@Nullable HashNode[] table, int index, TreeBin<K> bin,
            int hash,
            Object key, @Nullable V newValue, @Nullable Object expected) {
        final MapTreeNode<K, V> found = find(bin, hash, key);
        if (found == null) {
            return BinUpdate.unchanged(0);
        }
        final V current = found.value; // volatile: read exactly once
        if (!MapListBin.valueMatches(expected, current)) {
            return BinUpdate.unchanged(0);
        }
        if (newValue != null) {
            found.value = newValue;
            return new BinUpdate<>(current, 0, 0);
        }
        remove(table, index, bin, found);
        return new BinUpdate<>(current, -1, 0);
    }

    /**
     * computeIfAbsent: returns the existing value, or inserts the function's result if it is non-null.
     */
    public static <K, V> BinUpdate<V> computeIfAbsent(TreeBin<K> bin, int hash, K key,
            Function<? super K, ? extends V> mappingFunction) {
        final MapTreeNode<K, V> found = find(bin, hash, key);
        if (found != null) {
            return new BinUpdate<>(found.value, 0, TREE_BIN_LENGTH);
        }
        final V computed = mappingFunction.apply(key);
        if (computed == null) {
            return new BinUpdate<>(null, 0, TREE_BIN_LENGTH);
        }
        bin.putTreeVal(new MapTreeNode<>(hash, key, computed));
        return new BinUpdate<>(computed, 1, TREE_BIN_LENGTH);
    }

    /**
     * computeIfPresent: replaces or removes the mapping of the key if present, otherwise does nothing.
     */
    public static <K, V> BinUpdate<V> computeIfPresent(@Nullable HashNode[] table, int index, TreeBin<K> bin,
            int hash,
            K key, BiFunction<? super K, ? super V, ? extends @Nullable V> remappingFunction) {
        final MapTreeNode<K, V> found = find(bin, hash, key);
        if (found == null) {
            return new BinUpdate<>(null, 0, TREE_BIN_LENGTH);
        }
        final V remapped = remappingFunction.apply(key, found.value);
        return applyRemapped(table, index, bin, found, remapped, TREE_BIN_LENGTH);
    }

    /**
     * compute: remaps the mapping of the key (the function sees null if absent), adding, replacing or removing.
     */
    public static <K, V> BinUpdate<V> compute(@Nullable HashNode[] table, int index, TreeBin<K> bin, int hash, K key,
            BiFunction<? super K, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        final MapTreeNode<K, V> found = find(bin, hash, key);
        final V current = found == null ? null : found.value;
        final V remapped = remappingFunction.apply(key, current);
        if (found == null && remapped != null) {
            bin.putTreeVal(new MapTreeNode<>(hash, key, remapped));
            return new BinUpdate<>(remapped, 1, COMPUTE_BIN_LENGTH);
        }
        if (found == null) {
            return new BinUpdate<>(null, 0, COMPUTE_BIN_LENGTH);
        }
        return applyRemapped(table, index, bin, found, remapped, COMPUTE_BIN_LENGTH);
    }

    /**
     * merge: combines the old value with {@code value}, or inserts {@code value} if the key is absent.
     */
    public static <K, V> BinUpdate<V> merge(@Nullable HashNode[] table, int index, TreeBin<K> bin, int hash, K key,
            V value,
            BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        final MapTreeNode<K, V> found = find(bin, hash, key);
        if (found == null) {
            bin.putTreeVal(new MapTreeNode<>(hash, key, value));
            return new BinUpdate<>(value, 1, TREE_BIN_LENGTH);
        }
        final V remapped = remappingFunction.apply(found.value, value);
        return applyRemapped(table, index, bin, found, remapped, TREE_BIN_LENGTH);
    }

    /**
     * Applies the result of a remapping function to the found node: store it, or remove the node if null.
     */
    private static <K, V> BinUpdate<V> applyRemapped(@Nullable HashNode[] table, int index, TreeBin<K> bin,
            MapTreeNode<K, V> found, V remapped, int binLength) {
        if (remapped != null) {
            found.value = remapped;
            return new BinUpdate<>(remapped, 0, binLength);
        }
        remove(table, index, bin, found);
        return new BinUpdate<>(null, -1, binLength);
    }

    @Nullable
    private static <K, V> MapTreeNode<K, V> find(TreeBin<K> bin, int hash, Object key) {
        final TreeNode<?> treeRoot = bin.root;
        return treeRoot == null ? null : treeBoundaryOrNull(treeRoot.findTreeNode(hash, key, null));
    }

    /**
     * Removes a node from the tree; if the tree became too small the bucket is replaced by a plain chain.
     */
    private static <K> void remove(@Nullable HashNode[] table, int index, TreeBin<K> bin, TreeNode<K> node) {
        bin.removeAndUntreeifyIfSmall(table, index, node);
    }
}
