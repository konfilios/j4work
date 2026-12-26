package org.j4work.collections.reports.chart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.Unit;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class BarChartTest {

    private static final String DESC = "Bar chart of structure bytes at MEDIUM with three rows, smallest first.";

    private static List<Bar> bars() {
        return List.of(
                new Bar("HashMap", Implementation.JDK, 22_608),
                new Bar("ConcurrentHashMap", Implementation.J4WORK, 9_000),
                new Bar("UnifiedMap", Implementation.ECLIPSE, 41_943_104));
    }

    private static ChartFile chart(List<Bar> bars) {
        return BarChart.ranked("probe-structure-medium", "Structure bytes at MEDIUM (256 entries)", DESC, Unit.BYTES,
                bars, List.of());
    }

    @Test
    void twoRendersOfTheSameInputAreByteIdentical() {
        assertEquals(chart(bars()).svg(), chart(bars()).svg());
    }

    @Test
    void theRowsAreOrderedByValueWhateverTheInputOrder() {
        final String svg = chart(bars()).svg();

        final int small = svg.indexOf(">ConcurrentHashMap</text>");
        final int middle = svg.indexOf(">HashMap</text>");
        final int large = svg.indexOf(">UnifiedMap</text>");
        assertTrue(small > 0 && small < middle && middle < large, "rows ascend by value: " + svg);
    }

    @Test
    void theValueLabelIsAMultipleAndTheLegendNamesTheImplementationsPresent() {
        final String svg = chart(bars()).svg();

        assertTrue(svg.contains(">22.6 KB</text>"));
        assertTrue(svg.contains("paint-order=\"stroke\" stroke=\"#ffffff\" stroke-width=\"3\""),
                "value labels carry a white halo");
        assertTrue(svg.contains(">41.9 MB</text>"));
        assertTrue(svg.contains(">JDK</text>") && svg.contains(">j4work</text>") && svg.contains(">Eclipse</text>"));
        assertFalse(svg.contains(">fastutil</text>"), "an implementation with no bar is not in the legend");
        assertTrue(svg.contains("fill=\"" + Implementation.J4WORK.colour() + "\""));
    }

    @Test
    void theFileCarriesATitleAndADescriptionAndNoTimestampOrEmbeddedFont() {
        final String svg = chart(bars()).svg();

        assertTrue(svg.contains("<title>Structure bytes at MEDIUM (256 entries)</title>"));
        assertTrue(svg.contains("<desc>" + DESC + "</desc>"));
        assertTrue(svg.contains("width=\"760\""));
        assertFalse(svg.contains("@font-face") || svg.contains("data:") || svg.contains("<style"));
    }

    @Test
    void aRatioChartDrawsTheUnitLineAndTheDashedLimit() {
        final ChartFile ratio = BarChart.ranked("probe-ratio-1", "j4work / jdk by operation, 1 threads", DESC,
                Unit.RATIO, List.of(new Bar("getHit", Implementation.J4WORK, 0.957),
                        new Bar("putNew", Implementation.J4WORK, 1.03)),
                List.of(new ReferenceLine(1.0, "1.0", false), new ReferenceLine(1.05, "gate 1.05", true)));

        assertTrue(ratio.svg().contains(">0.96×</text>"));
        final String markup = ratio.svg();
        final int lastLine = markup.lastIndexOf("<line x1=");
        final int firstValueLabel = markup.indexOf(">0.96×</text>");
        assertTrue(lastLine < firstValueLabel, "reference lines are drawn before any value label");
        assertTrue(ratio.svg().contains(">gate 1.05</text>"));
        assertTrue(ratio.svg().contains("stroke-dasharray=\"5 3\""));
    }

    @Test
    void aGroupedChartKeepsTheGivenOrderOfGroupsAndBars() {
        final ChartFile grouped = BarChart.grouped("probe-grouped", "ns/op by operation", DESC, Unit.NANOSECONDS,
                List.of(new Group("putNew", List.of(new Bar("jdk", Implementation.JDK, 90),
                        new Bar("j4work", Implementation.J4WORK, 80))),
                        new Group("getHit", List.of(new Bar("jdk", Implementation.JDK, 20)))),
                List.of());

        final String svg = grouped.svg();
        assertTrue(svg.indexOf(">putNew</text>") < svg.indexOf(">getHit</text>"));
        assertTrue(svg.indexOf(">jdk</text>") < svg.lastIndexOf(">j4work</text>"), "bars keep the given order");
    }

    private static List<Group> threeGroups() {
        return List.of(
                new Group("first", List.of(new Bar("a1", Implementation.JDK, 90),
                        new Bar("a2", Implementation.J4WORK, 80))),
                new Group("second", List.of(new Bar("b1", Implementation.JDK, 20))),
                new Group("third", List.of(new Bar("c1", Implementation.JDK, 30),
                        new Bar("c2", Implementation.J4WORK, 10))));
    }

    private static String threeGroupsSvg() {
        return BarChart.grouped("probe-three", "ns/op by operation", DESC, Unit.NANOSECONDS, threeGroups(), List.of())
                .svg();
    }

    private static List<Integer> dividerYs(String svg) {
        final List<Integer> found = new ArrayList<>();
        final Matcher matcher = Pattern.compile("<line x1=\"16\" y1=\"(\\d+)\" x2=\"744\" y2=\"\\1\" "
                + "stroke=\"#d1d5db\" stroke-width=\"1\"/>").matcher(svg);
        while (matcher.find()) {
            found.add(Integer.parseInt(matcher.group(1)));
        }
        return found;
    }

    private static int baselineOf(String svg, String content) {
        final Matcher matcher = Pattern.compile("<text x=\"\\d+\" y=\"(\\d+)\"[^>]*>" + Pattern.quote(content)
                + "</text>").matcher(svg);
        assertTrue(matcher.find(), content + " is drawn");
        return Integer.parseInt(matcher.group(1));
    }

    private static int heightOf(String svg) {
        final Matcher matcher = Pattern.compile("<svg [^>]*height=\"(\\d+)\"").matcher(svg);
        assertTrue(matcher.find());
        return Integer.parseInt(matcher.group(1));
    }

    @Test
    void threeGroupsHaveTwoDividersAndNoneAboveTheFirstLabel() {
        final String svg = threeGroupsSvg();
        final List<Integer> dividers = dividerYs(svg);

        assertEquals(2, dividers.size());
        assertTrue(dividers.get(0) > baselineOf(svg, "first"), "no divider above the first label");
        assertEquals(baselineOf(svg, "second") - 20, dividers.get(0));
        assertEquals(baselineOf(svg, "third") - 20, dividers.get(1));
        assertTrue(svg.indexOf("stroke=\"#d1d5db\"") < svg.indexOf(">b1</text>"),
                "the divider is drawn before the bars of its group");
    }

    @Test
    void aGroupLabelIsRegularAndMutedNeverBold() {
        final String svg = threeGroupsSvg();

        for (final String label : List.of("first", "second", "third")) {
            assertTrue(svg.contains("fill=\"#6b7280\" font-size=\"12\">" + label + "</text>"), label);
        }
        assertFalse(svg.contains("font-weight=\"bold\">first</text>"));
    }

    @Test
    void aLabelIsNearerToItsOwnFirstBarThanToTheLastBarOfTheGroupAbove() {
        final String svg = threeGroupsSvg();
        final int baselineBelowBarTop = 12;
        final int barHeight = 16;
        final int labelBaseline = baselineOf(svg, "second");
        final int bottomOfLastBarAbove = baselineOf(svg, "a2") - baselineBelowBarTop + barHeight;
        final int topOfFirstOwnBar = baselineOf(svg, "b1") - baselineBelowBarTop;

        assertTrue(labelBaseline - bottomOfLastBarAbove > topOfFirstOwnBar - labelBaseline,
                "the label is farther from the group above than from its own first bar");
    }

    @Test
    void theHeightGrowsBySixteenForEveryGroupAfterTheFirst() {
        final int headings = 3 * (20 + 8);
        final int separations = 2 * 16;
        final int ungroupedHeight = heightOf(BarChart.ranked("probe-flat", "ns/op", DESC, Unit.NANOSECONDS,
                List.of(new Bar("a1", Implementation.JDK, 90), new Bar("a2", Implementation.J4WORK, 80),
                        new Bar("b1", Implementation.JDK, 20), new Bar("c1", Implementation.JDK, 30),
                        new Bar("c2", Implementation.J4WORK, 10)), List.of()).svg());

        assertEquals(ungroupedHeight + headings + separations, heightOf(threeGroupsSvg()));
    }

    @Test
    void anUngroupedChartHasNoDividerAndNoGroupLabel() {
        final String svg = chart(bars()).svg();

        assertEquals(0, dividerYs(svg).size());
        assertFalse(svg.contains("#d1d5db"));
    }

    @Test
    void theDividersStayInsideTheCanvasAndAboveTheAxis() {
        final String svg = threeGroupsSvg();
        final int axisHeight = 34;
        for (final int dividerY : dividerYs(svg)) {
            assertTrue(dividerY > 0 && dividerY < heightOf(svg) - axisHeight,
                    "divider at " + dividerY + " is inside the plot");
        }
    }

    @Test
    void aThinAltTextIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new ChartFile("probe", "too short", "<svg/>"));
    }

    @Test
    void theImageReferenceNamesTheFigureUnderFigures() {
        assertEquals("![" + DESC + "](figures/probe-structure-medium.svg)", chart(bars()).markdown());
    }

    @Test
    void aLongTitleWrapsIntoLinesThatEachFitTheWidth() {
        final String title = "Retained after clear() from MEDIUM (256 entries), boxed long keys, compact headers, "
                + "simulated";
        final ChartFile wrapped = BarChart.ranked("probe-wrap", title, DESC, Unit.BYTES, bars(), List.of());

        assertTrue(wrapped.svg().contains(">Retained after clear() from MEDIUM (256 entries), boxed long keys, "
                + "compact headers,</text>"));
        assertTrue(wrapped.svg().contains(">simulated</text>"));
    }

    // ---- the logarithmic axis ----

    private static final Pattern TICK = Pattern.compile(
            "<text x=\"(\\d+)\" y=\"\\d+\" text-anchor=\"middle\" fill=\"#6b7280\" font-size=\"11\">([^<]*)</text>");
    private static final Pattern BAR = Pattern.compile("<rect x=\"(\\d+)\" y=\"\\d+\" width=\"(\\d+)\" height=\"16\"");

    private static String logChart(double... values) {
        final List<Bar> bars = new ArrayList<>();
        for (int index = 0; index < values.length; index++) {
            bars.add(new Bar("row" + index, Implementation.JDK, values[index]));
        }
        return BarChart.rankedLogarithmic("probe-tail-large", "Slowest operation over the median one", DESC,
                Unit.RATIO, bars, List.of(new ReferenceLine(1.0, "equal to the median", true))).svg();
    }

    private static final Pattern AXIS_UNIT = Pattern.compile(
            "<text x=\"(\\d+)\" y=\"(\\d+)\" text-anchor=\"start\" fill=\"#6b7280\" font-size=\"11\">"
                    + "([^<]*)</text>");

    private static List<String> tickLabels(String svg) {
        final List<String> labels = new ArrayList<>();
        final Matcher matcher = TICK.matcher(svg);
        while (matcher.find()) {
            labels.add(matcher.group(2));
        }
        return labels;
    }

    private static List<Integer> tickPositions(String svg) {
        final List<Integer> positions = new ArrayList<>();
        final Matcher matcher = TICK.matcher(svg);
        while (matcher.find()) {
            positions.add(Integer.parseInt(matcher.group(1)));
        }
        return positions;
    }

    @Test
    void theLogarithmicAxisHasOneTickPerPowerOfTenUpToTheSmallestPowerAtLeastTheLargestBar() {
        assertEquals(List.of("1", "10", "100", "1K"), tickLabels(logChart(1.2, 505)));
        assertEquals(List.of("1", "10", "100", "1K", "10K", "100K"), tickLabels(logChart(3, 38_700)));
        assertEquals(List.of("1", "10", "100", "1K", "10K", "100K", "1M"),
                tickLabels(logChart(3, 689_000)));
        assertEquals(List.of("1", "10", "100", "1K"), tickLabels(logChart(2, 1000)),
                "a largest bar that is exactly a power of ten ends the axis there");
        assertEquals(List.of("1", "10", "100", "1K", "10K"), tickLabels(logChart(2, 1000.5)));
    }

    @Test
    void aBarIsAsLongAsTheLogarithmOfItsValueDrawnFromTheOneEdge() {
        final String svg = logChart(1, 10, Math.pow(10, 1.5), 1000);
        final List<Integer> ticks = tickPositions(svg);
        final int left = ticks.get(0);
        final int span = ticks.get(ticks.size() - 1) - left;
        final List<Integer> widths = new ArrayList<>();
        final Matcher matcher = BAR.matcher(svg);
        while (matcher.find()) {
            assertEquals(left, Integer.parseInt(matcher.group(1)), "every bar starts at the 1 edge");
            widths.add(Integer.parseInt(matcher.group(2)));
        }

        assertEquals(List.of(1, (int) Math.round(span / 3.0), (int) Math.round(span / 2.0), span), widths,
                "value 1 is drawn one pixel wide, so that it can be seen; 10, 10^1.5 and 1000 follow the formula");
        assertEquals((int) Math.round(span / 3.0), ticks.get(1) - left, "a tick of 10 is one third of the way");
    }

    @Test
    void aValueBelowOneZeroNegativeOrNotFiniteIsRefusedNamingTheBar() {
        for (final double bad : new double[] {0.5, 0, -2, Double.NaN, Double.POSITIVE_INFINITY}) {
            final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                    () -> BarChart.rankedLogarithmic("probe", "t", DESC, Unit.RATIO,
                            List.of(new Bar("ok", Implementation.JDK, 2), new Bar("broken", Implementation.JDK, bad)),
                            List.of()));
            assertTrue(refused.getMessage().contains("broken"), refused.getMessage());
        }
        assertThrows(IllegalArgumentException.class, () -> BarChart.rankedLogarithmic("probe", "t", DESC, Unit.RATIO,
                List.of(new Bar("ok", Implementation.JDK, 2)), List.of(new ReferenceLine(0.5, "gate", true))));
        final String exactlyOne = BarChart.rankedLogarithmic("probe", "t", DESC, Unit.RATIO,
                List.of(new Bar("one", Implementation.JDK, 1)), List.of()).svg();
        assertTrue(exactlyOne.contains(">1.00×</text>"), "a value of exactly 1 is allowed");
    }

    @Test
    void theChartSaysInItsCaptionAndItsDescriptionThatTheAxisIsLogarithmic() {
        final String svg = logChart(3, 505);

        assertTrue(svg.contains(">logarithmic scale, one tick per factor of ten</text>"), svg);
        assertTrue(svg.contains("The axis is logarithmic: it starts at 1 and has one tick per factor of ten.</desc>"));
        assertFalse(chart(bars()).svg().contains("logarithmic"), "a linear chart does not say it");
    }

    @Test
    void theReferenceLineAtOneIsDrawnAndLabelledAtTheLeftEdge() {
        final String svg = logChart(3, 505);
        final int left = tickPositions(svg).get(0);

        assertTrue(svg.contains("<line x1=\"" + left + "\" y1="), svg);
        assertTrue(svg.contains("stroke-dasharray=\"5 3\"") && svg.contains(">equal to the median</text>"));
    }

    @Test
    void theTickLabelsNeitherTouchOneAnotherNorLeaveTheChartAtTheWidestAxis() {
        final String svg = logChart(3.5, 689_000);
        final List<Integer> positions = tickPositions(svg);
        final List<String> labels = tickLabels(svg);

        for (int index = 0; index < positions.size(); index++) {
            final int half = ChartSupport.textWidth(labels.get(index)) / 2;
            assertTrue(positions.get(index) - half >= 0, labels.get(index) + " runs off the left edge");
            assertTrue(positions.get(index) + half <= BarChart.WIDTH, labels.get(index) + " runs off the right edge");
            if (index > 0) {
                final int previousHalf = ChartSupport.textWidth(labels.get(index - 1)) / 2;
                assertTrue(positions.get(index) - half > positions.get(index - 1) + previousHalf,
                        labels.get(index - 1) + " and " + labels.get(index) + " overlap");
            }
        }
    }

    @Test
    void twoRendersOfALogarithmicChartAreByteIdentical() {
        assertEquals(logChart(3, 505, 40), logChart(3, 505, 40));
    }

    @Test
    void aBarWithATickCarriesAMarkAtTheTickValueAndTheChartSaysWhatTheMarkMeans() {
        final List<Bar> marked = List.of(
                new Bar("HashMap", Implementation.JDK, 1_000).withTick(500),
                new Bar("ConcurrentHashMap", Implementation.J4WORK, 800));

        final String svg = chart(marked).svg();

        assertEquals(1, svg.split("stroke=\"#ffffff\" stroke-width=\"1\"", -1).length - 1, "only the bar with a tick");
        assertTrue(svg.contains(BarChart.TICK_LEGEND), "the legend line names the mark");
    }

    @Test
    void aChartWithoutATickHasNeitherMarkNorLegendLine() {
        final String svg = chart(bars()).svg();

        assertFalse(svg.contains(BarChart.TICK_LEGEND));
        assertFalse(svg.contains("stroke=\"#ffffff\" stroke-width=\"1\""));
    }

    @Test
    void theMarkStandsAtTheTickValueOfTheBarAndMovesWithIt() {
        final Pattern barRect = Pattern.compile("<rect x=\"(\\d+)\" y=\"\\d+\" width=\"(\\d+)\" height=\"16\"");
        final Pattern markRect = Pattern.compile("<rect x=\"(\\d+)\" y=\"\\d+\" width=\"3\" height=\"22\"");
        final Bar plain = new Bar("HashMap", Implementation.JDK, 1_000);

        final Matcher bar = barRect.matcher(chart(List.of(plain.withTick(1_000))).svg());
        final Matcher atEnd = markRect.matcher(chart(List.of(plain.withTick(1_000))).svg());
        final Matcher atHalf = markRect.matcher(chart(List.of(plain.withTick(500))).svg());

        assertTrue(bar.find() && atEnd.find() && atHalf.find());
        final int barStart = Integer.parseInt(bar.group(1));
        final int barWidth = Integer.parseInt(bar.group(2));
        assertEquals(barStart + barWidth - 1, Integer.parseInt(atEnd.group(1)), "a tick at the value ends the bar");
        final int expectedHalf = barStart + Math.round(barWidth / 2.0f) - 1;
        assertTrue(Math.abs(expectedHalf - Integer.parseInt(atHalf.group(1))) <= 1, "half way, up to rounding");
    }

    // ---- the density of the linear axis and the unit written once ----

    private static String axisChart(Unit unit, double... values) {
        final List<Bar> bars = new ArrayList<>();
        for (int index = 0; index < values.length; index++) {
            bars.add(new Bar("row" + index, Implementation.JDK, values[index]));
        }
        return BarChart.ranked("probe-axis", "Axis probe", DESC, unit, bars, List.of()).svg();
    }

    private static List<String> axisUnits(String svg) {
        final List<String> units = new ArrayList<>();
        final Matcher matcher = AXIS_UNIT.matcher(svg);
        while (matcher.find()) {
            units.add(matcher.group(3));
        }
        return units;
    }

    private static int countOccurrences(String svg, String fragment) {
        return svg.split(Pattern.quote(fragment), -1).length - 1;
    }

    private static int gridLines(String svg, String colour) {
        return countOccurrences(svg, "stroke=\"" + colour + "\"/>");
    }

    @Test
    void anAxisThatEndsAtOneHundredHasATickEveryTen() {
        final String svg = axisChart(Unit.NANOSECONDS, 100);

        assertEquals(List.of("0", "10", "20", "30", "40", "50", "60", "70", "80", "90", "100"), tickLabels(svg));
        assertEquals(11, gridLines(svg, ChartSupport.GRID));
        assertEquals(0, gridLines(svg, ChartSupport.FINE_GRID), "every line is labelled where the labels fit");
    }

    @Test
    void anAxisThatEndsAtOneThousandHasAGridLineEveryHundredInOneMultiple() {
        final String svg = axisChart(Unit.NANOSECONDS, 1000);

        assertEquals(List.of("0", "0.1", "0.2", "0.3", "0.4", "0.5", "0.6", "0.7", "0.8", "0.9", "1.0"),
                tickLabels(svg), "the axis is in microseconds, every label with one decimal, the first one 0");
        assertEquals(11, gridLines(svg, ChartSupport.GRID) + gridLines(svg, ChartSupport.FINE_GRID));
        assertEquals(List.of("µs"), axisUnits(svg));
    }

    /**
     * A row label of this many characters leaves the plot about 180 pixels wide: ten grid lines are 20 pixels apart,
     * too close for three-character labels, and every second one is 40 pixels apart, enough.
     */
    private static final int LONG_LABEL_LENGTH = 68;

    private static String crowdedChart() {
        final String longLabel = "a".repeat(LONG_LABEL_LENGTH);
        return BarChart.ranked("probe-crowded", "Crowded axis", DESC, Unit.COUNT,
                List.of(new Bar(longLabel, Implementation.JDK, 900_000)), List.of()).svg();
    }

    @Test
    void whereTheLabelsCollideTheyStayOnACoarserStepAndTheLinesBetweenAreALighterUnlabelledGrid() {
        final String svg = crowdedChart();

        assertEquals(List.of("0", "200", "400", "600", "800"), tickLabels(svg));
        assertEquals(5, gridLines(svg, ChartSupport.GRID), "one labelled line per label");
        assertEquals(5, gridLines(svg, ChartSupport.FINE_GRID), "a grid line at every step of 100, ten in all");
        assertEquals(List.of("K"), axisUnits(svg));
    }

    @Test
    void theSecondaryGridIsLighterThanTheLabelledGridButNotWhite() {
        final int labelled = Integer.parseInt(ChartSupport.GRID.substring(1), 16);
        final int fine = Integer.parseInt(ChartSupport.FINE_GRID.substring(1), 16);

        assertTrue(fine > labelled, "the secondary grid is lighter than the labelled grid");
        assertTrue(fine < 0xffffff, "still visible on the white background");
    }

    @Test
    void theTickLabelsOfACrowdedAxisNeverTouch() {
        final String svg = crowdedChart();
        final List<Integer> positions = tickPositions(svg);
        final List<String> labels = tickLabels(svg);

        for (int index = 1; index < positions.size(); index++) {
            final int half = ChartSupport.textWidth(labels.get(index)) / 2;
            final int previousHalf = ChartSupport.textWidth(labels.get(index - 1)) / 2;
            assertTrue(positions.get(index) - half > positions.get(index - 1) + previousHalf);
        }
    }

    @Test
    void noTickLabelCarriesAUnitAndTheUnitStandsOnceRightOfTheLastLabelInsideTheCanvas() {
        final String svg = chart(bars()).svg();
        final List<String> labels = tickLabels(svg);
        final List<Integer> positions = tickPositions(svg);

        for (final String label : labels) {
            assertTrue(label.matches("[0-9.]+"), "a bare number: " + label);
        }
        final Matcher unitText = AXIS_UNIT.matcher(svg);
        assertTrue(unitText.find());
        assertEquals("MB", unitText.group(3));
        assertFalse(unitText.find(), "the unit is written once");
        final int last = labels.size() - 1;
        final int lastRight = positions.get(last) + ChartSupport.textWidth(labels.get(last)) / 2;
        unitText.reset();
        unitText.find();
        final int unitLeft = Integer.parseInt(unitText.group(1));
        assertTrue(unitLeft > lastRight, "the unit stands right of the last tick label");
        assertTrue(unitLeft + ChartSupport.textWidth("MB") <= BarChart.WIDTH - ChartSupport.MARGIN,
                "the unit stays inside the canvas margin");
        assertEquals(baselineOfTickLabel(svg), Integer.parseInt(unitText.group(2)), "on the line of the tick labels");
    }

    private static int baselineOfTickLabel(String svg) {
        final Matcher matcher = Pattern.compile("<text x=\"\\d+\" y=\"(\\d+)\" text-anchor=\"middle\" "
                + "fill=\"#6b7280\" font-size=\"11\">").matcher(svg);
        assertTrue(matcher.find());
        return Integer.parseInt(matcher.group(1));
    }

    @Test
    void anAxisInKilobytesHasBareLabelsWithTheSameNumberOfDecimals() {
        final String svg = axisChart(Unit.BYTES, 1500);

        assertEquals(List.of("0", "0.2", "0.4", "0.6", "0.8", "1.0", "1.2", "1.4", "1.6"), tickLabels(svg));
        assertEquals(List.of("KB"), axisUnits(svg));
    }

    @Test
    void anAxisInBytesIsInBytes() {
        final String svg = axisChart(Unit.BYTES, 500);

        assertEquals(List.of("0", "50", "100", "150", "200", "250", "300", "350", "400", "450", "500"),
                tickLabels(svg));
        assertEquals(List.of("B"), axisUnits(svg));
    }

    @Test
    void aRatioChartWritesNoUnitOnItsAxis() {
        final String svg = axisChart(Unit.RATIO, 1.5);

        assertEquals(List.of(), axisUnits(svg));
        for (final String label : tickLabels(svg)) {
            assertFalse(label.contains("×"), label);
        }
    }

    @Test
    void theLogarithmicAxisHasNoSecondaryGridAndWritesItsUnitOnceOrNone() {
        final String ratio = logChart(3, 505);
        assertEquals(0, gridLines(ratio, ChartSupport.FINE_GRID));
        assertEquals(List.of(), axisUnits(ratio));

        final String time = BarChart.rankedLogarithmic("probe-log-time", "Log time", DESC, Unit.NANOSECONDS,
                List.of(new Bar("row", Implementation.JDK, 505)), List.of()).svg();
        assertEquals(List.of("1", "10", "100", "1K"), tickLabels(time));
        assertEquals(List.of("ns"), axisUnits(time));
        assertEquals(0, gridLines(time, ChartSupport.FINE_GRID));
    }
}
