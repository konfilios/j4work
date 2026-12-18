package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.ValueKind;


/**
 * The input data of one time-scorecard cell: the keys the container holds and a second, disjoint set it never holds.
 * Both are in a fixed shuffled order (the same on every row, so every row is built by the same insertion sequence), and
 * the value of slot {@code i} is the {@code Integer} that names slot {@code i} ({@link Keys#slotOfValue}).
 *
 * @param present the keys the container is built with
 * @param absent  keys of the same kind and count that no row holds and that equal no present key
 */
public record TimeInputData(Keys present, Keys absent) {

    /**
     * Seed of the order of the present keys: the same insertion sequence on every row.
     */
    static final long PRESENT_SEED = 5923;
    /**
     * Seed of the order of the absent keys.
     */
    static final long ABSENT_SEED = 5924;

    /**
     * The input data of the row at the key kind, for a container holding {@code population} entries.
     */
    public static TimeInputData of(Row row, KeyKind kind, int population) {
        return of(row, kind, population, ValueKind.OBJECT);
    }

    /**
     * The input data of the row at the key kind and value kind: the value of slot {@code i} is {@code Integer} {@code
     * i} plus the value base for an object-valued shape, and that number in the value kind otherwise, a primitive for
     * a row with primitive keys and boxed for any other.
     */
    public static TimeInputData of(Row row, KeyKind kind, int population, ValueKind valueKind) {
        final boolean primitive = row.metadata().primitiveKeyed();
        return new TimeInputData(Keys.createForTime(kind, population, primitive, 0, PRESENT_SEED, valueKind),
                Keys.createForTime(kind, population, primitive, population, ABSENT_SEED, valueKind));
    }
}
