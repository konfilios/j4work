package org.j4work.collections.benchmarks.jmh.map;

import org.j4work.collections.benchmarks.jmh.ChainPosition;
import org.j4work.collections.benchmarks.subject.IntMapArm;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * Per-operation cost of the int-keyed maps (see {@link IntMapArm}) over a 1M-entry pre-populated map, in the shapes of
 * {@link ChmBenchmark}: independent random indexes for the plain operations, and the dependent shape (the value found
 * is unboxed to compute the next key) for the lookups. Each arm is run in its own fork, one arm per JVM.
 *
 * <p>{@link #putNew} inserts keys that are not in the map into a map that is rebuilt before every iteration, so the
 * map stays at its measured size; its iterations are batches of a fixed number of calls, not of a fixed time.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class IntMapBenchmark {

    static final int KEYS = 1_000_000;
    private static final int CHAIN_STEP = 40_503;
    static final int NEW_KEYS_PER_ITERATION = 100_000;

    @Param({"primitive", "primitiveLong", "jdk", "jdkLong", "fastutil", "jctools"})
    public String impl;

    /**
     * Whether the map is rebuilt before every iteration; {@code putNew} sets it, so that it inserts at one size.
     */
    @Param("false")
    public String rebuild;

    private IntMapArm map;
    /**
     * Present keys are 0..KEYS-1 scattered by a multiplicative step so that they do not fall in table order.
     */
    private int[] presentKeys;
    private int[] absentKeys;
    private Integer[] values;

    @Setup(Level.Trial)
    public void setUpKeys() {
        presentKeys = new int[KEYS];
        absentKeys = new int[KEYS];
        values = new Integer[KEYS];
        for (int i = 0; i < KEYS; i++) {
            presentKeys[i] = i * 7919;
            absentKeys[i] = i * 7919 + 1; // the step is odd and large, so these are never present keys
            values[i] = i;
        }
        populate();
    }

    @Setup(Level.Iteration)
    public void populateAgain() {
        if (Boolean.parseBoolean(rebuild)) {
            populate();
        }
    }

    private void populate() {
        map = IntMapArm.create(impl, 2 * KEYS); // pre-sized for twice the population: no resize while measuring
        for (int i = 0; i < KEYS; i++) {
            map.store().put(presentKeys[i], values[i]);
        }
    }

    @Benchmark
    public Integer getHit() {
        return map.lookup().apply(presentKeys[ThreadLocalRandom.current().nextInt(KEYS)]);
    }

    @Benchmark
    public Integer getMiss() {
        return map.lookup().apply(absentKeys[ThreadLocalRandom.current().nextInt(KEYS)]);
    }

    /**
     * Dependent shape: the value found (which is the index) is unboxed to compute the next key.
     */
    @Benchmark
    public Integer getHitDependent(ChainPosition chain) {
        final Integer found = map.lookup().apply(presentKeys[chain.index]);
        chain.index = (found + CHAIN_STEP) % KEYS;
        return found;
    }

    @Benchmark
    public Integer getMissDependent(ChainPosition chain) {
        final Integer found = map.lookup().apply(absentKeys[chain.index]);
        chain.index = (chain.index + (found == null ? CHAIN_STEP : CHAIN_STEP + 1)) % KEYS;
        return found;
    }

    @Benchmark
    public Integer putOverwrite() {
        final int index = ThreadLocalRandom.current().nextInt(KEYS);
        return map.store().put(presentKeys[index], values[index]);
    }

    /**
     * Inserts a key that is not in the map; the map is rebuilt before each iteration (a fixed batch of calls).
     */
    @Benchmark
    @Measurement(iterations = 5, batchSize = NEW_KEYS_PER_ITERATION)
    @Warmup(iterations = 3, batchSize = NEW_KEYS_PER_ITERATION)
    public Integer putNew(NewKeyPosition position) {
        final int index = position.next(KEYS);
        return map.store().put(absentKeys[index], values[index]);
    }
}
