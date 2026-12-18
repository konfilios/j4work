package org.j4work.collections.reports.scorecard.time;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.reports.RepositoryRoot;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * A row that no segment of the run measured, whose every cell in the merged file is a {@code not-run} placeholder, is
 * on no page, no chart and in no sentence; a row with one measured cell is rendered with its other cells as gaps.
 */
class TimeUnmeasuredRowTest {

    private static final Path DATA = RepositoryRoot.resolve("data", "scorecard");
    private static final String NOT_RUN = "not-run";
    private static final String ROW = "j4work ViewlessConcurrentHashMap";
    private static final String CELLS = "cells";
    private static final String STATUS = "status";

    private static Path recordedMerge() throws IOException {
        try (Stream<Path> files = Files.list(DATA)) {
            return files.filter(path -> path.getFileName().toString().matches("time-[0-9a-f]{12}\\.json"))
                    .findFirst().orElseThrow();
        }
    }

    private static TimeScorecardMarkdown.Site render(Object timeDocument) throws IOException {
        final Path space = TimeFixtureGolden.spaceFile();
        return TimeScorecardMarkdown.render(timeDocument, MiniJson.parse(LegacyNames.read(space)),
                "time-test.json", space.getFileName().toString());
    }

    /**
     * The merged fixture with the cells of {@link #ROW} made placeholders, except the first {@code keep} of them.
     */
    private static Map<String, Object> fixtureWithPlaceholders(int keep) throws IOException {
        final Map<?, ?> original = (Map<?, ?>) MiniJson.parse(MiniJson.write(TimeScorecardMerge.merge(
                TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED))));
        final Map<?, ?> originalCells = (Map<?, ?>) original.get(CELLS);
        final Map<String, Object> cells = copyMap(originalCells, null);
        cells.put(ROW, copyMap((Map<?, ?>) originalCells.get(ROW), new int[] {keep}));
        final Map<String, Object> document = copyMap(original, null);
        document.put(CELLS, cells);
        return document;
    }

    private static Map<String, Object> fixtureDocument() throws IOException {
        return copyMap((Map<?, ?>) MiniJson.parse(MiniJson.write(TimeScorecardMerge.merge(
                TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED)))), null);
    }

    /**
     * A copy of a parsed map that the test may change. With {@code toKeep} given, every cell below it becomes a
     * placeholder once {@code toKeep[0]} cells have been copied as they are.
     */
    private static Map<String, Object> copyMap(Map<?, ?> map, int[] toKeep) {
        final Map<String, Object> copied = new LinkedHashMap<>();
        if (toKeep != null && map.containsKey(STATUS)) {
            if (toKeep[0] > 0) {
                toKeep[0]--;
            } else {
                copied.put(STATUS, NOT_RUN);
                copied.put("reason", "the segment ended without a line for the cell");
                return copied;
            }
        }
        map.forEach((key, value) -> copied.put((String) key, copy(value, toKeep)));
        return copied;
    }

    private static Object copy(Object node, int[] toKeep) {
        if (node instanceof Map<?, ?> map) {
            return copyMap(map, toKeep);
        }
        if (node instanceof List<?> list) {
            final List<Object> copied = new ArrayList<>();
            list.forEach(value -> copied.add(copy(value, toKeep)));
            return copied;
        }
        return node;
    }

    private static boolean anyCellMeasured(Object node) {
        if (!(node instanceof Map<?, ?> map)) {
            return false;
        }
        if (map.containsKey(STATUS)) {
            return !NOT_RUN.equals(map.get(STATUS));
        }
        return map.values().stream().anyMatch(TimeUnmeasuredRowTest::anyCellMeasured);
    }

    private static boolean names(TimeScorecardMarkdown.Site site, String name) {
        final String quoted = "`" + name + "`";
        final boolean onAPage = site.pages().values().stream().anyMatch(page -> page.contains(quoted));
        final boolean inAChart = site.charts().values().stream().anyMatch(chart -> chart.svg().contains(name));
        return onAPage || inAChart;
    }

    @Test
    void aRowWithOnlyNotRunCellsIsOnNoPageAndInNoChart() throws IOException {
        final String name = RowMetadataCatalog.byKey(ROW).name();
        assertTrue(names(render(fixtureDocument()), name), "the fixture has the row on a page and in a chart");

        final Map<String, Object> document = fixtureWithPlaceholders(0);
        final TimeScorecardMarkdown.Site site = render(document);

        assertFalse(names(site, name), "the row has no measured cell");
        assertFalse(new TimeView(document).pageRowKeys().contains(ROW));
        assertFalse(new TimeView(document).isOnPages(ROW));
        assertTrue(new TimeView(document).rowKeys().contains(ROW), "the document keeps the placeholders");
        assertTrue(site.pages().get("maps/lookup-object-keys.md").contains("JDK"), "the other rows stay");
    }

    @Test
    void theSameRowWithOneMeasuredCellIsOnThePageWithItsOtherCellsNotRun() throws IOException {
        final Map<String, Object> document = fixtureWithPlaceholders(1);
        final TimeScorecardMarkdown.Site site = render(document);
        final String page = site.pages().get("maps/lookup-object-keys.md");
        final String name = RowMetadataCatalog.byKey(ROW).name();

        assertTrue(new TimeView(document).isOnPages(ROW));
        assertTrue(page.contains("`" + name + "`"), "the row is a row of the page");
        assertTrue(page.contains(NOT_RUN), "its other cells are shown as gaps");
    }

    @Test
    void aRowTheDocumentDoesNotListIsNotLeftOut() throws IOException {
        assertTrue(new TimeView(fixtureDocument()).isOnPages("no such row"));
    }

    @Test
    void aRowOfTheCommittedFileWithNoMeasuredCellIsOnNoRenderedPage() throws IOException {
        final Object document = MiniJson.parse(LegacyNames.read(recordedMerge()));
        final Map<?, ?> cells = (Map<?, ?>) ((Map<?, ?>) document).get(CELLS);
        final TimeScorecardMarkdown.Site site = render(document);

        for (final String rowKey : new TimeView(document).rowKeys()) {
            if (!anyCellMeasured(cells.get(rowKey))) {
                assertFalse(names(site, RowMetadataCatalog.byKey(rowKey).name()), rowKey);
            }
        }
    }
}
