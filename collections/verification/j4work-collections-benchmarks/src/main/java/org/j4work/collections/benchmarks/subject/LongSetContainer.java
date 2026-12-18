package org.j4work.collections.benchmarks.subject;

import java.util.function.BooleanSupplier;
import java.util.function.LongPredicate;
import java.util.function.IntSupplier;

/**
 * A long set behind {@link TimedContainer}, built from the container's own primitive methods; the library-specific
 * wiring is in {@link TimedContainers}.
 */
final class LongSetContainer extends TimedContainer {

    private final LongPredicate contains;
    private final LongPredicate adder;
    private final LongPredicate remover;
    private final IntSupplier sizer;
    private final BooleanSupplier emptiness;
    private final Runnable clearer;
    private final IntSupplier walk;

    LongSetContainer(LongPredicate contains, LongPredicate adder, LongPredicate remover, IntSupplier sizer,
            BooleanSupplier emptiness, Runnable clearer, IntSupplier walk) {
        this.contains = contains;
        this.adder = adder;
        this.remover = remover;
        this.sizer = sizer;
        this.emptiness = emptiness;
        this.clearer = clearer;
        this.walk = walk;
    }

    @Override
    public boolean isMap() {
        return false;
    }

    @Override
    public boolean contains(Keys keys, int slot) {
        return contains.test(keys.longKey(slot));
    }

    @Override
    public int get(Keys keys, int slot) {
        throw new UnsupportedOperationException("a set has no values");
    }

    @Override
    public boolean putAndRemove(Keys absent, int slot) {
        final long key = absent.longKey(slot);
        return adder.test(key) && remover.test(key);
    }

    @Override
    public int putExisting(Keys present, int slot) {
        return adder.test(present.longKey(slot)) ? ABSENT : slot;
    }

    @Override
    public boolean remove(Keys keys, int slot) {
        return remover.test(keys.longKey(slot));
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
        return walk.getAsInt();
    }

    @Override
    public int iterateValues() {
        throw new UnsupportedOperationException("a set has no values");
    }

    @Override
    public int fill(Keys present) {
        for (int slot = 0; slot < present.count(); slot++) {
            if (!adder.test(present.longKey(slot))) {
                throw new IllegalStateException("slot " + slot + " is already in the set");
            }
        }
        return sizer.getAsInt();
    }

    @Override
    public int clearAndRefill(Keys present) {
        clearer.run();
        return fill(present);
    }
}
