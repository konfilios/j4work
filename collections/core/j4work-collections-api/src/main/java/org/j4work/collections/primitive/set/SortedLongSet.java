// Generated; do not edit by hand.

package org.j4work.collections.primitive.set;

import java.util.OptionalLong;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import org.j4work.collections.primitive.stream.EnhancedLongStream;

/**
 * A set of {@code long} elements in ascending order, extending {@code LongSet}. Every traversal ({@code forEach},
 * {@code forEachWhile}, the iterator), every array and every sequential stream of the set is in that order. Only the
 * range operations whose names end in {@code Descending} traverse in descending order, and no view of a part of the set
 * exists: a range is given as two arguments to the operation that needs it, with both bounds inclusive, because a
 * half-open range of whole numbers cannot include the greatest value, and for whole numbers {@code [a, b)} is {@code
 * [a, b - 1]}.
 *
 * <p>Absence is never an exception and never a boxed null: a method either returns an optional or takes the value to
 * return when there is no such element. A range operation throws {@code IllegalArgumentException} when the first
 * element is greater than the last element; equal bounds give the range of that one element.
 *
 * <p>This interface declares what needs an order; the concurrent guarantees are stated by
 * {@code ConcurrentSortedLongSet}.
 */
public interface SortedLongSet extends LongSet {

    // ---- the ends ----

    /**
     * Returns the least element, or an empty optional if the set is empty.
     */
    OptionalLong findFirst();

    /**
     * Returns the greatest element, or an empty optional if the set is empty.
     */
    OptionalLong findLast();

    /**
     * Returns the least element, or the absent value if the set is empty.
     */
    long firstOrDefault(long absentValue);

    /**
     * Returns the greatest element, or the absent value if the set is empty.
     */
    long lastOrDefault(long absentValue);

    // ---- neighbours ----

    /**
     * Returns the greatest element that is less than or equal to the given one, or an empty optional if there is none.
     */
    OptionalLong findFloor(long element);

    /**
     * Returns the least element that is greater than or equal to the given one, or an empty optional if there is none.
     */
    OptionalLong findCeiling(long element);

    /**
     * Returns the greatest element that is less than the given one, or an empty optional if there is none.
     */
    OptionalLong findLower(long element);

    /**
     * Returns the least element that is greater than the given one, or an empty optional if there is none.
     */
    OptionalLong findHigher(long element);

    /**
     * Returns the greatest element that is less than or equal to the given one, or the absent value if there is none.
     */
    long floorOrDefault(long element, long absentValue);

    /**
     * Returns the least element that is greater than or equal to the given one, or the absent value if there is none.
     */
    long ceilingOrDefault(long element, long absentValue);

    /**
     * Returns the greatest element that is less than the given one, or the absent value if there is none.
     */
    long lowerOrDefault(long element, long absentValue);

    /**
     * Returns the least element that is greater than the given one, or the absent value if there is none.
     */
    long higherOrDefault(long element, long absentValue);

    // ---- polls ----

    /**
     * Removes the least element and returns it, or returns an empty optional if the set is empty.
     */
    OptionalLong pollFirst();

    /**
     * Removes the greatest element and returns it, or returns an empty optional if the set is empty.
     */
    OptionalLong pollLast();

    // ---- ranges ----

    /**
     * Performs the action, in ascending order, on every element from the first element to the last element, both
     * inclusive.
     *
     * @param firstElement the least element of the range, inclusive
     * @param lastElement the greatest element of the range, inclusive
     * @param action the action to perform
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    void forEach(long firstElement, long lastElement, LongConsumer action);

    /**
     * Tests the elements from the first element to the last element, both inclusive, in ascending order, until the
     * predicate returns false. Returns true if the predicate accepted every element seen (the walk ran to the end),
     * false if it stopped the walk.
     *
     * @param firstElement the least element of the range, inclusive
     * @param lastElement the greatest element of the range, inclusive
     * @param predicate the test to apply
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    boolean forEachWhile(long firstElement, long lastElement, LongPredicate predicate);

    /**
     * Returns the elements from the first element to the last element, both inclusive, in a new array, in ascending
     * order.
     *
     * @param firstElement the least element of the range, inclusive
     * @param lastElement the greatest element of the range, inclusive
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    long[] toArray(long firstElement, long lastElement);

    /**
     * Returns a sequential stream, in ascending order and without boxing, of the elements from the first element to
     * the last element, both inclusive. The stream is bound to the set when this method is called.
     *
     * @param firstElement the least element of the range, inclusive
     * @param lastElement the greatest element of the range, inclusive
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    EnhancedLongStream stream(long firstElement, long lastElement);

    /**
     * Removes the elements from the first element to the last element, both inclusive; returns whether the set
     * changed.
     *
     * @param firstElement the least element of the range, inclusive
     * @param lastElement the greatest element of the range, inclusive
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    boolean removeRange(long firstElement, long lastElement);

    // ---- descending ranges ----

    /**
     * Performs the action, in descending order, on every element from the last element down to the first element,
     * both inclusive.
     *
     * <p>The walk costs one search, O(log n), per element; it is weakly consistent: an element inserted or removed
     * during the walk may or may not be seen, no element is seen twice, and the elements are seen in strictly
     * descending order.
     *
     * @param firstElement the least element of the range, inclusive
     * @param lastElement the greatest element of the range, inclusive
     * @param action the action to perform
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    void forEachDescending(long firstElement, long lastElement, LongConsumer action);

    /**
     * Tests the elements from the last element down to the first element, both inclusive, in descending order, until
     * the predicate returns false. Returns true if the predicate accepted every element seen (the walk ran to the
     * end), false if it stopped the walk.
     *
     * <p>The walk costs one search, O(log n), per element; it is weakly consistent: an element inserted or removed
     * during the walk may or may not be seen, no element is seen twice, and the elements are seen in strictly
     * descending order.
     *
     * @param firstElement the least element of the range, inclusive
     * @param lastElement the greatest element of the range, inclusive
     * @param predicate the test to apply
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    boolean forEachWhileDescending(long firstElement, long lastElement, LongPredicate predicate);

    /**
     * Returns the elements from the last element down to the first element, both inclusive, in a new array, in
     * descending order.
     *
     * <p>The walk costs one search, O(log n), per element; it is weakly consistent: an element inserted or removed
     * during the walk may or may not be seen, no element is seen twice, and the elements are seen in strictly
     * descending order.
     *
     * @param firstElement the least element of the range, inclusive
     * @param lastElement the greatest element of the range, inclusive
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    long[] toArrayDescending(long firstElement, long lastElement);

    /**
     * Returns a sequential, ordered stream, in descending order and without boxing, of the elements from the last
     * element down to the first element, both inclusive. The stream is bound to the set when this method is called.
     *
     * <p>The walk costs one search, O(log n), per element; it is weakly consistent: an element inserted or removed
     * during the walk may or may not be seen, no element is seen twice, and the elements are seen in strictly
     * descending order.
     *
     * @param firstElement the least element of the range, inclusive
     * @param lastElement the greatest element of the range, inclusive
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    EnhancedLongStream streamDescending(long firstElement, long lastElement);
}
