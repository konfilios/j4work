package org.j4work.collections.reports.chart;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What every generated chart shares: the text colours, the width of text in the 12-pixel monospace face, title
 * wrapping, a round axis step and the escaping and writing of one text element. The charts are deterministic: integer
 * coordinates only, elements in a fixed order, no timestamp or generated identifier, fonts named by family and never
 * embedded.
 */
final class ChartSupport {

    /**
     * The margin around every chart.
     */
    static final int MARGIN = 16;

    /**
     * The colour of text and axes.
     */
    static final String INK = "#111827";

    /**
     * The colour of secondary text.
     */
    static final String MUTED = "#6b7280";

    /**
     * The colour of grid lines.
     */
    static final String GRID = "#e5e7eb";

    /**
     * The colour of the unlabelled grid lines between the labelled ones: lighter than {@link #GRID}, still visible on
     * the white background.
     */
    static final String FINE_GRID = "#f1f3f5";

    private static final int CHARACTER_TENTHS = 36;
    private static final int TENTHS_ROUNDING = 4;
    private static final int TENTHS_PER_PIXEL = 5;
    private static final double STEP_TOLERANCE = 1e-9;
    private static final double[] NICE_MANTISSAS = {1, 2, 5, 10};
    private static final int STEP_DIGITS = 9;
    private static final double THOUSAND = 1000.0;
    private static final String[] COUNT_SUFFIXES = {"", "K", "M", "G"};

    private ChartSupport() {
    }

    /**
     * The width of a text in the 12-pixel monospace face, 7.2 pixels per character, rounded up.
     */
    static int textWidth(String text) {
        return (text.codePointCount(0, text.length()) * CHARACTER_TENTHS + TENTHS_ROUNDING) / TENTHS_PER_PIXEL;
    }

    /**
     * The title in rows of at most {@code width} characters, cut at a comma or a space.
     */
    static List<String> wrap(String text, int width) {
        final List<String> rows = new ArrayList<>();
        String rest = text;
        while (rest.length() > width) {
            int cut = rest.lastIndexOf(", ", width);
            if (cut < 0) {
                cut = rest.lastIndexOf(' ', width);
            }
            if (cut <= 0) {
                break;
            }
            rows.add(rest.substring(0, cut + (rest.charAt(cut) == ',' ? 1 : 0)).strip());
            rest = rest.substring(cut + 1).strip();
        }
        rows.add(rest);
        return rows;
    }

    /**
     * A round axis step (1, 2, 5 or 10 times a power of ten) that gives about {@code targetTicks} ticks.
     */
    static double niceStep(double maximum, int targetTicks) {
        final double raw = maximum / targetTicks;
        final double base = Math.pow(10, Math.floor(Math.log10(raw)));
        final double fraction = raw / base;
        final double nice;
        if (fraction <= 1) {
            nice = 1;
        } else if (fraction <= 2) {
            nice = 2;
        } else if (fraction <= 5) {
            nice = 5;
        } else {
            nice = 10;
        }
        return nice * base;
    }

    /**
     * True when the step is 1, 2 or 5 times a power of ten, the family {@link #niceStep} chooses from.
     */
    static boolean isNiceStep(double step) {
        final double mantissa = step / Math.pow(10, Math.floor(Math.log10(step)));
        for (final double nice : NICE_MANTISSAS) {
            if (Math.abs(mantissa - nice) < STEP_TOLERANCE * nice) {
                return true;
            }
        }
        return false;
    }

    /**
     * The fewest decimals that show the number exactly (0.25: two; 0.5: one; 10: none), judged on nine significant
     * digits so that the rounding error of a division does not add decimals.
     */
    static int decimalsOf(double value) {
        final BigDecimal rounded = new BigDecimal(value).round(new MathContext(STEP_DIGITS)).stripTrailingZeros();
        return Math.max(0, rounded.scale());
    }

    /**
     * The label of a tick of a logarithmic axis: the whole number with the multiple of a plain count from 1,000
     * ({@code 100}, {@code 1K}, {@code 10K}, {@code 1M}, {@code 1G}), never a decimal. The logarithmic axis differs
     * from the linear one, which writes every label as a number of one multiple named once at its end: the ticks of a
     * logarithmic axis span several multiples (1 and 1M on the same axis), so one multiple for the whole axis does not
     * fit and each label carries its own. Meant for the powers of ten of such an axis, which are at least 1.
     */
    static String logarithmicTick(double value) {
        double scaled = value;
        int level = 0;
        while (level < COUNT_SUFFIXES.length - 1 && scaled >= THOUSAND) {
            scaled /= THOUSAND;
            level++;
        }
        return String.format(Locale.ROOT, "%.0f%s", scaled, COUNT_SUFFIXES[level]);
    }

    /**
     * One {@code <text>} element.
     */
    static void text(StringBuilder svg, int x, int y, String anchor, String colour, String size, boolean bold,
            String content) {
        svg.append("<text x=\"").append(x).append("\" y=\"").append(y).append("\" text-anchor=\"").append(anchor)
                .append("\" fill=\"").append(colour).append("\" font-size=\"").append(size).append('"');
        if (bold) {
            svg.append(" font-weight=\"bold\"");
        }
        svg.append('>').append(escape(content)).append("</text>\n");
    }

    /**
     * The text with the four characters XML reserves escaped.
     */
    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
