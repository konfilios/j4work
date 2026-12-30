package org.j4work.collections.reports.scorecard.space;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.reports.chart.ChartFile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ScorecardMarkdownTest {

    private static final Path GOLDEN = SpaceFixtureGolden.COMMITTED;

    private static String resource(String name) throws IOException {
        try (InputStream stream = ScorecardMarkdownTest.class.getResourceAsStream("/scorecard/" + name)) {
            if (stream == null) {
                throw new IllegalStateException("test resource /scorecard/" + name + " is missing");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static ScorecardMarkdown.Site site() throws IOException {
        return SpaceFixtureGolden.site();
    }

    @Test
    void everyRenderedPageMatchesItsGoldenPageForTheFixtureRun() throws IOException {
        final ScorecardMarkdown.Site site = site();

        for (final Map.Entry<String, String> page : site.pages().entrySet()) {
            assertEquals(resource("site/" + page.getKey()), page.getValue(), page.getKey());
        }
    }

    @Test
    void theGoldenFolderHoldsExactlyTheRenderedPages() throws IOException {
        final TreeSet<String> golden = new TreeSet<>();
        try (Stream<Path> files = Files.walk(GOLDEN)) {
            files.filter(Files::isRegularFile).forEach(file -> golden.add(GOLDEN.relativize(file).toString()));
        }

        assertEquals(new TreeSet<>(site().pages().keySet()), golden);
    }

    @Test
    void renderingTwiceGivesIdenticalText() throws IOException {
        assertEquals(site().pages(), site().pages());
    }

    @Test
    void everyPageNamesItsQuestionFirstAndEveryFolderHasOnePagePerQuestion() throws IOException {
        final Map<String, String> pages = site().pages();

        assertEquals(new TreeSet<>(List.of("README.md", "lists/README.md", "lists/cleared.md",
                "lists/facts.md", "lists/object-keys.md",
                "maps/README.md", "maps/cleared.md", "maps/facts.md", "maps/int-keys.md",
                "maps/object-keys.md", "maps/objects.md", "sets/README.md", "sets/cleared.md",
                "sets/facts.md", "sets/object-keys.md")),
                new TreeSet<>(pages.keySet()));
        assertTrue(pages.get("maps/int-keys.md").contains(
                "**Which map costs least for int keys, object values, boxed or primitive, at each size?**"),
                "the question of the int page");
        assertFalse(pages.containsKey("maps/small-policy.md"), "the fixture has no viewless simulation, so no page");
        assertFalse(pages.containsKey("sets/objects.md"), "the fixture audits no set class, so no instance-size page");
        assertFalse(pages.containsKey("lists/int-keys.md"), "a list has no primitive form, so no int page");
        assertFalse(pages.containsKey("maps/long-keys.md"), "no primitive long row in the fixture, so no long page");
    }

    @Test
    void aClassWhoseNameSaysNoFamilyIsListedByItsSkipListPackageAndASharedOneOnBothPages() throws IOException {
        final String mapCursor = "org.j4work.collections.skiplist.primitive.map.IntIntSkipListCursor";
        final String setCursor = "org.j4work.collections.skiplist.primitive.set.IntSkipListCursor";
        final String shared = "org.j4work.collections.chm.internal.table.CounterCell";
        final Map<String, Object> document = ScorecardView.asMap(MiniJson.parse(resource("fixture-run.json")));
        final Map<String, Object> sizes = ScorecardView.asMap(document.get("instanceSizes"));
        for (final String className : List.of(mapCursor, setCursor, shared)) {
            sizes.put(className, Map.of("CURRENT", 24L, "COMPACT", 16L));
        }

        final Map<String, String> pages = ScorecardMarkdown.render(document, "fixture-run.json").pages();

        final String maps = pages.get("maps/objects.md");
        final String sets = pages.get("sets/objects.md");
        assertTrue(maps.contains("`" + mapCursor + "`"), maps);
        assertFalse(maps.contains("`" + setCursor + "`"), maps);
        assertTrue(maps.contains("`" + shared + "`"), maps);
        assertTrue(sets.contains("`" + setCursor + "`"), sets);
        assertFalse(sets.contains("`" + mapCursor + "`"), sets);
        assertTrue(sets.contains("`" + shared + "`"), sets);
    }

    @Test
    void theIntPageListsBoxedAndPrimitiveRowsWithTheBoxedBaselineInsideTheComparison() throws IOException {
        final String page = site().pages().get("maps/int-keys.md");

        assertTrue(page.contains("| JDK | HashMap | boxed |"), "a boxed baseline row");
        assertTrue(page.contains("| j4work | IntObjectConcurrentHashMap | primitive |"), "a primitive row");
        assertTrue(page.contains("| floor | COW floor: map, holder reference, primitive keys (computed) | primitive |"),
                "the primitive floor sits against the primitive rows");
        assertTrue(page.indexOf("## Total bytes") < page.indexOf("## Structure bytes"),
                "total bytes are the primary measure of an int page");
        assertTrue(site().pages().get("maps/object-keys.md").indexOf("## Structure bytes")
                < site().pages().get("maps/object-keys.md").indexOf("## Total bytes"),
                "structure bytes are the primary measure of the object page");
    }

    @Test
    void aPageHoldsTheRowsOfItsFamilyOnlyAndAnUnknownFamilyIsRefused() throws IOException {
        final Map<String, String> pages = site().pages();

        assertTrue(pages.get("maps/object-keys.md").contains("| JDK | HashMap |")
                && !pages.get("maps/object-keys.md").contains("ConcurrentHashSet"), "maps page");
        assertTrue(pages.get("sets/object-keys.md").contains("| j4work | ConcurrentHashSet |")
                && !pages.get("sets/object-keys.md").contains("| JDK | HashMap |"), "sets page");
        final String lists = pages.get("lists/object-keys.md");
        assertTrue(lists.contains("| JDK | ArrayList |") && !lists.contains("HashMap")
                && !lists.contains("ConcurrentHashSet"), "lists page");
        assertTrue(lists.contains("| floor | COW floor: list, holder reference (computed) |"), "the list floor row");
        assertFalse(pages.get("maps/object-keys.md").contains("COW floor: list"), "floors stay in family");
        assertTrue(pages.get("maps/object-keys.md").contains("(../sets/README.md)")
                && pages.get("maps/object-keys.md").contains("(../lists/README.md)"),
                "a page links its sibling families");
        assertThrows(IllegalArgumentException.class, () -> ScorecardMarkdown.plural("queue"));
    }

    @Test
    void everyNumberOnTheFixturePageComesFromTheFixture() throws IOException {
        // HashMap at ONE with object keys: 160 structure bytes under the default header (144 under compact headers)
        final Map<String, String> pages = site().pages();

        assertTrue(pages.get("maps/object-keys.md").contains("| JDK | HashMap | 48 | 160 |"),
                "structure row of HashMap");
        assertFalse(pages.get("maps/object-keys.md").contains("| JDK | HashMap | 40 | 144 |"),
                "the compact figures are the tick on the bars, not a second table");
        assertTrue(pages.get("maps/cleared.md").contains("| JDK | HashMap | 8,256 | 2,621,504 |"),
                "cleared from MEDIUM and from LARGE");
        assertTrue(pages.get("sets/cleared.md").contains("| j4work | ConcurrentHashSet | 8,256 | - |"),
                "a row that stops below LARGE has -");
        assertFalse(pages.get("maps/cleared.md").contains("EMPTIED"), "no EMPTIED size class is left on the page");
        assertTrue(pages.get("maps/object-keys.md")
                .contains("| floor | COW floor: map, holder reference (computed) | 4 | 28 | 52 |"), "floor row");
    }

    @Test
    void everyChartIsNamedAfterItsPageAndSitsInItsFamilyFolder() throws IOException {
        final ScorecardMarkdown.Site site = site();

        assertTrue(site.charts().size() > 20, "the fixture has charts");
        for (final Map.Entry<String, ChartFile> chart : site.charts().entrySet()) {
            final String[] parts = chart.getKey().split("/");
            assertEquals(3, parts.length, chart.getKey());
            assertEquals("figures", parts[1], chart.getKey());
            assertEquals(chart.getValue().fileName(), parts[2], chart.getKey());
            assertTrue(site.pages().containsKey(parts[0] + "/README.md"), chart.getKey());
            assertTrue(site.pages().entrySet().stream()
                    .anyMatch(page -> page.getKey().startsWith(parts[0] + "/")
                            && page.getValue().contains(chart.getValue().markdown() + "\n")),
                    chart.getKey() + " is referenced by a page of its folder");
        }
    }
}
