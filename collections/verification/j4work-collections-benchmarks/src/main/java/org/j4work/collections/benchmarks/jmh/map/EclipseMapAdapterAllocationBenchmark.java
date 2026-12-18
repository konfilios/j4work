package org.j4work.collections.benchmarks.jmh.map;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.eclipse.collections.api.block.function.primitive.IntToIntFunction;
import org.j4work.collections.chm.eclipse.generic.map.EclipseObjectObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntIntConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntObjectConcurrentHashMap;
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
 * How much an operation on an existing key allocates when it is called through the Eclipse Collections adapter of each
 * map shape: {@link EclipseIntIntConcurrentHashMap}, {@link EclipseIntObjectConcurrentHashMap} and
 * {@link EclipseObjectObjectConcurrentHashMap}, in Eclipse's own vocabulary. Run it with {@code -prof gc} and read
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
 *   <li>{@code ...Get}: the lookup with a default, {@code getIfAbsent}, on a present key;</li>
 *   <li>{@code ...PutOverwrite}: {@code put} on a present key;</li>
 *   <li>{@code ...GetIfAbsentPutPresent}: {@code getIfAbsentPut} on a present key, which changes nothing;</li>
 *   <li>{@code ...UpdateValue}: {@code updateValue} with a function that answers the current value;</li>
 *   <li>{@code ...RemoveThenPut}: {@code removeKey} and {@code put}, which allocates one node;</li>
 *   <li>{@code intIntAddToValue}: {@code addToValue} with a delta of zero.</li>
 * </ul>
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class EclipseMapAdapterAllocationBenchmark {

    private static final int KEYS = 65_536;
    private static final int ABSENT = -1;

    /**
     * The value that a default or a factory answers for an absent key; never reached, because every key is present.
     */
    private static final Integer NO_VALUE = ABSENT;

    private static final IntToIntFunction CURRENT_INT = value -> value;
    private static final Function0<Integer> NO_VALUE_FACTORY = () -> NO_VALUE;
    private static final Function<Integer, Integer> CURRENT_OBJECT = value -> value;

    EclipseIntIntConcurrentHashMap intInt;
    EclipseIntObjectConcurrentHashMap<Integer> intObject;
    EclipseObjectObjectConcurrentHashMap<Integer, Integer> objectObject;
    int[] keys;
    Integer[] boxedKeys;

    @Setup
    public void setUp() {
        keys = new int[KEYS];
        boxedKeys = new Integer[KEYS];
        intInt = new EclipseIntIntConcurrentHashMap(2 * KEYS);
        intObject = new EclipseIntObjectConcurrentHashMap<>(2 * KEYS);
        objectObject = new EclipseObjectObjectConcurrentHashMap<>(2 * KEYS);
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
        return intInt.getIfAbsent(keys[randomIndex()], ABSENT);
    }

    @Benchmark
    public int intIntPutOverwrite() {
        final int key = keys[randomIndex()];
        intInt.put(key, key);
        return key;
    }

    @Benchmark
    public int intIntGetIfAbsentPutPresent() {
        final int key = keys[randomIndex()];
        return intInt.getIfAbsentPut(key, key);
    }

    @Benchmark
    public int intIntUpdateValue() {
        return intInt.updateValue(keys[randomIndex()], ABSENT, CURRENT_INT);
    }

    @Benchmark
    public int intIntRemoveThenPut() {
        final int key = keys[randomIndex()];
        intInt.removeKey(key);
        intInt.put(key, key);
        return key;
    }

    @Benchmark
    public int intIntAddToValue() {
        return intInt.addToValue(keys[randomIndex()], 0);
    }

    // ---- int to object ----

    @Benchmark
    public Integer intObjectGet() {
        return intObject.getIfAbsent(keys[randomIndex()], NO_VALUE_FACTORY);
    }

    @Benchmark
    public Integer intObjectPutOverwrite() {
        final int index = randomIndex();
        return intObject.put(keys[index], boxedKeys[index]);
    }

    @Benchmark
    public Integer intObjectGetIfAbsentPutPresent() {
        final int index = randomIndex();
        return intObject.getIfAbsentPut(keys[index], boxedKeys[index]);
    }

    @Benchmark
    public Integer intObjectUpdateValue() {
        return intObject.updateValue(keys[randomIndex()], NO_VALUE_FACTORY, CURRENT_OBJECT);
    }

    @Benchmark
    public Integer intObjectRemoveThenPut() {
        final int index = randomIndex();
        final Integer removed = intObject.removeKey(keys[index]);
        final Integer previous = intObject.put(keys[index], boxedKeys[index]);
        return removed == null ? previous : removed;
    }

    // ---- object to object ----

    @Benchmark
    public Integer objectObjectGet() {
        return objectObject.getIfAbsent(boxedKeys[randomIndex()], NO_VALUE_FACTORY);
    }

    @Benchmark
    public Integer objectObjectPutOverwrite() {
        final Integer key = boxedKeys[randomIndex()];
        return objectObject.put(key, key);
    }

    @Benchmark
    public Integer objectObjectGetIfAbsentPutPresent() {
        final Integer key = boxedKeys[randomIndex()];
        return objectObject.getIfAbsentPut(key, key);
    }

    @Benchmark
    public Integer objectObjectUpdateValue() {
        return objectObject.updateValue(boxedKeys[randomIndex()], NO_VALUE_FACTORY, CURRENT_OBJECT);
    }

    @Benchmark
    public Integer objectObjectRemoveThenPut() {
        final Integer key = boxedKeys[randomIndex()];
        final Integer removed = objectObject.removeKey(key);
        final Integer previous = objectObject.put(key, key);
        return removed == null ? previous : removed;
    }
}
