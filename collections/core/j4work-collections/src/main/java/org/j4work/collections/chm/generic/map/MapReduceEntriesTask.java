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
import org.j4work.collections.chm.internal.table.Traverser;
import java.util.Map;
import java.util.concurrent.CountedCompleter;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Transforms every entry of the map and reduces the non-null results with a reducer, in parallel.
 *
 * <p>Part of the parallel bulk operations of {@link AbstractJavaUtilConcurrentHashMap}: a
 * {@link java.util.concurrent.CountedCompleter} that splits its range of buckets in halves, forks the upper halves, and
 * processes the remaining range itself through the traversal of {@link BulkTask}.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free: it only reads the table, with the traversal of {@link Traverser}.</li>
 *   <li><b>Write path:</b> n/a (bulk operations never change the map; the caller's function may).</li>
 *   <li><b>Memory:</b> one task object per split; each task keeps its partial result and a list of the right-hand tasks
 *       it forked.</li>
 *   <li><b>Ordering:</b> the order in which mappings are visited is unspecified and differs between runs. The reducer
 *       must therefore be commutative and associative.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent, as for {@link Traverser}: it reflects the map at some point at
 *       or after the operation started.</li>
 *   <li><b>size():</b> n/a (the split depth comes from an estimate of the size, see {@code
 *       AbstractJavaUtilConcurrentHashMap.batchFor}).</li>
 *   <li><b>Resize behaviour:</b> a concurrent resize is followed through forwarding nodes by the traversal.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The ranges of a task and of the tasks it forked are disjoint and together cover the range it started with.</li>
 *   <li>A task whose function argument is null does nothing and never completes the operation (the public
 *       methods reject nulls before creating the root task).</li>
 *   <li>A task merges the results of the tasks it forked into its own only after they have all completed (the
 *       completion counter of {@link java.util.concurrent.CountedCompleter}).</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <V> the value type
 * @param <U> the type of the transformed or found value
 */
final class MapReduceEntriesTask<K, V, U> extends BulkTask<K, V, U> {

    private static final long serialVersionUID = 1L;

    private final transient Function<Map.Entry<K, V>, ? extends U> transformer;
    private final transient BiFunction<? super U, ? super U, ? extends U> reducer;
    @Nullable
    private transient U result;
    @Nullable
    private MapReduceEntriesTask<K, V, U> forkedRights;
    @Nullable
    private final MapReduceEntriesTask<K, V, U> nextForkedRight;

    public MapReduceEntriesTask(@Nullable BulkTask<K, V, ?> parent, int batch, int index, int limit,
            @Nullable HashNode[] table,
            @Nullable MapReduceEntriesTask<K, V, U> nextForkedRight, Function<Map.Entry<K, V>, ? extends U> transformer,
            BiFunction<? super U, ? super U, ? extends U> reducer) {
        super(parent, batch, index, limit, table);
        this.nextForkedRight = nextForkedRight;
        this.transformer = transformer;
        this.reducer = reducer;
    }

    @Override
    @Nullable
    public U getRawResult() {
        return result;
    }

    @Override
    public void compute() {
        if (transformer == null || reducer == null) {
            return;
        }
        // split off the upper half of the range into a forked task chained through forkedRights, and keep reducing the
        // lower half here; null transformer results are skipped
        while (canSplit()) {
            addToPendingCount(1);
            final int upperLimit = splitOff();
            final MapReduceEntriesTask<K, V, U> forked = new MapReduceEntriesTask<>(this, batch, lowerLimit(),
                    upperLimit, currentTable(),
                    forkedRights, transformer, reducer);
            forkedRights = forked;
            forked.fork();
        }
        U reduced = null;
        KeyedNode<K> node = advance();
        while (node != null) {
            final U transformed = transformer.apply(MapNodes.entryOf(node));
            if (transformed != null) {
                reduced = reduced == null ? transformed : reducer.apply(reduced, transformed);
            }
            node = advance();
        }
        result = reduced;
        mergeCompletedTasks();
    }

    /**
     * Merges, for this task and then each ancestor that becomes complete, the results of its forked rights.
     */
    private void mergeCompletedTasks() {
        CountedCompleter<?> completer = firstComplete();
        while (completer != null) {
            // every task of one operation is of this class; the completer chain only holds such tasks
            @SuppressWarnings("unchecked") final MapReduceEntriesTask<K, V, U> task =
            (MapReduceEntriesTask<K, V, U>) completer;
            task.mergeForkedRights();
            completer = completer.nextComplete();
        }
    }

    private void mergeForkedRights() {
        MapReduceEntriesTask<K, V, U> right = forkedRights;
        while (right != null) {
            final U rightResult = right.result;
            if (rightResult != null) {
                final U ownResult = result;
                result = ownResult == null ? rightResult : reducer.apply(ownResult, rightResult);
            }
            right = right.nextForkedRight;
            forkedRights = right;
        }
    }
}
