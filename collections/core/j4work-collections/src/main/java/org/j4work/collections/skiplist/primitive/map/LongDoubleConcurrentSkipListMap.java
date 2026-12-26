// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.function.DoubleBinaryOperator;
import java.util.function.LongToDoubleFunction;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.j4work.function.LongDoubleConsumer;
import org.j4work.function.LongDoublePredicate;
import org.j4work.function.LongDoubleToDoubleFunction;
import org.j4work.function.LongDoubleToObjectFunction;
import org.j4work.function.LongObjectToObjectFunction;
import org.j4work.collections.primitive.map.LongDoubleMap;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.stream.EnhancedDoubleStream;
import org.j4work.collections.primitive.map.ConcurrentSortedLongDoubleMap;
import org.jspecify.annotations.Nullable;

/**
 * A concurrent sorted map from {@code long} keys to {@code double} values, a skip list that boxes nothing: the key and
 * the value are fields of the nodes of one sorted linked list, with towers of index nodes above it that a search
 * descends. The algorithm is that of the JDK's {@code ConcurrentSkipListMap}, written for primitive keys and values,
 * with one departure: a value has no null to mark a deletion, so replacing the value of a present key and deleting it
 * both take the monitor of the node, and everything else (reads, insertions of new keys) is lock-free. The
 * index is half as dense as the JDK's.
 *
 * <p>This map implements {@code ConcurrentSortedLongDoubleMap}, which states what it guarantees to several threads. It
 * does not implement {@code java.util.Map} and has no boxed overload.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free; logarithmic in the number of mappings, and writes nothing but the unlinking of
 *       deleted indexes.</li>
 *   <li><b>Write path:</b> a new key is one compare-and-set on the base list and, for one key in eight, a tower of
 *       index nodes; replacing a value, a compute and a removal take the monitor of the node; logarithmic.</li>
 *   <li><b>Memory:</b> one node of 32 bytes per mapping and, on average, a quarter of an index node, with no boxed
 *       key or value.</li>
 *   <li><b>Ordering, iteration consistency:</b> ascending; iterators and traversals are weakly consistent.</li>
 *   <li><b>size():</b> a counter that is an estimate while other threads update the map.</li>
 *   <li><b>Resize behaviour:</b> none; the list grows by one node at a time.</li>
 * </ul>
 *
 * <p><b>The {@code double} surface.</b> A primitive value cannot be null, so nothing in this class passes or returns
 * null, and "absent" is never a value of the map's own choosing. Where the JDK map returns a value or null, this map
 * has two methods: a boolean form ({@code containsKey}, {@code put}, {@code putIfAbsent}, {@code remove},
 * {@code replace}) and a sentinel form named {@code <verb>OrDefault} that returns the previous value with the
 * caller's {@code absentValue} standing in for null. There is no {@code get} without a default.
 *
 * <p><b>Concurrency contract.</b> Every method is atomic per key. A function of the compute family runs under the
 * monitor of the node of a present key, so it must be short and must not touch this map; the sum of the increments of
 * any number of threads through {@code addAndGet} is exact. For an absent key the function runs before the new node is
 * linked and outside any monitor; if another thread entered the key meanwhile, the result is discarded, and
 * {@code computeIfAbsent} returns that thread's value while the other functions apply themselves to it.
 * {@code pollFirst} and {@code pollLast} remove the mapping before the consumer sees it, and call the consumer
 * outside any monitor.
 * {@code forEach}, {@code forEachWhile}, {@code removeIf} and {@code replaceAll} are traversals: their callback runs
 * once per mapping seen, outside any monitor except that of {@code replaceAll}, whose function runs once per mapping
 * under the monitor of its node. The bulk operations and the range operations are not atomic as a whole.
 *
 * <p><b>Value equality</b> everywhere (the matching remove and replace, {@code containsValue}, {@code equals}) is
 * {@code ==} for an {@code int} or {@code long}, and for a {@code double} the equality of
 * {@code Double.doubleToLongBits}, so {@code NaN} equals itself and {@code 0.0} differs from {@code -0.0}.
 *
 * <p>Serial form: each mapping as a {@code true}, the key and the value, in ascending order of the keys, then a
 * {@code false}, written through its serial form; there is no count and no policy. A stream whose keys do not ascend
 * strictly is refused when it is read, because the form promises the order.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. This class is serialized through a proxy
 * that brings back this class, and the proxy is not inherited: a subclass that is to be serializable declares its own
 * serial form, otherwise writing it throws {@code NotSerializableException}. The constructors enter their mappings
 * through the protected {@code putEntry}, which a subclass can override; such an override runs before the fields of
 * the subclass are initialised.
 */
public class LongDoubleConcurrentSkipListMap extends AbstractLongDoubleSkipList
        implements ConcurrentSortedLongDoubleMap, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The least length a result array grows to.
     */
    private static final int MINIMUM_GROWTH = 8;

    /**
     * Creates an empty map.
     */
    public LongDoubleConcurrentSkipListMap() {
        super();
    }

    /**
     * Creates a map with the mappings of the given map. The given map is read once through its {@code forEach}; if it
     * changes meanwhile, the copy is weakly consistent with it.
     * Each mapping is entered through the protected {@code putEntry}, which a subclass can override; such an
     * override runs before the fields of the subclass are initialised.
     *
     * @param source the map whose mappings are copied
     * @throws NullPointerException if the map is null
     */
    public LongDoubleConcurrentSkipListMap(LongDoubleMap source) {
        super();
        Objects.requireNonNull(source, "source").forEach((key, value) -> putEntry(key, value, false));
    }

    /**
     * Creates a map with the mapping of each key to the value at the same index, in index order; a key that occurs
     * twice ends with the later value. The arrays are read once, front to back.
     * Each mapping is entered through the protected {@code putEntry}, which a subclass can override; such an
     * override runs before the fields of the subclass are initialised.
     *
     * @param keys the keys
     * @param values the values, one per key
     * @throws NullPointerException if an array is null
     * @throws IllegalArgumentException if the arrays differ in length
     */
    public LongDoubleConcurrentSkipListMap(long[] keys, double[] values) {
        super();
        final int length = lengthOf(keys, values);
        for (int index = 0; index < length; index++) {
            putEntry(keys[index], values[index], false);
        }
    }

    /**
     * Creates a map with the mappings of the given map, unboxing each key and value. The map is read once through its
     * entry set; if it changes meanwhile, the new map is weakly consistent with it. The mappings are entered as they
     * are met, so a null key or value ends the construction by the exception.
     * Each mapping is entered through the protected {@code putEntry}, which a subclass can override; such an
     * override runs before the fields of the subclass are initialised.
     *
     * @param source the map whose mappings are entered
     * @throws NullPointerException if the map is null or holds a null key or a null value
     */
    public LongDoubleConcurrentSkipListMap(Map<? extends Long, ? extends Double> source) {
        super();
        for (final Map.Entry<? extends Long, ? extends Double> entry : Objects.requireNonNull(source, "source")
                .entrySet()) {
            putEntry(keyOf(entry), valueOf(entry), false);
        }
    }

    private static int lengthOf(long[] keys, double[] values) {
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

    private static double valueOf(Map.Entry<? extends Long, ? extends Double> entry) {
        final Double value = entry.getValue();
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
    public double getOrDefault(long key, double absentValue) {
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
    public OptionalDouble find(long key) {
        return findEntryOptional(key);
    }

    /**
     * {@inheritDoc} The walk is of the whole map, so the cost is linear.
     */
    @Override
    public boolean containsValue(double value) {
        return containsEntryValue(value);
    }

    // ---- insertion ----

    /**
     * {@inheritDoc}
     */
    @Override
    public void put(long key, double value) {
        putEntry(key, value, false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double putOrDefault(long key, double value, double absentValue) {
        return putEntryValue(key, value, false, absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean putIfAbsent(long key, double value) {
        return !putEntry(key, value, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double putIfAbsentOrDefault(long key, double value, double absentValue) {
        return putEntryValue(key, value, true, absentValue);
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(LongDoubleMap source) {
        Objects.requireNonNull(source, "source");
        source.forEach((key, value) -> put(key, value));
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(long[] keys, double[] values) {
        final int length = lengthOf(keys, values);
        for (int index = 0; index < length; index++) {
            put(keys[index], values[index]);
        }
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(Map<? extends Long, ? extends Double> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Long, ? extends Double> entry : source.entrySet()) {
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
    public double removeOrDefault(long key, double absentValue) {
        return removeEntryValue(key, absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean remove(long key, double value) {
        return removeEntry(key, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean replace(long key, double value) {
        return replaceEntry(key, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double replaceOrDefault(long key, double value, double absentValue) {
        return replaceEntryValue(key, value, absentValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean replace(long key, double oldValue, double newValue) {
        return replaceEntry(key, oldValue, newValue);
    }

    // ---- compute family, tier 1: always mapping ----

    /**
     * {@inheritDoc} The function runs at most once, outside any monitor, so it may run for a key that another thread
     * enters at the same moment; then its result is discarded.
     */
    @Override
    public double computeIfAbsent(long key, LongToDoubleFunction mappingFunction) {
        return computeEntryIfAbsent(key, mappingFunction);
    }

    /**
     * {@inheritDoc} The function runs once, under the monitor of the node, so it must be short and must not update
     * this map.
     */
    @Override
    public double merge(long key, double value, DoubleBinaryOperator remappingFunction) {
        return mergeEntry(key, value, remappingFunction);
    }

    /**
     * {@inheritDoc} Atomic per key: under contention the sum of the increments of any number of threads is exact.
     */
    @Override
    public double addAndGet(long key, double delta) {
        return addToEntry(key, delta);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getAndAdd(long key, double delta) {
        return getAndAddToEntry(key, delta, 0.0d);
    }

    /**
     * {@inheritDoc} The function runs under the monitor of the node of a present key, so it must be short and must
     * not update this map.
     */
    @Override
    public double updateValue(long key, double initialIfAbsent, LongDoubleToDoubleFunction remappingFunction) {
        return updateEntry(key, initialIfAbsent, remappingFunction);
    }

    // ---- compute family, tier 2: a caller-chosen sentinel ----

    /**
     * {@inheritDoc} The function runs under the monitor of the node of a present key, so it must be short and must
     * not update this map.
     */
    @Override
    public double compute(long key, double absentValue, LongDoubleToDoubleFunction remappingFunction) {
        return computeEntryValue(key, absentValue, remappingFunction);
    }

    /**
     * {@inheritDoc} The function runs under the monitor of the node, so it must be short and must not update this
     * map.
     */
    @Override
    public double computeIfPresent(long key, double absentValue, LongDoubleToDoubleFunction remappingFunction) {
        return computeEntryIfPresentValue(key, absentValue, remappingFunction);
    }

    // ---- compute family, tier 3: complete information, allocates ----

    /**
     * {@inheritDoc} The function runs under the monitor of the node of a present key, so it must be short and must
     * not update this map.
     */
    @Override
    public OptionalDouble computeOptional(
            long key, LongObjectToObjectFunction<OptionalDouble, OptionalDouble> remappingFunction) {
        return computeEntryOptional(key, remappingFunction);
    }

    // ---- size, whole-map operations ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return Math.toIntExact(Math.min(longEntryCount(), Integer.MAX_VALUE));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return firstNode() == null;
    }

    /**
     * {@inheritDoc} The mappings are removed one at a time, from the least, so a mapping another thread adds
     * meanwhile may remain.
     */
    @Override
    public void clear() {
        LongDoubleMapNode removed = removeFirstNode();
        while (removed != null) {
            removed = removeFirstNode();
        }
    }

    /**
     * {@inheritDoc} The array is as long as the number of keys the walk found, which is the size at some point during
     * the call if other threads update the map.
     */
    @Override
    public long[] keysToArray() {
        return collectKeys(keyIterator(), new long[size()], true);
    }

    /**
     * {@inheritDoc} The array is as long as the number of values the walk found, which is the size at some point
     * during the call if other threads update the map.
     */
    @Override
    public double[] valuesToArray() {
        return collectValues(valueIterator(), new double[size()], true);
    }

    /**
     * {@inheritDoc} The action runs once per mapping seen, in ascending key order, outside any monitor.
     */
    @Override
    public void forEach(LongDoubleConsumer action) {
        Objects.requireNonNull(action, "action");
        forEachIn(new LongDoubleSkipListWalker(firstNode()), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping seen, in ascending key order, outside any monitor.
     */
    @Override
    public boolean forEachWhile(LongDoublePredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(new LongDoubleSkipListWalker(firstNode()), predicate);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping seen, outside any monitor, and the mapping is removed through
     * the conditional {@link #remove(long, double)}, so a mapping another thread changed in the meantime stays.
     */
    @Override
    public boolean removeIf(LongDoublePredicate filter) {
        Objects.requireNonNull(filter, "filter");
        boolean changed = false;
        final LongDoubleSkipListWalker walker = new LongDoubleSkipListWalker(firstNode());
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            final long key = node.key;
            final double value = node.value;
            if (filter.test(key, value)) {
                changed |= removeEntry(key, value);
            }
        }
        return changed;
    }

    /**
     * {@inheritDoc} The function runs once per mapping seen, under the monitor of its node, so it must be short and
     * must not update this map; a mapping that another thread deleted first is skipped.
     */
    @Override
    public void replaceAll(LongDoubleToDoubleFunction function) {
        Objects.requireNonNull(function, "function");
        final LongDoubleSkipListWalker walker = new LongDoubleSkipListWalker(firstNode());
        while (walker.hasNext()) {
            replaceValueOf(walker.nextNode(), function);
        }
    }

    // ---- iterators and streams ----

    /**
     * {@inheritDoc} The iterator is ascending and weakly consistent.
     */
    @Override
    public PrimitiveIterator.OfLong keyIterator() {
        return new LongDoubleSkipListKeyIterator(new LongDoubleSkipListWalker(firstNode()));
    }

    /**
     * {@inheritDoc} The values are in the ascending order of their keys; the iterator is weakly consistent.
     */
    @Override
    public PrimitiveIterator.OfDouble valueIterator() {
        return new LongDoubleSkipListValueIterator(new LongDoubleSkipListWalker(firstNode()));
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is ascending, weakly consistent and never throws {@code ConcurrentModificationException}: it
     * reflects the map at some point at or after the call. {@code parallel()} splits it into batches of the keys
     * ahead, in order.
     */
    @Override
    public EnhancedLongStream keyStream() {
        return keyStreamOf(keyIterator());
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is in the ascending order of the keys, weakly consistent and never throws
     * {@code ConcurrentModificationException}: it reflects the map at some point at or after the call.
     * {@code parallel()} splits it into batches of the values ahead, in order.
     */
    @Override
    public EnhancedDoubleStream valueStream() {
        return valueStreamOf(valueIterator());
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is in the ascending order of the keys, weakly consistent and never throws
     * {@code ConcurrentModificationException}: it reflects the map at some point at or after the call.
     */
    @Override
    public <T> Stream<T> stream(LongDoubleToObjectFunction<? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return StreamSupport.stream(
                new LongDoubleSkipListMappedSpliterator<>(new LongDoubleSkipListWalker(firstNode()), mapper), false);
    }

    private static void forEachIn(LongDoubleSkipListWalker walker, LongDoubleConsumer action) {
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            action.accept(node.key, node.value);
        }
    }

    private static boolean testWhile(LongDoubleSkipListWalker walker, LongDoublePredicate predicate) {
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            if (!predicate.test(node.key, node.value)) {
                return false;
            }
        }
        return true;
    }

    private static EnhancedLongStream keyStreamOf(PrimitiveIterator.OfLong iterator) {
        return EnhancedLongStream.of(
                StreamSupport.longStream(new LongDoubleSkipListKeySpliterator(iterator), false));
    }

    private static EnhancedDoubleStream valueStreamOf(PrimitiveIterator.OfDouble iterator) {
        return EnhancedDoubleStream.of(
                StreamSupport.doubleStream(new LongDoubleSkipListValueSpliterator(iterator), false));
    }

    /**
     * Fills {@code initial} with the keys the iterator shows and grows into a copy when it fills up. The result is
     * trimmed to the count when the walk grew past {@code initial} or {@code exact} says the length must be the count.
     */
    private static long[] collectKeys(PrimitiveIterator.OfLong iterator, long[] initial, boolean exact) {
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
     * Fills {@code initial} with the values the iterator shows and grows into a copy when it fills up. The result is
     * trimmed to the count when the walk grew past {@code initial} or {@code exact} says the length must be the count.
     */
    private static double[] collectValues(PrimitiveIterator.OfDouble iterator, double[] initial, boolean exact) {
        double[] result = initial;
        int count = 0;
        while (iterator.hasNext()) {
            if (count == result.length) {
                result = Arrays.copyOf(result, grownLength(count));
            }
            result[count] = iterator.nextDouble();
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

    // ---- the ends ----

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findFirstKey() {
        return optionalOf(firstNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findLastKey() {
        return optionalOf(lastNode());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long firstKeyOrDefault(long absentKey) {
        return keyOrDefault(firstNode(), absentKey);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long lastKeyOrDefault(long absentKey) {
        return keyOrDefault(lastNode(), absentKey);
    }

    // ---- neighbours ----

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findFloorKey(long key) {
        return optionalOf(floorNode(key, true));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findCeilingKey(long key) {
        return optionalOf(ceilingNode(key, true));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findLowerKey(long key) {
        return optionalOf(floorNode(key, false));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findHigherKey(long key) {
        return optionalOf(ceilingNode(key, false));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long floorKeyOrDefault(long key, long absentKey) {
        return keyOrDefault(floorNode(key, true), absentKey);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long ceilingKeyOrDefault(long key, long absentKey) {
        return keyOrDefault(ceilingNode(key, true), absentKey);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long lowerKeyOrDefault(long key, long absentKey) {
        return keyOrDefault(floorNode(key, false), absentKey);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long higherKeyOrDefault(long key, long absentKey) {
        return keyOrDefault(ceilingNode(key, false), absentKey);
    }

    private static OptionalLong optionalOf(@Nullable LongDoubleMapNode node) {
        if (node == null) {
            return OptionalLong.empty();
        }
        return OptionalLong.of(node.key);
    }

    private static long keyOrDefault(@Nullable LongDoubleMapNode node, long absentKey) {
        if (node == null) {
            return absentKey;
        }
        return node.key;
    }

    // ---- polls ----

    /**
     * {@inheritDoc} The mapping handed over was the first mapping of the map at some moment during the call, and no
     * other call is handed the same mapping. The mapping is removed first, and the consumer is called outside any
     * monitor.
     */
    @Override
    public boolean pollFirst(LongDoubleConsumer consumer) {
        Objects.requireNonNull(consumer, "consumer");
        return handOver(removeFirstNode(), consumer);
    }

    /**
     * {@inheritDoc} The mapping handed over was the last mapping of the map at some moment during the call, and no
     * other call is handed the same mapping. The mapping is removed first, and the consumer is called outside any
     * monitor.
     */
    @Override
    public boolean pollLast(LongDoubleConsumer consumer) {
        Objects.requireNonNull(consumer, "consumer");
        return handOver(removeLastNode(), consumer);
    }

    /**
     * Gives the consumer the key and the value of a node this thread deleted; the value is the last the mapping had,
     * because nothing is written to a node after its marker.
     */
    private static boolean handOver(@Nullable LongDoubleMapNode removed, LongDoubleConsumer consumer) {
        if (removed == null) {
            return false;
        }
        consumer.accept(removed.key, removed.value);
        return true;
    }

    // ---- ranges ----

    /**
     * {@inheritDoc} The action runs once per mapping seen, outside any monitor.
     */
    @Override
    public void forEach(long firstKey, long lastKey, LongDoubleConsumer action) {
        Objects.requireNonNull(action, "action");
        forEachIn(rangeWalker(firstKey, lastKey), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping seen, outside any monitor.
     */
    @Override
    public boolean forEachWhile(long firstKey, long lastKey, LongDoublePredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(rangeWalker(firstKey, lastKey), predicate);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long[] keysToArray(long firstKey, long lastKey) {
        return collectKeys(new LongDoubleSkipListKeyIterator(rangeWalker(firstKey, lastKey)), new long[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public EnhancedLongStream keyStream(long firstKey, long lastKey) {
        return keyStreamOf(new LongDoubleSkipListKeyIterator(rangeWalker(firstKey, lastKey)));
    }

    /**
     * {@inheritDoc} The mappings are removed one at a time, so the operation is not atomic as a whole.
     */
    @Override
    public boolean removeRange(long firstKey, long lastKey) {
        final LongDoubleSkipListWalker walker = rangeWalker(firstKey, lastKey);
        boolean changed = false;
        while (walker.hasNext()) {
            changed |= removeEntry(walker.nextNode().key);
        }
        return changed;
    }

    /**
     * Returns a walk over the mappings from the first key to the last key, both inclusive, positioned when this method
     * is called.
     */
    private LongDoubleSkipListWalker rangeWalker(long firstKey, long lastKey) {
        requireOrderedBounds(firstKey, lastKey);
        return new LongDoubleSkipListWalker(ceilingNode(firstKey, true), lastKey);
    }

    private static void requireOrderedBounds(long firstKey, long lastKey) {
        if (firstKey > lastKey) {
            throw new IllegalArgumentException("firstKey (" + firstKey + ") is greater than lastKey (" + lastKey + ")");
        }
    }

    // ---- descending ranges ----

    /**
     * {@inheritDoc} The action runs once per mapping seen, outside any monitor.
     */
    @Override
    public void forEachDescending(long firstKey, long lastKey, LongDoubleConsumer action) {
        Objects.requireNonNull(action, "action");
        final LongDoubleSkipListDescendingWalker walker = descendingWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            action.accept(node.key, node.value);
        }
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping seen, outside any monitor.
     */
    @Override
    public boolean forEachWhileDescending(long firstKey, long lastKey, LongDoublePredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        final LongDoubleSkipListDescendingWalker walker = descendingWalker(firstKey, lastKey);
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            if (!predicate.test(node.key, node.value)) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long[] keysToArrayDescending(long firstKey, long lastKey) {
        return collectKeys(descendingKeyIterator(firstKey, lastKey), new long[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public EnhancedLongStream keyStreamDescending(long firstKey, long lastKey) {
        return keyStreamOf(descendingKeyIterator(firstKey, lastKey));
    }

    /**
     * Returns a walk over the mappings from the last key down to the first key, both inclusive, positioned when this
     * method is called.
     */
    private LongDoubleSkipListDescendingWalker descendingWalker(long firstKey, long lastKey) {
        requireOrderedBounds(firstKey, lastKey);
        return new LongDoubleSkipListDescendingWalker(this, floorNode(lastKey, true), firstKey);
    }

    private PrimitiveIterator.OfLong descendingKeyIterator(long firstKey, long lastKey) {
        return new LongDoubleSkipListDescendingKeyIterator(descendingWalker(firstKey, lastKey));
    }

    // ---- Object methods ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int total = 0;
        final LongDoubleSkipListWalker walker = new LongDoubleSkipListWalker(firstNode());
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            total += Long.hashCode(node.key) ^ Double.hashCode(node.value);
        }
        return total;
    }

    /**
     * {@inheritDoc} The mappings are in ascending order of their keys.
     */
    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder();
        text.append('{');
        final LongDoubleSkipListWalker walker = new LongDoubleSkipListWalker(firstNode());
        while (walker.hasNext()) {
            final LongDoubleMapNode node = walker.nextNode();
            text.append(node.key).append('=').append(node.value);
            if (walker.hasNext()) {
                text.append(", ");
            }
        }
        return text.append('}').toString();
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
        return other instanceof LongDoubleMap that && holdsEveryMappingOf(this, that)
                && holdsEveryMappingOf(that, this);
    }

    /**
     * Returns whether every mapping of {@code contained} is in {@code holder} with the same value.
     */
    private static boolean holdsEveryMappingOf(LongDoubleMap holder, LongDoubleMap contained) {
        return contained.forEachWhile((key, value) ->
                holder.containsKey(key) && sameValue(holder.getOrDefault(key, value), value));
    }

    /**
     * Replaces this map in a stream by a proxy that writes its mappings in ascending order of the keys and builds a
     * new map from them when it is read.
     */
    private Object writeReplace() {
        return new LongDoubleConcurrentSkipListMapSerialForm(this);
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
