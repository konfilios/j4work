// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.primitive.MutableLongBag;
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
import org.eclipse.collections.api.block.function.primitive.ObjectLongToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.block.procedure.primitive.LongProcedure;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.factory.primitive.LongBags;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.iterator.LongIterator;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.primitive.ImmutableLongSet;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.tuple.primitive.LongLongPair;
import org.eclipse.collections.impl.lazy.primitive.LazyLongIterableAdapter;
import org.eclipse.collections.impl.set.mutable.primitive.SynchronizedLongSet;
import org.eclipse.collections.impl.set.mutable.primitive.UnmodifiableLongSet;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.internal.LongTraversals;
import org.j4work.collections.chm.primitive.set.AbstractLongConcurrentHashSet;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash set of {@code long} elements behind the Eclipse Collections interface
 * {@code MutableLongSet}: the class extends {@link AbstractLongConcurrentHashSet} and implements the interface, so it
 * holds no state of its own and wraps no other set. Null elements cannot occur, as the set holds primitives.
 *
 * <p><b>Under concurrent writes.</b> The methods that map to one operation of the base are atomic per element:
 * {@code add}, {@code remove} and {@code contains} each do one atomic operation, so when any number of threads add the
 * same element exactly one {@code add} returns true, and likewise for {@code remove}. The methods that traverse the set
 * ({@code each}, {@code forEach}, the folds, the statistics, the {@code to...} methods) are weakly consistent: they
 * reflect the set at some moment during the call and may or may not show a concurrent write. {@code addAll},
 * {@code removeAll}, {@code retainAll} and {@code removeIf} work element by element, each element atomic and the call
 * as a whole not atomic. {@code size()} and {@code clear()} are not atomic: the size is an estimate while other threads
 * write, and a concurrent reader of a set that is being cleared sees some elements removed and some not.
 *
 * <p><b>Copies.</b> The results that Eclipse itself returns as eager collections, {@code select}, {@code reject},
 * {@code collect}, {@code toList}, {@code toSet}, {@code toBag}, {@code toSortedList}, {@code chunk}, {@code boxed},
 * {@code cartesianProduct}, {@code toImmutable} and {@code freeze}, and the results of {@code union},
 * {@code intersect}, {@code difference} and {@code symmetricDifference}, are copies, filled by a weakly consistent
 * traversal through a factory of the Eclipse API; the sets among them are Eclipse's own {@code LongHashSet}, which is
 * not thread safe. A copy is private to the caller and is not a view of this set: later writes to this set do not show
 * in it. Under concurrent writes it is not a snapshot either, but a mix of states. {@code asLazy()} is a lazy view of
 * this set: each traversal of it walks the set again and is weakly consistent.
 *
 * <p><b>Changing this set.</b> {@code with}, {@code without}, {@code withAll} and {@code withoutAll} change this set
 * and return it. {@code asUnmodifiable()} returns Eclipse's read-only wrapper over this set, a live view: reads show
 * the set as it is, every write throws {@code UnsupportedOperationException}. {@code asSynchronized()} returns
 * Eclipse's synchronized wrapper over this set; it excludes only the callers of the wrapper, the writers of the set
 * itself are not excluded, and every operation of the set is safe for any number of threads without it. The iterator
 * of {@code longIterator()} is weakly consistent, and its {@code remove} removes, atomically, the element that
 * {@code next()} returned last; a second {@code remove} without a {@code next()} between throws
 * {@code IllegalStateException}. {@code average()} and {@code median()} of an empty set throw
 * {@code ArithmeticException}, as Eclipse's own sets do.
 *
 * <p><b>Equality.</b> This set has the equality of Eclipse's {@code LongSet}: it equals any {@code LongSet} of the
 * same size that contains all of its elements, its hash code is the one of Eclipse's sets, and its text is
 * {@code [element, element]}. It is not equal to {@code LongConcurrentHashSet}, which is not a {@code LongSet}, and
 * that set is not equal to it, so the equality is symmetric.
 *
 * <p><b>Copying.</b> The constructors that take an {@code LongIterable} build a set with its elements, sized from its
 * {@code size()}; the source is read once through {@code each}, so a source that other threads change meanwhile gives a
 * copy that is weakly consistent with it. The constructor that takes {@code long...} builds a set with the given
 * elements. The static factories {@code newSetWith} and {@code newSet} are those of Eclipse's {@code LongHashSet}.
 *
 * <p><b>Serialization.</b> The set is {@code Serializable} through its own serial form, a proxy that writes the table
 * policy and the elements; a set that is read back has the policy it was written with. The form is not the one of
 * Eclipse's {@code LongHashSet}, and a stream of one cannot be read as the other.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. The serial form is not inherited: a
 * subclass that is to be serializable declares its own serial form, otherwise writing it throws
 * {@code NotSerializableException}.
 *
 * <p>Kind: element class. It depends on one primitive type only: every method names it, and the traversals are those
 * of {@code LongTraversals}.
 */
public class EclipseLongConcurrentHashSet extends AbstractLongConcurrentHashSet
        implements MutableLongSet, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty set with the default initial capacity.
     */
    public EclipseLongConcurrentHashSet() {
        super();
    }

    /**
     * Creates an empty set that can take about {@code initialCapacity} elements without resizing.
     *
     * @throws IllegalArgumentException if the capacity is negative
     */
    public EclipseLongConcurrentHashSet(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty set with the initial table length of the given table policy.
     */
    public EclipseLongConcurrentHashSet(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty set that can take about {@code initialCapacity} elements without resizing and decides by the
     * given table policy.
     *
     * @throws IllegalArgumentException if the capacity is negative
     */
    public EclipseLongConcurrentHashSet(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    /**
     * Creates a set with the elements of the given iterable and the default table policy, sized from its
     * {@code size()}. The given iterable is read once through {@code each}; if it changes meanwhile, the copy is
     * weakly consistent with it.
     *
     * @param elements the iterable whose elements are copied
     * @throws NullPointerException if the iterable is null
     */
    public EclipseLongConcurrentHashSet(LongIterable elements) {
        this(elements, TablePolicy.DEFAULT);
    }

    /**
     * Creates a set with the elements of the given iterable and the given table policy, sized from its
     * {@code size()}. The given iterable is read once through {@code each}; if it changes meanwhile, the copy is
     * weakly consistent with it.
     *
     * @param elements the iterable whose elements are copied
     * @param policy the table policy
     * @throws NullPointerException if the iterable or the policy is null
     */
    public EclipseLongConcurrentHashSet(LongIterable elements, TablePolicy policy) {
        super(sizeOf(elements), policy);
        elements.each(this::addElement);
    }

    private static int sizeOf(LongIterable elements) {
        if (elements == null) {
            throw new NullPointerException("elements must not be null");
        }
        return elements.size();
    }

    /**
     * Creates a set with the given elements and the default table policy, sized from their number. A repeated
     * element is held once. A call with a single element is read as the initial capacity: pass an array, or use
     * {@code newSetWith}, to make a set of one element.
     *
     * @param elements the elements of the set
     * @throws NullPointerException if the array is null
     */
    public EclipseLongConcurrentHashSet(long... elements) {
        super(lengthOf(elements));
        for (final long element : elements) {
            addElement(element);
        }
    }

    private static int lengthOf(long[] elements) {
        if (elements == null) {
            throw new NullPointerException("elements must not be null");
        }
        return elements.length;
    }

    // ---- static factories, with the names and parameters of Eclipse's LongHashSet ----

    /**
     * Returns a set with the given elements.
     */
    public static EclipseLongConcurrentHashSet newSetWith(long... elements) {
        final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet(elements.length);
        set.addAll(elements);
        return set;
    }

    /**
     * Returns a set with the elements of the source, as the constructor does.
     */
    public static EclipseLongConcurrentHashSet newSet(LongIterable source) {
        return new EclipseLongConcurrentHashSet(source);
    }

    // ---- MutableLongSet: one atomic operation of the base each ----

    @Override
    public boolean contains(long element) {
        return containsElement(element);
    }

    @Override
    public boolean add(long element) {
        return addElement(element);
    }

    @Override
    public boolean remove(long element) {
        return removeElement(element);
    }

    /**
     * Removes every element; not atomic: a concurrent reader may see some removed and some not.
     */
    @Override
    public void clear() {
        clearElements();
    }

    /**
     * Returns an iterator whose {@code remove} removes the element last returned by {@code next()}, atomically; it
     * throws {@code IllegalStateException} before the first {@code next()} and on a second call after one.
     */
    @Override
    public MutableLongIterator longIterator() {
        return new LongElementIterator(this::removeElement, newElementIterator());
    }

    // ---- MutableLongSet: element by element, each atomic and the call not ----

    /**
     * Adds every element of the array, one by one; each addition is atomic, the call is not. Returns whether any
     * element was new.
     */
    @Override
    public boolean addAll(long... source) {
        boolean changed = false;
        for (final long element : source) {
            changed |= addElement(element);
        }
        return changed;
    }

    /**
     * Adds every element of the source, one by one; each addition is atomic, the call is not. Returns whether any
     * element was new.
     */
    @Override
    public boolean addAll(LongIterable source) {
        boolean changed = false;
        final LongIterator elements = source.longIterator();
        while (elements.hasNext()) {
            changed |= addElement(elements.next());
        }
        return changed;
    }

    /**
     * Removes every element of the array, one by one; each removal is atomic, the call is not. Returns whether any
     * element was present.
     */
    @Override
    public boolean removeAll(long... source) {
        boolean changed = false;
        for (final long element : source) {
            changed |= removeElement(element);
        }
        return changed;
    }

    /**
     * Removes every element of the source, one by one; each removal is atomic, the call is not. Returns whether any
     * element was present.
     */
    @Override
    public boolean removeAll(LongIterable source) {
        boolean changed = false;
        final LongIterator elements = source.longIterator();
        while (elements.hasNext()) {
            changed |= removeElement(elements.next());
        }
        return changed;
    }

    /**
     * Removes every element that the predicate accepts, one by one; each removal is atomic, the call is not. The
     * predicate runs outside any lock, once for each element seen.
     */
    @Override
    public boolean removeIf(LongPredicate predicate) {
        return removeElementsIf(predicate::accept);
    }

    /**
     * Removes every element that is not in the source, one by one; each removal is atomic, the call is not.
     */
    @Override
    public boolean retainAll(LongIterable source) {
        final LongSet wanted = LongTraversals.asSet(source);
        return removeElementsIf(element -> !wanted.contains(element));
    }

    /**
     * Removes every element that is not in the array, one by one; each removal is atomic, the call is not.
     */
    @Override
    public boolean retainAll(long... source) {
        return retainAll(LongSets.mutable.of(source));
    }

    // ---- MutableLongSet: this set changes and is returned ----

    @Override
    public EclipseLongConcurrentHashSet with(long element) {
        addElement(element);
        return this;
    }

    @Override
    public EclipseLongConcurrentHashSet without(long element) {
        removeElement(element);
        return this;
    }

    @Override
    public EclipseLongConcurrentHashSet withAll(LongIterable elements) {
        addAll(elements);
        return this;
    }

    @Override
    public EclipseLongConcurrentHashSet withoutAll(LongIterable elements) {
        removeAll(elements);
        return this;
    }

    // ---- wrappers and copies of the whole set ----

    /**
     * Returns a live read-only view of this set: reads show the elements as they are, and every write throws
     * {@code UnsupportedOperationException}.
     */
    @Override
    public MutableLongSet asUnmodifiable() {
        return UnmodifiableLongSet.of(this);
    }

    /**
     * Returns Eclipse's synchronized wrapper over this set: it excludes only the callers of the wrapper, the writers
     * of the set itself are not excluded.
     */
    @Override
    public MutableLongSet asSynchronized() {
        return new SynchronizedLongSet(this);
    }

    /**
     * Returns an immutable copy of the elements.
     */
    @Override
    public ImmutableLongSet toImmutable() {
        return LongSets.immutable.withAll(this);
    }

    /**
     * Returns an immutable copy of the elements; the elements are copied, not shared with this set.
     */
    @Override
    public LongSet freeze() {
        return toImmutable();
    }

    /**
     * Returns an empty set of Eclipse's own kind, for the results that are new sets.
     */
    @Override
    public MutableLongSet newEmpty() {
        return LongSets.mutable.empty();
    }

    /**
     * Returns the elements boxed, in a set that is a copy.
     */
    @Override
    public MutableSet<Long> boxed() {
        return collect(Long::valueOf);
    }

    /**
     * Returns every pair of an element of this set and an element of the other set, as a lazy iterable over a list that
     * is a copy, not a view.
     */
    @Override
    public LazyIterable<LongLongPair> cartesianProduct(LongSet set) {
        return LongTraversals.cartesianProduct(newElementIterator(), set);
    }

    // ---- reads: one weakly consistent traversal each ----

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
     * Returns whether the set has an element; an estimate while other threads update the set.
     */
    @Override
    public boolean notEmpty() {
        return !hasNoElements();
    }

    @Override
    public void each(LongProcedure procedure) {
        LongTraversals.forEach(newElementIterator(), procedure);
    }

    @Override
    public long[] toArray() {
        return LongTraversals.toArray(newElementIterator());
    }

    @Override
    public long[] toArray(long[] target) {
        return LongTraversals.toArray(newElementIterator(), target);
    }

    @Override
    public long detectIfNone(LongPredicate predicate, long ifNone) {
        return LongTraversals.detect(newElementIterator(), predicate, ifNone);
    }

    @Override
    public int count(LongPredicate predicate) {
        return LongTraversals.count(newElementIterator(), predicate);
    }

    @Override
    public boolean anySatisfy(LongPredicate predicate) {
        return LongTraversals.anyMatches(newElementIterator(), predicate);
    }

    @Override
    public boolean allSatisfy(LongPredicate predicate) {
        return !LongTraversals.anyMatches(newElementIterator(), element -> !predicate.accept(element));
    }

    /**
     * Returns a set that is a copy of the elements that the predicate accepts, not a view.
     */
    @Override
    public MutableLongSet select(LongPredicate predicate) {
        return LongTraversals.valuesMatching(newElementIterator(), predicate, true, LongSets.mutable.empty());
    }

    /**
     * Returns a set that is a copy of the elements that the predicate rejects, not a view.
     */
    @Override
    public MutableLongSet reject(LongPredicate predicate) {
        return LongTraversals.valuesMatching(newElementIterator(), predicate, false, LongSets.mutable.empty());
    }

    /**
     * Returns a set of the function's results for the elements, a copy and not a view.
     */
    @Override
    public <V> MutableSet<V> collect(LongToObjectFunction<? extends V> function) {
        final MutableSet<V> collected = Sets.mutable.withInitialCapacity(size());
        return LongTraversals.collectValues(newElementIterator(), function, collected);
    }

    /**
     * Returns the elements cut into sets of Eclipse's own kind with at most {@code size} elements each, a copy filled
     * by a weakly consistent traversal.
     *
     * @throws IllegalArgumentException if {@code size} is below 1
     */
    @Override
    public RichIterable<LongIterable> chunk(int size) {
        return LongTraversals.chunks(newElementIterator(), size, LongSets.mutable::empty);
    }

    /**
     * Returns a list that is a copy of the elements, not a view.
     */
    @Override
    public MutableLongList toList() {
        return LongTraversals.valuesInto(newElementIterator(), LongLists.mutable.withInitialCapacity(size()));
    }

    /**
     * Returns a set that is a copy of the elements, not a view.
     */
    @Override
    public MutableLongSet toSet() {
        return LongTraversals.valuesInto(newElementIterator(), LongSets.mutable.withInitialCapacity(size()));
    }

    /**
     * Returns a bag that is a copy of the elements, not a view.
     */
    @Override
    public MutableLongBag toBag() {
        return LongTraversals.valuesInto(newElementIterator(), LongBags.mutable.empty());
    }

    /**
     * Returns a lazy iterable over this set: each traversal of it walks the set again and is weakly consistent.
     */
    @Override
    public LazyLongIterable asLazy() {
        return new LazyLongIterableAdapter(this);
    }

    @Override
    public <T> T injectInto(T injectedValue, ObjectLongToObjectFunction<? super T, ? extends T> function) {
        return LongTraversals.fold(newElementIterator(), injectedValue, function);
    }

    @Override
    public long sum() {
        return LongTraversals.sum(newElementIterator());
    }

    @Override
    public long max() {
        return LongTraversals.max(newElementIterator(), "set");
    }

    @Override
    public long maxIfEmpty(long defaultValue) {
        return LongTraversals.maxIfEmpty(newElementIterator(), defaultValue);
    }

    @Override
    public long min() {
        return LongTraversals.min(newElementIterator(), "set");
    }

    @Override
    public long minIfEmpty(long defaultValue) {
        return LongTraversals.minIfEmpty(newElementIterator(), defaultValue);
    }

    /**
     * Returns the mean of the elements, from one traversal.
     *
     * @throws ArithmeticException if there is no element, as Eclipse's sets do
     */
    @Override
    public double average() {
        return LongTraversals.average(newElementIterator(), "set");
    }

    /**
     * Returns the median of the elements, from one traversal.
     *
     * @throws ArithmeticException if there is no element, as Eclipse's sets do
     */
    @Override
    public double median() {
        final long[] sorted = toSortedArray();
        if (sorted.length == 0) {
            throw new ArithmeticException("The set is empty, so it has no median");
        }
        return LongTraversals.median(sorted);
    }

    @Override
    public long[] toSortedArray() {
        return LongTraversals.sortedArray(newElementIterator());
    }

    /**
     * Returns a sorted list that is a copy of the elements, not a view.
     */
    @Override
    public MutableLongList toSortedList() {
        return LongLists.mutable.of(toSortedArray());
    }

    @Override
    public void appendString(Appendable appendable, String start, String separator, String end) {
        LongTraversals.appendValues(newElementIterator(), appendable, start, separator, end);
    }

    // ---- Object ----

    /**
     * Returns whether the other object is an {@code LongSet} of the same size that contains every element of this
     * set. Two of these sets are compared by the base in both directions; under concurrent writes to either the answer
     * is misleading.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof EclipseLongConcurrentHashSet sameKind) {
            return hasSameElementsAs(sameKind);
        }
        return other instanceof LongSet that && size() == that.size() && containsAll(that.toArray());
    }

    /**
     * Returns the hash code of Eclipse's {@code LongSet}, the sum of the hash codes of the elements, from one weakly
     * consistent traversal.
     */
    @Override
    public int hashCode() {
        return elementsHashCode();
    }

    /**
     * Returns the elements as {@code [element, element]}, in no particular order, from one weakly consistent
     * traversal.
     */
    @Override
    public String toString() {
        return elementsToString();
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
     * Replaces this set in a stream by a proxy that writes its table policy and then its elements. The policy is a
     * final field that a constructor sets, so the set itself could not read it back; the proxy builds the set with it.
     */
    private Object writeReplace() {
        return new EclipseLongConcurrentHashSetSerialForm(this);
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
