package org.j4work.collections.benchmarks.jmh.map;

import static org.j4work.collections.benchmarks.jmh.ChainPosition.KEYS;

import org.j4work.collections.benchmarks.jmh.ChainPosition;
import org.j4work.collections.benchmarks.subject.ChmArms;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ThreadLocalRandom;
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
 * Per-operation cost of the extracted and j4work {@code ConcurrentHashMap} against the JDK's, over a
 * 1M-key pre-populated map. The three arms differ only in the class constructed in
 * {@link #setUp()}; every other line is shared.
 *
 * <p>Thread counts (1, 4, 8) are applied by the {@code parity-chm} command of the {@code paired} tool, which runs
 * the whole benchmark once per count and writes one combined JSON file.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class ChmBenchmark {

    /**
     * Distance between two consecutive keys of a dependent chain; odd and large, so the chain wanders over the table.
     */
    private static final int CHAIN_STEP = 40_503;

    @Param({"jdk", "extracted", "j4work"})
    public String impl;

    private ConcurrentMap<Integer, Integer> map;
    /**
     * Boxed once, so the benchmarks measure the map and not autoboxing.
     */
    private Integer[] presentKeys;
    private Integer[] absentKeys;

    @Setup
    public void setUp() {
        presentKeys = new Integer[KEYS];
        absentKeys = new Integer[KEYS];
        for (int i = 0; i < KEYS; i++) {
            presentKeys[i] = i;
            absentKeys[i] = KEYS + i;
        }
        // Pre-sized for twice the population, so put-new never triggers a resize.
        map = createMap(2 * KEYS);
        for (Integer key : presentKeys) {
            map.put(key, key);
        }
    }

    /**
     * Creates the map of the arm that {@link #impl} names. A benchmark that runs another set of arms overrides it.
     */
    protected ConcurrentMap<Integer, Integer> createMap(int initialCapacity) {
        return ChmArms.create(impl, initialCapacity);
    }

    private Integer presentKey() {
        return presentKeys[ThreadLocalRandom.current().nextInt(KEYS)];
    }

    private Integer absentKey() {
        return absentKeys[ThreadLocalRandom.current().nextInt(KEYS)];
    }

    // Lookups (and the 90% lookup mix) are measured in two loop shapes. "Tight" (getHit, getMiss, computeIfAbsentHit):
    // a random index with a constant bound, so consecutive lookups are independent and the CPU overlaps their cache
    // misses; the time is then limited by how many lookups fit in the out-of-order window, which a few extra
    // instructions per lookup change. "Dependent" (the ...Dependent operations): the next key is computed from the
    // previous result, so the time is the latency of one lookup; this is the shape the parity expectation judges.

    @Benchmark
    public Integer getHit() {
        return map.get(presentKey());
    }

    @Benchmark
    public Integer getMiss() {
        return map.get(absentKey());
    }

    /**
     * Dependent shape: the value found (which equals the key) is unboxed to compute the next key, a data dependence.
     */
    @Benchmark
    public Integer getHitDependent(ChainPosition chain) {
        final Integer found = map.get(presentKeys[chain.index]);
        chain.index = (found + CHAIN_STEP) % KEYS;
        return found;
    }

    /**
     * Dependent shape for a miss: the result is always null, so the next key can depend on it only through the
     * null test (a control dependence the CPU may speculate through); it still replaces the independent random index.
     */
    @Benchmark
    public Integer getMissDependent(ChainPosition chain) {
        final Integer found = map.get(absentKeys[chain.index]);
        chain.index = (chain.index + (found == null ? CHAIN_STEP : CHAIN_STEP + 1)) % KEYS;
        return found;
    }

    @Benchmark
    public Integer computeIfAbsentHitDependent(ChainPosition chain) {
        final Integer found = map.computeIfAbsent(presentKeys[chain.index], k -> k);
        chain.index = (found + CHAIN_STEP) % KEYS;
        return found;
    }

    @Benchmark
    public Integer putExisting() {
        Integer key = presentKey();
        return map.put(key, key);
    }

    /**
     * Inserts a key that is not in the map, then removes it again so the map keeps its size;
     * one iteration is therefore one insert-of-a-new-key plus one remove.
     */
    @Benchmark
    public Integer putNew() {
        Integer key = absentKey();
        map.put(key, key);
        return map.remove(key);
    }

    @Benchmark
    public Integer computeIfAbsentHit() {
        return map.computeIfAbsent(presentKey(), k -> k);
    }

    /**
     * 90% get-hit, 10% put-existing.
     */
    @Benchmark
    public Integer mixed90To10() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Integer key = presentKeys[random.nextInt(KEYS)];
        if (random.nextInt(10) == 0) {
            return map.put(key, key);
        }
        return map.get(key);
    }

    /**
     * Dependent shape of {@link #mixed90To10}: 90% get-hit, 10% put-existing, and the value returned by either (the
     * previous value for a put, which equals the key) is unboxed to compute the next key, a data dependence.
     */
    @Benchmark
    public Integer mixed90To10Dependent(ChainPosition chain) {
        final Integer key = presentKeys[chain.index];
        final Integer result = ThreadLocalRandom.current().nextInt(10) == 0 ? map.put(key, key) : map.get(key);
        chain.index = (result + CHAIN_STEP) % KEYS;
        return result;
    }
}
