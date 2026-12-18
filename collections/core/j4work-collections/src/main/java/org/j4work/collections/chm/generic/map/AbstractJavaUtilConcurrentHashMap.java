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

import static org.j4work.collections.chm.generic.map.MapNodes.boundary;
import static org.j4work.collections.chm.internal.bin.NodeHash.spreadHash;
import static org.j4work.collections.chm.internal.bin.NodeHash.tableIndex;
import static org.j4work.collections.chm.internal.bin.TableAccess.newTable;
import static org.j4work.collections.chm.internal.bin.TableAccess.nodeAt;
import static org.j4work.collections.chm.internal.bin.TableAccess.setNodeAt;

import org.j4work.collections.chm.internal.table.ConcurrentHashTable;
import org.j4work.collections.chm.internal.table.ElementNode;
import org.j4work.collections.chm.internal.table.HashNode;
import org.j4work.collections.chm.internal.table.KeyedNode;
import org.j4work.collections.chm.internal.bin.KeyedNodes;
import org.j4work.collections.chm.internal.bin.TreeBin;
import org.j4work.collections.chm.internal.collection.KeySpliterator;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.Traverser;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.DoubleBinaryOperator;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.Predicate;
import java.util.function.ToDoubleBiFunction;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntBiFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongBiFunction;
import java.util.function.ToLongFunction;
import org.jspecify.annotations.Nullable;

/**
 * The java.util layer: the {@code Map} surface, the views, the bulk operations and the serial form that the
 * java.util concurrent hash maps of this library, {@link ViewlessConcurrentHashMap} among them, share, over the base
 * {@code AbstractConcurrentHashMap}. It is everything of a java.util concurrent hash map except how the views are
 * held, so a subclass differs only in what {@link #keySet()}, {@link #values()} and {@link #entrySet()} do. A subclass
 * has to provide exactly those three methods, each returning a view of the map, which it builds with {@link
 * #newKeySetView()}, {@link #newValuesView()} and {@link #newEntrySetView()}: whether a method returns one view object
 * for ever or a new one per call is the subclass's decision, and the only one it has to make. A subclass is not
 * replaced in a stream by this class, and this class refuses to be written or read directly, so a subclass that is to
 * be {@code Serializable} brings its own serial form; one that does not fails at write time with a {@code
 * NotSerializableException}. The pattern: a private {@code writeReplace} returns a proxy of the subclass's own; the
 * proxy writes {@link #policy()} with {@code writeObject} and then the mappings through {@link #writeMappings}; its
 * {@code readResolve} builds the subclass with the policy that it read and fills it with {@link #readMappings}. Because
 * the proxy is another class, the subclass gives it access to the two protected methods through methods of its own
 * package.
 *
 * <p>The behaviour, the bulk operations and the table are those described on {@link ViewlessConcurrentHashMap}; the
 * class is not a type to program against: declare a variable as {@link ConcurrentMap} or as a concrete map.
 *
 * <p><b>How it works.</b> Each {@code Map} method applies the null rules of {@code java.util} and calls one protected
 * operation of {@code AbstractConcurrentHashMap}, which holds the table logic: the table, the bucket locking, the
 * resize and the element count are those of {@code ConcurrentHashTable}, and the base adds the value that each node
 * carries ({@code MapNode}) and every operation that reads or writes a value. The fields of the map are the table's
 * seven; neither the base nor this layer adds one, so a sibling decides by its own fields what a map costs per
 * instance.
 *
 * <p><b>Trade-offs.</b> Those of {@link ViewlessConcurrentHashMap}. The layer itself costs nothing: it holds no
 * field.
 *
 * <p><b>Invariants.</b> Those of {@link ViewlessConcurrentHashMap}, plus: the three view methods return views whose
 * {@code getMap()} is this map.
 *
 * <p>This class is public so that the collections of this library, which live in several packages and modules, can
 * extend it. A subclass, also one in another module, adds the methods of one more interface by calling the protected
 * operations below. Subclassing it is allowed and is at the subclasser's own risk: its protected members and its
 * behaviour under overriding are outside the stability promise. The table this class is built on is a class of a
 * package that the module does not export; the members inherited from it are not part of the published API, and a
 * subclass that uses them may break in any release.
 *
 * @param <K> the type of keys maintained by this map
 * @param <V> the type of mapped values
 */
public abstract class AbstractJavaUtilConcurrentHashMap<K, V> extends AbstractConcurrentHashMap<K, V>
        implements ConcurrentMap<K, V>, Serializable {

    private static final long serialVersionUID = 7249069246763182397L;

    /**
     * The first bucket: where a bulk operation's root task starts.
     */
    private static final int FIRST_BUCKET = 0;

    /**
     * The range limit passed to a root task, which ignores it and covers the whole table.
     */
    private static final int ROOT_RANGE_LIMIT = 0;

    /**
     * Bulk operations split into this many times the parallelism, to even out uneven subtasks.
     */
    private static final int BATCH_SLACK = 4;


    // ---- construction ----

    /**
     * Creates a new, empty map with the default initial table length (16), allocated on first insertion.
     */
    protected AbstractJavaUtilConcurrentHashMap() {
    }

    /**
     * Creates a new, empty map with an initial table size
     * accommodating the specified number of elements without the need
     * to dynamically resize.
     *
     * @param initialCapacity The implementation performs internal
     * sizing to accommodate this many elements.
     * @throws IllegalArgumentException if the initial capacity of
     * elements is negative
     */
    protected AbstractJavaUtilConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates a new map with the same mappings as the given map.
     *
     * @param mappings the map
     */
    protected AbstractJavaUtilConcurrentHashMap(Map<? extends K, ? extends V> mappings) {
        startWithDefaultTableSize();
        putAll(mappings);
    }

    /**
     * Creates a new, empty map with an initial table size based on
     * the given number of elements ({@code initialCapacity}) and
     * initial table density ({@code loadFactor}).
     *
     * @param initialCapacity the initial capacity. The implementation
     * performs internal sizing to accommodate this many elements,
     * given the specified load factor.
     * @param loadFactor the load factor (table density) for
     * establishing the initial table size
     * @throws IllegalArgumentException if the initial capacity of
     * elements is negative or the load factor is nonpositive
     */
    protected AbstractJavaUtilConcurrentHashMap(int initialCapacity, float loadFactor) {
        this(initialCapacity, loadFactor, 1);
    }

    /**
     * Creates a new, empty map with an initial table size based on
     * the given number of elements ({@code initialCapacity}), initial
     * table density ({@code loadFactor}), and number of concurrently
     * updating threads ({@code concurrencyLevel}).
     *
     * @param initialCapacity the initial capacity. The implementation
     * performs internal sizing to accommodate this many elements,
     * given the specified load factor.
     * @param loadFactor the load factor (table density) for
     * establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently
     * updating threads. The implementation may use this value as
     * a sizing hint.
     * @throws IllegalArgumentException if the initial capacity is
     * negative or the load factor or concurrencyLevel are
     * nonpositive
     */
    protected AbstractJavaUtilConcurrentHashMap(int initialCapacity, float loadFactor, int concurrencyLevel) {
        super(initialCapacity, loadFactor, concurrencyLevel);
    }

    /**
     * Creates a new, empty map with the initial table length of the given table policy, allocated on first
     * insertion.
     *
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     */
    protected AbstractJavaUtilConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates a new, empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy. The first table is sized for the capacity at the growth load factor of the policy, so the
     * entries fit before the table first doubles.
     *
     * @param initialCapacity the number of entries to accommodate
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     * @throws IllegalArgumentException if the initial capacity is negative
     * @throws NullPointerException if the policy is null
     */
    protected AbstractJavaUtilConcurrentHashMap(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    /**
     * Creates a new, empty map with an initial table size based on the given number of elements
     * ({@code initialCapacity}), initial table density ({@code loadFactor}), and number of concurrently updating
     * threads ({@code concurrencyLevel}), that decides by the given table policy. The {@code loadFactor} keeps its JDK
     * meaning, it sizes the first table; the load factor at which the table doubles is the growth load factor of the
     * policy.
     *
     * @param initialCapacity the initial capacity, which the implementation sizes the first table for, given the
     * specified load factor
     * @param loadFactor the load factor (table density) for establishing the initial table size
     * @param concurrencyLevel the estimated number of concurrently updating threads, a sizing hint
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     * @throws IllegalArgumentException if the initial capacity is negative or the load factor or concurrencyLevel are
     * nonpositive
     */
    protected AbstractJavaUtilConcurrentHashMap(int initialCapacity, float loadFactor, int concurrencyLevel,
            TablePolicy policy) {
        super(initialCapacity, loadFactor, concurrencyLevel, policy);
    }

    /**
     * Returns the variation points this table was built with.
     */
    public TablePolicy policy() {
        return policy;
    }

    // ---- size ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return entryCount();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return hasNoEntries();
    }

    /**
     * Returns the number of mappings. This method should be used
     * instead of {@link #size} because a map of this class may
     * contain more mappings than can be represented as an int. The
     * value returned is an estimate; the actual count may differ if
     * there are concurrent insertions or removals.
     *
     * @return the number of mappings
     */
    public long mappingCount() {
        return longEntryCount();
    }

    // ---- lookups ----

    /**
     * Returns the value to which the specified key is mapped,
     * or {@code null} if this map contains no mapping for the key.
     *
     * <p>More formally, if this map contains a mapping from a key
     * {@code k} to a value {@code v} such that {@code key.equals(k)},
     * then this method returns {@code v}; otherwise it returns
     * {@code null}.  (There can be at most one such mapping.)
     *
     * @throws NullPointerException if the specified key is null
     */
    @Override
    @Nullable
    public V get(Object key) {
        return findEntryValue(key);
    }

    /**
     * Tests if the specified object is a key in this table.
     *
     * @param  key possible key
     * @return {@code true} if and only if the specified object
     *         is a key in this table, as determined by the
     *         {@code equals} method; {@code false} otherwise
     * @throws NullPointerException if the specified key is null
     */
    @Override
    public boolean containsKey(Object key) {
        return containsEntry(key);
    }

    /**
     * Returns {@code true} if this map maps one or more keys to the
     * specified value. Note: This method may require a full traversal
     * of the map, and is much slower than method {@code containsKey}.
     *
     * @param value value whose presence in this map is to be tested
     * @return {@code true} if this map maps one or more keys to the
     *         specified value
     * @throws NullPointerException if the specified value is null
     */
    @Override
    public boolean containsValue(Object value) {
        return containsEntryValue(value);
    }

    /**
     * Tests if some key maps into the specified value in this table.
     *
     * <p>Note that this method is identical in functionality to
     * {@link #containsValue(Object)}, and exists solely to ensure
     * full compatibility with class {@link java.util.Hashtable},
     * which supported this method prior to introduction of the
     * Java Collections Framework.
     *
     * @param  value a value to search for
     * @return {@code true} if and only if some key maps to the
     *         {@code value} argument in this table as
     *         determined by the {@code equals} method;
     *         {@code false} otherwise
     * @throws NullPointerException if the specified value is null
     */
    public boolean contains(Object value) {
        return containsValue(value);
    }

    /**
     * Returns the value to which the specified key is mapped, or the
     * given default value if this map contains no mapping for the
     * key.
     *
     * @param key the key whose associated value is to be returned
     * @param defaultValue the value to return if this map contains
     * no mapping for the given key
     * @return the mapping for the key, if present; else the default value, which may be {@code null}
     * @throws NullPointerException if the specified key is null
     */
    @Override
    @Nullable
    public V getOrDefault(Object key, @Nullable V defaultValue) {
        return findEntryValue(key, defaultValue);
    }

    // ---- put ----

    /**
     * Maps the specified key to the specified value in this table.
     * Neither the key nor the value can be null.
     *
     * <p>The value can be retrieved by calling the {@code get} method
     * with a key that is equal to the original key.
     *
     * @param key key with which the specified value is to be associated
     * @param value value to be associated with the specified key
     * @return the previous value associated with {@code key}, or
     *         {@code null} if there was no mapping for {@code key}
     * @throws NullPointerException if the specified key or value is null
     */
    @Override
    @Nullable
    public V put(K key, V value) {
        return putEntry(key, value, false);
    }

    @Override
    @Nullable
    public V putIfAbsent(K key, V value) {
        return putEntry(key, value, true);
    }

    /**
     * Copies all of the mappings from the specified map to this one.
     * These mappings replace any mappings that this map had for any of the
     * keys currently in the specified map.
     *
     * @param mappings mappings to be stored in this map
     */
    @Override
    public void putAll(Map<? extends K, ? extends V> mappings) {
        tryPresize(mappings.size());
        for (final Map.Entry<? extends K, ? extends V> mapping : mappings.entrySet()) {
            putEntry(mapping.getKey(), mapping.getValue(), false);
        }
    }

    // ---- remove and replace ----

    /**
     * Removes the key (and its corresponding value) from this map.
     * This method does nothing if the key is not in the map.
     *
     * @param  key the key that needs to be removed
     * @return the previous value associated with {@code key}, or
     *         {@code null} if there was no mapping for {@code key}
     * @throws NullPointerException if the specified key is null
     */
    @Override
    @Nullable
    public V remove(Object key) {
        return removeEntry(key);
    }

    @Override
    public boolean remove(Object key, Object value) {
        Objects.requireNonNull(key, "key");
        return value != null && removeEntry(key, value) != null;
    }

    @Override
    public boolean replace(K key, V oldValue, V newValue) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(oldValue, "oldValue");
        Objects.requireNonNull(newValue, "newValue");
        return replaceEntry(key, oldValue, newValue) != null;
    }

    @Override
    @Nullable
    public V replace(K key, V value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        return replaceEntry(key, value);
    }

    // ---- compute family ----

    /**
     * If the specified key is not already associated with a value,
     * attempts to compute its value using the given mapping function
     * and enters it into this map unless {@code null}.  The entire
     * method invocation is performed atomically.  The supplied
     * function is invoked exactly once per invocation of this method
     * if the key is absent, else not at all.  Some attempted update
     * operations on this map by other threads may be blocked while
     * computation is in progress, so the computation should be short
     * and simple.
     *
     * <p>The mapping function must not modify this map during computation.
     *
     * @param key key with which the specified value is to be associated
     * @param mappingFunction the function to compute a value
     * @return the current (existing or computed) value associated with
     *         the specified key, or null if the computed value is null
     * @throws NullPointerException if the specified key or mappingFunction
     *         is null
     * @throws IllegalStateException if the computation detectably
     *         attempts a recursive update to this map that would
     *         otherwise never complete
     * @throws RuntimeException or Error if the mappingFunction does so,
     *         in which case the mapping is left unestablished
     */
    @Override
    @Nullable
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        return computeEntryIfAbsent(key, mappingFunction);
    }

    /**
     * If the value for the specified key is present, attempts to
     * compute a new mapping given the key and its current mapped
     * value.  The entire method invocation is performed atomically.
     * The supplied function is invoked exactly once per invocation of
     * this method if the key is present, else not at all.  Some
     * attempted update operations on this map by other threads may be
     * blocked while computation is in progress, so the computation
     * should be short and simple.
     *
     * <p>If the remapping function returns {@code null}, the mapping is removed.
     *
     * <p>The remapping function must not modify this map during computation.
     *
     * @param key key with which a value may be associated
     * @param remappingFunction the function to compute a value
     * @return the new value associated with the specified key, or null if none
     * @throws NullPointerException if the specified key or remappingFunction
     *         is null
     * @throws IllegalStateException if the computation detectably
     *         attempts a recursive update to this map that would
     *         otherwise never complete
     * @throws RuntimeException or Error if the remappingFunction does so,
     *         in which case the mapping is unchanged
     */
    @Override
    @Nullable
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return computeEntryIfPresent(key, remappingFunction);
    }

    /**
     * Attempts to compute a mapping for the specified key and its
     * current mapped value (or {@code null} if there is no current
     * mapping). The entire method invocation is performed atomically.
     * The supplied function is invoked exactly once per invocation of
     * this method.  Some attempted update operations on this map by
     * other threads may be blocked while computation is in progress,
     * so the computation should be short and simple.
     *
     * <p>If the remapping function returns {@code null}, the mapping is removed (or remains absent if it was absent).
     *
     * <p>The remapping function must not modify this map during computation.
     *
     * @param key key with which the specified value is to be associated
     * @param remappingFunction the function to compute a value
     * @return the new value associated with the specified key, or null if none
     * @throws NullPointerException if the specified key or remappingFunction
     *         is null
     * @throws IllegalStateException if the computation detectably
     *         attempts a recursive update to this map that would
     *         otherwise never complete
     * @throws RuntimeException or Error if the remappingFunction does so,
     *         in which case the mapping is unchanged
     */
    @Override
    @Nullable
    public V compute(K key, BiFunction<? super K, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return computeEntry(key, remappingFunction);
    }

    /**
     * If the specified key is not already associated with a
     * (non-null) value, associates it with the given value.
     * Otherwise, replaces the value with the results of the given
     * remapping function, or removes if {@code null}. The entire
     * method invocation is performed atomically.  Some attempted
     * update operations on this map by other threads may be blocked
     * while computation is in progress, so the computation should be
     * short and simple, and must not attempt to update any other
     * mappings of this Map.
     *
     * @param key key with which the specified value is to be associated
     * @param value the value to use if absent
     * @param remappingFunction the function to recompute a value if present
     * @return the new value associated with the specified key, or null if none
     * @throws NullPointerException if the specified key or the
     *         remappingFunction is null
     * @throws RuntimeException or Error if the remappingFunction does so,
     *         in which case the mapping is unchanged
     */
    @Override
    @Nullable
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return mergeEntry(key, value, remappingFunction);
    }

    // ---- bulk helpers over the whole map ----

    @Override
    public void forEach(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action, "action");
        forEachEntry(action);
    }

    @Override
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function, "function");
        replaceAllEntries(function);
    }

    /**
     * Removes every entry the predicate accepts; returns whether any was removed. It is the loop of
     * {@link #removeEntriesIf}, with one entry object made per mapping visited.
     */
    final boolean removeEntryIf(Predicate<? super Entry<K, V>> function) {
        Objects.requireNonNull(function, "function");
        return removeEntriesIf((key, value) -> function.test(new AbstractMap.SimpleImmutableEntry<>(key, value)));
    }

    /**
     * Removes every mapping whose value the predicate accepts; returns whether any was removed.
     */
    final boolean removeValueIf(Predicate<? super V> function) {
        Objects.requireNonNull(function, "function");
        return removeEntriesIf((key, value) -> function.test(value));
    }

    // ---- clear ----

    /**
     * Removes all of the mappings from this map.
     */
    @Override
    public void clear() {
        clearEntries();
    }

    // ---- views, iterators, traversers ----

    /**
     * Returns a {@link Set} view of the keys contained in this map.
     * The set is backed by the map, so changes to the map are
     * reflected in the set, and vice-versa. The set supports element
     * removal, which removes the corresponding mapping from this map,
     * via the {@code Iterator.remove}, {@code Set.remove},
     * {@code removeAll}, {@code retainAll}, and {@code clear}
     * operations.  It does not support the {@code add} or
     * {@code addAll} operations.
     *
     * <p>The view's iterators and spliterators are
     * <a href="package-summary.html#Weakly"><i>weakly consistent</i></a>.
     *
     * <p>The view's {@code spliterator} reports {@link Spliterator#CONCURRENT},
     * {@link Spliterator#DISTINCT}, and {@link Spliterator#NONNULL}.
     *
     * @return the set view
     */
    @Override
    public abstract ConcurrentHashMapKeySetView<K, V> keySet();

    /**
     * Returns a {@link Collection} view of the values contained in this map.
     * The collection is backed by the map, so changes to the map are
     * reflected in the collection, and vice-versa.  The collection
     * supports element removal, which removes the corresponding
     * mapping from this map, via the {@code Iterator.remove},
     * {@code Collection.remove}, {@code removeAll},
     * {@code retainAll}, and {@code clear} operations.  It does not
     * support the {@code add} or {@code addAll} operations.
     *
     * <p>The view's iterators and spliterators are
     * <a href="package-summary.html#Weakly"><i>weakly consistent</i></a>.
     *
     * <p>The view's {@code spliterator} reports {@link Spliterator#CONCURRENT}
     * and {@link Spliterator#NONNULL}.
     *
     * @return the collection view
     */
    @Override
    public abstract Collection<V> values();

    /**
     * Returns a {@link Set} view of the mappings contained in this map.
     * The set is backed by the map, so changes to the map are
     * reflected in the set, and vice-versa.  The set supports element
     * removal, which removes the corresponding mapping from the map,
     * via the {@code Iterator.remove}, {@code Set.remove},
     * {@code removeAll}, {@code retainAll}, and {@code clear}
     * operations.
     *
     * <p>The view's iterators and spliterators are
     * <a href="package-summary.html#Weakly"><i>weakly consistent</i></a>.
     *
     * <p>The view's {@code spliterator} reports {@link Spliterator#CONCURRENT},
     * {@link Spliterator#DISTINCT}, and {@link Spliterator#NONNULL}.
     *
     * @return the set view
     */
    @Override
    public abstract Set<Map.Entry<K, V>> entrySet();

    /**
     * Returns an enumeration of the keys in this table.
     *
     * @return an enumeration of the keys in this table
     * @see #keySet()
     */
    public Enumeration<K> keys() {
        return newJavaUtilKeyIterator();
    }

    /**
     * Returns an enumeration of the values in this table.
     *
     * @return an enumeration of the values in this table
     * @see #values()
     */
    public Enumeration<V> elements() {
        return newJavaUtilValueIterator();
    }

    /**
     * Returns a {@link Set} view of the keys in this map, using the
     * given common mapped value for any additions (i.e., {@link
     * Collection#add} and {@link Collection#addAll(Collection)}).
     * This is of course only appropriate if it is acceptable to use
     * the same value for all additions from this view.
     *
     * @param mappedValue the mapped value to use for any additions
     * @return the set view
     * @throws NullPointerException if the mappedValue is null
     */
    public ConcurrentHashMapKeySetView<K, V> keySet(V mappedValue) {
        Objects.requireNonNull(mappedValue, "mappedValue");
        return new ConcurrentHashMapKeySetView<>(this, mappedValue);
    }

    /**
     * Returns a new live view of the keys of this map: the same view that {@link #keySet()} of this library's maps
     * return. A subclass calls it from its implementation of {@link #keySet()} and may cache the result;
     * {@link ViewlessConcurrentHashMap} does not.
     *
     * @return a new view of this map
     */
    protected ConcurrentHashMapKeySetView<K, V> newKeySetView() {
        return new ConcurrentHashMapKeySetView<>(this, null);
    }

    /**
     * Returns a new live view of the values of this map: the same view that {@link #values()} of this library's maps
     * return. A subclass calls it from its implementation of {@link #values()} and may cache the result;
     * {@link ViewlessConcurrentHashMap} does not.
     *
     * @return a new view of this map
     */
    protected Collection<V> newValuesView() {
        return new ValuesView<>(this);
    }

    /**
     * Returns a new live view of the mappings of this map: the same view that {@link #entrySet()} of this library's
     * maps return. A subclass calls it from its implementation of {@link #entrySet()} and may cache the result;
     * {@link ViewlessConcurrentHashMap} does not.
     *
     * @return a new view of this map
     */
    protected Set<Map.Entry<K, V>> newEntrySetView() {
        return new EntrySetView<>(this);
    }

    /**
     * Returns the current table, or the table with no buckets, for the views, which are not subclasses of the table
     * and so cannot read the protected field.
     */
    @Nullable
    final HashNode[] currentTable() {
        return tableToWalk();
    }

    /**
     * Returns a traverser over the whole current table for the views, which cannot call the protected method.
     */
    final Traverser newViewTraverser() {
        return newTraverser();
    }

    final KeyIterator<K, V> newJavaUtilKeyIterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        final int tableLength = walkedTable.length;
        return new KeyIterator<>(walkedTable, tableLength, 0, tableLength, this);
    }

    final ValueIterator<K, V> newJavaUtilValueIterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        final int tableLength = walkedTable.length;
        return new ValueIterator<>(walkedTable, tableLength, 0, tableLength, this);
    }

    final EntryIterator<K, V> newJavaUtilEntryIterator() {
        @Nullable final HashNode[] walkedTable = tableToWalk();
        final int tableLength = walkedTable.length;
        return new EntryIterator<>(walkedTable, tableLength, 0, tableLength, this);
    }

    final KeySpliterator<K> newKeySpliterator() {
        final long estimate = mappingCount();
        @Nullable final HashNode[] walkedTable = tableToWalk();
        final int tableLength = walkedTable.length;
        return new KeySpliterator<>(walkedTable, tableLength, 0, tableLength, estimate);
    }

    final ValueSpliterator<K, V> newValueSpliterator() {
        final long estimate = mappingCount();
        @Nullable final HashNode[] walkedTable = tableToWalk();
        final int tableLength = walkedTable.length;
        return new ValueSpliterator<>(walkedTable, tableLength, 0, tableLength, estimate);
    }

    final EntrySpliterator<K, V> newEntrySpliterator() {
        final long estimate = mappingCount();
        @Nullable final HashNode[] walkedTable = tableToWalk();
        final int tableLength = walkedTable.length;
        return new EntrySpliterator<>(walkedTable, tableLength, 0, tableLength, estimate, this);
    }

    // ---- Object methods ----

    /**
     * Returns the hash code value for this {@link Map}, i.e.,
     * the sum of, for each key-value pair in the map,
     * {@code key.hashCode() ^ value.hashCode()}.
     *
     * @return the hash code value for this map
     */
    @Override
    public int hashCode() {
        return entriesHashCode();
    }

    /**
     * Returns a string representation of this map.  The string
     * representation consists of a list of key-value mappings (in no
     * particular order) enclosed in braces ("{@code {}}").  Adjacent
     * mappings are separated by the characters {@code ", "} (comma
     * and space).  Each key-value mapping is rendered as the key
     * followed by an equals sign ("{@code =}") followed by the
     * associated value.
     *
     * @return a string representation of this map
     */
    @Override
    public String toString() {
        return entriesToString();
    }

    /**
     * Compares the specified object with this map for equality.
     * Returns {@code true} if the given object is a map with the same
     * mappings as this map.  This operation may return misleading
     * results if either map is concurrently modified during execution
     * of this method.
     *
     * @param other object to be compared for equality with this map
     * @return {@code true} if the specified object is equal to this map
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof Map<?, ?> that)) {
            return false;
        }
        return isSubmapOf(that) && containsAllMappingsOf(that);
    }

    /**
     * Returns whether every mapping of this map is also in {@code that}.
     */
    private boolean isSubmapOf(Map<?, ?> that) {
        final Traverser traverser = newTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            final Object thatValue = that.get(node.key);
            if (thatValue == null || !Objects.equals(thatValue, MapNodes.valueOf(node))) {
                return false;
            }
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
        return true;
    }

    /**
     * Returns whether every mapping of {@code that} is also in this map.
     */
    private boolean containsAllMappingsOf(Map<?, ?> that) {
        for (final Map.Entry<?, ?> mapping : that.entrySet()) {
            final Object key = mapping.getKey();
            final Object value = mapping.getValue();
            if (key == null || value == null) {
                return false;
            }
            final Object ours = get(key);
            if (ours == null || !Objects.equals(value, ours)) {
                return false;
            }
        }
        return true;
    }

    // ---- serialization ----

    /**
     * Refuses to write this class itself. The two published maps replace themselves by their serial form before
     * this method could be reached, and a subclass with a serial form of its own does the same through its own
     * {@code writeReplace}; it is reached only by a subclass that declares none, and that subclass fails at write time
     * with a {@code NotSerializableException} that names it.
     */
    private void writeObject(ObjectOutputStream stream) throws NotSerializableException {
        throw new NotSerializableException(getClass().getName());
    }

    /**
     * Refuses a stream that holds this class itself: a map is read only through its serial form, and each of
     * the two shipped maps replaces itself by one when it is written. A subclass that is not replaced has to bring its
     * own serial form.
     */
    private void readObject(ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("a map is read through its serial form");
    }

    /**
     * Writes the number of mappings (never negative, and only a hint: the map may change while it is written), then
     * the key and the value of each mapping, and a null pair that ends the list.
     * It is the serial form of this library's maps: the proxy of a subclass writes the table policy first and calls
     * this method after it, and {@link #readMappings} reads what this method wrote.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be written
     */
    protected void writeMappings(ObjectOutputStream stream) throws IOException {
        stream.writeLong(longEntryCount());
        final Traverser traverser = newTraverser();
        KeyedNode<K> node = KeyedNodes.boundaryOrNull(traverser.advance());
        while (node != null) {
            stream.writeObject(node.key);
            stream.writeObject(MapNodes.valueOf(node));
            node = KeyedNodes.boundaryOrNull(traverser.advance());
        }
        stream.writeObject(null);
        stream.writeObject(null);
    }

    /**
     * Reads what {@link #writeMappings} wrote into this map. The map must be newly built, with the table policy that
     * the proxy read, and empty; it must not yet be visible to another thread, and this method is called once. It is
     * the serial form of this library's maps.
     *
     * @param stream the stream of the proxy of the subclass
     * @throws IOException if the stream cannot be read or holds a negative size
     * @throws ClassNotFoundException if the class of a key or a value cannot be found
     * @throws IllegalStateException if this map is not empty
     */
    protected void readMappings(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        final long present = sumCount();
        if (present != 0L) {
            throw new IllegalStateException(
                    "readMappings needs a newly built, empty map, but this map holds " + present + " mappings");
        }
        beginDetachedBuild(); // force exclusion for table construction
        final long serializedSize = stream.readLong();
        if (serializedSize < 0L) {
            throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
        }
        KeyedNode<K> pending = readNodes(stream);
        long size = 0L;
        for (KeyedNode<K> node = pending; node != null; node = node.nextKeyed()) {
            size++;
        }
        if (size == 0L) {
            abandonDetachedBuild();
            return;
        }
        @Nullable final HashNode[] built = newTable(detachedTableLengthFor(size));
        long added = 0L;
        while (pending != null) {
            final KeyedNode<K> following = pending.nextKeyed();
            added += placeDeserialized(built, pending);
            pending = following;
        }
        publishDetachedTable(built, added);
    }

    /**
     * Reads the key-value pairs up to the null terminator into a chain of nodes (in reverse order).
     */
    @Nullable
    private KeyedNode<K> readNodes(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        KeyedNode<K> pending = null;
        while (true) {
            // the stream was written by writeObject of this class, so keys and values are K and V
            @SuppressWarnings("unchecked") final K key = (K) stream.readObject();
            @SuppressWarnings("unchecked") final V value = (V) stream.readObject();
            // loop exit: writeObject ends the stream with a null key and value
            if (key == null || value == null) {
                return pending;
            }
            pending = new MapNode<>(spreadHash(key.hashCode()), key, value, pending);
        }
    }

    /**
     * Puts a deserialized node into a table that no other thread can see yet.
     *
     * @return 1 if a mapping was added, 0 if the key was already there
     */
    private long placeDeserialized(@Nullable HashNode[] built, KeyedNode<K> node) {
        // single-threaded: the table under construction is not visible to any other thread, so no lock or CAS is needed
        final int index = tableIndex(node.hash, built.length);
        final HashNode first = nodeAt(built, index);
        if (first == null) {
            node.next = null;
            setNodeAt(built, index, node);
            return 1L;
        }
        if (first instanceof TreeBin<?>) {
            final TreeBin<K> treeBin = MapNodes.treeBin(first);
            final V value = MapNodes.<K, V>boundary(node).value;
            return treeBin.putTreeVal(new MapTreeNode<>(node.hash, node.key, value)) == null ? 1L : 0L;
        }
        if (!(first instanceof ElementNode)) {
            throw new IllegalStateException(
                    "a table under construction holds only elements and tree bins, but a bucket held " + first);
        }
        final MapNode<K, V> head = MapNodes.boundary(first);
        int binLength = 0;
        for (MapNode<K, V> chained = head; chained != null; chained = MapNodes.boundaryOrNull(chained.next)) {
            if (chained.matches(node.hash, node.key)) {
                return 0L;
            }
            binLength++;
        }
        node.next = head;
        // the treeify threshold variation point, as finishInsertion obeys it for a live bucket
        setNodeAt(built, index, binLength >= policy.treeifyThreshold() ? TreeBin.treeifying(node) : node);
        return 1L;
    }

    // ---- bulk operations ----

    /**
     * Computes the initial batch value for bulk tasks. The returned value is approximately exp2 of the number
     * of times (minus one) to split a task by two before executing the leaf action. This value is faster to
     * compute and more convenient to use as a guide to splitting than is the depth, since it is used while
     * dividing by two anyway.
     */
    final int batchFor(long parallelismThreshold) {
        if (parallelismThreshold == Long.MAX_VALUE) {
            return 0;
        }
        final long size = sumCount();
        if (size <= 1L || size < parallelismThreshold) {
            return 0;
        }
        final int maxBatch = ForkJoinPool.getCommonPoolParallelism() * BATCH_SLACK;
        if (parallelismThreshold <= 0L) {
            return maxBatch;
        }
        final long batch = size / parallelismThreshold;
        return batch >= maxBatch ? maxBatch : (int) batch;
    }

    // ---- parallel bulk operations ----

    /**
     * Performs the given action for each (key, value).
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param action the action
     */
    public void forEach(long parallelismThreshold, BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action, "action");
        new ForEachMappingTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT, tableToWalk(),
                action).invoke();
    }

    /**
     * Performs the given action for each non-null transformation
     * of each (key, value).
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element, or null if there is no transformation (in
     * which case the action is not applied)
     * @param action the action
     * @param <U> the return type of the transformer
     */
    public <U> void forEach(long parallelismThreshold, BiFunction<? super K, ? super V, ? extends U> transformer,
            Consumer<? super U> action) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(action, "action");
        new ForEachTransformedMappingTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                transformer, action).invoke();
    }

    /**
     * Returns a non-null result from applying the given search
     * function on each (key, value), or null if none.  Upon
     * success, further element processing is suppressed and the
     * results of any other parallel invocations of the search
     * function are ignored.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param searchFunction a function returning a non-null
     * result on success, else null
     * @param <U> the return type of the search function
     * @return a non-null result from applying the given search
     * function on each (key, value), or null if none
     */
    public <U> U search(long parallelismThreshold, BiFunction<? super K, ? super V, ? extends U> searchFunction) {
        Objects.requireNonNull(searchFunction, "searchFunction");
        return new SearchMappingsTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                searchFunction, new AtomicReference<>()).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all (key, value) pairs using the given reducer to
     * combine values, or null if none.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element, or null if there is no transformation (in
     * which case it is not combined)
     * @param reducer a commutative associative combining function
     * @param <U> the return type of the transformer
     * @return the result of accumulating the given transformation
     * of all (key, value) pairs
     */
    public <U> U reduce(long parallelismThreshold, BiFunction<? super K, ? super V, ? extends U> transformer,
            BiFunction<? super U, ? super U, ? extends U> reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceMappingsTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all (key, value) pairs using the given reducer to
     * combine values, and the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all (key, value) pairs
     */
    public double reduceToDouble(long parallelismThreshold, ToDoubleBiFunction<? super K, ? super V> transformer,
            double basis, DoubleBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceMappingsToDoubleTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all (key, value) pairs using the given reducer to
     * combine values, and the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all (key, value) pairs
     */
    public long reduceToLong(long parallelismThreshold, ToLongBiFunction<? super K, ? super V> transformer,
            long basis, LongBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceMappingsToLongTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all (key, value) pairs using the given reducer to
     * combine values, and the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all (key, value) pairs
     */
    public int reduceToInt(long parallelismThreshold, ToIntBiFunction<? super K, ? super V> transformer, int basis,
            IntBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceMappingsToIntTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Performs the given action for each key.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param action the action
     */
    public void forEachKey(long parallelismThreshold, Consumer<? super K> action) {
        Objects.requireNonNull(action, "action");
        new ForEachKeyTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT, tableToWalk(),
                action).invoke();
    }

    /**
     * Performs the given action for each non-null transformation
     * of each key.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element, or null if there is no transformation (in
     * which case the action is not applied)
     * @param action the action
     * @param <U> the return type of the transformer
     */
    public <U> void forEachKey(long parallelismThreshold, Function<? super K, ? extends U> transformer,
            Consumer<? super U> action) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(action, "action");
        new ForEachTransformedKeyTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                transformer, action).invoke();
    }

    /**
     * Returns a non-null result from applying the given search
     * function on each key, or null if none. Upon success,
     * further element processing is suppressed and the results of
     * any other parallel invocations of the search function are
     * ignored.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param searchFunction a function returning a non-null
     * result on success, else null
     * @param <U> the return type of the search function
     * @return a non-null result from applying the given search
     * function on each key, or null if none
     */
    public <U> U searchKeys(long parallelismThreshold, Function<? super K, ? extends U> searchFunction) {
        Objects.requireNonNull(searchFunction, "searchFunction");
        return new SearchKeysTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT, tableToWalk(),
                searchFunction, new AtomicReference<>()).invoke();
    }

    /**
     * Returns the result of accumulating all keys using the given
     * reducer to combine values, or null if none.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param reducer a commutative associative combining function
     * @return the result of accumulating all keys using the given
     * reducer to combine values, or null if none
     */
    public K reduceKeys(long parallelismThreshold, BiFunction<? super K, ? super K, ? extends K> reducer) {
        Objects.requireNonNull(reducer, "reducer");
        return new ReduceKeysTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT, tableToWalk(),
                null, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all keys using the given reducer to combine values, or
     * null if none.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element, or null if there is no transformation (in
     * which case it is not combined)
     * @param reducer a commutative associative combining function
     * @param <U> the return type of the transformer
     * @return the result of accumulating the given transformation
     * of all keys
     */
    public <U> U reduceKeys(long parallelismThreshold, Function<? super K, ? extends U> transformer,
            BiFunction<? super U, ? super U, ? extends U> reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceKeysTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all keys using the given reducer to combine values, and
     * the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all keys
     */
    public double reduceKeysToDouble(long parallelismThreshold, ToDoubleFunction<? super K> transformer,
            double basis, DoubleBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceKeysToDoubleTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all keys using the given reducer to combine values, and
     * the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all keys
     */
    public long reduceKeysToLong(long parallelismThreshold, ToLongFunction<? super K> transformer, long basis,
            LongBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceKeysToLongTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all keys using the given reducer to combine values, and
     * the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all keys
     */
    public int reduceKeysToInt(long parallelismThreshold, ToIntFunction<? super K> transformer, int basis,
            IntBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceKeysToIntTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Performs the given action for each value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param action the action
     */
    public void forEachValue(long parallelismThreshold, Consumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        new ForEachValueTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT, tableToWalk(),
                action).invoke();
    }

    /**
     * Performs the given action for each non-null transformation
     * of each value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element, or null if there is no transformation (in
     * which case the action is not applied)
     * @param action the action
     * @param <U> the return type of the transformer
     */
    public <U> void forEachValue(long parallelismThreshold, Function<? super V, ? extends U> transformer,
            Consumer<? super U> action) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(action, "action");
        new ForEachTransformedValueTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                transformer, action).invoke();
    }

    /**
     * Returns a non-null result from applying the given search
     * function on each value, or null if none.  Upon success,
     * further element processing is suppressed and the results of
     * any other parallel invocations of the search function are
     * ignored.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param searchFunction a function returning a non-null
     * result on success, else null
     * @param <U> the return type of the search function
     * @return a non-null result from applying the given search
     * function on each value, or null if none
     */
    public <U> U searchValues(long parallelismThreshold, Function<? super V, ? extends U> searchFunction) {
        Objects.requireNonNull(searchFunction, "searchFunction");
        return new SearchValuesTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                searchFunction, new AtomicReference<>()).invoke();
    }

    /**
     * Returns the result of accumulating all values using the
     * given reducer to combine values, or null if none.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param reducer a commutative associative combining function
     * @return the result of accumulating all values
     */
    public V reduceValues(long parallelismThreshold, BiFunction<? super V, ? super V, ? extends V> reducer) {
        Objects.requireNonNull(reducer, "reducer");
        return new ReduceValuesTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all values using the given reducer to combine values, or
     * null if none.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element, or null if there is no transformation (in
     * which case it is not combined)
     * @param reducer a commutative associative combining function
     * @param <U> the return type of the transformer
     * @return the result of accumulating the given transformation
     * of all values
     */
    public <U> U reduceValues(long parallelismThreshold, Function<? super V, ? extends U> transformer,
            BiFunction<? super U, ? super U, ? extends U> reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceValuesTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all values using the given reducer to combine values,
     * and the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all values
     */
    public double reduceValuesToDouble(long parallelismThreshold, ToDoubleFunction<? super V> transformer,
            double basis, DoubleBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceValuesToDoubleTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all values using the given reducer to combine values,
     * and the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all values
     */
    public long reduceValuesToLong(long parallelismThreshold, ToLongFunction<? super V> transformer, long basis,
            LongBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceValuesToLongTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all values using the given reducer to combine values,
     * and the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all values
     */
    public int reduceValuesToInt(long parallelismThreshold, ToIntFunction<? super V> transformer, int basis,
            IntBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceValuesToIntTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Performs the given action for each entry.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param action the action
     */
    public void forEachEntry(long parallelismThreshold, Consumer<? super Map.Entry<K, V>> action) {
        Objects.requireNonNull(action, "action");
        new ForEachEntryTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT, tableToWalk(),
                action).invoke();
    }

    /**
     * Performs the given action for each non-null transformation
     * of each entry.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element, or null if there is no transformation (in
     * which case the action is not applied)
     * @param action the action
     * @param <U> the return type of the transformer
     */
    public <U> void forEachEntry(long parallelismThreshold, Function<Map.Entry<K, V>, ? extends U> transformer,
            Consumer<? super U> action) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(action, "action");
        new ForEachTransformedEntryTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                transformer, action).invoke();
    }

    /**
     * Returns a non-null result from applying the given search
     * function on each entry, or null if none.  Upon success,
     * further element processing is suppressed and the results of
     * any other parallel invocations of the search function are
     * ignored.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param searchFunction a function returning a non-null
     * result on success, else null
     * @param <U> the return type of the search function
     * @return a non-null result from applying the given search
     * function on each entry, or null if none
     */
    public <U> U searchEntries(long parallelismThreshold, Function<Map.Entry<K, V>, ? extends U> searchFunction) {
        Objects.requireNonNull(searchFunction, "searchFunction");
        return new SearchEntriesTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                searchFunction, new AtomicReference<>()).invoke();
    }

    /**
     * Returns the result of accumulating all entries using the
     * given reducer to combine values, or null if none.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param reducer a commutative associative combining function
     * @return the result of accumulating all entries
     */
    public Map.Entry<K, V> reduceEntries(long parallelismThreshold, BiFunction<Map.Entry<K, V>, Map.Entry<K, V>,
            ? extends Map.Entry<K, V>> reducer) {
        Objects.requireNonNull(reducer, "reducer");
        return new ReduceEntriesTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all entries using the given reducer to combine values,
     * or null if none.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element, or null if there is no transformation (in
     * which case it is not combined)
     * @param reducer a commutative associative combining function
     * @param <U> the return type of the transformer
     * @return the result of accumulating the given transformation
     * of all entries
     */
    public <U> U reduceEntries(long parallelismThreshold, Function<Map.Entry<K, V>, ? extends U> transformer,
            BiFunction<? super U, ? super U, ? extends U> reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceEntriesTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all entries using the given reducer to combine values,
     * and the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all entries
     */
    public double reduceEntriesToDouble(long parallelismThreshold, ToDoubleFunction<Map.Entry<K, V>> transformer,
            double basis, DoubleBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceEntriesToDoubleTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all entries using the given reducer to combine values,
     * and the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all entries
     */
    public long reduceEntriesToLong(long parallelismThreshold, ToLongFunction<Map.Entry<K, V>> transformer,
            long basis, LongBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceEntriesToLongTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

    /**
     * Returns the result of accumulating the given transformation
     * of all entries using the given reducer to combine values,
     * and the given basis as an identity value.
     *
     * @param parallelismThreshold the (estimated) number of elements
     * needed for this operation to be executed in parallel
     * @param transformer a function returning the transformation
     * for an element
     * @param basis the identity (initial default value) for the reduction
     * @param reducer a commutative associative combining function
     * @return the result of accumulating the given transformation
     * of all entries
     */
    public int reduceEntriesToInt(long parallelismThreshold, ToIntFunction<Map.Entry<K, V>> transformer, int basis,
            IntBinaryOperator reducer) {
        Objects.requireNonNull(transformer, "transformer");
        Objects.requireNonNull(reducer, "reducer");
        return new MapReduceEntriesToIntTask<>(null, batchFor(parallelismThreshold), FIRST_BUCKET, ROOT_RANGE_LIMIT,
                tableToWalk(),
                null, transformer, basis, reducer).invoke();
    }

}
