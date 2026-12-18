/*
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

/*
 * This file is available under and governed by the GNU General Public
 * License version 2 only, as published by the Free Software Foundation.
 * However, the following notice accompanied the original version of this
 * file:
 *
 * Written by Doug Lea with assistance from members of JCP JSR-166
 * Expert Group and released to the public domain, as explained at
 * http://creativecommons.org/publicdomain/zero/1.0/
 */

// J4WORK: un-nested from java.util.concurrent.ConcurrentHashMap (jdk-21.0.12.1+1) — see UPSTREAM.md

package org.j4work.collections.chm.internal.table;

import static org.j4work.collections.chm.internal.table.SizeControl.SIZE_CONTROL_INITIALIZING;
import static org.j4work.collections.chm.internal.table.SizeControl.isResizeFull;
import static org.j4work.collections.chm.internal.table.SizeControl.pendingInitialCapacity;
import static org.j4work.collections.chm.internal.table.SizeControl.resizeThreshold;
import static org.j4work.collections.chm.internal.bin.NodeHash.isForwardingHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.isNormalHash;
import static org.j4work.collections.chm.internal.bin.TableAccess.compareAndSetNodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.isSameTable;
import static org.j4work.collections.chm.internal.bin.TableAccess.newTable;
import static org.j4work.collections.chm.internal.bin.TableAccess.noBuckets;
import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.setNodeAt;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.bin.ForwardingNode;
import org.j4work.collections.chm.internal.bin.ListBin;
import org.j4work.collections.chm.internal.bin.ReservationNode;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Objects;
import java.util.concurrent.locks.LockSupport;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The concurrent hash table that {@link ViewlessConcurrentHashMap} and {@code ObjectConcurrentHashSet} are built
 * on: the array of buckets, the way a bucket is locked and updated, the cooperative resize, the striped element count
 * and the weakly consistent traversal. What an element <em>is</em> (a key with a value, a key alone) is not decided
 * here: it is the node class the layer above puts in the buckets ({@code MapNode}, {@code SetNode}), and the operations
 * that touch a payload live in that layer.
 *
 * <p>The table is an array of buckets, each normally a short chain of nodes. A lookup reads the bucket with acquire
 * semantics and walks the chain without locking. Inserting into an empty bucket is one compare-and-set; every other
 * update locks the bucket's first node ({@code synchronized}), then re-checks that the node is still first. A bucket
 * whose chain grows past the treeify threshold of the {@link TablePolicy} becomes a red-black tree ({@link TreeBin}) so
 * that heavy collisions stay O(log n). When the count passes the threshold of {@link SizeControl} the table doubles:
 * threads
 * claim strides of buckets ({@link ResizeTransfer}), move them and leave {@link ForwardingNode}s, and threads that
 * meet a forwarding node help instead of waiting. The count is a striped adder ({@link CounterCells}). The
 * {@link TablePolicy} the table is built with, {@link TablePolicy#DEFAULT} unless a constructor says otherwise, holds
 * the settings that those decisions read; with the default every one of them is the JDK's. The long design essay of the
 * JDK source is kept in {@code upstream/ConcurrentHashMap.java} of the {@code j4work-collections-chm-reference} module.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free; one acquire read of the table and of the bucket, then a walk of the chain
 *       (or a tree search). Never blocks, never retries.</li>
 *   <li><b>Write path:</b> a compare-and-set into an empty bucket, otherwise a lock on the bucket's first node, so
 *       writers to the same bucket serialize (a slow {@code equals} or compute function stalls them), while
 *       writers to different buckets do not interact.</li>
 *   <li><b>Memory:</b> a node per element plus the table; the table state is seven fields of the object itself (the
 *       layers extend this class), so a layer adds no object and no indirection; the policy is one more reference,
 *       to an object shared by every table built with it; padded counter cells exist only under contention.</li>
 *   <li><b>Ordering:</b> an update bears a happens-before relation with any retrieval that reports the updated
 *       element; the table and node links are published with release stores or CAS and read with acquire or
 *       volatile reads.</li>
 *   <li><b>Iteration consistency:</b> traversals are weakly consistent: they reflect the table at some point at or
 *       after their creation, never throw {@code ConcurrentModificationException}, and visit each element at most
 *       once.</li>
 *   <li><b>size():</b> an estimate under concurrency: the base counter plus the sum of the counter cells, read without
 *       a snapshot.</li>
 *   <li><b>Resize behaviour:</b> cooperative and incremental: a resize never blocks readers, writers to buckets
 *       not yet moved proceed, writers to a moved bucket help finish it and retry.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The class has seven volatile fields. The four table-state fields ({@code table}, {@code sizeControl},
 *       {@code nextTable}, {@code transferIndex}) are read once per attempt into a local. The three counter fields
 *       ({@code baseCount}, {@code counterCellsLock}, {@code counterCells}) belong to the striped counter: the
 *       counter classes behind {@code addCount} and {@code sumCount} read each of them once per pass into a
 *       local.</li>
 *   <li>{@code table} is published once per size: its allocation is guarded by a compare-and-set on
 *       {@code sizeControl}, and a larger table replaces it only at the end of a resize.</li>
 *   <li><b>Rule 1: {@code table} changes only while one thread holds {@code sizeControl} exclusively
 *       ({@code SIZE_CONTROL_INITIALIZING}, which no thread can join) or in the commit of the last counted resizer.</b>
 *       Every write to {@code table} and to {@code sizeControl} in this module, and what makes it safe:
 *       the constructors, {@link #startWithDefaultTableSize()} and the off-line build ({@link #beginDetachedBuild()},
 *       {@link #abandonDetachedBuild()}, {@link #publishDetachedTable}) run before any other thread sees the object;
 *       {@code allocateInitialTable} and {@code allocatePresizedTable} write after the compare-and-set to the exclusive
 *       value and release it in a {@code finally}; {@code ResizeTransfer.start} writes after the same compare-and-set
 *       (it puts the value it replaced back, publishes the next table, then stores the first resizing value, or
 *       poisons the value on failure); the subtraction of a leaving resizer is a compare-and-set from a resizing value
 *       it is counted in; {@code commitTransfer} is run by the last counted resizer alone, which holds the
 *       stamp-plus-one value that no thread can join.</li>
 *   <li><b>Rule 2: a thread that has won a compare-and-set on {@code sizeControl} trusts nothing it read before it.</b>
 *       The value of {@code sizeControl} for a table of a given length (its threshold, its stamp) can return for a
 *       different table once a table can shrink and grow again, so a start reads {@code table} again after taking the
 *       exclusive value and puts the value back if it is not the table it meant, and a join reads {@code table} and
 *       {@code nextTable} after it is counted. (A deliberate difference from the JDK source, whose tables only
 *       grow.)</li>
 *   <li><b>Rule 3: {@code sizeControl} holds a resizing value only while {@code nextTable} and
 *       {@code transferIndex} are published</b>: the next table is published under the exclusive value and the
 *       resizing value is stored last.
 *       Whether a thread may join is decided from the resizer count in {@code sizeControl} alone
 *       ({@link SizeControl#isResizeFull}), not from a stamp made of a length the thread read earlier.</li>
 *   <li>A bucket is locked on its first node, and the lock holder re-checks that {@code nodeAt(table, index)} is still
 *       that node after acquiring the lock.</li>
 *   <li>A ForwardingNode means "this bucket moved to nextTable": readers follow it, writers help the transfer then
 *       retry.</li>
 *   <li>A ReservationNode is a placeholder holding a bucket lock during compute; it is never visible to readers
 *       as an element.</li>
 *   <li>sizeControl negative = initializing or resizing; in the resizing case the resize stamp is in the high bits
 *       and the resizer count in the low bits.</li>
 *   <li>hash &gt;= 0 for normal nodes; a negative hash marks a control node (forwarding, tree bin, reservation).</li>
 *   <li>{@link #policy} is set by the constructor and never changes; every decision a variation point governs reads
 *       it, and nothing copies a value out of it.</li>
 * </ul>
 *
 * <h2>Extending the core</h2>
 *
 * <p>A structure built on the table is a <em>layer</em>: a subclass that decides what an element is and offers the
 * operations over it, while this class owns the table, the locking protocol, the count and the resize. The
 * extension contract is exactly the {@code protected} members below plus the types listed here, and nothing else of
 * this package is open to a layer.
 *
 * <p>The types a layer meets; all but {@link TablePolicy} are in this package, public in a package the module does
 * not export:
 * <ol>
 *   <li>{@link HashNode}: what every node has, the hash and the link to the next element; the layer does not subclass
 *       it (the control nodes are the table's own).</li>
 *   <li>{@link ElementNode}: the element base, which adds only the copy hook {@code copyWithNext}; the layer extends
 *       it directly for a key that is not an object, otherwise {@link KeyedNode}.</li>
 *   <li>{@link KeyedNode}: the element; the layer subclasses it for its payload.</li>
 *   <li>{@link TreeNode}: the element of a tree bucket; the layer subclasses it as well.</li>
 *   <li>{@link BinUpdate}: what the layer's bucket code reports back after an update.</li>
 *   <li>{@link Traverser}: the weakly consistent walk over the elements.</li>
 *   <li>{@link TablePolicy}: the variation points the layer passes to a constructor and reads through
 *       {@link #policy}.</li>
 * </ol>
 *
 * <p>The protected hooks, in reading order:
 * <ol>
 *   <li><b>Construct:</b> {@link #ConcurrentHashTable()}, {@link #ConcurrentHashTable(TablePolicy)},
 *       {@link #ConcurrentHashTable(int)}, {@link #ConcurrentHashTable(int, float, int)},
 *       {@link #ConcurrentHashTable(int, float, int, TablePolicy)}, and {@link #startWithDefaultTableSize()} for a copy
 *       constructor that presizes before loading.</li>
 *   <li><b>Policy:</b> the {@link #policy} field, read where a variation point decides; a layer reads
 *       {@code policy.treeifyThreshold()} when it builds a bucket itself; the stored hash of a key is
 *       {@code NodeHash.spreadHash}, fixed, and the read path reads nothing from the policy.</li>
 *   <li><b>Table:</b> the {@link #table} field (read once per attempt into a local; only the core writes it),
 *       {@link #isUnallocated}, {@link #initTable()}, {@link #rejectReservation}.</li>
 *   <li><b>Insertion:</b> {@link #finishInsertion} after a bucket update, with {@link #EMPTY_BIN_LENGTH} for an
 *       insertion into an empty bucket.</li>
 *   <li><b>Counting:</b> {@link #sumCount()}, {@link #addCount}, {@link #NO_RESIZE_CHECK}.</li>
 *   <li><b>Resize:</b> {@link #helpTransfer}, {@link #tryPresize}, {@link #clearTable()}.</li>
 *   <li><b>Traversal:</b> {@link #newTraverser()}, and {@link #tableToWalk()} for the single read of the table, never
 *       null, that an iterator or a bulk task walks.</li>
 *   <li><b>Building a table off-line</b> (deserialization): {@link #beginDetachedBuild()},
 *       {@link #detachedTableLengthFor}, {@link #publishDetachedTable}, {@link #abandonDetachedBuild()}.</li>
 * </ol>
 *
 * <p>The invariants a layer upholds are the ones listed above for the table, plus: it locks a bucket only through
 * the first node ({@code synchronized}) and re-checks that the node is still first; it never leaves a
 * {@link BinUpdate} with a wrong {@code sizeDelta}; and its {@link KeyedNode} subclasses keep the hash and key rules
 * stated on {@link KeyedNode}. A layer needs a serialization or a {@code Cloneable} contract of its own; the core
 * has none.
 */
public abstract class ConcurrentHashTable {

    /**
     * The largest possible table capacity. This value must be exactly 2^30 (1,073,741,824) to stay within Java array
     * allocation and indexing bounds for power of two table sizes.
     */
    static final int MAXIMUM_CAPACITY = 1_073_741_824;

    /**
     * The {@code binLength} that asks {@link #addCount} to record the change without checking whether the table must
     * grow; pass it for a removal or a clear.
     */
    protected static final int NO_RESIZE_CHECK = -1;

    /**
     * The {@code binLength} of an insertion into an empty bucket, for the {@link BinUpdate} or {@link #addCount} of a
     * layer that placed the element with a compare-and-set.
     */
    protected static final int EMPTY_BIN_LENGTH = 0;

    /**
     * Returned by {@code clearBin} when the bucket changed between reading and locking it. These methods otherwise
     * return a count of mappings, never negative, so -1 can say "look at this index again" with no object and no
     * second return value.
     */
    private static final int BIN_CHANGED = -1;

    private static final VarHandle SIZE_CONTROL;

    private static final VarHandle TRANSFER_INDEX;

    static {
        try {
            final MethodHandles.Lookup lookup = MethodHandles.lookup();
            SIZE_CONTROL = lookup.findVarHandle(ConcurrentHashTable.class, "sizeControl", int.class);
            TRANSFER_INDEX = lookup.findVarHandle(ConcurrentHashTable.class, "transferIndex", int.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }

        // Reduce the risk of rare disastrous classloading in first call to LockSupport.park:
        // https://bugs.openjdk.org/browse/JDK-8074773
        Objects.requireNonNull(LockSupport.class);

        // Eager class load observed to help JIT during startup
        Objects.requireNonNull(ReservationNode.class);
    }

    /**
     * The array of buckets. Lazily initialized upon first insertion. Its length is always a power of two.
     * Accessed directly by iterators and views. A layer reads it exactly once per attempt into a local and never
     * writes it: only the core publishes a table (allocation, resize, {@link #publishDetachedTable}).
     */
    @Nullable
    protected volatile HashNode @Nullable [] table;

    /**
     * The next table to use; non-null only while resizing.
     */
    @Nullable
    volatile HashNode @Nullable [] nextTable;

    /**
     * Table initialization and resizing control, see {@link SizeControl} for the four states it encodes.
     */
    volatile int sizeControl;

    /**
     * The next table index (plus one) to split while resizing.
     */
    volatile int transferIndex;

    /**
     * Base counter value, used mainly when there is no contention, but also as a fallback during counter cell creation
     * races. Updated via CAS. The operations on it and on the counter cells are in {@link CounterCells}.
     */
    volatile long baseCount;

    /**
     * Spinlock (locked via CAS) used when creating or expanding the counter cells.
     */
    volatile int counterCellsLock;

    /**
     * Table of counter cells. When non-null, its length is a power of 2.
     */
    @Nullable
    volatile CounterCell @Nullable [] counterCells;

    /**
     * The variation points this table was built with, never null and never changed. The growth load factor, the tree
     * thresholds and the transfer stride are read from it at the line that obeys them; a layer
     * reads it the same way, and keeps no copy of a value.
     */
    protected final TablePolicy policy;

    // ---- construction ----

    /**
     * Creates an empty table with the default initial size (16), allocated on first insertion, and the
     * {@linkplain TablePolicy#DEFAULT default policy}. A layer calls it (implicitly or with {@code super()}) from its
     * no-argument constructor.
     */
    protected ConcurrentHashTable() {
        this.policy = TablePolicy.DEFAULT;
    }

    /**
     * Creates an empty table with the initial table length of the policy (16 for the default policy), allocated on
     * first insertion, that decides by the given policy.
     *
     * @param policy the variation points of the table
     */
    protected ConcurrentHashTable(TablePolicy policy) {
        this.policy = Objects.requireNonNull(policy, "policy");
    }

    /**
     * Creates an empty table with an initial size based on the given number of elements, the default table density
     * and one updating thread, and the {@linkplain TablePolicy#DEFAULT default policy}.
     *
     * @param initialCapacity the number of elements to accommodate without resizing
     * @throws IllegalArgumentException if the capacity is negative
     */
    protected ConcurrentHashTable(int initialCapacity) {
        // the default policy doubles the table at its default growth load factor, so the first table is sized to hold
        // the requested elements at that density
        this(initialCapacity, TablePolicy.DEFAULT_GROWTH_LOAD_FACTOR, 1);
    }

    /**
     * Creates an empty table with an initial size based on the given number of elements, table density and number
     * of concurrently updating threads.
     *
     * @param initialCapacity the number of elements to accommodate without resizing, given the load factor
     * @param loadFactor the table density used to turn the capacity into a table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @throws IllegalArgumentException if the capacity is negative or the load factor or concurrency level is not
     *     positive
     */
    protected ConcurrentHashTable(int initialCapacity, float loadFactor, int concurrencyLevel) {
        this(initialCapacity, loadFactor, concurrencyLevel, TablePolicy.DEFAULT);
    }

    /**
     * Creates an empty table with an initial size based on the given number of elements, table density and number
     * of concurrently updating threads, that decides by the given policy. The {@code loadFactor} keeps its JDK
     * meaning: it sizes the first table and nothing else; the load factor at which the table doubles is the
     * {@linkplain TablePolicy#growthLoadFactor() growth load factor} of the policy.
     *
     * @param initialCapacity the number of elements to accommodate without resizing, given the load factor
     * @param loadFactor the table density used to turn the capacity into a table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @param policy the variation points of the table
     * @throws IllegalArgumentException if the capacity is negative or the load factor or concurrency level is not
     *     positive
     */
    protected ConcurrentHashTable(int initialCapacity, float loadFactor, int concurrencyLevel, TablePolicy policy) {
        if (Float.isNaN(loadFactor) || loadFactor <= 0.0f) {
            throw new IllegalArgumentException("loadFactor must be positive, but was " + loadFactor);
        }
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("initialCapacity must not be negative, but was " + initialCapacity);
        }
        if (concurrencyLevel <= 0) {
            throw new IllegalArgumentException("concurrencyLevel must be positive, but was " + concurrencyLevel);
        }
        // use at least as many bins as threads
        final int capacityForThreads = Math.max(initialCapacity, concurrencyLevel);
        final long requestedSize = (long) (1.0 + (long) capacityForThreads / loadFactor);
        this.sizeControl = requestedSize >= MAXIMUM_CAPACITY ? MAXIMUM_CAPACITY : tableSizeFor((int) requestedSize);
        this.policy = Objects.requireNonNull(policy, "policy");
    }

    /**
     * Returns the power of two table size for the given desired capacity, at most {@link #MAXIMUM_CAPACITY}.
     * See Hacker's Delight, section 3.2.
     */
    static int tableSizeFor(int requestedCapacity) {
        return SizeControl.roundUpToPowerOfTwo(requestedCapacity, MAXIMUM_CAPACITY);
    }

    /**
     * Returns whether the table has not been allocated yet (null or empty); a layer calls it on the local copy of
     * {@link #table} and, if true, calls {@link #initTable()} and retries. The contract {@code null -> true} lets a
     * nullness checker know that the table is non-null in the branch where this returned false.
     */
    @Contract("null -> true")
    protected static boolean isUnallocated(@Nullable HashNode @Nullable [] candidate) {
        return candidate == null || candidate.length == 0;
    }

    /**
     * Makes the first table the {@linkplain TablePolicy#initialTableLength() initial table length} of the policy (16
     * for the default policy) even when the layer will first presize it for a bulk load, as a copy constructor does.
     * Call it before the first insertion, from a constructor, after the constructor of the core has set the policy.
     * It is final because constructors call it, and an override would run before the subclass is initialised.
     */
    protected final void startWithDefaultTableSize() {
        sizeControl = policy.initialTableLength();
    }

    // ---- building a table off-line (deserialization) ----

    /**
     * Starts building a table off-line (deserialization): excludes any allocation of the table meanwhile. The layer
     * must end the build with {@link #publishDetachedTable} or {@link #abandonDetachedBuild()}, and no other thread
     * may see the object until it does.
     */
    protected void beginDetachedBuild() {
        sizeControl = SIZE_CONTROL_INITIALIZING;
    }

    /**
     * Ends a {@link #beginDetachedBuild()} that built nothing: the table is allocated lazily again.
     */
    protected void abandonDetachedBuild() {
        sizeControl = 0;
    }

    /**
     * Returns the table length to build off-line for the given number of elements: the power of two at or above the
     * capacity that holds them at the growth load factor of the policy, at most the maximum capacity.
     */
    protected int detachedTableLengthFor(long elementCount) {
        // the growth load factor: the table is sized so that the elements fit before it would double
        final long wanted = (long) (1.0 + elementCount / policy.growthLoadFactor());
        return wanted >= MAXIMUM_CAPACITY ? MAXIMUM_CAPACITY : tableSizeFor((int) wanted);
    }

    /**
     * Publishes the table the layer built off-line, with its element count, and sets the resize threshold for its
     * length. The layer must have put every element in its bucket, treeified where the bucket reached the treeify
     * threshold of the {@link #policy}, and {@code built} must have the length {@link #detachedTableLengthFor} gave.
     *
     * @param built the finished table
     * @param elementCount the number of elements in it
     */
    protected void publishDetachedTable(@Nullable HashNode[] built, long elementCount) {
        table = built;
        // the growth load factor variation point
        sizeControl = resizeThreshold(built.length, policy.growthLoadFactor());
        baseCount = elementCount;
    }

    // ---- size and traversal ----

    /**
     * Returns the number of elements: an estimate while updates are in flight, possibly transiently negative. A
     * layer clamps it into the range of its own {@code size()}.
     */
    protected long sumCount() {
        return CounterCells.sum(this);
    }

    /**
     * Returns the count as an {@code int}, saturating at zero and at {@link Integer#MAX_VALUE}. The sum of the counter
     * cells is a {@code long} that can be read as transiently negative while writers are in flight, and a layer's
     * {@code size()} must be an {@code int}.
     */
    protected static int countAsInt(long count) {
        if (count < 0) {
            return 0;
        }
        if (count > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int) count;
    }

    /**
     * Returns a traverser over the whole current table, for a layer's iterators, spliterators and scans. The walk is
     * weakly consistent and follows resizes by itself.
     */
    protected Traverser newTraverser() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        final int tableLength = walkedTable.length;
        return new Traverser(walkedTable, tableLength, 0, tableLength);
    }

    /**
     * Returns the table for a walk over the whole structure: the current table, or, before the first insertion, the
     * table with no buckets, so a traverser, an iterator or a bulk task never sees a null table. The null table is
     * private to this class.
     */
    @Nullable
    protected HashNode[] tableToWalk() {
        @Nullable final HashNode[] currentTable = table; // volatile: read exactly once
        return currentTable == null ? noBuckets() : currentTable;
    }

    // ---- finishing an update ----

    /**
     * Throws if {@code first} is a reservation: a compute function is updating the table from inside itself. A layer
     * calls it on the head of a bucket it has locked, in every operation that can run a caller's function.
     */
    protected static void rejectReservation(HashNode first) {
        if (first instanceof ReservationNode) {
            throw new IllegalStateException(ListBin.RECURSIVE_UPDATE);
        }
    }

    /**
     * Finishes an operation that may have added or removed an element: treeifies a long bucket and records the size
     * change. A layer calls it once per update, after it has released the bucket lock.
     *
     * @param currentTable the table the update ran on
     * @param index the bucket the update ran on
     * @param update what the update did; its {@code sizeDelta} must be exact
     */
    protected void finishInsertion(@Nullable HashNode[] currentTable, int index, BinUpdate<?> update) {
        // the treeify threshold variation point; NEVER_TREEIFY is Integer.MAX_VALUE, which no bucket length reaches
        if (update.binLength() >= policy.treeifyThreshold()) {
            treeifyBin(currentTable, index);
        }
        if (update.sizeDelta() != 0) {
            addCount(update.sizeDelta(), update.binLength());
        }
    }

    // ---- clear ----

    /**
     * Removes every element: empties the buckets one by one under their locks, so a concurrent reader may see some
     * removed and some not. A layer's {@code clear()} is this call, and the one place a table is cleared. It reads
     * {@link TablePolicy#shrinkOnClear()} once: if it is set, and the table is longer than the policy's initial table
     * length, the clear is a <em>clearing transfer</em> (below); otherwise, and whenever the clearing transfer cannot
     * start, it is the plain clear that keeps the table.
     *
     * <p>Shrinking is best effort under contention and certain when the clear runs alone: a clear that meets another
     * resize or clearing transfer, or loses the race to claim, does not wait, and empties the table it finds.
     */
    protected void clearTable() {
        if (policy.shrinkOnClear() && clearByTransfer()) {
            return;
        }
        clearBucketByBucket();
    }

    /**
     * The plain clear: empties each bucket of the table, helping a growth it meets and rescanning the new table.
     */
    private void clearBucketByBucket() {
        long delta = 0L; // negative number of deletions
        int index = 0;
        @Nullable HashNode[] currentTable = table;
        // bins are cleared one at a time under their own locks; a forwarded bin means a resize is moving entries (or a
        // clearing transfer has dropped them), so help it and rescan the table it leads to from its first bin
        while (currentTable != null && index < currentTable.length) {
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                index++;
            } else if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                index = 0; // restart
            } else {
                final int cleared = clearBin(currentTable, index, first);
                if (cleared != BIN_CHANGED) {
                    delta -= cleared;
                    index++;
                }
            }
        }
        if (delta != 0L) {
            addCount(delta, NO_RESIZE_CHECK);
        }
    }

    /**
     * Empties one bucket under its lock; returns how many mappings it held, or {@link #BIN_CHANGED}.
     */
    private int clearBin(@Nullable HashNode[] currentTable, int index, HashNode first) {
        // BIN_CHANGED tells clearTable to look at this index again: a head replaced, removed or forwarded since it was
        // read fails this check and the caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return BIN_CHANGED;
            }
            final int removed = countMappings(first);
            setNodeAt(currentTable, index, null);
            return removed;
        }
    }

    /**
     * Returns how many mappings the bucket whose head is {@code first} holds; the caller holds its lock.
     */
    private static int countMappings(HashNode first) {
        HashNode node = firstMapping(first);
        int count = 0;
        while (node != null) {
            count++;
            node = node.next;
        }
        return count;
    }

    // ---- the clearing transfer ----
    //
    // A clearing transfer is a resize that moves nothing: every bucket of the table ends as a forwarding node to one
    // short table, which then becomes the table. It reuses the exclusive hold of sizeControl, so for each place that
    // starts or joins a resize, initialises a table, or reads sizeControl, nextTable or transferIndex, this is what it
    // reads and why it declines while the clearing transfer holds SIZE_CONTROL_INITIALIZING (-1) with nextTable null
    // and transferIndex left as it was (<= 0 in a steady table):
    //  - initTable: reads table first; the table is allocated, so its loop is not entered. A thread that read an
    //    unallocated table before the claim sees sizeControl -1 (busy) and yields, and the table is allocated when it
    //    looks again.
    //  - allocateInitialTable, allocatePresizedTable: reached only by winning a compare-and-set from a non-negative
    //    value; sizeControl is -1, so that compare-and-set fails.
    //  - tryPresize / presizeStep: its loop runs only while sizeControl >= 0; -1 ends it. A step that read a
    //    non-negative value earlier fails its compare-and-set (the value is now -1, or later the threshold of the short
    //    table, which differs from the value it holds unless the table came back to the same length, and then
    //    ResizeTransfer.start reads table again, see ConcurrentHashTable, rule 2).
    //  - treeifyBin: goes through tryPresize, above.
    //  - resizeIfNeeded / startOrJoinResize: the start branch needs a non-negative value; the join branch asks
    //    isResizeFull, which is true for -1 (not a resizing value), and also finds nextTable null.
    //  - helpTransfer / joinTransferOf: the forwarding node a writer meets leads to the short table, which is not
    //    nextTable (null), so isSameTable(next, nextTable) fails and nothing is joined; the writer retries on the
    //    short table. Their other checks (isResizeFull, transferIndex) decline as well.
    //  - ResizeTransfer.start / join / joinCurrent / finishOrLeave: each is reached only from the paths above after a
    //    won compare-and-set from a non-negative or a joinable resizing value; -1 is neither. A resizer counted into
    //    an earlier resize cannot exist: a clearing transfer is claimed only from a steady value.
    //  - addCount / resizeIfNeeded called by a writer that fills the short table: control -1 is "busy", and
    //    startOrJoinResize returns false as above, so the count is recorded and no growth starts before the commit.
    //  - the readers of nextTable (ForwardingNode.find reads the forwarding node's own table; the traverser reads
    //    nothing of sizeControl) are not affected.

    /**
     * Tries the clearing transfer: the table is replaced by a table of the policy's initial table length, and every
     * bucket of the old one becomes a forwarding node to it. Returns false, having changed nothing, if it does not
     * apply or could not claim the table; the caller then runs the plain clear.
     *
     * <p>Invariants: a key is never in both tables (a writer reaches the short table only through the forwarding node
     * of its bucket, which is stored when that bucket's mappings are dropped, or through {@code table} after the
     * commit); no thread joins a clearing transfer.
     */
    private boolean clearByTransfer() {
        final int control = sizeControl; // volatile: read first, then the table, as a presize does
        @Nullable final HashNode[] old = table; // volatile: read exactly once
        if (old == null || old.length <= policy.initialTableLength() || SizeControl.isTableBusy(control)) {
            return false;
        }
        if (!compareAndSetSizeControl(control, SIZE_CONTROL_INITIALIZING)) {
            return false;
        }
        // trust nothing read before the compare-and-set: the value may have come back for another table (rule 2); the
        // value replaced was the live one and the thread is alone, so it is put back
        if (!isSameTable(old, table)) {
            sizeControl = control;
            return false;
        }
        runClearingTransfer(old, control);
        return true;
    }

    /**
     * Forwards every bucket of {@code old} to a new short table, makes that table the table, and releases
     * {@code sizeControl}. The caller holds it exclusively.
     *
     * @param old the table read, still the table
     * @param controlBefore the value of {@code sizeControl} the claim replaced
     */
    private void runClearingTransfer(@Nullable HashNode[] old, int controlBefore) {
        // what sizeControl is released with: the value the claim replaced, unless the commit happened. It is safe when
        // nothing was forwarded yet (the short table could not be allocated): the table is untouched. After the first
        // bucket was forwarded nothing between there and the commit allocates or calls a caller's code, so only an
        // Error can bring the control here with buckets forwarded
        int releasedWith = controlBefore;
        long cleared = 0L;
        try {
            @Nullable final HashNode[] shortTable = newTable(policy.initialTableLength());
            cleared = forwardEveryBucket(old, new ForwardingNode(shortTable));
            table = shortTable;
            releasedWith = resizeThreshold(shortTable.length, policy.growthLoadFactor()); // growth load factor point
        } finally {
            sizeControl = releasedWith;
        }
        if (cleared != 0L) {
            addCount(-cleared, NO_RESIZE_CHECK);
        }
    }

    /**
     * Replaces every bucket of {@code old} by {@code forwarding}; returns how many mappings the buckets held.
     */
    private long forwardEveryBucket(@Nullable HashNode[] old, ForwardingNode forwarding) {
        long cleared = 0L;
        for (int index = 0; index < old.length; index++) {
            cleared += forwardBucket(old, index, forwarding);
        }
        return cleared;
    }

    /**
     * Forwards one bucket, retrying while it changes under the thread; returns how many mappings it held.
     */
    private int forwardBucket(@Nullable HashNode[] old, int index, ForwardingNode forwarding) {
        while (true) {
            final HashNode first = nodeAt(old, index);
            if (first == null) {
                // closing an empty bucket by compare-and-set sends a late writer on; losing means it was filled
                if (compareAndSetNodeAt(old, index, null, forwarding)) {
                    return 0;
                }
            } else if (isForwardingHash(first.hash)) {
                // the exclusive hold means no resize and no other clearing transfer: nothing else forwards a bucket
                throw new IllegalStateException("a forwarding node in a table being cleared by a clearing transfer");
            } else {
                final int forwarded = forwardOccupiedBin(old, index, first, forwarding);
                if (forwarded != BIN_CHANGED) {
                    return forwarded;
                }
            }
        }
    }

    /**
     * Drops one bucket's mappings under its lock and leaves {@code forwarding}; returns the count, or BIN_CHANGED.
     */
    private int forwardOccupiedBin(@Nullable HashNode[] old, int index, HashNode first, ForwardingNode forwarding) {
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(old, index))) {
                return BIN_CHANGED;
            }
            final int dropped = countMappings(first);
            setNodeAt(old, index, forwarding);
            return dropped;
        }
    }

    /**
     * Returns the first element of a bucket: the chain head, a tree bin's list head, or null (a reservation).
     */
    @Nullable
    private static HashNode firstMapping(HashNode first) {
        if (isNormalHash(first.hash)) {
            return first;
        }
        return first instanceof TreeBin<?> treeBin ? treeBin.first : null;
    }

    // ---- table initialization, sizing and resizing ----

    /**
     * Initializes the table, using the size recorded in sizeControl, and returns it. A layer calls it when it found
     * {@link #isUnallocated} true; exactly one racing thread allocates and the others wait for it.
     */
    @Nullable
    protected HashNode[] initTable() {
        @Nullable HashNode[] current = table; // volatile: read exactly once per attempt
        while (isUnallocated(current)) {
            final int control = sizeControl; // volatile: read exactly once per attempt
            if (SizeControl.isTableBusy(control)) {
                Thread.yield(); // lost the initialization race; just spin
            // sizeControl -1 is the initialization lock: exactly one thread wins this CAS and allocates, the others
            // yield until the table is published
            } else if (compareAndSetSizeControl(control, SIZE_CONTROL_INITIALIZING)) {
                return allocateInitialTable(control);
            }
            current = table;
        }
        return current;
    }

    /**
     * Allocates the table; the caller won the right to by setting sizeControl to initializing.
     */
    @Nullable
    private HashNode[] allocateInitialTable(int pendingControl) {
        int controlAfter = pendingControl;
        @Nullable HashNode[] allocated = table; // table is published once: re-read under the exclusion
        try {
            if (isUnallocated(allocated)) {
                final int length = pendingInitialCapacity(pendingControl, policy.initialTableLength());
                allocated = newTable(length);
                table = allocated;
                controlAfter = resizeThreshold(length, policy.growthLoadFactor()); // growth load factor variation point
            }
        } finally {
            sizeControl = controlAfter;
        }
        return allocated;
    }

    /**
     * Adds to the count (a layer calls it directly only when it changed the count outside
     * {@link #finishInsertion}) and, if the table is too small and not already resizing, starts a resize; if already
     * resizing, helps if work is available.
     *
     * @param delta the amount to add
     * @param binLength the bucket length hint: negative means do not check the table size, 1 or less means
     *     check only if the count update was cheap
     */
    protected void addCount(long delta, int binLength) {
        final boolean wantsTotal = binLength > 1;
        final long total = CounterCells.add(this, delta, wantsTotal);
        if (binLength >= 0 && total != CounterCells.TOTAL_UNKNOWN) {
            resizeIfNeeded(total);
        }
    }

    /**
     * Starts or joins a resize while the count is at or above the resize threshold. Rechecks after each
     * transfer because resizes can lag additions.
     */
    private void resizeIfNeeded(long initialCount) {
        long count = initialCount;
        int control = sizeControl; // volatile: read exactly once per attempt
        while (count >= control) {
            @Nullable final HashNode[] currentTable = table; // volatile: read exactly once per attempt
            if (currentTable == null || currentTable.length >= MAXIMUM_CAPACITY) {
                return;
            }
            if (!startOrJoinResize(currentTable, control)) {
                return;
            }
            count = CounterCells.sum(this);
            control = sizeControl;
        }
    }

    /**
     * Tries to start a resize of the table, or to join the one under way; returns false if there is nothing to do.
     */
    private boolean startOrJoinResize(@Nullable HashNode[] currentTable, int control) {
        if (!SizeControl.isTableBusy(control)) {
            // the first resizer takes the table exclusively, which makes it busy; a lost CAS means somebody else
            // started, and the caller re-reads the count; the winner rereads the table (see ResizeTransfer.start)
            if (compareAndSetSizeControl(control, SIZE_CONTROL_INITIALIZING)) {
                ResizeTransfer.start(this, currentTable, control);
            }
            return true;
        }
        // no helper is added once the maximum number of resizers is reached or the last resizer is already finishing,
        // and none to a table held exclusively; the next table and the stride counter are hints for the same decision
        if (isResizeFull(control) || nextTable == null || transferIndex <= 0) {
            return false;
        }
        // joining: one more resizer is counted in the low bits of sizeControl before it starts claiming strides, and
        // works on the tables read after it is counted
        if (compareAndSetSizeControl(control, control + 1)) {
            ResizeTransfer.joinCurrent(this);
        }
        return true;
    }

    /**
     * Helps the transfer if a resize is in progress, because the caller met a forwarding node (a node whose hash
     * says so; the layer tests the hash and never needs the node's type). The layer must retry its operation on the
     * returned table. It joins a growth only: the forwarding node of a clearing transfer leads to the short table,
     * which is not {@code nextTable} (that stays null), so nothing is joined and the short table is returned.
     *
     * @return the table the caller should retry on
     */
    @Nullable
    protected HashNode @Nullable [] helpTransfer(@Nullable HashNode @Nullable [] currentTable,
            HashNode first) {
        if (currentTable != null && first instanceof ForwardingNode forwarding) {
            @Nullable final HashNode[] next = forwarding.nextTable;
            if (next != null) {
                joinTransferOf(currentTable, next);
                return next;
            }
        }
        return table;
    }

    private void joinTransferOf(@Nullable HashNode[] oldTable, @Nullable HashNode[] next) {
        // the checks of the tables and of the control value are hints; what the resizer works on is read after it is
        // counted (ResizeTransfer.joinCurrent)
        while (isSameTable(next, nextTable) && isSameTable(table, oldTable)) {
            final int control = sizeControl; // volatile: read exactly once per attempt
            // stop when the resize has finished, is full, or has no unclaimed stride left (transferIndex <= 0)
            if (isResizeFull(control) || transferIndex <= 0) {
                return;
            }
            // register as one more resizer before running; a lost CAS re-reads sizeControl
            if (compareAndSetSizeControl(control, control + 1)) {
                ResizeTransfer.joinCurrent(this);
                return;
            }
        }
    }

    /**
     * Tries to presize the table to accommodate the given number of elements; a layer calls it before a bulk load.
     *
     * @param size number of elements (does not need to be perfectly accurate)
     */
    protected void tryPresize(int size) {
        final int targetCapacity = size >= MAXIMUM_CAPACITY / 2 ? MAXIMUM_CAPACITY
                : tableSizeFor(size + size / 2 + 1);
        int control = sizeControl; // volatile: read exactly once per attempt
        while (control >= 0 && presizeStep(control, targetCapacity)) {
            control = sizeControl;
        }
    }

    /**
     * One attempt of {@link #tryPresize}; returns false when no further attempt is useful.
     */
    private boolean presizeStep(int control, int targetCapacity) {
        @Nullable final HashNode[] currentTable = table; // volatile: read exactly once per attempt
        if (isUnallocated(currentTable)) {
            allocatePresizedTable(control, targetCapacity, currentTable);
            return true;
        }
        if (targetCapacity <= control || currentTable.length >= MAXIMUM_CAPACITY) {
            return false;
        }
        // start the resize only if the table was not replaced since it was read (a hint); the CAS takes the table
        // exclusively and ResizeTransfer.start reads the table again before it trusts the one read here
        if (isSameTable(currentTable, table) && compareAndSetSizeControl(control, SIZE_CONTROL_INITIALIZING)) {
            ResizeTransfer.start(this, currentTable, control);
        }
        return true;
    }

    private void allocatePresizedTable(int control, int targetCapacity,
            @Nullable HashNode @Nullable [] seenTable) {
        final int length = Math.max(control, targetCapacity);
        // takes the same initialization lock as initTable; the finally clause releases it by writing the new threshold,
        // or the original value if the table appeared meanwhile
        if (!compareAndSetSizeControl(control, SIZE_CONTROL_INITIALIZING)) {
            return;
        }
        int controlAfter = control;
        try {
            if (isSameTable(table, seenTable)) {
                table = newTable(length);
                controlAfter = resizeThreshold(length, policy.growthLoadFactor()); // growth load factor variation point
            }
        } finally {
            sizeControl = controlAfter;
        }
    }

    // ---- hooks for ResizeTransfer ----

    final boolean compareAndSetSizeControl(int expected, int updated) {
        // sizeControl is the one word that serialises initialization, resize start and resizer counting
        return SIZE_CONTROL.compareAndSet(this, expected, updated);
    }

    final boolean compareAndSetTransferIndex(int expected, int updated) {
        // transferIndex hands out strides of the old table; the CAS gives each stride to exactly one resizing thread
        return TRANSFER_INDEX.compareAndSet(this, expected, updated);
    }

    /**
     * Publishes the next table as the table, after the last resizer has moved every bucket.
     */
    final void commitTransfer(@Nullable HashNode[] next, int oldLength) {
        nextTable = null;
        table = next;
        sizeControl = resizeThreshold(oldLength * 2, policy.growthLoadFactor()); // growth load factor variation point
    }

    // ---- treeification ----

    /**
     * Replaces all linked nodes in the bucket at the given index by a tree bin, unless the table is too small,
     * in which case it is resized instead.
     */
    final void treeifyBin(@Nullable HashNode[] currentTable, int index) {
        final int tableLength = currentTable.length;
        // the minimum treeify capacity of the policy: a shorter table grows instead of treeifying
        if (tableLength < TableTuning.minTreeifyCapacity(policy)) {
            tryPresize(tableLength * 2);
            return;
        }
        if (!(nodeAt(currentTable, index) instanceof KeyedNode<?> first)) {
            return; // an empty bucket, or one that is already a tree, moving or reserved
        }
        // re-check the head under its lock: the bin may have been replaced, removed or forwarded since it was read
        synchronized (first) {
            if (first.isSameNodeAs(nodeAt(currentTable, index))) {
                setNodeAt(currentTable, index, TreeBin.treeifying(first));
            }
        }
    }
}
