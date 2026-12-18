package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;
import org.j4work.function.LongLongToLongFunction;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongUnaryOperator;
import java.util.function.LongBinaryOperator;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.jetbrains.lincheck.datastructures.Validate;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of {@link LongLongConcurrentHashMap} against a {@link HashMap} specification, for every single-key
 * public
 * method, on 6 keys and 3 values (the same spaces as the other classes of this package). The table is as small as the
 * policy allows (two slots, growth at half full, a transfer stride of one), so the six keys share buckets and every
 * chain, forwarding and resize path is met. The functions are fixed constants. Values stored by the operations are
 * never {@code -1}, the absent value the "or default" forms are given. 3 threads of 3 operations each; model checking
 * 30 iterations of 1000 invocations, stress 50 iterations of 5000, as for the other classes.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class LongLongConcurrentHashMapLincheckTest {

    private static final long ABSENT = -1;
    private static final TablePolicy SMALLEST = TableTuning.withTransferStride(
            TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f), 1);
    private static final LongUnaryOperator KEY_PLUS_TEN = key -> key + 10;
    private static final LongBinaryOperator SUM = (first, second) -> first + second;
    private static final LongLongToLongFunction STEP = (key, value) -> value == -1 ? 7 : (value == 7 ? -1 : value + 1);
    private static final LongLongToLongFunction INCREMENT = (key, value) -> value + 1;

    private final LongLongConcurrentHashMap map = new LongLongConcurrentHashMap(1, SMALLEST);

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, value);
    }

    @Operation
    public long putOrDefault(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putOrDefault(key, value, ABSENT);
    }

    @Operation
    public boolean putIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsent(key, value);
    }

    @Operation
    public long putIfAbsentOrDefault(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsentOrDefault(key, value, ABSENT);
    }

    @Operation
    public boolean remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public long removeOrDefault(@Param(name = "key") int key) {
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
    public long replaceOrDefault(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replaceOrDefault(key, value, ABSENT);
    }

    @Operation
    public boolean replaceIfEqual(@Param(name = "key") int key, @Param(name = "value") int expected,
            @Param(name = "value") int value) {
        return map.replace(key, expected, value);
    }

    @Operation
    public long getOrDefault(@Param(name = "key") int key) {
        return map.getOrDefault(key, ABSENT);
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    @Operation
    public long computeIfAbsent(@Param(name = "key") int key) {
        return map.computeIfAbsent(key, KEY_PLUS_TEN);
    }

    @Operation
    public long merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, value, SUM);
    }

    @Operation
    public long addAndGet(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.addAndGet(key, delta);
    }

    @Operation
    public long getAndAdd(@Param(name = "key") int key, @Param(name = "value") int delta) {
        return map.getAndAdd(key, delta);
    }

    @Operation
    public long updateValue(@Param(name = "key") int key) {
        return map.updateValue(key, 0, INCREMENT);
    }

    @Operation
    public long compute(@Param(name = "key") int key) {
        return map.compute(key, ABSENT, STEP);
    }

    @Operation
    public long computeIfPresent(@Param(name = "key") int key) {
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
        private final Map<Integer, Long> map = new HashMap<>();

        private long step(long value) {
            return value == -1 ? 7 : (value == 7 ? -1 : value + 1);
        }

        public void put(int key, int value) {
            map.put(key, (long) value);
        }

        public long putOrDefault(int key, int value) {
            final Long previous = map.put(key, (long) value);
            return previous == null ? ABSENT : previous;
        }

        public boolean putIfAbsent(int key, int value) {
            return map.putIfAbsent(key, (long) value) == null;
        }

        public long putIfAbsentOrDefault(int key, int value) {
            final Long previous = map.putIfAbsent(key, (long) value);
            return previous == null ? ABSENT : previous;
        }

        public boolean remove(int key) {
            return map.remove(key) != null;
        }

        public long removeOrDefault(int key) {
            final Long previous = map.remove(key);
            return previous == null ? ABSENT : previous;
        }

        public boolean removeIfEqual(int key, int value) {
            return map.remove(key, (long) value);
        }

        public boolean replace(int key, int value) {
            return map.replace(key, (long) value) != null;
        }

        public long replaceOrDefault(int key, int value) {
            final Long previous = map.replace(key, (long) value);
            return previous == null ? ABSENT : previous;
        }

        public boolean replaceIfEqual(int key, int expected, int value) {
            return map.replace(key, (long) expected, (long) value);
        }

        public long getOrDefault(int key) {
            return map.getOrDefault(key, ABSENT);
        }

        public boolean containsKey(int key) {
            return map.containsKey(key);
        }

        public long computeIfAbsent(int key) {
            return map.computeIfAbsent(key, k -> (long) (k + 10));
        }

        public long merge(int key, int value) {
            return map.merge(key, (long) value, (first, second) -> first + second);
        }

        public long addAndGet(int key, int delta) {
            return map.merge(key, (long) delta, (first, second) -> first + second);
        }

        public long getAndAdd(int key, int delta) {
            final Long previous = map.get(key);
            map.merge(key, (long) delta, (first, second) -> first + second);
            return previous == null ? 0 : previous;
        }

        public long updateValue(int key) {
            final long updated = (long) (map.getOrDefault(key, (long) 0) + 1);
            map.put(key, updated);
            return updated;
        }

        public long compute(int key) {
            final long result = step(map.getOrDefault(key, ABSENT));
            if (result == ABSENT) {
                map.remove(key);
            } else {
                map.put(key, result);
            }
            return result;
        }

        public long computeIfPresent(int key) {
            final Long present = map.get(key);
            if (present == null) {
                return ABSENT;
            }
            final long result = step(present);
            if (result == ABSENT) {
                map.remove(key);
            } else {
                map.put(key, result);
            }
            return result;
        }
    }
}
