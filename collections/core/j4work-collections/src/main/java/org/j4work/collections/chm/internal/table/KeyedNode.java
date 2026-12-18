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
 * <p>A {@link HashNode} that is an element of the table: it carries a non-null key besides the hash and the link to the
 * next element of its bucket. A structure built on a {@link ConcurrentHashTable} extends this class to say what an
 * element carries (a key with a value, a key alone) and puts its instances in the buckets. The table's other kind
 * of node, the <em>control node</em>, has no key and extends {@link HashNode} directly; so a method that needs a key
 * takes a {@code KeyedNode}, and no reader has to ask whether the key is there.
 *
 * <p><b>Extender contract.</b> A subclass must keep {@code hash} non-negative (a negative hash is reserved for the
 * table's control nodes), must implement {@link #copyWithNext} and {@link #copyAsTreeNode} so that a copy carries the
 * same payload, and must never relink {@code next} of a node that readers can reach except by appending, because
 * readers walk chains without a lock.
 *
 * <p>Two operations that need the payload are virtual, so that the table code (resize, treeify, untreeify) can copy
 * a node without knowing what it carries: {@link #copyWithNext} and {@link #copyAsTreeNode}. Each is implemented by
 * exactly the two final classes of one kind of table that can be the receiver (a plain chain node or a tree node), so
 * a call site sees at most two receiver classes per table kind and the JIT inlines it.
 *
 * <p><b>Why the copy methods are abstract, and why a set has empty subclasses.</b> The copy methods are abstract so
 * that every node that carries a payload is forced by the compiler to copy it: a resize or a treeify copies nodes
 * through them without knowing what they hold, and a concrete default would silently drop the value. A payload-free
 * node such as a set element therefore still has its own empty final subclass, which also gives each copy site two
 * final receivers per table kind and gives the layer a cast to a final class at its boundary.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code key} is final, so a reader that has the node sees it without any further fence.</li>
 *   <li><b>Write path:</b> n/a (appending is done through {@code next}, see {@link HashNode}).</li>
 *   <li><b>Memory:</b> the key is one reference (4 bytes with compressed references); a subclass adds its payload.
 *       A control node does not carry it.</li>
 *   <li><b>Ordering, iteration consistency, size(), resize behaviour:</b> as for {@link HashNode}.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The key is never null and the hash is non-negative.</li>
 * </ul>
 *
 * @param <K> the key type
 */
public abstract class KeyedNode<K> extends ElementNode {

    public final K key;

    protected KeyedNode(int hash, K key) {
        super(hash);
        this.key = key;
    }

    protected KeyedNode(int hash, K key, @Nullable ElementNode next) {
        this(hash, key);
        this.next = next;
    }

    /**
     * Returns whether this node's key is {@code lookupKey}: the same object, or equal to it.
     */
    public final boolean hasKey(Object lookupKey) {
        // hand-written, not Objects.equals: that shared method has one equals call site whose type profile is polluted
        // by every caller in the JVM, so equals is not inlined here (measured: 107 against 91 instructions per
        // computeIfAbsent hit); a call site of our own keeps its profile. The lookup key is non-null by contract (every
        // public entry point rejects a null key before it reaches a node), so it needs no null check, and it is the
        // receiver of equals, as in HashMap
        return lookupKey == key || lookupKey.equals(key);
    }

    /**
     * Returns whether this node has the given spread hash and a key that {@link #hasKey} accepts.
     */
    public final boolean matches(int lookupHash, Object lookupKey) {
        return hash == lookupHash && hasKey(lookupKey);
    }

    /**
     * Finds the node for {@code lookupKey} in the chain that starts at this node.
     *
     * @param lookupHash the spread hash of the key
     * @param lookupKey the key, null means "not found"
     * @return the node, or null
     */
    @Override
    @Nullable
    public ElementNode find(int lookupHash, @Nullable Object lookupKey) {
        if (lookupKey == null) {
            return null;
        }
        KeyedNode<?> current = this;
        do {
            if (current.matches(lookupHash, lookupKey)) {
                return current;
            }
            // a chain links only keyed nodes of one table
            current = (KeyedNode<?>) current.next;
        } while (current != null);
        return null;
    }

    /**
     * The next element of the chain as the keyed node it is: the link is typed {@link ElementNode}, which has no key,
     * and every chain of a table links nodes of the one key type. Null at the end of the chain.
     */
    @Nullable
    public final KeyedNode<K> nextKeyed() {
        // the table's chains hold nodes of one key type, which the link's type cannot say
        @SuppressWarnings("unchecked") final KeyedNode<K> following = (KeyedNode<K>) next;
        return following;
    }

    /**
     * Returns a new plain chain node with this node's hash, key and payload, linked to {@code following}
     * ({@code null} for the last node of a chain).
     */
    @Override
    public abstract KeyedNode<K> copyWithNext(@Nullable ElementNode following);

    /**
     * Returns a new, unlinked tree node with this node's hash, key and payload.
     */
    public abstract TreeNode<K> copyAsTreeNode();
}
