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

import static org.j4work.collections.chm.internal.bin.TableAccess.noBuckets;

import org.j4work.collections.chm.internal.bin.ForwardingNode;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>A saved position of a {@link Traverser} in a table it left through a {@link ForwardingNode}.
 *
 * <p>When a traversal meets a forwarding node it continues in the next table and must later come back to
 * the table it left, at the bucket after the one it left. Each such departure is one entry of a stack of
 * these states; entries are recycled through a spare list, because once a traversal meets one forwarding
 * node it usually meets many more.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (used by traversals only).</li>
 *   <li><b>Write path:</b> n/a.</li>
 *   <li><b>Memory:</b> allocated only when a traversal runs concurrently with a resize, then reused.</li>
 *   <li><b>Ordering:</b> plain fields; a state belongs to one traversal, which is for one thread at a time.</li>
 *   <li><b>Iteration consistency:</b> it is what lets a traversal visit each mapping of a table that is
 *       being resized once and skip none.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> the entire purpose: it keeps the traversal's place across forwarding hops.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>{@code table}, {@code length} and {@code index} describe the table that was left and the bucket
 *       that held the forwarding node; the stack is popped in the reverse order it was pushed.</li>
 * </ul>
 */
final class TableStack {
    /**
     * The length of {@link #table}, saved because the traversal checks bounds against it.
     */
    int length;
    /**
     * The bucket of {@link #table} that held the forwarding node.
     */
    int index;
    /**
     * The table the traversal left; the table with no buckets while the entry is in the spare list.
     */
    @Nullable HashNode[] table;
    /**
     * The next entry down the stack, or in the spare list.
     */
    @Nullable TableStack next;

    TableStack() {
        this.table = noBuckets();
    }
}
