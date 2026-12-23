// Generated; do not edit by hand.

package org.j4work.collections.primitive.map;

import java.util.Iterator;
import java.util.Map;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import org.j4work.function.LongObjectConsumer;
import org.j4work.function.LongObjectPredicate;
import org.j4work.function.LongObjectToObjectFunction;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.jspecify.annotations.Nullable;

/**
 * A map from {@code long} keys to object values. It does not extend {@code java.util.Map} and has no boxed overload:
 * a primitive collection that did would autobox silently, so a primitive collection has its own interface with
 * primitive signatures. Values are never null.
 *
 * <p>This interface declares every operation of the kind and promises nothing about use by several threads: whether
 * a map may be shared, and what a reader sees of a concurrent update, is stated by {@code ConcurrentLongObjectMap}
 * and by the implementing class. An implementation states its iteration order; none is promised here.
 *
 * <p>Two maps are equal when both are {@code LongObjectMap}s with the same keys, each mapped to equal values (by
 * {@code Objects.equals}), whatever their classes. The hash code is the sum, over the mappings, of the key's
 * {@code Long.hashCode} XOR the value's {@code Objects.hashCode}, which is what {@code java.util.Map} defines, so
 * two implementations with the same content have the same hash code.
 *
 * @param <V> the value type; values are never null
 */
public interface LongObjectMap<V> {

    // ---- lookups ----

    /**
     * Returns the value of the key, or null if the key is not in the map.
     */
    @Nullable
    V get(long key);

    /**
     * Returns the value of the key, or {@code defaultValue} if the key is not in the map.
     */
    @Nullable
    V getOrDefault(long key, @Nullable V defaultValue);

    /**
     * Returns whether the key is in the map.
     */
    boolean containsKey(long key);

    /**
     * Returns whether some key is mapped to a value equal to {@code value}; may examine every mapping.
     */
    boolean containsValue(Object value);

    // ---- insertion ----

    /**
     * Associates the value with the key; returns the previous value, or null if there was none.
     */
    @Nullable
    V put(long key, V value);

    /**
     * Associates the value with the key unless the key has one; returns the value the key had, or null if none.
     */
    @Nullable
    V putIfAbsent(long key, V value);

    /**
     * Puts every mapping of the source into this map, as by {@link #put}. A mapping of this map whose key is not in
     * the source is left as it is.
     */
    void putAll(LongObjectMap<? extends V> source);

    /**
     * Puts the mapping of each key to the value at the same index, as by {@link #put}, in index order; a key that
     * occurs twice ends with the later value. The operation is not promised to be atomic as a whole: a concurrent
     * reader of a concurrent implementation may see the entries arrive one by one, unless the implementing class says
     * that the operation takes effect at once. A null value is rejected as it is met: the entries before it stay
     * entered.
     *
     * @param keys the keys
     * @param values the values, one per key
     * @throws NullPointerException if an array is null or {@code values} holds a null
     * @throws IllegalArgumentException if the arrays differ in length
     */
    void putAll(long[] keys, V[] values);

    /**
     * Puts every mapping of the source into this map, unboxing each key, as by {@link #put}. The operation is
     * not promised to be atomic as a whole: a concurrent reader of a concurrent implementation may see the entries
     * arrive one by one, unless the implementing class says that the operation takes effect at once. A null key or
     * value is rejected as it is met: the entries before it stay entered.
     *
     * @param source the mappings to put
     * @throws NullPointerException if the source is null or holds a null key or a null value
     */
    void putAll(Map<? extends Long, ? extends V> source);

    // ---- removal and replacement ----

    /**
     * Removes the key; returns its value, or null if the key was not in the map.
     */
    @Nullable
    V remove(long key);

    /**
     * Removes the key if it is mapped to a value equal to {@code value}; returns whether it did.
     */
    boolean remove(long key, Object value);

    /**
     * Replaces the value of the key if it has one; returns the previous value, or null if the key was absent.
     */
    @Nullable
    V replace(long key, V value);

    /**
     * Replaces the value of the key by {@code newValue} if it is {@code oldValue}; returns whether it did.
     */
    boolean replace(long key, V oldValue, V newValue);

    // ---- compute family ----

    /**
     * If the key has no value, computes one with the function and enters it unless it is null; returns the value the
     * key has afterwards (null if the function returned null).
     */
    @Nullable
    V computeIfAbsent(long key, LongFunction<? extends V> mappingFunction);

    /**
     * If the key has a value, computes a new one from the key and the current value; the mapping is removed if the
     * function returns null. Returns the new value, or null if the key was absent or was removed.
     */
    @Nullable
    V computeIfPresent(long key, LongObjectToObjectFunction<? super V, ? extends @Nullable V> remappingFunction);

    /**
     * Computes a new value from the key and its current value, which is null if the key is absent; the mapping is
     * removed (or not made) if the function returns null. Returns the new value, or null if there is none.
     */
    @Nullable
    V compute(long key, LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> remappingFunction);

    /**
     * If the key has no value, associates it with {@code value}; otherwise replaces its value by the result of the
     * function applied to the old value and {@code value}, or removes the mapping if that is null. Returns the new
     * value, or null if the mapping was removed.
     */
    @Nullable
    V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction);

    // ---- size, iteration, whole-map operations ----

    /**
     * Returns the number of mappings.
     */
    int size();

    /**
     * Returns whether the map has no mappings.
     */
    boolean isEmpty();

    /**
     * Removes every mapping.
     */
    void clear();

    /**
     * Returns the keys in a new array, in the iteration order of the implementation, from one traversal that is
     * weakly consistent where the implementation is concurrent: the array holds exactly the keys that traversal met,
     * and {@link #size} is only the first estimate of its length. The values come from {@link #valuesToArray}, a
     * second traversal, so the two arrays are index-aligned only if the map is not modified between the calls; to read
     * keys with their values, use {@link #forEach}.
     */
    long[] keysToArray();

    /**
     * Writes the values into the given array, in the iteration order of the implementation, from one traversal that
     * is weakly consistent where the implementation is concurrent, and returns it, under the contract of
     * {@link java.util.Collection#toArray(Object[])}: if the array is long enough, the values are at the front and a
     * null follows the last of them, when the array has room for it; otherwise a new array of the same runtime type is
     * returned, exactly as long as the number of values the traversal met. Where the implementation is concurrent, an
     * array that was long enough for {@link #size} can still prove too short when the map grows during the traversal:
     * the values met until then may already have been written into it, and the new array that is returned holds every
     * value the traversal met. The keys come from {@link #keysToArray}, a second traversal, so the two arrays are
     * index-aligned only if the map is not modified between the calls; to read keys with their values, use
     * {@link #forEach}.
     *
     * @param into the array to fill, if it is long enough
     * @throws NullPointerException if the array is null
     */
    V[] valuesToArray(V[] into);

    /**
     * Performs the action on every mapping, in the iteration order of the implementation.
     */
    void forEach(LongObjectConsumer<? super V> action);

    /**
     * Tests every mapping, in the iteration order of the implementation, until the predicate returns false. Returns
     * true if the predicate accepted every mapping seen (the walk ran to the end), false if it stopped the walk.
     */
    boolean forEachWhile(LongObjectPredicate<? super V> predicate);

    /**
     * Removes every mapping the predicate accepts; returns whether any was removed.
     */
    boolean removeIf(LongObjectPredicate<? super V> filter);

    /**
     * Replaces the value of every mapping by the result of the function applied to its key and value.
     */
    void replaceAll(LongObjectToObjectFunction<? super V, ? extends V> function);

    /**
     * Returns an iterator over the keys, without boxing them; it cannot remove.
     */
    PrimitiveIterator.OfLong keyIterator();

    /**
     * Returns an iterator over the values; it cannot remove.
     */
    Iterator<V> valueIterator();

    /**
     * Returns a sequential stream of the keys, in the iteration order of the implementation, without boxing them;
     * {@code parallel()} of the stream makes it split. What the stream shows of an update made while it runs is stated
     * by the implementing class. The stream is bound to the map when this method is called.
     */
    EnhancedLongStream keyStream();

    /**
     * Returns a sequential stream of the values, in the iteration order of the implementation; {@code parallel()} of
     * the stream makes it split. What the stream shows of an update made while it runs is stated by the implementing
     * class. The stream is bound to the map when this method is called.
     */
    Stream<V> valueStream();

    /**
     * Returns a sequential stream of what {@code mapper} returns for each key with its value, in the iteration order of
     * the implementation, with no entry object made for a mapping.
     *
     * <p>The function is called once for each mapping the traversal meets, during the terminal operation of the stream
     * and not when this method is called, and outside any lock. A null result is an element of the stream, as with
     * {@code Stream.map}. {@code parallel()} of the stream makes it split. What the stream shows of an update made
     * while it runs is stated by the implementing class. The stream is bound to the map when this method is called.
     *
     * @param mapper the function applied to each key with its value
     * @param <T> the element type of the stream
     * @return the stream of the results of {@code mapper}
     * @throws NullPointerException if {@code mapper} is null
     */
    <T> Stream<T> stream(LongObjectToObjectFunction<? super V, ? extends T> mapper);

    /**
     * Returns the hash code of the map: the sum, over its mappings, of the key's {@code Long.hashCode} XOR the
     * value's {@code hashCode}, which is what a {@code Map<Long, V>} with the same mappings returns.
     */
    @Override
    int hashCode();

    /**
     * Returns the mappings as {@code {key=value, key=value}}, as a {@code Map} does.
     */
    @Override
    String toString();

    /**
     * Returns whether the other object implements {@code LongObjectMap} and has the same keys mapped to equal values
     * (by {@code Objects.equals}), whatever its class. A {@code java.util.Map} is never equal: equality between a
     * primitive map and a boxed one would need the boxing the interface exists to avoid.
     */
    @Override
    boolean equals(@Nullable Object other);
}
