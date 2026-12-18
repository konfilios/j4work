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
import org.j4work.collections.chm.internal.bin.KeyedNodes;
import org.j4work.collections.chm.internal.table.Traverser;
import java.util.Map;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Splits the entries of the map into ranges of buckets that can be traversed in parallel.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, see {@link Traverser}.</li>
 *   <li><b>Write path:</b> n/a (read-only).</li>
 *   <li><b>Memory:</b> one spliterator per split; no copy of the data.</li>
 *   <li><b>Ordering:</b> as {@link Traverser}.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent, reported as {@code CONCURRENT}: it reflects the map
 *       at some point at or after its creation.</li>
 *   <li><b>size():</b> {@link #estimateSize()} is only an estimate: the map's size when the root spliterator
 *       was created, halved at each split.</li>
 *   <li><b>Resize behaviour:</b> a split divides the buckets of the initial table; the traversal of each part
 *       follows forwarding nodes as {@link Traverser} does.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The ranges of a spliterator and the one it split off are disjoint and together cover the
 *       range the spliterator had before the split.</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <V> the value type
 */
final class EntrySpliterator<K, V> extends Traverser implements Spliterator<Map.Entry<K, V>> {

    /**
     * What every spliterator of this kind reports; the flags are bits of one int, named here once.
     */
    private static final int CHARACTERISTICS = Spliterator.DISTINCT | Spliterator.CONCURRENT | Spliterator.NONNULL;

    private final AbstractJavaUtilConcurrentHashMap<K, V> map; // exports MapEntry
    /**
     * The size estimate: the map's size at creation, halved at each split.
     */
    private long estimate;

    public EntrySpliterator(@Nullable HashNode[] table, int size, int index, int limit, long estimate,
            AbstractJavaUtilConcurrentHashMap<K, V> map) {
        super(table, size, index, limit);
        this.map = map;
        this.estimate = estimate;
    }

    @Override
    @Nullable
    public EntrySpliterator<K, V> trySplit() {
        if (!canSplitRange()) {
            return null;
        }
        final int upperBound = splitRange();
        final int mid = rangeEnd();
        estimate = estimate / 2; // the estimate is a non-negative size
        return new EntrySpliterator<>(currentTable(), initialTableLength(), mid, upperBound, estimate, map);
    }

    @Override
    public void forEachRemaining(Consumer<? super Map.Entry<K, V>> action) {
        Objects.requireNonNull(action, "action");
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(advance());
        while (node != null) {
            action.accept(new MapEntry<>(node.key, MapNodes.valueOf(node), map));
            node = KeyedNodes.boundaryOrNull(advance());
        }
    }

    @Override
    public boolean tryAdvance(Consumer<? super Map.Entry<K, V>> action) {
        Objects.requireNonNull(action, "action");
        final KeyedNode<K> node = KeyedNodes.boundaryOrNull(advance());
        if (node == null) {
            return false;
        }
        action.accept(new MapEntry<>(node.key, MapNodes.valueOf(node), map));
        return true;
    }

    @Override
    public long estimateSize() {
        return estimate;
    }

    @Override
    public int characteristics() {
        return CHARACTERISTICS;
    }
}
