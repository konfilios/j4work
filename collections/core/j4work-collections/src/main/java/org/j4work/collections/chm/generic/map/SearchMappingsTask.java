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
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Searches the mappings of the map for the first non-null result of a search function, in parallel.
 *
 * <p>Part of the parallel bulk operations of {@link AbstractJavaUtilConcurrentHashMap}: a
 * {@link java.util.concurrent.CountedCompleter} that splits its range of buckets in halves, forks the upper halves, and
 * processes the remaining range itself through the traversal of {@link BulkTask}.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free: it only reads the table, with the traversal of {@link Traverser}.</li>
 *   <li><b>Write path:</b> n/a (bulk operations never change the map; the caller's function may).</li>
 *   <li><b>Memory:</b> one task object per split; one shared {@link AtomicReference} holds the answer.</li>
 *   <li><b>Ordering:</b> the order in which mappings are visited is unspecified and differs between runs. Which of
 *       several matching mappings is found first is unspecified.</li>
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
 *   <li>The shared result is set at most once, by compare-and-set from null; the task that wins completes the root,
 *       and every other task stops as soon as it sees a non-null result.</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <V> the value type
 * @param <U> the type of the transformed or found value
 */
final class SearchMappingsTask<K, V, U> extends BulkTask<K, V, U> {

    private static final long serialVersionUID = 1L;

    private final transient BiFunction<? super K, ? super V, ? extends U> searchFunction;
    private final AtomicReference<@Nullable U> result;

    public SearchMappingsTask(@Nullable BulkTask<K, V, ?> parent, int batch, int index, int limit,
            @Nullable HashNode[] table,
            BiFunction<? super K, ? super V, ? extends U> searchFunction, AtomicReference<@Nullable U> result) {
        super(parent, batch, index, limit, table);
        this.searchFunction = searchFunction;
        this.result = result;
    }

    @Override
    @Nullable
    public U getRawResult() {
        return result.get();
    }

    @Override
    public void compute() {
        if (searchFunction == null || result == null) {
            return;
        }
        while (canSplit()) {
            if (result.get() != null) {
                return;
            }
            addToPendingCount(1);
            final int upperLimit = splitOff();
            new SearchMappingsTask<>(this, batch, lowerLimit(), upperLimit, currentTable(), searchFunction,
                    result).fork();
        }
        searchOwnRange();
    }

    /**
     * Searches the range this task kept for itself, stopping when any task has found an answer.
     */
    private void searchOwnRange() {
        while (result.get() == null) {
            final KeyedNode<K> node = advance();
            if (node == null) {
                propagateCompletion();
                return;
            }
            final U found = searchFunction.apply(node.key, MapNodes.valueOf(node));
            if (found != null) {
                // the first finder wins: result is set at most once, the winner completes the root, and the other tasks
                // see it in the loop condition and stop
                if (result.compareAndSet(null, found)) {
                    quietlyCompleteRoot();
                }
                return;
            }
        }
    }
}
