// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PrimitiveIterator;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.LazyLongIterable;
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
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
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
import org.eclipse.collections.api.block.predicate.primitive.LongObjectPredicate;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.api.block.procedure.Procedure2;
import org.eclipse.collections.api.block.procedure.primitive.LongObjectProcedure;
import org.eclipse.collections.api.block.procedure.primitive.LongProcedure;
import org.eclipse.collections.api.block.procedure.primitive.ObjectIntProcedure;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.factory.SortedBags;
import org.eclipse.collections.api.factory.SortedMaps;
import org.eclipse.collections.api.factory.SortedSets;
import org.eclipse.collections.api.factory.primitive.LongObjectMaps;
import org.eclipse.collections.api.factory.primitive.BooleanBags;
import org.eclipse.collections.api.factory.primitive.ByteBags;
import org.eclipse.collections.api.factory.primitive.CharBags;
import org.eclipse.collections.api.factory.primitive.DoubleBags;
import org.eclipse.collections.api.factory.primitive.FloatBags;
import org.eclipse.collections.api.factory.primitive.IntBags;
import org.eclipse.collections.api.factory.primitive.LongBags;
import org.eclipse.collections.api.factory.primitive.ObjectLongMaps;
import org.eclipse.collections.api.factory.primitive.ShortBags;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.MutableMapIterable;
import org.eclipse.collections.api.map.primitive.LongObjectMap;
import org.eclipse.collections.api.map.primitive.ImmutableLongObjectMap;
import org.eclipse.collections.api.map.primitive.MutableLongObjectMap;
import org.eclipse.collections.api.map.primitive.MutableObjectLongMap;
import org.eclipse.collections.api.map.primitive.MutableObjectDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableObjectLongMap;
import org.eclipse.collections.api.map.sorted.MutableSortedMap;
import org.eclipse.collections.api.multimap.MutableMultimap;
import org.eclipse.collections.api.multimap.bag.MutableBagMultimap;
import org.eclipse.collections.api.partition.bag.PartitionMutableBag;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.set.sorted.MutableSortedSet;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.api.tuple.primitive.LongObjectPair;
import org.eclipse.collections.impl.lazy.primitive.LazyLongIterableAdapter;
import org.eclipse.collections.impl.utility.LazyIterate;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.internal.LongTraversals;
import org.j4work.collections.chm.eclipse.internal.StoredNull;
import org.j4work.collections.chm.eclipse.internal.UnmaskedValueIterator;
import org.j4work.collections.chm.eclipse.internal.ValueTraversals;
import org.j4work.collections.chm.primitive.map.AbstractLongObjectConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash table from {@code long} keys to objects behind the Eclipse Collections interface
 * {@code MutableLongObjectMap}: the class extends {@link AbstractLongObjectConcurrentHashMap} and implements the
 * interface, so it holds no state of its own and wraps no other map. It carries null values, as Eclipse's own
 * {@code LongObjectHashMap} does: the table of this library holds no null, so a null value is entered as the marker
 * {@code StoredNull} and every result, every argument of a user function and every byte of a stream shows it as null
 * again. For that reason the table is typed {@code Object}, which holds a value or the marker.
 *
 * <p><b>Under concurrent writes.</b> The methods that map to one operation of the base are atomic per key: a read is
 * one lock-free lookup and a write holds the lock of one bucket. The methods that traverse the map
 * ({@code forEachKeyValue}, {@code forEachKey}, {@code forEachValue}, {@code each}, {@code containsValue},
 * {@code contains}, and every method of the {@code RichIterable} surface) are weakly consistent: they reflect the map
 * at some moment during the call and may or may not show a concurrent write. Each step of {@code putAll},
 * {@code withoutAllKeys} and {@code removeIf} is atomic; the whole is not. {@code size()} and {@code clear()} are not
 * atomic: the size is an estimate while other threads write.
 *
 * <p><b>Null values.</b> {@code get} returns null for an absent key and for a key whose value is null, as Eclipse's
 * does; {@code containsKey} tells them apart, and {@code containsValue(null)} is true exactly when a null is stored.
 * A function that {@code getIfAbsentPut} or {@code updateValue} takes may return null, which is entered; a key whose
 * stored value is null counts as present, so the function of {@code getIfAbsentPut} does not run for it and the
 * function of {@code updateValue} is applied to null.
 *
 * <p>The type parameter is declared {@code <V extends @Nullable Object>}, so that the user chooses whether null values
 * are allowed: with a nullable type argument, as in {@code EclipseLongObjectConcurrentHashMap<@Nullable String>},
 * {@code put(key, null)} compiles under a nullness checker; with a plain one, as in
 * {@code EclipseLongObjectConcurrentHashMap<String>}, a null is kept out at compile time. Results that are null
 * because a key is absent ({@code get}, {@code put}, {@code removeKey}, {@code remove}, {@code detect},
 * {@code getFirst}, {@code getLast}) are declared {@code @Nullable V}; a value that was stored or computed is a plain
 * {@code V}.
 *
 * <p><b>Views and copies.</b> {@code keySet()} and {@code values()} are live views of the map; {@code keysView},
 * {@code keyValuesView} and {@code asLazy} are lazy views: each traversal of one walks the map again, is weakly
 * consistent, and shows the writes that happened after the view was taken. The iterator of the map and of
 * {@code values()} removes, by removing the entry (key and value) that {@code next()} returned last. The results that
 * Eclipse itself returns as eager collections, {@code select} and {@code reject} of both forms, the bags, lists and
 * sets of the {@code RichIterable} surface, {@code flipUniqueValues}, and {@code toImmutable}, are copies, filled by a
 * weakly consistent traversal; later writes to the map do not show in them. The map results are maps from the factory
 * {@code LongObjectMaps.mutable}, which are not thread safe.
 *
 * <p><b>Functions.</b> The functions passed to {@code getIfAbsentPut}, {@code getIfAbsentPutWithKey},
 * {@code getIfAbsentPutWith}, {@code updateValue} and {@code updateValueWith} run at most once, under the lock of the
 * bucket, and must be short and must not write this map. The predicates and procedures of the other methods run
 * outside any lock.
 *
 * <p><b>Equality.</b> This map has the equality of Eclipse's {@code LongObjectMap}: it equals any
 * {@code LongObjectMap} that holds the same entries, and its hash code is the one of Eclipse's maps, in which a null
 * value counts as 0. An object that is not an {@code LongObjectMap} is not equal to it.
 *
 * <p><b>Copying.</b> The constructors that take an {@code LongObjectMap} build a map with its entries, sized from its
 * {@code size()}; the source is read once through {@code forEachKeyValue}. The static factories {@code newMap} and
 * {@code newWithKeysValues} and the methods {@code withKeysValues} have the names and parameters of Eclipse's
 * {@code LongObjectHashMap}; its {@code compact} and {@code trimToSize} and its externalization are not provided,
 * as the primitive-valued adapters of this package do not provide them.
 *
 * <p><b>Serialization.</b> The map is {@code Serializable} through its own serial form, a proxy that writes the table
 * policy and the entries with their null values as real nulls; the marker is never written. A map that is read back
 * has the policy it was written with. {@code keySet()} is written as a copy of its keys, as Eclipse's own key set is.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. The serial form is not inherited: a
 * subclass that is to be serializable declares its own serial form, otherwise writing it throws
 * {@code NotSerializableException}.
 *
 * <p>Kind: key class. It depends on the key type only; the values are objects, and the keys use the element classes
 * of their own type ({@code LongTraversals}, {@code LongMapView}).
 *
 * @param <V> the value type; a value may be null
 */
public class EclipseLongObjectConcurrentHashMap<V extends @Nullable Object>
        extends AbstractLongObjectConcurrentHashMap<Object> implements MutableLongObjectMap<V>, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty map with the default initial capacity.
     */
    public EclipseLongObjectConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    public EclipseLongObjectConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    public EclipseLongObjectConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy.
     */
    public EclipseLongObjectConcurrentHashMap(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    /**
     * Creates a map with the entries of the given map and the default table policy, sized from its {@code size()}. The
     * given map is read once through {@code forEachKeyValue}; if it changes meanwhile, the copy is weakly consistent
     * with it.
     *
     * @param map the map whose entries are copied
     * @throws NullPointerException if the map is null
     */
    public EclipseLongObjectConcurrentHashMap(LongObjectMap<? extends V> map) {
        this(map, TablePolicy.DEFAULT);
    }

    /**
     * Creates a map with the entries of the given map and the given table policy, sized from its {@code size()}. The
     * given map is read once through {@code forEachKeyValue}; if it changes meanwhile, the copy is weakly consistent
     * with it.
     *
     * @param map the map whose entries are copied
     * @param policy the table policy
     * @throws NullPointerException if the map or the policy is null
     */
    public EclipseLongObjectConcurrentHashMap(LongObjectMap<? extends V> map, TablePolicy policy) {
        super(sizeOf(map), policy);
        map.forEachKeyValue((key, value) -> putEntry(key, StoredNull.stored(value), false));
    }

    private static int sizeOf(LongObjectMap<?> map) {
        if (map == null) {
            throw new NullPointerException("map must not be null");
        }
        return map.size();
    }

    // ---- static factories, with the names and parameters of Eclipse's LongObjectHashMap ----

    /**
     * Returns an empty map.
     */
    public static <V extends @Nullable Object> EclipseLongObjectConcurrentHashMap<V> newMap() {
        return new EclipseLongObjectConcurrentHashMap<>();
    }

    /**
     * Returns a map with the entries of the given map.
     */
    public static <V extends @Nullable Object> EclipseLongObjectConcurrentHashMap<V> newMap(
            LongObjectMap<? extends V> map) {
        return new EclipseLongObjectConcurrentHashMap<>(map);
    }

    /**
     * Returns a map with the one entry.
     */
    public static <V extends @Nullable Object> EclipseLongObjectConcurrentHashMap<V> newWithKeysValues(
            long key1, V value1) {
        final EclipseLongObjectConcurrentHashMap<V> map = new EclipseLongObjectConcurrentHashMap<>(1);
        map.put(key1, value1);
        return map;
    }

    /**
     * Returns a map with the two entries.
     */
    public static <V extends @Nullable Object> EclipseLongObjectConcurrentHashMap<V> newWithKeysValues(
            long key1, V value1, long key2, V value2) {
        final EclipseLongObjectConcurrentHashMap<V> map = new EclipseLongObjectConcurrentHashMap<>(2);
        map.put(key1, value1);
        map.put(key2, value2);
        return map;
    }

    /**
     * Returns a map with the three entries.
     */
    public static <V extends @Nullable Object> EclipseLongObjectConcurrentHashMap<V> newWithKeysValues(
            long key1, V value1, long key2, V value2, long key3, V value3) {
        final EclipseLongObjectConcurrentHashMap<V> map = new EclipseLongObjectConcurrentHashMap<>(3);
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        return map;
    }

    /**
     * Returns a map with the four entries.
     */
    public static <V extends @Nullable Object> EclipseLongObjectConcurrentHashMap<V> newWithKeysValues(
            long key1, V value1, long key2, V value2, long key3, V value3,
            long key4, V value4) {
        final EclipseLongObjectConcurrentHashMap<V> map = new EclipseLongObjectConcurrentHashMap<>(4);
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        return map;
    }

    // ---- MutableLongObjectMap ----

    /**
     * Puts the value for the key and returns the value the key had, null if it had none or had null.
     */
    @Override
    @Nullable
    public V put(long key, V value) {
        return StoredNull.value(putEntry(key, StoredNull.stored(value), false));
    }

    /**
     * Puts every entry of the other map into this one; each put is atomic, the whole is not, and the other map is read
     * by its own traversal.
     */
    @Override
    public void putAll(LongObjectMap<? extends V> map) {
        map.forEachKeyValue((key, value) -> putEntry(key, StoredNull.stored(value), false));
    }

    /**
     * Removes the key and returns its value, null if it had none or had null.
     */
    @Override
    @Nullable
    public V removeKey(long key) {
        return StoredNull.value(removeEntry(key));
    }

    @Override
    @Nullable
    public V remove(long key) {
        return StoredNull.value(removeEntry(key));
    }

    /**
     * Returns the value of the key; if it has none, enters {@code value} and returns it. Atomic. A key whose value is
     * null has a value, which is returned.
     */
    @Override
    public V getIfAbsentPut(long key, V value) {
        final Object previous = putEntry(key, StoredNull.stored(value), true);
        return previous == null ? value : StoredNull.value(previous);
    }

    /**
     * Returns the value of the key; if it has none, enters the function's result, also null, and returns it. The
     * function runs at most once, under the lock of the bucket, and must be short and must not write this map.
     */
    @Override
    public V getIfAbsentPut(long key, Function0<? extends V> function) {
        return StoredNull.value(computeEntryIfAbsent(key, ignoredKey -> StoredNull.stored(function.value())));
    }

    /**
     * As {@link #getIfAbsentPut(long, Function0)}, the function being given the key.
     */
    @Override
    public V getIfAbsentPutWithKey(long key, LongToObjectFunction<? extends V> function) {
        return StoredNull.value(computeEntryIfAbsent(key, each -> StoredNull.stored(function.valueOf(each))));
    }

    /**
     * As {@link #getIfAbsentPut(long, Function0)}, the function being given the parameter.
     */
    @Override
    public <P> V getIfAbsentPutWith(long key, Function<? super P, ? extends V> function, P parameter) {
        return StoredNull.value(
                computeEntryIfAbsent(key, ignoredKey -> StoredNull.stored(function.valueOf(parameter))));
    }

    /**
     * Replaces the value of the key by the function's result, applied to the value, or to the factory's value if the
     * key is absent, and returns it. The factory and the function run at most once, under the lock of the bucket, and
     * must be short and must not write this map. A key whose value is null is present: the function is applied to null.
     */
    @Override
    public V updateValue(long key, Function0<? extends V> factory, Function<? super V, ? extends V> function) {
        return StoredNull.value(computeEntry(key,
                (ignoredKey, current) -> StoredNull.stored(function.valueOf(currentOrFactory(current, factory)))));
    }

    /**
     * As {@link #updateValue(long, Function0, Function)}, the function being given the parameter as well.
     */
    @Override
    public <P> V updateValueWith(long key, Function0<? extends V> factory,
            Function2<? super V, ? super P, ? extends V> function, P parameter) {
        return StoredNull.value(computeEntry(key, (ignoredKey, current) -> StoredNull
                .stored(function.value(currentOrFactory(current, factory), parameter))));
    }

    private V currentOrFactory(@Nullable Object current, Function0<? extends V> factory) {
        return current == null ? factory.value() : StoredNull.value(current);
    }

    /**
     * Returns a map from the values of this map to their keys, a copy that is not a snapshot under concurrent writes.
     *
     * @throws IllegalStateException if two keys have the same value, which a concurrent write can make or hide
     */
    @Override
    public MutableObjectLongMap<V> flipUniqueValues() {
        final MutableObjectLongMap<V> flipped = ObjectLongMaps.mutable.empty();
        forEachKeyValue((key, value) -> putFlipped(flipped, key, value));
        return flipped;
    }

    private static <T extends @Nullable Object> void putFlipped(MutableObjectLongMap<T> flipped, long key,
            T value) {
        if (flipped.containsKey(value)) {
            throw new IllegalStateException(
                    "Duplicate value: " + value + " found at key: " + flipped.get(value) + " and key: " + key);
        }
        flipped.put(value, key);
    }

    /**
     * Returns the map itself after calling the procedure with every value.
     */
    @Override
    public EclipseLongObjectConcurrentHashMap<V> tap(Procedure<? super V> procedure) {
        each(procedure);
        return this;
    }

    /**
     * Returns a copy with the entries the predicate accepts; the predicate runs outside any lock. The copy is an
     * Eclipse map.
     */
    @Override
    public MutableLongObjectMap<V> select(LongObjectPredicate<? super V> predicate) {
        return copyEntriesWhere(predicate, true);
    }

    /**
     * Returns a copy with the entries the predicate rejects; the predicate runs outside any lock. The copy is an
     * Eclipse map.
     */
    @Override
    public MutableLongObjectMap<V> reject(LongObjectPredicate<? super V> predicate) {
        return copyEntriesWhere(predicate, false);
    }

    private MutableLongObjectMap<V> copyEntriesWhere(LongObjectPredicate<? super V> predicate, boolean accepted) {
        final MutableLongObjectMap<V> copy = LongObjectMaps.mutable.empty();
        forEachKeyValue((key, value) -> {
            if (predicate.accept(key, value) == accepted) {
                copy.put(key, value);
            }
        });
        return copy;
    }

    @Override
    public EclipseLongObjectConcurrentHashMap<V> withKeyValue(long key, V value) {
        putEntry(key, StoredNull.stored(value), false);
        return this;
    }

    /**
     * Puts the two pairs one after the other, in the order of the parameters, and returns this map. A key given
     * twice keeps the last value. Each put is atomic; the call as a whole is not atomic, so another thread may see
     * some of the pairs and not the others.
     */
    public EclipseLongObjectConcurrentHashMap<V> withKeysValues(long key1, V value1, long key2, V value2) {
        put(key1, value1);
        put(key2, value2);
        return this;
    }

    /**
     * Puts the three pairs one after the other, in the order of the parameters, and returns this map. A key given
     * twice keeps the last value. Each put is atomic; the call as a whole is not atomic, so another thread may see
     * some of the pairs and not the others.
     */
    public EclipseLongObjectConcurrentHashMap<V> withKeysValues(long key1, V value1, long key2, V value2,
            long key3, V value3) {
        put(key1, value1);
        put(key2, value2);
        put(key3, value3);
        return this;
    }

    /**
     * Puts the four pairs one after the other, in the order of the parameters, and returns this map. A key given
     * twice keeps the last value. Each put is atomic; the call as a whole is not atomic, so another thread may see
     * some of the pairs and not the others.
     */
    public EclipseLongObjectConcurrentHashMap<V> withKeysValues(long key1, V value1, long key2, V value2,
            long key3, V value3,
            long key4, V value4) {
        put(key1, value1);
        put(key2, value2);
        put(key3, value3);
        put(key4, value4);
        return this;
    }

    @Override
    public MutableLongObjectMap<V> withoutKey(long key) {
        removeEntry(key);
        return this;
    }

    /**
     * Removes each of the keys; each removal is atomic, the whole is not.
     */
    @Override
    public MutableLongObjectMap<V> withoutAllKeys(LongIterable keys) {
        keys.forEach(key -> removeEntry(key));
        return this;
    }

    /**
     * Returns a live read-only view of this map, Eclipse's wrapper with its {@code toImmutable} copying first: reads
     * show the map as it is, and every write throws {@code UnsupportedOperationException}.
     */
    @Override
    public MutableLongObjectMap<V> asUnmodifiable() {
        return new UnmodifiableLiveLongObjectMap<>(this);
    }

    /**
     * Returns Eclipse's synchronized wrapper over this map, with its {@code toImmutable} copying first. The wrapper
     * excludes only the callers of the wrapper: the writers of the map itself are not excluded, and every operation of
     * the map is safe for any number of threads without it.
     */
    @Override
    public MutableLongObjectMap<V> asSynchronized() {
        return new SynchronizedLiveLongObjectMap<>(this);
    }

    /**
     * Removes every entry the predicate accepts; returns whether any was removed. The predicate runs outside any lock,
     * and an entry that another thread changed meanwhile stays.
     */
    @Override
    public boolean removeIf(LongObjectPredicate<? super V> predicate) {
        return removeEntriesIf((key, stored) -> predicate.accept(key, StoredNull.value(stored)));
    }

    // ---- LongObjectMap ----

    /**
     * Returns the value of the key, or null if the key is absent or its value is null, as Eclipse's map does. One
     * lock-free read.
     */
    @Override
    @Nullable
    public V get(long key) {
        return StoredNull.value(findEntryValue(key));
    }

    /**
     * Returns the value of the key, null included, or the function's result if the key is absent.
     */
    @Override
    public V getIfAbsent(long key, Function0<? extends V> ifAbsent) {
        final Object found = findEntryValue(key);
        return found == null ? ifAbsent.value() : StoredNull.value(found);
    }

    @Override
    public boolean containsKey(long key) {
        return containsEntry(key);
    }

    /**
     * Calls the procedure with every key; weakly consistent, and the procedure runs outside any lock.
     */
    @Override
    public void forEachKey(LongProcedure procedure) {
        LongTraversals.forEach(newKeyIterator(), procedure);
    }

    /**
     * Calls the procedure with every entry; weakly consistent, and the procedure runs outside any lock.
     */
    @Override
    public void forEachKeyValue(LongObjectProcedure<? super V> procedure) {
        forEachEntry((key, stored) -> procedure.value(key, StoredNull.value(stored)));
    }

    /**
     * Returns a lazy view of the keys of this map, not a copy: each traversal of it walks the live key set, is weakly
     * consistent, and shows the writes that happened after the view was taken.
     */
    @Override
    public LazyLongIterable keysView() {
        return new LazyLongIterableAdapter(keySet());
    }

    /**
     * Returns a lazy view of the entries of this map as pairs, not a copy: each traversal of it walks the live map, is
     * weakly consistent, and shows the writes that happened after the view was taken.
     */
    @Override
    public RichIterable<LongObjectPair<V>> keyValuesView() {
        final Iterable<LongObjectPair<V>> entries = () -> new LongObjectEntryIterator<>(this);
        return LazyIterate.adapt(entries);
    }

    /**
     * Returns an immutable copy of this map, a mix of states under concurrent writes. The entries are copied into a
     * private map first: Eclipse's factory reads the size of the map it is given and then reads its entries, and a
     * concurrent write between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableLongObjectMap<V> toImmutable() {
        final MutableLongObjectMap<V> copy = LongObjectMaps.mutable.withAll(this);
        return copy.toImmutable();
    }

    /**
     * Returns a new live view of the keys, backed by this map: reads walk the map, and {@code remove},
     * {@code removeAll}, {@code retainAll}, {@code removeIf} and {@code clear} write through to it, each removal atomic
     * per key and the whole not atomic. Each call returns a new view object. {@code add} and {@code addAll} throw
     * {@code UnsupportedOperationException}.
     */
    @Override
    public MutableLongSet keySet() {
        return new LongObjectMapKeySet<>(this);
    }

    // ---- PrimitiveObjectMap: the values ----

    /**
     * Returns whether some key has the value, null included; a scan of the whole table.
     */
    @Override
    public boolean containsValue(@Nullable Object value) {
        return containsEntryValue(StoredNull.stored(value));
    }

    @Override
    public void forEachValue(Procedure<? super V> procedure) {
        forEachKeyValue((key, value) -> procedure.value(value));
    }

    /**
     * Returns a new live view of the values, backed by this map: reads walk the map, and {@code remove},
     * {@code removeAll}, {@code retainAll}, {@code removeIf}, {@code clear} and the {@code remove} of its iterator
     * write through to it. {@code add} and {@code addAll} throw {@code UnsupportedOperationException}.
     */
    @Override
    public Collection<V> values() {
        return new LongObjectMapValues<>(this);
    }

    /**
     * Removes every entry; not atomic: a concurrent reader sees some entries removed and some not, and an entry put
     * during the call may survive.
     */
    @Override
    public void clear() {
        clearEntries();
    }

    /**
     * Returns the number of entries, an estimate while other threads update the map.
     */
    @Override
    public int size() {
        return entryCount();
    }

    @Override
    public boolean isEmpty() {
        return hasNoEntries();
    }

    @Override
    public boolean notEmpty() {
        return !hasNoEntries();
    }

    /**
     * Returns whether some key has the value, as {@code containsValue} does: "contains" means "is a value", not "is a
     * key".
     */
    @Override
    public boolean contains(@Nullable Object object) {
        return containsEntryValue(StoredNull.stored(object));
    }

    /**
     * Returns an iterator over the values, weakly consistent, whose {@code remove} removes the entry, key and value,
     * that {@code next()} returned last, and does nothing if another thread removed it already.
     *
     * @throws IllegalStateException from {@code remove} if {@code next()} was not called, or {@code remove} was
     *     already called since
     */
    @Override
    public Iterator<V> iterator() {
        return new LongObjectValueIterator<>(this);
    }

    /**
     * Returns the values in an array, in one traversal.
     */
    @Override
    public Object[] toArray() {
        return valuesList().toArray();
    }

    /**
     * Copies the values into the target, or into a new array if it is too short, with a null after the last value if
     * there is room, as Eclipse's map does.
     */
    @Override
    public <T> T[] toArray(T[] target) {
        return valuesList().toArray(target);
    }

    /**
     * Returns the values cut into lists of at most {@code size} values, a copy filled by a weakly consistent
     * traversal, as Eclipse's own maps do.
     *
     * @throws IllegalArgumentException if {@code size} is below 1
     */
    @Override
    public RichIterable<RichIterable<V>> chunk(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Size for groups must be positive but was: " + size);
        }
        final MutableList<RichIterable<V>> chunks = Lists.mutable.empty();
        final Iterator<V> values = valueIterator();
        while (values.hasNext()) {
            final MutableList<V> batch = Lists.mutable.empty();
            while (batch.size() < size && values.hasNext()) {
                batch.add(values.next());
            }
            chunks.add(batch);
        }
        return chunks;
    }

    /**
     * Aggregates every value into the result of its group, in one traversal, and returns the results by group.
     */
    @Override
    public <G, A> MutableMap<G, A> aggregateInPlaceBy(Function<? super V, ? extends G> groupBy,
            Function0<? extends A> zeroValueFactory, Procedure2<? super A, ? super V> mutatingAggregator) {
        final MutableMap<G, A> aggregated = Maps.mutable.empty();
        forEachValue(each -> mutatingAggregator.value(
                aggregated.getIfAbsentPut(groupBy.valueOf(each), zeroValueFactory), each));
        return aggregated;
    }

    /**
     * Returns the first value that the predicate accepts, or the function's result if none; a null value that the
     * predicate accepts is returned as the answer.
     */
    @Override
    public V detectIfNone(Predicate<? super V> predicate, Function0<? extends V> function) {
        return ValueTraversals.detectIfNone(valueIterator(), predicate, function);
    }

    // ---- traversal ----

    @Override
    @Deprecated
    public void forEachWithIndex(ObjectIntProcedure<? super V> objectIntProcedure) {
        final AtomicInteger index = new AtomicInteger();
        forEachKeyValue((key, value) -> objectIntProcedure.value(value, index.getAndIncrement()));
    }

    @Override
    public <P> void forEachWith(Procedure2<? super V, ? super P> procedure, P parameter) {
        forEachKeyValue((key, value) -> procedure.value(value, parameter));
    }

    @Override
    public void each(Procedure<? super V> procedure) {
        forEachKeyValue((key, value) -> procedure.value(value));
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
        return ValueTraversals.detectIfNone(
                valueIterator(), each -> predicate.accept(each, parameter), function);
    }

    @Override
    public V min(Comparator<? super V> comparator) {
        return ValueTraversals.minBestFirst(valueIterator(), comparator);
    }

    @Override
    public V max(Comparator<? super V> comparator) {
        return ValueTraversals.maxBestFirst(valueIterator(), comparator);
    }

    @Override
    public V min() {
        return ValueTraversals.minBestFirst(valueIterator(), ValueTraversals.naturalOrder());
    }

    @Override
    public V max() {
        return ValueTraversals.maxBestFirst(valueIterator(), ValueTraversals.naturalOrder());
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

    // ---- Object ----

    /**
     * Returns whether the other object is an {@code LongObjectMap} with the same entries, as Eclipse's maps compare;
     * values are compared with {@code equals}, null equal to null. Misleading if either map is updated during the
     * call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof EclipseLongObjectConcurrentHashMap<?> that) {
            return hasSameEntriesAs(that);
        }
        return other instanceof LongObjectMap<?> that && sameEntriesAs(that);
    }

    private boolean sameEntriesAs(LongObjectMap<?> that) {
        if (entryCount() != that.size()) {
            return false;
        }
        return forEachEntryWhile((key, stored) -> that.containsKey(key)
                && Objects.equals(StoredNull.value(stored), that.get(key)));
    }

    /**
     * Returns the sum of {@code key ^ value.hashCode()} over the entries, a null value counting as 0, as Eclipse's
     * maps do.
     */
    @Override
    public int hashCode() {
        return entriesHashCode();
    }

    /**
     * Returns {@code {key=value, key=value}}, the format of Eclipse's maps, a null value as {@code null}; the order of
     * the entries is not defined.
     */
    @Override
    public String toString() {
        return entriesToString();
    }

    // ---- private helpers of the RichIterable surface ----

    private Iterator<V> valueIterator() {
        return new UnmaskedValueIterator<>(newValueIterator());
    }

    private MutableList<V> valuesList() {
        final MutableList<V> copy = Lists.mutable.withInitialCapacity(size());
        forEachKeyValue((key, value) -> copy.add(value));
        return copy;
    }

    private boolean containsEachValue(Iterable<?> source) {
        for (final Object element : source) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    // ---- what the views and iterators of this package call ----

    ViewBacking viewBacking() {
        return new ViewBacking(this::size, this::isEmpty, this::notEmpty, this::clear);
    }

    PrimitiveIterator.OfLong keyIterator() {
        return newKeyIterator();
    }

    @Nullable
    Object findStored(long key) {
        return findEntryValue(key);
    }

    boolean removeKeyIfPresent(long key) {
        return removeEntry(key) != null;
    }

    /**
     * Removes the entry of the key if it still has the value, atomically; returns whether it removed it.
     */
    boolean removeKeyValue(long key, @Nullable Object value) {
        return removeEntry(key, StoredNull.stored(value)) != null;
    }

    /**
     * Removes the entry of every key that the predicate accepts, by key and not conditionally on a value: a key whose
     * value another thread changes meanwhile is removed all the same.
     */
    boolean removeKeysIf(LongPredicate predicate) {
        boolean changed = false;
        final PrimitiveIterator.OfLong keys = newKeyIterator();
        while (keys.hasNext()) {
            final long key = keys.nextLong();
            if (predicate.accept(key)) {
                changed |= removeEntry(key) != null;
            }
        }
        return changed;
    }

    // ---- serialization ----

    /**
     * Writes the entries for the serial form: the size as a hint, then each entry as a boolean true, the key and the
     * value, a null value as a real null, and a boolean false. The marker of a null value is never written.
     */
    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        stream.writeLong(longEntryCount());
        final PrimitiveIterator.OfLong keys = newKeyIterator();
        while (keys.hasNext()) {
            final long key = keys.nextLong();
            final Object found = findEntryValue(key);
            if (found != null) {
                stream.writeBoolean(true);
                stream.writeLong(key);
                stream.writeObject(StoredNull.value(found));
            }
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@link #writeSerialForm} wrote into this map, which must be new and empty; a null value is entered
     * through the marker.
     */
    void readSerialForm(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        final long serializedSize = stream.readLong();
        if (serializedSize < 0L) {
            throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
        }
        while (stream.readBoolean()) {
            final long key = stream.readLong();
            putEntry(key, StoredNull.stored(stream.readObject()), false);
        }
    }

    /**
     * Replaces this map in a stream by a proxy that writes its table policy and then its entries. The policy is a
     * final field that a constructor sets, so the map itself could not read it back; the proxy builds the map with it.
     */
    private Object writeReplace() {
        return new EclipseLongObjectConcurrentHashMapSerialForm<>(this);
    }

    /**
     * Refuses to write this class itself: the published map replaces itself by its proxy before this method could be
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
        throw new InvalidObjectException("this map is read through its serial form");
    }
}
