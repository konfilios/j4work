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


package org.j4work.collections.chm.generic.set;

import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.table.TreeNode;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>One element of a set, in a plain chain: a {@link HashNode} and nothing else, because a set has no payload.
 * That is the point of the shared core: the same table, locks and resize as the map, with a node of 12 header bytes +
 * 4 hash + 4 key + 4 next = 24 bytes, where a map's set view (a map with a dummy value) pays 32 bytes per element and
 * carries a dead field.
 *
 * <p>The class is final and is one of the two receivers of {@link #copyWithNext} and {@link #copyAsTreeNode} on a set
 * (the other is {@link SetTreeNode}).
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> as {@link HashNode}: a hit is a hash and a key comparison, with no value to load.</li>
 *   <li><b>Write path:</b> appending links a new node through the volatile {@code next} of the last node; there is
 *       nothing to replace in place.</li>
 *   <li><b>Memory:</b> 24 bytes per element, 8 less than a map node.</li>
 *   <li><b>Ordering:</b> as {@link HashNode}.</li>
 *   <li><b>Iteration consistency:</b> as {@link HashNode}.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> as {@link HashNode}.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The key (the element) is never null.</li>
 * </ul>
 *
 * @param <E> the element type
 */
final class SetNode<E> extends KeyedNode<E> {

    public SetNode(int hash, E element) {
        super(hash, element);
    }

    public SetNode(int hash, E element, @Nullable ElementNode next) {
        super(hash, element, next);
    }

    @Override
    public KeyedNode<E> copyWithNext(@Nullable ElementNode following) {
        return new SetNode<>(hash, key, following);
    }

    @Override
    public TreeNode<E> copyAsTreeNode() {
        return new SetTreeNode<>(hash, key);
    }
}
