// Generated; do not edit by hand.

package org.j4work.collections.primitive.set;

/**
 * The concurrent form of {@code LongSet}: safe to use from several threads, as
 * {@code java.util.concurrent.ConcurrentMap} is for {@code java.util.Map}. This interface declares no method; it
 * states what every implementation guarantees.
 *
 * <ul>
 *   <li><b>One element is atomic.</b> Every operation on one element ({@code add}, {@code contains},
 *       {@code remove}) takes effect atomically: a thread sees the element either present or absent, as it was before
 *       the operation or as it is after it.</li>
 *   <li><b>Traversals are weakly consistent.</b> {@code forEach}, {@code forEachWhile}, the iterator and
 *       {@code removeIf} never throw for a change made by another thread, and may or may not show it.</li>
 *   <li><b>Operations over many elements are not atomic as a whole.</b> The bulk operations ({@code addAll},
 *       {@code removeAll}, {@code retainAll}, {@code containsAll}), {@code clear}, {@code equals}, {@code hashCode},
 *       {@code toString} and {@code size} are not promised to be atomic as a whole and may see the elements one at a
 *       time while other threads write, so their result may be a statement about no single moment; {@code size} is an
 *       estimate while other threads write.</li>
 *   <li><b>Functions.</b> A function passed to a traversal ({@code forEach}, {@code forEachWhile},
 *       {@code removeIf}) must not modify the set it is called from.</li>
 * </ul>
 */
public interface ConcurrentLongSet extends LongSet {
}
