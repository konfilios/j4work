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
import org.j4work.collections.chm.internal.table.Traverser;
import org.j4work.collections.chm.internal.bin.KeyedNodes;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * A view of an {@link AbstractJavaUtilConcurrentHashMap} as a {@link Set} of keys, in which additions may optionally be
 * enabled by mapping to a common value. This class cannot be directly instantiated. See
 * {@link AbstractJavaUtilConcurrentHashMap#keySet()}, {@link AbstractJavaUtilConcurrentHashMap#keySet(Object)},
 * {@link ViewlessConcurrentHashMap#newKeySet()} and {@link ViewlessConcurrentHashMap#newKeySet(int)}.
 *

 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code contains} is the map's {@code containsKey}: lock-free.</li>
 *   <li><b>Write path:</b> {@code remove} and {@code add} are the map's single-mapping operations; {@code add} maps the
 *       key to the default mapped value, if there is one, and does not replace an existing mapping.</li>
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
 *   <li>Additions are supported exactly when the view was created with a non-null mapped value.</li>
 *   <li>The set contains exactly the keys of the backing map.</li>
 * </ul>
 *
 * @param <K> the type of keys
 * @param <V> the type of values in the backing map
 */
public final class ConcurrentHashMapKeySetView<K, V> extends CollectionView<K, V, K>
        implements Set<K>, Serializable {

    private static final long serialVersionUID = 7249069246763182397L;

    /**
     * The value that additions map to, or null. Conditionally serializable, so written by hand.
     */
    @Nullable
    private transient V value;

    ConcurrentHashMapKeySetView(AbstractJavaUtilConcurrentHashMap<K, V> map, @Nullable V value) {
        super(map);
        this.value = value;
    }

    /**
     * Returns the default mapped value for additions, or {@code null} if additions are not supported.
     *
     * @return the default mapped value for additions, or {@code null} if not supported
     */
    @Nullable
    public V getMappedValue() {
        return value;
    }

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException if the specified key is null
     */
    @Override
    public boolean contains(Object key) {
        return map.containsKey(key);
    }

    /**
     * Removes the key from this map view, by removing the key (and its corresponding value) from the backing
     * map. This method does nothing if the key is not in the map.
     *
     * @param key the key to be removed from the backing map
     * @return {@code true} if the backing map contained the specified key
     * @throws NullPointerException if the specified key is null
     */
    @Override
    public boolean remove(Object key) {
        return map.remove(key) != null;
    }

    /**
     * @return an iterator over the keys of the backing map
     */
    @Override
    public Iterator<K> iterator() {
        return map.newJavaUtilKeyIterator();
    }

    /**
     * Adds the specified key to this set view by mapping the key to the default mapped value in the backing
     * map, if defined.
     *
     * @param key key to be added
     * @return {@code true} if this set changed as a result of the call
     * @throws NullPointerException if the specified key is null
     * @throws UnsupportedOperationException if no default mapped value for additions was provided
     */
    @Override
    public boolean add(K key) {
        return map.putEntry(key, mappedValueForAdditions(), true) == null;
    }

    /**
     * Adds all of the elements in the specified collection to this set, as if by calling {@link #add} on each
     * one.
     *
     * @param keys the elements to be inserted into this set
     * @return {@code true} if this set changed as a result of the call
     * @throws NullPointerException if the collection or any of its elements are {@code null}
     * @throws UnsupportedOperationException if no default mapped value for additions was provided
     */
    @Override
    public boolean addAll(Collection<? extends K> keys) {
        final V mapped = mappedValueForAdditions();
        boolean added = false;
        for (final K key : keys) {
            if (map.putEntry(key, mapped, true) == null) {
                added = true;
            }
        }
        return added;
    }

    /**
     * Writes the map, then the mapped value, which must itself be serializable unless it is null.
     */
    private void writeObject(ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();
        stream.writeObject(value);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        stream.defaultReadObject();
        // written by writeObject above from a V
        @SuppressWarnings("unchecked") final V read = (V) stream.readObject();
        value = read;
    }

    private V mappedValueForAdditions() {
        if (value == null) {
            throw new UnsupportedOperationException("this key set was created without a mapped value for additions");
        }
        return value;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (final K key : this) {
            hash += key.hashCode();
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
    public Spliterator<K> spliterator() {
        return map.newKeySpliterator();
    }

    @Override
    public void forEach(Consumer<? super K> action) {
        Objects.requireNonNull(action, "action");
        final Traverser traverser = map.newViewTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            action.accept(node.key);
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
    }
}
