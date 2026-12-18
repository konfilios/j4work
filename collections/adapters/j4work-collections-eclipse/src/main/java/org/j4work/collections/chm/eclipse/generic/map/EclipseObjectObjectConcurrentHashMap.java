package org.j4work.collections.chm.eclipse.generic.map;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.bag.primitive.MutableBooleanBag;
import org.eclipse.collections.api.bag.primitive.MutableByteBag;
import org.eclipse.collections.api.bag.primitive.MutableCharBag;
import org.eclipse.collections.api.bag.primitive.MutableDoubleBag;
import org.eclipse.collections.api.bag.primitive.MutableFloatBag;
import org.eclipse.collections.api.bag.primitive.MutableIntBag;
import org.eclipse.collections.api.bag.primitive.MutableLongBag;
import org.eclipse.collections.api.bag.primitive.MutableShortBag;
import org.eclipse.collections.api.bag.sorted.MutableSortedBag;
import org.eclipse.collections.api.bimap.MutableBiMap;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.Function2;
import org.eclipse.collections.api.block.function.Function3;
import org.eclipse.collections.api.block.function.primitive.BooleanFunction;
import org.eclipse.collections.api.block.function.primitive.ByteFunction;
import org.eclipse.collections.api.block.function.primitive.CharFunction;
import org.eclipse.collections.api.block.function.primitive.DoubleFunction;
import org.eclipse.collections.api.block.function.primitive.DoubleObjectToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.FloatFunction;
import org.eclipse.collections.api.block.function.primitive.FloatObjectToFloatFunction;
import org.eclipse.collections.api.block.function.primitive.IntFunction;
import org.eclipse.collections.api.block.function.primitive.IntObjectToIntFunction;
import org.eclipse.collections.api.block.function.primitive.LongFunction;
import org.eclipse.collections.api.block.function.primitive.LongObjectToLongFunction;
import org.eclipse.collections.api.block.function.primitive.ShortFunction;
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
import org.eclipse.collections.api.factory.primitive.BooleanBags;
import org.eclipse.collections.api.factory.primitive.ByteBags;
import org.eclipse.collections.api.factory.primitive.CharBags;
import org.eclipse.collections.api.factory.primitive.DoubleBags;
import org.eclipse.collections.api.factory.primitive.FloatBags;
import org.eclipse.collections.api.factory.primitive.IntBags;
import org.eclipse.collections.api.factory.primitive.LongBags;
import org.eclipse.collections.api.factory.primitive.ShortBags;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ConcurrentMutableMap;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.MutableMapIterable;
import org.eclipse.collections.api.map.primitive.MutableObjectDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableObjectLongMap;
import org.eclipse.collections.api.map.sorted.MutableSortedMap;
import org.eclipse.collections.api.multimap.MutableMultimap;
import org.eclipse.collections.api.multimap.bag.MutableBagMultimap;
import org.eclipse.collections.api.multimap.set.MutableSetMultimap;
import org.eclipse.collections.api.partition.bag.PartitionMutableBag;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.sorted.MutableSortedSet;
import org.eclipse.collections.api.tuple.Pair;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.internal.ValueTraversals;
import org.j4work.collections.chm.generic.map.AbstractJavaUtilConcurrentHashMap;
import org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView;
import org.eclipse.collections.impl.tuple.Tuples;
import org.eclipse.collections.impl.utility.LazyIterate;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash table from objects to objects behind the Eclipse Collections interface
 * {@code ConcurrentMutableMap}: the class extends {@link AbstractJavaUtilConcurrentHashMap} and implements the
 * interface, so it holds no state of its own and wraps no other map. It is {@code Serializable} through a serial form
 * of its own, which writes the table policy and the mappings.
 *
 * <p><b>Nulls.</b> A null key and a null value are rejected with a {@code NullPointerException}, as the map of this
 * library rejects them, where Eclipse's own {@code ConcurrentHashMap} stores a null value. A function passed to
 * {@code getIfAbsentPut}, {@code getIfAbsentPutWithKey}, {@code getIfAbsentPutWith}, {@code updateValue} or
 * {@code updateValueWith} that returns null fails with a {@code NullPointerException}, and the map is left as it was.
 *
 * <p><b>Under concurrent writes.</b> The methods that map to one operation of the base are atomic per key: a read is
 * one lock-free lookup and a write holds the lock of one bucket. The functions passed to {@code getIfAbsentPut},
 * {@code getIfAbsentPutWithKey}, {@code getIfAbsentPutWith}, {@code updateValue} and {@code updateValueWith} run once,
 * under the lock of the bucket, and must be short and must not write this map. The methods that traverse the map (the
 * folds, the searches, {@code each}, {@code forEachKeyValue}, {@code containsValue}) are weakly consistent: they
 * reflect the map at some moment during the call and may or may not show a concurrent write. Each step of
 * {@code putAll}, {@code withAllKeyValues}, {@code withoutAllKeys} and the other whole-map writes is atomic; the whole
 * is not. {@code size()} and {@code clear()} are not atomic: the size is an estimate while other threads write, and a
 * concurrent reader of a map that is being cleared sees some entries removed and some not.
 *
 * <p><b>Views.</b> {@code keySet()}, {@code values()} and {@code entrySet()} are the live views of this library, a new
 * one per call, and {@code iterator()} iterates the values view. {@code asLazy}, {@code keysView}, {@code valuesView}
 * and {@code keyValuesView} are lazy views of the live map, through Eclipse's lazy adapters: each traversal of one
 * walks the map again, is weakly consistent, and shows the writes that happened after the view was taken.
 * {@code detect} and {@code detectOptional} of two arguments are one traversal that stops at the first match. A
 * statistic of a lazy view over a map that is emptied meanwhile follows Eclipse's lazy classes. The results that
 * Eclipse itself returns as eager collections ({@code flip}, the pairs, the multimaps and the partitions, the
 * {@code to...} methods, {@code toImmutable} and the results that are bags, lists and primitive collections) are
 * copies, filled by a weakly consistent traversal through a factory of the Eclipse API and delegated to the method of
 * the same name of that copy: later writes to the map do not show in them, and under concurrent writes they are a mix
 * of states, not a snapshot, and they are not thread safe.
 *
 * <p><b>Maps that a method returns.</b> {@code select} and {@code reject} of two arguments, {@code collect},
 * {@code collectValues}, {@code collectKeysUnique}, {@code flipUniqueValues}, {@code clone} and {@code newEmpty}
 * return a new {@code EclipseObjectObjectConcurrentHashMap} with the table policy of this map; they are copies, filled
 * by a weakly consistent traversal. {@code toImmutable()} copies into a map of the Eclipse API and converts that.
 *
 * <p><b>Other differences from Eclipse's own map.</b> {@code asSynchronized()} returns Eclipse's synchronized wrapper
 * over this map; the wrapper excludes only the callers of the wrapper, the writers of the map itself are not excluded,
 * and every operation of the map is safe for any number of threads without it. {@code asUnmodifiable()} returns a live
 * read-only view of this map, Eclipse's wrapper with its check-then-act methods overridden: its reads are those of
 * this map and every write through it throws {@code UnsupportedOperationException}.
 *
 * <p><b>Methods beyond the interface.</b> Four public methods are those of Eclipse's own {@code ConcurrentHashMap}
 * that its interface does not declare: {@code putIfAbsentGetIfPresent}, {@code parallelForEachKeyValue},
 * {@code parallelForEachValue} and {@code putAllInParallel}. The parallel ones cut the table into ranges by splitting
 * the spliterator of the entry view, without copying the map; each of their parts runs on the given executor, and the
 * call returns when all parts have finished. Where they differ from Eclipse's methods, each method says so.
 *
 * <p><b>Equality.</b> This map equals any {@code java.util.Map} that holds the same entries, and its hash code is the
 * sum of the {@code Map} definition, which is the definition of Eclipse's maps.
 *
 * <p><b>Copying.</b> The constructors that take a {@code java.util.Map} build a map with its mappings, sized from its
 * {@code size()}, through the overridable {@code putAll}, which a subclass must take into account. A null key or value
 * in the source is rejected as {@code put} rejects it, and a source that other threads change meanwhile gives a copy
 * that is weakly consistent with it. The static factories {@code newMap} have the names and parameters of Eclipse's
 * own {@code ConcurrentHashMap}.
 *
 * <p><b>Serialization.</b> The map is written through its own serial form, a proxy that writes the table policy and
 * the mappings. A subclass does not inherit that form: a subclass that is to be {@code Serializable} declares its own
 * serial form, otherwise writing it throws a {@code NotSerializableException}.
 *
 * @param <K> the type of the keys
 * @param <V> the type of the values
 */
public class EclipseObjectObjectConcurrentHashMap<K, V> extends AbstractJavaUtilConcurrentHashMap<K, V>
        implements ConcurrentMutableMap<K, V> {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty map with the default initial capacity.
     */
    public EclipseObjectObjectConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     *
     * @param initialCapacity the number of entries the map should take without resizing
     */
    public EclipseObjectObjectConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     *
     * @param policy the table policy
     */
    public EclipseObjectObjectConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy.
     *
     * @param initialCapacity the number of entries the map should take without resizing
     * @param policy the table policy
     */
    public EclipseObjectObjectConcurrentHashMap(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    /**
     * Creates a map with the mappings of the given map and the default table policy, sized from its {@code size()}.
     *
     * @param map the map whose mappings are copied
     * @throws NullPointerException if the map is null, or holds a null key or a null value
     */
    public EclipseObjectObjectConcurrentHashMap(Map<? extends K, ? extends V> map) {
        this(map, TablePolicy.DEFAULT);
    }

    /**
     * Creates a map with the mappings of the given map and the given table policy, sized from its {@code size()}. It
     * calls the overridable {@code putAll}, which a subclass must take into account.
     *
     * @param map the map whose mappings are copied
     * @param policy the table policy
     * @throws NullPointerException if the map or the policy is null, or the map holds a null key or a null value
     */
    public EclipseObjectObjectConcurrentHashMap(Map<? extends K, ? extends V> map, TablePolicy policy) {
        super(sizeOf(map), policy);
        putAll(map);
    }

    private static int sizeOf(Map<?, ?> map) {
        if (map == null) {
            throw new NullPointerException("map must not be null");
        }
        return map.size();
    }

    // ---- static factories, with the names and parameters of Eclipse's ConcurrentHashMap ----

    /**
     * Returns an empty map.
     */
    public static <K, V> EclipseObjectObjectConcurrentHashMap<K, V> newMap() {
        return new EclipseObjectObjectConcurrentHashMap<>();
    }

    /**
     * Returns an empty map that can take about {@code newSize} entries without resizing.
     */
    public static <K, V> EclipseObjectObjectConcurrentHashMap<K, V> newMap(int newSize) {
        return new EclipseObjectObjectConcurrentHashMap<>(newSize);
    }

    /**
     * Returns a map with the mappings of the given map.
     */
    public static <NK, NV> EclipseObjectObjectConcurrentHashMap<NK, NV> newMap(Map<NK, NV> map) {
        return new EclipseObjectObjectConcurrentHashMap<>(map);
    }

    // ---- serialization ----

    /**
     * Gives the serial form access to the protected writeMappings of the base.
     */
    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        writeMappings(stream);
    }

    /**
     * Gives the serial form access to the protected readMappings of the base.
     */
    void readSerialForm(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        readMappings(stream);
    }

    private Object writeReplace() {
        return new EclipseObjectObjectConcurrentHashMapSerialForm(this);
    }

    // ---- private helpers ----

    private Iterator<V> valueIterator() {
        return newValuesView().iterator();
    }

    private MutableList<V> valuesList() {
        final MutableList<V> copy = Lists.mutable.withInitialCapacity(size());
        forEachEntry((key, value) -> copy.add(value));
        return copy;
    }

    private MutableMap<K, V> entriesMap() {
        final MutableMap<K, V> copy = Maps.mutable.withInitialCapacity(size());
        forEachEntry((key, value) -> copy.put(key, value));
        return copy;
    }

    private <A, B> EclipseObjectObjectConcurrentHashMap<A, B> emptyLike() {
        return new EclipseObjectObjectConcurrentHashMap<>(policy());
    }

    /**
     * Returns a new empty map with the table policy of this map, sized for as many entries as this map holds now, for
     * the copies that take every entry.
     */
    private <A, B> EclipseObjectObjectConcurrentHashMap<A, B> emptyLikeSized() {
        return new EclipseObjectObjectConcurrentHashMap<>(size(), policy());
    }

    private static <T> T required(@Nullable T result, String operation) {
        if (result == null) {
            throw new NullPointerException(
                    "the function of " + operation + " returned null, and this map holds no null");
        }
        return result;
    }

    private boolean containsEachValue(Iterable<?> source) {
        for (final Object element : source) {
            if (!containsEntryValue(element)) {
                return false;
            }
        }
        return true;
    }

    // ---- views ----

    @Override
    public ConcurrentHashMapKeySetView<K, V> keySet() {
        return newKeySetView();
    }

    @Override
    public Collection<V> values() {
        return newValuesView();
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        return newEntrySetView();
    }

    @Override
    public Iterator<V> iterator() {
        return valueIterator();
    }

    @Override
    public Spliterator<V> spliterator() {
        return newValuesView().spliterator();
    }

    // ---- traversal ----

    @Override
    @Deprecated
    public void forEachWithIndex(ObjectIntProcedure<? super V> objectIntProcedure) {
        final AtomicInteger index = new AtomicInteger();
        forEachEntry((key, value) -> objectIntProcedure.value(value, index.getAndIncrement()));
    }

    @Override
    public <P> void forEachWith(Procedure2<? super V, ? super P> procedure, P parameter) {
        forEachEntry((key, value) -> procedure.value(value, parameter));
    }

    @Override
    public void each(Procedure<? super V> procedure) {
        forEachEntry((key, value) -> procedure.value(value));
    }

    @Override
    public void forEachValue(Procedure<? super V> procedure) {
        forEachEntry((key, value) -> procedure.value(value));
    }

    @Override
    public void forEachKey(Procedure<? super K> procedure) {
        forEachEntry((key, value) -> procedure.value(key));
    }

    @Override
    public void forEachKeyValue(Procedure2<? super K, ? super V> procedure) {
        forEachEntry((key, value) -> procedure.value(key, value));
    }

    /**
     * Returns the value of the key if there is one; otherwise creates a value with the factory, puts it under the
     * transformed key unless another thread put a value meanwhile, and returns null, or returns the value that the
     * other thread put. The factory is called at most once, outside any lock, with the two parameters and the key; if
     * it returns null, nothing is put and null is returned. The transformer turns the key into the key that is stored,
     * given the key and the created value; the stored key must be equal to the key, with the same hash code.
     *
     * <p>As in Eclipse's {@code ConcurrentHashMap}, the factory is not called for a key that is present at the first
     * look, and a value created for a key that another thread filled meanwhile is dropped. Unlike Eclipse's method,
     * which does all of it in one pass over the bucket, this is three steps: a lookup, the factory, and
     * {@code putIfAbsent} of the transformed key. A null key is rejected, as by every method of this map.
     *
     * @return the present value, the value that another thread put first, or null when the new value was put or the
     *         factory returned null
     * @throws NullPointerException if the key or the transformed key is null, as for {@code put}
     */
    @Nullable
    public <P1, P2> V putIfAbsentGetIfPresent(
            K key,
            Function2<? super K, ? super V, ? extends K> keyTransformer,
            Function3<P1, P2, ? super K, ? extends V> factory,
            P1 param1,
            P2 param2) {
        final V present = get(key);
        if (present != null) {
            return present;
        }
        final V created = factory.value(param1, param2, key);
        if (created == null) {
            return null;
        }
        // putIfAbsent is the one atomic step: if another thread won the race, its value comes back and ours is dropped
        return putIfAbsent(keyTransformer.value(key, created), created);
    }

    /**
     * Hands each mapping that is present for the whole call to exactly one of the procedures, which work in parallel:
     * the table is cut into as many parts as the list has procedures, each part runs on the executor, and the call
     * returns when all parts have finished. Procedure {@code i} sees only the mappings of part {@code i}; a part may
     * be empty when the table is too small to cut. A mapping that other threads add or remove during the call may or
     * may not be seen. When a part fails, the call waits for the others and throws a {@code RuntimeException} with the
     * message {@code parallelForEachKeyValue failed} whose cause is the {@code ExecutionException} of the first failed
     * part.
     *
     * <p>Differences from Eclipse's method: a list with one procedure is run by the calling thread, and its failure
     * is thrown as it is, as Eclipse does; an empty list throws {@code IllegalArgumentException} where Eclipse throws
     * {@code IndexOutOfBoundsException}; the parts are ranges of a spliterator of this library's table, not Eclipse's
     * ranges of a table array; and the call waits for all parts also after one has failed, where Eclipse stops at the
     * first failure it meets.
     *
     * @throws IllegalArgumentException if the list is empty
     */
    public void parallelForEachKeyValue(List<Procedure2<K, V>> blocks, Executor executor) {
        final List<Consumer<Map.Entry<K, V>>> parts = new ArrayList<>(blocks.size());
        for (final Procedure2<K, V> block : blocks) {
            parts.add(entry -> block.value(entry.getKey(), entry.getValue()));
        }
        ConcurrentHashMapParallelParts.run("parallelForEachKeyValue", entrySet().spliterator(), parts, executor);
    }

    /**
     * Hands the value of each mapping that is present for the whole call to exactly one of the procedures, as
     * {@link #parallelForEachKeyValue} does, with the same parts, the same failure and the same differences from
     * Eclipse's method; the message of a failure is {@code parallelForEachValue failed}, where Eclipse's method says
     * {@code parallelForEachKeyValue failed}.
     *
     * @throws IllegalArgumentException if the list is empty
     */
    public void parallelForEachValue(List<Procedure<V>> blocks, Executor executor) {
        final List<Consumer<Map.Entry<K, V>>> parts = new ArrayList<>(blocks.size());
        for (final Procedure<V> block : blocks) {
            parts.add(entry -> block.value(entry.getValue()));
        }
        ConcurrentHashMapParallelParts.run("parallelForEachValue", entrySet().spliterator(), parts, executor);
    }

    /**
     * Puts every mapping of the given map into this map. When the given map is an
     * {@code EclipseObjectObjectConcurrentHashMap} and {@code chunks} is more than one, its table is cut into about
     * {@code chunks} parts, each part puts its mappings on the executor, and the call returns when all parts have
     * finished; otherwise this is {@code putAll}. Each put is atomic and the whole is not.
     *
     * <p>Differences from Eclipse's method: Eclipse works in parallel only when the argument is its own
     * {@code ConcurrentHashMap} with more than 50000 mappings, and this method for any map of this class, whatever its
     * size; Eclipse sizes the table for the argument first when it is empty, this method lets the table grow as it
     * fills; the parts are ranges of a spliterator, so there can be fewer than {@code chunks} of them when the table
     * is small; and the message of a failure names {@code putAllInParallel}, where Eclipse's says
     * {@code parallelForEachKeyValue failed}.
     */
    public void putAllInParallel(Map<? extends K, ? extends V> map, int chunks, Executor executor) {
        if (chunks <= 1 || !(map instanceof EclipseObjectObjectConcurrentHashMap<?, ?>)) {
            putAll(map);
            return;
        }
        final Consumer<Map.Entry<? extends K, ? extends V>> putter = entry -> put(entry.getKey(), entry.getValue());
        ConcurrentHashMapParallelParts.run(
                "putAllInParallel", map.entrySet().spliterator(), Collections.nCopies(chunks, putter), executor);
    }

    @Override
    public ConcurrentMutableMap<K, V> tap(Procedure<? super V> procedure) {
        each(procedure);
        return this;
    }

    @Override
    public LazyIterable<V> asLazy() {
        return LazyIterate.adapt(values());
    }

    // ---- questions about the values ----

    @Override
    public int count(Predicate<? super V> predicate) {
        return ValueTraversals.count(valueIterator(), predicate);
    }

    @Override
    public <P> int countWith(Predicate2<? super V, ? super P> predicate, P parameter) {
        return count(each -> predicate.accept(each, parameter));
    }

    @Override
    public boolean containsAllIterable(Iterable<?> source) {
        return containsEachValue(source);
    }

    @Override
    public boolean containsAll(Collection<?> source) {
        return containsEachValue(source);
    }

    @Override
    public boolean containsAllArguments(Object... elements) {
        return containsEachValue(Arrays.asList(elements));
    }

    @Override
    public boolean containsAnyIterable(Iterable<?> source) {
        return ValueTraversals.containsAny(valueIterator(), source);
    }

    @Override
    public boolean containsNoneIterable(Iterable<?> source) {
        return !containsAnyIterable(source);
    }

    @Override
    public boolean containsAny(Collection<?> source) {
        return containsAnyIterable(source);
    }

    @Override
    public boolean containsNone(Collection<?> source) {
        return !containsAnyIterable(source);
    }

    @Override
    public boolean anySatisfy(Predicate<? super V> predicate) {
        return ValueTraversals.anySatisfy(valueIterator(), predicate);
    }

    @Override
    public <P> boolean anySatisfyWith(Predicate2<? super V, ? super P> predicate, P parameter) {
        return anySatisfy(each -> predicate.accept(each, parameter));
    }

    @Override
    public boolean allSatisfy(Predicate<? super V> predicate) {
        return ValueTraversals.allSatisfy(valueIterator(), predicate);
    }

    @Override
    public <P> boolean allSatisfyWith(Predicate2<? super V, ? super P> predicate, P parameter) {
        return allSatisfy(each -> predicate.accept(each, parameter));
    }

    @Override
    public boolean noneSatisfy(Predicate<? super V> predicate) {
        return !anySatisfy(predicate);
    }

    @Override
    public <P> boolean noneSatisfyWith(Predicate2<? super V, ? super P> predicate, P parameter) {
        return !anySatisfyWith(predicate, parameter);
    }

    @Override
    @Deprecated
    @Nullable
    public V getFirst() {
        return ValueTraversals.getFirst(valueIterator());
    }

    @Override
    @Deprecated
    @Nullable
    public V getLast() {
        return ValueTraversals.getLast(valueIterator());
    }

    /**
     * Returns the only value, found in one traversal that reads at most to the end of the map.
     */
    @Override
    public V getOnly() {
        return ValueTraversals.getOnly(valueIterator());
    }

    @Override
    @Nullable
    public V detect(Predicate<? super V> predicate) {
        return ValueTraversals.detect(valueIterator(), predicate);
    }

    @Override
    @Nullable
    public <P> V detectWith(Predicate2<? super V, ? super P> predicate, P parameter) {
        return detect(each -> predicate.accept(each, parameter));
    }

    @Override
    public Optional<V> detectOptional(Predicate<? super V> predicate) {
        return Optional.ofNullable(detect(predicate));
    }

    @Override
    public <P> Optional<V> detectWithOptional(Predicate2<? super V, ? super P> predicate, P parameter) {
        return Optional.ofNullable(detectWith(predicate, parameter));
    }

    @Override
    public <P> V detectWithIfNone(
            Predicate2<? super V, ? super P> predicate, P parameter, Function0<? extends V> function) {
        final V found = detectWith(predicate, parameter);
        return found == null ? function.value() : found;
    }

    @Override
    public V min(Comparator<? super V> comparator) {
        return ValueTraversals.min(valueIterator(), comparator);
    }

    @Override
    public V max(Comparator<? super V> comparator) {
        return ValueTraversals.max(valueIterator(), comparator);
    }

    @Override
    public V min() {
        return ValueTraversals.min(valueIterator(), ValueTraversals.naturalOrder());
    }

    @Override
    public V max() {
        return ValueTraversals.max(valueIterator(), ValueTraversals.naturalOrder());
    }

    @Override
    public <C extends Comparable<? super C>> V minBy(Function<? super V, ? extends C> function) {
        return ValueTraversals.minBy(valueIterator(), function);
    }

    @Override
    public <C extends Comparable<? super C>> V maxBy(Function<? super V, ? extends C> function) {
        return ValueTraversals.maxBy(valueIterator(), function);
    }

    // ---- copies of the values ----

    @Override
    public MutableBag<V> select(Predicate<? super V> predicate) {
        return select(predicate, Bags.mutable.empty());
    }

    @Override
    public <R extends Collection<V>> R select(Predicate<? super V> predicate, R target) {
        return ValueTraversals.select(valueIterator(), predicate, target);
    }

    @Override
    public <P> MutableBag<V> selectWith(Predicate2<? super V, ? super P> predicate, P parameter) {
        return select(each -> predicate.accept(each, parameter), Bags.mutable.empty());
    }

    @Override
    public <P, R extends Collection<V>> R selectWith(
            Predicate2<? super V, ? super P> predicate, P parameter, R targetCollection) {
        return select(each -> predicate.accept(each, parameter), targetCollection);
    }

    @Override
    public MutableBag<V> reject(Predicate<? super V> predicate) {
        return reject(predicate, Bags.mutable.empty());
    }

    @Override
    public <R extends Collection<V>> R reject(Predicate<? super V> predicate, R target) {
        return ValueTraversals.reject(valueIterator(), predicate, target);
    }

    @Override
    public <P> MutableBag<V> rejectWith(Predicate2<? super V, ? super P> predicate, P parameter) {
        return reject(each -> predicate.accept(each, parameter), Bags.mutable.empty());
    }

    @Override
    public <P, R extends Collection<V>> R rejectWith(
            Predicate2<? super V, ? super P> predicate, P parameter, R targetCollection) {
        return reject(each -> predicate.accept(each, parameter), targetCollection);
    }

    @Override
    public <S> MutableBag<S> selectInstancesOf(Class<S> clazz) {
        return ValueTraversals.selectInstancesOf(valueIterator(), clazz, Bags.mutable.empty());
    }

    @Override
    public PartitionMutableBag<V> partition(Predicate<? super V> predicate) {
        return ValueTraversals.partition(valueIterator(), predicate);
    }

    @Override
    public <P> PartitionMutableBag<V> partitionWith(Predicate2<? super V, ? super P> predicate, P parameter) {
        return partition(each -> predicate.accept(each, parameter));
    }

    @Override
    public <R> MutableBag<R> collect(Function<? super V, ? extends R> function) {
        return collect(function, Bags.mutable.withInitialCapacity(size()));
    }

    @Override
    public <T, R extends Collection<T>> R collect(Function<? super V, ? extends T> function, R target) {
        return ValueTraversals.collect(valueIterator(), function, target);
    }

    @Override
    public MutableBooleanBag collectBoolean(BooleanFunction<? super V> booleanFunction) {
        return collectBoolean(booleanFunction, BooleanBags.mutable.empty());
    }

    @Override
    public MutableByteBag collectByte(ByteFunction<? super V> byteFunction) {
        return collectByte(byteFunction, ByteBags.mutable.empty());
    }

    @Override
    public MutableCharBag collectChar(CharFunction<? super V> charFunction) {
        return collectChar(charFunction, CharBags.mutable.empty());
    }

    @Override
    public MutableDoubleBag collectDouble(DoubleFunction<? super V> doubleFunction) {
        return collectDouble(doubleFunction, DoubleBags.mutable.empty());
    }

    @Override
    public MutableFloatBag collectFloat(FloatFunction<? super V> floatFunction) {
        return collectFloat(floatFunction, FloatBags.mutable.empty());
    }

    @Override
    public MutableIntBag collectInt(IntFunction<? super V> intFunction) {
        return collectInt(intFunction, IntBags.mutable.empty());
    }

    @Override
    public MutableLongBag collectLong(LongFunction<? super V> longFunction) {
        return collectLong(longFunction, LongBags.mutable.empty());
    }

    @Override
    public MutableShortBag collectShort(ShortFunction<? super V> shortFunction) {
        return collectShort(shortFunction, ShortBags.mutable.empty());
    }

    @Override
    public <P, T> MutableBag<T> collectWith(Function2<? super V, ? super P, ? extends T> function, P parameter) {
        return collect(each -> function.value(each, parameter), Bags.mutable.withInitialCapacity(size()));
    }

    @Override
    public <P, T, R extends Collection<T>> R collectWith(
            Function2<? super V, ? super P, ? extends T> function, P parameter, R targetCollection) {
        return collect(each -> function.value(each, parameter), targetCollection);
    }

    @Override
    public <R> MutableBag<R> collectIf(Predicate<? super V> predicate, Function<? super V, ? extends R> function) {
        return collectIf(predicate, function, Bags.mutable.empty());
    }

    @Override
    public <T, R extends Collection<T>> R collectIf(
            Predicate<? super V> predicate, Function<? super V, ? extends T> function, R target) {
        return ValueTraversals.collectIf(valueIterator(), predicate, function, target);
    }

    @Override
    public <R> MutableBag<R> flatCollect(Function<? super V, ? extends Iterable<R>> function) {
        return flatCollect(function, Bags.mutable.empty());
    }

    @Override
    public <T, R extends Collection<T>> R flatCollect(Function<? super V, ? extends Iterable<T>> function, R target) {
        return ValueTraversals.flatCollect(valueIterator(), function, target);
    }

    @Override
    @Deprecated
    public <S> MutableBag<Pair<V, S>> zip(Iterable<S> that) {
        final MutableBag<Pair<V, S>> pairs = Bags.mutable.empty();
        return zip(that, pairs);
    }

    @Override
    @Deprecated
    public <S, R extends Collection<Pair<V, S>>> R zip(Iterable<S> that, R target) {
        return valuesList().zip(that, target);
    }

    @Override
    @Deprecated
    public MutableSet<Pair<V, Integer>> zipWithIndex() {
        final MutableSet<Pair<V, Integer>> pairs = Sets.mutable.empty();
        return zipWithIndex(pairs);
    }

    @Override
    @Deprecated
    public <R extends Collection<Pair<V, Integer>>> R zipWithIndex(R target) {
        return valuesList().zipWithIndex(target);
    }

    @Override
    public <G> MutableBagMultimap<G, V> groupBy(Function<? super V, ? extends G> function) {
        return ValueTraversals.groupByInBagMultimap(valueIterator(), function);
    }

    @Override
    public <G, R extends MutableMultimap<G, V>> R groupBy(Function<? super V, ? extends G> function, R target) {
        return ValueTraversals.groupBy(valueIterator(), function, target);
    }

    @Override
    public <G> MutableBagMultimap<G, V> groupByEach(Function<? super V, ? extends Iterable<G>> function) {
        return ValueTraversals.groupByEachInBagMultimap(valueIterator(), function);
    }

    @Override
    public <G, R extends MutableMultimap<G, V>> R groupByEach(
            Function<? super V, ? extends Iterable<G>> function, R target) {
        return ValueTraversals.groupByEach(valueIterator(), function, target);
    }

    @Override
    public <G, R extends MutableMapIterable<G, V>> R groupByUniqueKey(
            Function<? super V, ? extends G> function, R target) {
        return ValueTraversals.groupByUniqueKey(valueIterator(), function, target);
    }

    @Override
    public RichIterable<RichIterable<V>> chunk(int size) {
        return valuesView().chunk(size);
    }

    @Override
    public <R extends Collection<V>> R into(R target) {
        return ValueTraversals.collect(valueIterator(), each -> each, target);
    }

    @Override
    public MutableList<V> toList() {
        return into(Lists.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableSet<V> toSet() {
        return into(Sets.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableSortedSet<V> toSortedSet() {
        return into(SortedSets.mutable.empty());
    }

    @Override
    public MutableSortedSet<V> toSortedSet(Comparator<? super V> comparator) {
        return into(SortedSets.mutable.empty(comparator));
    }

    @Override
    public MutableBag<V> toBag() {
        return into(Bags.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableSortedBag<V> toSortedBag() {
        return into(SortedBags.mutable.empty());
    }

    @Override
    public MutableSortedBag<V> toSortedBag(Comparator<? super V> comparator) {
        return into(SortedBags.mutable.empty(comparator));
    }

    @Override
    public <NK, NV> MutableMap<NK, NV> toMap(
            Function<? super V, ? extends NK> keyFunction, Function<? super V, ? extends NV> valueFunction) {
        return ValueTraversals.toMap(
                valueIterator(), keyFunction, valueFunction, Maps.mutable.withInitialCapacity(size()));
    }

    @Override
    public <NK, NV> MutableSortedMap<NK, NV> toSortedMap(
            Function<? super V, ? extends NK> keyFunction, Function<? super V, ? extends NV> valueFunction) {
        return ValueTraversals.toMap(valueIterator(), keyFunction, valueFunction, SortedMaps.mutable.empty());
    }

    @Override
    public <NK, NV> MutableSortedMap<NK, NV> toSortedMap(
            Comparator<? super NK> comparator,
            Function<? super V, ? extends NK> keyFunction,
            Function<? super V, ? extends NV> valueFunction) {
        return ValueTraversals.toMap(
                valueIterator(), keyFunction, valueFunction, SortedMaps.mutable.empty(comparator));
    }

    @Override
    public <NK, NV> MutableBiMap<NK, NV> toBiMap(
            Function<? super V, ? extends NK> keyFunction, Function<? super V, ? extends NV> valueFunction) {
        return ValueTraversals.toBiMap(valueIterator(), keyFunction, valueFunction);
    }

    // ---- folds ----

    @Override
    public <IV> IV injectInto(IV injectedValue, Function2<? super IV, ? super V, ? extends IV> function) {
        return ValueTraversals.injectInto(valueIterator(), injectedValue, function);
    }

    @Override
    @Deprecated
    public int injectInto(int injectedValue, IntObjectToIntFunction<? super V> function) {
        return ValueTraversals.injectIntoInt(valueIterator(), injectedValue, function);
    }

    @Override
    @Deprecated
    public long injectInto(long injectedValue, LongObjectToLongFunction<? super V> function) {
        return ValueTraversals.injectIntoLong(valueIterator(), injectedValue, function);
    }

    @Override
    @Deprecated
    public float injectInto(float injectedValue, FloatObjectToFloatFunction<? super V> function) {
        return ValueTraversals.injectIntoFloat(valueIterator(), injectedValue, function);
    }

    @Override
    @Deprecated
    public double injectInto(double injectedValue, DoubleObjectToDoubleFunction<? super V> function) {
        return ValueTraversals.injectIntoDouble(valueIterator(), injectedValue, function);
    }

    @Override
    public long sumOfInt(IntFunction<? super V> function) {
        return ValueTraversals.sumLong(valueIterator(), value -> function.intValueOf(value));
    }

    @Override
    public double sumOfFloat(FloatFunction<? super V> function) {
        return ValueTraversals.sumDouble(valueIterator(), value -> function.floatValueOf(value));
    }

    @Override
    public long sumOfLong(LongFunction<? super V> function) {
        return ValueTraversals.sumLong(valueIterator(), value -> function.longValueOf(value));
    }

    @Override
    public double sumOfDouble(DoubleFunction<? super V> function) {
        return ValueTraversals.sumDouble(valueIterator(), value -> function.doubleValueOf(value));
    }

    @Override
    public <G> MutableObjectLongMap<G> sumByInt(
            Function<? super V, ? extends G> groupBy, IntFunction<? super V> function) {
        return ValueTraversals.sumByLong(valueIterator(), groupBy, value -> function.intValueOf(value));
    }

    @Override
    public <G> MutableObjectDoubleMap<G> sumByFloat(
            Function<? super V, ? extends G> groupBy, FloatFunction<? super V> function) {
        return ValueTraversals.sumByDouble(valueIterator(), groupBy, value -> function.floatValueOf(value));
    }

    @Override
    public <G> MutableObjectLongMap<G> sumByLong(
            Function<? super V, ? extends G> groupBy, LongFunction<? super V> function) {
        return ValueTraversals.sumByLong(valueIterator(), groupBy, value -> function.longValueOf(value));
    }

    @Override
    public <G> MutableObjectDoubleMap<G> sumByDouble(
            Function<? super V, ? extends G> groupBy, DoubleFunction<? super V> function) {
        return ValueTraversals.sumByDouble(valueIterator(), groupBy, value -> function.doubleValueOf(value));
    }

    @Override
    public <T> MutableBag<T> countBy(Function<? super V, ? extends T> function) {
        return collect(function);
    }

    @Override
    public <T, P> MutableBag<T> countByWith(Function2<? super V, ? super P, ? extends T> function, P parameter) {
        return collectWith(function, parameter);
    }

    @Override
    public <T> MutableBag<T> countByEach(Function<? super V, ? extends Iterable<T>> function) {
        return flatCollect(function);
    }

    @Override
    public void appendString(Appendable appendable, String start, String separator, String end) {
        ValueTraversals.appendString(valueIterator(), appendable, start, separator, end);
    }

    // ---- reads and writes by key ----

    @Override
    @Nullable
    public V removeKey(K key) {
        return removeEntry(key);
    }

    @Override
    public V getIfAbsent(K key, Function0<? extends V> function) {
        final V found = findEntryValue(key);
        return found == null ? function.value() : found;
    }

    @Override
    public V getIfAbsentValue(K key, V value) {
        final V found = findEntryValue(key);
        return found == null ? value : found;
    }

    @Override
    public <P> V getIfAbsentWith(K key, Function<? super P, ? extends V> function, P parameter) {
        final V found = findEntryValue(key);
        return found == null ? function.valueOf(parameter) : found;
    }

    @Override
    @Nullable
    public <A> A ifPresentApply(K key, Function<? super V, ? extends A> function) {
        final V found = findEntryValue(key);
        return found == null ? null : function.valueOf(found);
    }

    /**
     * Returns the value of the key, or enters the value the function returns and returns that. The function runs
     * once, under the lock of the bucket, and must not write this map.
     *
     * @throws NullPointerException if the function returns null
     */
    @Override
    public V getIfAbsentPut(K key, Function0<? extends V> function) {
        return required(computeEntryIfAbsent(key, ignored -> required(function.value(), "getIfAbsentPut")),
                "getIfAbsentPut");
    }

    @Override
    public V getIfAbsentPut(K key, V value) {
        final V previous = putEntry(key, value, true);
        return previous == null ? value : previous;
    }

    /**
     * Returns the value of the key, or enters the value the function returns for the key and returns that. The
     * function runs once, under the lock of the bucket, and must not write this map.
     *
     * @throws NullPointerException if the function returns null
     */
    @Override
    public V getIfAbsentPutWithKey(K key, Function<? super K, ? extends V> function) {
        return required(computeEntryIfAbsent(key, each -> required(function.valueOf(each), "getIfAbsentPutWithKey")),
                "getIfAbsentPutWithKey");
    }

    /**
     * Returns the value of the key, or enters the value the function returns for the parameter and returns that. The
     * function runs once, under the lock of the bucket, and must not write this map.
     *
     * @throws NullPointerException if the function returns null
     */
    @Override
    public <P> V getIfAbsentPutWith(K key, Function<? super P, ? extends V> function, P parameter) {
        return required(
                computeEntryIfAbsent(key, ignored -> required(function.valueOf(parameter), "getIfAbsentPutWith")),
                "getIfAbsentPutWith");
    }

    /**
     * Replaces the value of the key by what the function makes of it, starting from the factory's value if the key is
     * absent, and returns the new value. The factory and the function run once, under the lock of the bucket, and
     * must not write this map.
     *
     * @throws NullPointerException if the function returns null
     */
    @Override
    public V updateValue(K key, Function0<? extends V> factory, Function<? super V, ? extends V> function) {
        return required(computeEntry(key, (ignored, current) -> required(
                function.valueOf(current == null ? factory.value() : current), "updateValue")), "updateValue");
    }

    /**
     * Replaces the value of the key by what the function makes of it and the parameter, starting from the factory's
     * value if the key is absent, and returns the new value. The factory and the function run once, under the lock of
     * the bucket, and must not write this map.
     *
     * @throws NullPointerException if the function returns null
     */
    @Override
    public <P> V updateValueWith(
            K key, Function0<? extends V> factory, Function2<? super V, ? super P, ? extends V> function,
            P parameter) {
        return required(computeEntry(key, (ignored, current) -> required(
                function.value(current == null ? factory.value() : current, parameter), "updateValueWith")),
                "updateValueWith");
    }

    @Override
    public boolean removeIf(Predicate2<? super K, ? super V> predicate) {
        return removeEntriesIf((key, value) -> predicate.accept(key, value));
    }

    @Override
    public boolean removeAllKeys(Set<? extends K> keys) {
        boolean removed = false;
        for (final K key : keys) {
            if (removeEntry(key) != null) {
                removed = true;
            }
        }
        return removed;
    }

    @Override
    public EclipseObjectObjectConcurrentHashMap<K, V> withKeyValue(K key, V value) {
        putEntry(key, value, false);
        return this;
    }

    @Override
    public EclipseObjectObjectConcurrentHashMap<K, V> withAllKeyValues(
            Iterable<? extends Pair<? extends K, ? extends V>> keyValues) {
        for (final Pair<? extends K, ? extends V> pair : keyValues) {
            putEntry(pair.getOne(), pair.getTwo(), false);
        }
        return this;
    }

    @Override
    @SuppressWarnings("unchecked") // Generic varargs of an interface method
    public EclipseObjectObjectConcurrentHashMap<K, V> withAllKeyValueArguments(
            Pair<? extends K, ? extends V>... keyValuePairs) {
        return withAllKeyValues(Arrays.asList(keyValuePairs));
    }

    /**
     * Puts every mapping of the map, as {@link #putAll}, and returns this map, as Eclipse's {@code ConcurrentHashMap}
     * does. A null key or value in the argument is rejected as {@link #put} rejects it.
     */
    @Override
    public EclipseObjectObjectConcurrentHashMap<K, V> withMap(Map<? extends K, ? extends V> map) {
        putAll(map);
        return this;
    }

    /**
     * Puts every mapping of the map iterable, as {@link #putAllMapIterable}, and returns this map, as Eclipse's {@code
     * ConcurrentHashMap} does. A null key or value in the argument is rejected as {@link #put} rejects it.
     */
    @Override
    public EclipseObjectObjectConcurrentHashMap<K, V> withMapIterable(
            MapIterable<? extends K, ? extends V> mapIterable) {
        putAllMapIterable(mapIterable);
        return this;
    }

    @Override
    public EclipseObjectObjectConcurrentHashMap<K, V> withoutKey(K key) {
        removeEntry(key);
        return this;
    }

    @Override
    public EclipseObjectObjectConcurrentHashMap<K, V> withoutAllKeys(Iterable<? extends K> keys) {
        for (final K key : keys) {
            removeEntry(key);
        }
        return this;
    }

    @Override
    public <E> MutableMap<K, V> collectKeysAndValues(
            Iterable<E> iterable, Function<? super E, ? extends K> keyFunction,
            Function<? super E, ? extends V> valueFunction) {
        for (final E element : iterable) {
            putEntry(keyFunction.valueOf(element), valueFunction.valueOf(element), false);
        }
        return this;
    }

    /**
     * Returns Eclipse's synchronized wrapper over this map, with its {@code toImmutable} copying first. The wrapper
     * excludes only the callers of the wrapper: the writers of the map itself are not excluded, and every operation of
     * the map is safe for any number of threads without it.
     */
    @Override
    public MutableMap<K, V> asSynchronized() {
        return new SynchronizedLiveMutableMap<>(this);
    }

    /**
     * Returns a live read-only view of this map, Eclipse's wrapper with its check-then-act methods overridden:
     * every read goes to this map, so that a later write to this map shows
     * in the view, and every write through the view, also through its key set, values and entry set, throws
     * {@code UnsupportedOperationException} and leaves this map unchanged.
     *
     * @return the read-only view
     */
    @Override
    public MutableMap<K, V> asUnmodifiable() {
        return new UnmodifiableLiveMutableMap<>(this);
    }

    // ---- copies as maps ----

    /**
     * Returns a new empty map with the table policy of this map.
     */
    @Override
    public EclipseObjectObjectConcurrentHashMap<K, V> newEmpty() {
        return emptyLike();
    }

    /**
     * Returns a copy of this map made by {@code putAll}, so weakly consistent, not an atomic snapshot.
     */
    @Override
    public EclipseObjectObjectConcurrentHashMap<K, V> clone() {
        final EclipseObjectObjectConcurrentHashMap<K, V> copy = emptyLikeSized();
        copy.putAll(this);
        return copy;
    }

    @Override
    public MutableMap<K, V> select(Predicate2<? super K, ? super V> predicate) {
        final EclipseObjectObjectConcurrentHashMap<K, V> result = emptyLike();
        forEachEntry((key, value) -> {
            if (predicate.accept(key, value)) {
                result.put(key, value);
            }
        });
        return result;
    }

    @Override
    public MutableMap<K, V> reject(Predicate2<? super K, ? super V> predicate) {
        return select((key, value) -> !predicate.accept(key, value));
    }

    @Override
    public <K2, V2> MutableMap<K2, V2> collect(Function2<? super K, ? super V, Pair<K2, V2>> function) {
        final EclipseObjectObjectConcurrentHashMap<K2, V2> result = emptyLikeSized();
        forEachEntry((key, value) -> {
            final Pair<K2, V2> pair = function.value(key, value);
            result.put(pair.getOne(), pair.getTwo());
        });
        return result;
    }

    @Override
    public <R> MutableMap<K, R> collectValues(Function2<? super K, ? super V, ? extends R> function) {
        final EclipseObjectObjectConcurrentHashMap<K, R> result = emptyLikeSized();
        forEachEntry((key, value) -> result.put(key, function.value(key, value)));
        return result;
    }

    /**
     * Returns a map from the keys the function makes to the values.
     *
     * @throws IllegalStateException if the function makes the same key twice
     */
    @Override
    public <R> MutableMap<R, V> collectKeysUnique(Function2<? super K, ? super V, ? extends R> function) {
        final EclipseObjectObjectConcurrentHashMap<R, V> result = emptyLikeSized();
        forEachEntry((key, value) -> {
            final R newKey = function.value(key, value);
            if (result.put(newKey, value) != null) {
                throw new IllegalStateException("Key " + newKey + " already exists in map!");
            }
        });
        return result;
    }

    /**
     * Returns a map from the values to the keys.
     *
     * @throws IllegalStateException if two keys have the same value
     */
    @Override
    public MutableMap<V, K> flipUniqueValues() {
        final EclipseObjectObjectConcurrentHashMap<V, K> result = emptyLikeSized();
        forEachEntry((key, value) -> {
            final K oldKey = result.put(value, key);
            if (oldKey != null) {
                throw new IllegalStateException(
                        "Duplicate value: " + value + " found at key: " + oldKey + " and key: " + key);
            }
        });
        return result;
    }

    // ---- copies as Eclipse collections ----

    /**
     * Returns a lazy view of the keys of this map, not a copy: each traversal of it walks the live key set.
     */
    @Override
    public RichIterable<K> keysView() {
        return LazyIterate.adapt(keySet());
    }

    /**
     * Returns a lazy view of the values of this map, not a copy: each traversal of it walks the live values.
     */
    @Override
    public RichIterable<V> valuesView() {
        return LazyIterate.adapt(values());
    }

    /**
     * Returns a lazy view of the entries of this map as pairs, not a copy: each traversal of it walks the live
     * entries and builds one pair per entry.
     */
    @Override
    public RichIterable<Pair<K, V>> keyValuesView() {
        return LazyIterate.adapt(entrySet()).collect(entry -> Tuples.pair(entry.getKey(), entry.getValue()));
    }

    @Override
    public MutableSetMultimap<V, K> flip() {
        return entriesMap().flip();
    }

    /**
     * Returns the first pair, in the order of a traversal, that the predicate accepts, or null: one weakly consistent
     * traversal that stops at the match and builds one pair.
     */
    @Override
    @Nullable
    public Pair<K, V> detect(Predicate2<? super K, ? super V> predicate) {
        for (final Map.Entry<K, V> entry : entrySet()) {
            final K key = entry.getKey();
            final V value = entry.getValue();
            if (predicate.accept(key, value)) {
                return Tuples.pair(key, value);
            }
        }
        return null;
    }

    @Override
    public Optional<Pair<K, V>> detectOptional(Predicate2<? super K, ? super V> predicate) {
        return Optional.ofNullable(detect(predicate));
    }

    @Override
    public ImmutableMap<K, V> toImmutable() {
        return entriesMap().toImmutable();
    }
}
