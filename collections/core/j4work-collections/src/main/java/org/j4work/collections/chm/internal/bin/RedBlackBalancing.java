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

import org.j4work.collections.chm.internal.table.TreeNode;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Restores the red-black properties of a {@link TreeBin}'s tree after an insertion or a deletion, by
 * recolouring and rotating. This is the fix-up procedure of Cormen, Leiserson, Rivest and Stein,
 * <em>Introduction to Algorithms</em>, chapter 13 (RB-INSERT-FIXUP, RB-DELETE-FIXUP, LEFT-ROTATE,
 * RIGHT-ROTATE), adapted from Doug Lea's pre-JDK collections {@code RBCell}.
 *
 * <p>One instance lives for one fix-up and belongs to the thread that holds the tree's write lock; its
 * {@code root} field is the working copy of the tree's root, which rotations may change.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a: it runs only under the tree's write lock, which readers of the tree form
 *       respect and readers of the list form ignore.</li>
 *   <li><b>Write path:</b> O(log n) recolourings and at most two (insertion) or three (deletion) rotations.</li>
 *   <li><b>Memory:</b> one short-lived object per fix-up.</li>
 *   <li><b>Ordering:</b> plain writes; the caller's write lock (a volatile {@code lockState}) orders them
 *       against readers.</li>
 *   <li><b>Iteration consistency:</b> it changes only tree links, never the {@code next}/{@code prev}
 *       list, so iterators never observe a rotation.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>It is called only while the tree's write lock is held.</li>
 *   <li>On return the tree is a red-black tree: the root is black, no red node has a red child, and every
 *       path from a node to its leaves has the same number of black nodes.</li>
 * </ul>
 *
 * @param <K> the key type
 */
final class RedBlackBalancing<K> {

    private TreeNode<K> root;

    private RedBlackBalancing(TreeNode<K> root) {
        this.root = root;
    }

    /**
     * Restores the properties after {@code inserted}, a new red leaf, was linked into the tree.
     *
     * @return the new root
     */
    static <K> TreeNode<K> balanceInsertion(TreeNode<K> root, TreeNode<K> inserted) {
        return new RedBlackBalancing<>(root).fixAfterInsertion(inserted);
    }

    /**
     * Restores the properties after a node was unlinked and {@code replacement} took its place.
     *
     * @return the new root
     */
    static <K> TreeNode<K> balanceDeletion(TreeNode<K> root, TreeNode<K> replacement) {
        return new RedBlackBalancing<>(root).fixAfterDeletion(replacement);
    }

    private static boolean isBlack(@Nullable TreeNode<?> node) {
        return node == null || !node.red;
    }

    // ---- insertion (CLRS RB-INSERT-FIXUP) ----

    private TreeNode<K> fixAfterInsertion(TreeNode<K> inserted) {
        TreeNode<K> node = inserted;
        node.red = true;
        while (true) {
            final TreeNode<K> parent = node.parent;
            if (parent == null) {
                node.red = false; // the root is black
                return node;
            }
            // loop invariant: node is red; the loop ends at the root (painted black), under a black parent, or with no
            // grandparent, otherwise a fix-up case runs and may move the violation two levels up
            if (!parent.red) {
                return root;
            }
            final TreeNode<K> grandparent = parent.parent;
            if (grandparent == null) {
                return root;
            }
            if (parent.isSameNodeAs(grandparent.left)) {
                node = fixInsertionUnderLeftParent(node, parent, grandparent);
            } else {
                node = fixInsertionUnderRightParent(node, parent, grandparent);
            }
        }
    }

    /**
     * One fix-up step when the parent is a left child; returns the node the next step starts from.
     */
    private TreeNode<K> fixInsertionUnderLeftParent(TreeNode<K> node, TreeNode<K> parent,
            TreeNode<K> grandparent) {
        // CLRS cases 1-3 for a left parent: only case 1 moves the violation up; cases 2 and 3 leave a black parent
        // above, which ends the caller's loop
        final TreeNode<K> uncle = grandparent.right;
        if (uncle != null && uncle.red) { // CLRS case 1: red uncle, recolour and move up
            uncle.red = false;
            parent.red = false;
            grandparent.red = true;
            return grandparent;
        }
        TreeNode<K> current = node;
        TreeNode<K> currentParent = parent;
        TreeNode<K> currentGrandparent = grandparent;
        if (node.isSameNodeAs(parent.right)) { // CLRS case 2: inner child, rotate it to the outside
            current = parent;
            rotateLeft(current);
            currentParent = current.parent;
            currentGrandparent = currentParent == null ? null : currentParent.parent;
        }
        if (currentParent != null) { // CLRS case 3: recolour and rotate the grandparent down
            currentParent.red = false;
            if (currentGrandparent != null) {
                currentGrandparent.red = true;
                rotateRight(currentGrandparent);
            }
        }
        return current;
    }

    /**
     * The mirror image of {@link #fixInsertionUnderLeftParent}.
     */
    private TreeNode<K> fixInsertionUnderRightParent(TreeNode<K> node, TreeNode<K> parent,
            TreeNode<K> grandparent) {
        // mirror image of fixInsertionUnderLeftParent
        final TreeNode<K> uncle = grandparent.left;
        if (uncle != null && uncle.red) {
            uncle.red = false;
            parent.red = false;
            grandparent.red = true;
            return grandparent;
        }
        TreeNode<K> current = node;
        TreeNode<K> currentParent = parent;
        TreeNode<K> currentGrandparent = grandparent;
        if (node.isSameNodeAs(parent.left)) {
            current = parent;
            rotateRight(current);
            currentParent = current.parent;
            currentGrandparent = currentParent == null ? null : currentParent.parent;
        }
        if (currentParent != null) {
            currentParent.red = false;
            if (currentGrandparent != null) {
                currentGrandparent.red = true;
                rotateLeft(currentGrandparent);
            }
        }
        return current;
    }

    // ---- deletion (CLRS RB-DELETE-FIXUP) ----

    private TreeNode<K> fixAfterDeletion(@Nullable TreeNode<K> replacement) {
        TreeNode<K> node = replacement;
        while (true) {
            // node carries an extra black; the loop moves it up (CLRS case 2) until it reaches the root or a red node
            // absorbs it; the rotating cases return root, which ends the loop
            if (node == null || node.isSameNodeAs(root)) {
                return root;
            }
            final TreeNode<K> parent = node.parent;
            if (parent == null) {
                node.red = false;
                return node;
            }
            if (node.red) {
                node.red = false; // a red node absorbs the extra black
                return root;
            }
            if (node.isSameNodeAs(parent.left)) {
                node = fixDeletionOfLeftChild(node, parent);
            } else {
                node = fixDeletionOfRightChild(node, parent);
            }
        }
    }

    /**
     * One fix-up step for a doubly-black left child; returns the node the next step starts from.
     */
    @Nullable
    private TreeNode<K> fixDeletionOfLeftChild(TreeNode<K> node, TreeNode<K> initialParent) {
        TreeNode<K> parent = initialParent;
        TreeNode<K> sibling = parent.right;
        if (sibling != null && sibling.red) { // CLRS case 1: red sibling, rotate to get a black one
            sibling.red = false;
            parent.red = true;
            rotateLeft(parent);
            parent = node.parent;
            sibling = rightSiblingOf(node);
        }
        if (sibling == null) {
            return parent;
        }
        if (isBlack(sibling.right) && isBlack(sibling.left)) { // CLRS case 2: black sibling, black children
            sibling.red = true;
            return parent;
        }
        if (isBlack(sibling.right)) { // CLRS case 3: near nephew red, far nephew black
            paintBlack(sibling.left);
            sibling.red = true;
            rotateRight(sibling);
            parent = node.parent;
            sibling = rightSiblingOf(node);
        }
        finishLeftDeletion(sibling, parent);
        return root;
    }

    /**
     * CLRS case 4 for a left child: the far (right) nephew is red; recolour and rotate the parent down.
     */
    private void finishLeftDeletion(@Nullable TreeNode<K> sibling, @Nullable TreeNode<K> parent) {
        if (sibling != null) {
            sibling.red = parent != null && parent.red;
            paintBlack(sibling.right);
        }
        if (parent != null) {
            parent.red = false;
            rotateLeft(parent);
        }
    }

    /**
     * The mirror image of {@link #fixDeletionOfLeftChild}.
     */
    @Nullable
    private TreeNode<K> fixDeletionOfRightChild(TreeNode<K> node, TreeNode<K> initialParent) {
        TreeNode<K> parent = initialParent;
        TreeNode<K> sibling = parent.left;
        if (sibling != null && sibling.red) {
            sibling.red = false;
            parent.red = true;
            rotateRight(parent);
            parent = node.parent;
            sibling = leftSiblingOf(node);
        }
        if (sibling == null) {
            return parent;
        }
        if (isBlack(sibling.left) && isBlack(sibling.right)) {
            sibling.red = true;
            return parent;
        }
        if (isBlack(sibling.left)) {
            paintBlack(sibling.right);
            sibling.red = true;
            rotateLeft(sibling);
            parent = node.parent;
            sibling = leftSiblingOf(node);
        }
        finishRightDeletion(sibling, parent);
        return root;
    }

    /**
     * The mirror image of {@link #finishLeftDeletion}.
     */
    private void finishRightDeletion(@Nullable TreeNode<K> sibling, @Nullable TreeNode<K> parent) {
        if (sibling != null) {
            sibling.red = parent != null && parent.red;
            paintBlack(sibling.left);
        }
        if (parent != null) {
            parent.red = false;
            rotateRight(parent);
        }
    }

    @Nullable
    private static <K> TreeNode<K> rightSiblingOf(TreeNode<K> node) {
        final TreeNode<K> parent = node.parent;
        return parent == null ? null : parent.right;
    }

    @Nullable
    private static <K> TreeNode<K> leftSiblingOf(TreeNode<K> node) {
        final TreeNode<K> parent = node.parent;
        return parent == null ? null : parent.left;
    }

    private static void paintBlack(@Nullable TreeNode<?> node) {
        if (node != null) {
            node.red = false;
        }
    }

    // ---- rotations (CLRS LEFT-ROTATE, RIGHT-ROTATE) ----

    /**
     * Rotates {@code node} down to the left; its right child takes its place.
     */
    private void rotateLeft(@Nullable TreeNode<K> node) {
        if (node == null) {
            return;
        }
        final TreeNode<K> pivot = node.right;
        if (pivot == null) {
            return;
        }
        final TreeNode<K> innerGrandchild = pivot.left;
        node.right = innerGrandchild;
        if (innerGrandchild != null) {
            innerGrandchild.parent = node;
        }
        final TreeNode<K> parent = node.parent;
        pivot.parent = parent;
        if (parent == null) {
            pivot.red = false;
            root = pivot;
        } else if (node.isSameNodeAs(parent.left)) {
            parent.left = pivot;
        } else {
            parent.right = pivot;
        }
        pivot.left = node;
        node.parent = pivot;
    }

    /**
     * Rotates {@code node} down to the right; its left child takes its place.
     */
    private void rotateRight(@Nullable TreeNode<K> node) {
        if (node == null) {
            return;
        }
        final TreeNode<K> pivot = node.left;
        if (pivot == null) {
            return;
        }
        final TreeNode<K> innerGrandchild = pivot.right;
        node.left = innerGrandchild;
        if (innerGrandchild != null) {
            innerGrandchild.parent = node;
        }
        final TreeNode<K> parent = node.parent;
        pivot.parent = parent;
        if (parent == null) {
            pivot.red = false;
            root = pivot;
        } else if (node.isSameNodeAs(parent.right)) {
            parent.right = pivot;
        } else {
            parent.left = pivot;
        }
        pivot.right = node;
        node.parent = pivot;
    }
}
