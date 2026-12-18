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

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.bin.TreeBin;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The boundary between the table core and the map layer. The core hands the layer a {@link HashNode}; the layer
 * views it once as the node class it knows, through {@link #boundary} (a chain) or {@link #treeBoundary} (a tree
 * bucket), and passes the typed node on. The value type is not derivable from a node, so each view is an unchecked
 * cast the caller answers for. {@link #valueOf} and {@link #entryOf} serve the traversals, which meet both node
 * kinds and cannot name one; {@link #isSameEntry} is a comparison and casts nothing.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> a view as {@link MapNode} is a check against a final class, which the JIT folds into one
 *       class-word comparison; a view as an entry is an interface cast, used off the lookup path.</li>
 *   <li><b>Write path:</b> n/a (values are written by {@code MapListBin} and {@code MapTreeBinOps}, which know which
 *       class they hold).</li>
 *   <li><b>Memory:</b> n/a (no state).</li>
 *   <li><b>Ordering:</b> n/a (the callers read the volatile fields).</li>
 *   <li><b>Iteration consistency:</b> as the node it reads.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>A normal node of a map is a {@link MapNode} or a {@link MapTreeNode}, nothing else.</li>
 * </ul>
 */
final class MapNodes {

    private MapNodes() {
    }

    /**
     * The boundary cast of a map chain: views a node the core handed to the map layer as the {@link MapNode} it is.
     *
     * <p>Call it once, where the layer takes a node from the core after the core has settled that it is a normal node
     * (never a control node), and from then on pass {@code MapNode<K, V>} around. The value type is not derivable
     * from a node, so the cast is unchecked; this is the one place that says so.
     */
    public static <K, V> MapNode<K, V> boundary(HashNode node) {
        // the value type is not derivable from a node; the map layer knows it
        @SuppressWarnings("unchecked") final MapNode<K, V> chained = (MapNode<K, V>) node;
        return chained;
    }

    /**
     * The boundary cast of a map's tree bin: views a bucket head the core handed over as the bin of this map.
     */
    public static <K> TreeBin<K> treeBin(HashNode node) {
        // the key type is not derivable from a bin; the map layer knows it
        @SuppressWarnings("unchecked") final TreeBin<K> bin = (TreeBin<K>) node;
        return bin;
    }

    /**
     * As {@link #boundary}, for the link to the next node of a chain: null (the end of the chain) stays null.
     */
    @Nullable
    public static <K, V> MapNode<K, V> boundaryOrNull(@Nullable HashNode node) {
        // as above
        @SuppressWarnings("unchecked") final MapNode<K, V> chained = (MapNode<K, V>) node;
        return chained;
    }

    /**
     * The boundary cast of a map's tree bucket: views a node of the tree as the {@link MapTreeNode} it is.
     */
    public static <K, V> MapTreeNode<K, V> treeBoundary(HashNode node) {
        // as above
        @SuppressWarnings("unchecked") final MapTreeNode<K, V> treed = (MapTreeNode<K, V>) node;
        return treed;
    }

    /**
     * As {@link #treeBoundary}, for a node that may be missing: null stays null.
     */
    @Nullable
    public static <K, V> MapTreeNode<K, V> treeBoundaryOrNull(@Nullable HashNode node) {
        // as above
        @SuppressWarnings("unchecked") final MapTreeNode<K, V> treed = (MapTreeNode<K, V>) node;
        return treed;
    }

    /**
     * Reads the value of a normal map node, in a chain or in a tree bucket.
     *
     * <p>Both node kinds carry a volatile {@code value}; this is the single read of it. The dispatch is a type test
     * against the two final value-bearing classes (bimorphic, so the JIT folds it into class-word comparisons) rather
     * than a shared interface with a {@code value()} method, which would add an interface call on the lookup path and
     * a type that exists only for this one read. The value type is not derivable from a node, so the caller answers
     * for it.
     *
     * @param node the node, a {@link MapNode} or a {@link MapTreeNode}
     */
    public static <V> V valueOf(HashNode node) {
        final Object value = node instanceof MapNode<?, ?> chainNode ? chainNode.value
                : ((MapTreeNode<?, ?>) node).value;
        // the value type is not derivable from a node; the map layer knows it
        @SuppressWarnings("unchecked") final V typed = (V) value;
        return typed;
    }

    /**
     * Returns a normal map node, in a chain or in a tree bucket, as the read-only entry it is.
     */
    public static <K, V> Map.Entry<K, V> entryOf(HashNode node) {
        // both node classes are entries of the caller's value type; the type is not derivable from a node
        @SuppressWarnings("unchecked") final Map.Entry<K, V> entry = (Map.Entry<K, V>) node;
        return entry;
    }

    /**
     * The {@code Map.Entry.equals} of a map node: {@code other} is an entry with a non-null key that the node's key
     * accepts and a non-null value equal to {@code currentValue}.
     *
     * @param node the node, a {@link MapNode} or a {@link MapTreeNode}
     * @param currentValue the node's value, read once by the caller
     * @param other the object compared with
     */
    public static boolean isSameEntry(KeyedNode<?> node, Object currentValue, Object other) {
        if (!(other instanceof Map.Entry<?, ?> entry)) {
            return false;
        }
        final Object otherKey = entry.getKey();
        if (otherKey == null) {
            return false;
        }
        final Object otherValue = entry.getValue();
        if (otherValue == null) {
            return false;
        }
        if (!node.hasKey(otherKey)) {
            return false;
        }
        // the compared entry's value is the receiver, as in KeyedNode.hasKey
        return Objects.equals(otherValue, currentValue);
    }
}
