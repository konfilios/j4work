// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.AbstractInt2ObjectMap;
import it.unimi.dsi.fastutil.ints.AbstractInt2ObjectSortedMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntComparator;
import it.unimi.dsi.fastutil.ints.IntIterators;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterators;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectSortedSets;
import java.io.Serializable;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;
import org.jspecify.annotations.Nullable;

/**
 * A live view of the entries of a {@link FastutilInt2ObjectConcurrentSkipListMap} whose keys are from
 * {@code firstKey}, inclusive, to {@code endKey}, exclusive, or without an upper bound; what {@code subMap},
 * {@code headMap} and {@code tailMap} return. A view without a lower bound has the smallest {@code int} as its first
 * key, and a view without both bounds stands for the whole map. The view holds no entries: it reads and writes the map,
 * and its traversals are weakly consistent. It is also the one place for the logic that the map itself delegates to:
 * the boxed methods, the compute family, the traversals and the collections.
 *
 * <p>A view of a view behaves as in fastutil's {@code Int2ObjectRBTreeMap}: bounds that reach past the view are cut
 * to it, and a range that lies wholly beyond it, or is inverted after the cut, is rejected. A key outside the range is
 * absent: reads and removals find nothing, a function is called as for an absent key, and only a store is refused with
 * {@code IllegalArgumentException}. The default return value of a new view is that of the map; it is then the view's
 * own. Bounds that do not narrow a view give the view itself, with its default return value, as in fastutil.
 *
 * <p>The view is {@code Serializable}, as fastutil's is: what is written is the whole map, the bounds and the default
 * return value. A view of a map that has no serial form cannot be written.
 *
 * <p>No method takes a lock. A function that replaces a value is called, and its result exchanged for the value; it
 * is called again if another thread wrote the key first.
 *
 * @param <V> the value type of the map
 */
class Int2ObjectSortedMapView<V extends @Nullable Object> extends AbstractInt2ObjectSortedMap<V>
        implements Serializable {

    private static final long serialVersionUID = 1L;

    private final FastutilInt2ObjectConcurrentSkipListMap<V> map;

    /**
     * The inclusive lower bound, the smallest value of the type when the view has none.
     */
    private final int firstKey;

    /**
     * Whether a lower bound was given. It changes no content, since a given bound may be the smallest value; fastutil
     * returns a view itself, and not a new one, only from a bound that was given.
     */
    private final boolean boundedBelow;

    /**
     * The exclusive upper bound; it has no meaning when the view is not bounded.
     */
    private final int endKey;

    private final boolean bounded;

    Int2ObjectSortedMapView(
            FastutilInt2ObjectConcurrentSkipListMap<V> map, int firstKey, boolean boundedBelow, int endKey,
            boolean bounded) {
        super();
        this.map = map;
        this.firstKey = firstKey;
        this.boundedBelow = boundedBelow;
        this.endKey = endKey;
        this.bounded = bounded;
        this.defRetValue = map.defaultReturnValue();
    }

    // ---- the range ----

    private boolean isWholeMap() {
        return !bounded && firstKey == Integer.MIN_VALUE;
    }

    private boolean isRangeEmpty() {
        return bounded && firstKey >= endKey;
    }

    /**
     * Returns the inclusive upper bound. It has a meaning only when the range is not empty, which also keeps the
     * subtraction from passing the smallest value.
     */
    private int lastBound() {
        return bounded ? endKey - 1 : Integer.MAX_VALUE;
    }

    private boolean isInRange(int key) {
        return key >= firstKey && (!bounded || key < endKey);
    }

    private IllegalArgumentException outsideRange(int key) {
        final String end = bounded ? String.valueOf(endKey) + ")" : "+)";
        return new IllegalArgumentException("key (" + key + ") is outside the range [" + firstKey + ", " + end);
    }

    // ---- the one primitive the compute family is built on ----

    /**
     * Applies the change to the stored value of the key, null if the key is absent, and returns the result, null if the
     * key has no value afterwards. In the range it is one atomic call of the map, which runs the change again when
     * another thread was first; the last run is the one that took effect. Outside the range the change is applied to
     * null, and a result that would be stored is refused.
     *
     * @throws IllegalArgumentException if the key is outside the range and the result is not null
     */
    @Nullable
    Object changeEntry(int key, UnaryOperator<@Nullable Object> change) {
        if (isInRange(key)) {
            return map.changeStoredOf(key, change);
        }
        if (change.apply(null) != null) {
            throw outsideRange(key);
        }
        return null;
    }

    /**
     * The stored value of the key in the range, null if there is none; one lock-free lookup.
     */
    @Nullable
    private Object storedValueOfKey(int key) {
        return isInRange(key) ? map.storedValueOfKey(key) : null;
    }

    boolean containsKeyWithStored(int key, Object stored) {
        final Object found = storedValueOfKey(key);
        return found != null && found.equals(stored);
    }

    boolean removeKeyIfPresent(int key) {
        return isInRange(key) && map.removeKeyIfPresent(key);
    }

    /**
     * Removes one entry of the range whose value equals the stored value, only if its key still has the value.
     */
    boolean removeOneValue(Object stored) {
        if (isRangeEmpty()) {
            return false;
        }
        final Int2ObjectSkipListMapWalk walk = walkFrom(firstKey, false);
        while (walk.hasNext()) {
            walk.moveNext();
            if (walk.storedValue().equals(stored) && map.removeKeyIfStored(walk.key(), walk.storedValue())) {
                return true;
            }
        }
        return false;
    }

    private V resultOrDefault(@Nullable Object found) {
        return found == null ? defaultReturnValue() : StoredNull.value(found);
    }

    // ---- reads and writes of one key ----

    @Override
    public V get(int key) {
        return getOrDefault(key, defaultReturnValue());
    }

    @Override
    public V getOrDefault(int key, V defaultValue) {
        return isInRange(key) ? map.getOrDefault(key, defaultValue) : defaultValue;
    }

    @Override
    public boolean containsKey(int key) {
        return isInRange(key) && map.containsKey(key);
    }

    /**
     * Associates the value with the key.
     *
     * @throws IllegalArgumentException if the key is outside the range
     */
    @Override
    public V put(int key, V value) {
        if (!isInRange(key)) {
            throw outsideRange(key);
        }
        return resultOrDefault(map.putStored(key, StoredNull.stored(value), false));
    }

    /**
     * Associates the value with the key if the key is not in the map.
     *
     * @throws IllegalArgumentException if the key is outside the range
     */
    @Override
    public V putIfAbsent(int key, V value) {
        if (!isInRange(key)) {
            throw outsideRange(key);
        }
        return resultOrDefault(map.putStored(key, StoredNull.stored(value), true));
    }

    @Override
    public V remove(int key) {
        return isInRange(key) ? resultOrDefault(map.removeStored(key)) : defaultReturnValue();
    }

    @Override
    public boolean remove(int key, @Nullable Object value) {
        return isInRange(key) && map.remove(key, value);
    }

    @Override
    public V replace(int key, V value) {
        return isInRange(key)
                ? resultOrDefault(map.replaceStored(key, StoredNull.stored(value)))
                : defaultReturnValue();
    }

    @Override
    public boolean replace(int key, V oldValue, V newValue) {
        return isInRange(key) && map.replace(key, oldValue, newValue);
    }

    // ---- writes of many keys ----

    /**
     * Puts every entry of the other map; each put is atomic, the whole is not, and the other map is read by its own
     * traversal.
     *
     * @throws IllegalArgumentException if a key is outside the range
     */
    @Override
    public void putAll(Map<? extends Integer, ? extends V> source) {
        if (source instanceof Int2ObjectMap<?> primitiveMap) {
            putPrimitiveEntries(primitiveMap);
            return;
        }
        for (final Map.Entry<? extends Integer, ? extends V> entry : source.entrySet()) {
            putStoredEntry(entry.getKey().intValue(), StoredNull.stored(entry.getValue()));
        }
    }

    private void putPrimitiveEntries(Int2ObjectMap<?> source) {
        for (final Int2ObjectMap.Entry<?> entry : Int2ObjectMaps.fastIterable(source)) {
            putStoredEntry(entry.getIntKey(), StoredNull.stored(entry.getValue()));
        }
    }

    private void putStoredEntry(int key, Object stored) {
        if (!isInRange(key)) {
            throw outsideRange(key);
        }
        map.putStored(key, stored, false);
    }

    /**
     * Replaces the value of every entry of the range by the function's result, which may be null; each replacement is
     * atomic, the whole is not. The function runs again for a key that another thread writes first.
     */
    @Override
    public void replaceAll(BiFunction<? super Integer, ? super V, ? extends V> function) {
        Objects.requireNonNull(function, "function");
        final IntBidirectionalIterator keys = keyIterator();
        while (keys.hasNext()) {
            replaceValueOf(keys.nextInt(), function);
        }
    }

    private void replaceValueOf(int key, BiFunction<? super Integer, ? super V, ? extends V> function) {
        changeEntry(key, current -> current == null
                ? null
                : StoredNull.stored(function.apply(key, StoredNull.value(current))));
    }

    /**
     * Removes every entry of the range; not atomic as a whole.
     */
    @Override
    public void clear() {
        if (isWholeMap()) {
            map.clear();
        } else if (!isRangeEmpty()) {
            map.removeBetween(firstKey, lastBound());
        }
    }

    // ---- size and ends ----

    /**
     * Returns the number of entries in the range: that of the map for the whole map, else by walking them.
     */
    @Override
    public int size() {
        if (isWholeMap()) {
            return map.size();
        }
        if (isRangeEmpty()) {
            return 0;
        }
        return (int) Math.min(map.countBetween(firstKey, lastBound()), Integer.MAX_VALUE);
    }

    @Override
    public boolean isEmpty() {
        if (isWholeMap()) {
            return map.isEmpty();
        }
        return !entries().hasNext();
    }

    @Override
    public boolean containsValue(@Nullable Object value) {
        return !isRangeEmpty() && map.containsStoredBetween(firstKey, lastBound(), StoredNull.stored(value));
    }

    @Override
    public int firstIntKey() {
        return requiredFirstEntry().getIntKey();
    }

    @Override
    public int lastIntKey() {
        return requiredLastEntry().getIntKey();
    }

    /**
     * The entry of the lowest key of the range by one step of a cursor, null if there is none. Its {@code setValue}
     * writes the map, as that of an entry of the iterator.
     */
    private Int2ObjectMap.@Nullable Entry<V> lowestEntry() {
        final ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entries = entries();
        return entries.hasNext() ? entries.next() : null;
    }

    /**
     * The entry of the highest key of the range by one step back of a cursor that starts after the range, null if there
     * is none. Its {@code setValue} writes the map.
     */
    private Int2ObjectMap.@Nullable Entry<V> highestEntry() {
        if (isRangeEmpty()) {
            return null;
        }
        final ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entries = entriesAfter(lastBound());
        return entries.hasPrevious() ? entries.previous() : null;
    }

    /**
     * A snapshot of the entry whose {@code setValue} throws; null for null.
     */
    private Int2ObjectMap.@Nullable Entry<V> detached(Int2ObjectMap.@Nullable Entry<V> entry) {
        if (entry == null) {
            return null;
        }
        return new AbstractInt2ObjectMap.BasicEntry<V>(entry.getIntKey(), entry.getValue());
    }

    Int2ObjectMap.Entry<V> requiredFirstEntry() {
        return required(lowestEntry());
    }

    Int2ObjectMap.Entry<V> requiredLastEntry() {
        return required(highestEntry());
    }

    private Int2ObjectMap.Entry<V> required(Int2ObjectMap.@Nullable Entry<V> entry) {
        if (entry == null) {
            throw new NoSuchElementException("the map is empty");
        }
        return entry;
    }

    /**
     * Returns a detached snapshot of the entry of the lowest key, null if there is none; what
     * {@code SortedMap.firstEntry()} returns from Java 21.
     */
    public Map.@Nullable Entry<Integer, V> firstEntry() {
        return detached(lowestEntry());
    }

    /**
     * Returns a detached snapshot of the entry of the highest key, null if there is none.
     */
    public Map.@Nullable Entry<Integer, V> lastEntry() {
        return detached(highestEntry());
    }

    /**
     * Removes the entry of the lowest key of the range in one atomic operation and returns it, null if there is none.
     */
    public Map.@Nullable Entry<Integer, V> pollFirstEntry() {
        return isRangeEmpty() ? null : map.pollFirstBetween(firstKey, lastBound());
    }

    /**
     * Removes the entry of the highest key of the range in one atomic operation and returns it, null if there is none.
     */
    public Map.@Nullable Entry<Integer, V> pollLastEntry() {
        return isRangeEmpty() ? null : map.pollLastBetween(firstKey, lastBound());
    }

    Int2ObjectMap.Entry<V> removeFirstEntry() {
        return required(isRangeEmpty() ? null : map.pollFirstBetween(firstKey, lastBound()));
    }

    Int2ObjectMap.Entry<V> removeLastEntry() {
        return required(isRangeEmpty() ? null : map.pollLastBetween(firstKey, lastBound()));
    }

    @Override
    @Nullable
    public IntComparator comparator() {
        return null;
    }

    // ---- iterators: weakly consistent ----

    private Int2ObjectSkipListMapWalk walkFrom(int gapKey, boolean afterGapKey) {
        return map.newWalk(firstKey, lastBound(), gapKey, afterGapKey);
    }

    IntBidirectionalIterator keyIterator() {
        return keyIteratorAt(firstKey, false);
    }

    IntBidirectionalIterator keyIteratorAfter(int fromKey) {
        return keyIteratorAt(fromKey, true);
    }

    private IntBidirectionalIterator keyIteratorAt(int gapKey, boolean afterGapKey) {
        if (isRangeEmpty()) {
            return IntIterators.EMPTY_ITERATOR;
        }
        return new Int2ObjectSortedMapKeyIterator(walkFrom(gapKey, afterGapKey));
    }

    ObjectIterator<V> valueIterator() {
        if (isRangeEmpty()) {
            return ObjectIterators.emptyIterator();
        }
        return new Int2ObjectSortedMapValueIterator<>(walkFrom(firstKey, false));
    }

    ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entries() {
        return entriesAt(firstKey, false);
    }

    ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entriesAfter(int fromKey) {
        return entriesAt(fromKey, true);
    }

    private ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entriesAt(int gapKey, boolean afterGapKey) {
        if (isRangeEmpty()) {
            return noEntries();
        }
        return new Int2ObjectSortedMapEntryIterator<>(map, walkFrom(gapKey, afterGapKey));
    }

    ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> fastEntries() {
        return fastEntriesAt(firstKey, false);
    }

    ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> fastEntriesAfter(int fromKey) {
        return fastEntriesAt(fromKey, true);
    }

    private ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> fastEntriesAt(int gapKey, boolean afterGapKey) {
        if (isRangeEmpty()) {
            return noEntries();
        }
        return new Int2ObjectSortedMapFastEntryIterator<>(map, walkFrom(gapKey, afterGapKey));
    }

    private ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> noEntries() {
        final ObjectSortedSet<Int2ObjectMap.Entry<V>> none = ObjectSortedSets.emptySet();
        return none.iterator();
    }

    // ---- collections and views of this view ----

    @Override
    public IntSortedSet keySet() {
        return new Int2ObjectSortedMapKeySet(this);
    }

    @Override
    public ObjectCollection<V> values() {
        return new Int2ObjectSortedMapValues<>(this);
    }

    @Override
    public Int2ObjectSortedMap.FastSortedEntrySet<V> int2ObjectEntrySet() {
        return new Int2ObjectSortedMapEntrySet<>(this);
    }

    @Override
    public Int2ObjectSortedMap<V> subMap(int fromKey, int toKey) {
        final int newFirst = Math.max(fromKey, firstKey);
        final int newEnd = cutEnd(toKey);
        final boolean keepsStart = boundedBelow && newFirst == firstKey;
        final boolean keepsEnd = bounded && newEnd == endKey;
        if (keepsStart && keepsEnd) {
            return this;
        }
        requireInside(newFirst, newEnd);
        return new Int2ObjectSortedMapView<>(map, newFirst, true, newEnd, true);
    }

    @Override
    public Int2ObjectSortedMap<V> headMap(int toKey) {
        if (bounded && toKey >= endKey) {
            return this;
        }
        requireInside(firstKey, toKey);
        return new Int2ObjectSortedMapView<>(map, firstKey, boundedBelow, toKey, true);
    }

    @Override
    public Int2ObjectSortedMap<V> tailMap(int fromKey) {
        if (boundedBelow && fromKey <= firstKey) {
            return this;
        }
        if (bounded) {
            requireInside(fromKey, endKey);
        }
        return new Int2ObjectSortedMapView<>(map, fromKey, true, endKey, bounded);
    }

    private int cutEnd(int toKey) {
        return bounded ? Math.min(toKey, endKey) : toKey;
    }

    private void requireInside(int newFirst, int newEnd) {
        if (newFirst > newEnd) {
            throw new IllegalArgumentException(
                    "the start (" + newFirst + ") is greater than the end (" + newEnd + ") within the range");
        }
    }

    // ---- the compute family of fastutil: a key with a null value is present ----

    /**
     * If the key is not in the map, enters the function's result, which may be null; returns the value of the key
     * afterwards. The function runs at most once, outside any lock, and its result is discarded if another thread
     * enters the key meanwhile.
     */
    @Override
    public V computeIfAbsent(int key, IntFunction<? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        if (isInRange(key)) {
            return map.computeIfAbsent(key, mappingFunction);
        }
        return resultOrDefault(changeEntry(key, current -> StoredNull.stored(mappingFunction.apply(key))));
    }

    /**
     * If the key is not in the map and the function contains it, enters the function's value, which may be null;
     * returns the value of the key afterwards, or the default return value if the key stays absent. The function is
     * asked at most once, outside any lock, and its value is discarded if another thread enters the key meanwhile.
     */
    @Override
    public V computeIfAbsent(int key, Int2ObjectFunction<? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        if (isInRange(key)) {
            return resultOrDefault(map.computeStoredIfAbsent(key, each -> storedMappedBy(mappingFunction, each)));
        }
        return resultOrDefault(changeEntry(key, current -> storedMappedBy(mappingFunction, key)));
    }

    /**
     * If the key is in the map, with a null value too, replaces its value by the function's result, or removes the key
     * if the result is null; returns the new value, or the default return value if the key was absent or was removed.
     * The function runs again if another thread writes the key first.
     */
    @Override
    public V computeIfPresent(int key,
            BiFunction<? super Integer, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return resultOrDefault(changeEntry(key, current -> current == null
                ? null
                : remappingFunction.apply(key, StoredNull.value(current))));
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent or has a null
     * value; a null result removes the key or leaves it absent. Returns the new value, or the default return value if
     * the key has none afterwards. The function runs again if another thread writes the key first.
     */
    @Override
    public V compute(int key,
            BiFunction<? super Integer, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        return resultOrDefault(computeStored(key, remappingFunction));
    }

    /**
     * If the key is not in the map, enters {@code value}; otherwise replaces its value, which may be null, by the
     * function's result applied to the old value and {@code value}, or removes the key if the result is null. Returns
     * the new value, or the default return value if the key was removed. The function runs again if another thread
     * writes the key first.
     *
     * @throws NullPointerException if the function or the value is null
     */
    @Override
    public V merge(int key, V value,
            BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        Objects.requireNonNull(value, "value");
        return resultOrDefault(changeEntry(key, current -> current == null
                ? value
                : remappingFunction.apply(StoredNull.value(current), value)));
    }

    // ---- the boxed methods of java.util.Map: a null value counts as absent where the defaults of Map say so ----

    /**
     * Associates the value, which may be null, with the key and returns the value the key had, null if it had none.
     * Nothing changes if the key is null.
     *
     * @throws NullPointerException if the key is null
     */
    @Override
    @Deprecated
    @Nullable
    public V put(Integer key, V value) {
        Objects.requireNonNull(key, "key");
        final Object replacement = StoredNull.stored(value);
        return StoredNull.value(previousStoredOf(key, current -> replacement));
    }

    /**
     * Returns the value of the key, null if the key is not in the map or is null; one lock-free lookup.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Integer}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public V get(@Nullable Object key) {
        if (key == null) {
            return null;
        }
        return StoredNull.value(storedValueOfKey(castToBoxedKey(key)));
    }

    /**
     * Returns the value of the key, or {@code defaultValue} if the key is not in the map or is null; one lock-free
     * lookup.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Integer}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public V getOrDefault(@Nullable Object key, @Nullable V defaultValue) {
        if (key == null) {
            return defaultValue;
        }
        final Object found = storedValueOfKey(castToBoxedKey(key));
        return found == null ? defaultValue : StoredNull.value(found);
    }

    /**
     * Removes the key and returns the value it had, null if it had none or the key is null.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Integer}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public V remove(@Nullable Object key) {
        if (key == null) {
            return null;
        }
        return StoredNull.value(previousStoredOf(castToBoxedKey(key), current -> null));
    }

    /**
     * Associates the value with the key if the key has no value or a null one; returns the value the key had, null if
     * it had none. Atomic.
     *
     * @throws NullPointerException if the key is null
     */
    @Override
    @Deprecated
    @Nullable
    public V putIfAbsent(Integer key, V value) {
        Objects.requireNonNull(key, "key");
        return StoredNull.value(previousStoredOf(key,
                current -> holdsValue(current) ? current : StoredNull.stored(value)));
    }

    /**
     * Removes the key if it is mapped to a value equal to the given one, which may be null; returns whether it was
     * removed. A null key is not in the map. Atomic.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Integer}, as in fastutil's maps
     */
    @Override
    @Deprecated
    public boolean remove(@Nullable Object key, @Nullable Object value) {
        if (key == null) {
            return false;
        }
        final Integer typedKey = castToBoxedKey(key);
        return remove(typedKey.intValue(), value);
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is equal to {@code oldValue}, which may be null; returns
     * whether it was replaced. Atomic. A null key matches nothing and gives false.
     */
    @Override
    @Deprecated
    public boolean replace(Integer key, V oldValue, V newValue) {
        if (key == null) {
            return false;
        }
        return replace(key.intValue(), oldValue, newValue);
    }

    /**
     * Replaces the value of the key if it has one; returns the value it had, null if it had none or the key is null.
     * Atomic.
     */
    @Override
    @Deprecated
    @Nullable
    public V replace(Integer key, V value) {
        if (key == null) {
            return null;
        }
        return StoredNull.value(previousStoredOf(key,
                current -> current == null ? null : StoredNull.stored(value)));
    }

    /**
     * If the key has no value, or a null one, enters the function's result unless it is null; returns the value of the
     * key afterwards, null if there is none. The function takes no lock and may run more than once if another thread
     * writes the key meanwhile. As in fastutil's maps, a null key is given to the function, and the call fails if the
     * function returns a value for it.
     *
     * @throws NullPointerException if the function is null, or the key is null and the function returns a value
     */
    @Override
    @Deprecated
    @Nullable
    public V computeIfAbsent(Integer key, Function<? super Integer, ? extends @Nullable V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        if (key == null) {
            return resultForNullKey(mappingFunction.apply(key));
        }
        return StoredNull.value(changeEntry(key, current -> holdsValue(current)
                ? current
                : mappedOrCurrent(mappingFunction.apply(key), current)));
    }

    /**
     * If the key has a value that is not null, replaces it by the function's result, or removes the key if the result
     * is null; returns the new value, null if there is none or the key is null. The function runs again if another
     * thread writes the key first.
     *
     * @throws NullPointerException if the function is null
     */
    @Override
    @Deprecated
    @Nullable
    public V computeIfPresent(Integer key,
            BiFunction<? super Integer, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (key == null) {
            return null;
        }
        final int typedKey = key.intValue();
        return StoredNull.value(changeEntry(typedKey, current -> holdsValue(current)
                ? remappingFunction.apply(key, StoredNull.value(current))
                : current));
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent or has a null
     * value; a null result removes the key or leaves it absent. Returns the new value, null if there is none. The
     * function runs again if another thread writes the key first. As in fastutil's maps, a null key is given to the
     * function with a null value, and the call fails if the function returns a value for it.
     *
     * @throws NullPointerException if the function is null, or the key is null and the function returns a value
     */
    @Override
    @Deprecated
    @Nullable
    public V compute(Integer key,
            BiFunction<? super Integer, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (key == null) {
            return resultForNullKey(remappingFunction.apply(key, null));
        }
        return StoredNull.value(computeStored(key, remappingFunction));
    }

    /**
     * If the key has no value, or a null one, enters {@code value}; otherwise replaces its value by the function's
     * result applied to the old value and {@code value}, or removes the key if the result is null. Returns the new
     * value, null if the key was removed. The function runs again if another thread writes the key first.
     *
     * @throws NullPointerException if the function, the key or the value is null
     */
    @Override
    @Deprecated
    @Nullable
    public V merge(Integer key, V value,
            BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(key, "key");
        final int typedKey = key.intValue();
        return StoredNull.value(changeEntry(typedKey, current -> holdsValue(current)
                ? remappingFunction.apply(StoredNull.value(current), value)
                : value));
    }

    /**
     * Casts the key of a method of {@code Map} that takes an {@code Object} to the boxed key type, which is what
     * fastutil's maps do: a key of another type throws {@code ClassCastException}. The type system cannot express it.
     */
    private static Integer castToBoxedKey(Object key) {
        return (Integer) key;
    }

    /**
     * The result of {@code computeIfAbsent} and {@code compute} for a null key whose function returned
     * {@code result}: the defaults of {@code Map} find no value, call the function with the null key and fail when
     * they put a result that is not null; a null result is returned as it is.
     */
    @Nullable
    private V resultForNullKey(@Nullable V result) {
        if (result != null) {
            throw new NullPointerException("key must not be null");
        }
        return null;
    }

    // ---- the shapes the compute family shares, each one call of changeEntry ----

    /**
     * The stored result of {@code compute}: the new value, or null if the key has none afterwards. A result of null
     * from the function is passed on as it is, which removes the key.
     */
    @Nullable
    private Object computeStored(int key,
            BiFunction<? super Integer, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return changeEntry(key, current -> remappingFunction.apply(key, StoredNull.value(current)));
    }

    /**
     * Applies the change to the stored value of the key in one atomic call and returns what the key had before it, null
     * if it had none.
     */
    @Nullable
    private Object previousStoredOf(int key, UnaryOperator<@Nullable Object> change) {
        final AtomicReference<@Nullable Object> previous = new AtomicReference<>();
        changeEntry(key, current -> {
            previous.set(current);
            return change.apply(current);
        });
        return previous.get();
    }

    /**
     * The result of the mapping function of the boxed {@code computeIfAbsent} for a key without a value: the result
     * itself if it is not null, otherwise what the key had, so that a null result changes nothing.
     */
    @Nullable
    private static Object mappedOrCurrent(@Nullable Object mapped, @Nullable Object current) {
        return mapped == null ? current : mapped;
    }

    /**
     * Returns the stored form of the function's value for the key, or null if the function has none for it.
     */
    @Nullable
    private static Object storedMappedBy(Int2ObjectFunction<?> function, int key) {
        if (function.containsKey(key)) {
            return StoredNull.stored(function.get(key));
        }
        return null;
    }

    /**
     * Returns whether the stored form, which is null for an absent key, is a value that is not null.
     */
    private static boolean holdsValue(@Nullable Object stored) {
        return stored != null && StoredNull.value(stored) != null;
    }

    // ---- equals, hashCode, toString ----

    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof Int2ObjectMap<?> that) {
            return sameEntriesAsPrimitiveMap(that);
        }
        return other instanceof Map<?, ?> that && sameEntriesAsMap(that);
    }

    private boolean sameEntriesAsPrimitiveMap(Int2ObjectMap<?> that) {
        if (size() != that.size()) {
            return false;
        }
        final ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entries = fastEntries();
        while (entries.hasNext()) {
            final Int2ObjectMap.Entry<V> entry = entries.next();
            final int key = entry.getIntKey();
            if (!that.containsKey(key) || !Objects.equals(entry.getValue(), that.get(key))) {
                return false;
            }
        }
        return true;
    }

    private boolean sameEntriesAsMap(Map<?, ?> that) {
        if (size() != that.size()) {
            return false;
        }
        for (final Map.Entry<?, ?> entry : that.entrySet()) {
            if (!(entry.getKey() instanceof Integer key
                    && containsKeyWithStored(key, StoredNull.stored(entry.getValue())))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int total = 0;
        final ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entries = fastEntries();
        while (entries.hasNext()) {
            total += entries.next().hashCode();
        }
        return total;
    }

    /**
     * Returns {@code {key=>value, key=>value}} in ascending order of the keys, with {@code (this map)} for a value that
     * is this map.
     */
    @Override
    public String toString() {
        return textWithSelf(this);
    }

    /**
     * The text of {@link #toString()}, with {@code (this map)} for a value that is the given object: this view, or the
     * map when the view of the whole range writes the map's text.
     */
    String textWithSelf(Object self) {
        final StringBuilder text = new StringBuilder("{");
        final ObjectBidirectionalIterator<Int2ObjectMap.Entry<V>> entries = fastEntries();
        while (entries.hasNext()) {
            appendEntry(text, entries.next(), self);
        }
        return text.append('}').toString();
    }

    private void appendEntry(StringBuilder text, Int2ObjectMap.Entry<V> entry, Object self) {
        if (text.length() > 1) {
            text.append(", ");
        }
        final Object value = entry.getValue();
        final String valueText = value == self ? "(this map)" : String.valueOf(value);
        text.append(entry.getIntKey()).append("=>").append(valueText);
    }
}
