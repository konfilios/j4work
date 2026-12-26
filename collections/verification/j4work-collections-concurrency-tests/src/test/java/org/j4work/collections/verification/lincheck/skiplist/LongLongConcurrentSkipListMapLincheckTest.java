package org.j4work.collections.verification.lincheck.skiplist;

import java.util.OptionalLong;
import java.util.TreeMap;
import org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Linearizability of the primitive long to long skip list map against the sequential specification {@link TreeMap} of
 * {@link Long} to {@link Long}.
 *
 * <p>The operations are {@code put}, {@code putIfAbsent}, {@code getOrDefault}, {@code find}, {@code remove} (by key
 * and by key and value), {@code replace} (two forms), {@code addAndGet}, {@code getAndAdd}, {@code merge} with
 * addition, {@code computeIfAbsent} with a pure function, {@code containsKey}, {@code findFirstKey},
 * {@code findLastKey}, {@code findFloorKey} and {@code findCeilingKey}, over 6 keys and 3 values; an absent result is
 * mapped to {@code null}. Every function given to the map is pure, because under a lost race the map may call it
 * again. Budget as in the set test: 3 threads of 3 operations; model checking 30 iterations of 1000 invocations,
 * stress 50 iterations of 5000.
 *
 * <p>{@code size} is left out: the count is adjusted after an operation has taken effect, so a concurrent
 * {@code size} may read a number no linearization explains (see the test of the set). The range operations are left
 * out: they act one mapping at a time and are documented as not atomic as a whole.
 *
 * <p>{@code pollFirst} and {@code pollLast} are left out: a poll is not linearizable in general. Seen with the poll
 * of an earlier version: {@code put(4, 2)}; then one thread's {@code pollFirst} returned the pair (4, 1) while another
 * thread ran {@code computeIfAbsent(1)} and then {@code put(4, 1)}. The poll had found node 4 first, was switched out,
 * the other thread inserted key 1 and replaced the value of key 4, and the poll then removed node 4. The pair (4, 1)
 * was never the first mapping: when key 4 held 1, key 1 was already in the map. What a poll guarantees is that the
 * mapping handed over was the first (last) mapping at some moment during the call and that no other call is handed it;
 * the fixed scenarios of {@link LongLongConcurrentSkipListMapPollScenariosLincheckTest} check that, each judged
 * against a table of the results that promise allows. The Lincheck tests of the JDK-derived skip lists leave the polls
 * out for the same reason.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:6")
@Param(name = "value", gen = IntGen.class, conf = "1:3")
public class LongLongConcurrentSkipListMapLincheckTest {

    private static final long ABSENT = -1L;

    private final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();

    private static Long boxed(OptionalLong result) {
        return result.isPresent() ? result.getAsLong() : null;
    }

    @Operation
    public void put(@Param(name = "key") int key, @Param(name = "value") int value) {
        map.put(key, value);
    }

    @Operation
    public boolean putIfAbsent(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.putIfAbsent(key, value);
    }

    @Operation
    public long getOrDefault(@Param(name = "key") int key) {
        return map.getOrDefault(key, ABSENT);
    }

    @Operation
    public Long find(@Param(name = "key") int key) {
        return boxed(map.find(key));
    }

    @Operation
    public boolean containsKey(@Param(name = "key") int key) {
        return map.containsKey(key);
    }

    @Operation
    public boolean remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public boolean removeValue(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.remove(key, value);
    }

    @Operation
    public boolean replace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replace(key, value);
    }

    @Operation
    public boolean replaceExpected(@Param(name = "key") int key, @Param(name = "value") int oldValue,
            @Param(name = "value") int newValue) {
        return map.replace(key, oldValue, newValue);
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
    public long merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, value, Long::sum);
    }

    @Operation
    public long computeIfAbsent(@Param(name = "key") int key) {
        return map.computeIfAbsent(key, argument -> argument * 10L + 7L);
    }

    @Operation
    public Long findFirstKey() {
        return boxed(map.findFirstKey());
    }

    @Operation
    public Long findLastKey() {
        return boxed(map.findLastKey());
    }

    @Operation
    public Long findFloorKey(@Param(name = "key") int key) {
        return boxed(map.findFloorKey(key));
    }

    @Operation
    public Long findCeilingKey(@Param(name = "key") int key) {
        return boxed(map.findCeilingKey(key));
    }

    @Test
    void modelChecking() {
        new ModelCheckingOptions()
                .iterations(30)
                .invocationsPerIteration(1_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialLongLongMap.class)
                .check(getClass());
    }

    @Test
    void stress() {
        new StressOptions()
                .iterations(50)
                .invocationsPerIteration(5_000)
                .threads(3)
                .actorsPerThread(3)
                .sequentialSpecification(SequentialLongLongMap.class)
                .check(getClass());
    }

    /**
     * The sequential specification: a plain {@link TreeMap} of {@link Long} to {@link Long} with the same operations.
     */
    public static class SequentialLongLongMap {
        private final TreeMap<Long, Long> map = new TreeMap<>();

        public void put(int key, int value) {
            map.put((long) key, (long) value);
        }

        public boolean putIfAbsent(int key, int value) {
            return map.putIfAbsent((long) key, (long) value) == null;
        }

        public long getOrDefault(int key) {
            return map.getOrDefault((long) key, -1L);
        }

        public Long find(int key) {
            return map.get((long) key);
        }

        public boolean containsKey(int key) {
            return map.containsKey((long) key);
        }

        public boolean remove(int key) {
            return map.remove((long) key) != null;
        }

        public boolean removeValue(int key, int value) {
            return map.remove((long) key, (long) value);
        }

        public Long removeValue(int key) {
            return map.remove((long) key);
        }

        public boolean removeExpected(int key, int value) {
            return map.remove((long) key, (long) value);
        }

        public boolean replace(int key, int value) {
            return map.replace((long) key, (long) value) != null;
        }

        public boolean replaceExpected(int key, int oldValue, int newValue) {
            return map.replace((long) key, (long) oldValue, (long) newValue);
        }

        public long addAndGet(int key, int delta) {
            return map.merge((long) key, (long) delta, Long::sum);
        }

        public long getAndAdd(int key, int delta) {
            final Long before = map.get((long) key);
            map.merge((long) key, (long) delta, Long::sum);
            return before == null ? 0L : before;
        }

        public long merge(int key, int value) {
            return map.merge((long) key, (long) value, Long::sum);
        }

        public long computeIfAbsent(int key) {
            return map.computeIfAbsent((long) key, argument -> argument * 10L + 7L);
        }

        public Long findFirstKey() {
            return map.isEmpty() ? null : map.firstKey();
        }

        public Long findLastKey() {
            return map.isEmpty() ? null : map.lastKey();
        }

        public Long findFloorKey(int key) {
            return map.floorKey((long) key);
        }

        public Long findCeilingKey(int key) {
            return map.ceilingKey((long) key);
        }
    }
}
