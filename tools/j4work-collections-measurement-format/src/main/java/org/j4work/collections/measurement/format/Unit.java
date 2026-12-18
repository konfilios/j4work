package org.j4work.collections.measurement.format;

/**
 * What a chart measures; decides how a value is written as a multiple on a label and on an axis tick.
 */
public enum Unit {
    BYTES,
    NANOSECONDS,
    BYTES_PER_ENTRY,
    RATIO,
    COUNT,
    /**
     * {@link #NANOSECONDS} in the form of a recorded page: three significant digits.
     */
    RECORDED_NANOSECONDS,
    /**
     * {@link #BYTES_PER_ENTRY} in the form of a recorded page: three significant digits.
     */
    RECORDED_BYTES_PER_ENTRY,
    /**
     * {@link #RATIO} in the form of a recorded page: three significant digits.
     */
    RECORDED_RATIO,
    /**
     * Bytes allocated per operation: three significant digits, and a value below {@link #SMALLEST_BYTES_PER_OPERATION}
     * is written as below it, because the allocation profiler's figure is recorded to three decimals.
     */
    BYTES_PER_OPERATION;

    /**
     * The smallest number of bytes per operation that is written as a number.
     */
    private static final double SMALLEST_BYTES_PER_OPERATION = 0.01;

    /**
     * How a positive value below {@link #SMALLEST_BYTES_PER_OPERATION} is written.
     */
    private static final String BELOW_SMALLEST_BYTES_PER_OPERATION = "< 0.01 B";

    /**
     * The value as a multiple: {@code 22.6 KB}, {@code 56 ns}, {@code 0.96×}, {@code 65.5K}. Bytes per operation
     * below a hundredth of a byte are {@code < 0.01 B}; zero is {@code 0 B}.
     */
    public String format(double value) {
        return switch (this) {
            case BYTES -> Multiples.bytes(Math.round(value));
            case NANOSECONDS -> Multiples.time(value);
            case BYTES_PER_ENTRY -> NumberForms.averageBytes(value);
            case RATIO -> Multiples.ratio(value);
            case RECORDED_NANOSECONDS -> Multiples.recordedTime(value);
            case RECORDED_BYTES_PER_ENTRY -> Multiples.significant(value) + " B";
            case RECORDED_RATIO -> Multiples.recordedRatio(value);
            case COUNT -> Multiples.count(Math.round(value));
            case BYTES_PER_OPERATION -> bytesPerOperation(value);
        };
    }

    /**
     * This unit in the form of a recorded page: the digits the page was recorded with. A unit that has no separate
     * recorded form is returned as it is.
     */
    public Unit recorded() {
        return switch (this) {
            case NANOSECONDS -> RECORDED_NANOSECONDS;
            case BYTES_PER_ENTRY -> RECORDED_BYTES_PER_ENTRY;
            case RATIO -> RECORDED_RATIO;
            default -> this;
        };
    }

    private static String bytesPerOperation(double value) {
        if (value > 0.0 && value < SMALLEST_BYTES_PER_OPERATION) {
            return BELOW_SMALLEST_BYTES_PER_OPERATION;
        }
        return Multiples.significant(value) + " B";
    }
}
