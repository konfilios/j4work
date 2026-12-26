// Generated; do not edit by hand.

package org.j4work.collections.primitive.set;

/**
 * The concurrent form of {@code SortedLongSet}. This interface declares no method; it adds three guarantees to those
 * of {@code ConcurrentLongSet}.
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
public interface ConcurrentSortedLongSet extends SortedLongSet, ConcurrentLongSet {
}
