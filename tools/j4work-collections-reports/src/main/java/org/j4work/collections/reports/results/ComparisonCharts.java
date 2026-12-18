package org.j4work.collections.reports.results;

import org.j4work.collections.measurement.format.PageForm;
import org.j4work.collections.measurement.format.Unit;
import org.j4work.collections.reports.chart.Bar;
import org.j4work.collections.reports.chart.BarChart;
import org.j4work.collections.reports.chart.ChartFile;
import org.j4work.collections.reports.chart.ReferenceLine;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * Draws the charts of a table of the kind {@code comparison}: a table that compares two builds or two variants of one
 * implementation and has several numeric columns, of which the transcription names exactly one, {@code chart}, as the
 * column to draw. Every other numeric column is table-only, and a column that is not numeric (a family, a median with
 * its range) is plain text. The chart is a ratio chart: bars by operation, sorted, with the reference line at 1.0, one
 * chart per value of the {@code Threads} column and, when the table has a {@code Family} column, per value of that
 * column too. The bars take the colour of the transcription's {@code implementation}.
 */
final class ComparisonCharts {

    /**
     * The kind of a table that is drawn by this class.
     */
    static final String KIND = "comparison";
    private static final String THREADS = "threads";
    private static final String FAMILY = "family";
    private static final double UNIT_RATIO = 1.0;

    private ComparisonCharts() {
    }

    /**
     * The charts of {@code table}, in the order of the families and thread counts as they first appear.
     *
     * @throws IllegalArgumentException if the table has no {@code Threads} column, or its {@code chart} column is not
     *                                  one of its columns or has a cell that is not a number (a dash is allowed)
     */
    static List<ChartFile> draw(String stem, PageForm form, ResultTable table) {
        final int threads = headerIndex(table, THREADS);
        if (threads < 0) {
            throw new IllegalArgumentException(
                    "table \"" + table.title() + "\": a comparison table has no Threads column");
        }
        final int value = chartedColumn(table);
        final int family = headerIndex(table, FAMILY);
        final Set<List<String>> cells = new LinkedHashSet<>();
        for (final List<String> row : table.rows()) {
            cells.add(List.of(family < 0 ? "" : row.get(family), row.get(threads)));
        }
        final List<ChartFile> charts = new ArrayList<>();
        for (final List<String> cell : cells) {
            final List<Bar> bars = barsOf(table, cell, family, threads, value);
            if (!bars.isEmpty()) {
                charts.add(chartOf(stem, form, table, cell, bars, value));
            }
        }
        return charts;
    }

    /**
     * The bars of the rows that have the family and the thread count of {@code cell}; a dash gives no bar.
     */
    private static List<Bar> barsOf(ResultTable table, List<String> cell, int family, int threads, int value) {
        final List<Bar> bars = new ArrayList<>();
        for (final List<String> row : table.rows()) {
            final boolean sameCell = (family < 0 || row.get(family).equals(cell.get(0)))
                    && row.get(threads).equals(cell.get(1));
            final OptionalDouble number = ResultCharts.number(row.get(value));
            if (sameCell && number.isPresent()) {
                bars.add(ResultCharts.ratioBar(ResultCharts.keyLabel(row, threads),
                        ResultCharts.implementationOfArm(table.implementation()), row.get(value)));
            }
        }
        return bars;
    }

    private static ChartFile chartOf(String stem, PageForm form, ResultTable table, List<String> cell,
            List<Bar> bars, int value) {
        final String familyName = cell.get(0);
        final int count = Integer.parseInt(cell.get(1));
        final String column = table.columns().get(value);
        final String title = column + " by operation" + (familyName.isEmpty() ? "" : ", " + familyName)
                + ResultCharts.threadSuffix(count);
        final Unit unit = form.unitOf(Unit.RATIO);
        final String desc = title + ": " + bars.size() + " bars, " + ResultCharts.describeRange(bars, unit);
        final String name = stem + "-t" + table.index() + "-" + ResultCharts.slug(column)
                + (familyName.isEmpty() ? "" : "-" + ResultCharts.slug(familyName)) + "-" + count + "t";
        return BarChart.ranked(name, title, desc, unit, bars,
                List.of(new ReferenceLine(UNIT_RATIO, "1.0", false)));
    }

    /**
     * The index of the column named by {@code chart}; the column must exist and hold only numbers and dashes.
     */
    private static int chartedColumn(ResultTable table) {
        final int column = headerIndex(table, table.chart());
        if (column < 0) {
            throw new IllegalArgumentException("table \"" + table.title() + "\": the charted column \"" + table.chart()
                    + "\" is not one of its columns " + table.columns());
        }
        for (final List<String> row : table.rows()) {
            final String cell = row.get(column).strip();
            if (!cell.equals("-") && ResultCharts.number(cell).isEmpty()) {
                throw new IllegalArgumentException("table \"" + table.title() + "\": the charted column \""
                        + table.chart() + "\" is not numeric, its cell is \"" + cell + "\"");
            }
        }
        return column;
    }

    private static int headerIndex(ResultTable table, String header) {
        for (int column = 0; column < table.columns().size(); column++) {
            if (table.columns().get(column).toLowerCase(Locale.ROOT).equals(header.toLowerCase(Locale.ROOT))) {
                return column;
            }
        }
        return -1;
    }
}
