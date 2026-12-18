package org.j4work.collections.chm.fastutil;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ObjectSpliterators;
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
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collector;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.set.AbstractObjectConcurrentHashSet;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash set of objects behind the fastutil interface {@code ObjectSet}: the class extends
 * {@link AbstractObjectConcurrentHashSet} and implements the interface, so it holds no state of its own and wraps no
 * other set. It offers the members of fastutil's {@code ObjectOpenHashSet} that its table can serve.
 *
 * <p><b>Nulls.</b> The set holds a null element, as {@code ObjectOpenHashSet} does, although the table of this
 * library never does: a null enters the table as one marker object and every way out turns the marker back into null.
 * The marker never reaches a function of the caller, a result, an iterator, a stream or a serial form.
 * {@code get(null)} returns null whether the set holds null or not, as it does in fastutil.
 *
 * <p><b>Under concurrent writes.</b> {@code add}, {@code contains}, {@code remove}, {@code addOrGet} and {@code get}
 * are each one atomic operation of the base: when any number of threads add the same element exactly one {@code add}
 * returns true, and likewise for {@code remove}; {@code addOrGet} and {@code get} return the instance that the set
 * stores, which may be an equal object other than the argument. The methods that fastutil builds from several of
 * those, {@code addAll}, {@code containsAll}, {@code removeAll}, {@code retainAll} and {@code removeIf}, make one
 * atomic call per element and are not atomic as a whole. The methods that traverse the set ({@code forEach},
 * {@code toArray}, the streams, {@code equals}, {@code hashCode}, {@code toString}, {@code clone} and the iterator) are
 * weakly consistent: they reflect the set at some moment during the call and may or may not show a concurrent write,
 * an iterator never throws {@code ConcurrentModificationException}, and a weakly consistent traversal may return an
 * element twice if it is removed and added again meanwhile. {@code size()} is an estimate while other threads write,
 * and {@code clear()} is not atomic: a concurrent reader of a set that is being cleared sees some elements removed and
 * some not. The functions passed to {@code removeIf} and {@code forEach}, and the collection that {@code removeAll}
 * and {@code retainAll} ask, run outside any lock, once per element seen.
 *
 * <p><b>The iterator</b> is weakly consistent, and its {@code remove} removes, atomically, the element that
 * {@code next()} returned last; it does nothing if another thread removed that element first, and a second
 * {@code remove} without a {@code next()} between throws {@code IllegalStateException}. The spliterator does not claim
 * to know the size, because the size changes while other threads write.
 *
 * <p><b>Equality.</b> As in fastutil, the set equals any {@code Set} of the same size that contains every one of its
 * elements, the null element included, and its text is {@code {element, element}} with {@code null} for a null element
 * and {@code (this collection)} for an element that is the set itself. Its hash code is the sum of the hash codes of
 * the elements, with 0 for null, that skips an element that is the set itself, as fastutil's open hash set does; the
 * order of the elements is not defined.
 *
 * <p><b>Other differences from fastutil's open hash set.</b> {@code ensureCapacity(int)} is offered and does nothing,
 * as the table grows by itself, and {@code trim()} and {@code trim(int)} are not offered, because the table has no
 * concurrent shrink. The load factor of the constructors that take one is the growth load factor of a table policy,
 * {@code TablePolicy.DEFAULT.withGrowthLoadFactor}, and has the range of that method, not the range of fastutil. The
 * order of the elements is that of this library's table. The constants of fastutil's {@code Hash} interface are not
 * inherited; use {@code Hash} itself. {@code clone()} returns a new set of this class with the same policy and
 * elements, made by one weakly consistent traversal and so not an atomic snapshot. The static factories {@code of}
 * and the collectors {@code toSet} and {@code toSetWithExpectedSize} are those of fastutil's class; as there, the
 * factories with several elements reject a repeated element with {@code IllegalArgumentException}. The constructors
 * that take a collection, an iterator or an array copy the elements one by one; a source that other threads change
 * meanwhile gives a copy that is weakly consistent with it.
 *
 * <p><b>Serialization.</b> The set is {@code Serializable} through its own serial form, a proxy that writes the table
 * policy, a size hint and then each element as a flag and the object, a null element as a real null; a set that is
 * read back has the policy it was written with. The serial form is not the one of fastutil's open hash set, and a
 * stream of one cannot be read as the other. The serial form is not inherited: a subclass that is to be serializable
 * declares its own serial form, otherwise writing it throws {@code NotSerializableException}.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise.
 *
 * <p>Kind: element class, written by hand. It depends on no primitive type.
 *
 * @param <K> the type of the elements, which may be null
 */
public class FastutilObjectConcurrentHashSet<K extends @Nullable Object> extends AbstractObjectConcurrentHashSet<Object>
        implements ObjectSet<K>, Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    // ---- constructors ----

    /**
     * Creates an empty set with the default initial capacity.
     */
    public FastutilObjectConcurrentHashSet() {
        super();
    }

    /**
     * Creates an empty set that can take about {@code expected} elements without resizing.
     *
     * @throws IllegalArgumentException if the capacity is negative
     */
    public FastutilObjectConcurrentHashSet(int expected) {
        super(expected);
    }

    /**
     * Creates an empty set with the initial table length of the given table policy.
     */
    public FastutilObjectConcurrentHashSet(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty set that can take about {@code expected} elements without resizing and decides by the given
     * table policy.
     *
     * @throws IllegalArgumentException if the capacity is negative
     */
    public FastutilObjectConcurrentHashSet(int expected, TablePolicy policy) {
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
    public FastutilObjectConcurrentHashSet(int expected, float loadFactor) {
        this(expected, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a set with the elements of the given collection and the given load factor, as
     * {@link #FastutilObjectConcurrentHashSet(int, float)} takes the factor, sized from its {@code size()}.
     *
     * @param elements the collection whose elements are copied
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the collection is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilObjectConcurrentHashSet(Collection<? extends K> elements, float loadFactor) {
        this(elements, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a set with the elements of the given collection and the default table policy, sized from its
     * {@code size()}.
     *
     * @param elements the collection whose elements are copied
     * @throws NullPointerException if the collection is null
     */
    public FastutilObjectConcurrentHashSet(Collection<? extends K> elements) {
        this(elements, TablePolicy.DEFAULT);
    }

    /**
     * Creates a set with the elements of the given collection and the given table policy, sized from its
     * {@code size()}. The elements are added one by one in the iteration order of the collection; if it changes
     * meanwhile, the copy is weakly consistent with it.
     *
     * @param elements the collection whose elements are copied
     * @param policy the table policy
     * @throws NullPointerException if the collection or the policy is null
     */
    public FastutilObjectConcurrentHashSet(Collection<? extends K> elements, TablePolicy policy) {
        super(sizeOf(elements), policy);
        addEach(elements);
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
    public FastutilObjectConcurrentHashSet(ObjectCollection<? extends K> elements, float loadFactor) {
        this(elements, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a set with the elements of the given fastutil collection and the default table policy, sized from its
     * {@code size()}.
     *
     * @param elements the collection whose elements are copied
     * @throws NullPointerException if the collection is null
     */
    public FastutilObjectConcurrentHashSet(ObjectCollection<? extends K> elements) {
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
    public FastutilObjectConcurrentHashSet(ObjectCollection<? extends K> elements, TablePolicy policy) {
        super(sizeOf(elements), policy);
        addEach(elements);
    }

    /**
     * Creates a set with the elements of the given iterator and the given load factor.
     *
     * @param elements the iterator whose elements fill the set
     * @param loadFactor the load factor that governs the growth of the table
     * @throws NullPointerException if the iterator is null
     * @throws IllegalArgumentException if the policy rejects the factor
     */
    public FastutilObjectConcurrentHashSet(Iterator<? extends K> elements, float loadFactor) {
        this(elements, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates a set with the elements of the given iterator and the default table policy.
     *
     * @param elements the iterator whose elements fill the set
     * @throws NullPointerException if the iterator is null
     */
    public FastutilObjectConcurrentHashSet(Iterator<? extends K> elements) {
        this(elements, TablePolicy.DEFAULT);
    }

    /**
     * Creates a set with the elements of the given iterator and the given table policy.
     *
     * @param elements the iterator whose elements fill the set
     * @param policy the table policy
     * @throws NullPointerException if the iterator or the policy is null
     */
    public FastutilObjectConcurrentHashSet(Iterator<? extends K> elements, TablePolicy policy) {
        super(policy);
        while (elements.hasNext()) {
            addElement(StoredNull.stored(elements.next()));
        }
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
    public FastutilObjectConcurrentHashSet(K[] elements, int offset, int length, float loadFactor) {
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
    public FastutilObjectConcurrentHashSet(K[] elements, int offset, int length) {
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
    public FastutilObjectConcurrentHashSet(K[] elements, int offset, int length, TablePolicy policy) {
        super(Math.max(length, 0), policy);
        ObjectArrays.ensureOffsetLength(elements, offset, length);
        for (int index = 0; index < length; index++) {
            addElement(StoredNull.stored(elements[offset + index]));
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
    public FastutilObjectConcurrentHashSet(K[] elements, float loadFactor) {
        this(elements, 0, elements.length, loadFactor);
    }

    /**
     * Creates a set with the elements of the array and the default table policy.
     *
     * @param elements the array whose elements fill the set
     * @throws NullPointerException if the array is null
     */
    public FastutilObjectConcurrentHashSet(K[] elements) {
        this(elements, 0, elements.length);
    }

    /**
     * Creates a set with the elements of the array and the given table policy.
     *
     * @param elements the array whose elements fill the set
     * @param policy the table policy
     * @throws NullPointerException if the array or the policy is null
     */
    public FastutilObjectConcurrentHashSet(K[] elements, TablePolicy policy) {
        this(elements, 0, elements.length, policy);
    }

    private static int sizeOf(Collection<?> elements) {
        if (elements == null) {
            throw new NullPointerException("elements must not be null");
        }
        return elements.size();
    }

    // ---- static factories and collectors, as in fastutil's ObjectOpenHashSet ----

    /**
     * Returns a new empty set.
     */
    public static <K extends @Nullable Object> FastutilObjectConcurrentHashSet<K> of() {
        return new FastutilObjectConcurrentHashSet<>();
    }

    /**
     * Returns a new set with the given element.
     */
    public static <K extends @Nullable Object> FastutilObjectConcurrentHashSet<K> of(K element) {
        final FastutilObjectConcurrentHashSet<K> result = new FastutilObjectConcurrentHashSet<>(1);
        result.add(element);
        return result;
    }

    /**
     * Returns a new set with the given elements.
     *
     * @throws IllegalArgumentException if the elements are equal
     */
    public static <K extends @Nullable Object> FastutilObjectConcurrentHashSet<K> of(K first, K second) {
        final FastutilObjectConcurrentHashSet<K> result = new FastutilObjectConcurrentHashSet<>(2);
        result.addNew(first);
        result.addNew(second);
        return result;
    }

    /**
     * Returns a new set with the given elements.
     *
     * @throws IllegalArgumentException if two of the elements are equal
     */
    public static <K extends @Nullable Object> FastutilObjectConcurrentHashSet<K> of(K first, K second, K third) {
        final FastutilObjectConcurrentHashSet<K> result = new FastutilObjectConcurrentHashSet<>(3);
        result.addNew(first);
        result.addNew(second);
        result.addNew(third);
        return result;
    }

    /**
     * Returns a new set with the given elements.
     *
     * @throws IllegalArgumentException if two of the elements are equal
     * @throws NullPointerException if the array is null
     */
    @SafeVarargs
    public static <K extends @Nullable Object> FastutilObjectConcurrentHashSet<K> of(K... elements) {
        final FastutilObjectConcurrentHashSet<K> result = new FastutilObjectConcurrentHashSet<>(elements.length);
        for (final K element : elements) {
            result.addNew(element);
        }
        return result;
    }

    /**
     * Returns a collector that gathers the elements of a stream into a new set.
     */
    public static <K extends @Nullable Object> Collector<K, ?, FastutilObjectConcurrentHashSet<K>> toSet() {
        return Collector.of(FastutilObjectConcurrentHashSet::new, FastutilObjectConcurrentHashSet::add,
                FastutilObjectConcurrentHashSet::combine, Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns a collector that gathers the elements of a stream into a new set that is sized for the given number of
     * elements. When the stream is split for a parallel run, each part gets a smaller set, by the harmonic series 1,
     * 1/2, 1/3, as fastutil's does.
     */
    public static <K extends @Nullable Object> Collector<K, ?, FastutilObjectConcurrentHashSet<K>>
            toSetWithExpectedSize(int expectedSize) {
        if (expectedSize <= Hash.DEFAULT_INITIAL_SIZE) {
            return toSet();
        }
        final AtomicInteger suppliedCount = new AtomicInteger();
        return Collector.of(() -> new FastutilObjectConcurrentHashSet<>(partSize(expectedSize, suppliedCount)),
                FastutilObjectConcurrentHashSet::add, FastutilObjectConcurrentHashSet::combine,
                Collector.Characteristics.UNORDERED);
    }

    /**
     * Returns the size for the next set that the collector asks for: the expected size divided by the number of sets
     * asked for so far, rounded up.
     */
    private static int partSize(int expectedSize, AtomicInteger suppliedCount) {
        return 1 + (expectedSize - 1) / suppliedCount.incrementAndGet();
    }

    private FastutilObjectConcurrentHashSet<K> combine(FastutilObjectConcurrentHashSet<K> that) {
        addEach(that);
        return this;
    }

    /**
     * Adds the element and refuses it if an equal one is already there, as the factories of fastutil's set do.
     */
    private void addNew(K element) {
        if (!add(element)) {
            throw new IllegalArgumentException("Duplicate element: " + element);
        }
    }

    // ---- the stored form of an element ----

    /**
     * Returns the element that a stored form stands for: null for the marker, otherwise the stored object itself. The
     * table holds the marker where the caller's set holds a null; see {@link StoredNull}.
     */
    private K unmasked(@Nullable Object stored) {
        return StoredNull.value(stored);
    }

    // ---- membership and the single-element writes, each one atomic call of the base ----

    @Override
    public boolean add(K element) {
        return addElement(StoredNull.stored(element));
    }

    @Override
    public boolean contains(@Nullable Object element) {
        return containsElement(StoredNull.stored(element));
    }

    @Override
    public boolean remove(@Nullable Object element) {
        return removeElement(StoredNull.stored(element));
    }

    /**
     * Adds the element if no equal element is present and returns it; otherwise returns the element that is present
     * and leaves the set as it was. One atomic call of the base. The result is always the instance that the set
     * stores; it is null for a null element.
     */
    public K addOrGet(K element) {
        return unmasked(addElementOrGet(StoredNull.stored(element)));
    }

    /**
     * Returns the element of this set that equals the given one, or null if there is none: the instance that the set
     * stores, which may be another object than the argument. One lock-free call of the base. As in fastutil, a null
     * argument gives null whether the set holds a null element or not.
     */
    @Nullable
    public K get(@Nullable Object element) {
        return unmasked(findElement(StoredNull.stored(element)));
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
     *
     * @throws NullPointerException if the collection is null
     */
    @Override
    public boolean addAll(Collection<? extends K> elements) {
        return addEach(elements);
    }

    private boolean addEach(Iterable<? extends K> elements) {
        boolean changed = false;
        for (final K element : elements) {
            if (addElement(StoredNull.stored(element))) {
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Returns whether every element of the collection is in this set, one lock-free lookup each; a null element is in
     * the set if the set holds null.
     *
     * @throws NullPointerException if the collection is null
     */
    @Override
    public boolean containsAll(Collection<?> elements) {
        for (final Object element : elements) {
            if (!containsElement(StoredNull.stored(element))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Removes every element that the collection contains, one atomic call each; returns whether the set changed. The
     * collection is asked once per element seen, outside any lock.
     *
     * @throws NullPointerException if the collection is null
     */
    @Override
    public boolean removeAll(Collection<?> elements) {
        Objects.requireNonNull(elements, "elements");
        return removeElementsIf(stored -> elements.contains(unmasked(stored)));
    }

    /**
     * Removes every element that the collection does not contain, one atomic call each; returns whether the set
     * changed. The collection is asked once per element seen, outside any lock.
     *
     * @throws NullPointerException if the collection is null
     */
    @Override
    public boolean retainAll(Collection<?> elements) {
        Objects.requireNonNull(elements, "elements");
        return removeElementsIf(stored -> !elements.contains(unmasked(stored)));
    }

    /**
     * Removes the elements that satisfy the predicate, one atomic call each, not atomic as a whole; the predicate runs
     * outside any lock, once per element seen. Returns whether any element was removed.
     *
     * @throws NullPointerException if the predicate is null
     */
    @Override
    public boolean removeIf(Predicate<? super K> filter) {
        Objects.requireNonNull(filter, "filter");
        return removeElementsIf(stored -> filter.test(unmasked(stored)));
    }

    // ---- traversals: weakly consistent ----

    /**
     * Returns an iterator over the elements, in no particular order, whose {@code remove} removes the element last
     * returned.
     */
    @Override
    public ObjectIterator<K> iterator() {
        return new ElementIterator();
    }

    /**
     * Returns a spliterator over the elements that does not claim to know the size, because the size changes while
     * other threads write. A null element is possible, so the spliterator does not claim {@code NONNULL}.
     */
    @Override
    public ObjectSpliterator<K> spliterator() {
        return ObjectSpliterators.asSpliteratorUnknownSize(iterator(), Spliterator.DISTINCT);
    }

    /**
     * Performs the action on every element, in no particular order; the action runs outside any lock, once per
     * element seen.
     *
     * @throws NullPointerException if the action is null
     */
    @Override
    public void forEach(Consumer<? super K> action) {
        Objects.requireNonNull(action, "action");
        forEachElement(stored -> action.accept(unmasked(stored)));
    }

    /**
     * Returns the elements in an array, from one weakly consistent traversal.
     */
    @Override
    public Object[] toArray() {
        return elementList().toArray();
    }

    /**
     * Copies the elements into the array if it is long enough, with a null after the last element if there is room,
     * else into a new array of its type, from one weakly consistent traversal.
     */
    @Override
    public <T> T[] toArray(T[] target) {
        return elementList().toArray(target);
    }

    private List<K> elementList() {
        final List<K> elements = new ArrayList<>(size());
        forEachElement(stored -> elements.add(unmasked(stored)));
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
    public FastutilObjectConcurrentHashSet<K> clone() {
        return new FastutilObjectConcurrentHashSet<>(this, policy());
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
        return containsAll(that);
    }

    /**
     * Returns the sum of the hash codes of the elements, with 0 for null, that skips an element that is the set itself,
     * as fastutil's open hash set does; one weakly consistent traversal.
     */
    @Override
    public int hashCode() {
        int sum = 0;
        final Iterator<Object> elements = newElementIterator();
        while (elements.hasNext()) {
            final Object stored = elements.next();
            if (stored != this) {
                sum += stored.hashCode();
            }
        }
        return sum;
    }

    /**
     * Returns {@code {element, element}}, the format of fastutil's collections, with {@code null} for a null element
     * and {@code (this collection)} for an element that is the set itself, by one weakly consistent traversal; the
     * order of the elements is not defined.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final Iterator<Object> elements = newElementIterator();
        while (elements.hasNext()) {
            appendElement(text, elements.next());
        }
        return text.append('}').toString();
    }

    private void appendElement(StringBuilder text, Object stored) {
        if (text.length() > 1) {
            text.append(", ");
        }
        text.append(stored == this ? "(this collection)" : String.valueOf(unmasked(stored)));
    }

    // ---- serialization ----

    /**
     * Gives the serial form access to the elements: the size as a hint, then each element, unmasked, as a boolean true
     * and the object, a null element as a real null, and a boolean false. The marker of a null element is never
     * written; the base's own {@code writeElements} would write it.
     */
    private void writeSerialForm(ObjectOutputStream stream) throws IOException {
        stream.writeLong(longElementCount());
        final Iterator<Object> elements = newElementIterator();
        while (elements.hasNext()) {
            stream.writeBoolean(true);
            stream.writeObject(unmasked(elements.next()));
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@link #writeSerialForm} wrote into this set, which must be new and empty; a null element is entered
     * through the marker.
     */
    private void readSerialForm(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        final long serializedSize = stream.readLong();
        if (serializedSize < 0L) {
            throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
        }
        while (stream.readBoolean()) {
            addElement(StoredNull.stored(stream.readObject()));
        }
    }

    /**
     * Replaces this set in a stream by a proxy that writes its table policy and then its elements. The policy is a
     * final field that a constructor sets, so the set itself could not read it back; the proxy builds the set with it.
     */
    private Object writeReplace() {
        return new SerialForm<>(this);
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
     * remove, hands out each element unmasked, and its {@code remove()} removes the element last returned in one
     * atomic call of the set, once per {@code next()}; it does nothing if another thread removed the element first.
     */
    private class ElementIterator implements ObjectIterator<K> {

        private final Iterator<Object> elements = newElementIterator();

        private boolean removable;

        /**
         * The stored form of the element last returned; meaningful only while {@code removable} is true.
         */
        private Object lastStored = StoredNull.stored(null);

        @Override
        public boolean hasNext() {
            return elements.hasNext();
        }

        @Override
        public K next() {
            lastStored = elements.next();
            removable = true;
            return unmasked(lastStored);
        }

        /**
         * Removes the element last returned by {@code next()}.
         *
         * @throws IllegalStateException if {@code next()} was not called, or {@code remove()} was already called since
         */
        @Override
        public void remove() {
            if (!removable) {
                throw new IllegalStateException("remove() needs a next() since the start or since the last remove()");
            }
            removable = false;
            removeElement(lastStored);
        }
    }

    /**
     * What a {@link FastutilObjectConcurrentHashSet} is replaced by when it is written to a stream, and what is read
     * back into the set: the serial form is the table policy, then the elements. The set cannot read its own policy
     * back (the policy is a final field that the constructor sets), so the proxy reads the policy first, builds a new
     * set with it, reads the elements into it and returns that set in place of itself.
     */
    private static class SerialForm<K extends @Nullable Object> implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * The set being written; null in a proxy that is being read.
         */
        @Nullable
        private final transient FastutilObjectConcurrentHashSet<K> written;

        /**
         * The set built from the stream; null in a proxy that is being written.
         */
        @Nullable
        private transient FastutilObjectConcurrentHashSet<K> restored;

        SerialForm(FastutilObjectConcurrentHashSet<K> written) {
            this.written = written;
        }

        /**
         * Writes the policy and the elements.
         *
         * @serialData the table policy (a {@code TablePolicy}), then the number of elements as a hint (long), followed
         *     by each element as a boolean true and the object, a null element as a real null, and a boolean false; the
         *     elements are in no particular order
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
            final FastutilObjectConcurrentHashSet<K> set = new FastutilObjectConcurrentHashSet<>(readPolicy(stream));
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
