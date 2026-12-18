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

import static org.j4work.collections.chm.internal.bin.KeyOrdering.comparableClassFor;
import static org.j4work.collections.chm.internal.bin.KeyOrdering.compareComparables;

import org.j4work.collections.chm.internal.bin.KeyOrdering;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>A node of a red-black tree bucket: a normal {@link KeyedNode} that also carries the tree links, whatever its
 * payload. A structure built on {@link ConcurrentHashTable} extends it (as it extends {@link KeyedNode}) so that a
 * bucket that grew long can become a tree; the table code that builds and balances the tree is written once over
 * this class and never looks at the payload.
 *
 * <p><b>Extender contract.</b> A subclass is created only by the structure's own treeifying code or by
 * {@link KeyedNode#copyAsTreeNode}; it must not change the tree links itself, which belong to the bucket's tree
 * while it holds the bucket lock and the tree's write lock.
 *
 * <p>It keeps the inherited {@code next} pointer, so a tree bin can still be traversed as a list by
 * readers and iterators, and adds {@code parent}, {@code left}, {@code right} and {@code red} for the
 * tree, plus {@code prev} so that a deletion can unlink {@code next} without searching.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> a tree search is O(log n) in the bucket, but each step costs about twice a list
 *       step; it is only used for buckets that grew past the treeify threshold.</li>
 *   <li><b>Write path:</b> tree links are changed only by the {@code TreeBin} that owns the node, while it
 *       holds the bucket lock and the tree's write lock.</li>
 *   <li><b>Memory:</b> four more references and a boolean than a plain chain node.</li>
 *   <li><b>Ordering:</b> the tree fields are plain; readers use them only while holding the tree's read
 *       lock, which the write lock excludes. {@code next} stays volatile for list readers.</li>
 *   <li><b>Iteration consistency:</b> iterators walk {@code next} and so never see tree restructuring.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> a transfer copies the nodes into new TreeNodes and builds new tree bins
 *       (or plain lists when a half is small enough); it never relinks the old tree.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The tree is ordered by hash, then by {@code compareTo} where keys are mutually comparable, then by
 *       the {@code KeyOrdering#tieBreakOrder} rule.</li>
 *   <li>{@code prev} and {@code next} describe the same list in both directions.</li>
 * </ul>
 *
 * @param <K> the key type
 */
public abstract class TreeNode<K> extends KeyedNode<K> {

    /**
     * The tree links are null where the tree has no such neighbour: {@code parent} at the root, {@code left} and {@code
     * right} at a leaf.
     */
    @Nullable
    public TreeNode<K> parent;
    @Nullable
    public TreeNode<K> left;
    @Nullable
    public TreeNode<K> right;
    /**
     * The previous node in list order; lets a deletion unlink {@code next} without a search.
     */
    @Nullable
    public TreeNode<K> prev;
    public boolean red;

    protected TreeNode(int hash, K key) {
        super(hash, key);
    }

    /**
     * The next node of the tree bin's list form, as the tree node it is: the link is typed {@link ElementNode}, and
     * every node of a tree bin is a tree node of one key type. Null at the end of the list.
     */
    @Nullable
    public final TreeNode<K> nextTree() {
        // the list form of a tree bin links only tree nodes of the bin's key type, which the link's type cannot say
        @SuppressWarnings("unchecked") final TreeNode<K> following = (TreeNode<K>) next;
        return following;
    }

    @Override
    @Nullable
    public ElementNode find(int lookupHash, @Nullable Object lookupKey) {
        return findTreeNode(lookupHash, lookupKey, null);
    }

    /**
     * Returns the node for the given key in the subtree rooted at this node, or null if it is not there.
     *
     * @param lookupHash the spread hash of the key
     * @param lookupKey the key, null means "not found"
     * @param knownComparableClass the key's comparable class if already known, else null
     */
    @Nullable
    public final TreeNode<K> findTreeNode(int lookupHash, @Nullable Object lookupKey,
            @Nullable Class<?> knownComparableClass) {
        if (lookupKey == null) {
            return null;
        }
        Class<?> keyClass = knownComparableClass;
        TreeNode<K> node = this;
        while (node != null) {
            // descent: by hash; at equal hash, key match, then the only child if one is missing, then compareTo order
            // if the keys are comparable, else the order is unknown and the right subtree is searched recursively
            // before continuing left
            final TreeNode<K> towardsHash = node.childTowardsHash(lookupHash);
            if (!node.isSameNodeAs(towardsHash)) {
                node = towardsHash;
                continue;
            }
            if (node.hasKey(lookupKey)) {
                return node;
            }
            if (node.left == null || node.right == null) {
                node = node.onlyChild();
                continue;
            }
            if (keyClass == null) {
                keyClass = comparableClassFor(lookupKey);
            }
            final TreeNode<K> byOrder = node.childByCompareTo(lookupKey, keyClass);
            if (byOrder != null) {
                node = byOrder;
                continue;
            }
            final TreeNode<K> found = node.right.findTreeNode(lookupHash, lookupKey, keyClass);
            if (found != null) {
                return found;
            }
            node = node.left;
        }
        return null;
    }

    /**
     * Returns the child on the side of {@code lookupHash}, or this node if its hash is equal.
     */
    @Nullable
    private TreeNode<K> childTowardsHash(int lookupHash) {
        if (hash > lookupHash) {
            return left;
        }
        return hash < lookupHash ? right : this;
    }

    /**
     * Returns the one child that exists, or null if there is none. Called when at most one exists.
     */
    @Nullable
    private TreeNode<K> onlyChild() {
        return left == null ? right : left;
    }

    /**
     * Returns the child on the side given by {@code lookupKey.compareTo(key)}, or null if the keys are not
     * comparable with each other or compare as equal.
     */
    @Nullable
    private TreeNode<K> childByCompareTo(Object lookupKey, @Nullable Class<?> keyClass) {
        if (keyClass == null) {
            return null;
        }
        final int order = compareComparables(keyClass, lookupKey, key);
        if (order == 0) {
            return null;
        }
        return order < 0 ? left : right;
    }
}
