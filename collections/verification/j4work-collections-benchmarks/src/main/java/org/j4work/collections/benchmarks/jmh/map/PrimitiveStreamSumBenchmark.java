package org.j4work.collections.benchmarks.jmh.map;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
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
 * What it costs to add up, on one thread, the elements of a set of {@code size} distinct ints through its sequential
 * stream: the key set of the JDK's {@code ConcurrentHashMap} of boxed integers, unboxed in a {@code mapToLong} stage
 * ({@code jdkBoxed}), against the enhanced int stream of the primitive set widened to {@code long}
 * ({@code primitive}). The sets are filled at set-up and not modified during the run; the keys are the multiples of
 * {@link #KEY_STEP}. The benchmark method returns the sum, so that the harness consumes it.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class PrimitiveStreamSumBenchmark {

    /**
     * Distance between two consecutive keys; odd, so that the keys are distinct even where the product wraps around
     * in an {@code int}.
     */
    static final int KEY_STEP = 7_919;

    private static final int JDK_BOXED = 0;
    private static final int PRIMITIVE = 1;

    @Param({"jdkBoxed", "primitive"})
    public String impl;

    @Param({"10000", "1000000"})
    public int size;

    int arm;
    Set<Integer> jdkSet;
    IntConcurrentHashSet primitiveSet;

    @Setup
    public void setUp() {
        arm = switch (impl) {
            case "jdkBoxed" -> JDK_BOXED;
            case "primitive" -> PRIMITIVE;
            default -> throw new IllegalArgumentException("impl is " + impl + ", expected jdkBoxed or primitive");
        };
        jdkSet = ConcurrentHashMap.newKeySet(size);
        primitiveSet = new IntConcurrentHashSet(size);
        for (int index = 0; index < size; index++) {
            final int key = index * KEY_STEP;
            jdkSet.add(key);
            primitiveSet.add(key);
        }
    }

    @Benchmark
    public long streamSum() {
        if (arm == JDK_BOXED) {
            return jdkSet.stream().mapToLong(Integer::longValue).sum();
        }
        return primitiveSet.stream().asLongStream().sum();
    }
}
