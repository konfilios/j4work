package org.j4work.collections.chm.generic.map;

import static org.j4work.collections.chm.generic.map.MapNodes.boundary;
import static org.j4work.collections.chm.generic.map.MapNodes.boundaryOrNull;

import org.j4work.collections.chm.internal.table.BinUpdate;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.bin.ListBin;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The updates of a bucket that is a plain chain of nodes, run under the bucket lock by the operations of
 * {@link AbstractJavaUtilConcurrentHashMap}: put, replace/remove, computeIfAbsent, computeIfPresent, compute and merge.
 * Each walks the chain once and reports what it did as a {@link BinUpdate}.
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
final class MapListBin {

    private MapListBin() {
    }

    /**
     * put / putIfAbsent: replaces the value of the key (unless {@code onlyIfAbsent}) or appends a new node.
     */
    public static <K, V> BinUpdate<V> put(HashNode first, int hash, K key, V value, boolean onlyIfAbsent) {
        MapNode<K, V> node = boundary(first);
        int visited = 1;
        while (true) {
            if (node.matches(hash, key)) {
                final V previous = node.value; // volatile: read exactly once
                if (!onlyIfAbsent) {
                    node.value = value;
                }
                return new BinUpdate<>(previous, 0, visited);
            }
            // caller holds the bin lock: the chain cannot change under this walk, and the loop ends at a match or at
            // the last node
            final MapNode<K, V> following = boundaryOrNull(node.next); // volatile: read exactly once
            if (following == null) {
                node.next = new MapNode<>(hash, key, value);
                return new BinUpdate<>(null, 1, visited);
            }
            node = following;
            visited++;
        }
    }

    /**
     * replace / remove: finds the node for the key and, if {@code expected} is null or equals its value,
     * sets the value to {@code newValue}, or unlinks the node if {@code newValue} is null.
     */
    public static <K, V> BinUpdate<V> replaceOrRemove(@Nullable HashNode[] table, int index, HashNode first,
            int hash,
            Object key, @Nullable V newValue, @Nullable Object expected) {
        MapNode<K, V> predecessor = null;
        MapNode<K, V> node = boundary(first);
        while (node != null) {
            if (node.matches(hash, key)) {
                return replaceOrRemoveMatch(table, index, predecessor, node, newValue, expected);
            }
            predecessor = node;
            node = boundaryOrNull(node.next); // volatile: read exactly once
        }
        return BinUpdate.unchanged(0);
    }

    private static <K, V> BinUpdate<V> replaceOrRemoveMatch(@Nullable HashNode[] table, int index,
            @Nullable MapNode<K, V> predecessor, MapNode<K, V> node, @Nullable V newValue, @Nullable Object expected) {
        final V current = node.value; // volatile: read exactly once
        if (!valueMatches(expected, current)) {
            return BinUpdate.unchanged(0);
        }
        if (newValue != null) {
            node.value = newValue;
            return new BinUpdate<>(current, 0, 0);
        }
        ListBin.unlink(table, index, predecessor, node);
        return new BinUpdate<>(current, -1, 0);
    }

    /**
     * Returns whether {@code current} satisfies a conditional replace or remove: no condition, or an equal value.
     */
    public static boolean valueMatches(@Nullable Object expected, @Nullable Object current) {
        return expected == null || Objects.equals(expected, current);
    }

    /**
     * computeIfAbsent: returns the existing value, or appends the function's result if it is non-null.
     */
    public static <K, V> BinUpdate<V> computeIfAbsent(HashNode first, int hash, K key,
            Function<? super K, ? extends V> mappingFunction) {
        MapNode<K, V> node = boundary(first);
        int visited = 1;
        while (true) {
            if (node.matches(hash, key)) {
                return new BinUpdate<>(node.value, 0, visited);
            }
            // caller holds the bin lock: the chain cannot change under this walk, and the loop ends at a match or at
            // the last node
            final MapNode<K, V> following = boundaryOrNull(node.next); // volatile: read exactly once
            if (following == null) {
                return appendComputed(node, hash, key, mappingFunction.apply(key), visited);
            }
            node = following;
            visited++;
        }
    }

    private static <K, V> BinUpdate<V> appendComputed(MapNode<K, V> last, int hash, K key, V computed, int visited) {
        if (computed == null) {
            return new BinUpdate<>(null, 0, visited);
        }
        if (last.next != null) {
            throw new IllegalStateException(ListBin.RECURSIVE_UPDATE);
        }
        last.next = new MapNode<>(hash, key, computed);
        return new BinUpdate<>(computed, 1, visited);
    }

    /**
     * computeIfPresent: replaces or removes the mapping of the key if present, otherwise does nothing.
     */
    public static <K, V> BinUpdate<V> computeIfPresent(@Nullable HashNode[] table, int index, HashNode first,
            int hash,
            K key, BiFunction<? super K, ? super V, ? extends @Nullable V> remappingFunction) {
        MapNode<K, V> predecessor = null;
        MapNode<K, V> node = boundary(first);
        int visited = 1;
        while (node != null) {
            if (node.matches(hash, key)) {
                return remapMatch(table, index, predecessor, node, remappingFunction.apply(key, node.value), visited);
            }
            predecessor = node;
            node = boundaryOrNull(node.next); // volatile: read exactly once
            visited++;
        }
        return new BinUpdate<>(null, 0, visited - 1);
    }

    /**
     * compute: remaps the mapping of the key (the function sees null if absent), adding, replacing or removing.
     */
    public static <K, V> BinUpdate<V> compute(@Nullable HashNode[] table, int index, HashNode first, int hash,
            K key,
            BiFunction<? super K, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        MapNode<K, V> predecessor = null;
        MapNode<K, V> node = boundary(first);
        int visited = 1;
        while (true) {
            if (node.matches(hash, key)) {
                return remapMatch(table, index, predecessor, node, remappingFunction.apply(key, node.value), visited);
            }
            // caller holds the bin lock: the chain cannot change under this walk, and the loop ends at a match or at
            // the last node
            final MapNode<K, V> following = boundaryOrNull(node.next); // volatile: read exactly once
            if (following == null) {
                return appendComputed(node, hash, key, remappingFunction.apply(key, null), visited);
            }
            predecessor = node;
            node = following;
            visited++;
        }
    }

    /**
     * merge: combines the old value with {@code value}, or appends {@code value} if the key is absent.
     */
    public static <K, V> BinUpdate<V> merge(@Nullable HashNode[] table, int index, HashNode first, int hash,
            K key,
            V value, BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        MapNode<K, V> predecessor = null;
        MapNode<K, V> node = boundary(first);
        int visited = 1;
        while (true) {
            if (node.matches(hash, key)) {
                return remapMatch(table, index, predecessor, node, remappingFunction.apply(node.value, value),
                        visited);
            }
            // caller holds the bin lock: the chain cannot change under this walk, and the loop ends at a match or at
            // the last node
            final MapNode<K, V> following = boundaryOrNull(node.next); // volatile: read exactly once
            if (following == null) {
                node.next = new MapNode<>(hash, key, value);
                return new BinUpdate<>(value, 1, visited);
            }
            predecessor = node;
            node = following;
            visited++;
        }
    }

    /**
     * Applies the result of a remapping function to the matching node: store it, or unlink the node if null.
     */
    private static <K, V> BinUpdate<V> remapMatch(@Nullable HashNode[] table, int index,
            @Nullable MapNode<K, V> predecessor,
            MapNode<K, V> node, V remapped, int visited) {
        if (remapped != null) {
            node.value = remapped;
            return new BinUpdate<>(remapped, 0, visited);
        }
        ListBin.unlink(table, index, predecessor, node);
        return new BinUpdate<>(null, -1, visited);
    }
}
