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

import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.noBuckets;

import org.j4work.collections.chm.internal.bin.ForwardingNode;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Walks the elements of a {@link ConcurrentHashTable} one at a time: the base of every iterator and spliterator a
 * structure built on the table offers, and of its whole-table scans. A structure obtains one from the table
 * ({@code newTraverser}) and extends or wraps it; {@link #advance()} returns the next element or null.
 *
 * <p><b>Extender contract.</b> A subclass must treat what {@link #advance()} returns as read-only. The traverser's
 * position fields are private: they encode where the walk is across a resize, and the walk is weakly consistent only
 * if they stay consistent, so a subclass moves only through {@link #advance()} and narrows its range only through
 * {@link #splitRange()}.
 *
 * <p><b>Range.</b> A traverser covers the buckets {@code [rangeStart(), rangeEnd())} of the <em>initial</em> table,
 * the table it was created with. {@link #canSplitRange()} and {@link #splitRange()} halve that range: the
 * traverser keeps the lower half and the caller gets the end of the upper half, which a spliterator or a forked task
 * hands to a new traverser of its own (see the glossary entry "range split").
 *
 * <p>{@link #advance()} visits, once each, the still-valid nodes that were reachable when the traverser was
 * created. It may miss a node added to a bucket after that bucket was visited, which the consistency
 * guarantees allow. Iteration normally goes bucket by bucket along the chains. If the table has been
 * resized, every later step must visit both the bucket at the current index and the buckets at
 * {@code index + baseSize}, and so on for further resizings; when a bucket is a {@code ForwardingNode}
 * the traverser pushes its position on a {@code TableStack}, continues in the next table and pops the
 * position when that table's part is done. A forwarding node whose table is <em>shorter</em> than the table it
 * stands in is not followed: it marks a bucket that was cleared, and the traverser reads it as an empty bucket.
 *
 * <p>Because users may share an iterator between threads against advice, every bounds check works on local
 * copies, and iteration simply ends if a check fails for a table read.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> one acquire read per bucket and one volatile read per link; no locks. A tree bin
 *       is walked as a list through {@code first}, so a traversal never waits for a tree writer.</li>
 *   <li><b>Write path:</b> n/a (read-only).</li>
 *   <li><b>Memory:</b> a few fields; {@code TableStack} entries only while a resize is observed.</li>
 *   <li><b>Ordering:</b> acquire reads of buckets and volatile reads of {@code next}, so every node reached
 *       is fully constructed.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent: it reflects the table at some point at or after
 *       its creation, never throws {@code ConcurrentModificationException}, and never returns a node twice.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> follows forwarding nodes to a longer table and restores its place afterwards, as
 *       above; a forwarding node to a shorter table is a cleared bucket and is skipped.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>iteration is weakly consistent (reflects some state at or after creation).</li>
 *   <li>A ForwardingNode to a longer table means "this bucket moved to nextTable": the traverser follows it. One to a
 *       shorter table means "this bucket was cleared": the traverser treats the bucket as empty and does not follow
 *       it, so a mapping is never returned twice.</li>
 *   <li>{@code baseIndex} only grows; {@code index} is the next bucket of the current table to read.</li>
 *   <li>The range {@code [baseIndex, baseLimit)} lies within the initial table and only shrinks: {@code baseIndex}
 *       grows as buckets are read, {@code baseLimit} falls at a split. Two traversers made by one split cover
 *       disjoint ranges.</li>
 * </ul>
 */
public class Traverser {

    /**
     * The current table; replaced by the next table when a forwarding node is followed.
     */
    @Nullable
    private HashNode[] table;
    /**
     * The node last returned by {@link #advance()}, or null at the end.
     */
    @Nullable
    protected ElementNode nextNode;
    /**
     * Positions to restore after following forwarding nodes.
     */
    @Nullable
    TableStack savedStates;
    /**
     * Popped positions kept for reuse.
     */
    @Nullable
    TableStack spareStates;
    /**
     * Index of the bucket to read next in the current table.
     */
    int index;
    /**
     * Index of the current bucket of the initial table.
     */
    private int baseIndex;
    /**
     * Upper bound of the buckets of the initial table this traverser covers.
     */
    private int baseLimit;
    /**
     * Length of the initial table.
     */
    private final int baseSize;

    public Traverser(@Nullable HashNode[] table, int size, int index, int limit) {
        this.table = table;
        this.baseSize = size;
        this.baseIndex = index;
        this.index = index;
        this.baseLimit = limit;
        this.nextNode = null;
    }

    /**
     * Returns the table the traverser is reading now: the initial table, or a later one after a forwarding node.
     */
    @Nullable
    public final HashNode[] currentTable() {
        return table;
    }

    /**
     * Returns the length of the initial table, which the range bounds refer to.
     */
    public final int initialTableLength() {
        return baseSize;
    }

    /**
     * Returns the first bucket of the initial table that the traverser has not left behind.
     */
    public final int rangeStart() {
        return baseIndex;
    }

    /**
     * Returns the end (exclusive) of the buckets of the initial table that the traverser covers.
     */
    public final int rangeEnd() {
        return baseLimit;
    }

    /**
     * Returns whether the range has a lower half to keep and an upper half to hand over: false once it is a single
     * bucket.
     */
    public final boolean canSplitRange() {
        return rangeMidpoint() > baseIndex;
    }

    /**
     * Halves the range, keeping the lower half: afterwards {@link #rangeEnd()} is the midpoint, and the caller owns
     * the buckets from the midpoint to the returned end, which it gives to a new traverser. The range only shrinks.
     *
     * @return the end of the range as it was before the split: the end of the upper half
     * @throws IllegalStateException if {@link #canSplitRange()} is false
     */
    public final int splitRange() {
        if (!canSplitRange()) {
            throw new IllegalStateException("range [" + baseIndex + ", " + baseLimit + ") of a table of " + baseSize
                    + " buckets cannot be split");
        }
        final int formerLimit = baseLimit;
        baseLimit = rangeMidpoint();
        return formerLimit;
    }

    private int rangeMidpoint() {
        // baseIndex <= baseLimit, both non-negative: the written-out form cannot overflow and equals the average
        return baseIndex + (baseLimit - baseIndex) / 2;
    }

    /**
     * Advances if possible.
     *
     * @return the next valid node, or null if there is none
     */
    @Nullable
    public final ElementNode advance() {
        ElementNode node = nextNode;
        if (node != null) {
            node = node.next;
        }
        while (node == null) {
            @Nullable final HashNode[] currentTable = table;
            final int binIndex = index;
            if (isExhausted(currentTable, binIndex)) {
                nextNode = null;
                return null;
            }
            final int tableLength = currentTable.length;
            final HashNode head = nodeAt(currentTable, binIndex);
            if (head instanceof ForwardingNode forwarding) {
                if (!isClearedBucket(forwarding, tableLength)) {
                    // the bucket moved: read the same index of the next table, and remember where to come back to
                    table = forwarding.nextTable;
                    pushState(currentTable, binIndex, tableLength);
                    continue;
                }
                // a cleared bucket reads as an empty one: the step below moves on in the table it is in
            }
            node = firstNodeOfBin(head);
            if (savedStates != null) {
                recoverState(tableLength);
            } else {
                moveToNextBin(binIndex, tableLength);
            }
        }
        nextNode = node;
        return node;
    }

    /**
     * Returns whether a forwarding node stands for a bucket that was cleared: its table is shorter than the table it
     * stands in. A resize leaves a forwarding node to a longer table and the traverser follows it; a clearing transfer
     * leaves one to a short table that holds nothing of the bucket's old mappings, and many old buckets share one short
     * bucket, so following it would return mappings more than once.
     */
    private static boolean isClearedBucket(ForwardingNode forwarding, int tableLength) {
        return forwarding.nextTable.length < tableLength;
    }

    /**
     * Returns whether there is nothing left to read; the checks use the caller's local copies.
     */
    private boolean isExhausted(@Nullable HashNode[] currentTable, int binIndex) {
        if (baseIndex >= baseLimit) {
            return true;
        }
        return currentTable.length <= binIndex || binIndex < 0;
    }

    /**
     * Returns the first mapping of a bucket whose head is {@code head}: tree bins are walked as lists.
     */
    @Nullable
    private ElementNode firstNodeOfBin(@Nullable HashNode head) {
        if (head instanceof ElementNode element) {
            return element;
        }
        if (head instanceof TreeBin<?> treeBin) {
            return treeBin.first;
        }
        return null; // a reservation: the key is being computed and is not yet in the map
    }

    /**
     * Moves to the bucket after {@code binIndex}, or to the next upper slot of the initial table.
     */
    private void moveToNextBin(int binIndex, int tableLength) {
        index = binIndex + baseSize;
        if (index >= tableLength) {
            baseIndex++; // visit upper slots if present
            index = baseIndex;
        }
    }

    /**
     * Saves the position in the table that a forwarding node at {@code savedIndex} was found in.
     */
    private void pushState(@Nullable HashNode[] savedTable, int savedIndex, int savedLength) {
        TableStack state = spareStates;
        if (state != null) {
            spareStates = state.next; // reuse if possible
        } else {
            state = new TableStack();
        }
        state.table = savedTable;
        state.length = savedLength;
        state.index = savedIndex;
        state.next = savedStates;
        savedStates = state;
    }

    /**
     * Possibly pops saved positions: after a bucket of a table reached through a forwarding node, the
     * traversal moves to the bucket {@code length} higher (the upper slot of the old table); once those
     * run past the end of the table, it returns to the table it left.
     *
     * @param tableLength the length of the current table
     */
    private void recoverState(int tableLength) {
        int currentLength = tableLength;
        while (true) {
            final TableStack state = savedStates;
            if (state == null) {
                moveToNextBin(index, currentLength);
                return;
            }
            index += state.length;
            // after a forwarding node the same slot index is visited in the new table and then the saved tables are
            // popped; stop at the first level whose next index is still inside the table
            if (index < currentLength) {
                return;
            }
            currentLength = state.length;
            index = state.index;
            table = state.table;
            state.table = noBuckets(); // do not keep the table it left alive through the spare stack
            savedStates = state.next;
            state.next = spareStates; // save for reuse
            spareStates = state;
        }
    }
}
