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

import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>The element kind of {@link HashNode}, as against a control node: a node that carries an element and is linked into
 * the chain of its bucket. It adds no field to {@link HashNode}; it exists so that the traversal and the resize code
 * can say "an element, not a control node" in a type without a key type. {@link KeyedNode} is the element with an
 * object key; an element whose key is not an object (an {@code int}) extends this class directly.
 *
 * <p><b>Extender contract.</b> Extend this class for a key that is not an object, otherwise {@link KeyedNode}. Keep
 * {@code hash} non-negative and implement {@link #copyWithNext}, and keep to the invariants of {@link HashNode}.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> a type test against this class is a subtype check against an abstract class; the
 *       traversal does none, because it only ever reaches elements through chains.</li>
 *   <li><b>Memory:</b> no fields, no cost.</li>
 *   <li><b>Write path, ordering, iteration consistency, size(), resize behaviour:</b> as for {@link HashNode}.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>A control node is never an {@code ElementNode}, and a chain links the {@code ElementNode}s of one table.</li>
 * </ul>
 */
public abstract class ElementNode extends HashNode {

    protected ElementNode(int hash) {
        super(hash);
    }

    /**
     * Returns a new plain chain node with this node's hash and payload (key included), linked to {@code following}
     * ({@code null} for the last node of a chain). It is virtual so that the table code (resize, untreeify) can copy a
     * node without knowing what it carries.
     */
    public abstract ElementNode copyWithNext(@Nullable ElementNode following);
}
