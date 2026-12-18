// Generated; do not edit by hand.

package org.j4work.collections.chm.primitive.map;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.function.IntObjectConsumer;
import org.j4work.function.IntObjectPredicate;
import org.j4work.function.IntObjectToObjectFunction;
import java.util.Iterator;
import java.util.Map;
import java.util.PrimitiveIterator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import org.j4work.collections.primitive.map.ConcurrentIntObjectMap;
import org.j4work.collections.primitive.map.IntObjectMap;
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
 * A concurrent hash map from {@code int} keys to object values, on the shared core: the layer is a
 * {@code IntObjectNode} and the bucket walks that compare keys with {@code ==}. Everything else (table, counting,
 * resize) is the core's.
 *
 * <p>This map implements {@code ConcurrentIntObjectMap}, which states what it guarantees to several threads. It does
 * not implement {@code java.util.Map} and has no boxed overload: a primitive collection that did would autobox
 * silently, so a primitive collection has its own interface with primitive signatures. The one boxing point
 * left is the control-head {@code HashNode.find(int, Object)}, taken while a bucket is moving.
 *
 * <p>The hash of a key is {@code Integer.hashCode(key)} spread like the boxed map's, so a differential test against a
 * {@code ViewlessConcurrentHashMap<Integer, V>} sees the same bucket for the same key. The policy's
 * initial table length, growth load factor and shrink on clear apply to this map; its treeify threshold does not,
 * as this map never makes a tree.
 *
 * <p>Treeification does not happen in this map: it records a size change itself and never calls the core's
 * {@code finishInsertion}, so a bucket stays a chain whatever its length.
 * An {@code int} key aliases another only through the table size, which a resize removes, so a long chain is not a
 * collision attack and needs no tree.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> lock-free; one cast to {@code IntObjectNode} per node visited.</li>
 *   <li><b>Write path:</b> a bucket lock on the first node, as in the generic map.</li>
 *   <li><b>Memory:</b> one {@code IntObjectNode} per entry, no boxed key.</li>
 *   <li><b>Ordering, iteration consistency:</b> no iteration order is promised; iterators are weakly consistent.</li>
 *   <li><b>size():</b> the core's striped count.</li>
 *   <li><b>Resize behaviour:</b> the core's cooperative transfer.</li>
 * </ul>
 *
 * <p>Serial form: the table policy (a {@code TablePolicy}), the number of entries as a {@code long}, then each entry
 * as a {@code true}, the key and the value, then a {@code false}, written through its serial form; a map that is
 * deserialized has the policy it was written with.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise. This class is serialized through a proxy
 * that brings back this class, and the proxy is not inherited: a subclass that is to be serializable declares its
 * own serial form, otherwise writing it throws {@code NotSerializableException}.
 *
 * @param <V> the value type; values are never null
 */
public class IntObjectConcurrentHashMap<V> extends AbstractIntObjectConcurrentHashMap<V>
        implements ConcurrentIntObjectMap<V>, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty map with the default initial capacity.
     */
    public IntObjectConcurrentHashMap() {
        super();
    }

    /**
     * Creates an empty map that can take about {@code initialCapacity} entries without resizing.
     */
    public IntObjectConcurrentHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates an empty map with the initial table length of the given table policy.
     */
    public IntObjectConcurrentHashMap(TablePolicy policy) {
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
    public IntObjectConcurrentHashMap(int initialCapacity, TablePolicy policy) {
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
    public IntObjectConcurrentHashMap(IntObjectMap<? extends V> source) {
        super(sizeOf(source));
        source.forEach((key, value) -> putEntry(key, value, false));
    }

    private static int sizeOf(IntObjectMap<?> source) {
        return Objects.requireNonNull(source, "source").size();
    }

    /**
     * Creates a map with the mapping of each key to the value at the same index, in index order, and the default table
     * policy, sized for the length of the arrays; a key that occurs twice ends with the later value. The arrays are
     * read once, front to back. A null value ends the construction by the exception, after the entries before it.
     * Each mapping is entered through the protected {@code putEntry}, which a subclass can override; such an override
     * runs before the fields of the subclass are initialised.
     *
     * @param keys the keys
     * @param values the values, one per key
     * @throws NullPointerException if an array is null or {@code values} holds a null
     * @throws IllegalArgumentException if the arrays differ in length
     */
    public IntObjectConcurrentHashMap(int[] keys, V[] values) {
        super(lengthOf(keys, values));
        for (int index = 0; index < keys.length; index++) {
            putEntry(keys[index], valueAt(values, index, keys[index]), false);
        }
    }

    /**
     * Creates a map with the mappings of the given map, unboxing each key, and the default table policy, sized for its
     * {@code size()}. The map is read once through its entry set; if it changes meanwhile, the new map is weakly
     * consistent with it. The mappings are entered as they are met, so a null key or value ends the construction by
     * the exception.
     * Each mapping is entered through the protected {@code putEntry}, which a subclass can override; such an override
     * runs before the fields of the subclass are initialised.
     *
     * @param source the map whose mappings are entered
     * @throws NullPointerException if the map is null or holds a null key or a null value
     */
    public IntObjectConcurrentHashMap(Map<? extends Integer, ? extends V> source) {
        super(sizeOf(source));
        for (final Map.Entry<? extends Integer, ? extends V> entry : source.entrySet()) {
            putEntry(keyOf(entry), valueOf(entry), false);
        }
    }

    private static int sizeOf(Map<?, ?> source) {
        return Objects.requireNonNull(source, "source").size();
    }

    private static int lengthOf(int[] keys, Object[] values) {
        Objects.requireNonNull(keys, "keys");
        Objects.requireNonNull(values, "values");
        if (keys.length != values.length) {
            throw new IllegalArgumentException(
                    "keys and values differ in length: keys has " + keys.length + ", values has " + values.length);
        }
        return keys.length;
    }

    private static int keyOf(Map.Entry<? extends Integer, ?> entry) {
        final Integer key = entry.getKey();
        if (key == null) {
            throw new NullPointerException("source holds a null key");
        }
        return key;
    }

    private static <T> T valueAt(T[] values, int index, int key) {
        final T value = values[index];
        if (value == null) {
            throw new NullPointerException("values[" + index + "] is null, the value of key " + key);
        }
        return value;
    }

    private static <T> T valueOf(Map.Entry<? extends Integer, ? extends T> entry) {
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
    public V get(int key) {
        return findEntryValue(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public V getOrDefault(int key, @Nullable V defaultValue) {
        return findEntryValue(key, defaultValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsKey(int key) {
        return containsEntry(key);
    }

    /**
     * {@inheritDoc}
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
    public V put(int key, V value) {
        return putEntry(key, value, false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public V putIfAbsent(int key, V value) {
        return putEntry(key, value, true);
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(IntObjectMap<? extends V> source) {
        Objects.requireNonNull(source, "source");
        source.forEach((key, value) -> put(key, value));
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(int[] keys, V[] values) {
        final int length = lengthOf(keys, values);
        tryPresize(length);
        for (int index = 0; index < length; index++) {
            put(keys[index], valueAt(values, index, keys[index]));
        }
    }

    /**
     * {@inheritDoc} Each mapping is one {@code put}, so a reader of this map sees the mappings arrive one by one.
     */
    @Override
    public void putAll(Map<? extends Integer, ? extends V> source) {
        Objects.requireNonNull(source, "source");
        tryPresize(source.size());
        for (final Map.Entry<? extends Integer, ? extends V> entry : source.entrySet()) {
            put(keyOf(entry), valueOf(entry));
        }
    }

    // ---- removal and replacement ----

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public V remove(int key) {
        return removeEntry(key);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean remove(int key, Object value) {
        return removeEntry(key, value) != null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public V replace(int key, V value) {
        return replaceEntry(key, value);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean replace(int key, V oldValue, V newValue) {
        return replaceEntry(key, oldValue, newValue) != null;
    }

    // ---- compute family ----

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Override
    @Nullable
    public V computeIfAbsent(int key, IntFunction<? extends V> mappingFunction) {
        return computeEntryIfAbsent(key, mappingFunction);
    }

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Override
    @Nullable
    public V computeIfPresent(
            int key, IntObjectToObjectFunction<? super V, ? extends @Nullable V> remappingFunction) {
        return computeEntryIfPresent(key, remappingFunction);
    }

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     *
     * @throws IllegalStateException if the function updates this map in a way that could never complete
     */
    @Override
    @Nullable
    public V compute(
            int key, IntObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        return computeEntry(key, remappingFunction);
    }

    /**
     * {@inheritDoc} The function runs once, under the bucket lock, so it must be short and must not update this map.
     */
    @Override
    @Nullable
    public V merge(int key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        return mergeEntry(key, value, remappingFunction);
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
    public int[] keysToArray() {
        int[] result = new int[size()];
        int count = 0;
        final PrimitiveIterator.OfInt iterator = newKeyIterator();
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
     * {@inheritDoc} The array is as long as the number of values the walk found, which is the size at some point
     * during the call if other threads update the map and the given array is too short.
     */
    @Override
    public V[] valuesToArray(V[] into) {
        Objects.requireNonNull(into, "into");
        final Iterator<V> iterator = newValueIterator();
        return CollectionOps.toArray(() -> iterator, size(), into);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void forEach(IntObjectConsumer<? super V> action) {
        forEachEntry(action);
    }

    /**
     * {@inheritDoc} The predicate runs outside any bucket lock, once per entry seen.
     */
    @Override
    public boolean forEachWhile(IntObjectPredicate<? super V> predicate) {
        return forEachEntryWhile(predicate);
    }

    /**
     * {@inheritDoc} The predicate runs outside any bucket lock, once per entry seen, and the entry is removed through
     * the conditional {@link #remove(int, Object)}, so an entry another thread changed in the meantime stays.
     */
    @Override
    public boolean removeIf(IntObjectPredicate<? super V> filter) {
        return removeEntriesIf(filter);
    }

    /**
     * {@inheritDoc} The function runs outside any bucket lock, once per entry seen; the new value is entered through
     * the conditional {@link #replace(int, Object, Object)}, and if another thread changed the value meanwhile the
     * function is applied again to the fresh value, as the JDK's {@code replaceAll} does, so it may run more than once
     * for a contended key.
     */
    @Override
    public void replaceAll(IntObjectToObjectFunction<? super V, ? extends V> function) {
        replaceAllEntries(function);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PrimitiveIterator.OfInt keyIterator() {
        return newKeyIterator();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Iterator<V> valueIterator() {
        return newValueIterator();
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is weakly consistent and never throws {@code ConcurrentModificationException}: it reflects the map
     * at some point at or after the call. {@code parallel()} splits it by ranges of the table.
     */
    @Override
    public EnhancedIntStream keyStream() {
        return EnhancedIntStream.of(StreamSupport.intStream(newKeySpliterator(), false));
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is weakly consistent and never throws {@code ConcurrentModificationException}: it reflects the map
     * at some point at or after the call. {@code parallel()} splits it by ranges of the table.
     */
    @Override
    public Stream<V> valueStream() {
        return StreamSupport.stream(newValueSpliterator(), false);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The stream is weakly consistent and never throws {@code ConcurrentModificationException}: it reflects the map
     * at some point at or after the call. {@code parallel()} splits it by ranges of the table.
     */
    @Override
    public <T> Stream<T> stream(IntObjectToObjectFunction<? super V, ? extends T> mapper) {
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
        return other instanceof IntObjectMap<?> that && holdsEveryMappingOf(this, that)
                && holdsEveryMappingOf(that, this);
    }

    /**
     * Returns whether every mapping of {@code contained} is in {@code holder} with an equal value.
     */
    private static boolean holdsEveryMappingOf(IntObjectMap<?> holder, IntObjectMap<?> contained) {
        return contained.forEachWhile((key, value) -> value.equals(holder.get(key)));
    }

    // ---- serialization ----

    /**
     * Replaces this map in a stream by a proxy that writes its table policy and then its entries. The policy is a
     * final field that a constructor sets, so the map itself could not read it back; the proxy builds the map with it.
     */
    private Object writeReplace() {
        return new IntObjectConcurrentHashMapSerialForm<>(this);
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
