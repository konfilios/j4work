package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToLongFunction;

/**
 * The factory of one row of the scorecard catalogue: how to build the container of one class filled with a given
 * {@link Keys}, how to clear it, how to count its slots and how to time it. It carries no fact about the row: the key
 * kinds, the size limit, the flags and the hand-stated texts are the {@link RowMetadata} of the same key, which
 * {@link #metadata()} looks up in the {@link RowMetadataCatalog}.
 *
 * @param key         the unique key of the row: the implementation label, a space, the name, as in
 *                    {@link RowMetadata#key()}
 * @param builder     creates a container holding every key of the input data
 * @param clearer     empties a container; {@link #NOT_CLEARABLE} for a row that cannot be cleared
 * @param slotCounter counts allocated table slots
 * @param timedFactory builds the container already wrapped in its {@link TimedContainer}, from a construction
 *                    where the concrete type is known, so nothing downcasts an {@code Object}; null for a row
 *                    that is not timed
 */
public record Row(String key, Function<Keys, Object> builder, Consumer<Object> clearer,
        ToLongFunction<Object> slotCounter, Function<Keys, TimedContainer> timedFactory) {

    /**
     * Marks a row that cannot be cleared (immutable copies).
     */
    public static final Consumer<Object> NOT_CLEARABLE = container -> {
    };

    /**
     * As below, for a generic container made by {@link Fillers}, which is also timed from the same factory.
     */
    public static Row of(String key, Fillers.Filler filler) {
        return of(key, (Function<Keys, Object>) filler).timedBy(filler.timed());
    }

    /**
     * A row with no slot counter, no clearer and no timed factory yet.
     */
    public static Row of(String key, Function<Keys, Object> builder) {
        return new Row(key, builder, NOT_CLEARABLE, SlotCounters.NONE, null);
    }

    /**
     * The input data of the row at the key kind and count: primitive for a specialised row, reference otherwise.
     */
    public Keys keys(KeyKind kind, int count) {
        return Keys.create(kind, count, metadata().primitiveKeyed());
    }

    /**
     * The input data of the row for a map shape: as {@link #keys(KeyKind, int)}, with values of the value kind.
     */
    public Keys keys(MapShape shape, int count) {
        return Keys.create(shape.keyKind(), count, metadata().primitiveKeyed(), shape.valueKind());
    }

    public Row clearedBy(Consumer<Object> newClearer) {
        return new Row(key, builder, newClearer, slotCounter, timedFactory);
    }

    public Row slots(ToLongFunction<Object> newSlotCounter) {
        return new Row(key, builder, clearer, newSlotCounter, timedFactory);
    }

    /**
     * The row with the factory that builds its container already typed and wrapped for the time scorecard.
     */
    public Row timedBy(Function<Keys, TimedContainer> factory) {
        return new Row(key, builder, clearer, slotCounter, factory);
    }

    /**
     * The factory of the timed container; a row without one is refused, never driven through a guessed interface.
     */
    public Function<Keys, TimedContainer> timed() {
        if (timedFactory == null) {
            throw new IllegalArgumentException("the row " + key + " has no timed adapter");
        }
        return timedFactory;
    }

    /**
     * The facts of the row, from the row metadata catalogue of the format module, looked up by {@link #key()}.
     */
    public RowMetadata metadata() {
        return RowMetadataCatalog.byKey(key);
    }
}
