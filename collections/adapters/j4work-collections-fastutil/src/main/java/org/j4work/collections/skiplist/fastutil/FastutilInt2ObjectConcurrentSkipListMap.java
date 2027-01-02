// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import it.unimi.dsi.fastutil.ints.AbstractInt2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.ints.IntComparator;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;
import org.j4work.collections.skiplist.primitive.map.AbstractIntObjectConcurrentSkipListMap;
import org.j4work.collections.skiplist.primitive.map.IntObjectSkipListCursor;
import org.jspecify.annotations.Nullable;

/**
 * This library's concurrent skip list map from {@code int} keys to object values behind the fastutil interface
 * {@code Int2ObjectSortedMap}: the class extends {@link AbstractIntObjectConcurrentSkipListMap} and implements
 * the interface, so it holds no state of its own besides the default return value and wraps no other map. The order is
 * the natural order of the keys; there is no comparator, also for a map built from a map that is sorted otherwise.
 * Entries enter through the protected {@code putEntry} also during construction, so a subclass that overrides it must
 * not rely on its own fields there.
 *
 * <p><b>Null values.</b> A value may be null, as in fastutil's maps. The methods with a {@code int} key count a key
 * with a null value as present, as the default methods of {@code Int2ObjectMap} do, so
 * {@code computeIfPresent} and {@code merge} call their function for it, with a null old value. The methods of
 * {@code java.util.Map} with a boxed key count it as absent where the defaults of {@code Map} do.
 *
 * <p><b>Under concurrent writes.</b> Every method that fastutil builds from a lookup followed by a write is one
 * atomic operation of the base here: {@code putIfAbsent} has exactly one winner per key. No method takes a lock. A
 * function passed to {@code compute}, {@code computeIfPresent}, {@code merge} or {@code replaceAll} is called and its
 * result is then exchanged for the value; if another thread wrote the key first, the function is called again, so it
 * may run more than once and should have no side effect. A function passed to {@code computeIfAbsent} with a
 * {@code int} key runs at most once, and its result is discarded if another thread enters the key meanwhile; the
 * one of the boxed {@code computeIfAbsent} may run more than once. The methods that traverse the map are weakly
 * consistent, an iterator never throws {@code ConcurrentModificationException}, {@code size()} is an estimate while
 * other threads write, and {@code clear()} and {@code replaceAll} are not atomic as a whole.
 *
 * <p><b>The default return value</b> and the <b>boxed methods</b> behave as those of this library's fastutil hash map
 * adapters.
 *
 * <p><b>Range views.</b> {@code subMap}, {@code headMap} and {@code tailMap} return live views. A view of a view
 * behaves as in {@code Int2ObjectRBTreeMap}: bounds that reach past the view are cut to it, and a range that lies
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
 * return value and the entries, the values as objects. A subclass has no serial form: writing one throws
 * {@code NotSerializableException}.
 *
 * <p><b>Subclassing.</b> Subclassing a published class is allowed and is at the subclasser's own risk: protected
 * members and behaviour under overriding are outside the stability promise.
 *
 * @param <V> the value type of the map
 */
public class FastutilInt2ObjectConcurrentSkipListMap<V extends @Nullable Object>
        extends AbstractIntObjectConcurrentSkipListMap<Object>
        implements Int2ObjectSortedMap<V>, Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    /**
     * What a lookup of a key that is not in the map returns, in the stored form (the marker of the module for null,
     * which is the initial value); read once per call. It is transient because the serial form of the map writes it,
     * as the value it stands for.
     */
    private transient volatile Object defaultReturnValue = StoredNull.stored(null);

    // ---- constructors ----

    /**
     * Creates an empty map.
     */
    public FastutilInt2ObjectConcurrentSkipListMap() {
        super();
    }

    /**
     * Creates a map with the entries of the given map. The order of the new map is the natural order of the keys, also
     * when the source is sorted by a comparator.
     *
     * @param source the map whose entries are copied
     * @throws NullPointerException if the map, or a key in it, is null
     */
    public FastutilInt2ObjectConcurrentSkipListMap(Map<? extends Integer, ? extends V> source) {
        super();
        for (final Map.Entry<? extends Integer, ? extends V> entry : source.entrySet()) {
            putEntry(entry.getKey(), StoredNull.stored(entry.getValue()), false);
        }
    }

    /**
     * Creates a map with the entries of the given fastutil map. The order of the new map is the natural order of the
     * keys, and its default return value is the initial one, not that of the given map.
     *
     * @param source the map whose entries are copied
     * @throws NullPointerException if the map is null
     */
    public FastutilInt2ObjectConcurrentSkipListMap(Int2ObjectMap<V> source) {
        super();
        for (final Int2ObjectMap.Entry<V> entry : Int2ObjectMaps.fastIterable(source)) {
            putEntry(entry.getIntKey(), StoredNull.stored(entry.getValue()), false);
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
    public FastutilInt2ObjectConcurrentSkipListMap(int[] keys, V[] values) {
        super();
        if (keys.length != values.length) {
            throw new IllegalArgumentException("The key array and the value array have different lengths ("
                    + keys.length + " and " + values.length + ")");
        }
        for (int index = 0; index < keys.length; index++) {
            putEntry(keys[index], StoredNull.stored(values[index]), false);
        }
    }

    // ---- the default return value ----

    @Override
    public V defaultReturnValue() {
        return StoredNull.value(defaultReturnValue);
    }

    /**
     * Sets the value that a lookup of a key that is not in the map returns. It is not a stored value: no entry is made
     * or changed. A view made before keeps its own.
     */
    @Override
    public void defaultReturnValue(V value) {
        defaultReturnValue = StoredNull.stored(value);
    }

    // ---- the hot methods: direct calls of the base ----

    @Override
    public V get(int key) {
        return StoredNull.value(findEntryValue(key, defaultReturnValue));
    }

    @Override
    public V getOrDefault(int key, V defaultValue) {
        return StoredNull.value(findEntryValue(key, StoredNull.stored(defaultValue)));
    }

    @Override
    public boolean containsKey(int key) {
        return containsEntry(key);
    }

    @Override
    public V put(int key, V value) {
        return resultOrDefault(putEntry(key, StoredNull.stored(value), false));
    }

    /**
     * Associates the value with the key if the key is not in the map; an entry whose value is null is present and is
     * not replaced. Returns the value the key had, or the default return value if it had none. Atomic.
     */
    @Override
    public V putIfAbsent(int key, V value) {
        return resultOrDefault(putEntry(key, StoredNull.stored(value), true));
    }

    @Override
    public V remove(int key) {
        return resultOrDefault(removeEntry(key));
    }

    @Override
    public boolean remove(int key, @Nullable Object value) {
        return removeEntry(key, StoredNull.stored(value)) != null;
    }

    @Override
    public V replace(int key, V value) {
        return resultOrDefault(replaceEntry(key, StoredNull.stored(value)));
    }

    @Override
    public boolean replace(int key, V oldValue, V newValue) {
        return replaceEntry(key, StoredNull.stored(oldValue), StoredNull.stored(newValue)) != null;
    }

    /**
     * If the key is not in the map, enters the function's result, which may be null; returns the value of the key
     * afterwards. An entry whose value is null is present and the function is not called for it. The function runs at
     * most once, outside any lock, and its result is discarded if another thread enters the key meanwhile.
     */
    @Override
    public V computeIfAbsent(int key, IntFunction<? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction, "mappingFunction");
        return StoredNull.value(computeEntryIfAbsent(key, each -> StoredNull.stored(mappingFunction.apply(each))));
    }

    private V resultOrDefault(@Nullable Object found) {
        return StoredNull.value(found == null ? defaultReturnValue : found);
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
    public int firstIntKey() {
        return findFirstEntryKey().orElseThrow(() -> new NoSuchElementException("the map is empty"));
    }

    /**
     * Returns the highest key.
     *
     * @throws NoSuchElementException if the map is empty
     */
    @Override
    public int lastIntKey() {
        return findLastEntryKey().orElseThrow(() -> new NoSuchElementException("the map is empty"));
    }

    /**
     * Returns null: the order is the natural order of the keys.
     */
    @Override
    @Nullable
    public IntComparator comparator() {
        return null;
    }

    // ---- everything else: written once, in the view of the whole map ----

    @Override
    public void putAll(Map<? extends Integer, ? extends V> source) {
        whole().putAll(source);
    }

    /**
     * Replaces the value of every entry by the function's result, which may be null. Each replacement is atomic, the
     * whole is not, and the function runs again for a key that another thread writes first.
     */
    @Override
    public void replaceAll(BiFunction<? super Integer, ? super V, ? extends V> function) {
        whole().replaceAll(function);
    }

    @Override
    public boolean containsValue(@Nullable Object value) {
        return whole().containsValue(value);
    }

    /**
     * If the key is not in the map and the function contains it, enters the function's value, which may be null;
     * returns the value of the key afterwards, or the default return value if the key stays absent. The function is
     * asked at most once, outside any lock, and its value is discarded if another thread enters the key meanwhile.
     */
    @Override
    public V computeIfAbsent(int key, Int2ObjectFunction<? extends V> mappingFunction) {
        return whole().computeIfAbsent(key, mappingFunction);
    }

    /**
     * If the key is in the map, with a null value too, replaces its value by the function's result, or removes the key
     * if the result is null; returns the new value, or the default return value if the key was absent or was removed.
     * The function runs again if another thread writes the key first.
     */
    @Override
    public V computeIfPresent(int key,
            BiFunction<? super Integer, ? super V, ? extends @Nullable V> remappingFunction) {
        return whole().computeIfPresent(key, remappingFunction);
    }

    /**
     * Replaces the value of the key by the function's result, which is given null if the key is absent or has a null
     * value; a null result removes the key or leaves it absent. Returns the new value, or the default return value if
     * the key has none afterwards. The function runs again if another thread writes the key first.
     */
    @Override
    public V compute(int key,
            BiFunction<? super Integer, ? super @Nullable V, ? extends @Nullable V> remappingFunction) {
        return whole().compute(key, remappingFunction);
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
        return whole().merge(key, value, remappingFunction);
    }

    @Override
    @Deprecated
    @Nullable
    public V put(Integer key, V value) {
        return whole().put(key, value);
    }

    @Override
    @Deprecated
    @Nullable
    public V get(@Nullable Object key) {
        return whole().get(key);
    }

    @Override
    @Deprecated
    @Nullable
    public V getOrDefault(@Nullable Object key, @Nullable V defaultValue) {
        return whole().getOrDefault(key, defaultValue);
    }

    @Override
    @Deprecated
    @Nullable
    public V remove(@Nullable Object key) {
        return whole().remove(key);
    }

    @Override
    @Deprecated
    @Nullable
    public V putIfAbsent(Integer key, V value) {
        return whole().putIfAbsent(key, value);
    }

    @Override
    @Deprecated
    public boolean remove(@Nullable Object key, @Nullable Object value) {
        return whole().remove(key, value);
    }

    @Override
    @Deprecated
    public boolean replace(Integer key, V oldValue, V newValue) {
        return whole().replace(key, oldValue, newValue);
    }

    @Override
    @Deprecated
    @Nullable
    public V replace(Integer key, V value) {
        return whole().replace(key, value);
    }

    /**
     * As {@code Map.computeIfAbsent}, so a null value counts as absent. The function takes no lock and may run more
     * than once if another thread writes the key meanwhile.
     */
    @Override
    @Deprecated
    @Nullable
    public V computeIfAbsent(Integer key,
            Function<? super Integer, ? extends @Nullable V> mappingFunction) {
        return whole().computeIfAbsent(key, mappingFunction);
    }

    /**
     * As {@code Map.computeIfPresent}, so it does nothing for a null value. The function runs again if another thread
     * writes the key first.
     */
    @Override
    @Deprecated
    @Nullable
    public V computeIfPresent(Integer key,
            BiFunction<? super Integer, ? super V, ? extends @Nullable V> remappingFunction) {
        return whole().computeIfPresent(key, remappingFunction);
    }

    /**
     * As {@code Map.compute}. The function runs again if another thread writes the key first.
     */
    @Override
    @Deprecated
    @Nullable
    public V compute(Integer key,
            BiFunction<? super Integer, ? super @Nullable V, ? extends @Nullable V>
                    remappingFunction) {
        return whole().compute(key, remappingFunction);
    }

    /**
     * As {@code Map.merge}, so a null value counts as absent. The function runs again if another thread writes the key
     * first.
     */
    @Override
    @Deprecated
    @Nullable
    public V merge(Integer key, V value,
            BiFunction<? super V, ? super V, ? extends @Nullable V>
                    remappingFunction) {
        return whole().merge(key, value, remappingFunction);
    }

    // ---- the ends ----

    /**
     * Returns a detached snapshot of the entry of the lowest key, null if the map is empty.
     */
    public Map.@Nullable Entry<Integer, V> firstEntry() {
        return whole().firstEntry();
    }

    /**
     * Returns a detached snapshot of the entry of the highest key, null if the map is empty.
     */
    public Map.@Nullable Entry<Integer, V> lastEntry() {
        return whole().lastEntry();
    }

    /**
     * Removes the entry of the lowest key in one atomic operation and returns it, null if the map is empty.
     */
    public Map.@Nullable Entry<Integer, V> pollFirstEntry() {
        return whole().pollFirstEntry();
    }

    /**
     * Removes the entry of the highest key in one atomic operation and returns it, null if the map is empty.
     */
    public Map.@Nullable Entry<Integer, V> pollLastEntry() {
        return whole().pollLastEntry();
    }

    // ---- views, live and created on each call ----

    /**
     * Returns a view of the whole range that carries the default return value of the map as it is now.
     */
    private Int2ObjectSortedMapView<V> whole() {
        return new Int2ObjectSortedMapView<>(this, Integer.MIN_VALUE, false, Integer.MAX_VALUE, false);
    }

    @Override
    public Int2ObjectSortedMap<V> subMap(int fromKey, int toKey) {
        return whole().subMap(fromKey, toKey);
    }

    @Override
    public Int2ObjectSortedMap<V> headMap(int toKey) {
        return whole().headMap(toKey);
    }

    @Override
    public Int2ObjectSortedMap<V> tailMap(int fromKey) {
        return whole().tailMap(fromKey);
    }

    @Override
    public IntSortedSet keySet() {
        return whole().keySet();
    }

    @Override
    public ObjectCollection<V> values() {
        return whole().values();
    }

    @Override
    public Int2ObjectSortedMap.FastSortedEntrySet<V> int2ObjectEntrySet() {
        return whole().int2ObjectEntrySet();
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
     * Returns {@code {key=>value, key=>value}}, the format of fastutil's maps, in ascending order of the keys, with
     * {@code (this map)} for a value that is this map.
     */
    @Override
    public String toString() {
        return whole().textWithSelf(this);
    }

    /**
     * Returns a new map of this class with the default return value and the entries of this one, made by one weakly
     * consistent traversal, so not an atomic snapshot. The value objects are not copied.
     */
    @Override
    public FastutilInt2ObjectConcurrentSkipListMap<V> clone() {
        final FastutilInt2ObjectConcurrentSkipListMap<V> copy =
                new FastutilInt2ObjectConcurrentSkipListMap<>((Int2ObjectMap<V>) this);
        copy.defaultReturnValue = defaultReturnValue;
        return copy;
    }

    // ---- what the view, the walk and the entries call, each one call of the base; values in the stored form ----

    Int2ObjectSkipListMapWalk newWalk(int firstKey, int lastKey, int gapKey, boolean afterGapKey) {
        return new Int2ObjectSkipListMapWalk(this, newEntryCursor(firstKey, lastKey), gapKey, afterGapKey);
    }

    @Nullable
    Object storedValueOfKey(int key) {
        return findEntryValue(key);
    }

    /**
     * Applies the change to the stored value of the key, null for an absent key, and returns the result, null if the
     * key has no value afterwards. The change runs again if another thread was first.
     */
    @Nullable
    Object changeStoredOf(int key, UnaryOperator<@Nullable Object> change) {
        return computeEntry(key, (ignoredKey, current) -> change.apply(current));
    }

    @Nullable
    Object computeStoredIfAbsent(int key, IntFunction<? extends @Nullable Object> mappingFunction) {
        return computeEntryIfAbsent(key, mappingFunction);
    }

    @Nullable
    Object putStored(int key, Object stored, boolean onlyIfAbsent) {
        return putEntry(key, stored, onlyIfAbsent);
    }

    @Nullable
    Object removeStored(int key) {
        return removeEntry(key);
    }

    @Nullable
    Object replaceStored(int key, Object stored) {
        return replaceEntry(key, stored);
    }

    boolean removeKeyIfPresent(int key) {
        return removeEntry(key) != null;
    }

    boolean removeKeyIfStored(int key, Object stored) {
        return removeEntry(key, stored) != null;
    }

    long countBetween(int firstKey, int lastKey) {
        return countEntries(firstKey, lastKey);
    }

    boolean containsStoredBetween(int firstKey, int lastKey, Object stored) {
        return containsEntryValue(firstKey, lastKey, stored);
    }

    void removeBetween(int firstKey, int lastKey) {
        removeEntryRange(firstKey, lastKey);
    }

    /**
     * Removes the entry of the lowest key of the bounds and returns it detached, null if there is none.
     */
    Int2ObjectMap.@Nullable Entry<V> pollFirstBetween(int firstKey, int lastKey) {
        final AtomicReference<Int2ObjectMap.Entry<V>> removed = new AtomicReference<>();
        pollFirstEntry(firstKey, lastKey, (key, stored) -> removed.set(
                new AbstractInt2ObjectMap.BasicEntry<V>(key, StoredNull.value(stored))));
        return removed.get();
    }

    Int2ObjectMap.@Nullable Entry<V> pollLastBetween(int firstKey, int lastKey) {
        final AtomicReference<Int2ObjectMap.Entry<V>> removed = new AtomicReference<>();
        pollLastEntry(firstKey, lastKey, (key, stored) -> removed.set(
                new AbstractInt2ObjectMap.BasicEntry<V>(key, StoredNull.value(stored))));
        return removed.get();
    }

    // ---- serialization ----

    /**
     * Writes for each entry of the base's walk a true, the key and the value as an object (null for a null value), and
     * a false that ends the list. The base's own form is not used, because the marker of a null value is not
     * serializable.
     */
    void writeSerialForm(ObjectOutputStream stream) throws IOException {
        final IntObjectSkipListCursor<Object> cursor = newEntryCursor(Integer.MIN_VALUE, Integer.MAX_VALUE);
        while (cursor.moveNext()) {
            stream.writeBoolean(true);
            stream.writeInt(cursor.key());
            stream.writeObject(StoredNull.value(cursor.value()));
        }
        stream.writeBoolean(false);
    }

    /**
     * Reads what {@link #writeSerialForm} wrote into this map, which the serial form has just built and no other thread
     * can see.
     */
    void readSerialForm(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        while (stream.readBoolean()) {
            final int key = stream.readInt();
            putEntry(key, StoredNull.stored(stream.readObject()), false);
        }
    }

    /**
     * Sets the default return value from a value that the serial form read; the value is null or the one this map was
     * written with, so it is of the value type.
     */
    void restoreDefaultReturnValue(@Nullable Object value) {
        defaultReturnValue = StoredNull.stored(value);
    }

    private Object writeReplace() {
        return new FastutilInt2ObjectConcurrentSkipListMapSerialForm<>(this);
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
