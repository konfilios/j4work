// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongArrays;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongIterators;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import it.unimi.dsi.fastutil.longs.LongSpliterator;
import it.unimi.dsi.fastutil.longs.LongSpliterators;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import org.j4work.collections.skiplist.primitive.set.AbstractLongConcurrentSkipListSet;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent skip list set of {@code long} elements behind the fastutil interface
 * {@code LongSortedSet}: the class extends {@link AbstractLongConcurrentSkipListSet} and implements the interface,
 * so it holds no state of its own and wraps no other set. As the elements are primitives, a null element cannot occur;
 * the boxed methods behave as those of fastutil's {@code LongRBTreeSet}. The order is the natural order of the
 * elements. Elements enter through the protected {@code addElement} also during construction, so a subclass that
 * overrides it must not rely on its own fields there.
 *
 * <p><b>Under concurrent writes.</b> {@code add}, {@code contains}, {@code remove} and {@code rem} are each one atomic
 * operation of the base: when any number of threads add the same element exactly one {@code add} returns true, and
 * likewise for {@code remove}. The methods that fastutil builds from several of those, {@code addAll},
 * {@code containsAll}, {@code removeAll}, {@code retainAll} and {@code removeIf}, make one atomic call per element
 * and are not atomic as a whole. The methods that traverse the set ({@code forEach}, {@code toArray}, the streams,
 * {@code equals}, {@code hashCode}, {@code toString}, {@code clone} and the iterators) are weakly consistent: they
 * reflect the set at some moment during the call and may or may not show a concurrent write, and an iterator never
 * throws {@code ConcurrentModificationException}. {@code size()} is an estimate while other threads write, and
 * {@code clear()} is not atomic.
 *
 * <p><b>The iterators</b> walk in both directions; a step backwards costs one search. What {@code hasNext()} or
 * {@code hasPrevious()} promised is returned by the following call, also when another thread has removed the element
 * meanwhile. {@code remove} removes, atomically, the element returned last; it does nothing if another thread removed
 * it first. The spliterator reports the elements as ordered, sorted and distinct, and does not claim to know the size.
 *
 * <p><b>Range views.</b> {@code subSet}, {@code headSet} and {@code tailSet} return live views of this set. A view of
 * a view behaves as in {@code LongRBTreeSet}: bounds that reach past the view are cut to it, and a range that lies
 * wholly beyond it throws {@code IllegalArgumentException}. {@code size()} of a view walks its elements.
 *
 * <p><b>Removing an end.</b> {@code removeFirst} and {@code removeLast}, of the set and of each of its views, are one
 * atomic poll of the base each: an element is returned to one caller only, also when several threads remove the same
 * end. From Java 21 they are the methods of those names of {@code SortedSet}.
 *
 * <p><b>Not offered.</b> {@code pollFirst} and {@code pollLast}, a comparator and a descending view. On Java 21 and
 * newer {@code reversed()} is the JDK's general view over {@code headSet} and {@code last}, made for one thread.
 *
 * <p><b>Equality.</b> As in fastutil, the set equals any {@code Set} of the same size that contains every one of its
 * elements, its hash code is the sum of the hash codes of the elements, and its text is {@code {element, element}}.
 * {@code clone()} returns a new set of this class with the same elements, made by one weakly consistent traversal and
 * so not an atomic snapshot.
 *
 * <p><b>Serialization.</b> The set is {@code Serializable} through its own serial form, a proxy that writes the
 * elements. The serial form is not the one of fastutil's {@code LongRBTreeSet}. A subclass has no serial form:
 * writing one throws {@code NotSerializableException}.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise.
 */
public class FastutilLongConcurrentSkipListSet extends AbstractLongConcurrentSkipListSet
        implements LongSortedSet, RemovableEnds<Long>, Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    // ---- constructors ----

    /**
     * Creates an empty set.
     */
    public FastutilLongConcurrentSkipListSet() {
        super();
    }

    /**
     * Creates a set with the elements of the given collection. The order of the new set is the natural order, also
     * when the source is sorted by a comparator.
     *
     * @param elements the collection whose elements are copied
     * @throws NullPointerException if the collection or an element in it is null
     */
    public FastutilLongConcurrentSkipListSet(Collection<? extends Long> elements) {
        super();
        addEveryBoxed(elements);
    }

    /**
     * Creates a set with the elements of the given fastutil collection. The order of the new set is the natural order,
     * also when the source is sorted by a comparator.
     *
     * @param elements the collection whose elements are copied
     * @throws NullPointerException if the collection is null
     */
    public FastutilLongConcurrentSkipListSet(LongCollection elements) {
        super();
        addEach(elements.iterator());
    }

    /**
     * Creates a set with the elements of the given fastutil iterator.
     *
     * @param elements the iterator whose elements fill the set
     * @throws NullPointerException if the iterator is null
     */
    public FastutilLongConcurrentSkipListSet(LongIterator elements) {
        super();
        addEach(elements);
    }

    /**
     * Creates a set with the elements of the given iterator.
     *
     * @param elements the iterator whose elements fill the set
     * @throws NullPointerException if the iterator is null
     * @throws ClassCastException if the iterator returns an object that is not a {@code Long}
     */
    public FastutilLongConcurrentSkipListSet(Iterator<?> elements) {
        this(LongIterators.asLongIterator(elements));
    }

    /**
     * Creates a set with the given length of elements of the array from the given offset; a repeated element is held
     * once.
     *
     * @param elements the array whose elements fill the set
     * @param offset the first element to use
     * @param length the number of elements to use
     * @throws NullPointerException if the array is null
     * @throws IllegalArgumentException if the length is negative
     * @throws ArrayIndexOutOfBoundsException if the offset is negative, or if the offset and the length do not fit the
     *     array
     */
    public FastutilLongConcurrentSkipListSet(long[] elements, int offset, int length) {
        super();
        LongArrays.ensureOffsetLength(elements, offset, length);
        for (int index = offset; index < offset + length; index++) {
            addElement(elements[index]);
        }
    }

    /**
     * Creates a set with the elements of the array; a repeated element is held once.
     *
     * @param elements the array whose elements fill the set
     * @throws NullPointerException if the array is null
     */
    public FastutilLongConcurrentSkipListSet(long[] elements) {
        this(elements, 0, elements.length);
    }

    // ---- membership and the two single-element writes, each one atomic call of the base ----

    @Override
    public boolean add(long element) {
        return addElement(element);
    }

    @Override
    public boolean contains(long element) {
        return containsElement(element);
    }

    @Override
    public boolean remove(long element) {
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
    static int countAsInteger(long count) {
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

    // ---- the whole-collection operations: one atomic call per element, not atomic as a whole ----

    /**
     * Adds every element of the collection, one atomic call each; returns whether the set changed.
     */
    @Override
    public boolean addAll(LongCollection elements) {
        return addEach(elements.iterator());
    }

    /**
     * Adds every element of the collection, one atomic call each; returns whether the set changed.
     *
     * @throws NullPointerException if the collection or an element in it is null
     */
    @Override
    public boolean addAll(Collection<? extends Long> elements) {
        return addEveryBoxed(elements);
    }

    private boolean addEach(LongIterator elements) {
        boolean changed = false;
        while (elements.hasNext()) {
            if (addElement(elements.nextLong())) {
                changed = true;
            }
        }
        return changed;
    }

    private boolean addEveryBoxed(Collection<? extends Long> elements) {
        if (elements instanceof LongCollection typed) {
            return addEach(typed.iterator());
        }
        boolean changed = false;
        for (final Long element : elements) {
            if (addElement(element.longValue())) {
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Returns whether every element of the collection is in this set, one lock-free lookup each.
     */
    @Override
    public boolean containsAll(LongCollection elements) {
        final LongIterator each = elements.iterator();
        while (each.hasNext()) {
            if (!containsElement(each.nextLong())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns whether every element of the collection is in this set, one lock-free lookup each; a null element is not
     * in the set.
     *
     * @throws ClassCastException if an element is not a {@code Long}
     */
    @Override
    public boolean containsAll(Collection<?> elements) {
        if (elements instanceof LongCollection typed) {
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
     * {@code ClassCastException} for an object that is not a {@code Long}.
     */
    private static long unboxed(Object element) {
        return (Long) element;
    }

    /**
     * Removes every element of the collection from this set, one atomic call each; returns whether the set changed.
     */
    @Override
    public boolean removeAll(LongCollection elements) {
        boolean changed = false;
        final LongIterator each = elements.iterator();
        while (each.hasNext()) {
            if (removeElement(each.nextLong())) {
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
        if (elements instanceof LongCollection typed) {
            return removeAll(typed);
        }
        Objects.requireNonNull(elements, "elements");
        return removeElementsIf(element -> elements.contains(Long.valueOf(element)));
    }

    /**
     * Removes every element that the collection does not contain, one atomic call each; returns whether the set
     * changed. The collection is asked once per element seen.
     */
    @Override
    public boolean retainAll(LongCollection elements) {
        Objects.requireNonNull(elements, "elements");
        return removeElementsIf(element -> !elements.contains(element));
    }

    /**
     * Removes every element that the collection does not contain, one atomic call each; returns whether the set
     * changed.
     */
    @Override
    public boolean retainAll(Collection<?> elements) {
        if (elements instanceof LongCollection typed) {
            return retainAll(typed);
        }
        Objects.requireNonNull(elements, "elements");
        return removeElementsIf(element -> !elements.contains(Long.valueOf(element)));
    }

    /**
     * Removes the elements that satisfy the predicate, one atomic call each, not atomic as a whole; returns whether
     * any element was removed.
     */
    @Override
    public boolean removeIf(LongPredicate filter) {
        Objects.requireNonNull(filter, "filter");
        return removeElementsIf(filter);
    }

    private boolean removeElementsIf(LongPredicate filter) {
        final PrimitiveIterator.OfLong elements = newElementIterator(Long.MIN_VALUE, Long.MAX_VALUE);
        boolean changed = false;
        while (elements.hasNext()) {
            final long element = elements.nextLong();
            if (filter.test(element) && removeElement(element)) {
                changed = true;
            }
        }
        return changed;
    }

    // ---- order ----

    /**
     * Returns null: the order is the natural order of the elements.
     */
    @Override
    @Nullable
    public LongComparator comparator() {
        return null;
    }

    /**
     * Returns the lowest element.
     *
     * @throws NoSuchElementException if the set is empty
     */
    @Override
    public long firstLong() {
        return findFirstElement().orElseThrow(() -> new NoSuchElementException("the set is empty"));
    }

    /**
     * Returns the highest element.
     *
     * @throws NoSuchElementException if the set is empty
     */
    @Override
    public long lastLong() {
        return findLastElement().orElseThrow(() -> new NoSuchElementException("the set is empty"));
    }

    // ---- range views ----

    /**
     * Returns a live view of the elements from {@code fromElement}, inclusive, to {@code toElement}, exclusive.
     *
     * @throws IllegalArgumentException if {@code fromElement} is greater than {@code toElement}
     */
    @Override
    public LongSortedSet subSet(long fromElement, long toElement) {
        if (fromElement > toElement) {
            throw new IllegalArgumentException(
                    "fromElement (" + fromElement + ") is greater than toElement (" + toElement + ")");
        }
        return new LongSortedSetView(this, fromElement, toElement, true);
    }

    /**
     * Returns a live view of the elements below {@code toElement}.
     */
    @Override
    public LongSortedSet headSet(long toElement) {
        return new LongSortedSetView(this, Long.MIN_VALUE, toElement, true);
    }

    /**
     * Returns a live view of the elements from {@code fromElement}, inclusive.
     */
    @Override
    public LongSortedSet tailSet(long fromElement) {
        return new LongSortedSetView(this, fromElement, Long.MAX_VALUE, false);
    }

    // ---- traversals: weakly consistent ----

    /**
     * Returns an iterator over the elements in ascending order.
     */
    @Override
    public LongBidirectionalIterator iterator() {
        return iteratorBetween(Long.MIN_VALUE, Long.MAX_VALUE, Long.MIN_VALUE, false);
    }

    /**
     * Returns an iterator whose next element is the lowest one above {@code fromElement} and whose previous element is
     * the highest one not above it.
     */
    @Override
    public LongBidirectionalIterator iterator(long fromElement) {
        return iteratorBetween(Long.MIN_VALUE, Long.MAX_VALUE, fromElement, true);
    }

    /**
     * Returns a spliterator over the elements in ascending order that does not claim to know the size.
     */
    @Override
    public LongSpliterator spliterator() {
        return spliteratorOver(iterator());
    }

    /**
     * Returns a spliterator of an unknown size over an ascending iterator of distinct elements.
     */
    static LongSpliterator spliteratorOver(LongIterator elements) {
        return LongSpliterators.asSpliteratorFromSortedUnknownSize(
                elements, Spliterator.DISTINCT | Spliterator.NONNULL, null);
    }

    @Override
    public void forEach(LongConsumer action) {
        Objects.requireNonNull(action, "action");
        final PrimitiveIterator.OfLong elements = newElementIterator(Long.MIN_VALUE, Long.MAX_VALUE);
        while (elements.hasNext()) {
            action.accept(elements.nextLong());
        }
    }

    /**
     * Returns the elements in an array of the exact length, from one weakly consistent traversal.
     */
    @Override
    public long[] toLongArray() {
        return new LongArrayList(iterator()).toLongArray();
    }

    /**
     * Copies the elements into the array if it is long enough, else into a new array of the exact length, from one
     * weakly consistent traversal; a null array is taken as an empty one. A longer array keeps its other positions.
     */
    @Override
    public long[] toArray(long[] target) {
        return copiedInto(toLongArray(), target);
    }

    /**
     * Returns the target with the elements copied to its start if they fit, else the elements themselves.
     */
    static long[] copiedInto(long[] elements, long[] target) {
        if (target == null || target.length < elements.length) {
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
        return new ArrayList<>(new LongArrayList(iterator())).toArray();
    }

    /**
     * Copies the boxed elements into the array if it is long enough, with a null after the last element if there is
     * room, else into a new array of its type, from one weakly consistent traversal.
     */
    @Override
    public <T> T[] toArray(T[] target) {
        return new ArrayList<>(new LongArrayList(iterator())).toArray(target);
    }

    /**
     * Returns a new set of this class with the elements of this one, made by one weakly consistent traversal, so not
     * an atomic snapshot.
     */
    @Override
    public FastutilLongConcurrentSkipListSet clone() {
        return new FastutilLongConcurrentSkipListSet(this);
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
        if (that instanceof LongCollection typed) {
            return containsAll(typed);
        }
        return containsAll(that);
    }

    /**
     * Returns the sum of the hash codes of the elements; one weakly consistent traversal.
     */
    @Override
    public int hashCode() {
        return elementsHashCode(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    /**
     * Returns {@code {element, element}}, the format of fastutil's collections, by one weakly consistent traversal.
     */
    @Override
    public String toString() {
        return textOf(iterator());
    }

    /**
     * Returns the elements of the iterator as fastutil's collections print them.
     */
    static String textOf(LongIterator elements) {
        final StringBuilder text = new StringBuilder("{");
        while (elements.hasNext()) {
            text.append(elements.nextLong());
            if (elements.hasNext()) {
                text.append(", ");
            }
        }
        return text.append('}').toString();
    }

    // ---- the removal of an end: one atomic poll of the base ----

    /**
     * Removes and returns the lowest element in one atomic operation.
     *
     * @throws NoSuchElementException if the set is empty
     */
    @Override
    public Long removeFirst() {
        return removedElement(pollFirstElement(Long.MIN_VALUE, Long.MAX_VALUE));
    }

    /**
     * Removes and returns the highest element in one atomic operation.
     *
     * @throws NoSuchElementException if the set is empty
     */
    @Override
    public Long removeLast() {
        return removedElement(pollLastElement(Long.MIN_VALUE, Long.MAX_VALUE));
    }

    /**
     * Returns the element that a poll removed.
     *
     * @throws NoSuchElementException if the poll found none
     */
    static Long removedElement(OptionalLong removed) {
        return removed.orElseThrow(() -> new NoSuchElementException("the set is empty"));
    }

    // ---- what the views and the iterators of this package need of the protected operations of the base ----

    /**
     * Returns an iterator over the elements from {@code firstElement} to {@code lastElement}, both inclusive, that
     * starts before or after {@code gapElement}.
     */
    LongBidirectionalIterator iteratorBetween(
            long firstElement, long lastElement, long gapElement, boolean afterGapElement) {
        return new LongSkipListSetIterator(
                this, newElementCursor(firstElement, lastElement), gapElement, afterGapElement);
    }

    /**
     * Returns the number of elements from {@code firstElement} to {@code lastElement}, by walking them.
     */
    long countBetween(long firstElement, long lastElement) {
        return countElements(firstElement, lastElement);
    }

    /**
     * Returns the sum of the hash codes of the elements from {@code firstElement} to {@code lastElement}.
     */
    int hashCodeBetween(long firstElement, long lastElement) {
        return elementsHashCode(firstElement, lastElement);
    }

    /**
     * Returns the lowest element that is not below the given one.
     */
    OptionalLong ceilingElement(long element) {
        return findCeilingElement(element);
    }

    /**
     * Returns the highest element that is not above the given one.
     */
    OptionalLong floorElement(long element) {
        return findFloorElement(element);
    }

    /**
     * Removes and returns the lowest element from {@code firstElement} to {@code lastElement}, if there is one.
     */
    OptionalLong pollFirstBetween(long firstElement, long lastElement) {
        return pollFirstElement(firstElement, lastElement);
    }

    /**
     * Removes and returns the highest element from {@code firstElement} to {@code lastElement}, if there is one.
     */
    OptionalLong pollLastBetween(long firstElement, long lastElement) {
        return pollLastElement(firstElement, lastElement);
    }

    /**
     * Removes an element that an iterator returned; returns whether this call removed it.
     */
    boolean removeReturned(long element) {
        return removeElement(element);
    }

    // ---- serialization ----

    /**
     * Gives the serial form access to the protected writeElements of the base.
     */
    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        writeElements(stream);
    }

    /**
     * Gives the serial form access to the protected readElements of the base.
     */
    void readSerialForm(ObjectInputStream stream) throws IOException {
        readElements(stream);
    }

    /**
     * Replaces this set in a stream by a proxy that writes its elements.
     */
    private Object writeReplace() {
        return new FastutilLongConcurrentSkipListSetSerialForm(this);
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
}
