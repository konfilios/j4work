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
import org.j4work.collections.chm.internal.bin.KeyedNodes;
import org.j4work.collections.chm.internal.table.Traverser;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import org.jspecify.annotations.Nullable;

/**
 * Internal — not API.
 *
 * <p>Iterates over the entries of the map, in no particular order.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free, see {@link BaseIterator}.</li>
 *   <li><b>Write path:</b> {@code remove()} deletes the last entry returned from the map.</li>
 *   <li><b>Memory:</b> one iterator per call to {@code iterator()}; one small snapshot entry per element returned.</li>
 *   <li><b>Ordering:</b> as {@link Traverser}.</li>
 *   <li><b>Iteration consistency:</b> weakly consistent: reflects the map at some point at or after the
 *       iterator's creation; never throws {@code ConcurrentModificationException}.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> continues across a resize without repeats or gaps.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>{@code next()} throws {@code NoSuchElementException} exactly when {@code hasNext()} is false.</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <V> the value type
 */
final class EntryIterator<K, V> extends BaseIterator<K, V> implements Iterator<Map.Entry<K, V>> {

    public EntryIterator(@Nullable HashNode[] table, int size, int index, int limit,
            AbstractJavaUtilConcurrentHashMap<K, V> map) {
        super(table, size, index, limit, map);
    }

    @Override
    public final Map.Entry<K, V> next() {
        final KeyedNode<K> returned = KeyedNodes.boundaryOrNull(nextNode);
        if (returned == null) {
            throw new NoSuchElementException("the entries are exhausted");
        }
        final K key = returned.key;
        final V value = MapNodes.valueOf(returned);
        lastReturned = returned;
        advance();
        return new MapEntry<>(key, value, map);
    }
}
