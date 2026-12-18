package org.j4work.collections.benchmarks.jmh.map;

import static org.j4work.collections.benchmarks.jmh.ChainPosition.KEYS;

import org.j4work.collections.benchmarks.jmh.ChainPosition;
import org.j4work.collections.benchmarks.subject.PrimitiveMapArm;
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
 * Per-operation cost of the primitive-valued maps (see {@link PrimitiveMapArm}) over a 1M-entry pre-populated map, in
 * the shapes of {@link IntMapBenchmark}: independent random indexes for the plain operations, and the dependent shape
 * (the value found is the index that computes the next key) for the lookups. The keys are the key scheme of that
 * suite: present keys are {@code i * 7919} for {@code i} below one million, absent keys are the present keys plus one
 * (the step is odd and large, so they are never present); the value stored under a key is its index. Each arm is run in
 * its own fork, one arm per JVM.
 *
 * <p>{@link #putNew} inserts keys that are not in the map into a map that is rebuilt before every iteration, so the map
 * stays at its measured size; its iterations are batches of a fixed number of calls, not of a fixed time.
 * {@link #addAndGet} is the counter: add one to the value of a present key.
 *
 * <p>The cells {@link #removeThenPut}, {@link #replace}, {@link #replaceIfEqual}, {@link #compute} and {@link #merge}
 * run at steady state on present keys: the map never changes size and every key keeps a value. An arm whose library has
 * no such operation (see {@link PrimitiveMapArm}) does not run the cell. {@link #removeThenPut} and
 * {@link #replaceIfEqual} take their keys from a {@link SliceWalk}, so that threads never remove or change each
 * other's keys; the other three take a random present key like {@link #putOverwrite}.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class PrimitiveMapBenchmark {

    static final int NEW_KEYS_PER_ITERATION = IntMapBenchmark.NEW_KEYS_PER_ITERATION;
    private static final int CHAIN_STEP = 40_503;

    @Param({"jdk", "j4work", "fastutil", "eclipse", "jdkLong", "j4workLong", "jctoolsLong"})
    public String impl;

    /**
     * Whether the map is rebuilt before every iteration; {@code putNew} sets it, so that it inserts at one size.
     */
    @Param("false")
    public String rebuild;

    private PrimitiveMapArm map;
    private int[] presentKeys;
    private int[] absentKeys;

    @Setup(Level.Trial)
    public void setUpKeys() {
        presentKeys = new int[KEYS];
        absentKeys = new int[KEYS];
        for (int i = 0; i < KEYS; i++) {
            presentKeys[i] = i * 7919;
            absentKeys[i] = i * 7919 + 1;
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
        map = PrimitiveMapArm.create(impl, 2 * KEYS); // pre-sized for twice the population: no resize while measuring
        for (int i = 0; i < KEYS; i++) {
            if (map.store().applyAsLong(presentKeys[i], i) != PrimitiveMapArm.ABSENT) {
                throw new IllegalStateException("duplicate key " + presentKeys[i]);
            }
        }
    }

    @Benchmark
    public long getHit() {
        return map.lookup().applyAsLong(presentKeys[ThreadLocalRandom.current().nextInt(KEYS)]);
    }

    @Benchmark
    public long getMiss() {
        return map.lookup().applyAsLong(absentKeys[ThreadLocalRandom.current().nextInt(KEYS)]);
    }

    /**
     * Dependent shape: the value found (which is the index) computes the next key.
     */
    @Benchmark
    public long getHitDependent(ChainPosition chain) {
        final long found = map.lookup().applyAsLong(presentKeys[chain.index]);
        chain.index = (int) ((found + CHAIN_STEP) % KEYS);
        return found;
    }

    @Benchmark
    public long getMissDependent(ChainPosition chain) {
        final long found = map.lookup().applyAsLong(absentKeys[chain.index]);
        chain.index = (chain.index + (found == PrimitiveMapArm.ABSENT ? CHAIN_STEP : CHAIN_STEP + 1)) % KEYS;
        return found;
    }

    @Benchmark
    public long putOverwrite() {
        final int index = ThreadLocalRandom.current().nextInt(KEYS);
        return map.store().applyAsLong(presentKeys[index], index);
    }

    /**
     * Inserts a key that is not in the map; the map is rebuilt before each iteration (a fixed batch of calls).
     */
    @Benchmark
    @Measurement(iterations = 5, batchSize = NEW_KEYS_PER_ITERATION)
    @Warmup(iterations = 3, batchSize = NEW_KEYS_PER_ITERATION)
    public long putNew(NewKeyPosition position) {
        final int index = position.next(KEYS);
        return map.store().applyAsLong(absentKeys[index], index);
    }

    /**
     * The counter: adds one to the value of a present key and returns the new value.
     */
    @Benchmark
    public long addAndGet() {
        return map.increment().applyAsLong(presentKeys[ThreadLocalRandom.current().nextInt(KEYS)]);
    }

    /**
     * Removes a present key of this thread's slice and puts the same key and value back; returns the removed value.
     */
    @Benchmark
    public long removeThenPut(SliceWalk walk) {
        walk.advance();
        final int index = walk.index();
        return walk.removed(index, map.removeThenPut().applyAsLong(presentKeys[index], index));
    }

    /**
     * Replaces the value of a present key, unconditionally, by the value it holds; returns the previous value.
     */
    @Benchmark
    public long replace() {
        final int index = ThreadLocalRandom.current().nextInt(KEYS);
        return map.replace().applyAsLong(presentKeys[index], index);
    }

    /**
     * Replaces, conditionally, the value of a key of this thread's slice: {@code i} by {@code i + 1} on an even lap and
     * {@code i + 1} by {@code i} on an odd one (see {@link SliceWalk}), so the expected value is always the current one
     * and the replacement always succeeds; returns whether it did.
     */
    @Benchmark
    public boolean replaceIfEqual(SliceWalk walk) {
        walk.advance();
        final int index = walk.index();
        final int lap = walk.lap();
        return walk.replaced(map.replaceIfEqual().replace(presentKeys[index], index + lap, index + 1 - lap));
    }

    /**
     * Computes a new value (the old value plus one) for a present key; returns it.
     */
    @Benchmark
    public long compute() {
        return map.compute().applyAsLong(presentKeys[ThreadLocalRandom.current().nextInt(KEYS)]);
    }

    /**
     * Merges the value 1 into a present key with the sum; returns the new value.
     */
    @Benchmark
    public long merge() {
        return map.merge().applyAsLong(presentKeys[ThreadLocalRandom.current().nextInt(KEYS)]);
    }
}
