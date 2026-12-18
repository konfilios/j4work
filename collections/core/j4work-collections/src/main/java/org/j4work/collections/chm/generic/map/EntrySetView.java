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
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * A view of an {@link AbstractJavaUtilConcurrentHashMap} as a {@link Set} of (key, value) entries. This class cannot be
 * directly instantiated. See {@link AbstractJavaUtilConcurrentHashMap#entrySet()}.
 *

 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code contains} looks the key up and compares the value: lock-free. The entries returned are
 *       snapshots whose {@code setValue} writes through to the map.</li>
 *   <li><b>Write path:</b> {@code add} is a {@code put} that replaces an existing value; {@code remove(entry)} removes
 *       the mapping only if the value still matches.</li>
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
 *   <li>The set contains exactly the mappings of the backing map.</li>
 *   <li>Neither a null key nor a null value is ever contained.</li>
 * </ul>
 *
 * @param <K> the key type
 * @param <V> the value type
 */
final class EntrySetView<K, V> extends CollectionView<K, V, Map.Entry<K, V>>
        implements Set<Map.Entry<K, V>>, Serializable {

    private static final long serialVersionUID = 2249069246763182397L;

    EntrySetView(AbstractJavaUtilConcurrentHashMap<K, V> map) {
        super(map);
    }

    @Override
    public boolean contains(Object candidate) {
        if (!(candidate instanceof Map.Entry<?, ?> entry)) {
            return false;
        }
        final Object key = entry.getKey();
        if (key == null) {
            return false;
        }
        final Object mapped = map.get(key);
        if (mapped == null) {
            return false;
        }
        final Object value = entry.getValue();
        // the caller's value is the receiver, as in KeyedNode.hasKey
        return value != null && Objects.equals(value, mapped);
    }

    @Override
    public boolean remove(Object candidate) {
        if (!(candidate instanceof Map.Entry<?, ?> entry)) {
            return false;
        }
        final Object key = entry.getKey();
        if (key == null) {
            return false;
        }
        final Object value = entry.getValue();
        return value != null && map.remove(key, value);
    }

    /**
     * @return an iterator over the entries of the backing map
     */
    @Override
    public Iterator<Map.Entry<K, V>> iterator() {
        return map.newJavaUtilEntryIterator();
    }

    @Override
    public boolean add(Entry<K, V> entry) {
        return map.putEntry(entry.getKey(), entry.getValue(), false) == null;
    }

    @Override
    public boolean addAll(Collection<? extends Entry<K, V>> entries) {
        boolean added = false;
        for (final Entry<K, V> entry : entries) {
            if (add(entry)) {
                added = true;
            }
        }
        return added;
    }

    @Override
    public boolean removeIf(Predicate<? super Entry<K, V>> filter) {
        return map.removeEntryIf(filter);
    }

    @Override
    public int hashCode() {
        int hash = 0;
        final Traverser traverser = map.newViewTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            hash += node.hashCode();
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
        return hash;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        if (!(other instanceof Set<?> that)) {
            return false;
        }
        return that == this || (containsAll(that) && that.containsAll(this));
    }

    @Override
    public Spliterator<Map.Entry<K, V>> spliterator() {
        return map.newEntrySpliterator();
    }

    @Override
    public void forEach(Consumer<? super Map.Entry<K, V>> action) {
        Objects.requireNonNull(action, "action");
        final Traverser traverser = map.newViewTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            action.accept(new MapEntry<>(node.key, MapNodes.valueOf(node), map));
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
    }
}
