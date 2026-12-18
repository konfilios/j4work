package org.j4work.collections.benchmarks.jmh.map;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.function.IntObjectToObjectFunction;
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
 * How much an operation on an existing key of the {@link IntObjectConcurrentHashMap} allocates. Run it with
 * {@code -prof gc} and read {@code gc.alloc.rate.norm} (bytes per operation): an operation that updates an existing
 * key in place should allocate nothing, and the remove-then-put pair should allocate exactly one node (the byte size
 * of a node is read from the measurement of the pair itself).
 *
 * <p>The map holds 65,536 keys, pre-computed in an array, and each operation takes a random one of them. The value of
 * every key is one object that is created once, in the array {@code values} at the index of its key and never again,
 * and every write below writes that object back, so the invariant "the value of a key is the object of its key" holds
 * through the run. The functions are non-capturing constants: the benchmark does not measure lambda allocation, and
 * no value is boxed inside a benchmark method.
 *
 * <ul>
 *   <li>{@code get}: a lookup of a present key;</li>
 *   <li>{@code putOverwrite}: a put on a present key, which answers the previous value;</li>
 *   <li>{@code putIfAbsentPresent}: on a present key, which changes nothing;</li>
 *   <li>{@code replace}: an overwrite that answers the previous value;</li>
 *   <li>{@code removeThenPut}: removes a present key and puts it back, which allocates one node;</li>
 *   <li>{@code computeIfAbsent} on a present key, which does not call the function; {@code computeIfPresent},
 *       {@code compute} and {@code merge}, whose functions answer the object that the key already holds.</li>
 * </ul>
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class IntObjectMapAllocationBenchmark {

    private static final int KEYS = 65_536;

    /**
     * The value that a function would create for an absent key; never reached, because every key is present.
     */
    private static final Integer NO_VALUE = -1;

    private static final IntFunction<Integer> CREATE_NOTHING = key -> NO_VALUE;
    private static final IntObjectToObjectFunction<Integer, Integer> CURRENT_VALUE = (key, value) -> value;
    private static final BiFunction<Integer, Integer, Integer> GIVEN_VALUE = (current, given) -> given;

    IntObjectConcurrentHashMap<Integer> map;
    int[] keys;
    Integer[] values;

    @Setup
    public void setUp() {
        keys = new int[KEYS];
        values = new Integer[KEYS];
        map = new IntObjectConcurrentHashMap<>(2 * KEYS);
        for (int index = 0; index < KEYS; index++) {
            keys[index] = index * 7919;
            values[index] = keys[index];
            map.put(keys[index], values[index]);
        }
    }

    private int randomIndex() {
        return ThreadLocalRandom.current().nextInt(KEYS);
    }

    @Benchmark
    public Integer get() {
        return map.get(keys[randomIndex()]);
    }

    @Benchmark
    public Integer putOverwrite() {
        final int index = randomIndex();
        return map.put(keys[index], values[index]);
    }

    @Benchmark
    public Integer putIfAbsentPresent() {
        final int index = randomIndex();
        return map.putIfAbsent(keys[index], values[index]);
    }

    @Benchmark
    public Integer replace() {
        final int index = randomIndex();
        return map.replace(keys[index], values[index]);
    }

    @Benchmark
    public Integer removeThenPut() {
        final int index = randomIndex();
        final Integer removed = map.remove(keys[index]);
        final Integer previous = map.put(keys[index], values[index]);
        return removed == null ? previous : removed;
    }

    @Benchmark
    public Integer computeIfAbsent() {
        return map.computeIfAbsent(keys[randomIndex()], CREATE_NOTHING);
    }

    @Benchmark
    public Integer computeIfPresent() {
        return map.computeIfPresent(keys[randomIndex()], CURRENT_VALUE);
    }

    @Benchmark
    public Integer compute() {
        return map.compute(keys[randomIndex()], CURRENT_VALUE);
    }

    @Benchmark
    public Integer merge() {
        final int index = randomIndex();
        return map.merge(keys[index], values[index], GIVEN_VALUE);
    }
}
