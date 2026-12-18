package org.j4work.collections.benchmarks.jmh.map;

import org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap;
import org.j4work.collections.benchmarks.subject.ClearedPolicies;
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
 * The cost side of shrink on clear: a table that is reused as a buffer, filled and cleared in a loop. One cycle fills
 * {@code n} distinct keys into the map and clears it. With the default policy the table keeps the length it grew to and
 * every later cycle fills a table that already fits; with shrink on clear the clear returns the table to its initial
 * length and every cycle pays each doubling again. Single-threaded.
 *
 * <p>The numbers belong to a quiet host and are not kept in any page of this repository.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class ClearRefillBenchmark {

    @Param({"16", "1024", "65536", "1048576"})
    public int n;

    @Param({"default", "shrink-on-clear"})
    public String policy;

    @Param({"j4work ObjectObjectConcurrentHashMap"})
    public String implementation;

    private ObjectObjectConcurrentHashMap<Integer, Integer> map;
    /**
     * Boxed once, so the benchmark measures the map and not autoboxing.
     */
    private Integer[] keys;

    @Setup
    public void setUp() {
        keys = new Integer[n];
        for (int index = 0; index < n; index++) {
            keys[index] = index;
        }
        map = new ObjectObjectConcurrentHashMap<>(ClearedPolicies.of(policy));
    }

    /**
     * One cycle: fill {@code n} distinct keys, then clear.
     */
    @Benchmark
    public int fillAndClear() {
        for (Integer key : keys) {
            map.put(key, key);
        }
        final int size = map.size();
        map.clear();
        return size;
    }
}
