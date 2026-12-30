// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.Map;
import java.util.Objects;
import java.util.Iterator;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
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
 * A view of the mappings of a skip list map from a first key to a last key, both inclusive. It holds the list and the
 * two bounds and copies nothing: every operation works on the mappings of the list whose key lies within the bounds at
 * the moment it is called, and a change made through the view or through the list is seen by both. A key outside the
 * bounds has no mapping in the view, and an operation that could insert one throws an
 * {@code IllegalArgumentException}. A view whose first bound is greater than its last is empty and stays empty.
 *
 * <p><b>Concurrency.</b> A view guarantees what its map guarantees. The operations on one key are those of the map,
 * atomic per key. {@code pollFirst} and {@code pollLast} remove the mapping they hand over, and it was the first or the
 * last of the view at some moment during the call. The bulk operations, the range operations, {@code size()} and the
 * traversals are not atomic as a whole: they are weakly consistent.
 *
 * <p>A view is not serializable.
 *
 * @param <V> the value type; values are never null
 */
class LongObjectSkipListMapView<V> implements ConcurrentSortedLongObjectMap<V> {

    private final AbstractLongObjectConcurrentSkipListMap<V> list;

    private final long firstKey;

    private final long lastKey;

    /**
     * Creates the view of the mappings of the list between the bounds; a first bound greater than the last gives an
     * empty view.
     */
    LongObjectSkipListMapView(AbstractLongObjectConcurrentSkipListMap<V> list, long firstKey, long lastKey) {
        this.list = list;
        this.firstKey = firstKey;
        this.lastKey = lastKey;
    }

    // ---- lookups ----

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it.
     */
    @Override
    @Nullable
    public V get(long key) {
        if (!covers(key)) {
            return null;
        }
        return list.findEntryValue(key);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it.
     */
    @Override
    @Nullable
    public V getOrDefault(long key, @Nullable V defaultValue) {
        if (!covers(key)) {
            return defaultValue;
        }
        return list.findEntryValue(key, defaultValue);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it.
     */
    @Override
    public boolean containsKey(long key) {
        return covers(key) && list.containsEntry(key);
    }

    /**
     * {@inheritDoc} The walk is of this view, so the cost is linear in the number of its mappings.
     */
    @Override
    public boolean containsValue(Object value) {
        Objects.requireNonNull(value, "value");
        if (isEmptyRange()) {
            return false;
        }
        return list.containsEntryValue(firstKey, lastKey, value);
    }

    // ---- insertion ----

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    @Nullable
    public V put(long key, V value) {
        Objects.requireNonNull(value, "value");
        requireCovered(key);
        return list.putEntry(key, value, false);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    @Nullable
    public V putIfAbsent(long key, V value) {
        Objects.requireNonNull(value, "value");
        requireCovered(key);
        return list.putEntry(key, value, true);
    }

    /**
     * {@inheritDoc} The puts are single-mapping operations. A key outside the bounds of this view ends the call with
     * an {@code IllegalArgumentException}; the mappings before it have been put.
     */
    @Override
    public void putAll(LongObjectMap<? extends V> source) {
        Objects.requireNonNull(source, "source");
        source.forEach((key, value) -> put(key, value));
    }

    /**
     * {@inheritDoc} The puts are single-mapping operations. A key outside the bounds of this view ends the call with
     * an {@code IllegalArgumentException}; the mappings before it have been put.
     */
    @Override
    public void putAll(long[] keys, V[] values) {
        final int length = LongObjectConcurrentSkipListMap.lengthOf(keys, values);
        for (int index = 0; index < length; index++) {
            put(keys[index], LongObjectConcurrentSkipListMap.valueAt(values, index, keys[index]));
        }
    }

    /**
     * {@inheritDoc} The puts are single-mapping operations. A key outside the bounds of this view ends the call with
     * an {@code IllegalArgumentException}; the mappings before it have been put.
     */
    @Override
    public void putAll(Map<? extends Long, ? extends V> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Long, ? extends V> entry : source.entrySet()) {
            put(LongObjectConcurrentSkipListMap.keyOf(entry), LongObjectConcurrentSkipListMap.valueOf(entry));
        }
    }

    // ---- removal and replacement ----

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    @Nullable
    public V remove(long key) {
        if (!covers(key)) {
            return null;
        }
        return list.removeEntry(key);
    }

    /**
     * {@inheritDoc} The value is compared with {@code equals}. A key outside the bounds of this view has no
     * mapping in it, and nothing is removed.
     */
    @Override
    public boolean remove(long key, Object value) {
        Objects.requireNonNull(value, "value");
        return covers(key) && list.removeEntry(key, value) != null;
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    @Nullable
    public V replace(long key, V value) {
        Objects.requireNonNull(value, "value");
        if (!covers(key)) {
            return null;
        }
        return list.replaceEntry(key, value);
    }

    /**
     * {@inheritDoc} The old value is compared with {@code equals}. A key outside the bounds of this view has no
     * mapping in it, and nothing is changed.
     */
    @Override
    public boolean replace(long key, V oldValue, V newValue) {
        Objects.requireNonNull(oldValue, "oldValue");
        Objects.requireNonNull(newValue, "newValue");
        return covers(key) && list.replaceEntry(key, oldValue, newValue) != null;
    }

    // ---- compute family ----

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    @Nullable
    public V computeIfAbsent(long key, LongFunction<? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        requireCovered(key);
        return list.computeEntryIfAbsent(key, mappingFunction);
    }

    /**
     * {@inheritDoc} For a key outside the bounds of this view the function is not called.
     */
    @Override
    @Nullable
    public V computeIfPresent(
            long key, LongObjectToObjectFunction<? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (!covers(key)) {
            return null;
        }
        return list.computeEntryIfPresent(key, remappingFunction);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    @Nullable
    public V compute(
            long key, LongObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        requireCovered(key);
        return list.computeEntry(key, remappingFunction);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    @Nullable
    public V merge(long key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        requireCovered(key);
        return list.mergeEntry(key, value, remappingFunction);
    }

    // ---- size, whole-view operations ----

    /**
     * {@inheritDoc} The mappings are counted by walking this view, so the cost is linear in their number;
     * {@code isEmpty()} is the cheap question. The result is capped at {@code Integer.MAX_VALUE}.
     */
    @Override
    public int size() {
        if (isEmptyRange()) {
            return 0;
        }
        return Math.toIntExact(Math.min(list.countEntries(firstKey, lastKey), Integer.MAX_VALUE));
    }

    /**
     * {@inheritDoc} One search, logarithmic in the number of mappings.
     */
    @Override
    public boolean isEmpty() {
        return firstNode() == null;
    }

    /**
     * {@inheritDoc} Only the mappings of this view are removed, one at a time, so a mapping another thread adds
     * meanwhile may remain.
     */
    @Override
    public void clear() {
        removeMappings();
    }

    /**
     * {@inheritDoc} This view is walked once.
     */
    @Override
    public long[] keysToArray() {
        return LongObjectConcurrentSkipListMap.collectKeys(keyIterator(), new long[0], true);
    }

    /**
     * {@inheritDoc} This view is walked once.
     */
    @Override
    public V[] valuesToArray(V[] into) {
        Objects.requireNonNull(into, "into");
        final V[] met = LongObjectConcurrentSkipListMap.collectValues(valueIterator(), into, 0);
        return LongObjectConcurrentSkipListMap.copyInto(met, into);
    }

    /**
     * {@inheritDoc} The action runs once per mapping of this view seen, in ascending key order.
     */
    @Override
    public void forEach(LongObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        LongObjectConcurrentSkipListMap.forEachIn(walker(), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping of this view seen, in ascending key order.
     */
    @Override
    public boolean forEachWhile(LongObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return LongObjectConcurrentSkipListMap.testWhile(walker(), predicate);
    }

    /**
     * {@inheritDoc} Only mappings of this view are tested and removed, one at a time.
     */
    @Override
    public boolean removeIf(LongObjectPredicate<? super V> filter) {
        Objects.requireNonNull(filter, "filter");
        return LongObjectConcurrentSkipListMap.removeMatching(list, walker(), filter);
    }

    /**
     * {@inheritDoc} Only the values of mappings of this view are replaced, one at a time.
     */
    @Override
    public void replaceAll(LongObjectToObjectFunction<? super V, ? extends V> function) {
        Objects.requireNonNull(function, "function");
        LongObjectConcurrentSkipListMap.replaceValues(list, walker(), function);
    }

    // ---- iterators and streams ----

    /**
     * {@inheritDoc} The iterator is ascending over the keys of this view and weakly consistent.
     */
    @Override
    public PrimitiveIterator.OfLong keyIterator() {
        if (isEmptyRange()) {
            return new LongObjectSkipListKeyIterator<>(walker());
        }
        return list.newKeyIterator(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The values are those of this view, in the ascending order of their keys; the iterator is
     * weakly consistent.
     */
    @Override
    public Iterator<V> valueIterator() {
        if (isEmptyRange()) {
            return new LongObjectSkipListValueIterator<>(walker());
        }
        return list.newValueIterator(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The stream is ascending over the keys of this view and weakly consistent.
     */
    @Override
    public EnhancedLongStream keyStream() {
        return LongObjectConcurrentSkipListMap.keyStreamOf(keySpliterator());
    }

    /**
     * {@inheritDoc} The stream is over the mappings of this view, in the ascending order of the keys, and weakly
     * consistent.
     */
    @Override
    public Stream<V> valueStream() {
        return StreamSupport.stream(valueSpliterator(), false);
    }

    /**
     * {@inheritDoc} The stream is over the mappings of this view, in the ascending order of the keys, and weakly
     * consistent.
     */
    @Override
    public <T> Stream<T> stream(LongObjectToObjectFunction<? super V, ? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return StreamSupport.stream(mappedSpliterator(mapper), false);
    }

    // ---- the ends ----

    /**
     * {@inheritDoc} The key is the least of this view.
     */
    @Override
    public OptionalLong findFirstKey() {
        return AbstractLongObjectConcurrentSkipListMap.optionalOf(firstNode());
    }

    /**
     * {@inheritDoc} The key is the greatest of this view.
     */
    @Override
    public OptionalLong findLastKey() {
        return AbstractLongObjectConcurrentSkipListMap.optionalOf(lastNode());
    }

    /**
     * {@inheritDoc} The key is the least of this view.
     */
    @Override
    public long firstKeyOrDefault(long absentKey) {
        return LongObjectConcurrentSkipListMap.keyOrDefault(firstNode(), absentKey);
    }

    /**
     * {@inheritDoc} The key is the greatest of this view.
     */
    @Override
    public long lastKeyOrDefault(long absentKey) {
        return LongObjectConcurrentSkipListMap.keyOrDefault(lastNode(), absentKey);
    }

    // ---- neighbours ----

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalLong findFloorKey(long key) {
        return AbstractLongObjectConcurrentSkipListMap.optionalOf(floorWithin(key, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalLong findCeilingKey(long key) {
        return AbstractLongObjectConcurrentSkipListMap.optionalOf(ceilingWithin(key, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalLong findLowerKey(long key) {
        return AbstractLongObjectConcurrentSkipListMap.optionalOf(floorWithin(key, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalLong findHigherKey(long key) {
        return AbstractLongObjectConcurrentSkipListMap.optionalOf(ceilingWithin(key, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public long floorKeyOrDefault(long key, long absentKey) {
        return LongObjectConcurrentSkipListMap.keyOrDefault(floorWithin(key, true), absentKey);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public long ceilingKeyOrDefault(long key, long absentKey) {
        return LongObjectConcurrentSkipListMap.keyOrDefault(ceilingWithin(key, true), absentKey);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public long lowerKeyOrDefault(long key, long absentKey) {
        return LongObjectConcurrentSkipListMap.keyOrDefault(floorWithin(key, false), absentKey);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public long higherKeyOrDefault(long key, long absentKey) {
        return LongObjectConcurrentSkipListMap.keyOrDefault(ceilingWithin(key, false), absentKey);
    }

    // ---- polls ----

    /**
     * {@inheritDoc} The mapping removed and handed over is that of the least key of this view.
     */
    @Override
    public boolean pollFirst(LongObjectConsumer<? super V> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        if (isEmptyRange()) {
            return false;
        }
        return list.pollFirstEntry(firstKey, lastKey, consumer);
    }

    /**
     * {@inheritDoc} The mapping removed and handed over is that of the greatest key of this view.
     */
    @Override
    public boolean pollLast(LongObjectConsumer<? super V> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        if (isEmptyRange()) {
            return false;
        }
        return list.pollLastEntry(firstKey, lastKey, consumer);
    }

    // ---- ranges ----

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public void forEach(long firstKey, long lastKey, LongObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        intersection(firstKey, lastKey).forEach(action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhile(long firstKey, long lastKey, LongObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return intersection(firstKey, lastKey).forEachWhile(predicate);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public long[] keysToArray(long firstKey, long lastKey) {
        return intersection(firstKey, lastKey).keysToArray();
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public EnhancedLongStream keyStream(long firstKey, long lastKey) {
        return intersection(firstKey, lastKey).keyStream();
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean removeRange(long firstKey, long lastKey) {
        return intersection(firstKey, lastKey).removeMappings();
    }

    // ---- descending ranges ----

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public void forEachDescending(long firstKey, long lastKey, LongObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        LongObjectConcurrentSkipListMap.forEachIn(intersection(firstKey, lastKey).descendingWalker(), action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhileDescending(
            long firstKey, long lastKey, LongObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return LongObjectConcurrentSkipListMap.testWhile(intersection(firstKey, lastKey).descendingWalker(), predicate);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public long[] keysToArrayDescending(long firstKey, long lastKey) {
        final PrimitiveIterator.OfLong iterator = intersection(firstKey, lastKey).descendingKeyIterator();
        return LongObjectConcurrentSkipListMap.collectKeys(iterator, new long[0], true);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public EnhancedLongStream keyStreamDescending(long firstKey, long lastKey) {
        final PrimitiveIterator.OfLong iterator = intersection(firstKey, lastKey).descendingKeyIterator();
        return LongObjectConcurrentSkipListMap.keyStreamOf(new LongObjectSkipListKeySpliterator(iterator));
    }

    // ---- views ----

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedLongObjectMap<V> range(long firstKey, long lastKey) {
        return intersection(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedLongObjectMap<V> rangeFrom(long firstKey) {
        return cut(firstKey, Long.MAX_VALUE);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedLongObjectMap<V> rangeUpTo(long lastKey) {
        return cut(Long.MIN_VALUE, lastKey);
    }

    // ---- Object methods ----

    /**
     * {@inheritDoc} The mappings are those of this view.
     */
    @Override
    public int hashCode() {
        if (isEmptyRange()) {
            return 0;
        }
        return list.entriesHashCode(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The mappings of this view are in ascending order of their keys.
     */
    @Override
    public String toString() {
        if (isEmptyRange()) {
            return "{}";
        }
        return list.entriesToString(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The mappings are those of this view. Each map is asked for the mappings of the other, one at
     * a time, so the result is misleading if either map is updated during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof LongObjectMap<?> that)) {
            return false;
        }
        // The list refuses inverted bounds, and an empty view equals exactly an empty map
        if (isEmptyRange()) {
            return that.isEmpty();
        }
        return list.hasSameEntriesAs(firstKey, lastKey, that);
    }

    // ---- the bounds ----

    /**
     * Returns whether the first bound is greater than the last, so that no key can be in this view.
     *
     * <p>A view cut to nothing has such bounds, and the bounded operations of the list throw
     * {@code IllegalArgumentException} for them. So every operation of this view that would call one of them asks
     * this method first.
     */
    private boolean isEmptyRange() {
        return firstKey > lastKey;
    }

    /**
     * Returns whether the key lies within the bounds; no key does when the view is empty by its bounds.
     */
    private boolean covers(long key) {
        return key >= firstKey && key <= lastKey;
    }

    /**
     * Refuses the insertion of a key that this view cannot hold.
     */
    private void requireCovered(long key) {
        if (isEmptyRange()) {
            throw new IllegalArgumentException("key (" + key + ") is outside this view, which is empty");
        }
        if (!covers(key)) {
            throw new IllegalArgumentException(
                    "key (" + key + ") is outside the range [" + firstKey + ", " + lastKey + "] of this view");
        }
    }

    /**
     * Returns the view of the part of this view that lies in the asked range, and refuses an inverted asked range.
     */
    private LongObjectSkipListMapView<V> intersection(long otherFirst, long otherLast) {
        AbstractLongObjectConcurrentSkipListMap.requireOrderedBounds(otherFirst, otherLast);
        return cut(otherFirst, otherLast);
    }

    /**
     * Returns the view whose bounds are the greater of the two first bounds and the lesser of the two last ones. When
     * the two ranges do not meet, its first bound is greater than its last, which makes it empty; a view cut from an
     * empty one is empty too, because a cut only narrows.
     */
    private LongObjectSkipListMapView<V> cut(long otherFirst, long otherLast) {
        return new LongObjectSkipListMapView<>(list, Math.max(firstKey, otherFirst), Math.min(lastKey, otherLast));
    }

    // ---- searches within the bounds ----

    /**
     * Returns the node of the least key of this view, or null if there is none.
     */
    @Nullable
    private LongObjectMapNode<V> firstNode() {
        if (isEmptyRange()) {
            return null;
        }
        return withinView(list.ceilingNode(firstKey, true));
    }

    /**
     * Returns the node of the greatest key of this view, or null if there is none.
     */
    @Nullable
    private LongObjectMapNode<V> lastNode() {
        if (isEmptyRange()) {
            return null;
        }
        return withinView(list.floorNode(lastKey, true));
    }

    /**
     * Returns the node of the greatest key of this view that is less than the given one, or equal to it if
     * {@code inclusive}; null if there is none. For a key above the upper bound that is the last node of the view.
     */
    @Nullable
    private LongObjectMapNode<V> floorWithin(long key, boolean inclusive) {
        if (isEmptyRange()) {
            return null;
        }
        if (key > lastKey) {
            return lastNode();
        }
        return withinView(list.floorNode(key, inclusive));
    }

    /**
     * Returns the node of the least key of this view that is greater than the given one, or equal to it if
     * {@code inclusive}; null if there is none. For a key below the lower bound that is the first node of the view.
     */
    @Nullable
    private LongObjectMapNode<V> ceilingWithin(long key, boolean inclusive) {
        if (isEmptyRange()) {
            return null;
        }
        if (key < firstKey) {
            return firstNode();
        }
        return withinView(list.ceilingNode(key, inclusive));
    }

    /**
     * Returns the node if its key lies within the bounds, and null otherwise or for no node.
     */
    @Nullable
    private LongObjectMapNode<V> withinView(@Nullable LongObjectMapNode<V> node) {
        if (node == null || !covers(node.key)) {
            return null;
        }
        return node;
    }

    // ---- walks within the bounds ----

    /**
     * Returns an ascending walk over the mappings of this view; over none when the view is empty by its bounds.
     */
    private LongObjectSkipListWalker<V> walker() {
        if (isEmptyRange()) {
            return new LongObjectSkipListWalker<>(null);
        }
        return list.newWalker(firstKey, lastKey);
    }

    /**
     * Returns a descending walk over the mappings of this view; over none when the view is empty by its bounds.
     */
    private LongObjectSkipListDescendingWalker<V> descendingWalker() {
        if (isEmptyRange()) {
            return new LongObjectSkipListDescendingWalker<>(list, null, firstKey);
        }
        return list.newDescendingWalker(firstKey, lastKey);
    }

    /**
     * Returns a descending iterator over the keys of this view.
     */
    private PrimitiveIterator.OfLong descendingKeyIterator() {
        if (isEmptyRange()) {
            return new LongObjectSkipListDescendingKeyIterator<>(descendingWalker());
        }
        return list.newDescendingKeyIterator(firstKey, lastKey);
    }

    /**
     * Returns an ascending spliterator over the keys of this view.
     */
    private Spliterator.OfLong keySpliterator() {
        if (isEmptyRange()) {
            return Spliterators.emptyLongSpliterator();
        }
        return list.newKeySpliterator(firstKey, lastKey);
    }

    /**
     * Returns a spliterator over the values of this view, in the ascending order of their keys.
     */
    private Spliterator<V> valueSpliterator() {
        if (isEmptyRange()) {
            return Spliterators.emptySpliterator();
        }
        return list.newValueSpliterator(firstKey, lastKey);
    }

    /**
     * Returns a spliterator over what the mapper returns for each mapping of this view.
     */
    private <T> Spliterator<T> mappedSpliterator(LongObjectToObjectFunction<? super V, ? extends T> mapper) {
        if (isEmptyRange()) {
            return Spliterators.emptySpliterator();
        }
        return list.newMappedSpliterator(firstKey, lastKey, mapper);
    }

    /**
     * Removes the mappings of this view one at a time; returns whether this call removed any.
     */
    private boolean removeMappings() {
        if (isEmptyRange()) {
            return false;
        }
        return list.removeEntryRange(firstKey, lastKey);
    }
}
