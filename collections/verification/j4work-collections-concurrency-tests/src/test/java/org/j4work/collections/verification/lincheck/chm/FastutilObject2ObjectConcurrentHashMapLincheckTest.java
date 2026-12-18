package org.j4work.collections.verification.lincheck.chm;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.fastutil.FastutilObject2ObjectConcurrentHashMap;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of {@link FastutilObject2ObjectConcurrentHashMap}, the map behind fastutil's
 * {@code Object2ObjectMap}, against a {@link HashMap} specification, for the methods that map to one operation of the
 * base and that the class documents as atomic: {@code put}, {@code get}, {@code remove}, {@code computeIfAbsent} with a
 * constant function, {@code putIfAbsent}, {@code merge} with a pure function and {@code containsKey}. The keys are 6
 * and the values 3, as for the other classes of this package. The function of {@code merge} is a fixed constant that
 * adds one to the stored value, and the value it is given for an absent key is {@code 1}. The table is as small as
 * the policy allows (two slots, growth at half full, a transfer stride of one), so the six keys share buckets and
 * every chain, forwarding and resize path is met. 3 threads of 3 operations each; model checking 30 iterations of
 * 1000 invocations, stress 50 iterations of 5000, as for the other classes.
 *
 * <p>{@code size()} is not a concurrent operation: it is an estimate while other threads write, as the class
 * documents. It is checked to be exact once the threads have stopped ({@link #sizeIsExactWhenQuiescent()}).
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class FastutilObject2ObjectConcurrentHashMapLincheckTest {

    private static final int KEYS = 6;
    private static final TablePolicy SMALLEST = TableTuning.withTransferStride(
            TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f), 1);
    private static final BiFunction<Integer, Integer, Integer> PLUS_ONE = (previous, ignored) -> previous + 1;

    private final FastutilObject2ObjectConcurrentHashMap<Integer, Integer> map =
            new FastutilObject2ObjectConcurrentHashMap<>(1, SMALLEST);

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, value);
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
    public Integer computeIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        final Function<Integer, Integer> constant = ignored -> value;
        return map.computeIfAbsent(key, constant);
    }

    @Operation
    public Integer putIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsent(key, value);
    }

    @Operation
    public Integer merge(@Param(name = "key") int key) {
        return map.merge(key, 1, PLUS_ONE);
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    /**
     * Quiescent consistency of the count: after the parallel part, size() equals the number of keys held.
     */
    @Validate
    public void sizeIsExactWhenQuiescent() {
        int held = 0;
        for (int key = 1; key <= KEYS; key++) {
            if (map.containsKey(key)) {
                held++;
            }
        }
        if (map.size() != held) {
            throw new IllegalStateException("size() is " + map.size() + " but " + held + " keys are held");
        }
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(Sequential.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(Sequential.class)
                .check(getClass());
    }

    /**
     * The sequential specification: a plain {@link HashMap}, with the same operations.
     */
    public static class Sequential {
        private final Map<Integer, Integer> map = new HashMap<>();

        public void put(int key, int value) {
            map.put(key, value);
        }

        public Integer get(int key) {
            return map.get(key);
        }

        public Integer remove(int key) {
            return map.remove(key);
        }

        public Integer computeIfAbsent(int key, int value) {
            return map.computeIfAbsent(key, ignored -> value);
        }

        public Integer putIfAbsent(int key, int value) {
            return map.putIfAbsent(key, value);
        }

        public Integer merge(int key) {
            return map.merge(key, 1, (previous, ignored) -> previous + 1);
        }

        public boolean containsKey(int key) {
            return map.containsKey(key);
        }
    }
}
