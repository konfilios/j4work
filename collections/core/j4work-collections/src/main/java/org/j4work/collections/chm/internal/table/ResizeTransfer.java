package org.j4work.collections.chm.internal.table;

import static org.j4work.collections.chm.internal.bin.NodeHash.isForwardingHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.isInLowHalf;
import static org.j4work.collections.chm.internal.bin.NodeHash.isNormalHash;
import static org.j4work.collections.chm.internal.bin.TableAccess.compareAndSetNodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.newTable;
import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.setNodeAt;

import org.j4work.collections.chm.internal.bin.ForwardingNode;
import org.j4work.collections.chm.internal.bin.ListBin;
import org.j4work.collections.chm.internal.bin.ReservationNode;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.internal.bin.TreeNodeChain;
import org.jspecify.annotations.Nullable;

/**
 * One thread's share of doubling the table: it repeatedly claims a stride of buckets of the old table, moves
 * each bucket's mappings to the next table, and leaves a {@link ForwardingNode} in the old bucket.
 *
 * <p>The thread that starts a resize allocates the next table; threads that find a resize under way (a
 * forwarding node, or an insertion into a long bucket) join it. Threads claim strides through the map's
 * {@code transferIndex}, counting down from the end of the table, so they rarely contend. Because the
 * table length is a power of two, the mappings of old bucket {@code i} go either to bucket {@code i} (the
 * "low" half) or to {@code i + oldLength} (the "high" half) of the next table, according to one hash bit.
 * Whichever thread leaves last sweeps the old table once more before it publishes the next table.
 *
 * <p>One instance lives for one thread's participation in one resize.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> readers are never blocked: they read the old bucket until the forwarding node
 *       appears, then follow it to the next table, where the mappings were stored first.</li>
 *   <li><b>Write path:</b> a bucket is moved under its lock, so a writer to that bucket waits for the move; other
 *       writers that reach a moved bucket help the resize instead of waiting for it.</li>
 *   <li><b>Memory:</b> the next table, plus copies of the nodes that cannot be shared: on average only about
 *       a sixth of a bucket's nodes are cloned, because the run of nodes at the end of a chain that all go to
 *       the same half is reused as is.</li>
 *   <li><b>Ordering:</b> the next table's buckets are stored before the forwarding node is released into the old
 *       bucket, so whoever sees the forwarding node sees the moved mappings.</li>
 *   <li><b>Iteration consistency:</b> traversals follow forwarding nodes without skipping or repeating a mapping.</li>
 *   <li><b>size():</b> unchanged by a resize.</li>
 *   <li><b>Resize behaviour:</b> this class is the resize behaviour: doubling, in strides, with helpers.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>A ForwardingNode means "this bucket moved to nextTable": readers follow it, writers help the transfer
 *       and then retry.</li>
 *   <li>sizeControl negative = resizing, with the resize stamp in the high bits and the resizer count in the low
 *       bits (see {@link SizeControl}).</li>
 *   <li>The table is published once the last resizer has swept every bucket twice-checked: buckets are
 *       processed from the last towards the first, so every bucket is usable by a traversal in both tables.</li>
 *   <li>A bucket's lock is its first node's monitor and the first node is re-checked after acquiring it.</li>
 * </ul>
 */
final class ResizeTransfer {

    /**
     * A thread's stride is the table length divided by this many times the processor count.
     */
    private static final int STRIDES_PER_PROCESSOR = 8;

    private final ConcurrentHashTable owner;
    @Nullable
    private final HashNode[] table;
    private final int tableLength;
    private final int stride;
    @Nullable
    private final HashNode[] nextTable;
    private final int nextLength;
    private final ForwardingNode forwardingNode;
    /**
     * Whether the cursor must move to the next bucket before the next step.
     */
    private boolean advance = true;
    /**
     * Set by the last resizer while it sweeps the whole old table once more before publishing.
     */
    private boolean finishing;
    /**
     * The bucket being processed.
     */
    private int index;
    /**
     * The lowest bucket of the stride this thread claimed.
     */
    private int bound;

    /**
     * Creates a participation in the resize of {@code table} into {@code nextTable}.
     *
     * @param owner the table being resized
     * @param table the old table
     * @param nextTable the next table, already published as {@code owner.nextTable}
     */
    private ResizeTransfer(ConcurrentHashTable owner, @Nullable HashNode[] table,
            @Nullable HashNode[] nextTable) {
        this.owner = owner;
        this.table = table;
        this.nextTable = nextTable;
        this.tableLength = table.length;
        this.nextLength = nextTable.length;
        // the transfer stride of the policy
        this.stride = strideFor(tableLength, TableTuning.transferStride(owner.policy));
        this.forwardingNode = new ForwardingNode(nextTable);
    }

    /**
     * Takes part in the resize that is under way, as a resizer the caller has already counted into {@code sizeControl}.
     * The tables are read now, after the count, and not taken from what the caller read before its compare-and-set: the
     * value the caller won on may have been left by an older resize of a table of the same length, and only what is
     * read while counted is the live resize. They cannot change while this thread is counted, because only the last
     * resizer to leave publishes the next table and clears {@code nextTable}; and {@code nextTable} is not null,
     * because a resizing value is stored only after the next table is published (see {@link #start}).
     */
    static void joinCurrent(ConcurrentHashTable owner) {
        @Nullable final HashNode[] liveTable = owner.table;
        @Nullable final HashNode[] liveNext = owner.nextTable;
        if (liveTable == null || liveNext == null) {
            // cannot happen while the rules of ConcurrentHashTable hold; a failure must be loud, not a skipped join
            throw new IllegalStateException("counted into a resize with no table or no next table");
        }
        join(owner, liveTable, liveNext);
    }

    private static void join(ConcurrentHashTable owner, @Nullable HashNode[] table,
            @Nullable HashNode[] nextTable) {
        new ResizeTransfer(owner, table, nextTable).run();
    }

    /**
     * Starts the resize of {@code table}: allocates the next table, opens it for claiming and takes part. The caller
     * holds {@code sizeControl} exclusively ({@link SizeControl#SIZE_CONTROL_INITIALIZING}), having replaced
     * {@code controlRead} by compare-and-set, so no other thread acts on the table state meanwhile.
     *
     * <p>Nothing read before the compare-and-set is trusted: if {@code owner.table} is no longer {@code table}, the
     * thread was slow and the table was replaced, perhaps by a table of the same length with the same
     * {@code controlRead}; it puts the value back (the value it replaced was the live one, and it is alone) and leaves.
     * Otherwise the next table and {@code transferIndex} are published first, and the resizing value that lets other
     * threads join is stored last, so that no resizing value is ever visible while {@code nextTable} is null. If the
     * next table cannot be allocated no resize is tried again, as upstream: any failure poisons {@code sizeControl},
     * here from the exclusive value, with no resizing value ever shown.
     *
     * @param owner the table being resized
     * @param table the table the caller read and meant to resize
     * @param controlRead the value of {@code sizeControl} the caller replaced
     */
    static void start(ConcurrentHashTable owner, @Nullable HashNode[] table, int controlRead) {
        if (owner.table != table) {
            owner.sizeControl = controlRead;
            return;
        }
        @Nullable final HashNode[] nextTable;
        try {
            nextTable = newTable(table.length * 2);
        // as upstream: any failure to allocate poisons sizeControl so no resize is tried again
        } catch (Throwable failure) {
            owner.sizeControl = Integer.MAX_VALUE;
            return;
        }
        owner.nextTable = nextTable;
        owner.transferIndex = table.length;
        // last: from here on a thread may join, and it finds the next table and the stride counter
        owner.sizeControl = SizeControl.firstResizerValue(table.length);
        join(owner, table, nextTable);
    }

    /**
     * Returns the number of buckets a thread claims at a time: its share of the table, but never fewer than the
     * transfer stride of the table's policy.
     *
     * @param tableLength the length of the table being transferred
     * @param minStride the policy's transfer stride, the fewest buckets a thread claims
     */
    private static int strideFor(int tableLength, int minStride) {
        final int perThread = CpuCount.AVAILABLE > 1 ? tableLength / STRIDES_PER_PROCESSOR / CpuCount.AVAILABLE
                : tableLength;
        return Math.max(perThread, minStride);
    }

    /**
     * Takes part in the resize until this thread has no more buckets to move.
     */
    private void run() {
        boolean leave = false;
        while (!leave) {
            advanceCursor();
            leave = step();
        }
    }

    /**
     * Moves the cursor to the next bucket this thread must process, claiming a new stride if needed.
     */
    private void advanceCursor() {
        while (advance) {
            index--;
            final boolean withinStride = index >= bound || finishing;
            advance = !withinStride && !claimStride();
        }
    }

    /**
     * Claims the next stride of buckets below {@code transferIndex}.
     *
     * @return true if the cursor is now set (to a new stride, or to -1 when nothing is left); false to try again
     */
    private boolean claimStride() {
        final int unclaimedEnd = owner.transferIndex; // volatile: read exactly once per attempt
        if (unclaimedEnd <= 0) {
            index = -1;
            return true;
        }
        final int strideStart = unclaimedEnd > stride ? unclaimedEnd - stride : 0;
        // transferIndex counts down from the old length; the winner of this CAS owns the bins [strideStart,
        // unclaimedEnd) and no other resizer visits them
        if (owner.compareAndSetTransferIndex(unclaimedEnd, strideStart)) {
            bound = strideStart;
            index = unclaimedEnd - 1;
            return true;
        }
        return false;
    }

    /**
     * Processes the bucket under the cursor, or finishes; returns true when this thread is done.
     */
    private boolean step() {
        if (index < 0 || index >= tableLength || index + tableLength >= nextLength) {
            return finishOrLeave();
        }
        final HashNode first = nodeAt(table, index);
        if (first == null) {
            // an empty bin is closed with a forwarding node by CAS so that a concurrent insertion fails and is
            // redirected to the new table; if the CAS loses the bin is no longer empty and is visited again
            advance = compareAndSetNodeAt(table, index, null, forwardingNode);
        } else if (isForwardingHash(first.hash)) {
            advance = true; // already processed
        } else {
            transferBin(first);
        }
        return false;
    }

    /**
     * The cursor ran past the table: either publish the next table (the last resizer, on its confirming sweep),
     * or leave the resize, or become the last resizer and sweep once more.
     */
    private boolean finishOrLeave() {
        if (finishing) {
            owner.commitTransfer(nextTable, tableLength);
            return true;
        }
        final int control = owner.sizeControl; // volatile: read exactly once
        // deregister this resizer; only the last one out sweeps the table once more before the new table is published
        if (!owner.compareAndSetSizeControl(control, control - 1)) {
            return false;
        }
        if (!SizeControl.isLastResizerLeaving(control, tableLength)) {
            return true;
        }
        finishing = true; // sweep the whole table once more before publishing, to catch buckets missed by others
        advance = true;
        index = tableLength;
        return false;
    }

    /**
     * Moves one non-empty, not yet moved bucket, under its lock.
     */
    private void transferBin(HashNode first) {
        // the bin is locked while it is split, so no writer changes it; once both halves are published the old bin is
        // marked forwarded, which sends later readers and writers to the new table
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(table, index))) {
                return; // the bucket changed before we locked it: look at it again
            }
            if (first instanceof ElementNode keyed) {
                splitListBin(keyed);
            } else if (first instanceof TreeBin<?> treeBin) {
                splitTreeBin(treeBin);
            } else if (first instanceof ReservationNode) {
                throw new IllegalStateException(ListBin.RECURSIVE_UPDATE);
            } else {
                return;
            }
            advance = true;
        }
    }

    /**
     * Splits a chain into the low and high halves. The run of nodes at the end of the chain that all go to the same
     * half is reused; the nodes before it are copied, which reverses their order.
     */
    private void splitListBin(ElementNode first) {
        final ElementNode lastRun = findLastRun(first);
        final boolean lastRunIsLow = isInLowHalf(lastRun.hash, tableLength);
        ElementNode low = lastRunIsLow ? lastRun : null;
        ElementNode high = lastRunIsLow ? null : lastRun;
        ElementNode node = first;
        while (node != null && !node.isSameNodeAs(lastRun)) { // the last run is reached before the chain ends
            final int hash = node.hash;
            if (isInLowHalf(hash, tableLength)) {
                low = node.copyWithNext(low);
            } else {
                high = node.copyWithNext(high);
            }
            node = node.next;
        }
        publishSplitBin(low, high);
    }

    /**
     * Returns the first node of the maximal run at the end of the chain whose nodes all go to the same half.
     */
    private ElementNode findLastRun(ElementNode first) {
        boolean runIsLow = isInLowHalf(first.hash, tableLength);
        ElementNode lastRun = first;
        for (ElementNode node = first.next; node != null; node = node.next) {
            final boolean nodeIsLow = isInLowHalf(node.hash, tableLength);
            if (nodeIsLow != runIsLow) {
                runIsLow = nodeIsLow;
                lastRun = node;
            }
        }
        return lastRun;
    }

    /**
     * Splits a tree bin into the low and high halves, each becoming a tree again or, if small, a chain.
     */
    private void splitTreeBin(TreeBin<?> treeBin) {
        splitTreeBinOf(treeBin);
    }

    /**
     * The typed body of {@link #splitTreeBin}: the capture of the bin's node type lets the chains be typed.
     */
    private <K> void splitTreeBinOf(TreeBin<K> treeBin) {
        final TreeNodeChain<K> lowChain = new TreeNodeChain<>();
        final TreeNodeChain<K> highChain = new TreeNodeChain<>();
        for (KeyedNode<K> node = treeBin.first; node != null; node = node.nextKeyed()) {
            final int hash = node.hash;
            final TreeNode<K> copy = node.copyAsTreeNode();
            if (isInLowHalf(hash, tableLength)) {
                lowChain.add(copy);
            } else {
                highChain.add(copy);
            }
        }
        final HashNode low = halfOf(lowChain, highChain, treeBin);
        final HashNode high = halfOf(highChain, lowChain, treeBin);
        publishSplitBin(low, high);
    }

    /**
     * Returns the bucket for one half of a split tree bin: a chain if it is small, a new tree bin if it is large and
     * the other half is not empty, and the old bin itself if all its nodes stayed together.
     */
    @Nullable
    private <K> HashNode halfOf(TreeNodeChain<K> half, TreeNodeChain<K> otherHalf, TreeBin<K> treeBin) {
        // the untreeify threshold variation point
        if (half.length() <= TableTuning.untreeifyThreshold(owner.policy)) {
            return ListBin.untreeify(half.head());
        }
        return otherHalf.length() != 0 ? new TreeBin<>(half.nonEmptyHead()) : treeBin;
    }

    /**
     * Stores the two halves in the next table, then forwards the old bucket to it.
     */
    private void publishSplitBin(@Nullable HashNode low, @Nullable HashNode high) {
        // the halves reach the new table before the forwarding node reaches the old one, so a reader redirected by the
        // forwarding node always finds complete halves (release writes)
        setNodeAt(nextTable, index, low);
        setNodeAt(nextTable, index + tableLength, high);
        setNodeAt(table, index, forwardingNode);
    }
}
