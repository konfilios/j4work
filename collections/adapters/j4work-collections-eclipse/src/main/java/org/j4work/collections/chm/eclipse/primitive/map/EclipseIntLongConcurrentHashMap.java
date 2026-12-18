// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import org.eclipse.collections.api.LongIterable;
import org.eclipse.collections.api.IntIterable;
import org.eclipse.collections.api.LazyLongIterable;
import org.eclipse.collections.api.LazyIntIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.bag.primitive.MutableLongBag;
import org.eclipse.collections.api.block.function.primitive.LongFunction;
import org.eclipse.collections.api.block.function.primitive.LongFunction0;
import org.eclipse.collections.api.block.function.primitive.IntLongToLongFunction;
import org.eclipse.collections.api.block.function.primitive.LongToLongFunction;
import org.eclipse.collections.api.block.function.primitive.IntToLongFunction;
import org.eclipse.collections.api.block.function.primitive.LongToObjectFunction;
import org.eclipse.collections.api.block.function.primitive.LongLongToLongFunction;
import org.eclipse.collections.api.block.function.primitive.ObjectLongToObjectFunction;
import org.eclipse.collections.api.block.predicate.primitive.IntLongPredicate;
import org.eclipse.collections.api.block.predicate.primitive.LongPredicate;
import org.eclipse.collections.api.block.predicate.primitive.IntPredicate;
import org.eclipse.collections.api.block.procedure.primitive.IntLongProcedure;
import org.eclipse.collections.api.block.procedure.primitive.LongProcedure;
import org.eclipse.collections.api.block.procedure.primitive.IntProcedure;
import org.eclipse.collections.api.collection.primitive.MutableLongCollection;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.primitive.LongBags;
import org.eclipse.collections.api.factory.primitive.IntLongMaps;
import org.eclipse.collections.api.factory.primitive.LongIntMaps;
import org.eclipse.collections.api.factory.primitive.LongLists;
import org.eclipse.collections.api.factory.primitive.LongSets;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.eclipse.collections.api.list.primitive.MutableLongList;
import org.eclipse.collections.api.map.primitive.ImmutableIntLongMap;
import org.eclipse.collections.api.map.primitive.IntLongMap;
import org.eclipse.collections.api.map.primitive.MutableIntLongMap;
import org.eclipse.collections.api.map.primitive.MutableLongIntMap;
import org.eclipse.collections.api.set.primitive.MutableLongSet;
import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.api.tuple.primitive.IntLongPair;
import org.eclipse.collections.impl.lazy.primitive.LazyLongIterableAdapter;
import org.eclipse.collections.impl.lazy.primitive.LazyIntIterableAdapter;
import org.eclipse.collections.impl.utility.LazyIterate;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.internal.IntTraversals;
import org.j4work.collections.chm.eclipse.internal.LongTraversals;
import org.j4work.collections.chm.primitive.map.AbstractIntLongConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent hash table from {@code int} keys to {@code long} values behind the Eclipse Collections
 * interface {@code MutableIntLongMap}: the class extends {@link AbstractIntLongConcurrentHashMap} and implements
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
 * entries that the map never held together. The map results are maps from {@code IntLongMaps.mutable}, which are not
 * thread safe.
 *
 * <p><b>Other differences from Eclipse's own map.</b> {@code asSynchronized()} returns Eclipse's synchronized wrapper
 * over this map. The wrapper excludes only the callers of the wrapper; the writers of the map itself are not excluded,
 * and every operation of the map is safe for any number of threads without it. The iterator of {@code longIterator()}
 * is weakly consistent over the entries, and its {@code remove} removes the entry that {@code next()} returned last,
 * only if the key still has that value. The
 * functions passed to {@code getIfAbsentPut}, {@code getIfAbsentPutWithKey}, {@code getIfAbsentPutWith} and
 * {@code updateValue} run at most once, under the lock of the bucket, and must be short and must not write this map;
 * the function of {@code updateValues} runs outside the lock and may run more than once for a key that another thread
 * writes at the same time. {@code average()} and {@code median()} of an empty map throw {@code ArithmeticException}, as
 * Eclipse's own maps do.
 *
 * <p><b>Equality.</b> This map has the equality of Eclipse's {@code IntLongMap}: it equals any {@code IntLongMap}
 * that holds the same entries, and its hash code is the one of Eclipse's maps. An object that is not an
 * {@code IntLongMap} is not equal to it. It is not equal to {@code IntLongConcurrentHashMap}, which is not an
 * {@code IntLongMap}, and that map is not equal to it, so the equality is symmetric.
 *
 * <p>{@code asUnmodifiable()} returns a live read-only view, Eclipse's wrapper with its {@code toImmutable} copying
 * first: reads show the map as it is, every write throws {@code UnsupportedOperationException}, and its
 * {@code keySet()}, {@code values()} and {@code longIterator()} are read-only too: the {@code remove} of their
 * iterators throws {@code UnsupportedOperationException}.
 *
 * <p><b>Copying.</b> The constructors that take an {@code IntLongMap} build a map with its entries, sized from its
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
 * and the values use the element classes of their own type ({@code LongTraversals} and
 * {@code LongMapView}).
 */
public class EclipseIntLongConcurrentHashMap extends AbstractIntLongConcurrentHashMap
        implements MutableIntLongMap, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty map with the default initial capacity.
     */
    public EclipseIntLongConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    public EclipseIntLongConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    public EclipseIntLongConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy.
     */
    public EclipseIntLongConcurrentHashMap(int initialCapacity, TablePolicy policy) {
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
    public EclipseIntLongConcurrentHashMap(IntLongMap map) {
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
    public EclipseIntLongConcurrentHashMap(IntLongMap map, TablePolicy policy) {
        super(sizeOf(map), policy);
        map.forEachKeyValue((key, value) -> putEntry(key, value, false));
    }

    private static int sizeOf(IntLongMap map) {
        if (map == null) {
            throw new NullPointerException("map must not be null");
        }
        return map.size();
    }

    // ---- static factories, with the names and parameters of Eclipse's IntLongHashMap ----

    /**
     * Returns a map with the one entry.
     */
    public static EclipseIntLongConcurrentHashMap newWithKeysValues(int key1, long value1) {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap(1);
        map.put(key1, value1);
        return map;
    }

    /**
     * Returns a map with the two entries.
     */
    public static EclipseIntLongConcurrentHashMap newWithKeysValues(int key1, long value1, int key2,
            long value2) {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap(2);
        map.put(key1, value1);
        map.put(key2, value2);
        return map;
    }

    /**
     * Returns a map with the three entries.
     */
    public static EclipseIntLongConcurrentHashMap newWithKeysValues(int key1, long value1, int key2,
            long value2, int key3, long value3) {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap(3);
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        return map;
    }

    /**
     * Returns a map with the four entries.
     */
    public static EclipseIntLongConcurrentHashMap newWithKeysValues(int key1, long value1, int key2,
            long value2, int key3, long value3, int key4, long value4) {
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap(4);
        map.put(key1, value1);
        map.put(key2, value2);
        map.put(key3, value3);
        map.put(key4, value4);
        return map;
    }

    // ---- MutableIntLongMap ----

    @Override
    public void put(int key, long value) {
        putEntry(key, value, false);
    }

    /**
     * Puts every entry of the other map into this one; each put is atomic, the whole is not, and the other map is read
     * by its own traversal.
     */
    @Override
    public void putAll(IntLongMap map) {
        map.forEachKeyValue((key, value) -> putEntry(key, value, false));
    }

    /**
     * Replaces the value of every entry by the function's result; each replacement is atomic, and the function may run
     * more than once for a key that another thread writes at the same time.
     */
    @Override
    public void updateValues(IntLongToLongFunction function) {
        replaceAllEntries((key, value) -> function.valueOf(key, value));
    }

    @Override
    public void removeKey(int key) {
        removeEntry(key);
    }

    @Override
    public void remove(int key) {
        removeEntry(key);
    }

    /**
     * Removes the key and returns its value, or {@code value} if the key was absent.
     */
    @Override
    public long removeKeyIfAbsent(int key, long value) {
        return removeEntryValue(key, value);
    }

    /**
     * Returns the value of the key; if it has none, enters {@code value} and returns it. Atomic.
     */
    @Override
    public long getIfAbsentPut(int key, long value) {
        return putEntryValue(key, value, true, value);
    }

    /**
     * Returns the value of the key; if it has none, enters the function's result and returns it. The function runs
     * at most once, under the lock of the bucket, and must be short and must not write this map.
     */
    @Override
    public long getIfAbsentPut(int key, LongFunction0 function) {
        return computeEntryIfAbsent(key, ignoredKey -> function.value());
    }

    /**
     * As {@link #getIfAbsentPut(int, LongFunction0)}, the function being given the key.
     */
    @Override
    public long getIfAbsentPutWithKey(int key, IntToLongFunction function) {
        return computeEntryIfAbsent(key, function::valueOf);
    }

    /**
     * As {@link #getIfAbsentPut(int, LongFunction0)}, the function being given the parameter.
     */
    @Override
    public <P> long getIfAbsentPutWith(int key, LongFunction<? super P> function, P parameter) {
        return computeEntryIfAbsent(key, ignoredKey -> function.longValueOf(parameter));
    }

    /**
     * Replaces the value of the key by the function's result, applied to the value or to {@code initialValueIfAbsent}
     * if the key is absent, and returns it. The function runs at most once, under the lock of the bucket, and must be
     * short and must not write this map.
     */
    @Override
    public long updateValue(int key, long initialValueIfAbsent, LongToLongFunction function) {
        return updateEntry(key, initialValueIfAbsent, (ignoredKey, value) -> function.valueOf(value));
    }

    /**
     * Returns a map from the values of this map to their keys, a copy that is not a snapshot under concurrent writes.
     *
     * @throws IllegalStateException if two keys have the same value, which a concurrent write can make or hide
     */
    @Override
    public MutableLongIntMap flipUniqueValues() {
        final MutableLongIntMap flipped = LongIntMaps.mutable.withInitialCapacity(size());
        forEachEntry((key, value) -> putFlipped(flipped, key, value));
        return flipped;
    }

    private static void putFlipped(MutableLongIntMap flipped, int key, long value) {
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
    public MutableIntLongMap select(IntLongPredicate predicate) {
        return IntLongTraversals.copyEntriesWhere(this, predicate, true, IntLongMaps.mutable.empty());
    }

    /**
     * Returns a copy with the entries the predicate rejects; the predicate runs outside any lock.
     */
    @Override
    public MutableIntLongMap reject(IntLongPredicate predicate) {
        return IntLongTraversals.copyEntriesWhere(this, predicate, false, IntLongMaps.mutable.empty());
    }

    @Override
    public EclipseIntLongConcurrentHashMap withKeyValue(int key, long value) {
        putEntry(key, value, false);
        return this;
    }

    /**
     * Puts the two pairs one after the other, in the order of the parameters, and returns this map. A key given
     * twice keeps the last value. Each put is atomic; the call as a whole is not atomic, so another thread may see
     * some of the pairs and not the others.
     */
    public EclipseIntLongConcurrentHashMap withKeysValues(int key1, long value1, int key2, long value2) {
        put(key1, value1);
        put(key2, value2);
        return this;
    }

    /**
     * Puts the three pairs one after the other, in the order of the parameters, and returns this map. A key given
     * twice keeps the last value. Each put is atomic; the call as a whole is not atomic, so another thread may see
     * some of the pairs and not the others.
     */
    public EclipseIntLongConcurrentHashMap withKeysValues(int key1, long value1, int key2, long value2,
            int key3, long value3) {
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
    public EclipseIntLongConcurrentHashMap withKeysValues(int key1, long value1, int key2, long value2,
            int key3, long value3,
            int key4, long value4) {
        put(key1, value1);
        put(key2, value2);
        put(key3, value3);
        put(key4, value4);
        return this;
    }

    @Override
    public EclipseIntLongConcurrentHashMap withoutKey(int key) {
        removeEntry(key);
        return this;
    }

    /**
     * Removes each of the keys; each removal is atomic, the whole is not.
     */
    @Override
    public EclipseIntLongConcurrentHashMap withoutAllKeys(IntIterable keys) {
        keys.forEach(key -> removeEntry(key));
        return this;
    }

    /**
     * Returns a live read-only view of this map, Eclipse's wrapper with its {@code toImmutable} copying first:
     * reads show the map as it is, and every write throws {@code UnsupportedOperationException}.
     */
    @Override
    public MutableIntLongMap asUnmodifiable() {
        return new UnmodifiableLiveIntLongMap(this);
    }

    /**
     * Returns Eclipse's synchronized wrapper over this map, with its {@code toImmutable} copying first. The wrapper
     * excludes only the callers of the wrapper: the writers of the map itself are not excluded, and every operation of
     * the map is safe for any number of threads without it.
     */
    @Override
    public MutableIntLongMap asSynchronized() {
        return new SynchronizedLiveIntLongMap(this);
    }

    /**
     * Adds the amount to the value of the key and returns the new value; an absent key is entered with the amount
     * itself, so that an amount of {@code -0.0} stays {@code -0.0}, as in Eclipse's maps. Atomic: the sum of the
     * increments of any number of threads is exact.
     */
    @Override
    public long addToValue(int key, long toBeAdded) {
        return addToEntry(key, toBeAdded);
    }

    // ---- IntLongMap ----

    /**
     * Returns the value of the key, or 0 if the key is absent, as Eclipse's maps do. One lock-free read.
     */
    @Override
    public long get(int key) {
        return findEntryValue(key, 0L);
    }

    @Override
    public long getIfAbsent(int key, long ifAbsent) {
        return findEntryValue(key, ifAbsent);
    }

    /**
     * Returns the value of the key, read once; allocates one optional.
     *
     * @throws IllegalStateException if the key is absent
     */
    @Override
    public long getOrThrow(int key) {
        final OptionalLong found = findEntryOptional(key);
        if (found.isEmpty()) {
            throw new IllegalStateException("Key " + key + " not present.");
        }
        return found.getAsLong();
    }

    @Override
    public boolean containsKey(int key) {
        return containsEntry(key);
    }

    /**
     * Calls the procedure with every key; weakly consistent, and the procedure runs outside any lock.
     */
    @Override
    public void forEachKey(IntProcedure procedure) {
        IntTraversals.forEach(newKeyIterator(), procedure);
    }

    /**
     * Calls the procedure with every entry; weakly consistent, and the procedure runs outside any lock.
     */
    @Override
    public void forEachKeyValue(IntLongProcedure procedure) {
        forEachEntry((key, value) -> procedure.value(key, value));
    }

    /**
     * Returns a lazy view of the keys of this map, not a copy: each traversal of it walks the live key set, is weakly
     * consistent, and shows the writes that happened after the view was taken.
     */
    @Override
    public LazyIntIterable keysView() {
        return new LazyIntIterableAdapter(keySet());
    }

    /**
     * Returns a lazy view of the entries of this map as pairs, not a copy: each traversal of it walks the live map, is
     * weakly consistent, and shows the writes that happened after the view was taken.
     */
    @Override
    public RichIterable<IntLongPair> keyValuesView() {
        final Iterable<IntLongPair> entries = () -> new IntLongEntryIterator(this);
        return LazyIterate.adapt(entries);
    }

    /**
     * Returns an immutable copy of this map, a mix of states under concurrent writes. The entries are copied into a
     * private map first: Eclipse's factory reads the size of the map it is given and then reads its entries, and a
     * concurrent write between the two makes it throw or invent an entry.
     */
    @Override
    public ImmutableIntLongMap toImmutable() {
        return IntLongMaps.mutable.withAll(this).toImmutable();
    }

    /**
     * Returns a new live view of the keys, backed by this map: reads walk the map, and {@code remove},
     * {@code removeAll}, {@code retainAll}, {@code removeIf} and {@code clear} write through to it, each removal atomic
     * per key and the whole not atomic. Each call returns a new view object. {@code add} and {@code addAll} throw
     * {@code UnsupportedOperationException}.
     */
    @Override
    public MutableIntSet keySet() {
        return new IntLongMapKeySet(this);
    }

    // ---- MutableLongValuesMap and LongValuesMap: the values ----

    @Override
    public MutableLongBag select(LongPredicate predicate) {
        return LongTraversals.valuesMatching(newValueIterator(), predicate, true, LongBags.mutable.empty());
    }

    @Override
    public MutableLongBag reject(LongPredicate predicate) {
        return LongTraversals.valuesMatching(newValueIterator(), predicate, false, LongBags.mutable.empty());
    }

    @Override
    public <V> MutableBag<V> collect(LongToObjectFunction<? extends V> function) {
        final MutableBag<V> collected = Bags.mutable.withInitialCapacity(size());
        return LongTraversals.collectValues(newValueIterator(), function, collected);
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
    public MutableLongIterator longIterator() {
        return new IntLongValueIterator(this);
    }

    /**
     * Returns whether some key has the value; a scan of the whole table.
     */
    @Override
    public boolean containsValue(long value) {
        return containsEntryValue(value);
    }

    @Override
    public void forEachValue(LongProcedure procedure) {
        LongTraversals.forEach(newValueIterator(), procedure);
    }

    /**
     * Returns a new live view of the values, backed by this map: reads walk the map, and {@code remove},
     * {@code removeAll}, {@code retainAll}, {@code removeIf} and {@code clear} write through to it.
     * {@code remove(value)} and the other removals remove every entry whose value qualifies, each removal atomic per
     * entry and the whole not atomic. Each call returns a new
     * view object. {@code add} and {@code addAll} throw {@code UnsupportedOperationException}.
     */
    @Override
    public MutableLongCollection values() {
        return new IntLongMapValues(this);
    }

    // ---- LongIterable: the values ----

    @Override
    public long[] toArray() {
        return LongTraversals.toArray(newValueIterator());
    }

    /**
     * Returns whether some key has the value, as {@code containsValue} does: this is a scan, and "contains" means "is a
     * value", not "is a key".
     */
    @Override
    public boolean contains(long value) {
        return containsEntryValue(value);
    }

    @Override
    public void each(LongProcedure procedure) {
        LongTraversals.forEach(newValueIterator(), procedure);
    }

    @Override
    public long detectIfNone(LongPredicate predicate, long ifNone) {
        return LongTraversals.detect(newValueIterator(), predicate, ifNone);
    }

    @Override
    public int count(LongPredicate predicate) {
        return LongTraversals.count(newValueIterator(), predicate);
    }

    @Override
    public boolean anySatisfy(LongPredicate predicate) {
        return LongTraversals.anyMatches(newValueIterator(), predicate);
    }

    @Override
    public boolean allSatisfy(LongPredicate predicate) {
        return !LongTraversals.anyMatches(newValueIterator(), value -> !predicate.accept(value));
    }

    @Override
    public MutableLongList toList() {
        return LongTraversals.valuesInto(newValueIterator(), LongLists.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableLongSet toSet() {
        return LongTraversals.valuesInto(newValueIterator(), LongSets.mutable.withInitialCapacity(size()));
    }

    @Override
    public MutableLongBag toBag() {
        return LongTraversals.valuesInto(newValueIterator(), LongBags.mutable.empty());
    }

    /**
     * Returns the values cut into bags of at most {@code size} values, a copy filled by a weakly consistent traversal,
     * as Eclipse's own maps do.
     *
     * @throws IllegalArgumentException if {@code size} is below 1
     */
    @Override
    public RichIterable<LongIterable> chunk(int size) {
        return LongTraversals.chunks(newValueIterator(), size, LongBags.mutable::empty);
    }

    /**
     * Returns a lazy view of the values of this map, not a copy: each traversal of it walks the live map, is weakly
     * consistent, and shows the writes that happened after the view was taken.
     */
    @Override
    public LazyLongIterable asLazy() {
        return new LazyLongIterableAdapter(this);
    }

    @Override
    public <T> T injectInto(T injectedValue, ObjectLongToObjectFunction<? super T, ? extends T> function) {
        return LongTraversals.fold(newValueIterator(), injectedValue, function);
    }

    @Override
    public long sum() {
        return LongTraversals.sum(newValueIterator());
    }

    @Override
    public long max() {
        return LongTraversals.max(newValueIterator(), "map");
    }

    @Override
    public long maxIfEmpty(long defaultValue) {
        return LongTraversals.maxIfEmpty(newValueIterator(), defaultValue);
    }

    @Override
    public long min() {
        return LongTraversals.min(newValueIterator(), "map");
    }

    @Override
    public long minIfEmpty(long defaultValue) {
        return LongTraversals.minIfEmpty(newValueIterator(), defaultValue);
    }

    /**
     * Returns the mean of the values, from one traversal.
     *
     * @throws ArithmeticException if the map is empty, as Eclipse's maps do
     */
    @Override
    public double average() {
        return LongTraversals.average(newValueIterator(), "map");
    }

    /**
     * Returns the median of the values, from one traversal.
     *
     * @throws ArithmeticException if the map is empty, as Eclipse's maps do
     */
    @Override
    public double median() {
        final long[] sorted = toSortedArray();
        if (sorted.length == 0) {
            throw new ArithmeticException("The map is empty, so it has no median");
        }
        return LongTraversals.median(sorted);
    }

    @Override
    public long[] toSortedArray() {
        return LongTraversals.sortedArray(newValueIterator());
    }

    @Override
    public MutableLongList toSortedList() {
        return LongLists.mutable.of(toSortedArray());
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
        LongTraversals.appendValues(newValueIterator(), appendable, start, separator, end);
    }

    /**
     * Returns whether the other object is an {@code IntLongMap} with the same entries, as Eclipse's maps compare; an
     * object that is not an {@code IntLongMap}, {@code IntLongConcurrentHashMap} included, is not equal.
     * Misleading if either map is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof EclipseIntLongConcurrentHashMap that) {
            return hasSameEntriesAs(that);
        }
        return other instanceof IntLongMap that && sameEntriesAs(that);
    }

    private boolean sameEntriesAs(IntLongMap that) {
        if (entryCount() != that.size()) {
            return false;
        }
        return forEachEntryWhile((key, value) -> that.containsKey(key) && that.getOrThrow(key) == value);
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
    public long getAndPut(int key, long putValue, long defaultValue) {
        return putEntryValue(key, putValue, false, defaultValue);
    }

    /**
     * Returns whether every entry satisfies the predicate; stops at the first miss, and builds no pair.
     */
    @Override
    public boolean allSatisfyKeyValue(IntLongPredicate predicate) {
        return forEachEntryWhile((key, value) -> predicate.accept(key, value));
    }

    /**
     * Reduces the values in one traversal; returns {@code defaultValue} if the traversal saw none.
     */
    @Override
    public long reduceIfEmpty(LongLongToLongFunction accumulator, long defaultValue) {
        return LongTraversals.reduce(newValueIterator(), accumulator, defaultValue);
    }

    @Override
    public double averageIfEmpty(double defaultValue) {
        final PrimitiveIterator.OfLong values = newValueIterator();
        return values.hasNext() ? LongTraversals.average(values, "map") : defaultValue;
    }

    @Override
    public double medianIfEmpty(double defaultValue) {
        final long[] sorted = toSortedArray();
        return sorted.length == 0 ? defaultValue : LongTraversals.median(sorted);
    }

    /**
     * Copies the values into the target, or into a new array if it is too short, in one traversal.
     */
    @Override
    public long[] toArray(long[] target) {
        return LongTraversals.toArray(newValueIterator(), target);
    }

    @Override
    public boolean containsAll(long... source) {
        return LongTraversals.containsAll(newValueIterator(), LongSets.mutable.of(source));
    }

    @Override
    public boolean containsAll(LongIterable source) {
        return LongTraversals.containsAll(newValueIterator(), LongSets.mutable.ofAll(source));
    }

    @Override
    public boolean containsAny(long... source) {
        return LongTraversals.containsAny(newValueIterator(), LongSets.mutable.of(source));
    }

    @Override
    public boolean containsAny(LongIterable source) {
        return LongTraversals.containsAny(newValueIterator(), LongSets.mutable.ofAll(source));
    }

    @Override
    public boolean containsNone(long... source) {
        return !containsAny(source);
    }

    @Override
    public boolean containsNone(LongIterable source) {
        return !containsAny(source);
    }

    // ---- what the views of the keys and of the values call ----

    ViewBacking viewBacking() {
        return new ViewBacking(this::size, this::isEmpty, this::notEmpty, this::clear);
    }

    PrimitiveIterator.OfInt keyIterator() {
        return newKeyIterator();
    }

    PrimitiveIterator.OfLong valueIterator() {
        return newValueIterator();
    }

    boolean removeKeyIfPresent(int key) {
        return removeEntry(key);
    }

    /**
     * Removes the entry of the key only if it still has the value, atomically, as the map compares values (a double
     * by its bit pattern); returns whether it removed the entry.
     */
    boolean removeKeyIfValue(int key, long value) {
        return removeEntry(key, value);
    }

    /**
     * Removes the entry of every key that the predicate accepts, by key and not conditionally on a value: a key whose
     * value another thread changes meanwhile is removed all the same.
     */
    boolean removeKeysIf(IntPredicate predicate) {
        boolean changed = false;
        final PrimitiveIterator.OfInt keys = newKeyIterator();
        while (keys.hasNext()) {
            final int key = keys.nextInt();
            if (predicate.accept(key)) {
                changed |= removeEntry(key);
            }
        }
        return changed;
    }

    OptionalLong valueOfKey(int key) {
        return findEntryOptional(key);
    }

    boolean removeValuesIf(LongPredicate predicate) {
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
        return new EclipseIntLongConcurrentHashMapSerialForm(this);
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
