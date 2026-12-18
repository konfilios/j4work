package org.j4work.collections.benchmarks.recorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TailUnderSnapshotsTest {

    private static final List<String> TRIE_ROWS = List.of("Scala TrieMap");
    private static final int RECORDED = 2;
    private static final int OPERATIONS = 3_000;

    private static List<?> list(TimeCellResult result, String key) {
        return (List<?>) result.detail().get(key);
    }

    private static TimeCellResult toy(String row, String sizeClass, TailScenario scenario) {
        return TailLatencyRun.measure(new TimeCell(row, "OBJECT", sizeClass, scenario.id(), 1), 1, RECORDED,
                OPERATIONS);
    }

    @Test
    void theThreeScenariosAreSnapshotOnlyAndTheirIdsAndSizeClassesMirrorTheirNamesakes() {
        assertEquals(List.of("tailGrowthUnderSnapshots", "tailChurnUnderSnapshots", "tailChurnUnderSnapshots4W"),
                List.of(TailScenario.GROWTH_UNDER_SNAPSHOTS, TailScenario.CHURN_UNDER_SNAPSHOTS,
                        TailScenario.CHURN_UNDER_SNAPSHOTS_4W).stream().map(TailScenario::id).toList());
        assertEquals(TailScenario.GROWTH.sizeClasses(), TailScenario.GROWTH_UNDER_SNAPSHOTS.sizeClasses());
        assertEquals(TailScenario.STEADY_CHURN.sizeClasses(), TailScenario.CHURN_UNDER_SNAPSHOTS.sizeClasses());
        assertEquals(TailScenario.STEADY_CHURN.sizeClasses(), TailScenario.CHURN_UNDER_SNAPSHOTS_4W.sizeClasses());
        for (final TailScenario scenario : TailScenario.values()) {
            assertEquals(scenario.id().contains("UnderSnapshots"), scenario.requiresSnapshot(), scenario.id());
        }
        assertEquals(3, TailScenario.CHURN_UNDER_SNAPSHOTS_4W.writers());
        assertEquals(0, TailScenario.CHURN_UNDER_SNAPSHOTS.writers());
    }

    @Test
    void aGrowthCellUnderSnapshotsScoresTheMedianOfTheMaximaAndRecordsTheSnapshotter() {
        for (final String row : TRIE_ROWS) {
            final TimeCellResult result = toy(row, "MEDIUM", TailScenario.GROWTH_UNDER_SNAPSHOTS);

            assertEquals(TimeCellResult.Status.OK, result.status(), row);
            assertEquals(RECORDED, result.forkScores().size(), row);
            for (int run = 0; run < RECORDED; run++) {
                assertEquals((double) (Long) list(result, "max").get(run), result.forkScores().get(run), row);
            }
            assertSnapshotDetail(result, row);
            assertNull(result.detail().get("writerOperations"), row);
        }
    }

    @Test
    void aChurnCellUnderSnapshotsScoresTheNinetyNinePointNinthPercentileAndRecordsTheSnapshotter() {
        for (final String row : TRIE_ROWS) {
            final TimeCellResult result = toy(row, "MEDIUM", TailScenario.CHURN_UNDER_SNAPSHOTS);

            assertEquals(TimeCellResult.Status.OK, result.status(), row);
            for (int run = 0; run < RECORDED; run++) {
                assertEquals((double) (Long) list(result, "p999").get(run), result.forkScores().get(run), row);
            }
            assertSnapshotDetail(result, row);
            assertNull(result.detail().get("writerOperations"), row);
        }
    }

    @Test
    void theFourWriterChurnCellAlsoRecordsWhatTheUntimedWritersCompleted() {
        for (final String row : TRIE_ROWS) {
            final TimeCellResult result = toy(row, "MEDIUM", TailScenario.CHURN_UNDER_SNAPSHOTS_4W);

            assertEquals(TimeCellResult.Status.OK, result.status(), row);
            assertSnapshotDetail(result, row);
            assertEquals(RECORDED, list(result, "writerOperations").size(), row);
            for (final Object operations : list(result, "writerOperations")) {
                assertTrue((Long) operations >= 3, row + ": every one of the three writers ran at least once");
            }
        }
    }

    private static void assertSnapshotDetail(TimeCellResult result, String row) {
        assertEquals(Snapshotter.PERIOD_NANOS, result.detail().get("snapshotPeriodNs"), row);
        for (final String key : List.of("snapshotCount", "snapshotP50", "snapshotP99", "snapshotP999",
                "snapshotMax")) {
            assertEquals(RECORDED, list(result, key).size(), row + " " + key);
        }
        for (int run = 0; run < RECORDED; run++) {
            assertTrue((Long) list(result, "snapshotCount").get(run) >= 1, row);
            final long p50 = (Long) list(result, "snapshotP50").get(run);
            final long p99 = (Long) list(result, "snapshotP99").get(run);
            final long p999 = (Long) list(result, "snapshotP999").get(run);
            final long max = (Long) list(result, "snapshotMax").get(run);
            assertTrue(0 < p50 && p50 <= p99 && p99 <= p999 && p999 <= max, row + " run " + run);
        }
        assertEquals(RECORDED, list(result, "gcCount").size(), "the detail of a plain tail cell is still there");
    }

    @Test
    void theDocumentOfAnExistingScenarioHasExactlyTheFieldsItAlwaysHad() {
        final List<String> detailKeys = List.of("warmupRuns", "recordedRuns", "p50", "p99", "p999", "p9999", "max",
                "argMax", "meanNs", "gcCount", "gcMillis", "timerOverheadNs");

        for (final String scenario : List.of("tailGrowth", "tailSteadyChurn")) {
            final TimeCellResult result = TailLatencyRun.measure(new TimeCell(TRIE_ROWS.get(0), "OBJECT", "MEDIUM",
                    scenario, 1), 0, 1, OPERATIONS);

            assertEquals(List.of("cell", "status", "score", "error", "forkScores", "iterations", "detail"),
                    List.copyOf(result.toJson().keySet()), scenario);
            assertEquals(detailKeys, List.copyOf(result.detail().keySet()), scenario);
        }
    }

    @Test
    void aRowThatTakesNoSnapshotHasNoSuchCell() {
        for (final TailScenario scenario : TailScenario.values()) {
            if (scenario.requiresSnapshot()) {
                final TimeCell cell = new TimeCell("JDK HashMap", "OBJECT", "MEDIUM", scenario.id(), 1);

                final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                        () -> TailLatencyRun.measure(cell, 0, 1, OPERATIONS));

                assertTrue(refused.getMessage().contains("takes no snapshot"), refused.getMessage());
            }
        }
    }

    @Test
    void aCellUnderSnapshotsSurvivesAJsonRoundTripWithItsSnapshotDetail() {
        final TimeCellResult result = toy(TRIE_ROWS.get(0), "MEDIUM", TailScenario.CHURN_UNDER_SNAPSHOTS_4W);

        final TimeCellResult back = TimeCellResult.fromJson((Map<?, ?>) MiniJson.parse(
                MiniJson.writeLine(result.toJson())));

        assertEquals(list(result, "snapshotCount"), list(back, "snapshotCount"));
        assertEquals(list(result, "writerOperations"), list(back, "writerOperations"));
        assertEquals(result.detail().get("snapshotPeriodNs"), back.detail().get("snapshotPeriodNs"));
    }

    @Test
    void aGrowthCellAtTheLargeClassRunsAtItsRealPopulation() {
        final TimeCellResult result = TailLatencyRun.measure(new TimeCell(TRIE_ROWS.get(0), "OBJECT", "LARGE",
                TailScenario.GROWTH_UNDER_SNAPSHOTS.id(), 1), 0, 1);

        assertEquals(TimeCellResult.Status.OK, result.status());
        assertTrue((Long) list(result, "snapshotCount").get(0) >= 1);
        assertTrue((Long) list(result, "argMax").get(0) < SizeClass.LARGE.fillLevel());
    }
}
