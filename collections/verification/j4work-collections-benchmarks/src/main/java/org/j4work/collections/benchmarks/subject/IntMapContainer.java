package org.j4work.collections.benchmarks.subject;

import java.util.function.BooleanSupplier;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;

/**
 * An int-keyed map with object values behind {@link TimedContainer}, built from the container's own primitive
 * methods; the library-specific wiring is in {@link TimedContainers}.
 */
final class IntMapContainer extends TimedContainer {

    /**
     * {@code put(int, Object)} returning the previous value or null.
     */
    @FunctionalInterface
    interface Put {
        Object put(int key, Object value);
    }

    private final IntFunction<Object> getter;
    private final IntPredicate containsKey;
    private final Put putter;
    private final IntFunction<Object> remover;
    private final IntSupplier sizer;
    private final BooleanSupplier emptiness;
    private final Runnable clearer;
    private final IntSupplier keyWalk;
    private final IntSupplier valueWalk;

    IntMapContainer(IntFunction<Object> getter, IntPredicate containsKey, Put putter, IntFunction<Object> remover,
            IntSupplier sizer, BooleanSupplier emptiness, Runnable clearer, IntSupplier keyWalk,
            IntSupplier valueWalk) {
        this.getter = getter;
        this.containsKey = containsKey;
        this.putter = putter;
        this.remover = remover;
        this.sizer = sizer;
        this.emptiness = emptiness;
        this.clearer = clearer;
        this.keyWalk = keyWalk;
        this.valueWalk = valueWalk;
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
        final Object found = getter.apply(keys.intKey(slot));
        return found == null ? ABSENT : Keys.slotOfValue(found);
    }

    @Override
    public boolean putAndRemove(Keys absent, int slot) {
        final int key = absent.intKey(slot);
        putter.put(key, absent.value(slot));
        return remover.apply(key) != null;
    }

    @Override
    public int putExisting(Keys present, int slot) {
        final Object previous = putter.put(present.intKey(slot), present.value(slot));
        return previous == null ? ABSENT : Keys.slotOfValue(previous);
    }

    @Override
    public boolean remove(Keys keys, int slot) {
        return remover.apply(keys.intKey(slot)) != null;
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
            putter.put(present.intKey(slot), present.value(slot));
        }
        return sizer.getAsInt();
    }

    @Override
    public int clearAndRefill(Keys present) {
        clearer.run();
        return fill(present);
    }
}
