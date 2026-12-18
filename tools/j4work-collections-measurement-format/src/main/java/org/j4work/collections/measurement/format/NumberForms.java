package org.j4work.collections.measurement.format;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * How a measured number is written: never with more digits than the measurement supports. One method per kind of
 * quantity; a page, a chart label, an axis tick and an alternative text all call these methods and nothing else.
 *
 * <p>The rounds of one cell differ in the second decimal, so a ratio is written with at most two decimals and at most
 * three significant digits. A time is only as exact as its rounds, so it keeps two significant digits. The bytes of
 * one structure are exact by construction and are written whole; an average over entries has at most one decimal.
 * Rounding is half up on the decimal text of the value, so that {@code 0.995} is {@code 1.00}.
 */
public final class NumberForms {

    private static final double STEP = 1000.0;

    /**
     * Significant digits of a ratio: the rounds of a cell agree to about that many.
     */
    private static final int RATIO_DIGITS = 3;

    /**
     * Decimals of a ratio: the rounds of a cell differ in the second decimal, so a third one is noise.
     */
    private static final int RATIO_DECIMALS = 2;

    /**
     * Significant digits of a time and of a rate: the rounds of a cell differ in the second digit.
     */
    private static final int MEASURED_DIGITS = 2;

    /**
     * Decimals of a byte average per entry: a tenth of a byte is the finest the average carries.
     */
    private static final int AVERAGE_DECIMALS = 1;

    /**
     * A time or a rate has no cap on its decimals: only its significant digits limit it.
     */
    private static final int NO_DECIMAL_CAP = Integer.MAX_VALUE;

    /**
     * How a ratio that is not zero but rounds to {@code 0.00} is written, in the manner of the allocation form.
     */
    private static final String BELOW_SMALLEST_RATIO = "< 0.01";

    /**
     * Decimals of a ratio beside a gate whose limit the two-decimal form would equal: the third one tells on which
     * side of the limit the exact value lies.
     */
    private static final int GATE_DECIMALS = 3;

    private static final String[] TIME_UNITS = {"ns", "µs", "ms", "s"};
    private static final String[] RATE_SUFFIXES = {"", "K", "M", "G"};

    private NumberForms() {
    }

    /**
     * A ratio of anything: {@code 0.73}, {@code 1.00}, {@code 0.05}, {@code 9.87}, {@code 12.3}, {@code 123}. From
     * 1,000 on the multiples of a count with three significant digits: {@code 1.23K}. A value that is not zero but
     * smaller than half a hundredth is written {@code < 0.01}, because {@code 0.00} would say it is zero.
     */
    public static String ratio(double ratio) {
        if (ratio < 0.0) {
            return "-" + ratio(-ratio);
        }
        if (ratio == 0.0) {
            return "0.00";
        }
        final BigDecimal decimal = BigDecimal.valueOf(ratio);
        if (decimal.setScale(RATIO_DECIMALS, RoundingMode.HALF_UP).signum() == 0) {
            return BELOW_SMALLEST_RATIO;
        }
        if (roundsToThousand(decimal, RATIO_DIGITS)) {
            return scaled(ratio, RATE_SUFFIXES, "", RATIO_DIGITS);
        }
        return fixed(decimal, RATIO_DIGITS, RATIO_DECIMALS);
    }

    /**
     * A ratio with the times sign, for prose and labels: {@code 0.73×}.
     */
    public static String factor(double ratio) {
        return ratio(ratio) + "×";
    }

    /**
     * A median with the lowest and highest round beside it, all in the form of a ratio: {@code 0.84 [0.80, 0.91]}.
     */
    public static String spread(double median, double lowest, double highest) {
        return ratio(median) + " [" + ratio(lowest) + ", " + ratio(highest) + "]";
    }

    /**
     * A median with its lowest and highest round beside a gate, in the form of a ratio, except that a median whose
     * two-decimal form equals the limit while the exact value is not the limit is written with three decimals, so
     * that {@code 1.004} over a limit of {@code 1.00} does not read {@code 1.00}; the lowest and highest round follow
     * the digits of the median.
     */
    public static String gateSpread(double median, double lowest, double highest, double limit) {
        final BigDecimal exact = BigDecimal.valueOf(median);
        final BigDecimal printed = exact.setScale(RATIO_DECIMALS, RoundingMode.HALF_UP);
        final BigDecimal bound = BigDecimal.valueOf(limit);
        if (printed.compareTo(bound) != 0 || exact.compareTo(bound) == 0) {
            return spread(median, lowest, highest);
        }
        return finer(median) + " [" + finer(lowest) + ", " + finer(highest) + "]";
    }

    private static String finer(double ratio) {
        return BigDecimal.valueOf(ratio).setScale(GATE_DECIMALS, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * A measured time given in nanoseconds, two significant digits, in the unit that keeps the number below 1,000:
     * {@code 1.3 ns}, {@code 12 ns}, {@code 450 ns}, {@code 1.2 µs}.
     */
    public static String time(double nanoseconds) {
        return scaled(nanoseconds, TIME_UNITS, " ", MEASURED_DIGITS);
    }

    /**
     * A measured value that a column gives the unit of, two significant digits and no unit: {@code 12}, {@code 4.5}.
     */
    public static String measured(double value) {
        return fixed(BigDecimal.valueOf(value), MEASURED_DIGITS, NO_DECIMAL_CAP);
    }

    /**
     * A median with the lowest and highest round beside it, all in the form of a measured value: {@code 12 [11, 13]}.
     */
    public static String measuredSpread(double median, double lowest, double highest) {
        return measured(median) + " [" + measured(lowest) + ", " + measured(highest) + "]";
    }

    /**
     * A measured rate in operations per second, two significant digits with the multiple: {@code 4.5M}.
     */
    public static String rate(double operationsPerSecond) {
        return scaled(operationsPerSecond, RATE_SUFFIXES, "", MEASURED_DIGITS);
    }

    /**
     * The bytes of one structure, exact by construction: {@code 48 B}, {@code 104 B}, {@code 1.08 KB}. A whole number
     * below 1,000 with no decimal point; from 1,000 on the multiple with three significant digits.
     */
    public static String structureBytes(long bytes) {
        return Multiples.bytes(bytes);
    }

    /**
     * The bytes of one structure in every digit, for a place where two multiples would print the same figure:
     * {@code 50,331,816 B}.
     */
    public static String wholeBytes(long bytes) {
        return String.format(Locale.ROOT, "%,d B", bytes);
    }

    /**
     * Bytes per entry or per element, an average: {@code 40 B} when whole, otherwise one decimal, {@code 37.3 B}; from
     * 1,000 on the multiple with three significant digits.
     */
    public static String averageBytes(double bytes) {
        final BigDecimal rounded = BigDecimal.valueOf(bytes).setScale(AVERAGE_DECIMALS, RoundingMode.HALF_UP);
        if (rounded.compareTo(BigDecimal.valueOf(STEP)) >= 0) {
            return Multiples.bytes(Math.round(bytes));
        }
        if (rounded.stripTrailingZeros().scale() <= 0) {
            return rounded.setScale(0, RoundingMode.HALF_UP).toPlainString() + " B";
        }
        return rounded.toPlainString() + " B";
    }

    private static String scaled(double value, String[] units, String separator, int digits) {
        double scaledValue = value;
        int unit = 0;
        while (unit < units.length - 1 && roundsToThousand(BigDecimal.valueOf(scaledValue), digits)) {
            scaledValue /= STEP;
            unit++;
        }
        return String.format(Locale.ROOT, "%s%s%s", fixed(BigDecimal.valueOf(scaledValue), digits, NO_DECIMAL_CAP),
                separator, units[unit]);
    }

    private static boolean roundsToThousand(BigDecimal value, int digits) {
        return value.round(new MathContext(digits, RoundingMode.HALF_UP)).compareTo(BigDecimal.valueOf(STEP)) >= 0;
    }

    /**
     * The value with at most {@code digits} significant digits and at most {@code maxDecimals} decimals, trailing
     * zeros kept.
     */
    private static String fixed(BigDecimal value, int digits, int maxDecimals) {
        if (value.signum() == 0) {
            return "0";
        }
        final BigDecimal rounded = value.round(new MathContext(digits, RoundingMode.HALF_UP));
        final int integerDigits = rounded.precision() - rounded.scale();
        final int scale = Math.min(maxDecimals, Math.max(0, digits - integerDigits));
        return rounded.setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }
}
