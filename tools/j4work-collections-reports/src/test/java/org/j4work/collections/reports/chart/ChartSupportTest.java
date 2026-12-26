package org.j4work.collections.reports.chart;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ChartSupportTest {

    @Test
    void aCharacterIsSevenPointTwoPixelsWideRoundedUp() {
        assertEquals(0, ChartSupport.textWidth(""));
        assertEquals(8, ChartSupport.textWidth("a"));
        assertEquals(36, ChartSupport.textWidth("abcde"));
    }

    @Test
    void aTitleIsCutAtACommaOrASpaceWithinTheWidth() {
        assertEquals(List.of("one, two,", "three four"), ChartSupport.wrap("one, two, three four", 10));
        assertEquals(List.of("short"), ChartSupport.wrap("short", 10));
        assertEquals(List.of("unbreakable-word-longer-than-width"),
                ChartSupport.wrap("unbreakable-word-longer-than-width", 10));
    }

    @Test
    void theAxisStepIsOneTwoFiveOrTenTimesAPowerOfTen() {
        assertEquals(1.0, ChartSupport.niceStep(5, 5), 0);
        assertEquals(2.0, ChartSupport.niceStep(9, 5), 0);
        assertEquals(5.0, ChartSupport.niceStep(24, 5), 0);
        assertEquals(10.0, ChartSupport.niceStep(46, 5), 0);
        assertEquals(0.5, ChartSupport.niceStep(2.4, 5), 1e-12);
    }

    @Test
    void aTextElementEscapesTheFourReservedCharactersAndMarksBold() {
        final StringBuilder svg = new StringBuilder();

        ChartSupport.text(svg, 10, 20, "middle", ChartSupport.INK, "12", true, "a<b & \"c\">");

        assertEquals("<text x=\"10\" y=\"20\" text-anchor=\"middle\" fill=\"#111827\" font-size=\"12\" "
                + "font-weight=\"bold\">a&lt;b &amp; &quot;c&quot;&gt;</text>\n", svg.toString());
    }

    @Test
    void aLogarithmicTickIsABareNumberBelowAThousandAndAWholeMultipleFromThere() {
        assertEquals("1", ChartSupport.logarithmicTick(1));
        assertEquals("100", ChartSupport.logarithmicTick(100));
        assertEquals("1K", ChartSupport.logarithmicTick(1000));
        assertEquals("100K", ChartSupport.logarithmicTick(1e5));
        assertEquals("1M", ChartSupport.logarithmicTick(1e6));
        assertEquals("1G", ChartSupport.logarithmicTick(1e9));
    }
}
