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

package org.j4work.collections.chm.internal.bin;

import static org.j4work.collections.chm.internal.bin.KeyOrdering.comparableClassFor;
import static org.j4work.collections.chm.internal.bin.KeyOrdering.compareComparables;
import static org.j4work.collections.chm.internal.bin.KeyOrdering.tieBreakOrder;
import static org.j4work.collections.chm.internal.bin.NodeHash.TREE_BIN_HASH;
import static org.j4work.collections.chm.internal.bin.RedBlackBalancing.balanceDeletion;
import static org.j4work.collections.chm.internal.bin.RedBlackBalancing.balanceInsertion;
import static org.j4work.collections.chm.internal.bin.TableAccess.setNodeAt;
import static org.j4work.collections.chm.internal.bin.TreeBinLockState.READER;
import static org.j4work.collections.chm.internal.bin.TreeBinLockState.UNLOCKED;
import static org.j4work.collections.chm.internal.bin.TreeBinLockState.WRITER;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.table.TreeNode;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.locks.LockSupport;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The head of a bucket that grew too long: instead of the chain, it points to the red-black tree of
 * {@link TreeNode}s that holds the mappings, so lookups stay O(log n) under heavy hash collisions.
 *
 * <p>A TreeBin holds no user key or value. It keeps the tree's {@code root}, the head of the nodes'
 * list form ({@code first}, linked by {@code next}), and a small read-write lock ({@code lockState}) that is
 * parasitic on the bucket's own lock: structural changes to the tree (rotations may change the root and
 * the links) are already serialized by the bucket lock, but must wait for readers that are inside the tree.
 * Readers never block: if a writer holds or awaits the root lock they walk the list form instead.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free. Normally one CAS to enter as a reader and one atomic add to leave, then
 *       an O(log n) tree search; while a writer holds or awaits the lock, a linear scan of the list. The
 *       slow path is not fast but maximizes aggregate throughput.</li>
 *   <li><b>Write path:</b> under the bucket lock; only the rebalancing step takes the root write lock, and
 *       waits for readers to drain. At most one writer can wait, so a single {@code waiter} field suffices.</li>
 *   <li><b>Memory:</b> a tree node is larger than a list node (four more links and a flag); a TreeBin
 *       adds the lock fields.</li>
 *   <li><b>Ordering:</b> {@code lockState}, {@code first} and {@code waiter} are volatile; {@code root} and
 *       the tree links are plain and protected by the lock protocol.</li>
 *   <li><b>Iteration consistency:</b> iterators walk {@code first}/{@code next}, which tree restructuring
 *       never changes, so they are weakly consistent as for plain buckets.</li>
 *   <li><b>size():</b> n/a (counted by {@code CounterCells}).</li>
 *   <li><b>Resize behaviour:</b> a transfer reads the list form, builds new TreeNodes and either new TreeBins
 *       or plain lists (when a half is small enough, see {@code ResizeTransfer}).</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>TreeBin readers may traverse the list form while a writer holds the tree lock (lockState bits).</li>
 *   <li>{@code lockState} is 0 (free), has {@link TreeBinLockState#WRITER} set (write-locked), {@link
 *       TreeBinLockState#WAITER} set (a writer is parked waiting), and a multiple of {@link TreeBinLockState#READER}
 *       counting the readers inside the tree.</li>
 *   <li>The write lock is taken only when no reader is inside the tree; it is held by the thread that holds
 *       the bucket lock; at most one thread waits for it.</li>
 *   <li>A node is a TreeBin's {@code first} or reachable from it by {@code next}, and every such node is in
 *       the tree.</li>
 * </ul>
 *
 * @param <K> the key type
 */
public final class TreeBin<K> extends HashNode {

    private static final VarHandle LOCK_STATE;

    private static final VarHandle WAITER_THREAD;

    static {
        try {
            final MethodHandles.Lookup lookup = MethodHandles.lookup();
            LOCK_STATE = lookup.findVarHandle(TreeBin.class, "lockState", int.class);
            WAITER_THREAD = lookup.findVarHandle(TreeBin.class, "waiter", Thread.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Nullable
    public TreeNode<K> root;
    @Nullable
    public volatile TreeNode<K> first;
    @Nullable
    volatile Thread waiter;
    volatile int lockState;

    /**
     * Creates a bin from the list of nodes headed by {@code firstNode}, building the tree by inserting
     * them one by one.
     */
    public TreeBin(TreeNode<K> firstNode) {
        super(TREE_BIN_HASH);
        this.first = firstNode;
        TreeNode<K> treeRoot = null;
        TreeNode<K> node = firstNode;
        while (node != null) {
            final TreeNode<K> following = node.nextTree();
            node.left = null;
            node.right = null;
            if (treeRoot == null) {
                node.parent = null;
                node.red = false;
                treeRoot = node;
            } else {
                attachBelow(treeRoot, node);
                treeRoot = balanceInsertion(treeRoot, node);
            }
            node = following;
        }
        this.root = treeRoot;
        assert checkInvariants(root);
    }

    /**
     * Creates a bin for the nodes of a plain chain, copying each mapping into a tree node.
     */
    public static <K> TreeBin<K> treeifying(KeyedNode<K> first) {
        final TreeNodeChain<K> chain = new TreeNodeChain<>();
        for (KeyedNode<K> node = first; node != null; node = node.nextKeyed()) {
            chain.add(node.copyAsTreeNode());
        }
        return new TreeBin<>(chain.nonEmptyHead());
    }

    /**
     * Links {@code node}, which is not yet in the tree, as a leaf at the place its hash and key dictate.
     */
    private static <K> void attachBelow(TreeNode<K> treeRoot, TreeNode<K> node) {
        Class<?> keyClass = null;
        TreeNode<K> parent = treeRoot;
        while (true) {
            // order by hash, then by compareTo when the keys share a comparable class, then by tieBreakOrder: a total
            // order, so inserting never has to search
            int direction = Integer.compare(node.hash, parent.hash);
            if (direction == 0) {
                if (keyClass == null) {
                    keyClass = comparableClassFor(node.key);
                }
                direction = orderByComparison(keyClass, node.key, parent.key);
                if (direction == 0) {
                    direction = tieBreakOrder(node.key, parent.key);
                }
            }
            // loop exit: a null child slot is where the node is attached; the tree is still private to the constructor,
            // so nothing is locked
            final TreeNode<K> child = direction <= 0 ? parent.left : parent.right;
            if (child == null) {
                node.parent = parent;
                if (direction <= 0) {
                    parent.left = node;
                } else {
                    parent.right = node;
                }
                return;
            }
            parent = child;
        }
    }

    /**
     * Returns {@code key.compareTo(otherKey)} if the keys are comparable with each other, else 0.
     */
    private static int orderByComparison(@Nullable Class<?> keyClass, Object key, Object otherKey) {
        if (keyClass == null) {
            return 0;
        }
        return compareComparables(keyClass, key, otherKey);
    }

    // ---- the root lock ----

    /**
     * Acquires the write lock for tree restructuring.
     */
    private void lockRoot() {
        // the root lock only keeps lock-free readers of the tree out while a rebalance rewires nodes; writers are
        // already serialised by the bin's monitor
        if (!LOCK_STATE.compareAndSet(this, UNLOCKED, WRITER)) {
            contendedLock(); // offload to a separate method
        }
    }

    /**
     * Releases the write lock for tree restructuring.
     */
    private void unlockRoot() {
        // a plain volatile store releases it: while WRITER is set readers cannot enter and the holder is the only
        // thread that writes the word
        lockState = UNLOCKED;
    }

    /**
     * Acquires the write lock after the fast path failed, parking until the readers inside the tree have
     * left. The writer announces itself with {@link TreeBinLockState#WAITER} and registers as the one {@code waiter};
     * the last reader to leave sees both and unparks it.
     */
    private void contendedLock() {
        final Thread current = Thread.currentThread();
        boolean acquired = false;
        // loop exit: the CAS to WRITER succeeded, which needs no reader inside; the writer spins, announces WAITER and
        // then parks until the last reader unparks it
        while (!acquired) {
            final int state = lockState; // volatile: read exactly once per attempt
            acquired = tryAcquireRootLock(state, current);
        }
    }

    /**
     * One attempt of {@link #contendedLock()}; returns whether the lock is now held.
     */
    private boolean tryAcquireRootLock(int state, Thread current) {
        // protocol: take the lock if no reader is inside; else set WAITER, register as the single parked waiter, and
        // park until the last reader leaves
        if (TreeBinLockState.isTakeableByWriter(state)) { // no writer and no readers: take the lock
            if (!LOCK_STATE.compareAndSet(this, state, WRITER)) {
                return false;
            }
            if (waiter == current) {
                WAITER_THREAD.compareAndSet(this, current, (Thread) null);
            }
            return true;
        }
        if (!TreeBinLockState.hasWaitingWriter(state)) { // announce that a writer is waiting
            LOCK_STATE.compareAndSet(this, state, TreeBinLockState.withWaitingWriter(state));
            return false;
        }
        final Thread registered = waiter; // volatile: read exactly once
        if (registered == null) {
            WAITER_THREAD.compareAndSet(this, (Thread) null, current);
        } else if (registered == current) {
            LockSupport.park(this);
        }
        return false;
    }

    // ---- lookup ----

    /**
     * Returns the node for the key, or null. Searches the tree from the root, but scans the list form
     * when the lock is not available to a reader.
     */
    @Override
    @Nullable
    public final ElementNode find(int lookupHash, @Nullable Object lookupKey) {
        if (lookupKey == null) {
            return null;
        }
        KeyedNode<K> node = first;
        while (node != null) {
            // never blocks a reader: while a writer holds or awaits the root lock the list form (always consistent) is
            // scanned instead of the tree; otherwise register as a reader by adding READER to lockState
            final int state = lockState; // volatile: read exactly once per attempt
            if (TreeBinLockState.excludesReaders(state)) {
                // a writer holds or awaits the root lock: do not wait for it, scan the list form instead
                if (node.matches(lookupHash, lookupKey)) {
                    return node;
                }
                node = node.nextKeyed();
            } else if (LOCK_STATE.compareAndSet(this, state, state + READER)) {
                return searchTreeAsReader(lookupHash, lookupKey);
            }
        }
        return null;
    }

    /**
     * Searches the tree; the caller has registered as a reader, and this method deregisters it.
     */
    @Nullable
    private TreeNode<K> searchTreeAsReader(int lookupHash, Object lookupKey) {
        try {
            final TreeNode<K> treeRoot = root;
            return treeRoot == null ? null : treeRoot.findTreeNode(lookupHash, lookupKey, null);
        } finally {
            // deregister this reader; the last one out wakes the waiting writer, if any
            final int stateBeforeLeaving = (int) LOCK_STATE.getAndAdd(this, -READER);
            if (TreeBinLockState.isLastReaderLeavingWithWaitingWriter(stateBeforeLeaving)) {
                wakeWaitingWriter(); // the last reader out wakes the waiting writer
            }
        }
    }

    private void wakeWaitingWriter() {
        final Thread parkedWriter = waiter; // volatile: read exactly once
        if (parkedWriter != null) {
            LockSupport.unpark(parkedWriter);
        }
    }

    // ---- insertion ----

    /**
     * Finds the node for the candidate's key, or adds the candidate. The caller holds the bucket lock. The
     * candidate is built by the caller because only the caller knows its payload; when the key is already present
     * it is simply dropped (a tree bucket is the rare path, so the allocation is not worth a second descent).
     *
     * @param candidate a new, unlinked tree node with the hash, key and payload to add
     * @return the existing node for the key, or null if the candidate was added
     */
    @Nullable
    public final TreeNode<K> putTreeVal(TreeNode<K> candidate) {
        final TreeNode<K> treeRoot = root;
        if (treeRoot == null) {
            root = candidate;
            first = candidate;
        } else {
            final TreeNode<K> existing = findOrLinkNode(candidate, treeRoot);
            if (existing != null) {
                return existing;
            }
        }
        assert checkInvariants(root);
        return null;
    }

    /**
     * Descends from the root to the place for the key. Returns the node already holding the key, or links
     * a new node there and returns null.
     */
    @Nullable
    private TreeNode<K> findOrLinkNode(TreeNode<K> candidate, TreeNode<K> treeRoot) {
        final int putHash = candidate.hash;
        final K putKey = candidate.key;
        Class<?> keyClass = null;
        boolean searchedChildren = false;
        TreeNode<K> parent = treeRoot;
        while (true) {
            // runs under the bin's monitor, so no other writer changes the shape; order is hash, then compareTo, then
            // (once, for equal hashes with no usable order) a search of both subtrees, then tieBreakOrder
            int direction = Integer.compare(putHash, parent.hash);
            if (direction == 0) {
                if (parent.hasKey(putKey)) {
                    return parent;
                }
                if (keyClass == null) {
                    keyClass = comparableClassFor(putKey);
                }
                direction = orderByComparison(keyClass, putKey, parent.key);
            }
            if (direction == 0) { // equal hashes and no usable order: look in both subtrees once, then tie-break
                final TreeNode<K> found = searchedChildren ? null : searchChildren(parent, putHash, putKey, keyClass);
                searchedChildren = true;
                if (found != null) {
                    return found;
                }
                direction = tieBreakOrder(putKey, parent.key);
            }
            final TreeNode<K> child = direction <= 0 ? parent.left : parent.right;
            // loop exit: a null child is where the candidate is linked; an existing node with the key was returned
            // above instead
            if (child == null) {
                linkNewNode(treeRoot, parent, direction, candidate);
                return null;
            }
            parent = child;
        }
    }

    @Nullable
    private static <K> TreeNode<K> searchChildren(TreeNode<K> parent, int lookupHash, Object lookupKey,
            @Nullable Class<?> keyClass) {
        TreeNode<K> found = null;
        if (parent.left != null) {
            found = parent.left.findTreeNode(lookupHash, lookupKey, keyClass);
        }
        if (found == null && parent.right != null) {
            found = parent.right.findTreeNode(lookupHash, lookupKey, keyClass);
        }
        return found;
    }

    /**
     * Adds a new node as the head of the list form and as a child of {@code parent}, then rebalances.
     */
    private void linkNewNode(TreeNode<K> treeRoot, TreeNode<K> parent, int direction, TreeNode<K> created) {
        final TreeNode<K> oldFirst = first;
        created.next = oldFirst;
        created.parent = parent;
        first = created;
        if (oldFirst != null) {
            oldFirst.prev = created;
        }
        if (direction <= 0) {
            parent.left = created;
        } else {
            parent.right = created;
        }
        if (!parent.red) {
            created.red = true; // a red leaf under a black parent needs no rebalancing
            return;
        }
        // list links above are volatile writes that lock-free list scans tolerate; only the rebalance rotates nodes, so
        // only it excludes tree readers (a red leaf under a black parent needs none)
        lockRoot();
        try {
            root = balanceInsertion(treeRoot, created);
        } finally {
            unlockRoot();
        }
    }

    // ---- removal ----

    /**
     * Removes the given node, which must be present. This is messier than typical red-black deletion
     * because an interior node cannot swap contents with a leaf successor that is pinned by {@code next}
     * pointers readers use without the lock; instead the tree links are swapped. The caller holds the bucket
     * lock.
     *
     * @return true if the tree is now too small and the bucket should become a plain list again
     */
    final boolean removeTreeNode(TreeNode<K> node) {
        unlinkFromList(node);
        if (first == null) {
            root = null;
            return true;
        }
        if (isTooSmallForTree()) {
            return true;
        }
        // the list unlink above is safe for lock-free scanners; the structural removal and rebalance rotate nodes, so
        // tree readers must be excluded meanwhile
        lockRoot();
        try {
            removeFromTree(node);
        } finally {
            unlockRoot();
        }
        assert checkInvariants(root);
        return false;
    }


    /**
     * Removes a node and, if the tree became too small, replaces the bucket by a plain chain of copies. The caller
     * holds the bucket lock.
     */
    public final void removeAndUntreeifyIfSmall(@Nullable HashNode[] table, int index, TreeNode<K> node) {
        if (removeTreeNode(node)) {
            // too few nodes for a tree: replace the TreeBin with a plain chain of copies in one release write; readers
            // already inside the old TreeBin still see consistent data
            setNodeAt(table, index, ListBin.untreeify(first));
        }
    }

    /**
     * Unlinks the node from the {@code next}/{@code prev} list that readers walk.
     */
    private void unlinkFromList(TreeNode<K> node) {
        final TreeNode<K> following = node.nextTree();
        final TreeNode<K> preceding = node.prev;
        if (preceding == null) {
            first = following;
        } else {
            preceding.next = following;
        }
        if (following != null) {
            following.prev = preceding;
        }
    }

    /**
     * Returns the root of a tree that has just been found not too small for a tree, and so is not empty.
     */
    private TreeNode<K> rootOfNonEmptyTree() {
        final TreeNode<K> treeRoot = root;
        if (treeRoot == null) {
            throw new IllegalStateException(
                    "a tree bin that is not too small for a tree has a root, but this one has none");
        }
        return treeRoot;
    }

    /**
     * Returns whether the tree is shallow: the root lacks a right child, a left child or a left-left grandchild.
     */
    private boolean isTooSmallForTree() {
        final TreeNode<K> treeRoot = root;
        if (treeRoot == null || treeRoot.right == null) {
            return true;
        }
        final TreeNode<K> rootLeft = treeRoot.left;
        return rootLeft == null || rootLeft.left == null;
    }

    /**
     * CLRS RB-DELETE: splices the node out of the tree, then rebalances. The write lock is held.
     */
    private void removeFromTree(TreeNode<K> node) {
        final TreeNode<K> replacement = pickReplacement(node);
        if (!node.isSameNodeAs(replacement)) {
            final TreeNode<K> parent = node.parent;
            replacement.parent = parent;
            relinkChild(parent, node, replacement);
            node.left = null;
            node.right = null;
            node.parent = null;
        }
        root = node.red ? root : balanceDeletion(rootOfNonEmptyTree(), replacement);
        if (node.isSameNodeAs(replacement)) {
            detachLeaf(node);
        }
    }

    /**
     * Returns the node that takes the removed node's place: its only child, or, when it has two, its
     * in-order successor after swapping the two nodes' positions; or the node itself if it is a leaf.
     */
    private TreeNode<K> pickReplacement(TreeNode<K> node) {
        final TreeNode<K> left = node.left;
        final TreeNode<K> right = node.right;
        if (left != null && right != null) {
            return swapWithSuccessor(node, left, right);
        }
        if (left != null) {
            return left;
        }
        return right != null ? right : node;
    }

    /**
     * Swaps the positions (and colours) of {@code node} and its successor, the leftmost node of its right
     * subtree, so that the node to remove ends up with at most one child.
     *
     * @return the node that now has to be spliced into the removed node's old place
     */
    private TreeNode<K> swapWithSuccessor(TreeNode<K> node, TreeNode<K> left, TreeNode<K> right) {
        TreeNode<K> successor = right;
        while (successor.left != null) {
            successor = successor.left;
        }
        final boolean successorWasRed = successor.red;
        successor.red = node.red;
        node.red = successorWasRed;
        final TreeNode<K> successorRight = successor.right;
        final TreeNode<K> parent = node.parent;
        if (successor.isSameNodeAs(right)) { // the node was the successor's direct parent
            node.parent = successor;
            successor.right = node;
        } else {
            final TreeNode<K> successorParent = successor.parent;
            node.parent = successorParent;
            if (successorParent != null) {
                relinkChild(successorParent, successor, node);
            }
            successor.right = right;
            right.parent = successor;
        }
        node.left = null;
        node.right = successorRight;
        if (successorRight != null) {
            successorRight.parent = node;
        }
        successor.left = left;
        left.parent = successor;
        successor.parent = parent;
        relinkChild(parent, node, successor);
        return successorRight != null ? successorRight : node;
    }

    /**
     * Makes {@code newChild} the child of {@code parent} that {@code oldChild} was; a null parent means the root.
     */
    private void relinkChild(@Nullable TreeNode<K> parent, TreeNode<K> oldChild, TreeNode<K> newChild) {
        if (parent == null) {
            root = newChild;
        } else if (oldChild.isSameNodeAs(parent.left)) {
            parent.left = newChild;
        } else {
            parent.right = newChild;
        }
    }

    /**
     * Detaches a removed leaf from its parent.
     */
    private static <K> void detachLeaf(TreeNode<K> leaf) {
        final TreeNode<K> parent = leaf.parent;
        if (parent == null) {
            return;
        }
        if (leaf.isSameNodeAs(parent.left)) {
            parent.left = null;
        } else if (leaf.isSameNodeAs(parent.right)) {
            parent.right = null;
        }
        leaf.parent = null;
    }

    // ---- debugging ----

    /**
     * Checks the tree invariants recursively for the subtree rooted at {@code node}.
     */
    public static <K> boolean checkInvariants(TreeNode<K> node) {
        // debug check run under assert: list links, parent links, hash order and no red node with a red child,
        // recursively
        if (!hasConsistentLinks(node) || !hasOrderedChildren(node)) {
            return false;
        }
        if (node.red && isRed(node.left) && isRed(node.right)) {
            return false;
        }
        if (node.left != null && !checkInvariants(node.left)) {
            return false;
        }
        return node.right == null || checkInvariants(node.right);
    }

    /**
     * Checks that the list links and the parent link of {@code node} agree with its neighbours.
     */
    private static <K> boolean hasConsistentLinks(TreeNode<K> node) {
        // prev/next must be inverses and the parent must have this node as a child
        final TreeNode<K> before = node.prev;
        final TreeNode<K> after = node.nextTree();
        if (before != null && !node.isSameNodeAs(before.next)) {
            return false;
        }
        if (after != null && !node.isSameNodeAs(after.prev)) {
            return false;
        }
        final TreeNode<K> parent = node.parent;
        return parent == null || node.isSameNodeAs(parent.left) || node.isSameNodeAs(parent.right);
    }

    /**
     * Checks that each child points back to {@code node} and sits on the correct side by hash.
     */
    private static <K> boolean hasOrderedChildren(TreeNode<K> node) {
        final TreeNode<K> left = node.left;
        final TreeNode<K> right = node.right;
        if (left != null && (!node.isSameNodeAs(left.parent) || left.hash > node.hash)) {
            return false;
        }
        return right == null || (node.isSameNodeAs(right.parent) && right.hash >= node.hash);
    }

    private static boolean isRed(@Nullable TreeNode<?> node) {
        return node != null && node.red;
    }
}
