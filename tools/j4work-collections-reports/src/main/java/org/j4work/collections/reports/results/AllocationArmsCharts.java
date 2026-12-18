package org.j4work.collections.reports.results;

import org.j4work.collections.measurement.format.PageForm;
import org.j4work.collections.measurement.format.Unit;
import org.j4work.collections.reports.chart.Bar;
import org.j4work.collections.reports.chart.BarChart;
import org.j4work.collections.reports.chart.ChartFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Draws the charts of a table of the kind {@code allocation-arms}: the bytes allocated per operation by several arms at
 * several thread counts. The table has the columns {@code operation}, {@code threads}, {@code arm} and
 * {@code bytes per operation}, and may have further columns, which are table-only. The drawing is one ranked chart per
 * thread count, in ascending order of the count, with a bar per row of that count labelled with the operation and the
 * arm and coloured by the arm. A cell that is not a number is left out, and a thread count without a numeric cell gets
 * no chart.
 */
final class AllocationArmsCharts {

    /**
     * The kind of a table that is drawn by this class.
     */
    static final String KIND = "allocation-arms";
    private static final String OPERATION = "operation";
    private static final String THREADS = "threads";
    private static final String ARM = "arm";
    private static final String BYTES = "bytes per operation";

    private AllocationArmsCharts() {
    }

    /**
     * The charts of {@code table}, one per thread count that has a numeric cell, in ascending thread count.
     *
     * @throws IllegalArgumentException if the table lacks one of the four columns, or a row with a number names an arm
     *                                  that no implementation is known for
     */
    static List<ChartFile> draw(String stem, PageForm form, ResultTable table) {
        final int operation = requiredColumn(table, OPERATION);
        final int threads = requiredColumn(table, THREADS);
        final int arm = requiredColumn(table, ARM);
        final int bytes = requiredColumn(table, BYTES);
        final SortedSet<Integer> counts = new TreeSet<>();
        for (final List<String> row : table.rows()) {
            counts.add(Integer.parseInt(row.get(threads).strip()));
        }
        final List<ChartFile> charts = new ArrayList<>();
        for (final int count : counts) {
            final List<Bar> bars = barsOf(table, count, new AllocationArmsColumns(operation, threads, arm, bytes));
            if (!bars.isEmpty()) {
                charts.add(chartOf(stem, form, table, count, bars));
            }
        }
        return charts;
    }

    /**
     * The bars of the rows of one thread count. A cell that is not a number gives no bar.
     */
    private static List<Bar> barsOf(ResultTable table, int count, AllocationArmsColumns columns) {
        final List<Bar> bars = new ArrayList<>();
        for (final List<String> row : table.rows()) {
            final OptionalDouble value = ResultCharts.number(row.get(columns.bytes()));
            if (Integer.parseInt(row.get(columns.threads()).strip()) == count && value.isPresent()) {
                final String arm = row.get(columns.arm()).replace("`", "").strip();
                bars.add(new Bar(row.get(columns.operation()).replace("`", "").strip() + ", " + arm,
                        ResultCharts.implementationOfArm(arm), value.getAsDouble()));
            }
        }
        return bars;
    }

    private static ChartFile chartOf(String stem, PageForm form, ResultTable table, int count, List<Bar> bars) {
        final Unit unit = form.unitOf(Unit.BYTES_PER_OPERATION);
        final String title = table.title().replace("`", "") + ": bytes allocated per operation by arm"
                + ResultCharts.threadSuffix(count);
        final String desc = title + ": " + bars.size() + " bars, " + ResultCharts.describeRange(bars, unit);
        final String name = stem + "-t" + table.index() + "-allocation-" + count + "t";
        return BarChart.ranked(name, title, desc, unit, bars, List.of());
    }

    private static int requiredColumn(ResultTable table, String header) {
        for (int column = 0; column < table.columns().size(); column++) {
            if (table.columns().get(column).toLowerCase(Locale.ROOT).strip().equals(header)) {
                return column;
            }
        }
        throw new IllegalArgumentException("table \"" + table.title() + "\": an allocation-arms table has no \""
                + header + "\" column, its columns are " + table.columns());
    }
}
