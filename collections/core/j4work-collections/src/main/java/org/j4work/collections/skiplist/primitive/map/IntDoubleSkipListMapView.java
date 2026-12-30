// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleBinaryOperator;
import java.util.function.IntToDoubleFunction;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.j4work.function.IntDoubleConsumer;
import org.j4work.function.IntDoublePredicate;
import org.j4work.function.IntDoubleToDoubleFunction;
import org.j4work.function.IntDoubleToObjectFunction;
import org.j4work.function.IntObjectToObjectFunction;
import org.j4work.collections.primitive.map.IntDoubleMap;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
import org.j4work.collections.primitive.stream.EnhancedDoubleStream;
import org.j4work.collections.primitive.map.ConcurrentSortedIntDoubleMap;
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
 */
class IntDoubleSkipListMapView implements ConcurrentSortedIntDoubleMap {

    private final AbstractIntDoubleConcurrentSkipListMap list;

    private final int firstKey;

    private final int lastKey;

    /**
     * Creates the view of the mappings of the list between the bounds; a first bound greater than the last gives an
     * empty view.
     */
    IntDoubleSkipListMapView(AbstractIntDoubleConcurrentSkipListMap list, int firstKey, int lastKey) {
        this.list = list;
        this.firstKey = firstKey;
        this.lastKey = lastKey;
    }

    // ---- lookups ----

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it.
     */
    @Override
    public double getOrDefault(int key, double absentValue) {
        if (!covers(key)) {
            return absentValue;
        }
        return list.findEntryValue(key, absentValue);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it.
     */
    @Override
    public boolean containsKey(int key) {
        return covers(key) && list.containsEntry(key);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it.
     */
    @Override
    public OptionalDouble find(int key) {
        if (!covers(key)) {
            return OptionalDouble.empty();
        }
        return list.findEntryOptional(key);
    }

    /**
     * {@inheritDoc} The walk is of this view, so the cost is linear in the number of its mappings.
     */
    @Override
    public boolean containsValue(double value) {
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
    public void put(int key, double value) {
        requireCovered(key);
        list.putEntry(key, value, false);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public double putOrDefault(int key, double value, double absentValue) {
        requireCovered(key);
        return list.putEntryValue(key, value, false, absentValue);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public boolean putIfAbsent(int key, double value) {
        requireCovered(key);
        return !list.putEntry(key, value, true);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public double putIfAbsentOrDefault(int key, double value, double absentValue) {
        requireCovered(key);
        return list.putEntryValue(key, value, true, absentValue);
    }

    /**
     * {@inheritDoc} The puts are single-mapping operations. A key outside the bounds of this view ends the call with
     * an {@code IllegalArgumentException}; the mappings before it have been put.
     */
    @Override
    public void putAll(IntDoubleMap source) {
        Objects.requireNonNull(source, "source");
        source.forEach((key, value) -> put(key, value));
    }

    /**
     * {@inheritDoc} The puts are single-mapping operations. A key outside the bounds of this view ends the call with
     * an {@code IllegalArgumentException}; the mappings before it have been put.
     */
    @Override
    public void putAll(int[] keys, double[] values) {
        final int length = IntDoubleConcurrentSkipListMap.lengthOf(keys, values);
        for (int index = 0; index < length; index++) {
            put(keys[index], values[index]);
        }
    }

    /**
     * {@inheritDoc} The puts are single-mapping operations. A key outside the bounds of this view ends the call with
     * an {@code IllegalArgumentException}; the mappings before it have been put.
     */
    @Override
    public void putAll(Map<? extends Integer, ? extends Double> source) {
        Objects.requireNonNull(source, "source");
        for (final Map.Entry<? extends Integer, ? extends Double> entry : source.entrySet()) {
            put(IntDoubleConcurrentSkipListMap.keyOf(entry), IntDoubleConcurrentSkipListMap.valueOf(entry));
        }
    }

    // ---- removal and replacement ----

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    public boolean remove(int key) {
        return covers(key) && list.removeEntry(key);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    public double removeOrDefault(int key, double absentValue) {
        if (!covers(key)) {
            return absentValue;
        }
        return list.removeEntryValue(key, absentValue);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    public boolean remove(int key, double value) {
        return covers(key) && list.removeEntry(key, value);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    public boolean replace(int key, double value) {
        return covers(key) && list.replaceEntry(key, value);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    public double replaceOrDefault(int key, double value, double absentValue) {
        if (!covers(key)) {
            return absentValue;
        }
        return list.replaceEntryValue(key, value, absentValue);
    }

    /**
     * {@inheritDoc} A key outside the bounds of this view has no mapping in it, and nothing is changed.
     */
    @Override
    public boolean replace(int key, double oldValue, double newValue) {
        return covers(key) && list.replaceEntry(key, oldValue, newValue);
    }

    // ---- compute family, tier 1: always mapping ----

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public double computeIfAbsent(int key, IntToDoubleFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        requireCovered(key);
        return list.computeEntryIfAbsent(key, mappingFunction);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public double merge(int key, double value, DoubleBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        requireCovered(key);
        return list.mergeEntry(key, value, remappingFunction);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public double addAndGet(int key, double delta) {
        requireCovered(key);
        return list.addToEntry(key, delta);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public double getAndAdd(int key, double delta) {
        requireCovered(key);
        return list.getAndAddToEntry(key, delta, 0.0d);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public double updateValue(int key, double initialIfAbsent, IntDoubleToDoubleFunction remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        requireCovered(key);
        return list.updateEntry(key, initialIfAbsent, remappingFunction);
    }

    // ---- compute family, tier 2: a caller-chosen sentinel ----

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public double compute(int key, double absentValue, IntDoubleToDoubleFunction remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        requireCovered(key);
        return list.computeEntryValue(key, absentValue, remappingFunction);
    }

    /**
     * {@inheritDoc} For a key outside the bounds of this view the function is not called.
     */
    @Override
    public double computeIfPresent(int key, double absentValue, IntDoubleToDoubleFunction remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (!covers(key)) {
            return absentValue;
        }
        return list.computeEntryIfPresentValue(key, absentValue, remappingFunction);
    }

    // ---- compute family, tier 3: complete information, allocates ----

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the key is outside the bounds of this view, or the view is empty by its
     *         bounds
     */
    @Override
    public OptionalDouble computeOptional(
            int key, IntObjectToObjectFunction<OptionalDouble, OptionalDouble> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        requireCovered(key);
        return list.computeEntryOptional(key, remappingFunction);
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
        return IntDoubleConcurrentSkipListMap.collectKeys(keyIterator(), new int[0], true);
    }

    /**
     * {@inheritDoc} This view is walked once.
     */
    @Override
    public double[] valuesToArray() {
        return IntDoubleConcurrentSkipListMap.collectValues(valueIterator(), new double[0], true);
    }

    /**
     * {@inheritDoc} The action runs once per mapping of this view seen, in ascending key order,
     * outside any monitor.
     */
    @Override
    public void forEach(IntDoubleConsumer action) {
        Objects.requireNonNull(action, "action");
        IntDoubleConcurrentSkipListMap.forEachIn(walker(), action);
    }

    /**
     * {@inheritDoc} The predicate runs once per mapping of this view seen, in ascending key order,
     * outside any monitor.
     */
    @Override
    public boolean forEachWhile(IntDoublePredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return IntDoubleConcurrentSkipListMap.testWhile(walker(), predicate);
    }

    /**
     * {@inheritDoc} Only mappings of this view are tested and removed, one at a time.
     */
    @Override
    public boolean removeIf(IntDoublePredicate filter) {
        Objects.requireNonNull(filter, "filter");
        return IntDoubleConcurrentSkipListMap.removeMatching(list, walker(), filter);
    }

    /**
     * {@inheritDoc} Only the values of mappings of this view are replaced, one at a time, each under the monitor
     * of its node.
     */
    @Override
    public void replaceAll(IntDoubleToDoubleFunction function) {
        Objects.requireNonNull(function, "function");
        IntDoubleConcurrentSkipListMap.replaceValues(list, walker(), function);
    }

    // ---- iterators and streams ----

    /**
     * {@inheritDoc} The iterator is ascending over the keys of this view and weakly consistent.
     */
    @Override
    public PrimitiveIterator.OfInt keyIterator() {
        if (isEmptyRange()) {
            return new IntDoubleSkipListKeyIterator(walker());
        }
        return list.newKeyIterator(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The values are those of this view, in the ascending order of their keys; the iterator is
     * weakly consistent.
     */
    @Override
    public PrimitiveIterator.OfDouble valueIterator() {
        if (isEmptyRange()) {
            return new IntDoubleSkipListValueIterator(walker());
        }
        return list.newValueIterator(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The stream is ascending over the keys of this view and weakly consistent.
     */
    @Override
    public EnhancedIntStream keyStream() {
        return IntDoubleConcurrentSkipListMap.keyStreamOf(keySpliterator());
    }

    /**
     * {@inheritDoc} The stream is over the mappings of this view, in the ascending order of the keys, and weakly
     * consistent.
     */
    @Override
    public EnhancedDoubleStream valueStream() {
        return IntDoubleConcurrentSkipListMap.valueStreamOf(valueSpliterator());
    }

    /**
     * {@inheritDoc} The stream is over the mappings of this view, in the ascending order of the keys, and weakly
     * consistent.
     */
    @Override
    public <T> Stream<T> stream(IntDoubleToObjectFunction<? extends T> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        return StreamSupport.stream(mappedSpliterator(mapper), false);
    }

    // ---- the ends ----

    /**
     * {@inheritDoc} The key is the least of this view.
     */
    @Override
    public OptionalInt findFirstKey() {
        return AbstractIntDoubleConcurrentSkipListMap.optionalOf(firstNode());
    }

    /**
     * {@inheritDoc} The key is the greatest of this view.
     */
    @Override
    public OptionalInt findLastKey() {
        return AbstractIntDoubleConcurrentSkipListMap.optionalOf(lastNode());
    }

    /**
     * {@inheritDoc} The key is the least of this view.
     */
    @Override
    public int firstKeyOrDefault(int absentKey) {
        return IntDoubleConcurrentSkipListMap.keyOrDefault(firstNode(), absentKey);
    }

    /**
     * {@inheritDoc} The key is the greatest of this view.
     */
    @Override
    public int lastKeyOrDefault(int absentKey) {
        return IntDoubleConcurrentSkipListMap.keyOrDefault(lastNode(), absentKey);
    }

    // ---- neighbours ----

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalInt findFloorKey(int key) {
        return AbstractIntDoubleConcurrentSkipListMap.optionalOf(floorWithin(key, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalInt findCeilingKey(int key) {
        return AbstractIntDoubleConcurrentSkipListMap.optionalOf(ceilingWithin(key, true));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalInt findLowerKey(int key) {
        return AbstractIntDoubleConcurrentSkipListMap.optionalOf(floorWithin(key, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public OptionalInt findHigherKey(int key) {
        return AbstractIntDoubleConcurrentSkipListMap.optionalOf(ceilingWithin(key, false));
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public int floorKeyOrDefault(int key, int absentKey) {
        return IntDoubleConcurrentSkipListMap.keyOrDefault(floorWithin(key, true), absentKey);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public int ceilingKeyOrDefault(int key, int absentKey) {
        return IntDoubleConcurrentSkipListMap.keyOrDefault(ceilingWithin(key, true), absentKey);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public int lowerKeyOrDefault(int key, int absentKey) {
        return IntDoubleConcurrentSkipListMap.keyOrDefault(floorWithin(key, false), absentKey);
    }

    /**
     * {@inheritDoc} The neighbour is looked for among the keys of this view only.
     */
    @Override
    public int higherKeyOrDefault(int key, int absentKey) {
        return IntDoubleConcurrentSkipListMap.keyOrDefault(ceilingWithin(key, false), absentKey);
    }

    // ---- polls ----

    /**
     * {@inheritDoc} The mapping removed and handed over is that of the least key of this view.
     */
    @Override
    public boolean pollFirst(IntDoubleConsumer consumer) {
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
    public boolean pollLast(IntDoubleConsumer consumer) {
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
    public void forEach(int firstKey, int lastKey, IntDoubleConsumer action) {
        Objects.requireNonNull(action, "action");
        intersection(firstKey, lastKey).forEach(action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhile(int firstKey, int lastKey, IntDoublePredicate predicate) {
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
    public void forEachDescending(int firstKey, int lastKey, IntDoubleConsumer action) {
        Objects.requireNonNull(action, "action");
        IntDoubleConcurrentSkipListMap.forEachIn(intersection(firstKey, lastKey).descendingWalker(), action);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public boolean forEachWhileDescending(
            int firstKey, int lastKey, IntDoublePredicate predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return IntDoubleConcurrentSkipListMap.testWhile(intersection(firstKey, lastKey).descendingWalker(), predicate);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public int[] keysToArrayDescending(int firstKey, int lastKey) {
        final PrimitiveIterator.OfInt iterator = intersection(firstKey, lastKey).descendingKeyIterator();
        return IntDoubleConcurrentSkipListMap.collectKeys(iterator, new int[0], true);
    }

    /**
     * {@inheritDoc} The operation works on the intersection of the given range and the bounds of this view.
     */
    @Override
    public EnhancedIntStream keyStreamDescending(int firstKey, int lastKey) {
        final PrimitiveIterator.OfInt iterator = intersection(firstKey, lastKey).descendingKeyIterator();
        return IntDoubleConcurrentSkipListMap.keyStreamOf(new IntDoubleSkipListKeySpliterator(iterator));
    }

    // ---- views ----

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedIntDoubleMap range(int firstKey, int lastKey) {
        return intersection(firstKey, lastKey);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedIntDoubleMap rangeFrom(int firstKey) {
        return cut(firstKey, Integer.MAX_VALUE);
    }

    /**
     * {@inheritDoc} The asked range is cut to the bounds of this view; when nothing is left the result is empty and
     * stays empty.
     */
    @Override
    public ConcurrentSortedIntDoubleMap rangeUpTo(int lastKey) {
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
        if (!(other instanceof IntDoubleMap that)) {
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
    private IntDoubleSkipListMapView intersection(int otherFirst, int otherLast) {
        AbstractIntDoubleConcurrentSkipListMap.requireOrderedBounds(otherFirst, otherLast);
        return cut(otherFirst, otherLast);
    }

    /**
     * Returns the view whose bounds are the greater of the two first bounds and the lesser of the two last ones. When
     * the two ranges do not meet, its first bound is greater than its last, which makes it empty; a view cut from an
     * empty one is empty too, because a cut only narrows.
     */
    private IntDoubleSkipListMapView cut(int otherFirst, int otherLast) {
        return new IntDoubleSkipListMapView(list, Math.max(firstKey, otherFirst), Math.min(lastKey, otherLast));
    }

    // ---- searches within the bounds ----

    /**
     * Returns the node of the least key of this view, or null if there is none.
     */
    @Nullable
    private IntDoubleMapNode firstNode() {
        if (isEmptyRange()) {
            return null;
        }
        return withinView(list.ceilingNode(firstKey, true));
    }

    /**
     * Returns the node of the greatest key of this view, or null if there is none.
     */
    @Nullable
    private IntDoubleMapNode lastNode() {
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
    private IntDoubleMapNode floorWithin(int key, boolean inclusive) {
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
    private IntDoubleMapNode ceilingWithin(int key, boolean inclusive) {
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
    private IntDoubleMapNode withinView(@Nullable IntDoubleMapNode node) {
        if (node == null || !covers(node.key)) {
            return null;
        }
        return node;
    }

    // ---- walks within the bounds ----

    /**
     * Returns an ascending walk over the mappings of this view; over none when the view is empty by its bounds.
     */
    private IntDoubleSkipListWalker walker() {
        if (isEmptyRange()) {
            return new IntDoubleSkipListWalker(null);
        }
        return list.newWalker(firstKey, lastKey);
    }

    /**
     * Returns a descending walk over the mappings of this view; over none when the view is empty by its bounds.
     */
    private IntDoubleSkipListDescendingWalker descendingWalker() {
        if (isEmptyRange()) {
            return new IntDoubleSkipListDescendingWalker(list, null, firstKey);
        }
        return list.newDescendingWalker(firstKey, lastKey);
    }

    /**
     * Returns a descending iterator over the keys of this view.
     */
    private PrimitiveIterator.OfInt descendingKeyIterator() {
        if (isEmptyRange()) {
            return new IntDoubleSkipListDescendingKeyIterator(descendingWalker());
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
    private Spliterator.OfDouble valueSpliterator() {
        if (isEmptyRange()) {
            return Spliterators.emptyDoubleSpliterator();
        }
        return list.newValueSpliterator(firstKey, lastKey);
    }

    /**
     * Returns a spliterator over what the mapper returns for each mapping of this view.
     */
    private <T> Spliterator<T> mappedSpliterator(IntDoubleToObjectFunction<? extends T> mapper) {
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
