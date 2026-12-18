package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.PageForm;
import org.j4work.collections.reports.chart.ChartFile;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The kind {@code comparison}: of the numeric columns of such a table only the one named by {@code chart} is drawn,
 * once per family and thread count, and a table that names a column that is missing or not numeric is refused.
 */
class ComparisonChartsTest {

    private static final List<String> COLUMNS =
            List.of("Operation", "Threads", "Family", "Old", "New", "New / old", "A/A old");

    private static ResultTable table(String chart, List<List<String>> rows) {
        return new ResultTable(0, "Suite: maps", "comparison", "", COLUMNS, rows, chart, "j4work");
    }

    private static List<String> row(String operation, String threads, String family, String ratio) {
        return List.of(operation, threads, family, "1.000", "1.100", ratio, "1.000 [0.9, 1.1]");
    }

    private static final List<List<String>> ROWS = List.of(
            row("get", "1", "int", "1.010"), row("put", "1", "int", "0.990"), row("get", "4", "int", "1.020"),
            row("get", "1", "long", "1.030"), row("get", "4", "long", "-"), row("put", "4", "long", "0.980"));

    @Test
    void oneChartPerFamilyAndThreadCountDrawingOnlyTheNamedColumn() {
        final List<ChartFile> charts = ComparisonCharts.draw("page", PageForm.CURRENT, table("New / old", ROWS));

        assertEquals(List.of("page-t0-new-old-int-1t", "page-t0-new-old-int-4t", "page-t0-new-old-long-1t",
                "page-t0-new-old-long-4t"), charts.stream().map(ChartFile::name).toList());
        assertTrue(charts.get(0).desc().startsWith("New / old by operation, int, 1 thread: 2 bars"),
                charts.get(0).desc());
        assertTrue(charts.get(3).desc().contains("1 bars"), "a dash is left out: " + charts.get(3).desc());
        for (final ChartFile chart : charts) {
            assertFalse(chart.svg().contains("A/A"), chart.name());
            assertFalse(chart.desc().contains("1.10"), chart.name() + " draws the New column");
        }
        assertTrue(charts.get(0).desc().contains("0.990") || charts.get(0).desc().contains("0.99"),
                charts.get(0).desc());
    }

    @Test
    void aTableWithoutAFamilyColumnGivesOneChartPerThreadCount() {
        final ResultTable plain = new ResultTable(2, "Suite: sets", "comparison", "",
                List.of("Operation", "Threads", "Old", "New / old"),
                List.of(List.of("add", "1", "1.0", "1.01"), List.of("add", "4", "1.0", "0.99")), "New / old", "jdk");

        assertEquals(List.of("page-t2-new-old-1t", "page-t2-new-old-4t"),
                ComparisonCharts.draw("page", PageForm.CURRENT, plain).stream().map(ChartFile::name).toList());
    }

    @Test
    void aChartedColumnThatDoesNotExistIsRefusedWithTheTableAndTheColumn() {
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> ComparisonCharts.draw("page", PageForm.CURRENT, table("Ratio", ROWS)));

        assertTrue(refused.getMessage().contains("Suite: maps") && refused.getMessage().contains("\"Ratio\""),
                refused.getMessage());
    }

    @Test
    void aChartedColumnThatIsNotNumericIsRefusedWithTheTableAndTheColumn() {
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> ComparisonCharts.draw("page", PageForm.CURRENT, table("Family", ROWS)));

        assertTrue(refused.getMessage().contains("Suite: maps") && refused.getMessage().contains("\"Family\"")
                && refused.getMessage().contains("not numeric"), refused.getMessage());
    }

    @Test
    void theKindReachesTheChartsOfAPageAndTheOtherKindsAreUntouched() {
        final ResultTable text = new ResultTable(1, "Notes", "text", "", List.of("A"), List.of(List.of("x")));

        assertEquals(List.of(0), ResultCharts.byTable("page", List.of(table("New / old", ROWS), text)).keySet()
                .stream().toList());
    }

    @Test
    void theTranscriptionKeepsTheChartedColumnAndTheImplementationAndOmitsThemForOtherKinds() {
        final ResultTable text = new ResultTable(1, "Notes", "text", "", List.of("A"), List.of(List.of("x")));
        final List<ResultTable> read = ResultsJson.read(ResultsJson.write("page.md",
                List.of(table("New / old", ROWS), text)));

        assertEquals("New / old", read.get(0).chart());
        assertEquals("j4work", read.get(0).implementation());
        assertEquals("", read.get(1).chart());
        assertFalse(ResultsJson.write("page.md", List.of(text)).contains("\"chart\""));
    }
}
