package org.j4work.collections.chm.internal.bin;

import org.j4work.collections.chm.internal.table.TreeNode;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>A doubly-linked list of {@link TreeNode}s under construction: the form in which a bucket is handed to
 * {@link TreeBin}'s constructor. {@link #add} appends and links {@code prev}/{@code next} in one place.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a.</li>
 *   <li><b>Write path:</b> used while building new tree bins (treeifying, splitting during a resize, reading a
 *       serialized map), always on nodes no other thread can see yet.</li>
 *   <li><b>Memory:</b> one small object per chain under construction.</li>
 *   <li><b>Ordering:</b> single-threaded: the nodes are published later by a release store of the bin.</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> counts the nodes of each half of a split tree bin.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>{@code length} is the number of nodes added; {@code head.prev} is null; each node's {@code prev} is the
 *       node added before it.</li>
 * </ul>
 *
 * @param <K> the key type
 */
public final class TreeNodeChain<K> {

    @Nullable
    private TreeNode<K> head;
    @Nullable
    private TreeNode<K> tail;
    private int length;

    /**
     * Appends {@code node} to the end of the chain.
     */
    public void add(TreeNode<K> node) {
        node.prev = tail;
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        length++;
    }

    /**
     * Returns the first node, or null if the chain is empty.
     */
    @Nullable
    public TreeNode<K> head() {
        return head;
    }

    /**
     * Returns the first node of a chain that has at least one node.
     */
    public TreeNode<K> nonEmptyHead() {
        final TreeNode<K> first = head;
        if (first == null) {
            throw new IllegalStateException(
                    "a chain that becomes a tree bin has at least one node, but this one is empty");
        }
        return first;
    }

    /**
     * Returns how many nodes were added.
     */
    public int length() {
        return length;
    }
}
