package org.j4work.collections.verification.lincheck.chm;

import java.util.HashMap;
import java.util.Map;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.function.Function0;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.generic.map.EclipseObjectObjectConcurrentHashMap;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of {@link EclipseObjectObjectConcurrentHashMap}, the map behind Eclipse's
 * {@code ConcurrentMutableMap}, against a {@link HashMap} specification, for the methods that map to one operation of
 * the base and that the class documents as atomic: {@code put}, {@code get}, {@code removeKey}, {@code getIfAbsentPut}
 * with a value, {@code putIfAbsent}, {@code updateValue} with a pure function and {@code containsKey}. The keys are 6
 * and the values 3, as for the other classes of this package. The function of {@code updateValue} is a fixed constant
 * that adds one to the value, and its factory gives {@code 0}. The table is as small as the policy allows (two slots,
 * growth at half full, a transfer stride of one), so the six keys share buckets and every chain, forwarding and resize
 * path is met. 3 threads of 3 operations each; model checking 30 iterations of 1000 invocations, stress 50 iterations
 * of 5000, as for the other classes.
 *
 * <p>{@code size()} is not a concurrent operation: it is an estimate while other threads write, as the class
 * documents. It is checked to be exact once the threads have stopped ({@link #sizeIsExactWhenQuiescent()}).
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class EclipseObjectObjectConcurrentHashMapLincheckTest {

    private static final int KEYS = 6;
    private static final TablePolicy SMALLEST = TableTuning.withTransferStride(
            TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f), 1);
    private static final Function0<Integer> ZERO = () -> 0;
    private static final Function<Integer, Integer> PLUS_ONE = value -> value + 1;

    private final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map =
            new EclipseObjectObjectConcurrentHashMap<>(1, SMALLEST);

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, value);
    }

    @Operation
    public Integer get(@Param(name = "key") int key) {
        return map.get(key);
    }

    @Operation
    public Integer removeKey(@Param(name = "key") int key) {
        return map.removeKey(key);
    }

    @Operation
    public Integer getIfAbsentPut(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.getIfAbsentPut(key, Integer.valueOf(value));
    }

    @Operation
    public Integer putIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsent(key, value);
    }

    @Operation
    public Integer updateValue(@Param(name = "key") int key) {
        return map.updateValue(key, ZERO, PLUS_ONE);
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

        public Integer removeKey(int key) {
            return map.remove(key);
        }

        public Integer getIfAbsentPut(int key, int value) {
            return map.computeIfAbsent(key, ignored -> value);
        }

        public Integer putIfAbsent(int key, int value) {
            return map.putIfAbsent(key, value);
        }

        public Integer updateValue(int key) {
            return map.merge(key, 1, (previous, ignored) -> previous + 1);
        }

        public boolean containsKey(int key) {
            return map.containsKey(key);
        }
    }
}
