package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.Object2ObjectFunction;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one object map and the outcome is exact: {@code putIfAbsent} has one winner per
 * key, also for the null key, and the winner's value is the one stored; the function of each form of
 * {@code computeIfAbsent} runs once per key; {@code merge} counts exactly; {@code remove(key, value)} and
 * {@code replace(key, old, new)} have one winner per key; and the function of {@code computeIfPresent} is never called
 * for a key that has a null value.
 */
class FastutilObject2ObjectConcurrentHashMapAtomicityTest {

    private static final int THREADS = 8;
    private static final int KEY_COUNT = 100;
    private static final int ROUNDS = 200;

    /**
     * The key at the index; the last index is the null key.
     */
    @Nullable
    private static String key(int index) {
        return index == KEY_COUNT - 1 ? null : "key-" + index;
    }

    private static void assertOneWinnerPerKey(AtomicIntegerArray winners) {
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, winners.get(index), "winners of key " + index);
        }
    }

    @Test
    void putIfAbsentHasExactlyOneWinnerPerKeyAndTheNullKeyIsOneKey() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, Integer> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
        final AtomicIntegerArray winningThread = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                if (map.putIfAbsent(key(index), Integer.valueOf(thread)) == null) {
                    winners.incrementAndGet(index);
                    winningThread.set(index, thread);
                }
            }
        });
        assertOneWinnerPerKey(winners);
        assertEquals(KEY_COUNT, map.size());
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Integer.valueOf(winningThread.get(index)), map.get(key(index)));
        }
    }

    @Test
    void putIfAbsentOfANullValueHasOneWinnerAndItsNullIsKept() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        map.defaultReturnValue("the default");
        final AtomicInteger winners = new AtomicInteger();
        ParallelRun.run(THREADS, thread -> {
            if ("the default".equals(map.putIfAbsent("key", null))) {
                winners.incrementAndGet();
            }
        });
        assertEquals(1, winners.get());
        assertTrue(map.containsKey("key"));
        assertNull(map.get("key"));
    }

    @Test
    void theFunctionOfEachFormOfComputeIfAbsentRunsOncePerKey() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, Integer> jdkForm =
                new FastutilObject2ObjectConcurrentHashMap<>();
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, Integer> fastutilForm =
                new FastutilObject2ObjectConcurrentHashMap<>();
        final AtomicIntegerArray jdkRuns = new AtomicIntegerArray(KEY_COUNT);
        final AtomicIntegerArray fastutilRuns = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                final int position = index;
                final Function<@Nullable String, Integer> jdkFunction = given -> {
                    jdkRuns.incrementAndGet(position);
                    return Integer.valueOf(position);
                };
                final Object2ObjectFunction<@Nullable String, Integer> fastutilFunction =
                        new CountingFunction(fastutilRuns, position);
                jdkForm.computeIfAbsent(key(index), jdkFunction);
                fastutilForm.computeIfAbsent(key(index), fastutilFunction);
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, jdkRuns.get(index), "jdk runs for key " + index);
            assertEquals(1, fastutilRuns.get(index), "fastutil runs for key " + index);
            assertEquals(Integer.valueOf(index), jdkForm.get(key(index)));
            assertEquals(Integer.valueOf(index), fastutilForm.get(key(index)));
        }
    }

    @Test
    void mergeCountsExactly() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, Integer> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        final BiFunction<Integer, Integer, Integer> add = (old, given) -> old + given;
        ParallelRun.run(THREADS, thread -> {
            for (int round = 0; round < ROUNDS; round++) {
                for (int index = 0; index < KEY_COUNT; index++) {
                    map.merge(key(index), Integer.valueOf(1), add);
                }
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Integer.valueOf(THREADS * ROUNDS), map.get(key(index)));
        }
    }

    @Test
    void removingAnEntryByKeyAndValueHasOneWinnerPerKey() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, Integer> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(key(index), Integer.valueOf(1));
        }
        final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                if (map.remove(key(index), Integer.valueOf(1))) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerKey(winners);
        assertEquals(0, map.size());
    }

    @Test
    void replacingByKeyOldAndNewValueHasOneWinnerPerKey() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, Integer> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(key(index), Integer.valueOf(0));
        }
        final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                if (map.replace(key(index), Integer.valueOf(0), Integer.valueOf(thread + 1))) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerKey(winners);
    }

    @Test
    void theFunctionOfComputeIfPresentIsNeverCalledForAKeyWithANullValue() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(key(index), null);
        }
        final AtomicInteger calls = new AtomicInteger();
        final BiFunction<@Nullable String, @Nullable String, @Nullable String> function = (given, old) -> {
            calls.incrementAndGet();
            return "computed";
        };
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                assertNull(map.computeIfPresent(key(index), function));
            }
        });
        assertEquals(0, calls.get());
        assertEquals(KEY_COUNT, map.size());
    }

    /**
     * A fastutil function that has a value, the position, for every key and counts its calls of {@code get}.
     */
    private static class CountingFunction implements Object2ObjectFunction<@Nullable String, Integer> {

        private final AtomicIntegerArray runs;

        private final int position;

        CountingFunction(AtomicIntegerArray runs, int position) {
            this.runs = runs;
            this.position = position;
        }

        @Override
        public Integer get(@Nullable Object key) {
            runs.incrementAndGet(position);
            return Integer.valueOf(position);
        }
    }
}
