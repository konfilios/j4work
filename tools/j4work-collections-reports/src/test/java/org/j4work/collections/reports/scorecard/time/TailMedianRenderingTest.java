package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.LegacyNames;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.Unit;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.TailScenario;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Every tail figure on the time pages is the median over the recorded runs of that statistic. The cells here carry
 * invented per-run arrays in which the run at index n/2 is the slowest of the seven for every statistic and so is not
 * the median of any of them, the shape of a real cell whose maximum varies by orders of magnitude between runs.
 */
class TailMedianRenderingTest {

    private static final String ROW = "Scala TrieMap";
    /**
     * Seven runs: the median is 600 and the run at index 3 holds the outlier 50,000.
     */
    private static final List<Long> PER_RUN = List.of(900L, 100L, 700L, 50_000L, 200L, 600L, 300L);
    private static final long MEDIAN = 600;
    private static final long AT_MIDDLE = 50_000;
    private static final List<String> STATISTICS = List.of("p50", "p99", "p999", "p9999", "max", "argMax", "gcCount",
            "snapshotCount", "snapshotP50", "snapshotP99", "snapshotP999", "snapshotMax", "writerOperations");

    private static String page() throws IOException {
        final Object document = MiniJson.parse(MiniJson.write(TimeScorecardMerge.merge(
                TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED))));
        for (final String scenario : List.of("tailGrowth", "tailSteadyLookup", "tailSteadyChurn",
                "tailGrowthUnderSnapshots", "tailChurnUnderSnapshots", "tailChurnUnderSnapshots4W")) {
            final Map<?, ?> cell = cell(document, scenario);
            @SuppressWarnings("unchecked")
            final Map<String, Object> detail = (Map<String, Object>) cell.get("detail");
            for (final String statistic : STATISTICS) {
                if (detail.containsKey(statistic)) {
                    detail.put(statistic, scaled(STATISTICS.indexOf(statistic) + 1));
                }
            }
            @SuppressWarnings("unchecked")
            final Map<String, Object> mutable = (Map<String, Object>) cell;
            final boolean growth = TailScenario.ofId(scenario).growth();
            mutable.put("score", (double) (MEDIAN * (STATISTICS.indexOf(growth ? "max" : "p999") + 1)));
        }
        final Path space = TimeFixtureGolden.spaceFile();
        return TimeScorecardMarkdown.render(document, MiniJson.parse(LegacyNames.read(space)), "time-fixture.json",
                space.getFileName().toString()).pages().get("maps/tail-object-keys.md");
    }

    private static Map<?, ?> cell(Object document, String scenario) {
        Object node = ((Map<?, ?>) document).get("cells");
        for (final String key : new String[] {ROW, "OBJECT", "LARGE", scenario, "1"}) {
            node = ((Map<?, ?>) node).get(key);
        }
        return (Map<?, ?>) node;
    }

    private static List<Object> scaled(int factor) {
        final List<Object> runs = new ArrayList<>();
        for (final long value : PER_RUN) {
            runs.add(value * factor);
        }
        return runs;
    }

    private static String ns(String statistic, long value) {
        return Unit.NANOSECONDS.format((double) value * (STATISTICS.indexOf(statistic) + 1));
    }

    private static String count(String statistic, long value) {
        return Unit.COUNT.format((double) value * (STATISTICS.indexOf(statistic) + 1));
    }

    private static String rowOf(String page, String heading, String marker) {
        final int from = page.indexOf(heading);
        assertTrue(from >= 0, heading);
        final String rest = page.substring(from);
        final int line = rest.indexOf(marker);
        assertTrue(line >= 0, marker + " after " + heading);
        return rest.substring(rest.lastIndexOf('\n', line) + 1, rest.indexOf('\n', line));
    }

    private static String implementation() {
        return RowMetadataCatalog.byKey(ROW).implementation().label();
    }

    @Test
    void theGrowthTableShowsTheMedianOverTheRunsOfEveryStatisticAndNeverTheRunAtTheMiddle() throws IOException {
        final String page = page();
        final String row = rowOf(page, "### Growing to LARGE", "| " + implementation() + " | `TrieMap` |");

        assertEquals("| " + implementation() + " | `TrieMap` | " + ns("p50", MEDIAN) + " | " + ns("p99", MEDIAN)
                + " | " + ns("p999", MEDIAN) + " | " + ns("p9999", MEDIAN) + " | " + ns("max", MEDIAN) + " | "
                + (long) (MEDIAN * (STATISTICS.indexOf("argMax") + 1)) + " | "
                + (long) (MEDIAN * (STATISTICS.indexOf("gcCount") + 1)) + " |", row);
        assertFalse(row.contains(ns("p50", AT_MIDDLE)), row);
        assertFalse(row.contains(ns("p99", AT_MIDDLE)), row);
    }

    @Test
    void theSteadyTablesShowTheMedianOverTheRunsOfTheSlowestOperationToo() throws IOException {
        final String page = page();

        for (final String heading : List.of("### A lookup on a full container",
                "### An insert and remove pair on a full container")) {
            final String row = rowOf(page, heading, "| " + implementation() + " | `TrieMap` | LARGE |");

            assertEquals("| " + implementation() + " | `TrieMap` | LARGE | " + ns("p50", MEDIAN) + " | "
                    + ns("p99", MEDIAN) + " | " + ns("p999", MEDIAN) + " | " + ns("max", MEDIAN) + " |", row);
            assertFalse(row.contains(ns("max", AT_MIDDLE)), row);
        }
    }

    @Test
    void theTablesUnderSnapshotsShowTheMedianOverTheRunsOfEveryStatisticIncludingTheSnapshotterAndTheWriters()
            throws IOException {
        final String page = page();
        final String common = ns("p50", MEDIAN) + " | " + ns("p99", MEDIAN) + " | ";
        final String snapshotter = " | " + count("snapshotCount", MEDIAN) + " | " + ns("snapshotP50", MEDIAN) + " | "
                + ns("snapshotP99", MEDIAN) + " | " + ns("snapshotP999", MEDIAN) + " | "
                + ns("snapshotMax", MEDIAN) + " |";

        final String growth = rowOf(page, "#### Growing while snapshots are taken",
                "| " + implementation() + " | `TrieMap` | LARGE |");
        assertEquals("| " + implementation() + " | `TrieMap` | LARGE | " + common + ns("p999", MEDIAN) + " | "
                + ns("max", MEDIAN) + snapshotter, growth);
        final String churn = rowOf(page, "#### An insert and remove pair while snapshots are taken",
                "| " + implementation() + " | `TrieMap` | LARGE |");
        assertEquals("| " + implementation() + " | `TrieMap` | LARGE | " + common + ns("p999", MEDIAN) + " | "
                + ns("max", MEDIAN) + snapshotter, churn);
        final String writers = rowOf(page, "#### The same with 3 more writers",
                "| " + implementation() + " | `TrieMap` | LARGE |");
        assertEquals("| " + implementation() + " | `TrieMap` | LARGE | " + common + ns("p999", MEDIAN) + " | "
                + ns("max", MEDIAN) + snapshotter + " " + count("writerOperations", MEDIAN) + " |", writers);
        for (final String row : List.of(growth, churn, writers)) {
            assertFalse(row.contains(ns("max", AT_MIDDLE)), row);
            assertFalse(row.contains(ns("snapshotMax", AT_MIDDLE)), row);
        }
    }

    @Test
    void thePageSaysOnceWhereTheTablesStartThatEveryFigureIsAMedianOverTheRuns() throws IOException {
        final String page = page().replaceAll("\\s+", " ");

        assertTrue(page.contains("Every figure in the tables below is the median over the recorded runs of that "
                + "statistic of each run"), "the growth and steady tables");
        assertTrue(page.contains("Every figure is the median over the recorded runs of that statistic."),
                "the tables under snapshots");
    }
}
