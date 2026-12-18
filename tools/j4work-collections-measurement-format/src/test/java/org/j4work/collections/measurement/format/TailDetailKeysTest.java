package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The detail keys of a recorded tail cell, pinned to the spelling of the committed raw files.
 */
class TailDetailKeysTest {

    @Test
    void theRunKeysKeepTheirSpelling() {
        assertEquals(List.of("warmupRuns", "recordedRuns", "p50", "p99", "p999", "p9999", "max", "argMax", "meanNs",
                "gcCount", "gcMillis", "timerOverheadNs"), List.of(TailDetailKeys.WARMUP_RUNS,
                TailDetailKeys.RECORDED_RUNS, TailDetailKeys.P50, TailDetailKeys.P99, TailDetailKeys.P999,
                TailDetailKeys.P9999, TailDetailKeys.MAX, TailDetailKeys.ARG_MAX, TailDetailKeys.MEAN_NS,
                TailDetailKeys.GC_COUNT, TailDetailKeys.GC_MILLIS, TailDetailKeys.TIMER_OVERHEAD_NS));
    }

    @Test
    void theTimerOverheadKeysKeepTheirSpelling() {
        assertEquals(List.of("p50Before", "p99Before", "p50After", "p99After"),
                List.of(TailDetailKeys.OVERHEAD_P50_BEFORE, TailDetailKeys.OVERHEAD_P99_BEFORE,
                        TailDetailKeys.OVERHEAD_P50_AFTER, TailDetailKeys.OVERHEAD_P99_AFTER));
    }

    @Test
    void theSnapshotKeysKeepTheirSpelling() {
        assertEquals(List.of("snapshotPeriodNs", "snapshotCount", "snapshotP50", "snapshotP99", "snapshotP999",
                "snapshotMax", "writerOperations"), List.of(TailDetailKeys.SNAPSHOT_PERIOD_NS,
                TailDetailKeys.SNAPSHOT_COUNT, TailDetailKeys.SNAPSHOT_P50, TailDetailKeys.SNAPSHOT_P99,
                TailDetailKeys.SNAPSHOT_P999, TailDetailKeys.SNAPSHOT_MAX, TailDetailKeys.WRITER_OPERATIONS));
    }
}
