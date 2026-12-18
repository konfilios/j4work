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
import java.io.Serializable;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * A view of an {@link AbstractJavaUtilConcurrentHashMap} as a {@link Collection} of values, in which additions are
 * disabled. This class cannot be directly instantiated. See {@link AbstractJavaUtilConcurrentHashMap#values()}.
 *

 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code contains} is the map's {@code containsValue}: a full traversal, much slower than
 *       {@code containsKey}.</li>
 *   <li><b>Write path:</b> {@code remove(Object)} removes the first mapping found with an equal value, by iterating;
 *       {@code removeIf} removes matching mappings one by one.</li>
 *   <li><b>Memory:</b> one small object per map, created on first use and cached by the map.</li>
 *   <li><b>Ordering:</b> as the map operations it calls.</li>
 *   <li><b>Iteration consistency:</b> iterators and spliterators are weakly consistent: they reflect the map at
 *       some point at or after their creation and never throw {@code ConcurrentModificationException}.</li>
 *   <li><b>size():</b> the map's {@code size()}: an estimate while updates are in flight.</li>
 *   <li><b>Resize behaviour:</b> iteration continues across a resize without repeats or gaps.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The collection contains exactly the values of the backing map, one per mapping; it is never empty
 *       while the map is not.</li>
 *   <li>{@code add} and {@code addAll} always throw: a value cannot be added without a key.</li>
 * </ul>
 *
 * @param <K> the key type of the backing map
 * @param <V> the value type
 */
final class ValuesView<K, V> extends CollectionView<K, V, V> implements Collection<V>, Serializable {

    private static final long serialVersionUID = 2249069246763182397L;

    ValuesView(AbstractJavaUtilConcurrentHashMap<K, V> map) {
        super(map);
    }

    @Override
    public boolean contains(Object value) {
        return map.containsValue(value);
    }

    @Override
    public boolean remove(Object value) {
        if (value == null) {
            return false;
        }
        final Iterator<V> values = iterator();
        while (values.hasNext()) {
            if (value.equals(values.next())) {
                values.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public Iterator<V> iterator() {
        return map.newJavaUtilValueIterator();
    }

    @Override
    public boolean add(V value) {
        throw new UnsupportedOperationException("a value cannot be added to a values view");
    }

    @Override
    public boolean addAll(Collection<? extends V> values) {
        throw new UnsupportedOperationException("values cannot be added to a values view");
    }

    @Override
    public boolean removeAll(Collection<?> other) {
        Objects.requireNonNull(other, "other");
        return removeEachContainedIn(other);
    }

    @Override
    public boolean removeIf(Predicate<? super V> filter) {
        return map.removeValueIf(filter);
    }

    @Override
    public Spliterator<V> spliterator() {
        return map.newValueSpliterator();
    }

    @Override
    public void forEach(Consumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        final Traverser traverser = map.newViewTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            action.accept(MapNodes.valueOf(node));
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
    }
}
