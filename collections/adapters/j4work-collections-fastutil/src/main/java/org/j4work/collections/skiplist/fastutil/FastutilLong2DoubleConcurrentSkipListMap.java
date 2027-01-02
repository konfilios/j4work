// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.longs.AbstractLong2DoubleMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleFunction;
import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleMaps;
import it.unimi.dsi.fastutil.longs.Long2DoubleSortedMap;
import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import it.unimi.dsi.fastutil.doubles.DoubleCollection;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.function.LongToDoubleFunction;
import java.util.function.DoubleBinaryOperator;
import java.util.function.UnaryOperator;
import org.j4work.collections.skiplist.primitive.map.AbstractLongDoubleConcurrentSkipListMap;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent skip list map from {@code long} keys to {@code double} values behind the fastutil
 * interface {@code Long2DoubleSortedMap}: the class extends {@link AbstractLongDoubleConcurrentSkipListMap} and
 * implements the interface, so it holds no state of its own besides the default return value and wraps no other map.
 * The order is the natural order of the keys; there is no comparator, also for a map built from a map that is sorted
 * otherwise. Entries enter through the protected {@code putEntry} also during construction, so a subclass that
 * overrides it must not rely on its own fields there.
 *
 * <p><b>Under concurrent writes.</b> Every method that fastutil builds from a lookup followed by a write is one
 * atomic operation of the base here: {@code putIfAbsent} has exactly one winner per key, and the sum of the
 * increments of any number of threads that call {@code addTo} is exact. A function passed to {@code compute} runs
 * under the monitor of the node for a present key and before the link for an absent one, where it may run again if
 * another thread was first; one passed to {@code computeIfAbsent} runs outside any lock; one passed to
 * {@code computeIfPresent}, {@code merge} or {@code replaceAll} runs at most once per key, under the monitor. They
 * must be short and must not write this map. The methods that traverse the map are weakly consistent, an iterator
 * never throws {@code ConcurrentModificationException}, {@code size()} is an estimate while other threads write, and
 * {@code clear()} and {@code replaceAll} are not atomic as a whole.
 *
 * <p><b>The default return value</b> and the <b>boxed methods</b> behave as those of this library's fastutil hash map
 * adapters.
 *
 * <p><b>Range views.</b> {@code subMap}, {@code headMap} and {@code tailMap} return live views. A view of a view
 * behaves as in {@code Long2DoubleRBTreeMap}: bounds that reach past the view are cut to it, and a range that lies
 * wholly beyond it throws {@code IllegalArgumentException}. A key outside a view is absent there, and only a store is
 * refused. {@code size()} of a view walks its entries. {@code first()} and {@code last()} of an empty entry set throw
 * {@code NoSuchElementException}; fastutil's tree map returns null there.
 *
 * <p><b>The ends.</b> {@code firstEntry}, {@code lastEntry}, {@code pollFirstEntry} and {@code pollLastEntry}, of
 * the map and of each view, return detached entries whose {@code setValue} throws, and each poll is one atomic
 * operation, as are {@code removeFirst} and {@code removeLast} of the key set and of the entry set. From Java 21
 * they are the methods of those names of the sequenced collections. {@code reversed()} and the sequenced views are
 * the JDK's general ones, made for one thread, and {@code putFirst} and {@code putLast} throw there.
 *
 * <p><b>Serialization.</b> The map is {@code Serializable} through its own serial form, a proxy that writes the default
 * return value and the entries. A subclass has no serial form: writing one throws {@code NotSerializableException}.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise.
 */
public class FastutilLong2DoubleConcurrentSkipListMap extends AbstractLongDoubleConcurrentSkipListMap
        implements Long2DoubleSortedMap, Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    /**
     * What a lookup of a key that is not in the map returns; read once per call.
     */
    private volatile double defaultReturnValue;

    // ---- constructors ----

    /**
     * Creates an empty map.
     */
    public FastutilLong2DoubleConcurrentSkipListMap() {
        super();
    }

    /**
     * Creates a map with the entries of the given map. The order of the new map is the natural order of the keys, also
     * when the source is sorted by a comparator.
     *
     * @param source the map whose entries are copied
     * @throws NullPointerException if the map, or a key or a value in it, is null
     */
    public FastutilLong2DoubleConcurrentSkipListMap(Map<? extends Long, ? extends Double> source) {
        super();
        for (final Map.Entry<? extends Long, ? extends Double> entry : source.entrySet()) {
            putEntry(entry.getKey(), entry.getValue(), false);
        }
    }

    /**
     * Creates a map with the entries of the given fastutil map. The order of the new map is the natural order of the
     * keys, and its default return value is the initial one, not that of the given map.
     *
     * @param source the map whose entries are copied
     * @throws NullPointerException if the map is null
     */
    public FastutilLong2DoubleConcurrentSkipListMap(Long2DoubleMap source) {
        super();
        for (final Long2DoubleMap.Entry entry : Long2DoubleMaps.fastIterable(source)) {
            putEntry(entry.getLongKey(), entry.getDoubleValue(), false);
        }
    }

    /**
     * Creates a map with the entries of two parallel arrays; a key that is given twice keeps the last value.
     *
     * @param keys the keys
     * @param values the values at the same positions
     * @throws IllegalArgumentException if the arrays have different lengths
     * @throws NullPointerException if an array is null
     */
    public FastutilLong2DoubleConcurrentSkipListMap(long[] keys, double[] values) {
        super();
        if (keys.length != values.length) {
            throw new IllegalArgumentException("The key array and the value array have different lengths ("
                    + keys.length + " and " + values.length + ")");
        }
        for (int index = 0; index < keys.length; index++) {
            putEntry(keys[index], values[index], false);
        }
    }

    // ---- the default return value ----

    @Override
    public double defaultReturnValue() {
        return defaultReturnValue;
    }

    /**
     * Sets the value that a lookup of a key that is not in the map returns. It is not a stored value: no entry is made
     * or changed. A view made before keeps its own.
     */
    @Override
    public void defaultReturnValue(double value) {
        defaultReturnValue = value;
    }

    // ---- the hot methods: direct calls of the base ----

    @Override
    public double get(long key) {
        return findEntryValue(key, defaultReturnValue);
    }

    @Override
    public double getOrDefault(long key, double defaultValue) {
        return findEntryValue(key, defaultValue);
    }

    @Override
    public boolean containsKey(long key) {
        return containsEntry(key);
    }

    @Override
    public double put(long key, double value) {
        return putEntryValue(key, value, false, defaultReturnValue);
    }

    @Override
    public double putIfAbsent(long key, double value) {
        return putEntryValue(key, value, true, defaultReturnValue);
    }

    @Override
    public double remove(long key) {
        return removeEntryValue(key, defaultReturnValue);
    }

    @Override
    public boolean remove(long key, double value) {
        return removeEntry(key, value);
    }

    @Override
    public double replace(long key, double value) {
        return replaceEntryValue(key, value, defaultReturnValue);
    }

    @Override
    public boolean replace(long key, double oldValue, double newValue) {
        return replaceEntry(key, oldValue, newValue);
    }

    /**
     * Adds the increment to the value of the key and returns the value the key had, or the default return value if it
     * had none, in which case the key is entered with the default return value plus the increment. Atomic per key.
     */
    public double addTo(long key, double increment) {
        final double defaultValue = defaultReturnValue;
        if (isZero(defaultValue)) {
            return getAndAddToEntry(key, increment, defaultValue);
        }
        // the base enters an absent key with zero plus the increment; a default return value that is not zero needs
        // the increment added to it, which the one atomic call of the optional form expresses
        return whole().addOnDefault(key, increment, defaultValue);
    }

    @Override
    public double computeIfAbsent(long key, LongToDoubleFunction mappingFunction) {
        return computeEntryIfAbsent(key, mappingFunction);
    }

    @Override
    public double mergeDouble(long key, double value, DoubleBinaryOperator remappingFunction) {
        return mergeEntry(key, value, remappingFunction);
    }

    /**
     * Returns the number of entries, an estimate while other threads write, and at most {@code Integer.MAX_VALUE}.
     */
    @Override
    public int size() {
        // the narrowing is exact because the count is first capped at the largest int
        return (int) Math.min(longEntryCount(), Integer.MAX_VALUE);
    }

    @Override
    public boolean isEmpty() {
        return hasNoEntries();
    }

    @Override
    public void clear() {
        clearEntries();
    }

    /**
     * Returns the lowest key.
     *
     * @throws NoSuchElementException if the map is empty
     */
    @Override
    public long firstLongKey() {
        return findFirstEntryKey().orElseThrow(() -> new NoSuchElementException("the map is empty"));
    }

    /**
     * Returns the highest key.
     *
     * @throws NoSuchElementException if the map is empty
     */
    @Override
    public long lastLongKey() {
        return findLastEntryKey().orElseThrow(() -> new NoSuchElementException("the map is empty"));
    }

    /**
     * Returns null: the order is the natural order of the keys.
     */
    @Override
    @Nullable
    public LongComparator comparator() {
        return null;
    }

    // ---- everything else: written once, in the view of the whole map ----

    @Override
    public void putAll(Map<? extends Long, ? extends Double> source) {
        whole().putAll(source);
    }

    @Override
    public void replaceAll(
            BiFunction<? super Long, ? super Double, ? extends Double> function) {
        whole().replaceAll(function);
    }

    @Override
    public boolean containsValue(double value) {
        return whole().containsValue(value);
    }

    @Override
    public double computeIfAbsent(long key, Long2DoubleFunction mappingFunction) {
        return whole().computeIfAbsent(key, mappingFunction);
    }

    @Override
    public double computeIfAbsentNullable(long key,
            LongFunction<? extends @Nullable Double> mappingFunction) {
        return whole().computeIfAbsentNullable(key, mappingFunction);
    }

    @Override
    public double computeIfPresent(long key,
            BiFunction<? super Long, ? super Double, ? extends @Nullable Double> remappingFunction) {
        return whole().computeIfPresent(key, remappingFunction);
    }

    @Override
    public double compute(long key,
            BiFunction<? super Long, ? super @Nullable Double, ? extends @Nullable Double>
                    remappingFunction) {
        return whole().compute(key, remappingFunction);
    }

    @Override
    public double merge(long key, double value,
            BiFunction<? super Double, ? super Double, ? extends @Nullable Double>
                    remappingFunction) {
        return whole().merge(key, value, remappingFunction);
    }

    @Override
    @Deprecated
    @Nullable
    public Double put(Long key, Double value) {
        return whole().put(key, value);
    }

    @Override
    @Deprecated
    @Nullable
    public Double get(@Nullable Object key) {
        return whole().get(key);
    }

    @Override
    @Deprecated
    @Nullable
    public Double getOrDefault(@Nullable Object key, @Nullable Double defaultValue) {
        return whole().getOrDefault(key, defaultValue);
    }

    @Override
    @Deprecated
    @Nullable
    public Double remove(@Nullable Object key) {
        return whole().remove(key);
    }

    @Override
    @Deprecated
    @Nullable
    public Double putIfAbsent(Long key, Double value) {
        return whole().putIfAbsent(key, value);
    }

    @Override
    @Deprecated
    public boolean remove(@Nullable Object key, @Nullable Object value) {
        return whole().remove(key, value);
    }

    @Override
    @Deprecated
    public boolean replace(Long key, Double oldValue, Double newValue) {
        return whole().replace(key, oldValue, newValue);
    }

    @Override
    @Deprecated
    @Nullable
    public Double replace(Long key, Double value) {
        return whole().replace(key, value);
    }

    @Override
    @Deprecated
    @Nullable
    public Double computeIfAbsent(Long key,
            Function<? super Long, ? extends @Nullable Double> mappingFunction) {
        return whole().computeIfAbsent(key, mappingFunction);
    }

    @Override
    @Deprecated
    @Nullable
    public Double computeIfPresent(Long key,
            BiFunction<? super Long, ? super Double, ? extends @Nullable Double> remappingFunction) {
        return whole().computeIfPresent(key, remappingFunction);
    }

    @Override
    @Deprecated
    @Nullable
    public Double compute(Long key,
            BiFunction<? super Long, ? super @Nullable Double, ? extends @Nullable Double>
                    remappingFunction) {
        return whole().compute(key, remappingFunction);
    }

    @Override
    @Deprecated
    @Nullable
    public Double merge(Long key, Double value,
            BiFunction<? super Double, ? super Double, ? extends @Nullable Double>
                    remappingFunction) {
        return whole().merge(key, value, remappingFunction);
    }

    // ---- the ends ----

    /**
     * Returns a detached snapshot of the entry of the lowest key, null if the map is empty.
     */
    public Map.@Nullable Entry<Long, Double> firstEntry() {
        return whole().firstEntry();
    }

    /**
     * Returns a detached snapshot of the entry of the highest key, null if the map is empty.
     */
    public Map.@Nullable Entry<Long, Double> lastEntry() {
        return whole().lastEntry();
    }

    /**
     * Removes the entry of the lowest key in one atomic operation and returns it, null if the map is empty.
     */
    public Map.@Nullable Entry<Long, Double> pollFirstEntry() {
        return whole().pollFirstEntry();
    }

    /**
     * Removes the entry of the highest key in one atomic operation and returns it, null if the map is empty.
     */
    public Map.@Nullable Entry<Long, Double> pollLastEntry() {
        return whole().pollLastEntry();
    }

    // ---- views, live and created on each call ----

    /**
     * Returns a view of the whole range that carries the default return value of the map as it is now.
     */
    private Long2DoubleSortedMapView whole() {
        return new Long2DoubleSortedMapView(this, Long.MIN_VALUE, false, Long.MAX_VALUE, false);
    }

    @Override
    public Long2DoubleSortedMap subMap(long fromKey, long toKey) {
        return whole().subMap(fromKey, toKey);
    }

    @Override
    public Long2DoubleSortedMap headMap(long toKey) {
        return whole().headMap(toKey);
    }

    @Override
    public Long2DoubleSortedMap tailMap(long fromKey) {
        return whole().tailMap(fromKey);
    }

    @Override
    public LongSortedSet keySet() {
        return whole().keySet();
    }

    @Override
    public DoubleCollection values() {
        return whole().values();
    }

    @Override
    public Long2DoubleSortedMap.FastSortedEntrySet long2DoubleEntrySet() {
        return whole().long2DoubleEntrySet();
    }

    // ---- equals, hashCode, toString, clone ----

    /**
     * Returns whether the other object is a {@code Map} with the same entries; misleading if either map is updated
     * during the call.
     */
    @Override
    public boolean equals(@Nullable Object other) {
        return other == this || whole().equals(other);
    }

    @Override
    public int hashCode() {
        return whole().hashCode();
    }

    /**
     * Returns {@code {key=>value, key=>value}}, the format of fastutil's maps, in ascending order of the keys.
     */
    @Override
    public String toString() {
        return whole().toString();
    }

    /**
     * Returns a new map of this class with the default return value and the entries of this one, made by one weakly
     * consistent traversal, so not an atomic snapshot.
     */
    @Override
    public FastutilLong2DoubleConcurrentSkipListMap clone() {
        final FastutilLong2DoubleConcurrentSkipListMap copy =
                new FastutilLong2DoubleConcurrentSkipListMap((Long2DoubleMap) this);
        copy.defaultReturnValue = defaultReturnValue;
        return copy;
    }

    /**
     * Returns the hash code of one entry as fastutil's entries and maps have it: the hash code of the key XOR that of
     * the value, where the hash code of a double is the fold of its raw bits.
     */
    static int entryHashCode(long key, double value) {
        return Long.hashCode(key) ^ Long.hashCode(Double.doubleToRawLongBits(value));
    }

    /**
     * Returns whether the two values are the same value as the map compares them: a double by its bit pattern.
     */
    static boolean sameValue(double first, double second) {
        return Double.doubleToRawLongBits(first) == Double.doubleToRawLongBits(second);
    }

    private static boolean isZero(double value) {
        return Double.doubleToRawLongBits(value) == 0L;
    }

    // ---- what the view, the walk and the entries call, each one call of the base ----

    Long2DoubleSkipListMapWalk newWalk(long firstKey, long lastKey, long gapKey, boolean afterGapKey) {
        return new Long2DoubleSkipListMapWalk(this, newEntryCursor(firstKey, lastKey), gapKey, afterGapKey);
    }

    OptionalDouble valueOfKey(long key) {
        return findEntryOptional(key);
    }

    OptionalDouble changeEntryOf(long key, UnaryOperator<OptionalDouble> change) {
        return computeEntryOptional(key, (ignoredKey, current) -> change.apply(current));
    }

    double putReturning(long key, double value, boolean onlyIfAbsent, double absentValue) {
        return putEntryValue(key, value, onlyIfAbsent, absentValue);
    }

    double removeReturning(long key, double absentValue) {
        return removeEntryValue(key, absentValue);
    }

    double replaceReturning(long key, double value, double absentValue) {
        return replaceEntryValue(key, value, absentValue);
    }

    boolean removeKeyIfPresent(long key) {
        return removeEntry(key);
    }

    long countBetween(long firstKey, long lastKey) {
        return countEntries(firstKey, lastKey);
    }

    boolean containsValueBetween(long firstKey, long lastKey, double value) {
        return containsEntryValue(firstKey, lastKey, value);
    }

    void removeBetween(long firstKey, long lastKey) {
        removeEntryRange(firstKey, lastKey);
    }

    /**
     * Removes the entry of the lowest key of the bounds and returns it detached, null if there is none.
     */
    Long2DoubleMap.@Nullable Entry pollFirstBetween(long firstKey, long lastKey) {
        final AtomicReference<Long2DoubleMap.Entry> removed = new AtomicReference<>();
        pollFirstEntry(firstKey, lastKey,
                (key, value) -> removed.set(new AbstractLong2DoubleMap.BasicEntry(key, value)));
        return removed.get();
    }

    Long2DoubleMap.@Nullable Entry pollLastBetween(long firstKey, long lastKey) {
        final AtomicReference<Long2DoubleMap.Entry> removed = new AtomicReference<>();
        pollLastEntry(firstKey, lastKey,
                (key, value) -> removed.set(new AbstractLong2DoubleMap.BasicEntry(key, value)));
        return removed.get();
    }

    // ---- serialization ----

    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        writeEntries(stream);
    }

    void readSerialForm(ObjectInputStream stream) throws IOException {
        readEntries(stream);
    }

    private Object writeReplace() {
        return new FastutilLong2DoubleConcurrentSkipListMapSerialForm(this);
    }

    /**
     * Refuses to write this class itself: reached only by a subclass that declares no {@code writeReplace} of its own.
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
