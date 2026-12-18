// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongFunction;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one object-valued map and the outcome is exact: {@code putIfAbsent} has one
 * winner per key and the winner's value is the one stored; the function of {@code computeIfAbsent} runs once per key;
 * {@code merge} counts exactly; {@code remove(key, value)} has one winner. The boxed methods are held to the same.
 */
class FastutilLong2ObjectConcurrentHashMapAtomicityTest {

    private static final int THREADS = 8;
    private static final int KEY_COUNT = 100;
    private static final int ROUNDS = 200;

    private static long key(int index) {
        return Long2ObjectEntryData.keyAt(index);
    }

    private static Long boxedKey(int index) {
        return Long.valueOf(key(index));
    }

    private static void assertOneWinnerPerKey(AtomicIntegerArray winners) {
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, winners.get(index), "winners of key " + index);
        }
    }

    @Test
    void putIfAbsentHasExactlyOneWinnerPerKey() {
        final FastutilLong2ObjectConcurrentHashMap<Integer> map = new FastutilLong2ObjectConcurrentHashMap<>();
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
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Integer.valueOf(winningThread.get(index)), map.get(key(index)));
        }
    }

    @Test
    void theBoxedPutIfAbsentHasExactlyOneWinnerPerKey() {
        final FastutilLong2ObjectConcurrentHashMap<Integer> map = new FastutilLong2ObjectConcurrentHashMap<>();
        final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                if (map.putIfAbsent(boxedKey(index), Integer.valueOf(thread)) == null) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerKey(winners);
    }

    @Test
    void theFunctionOfComputeIfAbsentRunsOncePerKey() {
        final FastutilLong2ObjectConcurrentHashMap<Integer> map = new FastutilLong2ObjectConcurrentHashMap<>();
        final AtomicIntegerArray runs = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                final int position = index;
                final LongFunction<Integer> function = given -> {
                    runs.incrementAndGet(position);
                    return Integer.valueOf(position);
                };
                map.computeIfAbsent(key(index), function);
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, runs.get(index), "runs for key " + index);
            assertEquals(Integer.valueOf(index), map.get(key(index)));
        }
    }

    @Test
    void theFunctionOfTheBoxedComputeIfAbsentRunsOncePerKey() {
        final FastutilLong2ObjectConcurrentHashMap<Integer> map = new FastutilLong2ObjectConcurrentHashMap<>();
        final AtomicIntegerArray runs = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                final int position = index;
                final Function<Long, Integer> function = given -> {
                    runs.incrementAndGet(position);
                    return Integer.valueOf(position);
                };
                map.computeIfAbsent(boxedKey(index), function);
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, runs.get(index), "runs for key " + index);
        }
    }

    @Test
    void mergeCountsExactly() {
        final FastutilLong2ObjectConcurrentHashMap<Integer> map = new FastutilLong2ObjectConcurrentHashMap<>();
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
    void theBoxedMergeCountsExactly() {
        final FastutilLong2ObjectConcurrentHashMap<Integer> map = new FastutilLong2ObjectConcurrentHashMap<>();
        final BiFunction<Integer, Integer, Integer> add = (old, given) -> old + given;
        ParallelRun.run(THREADS, thread -> {
            for (int round = 0; round < ROUNDS; round++) {
                for (int index = 0; index < KEY_COUNT; index++) {
                    map.merge(boxedKey(index), Integer.valueOf(1), add);
                }
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Integer.valueOf(THREADS * ROUNDS), map.get(key(index)));
        }
    }

    @Test
    void removingAnEntryByKeyAndValueHasOneWinnerPerKey() {
        final FastutilLong2ObjectConcurrentHashMap<Integer> map = new FastutilLong2ObjectConcurrentHashMap<>();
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
    void theBoxedRemoveByKeyAndValueHasOneWinnerPerKey() {
        final FastutilLong2ObjectConcurrentHashMap<Integer> map = new FastutilLong2ObjectConcurrentHashMap<>();
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(key(index), Integer.valueOf(1));
        }
        final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                final Object boxedKey = boxedKey(index);
                final Object boxedValue = Integer.valueOf(1);
                if (map.remove(boxedKey, boxedValue)) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerKey(winners);
        assertEquals(0, map.size());
    }
}
