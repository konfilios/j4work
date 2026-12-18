package org.j4work.collections.reports.chart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.Unit;
import java.util.List;
import org.junit.jupiter.api.Test;

class LineChartTest {

    private static final List<Integer> SIZES = List.of(1, 4, 16, 256, 65_536, 1_048_576);
    private static final List<String> NAMES = List.of("ONE", "TINY", "SMALL", "MEDIUM", "LARGE", "HUGE");
    private static final String DESC = "Time of a lookup against the number of entries, one line per structure";

    private static LineChart.Series series(String label, Implementation implementation, int style,
            double... values) {
        final List<LineChart.Point> points = new java.util.ArrayList<>();
        for (int index = 0; index < values.length; index++) {
            points.add(new LineChart.Point(SIZES.get(index), values[index]));
        }
        return new LineChart.Series(label, implementation, style, "unsorted", points);
    }

    private static String svg(List<LineChart.Series> lines, List<LineChart.Point> floor) {
        return LineChart.render("get-hit", "get hit, ns per operation, log-log", DESC, Unit.NANOSECONDS, lines, floor,
                SIZES, NAMES).svg();
    }

    @Test
    void theSizeAxisIsLinearInDoublingsSoOneToTheMillionSpansThePlot() {
        assertEquals(LineChart.PLOT_LEFT, LineChart.xOf(1));
        assertEquals(LineChart.PLOT_RIGHT, LineChart.xOf(1_048_576));
        assertEquals((LineChart.PLOT_LEFT + LineChart.PLOT_RIGHT) / 2, LineChart.xOf(1_024));
    }

    @Test
    void aLineGoesFromItsFirstPointToItsLastAtTheLogarithmicHeights() {
        final String svg = svg(List.of(series("JDK HashMap", Implementation.JDK, 0, 10, 100, 100, 100, 100, 1000)),
                List.of());

        final int left = LineChart.xOf(1);
        final int right = LineChart.xOf(1_048_576);
        assertTrue(svg.contains("points=\"" + left + ","), svg);
        assertTrue(svg.contains(" " + right + ","), svg);
        assertTrue(svg.contains("stroke=\"#6b7280\""));
        assertTrue(svg.contains(">10 ns<") && svg.contains(">100 ns<") && svg.contains(">1.0 µs<"), svg);
    }

    @Test
    void aGapBreaksTheLineIntoTwoAndAnIsolatedPointIsAMarkerOnly() {
        final double gap = Double.NaN;
        final String broken = svg(List.of(series("a", Implementation.J4WORK, 0, 5, 6, gap, 8, 9, 10)), List.of());
        final String isolated = svg(List.of(series("a", Implementation.J4WORK, 0, 5, gap, 7, gap, 9, 10)),
                List.of());

        assertEquals(2, count(broken, "<polyline"));
        assertEquals(5, count(broken, "<circle") - 1, "five markers on the plot and one in the legend");
        assertEquals(1, count(isolated, "<polyline"), "5 and 7 are isolated, 9 and 10 are joined");
    }

    @Test
    void theStyleChoosesTheDashPatternAndTheMarkerShapeAndWrapsAfterFour() {
        final String svg = svg(List.of(
                series("a", Implementation.J4WORK, 0, 1, 2), series("b", Implementation.J4WORK, 1, 1, 2),
                series("c", Implementation.J4WORK, 2, 1, 2), series("d", Implementation.J4WORK, 3, 1, 2),
                series("e", Implementation.J4WORK, 4, 1, 2)), List.of());

        assertTrue(svg.contains("stroke-dasharray=\"7 4\"") && svg.contains("stroke-dasharray=\"2 4\"")
                && svg.contains("stroke-dasharray=\"8 4 2 4\""));
        assertTrue(count(svg, "<circle") >= 4 && count(svg, "<rect x") >= 2 && count(svg, "<polygon") >= 4);
    }

    @Test
    void theLegendNamesEveryStructureWithItsOrderingAndTheFloorIsDotted() {
        final String svg = svg(List.of(series("JDK TreeMap", Implementation.JDK, 0, 5, 6)),
                List.of(new LineChart.Point(1, 1.5), new LineChart.Point(4, 1.6)));

        assertTrue(svg.contains(">JDK TreeMap<") && svg.contains(">unsorted<") && svg.contains(">sorted<"));
        assertTrue(svg.contains("stroke-dasharray=\"1 3\"") && svg.contains("harness floor"));
    }

    @Test
    void theSvgIsDeterministicAndCarriesATitleADescAndTheFixedWidth() {
        final List<LineChart.Series> lines = List.of(series("a", Implementation.FASTUTIL, 0, 3, 4, 5, 6, 7, 8));

        assertEquals(svg(lines, List.of()), svg(lines, List.of()));
        final String svg = svg(lines, List.of());
        assertTrue(svg.contains("<title>get hit, ns per operation, log-log</title>") && svg.contains("<desc>"));
        assertTrue(svg.contains("width=\"760\""));
        assertEquals(LineChart.render("n", "t", DESC, Unit.NANOSECONDS, lines, List.of(), SIZES, NAMES).fileName(),
                "n.svg");
    }

    @Test
    void aValueOnALogarithmicAxisMustBePositiveAndTheSizesPowersOfTwo() {
        assertThrows(IllegalArgumentException.class, () -> svg(
                List.of(series("a", Implementation.JDK, 0, 0.0, 1)), List.of()));
        assertThrows(IllegalArgumentException.class, () -> LineChart.render("n", "t", DESC, Unit.NANOSECONDS,
                List.of(new LineChart.Series("a", Implementation.JDK, 0, "-", List.of(new LineChart.Point(3, 1)))),
                List.of(), SIZES, NAMES));
    }

    private static int count(String text, String needle) {
        int found = 0;
        for (int at = text.indexOf(needle); at >= 0; at = text.indexOf(needle, at + 1)) {
            found++;
        }
        return found;
    }
}
