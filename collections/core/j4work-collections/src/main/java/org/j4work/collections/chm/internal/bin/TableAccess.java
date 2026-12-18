package org.j4work.collections.chm.internal.bin;

import org.j4work.collections.chm.internal.table.HashNode;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Atomic access to the elements of a bucket table (a {@code HashNode[]}).
 *
 * <p>Table elements are read and written by many threads without a lock on the array, so every access
 * goes through a {@link VarHandle} with the ordering the algorithm needs: an acquire read, a release
 * write and a volatile compare-and-set. (An array of volatile elements does not exist in Java; the
 * handle gives each element the semantics of one.)
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@link #nodeAt} is an acquire load: it sees every write that happened before
 *       the release store or CAS that published the node, so a reader that finds a node also sees its
 *       final fields. It is a plain load on x86 and a load-acquire on ARM.</li>
 *   <li><b>Write path:</b> {@link #setNodeAt} is a release store, enough because callers hold the bucket
 *       lock; {@link #compareAndSetNodeAt} publishes the first node of an empty bucket without a lock.</li>
 *   <li><b>Memory:</b> n/a (no state beyond the shared handle).</li>
 *   <li><b>Ordering:</b> acquire on read, release on lock-protected write, volatile on CAS.</li>
 *   <li><b>Iteration consistency:</b> a traversal reads each bucket once with acquire semantics, so it
 *       reflects every update completed before that read; later updates may or may not be seen.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> the same accessors read the old and the new table during a transfer.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>Callers pass a non-null table and an index in {@code [0, table.length)}: they check the length
 *       on a local copy of the table reference and derive the index with {@link NodeHash#tableIndex}.</li>
 *   <li>{@link #setNodeAt} is called only while holding the bucket's lock (its first node's monitor), or
 *       on a table no other thread can see yet.</li>
 * </ul>
 */
public final class TableAccess {

    private static final VarHandle TABLE = MethodHandles.arrayElementVarHandle(HashNode[].class);

    private TableAccess() {
    }

    /**
     * Reads a bucket's first node with acquire ordering.
     *
     * @param table the table, never null
     * @param index the bucket index
     * @return the first node, or null if the bucket is empty
     */
    @Nullable
    public static HashNode nodeAt(@Nullable HashNode[] table, int index) {
        // the VarHandle returns Object; the element type is HashNode by construction (only this class writes the
        // array) acquire read: pairs with the release/CAS writes below, so a node seen here is seen fully constructed
        return (HashNode) TABLE.getAcquire(table, index);
    }

    /**
     * Replaces a bucket's first node if it is still {@code expected}.
     *
     * @return whether the replacement happened
     */
    public static boolean compareAndSetNodeAt(@Nullable HashNode[] table, int index,
            @Nullable HashNode expected,
            HashNode replacement) {
        // the only way to change a bin without holding its lock: installing the first node into an empty bin, or
        // closing it with a forwarding node
        return TABLE.compareAndSet(table, index, expected, replacement);
    }

    /**
     * Stores a bucket's first node with release ordering. The caller holds the bucket lock.
     */
    public static void setNodeAt(@Nullable HashNode[] table, int index, @Nullable HashNode node) {
        // release write: pairs with nodeAt's acquire read; used under the bin lock or on a table no other thread can
        // see yet
        TABLE.setRelease(table, index, node);
    }

    /**
     * Returns whether two table references denote the same table (object identity).
     */
    public static boolean isSameTable(@Nullable HashNode @Nullable [] first,
            @Nullable HashNode @Nullable [] second) {
        return first == second;
    }

    /**
     * The one table with no buckets, shared by every structure: see {@link #noBuckets()}.
     */
    private static final HashNode[] NO_BUCKETS = new HashNode[0];

    /**
     * Returns the table of length zero that stands for "no table yet" wherever a structure hands a table out. A
     * structure's own table field is null until the first insertion, and that null is private to the core: a
     * traverser, an iterator or a bulk task is given this array instead, and a walk over zero buckets ends at once.
     */
    @Nullable
    public static HashNode[] noBuckets() {
        return NO_BUCKETS;
    }

    /**
     * Creates an empty table of the given length.
     */
    @Nullable
    public static HashNode[] newTable(int length) {
        return new HashNode[length];
    }
}
