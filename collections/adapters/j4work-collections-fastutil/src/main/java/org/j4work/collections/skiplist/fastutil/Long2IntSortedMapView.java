// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.AbstractLong2IntMap;
import it.unimi.dsi.fastutil.longs.AbstractLong2IntSortedMap;
import it.unimi.dsi.fastutil.longs.Long2IntFunction;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntSortedMap;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongIterators;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntIterators;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectSortedSets;
import java.io.Serializable;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.LongToIntFunction;
import java.util.function.IntBinaryOperator;
import java.util.function.UnaryOperator;
import org.jspecify.annotations.Nullable;

/**
 * A live view of the entries of a {@link FastutilLong2IntConcurrentSkipListMap} whose keys are from
 * {@code firstKey}, inclusive, to {@code endKey}, exclusive, or without an upper bound; what {@code subMap},
 * {@code headMap} and {@code tailMap} return. A view without a lower bound has the smallest {@code long} as its first
 * key, and a view without both bounds stands for the whole map. The view holds no entries: it reads and writes the map,
 * and its traversals are weakly consistent. It is also the one place for the logic that the map itself delegates to:
 * the boxed methods, the compute family, the traversals and the collections.
 *
 * <p>A view of a view behaves as in fastutil's {@code Long2IntRBTreeMap}: bounds that reach past the view are cut
 * to it, and a range that lies wholly beyond it, or is inverted after the cut, is rejected. A key outside the range is
 * absent: reads and removals find nothing, a function is called as for an absent key, and only a store is refused with
 * {@code IllegalArgumentException}. The default return value of a new view is that of the map; it is then the view's
 * own. Bounds that do not narrow a view give the view itself, with its default return value, as in fastutil.
 *
 * <p>The view is {@code Serializable}, as fastutil's is: what is written is the whole map, the bounds and the default
 * return value. A view of a map that has no serial form cannot be written.
 */
class Long2IntSortedMapView extends AbstractLong2IntSortedMap implements Serializable {

    private static final long serialVersionUID = 1L;

    private final FastutilLong2IntConcurrentSkipListMap map;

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

    Long2IntSortedMapView(
            FastutilLong2IntConcurrentSkipListMap map, long firstKey, boolean boundedBelow, long endKey,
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
     * Applies the change to the value of the key, an empty optional if the key is absent, and returns the result. In
     * the range it is one atomic call of the map, which may run the change again when another thread was first. Outside
     * the range the change is applied to an empty optional, and a result that would be stored is refused.
     *
     * @throws IllegalArgumentException if the key is outside the range and the result is present
     */
    OptionalInt changeEntry(long key, UnaryOperator<OptionalInt> change) {
        if (isInRange(key)) {
            return map.changeEntryOf(key, change);
        }
        if (change.apply(OptionalInt.empty()).isPresent()) {
            throw outsideRange(key);
        }
        return OptionalInt.empty();
    }

    /**
     * The value of the key in the range, an empty optional if there is none; one lock-free lookup.
     */
    private OptionalInt valueOfKey(long key) {
        return isInRange(key) ? map.valueOfKey(key) : OptionalInt.empty();
    }

    boolean containsKeyWithValue(long key, int value) {
        final OptionalInt found = valueOfKey(key);
        return found.isPresent()
                && FastutilLong2IntConcurrentSkipListMap.sameValue(found.getAsInt(), value);
    }

    boolean removeKeyIfPresent(long key) {
        return isInRange(key) && map.removeKeyIfPresent(key);
    }

    // ---- reads and writes of one key ----

    @Override
    public int get(long key) {
        return getOrDefault(key, defaultReturnValue());
    }

    @Override
    public int getOrDefault(long key, int defaultValue) {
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
    public int put(long key, int value) {
        if (!isInRange(key)) {
            throw outsideRange(key);
        }
        return map.putReturning(key, value, false, defaultReturnValue());
    }

    /**
     * Associates the value with the key if the key is not in the map.
     *
     * @throws IllegalArgumentException if the key is outside the range
     */
    @Override
    public int putIfAbsent(long key, int value) {
        if (!isInRange(key)) {
            throw outsideRange(key);
        }
        return map.putReturning(key, value, true, defaultReturnValue());
    }

    @Override
    public int remove(long key) {
        return isInRange(key) ? map.removeReturning(key, defaultReturnValue()) : defaultReturnValue();
    }

    @Override
    public boolean remove(long key, int value) {
        return isInRange(key) && map.remove(key, value);
    }

    @Override
    public int replace(long key, int value) {
        return isInRange(key) ? map.replaceReturning(key, value, defaultReturnValue()) : defaultReturnValue();
    }

    @Override
    public boolean replace(long key, int oldValue, int newValue) {
        return isInRange(key) && map.replace(key, oldValue, newValue);
    }

    /**
     * The {@code addTo} of the map for a default return value that is not zero: the absent key is entered with the
     * default value plus the increment, and the value the key had is returned, or the default value.
     */
    int addOnDefault(long key, int increment, int defaultValue) {
        return previousOptionalOf(key, current -> OptionalInt.of(current.orElse(defaultValue) + increment))
                .orElse(defaultValue);
    }

    private int mergeInRange(long key, int value, IntBinaryOperator remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (!isInRange(key)) {
            throw outsideRange(key);
        }
        return map.mergeInt(key, value, remappingFunction);
    }

    // ---- writes of many keys ----

    /**
     * Puts every entry of the other map; each put is atomic, the whole is not, and the other map is read by its own
     * traversal.
     *
     * @throws IllegalArgumentException if a key is outside the range
     */
    @Override
    public void putAll(Map<? extends Long, ? extends Integer> source) {
        if (source instanceof Long2IntMap primitiveMap) {
            for (final Long2IntMap.Entry entry : Long2IntMaps.fastIterable(primitiveMap)) {
                put(entry.getLongKey(), entry.getIntValue());
            }
            return;
        }
        for (final Map.Entry<? extends Long, ? extends Integer> entry : source.entrySet()) {
            put(entry.getKey().longValue(), entry.getValue().intValue());
        }
    }

    /**
     * Replaces the value of every entry of the range by the function's result; each replacement is atomic, and the
     * function runs at most once for a key, under the monitor of the node.
     *
     * @throws NullPointerException if the function returns null
     */
    @Override
    public void replaceAll(BiFunction<? super Long, ? super Integer, ? extends Integer> function) {
        Objects.requireNonNull(function, "function");
        final ObjectBidirectionalIterator<Long2IntMap.Entry> entries = fastEntries();
        while (entries.hasNext()) {
            replaceValueOf(entries.next().getLongKey(), function);
        }
    }

    private void replaceValueOf(long key,
            BiFunction<? super Long, ? super Integer, ? extends Integer> function) {
        changeEntry(key, current -> current.isPresent()
                ? requiredOptionalOf(function.apply(key, Integer.valueOf(current.getAsInt())))
                : current);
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
    public boolean containsValue(int value) {
        return !isRangeEmpty() && map.containsValueBetween(firstKey, lastBound(), value);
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
    private Long2IntMap.@Nullable Entry lowestEntry() {
        final ObjectBidirectionalIterator<Long2IntMap.Entry> entries = entries();
        return entries.hasNext() ? entries.next() : null;
    }

    /**
     * The entry of the highest key of the range by one step back of a cursor that starts after the range, null if there
     * is none. Its {@code setValue} writes the map.
     */
    private Long2IntMap.@Nullable Entry highestEntry() {
        if (isRangeEmpty()) {
            return null;
        }
        final ObjectBidirectionalIterator<Long2IntMap.Entry> entries = entriesAfter(lastBound());
        return entries.hasPrevious() ? entries.previous() : null;
    }

    /**
     * A snapshot of the entry whose {@code setValue} throws; null for null.
     */
    private static Long2IntMap.@Nullable Entry detached(Long2IntMap.@Nullable Entry entry) {
        if (entry == null) {
            return null;
        }
        return new AbstractLong2IntMap.BasicEntry(entry.getLongKey(), entry.getIntValue());
    }

    Long2IntMap.Entry requiredFirstEntry() {
        return required(lowestEntry());
    }

    Long2IntMap.Entry requiredLastEntry() {
        return required(highestEntry());
    }

    private static Long2IntMap.Entry required(Long2IntMap.@Nullable Entry entry) {
        if (entry == null) {
            throw new NoSuchElementException("the map is empty");
        }
        return entry;
    }

    /**
     * Returns a detached snapshot of the entry of the lowest key, null if there is none; what
     * {@code SortedMap.firstEntry()} returns from Java 21.
     */
    public Map.@Nullable Entry<Long, Integer> firstEntry() {
        return detached(lowestEntry());
    }

    /**
     * Returns a detached snapshot of the entry of the highest key, null if there is none.
     */
    public Map.@Nullable Entry<Long, Integer> lastEntry() {
        return detached(highestEntry());
    }

    /**
     * Removes the entry of the lowest key of the range in one atomic operation and returns it, null if there is none.
     */
    public Map.@Nullable Entry<Long, Integer> pollFirstEntry() {
        return isRangeEmpty() ? null : map.pollFirstBetween(firstKey, lastBound());
    }

    /**
     * Removes the entry of the highest key of the range in one atomic operation and returns it, null if there is none.
     */
    public Map.@Nullable Entry<Long, Integer> pollLastEntry() {
        return isRangeEmpty() ? null : map.pollLastBetween(firstKey, lastBound());
    }

    Long2IntMap.Entry removeFirstEntry() {
        return required(isRangeEmpty() ? null : map.pollFirstBetween(firstKey, lastBound()));
    }

    Long2IntMap.Entry removeLastEntry() {
        return required(isRangeEmpty() ? null : map.pollLastBetween(firstKey, lastBound()));
    }

    @Override
    @Nullable
    public LongComparator comparator() {
        return null;
    }

    // ---- iterators: weakly consistent ----

    private Long2IntSkipListMapWalk walkFrom(long gapKey, boolean afterGapKey) {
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
        return new Long2IntSortedMapKeyIterator(walkFrom(gapKey, afterGapKey));
    }

    IntIterator valueIterator() {
        if (isRangeEmpty()) {
            return IntIterators.EMPTY_ITERATOR;
        }
        return new Long2IntSortedMapValueIterator(walkFrom(firstKey, false));
    }

    ObjectBidirectionalIterator<Long2IntMap.Entry> entries() {
        return entriesAt(firstKey, false);
    }

    ObjectBidirectionalIterator<Long2IntMap.Entry> entriesAfter(long fromKey) {
        return entriesAt(fromKey, true);
    }

    private ObjectBidirectionalIterator<Long2IntMap.Entry> entriesAt(long gapKey, boolean afterGapKey) {
        if (isRangeEmpty()) {
            return noEntries();
        }
        return new Long2IntSortedMapEntryIterator(map, walkFrom(gapKey, afterGapKey));
    }

    ObjectBidirectionalIterator<Long2IntMap.Entry> fastEntries() {
        return fastEntriesAt(firstKey, false);
    }

    ObjectBidirectionalIterator<Long2IntMap.Entry> fastEntriesAfter(long fromKey) {
        return fastEntriesAt(fromKey, true);
    }

    private ObjectBidirectionalIterator<Long2IntMap.Entry> fastEntriesAt(long gapKey, boolean afterGapKey) {
        if (isRangeEmpty()) {
            return noEntries();
        }
        return new Long2IntSortedMapFastEntryIterator(map, walkFrom(gapKey, afterGapKey));
    }

    private static ObjectBidirectionalIterator<Long2IntMap.Entry> noEntries() {
        final ObjectSortedSet<Long2IntMap.Entry> none = ObjectSortedSets.emptySet();
        return none.iterator();
    }

    // ---- collections and views of this view ----

    @Override
    public LongSortedSet keySet() {
        return new Long2IntSortedMapKeySet(this);
    }

    @Override
    public IntCollection values() {
        return new Long2IntSortedMapValues(this);
    }

    @Override
    public Long2IntSortedMap.FastSortedEntrySet long2IntEntrySet() {
        return new Long2IntSortedMapEntrySet(this);
    }

    @Override
    public Long2IntSortedMap subMap(long fromKey, long toKey) {
        final long newFirst = Math.max(fromKey, firstKey);
        final long newEnd = cutEnd(toKey);
        final boolean keepsStart = boundedBelow && newFirst == firstKey;
        final boolean keepsEnd = bounded && newEnd == endKey;
        if (keepsStart && keepsEnd) {
            return this;
        }
        requireInside(newFirst, newEnd);
        return new Long2IntSortedMapView(map, newFirst, true, newEnd, true);
    }

    @Override
    public Long2IntSortedMap headMap(long toKey) {
        if (bounded && toKey >= endKey) {
            return this;
        }
        requireInside(firstKey, toKey);
        return new Long2IntSortedMapView(map, firstKey, boundedBelow, toKey, true);
    }

    @Override
    public Long2IntSortedMap tailMap(long fromKey) {
        if (boundedBelow && fromKey <= firstKey) {
            return this;
        }
        if (bounded) {
            requireInside(fromKey, endKey);
        }
        return new Long2IntSortedMapView(map, fromKey, true, endKey, bounded);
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

    // ---- the compute family and the boxed methods of java.util.Map ----

    /**
     * If the key has no value, enters the function's result; returns the value of the key afterwards. The function runs
     * at most once, outside any lock, and its result is discarded if another thread enters the key meanwhile.
     */
    @Override
    public int computeIfAbsent(long key, LongToIntFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        if (isInRange(key)) {
            return map.computeIfAbsent(key, mappingFunction);
        }
        return changeEntry(key, current -> OptionalInt.of(mappingFunction.applyAsInt(key)))
                .orElse(defaultReturnValue());
    }

    /**
     * If the key has no value and the function has one for it, enters that value; returns the value of the key
     * afterwards, or the default return value if the key stays absent. The function runs only while the key is absent,
     * outside any lock; its result is discarded if another thread enters the key meanwhile, and it runs again if that
     * key is removed before it is read.
     */
    @Override
    public int computeIfAbsent(long key, Long2IntFunction mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        final int defaultValue = defaultReturnValue();
        return changeEntry(key,
                current -> current.isPresent() ? current : optionalMappedBy(mappingFunction, key))
                .orElse(defaultValue);
    }

    /**
     * If the key has no value, enters the function's result unless it is null; returns the value of the key
     * afterwards, or the default return value if the key stays absent. The function runs only while the
     * key is absent, outside any lock; its result is discarded if another thread enters the key meanwhile, and it runs
     * again if that key is removed before it is read.
     */
    @Override
    public int computeIfAbsentNullable(long key,
            LongFunction<? extends @Nullable Integer> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        final int defaultValue = defaultReturnValue();
        return changeEntry(key,
                current -> current.isPresent() ? current : optionalOf(mappingFunction.apply(key)))
                .orElse(defaultValue);
    }

    /**
     * If the key has a value, replaces it by the function's result, or removes the key if the result is null; returns
     * the new value, or the default return value if the key was absent or was removed. The function runs at most once,
     * under the monitor of the node, and must be short and must not write this map.
     */
    @Override
    public int computeIfPresent(long key,
            BiFunction<? super Long, ? super Integer, ? extends @Nullable Integer> remappingFunction) {
        final int defaultValue = defaultReturnValue();
        return computeIfPresentOptionalOf(key, remappingFunction).orElse(defaultValue);
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent; a null
     * result removes the key or leaves it absent. Returns the new value, or the default return value if the key has
     * none afterwards. The function runs under the monitor of the node for a present key and before the link for an
     * absent one, may run again when another thread was first, and must be short and must not write this map.
     */
    @Override
    public int compute(long key,
            BiFunction<? super Long, ? super @Nullable Integer, ? extends @Nullable Integer>
                    remappingFunction) {
        final int defaultValue = defaultReturnValue();
        return computeOptionalOf(key, remappingFunction).orElse(defaultValue);
    }

    /**
     * If the key has no value, enters {@code value}; otherwise replaces its value by the function's result applied to
     * the old value and {@code value}, or removes the key if the result is null. Returns the new value, or the default
     * return value if the key was removed. The function runs at most once, under the monitor of the node, and must be
     * short and must not write this map.
     */
    @Override
    public int merge(long key, int value,
            BiFunction<? super Integer, ? super Integer, ? extends @Nullable Integer>
                    remappingFunction) {
        final int defaultValue = defaultReturnValue();
        return mergeOptionalOf(key, value, remappingFunction).orElse(defaultValue);
    }

    /**
     * If the key has no value, enters {@code value}; otherwise replaces its value by the function's result applied to
     * the old value and {@code value}. Returns the new value. The function runs at most once, under the monitor of the
     * node, and must be short and must not write this map.
     */
    @Override
    public int mergeInt(long key, int value, IntBinaryOperator remappingFunction) {
        return mergeInRange(key, value, remappingFunction);
    }

    // ---- the boxed methods of java.util.Map, each one atomic operation of the base ----

    /**
     * Associates the value with the key and returns the value the key had, null if it had none. Nothing changes if
     * an argument is null.
     *
     * @throws NullPointerException if the key or the value is null
     */
    @Override
    @Deprecated
    @Nullable
    public Integer put(Long key, Integer value) {
        Objects.requireNonNull(key, "key");
        final OptionalInt replacement = requiredOptionalOf(value);
        return boxedOrNull(previousOptionalOf(key, current -> replacement));
    }

    /**
     * Returns the value of the key, null if the key is not in the map or is null; one lock-free lookup.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public Integer get(@Nullable Object key) {
        if (key == null) {
            return null;
        }
        return boxedOrNull(valueOfKey(castToBoxedKey(key)));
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
    public Integer getOrDefault(@Nullable Object key, @Nullable Integer defaultValue) {
        if (key == null) {
            return defaultValue;
        }
        final OptionalInt found = valueOfKey(castToBoxedKey(key));
        if (found.isPresent()) {
            return Integer.valueOf(found.getAsInt());
        }
        return defaultValue;
    }

    /**
     * Removes the key and returns the value it had, null if it had none or the key is null.
     *
     * @throws ClassCastException if the key is not null and is not a {@code Long}, as in fastutil's maps
     */
    @Override
    @Deprecated
    @Nullable
    public Integer remove(@Nullable Object key) {
        if (key == null) {
            return null;
        }
        return boxedOrNull(previousOptionalOf(castToBoxedKey(key), current -> OptionalInt.empty()));
    }

    /**
     * Associates the value with the key if the key is not in the map; returns the value the key had, null if it had
     * none. Atomic. As in fastutil's maps, a null value is rejected only where it would be stored, that is when the
     * key is not in the map.
     *
     * @throws NullPointerException if the key is null, or the value is null and the key is not in the map
     */
    @Override
    @Deprecated
    @Nullable
    public Integer putIfAbsent(Long key, Integer value) {
        Objects.requireNonNull(key, "key");
        return boxedOrNull(previousOptionalOf(key,
                current -> current.isPresent() ? current : requiredOptionalOf(value)));
    }

    /**
     * Removes the key if it is mapped to the value; returns whether it was removed. A null key, and a null value or
     * a value of another type, are not in the map. Atomic.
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
        if (value instanceof Integer typedValue) {
            return remove(typedKey.longValue(), typedValue.intValue());
        }
        return false;
    }

    /**
     * Replaces the value of the key by {@code newValue} if it is {@code oldValue}; returns whether it was replaced.
     * Atomic. A null key or a null old value matches nothing and gives false; as in fastutil's maps, a null new
     * value is rejected only where it would be stored, that is when the key has the old value.
     *
     * @throws NullPointerException if the new value is null and the key has the old value
     */
    @Override
    @Deprecated
    public boolean replace(Long key, Integer oldValue, Integer newValue) {
        if (key == null || oldValue == null) {
            return false;
        }
        if (newValue == null) {
            return rejectNullReplacementIfMatching(key, oldValue);
        }
        return replace(key.longValue(), oldValue.intValue(), newValue.intValue());
    }

    /**
     * Replaces the value of the key if it has one; returns the value it had, null if it had none or the key is
     * null. Atomic. As in fastutil's maps, a null value is rejected only where it would be stored, that is when the
     * key is in the map.
     *
     * @throws NullPointerException if the value is null and the key is in the map
     */
    @Override
    @Deprecated
    @Nullable
    public Integer replace(Long key, Integer value) {
        if (key == null) {
            return null;
        }
        return boxedOrNull(previousOptionalOf(key,
                current -> current.isPresent() ? requiredOptionalOf(value) : current));
    }

    /**
     * If the key has no value, enters the function's result unless it is null; returns the value of the key afterwards,
     * null if there is none. The function runs only while the key is absent, outside any lock; its result is discarded
     * if another thread enters the key meanwhile, and it runs again if that key is removed before it is read. As in
     * fastutil's maps, a null key is given to the function, which is called outside any lock then, and the call fails
     * if the function returns a value for it.
     *
     * @throws NullPointerException if the function is null, or the key is null and the function returns a value
     */
    @Override
    @Deprecated
    @Nullable
    public Integer computeIfAbsent(Long key,
            Function<? super Long, ? extends @Nullable Integer> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        if (key == null) {
            return resultForNullKey(mappingFunction.apply(key));
        }
        return boxedOrNull(changeEntry(key,
                current -> current.isPresent() ? current : optionalOf(mappingFunction.apply(key))));
    }

    /**
     * If the key has a value, replaces it by the function's result, or removes the key if the result is null; returns
     * the new value, null if there is none or the key is null. The function runs at most once, under the monitor of the
     * node, and must be short and must not write this map.
     *
     * @throws NullPointerException if the function is null
     */
    @Override
    @Deprecated
    @Nullable
    public Integer computeIfPresent(Long key,
            BiFunction<? super Long, ? super Integer, ? extends @Nullable Integer> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (key == null) {
            return null;
        }
        return boxedOrNull(computeIfPresentOptionalOf(key, remappingFunction));
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent; a null
     * result removes the key or leaves it absent. Returns the new value, null if there is none. The function runs
     * under the monitor of the node for a present key and before the link for an absent one, may run again when
     * another thread was first, and must be short and must not write this map. As in fastutil's maps, a null key is
     * given to the function with a null value, which is called outside any lock then, and the call fails if the
     * function returns a value for it.
     *
     * @throws NullPointerException if the function is null, or the key is null and the function returns a value
     */
    @Override
    @Deprecated
    @Nullable
    public Integer compute(Long key,
            BiFunction<? super Long, ? super @Nullable Integer, ? extends @Nullable Integer>
                    remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        if (key == null) {
            return resultForNullKey(remappingFunction.apply(key, null));
        }
        return boxedOrNull(computeOptionalOf(key, remappingFunction));
    }

    /**
     * If the key has no value, enters {@code value}; otherwise replaces its value by the function's result applied to
     * the old value and {@code value}, or removes the key if the result is null. Returns the new value, null if there
     * is none. The function runs at most once, under the monitor of the node, and must be short and must not write this
     * map.
     *
     * @throws NullPointerException if the function, the key or the value is null
     */
    @Override
    @Deprecated
    @Nullable
    public Integer merge(Long key, Integer value,
            BiFunction<? super Integer, ? super Integer, ? extends @Nullable Integer>
                    remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(key, "key");
        return boxedOrNull(mergeOptionalOf(key, value, remappingFunction));
    }

    /**
     * Casts the key of a method of {@code Map} that takes an {@code Object} to the boxed key type, which is what
     * fastutil's maps do: a key of another type throws {@code ClassCastException}. The type system cannot express
     * it.
     */
    private static Long castToBoxedKey(Object key) {
        return (Long) key;
    }

    /**
     * The result of {@code computeIfAbsent} and {@code compute} for a null key whose function returned {@code
     * result}: the defaults of {@code Map} find no value, call the function with the null key and fail when they
     * put a result that is not null; a null result is returned as it is.
     */
    @Nullable
    private static Integer resultForNullKey(@Nullable Integer result) {
        if (result != null) {
            throw new NullPointerException("key must not be null");
        }
        return null;
    }

    /**
     * The case of {@code replace(key, oldValue, null)}: the default of {@code Map} finds the old value and then
     * fails to put null, so it throws only if the key has the old value, and changes nothing either way. One atomic
     * call.
     */
    private boolean rejectNullReplacementIfMatching(long key, int expectedValue) {
        previousOptionalOf(key, current -> {
            if (current.isPresent()
                    && FastutilLong2IntConcurrentSkipListMap.sameValue(current.getAsInt(), expectedValue)) {
                throw new NullPointerException("newValue must not be null");
            }
            return current;
        });
        return false;
    }

    // ---- the shapes the compute family shares, each one call of changeEntry ----

    /**
     * Applies the change to the value of the key in one atomic call and returns what the key had before it, an empty
     * optional if it had none.
     */
    private OptionalInt previousOptionalOf(long key, UnaryOperator<OptionalInt> change) {
        final AtomicReference<OptionalInt> previous = new AtomicReference<>(OptionalInt.empty());
        changeEntry(key, current -> {
            previous.set(current);
            return change.apply(current);
        });
        return previous.get();
    }

    private OptionalInt computeOptionalOf(long key,
            BiFunction<? super Long, ? super @Nullable Integer, ? extends @Nullable Integer>
                    remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return changeEntry(key, current -> optionalOf(remappingFunction.apply(key, boxedOrNull(current))));
    }

    private OptionalInt computeIfPresentOptionalOf(long key,
            BiFunction<? super Long, ? super Integer, ? extends @Nullable Integer> remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return changeEntry(key, current -> current.isPresent()
                ? optionalOf(remappingFunction.apply(key, Integer.valueOf(current.getAsInt())))
                : current);
    }

    private OptionalInt mergeOptionalOf(long key, int value,
            BiFunction<? super Integer, ? super Integer, ? extends @Nullable Integer>
                    remappingFunction) {
        Objects.requireNonNull(remappingFunction, "remappingFunction");
        return changeEntry(key, current -> current.isPresent()
                ? optionalOf(remappingFunction.apply(Integer.valueOf(current.getAsInt()), value))
                : OptionalInt.of(value));
    }

    private static OptionalInt optionalMappedBy(Long2IntFunction function, long key) {
        if (function.containsKey(key)) {
            return OptionalInt.of(function.get(key));
        }
        return OptionalInt.empty();
    }

    private static OptionalInt requiredOptionalOf(@Nullable Integer value) {
        return OptionalInt.of(Objects.requireNonNull(value, "value"));
    }

    private static OptionalInt optionalOf(@Nullable Integer value) {
        if (value == null) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(value);
    }

    @Nullable
    private static Integer boxedOrNull(OptionalInt optional) {
        if (optional.isEmpty()) {
            return null;
        }
        return Integer.valueOf(optional.getAsInt());
    }

    // ---- equals, hashCode, toString ----

    @Override
    public boolean equals(@Nullable Object other) {
        if (other == this) {
            return true;
        }
        if (other instanceof Long2IntMap that) {
            return sameEntriesAsPrimitiveMap(that);
        }
        return other instanceof Map<?, ?> that && sameEntriesAsMap(that);
    }

    private boolean sameEntriesAsPrimitiveMap(Long2IntMap that) {
        if (size() != that.size()) {
            return false;
        }
        final ObjectBidirectionalIterator<Long2IntMap.Entry> entries = fastEntries();
        while (entries.hasNext()) {
            final Long2IntMap.Entry entry = entries.next();
            final long key = entry.getLongKey();
            if (!that.containsKey(key)
                    || !FastutilLong2IntConcurrentSkipListMap.sameValue(that.get(key), entry.getIntValue())) {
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
            if (!(entry.getKey() instanceof Long key && entry.getValue() instanceof Integer value
                    && containsKeyWithValue(key, value))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int total = 0;
        final ObjectBidirectionalIterator<Long2IntMap.Entry> entries = fastEntries();
        while (entries.hasNext()) {
            total += entries.next().hashCode();
        }
        return total;
    }

    @Override
    public String toString() {
        final StringBuilder text = new StringBuilder("{");
        final ObjectBidirectionalIterator<Long2IntMap.Entry> entries = fastEntries();
        while (entries.hasNext()) {
            if (text.length() > 1) {
                text.append(", ");
            }
            text.append(entries.next());
        }
        return text.append('}').toString();
    }
}
