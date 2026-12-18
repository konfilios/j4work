package org.j4work.collections.chm.eclipse.generic.map;

import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.impl.map.mutable.UnmodifiableMutableMap;

/**
 * The read-only view that {@code asUnmodifiable()} of {@link EclipseObjectObjectConcurrentHashMap} returns: Eclipse's
 * own wrapper, which forwards every read to the map and throws on every write, with the methods overridden that are
 * unsafe over a map that other threads write. Eclipse's wrapper was written for maps that one thread writes at a time:
 * its {@code getIfAbsentPut} forms read the value and then ask whether the key is present, and its
 * {@code toImmutable} hands the live view to a factory that reads the size and then the entries.
 */
class UnmodifiableLiveMutableMap<K, V> extends UnmodifiableMutableMap<K, V> {

    private static final long serialVersionUID = 1L;

    UnmodifiableLiveMutableMap(MutableMap<K, V> map) {
        super(map);
    }

    /**
     * Returns the value of the key, read once; throws for an absent key, as Eclipse's wrapper does, because the view
     * cannot put. Our maps hold no null, so a null read means the key is absent.
     */
    @Override
    public V getIfAbsentPut(K key, Function0<? extends V> function) {
        return presentValue(key);
    }

    /**
     * As {@link #getIfAbsentPut(Object, Function0)}.
     */
    @Override
    public V getIfAbsentPut(K key, V value) {
        return presentValue(key);
    }

    /**
     * As {@link #getIfAbsentPut(Object, Function0)}.
     */
    @Override
    public <P> V getIfAbsentPutWith(K key, Function<? super P, ? extends V> function, P parameter) {
        return presentValue(key);
    }

    /**
     * As {@link #getIfAbsentPut(Object, Function0)}; the key function is not called, because the view cannot put.
     */
    @Override
    public V getIfAbsentPutWithKey(K key, Function<? super K, ? extends V> function) {
        return presentValue(key);
    }

    /**
     * Copies the entries into a private map first: Eclipse's factory reads the size of the map it is given and then
     * its entries, and a concurrent write between the two makes it throw.
     */
    @Override
    public ImmutableMap<K, V> toImmutable() {
        final MutableMap<K, V> copy = Maps.mutable.withInitialCapacity(size());
        forEachKeyValue(copy::put);
        return copy.toImmutable();
    }

    /**
     * Returns the synchronized wrapper of this package over this view, so that its {@code toImmutable} copies first.
     */
    @Override
    public MutableMap<K, V> asSynchronized() {
        return new SynchronizedLiveMutableMap<>(this);
    }

    private V presentValue(K key) {
        final V value = get(key);
        if (value == null) {
            throw new UnsupportedOperationException("Cannot mutate " + getClass().getSimpleName());
        }
        return value;
    }
}
