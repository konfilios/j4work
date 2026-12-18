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
 * The gain side of shrink on clear: iterating a map that was filled to {@code n} keys and cleared. With the default
 * policy the traversal walks the table the map grew to; with shrink on clear it walks the initial table.
 * Single-threaded.
 *
 * <p>The numbers belong to a quiet host and are not kept in any page of this repository.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class ClearedIterationBenchmark {

    @Param({"16", "1024", "65536", "1048576"})
    public int n;

    @Param({"default", "shrink-on-clear"})
    public String policy;

    @Param({"j4work ObjectObjectConcurrentHashMap"})
    public String implementation;

    private ObjectObjectConcurrentHashMap<Integer, Integer> map;

    @Setup
    public void setUp() {
        map = new ObjectObjectConcurrentHashMap<>(ClearedPolicies.of(policy));
        for (int key = 0; key < n; key++) {
            map.put(key, key);
        }
        map.clear();
    }

    /**
     * Walks the emptied map: no mapping is found, and the time is the walk over its table.
     */
    @Benchmark
    public int iterateCleared() {
        int found = 0;
        for (Integer ignored : map.keySet()) {
            found++;
        }
        return found;
    }
}
