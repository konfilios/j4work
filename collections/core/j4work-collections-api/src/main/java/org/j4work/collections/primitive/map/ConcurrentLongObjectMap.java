// Generated; do not edit by hand.

package org.j4work.collections.primitive.map;

/**
 * The concurrent form of {@code LongObjectMap}: safe to use from several threads, as
 * {@code java.util.concurrent.ConcurrentMap} is for {@code java.util.Map}. This interface declares no method; it
 * states what every implementation guarantees.
 *
 * <ul>
 *   <li><b>One key is atomic.</b> Every operation on one key takes effect atomically: a thread sees the mapping of
 *       the key either as it was before the operation or as it is after it.</li>
 *   <li><b>Traversals are weakly consistent.</b> {@code forEach}, {@code forEachWhile}, the two iterators,
 *       {@code removeIf} and {@code replaceAll} never throw for a change made by another thread, and may or may not
 *       show it.</li>
 *   <li><b>Operations over many mappings are not atomic as a whole.</b> {@code putAll}, {@code clear},
 *       {@code equals}, {@code hashCode}, {@code toString} and {@code size} are not promised to be atomic as a whole
 *       and may see the mappings one at a time while other threads write, so their result may be a statement about no
 *       single moment; {@code size} is an estimate while other threads write.</li>
 *   <li><b>Functions.</b> How often the function of a compute-style operation is called (exactly once, or possibly
 *       again after a lost race) is stated by the implementing class. A function must not modify the map it is
 *       called from.</li>
 * </ul>
 *
 * @param <V> the value type; values are never null
 */
public interface ConcurrentLongObjectMap<V> extends LongObjectMap<V> {
}
