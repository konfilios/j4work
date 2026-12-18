// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.function.LongIntConsumer;
import org.j4work.function.LongIntPredicate;
import org.j4work.function.LongIntToIntFunction;
import org.j4work.function.LongIntToObjectFunction;
import org.j4work.function.LongObjectToObjectFunction;
import java.util.Map;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import java.util.function.LongToIntFunction;
import java.util.function.IntBinaryOperator;
import org.j4work.collections.primitive.map.ConcurrentLongIntMap;
import org.j4work.collections.primitive.map.LongIntMap;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import java.util.Arrays;
import java.util.Objects;
import org.j4work.collections.chm.internal.collection.CollectionOps;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * A concurrent hash map from {@code long} keys to {@code int} values, on the shared core: the layer is a
 * {@code LongIntNode}, which holds the {@code int} itself, and the bucket walks that compare keys with
 * {@code ==}. Everything else (table, counting, resize) is the core's.
 *
 * <p>This map implements {@code ConcurrentLongIntMap}, which states what it guarantees to several threads. It does
 * not implement {@code java.util.Map} and has no boxed overload: a primitive collection that did would autobox
 * silently, so a primitive collection has its own interface with primitive signatures. The one boxing point
 * left is the control-head {@code HashNode.find(int, Object)}, taken while a bucket is moving.
 *
 * <p>The hash of a key is {@code Long.hashCode(key)} spread like the boxed map's, so a differential test against a
 * {@code ViewlessConcurrentHashMap<Long, Integer>} sees the same bucket for the same key. The policy's
 * initial table length, growth load factor and shrink on clear apply to this map; its treeify threshold does not,
 * as this map never makes a tree.
 *
 * <p>Treeification does not happen in this map: it records a size change itself and never calls the core's
 * {@code finishInsertion}, so a bucket stays a chain whatever its length.
 * A {@code long} key aliases another when the halves of the two agree after folding ({@code Long.hashCode}), which
 * is easy to arrange on purpose, so a chain can grow without bound under a hostile key set; primitive buckets have no
 * tree bin, so this map is for keys the caller controls.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free; one cast to {@code LongIntNode} per node visited.</li>
 *   <li><b>Write path:</b> a bucket lock on the first node, as in the generic map.</li>
 *   <li><b>Memory:</b> one {@code LongIntNode} per entry, no boxed key.</li>
 *   <li><b>Ordering, iteration consistency:</b> no iteration order is promised; iterators are weakly consistent.</li>
 *   <li><b>size():</b> the core's striped count.</li>
 *   <li><b>Resize behaviour:</b> the core's cooperative transfer.</li>
 * </ul>
 *
 * <p><b>The {@code int} surface.</b> A primitive value cannot be null, so nothing in this class passes or returns
 * null, and "absent" is never a value of the map's own choosing. Where the JDK map returns a value or null, this map
 * has two methods: a boolean form that answers the yes-or-no question ({@code containsKey}, {@code put},
 * {@code putIfAbsent}, {@code remove}, {@code replace}), and a sentinel form named {@code <verb>OrDefault} that
 * returns the previous value with the caller's {@code absentValue} standing in for null. There is no {@code get}
 * without a default. The compute family has three tiers: always-mapping ({@code computeIfAbsent}, {@code merge},
 * {@code updateValue}, {@code addAndGet}, {@code getAndAdd}), a per-call sentinel that is the zero-allocation way to
 * remove ({@code compute} and {@code computeIfPresent} with an {@code absentValue}), and one that allocates optionals
 * ({@code find}, {@code computeOptional}).
 *
 * <p><b>Concurrency contract.</b> Every method is atomic per key. A function of the compute family is invoked exactly
 * once per call, under the bucket lock, and must not touch this map (a function that adds a mapping to the bucket it
 * runs in fails with an {@code IllegalStateException}). {@code forEach}, {@code forEachWhile}, {@code removeIf} and
 * {@code replaceAll} are traversals: their callback runs outside the bucket lock, once per mapping seen,
 * {@code removeIf} removes through the conditional {@code remove}, and {@code replaceAll} retries with the fresh
 * value as the JDK does, so its function may run more than once for a contended key. Under contention the sum of the
 * increments of any number of threads through {@code addAndGet} is exact.
 *
 * <p><b>Value equality</b> everywhere (containsValue, the matching remove and replace, equals, the sentinel tests) is
 * {@code ==} for an {@code int} or {@code long}, and for a {@code double} the equality of
 * {@code Double.doubleToLongBits}, so {@code NaN} equals itself and {@code 0.0} differs from {@code -0.0}.
 *
 * <p>Serial form: the table policy (a {@code TablePolicy}), the number of entries as a {@code long}, then each entry
 * as a {@code true}, the key and the value, then a {@code false}, written through its serial form; a map that is
 * deserialized has the policy it was written with.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. This class is serialized through a proxy
 * that brings back this class, and the proxy is not inherited: a subclass that is to be serializable declares its
 * own serial form, otherwise writing it throws {@code NotSerializableException}.
 */
public class LongIntConcurrentHashMap extends AbstractLongIntConcurrentHashMap
        implements ConcurrentLongIntMap, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty map with the default initial capacity.
     */
    public LongIntConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    public LongIntConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    public LongIntConcurrentHashMap(TablePolicy policy) {
        super(policy);
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing and decides by the
     * given table policy. The first table is sized for the capacity at the growth load factor of the policy, so the
     * entries fit before the table first doubles.
     *
     * @param initialCapacity the number of entries to accommodate
     * @param policy the variation points of the table
     * @throws IllegalArgumentException if the capacity is negative
     */
    public LongIntConcurrentHashMap(int initialCapacity, TablePolicy policy) {
        super(initialCapacity, policy);
    }

    /**
     * Creates a map with the mappings of the given map and the default table policy, sized for its {@code size()}. The
     * given map is read once through its {@code forEach}; if it changes meanwhile, the copy is weakly consistent with
     * it.
     * Each mapping is entered through the protected {@code putEntry}, which a subclass can override; such an override
     * runs before the fields of the subclass are initialised.
     *
     * @param source the map whose mappings are copied
     * @throws NullPointerException if the map is null
     */
    public LongIntConcurrentHashMap(LongIntMap source) {
        super(sizeOf(source));
        source.forEach((key, value) -> putEntry(key, value, false));
    }

    private static int sizeOf(LongIntMap source) {
        return Objects.requireNonNull(source, "source").size();
    }

    /**
     * Creates a map with the mapping of each key to the value at the same index, in index order, and the default table
     * policy, sized for the length of the arrays; a key that occurs twice ends with the later value. The arrays are
     * read once, front to back.
     * Each mapping is entered through the protected {@code putEntry}, which a subclass can override; such an override
     * runs before the fields of the subclass are initialised.
     *
     * @param keys the keys
     * @param values the values, one per key
     * @throws NullPointerException if an array is null
     * @throws IllegalArgumentException if the arrays differ in length
     */
    public LongIntConcurrentHashMap(long[] keys, int[] values) {
        super(lengthOf(keys, values));
        for (int index = 0; index < keys.length; index++) {
            putEntry(keys[index], values[index], false);
        }
    }

    /**
     * Creates a map with the mappings of the given map, unboxing each key and value, and the default table policy,
     * sized for its {@code size()}. The map is read once through its entry set; if it changes meanwhile, the new map is
     * weakly consistent with it. The mappings are entered as they are met, so a null key or value ends the
     * construction by the exception.
     * Each mapping is entered through the protected {@code putEntry}, which a subclass can override; such an override
     * runs before the fields of the subclass are initialised.
     *
     * @param source the map whose mappings are entered
     * @throws NullPointerException if the map is null or holds a null key or a null value
     */
    public LongIntConcurrentHashMap(Map<? extends Long, ? extends Integer> source) {
        super(sizeOf(source));
        for (final Map.Entry<? extends Long, ? extends Integer> entry : source.entrySet()) {
            putEntry(keyOf(entry), valueOf(entry), false);
        }
    }

    private static int sizeOf(Map<?, ?> source) {
        return Objects.requireNonNull(source, "source").size();
    }

    private static int lengthOf(long[] keys, int[] values) {
        Objects.requireNonNull(keys, "keys");
        Objects.requireNonNull(values, "values");
        if (keys.length != values.length) {
            throw new IllegalArgumentException(
                    "keys and values differ in length: keys has " + keys.length + ", values has " + values.length);
        }
        return keys.length;
    }

    private static long keyOf(Map.Entry<? extends Long, ?> entry) {
        final Long key = entry.getKey();
        if (key == null) {
            throw new NullPointerException("source holds a null key");
        }
        return key;
    }

    private static int valueOf(Map.Entry<? extends Long, ? extends Integer> entry) {
        final Integer value = entry.getValue();
        if (value == null) {
            throw new NullPointerException("source maps key " + entry.getKey() + " to null");
        }
        return value;
    }

    // ---- lookups ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int getOrDefault(long key, int absentValue) {
        return findEntryValue(key, absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsKey(long key) {
        return containsEntry(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalInt find(long key) {
        return findEntryOptional(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsValue(int value) {
        return containsEntryValue(value);
    }

    // ---- insertion ----

    /**
     * {@inheritDoc}
     */
    @Override
    public void put(long key, int value) {
        putEntry(key, value, false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int putOrDefault(long key, int value, int absentValue) {
        return putEntryValue(key, value, false, absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean putIfAbsent(long key, int value) {
        return !putEntry(key, value, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int putIfAbsentOrDefault(long key, int value, int absentValue) {
        return putEntryValue(key, value, true, absentValue);
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(LongIntMap source) {
        Objects.requireNonNull(source, "source");
        source.forEach((key, value) -> put(key, value));
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(long[] keys, int[] values) {
        final int length = lengthOf(keys, values);
        tryPresize(length);
        for (int index = 0; index < length; index++) {
            put(keys[index], values[index]);
        }
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(Map<? extends Long, ? extends Integer> source) {
        Objects.requireNonNull(source, "source");
        tryPresize(source.size());
        for (final Map.Entry<? extends Long, ? extends Integer> entry : source.entrySet()) {
            put(keyOf(entry), valueOf(entry));
        }
    }

    // ---- removal and replacement ----

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean remove(long key) {
        return removeEntry(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int removeOrDefault(long key, int absentValue) {
        return removeEntryValue(key, absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean remove(long key, int value) {
        return removeEntry(key, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean replace(long key, int value) {
        return replaceEntry(key, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int replaceOrDefault(long key, int value, int absentValue) {
        return replaceEntryValue(key, value, absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean replace(long key, int oldValue, int newValue) {
        return replaceEntry(key, oldValue, newValue);
    }

    // ---- compute family, tier 1: always mapping ----

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Override
    public int computeIfAbsent(long key, LongToIntFunction mappingFunction) {
        return computeEntryIfAbsent(key, mappingFunction);
    }

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     */
    @Override
    public int merge(long key, int value, IntBinaryOperator remappingFunction) {
        return mergeEntry(key, value, remappingFunction);
    }

    /**
     * {@inheritDoc} Atomic per key: under contention the sum of the increments of any number of threads is exact.
     */
    @Override
    public int addAndGet(long key, int delta) {
        return addToEntry(key, delta);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getAndAdd(long key, int delta) {
        return getAndAddToEntry(key, delta, 0);
    }

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Override
    public int updateValue(
            long key, int initialIfAbsent, LongIntToIntFunction remappingFunction) {
        return updateEntry(key, initialIfAbsent, remappingFunction);
    }

    // ---- compute family, tier 2: a caller-chosen sentinel ----

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Override
    public int compute(
            long key, int absentValue, LongIntToIntFunction remappingFunction) {
        return computeEntryValue(key, absentValue, remappingFunction);
    }

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Override
    public int computeIfPresent(
            long key, int absentValue, LongIntToIntFunction remappingFunction) {
        return computeEntryIfPresentValue(key, absentValue, remappingFunction);
    }

    // ---- compute family, tier 3: complete information, allocates ----

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Override
    public OptionalInt computeOptional(
            long key, LongObjectToObjectFunction<OptionalInt, OptionalInt> remappingFunction) {
        return computeEntryOptional(key, remappingFunction);
    }

    // ---- size, iteration, whole-map operations ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return entryCount();
    }

    /**
     * Returns the number of entries as a long; an estimate while other threads update the map.
     */
    public long mappingCount() {
        return longEntryCount();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return hasNoEntries();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        clearEntries();
    }

    /**
     * {@inheritDoc} The array is as long as the number of keys the walk found, which is the size at some point during
     * the call if other threads update the map.
     */
    @Override
    public long[] keysToArray() {
        long[] result = new long[size()];
        int count = 0;
        final PrimitiveIterator.OfLong iterator = newKeyIterator();
        while (iterator.hasNext()) {
            if (count == result.length) {
                result = Arrays.copyOf(result, CollectionOps.grownLength(count));
            }
            result[count] = iterator.nextLong();
            count++;
        }
        return count == result.length ? result : Arrays.copyOf(result, count);
    }

    /**
     * {@inheritDoc} The array is as long as the number of values the walk found, which is the size at some point
     * during the call if other threads update the map.
     */
    @Override
    public int[] valuesToArray() {
        int[] result = new int[size()];
        int count = 0;
        final PrimitiveIterator.OfInt iterator = newValueIterator();
        while (iterator.hasNext()) {
            if (count == result.length) {
                result = Arrays.copyOf(result, CollectionOps.grownLength(count));
            }
            result[count] = iterator.nextInt();
            count++;
        }
        return count == result.length ? result : Arrays.copyOf(result, count);
    }

    /**
     * {@inheritDoc} The action runs outside any bucket lock, once per entry seen.
     */
    @Override
    public void forEach(LongIntConsumer action) {
        forEachEntry(action);
    }

    /**
     * {@inheritDoc} The predicate runs outside any bucket lock, once per entry seen.
     */
    @Override
    public boolean forEachWhile(LongIntPredicate predicate) {
        return forEachEntryWhile(predicate);
    }

    /**
     * {@inheritDoc} The predicate runs outside any bucket lock, once per entry seen, and the entry is removed through
     * the conditional {@link #remove(long, int)}, so an entry another thread changed in the meantime stays.
     */
    @Override
    public boolean removeIf(LongIntPredicate filter) {
        return removeEntriesIf(filter);
    }

    /**
     * {@inheritDoc} The function runs outside any bucket lock, once per entry seen; the new value is entered through
     * the conditional {@link #replace(long, int, int)}, and if another thread changed the value meanwhile the
     * function is applied again to the fresh value, as the JDK's {@code replaceAll} does, so it may run more than once
     * for a contended key.
     */
    @Override
    public void replaceAll(LongIntToIntFunction function) {
        replaceAllEntries(function);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PrimitiveIterator.OfLong keyIterator() {
        return newKeyIterator();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PrimitiveIterator.OfInt valueIterator() {
        return newValueIterator();
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is weakly consistent and never throws {@code ConcurrentModificationException}: it reflects the map
     * at some point at or after the call. {@code parallel()} splits it by ranges of the table.
     */
    @Override
    public EnhancedLongStream keyStream() {
        return EnhancedLongStream.of(StreamSupport.longStream(newKeySpliterator(), false));
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is weakly consistent and never throws {@code ConcurrentModificationException}: it reflects the map
     * at some point at or after the call. {@code parallel()} splits it by ranges of the table.
     */
    @Override
    public EnhancedIntStream valueStream() {
        return EnhancedIntStream.of(StreamSupport.intStream(newValueSpliterator(), false));
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is weakly consistent and never throws {@code ConcurrentModificationException}: it reflects the map
     * at some point at or after the call. {@code parallel()} splits it by ranges of the table.
     */
    @Override
    public <T> Stream<T> stream(LongIntToObjectFunction<? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return StreamSupport.stream(newMappedSpliterator(mapper), false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return entriesHashCode();
    }

    /**
     * {@inheritDoc} The mappings are in no particular order.
     */
    @Override
    public String toString() {
        return entriesToString();
    }

    /**
     * {@inheritDoc} Each map is asked for the mappings of the other, one at a time, so the result is misleading if
     * either map is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        return other instanceof LongIntMap that && holdsEveryMappingOf(this, that)
                && holdsEveryMappingOf(that, this);
    }

    /**
     * Returns whether every mapping of {@code contained} is in {@code holder} with the same value.
     */
    private static boolean holdsEveryMappingOf(LongIntMap holder, LongIntMap contained) {
        return contained.forEachWhile((key, value) ->
                holder.containsKey(key) && LongIntListBin.sameValue(holder.getOrDefault(key, value), value));
    }

    // ---- serialization ----

    /**
     * Replaces this map in a stream by a proxy that writes its table policy and then its entries. The policy is a
     * final field that a constructor sets, so the map itself could not read it back; the proxy builds the map with it.
     */
    private Object writeReplace() {
        return new LongIntConcurrentHashMapSerialForm(this);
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
