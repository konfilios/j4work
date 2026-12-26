// Generated; do not edit by hand.

package org.j4work.collections.primitive.map;

/**
 * The concurrent form of {@code SortedLongObjectMap}. This interface declares no method; it adds three guarantees to
 * those of {@code ConcurrentLongObjectMap}.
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
}
