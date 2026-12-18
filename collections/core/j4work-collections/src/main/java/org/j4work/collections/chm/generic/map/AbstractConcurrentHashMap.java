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

import static org.j4work.collections.chm.internal.bin.NodeHash.isForwardingHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.isNormalHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.spreadHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.tableIndex;
import static org.j4work.collections.chm.internal.bin.TableAccess.compareAndSetNodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.setNodeAt;

import org.j4work.collections.chm.internal.table.BinUpdate;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.Traverser;
import org.j4work.collections.chm.internal.bin.KeyedNodes;
import org.j4work.collections.chm.internal.bin.ReservationNode;
import org.j4work.collections.chm.internal.bin.TreeBin;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/**
 * The generic counterpart of the primitive bases (for example
 * {@code org.j4work.collections.chm.primitive.map.AbstractIntObjectConcurrentHashMap}): the machinery of a concurrent
 * hash map from object keys to object values, on the shared core, and nothing else. Every operation is a
 * {@code protected} method, and the class declares no field, implements no interface and declares no public
 * instance method ({@code policy()} is declared by the class that publishes it, not by this one), so a binding (a
 * subclass that adds the public methods of one interface) can declare any signature without a clash. The class is
 * public so that the maps of this library can extend it, and it is the base of the two maps of this package. The
 * java.util layer, {@code AbstractJavaUtilConcurrentHashMap}, is the binding of this library that adds the {@code Map}
 * surface, the views, the bulk operations and the serial form.
 *
 * <p>The class offers more operations than any one map interface has methods, on purpose: together they cover what
 * the map interfaces ask for in one form or another, so that a binding to any map interface is a list of one-line
 * methods and no binding repeats an algorithm of the table. The java.util layer of this library, the Eclipse
 * Collections adapter and the fastutil adapter are three such bindings. The names carry {@code Entry} or
 * {@code Entries} and every operation is {@code protected}, so that no name or signature of an interface can clash with
 * them. The operations come in families: the reads and writes of a single key, which return the value or null; the two
 * forms of a conditional write, by key and by key and expected value, because interfaces ask for both; the compute
 * family; the counts, in {@code int} and in {@code long}, because interfaces differ in which of the two they ask for;
 * the traversals and the iterators; and {@code entriesHashCode} and {@code entriesToString}, because the hash code and
 * the text of a map are computed from its entries and belong to no single interface.
 *
 * <p>Values are never null, and that is what lets one call report both whether a key was present and what its value
 * was: an operation that returns a value returns null for an absent key. A null key or value is rejected with a
 * NullPointerException, as the {@code Map} of the java.util layer rejects it. No operation is abstract and no
 * class of this library overrides one, so the JIT resolves a call from a binding to one target for as long as no
 * loaded class overrides it. The table,
 * the bucket locking, the counting, the resize and the tree bins are those of {@code ConcurrentHashTable} and of the
 * map's bucket code; this class adds the value that each node carries and every operation that reads or writes it.
 *
 * <p><b>Trade-offs.</b> Those of {@link ViewlessConcurrentHashMap}. The base itself costs nothing: it holds no
 * field.
 *
 * <p><b>Invariants.</b> Those of {@link ViewlessConcurrentHashMap}; the base returns what the table holds and never
 * a node.
 *
 * <p>This class is public so that the collections of this library, which live in several packages and modules, can
 * extend it. A subclass, also one in another module, adds the methods of one collection interface by calling the
 * protected operations below. Subclassing it is allowed and is at the subclasser's own risk: its protected members and
 * its behaviour under overriding are outside the stability promise. The table this class is built on is a class of a
 * package that the module does not export; the members inherited from it are not part of the published API, and a
 * subclass that uses them may break in any release.
 *
 * @param <K> the type of keys maintained by this map
 * @param <V> the type of mapped values; values are never null
 */
public abstract class AbstractConcurrentHashMap<K, V> extends GenericMapTable {


    /**
     * Creates an empty map with the default initial capacity, allocated on first insertion.
     */
    protected AbstractConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    protected AbstractConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy, allocated on first insertion.
     */
    protected AbstractConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy. The first table is sized for the capacity at the growth load factor of the policy, so the
     * entries fit before the table first doubles.
     *
     * @param initialCapacity the number of entries to accommodate
     * @param policy the variation points of the table
     * @throws IllegalArgumentException if the capacity is negative
     * @throws NullPointerException if the policy is null
     */
    protected AbstractConcurrentHashMap(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, Objects.requireNonNull(policy, "policy").growthLoadFactor(), 1, policy);
    }

    /**
     * Creates an empty map with an initial table size based on the given number of entries and the initial table
     * density.
     *
     * @param initialCapacity the number of entries to accommodate, given the load factor
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @throws IllegalArgumentException if the capacity is negative or the load factor is nonpositive
     */
    protected AbstractConcurrentHashMap(int initialCapacity, float loadFactor) {
        this(initialCapacity, loadFactor, 1);
    }

    /**
     * Creates an empty map with an initial table size based on the given number of entries, the initial table density
     * and the number of concurrently updating threads.
     *
     * @param initialCapacity the number of entries to accommodate, given the load factor
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @throws IllegalArgumentException if the capacity is negative or the load factor or concurrencyLevel are
     * nonpositive
     */
    protected AbstractConcurrentHashMap(int initialCapacity, float loadFactor, int concurrencyLevel) {
        super(initialCapacity, loadFactor, concurrencyLevel);
    }

    /**
     * Creates an empty map as the three-argument constructor does, that decides by the given table policy. The
     * {@code loadFactor} sizes the first table; the load factor at which the table doubles is the growth load factor
     * of the policy.
     *
     * @param initialCapacity the number of entries to accommodate, given the load factor
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @param policy the variation points of the table
     * @throws IllegalArgumentException if the capacity is negative or the load factor or concurrencyLevel are
     * nonpositive
     */
    protected AbstractConcurrentHashMap(int initialCapacity, float loadFactor, int concurrencyLevel,
            TablePolicy policy) {
        super(initialCapacity, loadFactor, concurrencyLevel, policy);
    }

    /**
     * Returns the value of the key, or null if the key is not in the map; the lookup. A null key throws
     * NullPointerException, from {@code key.hashCode()}.
     */
    @Nullable
    protected V findEntryValue(Object key) {
        final int hash = spreadHash(key.hashCode());
        @Nullable final HashNode[] currentTable = table; // volatile: read exactly once
        if (currentTable == null) {
            return null;
        }
        final int tableLength = currentTable.length;
        if (tableLength == 0) {
            return null;
        }
        final HashNode first = nodeAt(currentTable, tableIndex(hash, tableLength));
        if (first == null) {
            return null;
        }
        if (isNormalHash(first.hash)) {
            // the boundary: a normal bucket head is a map node, and from here the chain is walked as map nodes
            return valueInChain(MapNodes.boundary(first), hash, key);
        }
        // lock-free: only acquire/volatile reads; a control head answers find itself (ForwardingNode searches the new
        // table, TreeBin its tree or list, ReservationNode finds nothing)
        final HashNode found = first.find(hash, key); // a control node knows where the mapping is
        return found == null ? null : MapNodes.valueOf(found);
    }

    @Nullable
    private V valueInChain(MapNode<K, V> head, int hash, Object key) {
        MapNode<K, V> node = head;
        while (node != null) {
            if (node.matches(hash, key)) {
                return node.value;
            }
            node = MapNodes.boundaryOrNull(node.next);
        }
        return null;
    }

    /**
     * Returns the value of the key, or {@code defaultValue} if the key is not in the map.
     */
    @Nullable
    protected V findEntryValue(Object key, @Nullable V defaultValue) {
        final V found = findEntryValue(key);
        return found == null ? defaultValue : found;
    }

    /**
     * Returns whether the key is in the map.
     */
    protected boolean containsEntry(Object key) {
        return findEntryValue(key) != null;
    }

    /**
     * Returns whether some key is mapped to a value equal to {@code value}; a scan of the whole table. A null value
     * throws NullPointerException.
     */
    protected boolean containsEntryValue(Object value) {
        Objects.requireNonNull(value, "value");
        final Traverser traverser = newTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            if (Objects.equals(value, MapNodes.valueOf(node))) {
                return true;
            }
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
        return false;
    }

    /**
     * Maps the key to the value, replacing an existing mapping unless {@code onlyIfAbsent}; returns the previous value,
     * or null if the key was absent. Neither the key nor the value may be null.
     */
    @Nullable
    protected V putEntry(K key, V value, boolean onlyIfAbsent) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        final int hash = spreadHash(key.hashCode());
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                currentTable = initTable();
                continue;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                // CAS null -> node publishes the first node of an empty bin with no lock; losing means another thread
                // filled the bin meanwhile
                if (compareAndSetNodeAt(currentTable, index, null, new MapNode<>(hash, key, value))) {
                    addCount(1L, EMPTY_BIN_LENGTH); // no lock when adding to an empty bin
                    return null;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final V present = onlyIfAbsent ? valueIfFirstNodeHasKey(first, hash, key) : null;
            if (present != null) {
                return present;
            }
            // loop exit: a non-null update means the bin was changed under its lock; null means the head changed before
            // the lock was taken, so re-read the table
            final BinUpdate<V> update = putInBin(currentTable, index, first, hash, key, value, onlyIfAbsent);
            if (update != null) {
                finishInsertion(currentTable, index, update);
                return update.result();
            }
        }
    }

    /**
     * Returns the value of the bucket's first node if it is the key's, without taking the lock; else null.
     */
    @Nullable
    private V valueIfFirstNodeHasKey(HashNode first, int hash, Object key) {
        if (first.hash != hash) {
            return null;
        }
        // a spread hash is never negative and a control node's hash always is, so a head with the lookup's hash is a
        // map node
        final MapNode<K, V> head = MapNodes.boundary(first);
        return head.hasKey(key) ? head.value : null;
    }

    @Nullable
    private BinUpdate<V> putInBin(@Nullable HashNode[] currentTable, int index, HashNode first, int hash, K key,
            V value,
            boolean onlyIfAbsent) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return null; // the bucket changed before we locked it
            }
            if (isNormalHash(first.hash)) {
                return MapListBin.put(first, hash, key, value, onlyIfAbsent);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<K> treeBin = MapNodes.treeBin(first);
                return MapTreeBinOps.put(treeBin, hash, key, value, onlyIfAbsent);
            }
            rejectReservation(first);
            return null;
        }
    }

    /**
     * Removes the key; returns its value, or null if the key was not in the map. A null key throws
     * NullPointerException.
     */
    @Nullable
    protected V removeEntry(Object key) {
        return replaceNode(key, null, null);
    }

    /**
     * Removes the key if it is mapped to a value equal to {@code expectedValue}; returns the removed value, or null if
     * nothing was removed. A null key or expected value throws NullPointerException.
     */
    @Nullable
    protected V removeEntry(Object key, Object expectedValue) {
        Objects.requireNonNull(expectedValue, "value");
        return replaceNode(key, null, expectedValue);
    }

    /**
     * Replaces the value of the key if it has one; returns the previous value, or null if the key was absent.
     */
    @Nullable
    protected V replaceEntry(K key, V newValue) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(newValue, "value");
        return replaceNode(key, newValue, null);
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is {@code oldValue}; returns the previous value, or null
     * if nothing was replaced.
     */
    @Nullable
    protected V replaceEntry(K key, V oldValue, V newValue) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(oldValue, "oldValue");
        Objects.requireNonNull(newValue, "newValue");
        return replaceNode(key, newValue, oldValue);
    }

    /**
     * The implementation of the four operations above: replaces the value of the key by {@code value}, only if its
     * current value is {@code expected} when that is non-null; removes the mapping if {@code value} is null.
     *
     * @return the previous value, or null if nothing was changed
     */
    @Nullable
    private V replaceNode(Object key, @Nullable V value, @Nullable Object expected) {
        Objects.requireNonNull(key, "key");
        final int hash = spreadHash(key.hashCode());
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                return null;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                return null;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            // loop exit: a non-null update was applied under the bin lock; null means the head changed before the lock
            // was taken, so read the bin again
            final BinUpdate<V> update = replaceInBin(currentTable, index, first, hash, key, value, expected);
            if (update != null) {
                // only a removal changes the size; an in-place replacement leaves the count alone, and a removal never
                // grows the table, so there is no resize check (NO_RESIZE_CHECK)
                if (update.sizeDelta() != 0) {
                    addCount(update.sizeDelta(), NO_RESIZE_CHECK);
                }
                return update.result();
            }
        }
    }

    @Nullable
    private BinUpdate<V> replaceInBin(@Nullable HashNode[] currentTable, int index, HashNode first, int hash,
            Object key,
            @Nullable V value, @Nullable Object expected) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return null;
            }
            if (isNormalHash(first.hash)) {
                return MapListBin.replaceOrRemove(currentTable, index, first, hash, key, value, expected);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<K> treeBin = MapNodes.treeBin(first);
                return MapTreeBinOps.replaceOrRemove(currentTable, index, treeBin, hash, key, value, expected);
            }
            rejectReservation(first);
            return null;
        }
    }

    /**
     * If the key has no value, computes one with the function and enters it unless it is null; returns the value the
     * key has afterwards (null if the function returned null). The function runs once, under the bucket lock, so it
     * must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Nullable
    protected V computeEntryIfAbsent(K key, Function<? super K, ? extends @Nullable V> mappingFunction) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        final int hash = spreadHash(key.hashCode());
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                currentTable = initTable();
                continue;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                // an empty bin has no node to lock, so a ReservationNode is installed to lock it while the function
                // runs; null means that CAS lost, so retry
                final BinUpdate<V> update = reserveBinThenCompute(currentTable, index, hash, key, mappingFunction);
                if (update != null) {
                    finishInsertion(currentTable, index, update);
                    return update.result();
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            final V present = valueIfFirstNodeHasKey(first, hash, key); // check the first node without the lock
            if (present != null) {
                return present;
            }
            // loop exit: a non-null update was applied under the bin lock; null means the head changed before the lock
            // was taken
            final BinUpdate<V> update = computeIfAbsentInBin(currentTable, index, first, hash, key, mappingFunction);
            if (update != null) {
                finishInsertion(currentTable, index, update);
                return update.result();
            }
        }
    }

    @Nullable
    private BinUpdate<V> reserveBinThenCompute(@Nullable HashNode[] currentTable, int index, int hash, K key,
            Function<? super K, ? extends V> initialValue) {
        final ReservationNode reservation = new ReservationNode();
        // the reservation is locked BEFORE it is published, so any thread that finds it blocks on its monitor until the
        // function has finished and the finally clause has replaced it with the real node (or null)
        synchronized (reservation) {
            // the bin must still be empty: if another thread filled it first, give up and let the caller retry
            if (!compareAndSetNodeAt(currentTable, index, null, reservation)) {
                return null;
            }
            HashNode created = null;
            V computed = null;
            try {
                computed = initialValue.apply(key);
                if (computed != null) {
                    created = new MapNode<>(hash, key, computed);
                }
            } finally {
                setNodeAt(currentTable, index, created);
            }
            return new BinUpdate<>(computed, computed != null ? 1 : 0, 1);
        }
    }

    @Nullable
    private BinUpdate<V> computeIfAbsentInBin(@Nullable HashNode[] currentTable, int index, HashNode first,
            int hash, K key,
            Function<? super K, ? extends V> mappingFunction) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return null;
            }
            if (isNormalHash(first.hash)) {
                return MapListBin.computeIfAbsent(first, hash, key, mappingFunction);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<K> treeBin = MapNodes.treeBin(first);
                return MapTreeBinOps.computeIfAbsent(treeBin, hash, key, mappingFunction);
            }
            rejectReservation(first);
            return null;
        }
    }

    /**
     * If the key has a value, computes a new one from the key and the value; a null result removes the mapping. Returns
     * the new value, or null if the key was absent or the mapping was removed. The function runs under the bucket lock.
     */
    @Nullable
    protected V computeEntryIfPresent(
            K key, BiFunction<? super K, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(key.hashCode());
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                currentTable = initTable();
                continue;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                return null;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            // loop exit: a non-null update was applied under the bin lock; null means the head changed before the lock
            // was taken
            final BinUpdate<V> update = computeIfPresentInBin(currentTable, index, first, hash, key, remappingFunction);
            if (update != null) {
                return finishWithoutTreeify(update);
            }
        }
    }

    @Nullable
    private BinUpdate<V> computeIfPresentInBin(@Nullable HashNode[] currentTable, int index, HashNode first,
            int hash,
            K key, BiFunction<? super K, ? super V, ? extends @Nullable V> remappingFunction) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return null;
            }
            if (isNormalHash(first.hash)) {
                return MapListBin.computeIfPresent(currentTable, index, first, hash, key, remappingFunction);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<K> treeBin = MapNodes.treeBin(first);
                return MapTreeBinOps.computeIfPresent(currentTable, index, treeBin, hash, key, remappingFunction);
            }
            rejectReservation(first);
            return null;
        }
    }

    @Nullable
    private V finishWithoutTreeify(BinUpdate<V> update) {
        if (update.sizeDelta() != 0) {
            addCount(update.sizeDelta(), update.binLength());
        }
        return update.result();
    }

    /**
     * Computes a new value from the key and its current value (null if the key is absent); a null result removes the
     * mapping or leaves the key absent. Returns the new value. The function runs under the bucket lock.
     */
    @Nullable
    protected V computeEntry(
            K key, BiFunction<? super K, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(key.hashCode());
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                currentTable = initTable();
                continue;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                // an empty bin is locked through a ReservationNode while the function runs; null means that CAS lost,
                // so retry
                final BinUpdate<V> update = reserveBinThenCompute(currentTable, index, hash, key,
                        absentKey -> remappingFunction.apply(absentKey, null));
                if (update != null) {
                    finishInsertion(currentTable, index, update);
                    return update.result();
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            // loop exit: a non-null update was applied under the bin lock; null means the head changed before the lock
            // was taken
            final BinUpdate<V> update = computeInBin(currentTable, index, first, hash, key, remappingFunction);
            if (update != null) {
                finishInsertion(currentTable, index, update);
                return update.result();
            }
        }
    }

    @Nullable
    private BinUpdate<V> computeInBin(@Nullable HashNode[] currentTable, int index, HashNode first, int hash,
            K key,
            BiFunction<? super K, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return null;
            }
            if (isNormalHash(first.hash)) {
                return MapListBin.compute(currentTable, index, first, hash, key, remappingFunction);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<K> treeBin = MapNodes.treeBin(first);
                return MapTreeBinOps.compute(currentTable, index, treeBin, hash, key, remappingFunction);
            }
            rejectReservation(first);
            return null;
        }
    }

    /**
     * If the key has no value, enters {@code value}; otherwise replaces the value by the result of the function applied
     * to the old and the given value, a null result removing the mapping. Returns the new value. The function runs
     * under the bucket lock.
     */
    @Nullable
    protected V mergeEntry(
            K key, V value, BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final int hash = spreadHash(key.hashCode());
        @Nullable HashNode[] currentTable = table; // volatile: read exactly once per attempt
        while (true) {
            if (isUnallocated(currentTable)) {
                currentTable = initTable();
                continue;
            }
            final int index = tableIndex(hash, currentTable.length);
            final HashNode first = nodeAt(currentTable, index);
            if (first == null) {
                // CAS null -> node publishes the first node of an empty bin with no lock; losing means another thread
                // filled the bin meanwhile
                if (compareAndSetNodeAt(currentTable, index, null, new MapNode<>(hash, key, value))) {
                    addCount(1L, EMPTY_BIN_LENGTH);
                    return value;
                }
                continue;
            }
            if (isForwardingHash(first.hash)) {
                currentTable = helpTransfer(currentTable, first);
                continue;
            }
            // loop exit: a non-null update was applied under the bin lock; null means the head changed before the lock
            // was taken
            final BinUpdate<V> update = mergeInBin(currentTable, index, first, hash, key, value, remappingFunction);
            if (update != null) {
                finishInsertion(currentTable, index, update);
                return update.result();
            }
        }
    }

    @Nullable
    private BinUpdate<V> mergeInBin(@Nullable HashNode[] currentTable, int index, HashNode first, int hash, K key,
            V value, BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        // the head is the bin lock; a head replaced, removed or forwarded since it was read fails this check and the
        // caller retries
        synchronized (first) {
            if (!first.isSameNodeAs(nodeAt(currentTable, index))) {
                return null;
            }
            if (isNormalHash(first.hash)) {
                return MapListBin.merge(currentTable, index, first, hash, key, value, remappingFunction);
            }
            if (first instanceof TreeBin<?>) {
                final TreeBin<K> treeBin = MapNodes.treeBin(first);
                return MapTreeBinOps.merge(currentTable, index, treeBin, hash, key, value, remappingFunction);
            }
            rejectReservation(first);
            return null;
        }
    }

    /**
     * Returns the number of entries; an estimate while other threads update the map.
     */
    protected int entryCount() {
        return countAsInt(sumCount());
    }

    /**
     * Returns the number of entries as a long; an estimate while other threads update the map.
     */
    protected long longEntryCount() {
        return Math.max(sumCount(), 0L); // ignore transient negative values
    }

    /**
     * Returns whether the map has no entries; an estimate while other threads update the map.
     */
    protected boolean hasNoEntries() {
        return sumCount() <= 0L; // ignore transient negative values
    }

    /**
     * Removes every entry; a concurrent reader may see some removed and some not.
     */
    protected void clearEntries() {
        clearTable();
    }

    /**
     * Performs the action on every entry, in no particular order; weakly consistent, as the iterators are.
     */
    protected void forEachEntry(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action, "action");
        final Traverser traverser = newTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            action.accept(node.key, MapNodes.valueOf(node));
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
    }

    /**
     * Returns an iterator over the keys, in no particular order: weakly consistent, it reflects the map at some point
     * at or after this call, never throws {@code ConcurrentModificationException} and continues across a resize
     * without repeats or gaps. It cannot remove: {@code remove()} throws {@code UnsupportedOperationException}; a
     * binding removes through {@link #removeEntry(Object)}. A binding whose interface needs view types of its own
     * cannot use the views of the java.util binding, so it builds its views on this iterator.
     */
    protected Iterator<K> newKeyIterator() {
        return new MapNodeIterator<K, K>(tableToWalk(), node -> node.key);
    }

    /**
     * Returns an iterator over the values, in no particular order, with the guarantees and the limits of
     * {@link #newKeyIterator()}: weakly consistent, across a resize without repeats or gaps, and without
     * {@code remove()}. A binding writes through {@link #putEntry(Object, Object, boolean)}.
     */
    protected Iterator<V> newValueIterator() {
        return new MapNodeIterator<K, V>(tableToWalk(), node -> MapNodes.valueOf(node));
    }

    /**
     * Returns an iterator over the entries, in no particular order, with the guarantees and the limits of
     * {@link #newKeyIterator()}. Each entry is an immutable snapshot of the key and the value read when the iterator
     * returned it: a later write to the map does not change it and its {@code setValue} throws
     * {@code UnsupportedOperationException}. A binding that offers a writable entry wraps this one and writes through
     * {@link #putEntry(Object, Object, boolean)}.
     */
    protected Iterator<Map.Entry<K, V>> newEntryIterator() {
        return new MapNodeIterator<K, Map.Entry<K, V>>(tableToWalk(), node -> {
            final V value = MapNodes.valueOf(node);
            return Map.entry(node.key, value);
        });
    }

    /**
     * Removes every entry the predicate accepts; returns whether any was removed. The traversal is weakly consistent,
     * as the iterators are: an entry removed or replaced concurrently may or may not be seen, and the predicate is
     * called at most once per entry seen, outside any bucket lock. The removal is conditional on the value the
     * predicate saw, exactly as {@link #removeEntry(Object, Object)} would remove it, so an entry another thread
     * changed in the meantime stays.
     */
    protected boolean removeEntriesIf(BiPredicate<? super K, ? super V> filter) {
        Objects.requireNonNull(filter, "filter");
        boolean removed = false;
        final Traverser traverser = newTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            final K key = node.key;
            final V value = MapNodes.valueOf(node);
            if (filter.test(key, value) && replaceNode(key, null, value) != null) {
                removed = true;
            }
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
        return removed;
    }

    /**
     * Replaces the value of every entry by the result of the function applied to its key and value. The function runs
     * outside any bucket lock; the new value is entered through the conditional replacement, and if another thread
     * changed the value meanwhile the function is applied again to the fresh value, so it may run more than once for a
     * contended key.
     */
    protected void replaceAllEntries(BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function, "function");
        final Traverser traverser = newTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            replaceValueOf(node, function);
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
    }

    private void replaceValueOf(KeyedNode<K> node, BiFunction<? super K, ? super V, ? extends V> function) {
        final K key = node.key;
        V oldValue = MapNodes.valueOf(node);
        while (true) {
            final V newValue = function.apply(key, oldValue);
            Objects.requireNonNull(newValue, "the function returned null");
            // loop exit: the replacement applied to exactly the value the function was computed from; otherwise
            // recompute from the current value
            if (replaceNode(key, newValue, oldValue) != null) {
                return;
            }
            oldValue = findEntryValue(key);
            if (oldValue == null) {
                return; // the mapping is gone
            }
        }
    }

    /**
     * Returns the hash code of the map: the sum, over its entries, of {@code key.hashCode() ^ value.hashCode()}, which
     * is what a {@code Map} with the same entries returns.
     */
    protected int entriesHashCode() {
        int hash = 0;
        final Traverser traverser = newTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            hash += node.hashCode();
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
        return hash;
    }

    /**
     * Returns the entries as {@code {key=value, key=value}}, in no particular order, as a {@code Map} does.
     */
    protected String entriesToString() {
        final StringBuilder text = new StringBuilder();
        text.append('{');
        final Traverser traverser = newTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            text.append(node.key == this ? "(this Map)" : node.key);
            text.append('=');
            // a local of the value type: inline, the generic valueOf would be inferred as String from the other operand
            final V value = MapNodes.valueOf(node);
            text.append(value == this ? "(this Map)" : value);
            node = KeyedNodes.boundaryOrNull(traverser.advance());
            if (node != null) {
                text.append(',').append(' ');
            }
        }
        return text.append('}').toString();
    }
}
