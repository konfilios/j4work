package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.reports.chart.ChartFile;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The kind {@code allocation-arms}: one ranked chart per thread count, a bar per operation and arm, a cell that is not
 * a number left out.
 */
class AllocationArmsChartsTest {

    private static final List<String> COLUMNS = List.of("Operation", "Threads", "Arm", "Bytes per operation", "Note");

    private static final List<List<String>> ROWS = List.of(
            List.of("put", "1", "jdk", "24.001", "a"),
            List.of("put", "1", "stored", "48.5", "b"),
            List.of("get", "1", "jdk", "0.5", "c"),
            List.of("put", "4", "jdk", "100", "d"),
            List.of("put", "4", "stored", "200", "e"));

    private static ResultTable table(List<List<String>> rows) {
        return new ResultTable(2, "Table 3: stored instances", "allocation-arms", "", COLUMNS, rows);
    }

    private static List<ChartFile> charts(List<List<String>> rows) {
        return ResultCharts.byTable("page", List.of(table(rows))).getOrDefault(2, List.of());
    }

    @Test
    void aTableGivesOneChartPerThreadCountInAscendingOrder() {
        final List<ChartFile> charts = charts(ROWS);

        assertEquals(List.of("page-t2-allocation-1t", "page-t2-allocation-4t"),
                charts.stream().map(ChartFile::name).toList());
        assertTrue(charts.get(0).svg().contains(
                "<title>Table 3: stored instances: bytes allocated per operation by arm, 1 thread</title>"),
                charts.get(0).name());
        assertTrue(charts.get(1).svg().contains(
                "<title>Table 3: stored instances: bytes allocated per operation by arm, 4 threads</title>"),
                charts.get(1).name());
    }

    @Test
    void theChartOfOneThreadCountHoldsOnlyItsRowsRankedByValue() {
        final String svg = charts(ROWS).get(0).svg();
        final String four = charts(ROWS).get(1).svg();

        final String desc = charts(ROWS).get(0).desc();
        assertTrue(desc.contains("3 bars, from ") && desc.contains(" B (get, jdk) to 48.5 B (put, stored)"), desc);
        // the description names the lowest and the highest bar, so the order is read in the drawing after it
        final String drawing = svg.substring(svg.indexOf("</desc>"));
        assertTrue(drawing.indexOf("get, jdk") < drawing.indexOf("put, jdk"), "ranked ascending");
        assertTrue(drawing.indexOf("put, jdk") < drawing.indexOf("put, stored"), "ranked ascending");
        assertTrue(svg.contains(">24.0 B<"), "the value of put on jdk");
        assertFalse(svg.contains(">200 B<"), "no row of 4 threads in the chart of 1 thread");
        assertTrue(four.contains(">200 B<"), "the value of put on stored at 4 threads");
        assertFalse(four.contains("get, jdk"), "no row of 1 thread in the chart of 4 threads");
    }

    @Test
    void aCellThatIsNotANumberIsLeftOut() {
        final List<List<String>> rows = List.of(
                List.of("put", "1", "jdk", "24.001", "a"),
                List.of("get", "1", "jdk", "~0", "b"));

        final ChartFile chart = charts(rows).get(0);

        assertTrue(chart.desc().contains("1 bars, "), chart.desc());
        assertFalse(chart.svg().contains("get, jdk"), "a non-number is not drawn as a zero bar");
    }

    @Test
    void aThreadCountWithOnlyNonNumericCellsGivesNoChart() {
        final List<List<String>> rows = List.of(
                List.of("put", "1", "jdk", "24.001", "a"),
                List.of("get", "4", "jdk", "~0", "b"));

        assertEquals(List.of("page-t2-allocation-1t"), charts(rows).stream().map(ChartFile::name).toList());
    }

    @Test
    void anUnknownArmIsRefusedWithTheMessageOfTheArmLookup() {
        final List<List<String>> rows = List.of(List.of("put", "1", "mystery", "24.001", "a"));

        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> charts(rows));

        assertEquals("no implementation is known for the arm mystery", refused.getMessage());
    }
}
