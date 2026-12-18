package org.j4work.collections.chm.eclipse.generic.set;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BinaryOperator;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.bag.sorted.MutableSortedBag;
import org.eclipse.collections.api.bimap.MutableBiMap;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.function.Function3;
import org.eclipse.collections.api.block.function.primitive.DoubleFunction;
import org.eclipse.collections.api.block.function.primitive.DoubleObjectToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.FloatFunction;
import org.eclipse.collections.api.block.function.primitive.FloatObjectToFloatFunction;
import org.eclipse.collections.api.block.function.primitive.IntFunction;
import org.eclipse.collections.api.block.function.primitive.IntObjectToIntFunction;
import org.eclipse.collections.api.block.function.primitive.LongFunction;
import org.eclipse.collections.api.block.function.primitive.LongObjectToLongFunction;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.block.predicate.Predicate2;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.api.block.procedure.Procedure2;
import org.eclipse.collections.api.block.procedure.primitive.ObjectIntProcedure;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.factory.SortedBags;
import org.eclipse.collections.api.factory.SortedMaps;
import org.eclipse.collections.api.factory.SortedSets;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.MutableMapIterable;
import org.eclipse.collections.api.map.primitive.MutableObjectDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableObjectLongMap;
import org.eclipse.collections.api.map.sorted.MutableSortedMap;
import org.eclipse.collections.api.multimap.MutableMultimap;
import org.eclipse.collections.api.multimap.set.MutableSetMultimap;
import org.eclipse.collections.api.partition.set.PartitionMutableSet;
import org.eclipse.collections.api.set.ImmutableSet;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.ParallelUnsortedSetIterable;
import org.eclipse.collections.api.set.Pool;
import org.eclipse.collections.api.set.SetIterable;
import org.eclipse.collections.api.set.UnsortedSetIterable;
import org.eclipse.collections.api.set.sorted.MutableSortedSet;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.api.tuple.Twin;
import org.eclipse.collections.impl.multimap.set.UnifiedSetMultimap;
import org.eclipse.collections.impl.set.mutable.SynchronizedMutableSet;
import org.eclipse.collections.impl.set.mutable.UnmodifiableMutableSet;
import org.eclipse.collections.impl.utility.LazyIterate;
import org.eclipse.collections.impl.utility.internal.SetIterables;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.internal.StoredNull;
import org.j4work.collections.chm.eclipse.internal.UnmaskedSpliterator;
import org.j4work.collections.chm.eclipse.internal.UnmaskedValueIterator;
import org.j4work.collections.chm.eclipse.internal.ValueTraversals;
import org.j4work.collections.chm.generic.set.AbstractObjectConcurrentHashSet;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash set of objects behind the Eclipse Collections interface {@code MutableSet}: the class
 * extends {@link AbstractObjectConcurrentHashSet} and implements the interface, so it holds no state of its own and
 * wraps no other set. It also implements {@code Pool}, as Eclipse's {@code UnifiedSet} does, and is
 * {@code Serializable} through a serial form of its own, which writes the table policy and the elements.
 *
 * <p><b>Nulls.</b> The set holds a null element, as {@code UnifiedSet} does, although the table of this library never
 * does: a null enters the table as one marker object and every way out turns the marker back into null. The marker
 * never reaches a function of the caller, a result, an iterator or a stream. {@code get(null)} of the pool form returns
 * null whether the set holds null or not.
 *
 * <p><b>Under concurrent writes.</b> The methods that map to one operation of the base ({@code add}, {@code remove},
 * {@code contains}, {@code get}, {@code put}, {@code removeFromPool}) are atomic per element: a read is one lock-free
 * lookup, a write holds the lock of one bucket, and of any number of threads that add or remove one element exactly one
 * gets {@code true}. {@code put} and {@code removeFromPool} return the instance that the set stores, which may be an
 * equal object other than the argument. {@code addAll}, {@code addAllIterable}, {@code removeAll},
 * {@code removeAllIterable}, {@code retainAll}, {@code retainAllIterable}, {@code removeIf}, {@code removeIfWith} and
 * the {@code with} and {@code without} forms are a sequence of such steps, each atomic and the whole not; the predicate
 * of a removal runs outside any lock. The methods that traverse the set (the folds, the searches, {@code each},
 * {@code equals}, {@code hashCode}, {@code toString}) are weakly consistent: they reflect the set at some moment during
 * the call, may or may not show a concurrent write, and never fail because the set changed. {@code size()} and
 * {@code isEmpty()} are estimates while other threads write, and {@code clear()} is not atomic: a concurrent reader of
 * a set that is being cleared sees some elements removed and some not.
 *
 * <p><b>Copies and the sets that a method returns.</b> Every result that is a collection is a copy, filled by one
 * weakly consistent traversal: private to the caller, no view, no later write shown, and not a snapshot under
 * concurrent writes. {@code select}, {@code reject}, {@code selectWith}, {@code rejectWith}, {@code selectInstancesOf},
 * {@code collect}, {@code collectWith}, {@code collectIf}, {@code flatCollect}, {@code union}, {@code intersect},
 * {@code difference}, {@code symmetricDifference}, {@code zip}, {@code zipWithIndex}, {@code clone} and
 * {@code newEmpty} return a new {@code EclipseObjectConcurrentHashSet} with the table policy of this set, which the
 * caller may share between threads. The results that Eclipse's own set builds through a factory ({@code partition},
 * {@code groupBy}, {@code toList}, {@code toSet}, {@code toBag}, the sorted forms, {@code toImmutable},
 * {@code powerSet}, the primitive {@code collect} forms) are what {@code UnifiedSet} returns. A set that an Eclipse
 * {@code ...Into} method or a {@code target} argument fills is the caller's own.
 *
 * <p><b>Views and wrappers.</b> {@code asLazy()} is a lazy view of this set: each traversal of it walks the set again
 * and shows the writes that happened after the view was taken. {@code asUnmodifiable()} and {@code asSynchronized()}
 * are Eclipse's own wrappers over this set, live; the synchronized wrapper excludes only the callers of the wrapper,
 * the writers of the set itself are not excluded, and every operation of the set is safe for any number of threads
 * without it. {@code toArray()} is one traversal, so a wrapper that copies the set through it never sees a size that
 * changed between two steps. {@code asParallel(ExecutorService, int)} returns a parallel iterable whose batches are
 * weakly consistent pieces of the table, cut by splitting the spliterator of the set: each element is in at most one
 * batch, an element present for the whole call is in exactly one, and the batch size bounds the estimated size of a
 * piece, not a number of table slots.
 *
 * <p><b>Equality.</b> The set equals any {@code java.util.Set} of the same size all of whose elements it contains, the
 * null element included, which is the contract of {@code Set} and holds from both sides against {@code UnifiedSet} and
 * {@code HashSet}. Its hash code is the sum of the hash codes of the elements, with 0 for null, and its text is
 * {@code [a, b]} with {@code null} for a null element: the results of {@code UnifiedSet}. A set that contains itself
 * prints {@code (this Collection)} for that element where {@code UnifiedSet} recurses until the stack overflows.
 *
 * <p><b>Copying.</b> The constructors that take a collection build a set with its elements, sized from its
 * {@code size()}, through the overridable {@code addAll}, which a subclass must take into account; a source that other
 * threads change meanwhile gives a copy that is weakly consistent with it. {@code clone()} is such a copy, as is
 * every constructor that takes a collection. The static factories {@code newSet} have the names and parameters of
 * {@code UnifiedSet}'s.
 *
 * <p><b>Serialization.</b> The set is written through its own serial form, a proxy that writes the table policy, a size
 * hint and then each element as a flag and the object, a null element as a real null. A subclass does not inherit that
 * form: a subclass that is to be {@code Serializable} declares its own serial form, otherwise writing it throws a
 * {@code NotSerializableException}. The set is {@code Serializable} and not {@code Externalizable}, so a stream of
 * {@code UnifiedSet} cannot be read as this class and the other way round.
 *
 * <p><b>Differences from {@code UnifiedSet}.</b> {@code BatchIterable} is not implemented and {@code trimToSize()} is
 * not offered, because the table of this set cannot be sliced or shrunk through the base. The forms
 * {@code (int, float)} and {@code newSet(int, float)} take the load factor as the growth load factor of a table
 * policy, which accepts the range of {@code TablePolicy.withGrowthLoadFactor}: a factor outside it is rejected with
 * that method's message, and the range is not the one of {@code UnifiedSet}, which accepts a factor above 0 and not
 * above 1. The order of the elements is that of this library's table, so {@code getFirst}, {@code getLast} and the
 * order of an iteration differ from {@code UnifiedSet}'s.
 *
 * @param <T> the type of the elements, which may be null
 */
public class EclipseObjectConcurrentHashSet<T extends @Nullable Object>
        extends AbstractObjectConcurrentHashSet<Object> implements MutableSet<T>, Pool<T>, Serializable {

    private static final long serialVersionUID = 1L;

    // ---- constructors ----

    /**
     * Creates an empty set with the default initial capacity.
     */
    public EclipseObjectConcurrentHashSet() {
        super();
    }

    /**
     * Creates an empty set that can take about {@code initialCapacity} elements without resizing.
     *
     * @param initialCapacity the number of elements the set should take without resizing
     * @throws IllegalArgumentException if the capacity is negative
     */
    public EclipseObjectConcurrentHashSet(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty set that can take about {@code initialCapacity} elements without resizing and whose table
     * grows by the given load factor, as the table policy {@code TablePolicy.DEFAULT.withGrowthLoadFactor} does. The
     * accepted range of the factor is that of the policy and is not that of {@code UnifiedSet}; a factor outside it
     * is rejected with the message of the policy.
     *
     * @param initialCapacity the number of elements the set should take without resizing
     * @param loadFactor the load factor that governs the growth of the table
     * @throws IllegalArgumentException if the capacity is negative or the policy rejects the factor
     */
    public EclipseObjectConcurrentHashSet(int initialCapacity, float loadFactor) {
        this(initialCapacity, TablePolicy.DEFAULT.withGrowthLoadFactor(loadFactor));
    }

    /**
     * Creates an empty set with the initial table length of the given table policy.
     *
     * @param policy the table policy
     */
    public EclipseObjectConcurrentHashSet(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty set that can take about {@code initialCapacity} elements without resizing and decides by the
     * given table policy.
     *
     * @param initialCapacity the number of elements the set should take without resizing
     * @param policy the table policy
     */
    public EclipseObjectConcurrentHashSet(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    /**
     * Creates a set with the elements of the given collection and the default table policy, sized from its
     * {@code size()}.
     *
     * @param collection the collection whose elements are copied
     * @throws NullPointerException if the collection is null
     */
    public EclipseObjectConcurrentHashSet(Collection<? extends T> collection) {
        this(collection, TablePolicy.DEFAULT);
    }

    /**
     * Creates a set with the elements of the given collection and the given table policy, sized from its
     * {@code size()}. It calls the overridable {@code addAll}, which a subclass must take into account.
     *
     * @param collection the collection whose elements are copied
     * @param policy the table policy
     * @throws NullPointerException if the collection or the policy is null
     */
    public EclipseObjectConcurrentHashSet(Collection<? extends T> collection, TablePolicy policy) {
        super(sizeOf(collection), policy);
        addAll(collection);
    }

    private static int sizeOf(Collection<?> collection) {
        if (collection == null) {
            throw new NullPointerException("collection must not be null");
        }
        return collection.size();
    }

    // ---- static factories, with the names and parameters of UnifiedSet's ----

    /**
     * Returns an empty set.
     */
    public static <K extends @Nullable Object> EclipseObjectConcurrentHashSet<K> newSet() {
        return new EclipseObjectConcurrentHashSet<>();
    }

    /**
     * Returns an empty set that can take about {@code size} elements without resizing.
     */
    public static <K extends @Nullable Object> EclipseObjectConcurrentHashSet<K> newSet(int size) {
        return new EclipseObjectConcurrentHashSet<>(size);
    }

    /**
     * Returns an empty set that can take about {@code size} elements without resizing and whose table grows by the
     * given load factor, with the range of {@code TablePolicy.withGrowthLoadFactor} and not that of {@code UnifiedSet}.
     *
     * @throws IllegalArgumentException if the size is negative or the policy rejects the factor
     */
    public static <K extends @Nullable Object> EclipseObjectConcurrentHashSet<K> newSet(int size, float loadFactor) {
        return new EclipseObjectConcurrentHashSet<>(size, loadFactor);
    }

    /**
     * Returns a set sized for the elements and holding them, as {@code UnifiedSet.newSetWith} does; a null element is
     * added like any other, and a duplicate is added once.
     *
     * @throws NullPointerException if the array is null
     */
    @SafeVarargs
    public static <K extends @Nullable Object> EclipseObjectConcurrentHashSet<K> newSetWith(K... elements) {
        final EclipseObjectConcurrentHashSet<K> set = newSet(elements.length);
        for (final K element : elements) {
            set.add(element);
        }
        return set;
    }

    /**
     * Returns a set with the elements of the iterable, sized from its {@code size()} where it is a collection or a
     * {@code RichIterable} and by the default capacity otherwise.
     *
     * @throws NullPointerException if the iterable is null
     */
    public static <K extends @Nullable Object> EclipseObjectConcurrentHashSet<K> newSet(
            Iterable<? extends K> source) {
        if (source instanceof Collection<? extends K> collection) {
            return new EclipseObjectConcurrentHashSet<>(collection);
        }
        if (source == null) {
            throw new NullPointerException("source must not be null");
        }
        final EclipseObjectConcurrentHashSet<K> set = source instanceof RichIterable<?> sized
                ? new EclipseObjectConcurrentHashSet<>(sized.size())
                : new EclipseObjectConcurrentHashSet<>();
        set.addAllIterable(source);
        return set;
    }

    // ---- serialization ----

    /**
     * Gives the serial form access to the elements: the size as a hint, then each element, unmasked, as a boolean
     * true and the object, a null element as a real null, and a boolean false. The marker of a null element is never
     * written; the base's own {@code writeElements} would write it.
     */
    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        stream.writeLong(longElementCount());
        ValueTraversals.writeFlagged(elementIterator(), stream);
    }

    /**
     * Reads what {@link #writeSerialForm} wrote into this set, which must be new and empty; a null element is entered
     * through the marker.
     */
    void readSerialForm(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        final long serializedSize = stream.readLong();
        if (serializedSize < 0L) {
            throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
        }
        ValueTraversals.readFlagged(stream, element -> addElement(StoredNull.stored(element)));
    }

    /**
     * Replaces this set in a stream by a proxy that writes its table policy and then its elements. The policy is a
     * final field that a constructor sets, so the set itself could not read it back; the proxy builds the set with it.
     */
    private Object writeReplace() {
        return new EclipseObjectConcurrentHashSetSerialForm<>(this);
    }

    /**
     * Refuses to write this class itself: the set replaces itself by its proxy before this method could be reached, so
     * it is reached only by a subclass that declares no {@code writeReplace} of its own and so has no serial form. The
     * failure comes here, at write time, and names the subclass.
     */
    private void writeObject(ObjectOutputStream stream) throws NotSerializableException {
        throw new NotSerializableException(getClass().getName());
    }

    /**
     * Refuses a stream that holds this class itself and not its serial form, which would bypass the form.
     */
    private void readObject(ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("a set is read through its serial form");
    }

    // ---- private helpers ----

    private Iterator<T> elementIterator() {
        return new UnmaskedValueIterator<>(newElementIterator());
    }

    private T unmasked(@Nullable Object stored) {
        return StoredNull.value(stored);
    }

    private <A extends @Nullable Object> EclipseObjectConcurrentHashSet<A> emptyLike() {
        return new EclipseObjectConcurrentHashSet<>(policy());
    }

    private boolean retainElementsIn(Set<?> retained) {
        return removeElementsIf(stored -> !retained.contains(unmasked(stored)));
    }

    // ---- the elements, one at a time ----

    @Override
    public boolean add(T element) {
        return addElement(StoredNull.stored(element));
    }

    @Override
    public boolean remove(@Nullable Object object) {
        return removeElement(StoredNull.stored(object));
    }

    @Override
    public boolean contains(@Nullable Object object) {
        return containsElement(StoredNull.stored(object));
    }

    @Override
    public void clear() {
        clearElements();
    }

    @Override
    public int size() {
        return (int) Math.min(longElementCount(), Integer.MAX_VALUE);
    }

    @Override
    public boolean isEmpty() {
        return hasNoElements();
    }

    // ---- the pool ----

    /**
     * Returns the element of the set that equals the key, which is the instance the set stores and may be another
     * object than the key, or null if there is none; a null key finds a null element and cannot tell it from none.
     * Lock-free.
     */
    @Override
    @Nullable
    public T get(T key) {
        return unmasked(findElement(StoredNull.stored(key)));
    }

    /**
     * Adds the key if no equal element is present and returns it; otherwise returns the equal element that is present
     * and leaves the set as it was. Atomic: of any number of threads that put equal keys all get the one instance that
     * is in the set.
     */
    @Override
    public T put(T key) {
        return unmasked(addElementOrGet(StoredNull.stored(key)));
    }

    /**
     * Removes the element that equals the key and returns the instance that the set stored, or returns null if there
     * is none. Atomic: of any number of threads that remove one key exactly one gets the instance.
     */
    @Override
    @Nullable
    public T removeFromPool(T key) {
        return unmasked(removeElementAndGet(StoredNull.stored(key)));
    }

    // ---- whole-collection writes, element by element ----

    @Override
    public boolean addAll(Collection<? extends T> collection) {
        return addAllIterable(collection);
    }

    @Override
    public boolean addAllIterable(Iterable<? extends T> iterable) {
        return ValueTraversals.changeEach(iterable.iterator(), this::add);
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        return removeAllIterable(collection);
    }

    @Override
    public boolean removeAllIterable(Iterable<?> iterable) {
        return ValueTraversals.changeEach(iterable.iterator(), this::remove);
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        return retainAllIterable(collection);
    }

    /**
     * Removes every element that the iterable lacks, one at a time. A source that is a {@code Set} is asked with its
     * own {@code contains}; any other source is first copied into a hash set, so that the elements are compared as
     * this set compares them.
     */
    @Override
    public boolean retainAllIterable(Iterable<?> iterable) {
        if (iterable instanceof Set<?> retained) {
            return retainElementsIn(retained);
        }
        return retainElementsIn(ValueTraversals.into(iterable.iterator(), new HashSet<>()));
    }

    @Override
    public boolean removeIf(Predicate<? super T> predicate) {
        return removeElementsIf(stored -> predicate.accept(unmasked(stored)));
    }

    @Override
    public <P> boolean removeIfWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return removeElementsIf(stored -> predicate.accept(unmasked(stored), parameter));
    }

    @Override
    public EclipseObjectConcurrentHashSet<T> with(T element) {
        add(element);
        return this;
    }

    /**
     * Adds both elements, one at a time, and returns this set, as {@code UnifiedSet} does.
     */
    public EclipseObjectConcurrentHashSet<T> with(T first, T second) {
        return with(first).with(second);
    }

    /**
     * Adds the three elements, one at a time, and returns this set, as {@code UnifiedSet} does.
     */
    public EclipseObjectConcurrentHashSet<T> with(T first, T second, T third) {
        return with(first, second).with(third);
    }

    /**
     * Adds the elements, one at a time, and returns this set, as {@code UnifiedSet} does. Each element is added by one
     * atomic call and the call as a whole is not atomic. The array is read and neither stored nor handed on.
     *
     * @throws NullPointerException if the array is null
     */
    @SuppressWarnings("unchecked") // Generic varargs of a method open to overriding
    public EclipseObjectConcurrentHashSet<T> with(T... elements) {
        for (final T element : elements) {
            add(element);
        }
        return this;
    }

    @Override
    public EclipseObjectConcurrentHashSet<T> without(T element) {
        remove(element);
        return this;
    }

    @Override
    public EclipseObjectConcurrentHashSet<T> withAll(Iterable<? extends T> elements) {
        addAllIterable(elements);
        return this;
    }

    @Override
    public EclipseObjectConcurrentHashSet<T> withoutAll(Iterable<? extends T> elements) {
        removeAllIterable(elements);
        return this;
    }

    // ---- membership questions about another collection ----

    @Override
    public boolean containsAll(Collection<?> source) {
        return containsAllIterable(source);
    }

    @Override
    public boolean containsAllIterable(Iterable<?> source) {
        return ValueTraversals.allSatisfy(source.iterator(), this::contains);
    }

    @Override
    public boolean containsAllArguments(Object... elements) {
        return ValueTraversals.allSatisfy(Arrays.asList(elements).iterator(), this::contains);
    }

    // ---- equality, hash code, text ----

    /**
     * Returns whether the other object is a {@code Set} of the same size all of whose elements this set contains; the
     * fast path for another {@code EclipseObjectConcurrentHashSet} compares the stored forms. Weakly consistent, and
     * misleading if either set is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (this == other) {
            return true;
        }
        if (other instanceof EclipseObjectConcurrentHashSet<?> that) {
            return hasSameElementsAs(that);
        }
        return other instanceof Set<?> set && hasSameSizeAndContainsAll(set);
    }

    private boolean hasSameSizeAndContainsAll(Set<?> set) {
        return size() == set.size() && containsAll(set);
    }

    @Override
    public int hashCode() {
        return elementsHashCode();
    }

    @Override
    public String toString() {
        return elementsToString();
    }

    // ---- iteration ----

    /**
     * Returns an iterator that is weakly consistent: it may or may not show an element added after it was made and
     * never fails because the set changed. Its {@code remove()} removes the element last returned, atomically.
     */
    @Override
    public Iterator<T> iterator() {
        return new UnmaskedElementIterator<>(newElementIterator());
    }

    /**
     * Returns a spliterator over the table that is concurrent, distinct and reports no size it cannot keep, and that
     * hands out null for the marker of a null element.
     */
    @Override
    public Spliterator<T> spliterator() {
        return new UnmaskedSpliterator<>(newElementSpliterator());
    }

    @Override
    public void each(Procedure<? super T> procedure) {
        forEachElement(stored -> procedure.value(unmasked(stored)));
    }

    @Override
    public <P> void forEachWith(Procedure2<? super T, ? super P> procedure, P parameter) {
        forEachElement(stored -> procedure.value(unmasked(stored), parameter));
    }

    @Override
    @Deprecated
    public void forEachWithIndex(ObjectIntProcedure<? super T> objectIntProcedure) {
        final AtomicInteger index = new AtomicInteger();
        forEachElement(stored -> objectIntProcedure.value(unmasked(stored), index.getAndIncrement()));
    }

    @Override
    public EclipseObjectConcurrentHashSet<T> tap(Procedure<? super T> procedure) {
        each(procedure);
        return this;
    }

    // ---- views and wrappers ----

    @Override
    public LazyIterable<T> asLazy() {
        return LazyIterate.adapt(this);
    }

    @Override
    public RichIterable<RichIterable<T>> chunk(int size) {
        return ValueTraversals.chunk(elementIterator(), size, this::newEmpty);
    }

    @Override
    public MutableSet<T> asUnmodifiable() {
        return UnmodifiableMutableSet.of(this);
    }

    @Override
    public MutableSet<T> asSynchronized() {
        return SynchronizedMutableSet.of(this);
    }

    /**
     * Returns a parallel iterable whose batches are weakly consistent pieces of the table, cut by splitting the
     * spliterator of this set until a piece reports an estimate of at most the batch size or will not split further.
     * Each element is in at most one batch and an element present for the whole call is in exactly one. No copy of the
     * set is made.
     *
     * @throws NullPointerException if the executor is null
     * @throws IllegalArgumentException if the batch size is below 1
     */
    @Override
    public ParallelUnsortedSetIterable<T> asParallel(ExecutorService executorService, int batchSize) {
        return new ConcurrentHashSetParallelIterable<>(executorService, batchSize, this::newElementSpliterator, this);
    }

    // ---- questions about the elements ----

    @Override
    public int count(Predicate<? super T> predicate) {
        return ValueTraversals.count(elementIterator(), predicate);
    }

    @Override
    public <P> int countWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return count(each -> predicate.accept(each, parameter));
    }

    @Override
    public boolean anySatisfy(Predicate<? super T> predicate) {
        return ValueTraversals.anySatisfy(elementIterator(), predicate);
    }

    @Override
    public <P> boolean anySatisfyWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return anySatisfy(each -> predicate.accept(each, parameter));
    }

    @Override
    public boolean allSatisfy(Predicate<? super T> predicate) {
        return ValueTraversals.allSatisfy(elementIterator(), predicate);
    }

    @Override
    public <P> boolean allSatisfyWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return allSatisfy(each -> predicate.accept(each, parameter));
    }

    @Override
    public boolean noneSatisfy(Predicate<? super T> predicate) {
        return !anySatisfy(predicate);
    }

    @Override
    public <P> boolean noneSatisfyWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return !anySatisfyWith(predicate, parameter);
    }

    @Override
    @Deprecated
    @Nullable
    public T getFirst() {
        return ValueTraversals.getFirst(elementIterator());
    }

    @Override
    @Deprecated
    @Nullable
    public T getLast() {
        return ValueTraversals.getLast(elementIterator());
    }

    /**
     * Returns the only element, found in one traversal that reads at most to the end of the set.
     */
    @Override
    public T getOnly() {
        return ValueTraversals.getOnly(elementIterator());
    }

    @Override
    @Nullable
    public T detect(Predicate<? super T> predicate) {
        return ValueTraversals.detect(elementIterator(), predicate);
    }

    @Override
    @Nullable
    public <P> T detectWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return detect(each -> predicate.accept(each, parameter));
    }

    /**
     * Returns the first element the predicate accepts in an {@code Optional}, which is empty if there is none. A null
     * element that satisfies the predicate gives a {@code NullPointerException}, as Eclipse's own set does.
     */
    @Override
    public Optional<T> detectOptional(Predicate<? super T> predicate) {
        return ValueTraversals.detectOptional(elementIterator(), predicate);
    }

    /**
     * Returns the first element the predicate accepts with the parameter in an {@code Optional}, which is empty if
     * there is none. A null element that satisfies the predicate gives a {@code NullPointerException}, as Eclipse's own
     * set does.
     */
    @Override
    public <P> Optional<T> detectWithOptional(Predicate2<? super T, ? super P> predicate, P parameter) {
        return detectOptional(each -> predicate.accept(each, parameter));
    }

    @Override
    public <P> T detectWithIfNone(
            Predicate2<? super T, ? super P> predicate, P parameter, Function0<? extends T> function) {
        return ValueTraversals.detectIfNone(elementIterator(), each -> predicate.accept(each, parameter), function);
    }

    @Override
    public T min(Comparator<? super T> comparator) {
        return ValueTraversals.min(elementIterator(), comparator);
    }

    @Override
    public T max(Comparator<? super T> comparator) {
        return ValueTraversals.max(elementIterator(), comparator);
    }

    @Override
    public T min() {
        return ValueTraversals.min(elementIterator(), ValueTraversals.naturalOrder());
    }

    @Override
    public T max() {
        return ValueTraversals.max(elementIterator(), ValueTraversals.naturalOrder());
    }

    @Override
    public <V extends Comparable<? super V>> T minBy(Function<? super T, ? extends V> function) {
        return ValueTraversals.minBy(elementIterator(), function);
    }

    @Override
    public <V extends Comparable<? super V>> T maxBy(Function<? super T, ? extends V> function) {
        return ValueTraversals.maxBy(elementIterator(), function);
    }

    @Override
    public void appendString(Appendable appendable, String start, String separator, String end) {
        ValueTraversals.appendString(elementIterator(), appendable, start, separator, end);
    }

    // ---- folds ----

    /**
     * Folds the elements as {@code UnifiedSet} does and not as the default of the interface: a null element that the
     * traversal meets first is passed over, one that it meets later reaches the accumulator. Weakly consistent.
     */
    @Override
    public Optional<T> reduce(BinaryOperator<T> accumulator) {
        return ValueTraversals.reduce(elementIterator(), accumulator);
    }

    @Override
    public <IV> IV injectInto(IV injectedValue, Function2<? super IV, ? super T, ? extends IV> function) {
        return ValueTraversals.injectInto(elementIterator(), injectedValue, function);
    }

    @Override
    public <IV, P> IV injectIntoWith(
            IV injectValue, Function3<? super IV, ? super T, ? super P, ? extends IV> function, P parameter) {
        return ValueTraversals.injectInto(
                elementIterator(), injectValue, (accumulated, each) -> function.value(accumulated, each, parameter));
    }

    @Override
    @Deprecated
    public int injectInto(int injectedValue, IntObjectToIntFunction<? super T> function) {
        return ValueTraversals.injectIntoInt(elementIterator(), injectedValue, function);
    }

    @Override
    @Deprecated
    public long injectInto(long injectedValue, LongObjectToLongFunction<? super T> function) {
        return ValueTraversals.injectIntoLong(elementIterator(), injectedValue, function);
    }

    @Override
    @Deprecated
    public float injectInto(float injectedValue, FloatObjectToFloatFunction<? super T> function) {
        return ValueTraversals.injectIntoFloat(elementIterator(), injectedValue, function);
    }

    @Override
    @Deprecated
    public double injectInto(double injectedValue, DoubleObjectToDoubleFunction<? super T> function) {
        return ValueTraversals.injectIntoDouble(elementIterator(), injectedValue, function);
    }

    @Override
    public long sumOfInt(IntFunction<? super T> function) {
        return ValueTraversals.sumLong(elementIterator(), element -> function.intValueOf(element));
    }

    @Override
    public double sumOfFloat(FloatFunction<? super T> function) {
        return ValueTraversals.sumDouble(elementIterator(), element -> function.floatValueOf(element));
    }

    @Override
    public long sumOfLong(LongFunction<? super T> function) {
        return ValueTraversals.sumLong(elementIterator(), element -> function.longValueOf(element));
    }

    @Override
    public double sumOfDouble(DoubleFunction<? super T> function) {
        return ValueTraversals.sumDouble(elementIterator(), element -> function.doubleValueOf(element));
    }

    @Override
    public <V> MutableObjectLongMap<V> sumByInt(
            Function<? super T, ? extends V> groupBy, IntFunction<? super T> function) {
        return ValueTraversals.sumByLong(elementIterator(), groupBy, element -> function.intValueOf(element));
    }

    @Override
    public <V> MutableObjectDoubleMap<V> sumByFloat(
            Function<? super T, ? extends V> groupBy, FloatFunction<? super T> function) {
        return ValueTraversals.sumByDouble(elementIterator(), groupBy, element -> function.floatValueOf(element));
    }

    @Override
    public <V> MutableObjectLongMap<V> sumByLong(
            Function<? super T, ? extends V> groupBy, LongFunction<? super T> function) {
        return ValueTraversals.sumByLong(elementIterator(), groupBy, element -> function.longValueOf(element));
    }

    @Override
    public <V> MutableObjectDoubleMap<V> sumByDouble(
            Function<? super T, ? extends V> groupBy, DoubleFunction<? super T> function) {
        return ValueTraversals.sumByDouble(elementIterator(), groupBy, element -> function.doubleValueOf(element));
    }

    // ---- sets that a method returns: a new set with the table policy of this set ----

    @Override
    public EclipseObjectConcurrentHashSet<T> newEmpty() {
        return emptyLike();
    }

    /**
     * Returns a new empty set that can take about {@code initialCapacity} elements without resizing, with the table
     * policy of this set, as {@code UnifiedSet} does with its own capacity.
     */
    public EclipseObjectConcurrentHashSet<T> newEmpty(int initialCapacity) {
        return new EclipseObjectConcurrentHashSet<>(initialCapacity, policy());
    }

    /**
     * Returns a copy of this set made by one weakly consistent traversal, so not an atomic snapshot.
     */
    @Override
    public EclipseObjectConcurrentHashSet<T> clone() {
        return new EclipseObjectConcurrentHashSet<>(this, policy());
    }

    @Override
    public MutableSet<T> select(Predicate<? super T> predicate) {
        return select(predicate, newEmpty());
    }

    @Override
    public <P> MutableSet<T> selectWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return select(each -> predicate.accept(each, parameter), newEmpty());
    }

    @Override
    public MutableSet<T> reject(Predicate<? super T> predicate) {
        return reject(predicate, newEmpty());
    }

    @Override
    public <P> MutableSet<T> rejectWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return reject(each -> predicate.accept(each, parameter), newEmpty());
    }

    @Override
    public <S> MutableSet<S> selectInstancesOf(Class<S> clazz) {
        final EclipseObjectConcurrentHashSet<S> result = emptyLike();
        return ValueTraversals.selectInstancesOf(elementIterator(), clazz, result);
    }

    @Override
    public <V> MutableSet<V> collect(Function<? super T, ? extends V> function) {
        final EclipseObjectConcurrentHashSet<V> result = emptyLike();
        return ValueTraversals.collect(elementIterator(), function, result);
    }

    @Override
    public <P, V> MutableSet<V> collectWith(Function2<? super T, ? super P, ? extends V> function, P parameter) {
        final EclipseObjectConcurrentHashSet<V> result = emptyLike();
        return ValueTraversals.collect(elementIterator(), each -> function.value(each, parameter), result);
    }

    @Override
    public <V> MutableSet<V> collectIf(Predicate<? super T> predicate, Function<? super T, ? extends V> function) {
        final EclipseObjectConcurrentHashSet<V> result = emptyLike();
        return ValueTraversals.collectIf(elementIterator(), predicate, function, result);
    }

    @Override
    public <V> MutableSet<V> flatCollect(Function<? super T, ? extends Iterable<V>> function) {
        final EclipseObjectConcurrentHashSet<V> result = emptyLike();
        return ValueTraversals.flatCollect(elementIterator(), function, result);
    }

    @Override
    @Deprecated
    public <S> MutableSet<Pair<T, S>> zip(Iterable<S> that) {
        final EclipseObjectConcurrentHashSet<Pair<T, S>> result = emptyLike();
        return ValueTraversals.zip(elementIterator(), that, result);
    }

    @Override
    @Deprecated
    public MutableSet<Pair<T, Integer>> zipWithIndex() {
        final EclipseObjectConcurrentHashSet<Pair<T, Integer>> result = emptyLike();
        return ValueTraversals.zipWithIndex(elementIterator(), result);
    }

    @Override
    public MutableSet<T> union(SetIterable<? extends T> set) {
        return SetIterables.unionInto(this, set, newEmpty());
    }

    @Override
    public MutableSet<T> intersect(SetIterable<? extends T> set) {
        return SetIterables.intersectInto(this, set, newEmpty());
    }

    @Override
    public MutableSet<T> difference(SetIterable<? extends T> subtrahendSet) {
        return SetIterables.differenceInto(this, subtrahendSet, newEmpty());
    }

    @Override
    public MutableSet<T> symmetricDifference(SetIterable<? extends T> setB) {
        return SetIterables.symmetricDifferenceInto(this, setB, newEmpty());
    }

    // ---- set algebra into the caller's target and questions about another set ----

    @Override
    public <R extends Set<T>> R unionInto(SetIterable<? extends T> set, R targetSet) {
        return SetIterables.unionInto(this, set, targetSet);
    }

    @Override
    public <R extends Set<T>> R intersectInto(SetIterable<? extends T> set, R targetSet) {
        return SetIterables.intersectInto(this, set, targetSet);
    }

    @Override
    public <R extends Set<T>> R differenceInto(SetIterable<? extends T> subtrahendSet, R targetSet) {
        return SetIterables.differenceInto(this, subtrahendSet, targetSet);
    }

    @Override
    public <R extends Set<T>> R symmetricDifferenceInto(SetIterable<? extends T> set, R targetSet) {
        return SetIterables.symmetricDifferenceInto(this, set, targetSet);
    }

    @Override
    public boolean isSubsetOf(SetIterable<? extends T> candidateSuperset) {
        return allSatisfy(candidateSuperset::contains);
    }

    @Override
    public boolean isProperSubsetOf(SetIterable<? extends T> candidateSuperset) {
        return size() < candidateSuperset.size() && isSubsetOf(candidateSuperset);
    }

    @Override
    public MutableSet<UnsortedSetIterable<T>> powerSet() {
        // The sets of a power set are unsorted sets, which the result type of SetIterables cannot say.
        @SuppressWarnings("unchecked") final MutableSet<UnsortedSetIterable<T>> subsets =
                (MutableSet<UnsortedSetIterable<T>>) (MutableSet<?>) SetIterables.powerSet(this);
        return subsets;
    }

    @Override
    public <B> LazyIterable<Pair<T, B>> cartesianProduct(SetIterable<B> set) {
        return ValueTraversals.cartesianProduct(elementIterator(), set);
    }

    // ---- partitions, groups and the other results of Eclipse's factories ----

    @Override
    public PartitionMutableSet<T> partition(Predicate<? super T> predicate) {
        return ValueTraversals.partitionToSets(elementIterator(), predicate);
    }

    @Override
    public <P> PartitionMutableSet<T> partitionWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return partition(each -> predicate.accept(each, parameter));
    }

    @Override
    @Deprecated
    public <P> Twin<MutableList<T>> selectAndRejectWith(Predicate2<? super T, ? super P> predicate, P parameter) {
        return ValueTraversals.selectAndReject(elementIterator(), each -> predicate.accept(each, parameter));
    }

    @Override
    public <V> MutableSetMultimap<V, T> groupBy(Function<? super T, ? extends V> function) {
        final UnifiedSetMultimap<V, T> groups = UnifiedSetMultimap.newMultimap();
        return ValueTraversals.groupBy(elementIterator(), function, groups);
    }

    @Override
    public <V> MutableSetMultimap<V, T> groupByEach(Function<? super T, ? extends Iterable<V>> function) {
        final UnifiedSetMultimap<V, T> groups = UnifiedSetMultimap.newMultimap();
        return ValueTraversals.groupByEach(elementIterator(), function, groups);
    }

    @Override
    public <V, R extends MutableMultimap<V, T>> R groupBy(Function<? super T, ? extends V> function, R target) {
        return ValueTraversals.groupBy(elementIterator(), function, target);
    }

    @Override
    public <V, R extends MutableMultimap<V, T>> R groupByEach(
            Function<? super T, ? extends Iterable<V>> function, R target) {
        return ValueTraversals.groupByEach(elementIterator(), function, target);
    }

    @Override
    public <V, R extends MutableMapIterable<V, T>> R groupByUniqueKey(
            Function<? super T, ? extends V> function, R target) {
        return ValueTraversals.groupByUniqueKey(elementIterator(), function, target);
    }

    // ---- copies into the caller's target ----

    @Override
    public <R extends Collection<T>> R into(R target) {
        return ValueTraversals.into(elementIterator(), target);
    }

    @Override
    public <R extends Collection<T>> R select(Predicate<? super T> predicate, R target) {
        return ValueTraversals.select(elementIterator(), predicate, target);
    }

    @Override
    public <P, R extends Collection<T>> R selectWith(
            Predicate2<? super T, ? super P> predicate, P parameter, R targetCollection) {
        return select(each -> predicate.accept(each, parameter), targetCollection);
    }

    @Override
    public <R extends Collection<T>> R reject(Predicate<? super T> predicate, R target) {
        return ValueTraversals.reject(elementIterator(), predicate, target);
    }

    @Override
    public <P, R extends Collection<T>> R rejectWith(
            Predicate2<? super T, ? super P> predicate, P parameter, R targetCollection) {
        return reject(each -> predicate.accept(each, parameter), targetCollection);
    }

    @Override
    public <V, R extends Collection<V>> R collect(Function<? super T, ? extends V> function, R target) {
        return ValueTraversals.collect(elementIterator(), function, target);
    }

    @Override
    public <P, V, R extends Collection<V>> R collectWith(
            Function2<? super T, ? super P, ? extends V> function, P parameter, R targetCollection) {
        return ValueTraversals.collect(elementIterator(), each -> function.value(each, parameter), targetCollection);
    }

    @Override
    public <V, R extends Collection<V>> R collectIf(
            Predicate<? super T> predicate, Function<? super T, ? extends V> function, R target) {
        return ValueTraversals.collectIf(elementIterator(), predicate, function, target);
    }

    @Override
    public <V, R extends Collection<V>> R flatCollect(Function<? super T, ? extends Iterable<V>> function, R target) {
        return ValueTraversals.flatCollect(elementIterator(), function, target);
    }

    @Override
    @Deprecated
    public <S, R extends Collection<Pair<T, S>>> R zip(Iterable<S> that, R target) {
        return ValueTraversals.zip(elementIterator(), that, target);
    }

    @Override
    @Deprecated
    public <R extends Collection<Pair<T, Integer>>> R zipWithIndex(R target) {
        return ValueTraversals.zipWithIndex(elementIterator(), target);
    }

    // ---- conversions ----

    @Override
    public ImmutableSet<T> toImmutable() {
        return Sets.immutable.withAll(toList());
    }

    @Override
    public MutableList<T> toList() {
        return into(Lists.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableSet<T> toSet() {
        return into(Sets.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableBag<T> toBag() {
        return into(Bags.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableSortedSet<T> toSortedSet() {
        return into(SortedSets.mutable.empty());
    }

    @Override
    public MutableSortedSet<T> toSortedSet(Comparator<? super T> comparator) {
        return into(SortedSets.mutable.empty(comparator));
    }

    @Override
    public MutableSortedBag<T> toSortedBag() {
        return into(SortedBags.mutable.empty());
    }

    @Override
    public MutableSortedBag<T> toSortedBag(Comparator<? super T> comparator) {
        return into(SortedBags.mutable.empty(comparator));
    }

    @Override
    public <NK, NV> MutableMap<NK, NV> toMap(
            Function<? super T, ? extends NK> keyFunction, Function<? super T, ? extends NV> valueFunction) {
        return ValueTraversals.toMap(
                elementIterator(), keyFunction, valueFunction, Maps.mutable.withInitialCapacity(size()));
    }

    @Override
    public <NK, NV> MutableSortedMap<NK, NV> toSortedMap(
            Function<? super T, ? extends NK> keyFunction, Function<? super T, ? extends NV> valueFunction) {
        return ValueTraversals.toMap(elementIterator(), keyFunction, valueFunction, SortedMaps.mutable.empty());
    }

    @Override
    public <NK, NV> MutableSortedMap<NK, NV> toSortedMap(
            Comparator<? super NK> comparator,
            Function<? super T, ? extends NK> keyFunction,
            Function<? super T, ? extends NV> valueFunction) {
        return ValueTraversals.toMap(
                elementIterator(), keyFunction, valueFunction, SortedMaps.mutable.empty(comparator));
    }

    @Override
    public <NK, NV> MutableBiMap<NK, NV> toBiMap(
            Function<? super T, ? extends NK> keyFunction, Function<? super T, ? extends NV> valueFunction) {
        return ValueTraversals.toBiMap(elementIterator(), keyFunction, valueFunction);
    }

    /**
     * Returns the elements as an array, by one traversal into a growing list and one copy out of it: the size is an
     * estimate while other threads write, so it is never asked for beforehand.
     */
    @Override
    public Object[] toArray() {
        return ValueTraversals.toArray(elementIterator());
    }

    /**
     * Returns the elements in the array if they fit in it and otherwise in a new array of its type, by one
     * traversal as {@link #toArray()} does.
     */
    @Override
    public <E> E[] toArray(E[] array) {
        return ValueTraversals.toArray(elementIterator(), array);
    }
}
