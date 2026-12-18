package org.j4work.collections.benchmarks.jmh.map;

import org.j4work.collections.benchmarks.subject.ChmArms;
import java.util.HashSet;
import java.util.Set;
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
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jol.vm.VM;

/**
 * Diagnostic variant of {@link ChmBenchmark}'s lookups: the same two operations over a map whose
 * population is a parameter, so that the table can be made to fit in a cache, and a setup that reports where the
 * benchmark's boxed keys ended up in the heap (a garbage collection during setup moves them, in an order that depends
 * on the object graph). Only the lookups are here; the arms are chosen with the {@code impl} parameter exactly as in
 * {@link ChmBenchmark}.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class ChmLookupDiagBenchmark {

    private static final int CACHE_LINE_BYTES = 64;

    @Param({"jdk", "extracted", "j4work"})
    public String impl;

    @Param({"1000000"})
    public int keys;

    private static final int CONSTANT_KEYS = 1_000_000;
    private static final int INDEX_COUNT = 1 << 16;
    private static final int INDEX_MASK = INDEX_COUNT - 1;
    private static final int DEPENDENT_STEP = 40_503;

    private ConcurrentMap<Integer, Integer> map;
    private int[] indexes;
    private int position;
    private int chainIndex;
    private Integer[] presentKeys;
    private Integer[] absentKeys;

    @Setup
    public void setUp() {
        presentKeys = new Integer[keys];
        absentKeys = new Integer[keys];
        for (int i = 0; i < keys; i++) {
            presentKeys[i] = i;
            absentKeys[i] = keys + i;
        }
        indexes = new int[INDEX_COUNT];
        for (int i = 0; i < INDEX_COUNT; i++) {
            indexes[i] = ThreadLocalRandom.current().nextInt(keys);
        }
        map = createMap(2 * keys);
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

    /**
     * Prints how many 64-byte lines the absent keys and the present keys occupy. It runs after the measurement: reading
     * the addresses allocates, and an allocation during setup would trigger the collection that moves the keys, so the
     * probe must not change the layout it reports.
     */
    @TearDown
    public void reportKeyLayout() {
        try {
            System.out.println("[layout] impl=" + impl + " keys=" + keys
                    + " absentKeyLines=" + lines(absentKeys) + " presentKeyLines=" + lines(presentKeys)
                    + " idealAbsentLines=" + (keys * 16L + CACHE_LINE_BYTES - 1) / CACHE_LINE_BYTES);
        } catch (RuntimeException | LinkageError e) {
            System.out.println("[layout] unavailable: " + e);
        }
    }

    private static long lines(Integer[] boxes) {
        Set<Long> lines = new HashSet<>();
        for (Integer box : boxes) {
            lines.add(VM.current().addressOf(box) / CACHE_LINE_BYTES);
        }
        return lines.size();
    }

    @Benchmark
    public Integer getHit() {
        return map.get(presentKeys[ThreadLocalRandom.current().nextInt(keys)]);
    }

    /**
     * E6: the bound of the random index is a compile-time constant, as in {@link ChmBenchmark}.
     */
    @Benchmark
    public Integer getMissConstantBound() {
        return map.get(absentKeys[ThreadLocalRandom.current().nextInt(CONSTANT_KEYS)]);
    }

    /**
     * E6: the index comes from a precomputed array, so the random generator is out of the loop.
     */
    @Benchmark
    public Integer getMissPrecomputedIndex() {
        position = (position + 1) & INDEX_MASK;
        return map.get(absentKeys[indexes[position]]);
    }

    /**
     * E6: the next index depends on the result of the previous lookup, so no two lookups can overlap in the CPU's
     * out-of-order window (it removes memory-level parallelism).
     */
    @Benchmark
    public Integer getMissDependentChain() {
        final Integer found = map.get(absentKeys[chainIndex]);
        chainIndex = (chainIndex + (found == null ? DEPENDENT_STEP : DEPENDENT_STEP + 1)) % keys;
        return found;
    }

    @Benchmark
    public Integer getMiss() {
        return map.get(absentKeys[ThreadLocalRandom.current().nextInt(keys)]);
    }
}
