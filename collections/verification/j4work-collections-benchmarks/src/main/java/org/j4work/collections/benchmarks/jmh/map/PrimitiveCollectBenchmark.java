package org.j4work.collections.benchmarks.jmh.map;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.j4work.collections.chm.primitive.PrimitiveCollectors;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.primitive.stream.EnhancedIntStream;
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
 * What it costs to collect {@code size} distinct int keys into a concurrent map of key to the same key as a
 * {@code long}, in four ways: the JDK's {@code Collectors.toConcurrentMap} on a parallel stream of boxed integers
 * ({@code jdkToConcurrentMap}); the collector of the primitive collections on the same boxed parallel stream
 * ({@code objectCollector}); the same collector on a parallel enhanced int stream of an {@code int[]}
 * ({@code primitiveCollector}); and a loop of {@code put} on one thread into a pre-sized map ({@code putLoop}). The
 * three collector arms run their parallel stream on the common fork-join pool themselves, so the benchmark is meant
 * for one benchmark thread. The two source arrays are filled at set-up and not modified during the run; the keys are
 * the multiples of {@link #KEY_STEP}. Each benchmark method returns its map, so that the harness consumes it.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class PrimitiveCollectBenchmark {

    /**
     * Distance between two consecutive keys; odd, so that the keys are distinct even where the product wraps around
     * in an {@code int}.
     */
    static final int KEY_STEP = 7_919;

    private static final int JDK_TO_CONCURRENT_MAP = 0;
    private static final int OBJECT_COLLECTOR = 1;
    private static final int PRIMITIVE_COLLECTOR = 2;
    private static final int PUT_LOOP = 3;

    @Param({"jdkToConcurrentMap", "objectCollector", "primitiveCollector", "putLoop"})
    public String impl;

    @Param({"10000", "1000000"})
    public int size;

    int arm;
    int[] keys;
    Integer[] boxedKeys;

    @Setup
    public void setUp() {
        arm = switch (impl) {
            case "jdkToConcurrentMap" -> JDK_TO_CONCURRENT_MAP;
            case "objectCollector" -> OBJECT_COLLECTOR;
            case "primitiveCollector" -> PRIMITIVE_COLLECTOR;
            case "putLoop" -> PUT_LOOP;
            default -> throw new IllegalArgumentException("impl is " + impl
                    + ", expected jdkToConcurrentMap, objectCollector, primitiveCollector or putLoop");
        };
        keys = new int[size];
        boxedKeys = new Integer[size];
        for (int index = 0; index < size; index++) {
            keys[index] = index * KEY_STEP;
            boxedKeys[index] = keys[index];
        }
    }

    @Benchmark
    public Object collectMap() {
        if (arm == JDK_TO_CONCURRENT_MAP) {
            return Arrays.stream(boxedKeys).parallel()
                    .collect(Collectors.toConcurrentMap(key -> key, key -> (long) key));
        }
        if (arm == OBJECT_COLLECTOR) {
            return Arrays.stream(boxedKeys).parallel()
                    .collect(PrimitiveCollectors.toIntLongMap(Integer::intValue, Integer::longValue));
        }
        if (arm == PRIMITIVE_COLLECTOR) {
            return EnhancedIntStream.of(Arrays.stream(keys).parallel())
                    .collect(PrimitiveCollectors.toIntLongMap(key -> key));
        }
        final IntLongConcurrentHashMap map = new IntLongConcurrentHashMap(size);
        for (final int key : keys) {
            map.put(key, key);
        }
        return map;
    }
}
