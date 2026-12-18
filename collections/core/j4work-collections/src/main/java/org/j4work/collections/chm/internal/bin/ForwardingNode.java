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

package org.j4work.collections.chm.internal.bin;

import static org.j4work.collections.chm.internal.bin.NodeHash.FORWARDING_HASH;
import static org.j4work.collections.chm.internal.bin.NodeHash.tableIndex;
import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.table.Traverser;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The marker a resize leaves in a bucket of the old table once that bucket's mappings have moved to the
 * next table.
 *
 * <p>It holds the next table. Readers that reach it search there ({@link #find}); writers that reach it
 * first help the transfer and then retry on the new table. It is shared by every bucket of one transfer.
 * The next table is normally longer than the table the node stands in; a forwarding node to a shorter table marks a
 * cleared bucket: lookups follow it, traversals do not.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> a lookup that lands on it pays one extra hop to the next table and never
 *       blocks; if the bucket there moved again it keeps following forwarding nodes iteratively.</li>
 *   <li><b>Write path:</b> a writer cannot update a moved bucket; it must help finish the transfer and
 *       retry, which keeps the table the writer works on current.</li>
 *   <li><b>Memory:</b> one instance per resize (a few words), not one per bucket.</li>
 *   <li><b>Ordering:</b> it is published with a release store into the old table after the bucket's
 *       mappings were stored in the new table, so a reader that sees it also sees them.</li>
 *   <li><b>Iteration consistency:</b> a {@link Traverser} that meets it continues in the next table
 *       without revisiting or skipping mappings (see {@code TableStack}); if the next table is shorter it reads the
 *       bucket as empty instead.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> it is the visible trace of a resize; it disappears when the old table
 *       is dropped.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>A ForwardingNode means "this bucket moved to {@code nextTable}": readers follow it, writers
 *       help the transfer and then retry.</li>
 *   <li>Its hash is {@link NodeHash#FORWARDING_HASH}; it has no key and no value.</li>
 * </ul>
 */
public final class ForwardingNode extends HashNode {

    @Nullable
    public final HashNode[] nextTable;

    public ForwardingNode(@Nullable HashNode[] nextTable) {
        super(FORWARDING_HASH);
        this.nextTable = nextTable;
    }

    @Override
    @Nullable
    public ElementNode find(int lookupHash, @Nullable Object lookupKey) {
        if (lookupKey == null) {
            return null;
        }
        HashNode node = firstNodeIn(nextTable, lookupHash);
        while (node != null) {
            if (node instanceof KeyedNode<?> keyed) {
                if (keyed.matches(lookupHash, lookupKey)) {
                    return keyed;
                }
                node = keyed.next;
            } else if (node instanceof ForwardingNode movedAgain) {
                // forwarding nodes are followed iteratively: a chain of them can be arbitrarily long
                node = firstNodeIn(movedAgain.nextTable, lookupHash);
            } else {
                return node.find(lookupHash, lookupKey);
            }
        }
        return null;
    }

    @Nullable
    private static HashNode firstNodeIn(@Nullable HashNode[] table, int hash) {
        final int tableLength = table.length;
        if (tableLength == 0) {
            return null;
        }
        return nodeAt(table, tableIndex(hash, tableLength));
    }
}
