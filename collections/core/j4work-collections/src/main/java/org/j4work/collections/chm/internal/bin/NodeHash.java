package org.j4work.collections.chm.internal.bin;

import org.j4work.collections.chm.internal.table.HashNode;

/**
 * Internal — not API.
 *
 * <p>The hash stored in every {@link HashNode}, and the arithmetic that maps it to a table bucket.
 *
 * <p>A normal node (one holding a user key and value) has a hash in {@code [0, HASH_BITS]}: the key's
 * {@code hashCode()} spread by {@link #spreadHash(int)}, with the sign bit cleared. A negative hash
 * marks a <em>control node</em> that holds no user key or value: {@link ForwardingNode},
 * {@link TreeBin} or {@link ReservationNode}. Searches and updates tell the kinds apart through the
 * predicates below instead of comparing against the negative constants.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> every lookup spreads the hash once and masks it to a bucket index; both are
 *       a few ALU instructions that the JIT inlines.</li>
 *   <li><b>Write path:</b> the same; updates never re-spread a stored hash.</li>
 *   <li><b>Memory:</b> n/a (no state; the hash lives in the node).</li>
 *   <li><b>Ordering:</b> n/a (pure functions).</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> the table length is a power of two, so doubling the table adds one
 *       more hash bit to the index; {@code ResizeTransfer} splits a bucket on that bit.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>hash &gt;= 0 for normal nodes; hash &lt; 0 for control nodes.</li>
 *   <li>The table length is a power of two, so {@code tableLength - 1} is a bit mask.</li>
 * </ul>
 */
public final class NodeHash {

    /**
     * The usable bits of a normal node's hash: all but the sign bit, which marks control nodes.
     */
    static final int HASH_BITS = 0x7fffffff;

    /**
     * Hash of a {@link ForwardingNode}: the bucket has moved to the next table.
     */
    public static final int FORWARDING_HASH = -1;

    /**
     * Hash of a {@link TreeBin}: the bucket holds a red-black tree.
     */
    public static final int TREE_BIN_HASH = -2;

    /**
     * Hash of a {@link ReservationNode}: a compute function is running for the bucket's only key.
     */
    public static final int RESERVATION_HASH = -3;

    /**
     * Distance the high half of a hash is shifted down by {@link #spreadHash(int)}.
     */
    private static final int SPREAD_SHIFT = 16;

    private NodeHash() {
    }

    /**
     * Spreads the high bits of a {@code hashCode()} into the low bits and clears the sign bit.
     *
     * <p>The table index keeps only the low bits, so hash codes that differ only in their high bits
     * would all collide (for example {@code Float} keys holding consecutive whole numbers in a small
     * table). One XOR with the shifted high half is the cheapest transform that removes that
     * systematic loss; collisions that remain are absorbed by tree bins.
     *
     * @param hashCode a key's {@code hashCode()}
     * @return a hash in {@code [0, HASH_BITS]}
     */
    public static int spreadHash(int hashCode) {
        return (hashCode ^ (hashCode >>> SPREAD_SHIFT)) & HASH_BITS;
    }

    /**
     * Returns the bucket of {@code hash} in a table of the given length.
     *
     * @param hash a hash in {@code [0, HASH_BITS]}
     * @param tableLength the table length, a power of two
     * @return the bucket index, in {@code [0, tableLength)}
     */
    public static int tableIndex(int hash, int tableLength) {
        return (tableLength - 1) & hash;
    }

    /**
     * Returns whether a node of the old table, of length {@code oldLength}, goes to the low half of the doubled table
     * (it keeps its bucket index) rather than to the high half (its index grows by {@code oldLength}).
     *
     * <p>The doubled table's index has one more low bit than the old one, namely the bit worth {@code oldLength}
     * (a power of two); a clear bit leaves the index unchanged, a set bit adds {@code oldLength} to it.
     *
     * @param hash a hash in {@code [0, HASH_BITS]}
     * @param oldLength the length of the table being outgrown, a power of two
     */
    public static boolean isInLowHalf(int hash, int oldLength) {
        return (hash & oldLength) == 0;
    }

    /**
     * Returns the hash code the {@code Map.Entry} contract prescribes: the key's hash code XOR the value's.
     *
     * @param key the entry's key, never null
     * @param value the entry's value, never null
     */
    public static int entryHash(Object key, Object value) {
        return key.hashCode() ^ value.hashCode();
    }

    /**
     * Returns whether {@code hash} belongs to a {@link ForwardingNode}.
     */
    public static boolean isForwardingHash(int hash) {
        return hash == FORWARDING_HASH;
    }

    /**
     * Returns whether {@code hash} belongs to a {@link TreeBin}.
     */
    static boolean isTreeBinHash(int hash) {
        return hash == TREE_BIN_HASH;
    }

    /**
     * Returns whether {@code hash} belongs to a {@link ReservationNode}.
     */
    static boolean isReservationHash(int hash) {
        return hash == RESERVATION_HASH;
    }

    /**
     * Returns whether {@code hash} belongs to a normal node, one that holds a user key and value.
     */
    public static boolean isNormalHash(int hash) {
        return hash >= 0;
    }
}
