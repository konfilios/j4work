package org.j4work.collections.measurement.format;

/**
 * The keys of the {@code detail} of a recorded tail cell. The recorder writes them in the order it declares them
 * and the pages read them by name, so the names live here once. A key keeps the spelling it had when the committed
 * raw files were written.
 */
public final class TailDetailKeys {

    /**
     * The warm-up runs of the cell.
     */
    public static final String WARMUP_RUNS = "warmupRuns";
    /**
     * The recorded runs of the cell.
     */
    public static final String RECORDED_RUNS = "recordedRuns";
    /**
     * The median latency of each run, nanoseconds.
     */
    public static final String P50 = "p50";
    /**
     * The 99th percentile of each run.
     */
    public static final String P99 = "p99";
    /**
     * The 99.9th percentile of each run.
     */
    public static final String P999 = "p999";
    /**
     * The 99.99th percentile of each run.
     */
    public static final String P9999 = "p9999";
    /**
     * The slowest operation of each run.
     */
    public static final String MAX = "max";
    /**
     * The index of the slowest operation of each run.
     */
    public static final String ARG_MAX = "argMax";
    /**
     * The mean latency of each run.
     */
    public static final String MEAN_NS = "meanNs";
    /**
     * The garbage collections during each run.
     */
    public static final String GC_COUNT = "gcCount";
    /**
     * The milliseconds of garbage collection during each run.
     */
    public static final String GC_MILLIS = "gcMillis";
    /**
     * The cost of the recorder's own timer, a map with the four keys below.
     */
    public static final String TIMER_OVERHEAD_NS = "timerOverheadNs";
    /**
     * In {@link #TIMER_OVERHEAD_NS}: the median cost before the first cell of the page.
     */
    public static final String OVERHEAD_P50_BEFORE = "p50Before";
    /**
     * In {@link #TIMER_OVERHEAD_NS}: the 99th percentile cost before the first cell of the page.
     */
    public static final String OVERHEAD_P99_BEFORE = "p99Before";
    /**
     * In {@link #TIMER_OVERHEAD_NS}: the median cost after the cell.
     */
    public static final String OVERHEAD_P50_AFTER = "p50After";
    /**
     * In {@link #TIMER_OVERHEAD_NS}: the 99th percentile cost after the cell.
     */
    public static final String OVERHEAD_P99_AFTER = "p99After";
    /**
     * The pause between two snapshots, nanoseconds.
     */
    public static final String SNAPSHOT_PERIOD_NS = "snapshotPeriodNs";
    /**
     * The snapshots taken in each run.
     */
    public static final String SNAPSHOT_COUNT = "snapshotCount";
    /**
     * The median latency of a snapshot in each run.
     */
    public static final String SNAPSHOT_P50 = "snapshotP50";
    /**
     * The 99th percentile latency of a snapshot in each run.
     */
    public static final String SNAPSHOT_P99 = "snapshotP99";
    /**
     * The 99.9th percentile latency of a snapshot in each run.
     */
    public static final String SNAPSHOT_P999 = "snapshotP999";
    /**
     * The slowest snapshot of each run.
     */
    public static final String SNAPSHOT_MAX = "snapshotMax";
    /**
     * The operations the untimed writers completed in each run.
     */
    public static final String WRITER_OPERATIONS = "writerOperations";

    private TailDetailKeys() {
    }
}
