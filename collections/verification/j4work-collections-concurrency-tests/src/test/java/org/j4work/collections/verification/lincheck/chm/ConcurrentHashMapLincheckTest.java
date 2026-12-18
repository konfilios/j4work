package org.j4work.collections.verification.lincheck.chm;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of a {@link ConcurrentMap} against the sequential specification {@link HashMap}.
 *
 * <p>The implementation under test is chosen by the concrete subclass through {@link #newMap()};
 * the operations, key space (6 keys), value space (3 values) and both checking strategies are
 * shared, so every implementation is held to the identical test.
 *
 * <p>Parameters: 3 threads of 3 operations each. Model checking runs 30 iterations of 1000 invocations;
 * stress testing runs 50 iterations of 5000 invocations. (100 iterations of 10000 invocations were tried
 * first; model checking a real concurrent hash map at that size took many minutes.)
 *
 * <p>{@code size()} is not one of the concurrent operations: it is an estimate while updates are in flight (the JDK's
 * documents this), so no linearization can be demanded of it.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public abstract class ConcurrentHashMapLincheckTest {

    private final ConcurrentMap<Integer, Integer> map = newMap();

    /**
     * Returns a new, empty map of the implementation under test.
     */
    protected abstract ConcurrentMap<Integer, Integer> newMap();

    @Operation
    public Integer put(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.put(key, value);
    }

    @Operation
    public Integer get(@Param(name = "key") int key) {
        return map.get(key);
    }

    @Operation
    public Integer remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    @Operation
    public Integer computeIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.computeIfAbsent(key, k -> value);
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialMap.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialMap.class)
                .check(getClass());
    }

    /**
     * The sequential specification: a plain {@link HashMap} with the same operations.
     */
    public static class SequentialMap {
        private final Map<Integer, Integer> map = new HashMap<>();

        public Integer put(int key, int value) {
            return map.put(key, value);
        }

        public Integer get(int key) {
            return map.get(key);
        }

        public Integer remove(int key) {
            return map.remove(key);
        }

        public boolean containsKey(int key) {
            return map.containsKey(key);
        }

        public Integer computeIfAbsent(int key, int value) {
            return map.computeIfAbsent(key, k -> value);
        }
    }
}
