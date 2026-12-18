package org.j4work.collections.reports.readme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.j4work.collections.measurement.format.Multiples;
import org.j4work.collections.measurement.format.ReadmeChart;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.reports.chart.BarChart;
import org.j4work.collections.reports.chart.ChartFile;
import org.junit.jupiter.api.Test;

/**
 * The charts of the README: no chart draws more than six classes, every chart of bytes carries the tick of the compact
 * object headers and says so in its alternative text, and the time charts do not.
 */
class ReadmeChartsTest {

    private static final int MOST_CLASSES_ON_A_CHART = 6;
    private static final List<String> BYTES_CHARTS = List.of("readme-bytes-per-entry-primitive-maps",
            "readme-bytes-per-element-sets", "readme-bytes-small-maps", "readme-bytes-small-sets",
            "readme-bytes-per-entry-long-object-maps");

    private static List<ChartFile> charts() throws IOException {
        return new ReadmeCharts(new ReadmeData(RepositoryRoot.resolve("data"))).all();
    }

    @Test
    void noChartDrawsMoreThanSixClasses() {
        for (final ReadmeChart chart : ReadmeChart.values()) {
            final int classes = RowMetadataCatalog.readmeRows(chart).size();
            assertTrue(classes <= MOST_CLASSES_ON_A_CHART, chart + " draws " + classes + " classes");
        }
    }

    @Test
    void everyChartOfBytesHasTheTickAndSaysSoInItsAlternativeText() throws IOException {
        int found = 0;
        for (final ChartFile chart : charts()) {
            final boolean bytes = BYTES_CHARTS.contains(chart.name());
            assertEquals(bytes, chart.desc().contains(BarChart.TICK_ALTERNATIVE), chart.name());
            assertEquals(bytes, chart.svg().contains(BarChart.TICK_LEGEND), chart.name());
            found += bytes ? 1 : 0;
        }
        assertEquals(BYTES_CHARTS.size(), found);
    }

    @Test
    void theSetsChartDrawsTheGenericSetsOverBoxedIntegerElementsAndJctoolsOnce() throws IOException {
        final ChartFile sets = charts().stream().filter(chart -> chart.name().equals("readme-bytes-per-element-sets"))
                .findFirst().orElseThrow();

        assertEquals(1, sets.desc().split("JCTools NonBlockingHashSet", -1).length - 1, sets.desc());
        assertTrue(sets.desc().contains("LongConcurrentHashSet"), sets.desc());
        assertTrue(sets.desc().contains("sets of Integer elements: JDK ConcurrentHashMap.newKeySet() 56 B, JCTools "
                + "NonBlockingHashSet 40 B, j4work ObjectConcurrentHashSet 48 B"), sets.desc());
        assertTrue(sets.desc().contains("sets of long elements: JDK ConcurrentHashMap.newKeySet()<Long> 64 B"),
                sets.desc());
        assertFalse(sets.desc().contains("ConcurrentHashMap<Long,Long>"), sets.desc());
    }

    @Test
    void thePrimitiveMapsChartNamesTheBoxedJdkMapOfEachShape() throws IOException {
        final String desc = charts().stream()
                .filter(chart -> chart.name().equals("readme-bytes-per-entry-primitive-maps")).findFirst()
                .orElseThrow().desc();

        assertTrue(desc.contains("JDK ConcurrentHashMap<Long,Long>"), desc);
        assertTrue(desc.contains("JDK ConcurrentHashMap<Integer,Integer>"), desc);
        assertFalse(desc.contains("JCTools"), desc);
    }

    @Test
    void theLongObjectMapsChartReadsTheThreeRowsOfTheLongKeysShape() throws IOException {
        final ChartFile chart = charts().stream()
                .filter(file -> file.name().equals("readme-bytes-per-entry-long-object-maps")).findFirst()
                .orElseThrow();

        assertTrue(chart.desc().contains("long keys and object values: JDK ConcurrentHashMap<Long,Object> 80 B, "
                + "j4work LongObjectConcurrentHashMap 56 B, JCTools NonBlockingHashMapLong 40 B."), chart.desc());
    }

    @Test
    void theLongObjectLookupsChartReadsTheSameThreeRowsAsTheBytesChartInTheCellsOfTheLongKeys() throws IOException {
        final ChartFile chart = charts().stream()
                .filter(file -> file.name().equals("readme-time-long-object-map-lookups")).findFirst().orElseThrow();
        final String large = Multiples.count(SizeClass.LARGE.fillLevel()) + " entries: ";
        final String huge = Multiples.count(SizeClass.HUGE.fillLevel()) + " entries: ";
        final String names = "JDK ConcurrentHashMap 1.00×, j4work LongObjectConcurrentHashMap ";

        assertTrue(chart.desc().contains("key present, " + large + names + "0.81×, JCTools NonBlockingHashMapLong "
                + "0.69×"), chart.desc());
        assertTrue(chart.desc().contains("key present, " + huge + names + "0.89×, JCTools NonBlockingHashMapLong "
                + "0.63×"), chart.desc());
        assertTrue(chart.desc().contains("key absent, " + large + names + "0.36×, JCTools NonBlockingHashMapLong "
                + "1.77×"), chart.desc());
        assertTrue(chart.desc().contains("key absent, " + huge + names + "0.46×, JCTools NonBlockingHashMapLong "
                + "0.70×"), chart.desc());
    }

    @Test
    void everyChartOfTheReadmeHasItsLegendAtTheRightAndARuleUnderItsTitle() throws IOException {
        final Pattern swatch = Pattern.compile("<rect x=\"(\\d+)\" y=\"\\d+\" width=\"10\" height=\"10\"");
        for (final ChartFile chart : charts()) {
            final String firstLine = chart.svg().substring(chart.svg().indexOf("<line"));
            assertTrue(firstLine.startsWith("<line x1=\"16\" y1=\""), chart.name() + " has no rule under its title");
            assertTrue(firstLine.split("/>")[0].contains("x2=\"744\"") && firstLine.split("/>")[0]
                    .contains("stroke=\"#d1d5db\""), chart.name());
            final Matcher first = swatch.matcher(chart.svg());
            assertTrue(first.find(), chart.name());
            assertTrue(Integer.parseInt(first.group(1)) > BarChart.WIDTH / 2,
                    chart.name() + " has its legend at the left");
        }
    }
}
