// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntIterators;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
import it.unimi.dsi.fastutil.ints.IntSpliterators;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.primitive.set.AbstractIntConcurrentHashSet;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash set of {@code int} elements behind the fastutil interface {@code IntSet}: the
 * class extends {@link AbstractIntConcurrentHashSet} and implements the interface, so it holds no state of its own
 * and wraps no other set. As the elements are primitives, a null element cannot occur; the boxed methods behave as
 * those of fastutil's {@code IntOpenHashSet}.
 *
 * <p><b>Under concurrent writes.</b> {@code add}, {@code contains}, {@code remove} and {@code rem} are each one atomic
 * operation of the base: when any number of threads add the same element exactly one {@code add} returns true, and
 * likewise for {@code remove}. The methods that fastutil builds from several of those, {@code addAll},
 * {@code containsAll}, {@code removeAll}, {@code retainAll} and {@code removeIf}, make one atomic call per element
 * and are not atomic as a whole. The methods that traverse the set ({@code forEach}, {@code toArray}, the streams,
 * {@code equals}, {@code hashCode}, {@code toString}, {@code clone} and the iterator) are weakly consistent: they
 * reflect the set at some moment during the call and may or may not show a concurrent write, an iterator never throws
 * {@code ConcurrentModificationException}, and a weakly consistent traversal may return an element twice if it is
 * removed and added again meanwhile. {@code size()} is an estimate while other threads write, and {@code clear()} is
 * not atomic: a concurrent reader of a set that is being cleared sees some elements removed and some not. The
 * functions passed to {@code removeIf} and {@code forEach} run outside any lock, once per element seen.
 *
 * <p><b>The iterator</b> is weakly consistent, and its {@code remove} removes, atomically, the element that
 * {@code nextInt()} returned last; it does nothing if another thread removed that element first, and a second
 * {@code remove} without a {@code nextInt()} between throws {@code IllegalStateException}. The spliterator does not
 * claim to know the size, because the size changes while other threads write.
 *
 * <p><b>Equality.</b> As in fastutil, the set equals any {@code Set} of the same size that contains every one of its
 * elements, its hash code is the sum of the hash codes of the elements, and its text is {@code {element, element}};
 * the order of the elements is not defined.
 *
 * <p><b>Other differences from fastutil's open hash set.</b> {@code ensureCapacity(int)} is offered and does nothing,
 * as the table grows by itself, and {@code trim()} and {@code trim(int)} are not offered, because the table has no
 * concurrent shrink. The load factor of the constructors that take one is the growth load factor of a table policy,
 * {@code TablePolicy.DEFAULT.withGrowthLoadFactor}, and has the range of that method, not the range of fastutil. The
 * order of the elements is that of this library's table. The constants of fastutil's {@code Hash} interface are not
 * inherited; use {@code Hash} itself. {@code clone()} returns a new set of this class with the same policy and
 * elements, made by one weakly consistent traversal and so not an atomic snapshot. The static factories {@code of}
 * and the collectors {@code toSet} and {@code toSetWithExpectedSize} are those of fastutil's class; as there, the
 * factories with several elements reject a repeated element with {@code IllegalArgumentException}.
 *
 * <p><b>Serialization.</b> The set is {@code Serializable} through its own serial form, a proxy that writes the table
 * policy and the elements; a set that is read back has the policy it was written with. The serial form is not the one
 * of fastutil's open hash set, and a stream of one cannot be read as the other. The serial form is not inherited: a
 * subclass that is to be serializable declares its own serial form, otherwise writing it throws
 * {@code NotSerializableException}.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise.
 *
 * <p>Kind: element class. It depends on one primitive type only: every method names it.
 */
public class FastutilIntConcurrentHashSet extends AbstractIntConcurrentHashSet
        implements IntSet, Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    // ---- constructors ----

    /**
     * Creates an empty set with the default initial capacity.
     */
    public FastutilIntConcurrentHashSet() {
        super();
    }

    /**
     * Creates an empty set that can take about {@code expected} elements without resizing.
     *
     * @throws IllegalArgumentException if the capacity is negative
     */
    public FastutilIntConcurrentHashSet(int expected) {
        super(expected);
    }

    /**
     * Creates an empty set with the initial table length of the given table policy.
     */
    public FastutilIntConcurrentHashSet(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty set that can take about {@code expected} elements without resizing and decides by the given
     * table policy.
     *
     * @throws IllegalArgumentException if the capacity is negative
     */
    public FastutilIntConcurrentHashSet(int expected, TablePolicy policy) {
        super(expected, policy);
    }

    /**
     * Creates an empty set that can take about {@code expected} elements without resizing and whose table grows by the
     * given load factor, as the table policy {@code TablePolicy.DEFAULT.withGrowthLoadFactor} does. The accepted range
     * of the factor is that of the policy and is not that of fastutil's sets; a factor outside it is rejected with the
     * message of the policy.
     *
     * @param expected the number of elements the set should take without resizing
     * @param loadFactor the load factor that governs the growth of the table
     * @throws IllegalArgumentException if the capacity is negative or the policy rejects the factor
     */
    public FastutilIntConcurrentHashSet(int expected, float loadFactor) {
        this(expected, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a set with the elements of the given collection and the given load factor, as
     * {@link #FastutilIntConcurrentHashSet(int, float)} takes the factor, sized from its {@code size()}.
     *
     * @param elements the collection whose elements are copied
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the collection or an element in it is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilIntConcurrentHashSet(Collection<? extends Integer> elements, float loadFactor) {
        this(elements, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a set with the elements of the given collection and the default table policy, sized from its
     * {@code size()}.
     *
     * @param elements the collection whose elements are copied
     * @throws NullPointerException if the collection or an element in it is null
     */
    public FastutilIntConcurrentHashSet(Collection<? extends Integer> elements) {
        this(elements, TablePolicy.DEFAULT);
    }

    /**
     * Creates a set with the elements of the given collection and the given table policy, sized from its
     * {@code size()}. The elements are added one by one in the iteration order of the collection; if it changes
     * meanwhile, the copy is weakly consistent with it.
     *
     * @param elements the collection whose elements are copied
     * @param policy the table policy
     * @throws NullPointerException if the collection, the policy or an element in the collection is null
     */
    public FastutilIntConcurrentHashSet(Collection<? extends Integer> elements, TablePolicy policy) {
        super(sizeOf(elements), policy);
        addEveryBoxed(elements);
    }

    /**
     * Creates a set with the elements of the given fastutil collection and the given load factor, sized from its
     * {@code size()}.
     *
     * @param elements the collection whose elements are copied
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the collection is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilIntConcurrentHashSet(IntCollection elements, float loadFactor) {
        this(elements, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a set with the elements of the given fastutil collection and the default table policy, sized from its
     * {@code size()}.
     *
     * @param elements the collection whose elements are copied
     * @throws NullPointerException if the collection is null
     */
    public FastutilIntConcurrentHashSet(IntCollection elements) {
        this(elements, TablePolicy.DEFAULT);
    }

    /**
     * Creates a set with the elements of the given fastutil collection and the given table policy, sized from its
     * {@code size()}.
     *
     * @param elements the collection whose elements are copied
     * @param policy the table policy
     * @throws NullPointerException if the collection or the policy is null
     */
    public FastutilIntConcurrentHashSet(IntCollection elements, TablePolicy policy) {
        super(sizeOf(elements), policy);
        addEach(elements.iterator());
    }

    /**
     * Creates a set with the elements of the given fastutil iterator and the given load factor.
     *
     * @param elements the iterator whose elements fill the set
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the iterator is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilIntConcurrentHashSet(IntIterator elements, float loadFactor) {
        this(elements, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a set with the elements of the given fastutil iterator and the default table policy.
     *
     * @param elements the iterator whose elements fill the set
     * @throws NullPointerException if the iterator is null
     */
    public FastutilIntConcurrentHashSet(IntIterator elements) {
        this(elements, TablePolicy.DEFAULT);
    }

    /**
     * Creates a set with the elements of the given fastutil iterator and the given table policy.
     *
     * @param elements the iterator whose elements fill the set
     * @param policy the table policy
     * @throws NullPointerException if the iterator or the policy is null
     */
    public FastutilIntConcurrentHashSet(IntIterator elements, TablePolicy policy) {
        super(policy);
        addEach(elements);
    }

    /**
     * Creates a set with the elements of the given iterator and the given load factor.
     *
     * @param elements the iterator whose elements fill the set
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the iterator is null
     * @throws ClassCastException if the iterator returns an object that is not a {@code Integer}
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilIntConcurrentHashSet(Iterator<?> elements, float loadFactor) {
        this(IntIterators.asIntIterator(elements), loadFactor);
    }

    /**
     * Creates a set with the elements of the given iterator and the default table policy.
     *
     * @param elements the iterator whose elements fill the set
     * @throws NullPointerException if the iterator is null
     * @throws ClassCastException if the iterator returns an object that is not a {@code Integer}
     */
    public FastutilIntConcurrentHashSet(Iterator<?> elements) {
        this(IntIterators.asIntIterator(elements));
    }

    /**
     * Creates a set with the elements of the given iterator and the given table policy.
     *
     * @param elements the iterator whose elements fill the set
     * @param policy the table policy
     * @throws NullPointerException if the iterator or the policy is null
     * @throws ClassCastException if the iterator returns an object that is not a {@code Integer}
     */
    public FastutilIntConcurrentHashSet(Iterator<?> elements, TablePolicy policy) {
        this(IntIterators.asIntIterator(elements), policy);
    }

    /**
     * Creates a set with the given length of elements of the array from the given offset and the given load factor;
     * a repeated element is held once.
     *
     * @param elements the array whose elements fill the set
     * @param offset the first element to use
     * @param length the number of elements to use
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the array is null
     * @throws IllegalArgumentException if the policy rejects the factor, or the offset and the length do not fit the
     *     array
     */
    public FastutilIntConcurrentHashSet(int[] elements, int offset, int length, float loadFactor) {
        this(elements, offset, length, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a set with the given length of elements of the array from the given offset and the default table policy.
     *
     * @param elements the array whose elements fill the set
     * @param offset the first element to use
     * @param length the number of elements to use
     * @throws NullPointerException if the array is null
     * @throws IllegalArgumentException if the offset and the length do not fit the array
     */
    public FastutilIntConcurrentHashSet(int[] elements, int offset, int length) {
        this(elements, offset, length, TablePolicy.DEFAULT);
    }

    /**
     * Creates a set with the given length of elements of the array from the given offset and the given table policy.
     *
     * @param elements the array whose elements fill the set
     * @param offset the first element to use
     * @param length the number of elements to use
     * @param policy the table policy
     * @throws NullPointerException if the array or the policy is null
     * @throws IllegalArgumentException if the offset and the length do not fit the array
     */
    public FastutilIntConcurrentHashSet(int[] elements, int offset, int length, TablePolicy policy) {
        super(Math.max(length, 0), policy);
        IntArrays.ensureOffsetLength(elements, offset, length);
        for (int index = 0; index < length; index++) {
            addElement(elements[offset + index]);
        }
    }

    /**
     * Creates a set with the elements of the array and the given load factor.
     *
     * @param elements the array whose elements fill the set
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the array is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilIntConcurrentHashSet(int[] elements, float loadFactor) {
        this(elements, 0, elements.length, loadFactor);
    }

    /**
     * Creates a set with the elements of the array and the default table policy.
     *
     * @param elements the array whose elements fill the set
     * @throws NullPointerException if the array is null
     */
    public FastutilIntConcurrentHashSet(int[] elements) {
        this(elements, 0, elements.length);
    }

    /**
     * Creates a set with the elements of the array and the given table policy.
     *
     * @param elements the array whose elements fill the set
     * @param policy the table policy
     * @throws NullPointerException if the array or the policy is null
     */
    public FastutilIntConcurrentHashSet(int[] elements, TablePolicy policy) {
        this(elements, 0, elements.length, policy);
    }

    private static int sizeOf(Collection<?> elements) {
        if (elements == null) {
            throw new NullPointerException("elements must not be null");
        }
        return elements.size();
    }

    // ---- static factories and collectors, as in fastutil's IntOpenHashSet ----

    /**
     * Returns a new empty set.
     */
    public static FastutilIntConcurrentHashSet of() {
        return new FastutilIntConcurrentHashSet();
    }

    /**
     * Returns a new set with the given element.
     */
    public static FastutilIntConcurrentHashSet of(int element) {
        final FastutilIntConcurrentHashSet result = new FastutilIntConcurrentHashSet(1);
        result.addElement(element);
        return result;
    }

    /**
     * Returns a new set with the given elements.
     *
     * @throws IllegalArgumentException if the elements are equal
     */
    public static FastutilIntConcurrentHashSet of(int first, int second) {
        return of(new int[] {first, second});
    }

    /**
     * Returns a new set with the given elements.
     *
     * @throws IllegalArgumentException if two of the elements are equal
     */
    public static FastutilIntConcurrentHashSet of(int first, int second, int third) {
        return of(new int[] {first, second, third});
    }

    /**
     * Returns a new set with the given elements.
     *
     * @throws IllegalArgumentException if two of the elements are equal
     * @throws NullPointerException if the array is null
     */
    public static FastutilIntConcurrentHashSet of(int... elements) {
        final FastutilIntConcurrentHashSet result = new FastutilIntConcurrentHashSet(elements.length);
        for (final int element : elements) {
            if (!result.addElement(element)) {
                throw new IllegalArgumentException("Duplicate element: " + element);
            }
        }
        return result;
    }

    /**
     * Collects the elements of a primitive stream into a new set; a terminal operation of the stream.
     */
    public static FastutilIntConcurrentHashSet toSet(IntStream stream) {
        return stream.collect(FastutilIntConcurrentHashSet::new, FastutilIntConcurrentHashSet::add,
                FastutilIntConcurrentHashSet::addAll);
    }

    /**
     * Collects the elements of a primitive stream into a new set that is sized for the given number of elements; a
     * terminal operation of the stream. When the stream is split for a parallel run, each part gets a smaller set,
     * by the harmonic series 1, 1/2, 1/3, as fastutil's does.
     */
    public static FastutilIntConcurrentHashSet toSetWithExpectedSize(IntStream stream, int expectedSize) {
        if (expectedSize <= Hash.DEFAULT_INITIAL_SIZE) {
            return toSet(stream);
        }
        final AtomicInteger suppliedCount = new AtomicInteger();
        return stream.collect(() -> new FastutilIntConcurrentHashSet(partSize(expectedSize, suppliedCount)),
                FastutilIntConcurrentHashSet::add, FastutilIntConcurrentHashSet::addAll);
    }

    /**
     * Returns the size for the next set that the collector asks for: the expected size divided by the number of sets
     * asked for so far, rounded up.
     */
    private static int partSize(int expectedSize, AtomicInteger suppliedCount) {
        return 1 + (expectedSize - 1) / suppliedCount.incrementAndGet();
    }

    // ---- membership and the three single-element writes, each one atomic call of the base ----

    @Override
    public boolean add(int element) {
        return addElement(element);
    }

    @Override
    public boolean contains(int element) {
        return containsElement(element);
    }

    @Override
    public boolean remove(int element) {
        return removeElement(element);
    }

    // ---- size ----

    /**
     * Returns the number of elements, an estimate while other threads update the set, and at most
     * {@code Integer.MAX_VALUE}.
     */
    @Override
    public int size() {
        return countAsInteger(longElementCount());
    }

    /**
     * Returns the count as an {@code int}, or {@code Integer.MAX_VALUE} if it does not fit. The narrowing is exact
     * because the count is first capped at the largest {@code int}.
     */
    private static int countAsInteger(long count) {
        return (int) Math.min(count, Integer.MAX_VALUE);
    }

    /**
     * Returns whether the set has no elements; an estimate while other threads update the set.
     */
    @Override
    public boolean isEmpty() {
        return hasNoElements();
    }

    /**
     * Removes every element; not atomic, so a concurrent reader may see some removed and some not.
     */
    @Override
    public void clear() {
        clearElements();
    }

    // ---- the whole-collection writes: one atomic call per element, not atomic as a whole ----

    /**
     * Adds every element of the collection, one atomic call each; returns whether the set changed.
     */
    @Override
    public boolean addAll(IntCollection elements) {
        return addEach(elements.iterator());
    }

    /**
     * Adds every element of the collection, one atomic call each; returns whether the set changed.
     *
     * @throws NullPointerException if the collection or an element in it is null
     */
    @Override
    public boolean addAll(Collection<? extends Integer> elements) {
        return addEveryBoxed(elements);
    }

    private boolean addEach(IntIterator elements) {
        boolean changed = false;
        while (elements.hasNext()) {
            if (addElement(elements.nextInt())) {
                changed = true;
            }
        }
        return changed;
    }

    private boolean addEveryBoxed(Collection<? extends Integer> elements) {
        if (elements instanceof IntCollection typed) {
            return addEach(typed.iterator());
        }
        boolean changed = false;
        for (final Integer element : elements) {
            if (addElement(element.intValue())) {
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Returns whether every element of the collection is in this set, one lock-free lookup each.
     */
    @Override
    public boolean containsAll(IntCollection elements) {
        final IntIterator each = elements.iterator();
        while (each.hasNext()) {
            if (!containsElement(each.nextInt())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns whether every element of the collection is in this set, one lock-free lookup each; a null element is not
     * in the set.
     *
     * @throws ClassCastException if an element is not a {@code Integer}
     */
    @Override
    public boolean containsAll(Collection<?> elements) {
        if (elements instanceof IntCollection typed) {
            return containsAll(typed);
        }
        for (final Object element : elements) {
            if (!containsBoxed(element)) {
                return false;
            }
        }
        return true;
    }

    private boolean containsBoxed(@Nullable Object element) {
        return element != null && containsElement(unboxed(element));
    }

    /**
     * Unboxes an element given as an object, as fastutil's boxed {@code contains} does: the cast throws
     * {@code ClassCastException} for an object that is not a {@code Integer}.
     */
    private static int unboxed(Object element) {
        return (Integer) element;
    }

    /**
     * Removes every element of the collection from this set, one atomic call each; returns whether the set changed.
     */
    @Override
    public boolean removeAll(IntCollection elements) {
        boolean changed = false;
        final IntIterator each = elements.iterator();
        while (each.hasNext()) {
            if (removeElement(each.nextInt())) {
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Removes every element that the collection contains, one atomic call each; returns whether the set changed.
     */
    @Override
    public boolean removeAll(Collection<?> elements) {
        if (elements instanceof IntCollection typed) {
            return removeAll(typed);
        }
        Objects.requireNonNull(elements, "elements");
        return removeElementsIf(element -> elements.contains(Integer.valueOf(element)));
    }

    /**
     * Removes every element that the collection does not contain, one atomic call each; returns whether the set
     * changed. The collection is asked once per element seen, outside any lock.
     */
    @Override
    public boolean retainAll(IntCollection elements) {
        Objects.requireNonNull(elements, "elements");
        return removeElementsIf(element -> !elements.contains(element));
    }

    /**
     * Removes every element that the collection does not contain, one atomic call each; returns whether the set
     * changed.
     */
    @Override
    public boolean retainAll(Collection<?> elements) {
        if (elements instanceof IntCollection typed) {
            return retainAll(typed);
        }
        Objects.requireNonNull(elements, "elements");
        return removeElementsIf(element -> !elements.contains(Integer.valueOf(element)));
    }

    /**
     * Removes the elements that satisfy the predicate, one atomic call each, not atomic as a whole; the predicate runs
     * outside any lock, once per element seen. Returns whether any element was removed.
     */
    @Override
    public boolean removeIf(IntPredicate filter) {
        return removeElementsIf(filter);
    }

    // ---- traversals: weakly consistent ----

    /**
     * Returns an iterator over the elements, in no particular order, whose {@code remove} removes the element last
     * returned.
     */
    @Override
    public IntIterator iterator() {
        return new ElementIterator();
    }

    /**
     * Returns a spliterator over the elements that does not claim to know the size, because the size changes while
     * other threads write.
     */
    @Override
    public IntSpliterator spliterator() {
        return IntSpliterators.asSpliteratorUnknownSize(iterator(), Spliterator.DISTINCT | Spliterator.NONNULL);
    }

    /**
     * Performs the action on every element, in no particular order; the action runs outside any lock, once per
     * element seen.
     */
    @Override
    public void forEach(IntConsumer action) {
        forEachElement(action);
    }

    /**
     * Returns the elements in an array of the exact length, from one weakly consistent traversal.
     */
    @Override
    public int[] toIntArray() {
        final IntArrayList elements = new IntArrayList(size());
        forEachElement(elements::add);
        return elements.toIntArray();
    }

    /**
     * Copies the elements into the array if it is long enough, else into a new array of the exact length, from one
     * weakly consistent traversal; a null array is taken as an empty one. A longer array keeps its other positions.
     */
    @Override
    public int[] toArray(int[] target) {
        final int[] elements = toIntArray();
        if (target == null) {
            return elements;
        }
        if (target.length < elements.length) {
            return elements;
        }
        System.arraycopy(elements, 0, target, 0, elements.length);
        return target;
    }

    /**
     * Returns the elements, boxed, in an array, from one weakly consistent traversal.
     */
    @Override
    public Object[] toArray() {
        return boxedElements().toArray();
    }

    /**
     * Copies the boxed elements into the array if it is long enough, with a null after the last element if there is
     * room, else into a new array of its type, from one weakly consistent traversal.
     */
    @Override
    public <T> T[] toArray(T[] target) {
        return boxedElements().toArray(target);
    }

    private List<Integer> boxedElements() {
        final List<Integer> elements = new ArrayList<>(size());
        forEachElement(element -> elements.add(element));
        return elements;
    }

    // ---- other members of fastutil's open hash set ----

    /**
     * Does nothing: the table of this set grows by itself, so a capacity is only a hint, which this class ignores.
     */
    public void ensureCapacity(int capacity) {
        // the table grows by itself; there is nothing to prepare
    }

    /**
     * Returns a new set of this class with the policy and the elements of this one, made by one weakly consistent
     * traversal, so not an atomic snapshot.
     */
    @Override
    public FastutilIntConcurrentHashSet clone() {
        return new FastutilIntConcurrentHashSet(this, policy());
    }

    // ---- equals, hashCode, toString ----

    /**
     * Returns whether the other object is a {@code Set} of the same size that contains every element of this set, as
     * fastutil's sets do; misleading if either set is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof Set<?> that) || that.size() != size()) {
            return false;
        }
        if (that instanceof IntCollection typed) {
            return containsAll(typed);
        }
        return containsAll(that);
    }

    /**
     * Returns the sum of the hash codes of the elements, which is what fastutil's sets and a {@code Set} of the boxed
     * elements return; one weakly consistent traversal.
     */
    @Override
    public int hashCode() {
        return elementsHashCode();
    }

    /**
     * Returns {@code {element, element}}, the format of fastutil's collections, by one weakly consistent traversal;
     * the order of the elements is not defined.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        forEachElement(element -> appendElement(text, element));
        return text.append('}').toString();
    }

    private static void appendElement(StringBuilder text, int element) {
        if (text.length() > 1) {
            text.append(", ");
        }
        text.append(element);
    }

    // ---- serialization ----

    /**
     * Gives the serial form access to the protected writeElements of the base.
     */
    private void writeSerialForm(ObjectOutputStream stream) throws IOException {
        writeElements(stream);
    }

    /**
     * Gives the serial form access to the protected readElements of the base.
     */
    private void readSerialForm(ObjectInputStream stream) throws IOException {
        readElements(stream);
    }

    /**
     * Replaces this set in a stream by a proxy that writes its table policy and then its elements. The policy is a
     * final field that a constructor sets, so the set itself could not read it back; the proxy builds the set with it.
     */
    private Object writeReplace() {
        return new SerialForm(this);
    }

    /**
     * Refuses to write this class itself: the published set replaces itself by its proxy before this method could be
     * reached, so it is reached only by a subclass that declares no {@code writeReplace} of its own and so has no
     * serial form. The failure comes here, at write time, and names the subclass.
     */
    private void writeObject(ObjectOutputStream stream) throws NotSerializableException {
        throw new NotSerializableException(getClass().getName());
    }

    /**
     * Refuses a stream that holds this class itself: it is read only through the proxy.
     */
    private void readObject(ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("this set is read through its serial form");
    }

    // ---- the helpers of this set ----

    /**
     * The iterator that {@code iterator()} returns: it walks the weakly consistent iterator of the table, which cannot
     * remove, and its {@code remove()} removes the element last returned in one atomic call of the set, once per
     * {@code nextInt()}; it does nothing if another thread removed the element first.
     */
    private class ElementIterator implements IntIterator {

        private final PrimitiveIterator.OfInt elements = newElementIterator();

        private boolean removable;

        private int lastElement;

        @Override
        public boolean hasNext() {
            return elements.hasNext();
        }

        @Override
        public int nextInt() {
            lastElement = elements.nextInt();
            removable = true;
            return lastElement;
        }

        /**
         * Removes the element last returned by {@code nextInt()}.
         *
         * @throws IllegalStateException if {@code nextInt()} was not called, or {@code remove()} was already called
         *     since
         */
        @Override
        public void remove() {
            if (!removable) {
                throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
            }
            removable = false;
            removeElement(lastElement);
        }
    }

    /**
     * What a {@link FastutilIntConcurrentHashSet} is replaced by when it is written to a stream, and what is read
     * back into the set: the serial form is the table policy, then the elements. The set cannot read its own policy
     * back (the policy is a final field that the constructor sets), so the proxy reads the policy first, builds a new
     * set with it, reads the elements into it and returns that set in place of itself.
     */
    private static class SerialForm implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * The set being written; null in a proxy that is being read.
         */
        @Nullable
        private final transient FastutilIntConcurrentHashSet written;

        /**
         * The set built from the stream; null in a proxy that is being written.
         */
        @Nullable
        private transient FastutilIntConcurrentHashSet restored;

        SerialForm(FastutilIntConcurrentHashSet written) {
            this.written = written;
        }

        /**
         * Writes the policy and the elements.
         *
         * @serialData the table policy (a {@code TablePolicy}), then the number of elements (long), followed by each
         *     element as a boolean true and the element (int), and a boolean false; the elements are in no
         *     particular order
         */
        private void writeObject(ObjectOutputStream stream) throws IOException {
            if (written == null) {
                throw new InvalidObjectException("a proxy that was read cannot be written");
            }
            stream.defaultWriteObject();
            stream.writeObject(written.policy());
            written.writeSerialForm(stream);
        }

        private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
            stream.defaultReadObject();
            final FastutilIntConcurrentHashSet set = new FastutilIntConcurrentHashSet(readPolicy(stream));
            set.readSerialForm(stream);
            restored = set;
        }

        private static TablePolicy readPolicy(ObjectInputStream stream) throws IOException, ClassNotFoundException {
            final Object policy = stream.readObject();
            if (policy instanceof TablePolicy found) {
                return found;
            }
            final String foundClass = policy == null ? "null" : policy.getClass().getName();
            throw new InvalidObjectException("the table policy is missing: found " + foundClass);
        }

        private Object readResolve() throws InvalidObjectException {
            if (restored == null) {
                throw new InvalidObjectException("no set was read");
            }
            return restored;
        }
    }
}
