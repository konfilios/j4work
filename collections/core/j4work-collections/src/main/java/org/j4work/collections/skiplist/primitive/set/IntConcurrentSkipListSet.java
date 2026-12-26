// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.StreamSupport;
import org.j4work.collections.primitive.set.IntSet;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.set.ConcurrentSortedIntSet;
import org.jspecify.annotations.Nullable;

/**
 * A concurrent sorted set of {@code int} elements, a lock-free skip list that boxes nothing: the elements are fields
 * of the nodes of one sorted linked list, with towers of index nodes above it that a search descends. The algorithm is
 * that of the JDK's {@code ConcurrentSkipListMap}, written for a set; an element is deleted by one compare-and-set that
 * appends a marker to its node. The index is half as dense as the JDK's.
 *
 * <p>This set implements {@code ConcurrentSortedIntSet}, which states what it guarantees to several threads. It does
 * not implement {@code java.util.Set} and has no boxed overload.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code contains} is lock-free and writes nothing but the unlinking of deleted indexes;
 *       logarithmic in the number of elements.</li>
 *   <li><b>Write path:</b> {@code add} and {@code remove} are lock-free, one compare-and-set on the base list and, for
 *       one element in eight, a tower of index nodes; logarithmic.</li>
 *   <li><b>Memory:</b> one node of 24 bytes per element and, on average, a quarter of an index node, with no boxed
 *       element.</li>
 *   <li><b>Ordering, iteration consistency:</b> ascending; iterators and traversals are weakly consistent.</li>
 *   <li><b>size():</b> a counter that is an estimate while other threads update the set.</li>
 *   <li><b>Resize behaviour:</b> none; the list grows by one node at a time.</li>
 * </ul>
 *
 * <p><b>Concurrency contract.</b> {@code add}, {@code contains} and {@code remove} are atomic per element, and so are
 * {@code pollFirst} and {@code pollLast}. The bulk operations and the range operations are not atomic as a whole: each
 * is a sequence of single-element operations. Traversals run their callbacks without any lock, once per element seen,
 * and may update this set; the traversal shows such a change or not, as it would show the change of another thread.
 *
 * <p>Serial form: each element as a {@code true} and the element, in ascending order, then a {@code false}, written
 * through its serial form; there is no count and no policy. A stream whose elements do not ascend strictly is refused
 * when it is read, because the form promises the order.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. This class is serialized through a proxy
 * that brings back this class, and the proxy is not inherited: a subclass that is to be serializable declares its own
 * serial form, otherwise writing it throws {@code NotSerializableException}. The constructors enter their elements
 * through the protected {@code addElement}, which a subclass can override; such an override runs before the fields of
 * the subclass are initialised.
 */
public class IntConcurrentSkipListSet extends AbstractIntSkipList
        implements ConcurrentSortedIntSet, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The least length a result array grows to.
     */
    private static final int MINIMUM_GROWTH = 8;

    /**
     * Creates an empty set.
     */
    public IntConcurrentSkipListSet() {
        super();
    }

    /**
     * Creates a set with the elements of the given set. The given set is read once through its {@code forEach}; if it
     * changes meanwhile, the copy is weakly consistent with it.
     * Each element is entered through the protected {@code addElement}, which a subclass can override; such an
     * override runs before the fields of the subclass are initialised.
     *
     * @param source the set whose elements are copied
     * @throws NullPointerException if the set is null
     */
    public IntConcurrentSkipListSet(IntSet source) {
        super();
        Objects.requireNonNull(source, "source").forEach(this::addElement);
    }

    /**
     * Creates a set with the given elements. The array is read once, front to back.
     * Each element is entered through the protected {@code addElement}, which a subclass can override; such an
     * override runs before the fields of the subclass are initialised.
     *
     * @param elements the elements to enter
     * @throws NullPointerException if the array is null
     */
    public IntConcurrentSkipListSet(int[] elements) {
        super();
        for (final int element : Objects.requireNonNull(elements, "elements")) {
            addElement(element);
        }
    }

    /**
     * Creates a set with the elements of the given collection, unboxing each. The collection is read once through its
     * iterator; if it changes meanwhile, the set is weakly consistent with it. The elements are entered as they are
     * met, so a null element ends the construction by the exception.
     * Each element is entered through the protected {@code addElement}, which a subclass can override; such an
     * override runs before the fields of the subclass are initialised.
     *
     * @param elements the elements to enter
     * @throws NullPointerException if the collection is null or holds a null element
     */
    public IntConcurrentSkipListSet(Collection<? extends Integer> elements) {
        super();
        for (final Integer element : Objects.requireNonNull(elements, "elements")) {
            addElement(elementOf(element));
        }
    }

    /**
     * Returns a new set with the given elements, as by the constructor of the array.
     *
     * @param elements the elements to enter
     * @return the new set
     * @throws NullPointerException if the array is null
     */
    public static IntConcurrentSkipListSet of(int... elements) {
        return new IntConcurrentSkipListSet(elements);
    }

    private static int elementOf(@Nullable Integer element) {
        if (element == null) {
            throw new NullPointerException("elements holds a null element");
        }
        return element;
    }

    // ---- membership ----

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains(int element) {
        return containsElement(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(int[] elements) {
        Objects.requireNonNull(elements, "elements");
        for (final int element : elements) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(IntSet elements) {
        Objects.requireNonNull(elements, "elements");
        final PrimitiveIterator.OfInt iterator = elements.iterator();
        while (iterator.hasNext()) {
            if (!contains(iterator.nextInt())) {
                return false;
            }
        }
        return true;
    }

    // ---- insertion ----

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean add(int element) {
        return addElement(element);
    }

    /**
     * {@inheritDoc} The adds are single-element operations: concurrent readers see the elements arrive one by one.
     */
    @Override
    public boolean addAll(int[] elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final int element : elements) {
            changed |= add(element);
        }
        return changed;
    }

    /**
     * {@inheritDoc} The adds are single-element operations, so the other set may change while it is read.
     */
    @Override
    public boolean addAll(IntSet elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        final PrimitiveIterator.OfInt iterator = elements.iterator();
        while (iterator.hasNext()) {
            changed |= add(iterator.nextInt());
        }
        return changed;
    }

    /**
     * {@inheritDoc} The adds are single-element operations: concurrent readers see the elements arrive one by one.
     */
    @Override
    public boolean addAll(Collection<? extends Integer> elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final Integer element : elements) {
            changed |= add(elementOf(element));
        }
        return changed;
    }

    // ---- removal ----

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean remove(int element) {
        return removeElement(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(int[] elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final int element : elements) {
            changed |= remove(element);
        }
        return changed;
    }

    /**
     * {@inheritDoc} The removals are single-element operations, so the other set may change while it is read; removing
     * a set from itself empties it.
     */
    @Override
    public boolean removeAll(IntSet elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        final PrimitiveIterator.OfInt iterator = elements.iterator();
        while (iterator.hasNext()) {
            changed |= remove(iterator.nextInt());
        }
        return changed;
    }

    /**
     * {@inheritDoc} The array is first entered into a set of its own, so that the cost is linear in the two lengths
     * and not their product.
     */
    @Override
    public boolean retainAll(int[] elements) {
        Objects.requireNonNull(elements, "elements");
        return retainAll(new IntConcurrentSkipListSet(elements));
    }

    /**
     * {@inheritDoc} This set is walked and each element the other lacks is removed on its own, as {@link #removeIf}
     * does, so the operation is weakly consistent: an element another thread adds meanwhile may or may not be examined.
     */
    @Override
    public boolean retainAll(IntSet elements) {
        Objects.requireNonNull(elements, "elements");
        return removeIf(element -> !elements.contains(element));
    }

    /**
     * {@inheritDoc} The predicate runs once per element seen, without any lock.
     */
    @Override
    public boolean removeIf(IntPredicate filter) {
        Objects.requireNonNull(filter, "filter");
        boolean changed = false;
        final PrimitiveIterator.OfInt iterator = iterator();
        while (iterator.hasNext()) {
            final int element = iterator.nextInt();
            if (filter.test(element)) {
                changed |= removeElement(element);
            }
        }
        return changed;
    }

    /**
     * {@inheritDoc} The elements are removed one at a time, from the least, so an element another thread adds
     * meanwhile may remain.
     */
    @Override
    public void clear() {
        IntSetNode removed = removeFirstNode();
        while (removed != null) {
            removed = removeFirstNode();
        }
    }

    // ---- size ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return Math.toIntExact(Math.min(longElementCount(), Integer.MAX_VALUE));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return firstNode() == null;
    }

    // ---- the ends ----

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt findFirst() {
        return optionalOf(firstNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt findLast() {
        return optionalOf(lastNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int firstOrDefault(int absentValue) {
        return elementOrDefault(firstNode(), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int lastOrDefault(int absentValue) {
        return elementOrDefault(lastNode(), absentValue);
    }

    // ---- neighbours ----

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt findFloor(int element) {
        return optionalOf(floorNode(element, true));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt findCeiling(int element) {
        return optionalOf(ceilingNode(element, true));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt findLower(int element) {
        return optionalOf(floorNode(element, false));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt findHigher(int element) {
        return optionalOf(ceilingNode(element, false));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int floorOrDefault(int element, int absentValue) {
        return elementOrDefault(floorNode(element, true), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int ceilingOrDefault(int element, int absentValue) {
        return elementOrDefault(ceilingNode(element, true), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int lowerOrDefault(int element, int absentValue) {
        return elementOrDefault(floorNode(element, false), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int higherOrDefault(int element, int absentValue) {
        return elementOrDefault(ceilingNode(element, false), absentValue);
    }

    // ---- polls ----

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt pollFirst() {
        return optionalOf(removeFirstNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt pollLast() {
        return optionalOf(removeLastNode());
    }

    private static OptionalInt optionalOf(@Nullable IntSetNode node) {
        if (node == null) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(node.key);
    }

    private static int elementOrDefault(@Nullable IntSetNode node, int absentValue) {
        if (node == null) {
            return absentValue;
        }
        return node.key;
    }

    // ---- traversal ----

    /**
     * {@inheritDoc} The action runs once per element seen, in ascending order, without any lock.
     */
    @Override
    public void forEach(IntConsumer action) {
        Objects.requireNonNull(action, "action");
        forEachRemaining(iterator(), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per element seen, in ascending order, without any lock.
     */
    @Override
    public boolean forEachWhile(IntPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(iterator(), predicate);
    }

    /**
     * {@inheritDoc} The iterator is ascending and weakly consistent, and supports {@code remove}.
     */
    @Override
    public PrimitiveIterator.OfInt iterator() {
        return new IntSkipListIterator(this, firstNode());
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is ascending, weakly consistent and never throws {@code ConcurrentModificationException}: it
     * reflects the set at some point at or after the call. {@code parallel()} splits it into batches of the elements
     * ahead, in order.
     */
    @Override
    public EnhancedIntStream stream() {
        return streamOf(iterator());
    }

    /**
     * {@inheritDoc} The array is as long as the number of elements the walk found, which is the size at some point
     * during the call if other threads update the set.
     */
    @Override
    public int[] toArray() {
        return collect(iterator(), new int[size()], true);
    }

    /**
     * {@inheritDoc} If the array is too short, a new array is returned instead, exactly as long as the number of
     * elements the walk found.
     */
    @Override
    public int[] toArray(int[] into) {
        Objects.requireNonNull(into, "into");
        return collect(iterator(), into, false);
    }

    private static void forEachRemaining(PrimitiveIterator.OfInt iterator, IntConsumer action) {
        while (iterator.hasNext()) {
            action.accept(iterator.nextInt());
        }
    }

    private static boolean testWhile(PrimitiveIterator.OfInt iterator, IntPredicate predicate) {
        while (iterator.hasNext()) {
            if (!predicate.test(iterator.nextInt())) {
                return false;
            }
        }
        return true;
    }

    private static EnhancedIntStream streamOf(PrimitiveIterator.OfInt iterator) {
        return EnhancedIntStream.of(StreamSupport.intStream(new IntSkipListSpliterator(iterator), false));
    }

    /**
     * Fills {@code initial} with the elements the iterator shows and grows into a copy when it fills up. The result is
     * trimmed to the element count when the walk grew past {@code initial} or {@code exact} says the length must be the
     * count.
     */
    private static int[] collect(PrimitiveIterator.OfInt iterator, int[] initial, boolean exact) {
        int[] result = initial;
        int count = 0;
        while (iterator.hasNext()) {
            if (count == result.length) {
                result = Arrays.copyOf(result, grownLength(count));
            }
            result[count] = iterator.nextInt();
            count++;
        }
        if (result.length != count && (exact || result != initial)) {
            return Arrays.copyOf(result, count);
        }
        return result;
    }

    /**
     * Returns the length a full array grows to: it doubles, and grows by at least a few elements.
     */
    private static int grownLength(int length) {
        return Math.addExact(length, Math.max(length, MINIMUM_GROWTH));
    }

    // ---- ranges ----

    /**
     * {@inheritDoc} The action runs once per element seen, without any lock.
     */
    @Override
    public void forEach(int firstElement, int lastElement, IntConsumer action) {
        Objects.requireNonNull(action, "action");
        forEachRemaining(rangeIterator(firstElement, lastElement), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per element seen, without any lock.
     */
    @Override
    public boolean forEachWhile(int firstElement, int lastElement, IntPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(rangeIterator(firstElement, lastElement), predicate);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int[] toArray(int firstElement, int lastElement) {
        return collect(rangeIterator(firstElement, lastElement), new int[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public EnhancedIntStream stream(int firstElement, int lastElement) {
        return streamOf(rangeIterator(firstElement, lastElement));
    }

    /**
     * {@inheritDoc} The elements are removed one at a time, so the operation is not atomic as a whole.
     */
    @Override
    public boolean removeRange(int firstElement, int lastElement) {
        final PrimitiveIterator.OfInt iterator = rangeIterator(firstElement, lastElement);
        boolean changed = false;
        while (iterator.hasNext()) {
            changed |= removeElement(iterator.nextInt());
        }
        return changed;
    }

    /**
     * Returns an iterator over the elements from the first element to the last element, both inclusive, positioned when
     * this method is called.
     */
    private PrimitiveIterator.OfInt rangeIterator(int firstElement, int lastElement) {
        requireOrderedBounds(firstElement, lastElement);
        return new IntSkipListIterator(this, ceilingNode(firstElement, true), lastElement);
    }

    private static void requireOrderedBounds(int firstElement, int lastElement) {
        if (firstElement > lastElement) {
            throw new IllegalArgumentException("firstElement (" + firstElement + ") is greater than lastElement ("
                    + lastElement + ")");
        }
    }

    // ---- descending ranges ----

    /**
     * {@inheritDoc} The action runs once per element seen, without any lock.
     */
    @Override
    public void forEachDescending(int firstElement, int lastElement, IntConsumer action) {
        Objects.requireNonNull(action, "action");
        forEachRemaining(descendingIterator(firstElement, lastElement), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per element seen, without any lock.
     */
    @Override
    public boolean forEachWhileDescending(int firstElement, int lastElement, IntPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(descendingIterator(firstElement, lastElement), predicate);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int[] toArrayDescending(int firstElement, int lastElement) {
        return collect(descendingIterator(firstElement, lastElement), new int[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public EnhancedIntStream streamDescending(int firstElement, int lastElement) {
        return streamOf(descendingIterator(firstElement, lastElement));
    }

    /**
     * Returns an iterator over the elements from the last element down to the first element, both inclusive,
     * positioned when this method is called.
     */
    private PrimitiveIterator.OfInt descendingIterator(int firstElement, int lastElement) {
        requireOrderedBounds(firstElement, lastElement);
        return new IntSkipListDescendingIterator(this, floorNode(lastElement, true), firstElement);
    }

    // ---- Object methods ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int total = 0;
        final PrimitiveIterator.OfInt iterator = iterator();
        while (iterator.hasNext()) {
            total += Integer.hashCode(iterator.nextInt());
        }
        return total;
    }

    /**
     * {@inheritDoc} The elements are in ascending order.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder();
        text.append('[');
        final PrimitiveIterator.OfInt iterator = iterator();
        while (iterator.hasNext()) {
            text.append(iterator.nextInt());
            if (iterator.hasNext()) {
                text.append(", ");
            }
        }
        return text.append(']').toString();
    }

    /**
     * {@inheritDoc} Each set is asked for the elements of the other, one at a time, so the result is misleading if
     * either set is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        return other instanceof IntSet that && containsAll(that) && that.containsAll(this);
    }

    /**
     * Replaces this set in a stream by a proxy that writes its elements in ascending order and builds a new set from
     * them when it is read.
     */
    private Object writeReplace() {
        return new IntConcurrentSkipListSetSerialForm(this);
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
