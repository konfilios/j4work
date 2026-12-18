package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.objects.AbstractObjectCollection;
import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.Object2ObjectFunction;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterators;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.map.AbstractConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash table from object keys to object values behind the fastutil interface
 * {@code Object2ObjectMap}: the class extends {@link AbstractConcurrentHashMap} and implements the interface, so it
 * holds no state of its own besides the default return value and wraps no other map. It offers the members of
 * fastutil's {@code Object2ObjectOpenHashMap} that its table can serve.
 *
 * <p><b>Null keys and null values.</b> As in {@code Object2ObjectOpenHashMap}, a key may be null and a value may be
 * null. The table of this library holds no null, so a null enters it as one marker object and every way out turns the
 * marker back into null. The marker never reaches a function of the caller, a result, an iterator, a stream, a view,
 * an entry or a serial form. As in fastutil, an entry whose value is null is present: it is found by
 * {@code containsKey}, {@code getOrDefault} returns its null and not the given default, and {@code putIfAbsent} and
 * {@code computeIfAbsent} with a fastutil function leave it as it is. Where fastutil's open hash map treats such an
 * entry as absent, so does this class: {@code computeIfPresent} neither calls its function for it nor changes it, and
 * {@code merge} replaces its null by the given value without calling its function.
 *
 * <p><b>Under concurrent writes.</b> Every method that fastutil builds from a lookup followed by a write is one atomic
 * operation of the base here: a read is one lock-free lookup, a write holds the lock of one bucket, and
 * {@code putIfAbsent} has exactly one winner per key. "Present" always means that the key is in the table, never that
 * its value differs from the default return value. The functions passed to {@code computeIfAbsent},
 * {@code computeIfPresent}, {@code compute} and {@code merge} run at most once, under the lock of the bucket, and must
 * be short and must not write this map. The methods that traverse the map ({@code containsValue}, {@code forEach},
 * {@code equals}, {@code hashCode}, {@code toString}, {@code clone} and the iterators of the views) are weakly
 * consistent: they reflect the map at some moment during the call and may or may not show a concurrent write, and an
 * iterator never throws {@code ConcurrentModificationException}. {@code size()} is an estimate while other threads
 * write. The whole-map methods, {@code putAll}, {@code clear}, {@code replaceAll} and the bulk methods of the views,
 * make one atomic call per entry and are not atomic as a whole.
 *
 * <p><b>The default return value.</b> As in fastutil, a lookup of a key that is not in the map returns the default
 * return value, which is null at creation and is set by {@code defaultReturnValue(value)}. It is a field of this map: a
 * copy made by {@code clone()} keeps it, a map read back from a stream has it, and a map built by a constructor that
 * takes another map has the initial one.
 *
 * <p><b>The functions of {@code java.util.Map}.</b> {@code computeIfAbsent(key, Function)} is the one that fastutil's
 * open hash map takes from {@code Map}: it asks {@code get(key)}, so a key that is absent while the default return
 * value is not null gives the default return value without calling the function, and an entry whose value is null is
 * treated as absent and is replaced by the function's result. It is atomic here all the same.
 *
 * <p><b>Equality.</b> The map equals any {@code Map} of the same size that holds every one of its entries, and its hash
 * code is the sum, over the entries, of the hash code of the key XOR the hash code of the value, a null counting as 0
 * and a key or a value that is the map itself as 0, as fastutil's open hash map has it. Its text is
 * {@code {key=>value, key=>value}}, the format of fastutil's maps, with {@code (this map)} for a key or a value that
 * is the map itself; the order of the entries is not defined.
 *
 * <p><b>Other differences from fastutil's open hash map.</b> {@code ensureCapacity(int)} is offered and does nothing,
 * as the table grows by itself. {@code trim()} and {@code trim(int)} are not offered, because the table has no
 * concurrent shrink, and the class does not implement fastutil's {@code Hash}, so its constants are not inherited; use
 * {@code Hash} itself. The load factor of the constructors that take one is the growth load factor of a table policy,
 * {@code TablePolicy.DEFAULT.withGrowthLoadFactor}, and has the range of that method, not the range of fastutil. The
 * order of the entries is that of this library's table. {@code clone()} returns a new map of this class with the same
 * policy, default return value and entries, made by one weakly consistent traversal and so not an atomic snapshot.
 * {@code keySet()}, {@code values()} and {@code object2ObjectEntrySet()} are live views, created on each call; the
 * iterators of the views remove the entry last returned, the {@code setValue} of an entry writes through to the map,
 * and the spliterators do not claim to know the size.
 *
 * <p><b>Serialization.</b> The map is {@code Serializable} through its own serial form, a proxy that writes the table
 * policy, the default return value and the entries; keys and values are written as objects, so they must be
 * serializable for the map to be. The serial form is not the one of fastutil's open hash map. It is not inherited: a
 * subclass that is to be serializable declares its own serial form, otherwise writing it throws
 * {@code NotSerializableException}.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise.
 *
 * <p>Kind: key and value class, written by hand. It depends on no primitive type.
 *
 * @param <K> the type of the keys; a key may be null
 * @param <V> the type of the values; a value may be null
 */
public class FastutilObject2ObjectConcurrentHashMap<K extends @Nullable Object, V extends @Nullable Object>
        extends AbstractConcurrentHashMap<Object, Object> implements Object2ObjectMap<K, V>, Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    /**
     * What a lookup of a key that is not in the map returns, in the stored form of the table (the marker of the module
     * for null, which is the initial value); read once per call. It is transient because the serial form of the map
     * writes it, as the value it stands for.
     */
    private transient volatile Object defaultReturnValue = StoredNull.stored(null);

    // ---- constructors ----

    /**
     * Creates an empty map with the default initial capacity.
     */
    public FastutilObject2ObjectConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     *
     * @throws IllegalArgumentException if the capacity is negative
     */
    public FastutilObject2ObjectConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    public FastutilObject2ObjectConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy.
     *
     * @throws IllegalArgumentException if the capacity is negative
     */
    public FastutilObject2ObjectConcurrentHashMap(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    /**
     * Creates an empty map that can take about {@code expected} entries without resizing and whose table grows by the
     * given load factor, as the table policy {@code TablePolicy.DEFAULT.withGrowthLoadFactor} does. The accepted range
     * of the factor is that of the policy and is not that of fastutil's maps; a factor outside it is rejected with the
     * message of the policy.
     *
     * @param expected the number of entries the map should take without resizing
     * @param loadFactor the load factor that governs the growth of the table
     * @throws IllegalArgumentException if the capacity is negative or the policy rejects the factor
     */
    public FastutilObject2ObjectConcurrentHashMap(int expected, float loadFactor) {
        this(expected, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a map with the entries of the given map and the given load factor, sized from its {@code size()}, as
     * {@link #FastutilObject2ObjectConcurrentHashMap(int, float)} takes the factor. The entries are put one by one in
     * the iteration order of the given map; if it changes meanwhile, the copy is weakly consistent with it.
     *
     * @param map the map whose entries are copied
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the map is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilObject2ObjectConcurrentHashMap(Map<? extends K, ? extends V> map, float loadFactor) {
        this(map, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a map with the entries of the given map and the default table policy, sized from its {@code size()}.
     *
     * @param map the map whose entries are copied
     * @throws NullPointerException if the map is null
     */
    public FastutilObject2ObjectConcurrentHashMap(Map<? extends K, ? extends V> map) {
        this(map, TablePolicy.DEFAULT);
    }

    /**
     * Creates a map with the entries of the given map and the given table policy, sized from its {@code size()}. The
     * default return value of the new map is the initial one, not that of the given map.
     *
     * @param map the map whose entries are copied
     * @param policy the table policy
     * @throws NullPointerException if the map or the policy is null
     */
    public FastutilObject2ObjectConcurrentHashMap(Map<? extends K, ? extends V> map, TablePolicy policy) {
        super(sizeOf(map), policy);
        putEntriesOf(map);
    }

    /**
     * Creates a map with the entries of the given fastutil map and the given load factor, sized from its
     * {@code size()}.
     *
     * @param map the map whose entries are copied
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the map is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilObject2ObjectConcurrentHashMap(Object2ObjectMap<K, V> map, float loadFactor) {
        this(map, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a map with the entries of the given fastutil map and the default table policy, sized from its
     * {@code size()}.
     *
     * @param map the map whose entries are copied
     * @throws NullPointerException if the map is null
     */
    public FastutilObject2ObjectConcurrentHashMap(Object2ObjectMap<K, V> map) {
        this(map, TablePolicy.DEFAULT);
    }

    /**
     * Creates a map with the entries of the given fastutil map and the given table policy, sized from its
     * {@code size()}. The default return value of the new map is the initial one, not that of the given map.
     *
     * @param map the map whose entries are copied
     * @param policy the table policy
     * @throws NullPointerException if the map or the policy is null
     */
    public FastutilObject2ObjectConcurrentHashMap(Object2ObjectMap<K, V> map, TablePolicy policy) {
        super(sizeOf(map), policy);
        for (final Object2ObjectMap.Entry<K, V> entry : Object2ObjectMaps.fastIterable(map)) {
            putEntry(StoredNull.stored(entry.getKey()), StoredNull.stored(entry.getValue()), false);
        }
    }

    /**
     * Creates a map with the entries of two parallel arrays and the given load factor; a key that is given twice
     * keeps the last value.
     *
     * @param keys the keys
     * @param values the values at the same positions
     * @param loadFactor the load factor that governs the growth of the table
     * @throws IllegalArgumentException if the arrays have different lengths or the policy rejects the factor
     * @throws NullPointerException if an array is null
     */
    public FastutilObject2ObjectConcurrentHashMap(K[] keys, V[] values, float loadFactor) {
        this(lengthOf(keys, values), TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
        putArrays(keys, values);
    }

    /**
     * Creates a map with the entries of two parallel arrays and the default table policy; a key that is given twice
     * keeps the last value.
     *
     * @param keys the keys
     * @param values the values at the same positions
     * @throws IllegalArgumentException if the arrays have different lengths
     * @throws NullPointerException if an array is null
     */
    public FastutilObject2ObjectConcurrentHashMap(K[] keys, V[] values) {
        this(lengthOf(keys, values), TablePolicy.DEFAULT);
        putArrays(keys, values);
    }

    private static int sizeOf(Map<?, ?> map) {
        if (map == null) {
            throw new NullPointerException("map must not be null");
        }
        return map.size();
    }

    private static int lengthOf(Object[] keys, Object[] values) {
        if (keys.length != values.length) {
            throw new IllegalArgumentException("The key array and the value array have different lengths ("
                    + keys.length + " and " + values.length + ")");
        }
        return keys.length;
    }

    private void putArrays(K[] keys, V[] values) {
        for (int index = 0; index < keys.length; index++) {
            putEntry(StoredNull.stored(keys[index]), StoredNull.stored(values[index]), false);
        }
    }

    private void putEntriesOf(Map<? extends K, ? extends V> map) {
        for (final Map.Entry<? extends K, ? extends V> entry : map.entrySet()) {
            putEntry(StoredNull.stored(entry.getKey()), StoredNull.stored(entry.getValue()), false);
        }
    }

    /**
     * Returns the variation points this table was built with. The adapter declares this method because the generic map
     * base declares no public accessor for them, as the bases of the other adapters do.
     */
    public TablePolicy policy() {
        return policy;
    }

    // ---- the stored forms ----

    /**
     * Returns the key that a stored form stands for: null for the marker, otherwise the stored object itself.
     */
    private K unmaskedKey(@Nullable Object stored) {
        return StoredNull.value(stored);
    }

    /**
     * Returns the value that a stored form stands for: null for the marker and for no entry, otherwise the stored
     * object itself.
     */
    private V unmaskedValue(@Nullable Object stored) {
        return StoredNull.value(stored);
    }

    /**
     * Returns whether the stored form is the marker of a null value.
     */
    private static boolean holdsNull(Object stored) {
        return StoredNull.value(stored) == null;
    }

    /**
     * Returns whether the stored form, which is null for an absent key, is a value that is not null.
     */
    private static boolean holdsValue(@Nullable Object stored) {
        return stored != null && !holdsNull(stored);
    }

    /**
     * Returns the value for a stored result of the base, or the default return value if there is none: that is the
     * result of a method of fastutil that answers with the default return value for an absent key.
     */
    private V resultOrDefault(@Nullable Object found) {
        return resultOrDefault(found, defaultReturnValue);
    }

    /**
     * Returns the value for a stored result of the base, or the value of {@code storedDefault}, a default return value
     * that the caller read once, if there is none.
     */
    private V resultOrDefault(@Nullable Object found, Object storedDefault) {
        return unmaskedValue(found == null ? storedDefault : found);
    }

    // ---- the default return value ----

    @Override
    public V defaultReturnValue() {
        return unmaskedValue(defaultReturnValue);
    }

    /**
     * Sets the value that a lookup of a key that is not in the map returns. It is not a stored value: no entry is made
     * or changed.
     */
    @Override
    public void defaultReturnValue(V value) {
        defaultReturnValue = StoredNull.stored(value);
    }

    // ---- reads ----

    /**
     * Returns the value of the key, or the default return value if the key is not in the map; one lock-free lookup.
     * The key may be null.
     */
    @Override
    public V get(@Nullable Object key) {
        return unmaskedValue(findEntryValue(StoredNull.stored(key), defaultReturnValue));
    }

    /**
     * Returns the value of the key, or {@code defaultValue} if the key is not in the map, however the value of a
     * present key compares to the default return value, and whether the value of a present key is null; one lock-free
     * lookup.
     */
    @Override
    public V getOrDefault(@Nullable Object key, V defaultValue) {
        return unmaskedValue(findEntryValue(StoredNull.stored(key), StoredNull.stored(defaultValue)));
    }

    @Override
    public boolean containsKey(@Nullable Object key) {
        return containsEntry(StoredNull.stored(key));
    }

    /**
     * Returns whether some key is mapped to a value equal to the given one, which may be null, by a scan of the whole
     * table; weakly consistent. The value is compared with {@code equals} as {@code Objects.equals(value, given)}, as
     * fastutil's open hash map does.
     */
    @Override
    public boolean containsValue(@Nullable Object value) {
        final Iterator<Object> values = newValueIterator();
        while (values.hasNext()) {
            if (Objects.equals(unmaskedValue(values.next()), value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the number of entries; an estimate while other threads write.
     */
    @Override
    public int size() {
        return entryCount();
    }

    @Override
    public boolean isEmpty() {
        return hasNoEntries();
    }

    /**
     * Gives every entry to the consumer, in no particular order, by one weakly consistent traversal; a null key or a
     * null value is given as null.
     *
     * @throws NullPointerException if the consumer is null
     */
    @Override
    public void forEach(BiConsumer<? super K, ? super V> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        forEachEntry((key, stored) -> consumer.accept(unmaskedKey(key), unmaskedValue(stored)));
    }

    // ---- writes, one atomic operation of the base each ----

    /**
     * Associates the value, which may be null, with the key, which may be null, and returns the value the key had, or
     * the default return value if it had none.
     */
    @Override
    public V put(K key, V value) {
        return resultOrDefault(putEntry(StoredNull.stored(key), StoredNull.stored(value), false));
    }

    /**
     * Associates the value with the key if the key is not in the map; returns the value the key had, or the default
     * return value if it had none. Atomic: of any number of threads that call it for one key, exactly one enters its
     * value. As in fastutil's open hash map, an entry whose value is null is present and is not replaced.
     */
    @Override
    public V putIfAbsent(K key, V value) {
        return resultOrDefault(putEntry(StoredNull.stored(key), StoredNull.stored(value), true));
    }

    /**
     * Puts every entry of the other map into this one; each put is atomic, the whole is not, and the other map is read
     * by its own traversal.
     */
    @Override
    public void putAll(Map<? extends K, ? extends V> map) {
        putEntriesOf(map);
    }

    /**
     * Removes the key and returns the value it had, or the default return value if it had none.
     */
    @Override
    public V remove(@Nullable Object key) {
        return resultOrDefault(removeEntry(StoredNull.stored(key)));
    }

    /**
     * Removes the key if it is mapped to a value equal to the given one, which may be null; returns whether it was
     * removed. Atomic.
     */
    @Override
    public boolean remove(@Nullable Object key, @Nullable Object value) {
        return removeEntry(StoredNull.stored(key), StoredNull.stored(value)) != null;
    }

    /**
     * Replaces the value of the key if it has one; returns the value it had, or the default return value if it had
     * none. Atomic.
     */
    @Override
    public V replace(K key, V value) {
        return resultOrDefault(replaceEntry(StoredNull.stored(key), StoredNull.stored(value)));
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is equal to {@code oldValue}, which may be null; returns
     * whether it was replaced. Atomic.
     */
    @Override
    public boolean replace(K key, V oldValue, V newValue) {
        return replaceEntry(StoredNull.stored(key), StoredNull.stored(oldValue), StoredNull.stored(newValue)) != null;
    }

    /**
     * Removes every entry; not atomic as a whole, so a concurrent reader sees some entries removed and some not.
     */
    @Override
    public void clear() {
        clearEntries();
    }

    /**
     * Replaces the value of every entry by the function's result, which may be null, as {@code Map.replaceAll} does for
     * fastutil's open hash map; each replacement is atomic, and the function may run more than once for a key that
     * another thread writes at the same time.
     *
     * @throws NullPointerException if the function is null
     */
    @Override
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function, "function");
        replaceAllEntries((key, stored) -> StoredNull.stored(function.apply(unmaskedKey(key), unmaskedValue(stored))));
    }

    // ---- the compute family ----

    /**
     * If the key is not in the map and the function has a value for it, enters that value, which may be null; returns
     * the value of the key afterwards, or the default return value if the key stays absent. As in fastutil's open hash
     * map, an entry whose value is null is present and the function is not called for it. The function runs at most
     * once, under the lock of the bucket, and must be short and must not write this map.
     *
     * @throws NullPointerException if the function is null
     */
    @Override
    public V computeIfAbsent(K key, Object2ObjectFunction<? super K, ? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        return resultOrDefault(
                computeEntryIfAbsent(StoredNull.stored(key), ignoredKey -> storedMappedBy(mappingFunction, key)));
    }

    /**
     * Returns the stored form of the function's value for the key, or null if the function has none for it, which is
     * what the base reads as "enter nothing".
     */
    @Nullable
    private Object storedMappedBy(Object2ObjectFunction<? super K, ? extends V> function, K key) {
        if (function.containsKey(key)) {
            return StoredNull.stored(function.get(key));
        }
        return null;
    }

    /**
     * As {@code Map.computeIfAbsent} does for fastutil's open hash map, which asks {@code get(key)}: if the key has a
     * value that is not null it is returned; if the key is absent and the default return value is not null, the
     * default return value is returned and the function is not called; otherwise, for an absent key or a key with a
     * null value, the function is called and its result entered unless it is null. Returns the value of the key
     * afterwards, or the default return value. The function runs at most once, under the lock of the bucket, and must
     * be short and must not write this map. The default return value is read once, before the call.
     *
     * @throws NullPointerException if the function is null
     */
    @Override
    public V computeIfAbsent(K key, Function<? super K, ? extends @Nullable V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        final Object storedDefault = defaultReturnValue;
        final Object result = computeEntry(StoredNull.stored(key),
                (ignoredKey, current) -> storedAfterComputeIfAbsent(key, current, storedDefault, mappingFunction));
        return resultOrDefault(result, storedDefault);
    }

    /**
     * The stored value that the key has after {@code computeIfAbsent(key, Function)}, null if it has none: the case
     * analysis of {@code Map.computeIfAbsent} on {@code get(key)}, which is the value of a present key and the default
     * return value for an absent one.
     */
    @Nullable
    private Object storedAfterComputeIfAbsent(K key, @Nullable Object current, Object storedDefault,
            Function<? super K, ? extends @Nullable V> mappingFunction) {
        if (holdsValue(current)) {
            return current;
        }
        if (current == null && holdsValue(storedDefault)) {
            return null;
        }
        final V mapped = mappingFunction.apply(key);
        return mapped == null ? current : mapped;
    }

    /**
     * If the key has a value that is not null, replaces it by the function's result, or removes the key if the result
     * is null; returns the new value, or the default return value if the key was absent, had a null value, or was
     * removed. As in fastutil's open hash map, an entry whose value is null is treated as absent and the function is
     * not called for it. The function runs at most once, under the lock of the bucket, and must be short and must not
     * write this map.
     *
     * @throws NullPointerException if the function is null
     */
    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        final Object result = computeEntryIfPresent(StoredNull.stored(key), (ignoredKey, current) -> holdsNull(current)
                ? current
                : remappingFunction.apply(key, unmaskedValue(current)));
        if (result == null || holdsNull(result)) {
            return defaultReturnValue();
        }
        return unmaskedValue(result);
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent or has a null
     * value; a null result removes the key or leaves it absent. Returns the new value, or the default return value if
     * the key has none afterwards. The function runs at most once, under the lock of the bucket, and must be short and
     * must not write this map.
     *
     * @throws NullPointerException if the function is null
     */
    @Override
    public V compute(K key, BiFunction<? super K, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return resultOrDefault(computeEntry(StoredNull.stored(key),
                (ignoredKey, current) -> remappingFunction.apply(key, unmaskedValue(current))));
    }

    /**
     * If the key has no value, or a null one, enters {@code value}; otherwise replaces its value by the function's
     * result applied to the old value and {@code value}, or removes the key if the result is null. Returns the new
     * value, or the default return value if the key was removed. As in fastutil's open hash map, an entry whose value
     * is null is treated as absent and the function is not called for it. The function runs at most once, under the
     * lock of the bucket, and must be short and must not write this map. The base is called through its general
     * operation, because its own merge would give the function the marker of a null value.
     *
     * @throws NullPointerException if the function or the value is null
     */
    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        Objects.requireNonNull(value, "value");
        return resultOrDefault(computeEntry(StoredNull.stored(key), (ignoredKey, current) -> holdsValue(current)
                ? remappingFunction.apply(unmaskedValue(current), value)
                : value));
    }

    // ---- other members of fastutil's open hash map ----

    /**
     * Does nothing: the table of this map grows by itself, so a capacity is only a hint, which this class ignores.
     */
    public void ensureCapacity(int capacity) {
        // the table grows by itself; there is nothing to prepare
    }

    /**
     * Returns a new map of this class with the policy, the default return value and the entries of this one, made by
     * one weakly consistent traversal, so not an atomic snapshot.
     */
    @Override
    public FastutilObject2ObjectConcurrentHashMap<K, V> clone() {
        final FastutilObject2ObjectConcurrentHashMap<K, V> copy =
                new FastutilObject2ObjectConcurrentHashMap<>(this, policy());
        copy.defaultReturnValue = defaultReturnValue;
        return copy;
    }

    // ---- views, live and created on each call ----

    @Override
    public ObjectSet<K> keySet() {
        return new KeySet();
    }

    @Override
    public ObjectCollection<V> values() {
        return new Values();
    }

    @Override
    public Object2ObjectMap.FastEntrySet<K, V> object2ObjectEntrySet() {
        return new EntrySet();
    }

    // ---- equals, hashCode, toString ----

    /**
     * Returns whether the other object is a {@code Map} of the same size that holds every entry of this map, as
     * fastutil's maps do; misleading if either map is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof Map<?, ?> that) || that.size() != size()) {
            return false;
        }
        for (final Map.Entry<?, ?> entry : that.entrySet()) {
            if (!holdsEntry(entry)) {
                return false;
            }
        }
        return true;
    }

    private boolean holdsEntry(Map.Entry<?, ?> entry) {
        final Object found = findEntryValue(StoredNull.stored(entry.getKey()));
        return found != null && Objects.equals(unmaskedValue(found), entry.getValue());
    }

    /**
     * Returns the sum, over the entries, of the hash code of the key XOR the hash code of the value, a null counting as
     * 0 and a key or a value that is this map as 0, as fastutil's open hash map does; one weakly consistent
     * traversal.
     */
    @Override
    public int hashCode() {
        int sum = 0;
        final Iterator<Map.Entry<Object, Object>> entries = newEntryIterator();
        while (entries.hasNext()) {
            final Map.Entry<Object, Object> entry = entries.next();
            sum += hashOfStored(entry.getKey()) ^ hashOfStored(entry.getValue());
        }
        return sum;
    }

    private int hashOfStored(Object stored) {
        return stored == this ? 0 : stored.hashCode();
    }

    /**
     * Returns {@code {key=>value, key=>value}}, the format of fastutil's maps, with {@code (this map)} for a key or a
     * value that is this map; the order of the entries is not defined.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final Iterator<Map.Entry<Object, Object>> entries = newEntryIterator();
        while (entries.hasNext()) {
            final Map.Entry<Object, Object> entry = entries.next();
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(textOfStored(entry.getKey())).append("=>").append(textOfStored(entry.getValue()));
        }
        return text.append('}').toString();
    }

    private String textOfStored(Object stored) {
        return stored == this ? "(this map)" : String.valueOf(unmaskedValue(stored));
    }

    // ---- serialization ----

    /**
     * Gives the serial form access to the table: writes the number of entries, then for each entry a true, the key and
     * the value as objects (null for a null key or a null value), and a false that ends the list. The base's own form
     * is not used, because the marker of a null is not serializable.
     */
    private void writeSerialForm(ObjectOutputStream stream) throws IOException {
        stream.writeLong(longEntryCount());
        final Iterator<Map.Entry<Object, Object>> entries = newEntryIterator();
        while (entries.hasNext()) {
            final Map.Entry<Object, Object> entry = entries.next();
            stream.writeBoolean(true);
            stream.writeObject(unmaskedKey(entry.getKey()));
            stream.writeObject(unmaskedValue(entry.getValue()));
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@link #writeSerialForm} wrote into this map, which the serial form has just built and no other thread
     * can see.
     */
    private void readSerialForm(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        final long serializedSize = stream.readLong();
        if (serializedSize < 0L) {
            throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
        }
        while (stream.readBoolean()) {
            final Object key = stream.readObject();
            putEntry(StoredNull.stored(key), StoredNull.stored(stream.readObject()), false);
        }
    }

    /**
     * Replaces this map in a stream by a proxy that writes its table policy, its default return value and its
     * entries. The policy is a final field that a constructor sets, so the map itself could not read it back; the
     * proxy builds the map with it.
     */
    private Object writeReplace() {
        return new SerialForm<>(this);
    }

    /**
     * Refuses to write this class itself: the published map replaces itself by its proxy before this method could be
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
        throw new InvalidObjectException("this map is read through its serial form");
    }

    // ---- the helpers of this map: iterators, entries, views and the serial form ----

    /**
     * The walk over the entries that the iterators of the values and of the entries are made of: it walks the weakly
     * consistent entry iterator of the table, whose entries are snapshots, and {@code remove()} removes the key of the
     * entry last returned, whatever its value is by then, in one atomic call, as the iterators of
     * {@code java.util.concurrent.ConcurrentHashMap} do: a key that another thread removed meanwhile is not an error,
     * and a value that another thread wrote meanwhile is removed with the key. It never throws
     * {@code ConcurrentModificationException}.
     */
    private abstract class SnapshotIterator<T extends @Nullable Object> implements ObjectIterator<T> {

        private final Iterator<Map.Entry<Object, Object>> entries = newEntryIterator();

        private Map.@Nullable Entry<Object, Object> last;

        /**
         * Returns what this iterator hands out for the snapshot, which holds the key and the value in the stored form
         * of the table.
         */
        abstract T project(Map.Entry<Object, Object> snapshot);

        @Override
        public boolean hasNext() {
            return entries.hasNext();
        }

        @Override
        public T next() {
            final Map.Entry<Object, Object> snapshot = entries.next();
            last = snapshot;
            return project(snapshot);
        }

        /**
         * Removes the key of the entry last returned by {@code next()}, whatever its value is by then, in one atomic
         * call; a value written through {@code setValue} of the entry, or by another thread, is removed with the key.
         *
         * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
         */
        @Override
        public void remove() {
            final Map.Entry<Object, Object> removable = last;
            if (removable == null) {
                throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
            }
            last = null;
            removeEntry(removable.getKey());
        }
    }

    /**
     * The iterator over the keys that {@code keySet()} returns: it walks the weakly consistent key iterator of the
     * table, and its {@code remove()} removes the entry of the key last returned, whatever its value is by then, in one
     * atomic call; it does nothing if another thread removed the entry first.
     */
    private class KeyIterator implements ObjectIterator<K> {

        private final Iterator<Object> keys = newKeyIterator();

        @Nullable
        private Object lastKey;

        @Override
        public boolean hasNext() {
            return keys.hasNext();
        }

        @Override
        public K next() {
            final Object stored = keys.next();
            lastKey = stored;
            return unmaskedKey(stored);
        }

        /**
         * Removes the entry of the key last returned by {@code next()}.
         *
         * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
         */
        @Override
        public void remove() {
            final Object removable = lastKey;
            if (removable == null) {
                throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
            }
            lastKey = null;
            removeEntry(removable);
        }
    }

    /**
     * The iterator over the values that {@code values()} returns; a null value is returned as null.
     */
    private class ValueIterator extends SnapshotIterator<V> {

        @Override
        V project(Map.Entry<Object, Object> snapshot) {
            return unmaskedValue(snapshot.getValue());
        }
    }

    /**
     * The iterator over the entries that the entry set returns: each {@code next()} returns a new entry that stays
     * valid after the iterator has moved on.
     */
    private class EntryIterator extends SnapshotIterator<Object2ObjectMap.Entry<K, V>> {

        @Override
        Object2ObjectMap.Entry<K, V> project(Map.Entry<Object, Object> snapshot) {
            return new MapEntry(snapshot.getKey(), snapshot.getValue());
        }
    }

    /**
     * The iterator that {@code fastIterator()} of the entry set returns: as {@link EntryIterator}, but every
     * {@code next()} returns the same entry object, reset to the next key and value, as fastutil documents for its fast
     * iterators. The entry is valid only until the next call of {@code next()}.
     */
    private class FastEntryIterator extends EntryIterator {

        private final MapEntry reusedEntry = new MapEntry(StoredNull.stored(null), StoredNull.stored(null));

        @Override
        Object2ObjectMap.Entry<K, V> project(Map.Entry<Object, Object> snapshot) {
            reusedEntry.reset(snapshot.getKey(), snapshot.getValue());
            return reusedEntry;
        }
    }

    /**
     * An entry as the iterators and the entry set return it: a snapshot of a key and the value the key had when the
     * entry was made. {@code setValue} writes the new value through to the map with one {@code put} and returns the
     * value this entry held before, which is not necessarily the value the map held just before the write.
     * {@code equals}, {@code hashCode} and {@code toString} are those of the entries of fastutil's open hash map: it
     * equals any {@code Map.Entry} with an equal key and an equal value, its hash code is the hash code of the key XOR
     * that of the value, where a null counts as 0, and its text is {@code key=>value}.
     */
    private class MapEntry implements Object2ObjectMap.Entry<K, V> {

        // the key and the value in the stored form of the table, in which a null is the marker of the module
        private Object storedKey;

        private Object storedValue;

        MapEntry(Object storedKey, Object storedValue) {
            this.storedKey = storedKey;
            this.storedValue = storedValue;
        }

        /**
         * Makes this entry the snapshot of another key and value, in the stored form of the table; what
         * {@code fastIterator()} does between two elements.
         */
        void reset(Object newStoredKey, Object newStoredValue) {
            storedKey = newStoredKey;
            storedValue = newStoredValue;
        }

        @Override
        public K getKey() {
            return unmaskedKey(storedKey);
        }

        @Override
        public V getValue() {
            return unmaskedValue(storedValue);
        }

        /**
         * Puts the new value for the key into the map, in one atomic call, and returns the value this entry held; the
         * key is entered again if it was removed from the map meanwhile.
         */
        @Override
        public V setValue(V newValue) {
            final Object previous = storedValue;
            put(getKey(), newValue);
            storedValue = StoredNull.stored(newValue);
            return unmaskedValue(previous);
        }

        @Override
        public boolean equals(@Nullable Object other) {
            if (other == this) {
                return true;
            }
            return other instanceof Map.Entry<?, ?> entry && Objects.equals(getKey(), entry.getKey())
                    && Objects.equals(getValue(), entry.getValue());
        }

        @Override
        public int hashCode() {
            return storedKey.hashCode() ^ storedValue.hashCode();
        }

        @Override
        public String toString() {
            return getKey() + "=>" + getValue();
        }
    }

    /**
     * The live key set that {@code keySet()} returns, backed by the map. {@code contains} is one lock-free lookup,
     * {@code remove} removes the entry of the key in one atomic call, whatever its value is, and {@code clear} is not
     * atomic as a whole. Its iterators are weakly consistent and remove the entry of the key last returned.
     * {@code add} throws {@code UnsupportedOperationException}, as it does for fastutil's own key set.
     */
    private class KeySet extends AbstractObjectSet<K> {

        @Override
        public ObjectIterator<K> iterator() {
            return new KeyIterator();
        }

        /**
         * Returns a spliterator over the keys that does not claim to know the size, because the size changes while
         * other threads write; a key may be null, so the elements are not declared non-null.
         */
        @Override
        public ObjectSpliterator<K> spliterator() {
            return ObjectSpliterators.asSpliteratorUnknownSize(iterator(), Spliterator.DISTINCT);
        }

        @Override
        public int size() {
            return FastutilObject2ObjectConcurrentHashMap.this.size();
        }

        @Override
        public boolean isEmpty() {
            return FastutilObject2ObjectConcurrentHashMap.this.isEmpty();
        }

        @Override
        public boolean contains(@Nullable Object key) {
            return containsKey(key);
        }

        @Override
        public boolean remove(@Nullable Object key) {
            return removeEntry(StoredNull.stored(key)) != null;
        }

        @Override
        public void clear() {
            FastutilObject2ObjectConcurrentHashMap.this.clear();
        }

        /**
         * Returns the sum of the hash codes of the keys, a null counting as 0, by one weakly consistent traversal; the
         * version of the abstract set counts the keys first and fails if the map shrinks meanwhile.
         */
        @Override
        public int hashCode() {
            int total = 0;
            final Iterator<Object> keys = newKeyIterator();
            while (keys.hasNext()) {
                total += keys.next().hashCode();
            }
            return total;
        }

        /**
         * Returns {@code {key, key}}, the format of fastutil's collections, by one weakly consistent traversal.
         */
        @Override
        public String toString() {
            final StringBuilder text = new StringBuilder("{");
            final Iterator<Object> keys = newKeyIterator();
            while (keys.hasNext()) {
                if (text.length() > 1) {
                    text.append(", ");
                }
                final Object stored = keys.next();
                text.append(stored == this ? "(this collection)" : unmaskedKey(stored));
            }
            return text.append('}').toString();
        }
    }

    /**
     * The live collection of the values that {@code values()} returns, backed by the map. {@code contains} scans the
     * table, as {@code containsValue} does, and finds a null value. {@code remove(value)} removes one entry that has an
     * equal value, in one atomic call that removes the entry only if its key still has the value, and tries the next
     * entry with the value if another thread changed that one first; {@code clear} is not atomic as a whole.
     * {@code add} throws {@code UnsupportedOperationException}, as it does for fastutil's own collection of values.
     */
    private class Values extends AbstractObjectCollection<V> {

        /**
         * The characteristics of the spliterator: none, as the elements may repeat, may be null and have no order.
         */
        private static final int NO_CHARACTERISTICS = 0;

        @Override
        public ObjectIterator<V> iterator() {
            return new ValueIterator();
        }

        /**
         * Returns a spliterator over the values that does not claim to know the size, because the size changes while
         * other threads write.
         */
        @Override
        public ObjectSpliterator<V> spliterator() {
            return ObjectSpliterators.asSpliteratorUnknownSize(iterator(), NO_CHARACTERISTICS);
        }

        @Override
        public int size() {
            return FastutilObject2ObjectConcurrentHashMap.this.size();
        }

        @Override
        public boolean isEmpty() {
            return FastutilObject2ObjectConcurrentHashMap.this.isEmpty();
        }

        @Override
        public boolean contains(@Nullable Object value) {
            return containsValue(value);
        }

        /**
         * Removes one entry that has a value equal to the given one; returns whether it removed one. Each attempt is
         * one atomic call that removes the entry of a key only if the key still has the value, so a value that another
         * thread changed in the meantime is not removed.
         */
        @Override
        public boolean remove(@Nullable Object value) {
            final Iterator<Map.Entry<Object, Object>> entries = newEntryIterator();
            while (entries.hasNext()) {
                final Map.Entry<Object, Object> snapshot = entries.next();
                if (Objects.equals(unmaskedValue(snapshot.getValue()), value)
                        && removeEntry(snapshot.getKey(), snapshot.getValue()) != null) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public void clear() {
            FastutilObject2ObjectConcurrentHashMap.this.clear();
        }

        /**
         * Returns {@code {value, value}}, the format of fastutil's collections, by one weakly consistent traversal; the
         * version of the abstract collection counts the values first and fails if the map shrinks meanwhile.
         */
        @Override
        public String toString() {
            final StringBuilder text = new StringBuilder("{");
            final Iterator<Object> stored = newValueIterator();
            while (stored.hasNext()) {
                if (text.length() > 1) {
                    text.append(", ");
                }
                final Object value = stored.next();
                text.append(value == this ? "(this collection)" : unmaskedValue(value));
            }
            return text.append('}').toString();
        }
    }

    /**
     * The live entry set that {@code object2ObjectEntrySet()} returns, backed by the map, in the form fastutil gives
     * it: a set of entries that also offers {@code fastIterator()}, whose entry is one object that is reset for each
     * element. {@code contains} is one lock-free lookup, and {@code remove} removes the entry of the key only if the
     * key still has an equal value, in one atomic call. Both take any {@code Map.Entry}; an entry whose key or value is
     * null is in the set if the map has that null. {@code clear} is not atomic as a whole. Its iterators are weakly
     * consistent and remove the key of the entry last returned, whatever its value is by then. {@code add} throws
     * {@code UnsupportedOperationException}.
     */
    private class EntrySet extends AbstractObjectSet<Object2ObjectMap.Entry<K, V>>
            implements Object2ObjectMap.FastEntrySet<K, V> {

        /**
         * Returns an iterator whose {@code next()} returns a new entry each time.
         */
        @Override
        public ObjectIterator<Object2ObjectMap.Entry<K, V>> iterator() {
            return new EntryIterator();
        }

        /**
         * Returns an iterator whose {@code next()} returns the same entry object each time, reset to the next key and
         * value; the entry is valid only until the next call.
         */
        @Override
        public ObjectIterator<Object2ObjectMap.Entry<K, V>> fastIterator() {
            return new FastEntryIterator();
        }

        /**
         * Passes every entry to the consumer, the same entry object each time, reset to the next key and value, as
         * {@code fastIterator()} does; the entry is valid only until the consumer returns.
         */
        @Override
        public void fastForEach(Consumer<? super Object2ObjectMap.Entry<K, V>> consumer) {
            final ObjectIterator<Object2ObjectMap.Entry<K, V>> entries = fastIterator();
            while (entries.hasNext()) {
                consumer.accept(entries.next());
            }
        }

        /**
         * Returns a spliterator over the entries that does not claim to know the size, because the size changes while
         * other threads write.
         */
        @Override
        public ObjectSpliterator<Object2ObjectMap.Entry<K, V>> spliterator() {
            return ObjectSpliterators.asSpliteratorUnknownSize(iterator(), Spliterator.DISTINCT | Spliterator.NONNULL);
        }

        @Override
        public int size() {
            return FastutilObject2ObjectConcurrentHashMap.this.size();
        }

        @Override
        public boolean isEmpty() {
            return FastutilObject2ObjectConcurrentHashMap.this.isEmpty();
        }

        @Override
        public boolean contains(@Nullable Object object) {
            return object instanceof Map.Entry<?, ?> entry && holdsEntry(entry);
        }

        @Override
        public boolean remove(@Nullable Object object) {
            if (!(object instanceof Map.Entry<?, ?> entry)) {
                return false;
            }
            return removeEntry(StoredNull.stored(entry.getKey()), StoredNull.stored(entry.getValue())) != null;
        }

        @Override
        public void clear() {
            FastutilObject2ObjectConcurrentHashMap.this.clear();
        }

        /**
         * Returns the sum of the hash codes of the entries, by one weakly consistent traversal; the version of the
         * abstract set counts the entries first and fails if the map shrinks meanwhile.
         */
        @Override
        public int hashCode() {
            int total = 0;
            final ObjectIterator<Object2ObjectMap.Entry<K, V>> entries = fastIterator();
            while (entries.hasNext()) {
                total += entries.next().hashCode();
            }
            return total;
        }

        /**
         * Returns {@code {key=>value, key=>value}}, by one weakly consistent traversal.
         */
        @Override
        public String toString() {
            final StringBuilder text = new StringBuilder("{");
            final ObjectIterator<Object2ObjectMap.Entry<K, V>> entries = fastIterator();
            while (entries.hasNext()) {
                if (text.length() > 1) {
                    text.append(", ");
                }
                text.append(entries.next());
            }
            return text.append('}').toString();
        }
    }

    /**
     * What a {@link FastutilObject2ObjectConcurrentHashMap} is replaced by when it is written to a stream, and what is
     * read back into the map: the serial form is the table policy, the default return value, then the entries. The map
     * cannot read its own policy back (the policy is a final field that the constructor sets), so the proxy reads the
     * policy first, builds a new map with it, gives it the default return value, reads the entries into it and returns
     * that map in place of itself. A null key, a null value and a null default return value are written as null.
     */
    private static class SerialForm<K extends @Nullable Object, V extends @Nullable Object> implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * The map being written; null in a proxy that is being read.
         */
        @Nullable
        private final transient FastutilObject2ObjectConcurrentHashMap<K, V> written;

        /**
         * The map built from the stream; null in a proxy that is being written.
         */
        @Nullable
        private transient FastutilObject2ObjectConcurrentHashMap<K, V> restored;

        SerialForm(FastutilObject2ObjectConcurrentHashMap<K, V> written) {
            this.written = written;
        }

        /**
         * Writes the policy, the default return value and the entries.
         *
         * @serialData the table policy (a {@code TablePolicy}), the default return value (an object, null if it is
         *     null), then the number of entries as a hint (long), followed by each entry as a boolean true, the key
         *     and the value (objects; a null is written as null), and a boolean false; the entries are in no
         *     particular order
         */
        private void writeObject(ObjectOutputStream stream) throws IOException {
            if (written == null) {
                throw new InvalidObjectException("a proxy that was read cannot be written");
            }
            stream.defaultWriteObject();
            stream.writeObject(written.policy());
            stream.writeObject(written.defaultReturnValue());
            written.writeSerialForm(stream);
        }

        private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
            stream.defaultReadObject();
            final FastutilObject2ObjectConcurrentHashMap<K, V> map =
                    new FastutilObject2ObjectConcurrentHashMap<>(readPolicy(stream));
            map.defaultReturnValue = StoredNull.stored(stream.readObject());
            map.readSerialForm(stream);
            restored = map;
        }

        private static TablePolicy readPolicy(ObjectInputStream stream) throws IOException, ClassNotFoundException {
            final Object policy = stream.readObject();
            if (policy instanceof TablePolicy found) {
                return found;
            }
            final String foundClass = policy == null ? "null" : policy.getClass().getName();
            throw new InvalidObjectException("the table policy is missing: found " + foundClass);
        }

        private Object readResolve() throws InvalidObjectException {
            if (restored == null) {
                throw new InvalidObjectException("no map was read");
            }
            return restored;
        }
    }
}
