package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.OptionalDouble;
import org.j4work.collections.measurement.format.PageForm;
import org.j4work.collections.reports.chart.ChartFile;
import org.junit.jupiter.api.Test;

/**
 * A ratio cell {@code < 0.01} (too small to be written as a number) is drawn as a bar at 0.01 and labelled with its
 * own text; a cell that is neither a number nor that form gives no bar.
 */
class SmallRatioChartsTest {

    private static final String BELOW = "< 0.01";

    private static ResultTable table(String smallCell) {
        return new ResultTable(0, "Suite: maps", "comparison", "", List.of("Operation", "Threads", "New / old"),
                List.of(List.of("get", "1", "0.50"), List.of("put", "1", smallCell), List.of("remove", "1", "2.00")),
                "New / old", "j4work");
    }

    @Test
    void aCellBelowTheSmallestRatioIsABarAtOneHundredthLabelledWithItsOwnText() {
        final List<ChartFile> charts = ComparisonCharts.draw("page", PageForm.CURRENT, table(BELOW));

        assertEquals(1, charts.size());
        final ChartFile chart = charts.get(0);
        assertTrue(chart.desc().contains("3 bars"), chart.desc());
        assertTrue(chart.desc().contains("from < 0.01× (put)"), chart.desc());
        assertTrue(chart.svg().contains("&lt; 0.01×</text>"), "the value label of the bar is the text of the cell");
        assertTrue(chart.svg().contains("0.50×") && chart.svg().contains("2.00×"), "the other bars keep their labels");
        assertFalse(chart.svg().contains(">0.00×</text>"), "nothing is drawn as zero");
    }

    @Test
    void theNumberOfTheCellIsTheSmallestRatioThatIsWritten() {
        assertEquals(OptionalDouble.of(0.01), ResultCharts.number(BELOW));
        assertEquals(OptionalDouble.of(0.01), ResultCharts.number("**< 0.01×**"));
        assertEquals(OptionalDouble.empty(), ResultCharts.number("<= 0.01"));
        assertEquals(OptionalDouble.empty(), ResultCharts.number("-"));
        assertEquals(OptionalDouble.of(0.96), ResultCharts.number("0.96×"));
    }

    @Test
    void aCellThatIsNeitherANumberNorTheSmallFormGivesNoBar() {
        final List<ChartFile> charts = ComparisonCharts.draw("page", PageForm.CURRENT, table("-"));

        assertTrue(charts.get(0).desc().contains("2 bars"), charts.get(0).desc());
    }
}
