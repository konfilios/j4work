package org.j4work.collections.benchmarks.jmh.map;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
import java.util.function.IntBinaryOperator;
import org.j4work.collections.chm.fastutil.FastutilInt2IntConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilInt2ObjectConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilObject2ObjectConcurrentHashMap;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * How much an operation on an existing key allocates when it is called through the fastutil adapter of each map
 * shape: {@link FastutilInt2IntConcurrentHashMap}, {@link FastutilInt2ObjectConcurrentHashMap} and
 * {@link FastutilObject2ObjectConcurrentHashMap}, in fastutil's own vocabulary. Run it with {@code -prof gc} and read
 * {@code gc.alloc.rate.norm} (bytes per operation): an operation that finds or updates an existing key in place should
 * allocate nothing, and the remove-then-put pairs should allocate exactly one node (the byte size of a node is read
 * from the measurement of the pair itself). The adapter is allowed to cost what its own translation of a stored null
 * costs and nothing else.
 *
 * <p>Each map holds 65,536 keys, pre-computed in an array, and each operation takes a random one of them. The value of
 * every key is the key itself (for the object maps one object per key, created once and never again), and every write
 * below writes the key back, so the invariant holds through the run. The functions are non-capturing constants: the
 * benchmark does not measure lambda allocation, and no key or value is boxed inside a benchmark method.
 *
 * <p>Every method is named after the shape ({@code intInt}, {@code intObject}, {@code objectObject}) and the
 * operation:
 * <ul>
 *   <li>{@code ...Get}: {@code get} on a present key;</li>
 *   <li>{@code ...PutOverwrite}: {@code put} on a present key;</li>
 *   <li>{@code ...PutIfAbsentPresent}: {@code putIfAbsent} on a present key, which changes nothing;</li>
 *   <li>{@code intIntMergeCurrent}: {@code mergeInt} with a function that answers the current value;</li>
 *   <li>{@code ...ComputeIfPresentCurrent}: {@code computeIfPresent} with a function that answers the current
 *       value;</li>
 *   <li>{@code ...RemoveThenPut}: {@code remove} and {@code put}, which allocates one node;</li>
 *   <li>{@code intIntAddTo}: {@code addTo} with a delta of zero.</li>
 * </ul>
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class FastutilMapAdapterAllocationBenchmark {

    private static final int KEYS = 65_536;
    private static final int ABSENT = -1;

    private static final IntBinaryOperator CURRENT_INT = (current, value) -> current;
    private static final BiFunction<Integer, Integer, Integer> CURRENT_OBJECT = (key, value) -> value;

    FastutilInt2IntConcurrentHashMap intInt;
    FastutilInt2ObjectConcurrentHashMap<Integer> intObject;
    FastutilObject2ObjectConcurrentHashMap<Integer, Integer> objectObject;
    int[] keys;
    Integer[] boxedKeys;

    @Setup
    public void setUp() {
        keys = new int[KEYS];
        boxedKeys = new Integer[KEYS];
        intInt = new FastutilInt2IntConcurrentHashMap(2 * KEYS);
        intObject = new FastutilInt2ObjectConcurrentHashMap<>(2 * KEYS);
        objectObject = new FastutilObject2ObjectConcurrentHashMap<>(2 * KEYS);
        for (int index = 0; index < KEYS; index++) {
            keys[index] = index * 7919;
            boxedKeys[index] = keys[index];
            intInt.put(keys[index], keys[index]);
            intObject.put(keys[index], boxedKeys[index]);
            objectObject.put(boxedKeys[index], boxedKeys[index]);
        }
    }

    private int randomIndex() {
        return ThreadLocalRandom.current().nextInt(KEYS);
    }

    // ---- int to int ----

    @Benchmark
    public int intIntGet() {
        return intInt.get(keys[randomIndex()]);
    }

    @Benchmark
    public int intIntPutOverwrite() {
        final int key = keys[randomIndex()];
        intInt.put(key, key);
        return key;
    }

    @Benchmark
    public int intIntPutIfAbsentPresent() {
        final int key = keys[randomIndex()];
        return intInt.putIfAbsent(key, key);
    }

    @Benchmark
    public int intIntMergeCurrent() {
        return intInt.mergeInt(keys[randomIndex()], ABSENT, CURRENT_INT);
    }

    @Benchmark
    public int intIntRemoveThenPut() {
        final int key = keys[randomIndex()];
        intInt.remove(key);
        intInt.put(key, key);
        return key;
    }

    @Benchmark
    public int intIntAddTo() {
        return intInt.addTo(keys[randomIndex()], 0);
    }

    // ---- int to object ----

    @Benchmark
    public Integer intObjectGet() {
        return intObject.get(keys[randomIndex()]);
    }

    @Benchmark
    public Integer intObjectPutOverwrite() {
        final int index = randomIndex();
        return intObject.put(keys[index], boxedKeys[index]);
    }

    @Benchmark
    public Integer intObjectPutIfAbsentPresent() {
        final int index = randomIndex();
        return intObject.putIfAbsent(keys[index], boxedKeys[index]);
    }

    @Benchmark
    public Integer intObjectComputeIfPresentCurrent() {
        return intObject.computeIfPresent(keys[randomIndex()], CURRENT_OBJECT);
    }

    @Benchmark
    public Integer intObjectRemoveThenPut() {
        final int index = randomIndex();
        final Integer removed = intObject.remove(keys[index]);
        final Integer previous = intObject.put(keys[index], boxedKeys[index]);
        return removed == null ? previous : removed;
    }

    // ---- object to object ----

    @Benchmark
    public Integer objectObjectGet() {
        return objectObject.get(boxedKeys[randomIndex()]);
    }

    @Benchmark
    public Integer objectObjectPutOverwrite() {
        final Integer key = boxedKeys[randomIndex()];
        return objectObject.put(key, key);
    }

    @Benchmark
    public Integer objectObjectPutIfAbsentPresent() {
        final Integer key = boxedKeys[randomIndex()];
        return objectObject.putIfAbsent(key, key);
    }

    @Benchmark
    public Integer objectObjectComputeIfPresentCurrent() {
        return objectObject.computeIfPresent(boxedKeys[randomIndex()], CURRENT_OBJECT);
    }

    @Benchmark
    public Integer objectObjectRemoveThenPut() {
        final Integer key = boxedKeys[randomIndex()];
        final Integer removed = objectObject.remove(key);
        final Integer previous = objectObject.put(key, key);
        return removed == null ? previous : removed;
    }
}
