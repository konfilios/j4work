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

import org.j4work.collections.chm.internal.table.ConcurrentHashTable;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;
import org.j4work.collections.chm.internal.collection.CollectionOps;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * A concurrent hash set: the {@code ConcurrentHashTable} with nothing in a node but the element. Searches
 * ({@code contains}) are lock-free, updates ({@code add}, {@code remove}) lock one bucket or compare-and-set into an
 * empty one, and the table resizes cooperatively, exactly as in {@link ViewlessConcurrentHashMap}; the iterators
 * are weakly consistent and never throw {@code ConcurrentModificationException}.
 *
 * <p>This is the set that {@link ViewlessConcurrentHashMap#newKeySet()} approximates: a key-set view of a map is a
 * map (56 bytes), a view object (24 bytes), the marker value it maps every element to (16 bytes) and, per element, a
 * 32-byte node with a dead value field. This set is one object of 48 bytes when empty and a 24-byte node per element,
 * because its nodes ({@code SetNode}) have no value and the table machinery is its own superclass, not a second object.
 * Measured with JOL (README): 48 bytes against 96 bytes empty, and 48.3 against 56.3 bytes per element at 1000
 * elements. {@code newKeySet()} and {@link ConcurrentHashMapKeySetView} stay for the cases that need a view of a map.
 *
 * <p>Like {@link ViewlessConcurrentHashMap}, this class does <em>not</em> allow {@code null} as an element, and, as
 * the map does not extend {@link java.util.AbstractMap}, it does not extend {@link java.util.AbstractSet}: its
 * {@code equals}, {@code hashCode}, {@code toString} and bulk operations are written here, with the same results.
 *
 * <p><b>Trade-offs.</b> Those of {@code ConcurrentHashTable}, plus:
 * <ul>
 *   <li><b>Read path:</b> {@code contains} is lock-free: one acquire read of the table and of the bucket, a walk of
 *       the chain (or a tree search), no value to load.</li>
 *   <li><b>Write path:</b> {@code add} is a compare-and-set into an empty bucket, otherwise a lock on the bucket's
 *       first node; an element found in the first node is reported without taking the lock.</li>
 *   <li><b>Memory:</b> 48 bytes when empty (the seven table fields and the object header), 24 bytes per element,
 *       plus the table (4 bytes per bucket).</li>
 *   <li><b>Ordering:</b> an {@code add} bears a happens-before relation with any {@code contains} that reports the
 *       element; node links are published with release stores or CAS and read with acquire or volatile reads.</li>
 *   <li><b>Iteration consistency:</b> the iterator, the spliterator and {@code forEach} are weakly consistent: they
 *       reflect the set at some point at or after their creation and visit each element at most once.</li>
 *   <li><b>size():</b> an estimate under concurrency: the base counter plus the sum of the counter cells.</li>
 *   <li><b>Resize behaviour:</b> cooperative and incremental, as the map's.</li>
 * </ul>
 *
 * <p><b>Invariants.</b> Those of {@code ConcurrentHashTable}, plus:
 * <ul>
 *   <li>No element is null; no two elements are equal.</li>
 *   <li>A normal node of this set is a {@code SetNode} in a chain or a {@code SetTreeNode} in a tree bucket.</li>
 * </ul>
 *
 * <p>The constructors that take a {@link TablePolicy} change the length of the first table, the load factor at which
 * the table doubles, the chain length at which a bucket becomes a tree and whether a cleared table shrinks; the others
 * use {@link TablePolicy#DEFAULT}.
 *
 * <p>Serial form: the table policy (a {@code TablePolicy}), the size as a {@code long}, each element, then a null
 * terminator, written through its serial form; a set that is deserialized has the policy it was written with.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. The copy constructor calls the overridable
 * {@code addAll} (which calls {@code add}), as the JDK's does, so an override runs before the fields of the subclass
 * are initialised. This class is serialized through a proxy that brings back this class, and the proxy is not
 * inherited: a subclass that is to be serializable declares its own serial form, otherwise writing it throws
 * {@code NotSerializableException}.
 *
 * @param <E> the type of elements maintained by this set
 */
public class ObjectConcurrentHashSet<E> extends AbstractObjectConcurrentHashSet<E> implements Set<E>, Serializable {

    private static final long serialVersionUID = 5127489267189365311L;

    // ---- construction ----

    /**
     * Creates a new, empty set with the default initial table length (16), allocated on first insertion.
     */
    public ObjectConcurrentHashSet() {
    }

    /**
     * Creates a new, empty set with an initial table size accommodating the specified number of elements without
     * the need to dynamically resize.
     *
     * @param initialCapacity the number of elements to accommodate
     * @throws IllegalArgumentException if the initial capacity is negative
     */
    public ObjectConcurrentHashSet(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates a new, empty set with an initial table size based on the given number of elements
     * ({@code initialCapacity}) and initial table density ({@code loadFactor}).
     *
     * @param initialCapacity the number of elements to accommodate, given the load factor
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @throws IllegalArgumentException if the initial capacity is negative or the load factor is not positive
     */
    public ObjectConcurrentHashSet(int initialCapacity, float loadFactor) {
        this(initialCapacity, loadFactor, 1);
    }

    /**
     * Creates a new, empty set with an initial table size based on the given number of elements
     * ({@code initialCapacity}), initial table density ({@code loadFactor}), and number of concurrently updating
     * threads ({@code concurrencyLevel}).
     *
     * @param initialCapacity the number of elements to accommodate, given the load factor
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @throws IllegalArgumentException if the initial capacity is negative or the load factor or concurrency level is
     *     not positive
     */
    public ObjectConcurrentHashSet(int initialCapacity, float loadFactor, int concurrencyLevel) {
        super(initialCapacity, loadFactor, concurrencyLevel);
    }

    /**
     * Creates a new, empty set with the initial table length of the given table policy, allocated on first
     * insertion.
     *
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     */
    public ObjectConcurrentHashSet(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates a new, empty set that can take about {@code initialCapacity} elements without resizing and decides by the
     * given table policy. The first table is sized for the capacity at the growth load factor of the policy, so the
     * elements fit before the table first doubles.
     *
     * @param initialCapacity the number of elements to accommodate
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     * @throws IllegalArgumentException if the initial capacity is negative
     * @throws NullPointerException if the policy is null
     */
    public ObjectConcurrentHashSet(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    /**
     * Creates a new, empty set with an initial table size based on the given number of elements
     * ({@code initialCapacity}), initial table density ({@code loadFactor}), and number of concurrently updating
     * threads ({@code concurrencyLevel}), that decides by the given table policy. The {@code loadFactor} keeps its JDK
     * meaning, it sizes the first table; the load factor at which the table doubles is the growth load factor of the
     * policy.
     *
     * @param initialCapacity the number of elements to accommodate, given the load factor
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     * @throws IllegalArgumentException if the initial capacity is negative or the load factor or concurrency level is
     *     not positive
     */
    public ObjectConcurrentHashSet(int initialCapacity, float loadFactor, int concurrencyLevel, TablePolicy policy) {
        super(initialCapacity, loadFactor, concurrencyLevel, policy);
    }

    /**
     * Creates a new set with the same elements as the given collection. The constructor calls the overridable
     * {@code addAll}, which a subclass must take into account.
     *
     * @param elements the collection
     * @throws NullPointerException if the collection or an element of it is null
     */
    public ObjectConcurrentHashSet(Collection<? extends E> elements) {
        startWithDefaultTableSize();
        addAll(elements);
    }

    // ---- size ----

    @Override
    public int size() {
        return countAsInt(longElementCount());
    }

    /**
     * Returns the number of elements as a long; an estimate while other threads update the set.
     */
    public long elementCount() {
        return longElementCount();
    }

    @Override
    public boolean isEmpty() {
        return hasNoElements();
    }

    // ---- membership ----

    /**
     * Returns whether this set contains the element.
     *
     * @throws NullPointerException if the element is null
     */
    @Override
    public boolean contains(Object element) {
        return containsElement(element);
    }

    // ---- add ----

    /**
     * Adds the element if it is not present.
     *
     * @return whether the set changed
     * @throws NullPointerException if the element is null
     */
    @Override
    public boolean add(E element) {
        return addElement(element);
    }

    /**
     * Adds every element of the collection, presizing the table for them first.
     *
     * @return whether the set changed
     * @throws NullPointerException if the collection or an element of it is null
     */
    @Override
    public boolean addAll(Collection<? extends E> elements) {
        tryPresize(elements.size());
        boolean changed = false;
        for (final E element : elements) {
            changed |= add(element);
        }
        return changed;
    }

    // ---- remove ----

    /**
     * Removes the element if it is present.
     *
     * @return whether the set changed
     * @throws NullPointerException if the element is null
     */
    @Override
    public boolean remove(Object element) {
        return removeElement(element);
    }

    /**
     * Removes every element in the collection from this set.
     *
     * @return whether the set changed
     */
    @Override
    public boolean removeAll(Collection<?> elements) {
        Objects.requireNonNull(elements, "elements");
        @Nullable final HashNode[] currentTable = table; // volatile: read exactly once
        if (currentTable == null) {
            return false;
        }
        // (elements instanceof Set) is a hint that a lookup in elements is as cheap as one in this set
        if (elements instanceof Set<?> && elements.size() > currentTable.length) {
            return CollectionOps.removeEachContainedIn(this, elements);
        }
        boolean changed = false;
        for (final Object element : elements) {
            changed |= remove(element);
        }
        return changed;
    }

    /**
     * Removes every element that the collection does not contain.
     */
    @Override
    public boolean retainAll(Collection<?> elements) {
        return CollectionOps.retainAll(this, elements);
    }

    /**
     * Removes the elements that satisfy the predicate, one at a time (not atomically).
     *
     * @return whether any element was removed
     */
    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        return removeElementsIf(filter);
    }

    /**
     * Removes every element; a concurrent reader may see some removed and some not.
     */
    @Override
    public void clear() {
        clearElements();
    }

    // ---- bulk reads ----

    @Override
    public boolean containsAll(Collection<?> elements) {
        return CollectionOps.containsAll(this, elements);
    }

    /**
     * Performs the action on each element, weakly consistently.
     */
    @Override
    public void forEach(Consumer<? super E> action) {
        forEachElement(action);
    }

    @Override
    public Object[] toArray() {
        return CollectionOps.toArray(this, longElementCount());
    }

    @Override
    public <T> T[] toArray(T[] array) {
        return CollectionOps.toArray(this, longElementCount(), array);
    }

    // ---- iteration ----

    /**
     * Returns a weakly consistent iterator over the elements, in no particular order.
     */
    @Override
    public Iterator<E> iterator() {
        return newElementIterator();
    }

    /**
     * Returns a spliterator that is CONCURRENT, DISTINCT and NONNULL, sized by the current estimate.
     */
    @Override
    public Spliterator<E> spliterator() {
        return newElementSpliterator();
    }

    // ---- Object methods ----

    /**
     * Returns the sum of the hash codes of the elements, as every {@link Set}.
     */
    @Override
    public int hashCode() {
        return elementsHashCode();
    }

    @Override
    public String toString() {
        return elementsToString();
    }

    /**
     * Returns whether the object is a set with the same elements.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof Set<?> that)) {
            return false;
        }
        if (that instanceof AbstractObjectConcurrentHashSet<?> thatBase) {
            return hasSameElementsAs(thatBase);
        }
        return containsAll(that) && that.containsAll(this);
    }

    // ---- serialization ----

    /**
     * Replaces this set in a stream by a proxy that writes its table policy and then its elements. The policy is a
     * final field that a constructor sets, so the set itself could not read it back; the proxy builds the set with it.
     */
    private Object writeReplace() {
        return new ObjectConcurrentHashSetSerialForm<>(this);
    }

    /**
     * Refuses to write this class itself: the published set replaces itself by its proxy before this method could be
     * reached, so it is reached only by a subclass that declares no {@code writeReplace} of its own and so has no
     * serial form. The failure comes here, at write time, and names the subclass.
     */
    private void writeObject(ObjectOutputStream stream) throws NotSerializableException {
        throw new NotSerializableException(getClass().getName());
    }

    /**
     * Refuses a stream that holds this class itself: it is read only through the proxy.
     */
    private void readObject(ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("an ObjectConcurrentHashSet is read through its serial form");
    }
}
