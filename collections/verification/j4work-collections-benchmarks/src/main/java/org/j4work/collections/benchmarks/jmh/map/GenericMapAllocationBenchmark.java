package org.j4work.collections.benchmarks.jmh.map;

import org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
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
 * How much a write on the generic {@link ObjectObjectConcurrentHashMap} allocates, through the {@link ConcurrentMap}
 * interface and nothing else of this library's API, so that the same source compiles and runs against any build of the
 * class. Run it with {@code -prof gc} and read {@code gc.alloc.rate.norm} (bytes per operation): a write that updates
 * an existing key in place allocates what the implementation allocates for it beyond the node, and the pairs that
 * remove and insert allocate one node more. The benchmark makes no claim on what the number should be; two builds are
 * compared with it.
 *
 * <p>The map holds 65,536 keys, boxed once, and each operation takes a random one of them. The value of every key is
 * the key itself, and every write below writes the key back (the functions return their argument), so the invariant
 * holds through the run and a conditional write that names the current value as expected always matches. The
 * functions are non-capturing constants: the benchmark does not measure lambda allocation.
 *
 * <ul>
 *   <li>{@code put}: an overwrite of a present key; {@code putNew}: a put of an absent key and its removal, which
 *       allocates one node;</li>
 *   <li>{@code putIfAbsent} on a present key, which changes nothing;</li>
 *   <li>{@code replace}; the three-argument {@code replaceIfEqual} on a matching and {@code replaceIfEqualMismatch}
 *       on a different expected value;</li>
 *   <li>{@code removeThenPut}; {@code removeIfEqualThenPut}, the two-argument remove on a matching value followed by
 *       a put;</li>
 *   <li>{@code computeIfAbsent} on a present key, {@code computeIfPresent}, {@code compute}, {@code merge}.</li>
 * </ul>
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class GenericMapAllocationBenchmark {

    private static final int KEYS = 65_536;

    private ConcurrentMap<Integer, Integer> map;
    private Integer[] present;
    private Integer[] absent;

    @Setup
    public void setUp() {
        present = new Integer[KEYS];
        absent = new Integer[KEYS];
        map = new ObjectObjectConcurrentHashMap<>(2 * KEYS);
        for (int i = 0; i < KEYS; i++) {
            present[i] = i * 7919;
            absent[i] = -(i + 1);
            map.put(present[i], present[i]);
        }
    }

    private Integer presentKey() {
        return present[ThreadLocalRandom.current().nextInt(KEYS)];
    }

    private Integer absentKey() {
        return absent[ThreadLocalRandom.current().nextInt(KEYS)];
    }

    @Benchmark
    public Integer put() {
        final Integer key = presentKey();
        return map.put(key, key);
    }

    @Benchmark
    public Integer putNew() {
        final Integer key = absentKey();
        map.put(key, key);
        return map.remove(key);
    }

    @Benchmark
    public Integer putIfAbsent() {
        final Integer key = presentKey();
        return map.putIfAbsent(key, key);
    }

    @Benchmark
    public Integer replace() {
        final Integer key = presentKey();
        return map.replace(key, key);
    }

    @Benchmark
    public boolean replaceIfEqual() {
        final Integer key = presentKey();
        return map.replace(key, key, key);
    }

    @Benchmark
    public boolean replaceIfEqualMismatch() {
        final Integer key = presentKey();
        return map.replace(key, absentKey(), key);
    }

    @Benchmark
    public Integer removeThenPut() {
        final Integer key = presentKey();
        final Integer removed = map.remove(key);
        map.put(key, key);
        return removed;
    }

    @Benchmark
    public boolean removeIfEqualThenPut() {
        final Integer key = presentKey();
        final boolean removed = map.remove(key, key);
        map.put(key, key);
        return removed;
    }

    @Benchmark
    public Integer computeIfAbsent() {
        return map.computeIfAbsent(presentKey(), key -> key);
    }

    @Benchmark
    public Integer computeIfPresent() {
        return map.computeIfPresent(presentKey(), (key, value) -> value);
    }

    @Benchmark
    public Integer compute() {
        return map.compute(presentKey(), (key, value) -> value);
    }

    @Benchmark
    public Integer merge() {
        return map.merge(presentKey(), 0, (current, given) -> current);
    }
}
