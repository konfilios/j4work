package org.j4work.collections.benchmarks.recorder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.j4work.collections.measurement.format.TailDetailKeys;

/**
 * What the other threads of one run of an "under snapshots" scenario did: how many snapshots the snapshotter took, how
 * long each took, and how many operations the untimed writers completed.
 *
 * @param count            snapshots taken
 * @param p50              median latency of a snapshot, nanoseconds
 * @param p99              99th percentile
 * @param p999             99.9th percentile
 * @param max              the slowest snapshot
 * @param writerOperations operations the untimed writers completed together (0 when the scenario has none)
 */
record SnapshotReport(long count, long p50, long p99, long p999, long max, long writerOperations) {

    /**
     * The report of a snapshotter's ascending latencies and the operations of the writers.
     */
    static SnapshotReport of(long[] ascendingLatencies, long writerOperations) {
        final int length = ascendingLatencies.length;
        return new SnapshotReport(length, TailLatencyRun.percentile(ascendingLatencies, length, TailLatencyRun.MEDIAN),
                TailLatencyRun.percentile(ascendingLatencies, length, TailLatencyRun.P99),
                TailLatencyRun.percentile(ascendingLatencies, length, TailLatencyRun.P999),
                ascendingLatencies[length - 1], writerOperations);
    }

    /**
     * The fields a cell's detail gains: the period between snapshots and, per recorded run, the count and the latency
     * statistics; the writers' operations only when the scenario has writers.
     */
    static Map<String, Object> detail(List<SnapshotReport> runs, boolean withWriters) {
        final Map<String, Object> detail = new LinkedHashMap<>();
        detail.put(TailDetailKeys.SNAPSHOT_PERIOD_NS, Snapshotter.PERIOD_NANOS);
        detail.put(TailDetailKeys.SNAPSHOT_COUNT, TailLatencyRun.longs(runs, SnapshotReport::count));
        detail.put(TailDetailKeys.SNAPSHOT_P50, TailLatencyRun.longs(runs, SnapshotReport::p50));
        detail.put(TailDetailKeys.SNAPSHOT_P99, TailLatencyRun.longs(runs, SnapshotReport::p99));
        detail.put(TailDetailKeys.SNAPSHOT_P999, TailLatencyRun.longs(runs, SnapshotReport::p999));
        detail.put(TailDetailKeys.SNAPSHOT_MAX, TailLatencyRun.longs(runs, SnapshotReport::max));
        if (withWriters) {
            detail.put(TailDetailKeys.WRITER_OPERATIONS, TailLatencyRun.longs(runs, SnapshotReport::writerOperations));
        }
        return detail;
    }
}
