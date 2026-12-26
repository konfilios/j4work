// Generated; do not edit by hand.

package org.j4work.collections.benchmarks.subject;

import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import org.eclipse.collections.api.map.primitive.MutableIntDoubleMap;
import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;
import org.j4work.collections.skiplist.primitive.map.IntDoubleConcurrentSkipListMap;
import org.j4work.function.IntDoubleConsumer;
import org.j4work.function.IntDoubleToDoubleFunction;

/**
 * A map with {@code int} keys and {@code double} values behind {@link TimedContainer}, driven only through the
 * primitive methods of the map and its library: no key and no value is boxed on the way in or out, and nothing is
 * widened. A lookup, a replacement and a removal use the one-probe form of the library that answers {@link #MISSING}
 * for an absent key. The wiring of each library is a factory of this class: {@link #ofJ4work},
 * {@link #ofJ4workSkipList}, {@link #ofFastutil} and {@link #ofEclipse}.
 */
class IntDoubleMapContainer extends TimedContainer {

    /**
     * What a lookup, a replacement or a removal answers for an absent key. It lies outside the time input data, whose
     * values are 3,000,000 and above.
     */
    static final double MISSING = -1;

    private final IntPredicate containsKey;
    private final IntToDoubleFunction getter;
    private final IntDoubleConsumer putter;
    private final IntDoubleToDoubleFunction replacer;
    private final IntToDoubleFunction remover;
    private final IntSupplier sizer;
    private final BooleanSupplier emptiness;
    private final Runnable clearer;
    private final IntSupplier keyWalk;
    private final IntSupplier valueWalk;

    IntDoubleMapContainer(IntPredicate containsKey, IntToDoubleFunction getter, IntDoubleConsumer putter,
            IntDoubleToDoubleFunction replacer, IntToDoubleFunction remover, IntSupplier sizer,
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
    static IntDoubleMapContainer ofJ4work(IntDoubleConcurrentHashMap map) {
        return new IntDoubleMapContainer(map::containsKey, key -> map.getOrDefault(key, MISSING), map::put,
                (key, value) -> map.putOrDefault(key, value, MISSING), key -> map.removeOrDefault(key, MISSING),
                map::size, map::isEmpty, map::clear, () -> PrimitiveWalks.drain(map.keyIterator()),
                () -> PrimitiveWalks.drain(map.valueIterator()));
    }

    /**
     * The container over a j4work skip list map: the same one-probe methods as the hash map, and the key and value
     * walks of the skip list, which are in ascending key order.
     */
    static IntDoubleMapContainer ofJ4workSkipList(IntDoubleConcurrentSkipListMap map) {
        return new IntDoubleMapContainer(map::containsKey, key -> map.getOrDefault(key, MISSING), map::put,
                (key, value) -> map.putOrDefault(key, value, MISSING), key -> map.removeOrDefault(key, MISSING),
                map::size, map::isEmpty, map::clear, () -> PrimitiveWalks.drain(map.keyIterator()),
                () -> PrimitiveWalks.drain(map.valueIterator()));
    }

    /**
     * The container over a fastutil map: {@code getOrDefault}, and {@code put} and {@code remove} with the default
     * return value of the map set once, here, to {@link #MISSING}.
     */
    static IntDoubleMapContainer ofFastutil(Int2DoubleMap map) {
        map.defaultReturnValue(MISSING);
        return new IntDoubleMapContainer(map::containsKey, key -> map.getOrDefault(key, MISSING), map::put,
                map::put, map::remove, map::size, map::isEmpty, map::clear,
                () -> PrimitiveWalks.drain(map.keySet().iterator()),
                () -> PrimitiveWalks.drain(map.values().iterator()));
    }

    /**
     * The container over an Eclipse Collections map: {@code getIfAbsent} and {@code removeKeyIfAbsent}. The overwrite
     * is the library's own {@code put}, which returns no previous value, so the overwrite is measured without one. The
     * container answers the slot of the value it wrote, without a read of the map and without a second probe.
     */
    static IntDoubleMapContainer ofEclipse(MutableIntDoubleMap map) {
        return new IntDoubleMapContainer(map::containsKey, key -> map.getIfAbsent(key, MISSING), map::put,
                (key, value) -> overwrite(map, key, value), key -> map.removeKeyIfAbsent(key, MISSING), map::size,
                map::isEmpty, map::clear, () -> PrimitiveWalks.drain(map.keysView().intIterator()),
                () -> PrimitiveWalks.drain(map.values().doubleIterator()));
    }

    /**
     * The factory of the timed container of a j4work map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> j4work(Supplier<IntDoubleConcurrentHashMap> factory) {
        return TimedContainers.ofContainer(() -> ofJ4work(factory.get()));
    }

    /**
     * The factory of the timed container of a j4work skip list map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> j4workSkipList(Supplier<IntDoubleConcurrentSkipListMap> factory) {
        return TimedContainers.ofContainer(() -> ofJ4workSkipList(factory.get()));
    }

    /**
     * The factory of the timed container of a fastutil map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> fastutil(Supplier<Int2DoubleMap> factory) {
        return TimedContainers.ofContainer(() -> ofFastutil(factory.get()));
    }

    /**
     * The factory of the timed container of an Eclipse Collections map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> eclipse(Supplier<MutableIntDoubleMap> factory) {
        return TimedContainers.ofContainer(() -> ofEclipse(factory.get()));
    }

    private static double overwrite(MutableIntDoubleMap map, int key, double value) {
        map.put(key, value);
        return value;
    }

    @Override
    public boolean isMap() {
        return true;
    }

    @Override
    public boolean contains(Keys keys, int slot) {
        return containsKey.test(keys.intKey(slot));
    }

    @Override
    public int get(Keys keys, int slot) {
        final double found = getter.applyAsDouble(keys.intKey(slot));
        return found == MISSING ? ABSENT : Keys.slotOfDoubleValue(found);
    }

    @Override
    public boolean putAndRemove(Keys absent, int slot) {
        final int key = absent.intKey(slot);
        putter.accept(key, absent.doubleValue(slot));
        return remover.applyAsDouble(key) != MISSING;
    }

    @Override
    public int putExisting(Keys present, int slot) {
        final double previous = replacer.applyAsDouble(present.intKey(slot), present.doubleValue(slot));
        return previous == MISSING ? ABSENT : Keys.slotOfDoubleValue(previous);
    }

    @Override
    public boolean remove(Keys keys, int slot) {
        return remover.applyAsDouble(keys.intKey(slot)) != MISSING;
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
            putter.accept(present.intKey(slot), present.doubleValue(slot));
        }
        return sizer.getAsInt();
    }

    @Override
    public int clearAndRefill(Keys present) {
        clearer.run();
        return fill(present);
    }
}
