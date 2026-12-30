// Generated; do not edit by hand.

package org.j4work.collections.primitive.set;

/**
 * The concurrent form of {@code SortedIntSet}. This interface declares no method of its own: it redeclares the
 * three views with its own type. It adds three guarantees to those of {@code ConcurrentIntSet}, and a view of a
 * concurrent set gives the same guarantees as the set.
 *
 * <ul>
 *   <li><b>Traversals are ascending and weakly consistent.</b> Every traversal, array and stream shows the elements
 *       in ascending order, never throws for a change made by another thread, and may or may not show that
 *       change.</li>
 *   <li><b>The two polls remove what they return.</b> {@code pollFirst} and {@code pollLast} remove the element they
 *       return: the element returned was the first (last) element at some moment during the call, and no other call
 *       is returned the same removal of it.</li>
 *   <li><b>A range operation is not atomic as a whole.</b> {@code forEach}, {@code forEachWhile}, {@code toArray},
 *       {@code stream} and {@code removeRange} over a range, and the descending forms of the first four, see the
 *       elements one at a time while other threads write, so their result is a statement about no single
 *       moment.</li>
 * </ul>
 */
public interface ConcurrentSortedIntSet extends SortedIntSet, ConcurrentIntSet {

    /**
     * Returns a live view of the elements from the first element to the last element, both inclusive, as
     * {@code SortedIntSet.range} describes it, typed as a concurrent sorted set: the view gives the guarantees of
     * this interface.
     *
     * @param firstElement the least element of the view, inclusive
     * @param lastElement the greatest element of the view, inclusive
     * @throws IllegalArgumentException if the first element is greater than the last element
     */
    @Override
    ConcurrentSortedIntSet range(int firstElement, int lastElement);

    /**
     * Returns a live view of the elements that are greater than or equal to the given one, as
     * {@code SortedIntSet.rangeFrom} describes it, typed as a concurrent sorted set: the view gives the
     * guarantees of this interface.
     *
     * @param firstElement the least element of the view, inclusive
     */
    @Override
    ConcurrentSortedIntSet rangeFrom(int firstElement);

    /**
     * Returns a live view of the elements that are less than or equal to the given one, as
     * {@code SortedIntSet.rangeUpTo} describes it, typed as a concurrent sorted set: the view gives the
     * guarantees of this interface.
     *
     * @param lastElement the greatest element of the view, inclusive
     */
    @Override
    ConcurrentSortedIntSet rangeUpTo(int lastElement);
}
