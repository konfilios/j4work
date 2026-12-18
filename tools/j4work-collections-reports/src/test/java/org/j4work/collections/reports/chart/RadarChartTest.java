package org.j4work.collections.reports.chart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.Implementation;
import java.util.List;
import org.junit.jupiter.api.Test;

class RadarChartTest {

    private static final List<RadarChart.Axis> AXES = List.of(new RadarChart.Axis("lookup"),
            new RadarChart.Axis("update"), new RadarChart.Axis("bytes"), new RadarChart.Axis("retention"));
    private static final List<RadarChart.Ring> RINGS = List.of(new RadarChart.Ring(1, "best"),
            new RadarChart.Ring(0.5, "10x"), new RadarChart.Ring(0, "100x"));
    private static final String DESC = "Radar chart of four structures over four dimensions, best on the outer edge";

    private static RadarChart.Entry entry(String label, int style, double... radii) {
        final boolean[] clamped = new boolean[radii.length];
        return new RadarChart.Entry(label, Implementation.J4WORK, style, "unsorted", radii, clamped, "");
    }

    private static String svg(RadarChart.Entry... entries) {
        return RadarChart.render("r", "radar, log scale", DESC, AXES, RINGS, List.of(entries),
                List.of("rings are multiples of the best, log scale")).svg();
    }

    private static int count(String text, String needle) {
        int found = 0;
        for (int at = text.indexOf(needle); at >= 0; at = text.indexOf(needle, at + 1)) {
            found++;
        }
        return found;
    }

    @Test
    void theAxesAreSpacedEvenlyClockwiseFromTheTop() {
        final int centre = 380;

        assertEquals(centre, RadarChart.xOf(0, 4, 1, centre));
        assertEquals(centre + RadarChart.RADIUS, RadarChart.xOf(1, 4, 1, centre));
        assertEquals(centre, RadarChart.xOf(2, 4, 1, centre));
        assertEquals(centre - RadarChart.RADIUS, RadarChart.xOf(3, 4, 1, centre));
        assertEquals(centre - RadarChart.RADIUS, RadarChart.yOf(0, 4, 1, centre));
        assertEquals(centre, RadarChart.yOf(1, 4, 1, centre));
    }

    @Test
    void aStructureMeasuredOnEveryAxisIsOneClosedPolygonWithoutFill() {
        final String svg = svg(entry("a", 0, 1, 0.5, 0.75, 0.25));

        assertEquals(RINGS.size() + 1, count(svg, "<polygon"), "three rings and the outline");
        assertEquals(0, count(svg, "<polyline"));
        assertTrue(svg.contains("fill=\"none\" stroke=\"#2563eb\" stroke-width=\"2\" points=\""), svg);
        assertEquals(4, count(svg, "<circle") - 1, "four markers and one in the legend");
    }

    @Test
    void aGapLeavesTheOutlineOpenAndItIsNotJoinedAcrossTheMissingAxis() {
        final String gapInTheMiddle = svg(entry("a", 0, 1, Double.NaN, 0.75, 0.25));
        final String twoGaps = svg(entry("a", 0, 1, Double.NaN, 0.75, Double.NaN));

        assertEquals(RINGS.size(), count(gapInTheMiddle, "<polygon"), "no closed outline");
        assertEquals(1, count(gapInTheMiddle, "<polyline"), "one run: 0.75, 0.25, 1 across the closing edge");
        assertEquals(0, count(twoGaps, "<polyline"), "single points are markers only");
        assertEquals(2, count(twoGaps, "<circle") - 1);
    }

    @Test
    void aValueBeyondTheScaleGetsARingAroundItsMarker() {
        final RadarChart.Entry clamped = new RadarChart.Entry("a", Implementation.FASTUTIL, 0, "-",
                new double[] {1, 0, 0.5, 0.5}, new boolean[] {false, true, false, false}, "");

        final String svg = RadarChart.render("r", "t", DESC, AXES, RINGS, List.of(clamped), List.of()).svg();

        assertEquals(1, count(svg, "fill=\"none\" stroke=\"#d97706\"/>"), "the clamp ring");
    }

    @Test
    void theLegendNamesTheStructureItsOrderingAndItsGapsAndTheNotesFollow() {
        final RadarChart.Entry gappy = new RadarChart.Entry("JDK TreeMap", Implementation.JDK, 1, "sorted",
                new double[] {1, Double.NaN, 0.5, 0.5}, new boolean[4], "update (not-run)");

        final String svg = RadarChart.render("r", "t", DESC, AXES, RINGS, List.of(gappy),
                List.of("rings are multiples of the best")).svg();

        assertTrue(svg.contains(">JDK TreeMap<") && svg.contains(">sorted<") && svg.contains(">update (not-run)<"));
        assertTrue(svg.contains(">rings are multiples of the best<") && svg.contains(">100x<"));
    }

    @Test
    void theSvgIsDeterministicAndHasATitleADescAndTheFixedWidth() {
        final RadarChart.Entry first = entry("a", 0, 1, 0.5, 0.75, 0.25);

        assertEquals(svg(first), svg(first));
        assertTrue(svg(first).contains("width=\"760\"") && svg(first).contains("<desc>"));
    }

    @Test
    void anEntryWithTheWrongNumberOfRadiiOrARadiusOutsideTheUnitIntervalIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> svg(entry("a", 0, 1, 0.5)));
        assertThrows(IllegalArgumentException.class, () -> svg(entry("a", 0, 1, 0.5, 0.5, 1.5)));
        assertThrows(IllegalArgumentException.class, () -> RadarChart.render("r", "t", DESC,
                List.of(new RadarChart.Axis("a"), new RadarChart.Axis("b")), RINGS, List.of(), List.of()));
    }
}
