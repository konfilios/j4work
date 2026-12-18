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

import static org.j4work.collections.chm.internal.bin.NodeHash.RESERVATION_HASH;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>A placeholder CASed into an empty bucket while {@code computeIfAbsent} or {@code compute} runs the
 * caller's function for the bucket's first key.
 *
 * <p>The computing thread holds the node's monitor, so any other writer that reaches the bucket blocks
 * on it until the real node (or null) replaces it. A reader that reaches it finds nothing.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@link #find} returns null at once; a lookup of the key being computed sees
 *       "absent" until the function returns.</li>
 *   <li><b>Write path:</b> it lets the function run under the bucket lock without allocating the real
 *       node first; the cost is one short-lived object per computation into an empty bucket.</li>
 *   <li><b>Memory:</b> transient; garbage as soon as the bucket is set.</li>
 *   <li><b>Ordering:</b> installed by CAS and replaced by a release store in a {@code finally} block, so
 *       the bucket is never left reserved even if the function throws.</li>
 *   <li><b>Iteration consistency:</b> traversals skip it.</li>
 *   <li><b>size():</b> not counted.</li>
 *   <li><b>Resize behaviour:</b> a transfer locks the first node of a bucket before it looks at what kind of node it
 *       is, so a reservation held by another thread blocks the transfer until the real node (or nothing) replaces it,
 *       and the transfer never sees it. Only the computing thread itself can reach it, because the monitor is
 *       re-entrant: if the function modified the map and that modification started or helped a resize, the transfer
 *       finds the reservation in its own bucket and fails with "Recursive update".</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>A ReservationNode is a placeholder holding a bucket lock during compute; it is never visible to
 *       readers as a value.</li>
 *   <li>Its hash is {@link NodeHash#RESERVATION_HASH}; it has no key and no value.</li>
 * </ul>
 */
public final class ReservationNode extends HashNode {

    public ReservationNode() {
        super(RESERVATION_HASH);
    }

    @Override
    @Nullable
    public ElementNode find(int lookupHash, @Nullable Object lookupKey) {
        return null;
    }
}
