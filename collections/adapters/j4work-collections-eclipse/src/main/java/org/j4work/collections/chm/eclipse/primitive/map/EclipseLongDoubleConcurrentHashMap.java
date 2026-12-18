// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;
import org.eclipse.collections.api.DoubleIterable;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.LazyDoubleIterable;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.bag.primitive.MutableDoubleBag;
import org.eclipse.collections.api.block.function.primitive.DoubleFunction;
import org.eclipse.collections.api.block.function.primitive.DoubleFunction0;
import org.eclipse.collections.api.block.function.primitive.LongDoubleToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.DoubleToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.LongToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.DoubleToObjectFunction;
import org.eclipse.collections.api.block.function.primitive.DoubleDoubleToDoubleFunction;
import org.eclipse.collections.api.block.function.primitive.ObjectDoubleToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.LongDoublePredicate;
import org.eclipse.collections.api.block.predicate.primitive.DoublePredicate;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.block.procedure.primitive.LongDoubleProcedure;
import org.eclipse.collections.api.block.procedure.primitive.DoubleProcedure;
import org.eclipse.collections.api.block.procedure.primitive.LongProcedure;
import org.eclipse.collections.api.collection.primitive.MutableDoubleCollection;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.primitive.DoubleBags;
import org.eclipse.collections.api.factory.primitive.LongDoubleMaps;
import org.eclipse.collections.api.factory.primitive.DoubleLongMaps;
import org.eclipse.collections.api.factory.primitive.DoubleLists;
import org.eclipse.collections.api.factory.primitive.DoubleSets;
import org.eclipse.collections.api.iterator.MutableDoubleIterator;
import org.eclipse.collections.api.list.primitive.MutableDoubleList;
import org.eclipse.collections.api.map.primitive.ImmutableLongDoubleMap;
import org.eclipse.collections.api.map.primitive.LongDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;
import org.eclipse.collections.api.map.primitive.MutableDoubleLongMap;
import org.eclipse.collections.api.set.primitive.MutableDoubleSet;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.tuple.primitive.LongDoublePair;
import org.eclipse.collections.impl.lazy.primitive.LazyDoubleIterableAdapter;
import org.eclipse.collections.impl.lazy.primitive.LazyLongIterableAdapter;
import org.eclipse.collections.impl.utility.LazyIterate;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.internal.LongTraversals;
import org.j4work.collections.chm.eclipse.internal.DoubleTraversals;
import org.j4work.collections.chm.primitive.map.AbstractLongDoubleConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash table from {@code long} keys to {@code double} values behind the Eclipse Collections
 * interface {@code MutableLongDoubleMap}: the class extends {@link AbstractLongDoubleConcurrentHashMap} and implements
 * the interface, so it holds no state of its own and wraps no other map. Null keys and values cannot occur, as the map
 * holds primitives.
 *
 * <p><b>Under concurrent writes.</b> The methods that map to one operation of the base are atomic per key: a read is
 * one lock-free lookup, a write holds the lock of one bucket, and the sum of the increments of any number of threads
 * that call {@code addToValue} is exact. The methods that traverse the map ({@code forEachKeyValue},
 * {@code forEachKey}, {@code forEachValue}, {@code each}, {@code containsValue}, {@code contains}, the folds and the
 * statistics) are weakly consistent: they reflect the map at some moment during the call and may or may not show a
 * concurrent write. Each step of {@code putAll}, {@code withoutAllKeys}, {@code updateValues} and the other whole-map
 * writes is atomic; the whole is not. {@code size()} and {@code clear()} are not atomic: the size is an estimate while
 * other threads write, and a concurrent reader of a map that is being cleared sees some entries removed and some not.
 *
 * <p><b>Views and copies.</b> {@code keysView}, {@code keyValuesView} and {@code asLazy} return lazy views of the live
 * map: each traversal of one walks the map again, is weakly consistent, and shows the writes that happened after the
 * view was taken. A statistic of a lazy view over a map that is emptied meanwhile follows Eclipse's lazy classes. The
 * results that Eclipse itself returns as eager collections, {@code select}, {@code reject} (both forms),
 * {@code flipUniqueValues}, the {@code to...} methods and {@code toImmutable}, are copies, filled by a weakly
 * consistent traversal through a factory of the Eclipse API. A copy is private to the caller and is not a view of the
 * map: later writes to the map do not show in it. Under concurrent writes it is not a snapshot either, but a mix of
 * states: {@code flipUniqueValues} can miss or invent a duplicate value, and {@code toImmutable} can hold a pair of
 * entries that the map never held together. The map results are maps from {@code LongDoubleMaps.mutable}, which are not
 * thread safe.
 *
 * <p><b>Other differences from Eclipse's own map.</b> {@code asSynchronized()} returns Eclipse's synchronized wrapper
 * over this map. The wrapper excludes only the callers of the wrapper; the writers of the map itself are not excluded,
 * and every operation of the map is safe for any number of threads without it. The iterator of {@code doubleIterator()}
 * is weakly consistent over the entries, and its {@code remove} removes the entry that {@code next()} returned last,
 * only if the key still has that value. The
 * functions passed to {@code getIfAbsentPut}, {@code getIfAbsentPutWithKey}, {@code getIfAbsentPutWith} and
 * {@code updateValue} run at most once, under the lock of the bucket, and must be short and must not write this map;
 * the function of {@code updateValues} runs outside the lock and may run more than once for a key that another thread
 * writes at the same time. {@code average()} and {@code median()} of an empty map throw {@code ArithmeticException}, as
 * Eclipse's own maps do.
 *
 * <p><b>Equality.</b> This map has the equality of Eclipse's {@code LongDoubleMap}: it equals any {@code LongDoubleMap}
 * that holds the same entries, and its hash code is the one of Eclipse's maps. An object that is not an
 * {@code LongDoubleMap} is not equal to it. It is not equal to {@code LongDoubleConcurrentHashMap}, which is not an
 * {@code LongDoubleMap}, and that map is not equal to it, so the equality is symmetric.
 *
 * <p>{@code asUnmodifiable()} returns a live read-only view, Eclipse's wrapper with its {@code toImmutable} copying
 * first: reads show the map as it is, every write throws {@code UnsupportedOperationException}, and its
 * {@code keySet()}, {@code values()} and {@code doubleIterator()} are read-only too: the {@code remove} of their
 * iterators throws {@code UnsupportedOperationException}.
 *
 * <p><b>Copying.</b> The constructors that take an {@code LongDoubleMap} build a map with its entries, sized from its
 * {@code size()}; the source is read once through {@code forEachKeyValue}, so a source that other threads change
 * meanwhile gives a copy that is weakly consistent with it. The static factories {@code newWithKeysValues} take the
 * entries as arguments.
 *
 * <p><b>Serialization.</b> The map is {@code Serializable} through its own serial form, a proxy that writes the table
 * policy and the entries; a map that is read back has the policy it was written with. {@code keySet()} is written as a
 * copy of its keys, a set that does not follow the map, as Eclipse's own key set is.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. The serial form is not inherited: a
 * subclass that is to be serializable declares its own serial form, otherwise writing it throws
 * {@code NotSerializableException}.
 *
 * <p>Kind: pair class. It depends on the key type and the value type: every method names one of the two, and the keys
 * and the values use the element classes of their own type ({@code DoubleTraversals} and
 * {@code DoubleMapView}).
 */
public class EclipseLongDoubleConcurrentHashMap extends AbstractLongDoubleConcurrentHashMap
        implements MutableLongDoubleMap, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty map with the default initial capacity.
     */
    public EclipseLongDoubleConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    public EclipseLongDoubleConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    public EclipseLongDoubleConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy.
     */
    public EclipseLongDoubleConcurrentHashMap(int initialCapacity, TablePolicy policy) {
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
    public EclipseLongDoubleConcurrentHashMap(LongDoubleMap map) {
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
    public EclipseLongDoubleConcurrentHashMap(LongDoubleMap map, TablePolicy policy) {
        super(sizeOf(map), policy);
        map.forEachKeyValue((key, value) -> putEntry(key, value, false));
    }

    private static int sizeOf(LongDoubleMap map) {
        if (map == null) {
            throw new NullPointerException("map must not be null");
        }
        return map.size();
    }

    // ---- static factories, with the names and parameters of Eclipse's LongDoubleHashMap ----

    /**
     * Returns a map with the one entry.
     */
    public static EclipseLongDoubleConcurrentHashMap newWithKeysValues(long key1, double value1) {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap(1);
        map.put(key1, value1);
        return map;
    }

    /**
     * Returns a map with the two entries.
     */
    public static EclipseLongDoubleConcurrentHashMap newWithKeysValues(long key1, double value1, long key2,
            double value2) {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap(2);
        map.put(key1, value1);
        map.put(key2, value2);
        return map;
    }

    /**
     * Returns a map with the three entries.
     */
    public static EclipseLongDoubleConcurrentHashMap newWithKeysValues(long key1, double value1, long key2,
            double value2, long key3, double value3) {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap(3);
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        return map;
    }

    /**
     * Returns a map with the four entries.
     */
    public static EclipseLongDoubleConcurrentHashMap newWithKeysValues(long key1, double value1, long key2,
            double value2, long key3, double value3, long key4, double value4) {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap(4);
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        return map;
    }

    // ---- MutableLongDoubleMap ----

    @Override
    public void put(long key, double value) {
        putEntry(key, value, false);
    }

    /**
     * Puts every entry of the other map into this one; each put is atomic, the whole is not, and the other map is read
     * by its own traversal.
     */
    @Override
    public void putAll(LongDoubleMap map) {
        map.forEachKeyValue((key, value) -> putEntry(key, value, false));
    }

    /**
     * Replaces the value of every entry by the function's result; each replacement is atomic, and the function may run
     * more than once for a key that another thread writes at the same time.
     */
    @Override
    public void updateValues(LongDoubleToDoubleFunction function) {
        replaceAllEntries((key, value) -> function.valueOf(key, value));
    }

    @Override
    public void removeKey(long key) {
        removeEntry(key);
    }

    @Override
    public void remove(long key) {
        removeEntry(key);
    }

    /**
     * Removes the key and returns its value, or {@code value} if the key was absent.
     */
    @Override
    public double removeKeyIfAbsent(long key, double value) {
        return removeEntryValue(key, value);
    }

    /**
     * Returns the value of the key; if it has none, enters {@code value} and returns it. Atomic.
     */
    @Override
    public double getIfAbsentPut(long key, double value) {
        return putEntryValue(key, value, true, value);
    }

    /**
     * Returns the value of the key; if it has none, enters the function's result and returns it. The function runs
     * at most once, under the lock of the bucket, and must be short and must not write this map.
     */
    @Override
    public double getIfAbsentPut(long key, DoubleFunction0 function) {
        return computeEntryIfAbsent(key, ignoredKey -> function.value());
    }

    /**
     * As {@link #getIfAbsentPut(long, DoubleFunction0)}, the function being given the key.
     */
    @Override
    public double getIfAbsentPutWithKey(long key, LongToDoubleFunction function) {
        return computeEntryIfAbsent(key, function::valueOf);
    }

    /**
     * As {@link #getIfAbsentPut(long, DoubleFunction0)}, the function being given the parameter.
     */
    @Override
    public <P> double getIfAbsentPutWith(long key, DoubleFunction<? super P> function, P parameter) {
        return computeEntryIfAbsent(key, ignoredKey -> function.doubleValueOf(parameter));
    }

    /**
     * Replaces the value of the key by the function's result, applied to the value or to {@code initialValueIfAbsent}
     * if the key is absent, and returns it. The function runs at most once, under the lock of the bucket, and must be
     * short and must not write this map.
     */
    @Override
    public double updateValue(long key, double initialValueIfAbsent, DoubleToDoubleFunction function) {
        return updateEntry(key, initialValueIfAbsent, (ignoredKey, value) -> function.valueOf(value));
    }

    /**
     * Returns a map from the values of this map to their keys, a copy that is not a snapshot under concurrent writes.
     *
     * @throws IllegalStateException if two keys have the same value, which a concurrent write can make or hide
     */
    @Override
    public MutableDoubleLongMap flipUniqueValues() {
        final MutableDoubleLongMap flipped = DoubleLongMaps.mutable.withInitialCapacity(size());
        forEachEntry((key, value) -> putFlipped(flipped, key, value));
        return flipped;
    }

    private static void putFlipped(MutableDoubleLongMap flipped, long key, double value) {
        if (flipped.containsKey(value)) {
            throw new IllegalStateException(
                    "Duplicate value: " + value + " found at key: " + flipped.get(value) + " and key: " + key);
        }
        flipped.put(value, key);
    }

    /**
     * Returns a copy with the entries the predicate accepts; the predicate runs outside any lock.
     */
    @Override
    public MutableLongDoubleMap select(LongDoublePredicate predicate) {
        return LongDoubleTraversals.copyEntriesWhere(this, predicate, true, LongDoubleMaps.mutable.empty());
    }

    /**
     * Returns a copy with the entries the predicate rejects; the predicate runs outside any lock.
     */
    @Override
    public MutableLongDoubleMap reject(LongDoublePredicate predicate) {
        return LongDoubleTraversals.copyEntriesWhere(this, predicate, false, LongDoubleMaps.mutable.empty());
    }

    @Override
    public EclipseLongDoubleConcurrentHashMap withKeyValue(long key, double value) {
        putEntry(key, value, false);
        return this;
    }

    /**
     * Puts the two pairs one after the other, in the order of the parameters, and returns this map. A key given
     * twice keeps the last value. Each put is atomic; the call as a whole is not atomic, so another thread may see
     * some of the pairs and not the others.
     */
    public EclipseLongDoubleConcurrentHashMap withKeysValues(long key1, double value1, long key2, double value2) {
        put(key1, value1);
        put(key2, value2);
        return this;
    }

    /**
     * Puts the three pairs one after the other, in the order of the parameters, and returns this map. A key given
     * twice keeps the last value. Each put is atomic; the call as a whole is not atomic, so another thread may see
     * some of the pairs and not the others.
     */
    public EclipseLongDoubleConcurrentHashMap withKeysValues(long key1, double value1, long key2, double value2,
            long key3, double value3) {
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
    public EclipseLongDoubleConcurrentHashMap withKeysValues(long key1, double value1, long key2, double value2,
            long key3, double value3,
            long key4, double value4) {
        put(key1, value1);
        put(key2, value2);
        put(key3, value3);
        put(key4, value4);
        return this;
    }

    @Override
    public EclipseLongDoubleConcurrentHashMap withoutKey(long key) {
        removeEntry(key);
        return this;
    }

    /**
     * Removes each of the keys; each removal is atomic, the whole is not.
     */
    @Override
    public EclipseLongDoubleConcurrentHashMap withoutAllKeys(LongIterable keys) {
        keys.forEach(key -> removeEntry(key));
        return this;
    }

    /**
     * Returns a live read-only view of this map, Eclipse's wrapper with its {@code toImmutable} copying first:
     * reads show the map as it is, and every write throws {@code UnsupportedOperationException}.
     */
    @Override
    public MutableLongDoubleMap asUnmodifiable() {
        return new UnmodifiableLiveLongDoubleMap(this);
    }

    /**
     * Returns Eclipse's synchronized wrapper over this map, with its {@code toImmutable} copying first. The wrapper
     * excludes only the callers of the wrapper: the writers of the map itself are not excluded, and every operation of
     * the map is safe for any number of threads without it.
     */
    @Override
    public MutableLongDoubleMap asSynchronized() {
        return new SynchronizedLiveLongDoubleMap(this);
    }

    /**
     * Adds the amount to the value of the key and returns the new value; an absent key is entered with the amount
     * itself, so that an amount of {@code -0.0} stays {@code -0.0}, as in Eclipse's maps. Atomic: the sum of the
     * increments of any number of threads is exact.
     */
    @Override
    public double addToValue(long key, double toBeAdded) {
        return mergeEntry(key, toBeAdded, (previous, delta) -> previous + delta);
    }

    // ---- LongDoubleMap ----

    /**
     * Returns the value of the key, or 0 if the key is absent, as Eclipse's maps do. One lock-free read.
     */
    @Override
    public double get(long key) {
        return findEntryValue(key, 0.0d);
    }

    @Override
    public double getIfAbsent(long key, double ifAbsent) {
        return findEntryValue(key, ifAbsent);
    }

    /**
     * Returns the value of the key, read once; allocates one optional.
     *
     * @throws IllegalStateException if the key is absent
     */
    @Override
    public double getOrThrow(long key) {
        final OptionalDouble found = findEntryOptional(key);
        if (found.isEmpty()) {
            throw new IllegalStateException("Key " + key + " not present.");
        }
        return found.getAsDouble();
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
    public void forEachKeyValue(LongDoubleProcedure procedure) {
        forEachEntry((key, value) -> procedure.value(key, value));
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
    public RichIterable<LongDoublePair> keyValuesView() {
        final Iterable<LongDoublePair> entries = () -> new LongDoubleEntryIterator(this);
        return LazyIterate.adapt(entries);
    }

    /**
     * Returns an immutable copy of this map, a mix of states under concurrent writes. The entries are copied into a
     * private map first: Eclipse's factory reads the size of the map it is given and then reads its entries, and a
     * concurrent write between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableLongDoubleMap toImmutable() {
        return LongDoubleMaps.mutable.withAll(this).toImmutable();
    }

    /**
     * Returns a new live view of the keys, backed by this map: reads walk the map, and {@code remove},
     * {@code removeAll}, {@code retainAll}, {@code removeIf} and {@code clear} write through to it, each removal atomic
     * per key and the whole not atomic. Each call returns a new view object. {@code add} and {@code addAll} throw
     * {@code UnsupportedOperationException}.
     */
    @Override
    public MutableLongSet keySet() {
        return new LongDoubleMapKeySet(this);
    }

    // ---- MutableDoubleValuesMap and DoubleValuesMap: the values ----

    @Override
    public MutableDoubleBag select(DoublePredicate predicate) {
        return DoubleTraversals.valuesMatching(newValueIterator(), predicate, true, DoubleBags.mutable.empty());
    }

    @Override
    public MutableDoubleBag reject(DoublePredicate predicate) {
        return DoubleTraversals.valuesMatching(newValueIterator(), predicate, false, DoubleBags.mutable.empty());
    }

    @Override
    public <V> MutableBag<V> collect(DoubleToObjectFunction<? extends V> function) {
        final MutableBag<V> collected = Bags.mutable.withInitialCapacity(size());
        return DoubleTraversals.collectValues(newValueIterator(), function, collected);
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
     * Returns an iterator over the values, weakly consistent, whose {@code remove} removes the entry that
     * {@code next()} returned last, atomically and only while the key still has that value; it throws
     * {@code IllegalStateException} before the first {@code next()} and on a second call after one.
     */
    @Override
    public MutableDoubleIterator doubleIterator() {
        return new LongDoubleValueIterator(this);
    }

    /**
     * Returns whether some key has the value; a scan of the whole table.
     */
    @Override
    public boolean containsValue(double value) {
        return containsEntryValue(value);
    }

    @Override
    public void forEachValue(DoubleProcedure procedure) {
        DoubleTraversals.forEach(newValueIterator(), procedure);
    }

    /**
     * Returns a new live view of the values, backed by this map: reads walk the map, and {@code remove},
     * {@code removeAll}, {@code retainAll}, {@code removeIf} and {@code clear} write through to it.
     * {@code remove(value)} and the other removals remove every entry whose value qualifies, each removal atomic per
     * entry and the whole not atomic. Each call returns a new
     * view object. {@code add} and {@code addAll} throw {@code UnsupportedOperationException}.
     */
    @Override
    public MutableDoubleCollection values() {
        return new LongDoubleMapValues(this);
    }

    // ---- DoubleIterable: the values ----

    @Override
    public double[] toArray() {
        return DoubleTraversals.toArray(newValueIterator());
    }

    /**
     * Returns whether some key has the value, as {@code containsValue} does: this is a scan, and "contains" means "is a
     * value", not "is a key".
     */
    @Override
    public boolean contains(double value) {
        return containsEntryValue(value);
    }

    @Override
    public void each(DoubleProcedure procedure) {
        DoubleTraversals.forEach(newValueIterator(), procedure);
    }

    @Override
    public double detectIfNone(DoublePredicate predicate, double ifNone) {
        return DoubleTraversals.detect(newValueIterator(), predicate, ifNone);
    }

    @Override
    public int count(DoublePredicate predicate) {
        return DoubleTraversals.count(newValueIterator(), predicate);
    }

    @Override
    public boolean anySatisfy(DoublePredicate predicate) {
        return DoubleTraversals.anyMatches(newValueIterator(), predicate);
    }

    @Override
    public boolean allSatisfy(DoublePredicate predicate) {
        return !DoubleTraversals.anyMatches(newValueIterator(), value -> !predicate.accept(value));
    }

    @Override
    public MutableDoubleList toList() {
        return DoubleTraversals.valuesInto(newValueIterator(), DoubleLists.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableDoubleSet toSet() {
        return DoubleTraversals.valuesInto(newValueIterator(), DoubleSets.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableDoubleBag toBag() {
        return DoubleTraversals.valuesInto(newValueIterator(), DoubleBags.mutable.empty());
    }

    /**
     * Returns the values cut into bags of at most {@code size} values, a copy filled by a weakly consistent traversal,
     * as Eclipse's own maps do.
     *
     * @throws IllegalArgumentException if {@code size} is below 1
     */
    @Override
    public RichIterable<DoubleIterable> chunk(int size) {
        return DoubleTraversals.chunks(newValueIterator(), size, DoubleBags.mutable::empty);
    }

    /**
     * Returns a lazy view of the values of this map, not a copy: each traversal of it walks the live map, is weakly
     * consistent, and shows the writes that happened after the view was taken.
     */
    @Override
    public LazyDoubleIterable asLazy() {
        return new LazyDoubleIterableAdapter(this);
    }

    @Override
    public <T> T injectInto(T injectedValue, ObjectDoubleToObjectFunction<? super T, ? extends T> function) {
        return DoubleTraversals.fold(newValueIterator(), injectedValue, function);
    }

    @Override
    public double sum() {
        return DoubleTraversals.sum(newValueIterator());
    }

    @Override
    public double max() {
        return DoubleTraversals.max(newValueIterator(), "map");
    }

    @Override
    public double maxIfEmpty(double defaultValue) {
        return DoubleTraversals.maxIfEmpty(newValueIterator(), defaultValue);
    }

    @Override
    public double min() {
        return DoubleTraversals.min(newValueIterator(), "map");
    }

    @Override
    public double minIfEmpty(double defaultValue) {
        return DoubleTraversals.minIfEmpty(newValueIterator(), defaultValue);
    }

    /**
     * Returns the mean of the values, from one traversal.
     *
     * @throws ArithmeticException if the map is empty, as Eclipse's maps do
     */
    @Override
    public double average() {
        return DoubleTraversals.average(newValueIterator(), "map");
    }

    /**
     * Returns the median of the values, from one traversal.
     *
     * @throws ArithmeticException if the map is empty, as Eclipse's maps do
     */
    @Override
    public double median() {
        final double[] sorted = toSortedArray();
        if (sorted.length == 0) {
            throw new ArithmeticException("The map is empty, so it has no median");
        }
        return DoubleTraversals.median(sorted);
    }

    @Override
    public double[] toSortedArray() {
        return DoubleTraversals.sortedArray(newValueIterator());
    }

    @Override
    public MutableDoubleList toSortedList() {
        return DoubleLists.mutable.of(toSortedArray());
    }

    // ---- PrimitiveIterable and Object ----

    /**
     * Returns the number of entries, an estimate while other threads update the map.
     */
    @Override
    public int size() {
        return entryCount();
    }

    /**
     * Writes the values, not the keys, because the iterable view of a map is its values.
     */
    @Override
    public void appendString(Appendable appendable, String start, String separator, String end) {
        DoubleTraversals.appendValues(newValueIterator(), appendable, start, separator, end);
    }

    /**
     * Returns whether the other object is an {@code LongDoubleMap} with the same entries, as Eclipse's maps compare; an
     * object that is not an {@code LongDoubleMap}, {@code LongDoubleConcurrentHashMap} included, is not equal.
     * Misleading if either map is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof EclipseLongDoubleConcurrentHashMap that) {
            return hasSameEntriesAs(that);
        }
        return other instanceof LongDoubleMap that && sameEntriesAs(that);
    }

    private boolean sameEntriesAs(LongDoubleMap that) {
        if (entryCount() != that.size()) {
            return false;
        }
        return forEachEntryWhile(
                (key, value) -> that.containsKey(key) && Double.compare(that.getOrThrow(key), value) == 0);
    }

    /**
     * Returns the sum of {@code key ^ value} over the entries, as Eclipse's maps do.
     */
    @Override
    public int hashCode() {
        return entriesHashCode();
    }

    /**
     * Returns {@code {key=value, key=value}}, the format of Eclipse's maps; the order of the entries is not defined.
     */
    @Override
    public String toString() {
        return entriesToString();
    }

    // ---- the defaults that the base does better ----

    /**
     * Enters {@code putValue} and returns the value the entry had, or {@code defaultValue} if it had none, in one
     * atomic call.
     */
    @Override
    public double getAndPut(long key, double putValue, double defaultValue) {
        return putEntryValue(key, putValue, false, defaultValue);
    }

    /**
     * Returns whether every entry satisfies the predicate; stops at the first miss, and builds no pair.
     */
    @Override
    public boolean allSatisfyKeyValue(LongDoublePredicate predicate) {
        return forEachEntryWhile((key, value) -> predicate.accept(key, value));
    }

    /**
     * Reduces the values in one traversal; returns {@code defaultValue} if the traversal saw none.
     */
    @Override
    public double reduceIfEmpty(DoubleDoubleToDoubleFunction accumulator, double defaultValue) {
        return DoubleTraversals.reduce(newValueIterator(), accumulator, defaultValue);
    }

    @Override
    public double averageIfEmpty(double defaultValue) {
        final PrimitiveIterator.OfDouble values = newValueIterator();
        return values.hasNext() ? DoubleTraversals.average(values, "map") : defaultValue;
    }

    @Override
    public double medianIfEmpty(double defaultValue) {
        final double[] sorted = toSortedArray();
        return sorted.length == 0 ? defaultValue : DoubleTraversals.median(sorted);
    }

    /**
     * Copies the values into the target, or into a new array if it is too short, in one traversal.
     */
    @Override
    public double[] toArray(double[] target) {
        return DoubleTraversals.toArray(newValueIterator(), target);
    }

    @Override
    public boolean containsAll(double... source) {
        return DoubleTraversals.containsAll(newValueIterator(), DoubleSets.mutable.of(source));
    }

    @Override
    public boolean containsAll(DoubleIterable source) {
        return DoubleTraversals.containsAll(newValueIterator(), DoubleSets.mutable.ofAll(source));
    }

    @Override
    public boolean containsAny(double... source) {
        return DoubleTraversals.containsAny(newValueIterator(), DoubleSets.mutable.of(source));
    }

    @Override
    public boolean containsAny(DoubleIterable source) {
        return DoubleTraversals.containsAny(newValueIterator(), DoubleSets.mutable.ofAll(source));
    }

    @Override
    public boolean containsNone(double... source) {
        return !containsAny(source);
    }

    @Override
    public boolean containsNone(DoubleIterable source) {
        return !containsAny(source);
    }

    // ---- what the views of the keys and of the values call ----

    ViewBacking viewBacking() {
        return new ViewBacking(this::size, this::isEmpty, this::notEmpty, this::clear);
    }

    PrimitiveIterator.OfLong keyIterator() {
        return newKeyIterator();
    }

    PrimitiveIterator.OfDouble valueIterator() {
        return newValueIterator();
    }

    boolean removeKeyIfPresent(long key) {
        return removeEntry(key);
    }

    /**
     * Removes the entry of the key only if it still has the value, atomically, as the map compares values (a double
     * by its bit pattern); returns whether it removed the entry.
     */
    boolean removeKeyIfValue(long key, double value) {
        return removeEntry(key, value);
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
                changed |= removeEntry(key);
            }
        }
        return changed;
    }

    OptionalDouble valueOfKey(long key) {
        return findEntryOptional(key);
    }

    boolean removeValuesIf(DoublePredicate predicate) {
        return removeEntriesIf((key, value) -> predicate.accept(value));
    }

    // ---- serialization ----

    /**
     * Gives the serial form access to the protected writeEntries of the base.
     */
    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        writeEntries(stream);
    }

    /**
     * Gives the serial form access to the protected readEntries of the base.
     */
    void readSerialForm(ObjectInputStream stream) throws IOException {
        readEntries(stream);
    }

    /**
     * Replaces this map in a stream by a proxy that writes its table policy and then its entries. The policy is a
     * final field that a constructor sets, so the map itself could not read it back; the proxy builds the map with it.
     */
    private Object writeReplace() {
        return new EclipseLongDoubleConcurrentHashMapSerialForm(this);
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
