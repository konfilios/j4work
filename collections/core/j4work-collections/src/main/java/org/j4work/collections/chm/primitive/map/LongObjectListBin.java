// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import static org.j4work.collections.chm.internal.bin.TableAccess.setNodeAt;
import static org.j4work.collections.chm.primitive.map.LongObjectNode.boundary;
import static org.j4work.collections.chm.primitive.map.LongObjectNode.boundaryOrNull;

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.bin.ListBin;
import org.j4work.function.LongObjectToObjectFunction;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>What the update operations of a {@code LongObjectConcurrentHashMap} share on one bucket, which is always a
 * chain: this layer never treeifies. The counterpart of {@code MapListBin} for a {@code long} key. The operations
 * themselves (the lock, the walk and what is done at the node) are in the base class, so that what a write found
 * stays in local variables of the operation and no object is created to carry it; this class holds only what returns
 * a node, nothing, or one primitive.
 *
 * <p>All methods run with the monitor of the bucket's first node held, after the caller has re-checked that the node
 * is still the bucket's first.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (readers do not lock).</li>
 *   <li><b>Write path:</b> O(length of the chain) under the bucket lock; a long-running user function in a compute
 *       method stalls every other writer of the bucket.</li>
 *   <li><b>Memory:</b> a new node per inserted mapping; replacing a value allocates nothing.</li>
 *   <li><b>Ordering:</b> values and links are volatile writes: a reader sees a node only fully constructed, and sees a
 *       new value as soon as it is written. New nodes are only ever appended.</li>
 *   <li><b>Iteration consistency:</b> appending and in-place replacement keep concurrent traversals valid; an
 *       unlinked node still points to its old successor, so a traversal standing on it carries on.</li>
 *   <li><b>size():</b> the size change is a local of the operation; it is applied after the lock is released.</li>
 *   <li><b>Resize behaviour:</b> a chain is never changed once its bucket has moved (a forwarding node is there).</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The first node of a locked bucket is the lock; the caller re-checks it is still first after acquiring it.</li>
 *   <li>A compute function that adds a mapping to the same bucket is detected (the chain's last node grew) and fails
 *       with "Recursive update".</li>
 * </ul>
 */
final class LongObjectListBin {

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

    private LongObjectListBin() {
    }

    /**
     * Returns the node of the key in the chain that starts at {@code first}, or its last node if there is none.
     */
    static <V> LongObjectNode<V> findOrLast(HashNode first, int hash, long key) {
        LongObjectNode<V> node = boundary(first);
        while (!node.matches(hash, key)) {
            // caller holds the bin lock: the chain cannot change under this walk
            final LongObjectNode<V> following = boundaryOrNull(node.next); // volatile: read exactly once
            if (following == null) {
                return node;
            }
            node = following;
        }
        return node;
    }

    /**
     * Returns the node of the key in the chain that starts at {@code first}, or null if there is none.
     */
    @Nullable
    static <V> LongObjectNode<V> find(HashNode first, int hash, long key) {
        LongObjectNode<V> node = boundary(first);
        while (node != null && !node.matches(hash, key)) {
            node = boundaryOrNull(node.next); // volatile: read exactly once
        }
        return node;
    }

    /**
     * Returns whether the node exists and its value satisfies the condition: none, or an equal value.
     */
    static boolean accepts(@Nullable LongObjectNode<?> node, @Nullable Object expected) {
        return node != null && (expected == null || Objects.equals(expected, node.value));
    }

    /**
     * Appends a node whose value a user function computed; fails if that function grew the chain meanwhile.
     */
    static <V> void appendComputed(LongObjectNode<V> last, LongObjectNode<V> created) {
        if (last.next != null) {
            throw new IllegalStateException(ListBin.RECURSIVE_UPDATE);
        }
        last.next = created;
    }

    /**
     * Unlinks the node, finding its predecessor by a walk from the first node.
     */
    private static void remove(@Nullable HashNode[] table, int index, HashNode first, LongObjectNode<?> node) {
        LongObjectNode<?> predecessor = null;
        LongObjectNode<?> current = boundary(first);
        while (current != node) {
            predecessor = current;
            current = Objects.requireNonNull(boundaryOrNull(current.next), "the node is in the chain");
        }
        ListBin.unlink(table, index, predecessor, node);
    }

    /**
     * Appends a new node after the last node; returns the value.
     */
    static <V> V appendValue(LongObjectNode<V> last, int hash, long key, V value) {
        last.next = new LongObjectNode<>(hash, key, value, null);
        return value;
    }

    /**
     * What a put does at the node {@code findOrLast} returned; the previous value, or null if the key was absent.
     */
    @Nullable
    static <V> V settlePut(LongObjectNode<V> found, boolean present, int hash, long key, V value,
            boolean onlyIfAbsent) {
        if (!present) {
            appendValue(found, hash, key, value);
            return null;
        }
        final V previous = found.value; // volatile: read exactly once
        if (!onlyIfAbsent) {
            found.value = value;
        }
        return previous;
    }

    /**
     * What a replace or remove does at a node that {@code accepts} approved: sets {@code value}, or unlinks the
     * node if {@code value} is null. Returns the previous value, or null if nothing was approved.
     */
    @Nullable
    static <V> V settleReplace(@Nullable HashNode[] table, int index, HashNode first,
            @Nullable LongObjectNode<V> node, boolean present, @Nullable V value) {
        if (!present || node == null) {
            return null;
        }
        final V previous = node.value; // volatile: read exactly once
        if (value != null) {
            node.value = value;
        } else {
            remove(table, index, first, node);
        }
        return previous;
    }

    /**
     * Computes the value of an absent key with the function and appends it unless it is null; returns it.
     */
    @Nullable
    static <V> V computeAndAppend(LongObjectNode<V> found, int hash, long key,
            LongFunction<? extends V> mappingFunction) {
        final V computed = mappingFunction.apply(key);
        if (computed != null) {
            appendComputed(found, new LongObjectNode<>(hash, key, computed, null));
        }
        return computed;
    }

    /**
     * Remaps a present key: stores the result, or unlinks the node if it is null. Returns the result.
     */
    @Nullable
    static <V> V remapPresent(@Nullable HashNode[] table, int index, HashNode first, LongObjectNode<V> node,
            long key, LongObjectToObjectFunction<? super V, ? extends @Nullable V> function) {
        final V remapped = function.apply(key, node.value);
        if (remapped == null) {
            remove(table, index, first, node);
        } else {
            node.value = remapped;
        }
        return remapped;
    }

    /**
     * Returns the function typed as one that accepts null. A function that accepts any supertype of the value type
     * accepts the value type, and a function of a key that was absent receives null in place of the value; Java cannot
     * say that at a call through the wildcard {@code ? super @Nullable V}, so the function is viewed as the one it is.
     */
    private static <V> LongObjectToObjectFunction<@Nullable V, ? extends @Nullable V> acceptingAbsentValue(
            LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> function) {
        // the wildcard admits only functions whose first type argument is a supertype of the nullable value type
        @SuppressWarnings("unchecked") final LongObjectToObjectFunction<@Nullable V, ? extends @Nullable V> accepting =
                (LongObjectToObjectFunction<@Nullable V, ? extends @Nullable V>) function;
        return accepting;
    }

    /**
     * Remaps an absent key from null and appends the result unless it is null. Returns the result.
     */
    @Nullable
    static <V> V remapAbsent(LongObjectNode<V> found, int hash, long key,
            LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> function) {
        final V remapped = acceptingAbsentValue(function).apply(key, null);
        if (remapped != null) {
            appendComputed(found, new LongObjectNode<>(hash, key, remapped, null));
        }
        return remapped;
    }

    /**
     * Merges {@code value} into a present key: stores the result, or unlinks the node if it is null.
     */
    @Nullable
    static <V> V mergePresent(@Nullable HashNode[] table, int index, HashNode first, LongObjectNode<V> node,
            V value, BiFunction<? super V, ? super V, ? extends V> function) {
        final V merged = function.apply(node.value, value);
        if (merged == null) {
            remove(table, index, first, node);
        } else {
            node.value = merged;
        }
        return merged;
    }

    /**
     * Runs in a reservation: computes the value of a key whose bucket is empty and installs its node, if any.
     */
    @Nullable
    static <V> V installComputed(@Nullable HashNode[] table, int index, int hash, long key,
            LongFunction<? extends V> mappingFunction) {
        LongObjectNode<V> created = null;
        try {
            final V computed = mappingFunction.apply(key);
            if (computed != null) {
                created = new LongObjectNode<>(hash, key, computed, null);
            }
            return computed;
        } finally {
            setNodeAt(table, index, created);
        }
    }

    /**
     * Runs in a reservation: remaps null, the value of a key whose bucket is empty, and installs its node, if any.
     */
    @Nullable
    static <V> V installRemapped(@Nullable HashNode[] table, int index, int hash, long key,
            LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> function) {
        LongObjectNode<V> created = null;
        try {
            final V remapped = acceptingAbsentValue(function).apply(key, null);
            if (remapped != null) {
                created = new LongObjectNode<>(hash, key, remapped, null);
            }
            return remapped;
        } finally {
            setNodeAt(table, index, created);
        }
    }
}
