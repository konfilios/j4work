// Generated; do not edit by hand.

package org.j4work.collections.benchmarks.subject;

import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.LongPredicate;
import java.util.function.LongToDoubleFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import org.eclipse.collections.api.map.primitive.MutableLongDoubleMap;
import org.j4work.collections.chm.primitive.map.LongDoubleConcurrentHashMap;
import org.j4work.collections.skiplist.primitive.map.LongDoubleConcurrentSkipListMap;
import org.j4work.function.LongDoubleConsumer;
import org.j4work.function.LongDoubleToDoubleFunction;

/**
 * A map with {@code long} keys and {@code double} values behind {@link TimedContainer}, driven only through the
 * primitive methods of the map and its library: no key and no value is boxed on the way in or out, and nothing is
 * widened. A lookup, a replacement and a removal use the one-probe form of the library that answers {@link #MISSING}
 * for an absent key. The wiring of each library is a factory of this class: {@link #ofJ4work},
 * {@link #ofJ4workSkipList}, {@link #ofFastutil} and {@link #ofEclipse}.
 */
class LongDoubleMapContainer extends TimedContainer {

    /**
     * What a lookup, a replacement or a removal answers for an absent key. It lies outside the time input data, whose
     * values are 3,000,000 and above.
     */
    static final double MISSING = -1;

    private final LongPredicate containsKey;
    private final LongToDoubleFunction getter;
    private final LongDoubleConsumer putter;
    private final LongDoubleToDoubleFunction replacer;
    private final LongToDoubleFunction remover;
    private final IntSupplier sizer;
    private final BooleanSupplier emptiness;
    private final Runnable clearer;
    private final IntSupplier keyWalk;
    private final IntSupplier valueWalk;

    LongDoubleMapContainer(LongPredicate containsKey, LongToDoubleFunction getter, LongDoubleConsumer putter,
            LongDoubleToDoubleFunction replacer, LongToDoubleFunction remover, IntSupplier sizer,
            BooleanSupplier emptiness, Runnable clearer, IntSupplier keyWalk, IntSupplier valueWalk) {
        this.containsKey = containsKey;
        this.getter = getter;
        this.putter = putter;
        this.replacer = replacer;
        this.remover = remover;
        this.sizer = sizer;
        this.emptiness = emptiness;
        this.clearer = clearer;
        this.keyWalk = keyWalk;
        this.valueWalk = valueWalk;
    }

    /**
     * The container over a j4work map: {@code getOrDefault}, {@code putOrDefault} and {@code removeOrDefault}.
     */
    static LongDoubleMapContainer ofJ4work(LongDoubleConcurrentHashMap map) {
        return new LongDoubleMapContainer(map::containsKey, key -> map.getOrDefault(key, MISSING), map::put,
                (key, value) -> map.putOrDefault(key, value, MISSING), key -> map.removeOrDefault(key, MISSING),
                map::size, map::isEmpty, map::clear, () -> PrimitiveWalks.drain(map.keyIterator()),
                () -> PrimitiveWalks.drain(map.valueIterator()));
    }

    /**
     * The container over a j4work skip list map: the same one-probe methods as the hash map, and the key and value
     * walks of the skip list, which are in ascending key order.
     */
    static LongDoubleMapContainer ofJ4workSkipList(LongDoubleConcurrentSkipListMap map) {
        return new LongDoubleMapContainer(map::containsKey, key -> map.getOrDefault(key, MISSING), map::put,
                (key, value) -> map.putOrDefault(key, value, MISSING), key -> map.removeOrDefault(key, MISSING),
                map::size, map::isEmpty, map::clear, () -> PrimitiveWalks.drain(map.keyIterator()),
                () -> PrimitiveWalks.drain(map.valueIterator()));
    }

    /**
     * The container over a fastutil map: {@code getOrDefault}, and {@code put} and {@code remove} with the default
     * return value of the map set once, here, to {@link #MISSING}.
     */
    static LongDoubleMapContainer ofFastutil(Long2DoubleMap map) {
        map.defaultReturnValue(MISSING);
        return new LongDoubleMapContainer(map::containsKey, key -> map.getOrDefault(key, MISSING), map::put,
                map::put, map::remove, map::size, map::isEmpty, map::clear,
                () -> PrimitiveWalks.drain(map.keySet().iterator()),
                () -> PrimitiveWalks.drain(map.values().iterator()));
    }

    /**
     * The container over an Eclipse Collections map: {@code getIfAbsent} and {@code removeKeyIfAbsent}. The overwrite
     * is the library's own {@code put}, which returns no previous value, so the overwrite is measured without one. The
     * container answers the slot of the value it wrote, without a read of the map and without a second probe.
     */
    static LongDoubleMapContainer ofEclipse(MutableLongDoubleMap map) {
        return new LongDoubleMapContainer(map::containsKey, key -> map.getIfAbsent(key, MISSING), map::put,
                (key, value) -> overwrite(map, key, value), key -> map.removeKeyIfAbsent(key, MISSING), map::size,
                map::isEmpty, map::clear, () -> PrimitiveWalks.drain(map.keysView().longIterator()),
                () -> PrimitiveWalks.drain(map.values().doubleIterator()));
    }

    /**
     * The factory of the timed container of a j4work map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> j4work(Supplier<LongDoubleConcurrentHashMap> factory) {
        return TimedContainers.ofContainer(() -> ofJ4work(factory.get()));
    }

    /**
     * The factory of the timed container of a j4work skip list map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> j4workSkipList(Supplier<LongDoubleConcurrentSkipListMap> factory) {
        return TimedContainers.ofContainer(() -> ofJ4workSkipList(factory.get()));
    }

    /**
     * The factory of the timed container of a fastutil map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> fastutil(Supplier<Long2DoubleMap> factory) {
        return TimedContainers.ofContainer(() -> ofFastutil(factory.get()));
    }

    /**
     * The factory of the timed container of an Eclipse Collections map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> eclipse(Supplier<MutableLongDoubleMap> factory) {
        return TimedContainers.ofContainer(() -> ofEclipse(factory.get()));
    }

    private static double overwrite(MutableLongDoubleMap map, long key, double value) {
        map.put(key, value);
        return value;
    }

    @Override
    public boolean isMap() {
        return true;
    }

    @Override
    public boolean contains(Keys keys, int slot) {
        return containsKey.test(keys.longKey(slot));
    }

    @Override
    public int get(Keys keys, int slot) {
        final double found = getter.applyAsDouble(keys.longKey(slot));
        return found == MISSING ? ABSENT : Keys.slotOfDoubleValue(found);
    }

    @Override
    public boolean putAndRemove(Keys absent, int slot) {
        final long key = absent.longKey(slot);
        putter.accept(key, absent.doubleValue(slot));
        return remover.applyAsDouble(key) != MISSING;
    }

    @Override
    public int putExisting(Keys present, int slot) {
        final double previous = replacer.applyAsDouble(present.longKey(slot), present.doubleValue(slot));
        return previous == MISSING ? ABSENT : Keys.slotOfDoubleValue(previous);
    }

    @Override
    public boolean remove(Keys keys, int slot) {
        return remover.applyAsDouble(keys.longKey(slot)) != MISSING;
    }

    @Override
    public int size() {
        return sizer.getAsInt();
    }

    @Override
    public boolean isEmpty() {
        return emptiness.getAsBoolean();
    }

    @Override
    public int iterateKeys() {
        return keyWalk.getAsInt();
    }

    @Override
    public int iterateValues() {
        return valueWalk.getAsInt();
    }

    @Override
    public int fill(Keys present) {
        for (int slot = 0; slot < present.count(); slot++) {
            putter.accept(present.longKey(slot), present.doubleValue(slot));
        }
        return sizer.getAsInt();
    }

    @Override
    public int clearAndRefill(Keys present) {
        clearer.run();
        return fill(present);
    }
}
