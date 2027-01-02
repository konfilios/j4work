// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.AbstractLong2ObjectMap;
import it.unimi.dsi.fastutil.longs.AbstractLong2ObjectSortedMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectSortedMap;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongIterators;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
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
import java.util.function.LongFunction;
import java.util.function.UnaryOperator;
import org.jspecify.annotations.Nullable;

/**
 * A live view of the entries of a {@link FastutilLong2ObjectConcurrentSkipListMap} whose keys are from
 * {@code firstKey}, inclusive, to {@code endKey}, exclusive, or without an upper bound; what {@code subMap},
 * {@code headMap} and {@code tailMap} return. A view without a lower bound has the smallest {@code long} as its first
 * key, and a view without both bounds stands for the whole map. The view holds no entries: it reads and writes the map,
 * and its traversals are weakly consistent. It is also the one place for the logic that the map itself delegates to:
 * the boxed methods, the compute family, the traversals and the collections.
 *
 * <p>A view of a view behaves as in fastutil's {@code Long2ObjectRBTreeMap}: bounds that reach past the view are cut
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
class Long2ObjectSortedMapView<V extends @Nullable Object> extends AbstractLong2ObjectSortedMap<V>
        implements Serializable {

    private static final long serialVersionUID = 1L;

    private final FastutilLong2ObjectConcurrentSkipListMap<V> map;

    /**
     * The inclusive lower bound, the smallest value of the type when the view has none.
     */
    private final long firstKey;

    /**
     * Whether a lower bound was given. It changes no content, since a given bound may be the smallest value; fastutil
     * returns a view itself, and not a new one, only from a bound that was given.
     */
    private final boolean boundedBelow;

    /**
     * The exclusive upper bound; it has no meaning when the view is not bounded.
     */
    private final long endKey;

    private final boolean bounded;

    Long2ObjectSortedMapView(
            FastutilLong2ObjectConcurrentSkipListMap<V> map, long firstKey, boolean boundedBelow, long endKey,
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
        return !bounded && firstKey == Long.MIN_VALUE;
    }

    private boolean isRangeEmpty() {
        return bounded && firstKey >= endKey;
    }

    /**
     * Returns the inclusive upper bound. It has a meaning only when the range is not empty, which also keeps the
     * subtraction from passing the smallest value.
     */
    private long lastBound() {
        return bounded ? endKey - 1 : Long.MAX_VALUE;
    }

    private boolean isInRange(long key) {
        return key >= firstKey && (!bounded || key < endKey);
    }

    private IllegalArgumentException outsideRange(long key) {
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
    Object changeEntry(long key, UnaryOperator<@Nullable Object> change) {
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
    private Object storedValueOfKey(long key) {
        return isInRange(key) ? map.storedValueOfKey(key) : null;
    }

    boolean containsKeyWithStored(long key, Object stored) {
        final Object found = storedValueOfKey(key);
        return found != null && found.equals(stored);
    }

    boolean removeKeyIfPresent(long key) {
        return isInRange(key) && map.removeKeyIfPresent(key);
    }

    /**
     * Removes one entry of the range whose value equals the stored value, only if its key still has the value.
     */
    boolean removeOneValue(Object stored) {
        if (isRangeEmpty()) {
            return false;
        }
        final Long2ObjectSkipListMapWalk walk = walkFrom(firstKey, false);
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
    public V get(long key) {
        return getOrDefault(key, defaultReturnValue());
    }

    @Override
    public V getOrDefault(long key, V defaultValue) {
        return isInRange(key) ? map.getOrDefault(key, defaultValue) : defaultValue;
    }

    @Override
    public boolean containsKey(long key) {
        return isInRange(key) && map.containsKey(key);
    }

    /**
     * Associates the value with the key.
     *
     * @throws IllegalArgumentException if the key is outside the range
     */
    @Override
    public V put(long key, V value) {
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
    public V putIfAbsent(long key, V value) {
        if (!isInRange(key)) {
            throw outsideRange(key);
        }
        return resultOrDefault(map.putStored(key, StoredNull.stored(value), true));
    }

    @Override
    public V remove(long key) {
        return isInRange(key) ? resultOrDefault(map.removeStored(key)) : defaultReturnValue();
    }

    @Override
    public boolean remove(long key, @Nullable Object value) {
        return isInRange(key) && map.remove(key, value);
    }

    @Override
    public V replace(long key, V value) {
        return isInRange(key)
                ? resultOrDefault(map.replaceStored(key, StoredNull.stored(value)))
                : defaultReturnValue();
    }

    @Override
    public boolean replace(long key, V oldValue, V newValue) {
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
    public void putAll(Map<? extends Long, ? extends V> source) {
        if (source instanceof Long2ObjectMap<?> primitiveMap) {
            putPrimitiveEntries(primitiveMap);
            return;
        }
        for (final Map.Entry<? extends Long, ? extends V> entry : source.entrySet()) {
            putStoredEntry(entry.getKey().longValue(), StoredNull.stored(entry.getValue()));
        }
    }

    private void putPrimitiveEntries(Long2ObjectMap<?> source) {
        for (final Long2ObjectMap.Entry<?> entry : Long2ObjectMaps.fastIterable(source)) {
            putStoredEntry(entry.getLongKey(), StoredNull.stored(entry.getValue()));
        }
    }

    private void putStoredEntry(long key, Object stored) {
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
    public void replaceAll(BiFunction<? super Long, ? super V, ? extends V> function) {
        Objects.requireNonNull(function, "function");
        final LongBidirectionalIterator keys = keyIterator();
        while (keys.hasNext()) {
            replaceValueOf(keys.nextLong(), function);
        }
    }

    private void replaceValueOf(long key, BiFunction<? super Long, ? super V, ? extends V> function) {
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
    public long firstLongKey() {
        return requiredFirstEntry().getLongKey();
    }

    @Override
    public long lastLongKey() {
        return requiredLastEntry().getLongKey();
    }

    /**
     * The entry of the lowest key of the range by one step of a cursor, null if there is none. Its {@code setValue}
     * writes the map, as that of an entry of the iterator.
     */
    private Long2ObjectMap.@Nullable Entry<V> lowestEntry() {
        final ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> entries = entries();
        return entries.hasNext() ? entries.next() : null;
    }

    /**
     * The entry of the highest key of the range by one step back of a cursor that starts after the range, null if there
     * is none. Its {@code setValue} writes the map.
     */
    private Long2ObjectMap.@Nullable Entry<V> highestEntry() {
        if (isRangeEmpty()) {
            return null;
        }
        final ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> entries = entriesAfter(lastBound());
        return entries.hasPrevious() ? entries.previous() : null;
    }

    /**
     * A snapshot of the entry whose {@code setValue} throws; null for null.
     */
    private Long2ObjectMap.@Nullable Entry<V> detached(Long2ObjectMap.@Nullable Entry<V> entry) {
        if (entry == null) {
            return null;
        }
        return new AbstractLong2ObjectMap.BasicEntry<V>(entry.getLongKey(), entry.getValue());
    }

    Long2ObjectMap.Entry<V> requiredFirstEntry() {
        return required(lowestEntry());
    }

    Long2ObjectMap.Entry<V> requiredLastEntry() {
        return required(highestEntry());
    }

    private Long2ObjectMap.Entry<V> required(Long2ObjectMap.@Nullable Entry<V> entry) {
        if (entry == null) {
            throw new NoSuchElementException("the map is empty");
        }
        return entry;
    }

    /**
     * Returns a detached snapshot of the entry of the lowest key, null if there is none; what
     * {@code SortedMap.firstEntry()} returns from Java 21.
     */
    public Map.@Nullable Entry<Long, V> firstEntry() {
        return detached(lowestEntry());
    }

    /**
     * Returns a detached snapshot of the entry of the highest key, null if there is none.
     */
    public Map.@Nullable Entry<Long, V> lastEntry() {
        return detached(highestEntry());
    }

    /**
     * Removes the entry of the lowest key of the range in one atomic operation and returns it, null if there is none.
     */
    public Map.@Nullable Entry<Long, V> pollFirstEntry() {
        return isRangeEmpty() ? null : map.pollFirstBetween(firstKey, lastBound());
    }

    /**
     * Removes the entry of the highest key of the range in one atomic operation and returns it, null if there is none.
     */
    public Map.@Nullable Entry<Long, V> pollLastEntry() {
        return isRangeEmpty() ? null : map.pollLastBetween(firstKey, lastBound());
    }

    Long2ObjectMap.Entry<V> removeFirstEntry() {
        return required(isRangeEmpty() ? null : map.pollFirstBetween(firstKey, lastBound()));
    }

    Long2ObjectMap.Entry<V> removeLastEntry() {
        return required(isRangeEmpty() ? null : map.pollLastBetween(firstKey, lastBound()));
    }

    @Override
    @Nullable
    public LongComparator comparator() {
        return null;
    }

    // ---- iterators: weakly consistent ----

    private Long2ObjectSkipListMapWalk walkFrom(long gapKey, boolean afterGapKey) {
        return map.newWalk(firstKey, lastBound(), gapKey, afterGapKey);
    }

    LongBidirectionalIterator keyIterator() {
        return keyIteratorAt(firstKey, false);
    }

    LongBidirectionalIterator keyIteratorAfter(long fromKey) {
        return keyIteratorAt(fromKey, true);
    }

    private LongBidirectionalIterator keyIteratorAt(long gapKey, boolean afterGapKey) {
        if (isRangeEmpty()) {
            return LongIterators.EMPTY_ITERATOR;
        }
        return new Long2ObjectSortedMapKeyIterator(walkFrom(gapKey, afterGapKey));
    }

    ObjectIterator<V> valueIterator() {
        if (isRangeEmpty()) {
            return ObjectIterators.emptyIterator();
        }
        return new Long2ObjectSortedMapValueIterator<>(walkFrom(firstKey, false));
    }

    ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> entries() {
        return entriesAt(firstKey, false);
    }

    ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> entriesAfter(long fromKey) {
        return entriesAt(fromKey, true);
    }

    private ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> entriesAt(long gapKey, boolean afterGapKey) {
        if (isRangeEmpty()) {
            return noEntries();
        }
        return new Long2ObjectSortedMapEntryIterator<>(map, walkFrom(gapKey, afterGapKey));
    }

    ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> fastEntries() {
        return fastEntriesAt(firstKey, false);
    }

    ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> fastEntriesAfter(long fromKey) {
        return fastEntriesAt(fromKey, true);
    }

    private ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> fastEntriesAt(long gapKey, boolean afterGapKey) {
        if (isRangeEmpty()) {
            return noEntries();
        }
        return new Long2ObjectSortedMapFastEntryIterator<>(map, walkFrom(gapKey, afterGapKey));
    }

    private ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> noEntries() {
        final ObjectSortedSet<Long2ObjectMap.Entry<V>> none = ObjectSortedSets.emptySet();
        return none.iterator();
    }

    // ---- collections and views of this view ----

    @Override
    public LongSortedSet keySet() {
        return new Long2ObjectSortedMapKeySet(this);
    }

    @Override
    public ObjectCollection<V> values() {
        return new Long2ObjectSortedMapValues<>(this);
    }

    @Override
    public Long2ObjectSortedMap.FastSortedEntrySet<V> long2ObjectEntrySet() {
        return new Long2ObjectSortedMapEntrySet<>(this);
    }

    @Override
    public Long2ObjectSortedMap<V> subMap(long fromKey, long toKey) {
        final long newFirst = Math.max(fromKey, firstKey);
        final long newEnd = cutEnd(toKey);
        final boolean keepsStart = boundedBelow && newFirst == firstKey;
        final boolean keepsEnd = bounded && newEnd == endKey;
        if (keepsStart && keepsEnd) {
            return this;
        }
        requireInside(newFirst, newEnd);
        return new Long2ObjectSortedMapView<>(map, newFirst, true, newEnd, true);
    }

    @Override
    public Long2ObjectSortedMap<V> headMap(long toKey) {
        if (bounded && toKey >= endKey) {
            return this;
        }
        requireInside(firstKey, toKey);
        return new Long2ObjectSortedMapView<>(map, firstKey, boundedBelow, toKey, true);
    }

    @Override
    public Long2ObjectSortedMap<V> tailMap(long fromKey) {
        if (boundedBelow && fromKey <= firstKey) {
            return this;
        }
        if (bounded) {
            requireInside(fromKey, endKey);
        }
        return new Long2ObjectSortedMapView<>(map, fromKey, true, endKey, bounded);
    }

    private long cutEnd(long toKey) {
        return bounded ? Math.min(toKey, endKey) : toKey;
    }

    private void requireInside(long newFirst, long newEnd) {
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
    public V computeIfAbsent(long key, LongFunction<? extends V> mappingFunction) {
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
    public V computeIfAbsent(long key, Long2ObjectFunction<? extends V> mappingFunction) {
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
    public V computeIfPresent(long key,
            BiFunction<? super Long, ? super V, ? extends @Nullable V> remappingFunction) {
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
    public V compute(long key,
            BiFunction<? super Long, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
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
    public V merge(long key, V value,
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
    public V put(Long key, V value) {
        Objects.requireNonNull(key, "key");
        final Object replacement = StoredNull.stored(value);
        return StoredNull.value(previousStoredOf(key, current -> replacement));
    }

    /**
     * Returns the value of the key, null if the key is not in the map or is null; one lock-free lookup.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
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
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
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
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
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
    public V putIfAbsent(Long key, V value) {
        Objects.requireNonNull(key, "key");
        return StoredNull.value(previousStoredOf(key,
                current -> holdsValue(current) ? current : StoredNull.stored(value)));
    }

    /**
     * Removes the key if it is mapped to a value equal to the given one, which may be null; returns whether it was
     * removed. A null key is not in the map. Atomic.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
     */
    @Override
    @Deprecated
    public boolean remove(@Nullable Object key, @Nullable Object value) {
        if (key == null) {
            return false;
        }
        final Long typedKey = castToBoxedKey(key);
        return remove(typedKey.longValue(), value);
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is equal to {@code oldValue}, which may be null; returns
     * whether it was replaced. Atomic. A null key matches nothing and gives false.
     */
    @Override
    @Deprecated
    public boolean replace(Long key, V oldValue, V newValue) {
        if (key == null) {
            return false;
        }
        return replace(key.longValue(), oldValue, newValue);
    }

    /**
     * Replaces the value of the key if it has one; returns the value it had, null if it had none or the key is null.
     * Atomic.
     */
    @Override
    @Deprecated
    @Nullable
    public V replace(Long key, V value) {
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
    public V computeIfAbsent(Long key, Function<? super Long, ? extends @Nullable V> mappingFunction) {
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
    public V computeIfPresent(Long key,
            BiFunction<? super Long, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (key == null) {
            return null;
        }
        final long typedKey = key.longValue();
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
    public V compute(Long key,
            BiFunction<? super Long, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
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
    public V merge(Long key, V value,
            BiFunction<? super V, ? super V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(key, "key");
        final long typedKey = key.longValue();
        return StoredNull.value(changeEntry(typedKey, current -> holdsValue(current)
                ? remappingFunction.apply(StoredNull.value(current), value)
                : value));
    }

    /**
     * Casts the key of a method of {@code Map} that takes an {@code Object} to the boxed key type, which is what
     * fastutil's maps do: a key of another type throws {@code ClassCastException}. The type system cannot express it.
     */
    private static Long castToBoxedKey(Object key) {
        return (Long) key;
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
    private Object computeStored(long key,
            BiFunction<? super Long, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return changeEntry(key, current -> remappingFunction.apply(key, StoredNull.value(current)));
    }

    /**
     * Applies the change to the stored value of the key in one atomic call and returns what the key had before it, null
     * if it had none.
     */
    @Nullable
    private Object previousStoredOf(long key, UnaryOperator<@Nullable Object> change) {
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
    private static Object storedMappedBy(Long2ObjectFunction<?> function, long key) {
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
        if (other instanceof Long2ObjectMap<?> that) {
            return sameEntriesAsPrimitiveMap(that);
        }
        return other instanceof Map<?, ?> that && sameEntriesAsMap(that);
    }

    private boolean sameEntriesAsPrimitiveMap(Long2ObjectMap<?> that) {
        if (size() != that.size()) {
            return false;
        }
        final ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> entries = fastEntries();
        while (entries.hasNext()) {
            final Long2ObjectMap.Entry<V> entry = entries.next();
            final long key = entry.getLongKey();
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
            if (!(entry.getKey() instanceof Long key
                    && containsKeyWithStored(key, StoredNull.stored(entry.getValue())))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int total = 0;
        final ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> entries = fastEntries();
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
        final ObjectBidirectionalIterator<Long2ObjectMap.Entry<V>> entries = fastEntries();
        while (entries.hasNext()) {
            appendEntry(text, entries.next(), self);
        }
        return text.append('}').toString();
    }

    private void appendEntry(StringBuilder text, Long2ObjectMap.Entry<V> entry, Object self) {
        if (text.length() > 1) {
            text.append(", ");
        }
        final Object value = entry.getValue();
        final String valueText = value == self ? "(this map)" : String.valueOf(value);
        text.append(entry.getLongKey()).append("=>").append(valueText);
    }
}
