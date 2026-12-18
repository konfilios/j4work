package org.j4work.collections.reports.chart;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.Unit;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders the scaling chart of docs/contributing/measurement-presentation.md as SVG: one line per structure, the time
 * of one operation (vertical, logarithmic) against the number of entries (horizontal, logarithmic), so how an
 * operation's time scales with the size of the container reads as the slope of a line. The two logarithmic axes are the
 * only ones in the generated charts besides the radius of the radar chart. The output is deterministic: integer
 * coordinates only, elements in a fixed order, no timestamp or generated identifier.
 *
 * <p>A point that has no value (a cell that failed, did not apply or never ran) breaks the line: it is not drawn and
 * the line is not joined across it, so a gap is visible and nothing is interpolated. Several structures of one
 * implementation have one colour and are told apart by the dash pattern and the marker shape of their {@code style}.
 */
public final class LineChart {

    /**
     * The fixed width of every chart in pixels.
     */
    public static final int WIDTH = 760;

    /**
     * Left edge of the plot area.
     */
    static final int PLOT_LEFT = 80;

    /**
     * Right edge of the plot area.
     */
    static final int PLOT_RIGHT = WIDTH - 20;

    /**
     * Height of the plot area.
     */
    static final int PLOT_HEIGHT = 320;

    /**
     * The horizontal axis covers 2^0 to 2^20 entries: ONE to HUGE.
     */
    static final int X_BITS = 20;

    private static final int MARGIN = ChartSupport.MARGIN;
    private static final int TITLE_WRAP = 88;
    private static final int TITLE_LINE = 18;
    private static final int LEGEND_ROW = 18;
    private static final int LEGEND_SAMPLE = 28;
    private static final int MARKER = 4;
    private static final int X_LABEL_LINES = 2;
    private static final int X_LABEL_PITCH = 14;
    private static final String[] DASHES = {"", "7 4", "2 4", "8 4 2 4"};
    private static final String FLOOR_COLOUR = "#9ca3af";
    private static final String MINOR_GRID = "#f3f4f6";

    /**
     * One point of a line.
     *
     * @param entries the number of entries (a power of two from 1 to 1,048,576)
     * @param value   nanoseconds, or NaN for a cell without a number
     */
    public record Point(int entries, double value) {
    }

    /**
     * One line.
     *
     * @param label          the structure as printed in the legend
     * @param implementation decides the colour
     * @param style          0 to 3: the dash pattern and marker shape that tell structures of one colour apart
     * @param ordering       "sorted", "unsorted" or "-": a fact of the structure, printed in the legend
     * @param points         the points in ascending order of entries
     */
    public record Series(String label, Implementation implementation, int style, String ordering,
            List<Point> points) {
    }

    private final String title;
    private final String desc;
    private final Unit unit;
    private final List<Series> series;
    private final List<Point> floor;
    private final List<Integer> labelledSizes;
    private final List<String> sizeNames;
    private final StringBuilder svg = new StringBuilder();

    private LineChart(String title, String desc, Unit unit, List<Series> series, List<Point> floor,
            List<Integer> labelledSizes, List<String> sizeNames) {
        this.title = title;
        this.desc = desc;
        this.unit = unit;
        this.series = series;
        this.floor = floor;
        this.labelledSizes = labelledSizes;
        this.sizeNames = sizeNames;
    }

    /**
     * Renders the chart.
     *
     * @param name       the file name stem
     * @param title      the title, with the unit and "log-log" in it
     * @param desc       the alternative text, at least 40 characters
     * @param unit       how a value is written as a multiple on an axis tick
     * @param series     the lines, in legend order
     * @param floor      the floor of the harness as a dotted grey line, or an empty list
     * @param sizes      the entry counts the horizontal axis is labelled at, ascending
     * @param sizeNames  the names of those sizes (the size classes), the same length as {@code sizes}
     */
    public static ChartFile render(String name, String title, String desc, Unit unit, List<Series> series,
            List<Point> floor, List<Integer> sizes, List<String> sizeNames) {
        if (sizes.size() != sizeNames.size()) {
            throw new IllegalArgumentException("a name for every labelled size is required");
        }
        for (final Series line : series) {
            for (final Point point : line.points()) {
                check(point);
            }
        }
        floor.forEach(LineChart::check);
        return new ChartFile(name, desc, new LineChart(title, desc, unit, series, floor, sizes, sizeNames).draw());
    }

    private static void check(Point point) {
        if (Integer.bitCount(point.entries()) != 1 || point.entries() > 1 << X_BITS) {
            throw new IllegalArgumentException("entries " + point.entries() + " is not a power of two up to 2^20");
        }
        if (!Double.isNaN(point.value()) && point.value() <= 0) {
            throw new IllegalArgumentException("a logarithmic axis cannot hold " + point.value());
        }
    }

    /**
     * The x pixel of an entry count: linear in the number of doublings.
     */
    static int xOf(int entries) {
        final int doublings = Integer.numberOfTrailingZeros(entries);
        return PLOT_LEFT + (int) Math.round((double) doublings / X_BITS * (PLOT_RIGHT - PLOT_LEFT));
    }

    private double lowest() {
        double low = Double.MAX_VALUE;
        for (final Point point : allPoints()) {
            if (!Double.isNaN(point.value())) {
                low = Math.min(low, point.value());
            }
        }
        return low == Double.MAX_VALUE ? 1 : low;
    }

    private double highest() {
        double high = 0;
        for (final Point point : allPoints()) {
            if (!Double.isNaN(point.value())) {
                high = Math.max(high, point.value());
            }
        }
        return high == 0 ? 10 : high;
    }

    private List<Point> allPoints() {
        final List<Point> all = new ArrayList<>(floor);
        series.forEach(line -> all.addAll(line.points()));
        return all;
    }

    private String draw() {
        final int lowExponent = (int) Math.floor(Math.log10(lowest()));
        int highExponent = (int) Math.ceil(Math.log10(highest()));
        if (highExponent == lowExponent) {
            highExponent++;
        }
        final List<String> titleLines = ChartSupport.wrap(title, TITLE_WRAP);
        final int plotTop = MARGIN + titleLines.size() * TITLE_LINE + 8;
        final int plotBottom = plotTop + PLOT_HEIGHT;
        final int legendTop = plotBottom + X_LABEL_LINES * X_LABEL_PITCH + 22;
        final int rows = series.size() + (floor.isEmpty() ? 0 : 1) + 1;
        final int height = legendTop + rows * LEGEND_ROW + MARGIN;

        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(WIDTH).append("\" height=\"")
                .append(height).append("\" viewBox=\"0 0 ").append(WIDTH).append(' ').append(height)
                .append("\" font-family=\"monospace\" font-size=\"12\" role=\"img\">\n");
        svg.append("<title>").append(ChartSupport.escape(title)).append("</title>\n");
        svg.append("<desc>").append(ChartSupport.escape(desc)).append("</desc>\n");
        svg.append("<rect width=\"").append(WIDTH).append("\" height=\"").append(height)
                .append("\" fill=\"#ffffff\"/>\n");
        for (int index = 0; index < titleLines.size(); index++) {
            ChartSupport.text(svg, MARGIN, MARGIN + 12 + index * TITLE_LINE, "start", ChartSupport.INK, "13", true,
                    titleLines.get(index));
        }
        yAxis(plotTop, lowExponent, highExponent);
        xAxis(plotTop, plotBottom);
        if (!floor.isEmpty()) {
            line(floor, plotTop, lowExponent, highExponent, FLOOR_COLOUR, "1 3", -1);
        }
        for (final Series line : series) {
            line(line.points(), plotTop, lowExponent, highExponent, line.implementation().colour(),
                    DASHES[line.style() % DASHES.length], line.style() % DASHES.length);
        }
        legend(legendTop);
        svg.append("</svg>\n");
        return svg.toString();
    }

    private int yOf(double value, int plotTop, int lowExponent, int highExponent) {
        final double fraction = (Math.log10(value) - lowExponent) / (highExponent - lowExponent);
        return plotTop + PLOT_HEIGHT - (int) Math.round(fraction * PLOT_HEIGHT);
    }

    private void yAxis(int plotTop, int lowExponent, int highExponent) {
        for (int exponent = lowExponent; exponent <= highExponent; exponent++) {
            final int y = yOf(Math.pow(10, exponent), plotTop, lowExponent, highExponent);
            if (exponent < highExponent) {
                for (final int multiple : new int[] {2, 5}) {
                    final int minor = yOf(multiple * Math.pow(10, exponent), plotTop, lowExponent, highExponent);
                    svg.append("<line x1=\"").append(PLOT_LEFT).append("\" y1=\"").append(minor).append("\" x2=\"")
                            .append(PLOT_RIGHT).append("\" y2=\"").append(minor).append("\" stroke=\"")
                            .append(MINOR_GRID).append("\"/>\n");
                }
            }
            svg.append("<line x1=\"").append(PLOT_LEFT).append("\" y1=\"").append(y).append("\" x2=\"")
                    .append(PLOT_RIGHT).append("\" y2=\"").append(y).append("\" stroke=\"").append(ChartSupport.GRID)
                    .append("\"/>\n");
            ChartSupport.text(svg, PLOT_LEFT - 6, y + 4, "end", ChartSupport.MUTED, "11", false,
                    unit.format(Math.pow(10, exponent)));
        }
    }

    private void xAxis(int plotTop, int plotBottom) {
        for (int index = 0; index < labelledSizes.size(); index++) {
            final int x = xOf(labelledSizes.get(index));
            svg.append("<line x1=\"").append(x).append("\" y1=\"").append(plotTop).append("\" x2=\"").append(x)
                    .append("\" y2=\"").append(plotBottom).append("\" stroke=\"").append(ChartSupport.GRID)
                    .append("\"/>\n");
            ChartSupport.text(svg, x, plotBottom + X_LABEL_PITCH, "middle", ChartSupport.INK, "11", false,
                    sizeNames.get(index));
            ChartSupport.text(svg, x, plotBottom + 2 * X_LABEL_PITCH, "middle", ChartSupport.MUTED, "11", false,
                    Unit.COUNT.format(labelledSizes.get(index)));
        }
    }

    private void line(List<Point> points, int plotTop, int lowExponent, int highExponent, String colour,
            String dash, int marker) {
        final List<int[]> run = new ArrayList<>();
        for (final Point point : points) {
            if (Double.isNaN(point.value())) {
                flush(run, colour, dash, marker);
                continue;
            }
            run.add(new int[] {xOf(point.entries()), yOf(point.value(), plotTop, lowExponent, highExponent)});
        }
        flush(run, colour, dash, marker);
    }

    private void flush(List<int[]> run, String colour, String dash, int marker) {
        if (run.size() > 1) {
            svg.append("<polyline fill=\"none\" stroke=\"").append(colour).append("\" stroke-width=\"2\"");
            if (!dash.isEmpty()) {
                svg.append(" stroke-dasharray=\"").append(dash).append('"');
            }
            svg.append(" points=\"");
            for (int index = 0; index < run.size(); index++) {
                svg.append(index == 0 ? "" : " ").append(run.get(index)[0]).append(',').append(run.get(index)[1]);
            }
            svg.append("\"/>\n");
        }
        if (marker >= 0) {
            for (final int[] point : run) {
                marker(point[0], point[1], colour, marker);
            }
        }
        run.clear();
    }

    private void marker(int x, int y, String colour, int shape) {
        switch (shape) {
            case 0 -> svg.append("<circle cx=\"").append(x).append("\" cy=\"").append(y).append("\" r=\"")
                    .append(MARKER).append("\" fill=\"").append(colour).append("\"/>\n");
            case 1 -> svg.append("<rect x=\"").append(x - MARKER).append("\" y=\"").append(y - MARKER)
                    .append("\" width=\"").append(2 * MARKER).append("\" height=\"").append(2 * MARKER)
                    .append("\" fill=\"").append(colour).append("\"/>\n");
            case 2 -> svg.append("<polygon points=\"").append(x).append(',').append(y - MARKER - 1).append(' ')
                    .append(x + MARKER + 1).append(',').append(y + MARKER).append(' ').append(x - MARKER - 1)
                    .append(',').append(y + MARKER).append("\" fill=\"").append(colour).append("\"/>\n");
            default -> svg.append("<polygon points=\"").append(x).append(',').append(y - MARKER - 1).append(' ')
                    .append(x + MARKER + 1).append(',').append(y).append(' ').append(x).append(',')
                    .append(y + MARKER + 1).append(' ').append(x - MARKER - 1).append(',').append(y)
                    .append("\" fill=\"").append(colour).append("\"/>\n");
        }
    }

    private void legend(int top) {
        int widest = 0;
        for (final Series line : series) {
            widest = Math.max(widest, ChartSupport.textWidth(line.label()));
        }
        final int orderingX = MARGIN + LEGEND_SAMPLE + 10 + widest + 20;
        int y = top;
        ChartSupport.text(svg, MARGIN + LEGEND_SAMPLE + 10, y, "start", ChartSupport.MUTED, "11", false, "structure");
        ChartSupport.text(svg, orderingX, y, "start", ChartSupport.MUTED, "11", false, "sorted");
        for (final Series line : series) {
            y += LEGEND_ROW;
            final String dash = DASHES[line.style() % DASHES.length];
            svg.append("<line x1=\"").append(MARGIN).append("\" y1=\"").append(y - 4).append("\" x2=\"")
                    .append(MARGIN + LEGEND_SAMPLE).append("\" y2=\"").append(y - 4).append("\" stroke=\"")
                    .append(line.implementation().colour()).append("\" stroke-width=\"2\"");
            if (!dash.isEmpty()) {
                svg.append(" stroke-dasharray=\"").append(dash).append('"');
            }
            svg.append("/>\n");
            marker(MARGIN + LEGEND_SAMPLE / 2, y - 4, line.implementation().colour(), line.style() % DASHES.length);
            ChartSupport.text(svg, MARGIN + LEGEND_SAMPLE + 10, y, "start", ChartSupport.INK, "12", false,
                    line.label());
            ChartSupport.text(svg, orderingX, y, "start", ChartSupport.INK, "12", false, line.ordering());
        }
        if (!floor.isEmpty()) {
            y += LEGEND_ROW;
            svg.append("<line x1=\"").append(MARGIN).append("\" y1=\"").append(y - 4).append("\" x2=\"")
                    .append(MARGIN + LEGEND_SAMPLE).append("\" y2=\"").append(y - 4).append("\" stroke=\"")
                    .append(FLOOR_COLOUR).append("\" stroke-width=\"2\" stroke-dasharray=\"1 3\"/>\n");
            ChartSupport.text(svg, MARGIN + LEGEND_SAMPLE + 10, y, "start", ChartSupport.MUTED, "12", false,
                    "harness floor (the loop with no container call)");
        }
    }
}
