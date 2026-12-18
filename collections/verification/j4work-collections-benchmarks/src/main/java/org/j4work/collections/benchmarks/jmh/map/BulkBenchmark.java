package org.j4work.collections.benchmarks.jmh.map;

import org.j4work.collections.benchmarks.subject.BulkTarget;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * Cost of the parallel bulk operations of the {@code ConcurrentHashMap} arms ({@code jdk}, {@code extracted},
 * {@code j4work}) over a 1M-entry map: {@code forEachValue}, {@code forEachMapping} (the two-argument form),
 * {@code searchValues} (a search that finds nothing, so it scans everything), {@code reduceValuesToLong} (the
 * primitive reducer) and {@code reduceKeys} (the plain reducer).
 *
 * <p>The parallelism threshold is a parameter: {@code 1} (maximal parallelism, on the common pool) or {@code max}
 * ({@code Long.MAX_VALUE}: sequential). The functions are cheap and side-effect free, so the benchmark measures the
 * task machinery and the traversal, not the functions. Thread counts are applied by the runner.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 2)
@Measurement(iterations = 5, time = 2)
public class BulkBenchmark {

    static final int ENTRIES = 1_000_000;

    @Param({"jdk", "extracted", "j4work"})
    public String impl;

    @Param({"1", "max"})
    public String threshold;

    private BulkTarget target;
    private long parallelismThreshold;

    @Setup
    public void setUp() {
        parallelismThreshold = "max".equals(threshold) ? Long.MAX_VALUE : Long.parseLong(threshold);
        target = BulkTarget.create(impl, ENTRIES);
        for (int i = 0; i < ENTRIES; i++) {
            target.put(i, i);
        }
    }

    @Benchmark
    public void forEachValue() {
        target.forEachValue(parallelismThreshold);
    }

    @Benchmark
    public void forEachMapping() {
        target.forEachMapping(parallelismThreshold);
    }

    @Benchmark
    public Integer searchValues() {
        return target.searchValues(parallelismThreshold);
    }

    @Benchmark
    public long reduceValuesToLong() {
        return target.reduceValuesToLong(parallelismThreshold);
    }

    @Benchmark
    public Integer reduceKeys() {
        return target.reduceKeys(parallelismThreshold);
    }
}
