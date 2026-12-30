// Generated; do not edit by hand.

package org.j4work.collections.primitive.map;

/**
 * The concurrent form of {@code SortedLongObjectMap}. This interface declares no method of its own: it redeclares
 * the three views with its own type. It adds three guarantees to those of {@code ConcurrentLongObjectMap}, and a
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
 *
 * @param <V> the value type; values are never null
 */
public interface ConcurrentSortedLongObjectMap<V> extends SortedLongObjectMap<V>, ConcurrentLongObjectMap<V> {

    /**
     * Returns a live view of the mappings whose keys lie from the first key to the last key, both inclusive, as
     * {@code SortedLongObjectMap.range} describes it, typed as a concurrent sorted map: the view gives the
     * guarantees of this interface.
     *
     * @param firstKey the least key of the view, inclusive
     * @param lastKey the greatest key of the view, inclusive
     * @throws IllegalArgumentException if the first key is greater than the last key
     */
    @Override
    ConcurrentSortedLongObjectMap<V> range(long firstKey, long lastKey);

    /**
     * Returns a live view of the mappings whose keys are greater than or equal to the given one, as
     * {@code SortedLongObjectMap.rangeFrom} describes it, typed as a concurrent sorted map: the view gives the
     * guarantees of this interface.
     *
     * @param firstKey the least key of the view, inclusive
     */
    @Override
    ConcurrentSortedLongObjectMap<V> rangeFrom(long firstKey);

    /**
     * Returns a live view of the mappings whose keys are less than or equal to the given one, as
     * {@code SortedLongObjectMap.rangeUpTo} describes it, typed as a concurrent sorted map: the view gives the
     * guarantees of this interface.
     *
     * @param lastKey the greatest key of the view, inclusive
     */
    @Override
    ConcurrentSortedLongObjectMap<V> rangeUpTo(long lastKey);
}
