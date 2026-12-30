// Generated; do not edit by hand.

package org.j4work.collections.primitive.map;

/**
 * The concurrent form of {@code SortedIntIntMap}. This interface declares no method of its own: it redeclares
 * the three views with its own type. It adds three guarantees to those of {@code ConcurrentIntIntMap}, and a
 * view of a concurrent map gives the same guarantees as the map.
 *
 * <ul>
 *   <li><b>Traversals are ascending and weakly consistent.</b> Every traversal, array and stream shows the mappings
 *       in ascending key order, never throws for a change made by another thread, and may or may not show that
 *       change.</li>
 *   <li><b>The two polls remove what they hand over.</b> {@code pollFirst} and {@code pollLast} remove the mapping
 *       they hand to the consumer: the mapping handed over was the first (last) mapping of the map at some moment
 *       during the call, and no other call is handed the same mapping.</li>
 *   <li><b>A range operation is not atomic as a whole.</b> {@code forEach}, {@code forEachWhile}, {@code keysToArray},
 *       {@code keyStream} and {@code removeRange} over a range, and the descending forms of the first four, see
 *       the mappings one at a time while other threads write, so their result is a statement about no single
 *       moment.</li>
 * </ul>
 */
public interface ConcurrentSortedIntIntMap extends SortedIntIntMap, ConcurrentIntIntMap {

    /**
     * Returns a live view of the mappings whose keys lie from the first key to the last key, both inclusive, as
     * {@code SortedIntIntMap.range} describes it, typed as a concurrent sorted map: the view gives the
     * guarantees of this interface.
     *
     * @param firstKey the least key of the view, inclusive
     * @param lastKey the greatest key of the view, inclusive
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    @Override
    ConcurrentSortedIntIntMap range(int firstKey, int lastKey);

    /**
     * Returns a live view of the mappings whose keys are greater than or equal to the given one, as
     * {@code SortedIntIntMap.rangeFrom} describes it, typed as a concurrent sorted map: the view gives the
     * guarantees of this interface.
     *
     * @param firstKey the least key of the view, inclusive
     */
    @Override
    ConcurrentSortedIntIntMap rangeFrom(int firstKey);

    /**
     * Returns a live view of the mappings whose keys are less than or equal to the given one, as
     * {@code SortedIntIntMap.rangeUpTo} describes it, typed as a concurrent sorted map: the view gives the
     * guarantees of this interface.
     *
     * @param lastKey the greatest key of the view, inclusive
     */
    @Override
    ConcurrentSortedIntIntMap rangeUpTo(int lastKey);
}
