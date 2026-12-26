// Generated; do not edit by hand.

package org.j4work.collections.benchmarks.subject;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.LongPredicate;
import java.util.function.LongToIntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import org.eclipse.collections.api.map.primitive.MutableLongIntMap;
import org.j4work.collections.chm.primitive.map.LongIntConcurrentHashMap;
import org.j4work.collections.skiplist.primitive.map.LongIntConcurrentSkipListMap;
import org.j4work.function.LongIntConsumer;
import org.j4work.function.LongIntToIntFunction;

/**
 * A map with {@code long} keys and {@code int} values behind {@link TimedContainer}, driven only through the
 * primitive methods of the map and its library: no key and no value is boxed on the way in or out, and nothing is
 * widened. A lookup, a replacement and a removal use the one-probe form of the library that answers {@link #MISSING}
 * for an absent key. The wiring of each library is a factory of this class: {@link #ofJ4work},
 * {@link #ofJ4workSkipList}, {@link #ofFastutil} and {@link #ofEclipse}.
 */
class LongIntMapContainer extends TimedContainer {

    /**
     * What a lookup, a replacement or a removal answers for an absent key. It lies outside the time input data, whose
     * values are 3,000,000 and above.
     */
    static final int MISSING = -1;

    private final LongPredicate containsKey;
    private final LongToIntFunction getter;
    private final LongIntConsumer putter;
    private final LongIntToIntFunction replacer;
    private final LongToIntFunction remover;
    private final IntSupplier sizer;
    private final BooleanSupplier emptiness;
    private final Runnable clearer;
    private final IntSupplier keyWalk;
    private final IntSupplier valueWalk;

    LongIntMapContainer(LongPredicate containsKey, LongToIntFunction getter, LongIntConsumer putter,
            LongIntToIntFunction replacer, LongToIntFunction remover, IntSupplier sizer,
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
    static LongIntMapContainer ofJ4work(LongIntConcurrentHashMap map) {
        return new LongIntMapContainer(map::containsKey, key -> map.getOrDefault(key, MISSING), map::put,
                (key, value) -> map.putOrDefault(key, value, MISSING), key -> map.removeOrDefault(key, MISSING),
                map::size, map::isEmpty, map::clear, () -> PrimitiveWalks.drain(map.keyIterator()),
                () -> PrimitiveWalks.drain(map.valueIterator()));
    }

    /**
     * The container over a j4work skip list map: the same one-probe methods as the hash map, and the key and value
     * walks of the skip list, which are in ascending key order.
     */
    static LongIntMapContainer ofJ4workSkipList(LongIntConcurrentSkipListMap map) {
        return new LongIntMapContainer(map::containsKey, key -> map.getOrDefault(key, MISSING), map::put,
                (key, value) -> map.putOrDefault(key, value, MISSING), key -> map.removeOrDefault(key, MISSING),
                map::size, map::isEmpty, map::clear, () -> PrimitiveWalks.drain(map.keyIterator()),
                () -> PrimitiveWalks.drain(map.valueIterator()));
    }

    /**
     * The container over a fastutil map: {@code getOrDefault}, and {@code put} and {@code remove} with the default
     * return value of the map set once, here, to {@link #MISSING}.
     */
    static LongIntMapContainer ofFastutil(Long2IntMap map) {
        map.defaultReturnValue(MISSING);
        return new LongIntMapContainer(map::containsKey, key -> map.getOrDefault(key, MISSING), map::put,
                map::put, map::remove, map::size, map::isEmpty, map::clear,
                () -> PrimitiveWalks.drain(map.keySet().iterator()),
                () -> PrimitiveWalks.drain(map.values().iterator()));
    }

    /**
     * The container over an Eclipse Collections map: {@code getIfAbsent} and {@code removeKeyIfAbsent}. The overwrite
     * is the library's own {@code put}, which returns no previous value, so the overwrite is measured without one. The
     * container answers the slot of the value it wrote, without a read of the map and without a second probe.
     */
    static LongIntMapContainer ofEclipse(MutableLongIntMap map) {
        return new LongIntMapContainer(map::containsKey, key -> map.getIfAbsent(key, MISSING), map::put,
                (key, value) -> overwrite(map, key, value), key -> map.removeKeyIfAbsent(key, MISSING), map::size,
                map::isEmpty, map::clear, () -> PrimitiveWalks.drain(map.keysView().longIterator()),
                () -> PrimitiveWalks.drain(map.values().intIterator()));
    }

    /**
     * The factory of the timed container of a j4work map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> j4work(Supplier<LongIntConcurrentHashMap> factory) {
        return TimedContainers.ofContainer(() -> ofJ4work(factory.get()));
    }

    /**
     * The factory of the timed container of a j4work skip list map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> j4workSkipList(Supplier<LongIntConcurrentSkipListMap> factory) {
        return TimedContainers.ofContainer(() -> ofJ4workSkipList(factory.get()));
    }

    /**
     * The factory of the timed container of a fastutil map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> fastutil(Supplier<Long2IntMap> factory) {
        return TimedContainers.ofContainer(() -> ofFastutil(factory.get()));
    }

    /**
     * The factory of the timed container of an Eclipse Collections map, filled with the keys of the input data.
     */
    static Function<Keys, TimedContainer> eclipse(Supplier<MutableLongIntMap> factory) {
        return TimedContainers.ofContainer(() -> ofEclipse(factory.get()));
    }

    private static int overwrite(MutableLongIntMap map, long key, int value) {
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
        final int found = getter.applyAsInt(keys.longKey(slot));
        return found == MISSING ? ABSENT : Keys.slotOfIntValue(found);
    }

    @Override
    public boolean putAndRemove(Keys absent, int slot) {
        final long key = absent.longKey(slot);
        putter.accept(key, absent.intValue(slot));
        return remover.applyAsInt(key) != MISSING;
    }

    @Override
    public int putExisting(Keys present, int slot) {
        final int previous = replacer.applyAsInt(present.longKey(slot), present.intValue(slot));
        return previous == MISSING ? ABSENT : Keys.slotOfIntValue(previous);
    }

    @Override
    public boolean remove(Keys keys, int slot) {
        return remover.applyAsInt(keys.longKey(slot)) != MISSING;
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
            putter.accept(present.longKey(slot), present.intValue(slot));
        }
        return sizer.getAsInt();
    }

    @Override
    public int clearAndRefill(Keys present) {
        clearer.run();
        return fill(present);
    }
}
