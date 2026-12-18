package org.j4work.collections.reports.chart;

import java.util.ArrayList;
import java.util.List;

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

    private static final int CHARACTER_TENTHS = 36;
    private static final int TENTHS_ROUNDING = 4;
    private static final int TENTHS_PER_PIXEL = 5;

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
