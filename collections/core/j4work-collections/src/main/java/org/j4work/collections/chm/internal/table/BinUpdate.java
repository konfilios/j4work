package org.j4work.collections.chm.internal.table;

import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>What an update of one bucket did, reported by the structure's bucket code (which ran under the bucket lock) to
 * the operation that decides what to do once the lock is released. A structure built on
 * {@link ConcurrentHashTable} returns one from each of its bucket operations and hands it to
 * {@code finishInsertion}, which adjusts the element count and treeifies a long bucket.
 *
 * <p><b>Extender contract.</b> {@code sizeDelta} must be exactly the change of the number of elements the update
 * made, or the count drifts; {@code binLength} must be the number of nodes visited in a list bucket. A {@code null}
 * where a {@code BinUpdate} is expected means the bucket was replaced while it was being locked and the operation
 * must retry from the table.
 *
 * <p>A {@code null} {@code BinUpdate} (not an instance of this record) means the bucket was no longer the one
 * that was locked, and the operation must retry from the table.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a.</li>
 *   <li><b>Write path:</b> carries three facts out of a synchronized block without writing to shared state. A generic
 *       map or set allocates one small short-lived object per locked write, and the library does not count on the JIT
 *       removing it.</li>
 *   <li><b>Memory:</b> one short-lived object per update.</li>
 *   <li><b>Ordering:</b> created and read by one thread.</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> {@code sizeDelta} is the change of the element count to record after the lock is released.</li>
 *   <li><b>Resize behaviour:</b> {@code binLength} is the hint that makes a long bucket treeify (or the table
 *       grow).</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>{@code sizeDelta} is -1, 0 or +1.</li>
 *   <li>{@code binLength} is the number of nodes the update visited in a list bucket, a fixed hint for a tree bucket,
 *       and 0 or 1 for an empty one.</li>
 * </ul>
 *
 * @param result the value the operation returns to its caller (a previous, computed or removed value; may be null)
 * @param sizeDelta the change of the number of mappings: +1 added, -1 removed, 0 otherwise
 * @param binLength how long the bucket was, used to decide on treeifying and on checking the table size
 * @param <V> the value type
 */
public record BinUpdate<V>(@Nullable V result, int sizeDelta, int binLength) {

    /**
     * The {@code binLength} reported for a tree bucket: any value that is neither empty nor long.
     */
    public static final int TREE_BIN_LENGTH = 2;

    /**
     * An update that changed nothing and found nothing, in a bucket of the given length.
     */
    public static <V> BinUpdate<V> unchanged(int binLength) {
        return new BinUpdate<>(null, 0, binLength);
    }
}
