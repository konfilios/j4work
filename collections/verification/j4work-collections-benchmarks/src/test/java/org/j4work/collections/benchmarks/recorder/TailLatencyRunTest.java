package org.j4work.collections.benchmarks.recorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.benchmarks.cli.timescorecard.segment.TailCellRunner;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TailLatencyRunTest {

    private static List<?> list(TimeCellResult result, String key) {
        return (List<?>) result.detail().get(key);
    }

    @Test
    void thePercentileIsTheNearestRankOfAnAscendingArray() {
        final long[] values = new long[100];
        for (int index = 0; index < values.length; index++) {
            values[index] = index + 1;
        }

        assertEquals(50, TailLatencyRun.percentile(values, 100, 50_000));
        assertEquals(99, TailLatencyRun.percentile(values, 100, 99_000));
        assertEquals(100, TailLatencyRun.percentile(values, 100, 99_900));
        assertEquals(1, TailLatencyRun.percentile(values, 100, 500));
        assertEquals(10, TailLatencyRun.percentile(values, 10, 100_000), "only the first length entries count");
    }

    @Test
    void theRecorderFindsTheSlowestOperationAndItsNumberAndTheTailPercentiles() {
        final long[] now = {0};
        final long[] buffer = new long[1_000];

        final TailLatencyRun.RunStatistics statistics = TailLatencyRun.record(1_000,
                number -> now[0] += number == 500 ? 10_000 : 10, () -> now[0], buffer);

        assertEquals(10_000, statistics.max());
        assertEquals(500, statistics.argMax());
        assertEquals(10, statistics.p50());
        assertEquals(10, statistics.p99());
        assertEquals(10, statistics.p999(), "one in a thousand is exactly beyond the 99.9th percentile");
        assertEquals(10_000, statistics.p9999());
        assertEquals(19.99, statistics.mean(), 1e-9);
    }

    @Test
    void theTimerOverheadIsMeasuredOnAnEmptySection() {
        final long[] overhead = TailLatencyRun.timerOverhead(System::nanoTime);

        assertTrue(overhead[0] >= 0 && overhead[0] <= overhead[1], "p50 " + overhead[0] + " p99 " + overhead[1]);
    }

    @Test
    void aGrowthCellHasOneEntryPerRecordedRunAndItsScoreIsTheMedianOfTheMaxima() {
        final TimeCell cell = new TimeCell("JDK HashMap", "OBJECT", "MEDIUM", "tailGrowth", 1);

        final TimeCellResult result = TailLatencyRun.measure(cell, 1, 3);

        assertEquals(TimeCellResult.Status.OK, result.status());
        assertEquals(3, result.forkScores().size());
        for (int run = 0; run < 3; run++) {
            final long p50 = (Long) list(result, "p50").get(run);
            final long p99 = (Long) list(result, "p99").get(run);
            final long p999 = (Long) list(result, "p999").get(run);
            final long max = (Long) list(result, "max").get(run);
            final long argMax = (Long) list(result, "argMax").get(run);

            assertTrue(p50 <= p99 && p99 <= p999 && p999 <= max, "run " + run);
            assertTrue(argMax >= 0 && argMax < 256, "run " + run);
            assertEquals((double) max, result.forkScores().get(run));
        }
        final List<Double> sorted = result.forkScores().stream().sorted().toList();
        assertEquals(sorted.get(1), result.score());
        final Map<?, ?> overhead = (Map<?, ?>) result.detail().get("timerOverheadNs");
        assertTrue(overhead.containsKey("p50Before") && overhead.containsKey("p99After"));
        assertEquals(3, list(result, "gcCount").size());
    }

    @Test
    void theSteadyScenariosScoreTheNinetyNinePointNinthPercentileOfEveryKindOfRow() {
        for (final String row : List.of("JDK HashMap", "fastutil IntOpenHashSet",
                "j4work LongObjectConcurrentHashMap")) {
            final KeyKind kind = RowMetadataCatalog.byKey(row).kinds().iterator().next();
            for (final String scenario : List.of("tailSteadyLookup", "tailSteadyChurn")) {
                final TimeCellResult result = TailLatencyRun.measure(
                        new TimeCell(row, kind.name(), "MEDIUM", scenario, 1), 1, 2);

                assertEquals(TimeCellResult.Status.OK, result.status(), row + " " + scenario);
                assertEquals((double) (Long) list(result, "p999").get(0), result.forkScores().get(0));
            }
        }
    }

    @Test
    void aTailCellSurvivesAJsonRoundTripWithItsDetail() {
        final TimeCellResult result = TailLatencyRun.measure(
                new TimeCell("JDK HashMap", "OBJECT", "MEDIUM", "tailGrowth", 1), 0, 2);

        final TimeCellResult back = TimeCellResult.fromJson((Map<?, ?>) MiniJson.parse(
                MiniJson.writeLine(result.toJson())));

        assertEquals(result.score(), back.score());
        assertEquals(list(result, "max"), list(back, "max"));
    }

    @Test
    void anOperationThatIsNoTailScenarioIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> TailLatencyRun.measure(
                new TimeCell("JDK HashMap", "OBJECT", "MEDIUM", "getHit", 1), 0, 1));
    }

    @Test
    void aChildJvmMeasuresACellAndAFailingCellIsARecord() throws IOException, InterruptedException {
        final TailCellRunner runner = new TailCellRunner(List.of("-Xmx256m"), 1, 2);

        final TimeCellResult good = runner.run(new TimeCell("JDK HashMap", "OBJECT", "MEDIUM", "tailGrowth", 1));
        final TimeCellResult bad = runner.run(new TimeCell("JDK NoSuchRow", "OBJECT", "MEDIUM", "tailGrowth", 1));

        assertEquals(TimeCellResult.Status.OK, good.status(), good.toString());
        assertEquals(2, list(good, "max").size());
        assertEquals(TimeCellResult.Status.FAILED, bad.status());
        assertTrue(bad.reason().contains("no scorecard row"), bad.reason());
    }
}
