package org.j4work.collections.reports.chart;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.Unit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Renders the horizontal bar charts of docs/contributing/measurement-presentation.md as SVG. The output is
 * deterministic: integer coordinates only, elements in a fixed order, no timestamp, no generated identifier, fonts
 * named by family and never embedded. A {@link #ranked} chart has one bar per row sorted by value ascending; a {@link
 * #grouped} chart keeps the groups and the bars in the order given.
 */
public final class BarChart {

    /**
     * The fixed width of every chart in pixels.
     */
    public static final int WIDTH = 760;

    private static final int MARGIN = 16;
    private static final int TITLE_WRAP = 88;
    private static final int TITLE_LINE = 18;
    private static final int LEGEND_ROW = 24;
    private static final int BAR_HEIGHT = 16;
    private static final int BAR_PITCH = 22;
    private static final int GROUP_HEADING = 20;
    private static final int GROUP_GAP = 8;
    /**
     * The extra space above the label of every group but the first, so that a label stands nearer to its own bars
     * than to the group above.
     */
    private static final int GROUP_SEPARATION = 16;
    /**
     * The distance of a group divider above the baseline of the group label.
     */
    private static final int DIVIDER_RISE = 20;
    /**
     * The baseline of a group label below the top of its heading space.
     */
    private static final int GROUP_BASELINE = 14;
    private static final int AXIS_HEIGHT = 34;
    private static final int REFERENCE_LABEL_LINE = 13;
    /**
     * The number of grid lines the linear axis aims at; every one is drawn, and labelled where the labels fit.
     */
    private static final int TARGET_TICKS = 10;
    /**
     * The multiples of the grid step that a labelled step may be, tried in order: the smallest whose labels fit and
     * whose step is again 1, 2 or 5 times a power of ten is used.
     */
    private static final int[] LABEL_MULTIPLIERS = {1, 2, 5, 10, 20, 50, 100, 200, 500, 1000};
    /**
     * The tolerance when counting how many whole label steps fit under the top of the axis, against the rounding of
     * a division.
     */
    private static final double STEP_ROUNDING = 1e-9;
    /**
     * The least space in pixels between the texts of two neighbouring tick labels.
     */
    private static final int TICK_CLEARANCE = 8;
    /**
     * The baseline of the tick labels below the plot.
     */
    private static final int TICK_BASELINE = 16;
    /**
     * The space in pixels between the last tick label and the unit written after it.
     */
    private static final int UNIT_GAP = 6;
    /**
     * The room right of the plot that the unit of the axis needs when the value labels leave less: half of the widest
     * tick label (five characters), the gap, and a unit of two characters.
     */
    private static final int UNIT_ROOM = 48;
    private static final int LABEL_GAP = 8;
    private static final int CAPTION_BASELINE = 30;
    private static final String LOGARITHMIC_NOTE = "The axis is logarithmic: it starts at 1 and has one tick per "
            + "factor of ten.";
    private static final String CAPTION = "logarithmic scale, one tick per factor of ten";
    private static final int VALUE_GAP = 6;
    /**
     * The sentence of the legend that explains the mark on a bar.
     */
    public static final String TICK_LEGEND = "tick: the same structure on JDK 25 with compact object headers "
            + "(-XX:+UseCompactObjectHeaders)";
    /**
     * The sentence that says in the alternative text of a chart what the mark on a bar is.
     */
    public static final String TICK_ALTERNATIVE = " A tick on a bar marks the same structure on JDK 25 with compact "
            + "object headers (-XX:+UseCompactObjectHeaders), measured.";
    /**
     * The space a rule under the title adds between the title and the legend.
     */
    private static final int TITLE_DIVIDER_ROOM = 8;
    /**
     * The distance of the rule under the title below the last line of the title.
     */
    private static final int TITLE_DIVIDER_GAP = 2;
    /**
     * The distance of the sentence of the tick legend from the left end of its row, where the small copy of the mark
     * stands.
     */
    private static final int TICK_LEGEND_OFFSET = 16;
    /**
     * The distance of a legend label from the left edge of its swatch.
     */
    private static final int LEGEND_LABEL_OFFSET = 16;
    /**
     * The space between a legend label and the next swatch.
     */
    private static final int LEGEND_ENTRY_GAP = 20;
    private static final int TICK_WIDTH = 3;
    private static final int TICK_OVERHANG = 3;
    private static final String INK = ChartSupport.INK;
    private static final String MUTED = ChartSupport.MUTED;
    private static final String GRID = ChartSupport.GRID;
    private static final String FINE_GRID = ChartSupport.FINE_GRID;
    /**
     * The colour of the rule above a group, slightly darker than the grid so that it reads across the grid lines.
     */
    private static final String DIVIDER = "#d1d5db";

    private final String title;
    private final String desc;
    private final Unit unit;
    private final List<Group> groups;
    private final boolean grouped;
    private final List<ReferenceLine> lines;
    private final boolean logarithmic;
    private final BarPalette palette;
    private final BarStyle style;
    private int decades;
    private final StringBuilder svg = new StringBuilder();

    private BarChart(String title, String desc, Unit unit, List<Group> groups, boolean grouped,
            List<ReferenceLine> lines, boolean logarithmic, BarPalette palette, BarStyle style) {
        this.title = title;
        this.desc = desc;
        this.unit = unit;
        this.groups = groups;
        this.grouped = grouped;
        this.lines = lines;
        this.logarithmic = logarithmic;
        this.palette = palette;
        this.style = style;
    }

    /**
     * One bar per row, sorted by value ascending (ties keep the order given).
     */
    public static ChartFile ranked(String name, String title, String desc, Unit unit, List<Bar> bars,
            List<ReferenceLine> lines) {
        return ranked(name, title, desc, unit, bars, lines, BarStyle.RECORDED);
    }

    /**
     * As {@link #ranked(String, String, String, Unit, List, List)}, with the marks of the style.
     */
    public static ChartFile ranked(String name, String title, String desc, Unit unit, List<Bar> bars,
            List<ReferenceLine> lines, BarStyle style) {
        final List<Bar> sorted = new ArrayList<>(bars);
        sorted.sort(Comparator.comparingDouble(Bar::value));
        return new ChartFile(name, desc, new BarChart(title, desc, unit, List.of(new Group("", sorted)), false,
                lines, false, new ImplementationPalette(), style).draw());
    }

    /**
     * As {@link #ranked}, on a logarithmic axis: for a chart of a ratio that is at least 1 and spans several factors of
     * ten, such as the slowest operation over the structure's own median. The axis starts at 1 (the base of the bars)
     * and ends at the smallest power of ten that is at least the largest bar or reference line, with one tick and grid
     * line per power of ten; a bar is as long as the logarithm of its value, drawn from the 1 edge. The chart says in
     * its caption and in its description that the axis is logarithmic.
     *
     * @throws IllegalArgumentException for a bar or a reference line whose value is below 1, zero, negative or not
     *                                  finite
     */
    public static ChartFile rankedLogarithmic(String name, String title, String desc, Unit unit, List<Bar> bars,
            List<ReferenceLine> lines) {
        for (final Bar bar : bars) {
            requireAtLeastOne(bar.value(), "the bar " + bar.label());
        }
        for (final ReferenceLine line : lines) {
            requireAtLeastOne(line.at(), "the reference line " + line.label());
        }
        final List<Bar> sorted = new ArrayList<>(bars);
        sorted.sort(Comparator.comparingDouble(Bar::value));
        final String described = desc + " " + LOGARITHMIC_NOTE;
        return new ChartFile(name, described, new BarChart(title, described, unit, List.of(new Group("", sorted)),
                false, lines, true, new ImplementationPalette(), BarStyle.RECORDED).draw());
    }

    private static void requireAtLeastOne(double value, String what) {
        if (!(value >= 1.0) || Double.isInfinite(value)) {
            throw new IllegalArgumentException("a logarithmic axis starts at 1: " + what + " is " + value);
        }
    }

    /**
     * Groups in the order given, each with its bars in the order given.
     */
    public static ChartFile grouped(String name, String title, String desc, Unit unit, List<Group> groups,
            List<ReferenceLine> lines) {
        return new ChartFile(name, desc, new BarChart(title, desc, unit, groups, true, lines, false,
                new ImplementationPalette(), BarStyle.RECORDED).draw());
    }

    /**
     * As {@link #grouped}, with one implementation highlighted: its bars are drawn in its own colour with the row
     * label and the value label in bold, and the bars of every other implementation are one neutral grey with normal
     * labels. The legend has two entries: the highlighted implementation and {@code othersLabel}. Charts made by the
     * other factories are not affected.
     */
    public static ChartFile groupedHighlighted(String name, String title, String desc, Unit unit,
            List<Group> groups, Implementation highlighted, String othersLabel) {
        return groupedHighlighted(name, title, desc, unit, groups, List.of(), highlighted, othersLabel);
    }

    /**
     * As {@link #groupedHighlighted(String, String, String, Unit, List, Implementation, String)}, with reference
     * lines, such as the line at 1.0 of a chart of ratios against a baseline.
     */
    public static ChartFile groupedHighlighted(String name, String title, String desc, Unit unit,
            List<Group> groups, List<ReferenceLine> lines, Implementation highlighted, String othersLabel) {
        return groupedHighlighted(name, title, desc, unit, groups, lines, highlighted, othersLabel,
                BarStyle.RECORDED);
    }

    /**
     * As {@link #groupedHighlighted(String, String, String, Unit, List, List, Implementation, String)}, with the marks
     * of the style.
     */
    public static ChartFile groupedHighlighted(String name, String title, String desc, Unit unit,
            List<Group> groups, List<ReferenceLine> lines, Implementation highlighted, String othersLabel,
            BarStyle style) {
        final BarPalette palette = new HighlightPalette(highlighted, othersLabel);
        return new ChartFile(name, desc, new BarChart(title, desc, unit, groups, true, lines, false,
                palette, style).draw());
    }

    private String draw() {
        final List<String> titleLines = wrap(title);
        final int titleBottom = MARGIN + titleLines.size() * TITLE_LINE;
        final int legendTop = titleBottom + (style.titleDivider() ? TITLE_DIVIDER_ROOM : 0);
        final int plotTop = legendTop + legendHeight() + referenceRoom();
        final int plotLeft = MARGIN + labelWidth() + LABEL_GAP;
        final double axisMax = axisMax();
        if (logarithmic) {
            decades = decadesUpTo(axisMax);
        }
        final double step = logarithmic ? 1 : ChartSupport.niceStep(axisMax, TARGET_TICKS);
        final double top = logarithmic ? decades : linearTop();
        final int plotRight = WIDTH - MARGIN - Math.max(valueWidth() + VALUE_GAP, unitRoom());
        final int plotHeight = plotHeight();
        final int height = plotTop + plotHeight + AXIS_HEIGHT;

        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(WIDTH).append("\" height=\"")
                .append(height).append("\" viewBox=\"0 0 ").append(WIDTH).append(' ').append(height)
                .append("\" font-family=\"monospace\" font-size=\"12\" role=\"img\">\n");
        svg.append("<title>").append(escape(title)).append("</title>\n");
        svg.append("<desc>").append(escape(desc)).append("</desc>\n");
        svg.append("<rect width=\"").append(WIDTH).append("\" height=\"").append(height)
                .append("\" fill=\"#ffffff\"/>\n");
        for (int index = 0; index < titleLines.size(); index++) {
            text(MARGIN, MARGIN + 12 + index * TITLE_LINE, "start", INK, "13", true, titleLines.get(index));
        }
        if (style.titleDivider()) {
            titleDivider(titleBottom + TITLE_DIVIDER_GAP);
        }
        legend(legendTop + 10);
        if (hasTicks()) {
            tickLegend(legendTop + LEGEND_ROW + 10);
        }
        axis(plotLeft, plotRight, plotTop, plotHeight, top, step);
        referenceLines(plotLeft, plotRight, plotTop, plotHeight, top);
        bars(plotLeft, plotRight, plotTop, top);
        svg.append("</svg>\n");
        return svg.toString();
    }

    /**
     * The thin rule under the title, of the colour and weight of the rule above a group.
     */
    private void titleDivider(int y) {
        svg.append("<line x1=\"").append(MARGIN).append("\" y1=\"").append(y).append("\" x2=\"")
                .append(WIDTH - MARGIN).append("\" y2=\"").append(y).append("\" stroke=\"").append(DIVIDER)
                .append("\" stroke-width=\"1\"/>\n");
    }

    /**
     * The left edge of a legend row of the given width: the left margin, or the right margin when the legend stands
     * at the right.
     */
    private int legendLeft(int rowWidth) {
        return style.legendRight() ? WIDTH - MARGIN - rowWidth : MARGIN;
    }

    private boolean hasTicks() {
        return groups.stream().flatMap(group -> group.bars().stream()).anyMatch(bar -> bar.tick().isPresent());
    }

    private int legendHeight() {
        return hasTicks() ? 2 * LEGEND_ROW : LEGEND_ROW;
    }

    /**
     * The legend line of the mark: a small copy of the mark, then the sentence.
     */
    private void tickLegend(int baseline) {
        final int left = legendLeft(TICK_LEGEND_OFFSET + textWidth(TICK_LEGEND));
        svg.append("<rect x=\"").append(left + 3).append("\" y=\"").append(baseline - 10).append("\" width=\"")
                .append(TICK_WIDTH).append("\" height=\"12\" fill=\"").append(INK).append("\"/>\n");
        text(left + TICK_LEGEND_OFFSET, baseline, "start", INK, "12", false, TICK_LEGEND);
    }

    private int referenceRoom() {
        return lines.isEmpty() ? 0 : REFERENCE_LABEL_LINE * lines.size();
    }

    private int plotHeight() {
        int height = 0;
        for (int index = 0; index < groups.size(); index++) {
            if (grouped) {
                height += GROUP_HEADING + GROUP_GAP + separation(index);
            }
            height += groups.get(index).bars().size() * BAR_PITCH;
        }
        return height + 4;
    }

    /**
     * The space above the heading of the group at the index: none for the first group.
     */
    private static int separation(int groupIndex) {
        return groupIndex == 0 ? 0 : GROUP_SEPARATION;
    }

    private int labelWidth() {
        int widest = 0;
        for (final Group group : groups) {
            for (final Bar bar : group.bars()) {
                widest = Math.max(widest, textWidth(bar.label()));
            }
        }
        return widest;
    }

    private int valueWidth() {
        int widest = 0;
        for (final Group group : groups) {
            for (final Bar bar : group.bars()) {
                widest = Math.max(widest, textWidth(bar.valueLabel(unit)));
            }
        }
        return widest;
    }

    private double axisMax() {
        double largest = 0;
        for (final Group group : groups) {
            for (final Bar bar : group.bars()) {
                largest = Math.max(largest, Math.max(bar.value(), bar.tick().orElse(0)));
            }
        }
        for (final ReferenceLine line : lines) {
            largest = Math.max(largest, line.at());
        }
        return largest <= 0 ? 1 : largest;
    }

    private void legend(int baseline) {
        final Set<Implementation> present = EnumSet.noneOf(Implementation.class);
        for (final Group group : groups) {
            for (final Bar bar : group.bars()) {
                present.add(bar.implementation());
            }
        }
        final List<LegendEntry> entries = palette.legend(present);
        int x = legendLeft(legendWidth(entries));
        for (final LegendEntry entry : entries) {
            svg.append("<rect x=\"").append(x).append("\" y=\"").append(baseline - 9).append("\" width=\"10\" "
                    + "height=\"10\" fill=\"").append(entry.colour()).append("\"/>\n");
            text(x + LEGEND_LABEL_OFFSET, baseline, "start", INK, "12", false, entry.label());
            x += LEGEND_LABEL_OFFSET + textWidth(entry.label()) + LEGEND_ENTRY_GAP;
        }
    }

    /**
     * The width of the legend row: every entry takes its swatch, its label and the gap after it, except that the last
     * has no gap.
     */
    private static int legendWidth(List<LegendEntry> entries) {
        int width = -LEGEND_ENTRY_GAP;
        for (final LegendEntry entry : entries) {
            width += LEGEND_LABEL_OFFSET + textWidth(entry.label()) + LEGEND_ENTRY_GAP;
        }
        return width;
    }

    /**
     * The number of factors of ten from 1 up to the smallest power of ten that is at least the value; at least 1.
     */
    private static int decadesUpTo(double largest) {
        int count = 1;
        double power = 10;
        while (power < largest) {
            power *= 10;
            count++;
        }
        return count;
    }

    /**
     * The distance of a value from the left edge of the plot, in pixels.
     */
    private int offset(double value, double top, int width) {
        final double fraction = logarithmic ? Math.log10(value) / top : value / top;
        return (int) Math.round(fraction * width);
    }

    /**
     * The symbol of the base unit of the chart ({@code ns}, {@code B}; empty for a ratio or a count): what a
     * logarithmic axis writes once at its end, because its tick labels carry the multiple themselves.
     */
    private String baseSymbol() {
        return unit.axisSymbol(1);
    }

    /**
     * The room right of the plot that the unit of the axis needs, none for a unit with no symbol: for a logarithmic
     * axis the base unit's symbol, for a linear one the symbol of the multiple its top is written in.
     */
    private int unitRoom() {
        final String symbol = logarithmic ? baseSymbol() : unit.axisSymbol(linearTop());
        return symbol.isEmpty() ? 0 : UNIT_ROOM;
    }

    private double linearTop() {
        final double axisMax = axisMax();
        final double step = ChartSupport.niceStep(axisMax, TARGET_TICKS);
        return Math.ceil(axisMax / step) * step;
    }

    private void axis(int plotLeft, int plotRight, int plotTop, int plotHeight, double top, double step) {
        if (logarithmic) {
            logarithmicAxis(plotLeft, plotRight, plotTop, plotHeight);
            return;
        }
        final double divisor = unit.axisDivisor(top);
        final int multiplier = labelMultiplier(step, top, plotRight - plotLeft, divisor);
        final int decimals = ChartSupport.decimalsOf(step * multiplier / divisor);
        final int ticks = (int) Math.round(top / step);
        int lastLabelX = plotLeft;
        String lastLabel = "0";
        for (int index = 0; index <= ticks; index++) {
            final double value = index * step;
            final int x = plotLeft + (int) Math.round(value / top * (plotRight - plotLeft));
            final boolean labelled = index % multiplier == 0;
            gridLine(x, plotTop, plotHeight, labelled ? GRID : FINE_GRID);
            if (labelled) {
                lastLabel = index == 0 ? "0" : number(value, divisor, decimals);
                lastLabelX = x;
                text(x, plotTop + plotHeight + TICK_BASELINE, "middle", MUTED, "11", false, lastLabel);
            }
        }
        unitLabel(lastLabelX, lastLabel, plotTop + plotHeight, unit.axisSymbol(top));
    }

    private void gridLine(int x, int plotTop, int plotHeight, String colour) {
        svg.append("<line x1=\"").append(x).append("\" y1=\"").append(plotTop).append("\" x2=\"").append(x)
                .append("\" y2=\"").append(plotTop + plotHeight).append("\" stroke=\"").append(colour)
                .append("\"/>\n");
    }

    /**
     * A tick value as a bare number of the axis multiple, with the given number of decimals.
     */
    private static String number(double value, double divisor, int decimals) {
        return String.format(Locale.ROOT, "%." + decimals + "f", value / divisor);
    }

    /**
     * The number of grid steps between two labelled ticks: the smallest of {@link #LABEL_MULTIPLIERS} that makes a
     * step of 1, 2 or 5 times a power of ten and whose widest label, with {@link #TICK_CLEARANCE}, fits between two
     * neighbouring labelled ticks. When no multiplier fits, the last. With 1 every grid line is labelled; with more,
     * the lines between the labelled ones are the lighter secondary grid.
     */
    private int labelMultiplier(double step, double top, int plotWidth, double divisor) {
        for (final int multiplier : LABEL_MULTIPLIERS) {
            if (ChartSupport.isNiceStep(step * multiplier) && labelsFit(step * multiplier, top, plotWidth, divisor)) {
                return multiplier;
            }
        }
        return LABEL_MULTIPLIERS[LABEL_MULTIPLIERS.length - 1];
    }

    private boolean labelsFit(double labelStep, double top, int plotWidth, double divisor) {
        final int decimals = ChartSupport.decimalsOf(labelStep / divisor);
        final double largest = Math.floor(top / labelStep + STEP_ROUNDING) * labelStep;
        final int widest = textWidth(number(largest, divisor, decimals));
        return labelStep / top * plotWidth >= widest + TICK_CLEARANCE;
    }

    /**
     * The unit of the axis, once, in the style of the tick labels, right of the last tick label. A unit with no symbol
     * writes nothing.
     */
    private void unitLabel(int lastLabelX, String lastLabel, int plotBottom, String symbol) {
        if (symbol.isEmpty()) {
            return;
        }
        final int x = lastLabelX + textWidth(lastLabel) / 2 + UNIT_GAP;
        text(x, plotBottom + TICK_BASELINE, "start", MUTED, "11", false, symbol);
    }

    private void logarithmicAxis(int plotLeft, int plotRight, int plotTop, int plotHeight) {
        double power = 1;
        int x = plotLeft;
        String label = "";
        for (int decade = 0; decade <= decades; decade++) {
            x = plotLeft + offset(power, decades, plotRight - plotLeft);
            gridLine(x, plotTop, plotHeight, GRID);
            label = ChartSupport.logarithmicTick(power);
            text(x, plotTop + plotHeight + TICK_BASELINE, "middle", MUTED, "11", false, label);
            power *= 10;
        }
        unitLabel(x, label, plotTop + plotHeight, baseSymbol());
        text(plotRight, plotTop + plotHeight + CAPTION_BASELINE, "end", MUTED, "11", false, CAPTION);
    }

    private void bars(int plotLeft, int plotRight, int plotTop, double top) {
        int y = plotTop;
        for (int index = 0; index < groups.size(); index++) {
            final Group group = groups.get(index);
            if (grouped) {
                y = groupHeading(y, index, group.label());
            }
            for (final Bar bar : group.bars()) {
                final int width = bar.value() <= 0 ? 0
                        : Math.max(1, offset(bar.value(), top, plotRight - plotLeft));
                svg.append("<rect x=\"").append(plotLeft).append("\" y=\"").append(y).append("\" width=\"")
                        .append(width).append("\" height=\"").append(BAR_HEIGHT).append("\" fill=\"")
                        .append(palette.colour(bar.implementation())).append("\"/>\n");
                if (bar.tick().isPresent()) {
                    tick(plotLeft + offset(bar.tick().getAsDouble(), top, plotRight - plotLeft), y);
                }
                final boolean bold = palette.bold(bar.implementation());
                text(plotLeft - LABEL_GAP, y + 12, "end", INK, "12", bold, bar.label());
                valueLabel(plotLeft + width + VALUE_GAP, y + 12, bar.valueLabel(unit), bold);
                y += BAR_PITCH;
            }
        }
    }

    /**
     * The mark on a bar: a short dark vertical rule with a thin white edge, so that it shows on a dark bar too.
     */
    private void tick(int x, int barTop) {
        svg.append("<rect x=\"").append(x - 1).append("\" y=\"").append(barTop - TICK_OVERHANG)
                .append("\" width=\"").append(TICK_WIDTH).append("\" height=\"")
                .append(BAR_HEIGHT + 2 * TICK_OVERHANG).append("\" fill=\"").append(INK)
                .append("\" stroke=\"#ffffff\" stroke-width=\"1\"/>\n");
    }

    /**
     * Draws the heading of a group whose space starts at the given top: the divider rule above every group but the
     * first, then the label in the muted colour and regular weight (bold is for the highlighted implementation).
     * Returns the top of the group's first bar.
     */
    private int groupHeading(int top, int groupIndex, String label) {
        final int labelTop = top + separation(groupIndex);
        final int baseline = labelTop + GROUP_BASELINE;
        if (groupIndex > 0) {
            final int dividerY = baseline - DIVIDER_RISE;
            svg.append("<line x1=\"").append(MARGIN).append("\" y1=\"").append(dividerY).append("\" x2=\"")
                    .append(WIDTH - MARGIN).append("\" y2=\"").append(dividerY).append("\" stroke=\"")
                    .append(DIVIDER).append("\" stroke-width=\"1\"/>\n");
        }
        text(MARGIN, baseline, "start", MUTED, "12", false, label);
        return labelTop + GROUP_HEADING + GROUP_GAP;
    }

    private void referenceLines(int plotLeft, int plotRight, int plotTop, int plotHeight, double top) {
        for (int index = 0; index < lines.size(); index++) {
            final ReferenceLine line = lines.get(index);
            final int x = plotLeft + offset(line.at(), top, plotRight - plotLeft);
            svg.append("<line x1=\"").append(x).append("\" y1=\"").append(plotTop - 2).append("\" x2=\"")
                    .append(x).append("\" y2=\"").append(plotTop + plotHeight).append("\" stroke=\"").append(INK)
                    .append("\" stroke-width=\"1\"");
            if (line.dashed()) {
                svg.append(" stroke-dasharray=\"5 3\"");
            }
            svg.append("/>\n");
            text(x, plotTop - 4 - index * REFERENCE_LABEL_LINE, "middle", INK, "11", false, line.label());
        }
    }

    /**
     * A value label with a white halo, so a reference line or a grid line never cuts through its digits.
     */
    private void valueLabel(int x, int y, String content, boolean bold) {
        svg.append("<text x=\"").append(x).append("\" y=\"").append(y).append("\" text-anchor=\"start\" fill=\"")
                .append(INK).append("\" font-size=\"12\"").append(bold ? " font-weight=\"bold\"" : "")
                .append(" paint-order=\"stroke\" stroke=\"#ffffff\" stroke-width=\"3\" stroke-linejoin=\"round\">")
                .append(escape(content)).append("</text>\n");
    }

    private void text(int x, int y, String anchor, String colour, String size, boolean bold, String content) {
        ChartSupport.text(svg, x, y, anchor, colour, size, bold, content);
    }

    private static int textWidth(String text) {
        return ChartSupport.textWidth(text);
    }

    private static List<String> wrap(String text) {
        return ChartSupport.wrap(text, TITLE_WRAP);
    }

    private static String escape(String text) {
        return ChartSupport.escape(text);
    }
}
