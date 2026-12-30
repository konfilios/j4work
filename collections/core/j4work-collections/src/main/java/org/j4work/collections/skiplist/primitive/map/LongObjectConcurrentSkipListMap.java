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
import java.util.Iterator;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.function.BiFunction;
import java.util.function.LongFunction;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.j4work.function.LongObjectConsumer;
import org.j4work.function.LongObjectPredicate;
import org.j4work.function.LongObjectToObjectFunction;
import org.j4work.collections.primitive.map.LongObjectMap;
import org.j4work.collections.primitive.stream.EnhancedLongStream;
import org.j4work.collections.primitive.map.ConcurrentSortedLongObjectMap;
import org.jspecify.annotations.Nullable;

/**
 * A concurrent sorted map from {@code long} keys to object values, a skip list: the key and the value are fields of
 * the nodes of one sorted linked list, with towers of index nodes above it that a search descends, and no key is
 * boxed. The algorithm is that of the JDK's {@code ConcurrentSkipListMap}: the value of a node is volatile, every
 * write of it is a compare-and-set from the value just read, and a mapping is deleted by setting its value to null,
 * after which the node is marked and unlinked, so no monitor is taken anywhere. The index is half as dense as the
 * JDK's.
 *
 * <p>This map implements {@code ConcurrentSortedLongObjectMap}, which states what it guarantees to several threads.
 * It does not implement {@code java.util.Map} and has no boxed overload of the key. {@code range}, {@code rangeFrom}
 * and {@code rangeUpTo} return live views of the mappings between two keys.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free; logarithmic in the number of mappings, and writes nothing but the unlinking of
 *       deleted indexes.</li>
 *   <li><b>Write path:</b> lock-free; a new key is one compare-and-set on the base list and, for one key in eight, a
 *       tower of index nodes; replacing a value, a compute and a removal are one compare-and-set of the value, with a
 *       retry when another thread wrote it first; logarithmic.</li>
 *   <li><b>Memory:</b> one node per mapping and, on average, a quarter of an index node, with no boxed key; the
 *       values are the caller's own objects.</li>
 *   <li><b>Ordering, iteration consistency:</b> ascending; iterators and traversals are weakly consistent.</li>
 *   <li><b>size():</b> a counter that is an estimate while other threads update the map.</li>
 *   <li><b>Resize behaviour:</b> none; the list grows by one node at a time.</li>
 * </ul>
 *
 * <p><b>The value surface.</b> A value is never null: a null value or a null function is refused with a
 * {@code NullPointerException} before anything changes, so a null result of {@code get}, {@code put}, {@code remove}
 * and {@code replace} means that the key had no mapping.
 *
 * <p><b>Concurrency contract.</b> Every method is atomic per key. {@code compute}, {@code computeIfPresent} and
 * {@code merge} may call their function more than once: when another thread writes the value of the key between the
 * read and the compare-and-set, the function is called again on the value that is there, so it must be free of side
 * effects and must not touch this map. {@code computeIfAbsent} calls its function at most once, and if another thread
 * entered the key meanwhile, that thread's value is returned and the computed one is dropped. A function that returns
 * null removes the mapping (or, for {@code computeIfAbsent}, enters nothing). {@code pollFirst} and {@code pollLast}
 * remove the mapping before the consumer sees it. {@code forEach}, {@code forEachWhile}, {@code removeIf} and
 * {@code replaceAll} are traversals: their callback runs once per mapping seen. The bulk operations and the range
 * operations are not atomic as a whole.
 *
 * <p><b>Value equality</b> everywhere (the matching remove and replace, {@code containsValue}, {@code equals}) is
 * {@code equals} of the value; {@code hashCode} is the sum of the key's hash code xor the value's hash code, as for a
 * {@code java.util.Map}.
 *
 * <p>Serial form: each mapping as a {@code true}, the key and the value written as an object, in ascending order of
 * the keys, then a {@code false}, written through its serial form; there is no count and no policy. A value that is
 * not serializable fails the write with a {@code NotSerializableException}. A stream whose keys do not ascend
 * strictly is refused when it is read, because the form promises the order.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. This class is serialized through a proxy
 * that brings back this class, and the proxy is not inherited: a subclass that is to be serializable declares its own
 * serial form, otherwise writing it throws {@code NotSerializableException}. The constructors enter their mappings
 * through the protected {@code putEntry}, which a subclass can override; such an override runs before the fields of
 * the subclass are initialised.
 *
 * @param <V> the value type; values are never null
 */
public class LongObjectConcurrentSkipListMap<V> extends AbstractLongObjectConcurrentSkipListMap<V>
        implements ConcurrentSortedLongObjectMap<V>, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The least length a result array grows to.
     */
    private static final int MINIMUM_GROWTH = 8;

    /**
     * Creates an empty map.
     */
    public LongObjectConcurrentSkipListMap() {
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
    public LongObjectConcurrentSkipListMap(LongObjectMap<? extends V> source) {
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
     * @throws NullPointerException if an array is null or a value is null
     * @throws IllegalArgumentException if the arrays differ in length
     */
    public LongObjectConcurrentSkipListMap(long[] keys, V[] values) {
        super();
        final int length = lengthOf(keys, values);
        for (int index = 0; index < length; index++) {
            putEntry(keys[index], valueAt(values, index, keys[index]), false);
        }
    }

    /**
     * Creates a map with the mappings of the given map, unboxing each key. The map is read once through its entry
     * set; if it changes meanwhile, the new map is weakly consistent with it. The mappings are entered as they are
     * met, so a null key or value ends the construction by the exception.
     * Each mapping is entered through the protected {@code putEntry}, which a subclass can override; such an
     * override runs before the fields of the subclass are initialised.
     *
     * @param source the map whose mappings are entered
     * @throws NullPointerException if the map is null or holds a null key or a null value
     */
    public LongObjectConcurrentSkipListMap(Map<? extends Long, ? extends V> source) {
        super();
        for (final Map.Entry<? extends Long, ? extends V> entry : Objects.requireNonNull(source, "source")
                .entrySet()) {
            putEntry(keyOf(entry), valueOf(entry), false);
        }
    }

    /**
     * Returns the common length of the two arrays, which must be there and of one length.
     */
    static int lengthOf(long[] keys, Object[] values) {
        Objects.requireNonNull(keys, "keys");
        Objects.requireNonNull(values, "values");
        if (keys.length != values.length) {
            throw new IllegalArgumentException(
                    "keys and values differ in length: keys has " + keys.length + ", values has " + values.length);
        }
        return keys.length;
    }

    /**
     * Returns the key of the entry, which must not be null.
     */
    static long keyOf(Map.Entry<? extends Long, ?> entry) {
        final Long key = entry.getKey();
        if (key == null) {
            throw new NullPointerException("source holds a null key");
        }
        return key;
    }

    /**
     * Returns the value at the index, which must not be null.
     */
    static <T> T valueAt(T[] values, int index, long key) {
        final T value = values[index];
        if (value == null) {
            throw new NullPointerException("values[" + index + "] is null, the value of key " + key);
        }
        return value;
    }

    /**
     * Returns the value of the entry, which must not be null.
     */
    static <T> T valueOf(Map.Entry<? extends Long, ? extends T> entry) {
        final T value = entry.getValue();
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
    @Nullable
    public V get(long key) {
        return findEntryValue(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public V getOrDefault(long key, @Nullable V defaultValue) {
        return findEntryValue(key, defaultValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsKey(long key) {
        return containsEntry(key);
    }

    /**
     * {@inheritDoc} The walk is of the whole map, so the cost is linear.
     */
    @Override
    public boolean containsValue(Object value) {
        return containsEntryValue(value);
    }

    // ---- insertion ----

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public V put(long key, V value) {
        return putEntry(key, value, false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public V putIfAbsent(long key, V value) {
        return putEntry(key, value, true);
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(LongObjectMap<? extends V> source) {
        Objects.requireNonNull(source, "source");
        source.forEach((key, value) -> put(key, value));
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(long[] keys, V[] values) {
        final int length = lengthOf(keys, values);
        for (int index = 0; index < length; index++) {
            put(keys[index], valueAt(values, index, keys[index]));
        }
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(Map<? extends Long, ? extends V> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Long, ? extends V> entry : source.entrySet()) {
            put(keyOf(entry), valueOf(entry));
        }
    }

    // ---- removal and replacement ----

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public V remove(long key) {
        return removeEntry(key);
    }

    /**
     * {@inheritDoc} The value is compared with {@code equals}.
     */
    @Override
    public boolean remove(long key, Object value) {
        return removeEntry(key, value) != null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public V replace(long key, V value) {
        return replaceEntry(key, value);
    }

    /**
     * {@inheritDoc} The old value is compared with {@code equals}.
     */
    @Override
    public boolean replace(long key, V oldValue, V newValue) {
        return replaceEntry(key, oldValue, newValue) != null;
    }

    // ---- compute family ----

    /**
     * {@inheritDoc} The function runs at most once, so it may run for a key that another thread enters at the same
     * moment; then its result is dropped and that thread's value is returned.
     */
    @Override
    @Nullable
    public V computeIfAbsent(long key, LongFunction<? extends V> mappingFunction) {
        return computeEntryIfAbsent(key, mappingFunction);
    }

    /**
     * {@inheritDoc} The function may be called again when another thread writes the value of the key between the read
     * and the write, so it must be free of side effects and must not update this map.
     */
    @Override
    @Nullable
    public V computeIfPresent(
            long key, LongObjectToObjectFunction<? super V, ? extends @Nullable V> remappingFunction) {
        return computeEntryIfPresent(key, remappingFunction);
    }

    /**
     * {@inheritDoc} The function may be called again when another thread writes the value of the key between the read
     * and the write, so it must be free of side effects and must not update this map.
     */
    @Override
    @Nullable
    public V compute(
            long key, LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        return computeEntry(key, remappingFunction);
    }

    /**
     * {@inheritDoc} The function may be called again when another thread writes the value of the key between the read
     * and the write, so it must be free of side effects and must not update this map.
     */
    @Override
    @Nullable
    public V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        return mergeEntry(key, value, remappingFunction);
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
        return hasNoEntries();
    }

    /**
     * {@inheritDoc} The mappings are removed one at a time, from the least, so a mapping another thread adds
     * meanwhile may remain.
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
        return collectKeys(keyIterator(), new long[size()], true);
    }

    /**
     * {@inheritDoc} The values come from one weakly consistent walk, in ascending order of their keys. The walk is
     * collected first, so the given array is written only when all the values the walk met fit in it; the array is
     * as long as the number of values the walk found, which is the size at some point during the call if other
     * threads update the map and the given array is too short.
     */
    @Override
    public V[] valuesToArray(V[] into) {
        Objects.requireNonNull(into, "into");
        return copyInto(collectValues(valueIterator(), into, size()), into);
    }

    /**
     * Returns the collected values in the given array when they fit in it, followed by a null when there is room for
     * one, and otherwise the array they were collected in.
     */
    static <V> V[] copyInto(V[] met, V[] into) {
        if (met.length > into.length) {
            return met;
        }
        System.arraycopy(met, 0, into, 0, met.length);
        if (met.length < into.length) {
            // Collection.toArray specifies a null after the last element when the caller's array is longer; viewed as
            // an array of nullable elements, the array can say so
            @Nullable final Object[] terminated = into;
            terminated[met.length] = null;
        }
        return into;
    }

    /**
     * Returns the values the iterator shows in a new array exactly as long as their number, of the same component type
     * as the model array. The walk may meet more values than {@code initialLength} promised under concurrent updates,
     * so the buffer grows, and the caller's array is only the model of its type here.
     */
    static <V> V[] collectValues(Iterator<V> iterator, V[] model, int initialLength) {
        V[] buffer = Arrays.copyOf(model, initialLength);
        int count = 0;
        while (iterator.hasNext()) {
            if (count == buffer.length) {
                buffer = Arrays.copyOf(buffer, grownLength(count));
            }
            buffer[count] = iterator.next();
            count++;
        }
        return Arrays.copyOf(buffer, count);
    }

    /**
     * {@inheritDoc} The action runs once per mapping seen, in ascending key order.
     */
    @Override
    public void forEach(LongObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        forEachIn(newWalker(Long.MIN_VALUE, Long.MAX_VALUE), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping seen, in ascending key order.
     */
    @Override
    public boolean forEachWhile(LongObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(newWalker(Long.MIN_VALUE, Long.MAX_VALUE), predicate);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping seen, and the mapping is removed through the conditional
     * {@link #remove(long, Object)}, so a mapping another thread changed in the meantime stays.
     */
    @Override
    public boolean removeIf(LongObjectPredicate<? super V> filter) {
        Objects.requireNonNull(filter, "filter");
        return removeMatching(this, newWalker(Long.MIN_VALUE, Long.MAX_VALUE), filter);
    }

    /**
     * Removes from the list the mappings of the walk that the filter accepts, each only while it still holds the value
     * the filter saw; returns whether it removed any.
     */
    static <V> boolean removeMatching(AbstractLongObjectConcurrentSkipListMap<V> list,
            LongObjectSkipListWalker<V> walker, LongObjectPredicate<? super V> filter) {
        boolean changed = false;
        while (walker.hasNext()) {
            final long key = walker.nextNode().key;
            final V value = walker.takenValue();
            if (filter.test(key, value)) {
                changed |= list.removeEntry(key, value) != null;
            }
        }
        return changed;
    }

    /**
     * {@inheritDoc} The function may be called again for a mapping whose value another thread wrote meanwhile, so it
     * must be free of side effects and must not update this map; a mapping that another thread deleted first is
     * skipped.
     */
    @Override
    public void replaceAll(LongObjectToObjectFunction<? super V, ? extends V> function) {
        Objects.requireNonNull(function, "function");
        replaceValues(this, newWalker(Long.MIN_VALUE, Long.MAX_VALUE), function);
    }

    /**
     * Replaces the value of each mapping of the walk by the result of the function.
     */
    static <V> void replaceValues(AbstractLongObjectConcurrentSkipListMap<V> list, LongObjectSkipListWalker<V> walker,
            LongObjectToObjectFunction<? super V, ? extends V> function) {
        while (walker.hasNext()) {
            list.replaceValueOf(walker.nextNode(), function);
        }
    }

    // ---- iterators and streams ----

    /**
     * {@inheritDoc} The iterator is ascending and weakly consistent.
     */
    @Override
    public PrimitiveIterator.OfLong keyIterator() {
        return newKeyIterator(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    /**
     * {@inheritDoc} The values are in the ascending order of their keys; the iterator is weakly consistent.
     */
    @Override
    public Iterator<V> valueIterator() {
        return newValueIterator(Long.MIN_VALUE, Long.MAX_VALUE);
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
        return keyStreamOf(newKeySpliterator(Long.MIN_VALUE, Long.MAX_VALUE));
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is in the ascending order of the keys, weakly consistent and never throws
     * {@code ConcurrentModificationException}: it reflects the map at some point at or after the call.
     * {@code parallel()} splits it into batches of the values ahead, in order.
     */
    @Override
    public Stream<V> valueStream() {
        return StreamSupport.stream(newValueSpliterator(Long.MIN_VALUE, Long.MAX_VALUE), false);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is in the ascending order of the keys, weakly consistent and never throws
     * {@code ConcurrentModificationException}: it reflects the map at some point at or after the call.
     */
    @Override
    public <T> Stream<T> stream(LongObjectToObjectFunction<? super V, ? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return StreamSupport.stream(newMappedSpliterator(Long.MIN_VALUE, Long.MAX_VALUE, mapper), false);
    }

    /**
     * Runs the action on each mapping of the walk.
     */
    static <V> void forEachIn(
            LongObjectSkipListWalker<V> walker, LongObjectConsumer<? super V> action) {
        while (walker.hasNext()) {
            final long key = walker.nextNode().key;
            action.accept(key, walker.takenValue());
        }
    }

    /**
     * Runs the predicate on the mappings of the walk until it answers false; returns whether it never did.
     */
    static <V> boolean testWhile(
            LongObjectSkipListWalker<V> walker, LongObjectPredicate<? super V> predicate) {
        while (walker.hasNext()) {
            final long key = walker.nextNode().key;
            if (!predicate.test(key, walker.takenValue())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Wraps the spliterator of keys as a stream.
     */
    static EnhancedLongStream keyStreamOf(Spliterator.OfLong spliterator) {
        return EnhancedLongStream.of(StreamSupport.longStream(spliterator, false));
    }

    /**
     * Fills {@code initial} with the keys the iterator shows and grows into a copy when it fills up. The result is
     * trimmed to the count when the walk grew past {@code initial} or {@code exact} says the length must be the count.
     */
    static long[] collectKeys(PrimitiveIterator.OfLong iterator, long[] initial, boolean exact) {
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
        return findFirstEntryKey();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findLastKey() {
        return findLastEntryKey();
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
        return findFloorEntryKey(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findCeilingKey(long key) {
        return findCeilingEntryKey(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findLowerKey(long key) {
        return findLowerEntryKey(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public OptionalLong findHigherKey(long key) {
        return findHigherEntryKey(key);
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

    /**
     * Returns the key of the node, or {@code absentKey} for no node.
     */
    static <V> long keyOrDefault(@Nullable LongObjectMapNode<V> node, long absentKey) {
        if (node == null) {
            return absentKey;
        }
        return node.key;
    }

    // ---- polls ----

    /**
     * {@inheritDoc} The mapping handed over was the first mapping of the map at some moment during the call, and no
     * other call is handed the same mapping. The mapping is removed first, and the consumer is called after it.
     */
    @Override
    public boolean pollFirst(LongObjectConsumer<? super V> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        return removeFirstEntry(consumer);
    }

    /**
     * {@inheritDoc} The mapping handed over was the last mapping of the map at some moment during the call, and no
     * other call is handed the same mapping. The mapping is removed first, and the consumer is called after it.
     */
    @Override
    public boolean pollLast(LongObjectConsumer<? super V> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        return removeLastEntry(consumer);
    }

    // ---- ranges ----

    /**
     * {@inheritDoc} The action runs once per mapping seen.
     */
    @Override
    public void forEach(long firstKey, long lastKey, LongObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        forEachIn(newWalker(firstKey, lastKey), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping seen.
     */
    @Override
    public boolean forEachWhile(long firstKey, long lastKey, LongObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(newWalker(firstKey, lastKey), predicate);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long[] keysToArray(long firstKey, long lastKey) {
        return collectKeys(newKeyIterator(firstKey, lastKey), new long[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public EnhancedLongStream keyStream(long firstKey, long lastKey) {
        return keyStreamOf(newKeySpliterator(firstKey, lastKey));
    }

    /**
     * {@inheritDoc} The mappings are removed one at a time, so the operation is not atomic as a whole.
     */
    @Override
    public boolean removeRange(long firstKey, long lastKey) {
        return removeEntryRange(firstKey, lastKey);
    }

    // ---- descending ranges ----

    /**
     * {@inheritDoc} The action runs once per mapping seen.
     */
    @Override
    public void forEachDescending(long firstKey, long lastKey, LongObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        forEachIn(newDescendingWalker(firstKey, lastKey), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping seen.
     */
    @Override
    public boolean forEachWhileDescending(
            long firstKey, long lastKey, LongObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return testWhile(newDescendingWalker(firstKey, lastKey), predicate);
    }

    /**
     * Runs the action on each mapping of the descending walk.
     */
    static <V> void forEachIn(
            LongObjectSkipListDescendingWalker<V> walker, LongObjectConsumer<? super V> action) {
        while (walker.hasNext()) {
            final long key = walker.nextNode().key;
            action.accept(key, walker.takenValue());
        }
    }

    /**
     * Runs the predicate on the mappings of the descending walk until it answers false; returns whether it never did.
     */
    static <V> boolean testWhile(
            LongObjectSkipListDescendingWalker<V> walker, LongObjectPredicate<? super V> predicate) {
        while (walker.hasNext()) {
            final long key = walker.nextNode().key;
            if (!predicate.test(key, walker.takenValue())) {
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
        return collectKeys(newDescendingKeyIterator(firstKey, lastKey), new long[0], true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public EnhancedLongStream keyStreamDescending(long firstKey, long lastKey) {
        return keyStreamOf(new LongObjectSkipListKeySpliterator(newDescendingKeyIterator(firstKey, lastKey)));
    }

    // ---- views ----

    /**
     * {@inheritDoc}
     */
    @Override
    public ConcurrentSortedLongObjectMap<V> range(long firstKey, long lastKey) {
        requireOrderedBounds(firstKey, lastKey);
        return new LongObjectSkipListMapView<>(this, firstKey, lastKey);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ConcurrentSortedLongObjectMap<V> rangeFrom(long firstKey) {
        return new LongObjectSkipListMapView<>(this, firstKey, Long.MAX_VALUE);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ConcurrentSortedLongObjectMap<V> rangeUpTo(long lastKey) {
        return new LongObjectSkipListMapView<>(this, Long.MIN_VALUE, lastKey);
    }

    // ---- Object methods ----

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return entriesHashCode(Long.MIN_VALUE, Long.MAX_VALUE);
    }

    /**
     * {@inheritDoc} The mappings are in ascending order of their keys.
     */
    @Override
    public String toString() {
        return entriesToString(Long.MIN_VALUE, Long.MAX_VALUE);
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
        return other instanceof LongObjectMap<?> that && hasSameEntriesAs(Long.MIN_VALUE, Long.MAX_VALUE, that);
    }

    /**
     * Replaces this map in a stream by a proxy that writes its mappings in ascending order of the keys and builds a
     * new map from them when it is read.
     */
    private Object writeReplace() {
        return new LongObjectConcurrentSkipListMapSerialForm<>(this);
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
