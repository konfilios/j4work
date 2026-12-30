// Generated; do not edit by hand.

package org.j4work.collections.primitive.map;

import java.util.OptionalLong;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.function.LongDoubleConsumer;
import org.j4work.function.LongDoublePredicate;

/**
 * A map from {@code long} keys to {@code double} values in ascending key order, extending {@code LongDoubleMap}. Every
 * traversal ({@code forEach}, {@code forEachWhile}, the iterators), every array and every sequential stream of the map
 * is in key order. Only the range operations whose names end in {@code Descending} traverse in descending order. A
 * range operation takes its two bounds as arguments, and {@code range}, {@code rangeFrom} and {@code rangeUpTo} return
 * a live view of the mappings whose keys lie within bounds. Every bound is inclusive, because a half-open range of
 * whole numbers cannot include the greatest value, and for whole numbers {@code [a, b)} is {@code [a, b - 1]}.
 *
 * <p>Absence is never an exception, never a boxed null and never an entry object: a method either returns an optional
 * or takes the key to return when there is no such key, and a poll hands the key and the value to a consumer. A range
 * operation throws {@code IllegalArgumentException} when the first key is greater than the last key; equal bounds
 * give the range of that one key.
 *
 * <p>This interface declares what needs an order; the concurrent guarantees are stated by
 * {@code ConcurrentSortedLongDoubleMap}.
 */
public interface SortedLongDoubleMap extends LongDoubleMap {

    // ---- the ends ----

    /**
     * Returns the least key, or an empty optional if the map is empty.
     */
    OptionalLong findFirstKey();

    /**
     * Returns the greatest key, or an empty optional if the map is empty.
     */
    OptionalLong findLastKey();

    /**
     * Returns the least key, or the absent key if the map is empty.
     */
    long firstKeyOrDefault(long absentKey);

    /**
     * Returns the greatest key, or the absent key if the map is empty.
     */
    long lastKeyOrDefault(long absentKey);

    // ---- neighbours ----

    /**
     * Returns the greatest key that is less than or equal to the given one, or an empty optional if there is none.
     */
    OptionalLong findFloorKey(long key);

    /**
     * Returns the least key that is greater than or equal to the given one, or an empty optional if there is none.
     */
    OptionalLong findCeilingKey(long key);

    /**
     * Returns the greatest key that is less than the given one, or an empty optional if there is none.
     */
    OptionalLong findLowerKey(long key);

    /**
     * Returns the least key that is greater than the given one, or an empty optional if there is none.
     */
    OptionalLong findHigherKey(long key);

    /**
     * Returns the greatest key that is less than or equal to the given one, or the absent key if there is none.
     */
    long floorKeyOrDefault(long key, long absentKey);

    /**
     * Returns the least key that is greater than or equal to the given one, or the absent key if there is none.
     */
    long ceilingKeyOrDefault(long key, long absentKey);

    /**
     * Returns the greatest key that is less than the given one, or the absent key if there is none.
     */
    long lowerKeyOrDefault(long key, long absentKey);

    /**
     * Returns the least key that is greater than the given one, or the absent key if there is none.
     */
    long higherKeyOrDefault(long key, long absentKey);

    // ---- polls ----

    /**
     * Removes the mapping of the least key and gives its key and its value to the consumer; returns whether there was
     * a mapping. The consumer is not called when the map is empty.
     */
    boolean pollFirst(LongDoubleConsumer consumer);

    /**
     * Removes the mapping of the greatest key and gives its key and its value to the consumer; returns whether there
     * was a mapping. The consumer is not called when the map is empty.
     */
    boolean pollLast(LongDoubleConsumer consumer);

    // ---- ranges ----

    /**
     * Performs the action, in ascending key order, on every mapping from the first key to the last key, both
     * inclusive.
     *
     * @param firstKey the least key of the range, inclusive
     * @param lastKey the greatest key of the range, inclusive
     * @param action the action to perform
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    void forEach(long firstKey, long lastKey, LongDoubleConsumer action);

    /**
     * Tests the mappings from the first key to the last key, both inclusive, in ascending key order, until the
     * predicate returns false. Returns true if the predicate accepted every mapping seen (the walk ran to the end),
     * false if it stopped the walk.
     *
     * @param firstKey the least key of the range, inclusive
     * @param lastKey the greatest key of the range, inclusive
     * @param predicate the test to apply
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    boolean forEachWhile(long firstKey, long lastKey, LongDoublePredicate predicate);

    /**
     * Returns the keys from the first key to the last key, both inclusive, in a new array, in ascending order.
     *
     * @param firstKey the least key of the range, inclusive
     * @param lastKey the greatest key of the range, inclusive
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    long[] keysToArray(long firstKey, long lastKey);

    /**
     * Returns a sequential stream, in ascending order and without boxing, of the keys from the first key to the last
     * key, both inclusive. The stream is bound to the map when this method is called.
     *
     * @param firstKey the least key of the range, inclusive
     * @param lastKey the greatest key of the range, inclusive
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    EnhancedLongStream keyStream(long firstKey, long lastKey);

    /**
     * Removes the mappings from the first key to the last key, both inclusive; returns whether the map changed.
     *
     * @param firstKey the least key of the range, inclusive
     * @param lastKey the greatest key of the range, inclusive
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    boolean removeRange(long firstKey, long lastKey);

    // ---- descending ranges ----

    /**
     * Performs the action, in descending key order, on every mapping from the last key down to the first key, both
     * inclusive.
     *
     * <p>The walk costs one search, O(log n), per element; it is weakly consistent: an element inserted or removed
     * during the walk may or may not be seen, no element is seen twice, and the elements are seen in strictly
     * descending order.
     *
     * @param firstKey the least key of the range, inclusive
     * @param lastKey the greatest key of the range, inclusive
     * @param action the action to perform
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    void forEachDescending(long firstKey, long lastKey, LongDoubleConsumer action);

    /**
     * Tests the mappings from the last key down to the first key, both inclusive, in descending key order, until the
     * predicate returns false. Returns true if the predicate accepted every mapping seen (the walk ran to the end),
     * false if it stopped the walk.
     *
     * <p>The walk costs one search, O(log n), per element; it is weakly consistent: an element inserted or removed
     * during the walk may or may not be seen, no element is seen twice, and the elements are seen in strictly
     * descending order.
     *
     * @param firstKey the least key of the range, inclusive
     * @param lastKey the greatest key of the range, inclusive
     * @param predicate the test to apply
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    boolean forEachWhileDescending(long firstKey, long lastKey, LongDoublePredicate predicate);

    /**
     * Returns the keys from the last key down to the first key, both inclusive, in a new array, in descending order.
     *
     * <p>The walk costs one search, O(log n), per element; it is weakly consistent: an element inserted or removed
     * during the walk may or may not be seen, no element is seen twice, and the elements are seen in strictly
     * descending order.
     *
     * @param firstKey the least key of the range, inclusive
     * @param lastKey the greatest key of the range, inclusive
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    long[] keysToArrayDescending(long firstKey, long lastKey);

    /**
     * Returns a sequential, ordered stream, in descending order and without boxing, of the keys from the last key
     * down to the first key, both inclusive. The stream is bound to the map when this method is called.
     *
     * <p>The walk costs one search, O(log n), per element; it is weakly consistent: an element inserted or removed
     * during the walk may or may not be seen, no element is seen twice, and the elements are seen in strictly
     * descending order.
     *
     * @param firstKey the least key of the range, inclusive
     * @param lastKey the greatest key of the range, inclusive
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    EnhancedLongStream keyStreamDescending(long firstKey, long lastKey);

    // ---- views ----

    /**
     * Returns a live view of the mappings whose keys lie from the first key to the last key, both inclusive. The view
     * holds this map and the two bounds and copies nothing: every operation of the view works on the mappings of the
     * map whose keys lie within the bounds at the moment of the call, so a change made through the view or through the
     * map is seen by both.
     *
     * <p>A key outside the bounds is absent to every operation that cannot insert: {@code getOrDefault},
     * {@code containsKey}, {@code find}, {@code remove}, {@code removeOrDefault}, {@code replace},
     * {@code replaceOrDefault} and {@code computeIfPresent} answer as for an absent key and change nothing, and
     * {@code computeIfPresent} does not call its function.
     *
     * <p>Every operation that can insert throws {@code IllegalArgumentException} for a key outside the bounds, before
     * it calls a function it was given: {@code put}, {@code putOrDefault}, {@code putIfAbsent},
     * {@code putIfAbsentOrDefault}, {@code computeIfAbsent}, {@code merge}, {@code addAndGet}, {@code getAndAdd},
     * {@code updateValue}, {@code compute}, {@code computeOptional}, and each mapping of a {@code putAll};
     * {@code putAll} has then put the mappings before the offending one, as a loop of {@code put} does.
     *
     * <p>{@code range}, {@code rangeFrom} and {@code rangeUpTo} of a view check an inverted pair of bounds in the same
     * way and then cut the asked range to the bounds of the view. When nothing is left, the result is an empty view:
     * every read finds nothing, {@code isEmpty()} is true, {@code size()} is 0, every insertion throws, and it stays
     * empty.
     *
     * <p>The {@code size()} of a view counts by walking it, in O(log n + size of the view), and is capped at
     * {@code Integer.MAX_VALUE}; {@code isEmpty()} is one search.
     *
     * @param firstKey the least key of the view, inclusive
     * @param lastKey the greatest key of the view, inclusive
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    SortedLongDoubleMap range(long firstKey, long lastKey);

    /**
     * Returns a live view of the mappings whose keys are greater than or equal to the given one: the view that
     * {@code range} describes, with the greatest {@code long} as its upper bound (on a view, cut to the bounds of
     * that view). This method never throws.
     *
     * @param firstKey the least key of the view, inclusive
     */
    SortedLongDoubleMap rangeFrom(long firstKey);

    /**
     * Returns a live view of the mappings whose keys are less than or equal to the given one: the view that
     * {@code range} describes, with the least {@code long} as its lower bound (on a view, cut to the bounds of that
     * view). This method never throws.
     *
     * @param lastKey the greatest key of the view, inclusive
     */
    SortedLongDoubleMap rangeUpTo(long lastKey);
}
