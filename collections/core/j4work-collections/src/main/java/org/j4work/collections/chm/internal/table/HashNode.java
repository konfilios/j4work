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

import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>A node of a {@link ConcurrentHashTable}: what every kind of node has, the spread hash. It is either an
 * {@link ElementNode}, an element that is linked into the chain of its bucket (a {@link KeyedNode} when the element
 * has an object key), or a <em>control node</em> ({@code ForwardingNode}, {@code ReservationNode}, {@code TreeBin})
 * that the table puts at the head of a bucket to say that the bucket is moving, being computed, or organised as a
 * tree. A control node has a negative hash (see {@code NodeHash}), no key and no payload, and is never exported to
 * callers. A caller never sees a node at all, only the structure that owns it does.
 *
 * <p><b>Extender contract.</b> Extend {@link ElementNode} (or {@link KeyedNode} for an object key), not this class:
 * the control nodes are the table's own, and a bucket head that is neither is not understood by it.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code hash} is final, so a reader that has the node sees it without any further fence;
 *       {@code next} is volatile, so a reader sees the latest chain without a lock.</li>
 *   <li><b>Write path:</b> appending links a new node through the volatile {@code next} of the last node.</li>
 *   <li><b>Memory:</b> object header plus the hash and next fields (12 + 4 + 4 = 20 bytes, 24 with alignment); an
 *       element node adds its key and payload. Control nodes carry no key.</li>
 *   <li><b>Ordering:</b> volatile {@code next}: a node linked into a chain is fully constructed for every thread that
 *       reaches it through that chain.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent; a traversal that holds a node sees the rest of its chain as
 *       of the moment each link is read.</li>
 *   <li><b>size():</b> n/a (counting is done by the table).</li>
 *   <li><b>Resize behaviour:</b> a transfer reuses the tail of a chain whose bucket does not change and
 *       copies the rest, so nodes a reader already holds stay valid and keep a correct chain.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>hash &gt;= 0 for an element node; hash &lt; 0 for a control node.</li>
 *   <li>A chain links the element nodes of one table only: a control node is only ever the head of a bucket and has
 *       no next node.</li>
 *   <li>Once a node is the first of a bucket it stays first until it is removed or the bucket moves.</li>
 *   <li>New nodes are only appended to a chain, so a reader never misses a node that was present
 *       when it started.</li>
 * </ul>
 */
public abstract class HashNode {

    public final int hash;
    @Nullable
    public volatile ElementNode next;

    protected HashNode(int hash) {
        this.hash = hash;
    }

    /**
     * Returns whether {@code other} is this very node: object identity, not {@code equals}, which a map node
     * defines as the {@code Map.Entry} contract. A locked bucket is validated by asking whether its first node is
     * still the object that was locked. {@code null} (an empty bucket) is never the same node.
     */
    public final boolean isSameNodeAs(@Nullable HashNode other) {
        return this == other;
    }

    /**
     * Finds the node for {@code lookupKey} in the bucket that starts at this node: a keyed node walks its chain, and
     * a control node searches where its bucket's elements really are.
     *
     * @param lookupHash the spread hash of the key
     * @param lookupKey the key, null means "not found"
     * @return the node, or null
     */
    @Nullable
    public abstract ElementNode find(int lookupHash, @Nullable Object lookupKey);
}
