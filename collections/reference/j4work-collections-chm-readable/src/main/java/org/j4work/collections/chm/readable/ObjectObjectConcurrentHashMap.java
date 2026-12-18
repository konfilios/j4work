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

package org.j4work.collections.chm.readable;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.map.AbstractJavaUtilConcurrentHashMap;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;
import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * A readable equivalent of {@link java.util.concurrent.ConcurrentHashMap}. It behaves as that class does and offers
 * nothing that class does not: it is here to be read, to be tested against the original and to be measured against it.
 * For work, use the JDK's class, or {@link ViewlessConcurrentHashMap} where its smaller footprint matters.
 *
 * <p>A hash table supporting full concurrency of retrievals and
 * high expected concurrency for updates. This class obeys the
 * same functional specification as {@link java.util.Hashtable}, and
 * includes versions of methods corresponding to each method of
 * {@code Hashtable}. However, even though all operations are
 * thread-safe, retrieval operations do <em>not</em> entail locking,
 * and there is <em>not</em> any support for locking the entire table
 * in a way that prevents all access.  This class is fully
 * interoperable with {@code Hashtable} in programs that rely on its
 * thread safety but not on its synchronization details.
 *
 * <p>Retrieval operations (including {@code get}) generally do not
 * block, so may overlap with update operations (including {@code put}
 * and {@code remove}). Retrievals reflect the results of the most
 * recently <em>completed</em> update operations holding upon their
 * onset. (More formally, an update operation for a given key bears a
 * <em>happens-before</em> relation with any (non-null) retrieval for
 * that key reporting the updated value.)  For aggregate operations
 * such as {@code putAll} and {@code clear}, concurrent retrievals may
 * reflect insertion or removal of only some entries.  Similarly,
 * Iterators, Spliterators and Enumerations return elements reflecting the
 * state of the hash table at some point at or since the creation of the
 * iterator/enumeration.  They do <em>not</em> throw {@link
 * java.util.ConcurrentModificationException ConcurrentModificationException}.
 * However, iterators are designed to be used by only one thread at a time.
 * Bear in mind that the results of aggregate status methods including
 * {@code size}, {@code isEmpty}, and {@code containsValue} are typically
 * useful only when a map is not undergoing concurrent updates in other threads.
 * Otherwise the results of these methods reflect transient states
 * that may be adequate for monitoring or estimation purposes, but not
 * for program control.
 *
 * <p>The table is dynamically expanded when there are too many
 * collisions (i.e., keys that have distinct hash codes but fall into
 * the same slot modulo the table size), with the expected average
 * effect of maintaining roughly two bins per mapping (corresponding
 * to a 0.75 load factor threshold for resizing). There may be much
 * variance around this average as mappings are added and removed, but
 * overall, this maintains a commonly accepted time/space tradeoff for
 * hash tables.  However, resizing this or any other kind of hash
 * table may be a relatively slow operation. When possible, it is a
 * good idea to provide a size estimate as an optional {@code
 * initialCapacity} constructor argument. An additional optional
 * {@code loadFactor} constructor argument provides a further means of
 * customizing initial table capacity by specifying the table density
 * to be used in calculating the amount of space to allocate for the
 * given number of elements.  Also, for compatibility with previous
 * versions of this class, constructors may optionally specify an
 * expected {@code concurrencyLevel} as an additional hint for
 * internal sizing.  Note that using many keys with exactly the same
 * {@code hashCode()} is a sure way to slow down performance of any
 * hash table. To ameliorate impact, when keys are {@link Comparable},
 * this class may use comparison order among keys to help break ties.
 *
 * <p>The constructors that take a {@link TablePolicy} change the settings this paragraph describes: the load factor at
 * which the table doubles, the chain length at which a bucket becomes a tree, the length of the first table and
 * whether a cleared table shrinks.
 * The other constructors use {@link TablePolicy#DEFAULT}, which is the behaviour described here. The policy is part of
 * the serialized form: a map that is deserialized has the policy it was written with.
 *
 * <p>A {@link Set} projection of an ObjectObjectConcurrentHashMap may be created
 * (using {@link #newKeySet()} or {@link #newKeySet(int)}), or viewed
 * (using {@link #keySet(Object)} when only keys are of interest, and the
 * mapped values are (perhaps transiently) not used or all take the
 * same mapping value.
 *
 * <p>An ObjectObjectConcurrentHashMap can be used as a scalable frequency map (a
 * form of histogram or multiset) by using {@link
 * java.util.concurrent.atomic.LongAdder} values and initializing via
 * {@link #computeIfAbsent computeIfAbsent}. For example, to add a count
 * to an {@code ObjectObjectConcurrentHashMap<String,LongAdder> freqs}, you can use
 * {@code freqs.computeIfAbsent(key, k -> new LongAdder()).increment();}
 *
 * <p>This class and its views and iterators implement all of the
 * <em>optional</em> methods of the {@link Map} and {@link Iterator}
 * interfaces.
 *
 * <p>Like {@link Hashtable} but unlike {@link HashMap}, this class
 * does <em>not</em> allow {@code null} to be used as a key or value.
 *
 * <p>ConcurrentHashMaps support a set of sequential and parallel bulk
 * operations that, unlike most {@link Stream} methods, are designed
 * to be safely, and often sensibly, applied even with maps that are
 * being concurrently updated by other threads; for example, when
 * computing a snapshot summary of the values in a shared registry.
 * There are three kinds of operation, each with four forms, accepting
 * functions with keys, values, entries, and (key, value) pairs as
 * arguments and/or return values. Because the elements of a
 * ObjectObjectConcurrentHashMap are not ordered in any particular way, and may be
 * processed in different orders in different parallel executions, the
 * correctness of supplied functions should not depend on any
 * ordering, or on any other objects or values that may transiently
 * change while computation is in progress; and except for forEach
 * actions, should ideally be side-effect-free. Bulk operations on
 * {@link Map.Entry} objects do not support method {@code setValue}.
 *
 * <ul>
 * <li>forEach: Performs a given action on each element.
 * A variant form applies a given transformation on each element
 * before performing the action.
 *
 * <li>search: Returns the first available non-null result of
 * applying a given function on each element; skipping further
 * search when a result is found.
 *
 * <li>reduce: Accumulates each element.  The supplied reduction
 * function cannot rely on ordering (more formally, it should be
 * both associative and commutative).  There are five variants:
 *
 * <ul>
 *
 * <li>Plain reductions. (There is not a form of this method for
 * (key, value) function arguments since there is no corresponding
 * return type.)
 *
 * <li>Mapped reductions that accumulate the results of a given
 * function applied to each element.
 *
 * <li>Reductions to scalar doubles, longs, and ints, using a
 * given basis value.
 *
 * </ul>
 * </ul>
 *
 * <p>These bulk operations accept a {@code parallelismThreshold}
 * argument. Methods proceed sequentially if the current map size is
 * estimated to be less than the given threshold. Using a value of
 * {@code Long.MAX_VALUE} suppresses all parallelism.  Using a value
 * of {@code 1} results in maximal parallelism by partitioning into
 * enough subtasks to fully utilize the {@link
 * ForkJoinPool#commonPool()} that is used for all parallel
 * computations. Normally, you would initially choose one of these
 * extreme values, and then measure performance of using in-between
 * values that trade off overhead versus throughput.
 *
 * <p>The concurrency properties of bulk operations follow
 * from those of ObjectObjectConcurrentHashMap: Any non-null result returned
 * from {@code get(key)} and related access methods bears a
 * happens-before relation with the associated insertion or
 * update.  The result of any bulk operation reflects the
 * composition of these per-element relations (but is not
 * necessarily atomic with respect to the map as a whole unless it
 * is somehow known to be quiescent).  Conversely, because keys
 * and values in the map are never null, null serves as a reliable
 * atomic indicator of the current lack of any result.  To
 * maintain this property, null serves as an implicit basis for
 * all non-scalar reduction operations. For the double, long, and
 * int versions, the basis should be one that, when combined with
 * any other value, returns that other value (more formally, it
 * should be the identity element for the reduction). Most common
 * reductions have these properties; for example, computing a sum
 * with basis 0 or a minimum with basis MAX_VALUE.
 *
 * <p>Search and transformation functions provided as arguments
 * should similarly return null to indicate the lack of any result
 * (in which case it is not used). In the case of mapped
 * reductions, this also enables transformations to serve as
 * filters, returning null (or, in the case of primitive
 * specializations, the identity basis) if the element should not
 * be combined. You can create compound transformations and
 * filterings by composing them yourself under this "null means
 * there is nothing there now" rule before using them in search or
 * reduce operations.
 *
 * <p>Methods accepting and/or returning Entry arguments maintain
 * key-value associations. They may be useful for example when
 * finding the key for the greatest value. Note that "plain" Entry
 * arguments can be supplied using {@code new
 * AbstractMap.SimpleEntry(k,v)}.
 *
 * <p>Bulk operations may complete abruptly, throwing an
 * exception encountered in the application of a supplied
 * function. Bear in mind when handling such exceptions that other
 * concurrently executing functions could also have thrown
 * exceptions, or would have done so if the first exception had
 * not occurred.
 *
 * <p>Speedups for parallel compared to sequential forms are common
 * but not guaranteed.  Parallel operations involving brief functions
 * on small maps may execute more slowly than sequential forms if the
 * underlying work to parallelize the computation is more expensive
 * than the computation itself.  Similarly, parallelization may not
 * lead to much actual parallelism if all processors are busy
 * performing unrelated tasks.
 *
 * <p>All arguments to all task methods must be non-null.
 *
 * <p>This class caches its views: {@link #keySet()}, {@link #values()} and {@link #entrySet()} each create their
 * view on first use and return the same object afterwards, which costs one reference field per view in every map.
 * The java.util layer, everything else, is {@code AbstractJavaUtilConcurrentHashMap}. Its sibling
 * {@link ViewlessConcurrentHashMap} builds a view on every call instead, and so is smaller by those references.
 *
 * <p>This class is a member of the
 * <a href="{@docRoot}/java.base/java/util/package-summary.html#CollectionsFramework">
 * Java Collections Framework</a>.
 *
 * <p><b>How it works.</b> This class is the map layer of {@code ConcurrentHashTable}: the table, the bucket
 * locking, the resize and the element count are the table's; the layer adds the value that each node carries
 * ({@code MapNode}) and every operation that reads or writes a value. A lookup reads the bucket with acquire
 * semantics and walks the chain without locking; an update either compare-and-sets into an empty bucket or locks
 * the bucket's first node and re-checks that it is still first. The long design essay of the JDK source is kept in
 * {@code upstream/ConcurrentHashMap.java} of the {@code j4work-collections-chm-reference} module.
 *
 * <p><b>Difference from the JDK class.</b> This class does not extend {@link java.util.AbstractMap}: it extends
 * {@code ConcurrentHashTable} (through two abstract classes), whose seven fields live in the map object itself, so
 * that the table machinery is shared with the set layer without an extra object or an indirection on {@code get}.
 * {@code AbstractMap}
 * contributed nothing here (every method it offers is overridden), and dropping it saves its two unused reference
 * fields: an empty map is 8 bytes smaller than the JDK's. Code that tests {@code instanceof AbstractMap} sees a
 * difference; code that uses the {@link Map} and {@link ConcurrentMap} interfaces does not.
 *
 * <p><b>Trade-offs.</b> Those of {@link ViewlessConcurrentHashMap}, plus:
 * <ul>
 *   <li><b>Memory:</b> the three references to the cached views ({@code keySet}, {@code values}, {@code entrySet}) that
 *       a {@code ViewlessConcurrentHashMap} does not have; no garbage per view call.</li>
 * </ul>
 *
 * <p><b>Invariants.</b> Those of {@link ViewlessConcurrentHashMap}, plus: {@link #keySet()}, {@link #values()} and
 * {@link #entrySet()} return the same view object on every call, whose {@code getMap()} is this map.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. The copy constructor calls the overridable
 * {@code putAll}, as the JDK's does, so an override runs before the fields of the subclass are initialised. This class
 * is serialized through a proxy that brings back this class, and the proxy is not inherited: a subclass that is to be
 * serializable declares its own serial form, otherwise writing it throws {@code NotSerializableException}.
 *
 * @param <K> the type of keys maintained by this map
 * @param <V> the type of mapped values
 */
public class ObjectObjectConcurrentHashMap<K, V> extends AbstractJavaUtilConcurrentHashMap<K, V> {

    private static final long serialVersionUID = 7249069246763182397L;

    @Nullable
    private transient ConcurrentHashMapKeySetView<K, V> keySet;
    @Nullable
    private transient Collection<V> values;
    @Nullable
    private transient Set<Map.Entry<K, V>> entrySet;

    // ---- construction ----

    /**
     * Creates a new, empty map with the default initial table length (16), allocated on first insertion.
     */
    public ObjectObjectConcurrentHashMap() {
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
    public ObjectObjectConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates a new map with the same mappings as the given map. The constructor calls the overridable
     * {@code putAll}, which a subclass must take into account.
     *
     * @param mappings the map
     */
    public ObjectObjectConcurrentHashMap(Map<? extends K, ? extends V> mappings) {
        super(mappings);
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
    public ObjectObjectConcurrentHashMap(int initialCapacity, float loadFactor) {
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
    public ObjectObjectConcurrentHashMap(int initialCapacity, float loadFactor, int concurrencyLevel) {
        super(initialCapacity, loadFactor, concurrencyLevel);
    }

    /**
     * Creates a new, empty map with the initial table length of the given table policy, allocated on first
     * insertion.
     *
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     */
    public ObjectObjectConcurrentHashMap(TablePolicy policy) {
        super(policy);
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
    public ObjectObjectConcurrentHashMap(
            int initialCapacity, float loadFactor, int concurrencyLevel, TablePolicy policy) {
        super(initialCapacity, loadFactor, concurrencyLevel, policy);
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
    public ObjectObjectConcurrentHashMap(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    // ---- views ----

    @Override
    public ConcurrentHashMapKeySetView<K, V> keySet() {
        ConcurrentHashMapKeySetView<K, V> view = keySet;
        if (view == null) {
            view = newKeySetView();
            keySet = view;
        }
        return view;
    }

    @Override
    public Collection<V> values() {
        Collection<V> view = values;
        if (view == null) {
            view = newValuesView();
            values = view;
        }
        return view;
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        Set<Map.Entry<K, V>> view = entrySet;
        if (view == null) {
            view = newEntrySetView();
            entrySet = view;
        }
        return view;
    }

    /**
     * Creates a new {@link Set} backed by an ObjectObjectConcurrentHashMap
     * from the given type to {@code Boolean.TRUE}.
     *
     * @param <K> the element type of the returned set
     * @return the new set
     */
    public static <K> ConcurrentHashMapKeySetView<K, Boolean> newKeySet() {
        return new ObjectObjectConcurrentHashMap<K, Boolean>().keySet(Boolean.TRUE);
    }

    /**
     * Creates a new {@link Set} backed by an ObjectObjectConcurrentHashMap
     * from the given type to {@code Boolean.TRUE}.
     *
     * @param initialCapacity The implementation performs internal
     * sizing to accommodate this many elements.
     * @param <K> the element type of the returned set
     * @return the new set
     * @throws IllegalArgumentException if the initial capacity of
     * elements is negative
     */
    public static <K> ConcurrentHashMapKeySetView<K, Boolean> newKeySet(int initialCapacity) {
        return new ObjectObjectConcurrentHashMap<K, Boolean>(initialCapacity).keySet(Boolean.TRUE);
    }

    /**
     * Replaces this map in a stream by a proxy that writes its table policy and then its mappings. The policy is a
     * final field that a constructor sets, so the map itself could not read it back; the proxy builds the map with it.
     */
    private Object writeReplace() {
        return new ObjectObjectConcurrentHashMapSerialForm<>(this);
    }

    /**
     * Gives the serial form access to the protected writeMappings of the base.
     */
    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        writeMappings(stream);
    }

    /**
     * Gives the serial form access to the protected readMappings of the base.
     */
    void readSerialForm(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        readMappings(stream);
    }
}
