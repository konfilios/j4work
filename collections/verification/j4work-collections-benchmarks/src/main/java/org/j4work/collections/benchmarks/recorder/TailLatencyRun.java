package org.j4work.collections.benchmarks.recorder;

import org.j4work.collections.measurement.format.TailDetailKeys;
import org.j4work.collections.benchmarks.jmh.scorecard.ScorecardChain;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.RunMedian;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import org.j4work.collections.benchmarks.subject.Row;
import org.j4work.collections.benchmarks.subject.RowCatalog;
import org.j4work.collections.benchmarks.subject.TimeInputData;
import org.j4work.collections.benchmarks.subject.TimedContainer;
import org.j4work.collections.benchmarks.subject.TimedContainers;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.function.LongSupplier;
import java.util.function.ToLongFunction;

/**
 * The tail-latency recorder. JMH's {@code SampleTime} mode times a random subset of the invocations (some 10^5 per fork
 * for a 100 ns operation) and so can neither see an event that happens once in 10^5 puts, such as a table resize, nor
 * attribute it to a put; its average mode hides it. This recorder times <em>every</em> operation of a run with {@code
 * System.nanoTime()}, one JVM per cell so the compiled code is the structure's own, and reports per run the 50th, 99th,
 * 99.9th and 99.99th percentile, the maximum and the number of the operation that was slowest (a resize shows as the
 * maximum at a put number near three quarters of a power of two), together with the collector's count and pause time
 * over the run. It is closed-loop: one operation at a time, the next starts when the previous returned, so what it
 * reports is the <em>service time</em> of one operation, not the response time an open-loop client would see when a
 * stall delays the requests queued behind it. The timer's own cost is measured on an empty section before and after the
 * cell and stored beside the numbers; nothing is subtracted.
 *
 * <p>The cell's score is a median over the recorded runs of one statistic of the run: the run's maximum for the growth
 * scenarios (a resize is in every run, a collector pause is not), the 99.9th percentile for the steady ones. The
 * scenarios "under snapshots" record the same statistics of the timed thread, with other threads working beside it
 * ({@link UnderSnapshotsRun}), and add to the cell's detail what those threads did.
 */
public final class TailLatencyRun {

    /**
     * Unrecorded runs before the recorded ones, so the compiled code is the steady one.
     */
    public static final int WARMUP_RUNS = 3;

    /**
     * Recorded runs of a cell.
     */
    public static final int RECORDED_RUNS = 7;

    /**
     * Operations of one run of a steady scenario.
     */
    static final int STEADY_OPERATIONS = 400_000;

    /**
     * The marker of the result line a child JVM prints.
     */
    public static final String RESULT_MARKER = "TAILRESULT ";

    private static final int TIMER_SECTIONS = 1_000_000;
    /**
     * The percentiles in thousandths of a per cent, so a rank is exact integer arithmetic.
     */
    static final int MEDIAN = 50_000;
    static final int P99 = 99_000;
    static final int P999 = 99_900;
    private static final int P9999 = 99_990;
    private static final long WHOLE = 100_000;

    private TailLatencyRun() {
    }

    /**
     * The statistics of one recorded run.
     *
     * @param p50      median, nanoseconds
     * @param p99      99th percentile
     * @param p999     99.9th percentile
     * @param p9999    99.99th percentile
     * @param max      the slowest operation
     * @param argMax   the number of the slowest operation within the run
     * @param mean     the mean, nanoseconds
     * @param gcCount  collections that ran during the run
     * @param gcMillis collector pause time accumulated during the run, milliseconds
     */
    record RunStatistics(long p50, long p99, long p999, long p9999, long max, int argMax, double mean, long gcCount,
            long gcMillis) {
    }

    /**
     * One recorded run: what the timed thread saw and, for an "under snapshots" scenario, what its other threads did.
     *
     * @param timed     the statistics of the timed thread
     * @param snapshots the snapshotter's and the writers' report, null for a scenario without other threads
     */
    record Run(RunStatistics timed, SnapshotReport snapshots) {
    }

    /**
     * The nearest-rank percentile of the first {@code length} entries of an ascending array: the smallest value that
     * {@code milliPercent} thousandths of a per cent of the entries are at or below.
     */
    static long percentile(long[] ascending, int length, int milliPercent) {
        final long rank = (length * (long) milliPercent + WHOLE - 1) / WHOLE;
        return ascending[(int) Math.min(length - 1, Math.max(0, rank - 1))];
    }

    /**
     * Times {@code operations} calls of the operation, each between two clock reads, into the buffer.
     */
    static RunStatistics record(int operations, IntConsumer operation, LongSupplier clock, long[] buffer) {
        return record(operations, operation, clock, buffer, () -> { });
    }

    /**
     * As above; {@code afterLoop} runs once after the last timed operation and before the buffer is sorted, so a
     * scenario with other threads stops them when the timed loop ends and not when the statistics are done.
     */
    static RunStatistics record(int operations, IntConsumer operation, LongSupplier clock, long[] buffer,
            Runnable afterLoop) {
        final long[] before = collectorTotals();
        long max = -1;
        int argMax = 0;
        long sum = 0;
        for (int number = 0; number < operations; number++) {
            final long start = clock.getAsLong();
            operation.accept(number);
            final long elapsed = clock.getAsLong() - start;
            buffer[number] = elapsed;
            sum += elapsed;
            if (elapsed > max) {
                max = elapsed;
                argMax = number;
            }
        }
        afterLoop.run();
        final long[] after = collectorTotals();
        Arrays.sort(buffer, 0, operations);
        return new RunStatistics(percentile(buffer, operations, MEDIAN), percentile(buffer, operations, P99),
                percentile(buffer, operations, P999), percentile(buffer, operations, P9999), max, argMax,
                (double) sum / operations, after[0] - before[0], after[1] - before[1]);
    }

    private static long[] collectorTotals() {
        long count = 0;
        long millis = 0;
        for (final GarbageCollectorMXBean collector : ManagementFactory.getGarbageCollectorMXBeans()) {
            count += Math.max(0, collector.getCollectionCount());
            millis += Math.max(0, collector.getCollectionTime());
        }
        return new long[] {count, millis};
    }

    /**
     * What two clock reads around nothing cost: the 50th and 99th percentile in nanoseconds.
     */
    static long[] timerOverhead(LongSupplier clock) {
        final long[] samples = new long[TIMER_SECTIONS];
        for (int number = 0; number < TIMER_SECTIONS; number++) {
            final long start = clock.getAsLong();
            samples[number] = clock.getAsLong() - start;
        }
        Arrays.sort(samples);
        return new long[] {percentile(samples, TIMER_SECTIONS, MEDIAN), percentile(samples, TIMER_SECTIONS, P99)};
    }

    /**
     * Measures the tail cell in this JVM: warm-up runs, then the recorded runs, and the result as a cell record.
     */
    public static TimeCellResult measure(TimeCell cell, int warmupRuns, int recordedRuns) {
        return measure(cell, warmupRuns, recordedRuns, STEADY_OPERATIONS);
    }

    /**
     * As above, with {@code steadyOperations} operations in a run of a scenario that does not grow the container.
     */
    public static TimeCellResult measure(TimeCell cell, int warmupRuns, int recordedRuns, int steadyOperations) {
        final TailScenario scenario = TailScenario.ofId(cell.operation());
        if (scenario == null) {
            throw new IllegalArgumentException(cell.operation() + " is not a tail scenario");
        }
        final Row row = RowCatalog.byKey(cell.row());
        if (scenario.requiresSnapshot() && !row.metadata().snapshotCapable()) {
            throw new IllegalArgumentException(row.key() + " takes no snapshot, so " + scenario.id() + " is not a "
                    + "cell of it");
        }
        final MapShape shape = MapShape.fromToken(cell.kind());
        final int population = SizeClass.valueOf(cell.sizeClass()).fillLevel();
        final TimeInputData inputData = TimeInputData.of(row, shape.keyKind(), population, shape.valueKind());
        final int operations = scenario.growth() ? population : steadyOperations;
        final long[] buffer = new long[operations];
        final long[] overheadBefore = timerOverhead(System::nanoTime);
        final List<Run> runs = new ArrayList<>();
        for (int run = 0; run < warmupRuns + recordedRuns; run++) {
            final Run statistics = oneRun(scenario, row, shape, inputData, population, operations, buffer);
            if (run >= warmupRuns) {
                runs.add(statistics);
            }
        }
        final long[] overheadAfter = timerOverhead(System::nanoTime);
        return result(cell, scenario, warmupRuns, runs, overheadBefore, overheadAfter);
    }

    private static Run oneRun(TailScenario scenario, Row row, MapShape shape, TimeInputData inputData, int population,
            int operations, long[] buffer) {
        if (scenario.snapshotter()) {
            final TimedContainer container = scenario.growth() ? TimedContainers.empty(row, shape)
                    : TimedContainers.build(row, inputData.present());
            return UnderSnapshotsRun.run(scenario, container, inputData, population, operations, buffer);
        }
        return new Run(plainRun(scenario, row, shape, inputData, population, operations, buffer), null);
    }

    private static RunStatistics plainRun(TailScenario scenario, Row row, MapShape shape, TimeInputData inputData,
            int population, int operations, long[] buffer) {
        if (scenario.growth()) {
            final TimedContainer fresh = TimedContainers.empty(row, shape);
            return record(operations, slot -> fresh.putExisting(inputData.present(), slot), System::nanoTime, buffer);
        }
        final TimedContainer full = TimedContainers.build(row, inputData.present());
        final ScorecardChain chain = new ScorecardChain();
        chain.configure(population, 0);
        if (scenario.shape() == TailScenario.Shape.CHURN) {
            return record(operations, number -> chain.advance(full.putAndRemove(inputData.absent(), chain.index)
                    ? 0 : 1), System::nanoTime, buffer);
        }
        if (full.isMap()) {
            return record(operations, number -> chain.advance(full.get(inputData.present(), chain.index)
                    - chain.index), System::nanoTime, buffer);
        }
        return record(operations, number -> chain.advance(full.contains(inputData.present(), chain.index) ? 0 : 1),
                System::nanoTime, buffer);
    }

    private static TimeCellResult result(TimeCell cell, TailScenario scenario, int warmupRuns,
            List<Run> recorded, long[] overheadBefore, long[] overheadAfter) {
        final List<RunStatistics> runs = recorded.stream().map(Run::timed).toList();
        final Map<String, Object> detail = new LinkedHashMap<>();
        detail.put(TailDetailKeys.WARMUP_RUNS, (long) warmupRuns);
        detail.put(TailDetailKeys.RECORDED_RUNS, (long) runs.size());
        detail.put(TailDetailKeys.P50, longs(runs, RunStatistics::p50));
        detail.put(TailDetailKeys.P99, longs(runs, RunStatistics::p99));
        detail.put(TailDetailKeys.P999, longs(runs, RunStatistics::p999));
        detail.put(TailDetailKeys.P9999, longs(runs, RunStatistics::p9999));
        detail.put(TailDetailKeys.MAX, longs(runs, RunStatistics::max));
        detail.put(TailDetailKeys.ARG_MAX, longs(runs, run -> (long) run.argMax()));
        detail.put(TailDetailKeys.MEAN_NS, runs.stream().map(RunStatistics::mean).map(Object.class::cast).toList());
        detail.put(TailDetailKeys.GC_COUNT, longs(runs, RunStatistics::gcCount));
        detail.put(TailDetailKeys.GC_MILLIS, longs(runs, RunStatistics::gcMillis));
        final Map<String, Object> overhead = new LinkedHashMap<>();
        overhead.put(TailDetailKeys.OVERHEAD_P50_BEFORE, overheadBefore[0]);
        overhead.put(TailDetailKeys.OVERHEAD_P99_BEFORE, overheadBefore[1]);
        overhead.put(TailDetailKeys.OVERHEAD_P50_AFTER, overheadAfter[0]);
        overhead.put(TailDetailKeys.OVERHEAD_P99_AFTER, overheadAfter[1]);
        detail.put(TailDetailKeys.TIMER_OVERHEAD_NS, overhead);
        if (scenario.snapshotter()) {
            detail.putAll(SnapshotReport.detail(recorded.stream().map(Run::snapshots).toList(),
                    scenario.writers() > 0));
        }
        final List<Double> perRun = new ArrayList<>();
        for (final RunStatistics run : runs) {
            perRun.add((double) (scenario.growth() ? run.max() : run.p999()));
        }
        final double median = RunMedian.of(perRun);
        return TimeCellResult.measured(cell.id(), median, perRun, detail);
    }

    static <T> List<Object> longs(List<T> runs, ToLongFunction<? super T> field) {
        final List<Object> values = new ArrayList<>();
        for (final T run : runs) {
            values.add(field.applyAsLong(run));
        }
        return values;
    }

    /**
     * Child JVM entry: {@code --cell ID [--warmups N] [--runs N]}; prints one result line.
     */
    public static void main(String[] args) {
        TimeCell cell = null;
        int warmups = WARMUP_RUNS;
        int runs = RECORDED_RUNS;
        for (int index = 0; index < args.length; index += 2) {
            switch (args[index]) {
                case "--cell" -> cell = TimeCell.parse(args[index + 1]);
                case "--warmups" -> warmups = Integer.parseInt(args[index + 1]);
                case "--runs" -> runs = Integer.parseInt(args[index + 1]);
                default -> throw new IllegalArgumentException("unknown argument " + args[index]);
            }
        }
        if (cell == null) {
            throw new IllegalArgumentException("--cell ID is required");
        }
        System.out.println(RESULT_MARKER + MiniJson.writeLine(measure(cell, warmups, runs).toJson()));
    }
}
