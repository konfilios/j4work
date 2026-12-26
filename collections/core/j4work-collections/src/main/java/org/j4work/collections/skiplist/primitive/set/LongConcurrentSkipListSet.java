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
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.StreamSupport;
import org.j4work.collections.primitive.set.LongSet;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.jspecify.annotations.Nullable;

/**
 * A concurrent sorted set of {@code long} elements, a lock-free skip list that boxes nothing: the elements are fields
 * of the nodes of one sorted linked list, with towers of index nodes above it that a search descends. The algorithm is
 * that of the JDK's {@code ConcurrentSkipListMap}, written for a set; an element is deleted by one compare-and-set that
 * appends a marker to its node. The index is half as dense as the JDK's.
 *
 * <p>This set implements {@code ConcurrentSortedLongSet}, which states what it guarantees to several threads. It does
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
public class LongConcurrentSkipListSet extends AbstractLongSkipList
        implements ConcurrentSortedLongSet, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The least length a result array grows to.
     */
    private static final int MINIMUM_GROWTH = 8;

    /**
     * Creates an empty set.
     */
    public LongConcurrentSkipListSet() {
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
    public LongConcurrentSkipListSet(LongSet source) {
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
    public LongConcurrentSkipListSet(long[] elements) {
        super();
        for (final long element : Objects.requireNonNull(elements, "elements")) {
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
    public LongConcurrentSkipListSet(Collection<? extends Long> elements) {
        super();
        for (final Long element : Objects.requireNonNull(elements, "elements")) {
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
    public static LongConcurrentSkipListSet of(long... elements) {
        return new LongConcurrentSkipListSet(elements);
    }

    private static long elementOf(@Nullable Long element) {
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
    public boolean contains(long element) {
        return containsElement(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(long[] elements) {
        Objects.requireNonNull(elements, "elements");
        for (final long element : elements) {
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
    public boolean containsAll(LongSet elements) {
        Objects.requireNonNull(elements, "elements");
        final PrimitiveIterator.OfLong iterator = elements.iterator();
        while (iterator.hasNext()) {
            if (!contains(iterator.nextLong())) {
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
    public boolean add(long element) {
        return addElement(element);
    }

    /**
     * {@inheritDoc} The adds are single-element operations: concurrent readers see the elements arrive one by one.
     */
    @Override
    public boolean addAll(long[] elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final long element : elements) {
            changed |= add(element);
        }
        return changed;
    }

    /**
     * {@inheritDoc} The adds are single-element operations, so the other set may change while it is read.
     */
    @Override
    public boolean addAll(LongSet elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        final PrimitiveIterator.OfLong iterator = elements.iterator();
        while (iterator.hasNext()) {
            changed |= add(iterator.nextLong());
        }
        return changed;
    }

    /**
     * {@inheritDoc} The adds are single-element operations: concurrent readers see the elements arrive one by one.
     */
    @Override
    public boolean addAll(Collection<? extends Long> elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final Long element : elements) {
            changed |= add(elementOf(element));
        }
        return changed;
    }

    // ---- removal ----

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean remove(long element) {
        return removeElement(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(long[] elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        for (final long element : elements) {
            changed |= remove(element);
        }
        return changed;
    }

    /**
     * {@inheritDoc} The removals are single-element operations, so the other set may change while it is read; removing
     * a set from itself empties it.
     */
    @Override
    public boolean removeAll(LongSet elements) {
        Objects.requireNonNull(elements, "elements");
        boolean changed = false;
        final PrimitiveIterator.OfLong iterator = elements.iterator();
        while (iterator.hasNext()) {
            changed |= remove(iterator.nextLong());
        }
        return changed;
    }

    /**
     * {@inheritDoc} The array is first entered into a set of its own, so that the cost is linear in the two lengths
     * and not their product.
     */
    @Override
    public boolean retainAll(long[] elements) {
        Objects.requireNonNull(elements, "elements");
        return retainAll(new LongConcurrentSkipListSet(elements));
    }

    /**
     * {@inheritDoc} This set is walked and each element the other lacks is removed on its own, as {@link #removeIf}
     * does, so the operation is weakly consistent: an element another thread adds meanwhile may or may not be examined.
     */
    @Override
    public boolean retainAll(LongSet elements) {
        Objects.requireNonNull(elements, "elements");
        return removeIf(element -> !elements.contains(element));
    }

    /**
     * {@inheritDoc} The predicate runs once per element seen, without any lock.
     */
    @Override
    public boolean removeIf(LongPredicate filter) {
        Objects.requireNonNull(filter, "filter");
        boolean changed = false;
        final PrimitiveIterator.OfLong iterator = iterator();
        while (iterator.hasNext()) {
            final long element = iterator.nextLong();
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
        LongSetNode removed = removeFirstNode();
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
    public OptionalLong findFirst() {
        return optionalOf(firstNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findLast() {
        return optionalOf(lastNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long firstOrDefault(long absentValue) {
        return elementOrDefault(firstNode(), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long lastOrDefault(long absentValue) {
        return elementOrDefault(lastNode(), absentValue);
    }

    // ---- neighbours ----

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findFloor(long element) {
        return optionalOf(floorNode(element, true));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findCeiling(long element) {
        return optionalOf(ceilingNode(element, true));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findLower(long element) {
        return optionalOf(floorNode(element, false));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findHigher(long element) {
        return optionalOf(ceilingNode(element, false));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long floorOrDefault(long element, long absentValue) {
        return elementOrDefault(floorNode(element, true), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long ceilingOrDefault(long element, long absentValue) {
        return elementOrDefault(ceilingNode(element, true), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long lowerOrDefault(long element, long absentValue) {
        return elementOrDefault(floorNode(element, false), absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long higherOrDefault(long element, long absentValue) {
        return elementOrDefault(ceilingNode(element, false), absentValue);
    }

    // ---- polls ----

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong pollFirst() {
        return optionalOf(removeFirstNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong pollLast() {
        return optionalOf(removeLastNode());
    }

    private static OptionalLong optionalOf(@Nullable LongSetNode node) {
        if (node == null) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(node.key);
    }

    private static long elementOrDefault(@Nullable LongSetNode node, long absentValue) {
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
    public void forEach(LongConsumer action) {
        Objects.requireNonNull(action, "action");
        forEachRemaining(iterator(), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per element seen, in ascending order, without any lock.
     */
    @Override
    public boolean forEachWhile(LongPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(iterator(), predicate);
    }

    /**
     * {@inheritDoc} The iterator is ascending and weakly consistent, and supports {@code remove}.
     */
    @Override
    public PrimitiveIterator.OfLong iterator() {
        return new LongSkipListIterator(this, firstNode());
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is ascending, weakly consistent and never throws {@code ConcurrentModificationException}: it
     * reflects the set at some point at or after the call. {@code parallel()} splits it into batches of the elements
     * ahead, in order.
     */
    @Override
    public EnhancedLongStream stream() {
        return streamOf(iterator());
    }

    /**
     * {@inheritDoc} The array is as long as the number of elements the walk found, which is the size at some point
     * during the call if other threads update the set.
     */
    @Override
    public long[] toArray() {
        return collect(iterator(), new long[size()], true);
    }

    /**
     * {@inheritDoc} If the array is too short, a new array is returned instead, exactly as long as the number of
     * elements the walk found.
     */
    @Override
    public long[] toArray(long[] into) {
        Objects.requireNonNull(into, "into");
        return collect(iterator(), into, false);
    }

    private static void forEachRemaining(PrimitiveIterator.OfLong iterator, LongConsumer action) {
        while (iterator.hasNext()) {
            action.accept(iterator.nextLong());
        }
    }

    private static boolean testWhile(PrimitiveIterator.OfLong iterator, LongPredicate predicate) {
        while (iterator.hasNext()) {
            if (!predicate.test(iterator.nextLong())) {
                return false;
            }
        }
        return true;
    }

    private static EnhancedLongStream streamOf(PrimitiveIterator.OfLong iterator) {
        return EnhancedLongStream.of(StreamSupport.longStream(new LongSkipListSpliterator(iterator), false));
    }

    /**
     * Fills {@code initial} with the elements the iterator shows and grows into a copy when it fills up. The result is
     * trimmed to the element count when the walk grew past {@code initial} or {@code exact} says the length must be the
     * count.
     */
    private static long[] collect(PrimitiveIterator.OfLong iterator, long[] initial, boolean exact) {
        long[] result = initial;
        int count = 0;
        while (iterator.hasNext()) {
            if (count == result.length) {
                result = Arrays.copyOf(result, grownLength(count));
            }
            result[count] = iterator.nextLong();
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
    public void forEach(long firstElement, long lastElement, LongConsumer action) {
        Objects.requireNonNull(action, "action");
        forEachRemaining(rangeIterator(firstElement, lastElement), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per element seen, without any lock.
     */
    @Override
    public boolean forEachWhile(long firstElement, long lastElement, LongPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(rangeIterator(firstElement, lastElement), predicate);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long[] toArray(long firstElement, long lastElement) {
        return collect(rangeIterator(firstElement, lastElement), new long[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public EnhancedLongStream stream(long firstElement, long lastElement) {
        return streamOf(rangeIterator(firstElement, lastElement));
    }

    /**
     * {@inheritDoc} The elements are removed one at a time, so the operation is not atomic as a whole.
     */
    @Override
    public boolean removeRange(long firstElement, long lastElement) {
        final PrimitiveIterator.OfLong iterator = rangeIterator(firstElement, lastElement);
        boolean changed = false;
        while (iterator.hasNext()) {
            changed |= removeElement(iterator.nextLong());
        }
        return changed;
    }

    /**
     * Returns an iterator over the elements from the first element to the last element, both inclusive, positioned when
     * this method is called.
     */
    private PrimitiveIterator.OfLong rangeIterator(long firstElement, long lastElement) {
        requireOrderedBounds(firstElement, lastElement);
        return new LongSkipListIterator(this, ceilingNode(firstElement, true), lastElement);
    }

    private static void requireOrderedBounds(long firstElement, long lastElement) {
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
    public void forEachDescending(long firstElement, long lastElement, LongConsumer action) {
        Objects.requireNonNull(action, "action");
        forEachRemaining(descendingIterator(firstElement, lastElement), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per element seen, without any lock.
     */
    @Override
    public boolean forEachWhileDescending(long firstElement, long lastElement, LongPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(descendingIterator(firstElement, lastElement), predicate);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long[] toArrayDescending(long firstElement, long lastElement) {
        return collect(descendingIterator(firstElement, lastElement), new long[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public EnhancedLongStream streamDescending(long firstElement, long lastElement) {
        return streamOf(descendingIterator(firstElement, lastElement));
    }

    /**
     * Returns an iterator over the elements from the last element down to the first element, both inclusive,
     * positioned when this method is called.
     */
    private PrimitiveIterator.OfLong descendingIterator(long firstElement, long lastElement) {
        requireOrderedBounds(firstElement, lastElement);
        return new LongSkipListDescendingIterator(this, floorNode(lastElement, true), firstElement);
    }

    // ---- Object methods ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int total = 0;
        final PrimitiveIterator.OfLong iterator = iterator();
        while (iterator.hasNext()) {
            total += Long.hashCode(iterator.nextLong());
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
        final PrimitiveIterator.OfLong iterator = iterator();
        while (iterator.hasNext()) {
            text.append(iterator.nextLong());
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
        return other instanceof LongSet that && containsAll(that) && that.containsAll(this);
    }

    /**
     * Replaces this set in a stream by a proxy that writes its elements in ascending order and builds a new set from
     * them when it is read.
     */
    private Object writeReplace() {
        return new LongConcurrentSkipListSetSerialForm(this);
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
