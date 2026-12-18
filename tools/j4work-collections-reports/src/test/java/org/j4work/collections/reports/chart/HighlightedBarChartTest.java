package org.j4work.collections.reports.chart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.Unit;
import org.junit.jupiter.api.Test;

class HighlightedBarChartTest {

    private static final String DESC = "Two groups of bars, one of them ours, the others grey, in a highlighted chart.";
    private static final String GREY = "#9ca3af";

    private static List<Group> groups() {
        return List.of(
                new Group("long keys", List.of(new Bar("JDK map", Implementation.JDK, 88),
                        new Bar("JCTools map", Implementation.JCTOOLS, 48),
                        new Bar("j4work map", Implementation.J4WORK, 48))),
                new Group("int keys", List.of(new Bar("JDK int map", Implementation.JDK, 72),
                        new Bar("j4work int map", Implementation.J4WORK, 40))));
    }

    private static String highlighted() {
        return BarChart.groupedHighlighted("probe", "Bytes per entry", DESC, Unit.BYTES_PER_ENTRY, groups(),
                Implementation.J4WORK, "other concurrent maps").svg();
    }

    @Test
    void theHighlightedImplementationHasItsColourAndEveryOtherBarIsGrey() {
        final String svg = highlighted();

        assertEquals(2, count(svg, "height=\"16\" fill=\"" + Implementation.J4WORK.colour() + "\""));
        assertEquals(3, count(svg, "height=\"16\" fill=\"" + GREY + "\""));
        assertFalse(svg.contains("height=\"16\" fill=\"" + Implementation.JDK.colour() + "\""), "no bar in JDK grey");
        assertFalse(svg.contains(Implementation.JCTOOLS.colour()), "no other implementation colour is used");
    }

    @Test
    void theLabelsOfTheHighlightedBarsAreBoldAndTheOthersAreNot() {
        final String svg = highlighted();

        assertTrue(svg.contains("font-weight=\"bold\">j4work map</text>"));
        assertTrue(svg.contains("font-weight=\"bold\">j4work int map</text>"));
        assertTrue(svg.contains("font-weight=\"bold\" paint-order=\"stroke\" stroke=\"#ffffff\" "
                + "stroke-width=\"3\" stroke-linejoin=\"round\">40 B</text>"));
        assertFalse(svg.contains("font-weight=\"bold\">JDK map</text>"));
        assertFalse(svg.contains("font-weight=\"bold\" paint-order=\"stroke\" stroke=\"#ffffff\" "
                + "stroke-width=\"3\" stroke-linejoin=\"round\">88 B</text>"));
    }

    @Test
    void theLegendHasTheHighlightedImplementationAndOneGreyEntry() {
        final String svg = highlighted();

        assertTrue(svg.contains(">j4work</text>"));
        assertTrue(svg.contains(">other concurrent maps</text>"));
        assertFalse(svg.contains(">JDK</text>"));
        assertFalse(svg.contains(">JCTools</text>"));
        assertEquals(1, count(svg, "width=\"10\" height=\"10\" fill=\"" + GREY + "\""));
    }

    @Test
    void aChartOfTheOtherFactoriesHasNoGreyAndNoBold() {
        final String svg = BarChart.grouped("probe", "Bytes per entry", DESC, Unit.BYTES_PER_ENTRY, groups(),
                List.of()).svg();

        assertFalse(svg.contains(GREY));
        assertTrue(svg.contains("height=\"16\" fill=\"" + Implementation.JDK.colour() + "\""));
        assertEquals(1, count(svg, "font-weight=\"bold\""), "only the title is bold, a group heading is regular");
    }

    @Test
    void aReferenceLineIsDrawnAtItsValueWithItsLabel() {
        final String svg = BarChart.groupedHighlighted("probe", "Ratio", DESC, Unit.RATIO, groups(),
                List.of(new ReferenceLine(1.0, "JDK = 1.00", false)), Implementation.J4WORK, "others").svg();

        assertTrue(svg.contains(">JDK = 1.00</text>"));
        assertTrue(svg.contains("stroke=\"#111827\" stroke-width=\"1\"/>"));
        assertFalse(highlighted().contains("JDK = 1.00"));
    }

    @Test
    void twoRendersAreByteIdentical() {
        assertEquals(highlighted(), highlighted());
    }

    private static String styled(BarStyle style) {
        return BarChart.groupedHighlighted("probe", "Bytes per entry", DESC, Unit.BYTES_PER_ENTRY, groups(),
                List.of(), Implementation.J4WORK, "other concurrent maps", style).svg();
    }

    /**
     * The x of the text element with the content, which is the left end of the label.
     */
    private static int textX(String svg, String content) {
        final Matcher matcher = Pattern.compile("<text x=\"(\\d+)\"[^>]*>" + Pattern.quote(content) + "</text>")
                .matcher(svg);
        assertTrue(matcher.find(), content);
        return Integer.parseInt(matcher.group(1));
    }

    @Test
    void theLegendOfARightAlignedChartEndsAtTheRightMarginAndStaysOnTheCanvas() {
        final String label = "other concurrent maps";
        final String svg = styled(BarStyle.README);

        assertEquals(BarChart.WIDTH - ChartSupport.MARGIN, textX(svg, label) + ChartSupport.textWidth(label));
        assertTrue(textX(svg, "j4work") - 16 > ChartSupport.MARGIN, "the legend does not start at the left margin");
    }

    @Test
    void theLegendOfAChartWithoutTheStyleStaysAtTheLeftMargin() {
        final String svg = styled(BarStyle.RECORDED);

        assertEquals(ChartSupport.MARGIN + 16, textX(svg, "j4work"));
        assertEquals(svg, highlighted(), "a chart made without a style is the recorded form");
    }

    @Test
    void theTitleDividerIsOneThinRuleUnderTheTitleAndOnlyWhenAsked() {
        final String rule = "<line x1=\"16\" y1=\"36\" x2=\"744\" y2=\"36\" stroke=\"#d1d5db\" stroke-width=\"1\"/>";

        assertTrue(styled(BarStyle.README).contains(rule), styled(BarStyle.README));
        assertFalse(styled(BarStyle.CURRENT).contains(rule));
        assertFalse(styled(BarStyle.RECORDED).contains(rule));
    }

    private static int count(String text, String part) {
        int found = 0;
        int from = text.indexOf(part);
        while (from >= 0) {
            found++;
            from = text.indexOf(part, from + part.length());
        }
        return found;
    }
}
