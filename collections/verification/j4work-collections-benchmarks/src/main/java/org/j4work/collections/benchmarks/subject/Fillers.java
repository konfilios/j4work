package org.j4work.collections.benchmarks.subject;

import java.util.Collection;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Builders and clearers for rows over the generic JDK interfaces.
 */
public final class Fillers {

    /**
     * Clears any {@link Map}.
     */
    public static final Consumer<Object> CLEAR_MAP = container -> ((Map<?, ?>) container).clear();

    /**
     * Clears any {@link Collection}.
     */
    public static final Consumer<Object> CLEAR_COLLECTION = container -> ((Collection<?>) container).clear();

    /**
     * The fixed seed of {@link #pinningRandomSeed}.
     */
    private static final int PINNED_SEED = 0x2545F491;

    private Fillers() {
    }

    /**
     * Makes a builder of a randomised structure (the skip lists flip coins for their index levels) reproducible by
     * pinning the building thread's random seed first.
     */
    public static Function<Keys, Object> pinningRandomSeed(Function<Keys, Object> builder) {
        return keys -> {
            RawFields.pinSecondaryRandomSeed(PINNED_SEED);
            return builder.apply(keys);
        };
    }

    /**
     * The row with its builder and its timed factory pinning the building thread's primary random seed first: the
     * primitive skip lists draw the heights of their index towers from it, so the structure and its measured size are
     * the same on every run.
     */
    public static Row pinningPrimaryRandomSeed(Row row) {
        final Function<Keys, TimedContainer> timed = row.timed();
        return new Row(row.key(), keys -> {
            RawFields.pinPrimaryRandomSeed(PINNED_SEED);
            return row.builder().apply(keys);
        }, row.clearer(), row.slotCounter(), keys -> {
            RawFields.pinPrimaryRandomSeed(PINNED_SEED);
            return timed.apply(keys);
        });
    }

    /**
     * A builder of a generic container that also builds the same container already wrapped for the time scorecard, from
     * the same typed factory, so a row made with {@link #mapOf} or {@link #collectionOf} needs no cast to be timed.
     */
    public static final class Filler implements Function<Keys, Object> {

        private final Function<Keys, Object> builder;
        private final Function<Keys, TimedContainer> timed;

        Filler(Function<Keys, Object> builder, Function<Keys, TimedContainer> timed) {
            this.builder = builder;
            this.timed = timed;
        }

        @Override
        public Object apply(Keys keys) {
            return builder.apply(keys);
        }

        /**
         * The factory of the wrapped container.
         */
        public Function<Keys, TimedContainer> timed() {
            return timed;
        }
    }

    /**
     * As {@link #pinningRandomSeed(Function)}, for both the plain and the timed build.
     */
    public static Filler pinningRandomSeed(Filler filler) {
        return new Filler(pinningRandomSeed((Function<Keys, Object>) filler), keys -> {
            RawFields.pinSecondaryRandomSeed(PINNED_SEED);
            return filler.timed().apply(keys);
        });
    }

    /**
     * Builds a map holding every key of the input data, each with its own value object.
     */
    public static Filler mapOf(Supplier<? extends Map<Object, Object>> factory) {
        return new Filler(keys -> {
            final Map<Object, Object> map = factory.get();
            for (int index = 0; index < keys.count(); index++) {
                map.put(keys.key(index), keys.value(index));
            }
            return map;
        }, TimedContainers.ofMap(factory));
    }

    /**
     * Builds a set or list holding every key of the input data.
     */
    public static Filler collectionOf(Supplier<? extends Collection<Object>> factory) {
        return new Filler(keys -> {
            final Collection<Object> collection = factory.get();
            for (int index = 0; index < keys.count(); index++) {
                collection.add(keys.key(index));
            }
            return collection;
        }, TimedContainers.ofCollection(factory));
    }

    /**
     * A builder that creates the container with the factory and puts every entry of the input data into it.
     */
    public static <M> Function<Keys, Object> entriesOf(Supplier<M> factory, EntryAdder<M> adder) {
        return keys -> {
            final M map = factory.get();
            for (int index = 0; index < keys.count(); index++) {
                adder.add(map, keys, index);
            }
            return map;
        };
    }

    /**
     * A clearer of a container whose class is not a {@link Map} or a {@link Collection}: the one cast to its type is
     * made here.
     */
    public static <M> Consumer<Object> clearerOf(Class<M> type, Consumer<M> clear) {
        return container -> clear.accept(type.cast(container));
    }
}
