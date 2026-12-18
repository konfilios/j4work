package org.j4work.collections.benchmarks.jmh.map;

import java.util.concurrent.TimeUnit;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.primitive.map.ConcurrentIntObjectMap;
import org.j4work.collections.primitive.set.ConcurrentIntSet;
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
 * What a call costs when the variable is declared as the interface ({@link ConcurrentIntObjectMap},
 * {@link ConcurrentIntSet}) instead of the class ({@link IntObjectConcurrentHashMap}, {@link IntConcurrentHashSet}).
 * Both arms call the same instances; each benchmark method is {@code if (viaInterface) { return interfaceX.op(key); }
 * return classX.op(key);}, so the only difference between the arms is the static type of the receiver, and nothing
 * stands between the method and the call. Only one implementation of each interface is loaded, so the call sites see
 * one receiver class: a call site that sees several implementations is not measured here.
 *
 * <p>The population is small enough to stay in the cache, so that the call is as large a share of the operation as it
 * gets. Every operation finds its key present and leaves the size unchanged. Thread counts are applied by the runner.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class InterfaceCallBenchmark {

    /**
     * The number of keys: small enough to stay in the cache, so that the call is as large a share of the operation as
     * it gets.
     */
    static final int KEYS = 10_000;

    /**
     * Distance between two consecutive keys; odd, so that the keys are not consecutive.
     */
    static final int KEY_STEP = 7_919;

    @Param({"class", "interface"})
    public String impl;

    IntObjectConcurrentHashMap<Integer> classMap;
    ConcurrentIntObjectMap<Integer> interfaceMap;
    IntConcurrentHashSet classSet;
    ConcurrentIntSet interfaceSet;
    boolean viaInterface;

    /**
     * The keys, the multiples of {@link #KEY_STEP}; the key of index {@code i} is {@code i * KEY_STEP}.
     */
    int[] keys;
    /**
     * Boxed once, so the benchmark measures the map and not autoboxing; the value of the key of index {@code i} is
     * {@code i}.
     */
    Integer[] values;

    @Setup
    public void setUp() {
        keys = new int[KEYS];
        values = new Integer[KEYS];
        classMap = new IntObjectConcurrentHashMap<>(KEYS);
        classSet = new IntConcurrentHashSet(KEYS);
        for (int index = 0; index < KEYS; index++) {
            keys[index] = index * KEY_STEP;
            values[index] = index;
            classMap.put(keys[index], values[index]);
            classSet.add(keys[index]);
        }
        interfaceMap = classMap;
        interfaceSet = classSet;
        viaInterface = switch (impl) {
            case "class" -> false;
            case "interface" -> true;
            default -> throw new IllegalArgumentException("impl is " + impl + ", expected class or interface");
        };
    }

    @Benchmark
    public Integer mapGet(KeyCursor cursor) {
        final int key = keys[cursor.next()];
        if (viaInterface) {
            return interfaceMap.get(key);
        }
        return classMap.get(key);
    }

    @Benchmark
    public Integer mapPut(KeyCursor cursor) {
        final int index = cursor.next();
        if (viaInterface) {
            return interfaceMap.put(keys[index], values[index]);
        }
        return classMap.put(keys[index], values[index]);
    }

    @Benchmark
    public boolean setContains(KeyCursor cursor) {
        final int key = keys[cursor.next()];
        if (viaInterface) {
            return interfaceSet.contains(key);
        }
        return classSet.contains(key);
    }
}
