package org.j4work.collections.measurement.format;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Human-readable multiples for prose, chart labels and axis ticks: decimal (K = 10^3, M = 10^6, G = 10^9), three
 * significant digits with trailing zeros kept, the unit once. {@code 720 B}, {@code 22.6 KB}, {@code 41.9 MB},
 * {@code 56 ns}, {@code 1.2 µs}, {@code 1.05M}, {@code 0.96×}, {@code 38.7K×}. A value below 1,000 has no multiple.
 */
public final class Multiples {

    private static final double STEP = 1000.0;
    private static final int DIGITS = 3;
    static final String[] BYTE_UNITS = {"B", "KB", "MB", "GB", "TB"};
    static final String[] TIME_UNITS = {"ns", "µs", "ms", "s"};
    static final String[] COUNT_SUFFIXES = {"", "K", "M", "G"};

    /**
     * The symbols of the multiples of a ratio on an axis: none below 1,000, then {@code K×}, {@code M×}, {@code G×}.
     */
    static final String[] RATIO_AXIS_SYMBOLS = {"", "K×", "M×", "G×"};

    private Multiples() {
    }

    /**
     * The index of the multiple an axis that ends at the given top value is written in: the largest power of 1,000
     * that is at most the top, but not beyond the last of {@code multiples}; 0 for a top below 1,000.
     */
    static int axisLevel(double top, String[] multiples) {
        int level = 0;
        double scaledTop = top;
        while (level < multiples.length - 1 && scaledTop >= STEP) {
            scaledTop /= STEP;
            level++;
        }
        return level;
    }

    /**
     * The number a value of the base unit is divided by to be written in the multiple at the index.
     */
    static double axisDivisor(int level) {
        return Math.pow(STEP, level);
    }

    /**
     * Bytes: {@code 999 B}, {@code 1.00 KB}, {@code 22.6 KB}, {@code 88.1 MB}.
     */
    public static String bytes(long bytes) {
        if (bytes < 0) {
            return "-" + bytes(-bytes);
        }
        if (bytes < STEP) {
            return bytes + " B";
        }
        return scaled(bytes, BYTE_UNITS, " ");
    }

    /**
     * Time given in nanoseconds, two significant digits: {@code 56 ns}, {@code 1.2 µs}, {@code 4.2 ms}.
     */
    public static String time(double nanoseconds) {
        return NumberForms.time(nanoseconds);
    }

    /**
     * A count: {@code 256}, {@code 65.5K}, {@code 1.05M}.
     */
    public static String count(long count) {
        if (count < 0) {
            return "-" + count(-count);
        }
        if (count < STEP) {
            return Long.toString(count);
        }
        return scaled(count, COUNT_SUFFIXES, "");
    }

    /**
     * A count of entries: {@code 1 entry}, {@code 256 entries}, {@code 1.05M entries}.
     */
    public static String entries(long count) {
        return count == 1 ? "1 entry" : count(count) + " entries";
    }

    /**
     * Time given in nanoseconds, three significant digits, as a recorded page wrote it: {@code 56.3 ns},
     * {@code 1.21 µs}, {@code 4.20 ms}.
     */
    public static String recordedTime(double nanoseconds) {
        return scaled(nanoseconds, TIME_UNITS, " ");
    }

    /**
     * A ratio with three significant digits, as a recorded page wrote it: {@code 0.957×}, {@code 12.3×}, and from
     * 1,000 the multiples of a count: {@code 38.7K×}.
     */
    public static String recordedRatio(double ratio) {
        return scaled(ratio, COUNT_SUFFIXES, "") + "×";
    }

    /**
     * A ratio, at most two decimals and three significant digits: {@code 0.96×}, {@code 12.3×}, and from 1,000 the
     * multiples of a count: {@code 38.7K×}.
     */
    public static String ratio(double ratio) {
        return NumberForms.factor(ratio);
    }

    /**
     * A number with no unit, three significant digits: {@code 0.957}, {@code 1.05}. Zero is {@code 0}.
     */
    public static String significant(double value) {
        if (value == 0.0) {
            return "0";
        }
        final BigDecimal rounded = new BigDecimal(value).round(new MathContext(DIGITS, RoundingMode.HALF_UP));
        final int integerDigits = rounded.precision() - rounded.scale();
        final int scale = Math.max(0, DIGITS - integerDigits);
        return rounded.setScale(scale, RoundingMode.HALF_UP).toPlainString().replace(',', '.');
    }

    private static String scaled(double value, String[] units, String separator) {
        double scaledValue = value;
        int unit = 0;
        while (unit < units.length - 1 && roundsToThousand(scaledValue)) {
            scaledValue /= STEP;
            unit++;
        }
        return String.format(Locale.ROOT, "%s%s%s", significant(scaledValue), separator, units[unit]);
    }

    /**
     * True when the value, shown with three significant digits, would read 1000 or more.
     */
    private static boolean roundsToThousand(double value) {
        return new BigDecimal(value).round(new MathContext(DIGITS, RoundingMode.HALF_UP))
                .compareTo(BigDecimal.valueOf(STEP)) >= 0;
    }
}
