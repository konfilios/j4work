package org.j4work.collections.reports.chart;

import org.j4work.collections.measurement.format.Implementation;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders the radar chart of docs/contributing/measurement-presentation.md as SVG: the structures of a row set over
 * several dimensions at once. The polygon is as many-sided as the chart has axes. The radius of a point is given by the
 * caller in {@code [0, 1]}: 1 on the outer edge is the best structure on the chart on that axis and the radius falls
 * with the logarithm of how many times worse a structure is (see {@code RadarAxes}); the rings are drawn at the
 * multiples of the best that the caller names. A dimension that was not measured for a structure is a gap, never an
 * estimate: that structure has no point on the axis and its outline is not joined across it. The output is
 * deterministic: integer coordinates only, elements in a fixed order, no timestamp or generated identifier.
 */
public final class RadarChart {

    /**
     * The fixed width of every chart in pixels.
     */
    public static final int WIDTH = 760;

    /**
     * Radius of the outer edge of the plot in pixels.
     */
    static final int RADIUS = 220;

    private static final int MARGIN = ChartSupport.MARGIN;
    private static final int TITLE_WRAP = 88;
    private static final int TITLE_LINE = 18;
    private static final int LEGEND_ROW = 18;
    private static final int LEGEND_SAMPLE = 28;
    private static final int LABEL_GAP = 14;
    private static final int MARKER = 4;
    private static final int CLAMP_RING = 4;
    private static final int NOTE_LINE = 15;
    private static final int TOP_ROOM = 40;
    private static final String[] DASHES = {"", "7 4", "2 4", "8 4 2 4"};

    /**
     * One axis.
     *
     * @param label the name printed outside the end of the axis
     */
    public record Axis(String label) {
    }

    /**
     * One ring.
     *
     * @param radius 0 to 1: the distance from the centre in units of the outer radius
     * @param label  what it means, printed beside the first axis ("2x")
     */
    public record Ring(double radius, String label) {
    }

    /**
     * One structure of the row set.
     *
     * @param label          the structure as printed in the legend
     * @param implementation decides the colour
     * @param style          0 to 3: the dash pattern and marker shape that tell structures of one colour apart
     * @param ordering       "sorted", "unsorted" or "-"
     * @param radii          one per axis, in {@code [0, 1]}; NaN for an axis that was not measured
     * @param clamped        one per axis: the value was worse than the scale reaches and sits at the centre
     * @param gaps           what the legend says about the axes without a point, empty when there is none
     */
    public record Entry(String label, Implementation implementation, int style, String ordering, double[] radii,
            boolean[] clamped, String gaps) {
    }

    private final String title;
    private final String desc;
    private final List<Axis> axes;
    private final List<Ring> rings;
    private final List<Entry> entries;
    private final List<String> notes;
    private final StringBuilder svg = new StringBuilder();

    private RadarChart(String title, String desc, List<Axis> axes, List<Ring> rings, List<Entry> entries,
            List<String> notes) {
        this.title = title;
        this.desc = desc;
        this.axes = axes;
        this.rings = rings;
        this.entries = entries;
        this.notes = notes;
    }

    /**
     * Renders the chart.
     *
     * @param name    the file name stem
     * @param title   the title
     * @param desc    the alternative text, at least 40 characters
     * @param axes    the axes, clockwise from the top
     * @param rings   the rings, outermost first
     * @param entries the structures, in legend order
     * @param notes   lines under the legend: what the rings and the categorical axis mean
     */
    public static ChartFile render(String name, String title, String desc, List<Axis> axes, List<Ring> rings,
            List<Entry> entries, List<String> notes) {
        if (axes.size() < 3) {
            throw new IllegalArgumentException("a radar chart needs at least three axes");
        }
        for (final Entry entry : entries) {
            if (entry.radii().length != axes.size() || entry.clamped().length != axes.size()) {
                throw new IllegalArgumentException(entry.label() + " has no value for every axis");
            }
            for (final double radius : entry.radii()) {
                if (!Double.isNaN(radius) && (radius < 0 || radius > 1)) {
                    throw new IllegalArgumentException("radius " + radius + " is outside 0 to 1");
                }
            }
        }
        return new ChartFile(name, desc, new RadarChart(title, desc, axes, rings, entries, notes).draw());
    }

    /**
     * The x pixel of a point on axis {@code index} at the radius.
     */
    static int xOf(int index, int count, double radius, int centreX) {
        return centreX + (int) Math.round(radius * RADIUS * Math.cos(angle(index, count)));
    }

    /**
     * The y pixel of a point on axis {@code index} at the radius.
     */
    static int yOf(int index, int count, double radius, int centreY) {
        return centreY + (int) Math.round(radius * RADIUS * Math.sin(angle(index, count)));
    }

    private static double angle(int index, int count) {
        return -Math.PI / 2 + 2 * Math.PI * index / count;
    }

    private String draw() {
        final List<String> titleLines = ChartSupport.wrap(title, TITLE_WRAP);
        final int centreX = WIDTH / 2;
        final int centreY = MARGIN + titleLines.size() * TITLE_LINE + TOP_ROOM + RADIUS;
        final int legendTop = centreY + RADIUS + 48;
        final int rows = entries.size() + 1 + notes.size();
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
        grid(centreX, centreY);
        for (final Entry entry : entries) {
            outline(entry, centreX, centreY);
        }
        legend(legendTop);
        svg.append("</svg>\n");
        return svg.toString();
    }

    private void grid(int centreX, int centreY) {
        final int count = axes.size();
        for (final Ring ring : rings) {
            svg.append("<polygon fill=\"none\" stroke=\"").append(ChartSupport.GRID).append("\" points=\"");
            for (int index = 0; index < count; index++) {
                svg.append(index == 0 ? "" : " ").append(xOf(index, count, ring.radius(), centreX)).append(',')
                        .append(yOf(index, count, ring.radius(), centreY));
            }
            svg.append("\"/>\n");
            ChartSupport.text(svg, centreX + 4, yOf(0, count, ring.radius(), centreY) - 2, "start",
                    ChartSupport.MUTED, "10", false, ring.label());
        }
        for (int index = 0; index < count; index++) {
            svg.append("<line x1=\"").append(centreX).append("\" y1=\"").append(centreY).append("\" x2=\"")
                    .append(xOf(index, count, 1, centreX)).append("\" y2=\"").append(yOf(index, count, 1, centreY))
                    .append("\" stroke=\"").append(ChartSupport.GRID).append("\"/>\n");
            final int labelX = xOf(index, count, 1, centreX) + (int) Math.round(LABEL_GAP
                    * Math.cos(angle(index, count)));
            final int labelY = yOf(index, count, 1, centreY) + (int) Math.round(LABEL_GAP
                    * Math.sin(angle(index, count))) + 4;
            final double cosine = Math.cos(angle(index, count));
            final String anchor = Math.abs(cosine) < 0.2 ? "middle" : cosine > 0 ? "start" : "end";
            ChartSupport.text(svg, labelX, labelY, anchor, ChartSupport.INK, "12", false,
                    axes.get(index).label());
        }
    }

    /**
     * The outline of a structure: the runs of consecutive measured axes as open polylines, or one closed polygon when
     * no axis is a gap; then the markers, and a ring round a point that sits at the centre because it was worse than
     * the scale reaches. There is no fill: an area would suggest a total, and a gap has no area.
     */
    private void outline(Entry entry, int centreX, int centreY) {
        final int count = axes.size();
        final String colour = entry.implementation().colour();
        final String dash = DASHES[entry.style() % DASHES.length];
        int firstGap = -1;
        for (int index = 0; index < count; index++) {
            if (Double.isNaN(entry.radii()[index])) {
                firstGap = index;
                break;
            }
        }
        if (firstGap < 0) {
            svg.append("<polygon fill=\"none\" stroke=\"").append(colour).append("\" stroke-width=\"2\"");
            dash(dash);
            svg.append(" points=\"");
            for (int index = 0; index < count; index++) {
                svg.append(index == 0 ? "" : " ").append(xOf(index, count, entry.radii()[index], centreX)).append(',')
                        .append(yOf(index, count, entry.radii()[index], centreY));
            }
            svg.append("\"/>\n");
        } else {
            final List<Integer> run = new ArrayList<>();
            for (int step = 1; step <= count; step++) {
                final int index = (firstGap + step) % count;
                if (Double.isNaN(entry.radii()[index])) {
                    flush(run, entry, colour, dash, centreX, centreY);
                } else {
                    run.add(index);
                }
            }
            flush(run, entry, colour, dash, centreX, centreY);
        }
        for (int index = 0; index < count; index++) {
            if (!Double.isNaN(entry.radii()[index])) {
                final int x = xOf(index, count, entry.radii()[index], centreX);
                final int y = yOf(index, count, entry.radii()[index], centreY);
                marker(x, y, colour, entry.style() % DASHES.length);
                if (entry.clamped()[index]) {
                    svg.append("<circle cx=\"").append(x).append("\" cy=\"").append(y).append("\" r=\"")
                            .append(MARKER + CLAMP_RING).append("\" fill=\"none\" stroke=\"").append(colour)
                            .append("\"/>\n");
                }
            }
        }
    }

    private void flush(List<Integer> run, Entry entry, String colour, String dash, int centreX, int centreY) {
        if (run.size() > 1) {
            svg.append("<polyline fill=\"none\" stroke=\"").append(colour).append("\" stroke-width=\"2\"");
            dash(dash);
            svg.append(" points=\"");
            for (int position = 0; position < run.size(); position++) {
                final int index = run.get(position);
                svg.append(position == 0 ? "" : " ").append(xOf(index, axes.size(), entry.radii()[index], centreX))
                        .append(',').append(yOf(index, axes.size(), entry.radii()[index], centreY));
            }
            svg.append("\"/>\n");
        }
        run.clear();
    }

    private void dash(String dash) {
        if (!dash.isEmpty()) {
            svg.append(" stroke-dasharray=\"").append(dash).append('"');
        }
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
        for (final Entry entry : entries) {
            widest = Math.max(widest, ChartSupport.textWidth(entry.label()));
        }
        final int orderingX = MARGIN + LEGEND_SAMPLE + 10 + widest + 20;
        final int gapsX = orderingX + ChartSupport.textWidth("unsorted") + 20;
        int y = top;
        ChartSupport.text(svg, MARGIN + LEGEND_SAMPLE + 10, y, "start", ChartSupport.MUTED, "11", false, "structure");
        ChartSupport.text(svg, orderingX, y, "start", ChartSupport.MUTED, "11", false, "sorted");
        ChartSupport.text(svg, gapsX, y, "start", ChartSupport.MUTED, "11", false, "axes without a point");
        for (final Entry entry : entries) {
            y += LEGEND_ROW;
            final String dash = DASHES[entry.style() % DASHES.length];
            svg.append("<line x1=\"").append(MARGIN).append("\" y1=\"").append(y - 4).append("\" x2=\"")
                    .append(MARGIN + LEGEND_SAMPLE).append("\" y2=\"").append(y - 4).append("\" stroke=\"")
                    .append(entry.implementation().colour()).append("\" stroke-width=\"2\"");
            dash(dash);
            svg.append("/>\n");
            marker(MARGIN + LEGEND_SAMPLE / 2, y - 4, entry.implementation().colour(), entry.style() % DASHES.length);
            ChartSupport.text(svg, MARGIN + LEGEND_SAMPLE + 10, y, "start", ChartSupport.INK, "12", false,
                    entry.label());
            ChartSupport.text(svg, orderingX, y, "start", ChartSupport.INK, "12", false, entry.ordering());
            ChartSupport.text(svg, gapsX, y, "start", ChartSupport.INK, "12", false,
                    entry.gaps().isEmpty() ? "-" : entry.gaps());
        }
        y += LEGEND_ROW;
        for (final String note : notes) {
            ChartSupport.text(svg, MARGIN, y, "start", ChartSupport.MUTED, "11", false, note);
            y += NOTE_LINE;
        }
    }
}
