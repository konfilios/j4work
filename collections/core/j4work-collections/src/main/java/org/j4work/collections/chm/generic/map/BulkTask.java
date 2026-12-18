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

import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.bin.KeyedNodes;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.Traverser;
import java.util.concurrent.CountedCompleter;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The base of the parallel bulk-operation tasks of {@link AbstractJavaUtilConcurrentHashMap}. Each task owns a
 * range of buckets, can split it in halves ({@link #canSplit()}, {@link #splitOff()}) to fork the upper half to
 * another task, and walks its own range with a {@link Traverser}.
 *
 * <p>The upstream class repeats the traverser's fields and code because it must extend
 * {@link CountedCompleter}; here it holds a {@link Traverser} instead, so the walking logic exists once.
 * The task classes are serializable only because {@code ForkJoinTask} is: they hold live nodes and
 * functions, which is why their non-serializable fields are {@code transient}; a task is not meant to
 * be serialized.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, see {@link Traverser}; one extra reference per node step compared with
 *       a traversal inlined into the task.</li>
 *   <li><b>Write path:</b> n/a (bulk operations never change the map).</li>
 *   <li><b>Memory:</b> one traverser per task.</li>
 *   <li><b>Ordering:</b> n/a.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent, as for {@link Traverser}.</li>
 *   <li><b>size():</b> the initial split depth ({@code batch}) is derived from an estimate of the size.</li>
 *   <li><b>Resize behaviour:</b> forwarding nodes are followed by the traverser.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>A task and the tasks forked from it cover disjoint ranges of the initial table's buckets.</li>
 *   <li>{@code batch} is halved at every split and a task with {@code batch <= 0} does not split.</li>
 *   <li>The root task covers the whole table; a child covers {@code [index, limit)} of the initial table.</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <V> the value type
 * @param <R> the result type of the operation
 */
abstract class BulkTask<K, V, R> extends CountedCompleter<R> {

    private static final long serialVersionUID = 1L;

    /**
     * Walks the buckets of this task's range. Not serialized, see the class comment.
     */
    private final transient Traverser walker;

    /**
     * Split control: the number of times this task may still halve its range; 0 or less means do not split.
     */
    int batch;

    /**
     * Creates a task for the buckets {@code [index, limit)} of the initial table.
     *
     * @param parent the task that forked this one, or null for the root
     * @param batch the split control
     * @param index the first bucket of the range
     * @param limit the end of the range; ignored for the root, which covers the whole table
     * @param table the table to walk; the table with no buckets if the map has none yet
     */
    BulkTask(@Nullable BulkTask<K, V, ?> parent, int batch, int index, int limit,
            @Nullable HashNode[] table) {
        super(parent);
        this.batch = batch;
        // the root task covers the whole table; a forked task starts from its parent's split size and covers its own
        // range
        final int size = parent == null ? table.length : parent.walker.initialTableLength();
        final int rangeLimit = parent == null ? table.length : limit;
        this.walker = new Traverser(table, size, index, rangeLimit);
    }

    /**
     * Returns the next node of this task's range, or null when it is exhausted.
     */
    @Nullable
    final KeyedNode<K> advance() {
        return KeyedNodes.boundaryOrNull(walker.advance());
    }

    /**
     * Returns whether this task should split off the upper half of its range.
     */
    final boolean canSplit() {
        return batch > 0 && walker.canSplitRange();
    }

    /**
     * Halves this task's range and split control, keeping the lower half.
     *
     * @return the end of the range as it was: the limit of the upper half that the caller forks
     */
    final int splitOff() {
        final int upperLimit = walker.splitRange();
        batch /= 2; // batch is positive while a task can split, so / 2 halves it exactly as a shift would
        return upperLimit;
    }

    /**
     * Returns the first bucket of the upper half just split off: the new end of this task's range.
     */
    final int lowerLimit() {
        return walker.rangeEnd();
    }

    /**
     * Returns the table this task is walking, which the forked task starts from.
     */
    @Nullable
    final HashNode[] currentTable() {
        return walker.currentTable();
    }
}
