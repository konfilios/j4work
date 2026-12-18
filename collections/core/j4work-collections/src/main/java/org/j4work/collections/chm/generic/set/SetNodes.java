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
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.jspecify.annotations.Nullable;

/**
 * Internal, not API.
 *
 * <p>The boundary cast of the set layer: the core hands the layer a {@link HashNode}, or links the chain through the
 * {@link ElementNode} type, and the layer views the node once as the {@link SetNode} it is. The element type is not
 * derivable from a node, so the cast is unchecked; this is the one place that says so.
 *
 * <p><b>Trade-offs.</b> A cast against a final class, which the JIT folds into one class-word comparison; n/a for
 * every other aspect (no state).
 */
final class SetNodes {

    private SetNodes() {
    }

    /**
     * Views a node of a set's chain as the {@link SetNode} it is.
     */
    static <E> SetNode<E> boundary(HashNode node) {
        // the element type is not derivable from a node; the set layer knows it
        @SuppressWarnings("unchecked") final SetNode<E> chained = (SetNode<E>) node;
        return chained;
    }

    /**
     * Views a bucket head the core handed over as the tree bin of this set.
     */
    static <E> TreeBin<E> treeBin(HashNode node) {
        // the element type is not derivable from a bin; the set layer knows it
        @SuppressWarnings("unchecked") final TreeBin<E> bin = (TreeBin<E>) node;
        return bin;
    }

    /**
     * As {@link #boundary}, for the link to the next node of a chain: null (the end of the chain) stays null.
     */
    @Nullable
    static <E> SetNode<E> boundaryOrNull(@Nullable ElementNode node) {
        // as above
        @SuppressWarnings("unchecked") final SetNode<E> chained = (SetNode<E>) node;
        return chained;
    }
}
