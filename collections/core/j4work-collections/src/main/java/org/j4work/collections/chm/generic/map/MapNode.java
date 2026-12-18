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

package org.j4work.collections.chm.generic.map;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.table.TreeNode;
import org.j4work.collections.chm.internal.bin.NodeHash;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>One key-value mapping of a map, in a plain chain: a {@link HashNode} with a volatile value. A node is a
 * {@link Map.Entry} so bulk operations can pass it to callers read-only; {@link #setValue} is unsupported, and
 * {@code MapEntry} is the writable export used by iterators. In a tree bucket the same mapping lives in a
 * {@link MapTreeNode}; {@link MapNodes} reads a value or an entry from either.
 *
 * <p>The class is final, so the table code tests a node's kind with one class comparison, and it is one of the two
 * receivers of {@link #copyWithNext} and {@link #copyAsTreeNode} on a map (the other is {@link MapTreeNode}).
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code value} is volatile, so a reader sees the latest value without a lock.</li>
 *   <li><b>Write path:</b> a value is replaced in place by a volatile write under the bucket lock.</li>
 *   <li><b>Memory:</b> 12 header + hash, key, next and value, 4 each = 28, 32 with alignment: exactly the JDK's
 *       node.</li>
 *   <li><b>Ordering:</b> volatile {@code value}: a reader that sees the node sees a value that was written
 *       before it was linked.</li>
 *   <li><b>Iteration consistency:</b> a traversal that holds a node sees its current value.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> as {@link HashNode}.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The value is never null.</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <V> the value type
 */
final class MapNode<K, V> extends KeyedNode<K> implements Map.Entry<K, V> {

    public volatile V value;

    public MapNode(int hash, K key, V value) {
        super(hash, key);
        this.value = value;
    }

    public MapNode(int hash, K key, V value, @Nullable ElementNode next) {
        super(hash, key, next);
        this.value = value;
    }

    @Override
    public K getKey() {
        return key;
    }

    @Override
    public V getValue() {
        return value;
    }

    @Override
    public int hashCode() {
        return NodeHash.entryHash(key, value);
    }

    @Override
    public String toString() {
        return key + "=" + value;
    }

    @Override
    public V setValue(V newValue) {
        throw new UnsupportedOperationException("a map node is a read-only entry");
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (other == null) {
            return false;
        }
        return MapNodes.isSameEntry(this, value, other);
    }

    @Override
    public KeyedNode<K> copyWithNext(@Nullable ElementNode following) {
        return new MapNode<>(hash, key, value, following);
    }

    @Override
    public TreeNode<K> copyAsTreeNode() {
        return new MapTreeNode<>(hash, key, value);
    }
}
