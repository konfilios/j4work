// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.ints.Int2DoubleFunction;
import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleMaps;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.doubles.DoubleCollection;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntToDoubleFunction;
import java.util.function.DoubleBinaryOperator;
import java.util.function.UnaryOperator;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.primitive.map.AbstractIntDoubleConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash table from {@code int} keys to {@code double} values behind the fastutil
 * interface {@code Int2DoubleMap}: the class extends {@link AbstractIntDoubleConcurrentHashMap} and implements
 * the interface, so it holds no state of its own besides the default return value and wraps no other map.
 *
 * <p><b>Under concurrent writes.</b> Every method that fastutil builds from a lookup followed by a write is one atomic
 * operation of the base here: a read is one lock-free lookup, a write holds the lock of one bucket, {@code putIfAbsent}
 * has exactly one winner per key, and the sum of the increments of any number of threads that call {@code addTo} is
 * exact. "Present" always means that the key is in the table, never that its value differs from the default return
 * value. The functions passed to {@code computeIfAbsent}, {@code computeIfPresent}, {@code compute} and {@code merge}
 * run at most once, under the lock of the bucket, and must be short and must not write this map. The methods that
 * traverse the map ({@code containsValue}, {@code equals}, {@code hashCode}, {@code toString} and the iterators of the
 * views) are weakly consistent: they reflect the map at some moment during the call and may or may not show a
 * concurrent write, and an iterator never throws {@code ConcurrentModificationException}. {@code size()} is an
 * estimate while other threads write, and {@code clear()} and {@code replaceAll} are not atomic as a whole.
 *
 * <p><b>The default return value.</b> As in fastutil, a lookup of a key that is not in the map returns the default
 * return value, which is zero at creation and is set by {@code defaultReturnValue(value)}. It is a field of this map:
 * a copy made by {@code clone()} keeps it, a map read back from a stream has it, and a map built by a constructor that
 * takes another map has the initial one.
 *
 * <p><b>The boxed methods</b> of {@code java.util.Map} are atomic as well, and on a null argument and on an argument
 * of another type they behave as the boxed methods of fastutil's {@code Int2DoubleOpenHashMap}, which inherits them
 * from {@code Map}'s defaults: the result for a key that is not in the map is null, never the default return value;
 * {@code get}, {@code getOrDefault}, {@code remove(Object)} and {@code containsKey} treat a null key as not in the map
 * and throw {@code ClassCastException} for a key that is not a {@code Integer}; {@code containsValue} treats a null
 * value as not in the map and throws {@code ClassCastException} for another type; {@code remove(Object, Object)}
 * does the same for the key and treats a null value or a value of another type as not matching; {@code put} and
 * {@code merge} throw {@code NullPointerException} for a null key or value; {@code putIfAbsent} and {@code replace}
 * throw it for a null key or value only where they would have to store it; {@code computeIfAbsent} and {@code compute}
 * call the function with a null key and throw it only if the function then returns a value. The documentation of each
 * method gives its case. Where a boxed function returns null, the key is removed or left absent, as {@code Map}
 * specifies.
 *
 * <p><b>Equality.</b> The map equals any {@code Map} that holds the same entries, and its hash code is the sum, over
 * the entries, of the hash code of the key XOR the hash code of the value, as the maps of fastutil have it. The hash
 * code of a {@code double} value is the one of fastutil's maps, which folds its raw bits, so a {@code NaN} with an
 * unusual bit pattern keeps its own hash code. Its text is {@code {key=>value, key=>value}}, the format of fastutil's
 * maps; the order of the entries is not defined.
 *
 * <p><b>Other differences from fastutil's open hash map.</b> {@code ensureCapacity(int)} is offered and does nothing,
 * as the table grows by itself, and {@code trim()} is not offered. The load factor of the constructors that take one
 * is the growth load factor of a table policy, {@code TablePolicy.DEFAULT.withGrowthLoadFactor}, and has the range of
 * that method, not the range of fastutil. The order of the entries is that of this library's table. {@code clone()}
 * returns a new map of this class with the same policy, default return value and entries, made by one weakly
 * consistent traversal and so not an atomic snapshot. {@code keySet()}, {@code values()} and
 * {@code int2DoubleEntrySet()} are live views, created on each call.
 *
 * <p><b>Serialization.</b> The map is {@code Serializable} through its own serial form, a proxy that writes the table
 * policy, the default return value and the entries. The serial form is not inherited: a subclass that is to be
 * serializable declares its own serial form, otherwise writing it throws {@code NotSerializableException}.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise.
 *
 * <p>Kind: pair class. It depends on the key type and the value type: every method names one of the two.
 */
public class FastutilInt2DoubleConcurrentHashMap extends AbstractIntDoubleConcurrentHashMap
        implements Int2DoubleMap, Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    /**
     * What a lookup of a key that is not in the map returns; read once per call.
     */
    private volatile double defaultReturnValue;

    // ---- constructors ----

    /**
     * Creates an empty map with the default initial capacity.
     */
    public FastutilInt2DoubleConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    public FastutilInt2DoubleConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    public FastutilInt2DoubleConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy.
     */
    public FastutilInt2DoubleConcurrentHashMap(int initialCapacity, TablePolicy policy) {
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
    public FastutilInt2DoubleConcurrentHashMap(int expected, float loadFactor) {
        this(expected, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a map with the entries of the given map and the given load factor, sized from its {@code size()}, as
     * {@link #FastutilInt2DoubleConcurrentHashMap(int, float)} takes the factor. The entries are put one by one in
     * the iteration order of the given map; if it changes meanwhile, the copy is weakly consistent with it.
     *
     * @param map the map whose entries are copied
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the map, or a key or a value in it, is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilInt2DoubleConcurrentHashMap(Map<? extends Integer, ? extends Double> map, float loadFactor) {
        this(map, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a map with the entries of the given map and the default table policy, sized from its {@code size()}.
     *
     * @param map the map whose entries are copied
     * @throws NullPointerException if the map, or a key or a value in it, is null
     */
    public FastutilInt2DoubleConcurrentHashMap(Map<? extends Integer, ? extends Double> map) {
        this(map, TablePolicy.DEFAULT);
    }

    /**
     * Creates a map with the entries of the given map and the given table policy, sized from its {@code size()}. The
     * default return value of the new map is the initial one, not that of the given map.
     *
     * @param map the map whose entries are copied
     * @param policy the table policy
     * @throws NullPointerException if the map or the policy is null, or a key or a value in the map is null
     */
    public FastutilInt2DoubleConcurrentHashMap(Map<? extends Integer, ? extends Double> map,
            TablePolicy policy) {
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
    public FastutilInt2DoubleConcurrentHashMap(Int2DoubleMap map, float loadFactor) {
        this(map, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a map with the entries of the given fastutil map and the default table policy, sized from its
     * {@code size()}.
     *
     * @param map the map whose entries are copied
     * @throws NullPointerException if the map is null
     */
    public FastutilInt2DoubleConcurrentHashMap(Int2DoubleMap map) {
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
    public FastutilInt2DoubleConcurrentHashMap(Int2DoubleMap map, TablePolicy policy) {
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
    public FastutilInt2DoubleConcurrentHashMap(int[] keys, double[] values, float loadFactor) {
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
    public FastutilInt2DoubleConcurrentHashMap(int[] keys, double[] values) {
        this(lengthOf(keys, values), TablePolicy.DEFAULT);
        putArrays(keys, values);
    }

    private static int sizeOf(Map<?, ?> map) {
        if (map == null) {
            throw new NullPointerException("map must not be null");
        }
        return map.size();
    }

    private static int lengthOf(int[] keys, double[] values) {
        if (keys.length != values.length) {
            throw new IllegalArgumentException("The key array and the value array have different lengths ("
                    + keys.length + " and " + values.length + ")");
        }
        return keys.length;
    }

    private void putArrays(int[] keys, double[] values) {
        for (int index = 0; index < keys.length; index++) {
            putEntry(keys[index], values[index], false);
        }
    }

    private void putPrimitiveEntries(Int2DoubleMap map) {
        for (final Int2DoubleMap.Entry entry : Int2DoubleMaps.fastIterable(map)) {
            putEntry(entry.getIntKey(), entry.getDoubleValue(), false);
        }
    }

    private void putBoxedEntries(Map<? extends Integer, ? extends Double> map) {
        for (final Map.Entry<? extends Integer, ? extends Double> entry : map.entrySet()) {
            putEntry(entry.getKey(), entry.getValue(), false);
        }
    }

    // ---- the default return value ----

    @Override
    public double defaultReturnValue() {
        return defaultReturnValue;
    }

    /**
     * Sets the value that a lookup of a key that is not in the map returns. It is not a stored value: no entry is made
     * or changed.
     */
    @Override
    public void defaultReturnValue(double value) {
        defaultReturnValue = value;
    }

    // ---- reads ----

    /**
     * Returns the value of the key, or the default return value if the key is not in the map; one lock-free lookup.
     */
    @Override
    public double get(int key) {
        return findEntryValue(key, defaultReturnValue);
    }

    /**
     * Returns the value of the key, or {@code defaultValue} if the key is not in the map, however the value of a
     * present key compares to the default return value; one lock-free lookup.
     */
    @Override
    public double getOrDefault(int key, double defaultValue) {
        return findEntryValue(key, defaultValue);
    }

    @Override
    public boolean containsKey(int key) {
        return containsEntry(key);
    }

    /**
     * Returns whether some key is mapped to the value, by a scan of the whole table; weakly consistent.
     */
    @Override
    public boolean containsValue(double value) {
        return containsEntryValue(value);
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

    // ---- writes, one atomic operation of the base each ----

    /**
     * Associates the value with the key and returns the value the key had, or the default return value if it had none.
     */
    @Override
    public double put(int key, double value) {
        return putEntryValue(key, value, false, defaultReturnValue);
    }

    /**
     * Associates the value with the key if the key is not in the map; returns the value the key had, or the default
     * return value if it had none. Atomic: of any number of threads that call it for one key, exactly one enters its
     * value.
     */
    @Override
    public double putIfAbsent(int key, double value) {
        return putEntryValue(key, value, true, defaultReturnValue);
    }

    /**
     * Puts every entry of the other map into this one; each put is atomic, the whole is not, and the other map is read
     * by its own traversal.
     *
     * @throws NullPointerException if a key or a value of a map that is not a fastutil map is null
     */
    @Override
    public void putAll(Map<? extends Integer, ? extends Double> map) {
        if (map instanceof Int2DoubleMap primitiveMap) {
            putPrimitiveEntries(primitiveMap);
        } else {
            putBoxedEntries(map);
        }
    }

    /**
     * Removes the key and returns the value it had, or the default return value if it had none.
     */
    @Override
    public double remove(int key) {
        return removeEntryValue(key, defaultReturnValue);
    }

    /**
     * Removes the key if it is mapped to the value; returns whether it was removed. Atomic.
     */
    @Override
    public boolean remove(int key, double value) {
        return removeEntry(key, value);
    }

    /**
     * Replaces the value of the key if it has one; returns the value it had, or the default return value if it had
     * none. Atomic.
     */
    @Override
    public double replace(int key, double value) {
        return replaceEntryValue(key, value, defaultReturnValue);
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is {@code oldValue}; returns whether it was replaced.
     * Atomic.
     */
    @Override
    public boolean replace(int key, double oldValue, double newValue) {
        return replaceEntry(key, oldValue, newValue);
    }

    /**
     * Adds the increment to the value of the key and returns the value the key had, or the default return value if it
     * had none, in which case the key is entered with the default return value plus the increment, as in fastutil's
     * open hash map. Atomic per key: the sum of the increments of any number of threads is exact.
     */
    public double addTo(int key, double increment) {
        final double defaultValue = defaultReturnValue;
        if (isZero(defaultValue)) {
            return getAndAddToEntry(key, increment, defaultValue);
        }
        // the base enters an absent key with zero plus the increment; a default return value that is not zero needs
        // the increment added to it, which the one atomic call of the optional form expresses
        return previousOptionalOf(key, current -> OptionalDouble.of(current.orElse(defaultValue) + increment))
                .orElse(defaultValue);
    }

    /**
     * Removes every entry; not atomic as a whole, so a concurrent reader sees some entries removed and some not.
     */
    @Override
    public void clear() {
        clearEntries();
    }

    /**
     * Replaces the value of every entry by the function's result; each replacement is atomic, and the function may
     * run more than once for a key that another thread writes at the same time.
     *
     * @throws NullPointerException if the function returns null
     */
    @Override
    public void replaceAll(BiFunction<? super Integer, ? super Double, ? extends Double> function) {
        replaceAllEntries((key, value) -> function.apply(key, value));
    }

    // ---- the compute family of fastutil ----

    /**
     * If the key has no value, enters the function's result; returns the value of the key afterwards. The function
     * runs at most once, under the lock of the bucket, and must be short and must not write this map.
     */
    @Override
    public double computeIfAbsent(int key, IntToDoubleFunction mappingFunction) {
        return computeEntryIfAbsent(key, mappingFunction);
    }

    /**
     * If the key has no value and the function has one for it, enters that value; returns the value of the key
     * afterwards, or the default return value if the key stays absent. The function runs at most once, under the lock
     * of the bucket, and must be short and must not write this map.
     */
    @Override
    public double computeIfAbsent(int key, Int2DoubleFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        final double defaultValue = defaultReturnValue;
        return changeOptionalOf(key,
                current -> current.isPresent() ? current : optionalMappedBy(mappingFunction, key))
                .orElse(defaultValue);
    }

    /**
     * If the key has no value, enters the function's result unless it is null; returns the value of the key
     * afterwards, or the default return value if the key stays absent. The function runs at most once, under the lock
     * of the bucket, and must be short and must not write this map.
     */
    @Override
    public double computeIfAbsentNullable(int key,
            IntFunction<? extends @Nullable Double> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        final double defaultValue = defaultReturnValue;
        return changeOptionalOf(key,
                current -> current.isPresent() ? current : optionalOf(mappingFunction.apply(key)))
                .orElse(defaultValue);
    }

    /**
     * If the key has a value, replaces it by the function's result, or removes the key if the result is null; returns
     * the new value, or the default return value if the key was absent or was removed. The function runs at most
     * once, under the lock of the bucket, and must be short and must not write this map.
     */
    @Override
    public double computeIfPresent(int key,
            BiFunction<? super Integer, ? super Double, ? extends @Nullable Double> remappingFunction) {
        final double defaultValue = defaultReturnValue;
        return computeIfPresentOptionalOf(key, remappingFunction).orElse(defaultValue);
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent; a null result
     * removes the key or leaves it absent. Returns the new value, or the default return value if the key has none
     * afterwards. The function runs at most once, under the lock of the bucket, and must be short and must not write
     * this map.
     */
    @Override
    public double compute(int key,
            BiFunction<? super Integer, ? super @Nullable Double, ? extends @Nullable Double>
                    remappingFunction) {
        final double defaultValue = defaultReturnValue;
        return computeOptionalOf(key, remappingFunction).orElse(defaultValue);
    }

    /**
     * If the key has no value, enters {@code value}; otherwise replaces its value by the function's result applied to
     * the old value and {@code value}, or removes the key if the result is null. Returns the new value, or the default
     * return value if the key was removed. The function runs at most once, under the lock of the bucket, and must be
     * short and must not write this map.
     */
    @Override
    public double merge(int key, double value,
            BiFunction<? super Double, ? super Double, ? extends @Nullable Double>
                    remappingFunction) {
        final double defaultValue = defaultReturnValue;
        return mergeOptionalOf(key, value, remappingFunction).orElse(defaultValue);
    }

    /**
     * If the key has no value, enters {@code value}; otherwise replaces its value by the function's result applied to
     * the old value and {@code value}. Returns the new value. The function runs at most once, under the lock of the
     * bucket, and must be short and must not write this map.
     */
    @Override
    public double mergeDouble(int key, double value, DoubleBinaryOperator remappingFunction) {
        return mergeEntry(key, value, remappingFunction);
    }

    // ---- the boxed methods of java.util.Map, each one atomic operation of the base ----

    /**
     * Associates the value with the key and returns the value the key had, null if it had none. Nothing changes if an
     * argument is null.
     *
     * @throws NullPointerException if the key or the value is null
     */
    @Override
    @Deprecated
    @Nullable
    public Double put(Integer key, Double value) {
        Objects.requireNonNull(key, "key");
        final OptionalDouble replacement = requiredOptionalOf(value);
        return boxedOrNull(previousOptionalOf(key, current -> replacement));
    }

    /**
     * Returns the value of the key, null if the key is not in the map or is null; one lock-free lookup.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Integer}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public Double get(@Nullable Object key) {
        if (key == null) {
            return null;
        }
        return boxedOrNull(findEntryOptional(castToBoxedKey(key)));
    }

    /**
     * Returns the value of the key, or {@code defaultValue} if the key is not in the map or is null; one lock-free
     * lookup.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Integer}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public Double getOrDefault(@Nullable Object key, @Nullable Double defaultValue) {
        if (key == null) {
            return defaultValue;
        }
        final OptionalDouble found = findEntryOptional(castToBoxedKey(key));
        if (found.isPresent()) {
            return Double.valueOf(found.getAsDouble());
        }
        return defaultValue;
    }

    /**
     * Removes the key and returns the value it had, null if it had none or the key is null.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Integer}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public Double remove(@Nullable Object key) {
        if (key == null) {
            return null;
        }
        return boxedOrNull(previousOptionalOf(castToBoxedKey(key), current -> OptionalDouble.empty()));
    }

    /**
     * Associates the value with the key if the key is not in the map; returns the value the key had, null if it had
     * none. Atomic. As in fastutil's maps, a null value is rejected only where it would be stored, that is when the key
     * is not in the map.
     *
     * @throws NullPointerException if the key is null, or the value is null and the key is not in the map
     */
    @Override
    @Deprecated
    @Nullable
    public Double putIfAbsent(Integer key, Double value) {
        Objects.requireNonNull(key, "key");
        return boxedOrNull(previousOptionalOf(key,
                current -> current.isPresent() ? current : requiredOptionalOf(value)));
    }

    /**
     * Removes the key if it is mapped to the value; returns whether it was removed. A null key, and a null value or a
     * value of another type, are not in the map. Atomic.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Integer}, as in fastutil's maps
     */
    @Override
    @Deprecated
    public boolean remove(@Nullable Object key, @Nullable Object value) {
        if (key == null) {
            return false;
        }
        final Integer typedKey = castToBoxedKey(key);
        if (value instanceof Double typedValue) {
            return removeEntry(typedKey, typedValue);
        }
        return false;
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is {@code oldValue}; returns whether it was replaced.
     * Atomic. A null key or a null old value matches nothing and gives false; as in fastutil's maps, a null new value
     * is rejected only where it would be stored, that is when the key has the old value.
     *
     * @throws NullPointerException if the new value is null and the key has the old value
     */
    @Override
    @Deprecated
    public boolean replace(Integer key, Double oldValue, Double newValue) {
        if (key == null || oldValue == null) {
            return false;
        }
        if (newValue == null) {
            return rejectNullReplacementIfMatching(key, oldValue);
        }
        return replaceEntry(key, oldValue, newValue);
    }

    /**
     * Replaces the value of the key if it has one; returns the value it had, null if it had none or the key is null.
     * Atomic. As in fastutil's maps, a null value is rejected only where it would be stored, that is when the key is
     * in the map.
     *
     * @throws NullPointerException if the value is null and the key is in the map
     */
    @Override
    @Deprecated
    @Nullable
    public Double replace(Integer key, Double value) {
        if (key == null) {
            return null;
        }
        return boxedOrNull(previousOptionalOf(key,
                current -> current.isPresent() ? requiredOptionalOf(value) : current));
    }

    /**
     * If the key has no value, enters the function's result unless it is null; returns the value of the key
     * afterwards, null if there is none. The function runs at most once, under the lock of the bucket, and must be
     * short and must not write this map. As in fastutil's maps, a null key is given to the function, which is called
     * outside any lock then, and the call fails if the function returns a value for it.
     *
     * @throws NullPointerException if the function is null, or the key is null and the function returns a value
     */
    @Override
    @Deprecated
    @Nullable
    public Double computeIfAbsent(Integer key,
            Function<? super Integer, ? extends @Nullable Double> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        if (key == null) {
            return resultForNullKey(mappingFunction.apply(key));
        }
        return boxedOrNull(changeOptionalOf(key,
                current -> current.isPresent() ? current : optionalOf(mappingFunction.apply(key))));
    }

    /**
     * If the key has a value, replaces it by the function's result, or removes the key if the result is null; returns
     * the new value, null if there is none or the key is null. The function runs at most once, under the lock of the
     * bucket, and must be short and must not write this map.
     *
     * @throws NullPointerException if the function is null
     */
    @Override
    @Deprecated
    @Nullable
    public Double computeIfPresent(Integer key,
            BiFunction<? super Integer, ? super Double, ? extends @Nullable Double> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (key == null) {
            return null;
        }
        return boxedOrNull(computeIfPresentOptionalOf(key, remappingFunction));
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent; a null result
     * removes the key or leaves it absent. Returns the new value, null if there is none. The function runs at most
     * once, under the lock of the bucket, and must be short and must not write this map. As in fastutil's maps, a null
     * key is given to the function with a null value, which is called outside any lock then, and the call fails if the
     * function returns a value for it.
     *
     * @throws NullPointerException if the function is null, or the key is null and the function returns a value
     */
    @Override
    @Deprecated
    @Nullable
    public Double compute(Integer key,
            BiFunction<? super Integer, ? super @Nullable Double, ? extends @Nullable Double>
                    remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (key == null) {
            return resultForNullKey(remappingFunction.apply(key, null));
        }
        return boxedOrNull(computeOptionalOf(key, remappingFunction));
    }

    /**
     * If the key has no value, enters {@code value}; otherwise replaces its value by the function's result applied to
     * the old value and {@code value}, or removes the key if the result is null. Returns the new value, null if there
     * is none. The function runs at most once, under the lock of the bucket, and must be short and must not write this
     * map.
     *
     * @throws NullPointerException if the function, the key or the value is null
     */
    @Override
    @Deprecated
    @Nullable
    public Double merge(Integer key, Double value,
            BiFunction<? super Double, ? super Double, ? extends @Nullable Double>
                    remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(key, "key");
        return boxedOrNull(mergeOptionalOf(key, value, remappingFunction));
    }

    /**
     * Casts the key of a method of {@code Map} that takes an {@code Object} to the boxed key type, which is what
     * fastutil's maps do: a key of another type throws {@code ClassCastException}. The type system cannot express it.
     */
    private static Integer castToBoxedKey(Object key) {
        return (Integer) key;
    }

    /**
     * The result of {@code computeIfAbsent} and {@code compute} for a null key whose function returned
     * {@code result}: the defaults of {@code Map} find no value, call the function with the null key and fail when
     * they put a result that is not null; a null result is returned as it is.
     */
    @Nullable
    private static Double resultForNullKey(@Nullable Double result) {
        if (result != null) {
            throw new NullPointerException("key must not be null");
        }
        return null;
    }

    /**
     * The case of {@code replace(key, oldValue, null)}: the default of {@code Map} finds the old value and then fails
     * to put null, so it throws only if the key has the old value, and changes nothing either way. One atomic call.
     */
    private boolean rejectNullReplacementIfMatching(int key, double expectedValue) {
        previousOptionalOf(key, current -> {
            if (current.isPresent() && sameValue(current.getAsDouble(), expectedValue)) {
                throw new NullPointerException("newValue must not be null");
            }
            return current;
        });
        return false;
    }

    // ---- the shapes the compute family shares, each one call of computeEntryOptional ----

    private OptionalDouble changeOptionalOf(int key, UnaryOperator<OptionalDouble> change) {
        return computeEntryOptional(key, (ignoredKey, current) -> change.apply(current));
    }

    /**
     * Applies the change to the value of the key in one atomic call and returns what the key had before it, an empty
     * optional if it had none.
     */
    private OptionalDouble previousOptionalOf(int key, UnaryOperator<OptionalDouble> change) {
        final AtomicReference<OptionalDouble> previous = new AtomicReference<>(OptionalDouble.empty());
        changeOptionalOf(key, current -> {
            previous.set(current);
            return change.apply(current);
        });
        return previous.get();
    }

    private OptionalDouble computeOptionalOf(int key,
            BiFunction<? super Integer, ? super @Nullable Double, ? extends @Nullable Double>
                    remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return changeOptionalOf(key, current -> optionalOf(remappingFunction.apply(key, boxedOrNull(current))));
    }

    private OptionalDouble computeIfPresentOptionalOf(int key,
            BiFunction<? super Integer, ? super Double, ? extends @Nullable Double> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return changeOptionalOf(key, current -> current.isPresent()
                ? optionalOf(remappingFunction.apply(key, Double.valueOf(current.getAsDouble())))
                : current);
    }

    private OptionalDouble mergeOptionalOf(int key, double value,
            BiFunction<? super Double, ? super Double, ? extends @Nullable Double>
                    remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return changeOptionalOf(key, current -> current.isPresent()
                ? optionalOf(remappingFunction.apply(Double.valueOf(current.getAsDouble()), value))
                : OptionalDouble.of(value));
    }

    private static OptionalDouble optionalMappedBy(Int2DoubleFunction function, int key) {
        if (function.containsKey(key)) {
            return OptionalDouble.of(function.get(key));
        }
        return OptionalDouble.empty();
    }

    private static OptionalDouble requiredOptionalOf(@Nullable Double value) {
        return OptionalDouble.of(Objects.requireNonNull(value, "value"));
    }

    private static OptionalDouble optionalOf(@Nullable Double value) {
        if (value == null) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(value);
    }

    @Nullable
    private static Double boxedOrNull(OptionalDouble optional) {
        if (optional.isEmpty()) {
            return null;
        }
        return Double.valueOf(optional.getAsDouble());
    }

    private static boolean isZero(double value) {
        return Double.doubleToRawLongBits(value) == 0L;
    }

    /**
     * Returns whether the two values are the same value as the table compares them: a double by its bit pattern, as
     * fastutil's maps do.
     */
    static boolean sameValue(double first, double second) {
        return Double.doubleToRawLongBits(first) == Double.doubleToRawLongBits(second);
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
    public FastutilInt2DoubleConcurrentHashMap clone() {
        final FastutilInt2DoubleConcurrentHashMap copy = new FastutilInt2DoubleConcurrentHashMap(this, policy());
        copy.defaultReturnValue = defaultReturnValue;
        return copy;
    }

    // ---- what the views call, each one call of the base ----

    /**
     * Returns the weakly consistent iterator over the keys that the iterators of the views walk.
     */
    PrimitiveIterator.OfInt keyIterator() {
        return newKeyIterator();
    }

    /**
     * Returns the value of the key, an empty optional if the key is not in the map; one lock-free lookup.
     */
    OptionalDouble valueOfKey(int key) {
        return findEntryOptional(key);
    }

    /**
     * Removes the key if it is in the map, whatever its value; returns whether it was removed. Atomic.
     */
    boolean removeKeyIfPresent(int key) {
        return removeEntry(key);
    }

    /**
     * Removes the key only if it still has the value, as the table compares values; returns whether it was removed.
     * Atomic.
     */
    boolean removeKeyIfValue(int key, double value) {
        return removeEntry(key, value);
    }

    /**
     * Returns whether the key is in the map with the value, as the table compares values; one lock-free lookup.
     */
    boolean containsKeyWithValue(int key, double value) {
        final OptionalDouble found = valueOfKey(key);
        return found.isPresent() && sameValue(found.getAsDouble(), value);
    }

    // ---- views, live and created on each call ----

    @Override
    public IntSet keySet() {
        return new Int2DoubleMapKeySet(this);
    }

    @Override
    public DoubleCollection values() {
        return new Int2DoubleMapValues(this);
    }

    @Override
    public Int2DoubleMap.FastEntrySet int2DoubleEntrySet() {
        return new Int2DoubleMapEntrySet(this);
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
        if (other instanceof FastutilInt2DoubleConcurrentHashMap that) {
            return hasSameEntriesAs(that);
        }
        if (other instanceof Int2DoubleMap that) {
            return sameEntriesAsPrimitiveMap(that);
        }
        return other instanceof Map<?, ?> that && sameEntriesAsMap(that);
    }

    private boolean sameEntriesAsPrimitiveMap(Int2DoubleMap that) {
        if (entryCount() != that.size()) {
            return false;
        }
        return forEachEntryWhile((key, value) -> that.containsKey(key) && sameValue(that.get(key), value));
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
        if (entry.getKey() instanceof Integer key && entry.getValue() instanceof Double value) {
            final OptionalDouble found = findEntryOptional(key);
            return found.isPresent() && sameValue(found.getAsDouble(), value);
        }
        return false;
    }

    /**
     * Returns the sum of {@code key ^ value} over the entries, with the hash codes of the boxed types, as fastutil's
     * maps do; one weakly consistent traversal.
     */
    @Override
    public int hashCode() {
        // the sum of the base uses Double.hashCode, which turns every NaN into the canonical one; fastutil's maps fold
        // the raw bits, so the sum is made here
        final AtomicInteger total = new AtomicInteger();
        forEachEntry((key, value) -> total.addAndGet(entryHashCode(key, value)));
        return total.get();
    }

    /**
     * Returns the hash code of one entry as fastutil's entries and maps have it: the hash code of the key XOR that of
     * the value, where the hash code of a double is the fold of its raw bits.
     */
    static int entryHashCode(int key, double value) {
        return Integer.hashCode(key) ^ Long.hashCode(Double.doubleToRawLongBits(value));
    }

    /**
     * Returns {@code {key=>value, key=>value}}, the format of fastutil's maps; the order of the entries is not defined.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        forEachEntry((key, value) -> appendEntry(text, key, value));
        return text.append('}').toString();
    }

    private static void appendEntry(StringBuilder text, int key, double value) {
        if (text.length() > 1) {
            text.append(", ");
        }
        text.append(key).append("=>").append(value);
    }

    // ---- serialization ----

    /**
     * Gives the serial form access to the protected writeEntries of the base.
     */
    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        writeEntries(stream);
    }

    /**
     * Gives the serial form access to the protected readEntries of the base.
     */
    void readSerialForm(ObjectInputStream stream) throws IOException {
        readEntries(stream);
    }

    /**
     * Replaces this map in a stream by a proxy that writes its table policy, its default return value and its
     * entries. The policy is a final field that a constructor sets, so the map itself could not read it back; the
     * proxy builds the map with it.
     */
    private Object writeReplace() {
        return new FastutilInt2DoubleConcurrentHashMapSerialForm(this);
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
