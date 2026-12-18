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

import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.table.Traverser;
import org.j4work.collections.chm.internal.bin.KeyedNodes;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Iterates over the elements of an {@link ObjectConcurrentHashSet}, in no particular order: a {@link Traverser} that
 * also remembers the last element returned so that {@code remove()} can delete it.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, one node ahead of the caller, as {@link Traverser}.</li>
 *   <li><b>Write path:</b> {@code remove()} is a set {@code remove} of the last element returned; if another thread
 *       already removed it, the call removes nothing.</li>
 *   <li><b>Memory:</b> the traverser's fields plus the set and the last node.</li>
 *   <li><b>Ordering:</b> as {@link Traverser}.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent: reflects the set at some point at or after the iterator's
 *       creation, never throws {@code ConcurrentModificationException}; meant for one thread at a time.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> continues across a resize without repeats or gaps.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>{@code next()} throws {@code NoSuchElementException} exactly when {@code hasNext()} is false.</li>
 *   <li>{@code lastReturned} is non-null only between a call to {@code next()} and the following
 *       {@code remove()} or {@code next()}.</li>
 * </ul>
 *
 * @param <E> the element type
 */
final class SetIterator<E> extends Traverser implements Iterator<E> {

    private final AbstractObjectConcurrentHashSet<E> set;
    @Nullable
    private KeyedNode<E> lastReturned;

    public SetIterator(@Nullable HashNode[] table, int size, int index, int limit,
            AbstractObjectConcurrentHashSet<E> set) {
        super(table, size, index, limit);
        this.set = set;
        advance();
    }

    @Override
    public boolean hasNext() {
        return nextNode != null;
    }

    @Override
    public E next() {
        final KeyedNode<E> returned = KeyedNodes.boundaryOrNull(nextNode);
        if (returned == null) {
            throw new NoSuchElementException("the elements are exhausted");
        }
        lastReturned = returned;
        advance();
        return returned.key;
    }

    @Override
    public void remove() {
        final KeyedNode<E> returned = lastReturned;
        if (returned == null) {
            throw new IllegalStateException("remove() requires a preceding call to next()");
        }
        lastReturned = null;
        set.removeElement(returned.key);
    }
}
