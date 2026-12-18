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
import org.j4work.collections.chm.internal.collection.CollectionOps;
import java.io.Serializable;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import org.jspecify.annotations.Nullable;

/**
 * The shared base of the three views of a map: its keys ({@link ConcurrentHashMapKeySetView}), its values
 * ({@code ValuesView}) and its entries ({@code EntrySetView}). A view holds no data of its own; every
 * operation reads or changes the backing map.
 *
 * <p>The subclasses supply {@code iterator}, {@code contains} and {@code remove}; everything that can be
 * written in terms of those (and the map) is here.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code size} and {@code isEmpty} are the map's, hence estimates under concurrency;
 *       {@code toArray} and {@code toString} iterate once without a snapshot.</li>
 *   <li><b>Write path:</b> {@code clear}, {@code removeAll} and {@code retainAll} are series of single-mapping
 *       removals, not an atomic operation: a concurrent reader can see some removed and some not.</li>
 *   <li><b>Memory:</b> a view is one small object holding the map; the map caches one view of each kind.</li>
 *   <li><b>Ordering:</b> as the map's operations they call.</li>
 *   <li><b>Iteration consistency:</b> every iterator and spliterator of a view is weakly consistent: it
 *       reflects the map at some point at or after its creation and never throws
 *       {@code ConcurrentModificationException}.</li>
 *   <li><b>size():</b> the map's {@code size()}: an estimate while updates are in flight.</li>
 *   <li><b>Resize behaviour:</b> iteration continues across a resize without repeats or gaps.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>A view never holds a mapping itself; removing through the view removes from the map.</li>
 *   <li>The array methods never return an array larger than {@link #MAX_ARRAY_SIZE}.</li>
 * </ul>
 *
 * @param <K> the key type of the backing map
 * @param <V> the value type of the backing map
 * @param <E> the element type of the view
 */
abstract sealed class CollectionView<K, V, E> implements Collection<E>, Serializable
        permits EntrySetView, ConcurrentHashMapKeySetView, ValuesView {

    private static final long serialVersionUID = 7249069246763182397L;

    /**
     * The largest array a view can produce: a few slots below {@code Integer.MAX_VALUE}, which VMs reserve.
     */
    static final int MAX_ARRAY_SIZE = CollectionOps.MAX_ARRAY_SIZE;

    final AbstractJavaUtilConcurrentHashMap<K, V> map;

    CollectionView(AbstractJavaUtilConcurrentHashMap<K, V> map) {
        this.map = map;
    }

    /**
     * Returns the map backing this view: the
     * {@link ViewlessConcurrentHashMap} or the other map of this package that made it.
     *
     * @return the map backing this view
     */
    public ConcurrentMap<K, V> getMap() {
        return map;
    }

    /**
     * Removes all of the elements from this view, by removing all the mappings from the map backing this
     * view.
     */
    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    /**
     * Returns an iterator over the elements in this collection.
     *
     * <p>The returned iterator is weakly consistent.
     *
     * @return an iterator over the elements in this collection
     */
    @Override
    public abstract Iterator<E> iterator();

    @Override
    public abstract boolean contains(Object element);

    @Override
    public abstract boolean remove(Object element);

    @Override
    public Object[] toArray() {
        return CollectionOps.toArray(this, map.mappingCount());
    }

    @Override
    public <T> T[] toArray(T[] array) {
        return CollectionOps.toArray(this, map.mappingCount(), array);
    }

    /**
     * Returns {@code [a, b, c]}, with {@code (this Collection)} for an element that is the view itself.
     */
    @Override
    public String toString() {
        return CollectionOps.toString(this);
    }

    @Override
    public boolean containsAll(Collection<?> other) {
        return CollectionOps.containsAll(this, other);
    }

    @Override
    public boolean removeAll(Collection<?> other) {
        Objects.requireNonNull(other, "other");
        @Nullable final HashNode[] table = map.currentTable();
        if (table.length == 0) {
            return false;
        }
        // (other instanceof Set) is a hint that a lookup in other is as cheap as one in this view
        if (other instanceof Set<?> && other.size() > table.length) {
            return removeEachContainedIn(other);
        }
        boolean modified = false;
        for (final Object element : other) {
            modified |= remove(element);
        }
        return modified;
    }

    /**
     * Removes, through the iterator, every element that {@code other} contains; returns whether any went.
     */
    final boolean removeEachContainedIn(Collection<?> other) {
        return CollectionOps.removeEachContainedIn(this, other);
    }

    @Override
    public boolean retainAll(Collection<?> other) {
        return CollectionOps.retainAll(this, other);
    }
}
