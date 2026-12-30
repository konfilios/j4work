// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.Map;
import java.util.Objects;
import java.util.Iterator;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.j4work.function.IntObjectConsumer;
import org.j4work.function.IntObjectPredicate;
import org.j4work.function.IntObjectToObjectFunction;
import org.j4work.collections.primitive.map.IntObjectMap;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.map.ConcurrentSortedIntObjectMap;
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
class IntObjectSkipListMapView<V> implements ConcurrentSortedIntObjectMap<V> {

    private final AbstractIntObjectConcurrentSkipListMap<V> list;

    private final int firstKey;

    private final int lastKey;

    /**
     * Creates the view of the mappings of the list between the bounds; a first bound greater than the last gives an
     * empty view.
     */
    IntObjectSkipListMapView(AbstractIntObjectConcurrentSkipListMap<V> list, int firstKey, int lastKey) {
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
    public V get(int key) {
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
    public V getOrDefault(int key, @Nullable V defaultValue) {
        if (!covers(key)) {
            return defaultValue;
        }
        return list.findEntryValue(key, defaultValue);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it.
     */
    @Override
    public boolean containsKey(int key) {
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
    public V put(int key, V value) {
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
    public V putIfAbsent(int key, V value) {
        Objects.requireNonNull(value, "value");
        requireCovered(key);
        return list.putEntry(key, value, true);
    }

    /**
     * {@inheritDoc} The puts are single-mapping operations. A key outside the bounds of this view ends the call with
     * an {@code IllegalArgumentException}; the mappings before it have been put.
     */
    @Override
    public void putAll(IntObjectMap<? extends V> source) {
        Objects.requireNonNull(source, "source");
        source.forEach((key, value) -> put(key, value));
    }

    /**
     * {@inheritDoc} The puts are single-mapping operations. A key outside the bounds of this view ends the call with
     * an {@code IllegalArgumentException}; the mappings before it have been put.
     */
    @Override
    public void putAll(int[] keys, V[] values) {
        final int length = IntObjectConcurrentSkipListMap.lengthOf(keys, values);
        for (int index = 0; index < length; index++) {
            put(keys[index], IntObjectConcurrentSkipListMap.valueAt(values, index, keys[index]));
        }
    }

    /**
     * {@inheritDoc} The puts are single-mapping operations. A key outside the bounds of this view ends the call with
     * an {@code IllegalArgumentException}; the mappings before it have been put.
     */
    @Override
    public void putAll(Map<? extends Integer, ? extends V> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Integer, ? extends V> entry : source.entrySet()) {
            put(IntObjectConcurrentSkipListMap.keyOf(entry), IntObjectConcurrentSkipListMap.valueOf(entry));
        }
    }

    // ---- removal and replacement ----

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    @Nullable
    public V remove(int key) {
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
    public boolean remove(int key, Object value) {
        Objects.requireNonNull(value, "value");
        return covers(key) && list.removeEntry(key, value) != null;
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    @Nullable
    public V replace(int key, V value) {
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
    public boolean replace(int key, V oldValue, V newValue) {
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
    public V computeIfAbsent(int key, IntFunction<? extends V> mappingFunction) {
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
            int key, IntObjectToObjectFunction<? super V, ? extends @Nullable V> remappingFunction) {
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
            int key, IntObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V> remappingFunction) {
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
    public V merge(int key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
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
    public int[] keysToArray() {
        return IntObjectConcurrentSkipListMap.collectKeys(keyIterator(), new int[0], true);
    }

    /**
     * {@inheritDoc} This view is walked once.
     */
    @Override
    public V[] valuesToArray(V[] into) {
        Objects.requireNonNull(into, "into");
        final V[] met = IntObjectConcurrentSkipListMap.collectValues(valueIterator(), into, 0);
        return IntObjectConcurrentSkipListMap.copyInto(met, into);
    }

    /**
     * {@inheritDoc} The action runs once per mapping of this view seen, in ascending key order.
     */
    @Override
    public void forEach(IntObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        IntObjectConcurrentSkipListMap.forEachIn(walker(), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping of this view seen, in ascending key order.
     */
    @Override
    public boolean forEachWhile(IntObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return IntObjectConcurrentSkipListMap.testWhile(walker(), predicate);
    }

    /**
     * {@inheritDoc} Only mappings of this view are tested and removed, one at a time.
     */
    @Override
    public boolean removeIf(IntObjectPredicate<? super V> filter) {
        Objects.requireNonNull(filter, "filter");
        return IntObjectConcurrentSkipListMap.removeMatching(list, walker(), filter);
    }

    /**
     * {@inheritDoc} Only the values of mappings of this view are replaced, one at a time.
     */
    @Override
    public void replaceAll(IntObjectToObjectFunction<? super V, ? extends V> function) {
        Objects.requireNonNull(function, "function");
        IntObjectConcurrentSkipListMap.replaceValues(list, walker(), function);
    }

    // ---- iterators and streams ----

    /**
     * {@inheritDoc} The iterator is ascending over the keys of this view and weakly consistent.
     */
    @Override
    public PrimitiveIterator.OfInt keyIterator() {
        if (isEmptyRange()) {
            return new IntObjectSkipListKeyIterator<>(walker());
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
            return new IntObjectSkipListValueIterator<>(walker());
        }
        return list.newValueIterator(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The stream is ascending over the keys of this view and weakly consistent.
     */
    @Override
    public EnhancedIntStream keyStream() {
        return IntObjectConcurrentSkipListMap.keyStreamOf(keySpliterator());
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
    public <T> Stream<T> stream(IntObjectToObjectFunction<? super V, ? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return StreamSupport.stream(mappedSpliterator(mapper), false);
    }

    // ---- the ends ----

    /**
     * {@inheritDoc} The key is the least of this view.
     */
    @Override
    public OptionalInt findFirstKey() {
        return AbstractIntObjectConcurrentSkipListMap.optionalOf(firstNode());
    }

    /**
     * {@inheritDoc} The key is the greatest of this view.
     */
    @Override
    public OptionalInt findLastKey() {
        return AbstractIntObjectConcurrentSkipListMap.optionalOf(lastNode());
    }

    /**
     * {@inheritDoc} The key is the least of this view.
     */
    @Override
    public int firstKeyOrDefault(int absentKey) {
        return IntObjectConcurrentSkipListMap.keyOrDefault(firstNode(), absentKey);
    }

    /**
     * {@inheritDoc} The key is the greatest of this view.
     */
    @Override
    public int lastKeyOrDefault(int absentKey) {
        return IntObjectConcurrentSkipListMap.keyOrDefault(lastNode(), absentKey);
    }

    // ---- neighbours ----

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalInt findFloorKey(int key) {
        return AbstractIntObjectConcurrentSkipListMap.optionalOf(floorWithin(key, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalInt findCeilingKey(int key) {
        return AbstractIntObjectConcurrentSkipListMap.optionalOf(ceilingWithin(key, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalInt findLowerKey(int key) {
        return AbstractIntObjectConcurrentSkipListMap.optionalOf(floorWithin(key, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalInt findHigherKey(int key) {
        return AbstractIntObjectConcurrentSkipListMap.optionalOf(ceilingWithin(key, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public int floorKeyOrDefault(int key, int absentKey) {
        return IntObjectConcurrentSkipListMap.keyOrDefault(floorWithin(key, true), absentKey);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public int ceilingKeyOrDefault(int key, int absentKey) {
        return IntObjectConcurrentSkipListMap.keyOrDefault(ceilingWithin(key, true), absentKey);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public int lowerKeyOrDefault(int key, int absentKey) {
        return IntObjectConcurrentSkipListMap.keyOrDefault(floorWithin(key, false), absentKey);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public int higherKeyOrDefault(int key, int absentKey) {
        return IntObjectConcurrentSkipListMap.keyOrDefault(ceilingWithin(key, false), absentKey);
    }

    // ---- polls ----

    /**
     * {@inheritDoc} The mapping removed and handed over is that of the least key of this view.
     */
    @Override
    public boolean pollFirst(IntObjectConsumer<? super V> consumer) {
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
    public boolean pollLast(IntObjectConsumer<? super V> consumer) {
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
    public void forEach(int firstKey, int lastKey, IntObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        intersection(firstKey, lastKey).forEach(action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhile(int firstKey, int lastKey, IntObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return intersection(firstKey, lastKey).forEachWhile(predicate);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public int[] keysToArray(int firstKey, int lastKey) {
        return intersection(firstKey, lastKey).keysToArray();
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public EnhancedIntStream keyStream(int firstKey, int lastKey) {
        return intersection(firstKey, lastKey).keyStream();
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean removeRange(int firstKey, int lastKey) {
        return intersection(firstKey, lastKey).removeMappings();
    }

    // ---- descending ranges ----

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public void forEachDescending(int firstKey, int lastKey, IntObjectConsumer<? super V> action) {
        Objects.requireNonNull(action, "action");
        IntObjectConcurrentSkipListMap.forEachIn(intersection(firstKey, lastKey).descendingWalker(), action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhileDescending(
            int firstKey, int lastKey, IntObjectPredicate<? super V> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return IntObjectConcurrentSkipListMap.testWhile(intersection(firstKey, lastKey).descendingWalker(), predicate);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public int[] keysToArrayDescending(int firstKey, int lastKey) {
        final PrimitiveIterator.OfInt iterator = intersection(firstKey, lastKey).descendingKeyIterator();
        return IntObjectConcurrentSkipListMap.collectKeys(iterator, new int[0], true);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public EnhancedIntStream keyStreamDescending(int firstKey, int lastKey) {
        final PrimitiveIterator.OfInt iterator = intersection(firstKey, lastKey).descendingKeyIterator();
        return IntObjectConcurrentSkipListMap.keyStreamOf(new IntObjectSkipListKeySpliterator(iterator));
    }

    // ---- views ----

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedIntObjectMap<V> range(int firstKey, int lastKey) {
        return intersection(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedIntObjectMap<V> rangeFrom(int firstKey) {
        return cut(firstKey, Integer.MAX_VALUE);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedIntObjectMap<V> rangeUpTo(int lastKey) {
        return cut(Integer.MIN_VALUE, lastKey);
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
        if (!(other instanceof IntObjectMap<?> that)) {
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
    private boolean covers(int key) {
        return key >= firstKey && key <= lastKey;
    }

    /**
     * Refuses the insertion of a key that this view cannot hold.
     */
    private void requireCovered(int key) {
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
    private IntObjectSkipListMapView<V> intersection(int otherFirst, int otherLast) {
        AbstractIntObjectConcurrentSkipListMap.requireOrderedBounds(otherFirst, otherLast);
        return cut(otherFirst, otherLast);
    }

    /**
     * Returns the view whose bounds are the greater of the two first bounds and the lesser of the two last ones. When
     * the two ranges do not meet, its first bound is greater than its last, which makes it empty; a view cut from an
     * empty one is empty too, because a cut only narrows.
     */
    private IntObjectSkipListMapView<V> cut(int otherFirst, int otherLast) {
        return new IntObjectSkipListMapView<>(list, Math.max(firstKey, otherFirst), Math.min(lastKey, otherLast));
    }

    // ---- searches within the bounds ----

    /**
     * Returns the node of the least key of this view, or null if there is none.
     */
    @Nullable
    private IntObjectMapNode<V> firstNode() {
        if (isEmptyRange()) {
            return null;
        }
        return withinView(list.ceilingNode(firstKey, true));
    }

    /**
     * Returns the node of the greatest key of this view, or null if there is none.
     */
    @Nullable
    private IntObjectMapNode<V> lastNode() {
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
    private IntObjectMapNode<V> floorWithin(int key, boolean inclusive) {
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
    private IntObjectMapNode<V> ceilingWithin(int key, boolean inclusive) {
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
    private IntObjectMapNode<V> withinView(@Nullable IntObjectMapNode<V> node) {
        if (node == null || !covers(node.key)) {
            return null;
        }
        return node;
    }

    // ---- walks within the bounds ----

    /**
     * Returns an ascending walk over the mappings of this view; over none when the view is empty by its bounds.
     */
    private IntObjectSkipListWalker<V> walker() {
        if (isEmptyRange()) {
            return new IntObjectSkipListWalker<>(null);
        }
        return list.newWalker(firstKey, lastKey);
    }

    /**
     * Returns a descending walk over the mappings of this view; over none when the view is empty by its bounds.
     */
    private IntObjectSkipListDescendingWalker<V> descendingWalker() {
        if (isEmptyRange()) {
            return new IntObjectSkipListDescendingWalker<>(list, null, firstKey);
        }
        return list.newDescendingWalker(firstKey, lastKey);
    }

    /**
     * Returns a descending iterator over the keys of this view.
     */
    private PrimitiveIterator.OfInt descendingKeyIterator() {
        if (isEmptyRange()) {
            return new IntObjectSkipListDescendingKeyIterator<>(descendingWalker());
        }
        return list.newDescendingKeyIterator(firstKey, lastKey);
    }

    /**
     * Returns an ascending spliterator over the keys of this view.
     */
    private Spliterator.OfInt keySpliterator() {
        if (isEmptyRange()) {
            return Spliterators.emptyIntSpliterator();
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
    private <T> Spliterator<T> mappedSpliterator(IntObjectToObjectFunction<? super V, ? extends T> mapper) {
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
