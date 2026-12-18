// Generated; do not edit by hand.

package org.j4work.collections.primitive.map;

import java.util.Map;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.function.LongToIntFunction;
import java.util.function.IntBinaryOperator;
import org.j4work.function.LongIntConsumer;
import org.j4work.function.LongIntPredicate;
import org.j4work.function.LongIntToIntFunction;
import org.j4work.function.LongIntToObjectFunction;
import org.j4work.function.LongObjectToObjectFunction;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.jspecify.annotations.Nullable;

/**
 * A map from {@code long} keys to {@code int} values. It does not extend {@code java.util.Map} and has no boxed
 * overload: a primitive collection that did would autobox silently, so a primitive collection has its own interface
 * with primitive signatures.
 *
 * <p>This interface declares every operation of the kind and promises nothing about use by several threads: whether
 * a map may be shared, and what a reader sees of a concurrent update, is stated by {@code ConcurrentLongIntMap}
 * and by the implementing class. An implementation states its iteration order; none is promised here.
 *
 * <p><b>The {@code int} surface.</b> A primitive value cannot be null, so nothing in this interface passes or
 * returns null, and "absent" is never a value of the map's own choosing. Where the JDK map returns a value or null,
 * this interface has two methods: a boolean form that answers the yes-or-no question ({@code containsKey},
 * {@code put}, {@code putIfAbsent}, {@code remove}, {@code replace}), and a sentinel form named
 * {@code <verb>OrDefault} that returns the previous value with the caller's {@code absentValue} standing in for null.
 * There is no {@code get} without a default. The compute family has three tiers: always-mapping
 * ({@code computeIfAbsent}, {@code merge}, {@code updateValue}, {@code addAndGet}, {@code getAndAdd}), a per-call
 * sentinel that is the zero-allocation way to remove ({@code compute} and {@code computeIfPresent} with an
 * {@code absentValue}), and one that allocates optionals ({@code find}, {@code computeOptional}).
 *
 * <p>Two maps are equal when both are {@code LongIntMap}s with the same keys, each mapped to the same value,
 * whatever their classes. The hash code is the sum, over the mappings, of the key's {@code Long.hashCode} XOR the
 * value's {@code Integer.hashCode}, which is what {@code java.util.Map} defines, so two implementations with the
 * same content have the same hash code.
 */
public interface LongIntMap {

    // ---- lookups ----

    /**
     * Returns the value of the key, or {@code absentValue} if the key is not in the map. There is no {@code get}
     * without a default: a silent zero for a missing key is the trap this layer does not ship. The boolean sibling is
     * {@link #containsKey}.
     */
    int getOrDefault(long key, int absentValue);

    /**
     * Returns whether the key is in the map. The sentinel sibling is {@link #getOrDefault}.
     */
    boolean containsKey(long key);

    /**
     * Returns the value of the key, or an empty optional if it is not in the map; allocates one optional per call.
     */
    OptionalInt find(long key);

    /**
     * Returns whether some key is mapped to {@code value}; may examine every mapping.
     */
    boolean containsValue(int value);

    // ---- insertion ----

    /**
     * Associates the value with the key. The sibling that returns the previous value is {@link #putOrDefault}.
     */
    void put(long key, int value);

    /**
     * Associates the value with the key; returns the previous value, or {@code absentValue} if there was none.
     * {@link #put} does the same and returns nothing.
     */
    int putOrDefault(long key, int value, int absentValue);

    /**
     * Associates the value with the key unless the key has one; returns whether it did. The sentinel sibling is
     * {@link #putIfAbsentOrDefault}.
     */
    boolean putIfAbsent(long key, int value);

    /**
     * Associates the value with the key unless the key has one; returns the value the key had, or
     * {@code absentValue} if it had none (and the value was entered). The boolean sibling is {@link #putIfAbsent}.
     */
    int putIfAbsentOrDefault(long key, int value, int absentValue);

    /**
     * Puts every mapping of the source into this map, as by {@link #put}. A mapping of this map whose key is not in
     * the source is left as it is.
     */
    void putAll(LongIntMap source);

    /**
     * Puts the mapping of each key to the value at the same index, as by {@link #put}, in index order; a key that
     * occurs twice ends with the later value. The operation is not promised to be atomic as a whole: a concurrent
     * reader of a concurrent implementation may see the entries arrive one by one, unless the implementing class says
     * that the operation takes effect at once.
     *
     * @param keys the keys
     * @param values the values, one per key
     * @throws NullPointerException if an array is null
     * @throws IllegalArgumentException if the arrays differ in length
     */
    void putAll(long[] keys, int[] values);

    /**
     * Puts every mapping of the source into this map, unboxing each key and value, as by {@link #put}. The operation is
     * not promised to be atomic as a whole: a concurrent reader of a concurrent implementation may see the entries
     * arrive one by one, unless the implementing class says that the operation takes effect at once. A null key or
     * value is rejected as it is met: the entries before it stay entered.
     *
     * @param source the mappings to put
     * @throws NullPointerException if the source is null or holds a null key or a null value
     */
    void putAll(Map<? extends Long, ? extends Integer> source);

    // ---- removal and replacement ----

    /**
     * Removes the key; returns whether it was in the map. The sentinel sibling is {@link #removeOrDefault}.
     */
    boolean remove(long key);

    /**
     * Removes the key; returns its value, or {@code absentValue} if the key was not in the map. The boolean sibling is
     * {@link #remove(long)}; {@link #remove(long, int)} removes only a mapping that holds a given value.
     */
    int removeOrDefault(long key, int absentValue);

    /**
     * Removes the key if it is mapped to {@code value}; returns whether it did.
     * {@link #removeOrDefault} is the method that returns the removed value.
     */
    boolean remove(long key, int value);

    /**
     * Replaces the value of the key if it has one; returns whether it had. The sentinel sibling is
     * {@link #replaceOrDefault}.
     */
    boolean replace(long key, int value);

    /**
     * Replaces the value of the key if it has one; returns the previous value, or {@code absentValue} if the key was
     * absent. The boolean sibling is {@link #replace(long, int)}; {@link #replace(long, int, int)}
     * replaces only a mapping that holds a given value.
     */
    int replaceOrDefault(long key, int value, int absentValue);

    /**
     * Replaces the value of the key by {@code newValue} if it is {@code oldValue}; returns whether it did.
     * {@link #replaceOrDefault} is the method that returns the previous value.
     */
    boolean replace(long key, int oldValue, int newValue);

    // ---- compute family, tier 1: always mapping ----

    /**
     * If the key has no value, computes one with the function and enters it; returns the value the key has
     * afterwards.
     */
    int computeIfAbsent(long key, LongToIntFunction mappingFunction);

    /**
     * If the key has no value, associates it with {@code value}; otherwise replaces its value by the result of the
     * function applied to the old value and {@code value}. Returns the new value.
     */
    int merge(long key, int value, IntBinaryOperator remappingFunction);

    /**
     * Adds {@code delta} to the value of the key, an absent key counting as zero (the key is entered with the delta),
     * and returns the new value. The sibling that returns the value before the addition is {@link #getAndAdd}.
     */
    int addAndGet(long key, int delta);

    /**
     * Adds {@code delta} to the value of the key, an absent key counting as zero (the key is entered with the delta),
     * and returns the value before the addition (zero if the key was absent). The sibling that returns the new value
     * is {@link #addAndGet}.
     */
    int getAndAdd(long key, int delta);

    /**
     * Replaces the value of the key by the result of the function applied to the key and its value, which is
     * {@code initialIfAbsent} if the key is absent, and stores the result; returns it. The general read-modify-write
     * that always leaves a mapping. Its name and its first two parameters are those of Eclipse's {@code updateValue},
     * whose function takes the value alone, where this function takes the key and the value.
     */
    int updateValue(long key, int initialIfAbsent, LongIntToIntFunction remappingFunction);

    // ---- compute family, tier 2: a caller-chosen sentinel ----

    /**
     * Computes a new value from the key and its current value, which is {@code absentValue} if the key is absent;
     * the mapping is removed (or not made) if the function returns {@code absentValue}.
     * Returns the new value, or {@code absentValue} if there is none. A mapping that holds
     * {@code absentValue} is indistinguishable from absence inside the function. The call allocates no optional; the
     * sibling that tells absence from a value is {@link #computeOptional(long, LongObjectToObjectFunction)}.
     */
    int compute(long key, int absentValue, LongIntToIntFunction remappingFunction);

    /**
     * If the key has a value, computes a new one from the key and the current value; the mapping is removed if the
     * function returns {@code absentValue}. Returns the new value, or
     * {@code absentValue} if the key was absent (the function is then not called) or was removed.
     */
    int computeIfPresent(long key, int absentValue, LongIntToIntFunction remappingFunction);

    // ---- compute family, tier 3: complete information, allocates ----

    /**
     * Computes a new value from the key and its current value, an empty optional if the key is absent; an empty
     * optional from the function removes the mapping (or makes none). Returns the new value, or an empty optional if
     * there is none. The call allocates optionals, at least one per call; the allocation-free sibling is
     * {@link #compute(long, int, LongIntToIntFunction)}.
     */
    OptionalInt computeOptional(
            long key, LongObjectToObjectFunction<OptionalInt, OptionalInt> remappingFunction);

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
     * Returns the values in a new array, in the iteration order of the implementation, from one traversal that is
     * weakly consistent where the implementation is concurrent: the array holds exactly the values that traversal
     * met. The keys come from {@link #keysToArray}, a second traversal, so the two arrays are index-aligned only if
     * the map is not modified between the calls; to read keys with their values, use {@link #forEach}.
     */
    int[] valuesToArray();

    /**
     * Performs the action on every mapping, in the iteration order of the implementation.
     */
    void forEach(LongIntConsumer action);

    /**
     * Tests every mapping, in the iteration order of the implementation, until the predicate returns false. Returns
     * true if the predicate accepted every mapping seen (the walk ran to the end), false if it stopped the walk.
     */
    boolean forEachWhile(LongIntPredicate predicate);

    /**
     * Removes every mapping the predicate accepts; returns whether any was removed.
     */
    boolean removeIf(LongIntPredicate filter);

    /**
     * Replaces the value of every mapping by the result of the function applied to its key and value.
     */
    void replaceAll(LongIntToIntFunction function);

    /**
     * Returns an iterator over the keys, without boxing them; it cannot remove.
     */
    PrimitiveIterator.OfLong keyIterator();

    /**
     * Returns an iterator over the values, without boxing them; it cannot remove.
     */
    PrimitiveIterator.OfInt valueIterator();

    /**
     * Returns a sequential stream of the keys, in the iteration order of the implementation, without boxing them;
     * {@code parallel()} of the stream makes it split. What the stream shows of an update made while it runs is stated
     * by the implementing class. The stream is bound to the map when this method is called.
     */
    EnhancedLongStream keyStream();

    /**
     * Returns a sequential stream of the values, in the iteration order of the implementation, without boxing them;
     * {@code parallel()} of the stream makes it split. What the stream shows of an update made while it runs is stated
     * by the implementing class. The stream is bound to the map when this method is called.
     */
    EnhancedIntStream valueStream();

    /**
     * Returns a sequential stream of what {@code mapper} returns for each key with its value, in the iteration order of
     * the implementation, without boxing the key or the value and with no entry object made for a mapping.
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
    <T> Stream<T> stream(LongIntToObjectFunction<? extends T> mapper);

    /**
     * Returns the hash code of the map: the sum, over its mappings, of the key's {@code Long.hashCode} XOR the
     * value's {@code Integer.hashCode}, which is what a {@code Map<Long, Integer>} with the same mappings
     * returns.
     */
    @Override
    int hashCode();

    /**
     * Returns the mappings as {@code {key=value, key=value}}, as a {@code Map} does.
     */
    @Override
    String toString();

    /**
     * Returns whether the other object implements {@code LongIntMap} and has the same keys mapped to the same
     * values, whatever its class. A {@code java.util.Map} is never equal: equality between a
     * primitive map and a boxed one would need the boxing the interface exists to avoid.
     */
    @Override
    boolean equals(@Nullable Object other);
}
