package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.j4work.collections.chm.primitive.map.IntIntConcurrentHashMap;
import org.j4work.function.IntIntToIntFunction;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntUnaryOperator;
import java.util.function.IntBinaryOperator;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of {@link IntIntConcurrentHashMap} against a {@link HashMap} specification, for every single-key
 * public
 * method, on 6 keys and 3 values (the same spaces as the other classes of this package). The table is as small as the
 * policy allows (two slots, growth at half full, a transfer stride of one), so the six keys share buckets and every
 * chain, forwarding and resize path is met. The functions are fixed constants. Values stored by the operations are
 * never {@code -1}, the absent value the "or default" forms are given. 3 threads of 3 operations each; model checking
 * 30 iterations of 1000 invocations, stress 50 iterations of 5000, as for the other classes.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class IntIntConcurrentHashMapLincheckTest {

    private static final int ABSENT = -1;
    private static final TablePolicy SMALLEST = TableTuning.withTransferStride(
            TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f), 1);
    private static final IntUnaryOperator KEY_PLUS_TEN = key -> key + 10;
    private static final IntBinaryOperator SUM = (first, second) -> first + second;
    private static final IntIntToIntFunction STEP = (key, value) -> value == -1 ? 7 : (value == 7 ? -1 : value + 1);
    private static final IntIntToIntFunction INCREMENT = (key, value) -> value + 1;

    private final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap(1, SMALLEST);

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, value);
    }

    @Operation
    public int putOrDefault(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putOrDefault(key, value, ABSENT);
    }

    @Operation
    public boolean putIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsent(key, value);
    }

    @Operation
    public int putIfAbsentOrDefault(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsentOrDefault(key, value, ABSENT);
    }

    @Operation
    public boolean remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public int removeOrDefault(@Param(name = "key") int key) {
        return map.removeOrDefault(key, ABSENT);
    }

    @Operation
    public boolean removeIfEqual(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.remove(key, value);
    }

    @Operation
    public boolean replace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replace(key, value);
    }

    @Operation
    public int replaceOrDefault(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replaceOrDefault(key, value, ABSENT);
    }

    @Operation
    public boolean replaceIfEqual(@Param(name = "key") int key, @Param(name = "value") int expected,
            @Param(name = "value") int value) {
        return map.replace(key, expected, value);
    }

    @Operation
    public int getOrDefault(@Param(name = "key") int key) {
        return map.getOrDefault(key, ABSENT);
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    @Operation
    public int computeIfAbsent(@Param(name = "key") int key) {
        return map.computeIfAbsent(key, KEY_PLUS_TEN);
    }

    @Operation
    public int merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, value, SUM);
    }

    @Operation
    public int addAndGet(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.addAndGet(key, delta);
    }

    @Operation
    public int getAndAdd(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.getAndAdd(key, delta);
    }

    @Operation
    public int updateValue(@Param(name = "key") int key) {
        return map.updateValue(key, 0, INCREMENT);
    }

    @Operation
    public int compute(@Param(name = "key") int key) {
        return map.compute(key, ABSENT, STEP);
    }

    @Operation
    public int computeIfPresent(@Param(name = "key") int key) {
        return map.computeIfPresent(key, ABSENT, STEP);
    }

    /**
     * Quiescent consistency of the count: after the parallel part, size() equals the number of keys held.
     */
    @Validate
    public void sizeIsExactWhenQuiescent() {
        int held = 0;
        for (int key = 1; key <= 6; key++) {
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

        private int step(int value) {
            return value == -1 ? 7 : (value == 7 ? -1 : value + 1);
        }

        public void put(int key, int value) {
            map.put(key, (int) value);
        }

        public int putOrDefault(int key, int value) {
            final Integer previous = map.put(key, (int) value);
            return previous == null ? ABSENT : previous;
        }

        public boolean putIfAbsent(int key, int value) {
            return map.putIfAbsent(key, (int) value) == null;
        }

        public int putIfAbsentOrDefault(int key, int value) {
            final Integer previous = map.putIfAbsent(key, (int) value);
            return previous == null ? ABSENT : previous;
        }

        public boolean remove(int key) {
            return map.remove(key) != null;
        }

        public int removeOrDefault(int key) {
            final Integer previous = map.remove(key);
            return previous == null ? ABSENT : previous;
        }

        public boolean removeIfEqual(int key, int value) {
            return map.remove(key, (int) value);
        }

        public boolean replace(int key, int value) {
            return map.replace(key, (int) value) != null;
        }

        public int replaceOrDefault(int key, int value) {
            final Integer previous = map.replace(key, (int) value);
            return previous == null ? ABSENT : previous;
        }

        public boolean replaceIfEqual(int key, int expected, int value) {
            return map.replace(key, (int) expected, (int) value);
        }

        public int getOrDefault(int key) {
            return map.getOrDefault(key, ABSENT);
        }

        public boolean containsKey(int key) {
            return map.containsKey(key);
        }

        public int computeIfAbsent(int key) {
            return map.computeIfAbsent(key, k -> (int) (k + 10));
        }

        public int merge(int key, int value) {
            return map.merge(key, (int) value, (first, second) -> first + second);
        }

        public int addAndGet(int key, int delta) {
            return map.merge(key, (int) delta, (first, second) -> first + second);
        }

        public int getAndAdd(int key, int delta) {
            final Integer previous = map.get(key);
            map.merge(key, (int) delta, (first, second) -> first + second);
            return previous == null ? 0 : previous;
        }

        public int updateValue(int key) {
            final int updated = (int) (map.getOrDefault(key, (int) 0) + 1);
            map.put(key, updated);
            return updated;
        }

        public int compute(int key) {
            final int result = step(map.getOrDefault(key, ABSENT));
            if (result == ABSENT) {
                map.remove(key);
            } else {
                map.put(key, result);
            }
            return result;
        }

        public int computeIfPresent(int key) {
            final Integer present = map.get(key);
            if (present == null) {
                return ABSENT;
            }
            final int result = step(present);
            if (result == ABSENT) {
                map.remove(key);
            } else {
                map.put(key, result);
            }
            return result;
        }
    }
}
