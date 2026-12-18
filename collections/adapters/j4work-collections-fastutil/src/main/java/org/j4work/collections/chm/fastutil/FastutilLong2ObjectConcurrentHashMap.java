// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.LongObjectBiConsumer;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Map;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.UnaryOperator;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.primitive.map.AbstractLongObjectConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash table from {@code long} keys to object values behind the fastutil interface
 * {@code Long2ObjectMap}: the class extends {@link AbstractLongObjectConcurrentHashMap} and implements the
 * interface, so it holds no state of its own besides the default return value and wraps no other map.
 *
 * <p><b>Under concurrent writes.</b> Every method that fastutil builds from a lookup followed by a write is one atomic
 * operation of the base here: a read is one lock-free lookup, a write holds the lock of one bucket, and
 * {@code putIfAbsent} has exactly one winner per key. "Present" always means that the key is in the table, never that
 * its value differs from the default return value. The functions passed to {@code computeIfAbsent},
 * {@code computeIfPresent}, {@code compute} and {@code merge} run at most once, under the lock of the bucket, and must
 * be short and must not write this map. The methods that traverse the map ({@code containsValue}, {@code equals},
 * {@code hashCode}, {@code toString} and the iterators of the views) are weakly consistent: they reflect the map at
 * some moment during the call and may or may not show a concurrent write, and an iterator never throws
 * {@code ConcurrentModificationException}. {@code size()} is an estimate while other threads write, and
 * {@code clear()} and {@code replaceAll} are not atomic as a whole.
 *
 * <p><b>Null values.</b> As in fastutil's {@code Long2ObjectOpenHashMap}, a value may be null. The table of this
 * library holds no null, so a null value is kept behind a marker that never reaches a function, a result, an iterator,
 * a stream or a view. Where fastutil's open hash map treats an entry with a null value as absent, so does this class:
 * {@code computeIfPresent} neither calls its function for such an entry nor changes it, and {@code merge} replaces
 * its null by the given value without calling its function. Everywhere else an entry with a null value is present: it
 * is found by {@code containsKey}, {@code getOrDefault} returns its null and not the given default,
 * {@code putIfAbsent(key, value)} and {@code computeIfAbsent} with an {@code int} key leave it as it is, and
 * {@code compute} gives its function a null for it. The documentation of each method gives its case.
 *
 * <p><b>The default return value.</b> As in fastutil, a lookup of a key that is not in the map returns the default
 * return value, which is null at creation and is set by {@code defaultReturnValue(value)}. It is a field of this map:
 * a copy made by {@code clone()} keeps it, a map read back from a stream has it, and a map built by a constructor that
 * takes another map has the initial one.
 *
 * <p><b>The boxed methods</b> of {@code java.util.Map} are atomic as well, and on a null argument and on an argument
 * of another type they behave as the boxed methods of fastutil's {@code Long2ObjectOpenHashMap}, which inherits them
 * from {@code Map}'s defaults: the result for a key that is not in the map is null, never the default return value;
 * {@code get}, {@code getOrDefault}, {@code remove(Object)} and {@code containsKey} treat a null key as not in the map
 * and throw {@code ClassCastException} for a key that is not a {@code Long}; {@code remove(Object, Object)} does
 * the same for the key; {@code put}, {@code putIfAbsent} and {@code merge} throw {@code NullPointerException} for a
 * null key, {@code replace} and {@code computeIfPresent} give null for it, {@code replace(key, oldValue, newValue)}
 * gives false, and {@code computeIfAbsent} and {@code compute} call the function with a null key and throw only if
 * the function then returns a value. As {@code Map} specifies for its defaults, the boxed {@code putIfAbsent},
 * {@code computeIfAbsent} and {@code computeIfPresent} treat an entry whose value is null as absent. Where a boxed
 * function returns null, the key is removed or left absent.
 *
 * <p><b>Equality.</b> The map equals any {@code Map} that holds the same entries, and its hash code is the sum, over
 * the entries, of the hash code of the key XOR the hash code of the value, a null value counting as 0, as the maps of
 * fastutil have it. Its text is {@code {key=>value, key=>value}}, the format of fastutil's maps; the order of the
 * entries is not defined.
 *
 * <p><b>Other differences from fastutil's open hash map.</b> {@code ensureCapacity(int)} is offered and does nothing,
 * as the table grows by itself, and {@code trim()} is not offered. The load factor of the constructors that take one
 * is the growth load factor of a table policy, {@code TablePolicy.DEFAULT.withGrowthLoadFactor}, and has the range of
 * that method, not the range of fastutil. The order of the entries is that of this library's table. {@code clone()}
 * returns a new map of this class with the same policy, default return value and entries, made by one weakly
 * consistent traversal and so not an atomic snapshot. {@code keySet()}, {@code values()} and
 * {@code long2ObjectEntrySet()} are live views, created on each call.
 *
 * <p><b>Serialization.</b> The map is {@code Serializable} through its own serial form, a proxy that writes the table
 * policy, the default return value and the entries; the values are written as objects, so they must be serializable
 * for the map to be. The serial form is not inherited: a subclass that is to be serializable declares its own serial
 * form, otherwise writing it throws {@code NotSerializableException}.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise.
 *
 * <p>Kind: key class. It depends on the key type: every method names it.
 *
 * @param <V> the type of the values; a value may be null
 */
public class FastutilLong2ObjectConcurrentHashMap<V extends @Nullable Object>
        extends AbstractLongObjectConcurrentHashMap<Object> implements Long2ObjectMap<V>, Serializable, Cloneable {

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
    public FastutilLong2ObjectConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    public FastutilLong2ObjectConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    public FastutilLong2ObjectConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy.
     */
    public FastutilLong2ObjectConcurrentHashMap(int initialCapacity, TablePolicy policy) {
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
    public FastutilLong2ObjectConcurrentHashMap(int expected, float loadFactor) {
        this(expected, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a map with the entries of the given map and the given load factor, sized from its {@code size()}, as
     * {@link #FastutilLong2ObjectConcurrentHashMap(int, float)} takes the factor. The entries are put one by one in
     * the iteration order of the given map; if it changes meanwhile, the copy is weakly consistent with it.
     *
     * @param map the map whose entries are copied
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the map, or a key in it, is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilLong2ObjectConcurrentHashMap(Map<? extends Long, ? extends V> map, float loadFactor) {
        this(map, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a map with the entries of the given map and the default table policy, sized from its {@code size()}.
     *
     * @param map the map whose entries are copied
     * @throws NullPointerException if the map, or a key in it, is null
     */
    public FastutilLong2ObjectConcurrentHashMap(Map<? extends Long, ? extends V> map) {
        this(map, TablePolicy.DEFAULT);
    }

    /**
     * Creates a map with the entries of the given map and the given table policy, sized from its {@code size()}. The
     * default return value of the new map is the initial one, not that of the given map.
     *
     * @param map the map whose entries are copied
     * @param policy the table policy
     * @throws NullPointerException if the map or the policy is null, or a key in the map is null
     */
    public FastutilLong2ObjectConcurrentHashMap(Map<? extends Long, ? extends V> map, TablePolicy policy) {
        super(sizeOf(map), policy);
        putBoxedEntries(map);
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
    public FastutilLong2ObjectConcurrentHashMap(Long2ObjectMap<V> map, float loadFactor) {
        this(map, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a map with the entries of the given fastutil map and the default table policy, sized from its
     * {@code size()}.
     *
     * @param map the map whose entries are copied
     * @throws NullPointerException if the map is null
     */
    public FastutilLong2ObjectConcurrentHashMap(Long2ObjectMap<V> map) {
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
    public FastutilLong2ObjectConcurrentHashMap(Long2ObjectMap<V> map, TablePolicy policy) {
        super(sizeOf(map), policy);
        putPrimitiveEntries(map);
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
    public FastutilLong2ObjectConcurrentHashMap(long[] keys, V[] values, float loadFactor) {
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
    public FastutilLong2ObjectConcurrentHashMap(long[] keys, V[] values) {
        this(lengthOf(keys, values), TablePolicy.DEFAULT);
        putArrays(keys, values);
    }

    private static int sizeOf(Map<?, ?> map) {
        if (map == null) {
            throw new NullPointerException("map must not be null");
        }
        return map.size();
    }

    private static int lengthOf(long[] keys, Object[] values) {
        if (keys.length != values.length) {
            throw new IllegalArgumentException("The key array and the value array have different lengths ("
                    + keys.length + " and " + values.length + ")");
        }
        return keys.length;
    }

    private void putArrays(long[] keys, V[] values) {
        for (int index = 0; index < keys.length; index++) {
            putEntry(keys[index], StoredNull.stored(values[index]), false);
        }
    }

    private void putPrimitiveEntries(Long2ObjectMap<?> map) {
        for (final Long2ObjectMap.Entry<?> entry : Long2ObjectMaps.fastIterable(map)) {
            putEntry(entry.getLongKey(), StoredNull.stored(entry.getValue()), false);
        }
    }

    private void putBoxedEntries(Map<? extends Long, ? extends V> map) {
        for (final Map.Entry<? extends Long, ? extends V> entry : map.entrySet()) {
            putEntry(entry.getKey(), StoredNull.stored(entry.getValue()), false);
        }
    }

    // ---- the default return value ----

    @Override
    public V defaultReturnValue() {
        return StoredNull.value(defaultReturnValue);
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
     */
    @Override
    public V get(long key) {
        return StoredNull.value(findEntryValue(key, defaultReturnValue));
    }

    /**
     * Returns the value of the key, or {@code defaultValue} if the key is not in the map, however the value of a
     * present key compares to the default return value, and whether the value of a present key is null; one lock-free
     * lookup.
     */
    @Override
    public V getOrDefault(long key, V defaultValue) {
        return StoredNull.value(findEntryValue(key, StoredNull.stored(defaultValue)));
    }

    @Override
    public boolean containsKey(long key) {
        return containsEntry(key);
    }

    /**
     * Returns whether some key is mapped to a value equal to the given one, which may be null, by a scan of the whole
     * table; weakly consistent.
     */
    @Override
    public boolean containsValue(@Nullable Object value) {
        return containsEntryValue(StoredNull.stored(value));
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
     * Gives every entry to the consumer, in no particular order, by one weakly consistent traversal; a null value is
     * given as null.
     */
    @Override
    public void forEach(LongObjectBiConsumer<? super V> consumer) {
        forEachEntry((key, stored) -> consumer.accept(key, StoredNull.value(stored)));
    }

    // ---- writes, one atomic operation of the base each ----

    /**
     * Associates the value, which may be null, with the key and returns the value the key had, or the default return
     * value if it had none.
     */
    @Override
    public V put(long key, V value) {
        return resultOrDefault(putEntry(key, StoredNull.stored(value), false));
    }

    /**
     * Associates the value with the key if the key is not in the map, however its value compares to null; returns the
     * value the key had, or the default return value if it had none. Atomic: of any number of threads that call it for
     * one key, exactly one enters its value. As in fastutil's open hash map, an entry whose value is null is present
     * and is not replaced.
     */
    @Override
    public V putIfAbsent(long key, V value) {
        return resultOrDefault(putEntry(key, StoredNull.stored(value), true));
    }

    /**
     * Puts every entry of the other map into this one; each put is atomic, the whole is not, and the other map is read
     * by its own traversal.
     *
     * @throws NullPointerException if a key of a map that is not a fastutil map is null
     */
    @Override
    public void putAll(Map<? extends Long, ? extends V> map) {
        if (map instanceof Long2ObjectMap<?> primitiveMap) {
            putPrimitiveEntries(primitiveMap);
        } else {
            putBoxedEntries(map);
        }
    }

    /**
     * Removes the key and returns the value it had, or the default return value if it had none.
     */
    @Override
    public V remove(long key) {
        return resultOrDefault(removeEntry(key));
    }

    /**
     * Removes the key if it is mapped to a value equal to the given one, which may be null; returns whether it was
     * removed. Atomic.
     */
    @Override
    public boolean remove(long key, @Nullable Object value) {
        return removeEntry(key, StoredNull.stored(value)) != null;
    }

    /**
     * Replaces the value of the key if it has one; returns the value it had, or the default return value if it had
     * none. Atomic.
     */
    @Override
    public V replace(long key, V value) {
        return resultOrDefault(replaceEntry(key, StoredNull.stored(value)));
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is equal to {@code oldValue}; returns whether it was
     * replaced. Atomic.
     */
    @Override
    public boolean replace(long key, V oldValue, V newValue) {
        return replaceEntry(key, StoredNull.stored(oldValue), StoredNull.stored(newValue)) != null;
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
     */
    @Override
    public void replaceAll(BiFunction<? super Long, ? super V, ? extends V> function) {
        replaceAllEntries((key, stored) -> StoredNull.stored(function.apply(key, StoredNull.value(stored))));
    }

    // ---- the compute family of fastutil ----

    /**
     * If the key is not in the map, enters the function's result, which may be null; returns the value of the key
     * afterwards. As in fastutil's open hash map, an entry whose value is null is present and the function is not
     * called for it. The function runs at most once, under the lock of the bucket, and must be short and must not write
     * this map.
     */
    @Override
    public V computeIfAbsent(long key, LongFunction<? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        return StoredNull.value(computeEntryIfAbsent(key, each -> StoredNull.stored(mappingFunction.apply(each))));
    }

    /**
     * If the key is not in the map and the function has a value for it, enters that value, which may be null; returns
     * the value of the key afterwards, or the default return value if the key stays absent. The function runs at most
     * once, under the lock of the bucket, and must be short and must not write this map.
     */
    @Override
    public V computeIfAbsent(long key, Long2ObjectFunction<? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        return resultOrDefault(computeEntryIfAbsent(key, each -> storedMappedBy(mappingFunction, each)));
    }

    /**
     * If the key has a value that is not null, replaces it by the function's result, or removes the key if the result
     * is null; returns the new value, or the default return value if the key was absent, had a null value, or was
     * removed. As in fastutil's open hash map, an entry whose value is null is treated as absent and the function is
     * not called for it. The function runs at most once, under the lock of the bucket, and must be short and must not
     * write this map.
     */
    @Override
    public V computeIfPresent(long key,
            BiFunction<? super Long, ? super V, ? extends @Nullable V> remappingFunction) {
        final Object result = computeIfPresentStored(key, remappingFunction);
        if (result == null || holdsNull(result)) {
            return defaultReturnValue();
        }
        return StoredNull.value(result);
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent or has a null
     * value; a null result removes the key or leaves it absent. Returns the new value, or the default return value if
     * the key has none afterwards. The function runs at most once, under the lock of the bucket, and must be short and
     * must not write this map.
     */
    @Override
    public V compute(long key,
            BiFunction<? super Long, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        return resultOrDefault(computeStored(key, remappingFunction));
    }

    /**
     * If the key has no value, or a null one, enters {@code value}; otherwise replaces its value by the function's
     * result applied to the old value and {@code value}, or removes the key if the result is null. Returns the new
     * value, or the default return value if the key was removed. As in fastutil's open hash map, an entry whose value
     * is null is treated as absent and the function is not called for it. The function runs at most once, under the
     * lock of the bucket, and must be short and must not write this map.
     *
     * @throws NullPointerException if the function or the value is null
     */
    @Override
    public V merge(long key, V value,
            BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        return resultOrDefault(mergeStored(key, value, remappingFunction));
    }

    // ---- the boxed methods of java.util.Map, each one atomic operation of the base ----

    /**
     * Associates the value, which may be null, with the key and returns the value the key had, null if it had none.
     * Nothing changes if the key is null.
     *
     * @throws NullPointerException if the key is null
     */
    @Override
    @Deprecated
    @Nullable
    public V put(Long key, V value) {
        Objects.requireNonNull(key, "key");
        return StoredNull.value(putEntry(key, StoredNull.stored(value), false));
    }

    /**
     * Returns the value of the key, null if the key is not in the map or is null; one lock-free lookup.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public V get(@Nullable Object key) {
        if (key == null) {
            return null;
        }
        return StoredNull.value(findEntryValue(castToBoxedKey(key)));
    }

    /**
     * Returns the value of the key, or {@code defaultValue} if the key is not in the map or is null; one lock-free
     * lookup.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public V getOrDefault(@Nullable Object key, @Nullable V defaultValue) {
        if (key == null) {
            return defaultValue;
        }
        return StoredNull.value(findEntryValue(castToBoxedKey(key), StoredNull.stored(defaultValue)));
    }

    /**
     * Removes the key and returns the value it had, null if it had none or the key is null.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public V remove(@Nullable Object key) {
        if (key == null) {
            return null;
        }
        return StoredNull.value(removeEntry(castToBoxedKey(key)));
    }

    /**
     * Associates the value with the key if the key has no value or a null one; returns the value the key had, null if
     * it had none. Atomic. As {@code Map.putIfAbsent} does in fastutil's maps, an entry whose value is null is treated
     * as absent and is replaced.
     *
     * @throws NullPointerException if the key is null
     */
    @Override
    @Deprecated
    @Nullable
    public V putIfAbsent(Long key, V value) {
        Objects.requireNonNull(key, "key");
        return StoredNull.value(previousStoredOf(key,
                current -> holdsValue(current) ? current : StoredNull.stored(value)));
    }

    /**
     * Removes the key if it is mapped to a value equal to the given one, which may be null; returns whether it was
     * removed. A null key is not in the map. Atomic.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
     */
    @Override
    @Deprecated
    public boolean remove(@Nullable Object key, @Nullable Object value) {
        if (key == null) {
            return false;
        }
        return removeEntry(castToBoxedKey(key), StoredNull.stored(value)) != null;
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is equal to {@code oldValue}, which may be null; returns
     * whether it was replaced. Atomic. A null key matches nothing and gives false.
     */
    @Override
    @Deprecated
    public boolean replace(Long key, V oldValue, V newValue) {
        if (key == null) {
            return false;
        }
        return replaceEntry(key, StoredNull.stored(oldValue), StoredNull.stored(newValue)) != null;
    }

    /**
     * Replaces the value of the key if it has one; returns the value it had, null if it had none or the key is null.
     * Atomic.
     */
    @Override
    @Deprecated
    @Nullable
    public V replace(Long key, V value) {
        if (key == null) {
            return null;
        }
        return StoredNull.value(replaceEntry(key, StoredNull.stored(value)));
    }

    /**
     * If the key has no value, or a null one, enters the function's result unless it is null; returns the value of the
     * key afterwards, null if there is none. The function runs at most once, under the lock of the bucket, and must be
     * short and must not write this map. As in fastutil's maps, a null key is given to the function, which is called
     * outside any lock then, and the call fails if the function returns a value for it.
     *
     * @throws NullPointerException if the function is null, or the key is null and the function returns a value
     */
    @Override
    @Deprecated
    @Nullable
    public V computeIfAbsent(Long key, Function<? super Long, ? extends @Nullable V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        if (key == null) {
            return resultForNullKey(mappingFunction.apply(key));
        }
        return StoredNull.value(computeEntry(key, (ignoredKey, current) -> holdsValue(current)
                ? current
                : mappedOrCurrent(mappingFunction.apply(key), current)));
    }

    /**
     * If the key has a value that is not null, replaces it by the function's result, or removes the key if the result
     * is null; returns the new value, null if there is none or the key is null. The function runs at most once, under
     * the lock of the bucket, and must be short and must not write this map.
     *
     * @throws NullPointerException if the function is null
     */
    @Override
    @Deprecated
    @Nullable
    public V computeIfPresent(Long key,
            BiFunction<? super Long, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (key == null) {
            return null;
        }
        return StoredNull.value(computeIfPresentStored(key, remappingFunction));
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent or has a null
     * value; a null result removes the key or leaves it absent. Returns the new value, null if there is none. The
     * function runs at most once, under the lock of the bucket, and must be short and must not write this map. As in
     * fastutil's maps, a null key is given to the function with a null value, which is called outside any lock then,
     * and the call fails if the function returns a value for it.
     *
     * @throws NullPointerException if the function is null, or the key is null and the function returns a value
     */
    @Override
    @Deprecated
    @Nullable
    public V compute(Long key,
            BiFunction<? super Long, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (key == null) {
            return resultForNullKey(remappingFunction.apply(key, null));
        }
        return StoredNull.value(computeStored(key, remappingFunction));
    }

    /**
     * If the key has no value, or a null one, enters {@code value}; otherwise replaces its value by the function's
     * result applied to the old value and {@code value}, or removes the key if the result is null. Returns the new
     * value, null if the key was removed. The function runs at most once, under the lock of the bucket, and must be
     * short and must not write this map.
     *
     * @throws NullPointerException if the function, the key or the value is null
     */
    @Override
    @Deprecated
    @Nullable
    public V merge(Long key, V value,
            BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(key, "key");
        return StoredNull.value(mergeStored(key, value, remappingFunction));
    }

    /**
     * Casts the key of a method of {@code Map} that takes an {@code Object} to the boxed key type, which is what
     * fastutil's maps do: a key of another type throws {@code ClassCastException}. The type system cannot express it.
     */
    private static Long castToBoxedKey(Object key) {
        return (Long) key;
    }

    /**
     * The result of {@code computeIfAbsent} and {@code compute} for a null key whose function returned
     * {@code result}: the defaults of {@code Map} find no value, call the function with the null key and fail when
     * they put a result that is not null; a null result is returned as it is.
     */
    @Nullable
    private V resultForNullKey(@Nullable V result) {
        if (result != null) {
            throw new NullPointerException("key must not be null");
        }
        return null;
    }

    // ---- the shapes the compute family shares, each one call of the base ----

    /**
     * The stored result of {@code computeIfPresent}: the new value, the marker if the entry has a null value, which the
     * function is not called for, or null if the key is absent or was removed.
     */
    @Nullable
    private Object computeIfPresentStored(long key,
            BiFunction<? super Long, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return computeEntryIfPresent(key, (ignoredKey, current) -> holdsNull(current)
                ? current
                : remappingFunction.apply(key, StoredNull.value(current)));
    }

    /**
     * The stored result of {@code compute}: the new value, or null if the key has none afterwards. A result of null
     * from the function is passed on as it is, which the base reads as the removal of the key.
     */
    @Nullable
    private Object computeStored(long key,
            BiFunction<? super Long, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return computeEntry(key, (ignoredKey, current) -> remappingFunction.apply(key, StoredNull.value(current)));
    }

    /**
     * The stored result of {@code merge}: the new value, or null if the key was removed. An entry that is absent or has
     * a null value gets {@code value} and the function is not called for it. The base is called through its general
     * operation, because its own merge would give the function the marker of a null value.
     */
    @Nullable
    private Object mergeStored(long key, V value,
            BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        Objects.requireNonNull(value, "value");
        return computeEntry(key, (ignoredKey, current) -> holdsValue(current)
                ? remappingFunction.apply(StoredNull.value(current), value)
                : value);
    }

    /**
     * Applies the change to the stored value of the key in one atomic call and returns what the key had before it, null
     * if it had none; the change is given null for an absent key and must not return null.
     */
    @Nullable
    private Object previousStoredOf(long key, UnaryOperator<@Nullable Object> change) {
        final AtomicReference<@Nullable Object> previous = new AtomicReference<>();
        computeEntry(key, (ignoredKey, current) -> {
            previous.set(current);
            return change.apply(current);
        });
        return previous.get();
    }

    /**
     * The result of the mapping function of the boxed {@code computeIfAbsent} for a key without a value: the result
     * itself if it is not null, otherwise what the key had, so that a null result changes nothing.
     */
    @Nullable
    private static Object mappedOrCurrent(@Nullable Object mapped, @Nullable Object current) {
        return mapped == null ? current : mapped;
    }

    /**
     * Returns the stored form of the function's value for the key, or null if the function has none for it, which is
     * what the base reads as "enter nothing".
     */
    @Nullable
    private static Object storedMappedBy(Long2ObjectFunction<?> function, long key) {
        if (function.containsKey(key)) {
            return StoredNull.stored(function.get(key));
        }
        return null;
    }

    /**
     * Returns the value for a stored result of the base, or the default return value if there is none: that is the
     * result of a method of fastutil that answers with the default return value for an absent key.
     */
    private V resultOrDefault(@Nullable Object found) {
        return StoredNull.value(found == null ? defaultReturnValue : found);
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
    public FastutilLong2ObjectConcurrentHashMap<V> clone() {
        final FastutilLong2ObjectConcurrentHashMap<V> copy =
                new FastutilLong2ObjectConcurrentHashMap<>(this, policy());
        copy.defaultReturnValue = defaultReturnValue;
        return copy;
    }

    // ---- what the views call, each one call of the base ----

    /**
     * Returns the weakly consistent iterator over the keys that the iterators of the views walk.
     */
    PrimitiveIterator.OfLong keyIterator() {
        return newKeyIterator();
    }

    /**
     * Returns the value of the key in the stored form of the table (the marker of the module for a null value), or null
     * if the key is not in the map; one lock-free lookup.
     */
    @Nullable
    Object storedValueOfKey(long key) {
        return findEntryValue(key);
    }

    /**
     * Removes the key if it is in the map, whatever its value; returns whether it was removed. Atomic.
     */
    boolean removeKeyIfPresent(long key) {
        return removeEntry(key) != null;
    }

    /**
     * Removes the key only if it still has the stored value, which is compared with {@code equals}; returns whether it
     * was removed. Atomic.
     */
    boolean removeKeyIfStored(long key, Object stored) {
        return removeEntry(key, stored) != null;
    }

    /**
     * Returns whether the key is in the map with a value equal to the stored value; one lock-free lookup.
     */
    boolean containsKeyWithStored(long key, Object stored) {
        final Object found = findEntryValue(key);
        return found != null && found.equals(stored);
    }

    // ---- views, live and created on each call ----

    @Override
    public LongSet keySet() {
        return new Long2ObjectMapKeySet(this);
    }

    @Override
    public ObjectCollection<V> values() {
        return new Long2ObjectMapValues<>(this);
    }

    @Override
    public Long2ObjectMap.FastEntrySet<V> long2ObjectEntrySet() {
        return new Long2ObjectMapEntrySet<>(this);
    }

    // ---- equals, hashCode, toString ----

    /**
     * Returns whether the other object is a {@code Map} with the same entries, as {@code Map} specifies; misleading if
     * either map is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof FastutilLong2ObjectConcurrentHashMap<?> that) {
            return hasSameEntriesAs(that);
        }
        if (other instanceof Long2ObjectMap<?> that) {
            return sameEntriesAsPrimitiveMap(that);
        }
        return other instanceof Map<?, ?> that && sameEntriesAsMap(that);
    }

    private boolean sameEntriesAsPrimitiveMap(Long2ObjectMap<?> that) {
        if (entryCount() != that.size()) {
            return false;
        }
        return forEachEntryWhile((key, stored) -> that.containsKey(key)
                && Objects.equals(StoredNull.value(stored), that.get(key)));
    }

    private boolean sameEntriesAsMap(Map<?, ?> that) {
        if (entryCount() != that.size()) {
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
        if (entry.getKey() instanceof Long key) {
            final Object found = findEntryValue(key);
            return found != null && Objects.equals(StoredNull.value(found), entry.getValue());
        }
        return false;
    }

    /**
     * Returns the sum of {@code key ^ value} over the entries, with the hash codes of the key type and of the value, a
     * null value counting as 0, as fastutil's maps do; one weakly consistent traversal.
     */
    @Override
    public int hashCode() {
        return entriesHashCode();
    }

    /**
     * Returns {@code {key=>value, key=>value}}, the format of fastutil's maps, with {@code (this map)} for a value that
     * is this map; the order of the entries is not defined.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        forEachEntry((key, stored) -> appendEntry(text, key, stored));
        return text.append('}').toString();
    }

    private void appendEntry(StringBuilder text, long key, Object stored) {
        if (text.length() > 1) {
            text.append(", ");
        }
        final Object value = StoredNull.value(stored);
        final String valueText = value == this ? "(this map)" : String.valueOf(value);
        text.append(key).append("=>").append(valueText);
    }

    // ---- serialization ----

    /**
     * Gives the serial form access to the table: writes the number of entries, then for each entry a true, the key and
     * the value as an object (null for a null value), and a false that ends the list. The base's own form is not used,
     * because the marker of a null value is not serializable.
     */
    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        stream.writeLong(longEntryCount());
        final PrimitiveIterator.OfLong keys = newKeyIterator();
        while (keys.hasNext()) {
            final long key = keys.nextLong();
            final Object found = findEntryValue(key);
            if (found != null) {
                stream.writeBoolean(true);
                stream.writeLong(key);
                stream.writeObject(StoredNull.value(found));
            }
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@link #writeSerialForm} wrote into this map, which the serial form has just built and no other thread
     * can see.
     */
    void readSerialForm(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        final long serializedSize = stream.readLong();
        if (serializedSize < 0L) {
            throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
        }
        while (stream.readBoolean()) {
            final long key = stream.readLong();
            putEntry(key, StoredNull.stored(stream.readObject()), false);
        }
    }

    /**
     * Sets the default return value from a value that the serial form read; the value is null or the one this map was
     * written with, so it is of the value type.
     */
    void restoreDefaultReturnValue(@Nullable Object value) {
        defaultReturnValue = StoredNull.stored(value);
    }

    /**
     * Replaces this map in a stream by a proxy that writes its table policy, its default return value and its
     * entries. The policy is a final field that a constructor sets, so the map itself could not read it back; the
     * proxy builds the map with it.
     */
    private Object writeReplace() {
        return new FastutilLong2ObjectConcurrentHashMapSerialForm<>(this);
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
}
