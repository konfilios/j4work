package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.reports.chart.ChartFile;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The kind {@code allocation}: one ranked chart with a bar per operation, in bytes per operation; a kind the drawing
 * does not know gives no chart.
 */
class AllocationChartsTest {

    private static final List<String> COLUMNS = List.of("Operation", "What it does", "Bytes per operation");

    private static final List<List<String>> ROWS = List.of(
            List.of("put", "overwrites a present key", "24.001"),
            List.of("putNew", "puts an absent key and removes it", "37.654"),
            List.of("putIfAbsent", "on a present key, changes nothing", "1.456"),
            List.of("computeIfAbsent", "on a present key", "1.457"),
            List.of("compute", "on a present key", "0.001"),
            List.of("computeIfPresent", "on a present key", "0.001"),
            List.of("merge", "on a present key", "0.001"),
            List.of("replace", "on a present key", "0.001"),
            List.of("replaceIfEqual", "with the matching value", "0.001"),
            List.of("replaceIfEqualMismatch", "with a different expected value", "0.001"),
            List.of("removeThenPut", "removes a present key, puts it back", "34.885"),
            List.of("removeIfEqualThenPut", "removes a present key with its value, puts it back", "34.887"));

    @Test
    void anAllocationTableGivesOneChartWithABarPerOperation() {
        final List<ChartFile> charts = ResultCharts.byTable("page",
                List.of(new ResultTable(0, "Table 1: allocation per operation", "allocation", "", COLUMNS, ROWS)))
                .get(0);

        assertEquals(1, charts.size());
        final ChartFile chart = charts.get(0);
        assertEquals("page-t0-allocation", chart.name());
        assertTrue(chart.desc().startsWith("Bytes allocated per operation, generic map writes, 1 thread: 12 bars, "
                + "from < 0.01 B (compute) to 37.7 B (putNew)"), chart.desc());
        assertTrue(chart.svg().contains("<title>Bytes allocated per operation, generic map writes, 1 thread</title>"),
                chart.name());
        assertTrue(chart.svg().contains(">24.0 B<"), "the bar of put is labelled to three significant digits");
        assertTrue(chart.svg().contains(">&lt; 0.01 B<"),
                "a value below a hundredth of a byte is labelled as below it");
        for (final List<String> row : ROWS) {
            assertTrue(chart.svg().contains(row.get(0)), "no bar for " + row.get(0));
        }
    }

    @Test
    void anUnknownKindGivesNoChart() {
        assertTrue(ResultCharts.byTable("page",
                List.of(new ResultTable(0, "Table 1: allocation per operation", "allocations", "", COLUMNS, ROWS)))
                .isEmpty());
    }
}
