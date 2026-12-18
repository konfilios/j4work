// Generated; do not edit by hand.

package org.j4work.collections.primitive.set;

import java.util.Collection;
import java.util.PrimitiveIterator;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.jspecify.annotations.Nullable;

/**
 * A set of {@code long} elements. It does not extend {@code java.util.Set} and has no boxed overload: a primitive
 * collection that did would autobox silently, so a primitive collection has its own interface with primitive
 * signatures.
 *
 * <p>The surface is that of the object set, with every collection argument given two overloads, an array of
 * {@code long} and another {@code LongSet}: {@code addAll}, {@code removeAll}, {@code retainAll} and
 * {@code containsAll}. A bulk operation returns whether the set changed ({@code containsAll}: whether every element
 * is present), as {@code java.util.Set} does, and not a count. Set algebra that produces copies (union, intersection,
 * difference) is not part of this interface.
 *
 * <p>This interface declares every operation of the kind and promises nothing about use by several threads: whether a
 * set may be shared, and what a reader sees of a concurrent update, is stated by {@code ConcurrentLongSet} and by
 * the implementing class. An implementation states its iteration order; none is promised here.
 *
 * <p>Two sets are equal when both are {@code LongSet}s with the same elements, whatever their classes. The hash code
 * is the sum of {@code Long.hashCode} of the elements, which is what {@code java.util.Set} defines, so two
 * implementations with the same content have the same hash code.
 */
public interface LongSet {

    // ---- membership ----

    /**
     * Returns whether the element is in the set.
     */
    boolean contains(long element);

    /**
     * Returns whether the set contains every element of the array.
     */
    boolean containsAll(long[] elements);

    /**
     * Returns whether the set contains every element of the other set.
     */
    boolean containsAll(LongSet elements);

    // ---- insertion ----

    /**
     * Adds the element if it is not present; returns whether the set changed.
     */
    boolean add(long element);

    /**
     * Adds every element of the array; returns whether the set changed.
     */
    boolean addAll(long[] elements);

    /**
     * Adds every element of the other set; returns whether this set changed.
     */
    boolean addAll(LongSet elements);

    /**
     * Adds every element of the collection, unboxing each; returns whether the set changed. The operation is not
     * promised to be atomic as a whole: a concurrent reader of a concurrent implementation may see the elements arrive
     * one by one, unless the implementing class says that the operation takes effect at once. A null element is
     * rejected as it is met: the elements before it stay entered.
     *
     * @param elements the elements to add
     * @throws NullPointerException if the collection is null or holds a null element
     */
    boolean addAll(Collection<? extends Long> elements);

    // ---- removal ----

    /**
     * Removes the element if it is present; returns whether the set changed.
     */
    boolean remove(long element);

    /**
     * Removes every element of the array from this set; returns whether the set changed.
     */
    boolean removeAll(long[] elements);

    /**
     * Removes every element of the other set from this set; returns whether this set changed. Removing a set from
     * itself empties it.
     */
    boolean removeAll(LongSet elements);

    /**
     * Removes every element that the array does not contain; returns whether the set changed.
     */
    boolean retainAll(long[] elements);

    /**
     * Removes every element that the other set does not contain; returns whether this set changed.
     */
    boolean retainAll(LongSet elements);

    /**
     * Removes the elements that satisfy the predicate; returns whether any element was removed.
     */
    boolean removeIf(LongPredicate filter);

    /**
     * Removes every element.
     */
    void clear();

    // ---- size ----

    /**
     * Returns the number of elements.
     */
    int size();

    /**
     * Returns whether the set has no elements.
     */
    boolean isEmpty();

    // ---- traversal ----

    /**
     * Performs the action on every element, in the iteration order of the implementation.
     */
    void forEach(LongConsumer action);

    /**
     * Tests every element, in the iteration order of the implementation, until the predicate returns false. Returns
     * true if the predicate accepted every element seen (the walk ran to the end), false if it stopped the walk.
     */
    boolean forEachWhile(LongPredicate predicate);

    /**
     * Returns an iterator over the elements, without boxing them; it cannot remove.
     */
    PrimitiveIterator.OfLong iterator();

    /**
     * Returns a sequential stream of the elements, in the iteration order of the implementation, without boxing them;
     * {@code parallel()} of the stream makes it split. What the stream shows of an update made while it runs is stated
     * by the implementing class. The stream is bound to the set when this method is called.
     */
    EnhancedLongStream stream();

    /**
     * Returns the elements in a new array, in the iteration order of the implementation.
     */
    long[] toArray();

    /**
     * Writes the elements into the given array, in the iteration order of the implementation, and returns it, if it
     * is long enough: the elements are at the front and the positions after them are left as they were (there
     * is no terminator to write for {@code long}). If the array is too short, a new array is returned instead,
     * exactly as long as the number of elements. This is the rule of Eclipse Collections' primitive sets. A caller that
     * needs to know how many positions are elements should take {@link #size} first, or check whether the returned
     * array is the one it passed.
     */
    long[] toArray(long[] into);

    // ---- Object methods ----

    /**
     * Returns the hash code of the set: the sum of {@code Long.hashCode} of the elements, which is what a
     * {@code Set<Long>} with the same elements returns.
     */
    @Override
    int hashCode();

    /**
     * Returns the elements as {@code [e1, e2]}, as a {@code Set} does.
     */
    @Override
    String toString();

    /**
     * Returns whether the other object implements {@code LongSet} and has the same elements, whatever its class. A
     * {@code java.util.Set} is never equal: equality between a primitive set and a boxed one would need the boxing the
     * interface exists to avoid.
     */
    @Override
    boolean equals(@Nullable Object other);
}
