// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.setNodeAt;
import static org.j4work.collections.chm.primitive.map.LongDoubleNode.boundary;
import static org.j4work.collections.chm.primitive.map.LongDoubleNode.boundaryOrNull;

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.bin.ListBin;
import org.j4work.collections.chm.internal.bin.ReservationNode;
import org.j4work.function.LongDoubleToDoubleFunction;
import org.j4work.function.LongObjectToObjectFunction;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.function.LongToDoubleFunction;
import java.util.function.DoubleBinaryOperator;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>What the update operations of a {@code LongDoubleConcurrentHashMap} share on one bucket, which is always a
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
final class LongDoubleListBin {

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

    private LongDoubleListBin() {
    }

    /**
     * The layer's value equality: {@code ==} for an {@code int} or {@code long}, the bit pattern for a double.
     */
    static boolean sameValue(double first, double second) {
        return Double.doubleToLongBits(first) == Double.doubleToLongBits(second);
    }

    /**
     * What an add returns: the new value if {@code returnNew}, else the previous one (or the absent value).
     */
    static double addOutcome(boolean returnNew, double sum, double previous) {
        return returnNew ? sum : previous;
    }

    /**
     * Returns the node of the key in the chain that starts at {@code first}, or its last node if there is none.
     */
    static LongDoubleNode findOrLast(HashNode first, int hash, long key) {
        LongDoubleNode node = boundary(first);
        while (!node.matches(hash, key)) {
            // caller holds the bin lock: the chain cannot change under this walk
            final LongDoubleNode following = boundaryOrNull(node.next); // volatile: read exactly once
            if (following == null) {
                return node;
            }
            node = following;
        }
        return node;
    }

    /**
     * The one call a write makes under the bucket lock: returns null if {@code first}, the locked head, is no longer
     * the node at {@code index} (the bucket changed before it was locked), else the node of the key in the chain or
     * the last node of the chain if the key is absent. Creates no object and writes nothing.
     *
     * <p>It is one call because the JIT does not inline the calls of the locked region of the put and add methods of
     * these maps: the method is compiled while the map is being filled, when its empty-bucket branch is the hot one,
     * so each further call under the lock stays out of line.
     *
     * <p>The test for a reservation is written out here and does not call {@code rejectReservation} of the table core:
     * that method is protected and this class is not a subclass, and calling it would be a second call under the lock.
     */
    @Nullable
    static LongDoubleNode lockedNodeOrLast(@Nullable HashNode[] table, int index, HashNode first, int hash,
            long key) {
        if (!first.isSameNodeAs(nodeAt(table, index))) {
            return null;
        }
        if (first instanceof ReservationNode) {
            // a compute function of this thread updates the map it runs in
            throw new IllegalStateException(ListBin.RECURSIVE_UPDATE);
        }
        return findOrLast(first, hash, key);
    }

    /**
     * Returns the node of the key in the chain that starts at {@code first}, or null if there is none.
     */
    @Nullable
    static LongDoubleNode find(HashNode first, int hash, long key) {
        LongDoubleNode node = boundary(first);
        while (node != null && !node.matches(hash, key)) {
            node = boundaryOrNull(node.next); // volatile: read exactly once
        }
        return node;
    }

    /**
     * Returns whether the node exists and, if {@code conditional}, holds {@code expected}.
     */
    static boolean accepts(@Nullable LongDoubleNode node, boolean conditional, double expected) {
        return node != null && (!conditional || sameValue(expected, node.value));
    }

    /**
     * Appends a node whose value a user function computed; fails if that function grew the chain meanwhile.
     */
    static void appendComputed(LongDoubleNode last, LongDoubleNode created) {
        if (last.next != null) {
            throw new IllegalStateException(ListBin.RECURSIVE_UPDATE);
        }
        last.next = created;
    }

    /**
     * Appends a new node holding the value after the last node; returns that value.
     */
    static double appendValue(LongDoubleNode last, int hash, long key, double value) {
        last.next = new LongDoubleNode(hash, key, value, null);
        return value;
    }

    /**
     * Unlinks the node, finding its predecessor by a walk from the first node.
     */
    private static void remove(@Nullable HashNode[] table, int index, HashNode first, LongDoubleNode node) {
        LongDoubleNode predecessor = null;
        LongDoubleNode current = boundary(first);
        while (current != node) {
            predecessor = current;
            current = Objects.requireNonNull(boundaryOrNull(current.next), "the node is in the chain");
        }
        ListBin.unlink(table, index, predecessor, node);
    }

    /**
     * What a replace or remove does at the node that {@code accepts} approved; the previous value, or zero.
     */
    static double settleReplace(@Nullable HashNode[] table, int index, HashNode first,
            @Nullable LongDoubleNode node, boolean present, boolean removing, double newValue) {
        if (!present || node == null) {
            return 0.0d;
        }
        final double previous = node.value; // volatile: read exactly once
        if (removing) {
            remove(table, index, first, node);
        } else {
            node.value = newValue;
        }
        return previous;
    }

    /**
     * Computes the value of an absent key with the function and appends it; returns it.
     */
    static double computeAndAppend(LongDoubleNode found, int hash, long key,
            LongToDoubleFunction mappingFunction) {
        final double computed = mappingFunction.applyAsDouble(key);
        appendComputed(found, new LongDoubleNode(hash, key, computed, null));
        return computed;
    }

    /**
     * Combines the value of a present key with {@code value}, stores and returns the result.
     */
    static double mergeValue(LongDoubleNode found, double value, DoubleBinaryOperator remappingFunction) {
        final double merged = remappingFunction.applyAsDouble(found.value, value);
        found.value = merged;
        return merged;
    }

    /**
     * Adds {@code delta} to the value of a present key; returns the new value, or the previous one.
     */
    static double addToValue(LongDoubleNode found, double delta, boolean returnNew) {
        final double previous = found.value; // volatile: read exactly once
        final double sum = previous + delta;
        found.value = sum;
        return returnNew ? sum : previous;
    }

    /**
     * Appends a node holding the delta for an absent key; returns the new value, or {@code absentValue}.
     */
    static double appendSum(LongDoubleNode last, int hash, long key, double delta, boolean returnNew,
            double absentValue) {
        final double sum = 0.0d + delta;
        last.next = new LongDoubleNode(hash, key, sum, null);
        return returnNew ? sum : absentValue;
    }

    /**
     * Stores the function's result for a present key; returns it.
     */
    static double storeRemapped(LongDoubleNode node, long key, LongDoubleToDoubleFunction function) {
        final double remapped = function.applyAsDouble(key, node.value);
        node.value = remapped;
        return remapped;
    }

    /**
     * Remaps a present key; the result is {@code absentValue} if the function returned it and the node was removed.
     */
    static double remapPresent(@Nullable HashNode[] table, int index, HashNode first, LongDoubleNode node,
            long key, double absentValue, LongDoubleToDoubleFunction function) {
        final double remapped = function.applyAsDouble(key, node.value);
        if (sameValue(remapped, absentValue)) {
            remove(table, index, first, node);
            return absentValue;
        }
        node.value = remapped;
        return remapped;
    }

    /**
     * Remaps an absent key from {@code absentValue}; appends the result unless it is {@code absentValue}.
     */
    static double remapAbsent(LongDoubleNode found, int hash, long key, double absentValue,
            LongDoubleToDoubleFunction function) {
        final double remapped = function.applyAsDouble(key, absentValue);
        if (sameValue(remapped, absentValue)) {
            return absentValue;
        }
        appendComputed(found, new LongDoubleNode(hash, key, remapped, null));
        return remapped;
    }

    /**
     * Remaps an absent key from {@code seed} and always appends the result; returns it.
     */
    static double appendRemapped(LongDoubleNode found, int hash, long key, double seed,
            LongDoubleToDoubleFunction function) {
        final double remapped = function.applyAsDouble(key, seed);
        appendComputed(found, new LongDoubleNode(hash, key, remapped, null));
        return remapped;
    }

    /**
     * Runs in a reservation: computes the value of a key whose bucket is empty and puts its node in the bucket in
     * place of the reservation (nothing, if the function throws); returns the value.
     */
    static double installComputed(@Nullable HashNode[] table, int index, int hash, long key,
            LongToDoubleFunction mappingFunction) {
        LongDoubleNode created = null;
        try {
            final double computed = mappingFunction.applyAsDouble(key);
            created = new LongDoubleNode(hash, key, computed, null);
            return computed;
        } finally {
            setNodeAt(table, index, created);
        }
    }

    /**
     * Runs in a reservation: remaps {@code seed}, the value of a key whose bucket is empty. With {@code strict} a
     * result equal to {@code seed} makes no node. Returns the result.
     */
    static double installRemapped(@Nullable HashNode[] table, int index, int hash, long key, double seed,
            LongDoubleToDoubleFunction function, boolean strict) {
        LongDoubleNode created = null;
        try {
            final double remapped = function.applyAsDouble(key, seed);
            if (!strict || !sameValue(remapped, seed)) {
                created = new LongDoubleNode(hash, key, remapped, null);
            }
            return remapped;
        } finally {
            setNodeAt(table, index, created);
        }
    }

    /**
     * Remaps a present key through optionals; an empty result removes the node. Returns the result.
     */
    static OptionalDouble optionalPresent(@Nullable HashNode[] table, int index, HashNode first,
            LongDoubleNode node, long key,
            LongObjectToObjectFunction<OptionalDouble, OptionalDouble> function) {
        final OptionalDouble remapped = function.apply(key, OptionalDouble.of(node.value));
        if (remapped.isEmpty()) {
            remove(table, index, first, node);
            return remapped;
        }
        final double stored = remapped.getAsDouble();
        node.value = stored;
        return OptionalDouble.of(stored);
    }

    /**
     * Remaps an absent key through optionals; a present result is appended. Returns the result.
     */
    static OptionalDouble optionalAbsent(LongDoubleNode found, int hash, long key,
            LongObjectToObjectFunction<OptionalDouble, OptionalDouble> function) {
        final OptionalDouble remapped = function.apply(key, OptionalDouble.empty());
        if (remapped.isEmpty()) {
            return remapped;
        }
        final double stored = remapped.getAsDouble();
        appendComputed(found, new LongDoubleNode(hash, key, stored, null));
        return OptionalDouble.of(stored);
    }

    /**
     * Runs in a reservation: as {@code installRemapped}, through optionals; returns the result.
     */
    static OptionalDouble installOptional(@Nullable HashNode[] table, int index, int hash, long key,
            LongObjectToObjectFunction<OptionalDouble, OptionalDouble> function) {
        LongDoubleNode created = null;
        try {
            final OptionalDouble remapped = function.apply(key, OptionalDouble.empty());
            if (remapped.isPresent()) {
                created = new LongDoubleNode(hash, key, remapped.getAsDouble(), null);
            }
            return remapped;
        } finally {
            setNodeAt(table, index, created);
        }
    }
}
