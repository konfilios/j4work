package org.j4work.collections.chm.generic.map;

import org.j4work.collections.chm.TablePolicy;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * A {@link java.util.concurrent.ConcurrentMap} with the algorithm of {@code java.util.concurrent.ConcurrentHashMap}
 * that does not cache its views: {@link #keySet()}, {@link #values()} and {@link #entrySet()} build a new view object
 * on every call, so the map object has no field for them and is smaller than a map that caches them, the JDK's
 * included, by the three references. Everything else, the table, the lookups, the updates, the bulk operations and the
 * weakly consistent iterators, is that algorithm, written once in {@code AbstractJavaUtilConcurrentHashMap}, and has
 * the same cost.
 *
 * <p><b>The contract that differs.</b> Two calls of a view method return different view objects, and what they
 * compare as depends on the view. {@link #keySet()} and {@link #entrySet()} return sets, which are equal to each other
 * by the {@link Set} contract: {@code map.keySet().equals(map.keySet())} is true and
 * {@code map.keySet() == map.keySet()} is false, as {@link #keySet(Object)} already is for every map.
 * {@link #values()} returns a {@link Collection}, which has no {@code equals} of its own, so two values views are
 * distinct objects and not equal either. A view holds nothing of its own, so a view that is kept sees every later
 * change of the map, and a view made after a change sees it too. Code that compares views with {@code ==}, or keeps
 * one in an identity-keyed structure, has to use {@code java.util.concurrent.ConcurrentHashMap}.
 *
 * <p><b>When to use it.</b> For a program that holds a very large number of small maps (see {@link TablePolicy#SMALL}),
 * where the three references per map are a measurable share of what a map costs and views are asked for rarely or to
 * iterate once: each view call then costs one short-lived allocation instead of three fields for ever. A program that
 * asks for the same view in a hot loop takes the view once, and a program that needs the same view object on every
 * call uses {@code java.util.concurrent.ConcurrentHashMap}.
 *
 * <p><b>How it works.</b> This class is the map layer of {@code ConcurrentHashTable}: the table, the bucket
 * locking, the resize and the element count are the table's; the layer adds the value that each node carries
 * ({@code MapNode}) and every operation that reads or writes a value. A lookup reads the bucket with acquire
 * semantics and walks the chain without locking; an update either compare-and-sets into an empty bucket or locks
 * the bucket's first node and re-checks that it is still first.
 *
 * <p><b>Trade-offs.</b> Those of {@code ConcurrentHashTable}, plus:
 * <ul>
 *   <li><b>Read path:</b> lock-free; one acquire read of the table and of the bucket, then a walk of the chain
 *       (or a tree search) and one volatile read of the value. Never blocks, never retries.</li>
 *   <li><b>Write path:</b> a compare-and-set into an empty bucket, otherwise a lock on the bucket's first node, so
 *       writers to the same bucket serialize (a slow {@code equals} or compute function stalls them), while
 *       writers to different buckets do not interact.</li>
 *   <li><b>Memory:</b> a 32-byte node per mapping plus the table; the same as the JDK's
 *       {@code ConcurrentHashMap}, less 8 bytes per map and less the three references of the views that this map does
 *       not cache; one small view object of garbage per view call, and the views of two calls are different objects
 *       (see above), each a live view of the map; padded counter cells exist only under contention.</li>
 *   <li><b>Ordering:</b> an update bears a happens-before relation with any retrieval that reports the updated
 *       value; the table and node links are published with release stores or CAS and read with acquire or
 *       volatile reads.</li>
 *   <li><b>Iteration consistency:</b> iterators, spliterators, enumerations and bulk operations are weakly
 *       consistent: they reflect the map at some point at or after their creation, never throw
 *       {@code ConcurrentModificationException}, and visit each mapping at most once.</li>
 *   <li><b>size():</b> an estimate under concurrency: the base counter plus the sum of the counter cells, read without
 *       a snapshot.</li>
 *   <li><b>Resize behaviour:</b> cooperative and incremental: a resize never blocks readers, writers to buckets
 *       not yet moved proceed, writers to a moved bucket help finish it and retry.</li>
 * </ul>
 *
 * <p><b>Invariants.</b> Those of {@code ConcurrentHashTable}, plus:
 * <ul>
 *   <li>The key and the value of a mapping are never null.</li>
 *   <li>A normal node of this map is a {@code MapNode} in a chain or a {@code MapTreeNode} in a tree bucket.</li>
 *   <li>The class declares no instance field.</li>
 * </ul>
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
public class ViewlessConcurrentHashMap<K, V> extends AbstractJavaUtilConcurrentHashMap<K, V> {

    private static final long serialVersionUID = 7249069246763182397L;

    // ---- construction ----

    /**
     * Creates a new, empty map with the default initial table length (16), allocated on first insertion.
     */
    public ViewlessConcurrentHashMap() {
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
    public ViewlessConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates a new map with the same mappings as the given map. The constructor calls the overridable
     * {@code putAll}, which a subclass must take into account.
     *
     * @param mappings the map
     */
    public ViewlessConcurrentHashMap(Map<? extends K, ? extends V> mappings) {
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
    public ViewlessConcurrentHashMap(int initialCapacity, float loadFactor) {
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
    public ViewlessConcurrentHashMap(int initialCapacity, float loadFactor, int concurrencyLevel) {
        super(initialCapacity, loadFactor, concurrencyLevel);
    }

    /**
     * Creates a new, empty map with the initial table length of the given table policy, allocated on first
     * insertion.
     *
     * @param policy the variation points of the table, such as the growth load factor and the tree thresholds
     */
    public ViewlessConcurrentHashMap(TablePolicy policy) {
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
    public ViewlessConcurrentHashMap(int initialCapacity, float loadFactor, int concurrencyLevel, TablePolicy policy) {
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
    public ViewlessConcurrentHashMap(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    // ---- key sets ----

    /**
     * Creates a new {@link Set} backed by a {@code ViewlessConcurrentHashMap} from the given type to
     * {@code Boolean.TRUE}: the map behind it holds no field for views, which saves the three references, and the
     * contract is the same otherwise.
     *
     * @param <K> the element type of the returned set
     * @return the new set
     */
    public static <K> ConcurrentHashMapKeySetView<K, Boolean> newKeySet() {
        return new ConcurrentHashMapKeySetView<>(new ViewlessConcurrentHashMap<>(), Boolean.TRUE);
    }

    /**
     * Creates a new {@link Set} backed by a {@code ViewlessConcurrentHashMap} from the given type to
     * {@code Boolean.TRUE}: the map behind it holds no field for views, which saves the three references, and the
     * contract is the same otherwise.
     *
     * @param initialCapacity The implementation performs internal sizing to accommodate this many elements.
     * @param <K> the element type of the returned set
     * @return the new set
     * @throws IllegalArgumentException if the initial capacity of elements is negative
     */
    public static <K> ConcurrentHashMapKeySetView<K, Boolean> newKeySet(int initialCapacity) {
        return new ConcurrentHashMapKeySetView<>(new ViewlessConcurrentHashMap<>(initialCapacity), Boolean.TRUE);
    }

    // ---- views ----

    /**
     * Returns a new {@link Set} view of the keys contained in this map, on every call: equal to the views of the
     * earlier calls, not the same object. See {@link AbstractJavaUtilConcurrentHashMap#keySet()} for what the view
     * supports.
     *
     * @return the set view
     */
    @Override
    public ConcurrentHashMapKeySetView<K, V> keySet() {
        return newKeySetView();
    }

    /**
     * Returns a new {@link Collection} view of the values contained in this map, on every call: not the same object as
     * the views of the earlier calls, and not equal to them either. See
     * {@link AbstractJavaUtilConcurrentHashMap#values()} for what the view supports.
     *
     * @return the collection view
     */
    @Override
    public Collection<V> values() {
        return newValuesView();
    }

    /**
     * Returns a new {@link Set} view of the mappings contained in this map, on every call: equal to the views of the
     * earlier calls, not the same object. See {@link AbstractJavaUtilConcurrentHashMap#entrySet()} for what the view
     * supports.
     *
     * @return the set view
     */
    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        return newEntrySetView();
    }

    /**
     * Replaces this map in a stream by a proxy that writes its table policy and then its mappings, and brings back a
     * {@code ViewlessConcurrentHashMap}.
     */
    private Object writeReplace() {
        return new ConcurrentHashMapSerialForm<>(this);
    }
}
