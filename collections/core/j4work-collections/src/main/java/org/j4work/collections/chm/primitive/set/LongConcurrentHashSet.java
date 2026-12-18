// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.set;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.collection.CollectionOps;
import org.j4work.collections.chm.internal.primitive.LongKeyedNode;
import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.StreamSupport;
import org.j4work.collections.primitive.set.ConcurrentLongSet;
import org.j4work.collections.primitive.set.LongSet;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * A concurrent hash set of {@code long} elements, on the shared core: the layer is a {@code LongSetNode}, which
 * holds the element and nothing else, and the bucket walks that compare elements with {@code ==}. Everything else
 * (table, counting, resize) is the core's, and the element of a node is the key of its {@code LongKeyedNode}.
 *
 * <p>This set implements {@code ConcurrentLongSet}, which states what it guarantees to several threads. It does not
 * implement {@code java.util.Set} and has no boxed overload: a primitive collection that did would autobox silently, so
 * a primitive collection has its own interface with primitive signatures. The one boxing point
 * left is the control-head {@code HashNode.find(int, Object)}, taken while a bucket is moving.
 *
 * <p>The hash of an element is {@code Long.hashCode(element)} spread like the boxed set's, so a differential test
 * against a set of {@code Long} sees the same bucket for the same element. The policy's
 * initial table length, growth load factor and shrink on clear apply to this set; its treeify threshold does not,
 * as this set never makes a tree.
 *
 * <p>Treeification does not happen in this set: it records a size change itself and never calls the core's
 * {@code finishInsertion}, so a bucket stays a chain whatever its length.
 * A {@code long} element aliases another when the halves of the two agree after folding ({@code Long.hashCode}),
 * which is easy to arrange on purpose, so a chain can grow without bound under a hostile element set; primitive
 * buckets have no tree bin, so this set is for elements the caller controls.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> {@code contains} is lock-free; one cast to {@code LongSetNode} per node visited.</li>
 *   <li><b>Write path:</b> {@code add} is a compare-and-set into an empty bucket, otherwise a lock on the bucket's
 *       first node; an element found in the first node is reported without taking the lock.</li>
 *   <li><b>Memory:</b> one {@code LongSetNode} per element, no boxed element.</li>
 *   <li><b>Ordering, iteration consistency:</b> no iteration order is promised; iterators and traversals are weakly
 *       consistent.</li>
 *   <li><b>size():</b> the core's striped count.</li>
 *   <li><b>Resize behaviour:</b> the core's cooperative transfer.</li>
 * </ul>
 *
 * <p><b>The surface.</b> The surface is that of the object set, with every collection argument given two overloads, an
 * array of {@code long} and a {@code LongSet}: {@code addAll}, {@code removeAll}, {@code retainAll} and
 * {@code containsAll}. A bulk operation returns whether the set changed ({@code containsAll}: whether every element
 * is present), as {@code java.util.Set} does, and not a count. Set algebra that produces copies (union, intersection,
 * difference) is not part of this class.
 *
 * <p><b>Concurrency contract.</b> {@code add}, {@code contains} and {@code remove} are atomic per element. The bulk
 * operations are not atomic as a whole: each is a sequence of single-element operations, weakly consistent against
 * concurrent updates, so an element another thread adds while {@code retainAll} runs may or may not be examined.
 * {@code retainAll} walks this set and removes, element by element, what the argument lacks; {@code removeIf} removes
 * each element the predicate accepts the same way. {@code forEach}, {@code forEachWhile}, {@code removeIf} and the
 * iterator are traversals: their callbacks run outside the bucket lock, once per element seen, and may update this
 * set; the traversal shows such a change or not, as it would show the change of another thread.
 *
 * <p>Serial form: the table policy (a {@code TablePolicy}), the number of elements as a {@code long}, then each
 * element as a {@code true} and the element, then a {@code false}, written through its serial form; a set that is
 * deserialized has the policy it was written with.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. This class is serialized through a proxy
 * that brings back this class, and the proxy is not inherited: a subclass that is to be serializable declares its
 * own serial form, otherwise writing it throws {@code NotSerializableException}.
 */
public class LongConcurrentHashSet extends AbstractLongConcurrentHashSet
        implements ConcurrentLongSet, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty set with the default initial capacity.
     */
    public LongConcurrentHashSet() {
        super();
    }

    /**
     * Creates an empty set that can take about {@code initialCapacity} elements without resizing.
     */
    public LongConcurrentHashSet(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty set with the initial table length of the given table policy.
     */
    public LongConcurrentHashSet(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty set that can take about {@code initialCapacity} elements without resizing and decides by the
     * given table policy. The first table is sized for the capacity at the growth load factor of the policy, so the
     * elements fit before the table first doubles.
     *
     * @param initialCapacity the number of elements to accommodate
     * @param policy the variation points of the table
     * @throws IllegalArgumentException if the capacity is negative
     */
    public LongConcurrentHashSet(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    /**
     * Creates a set with the elements of the given set and the default table policy, sized for its {@code size()}. The
     * given set is read once through its {@code forEach}; if it changes meanwhile, the copy is weakly consistent with
     * it.
     * Each element is entered through the protected {@code addElement}, which a subclass can override; such an override
     * runs before the fields of the subclass are initialised.
     *
     * @param source the set whose elements are copied
     * @throws NullPointerException if the set is null
     */
    public LongConcurrentHashSet(LongSet source) {
        super(sizeOf(source));
        source.forEach(this::addElement);
    }

    private static int sizeOf(LongSet source) {
        return Objects.requireNonNull(source, "source").size();
    }

    /**
     * Creates a set with the given elements and the default table policy, sized for the length of the array. The array
     * is read once, front to back.
     * Each element is entered through the protected {@code addElement}, which a subclass can override; such an override
     * runs before the fields of the subclass are initialised.
     *
     * @param elements the elements to enter
     * @throws NullPointerException if the array is null
     */
    public LongConcurrentHashSet(long[] elements) {
        super(Objects.requireNonNull(elements, "elements").length);
        for (final long element : elements) {
            addElement(element);
        }
    }

    /**
     * Creates a set with the elements of the given collection, unboxing each, and the default table policy, sized for
     * its {@code size()}. The collection is read once through its iterator; if it changes meanwhile, the set is weakly
     * consistent with it. The elements are entered as they are met, so a null element ends the construction by the
     * exception.
     * Each element is entered through the protected {@code addElement}, which a subclass can override; such an override
     * runs before the fields of the subclass are initialised.
     *
     * @param elements the elements to enter
     * @throws NullPointerException if the collection is null or holds a null element
     */
    public LongConcurrentHashSet(Collection<? extends Long> elements) {
        super(Objects.requireNonNull(elements, "elements").size());
        for (final Long element : elements) {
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
    public static LongConcurrentHashSet of(long... elements) {
        return new LongConcurrentHashSet(elements);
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
        tryPresize(elements.length);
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
        tryPresize(elements.size());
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
        tryPresize(elements.size());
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
     * {@inheritDoc} The array is first entered into a set of its own, so that the cost is linear and not the product of
     * the two lengths.
     */
    @Override
    public boolean retainAll(long[] elements) {
        Objects.requireNonNull(elements, "elements");
        final LongConcurrentHashSet retained = new LongConcurrentHashSet(elements.length);
        retained.addAll(elements);
        return retainAll(retained);
    }

    /**
     * {@inheritDoc} This set is walked and each element the other lacks is removed on its own, under its bucket lock,
     * as {@link #removeIf} does, so the operation is weakly consistent: an element another thread adds meanwhile may or
     * may not be examined.
     */
    @Override
    public boolean retainAll(LongSet elements) {
        Objects.requireNonNull(elements, "elements");
        return removeIf(element -> !elements.contains(element));
    }

    /**
     * {@inheritDoc} The predicate runs outside any bucket lock, once per element seen.
     */
    @Override
    public boolean removeIf(LongPredicate filter) {
        return removeElementsIf(filter);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        clearElements();
    }

    // ---- size ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return countAsInt(longElementCount());
    }

    /**
     * Returns the number of elements as a long; an estimate while other threads update the set.
     */
    public long elementCount() {
        return longElementCount();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return hasNoElements();
    }

    // ---- traversal ----

    /**
     * {@inheritDoc} The action runs outside any bucket lock, once per element seen.
     */
    @Override
    public void forEach(LongConsumer action) {
        forEachElement(action);
    }

    /**
     * {@inheritDoc} The predicate runs outside any bucket lock, once per element seen.
     */
    @Override
    public boolean forEachWhile(LongPredicate predicate) {
        return forEachElementWhile(predicate);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PrimitiveIterator.OfLong iterator() {
        return newElementIterator();
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is weakly consistent and never throws {@code ConcurrentModificationException}: it reflects the set
     * at some point at or after the call. {@code parallel()} splits it by ranges of the table.
     */
    @Override
    public EnhancedLongStream stream() {
        return EnhancedLongStream.of(StreamSupport.longStream(newElementSpliterator(), false));
    }

    /**
     * {@inheritDoc} The array is as long as the number of elements the walk found, which is the size at some point
     * during the call if other threads update the set.
     */
    @Override
    public long[] toArray() {
        return collect(new long[size()], true);
    }

    /**
     * {@inheritDoc} If the array is too short, a new array is returned instead, exactly as long as the number of
     * elements the walk found.
     */
    @Override
    public long[] toArray(long[] into) {
        Objects.requireNonNull(into, "into");
        return collect(into, false);
    }

    /**
     * Fills {@code initial} with the elements and grows into a copy when it fills up. The result is trimmed to the
     * element count when the walk grew past {@code initial} or {@code exact} says the length must be the count.
     */
    private long[] collect(long[] initial, boolean exact) {
        long[] result = initial;
        int count = 0;
        final PrimitiveIterator.OfLong iterator = newElementIterator();
        while (iterator.hasNext()) {
            if (count == result.length) {
                result = Arrays.copyOf(result, CollectionOps.grownLength(count));
            }
            result[count] = iterator.nextLong();
            count++;
        }
        if (result.length != count && (exact || result != initial)) {
            return Arrays.copyOf(result, count);
        }
        return result;
    }

    // ---- Object methods ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return elementsHashCode();
    }

    /**
     * {@inheritDoc} The elements are in no particular order.
     */
    @Override
    public String toString() {
        return elementsToString();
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

    // ---- serialization ----

    /**
     * Replaces this set in a stream by a proxy that writes its table policy and then its elements. The policy is a
     * final field that a constructor sets, so the set itself could not read it back; the proxy builds the set with it.
     */
    private Object writeReplace() {
        return new LongConcurrentHashSetSerialForm(this);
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
