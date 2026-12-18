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
 * <p>One key-value mapping of a map, in a tree bucket: a {@link TreeNode} with a volatile value. It is
 * {@link MapNode}'s twin for buckets that grew past the treeify threshold, and like it a read-only
 * {@link Map.Entry}. The tree code ({@link TreeBin}, {@link RedBlackBalancing}) is written once over
 * {@link TreeNode}; only this class and {@code SetTreeNode} know what the payload is.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> as {@link TreeNode}; {@code value} is volatile, so a reader sees the latest value.</li>
 *   <li><b>Write path:</b> a value is replaced in place by a volatile write under the bucket lock.</li>
 *   <li><b>Memory:</b> a {@link MapNode} plus the tree links; only a bucket that an insertion finds already
 *       holding eight colliding keys (the ninth makes it a tree) pays it.</li>
 *   <li><b>Ordering:</b> volatile {@code value}.</li>
 *   <li><b>Iteration consistency:</b> iterators walk {@code next} and see the current value.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> a transfer copies the node ({@link #copyAsTreeNode}) into a new tree bin.</li>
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
final class MapTreeNode<K, V> extends TreeNode<K> implements Map.Entry<K, V> {

    public volatile V value;

    public MapTreeNode(int hash, K key, V value) {
        super(hash, key);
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
