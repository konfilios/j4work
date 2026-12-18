// Generated; do not edit by hand.

package org.j4work.collections.primitive.map;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.function.LongToDoubleFunction;
import java.util.function.DoubleBinaryOperator;
import org.j4work.function.LongDoubleConsumer;
import org.j4work.function.LongDoublePredicate;
import org.j4work.function.LongDoubleToDoubleFunction;
import org.j4work.function.LongDoubleToObjectFunction;
import org.j4work.function.LongObjectToObjectFunction;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.stream.EnhancedDoubleStream;
import org.jspecify.annotations.Nullable;

/**
 * A map from {@code long} keys to {@code double} values. It does not extend {@code java.util.Map} and has no boxed
 * overload: a primitive collection that did would autobox silently, so a primitive collection has its own interface
 * with primitive signatures.
 *
 * <p>This interface declares every operation of the kind and promises nothing about use by several threads: whether
 * a map may be shared, and what a reader sees of a concurrent update, is stated by {@code ConcurrentLongDoubleMap}
 * and by the implementing class. An implementation states its iteration order; none is promised here.
 *
 * <p><b>The {@code double} surface.</b> A primitive value cannot be null, so nothing in this interface passes or
 * returns null, and "absent" is never a value of the map's own choosing. Where the JDK map returns a value or null,
 * this interface has two methods: a boolean form that answers the yes-or-no question ({@code containsKey},
 * {@code put}, {@code putIfAbsent}, {@code remove}, {@code replace}), and a sentinel form named
 * {@code <verb>OrDefault} that returns the previous value with the caller's {@code absentValue} standing in for null.
 * There is no {@code get} without a default. The compute family has three tiers: always-mapping
 * ({@code computeIfAbsent}, {@code merge}, {@code updateValue}, {@code addAndGet}, {@code getAndAdd}), a per-call
 * sentinel that is the zero-allocation way to remove ({@code compute} and {@code computeIfPresent} with an
 * {@code absentValue}), and one that allocates optionals ({@code find}, {@code computeOptional}).
 *
 * <p>Two maps are equal when both are {@code LongDoubleMap}s with the same keys, each mapped to a value with the
 * same bit pattern ({@code Double.doubleToLongBits}, so {@code NaN} equals itself and {@code 0.0} differs from
 * {@code -0.0}), whatever their classes. The hash code is the sum, over the mappings, of the key's
 * {@code Long.hashCode} XOR the value's {@code Double.hashCode}, which is what {@code java.util.Map} defines,
 * so two implementations with the same content have the same hash code.
 */
public interface LongDoubleMap {

    // ---- lookups ----

    /**
     * Returns the value of the key, or {@code absentValue} if the key is not in the map. There is no {@code get}
     * without a default: a silent zero for a missing key is the trap this layer does not ship. The boolean sibling is
     * {@link #containsKey}.
     */
    double getOrDefault(long key, double absentValue);

    /**
     * Returns whether the key is in the map. The sentinel sibling is {@link #getOrDefault}.
     */
    boolean containsKey(long key);

    /**
     * Returns the value of the key, or an empty optional if it is not in the map; allocates one optional per call.
     */
    OptionalDouble find(long key);

    /**
     * Returns whether some key is mapped to {@code value} (by bit pattern); may examine every mapping.
     */
    boolean containsValue(double value);

    // ---- insertion ----

    /**
     * Associates the value with the key. The sibling that returns the previous value is {@link #putOrDefault}.
     */
    void put(long key, double value);

    /**
     * Associates the value with the key; returns the previous value, or {@code absentValue} if there was none.
     * {@link #put} does the same and returns nothing.
     */
    double putOrDefault(long key, double value, double absentValue);

    /**
     * Associates the value with the key unless the key has one; returns whether it did. The sentinel sibling is
     * {@link #putIfAbsentOrDefault}.
     */
    boolean putIfAbsent(long key, double value);

    /**
     * Associates the value with the key unless the key has one; returns the value the key had, or
     * {@code absentValue} if it had none (and the value was entered). The boolean sibling is {@link #putIfAbsent}.
     */
    double putIfAbsentOrDefault(long key, double value, double absentValue);

    /**
     * Puts every mapping of the source into this map, as by {@link #put}. A mapping of this map whose key is not in
     * the source is left as it is.
     */
    void putAll(LongDoubleMap source);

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
    void putAll(long[] keys, double[] values);

    /**
     * Puts every mapping of the source into this map, unboxing each key and value, as by {@link #put}. The operation is
     * not promised to be atomic as a whole: a concurrent reader of a concurrent implementation may see the entries
     * arrive one by one, unless the implementing class says that the operation takes effect at once. A null key or
     * value is rejected as it is met: the entries before it stay entered.
     *
     * @param source the mappings to put
     * @throws NullPointerException if the source is null or holds a null key or a null value
     */
    void putAll(Map<? extends Long, ? extends Double> source);

    // ---- removal and replacement ----

    /**
     * Removes the key; returns whether it was in the map. The sentinel sibling is {@link #removeOrDefault}.
     */
    boolean remove(long key);

    /**
     * Removes the key; returns its value, or {@code absentValue} if the key was not in the map. The boolean sibling is
     * {@link #remove(long)}; {@link #remove(long, double)} removes only a mapping that holds a given value.
     */
    double removeOrDefault(long key, double absentValue);

    /**
     * Removes the key if it is mapped to {@code value} (by bit pattern); returns whether it did.
     * {@link #removeOrDefault} is the method that returns the removed value.
     */
    boolean remove(long key, double value);

    /**
     * Replaces the value of the key if it has one; returns whether it had. The sentinel sibling is
     * {@link #replaceOrDefault}.
     */
    boolean replace(long key, double value);

    /**
     * Replaces the value of the key if it has one; returns the previous value, or {@code absentValue} if the key was
     * absent. The boolean sibling is {@link #replace(long, double)}; {@link #replace(long, double, double)}
     * replaces only a mapping that holds a given value.
     */
    double replaceOrDefault(long key, double value, double absentValue);

    /**
     * Replaces the value of the key by {@code newValue} if it is {@code oldValue} (by bit pattern); returns whether
     * it did.
     * {@link #replaceOrDefault} is the method that returns the previous value.
     */
    boolean replace(long key, double oldValue, double newValue);

    // ---- compute family, tier 1: always mapping ----

    /**
     * If the key has no value, computes one with the function and enters it; returns the value the key has
     * afterwards.
     */
    double computeIfAbsent(long key, LongToDoubleFunction mappingFunction);

    /**
     * If the key has no value, associates it with {@code value}; otherwise replaces its value by the result of the
     * function applied to the old value and {@code value}. Returns the new value.
     */
    double merge(long key, double value, DoubleBinaryOperator remappingFunction);

    /**
     * Adds {@code delta} to the value of the key, an absent key counting as zero (the key is entered with the delta),
     * and returns the new value. The sibling that returns the value before the addition is {@link #getAndAdd}.
     */
    double addAndGet(long key, double delta);

    /**
     * Adds {@code delta} to the value of the key, an absent key counting as zero (the key is entered with the delta),
     * and returns the value before the addition (zero if the key was absent). The sibling that returns the new value
     * is {@link #addAndGet}.
     */
    double getAndAdd(long key, double delta);

    /**
     * Replaces the value of the key by the result of the function applied to the key and its value, which is
     * {@code initialIfAbsent} if the key is absent, and stores the result; returns it. The general read-modify-write
     * that always leaves a mapping. Its name and its first two parameters are those of Eclipse's {@code updateValue},
     * whose function takes the value alone, where this function takes the key and the value.
     */
    double updateValue(long key, double initialIfAbsent, LongDoubleToDoubleFunction remappingFunction);

    // ---- compute family, tier 2: a caller-chosen sentinel ----

    /**
     * Computes a new value from the key and its current value, which is {@code absentValue} if the key is absent;
     * the mapping is removed (or not made) if the function returns {@code absentValue} (compared by bit pattern).
     * Returns the new value, or {@code absentValue} if there is none. A mapping that holds
     * {@code absentValue} is indistinguishable from absence inside the function. The call allocates no optional; the
     * sibling that tells absence from a value is {@link #computeOptional(long, LongObjectToObjectFunction)}.
     */
    double compute(long key, double absentValue, LongDoubleToDoubleFunction remappingFunction);

    /**
     * If the key has a value, computes a new one from the key and the current value; the mapping is removed if the
     * function returns {@code absentValue} (compared by bit pattern). Returns the new value, or
     * {@code absentValue} if the key was absent (the function is then not called) or was removed.
     */
    double computeIfPresent(long key, double absentValue, LongDoubleToDoubleFunction remappingFunction);

    // ---- compute family, tier 3: complete information, allocates ----

    /**
     * Computes a new value from the key and its current value, an empty optional if the key is absent; an empty
     * optional from the function removes the mapping (or makes none). Returns the new value, or an empty optional if
     * there is none. The call allocates optionals, at least one per call; the allocation-free sibling is
     * {@link #compute(long, double, LongDoubleToDoubleFunction)}.
     */
    OptionalDouble computeOptional(
            long key, LongObjectToObjectFunction<OptionalDouble, OptionalDouble> remappingFunction);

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
    double[] valuesToArray();

    /**
     * Performs the action on every mapping, in the iteration order of the implementation.
     */
    void forEach(LongDoubleConsumer action);

    /**
     * Tests every mapping, in the iteration order of the implementation, until the predicate returns false. Returns
     * true if the predicate accepted every mapping seen (the walk ran to the end), false if it stopped the walk.
     */
    boolean forEachWhile(LongDoublePredicate predicate);

    /**
     * Removes every mapping the predicate accepts; returns whether any was removed.
     */
    boolean removeIf(LongDoublePredicate filter);

    /**
     * Replaces the value of every mapping by the result of the function applied to its key and value.
     */
    void replaceAll(LongDoubleToDoubleFunction function);

    /**
     * Returns an iterator over the keys, without boxing them; it cannot remove.
     */
    PrimitiveIterator.OfLong keyIterator();

    /**
     * Returns an iterator over the values, without boxing them; it cannot remove.
     */
    PrimitiveIterator.OfDouble valueIterator();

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
    EnhancedDoubleStream valueStream();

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
    <T> Stream<T> stream(LongDoubleToObjectFunction<? extends T> mapper);

    /**
     * Returns the hash code of the map: the sum, over its mappings, of the key's {@code Long.hashCode} XOR the
     * value's {@code Double.hashCode}, which is what a {@code Map<Long, Double>} with the same mappings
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
     * Returns whether the other object implements {@code LongDoubleMap} and has the same keys mapped to the same
     * values (by bit pattern), whatever its class. A {@code java.util.Map} is never equal: equality between a
     * primitive map and a boxed one would need the boxing the interface exists to avoid.
     */
    @Override
    boolean equals(@Nullable Object other);
}
