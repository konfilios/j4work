// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongToDoubleFunction;
import java.util.function.DoubleBinaryOperator;
import org.junit.jupiter.api.Test;

/**
 * Several threads start together on one map and the outcome is exact: {@code putIfAbsent} has one winner per key and
 * the winner's value is the one stored; the sum of {@code addTo} and of {@code merge} is exact; the function of
 * {@code computeIfAbsent} runs once per key; {@code remove(key, value)} has one winner. The boxed methods
 * {@code putIfAbsent}, {@code merge}, {@code computeIfAbsent} and {@code remove(Object, Object)} are held to the same.
 */
class FastutilLong2DoubleConcurrentHashMapAtomicityTest {

    private static final int THREADS = 8;
    private static final int KEY_COUNT = 100;
    private static final int ROUNDS = 200;

    private static long key(int index) {
        return Long2DoubleEntryData.keyAt(index);
    }

    private static Long boxedKey(int index) {
        return Long.valueOf(key(index));
    }

    private static double one() {
        return Long2DoubleEntryData.plainValueAt(1);
    }

    private static void assertOneWinnerPerKey(AtomicIntegerArray winners) {
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, winners.get(index), "winners of key " + index);
        }
    }

    @Test
    void putIfAbsentHasExactlyOneWinnerPerKey() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
        final AtomicIntegerArray winningThread = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                final double previous = map.putIfAbsent(key(index), Long2DoubleEntryData.plainValueAt(thread + 1));
                if (previous == map.defaultReturnValue()) {
                    winners.incrementAndGet(index);
                    winningThread.set(index, thread);
                }
            }
        });
        assertOneWinnerPerKey(winners);
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Long2DoubleEntryData.plainValueAt(winningThread.get(index) + 1), map.get(key(index)));
        }
    }

    @Test
    void theBoxedPutIfAbsentHasExactlyOneWinnerPerKey() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
        final AtomicIntegerArray winningThread = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                final Double value = Double.valueOf(Long2DoubleEntryData.plainValueAt(thread + 1));
                if (map.putIfAbsent(boxedKey(index), value) == null) {
                    winners.incrementAndGet(index);
                    winningThread.set(index, thread);
                }
            }
        });
        assertOneWinnerPerKey(winners);
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Long2DoubleEntryData.plainValueAt(winningThread.get(index) + 1), map.get(key(index)));
        }
    }

    @Test
    void theSumOfAddToIsExact() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        ParallelRun.run(THREADS, thread -> {
            for (int round = 0; round < ROUNDS; round++) {
                for (int index = 0; index < KEY_COUNT; index++) {
                    map.addTo(key(index), one());
                }
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Long2DoubleEntryData.plainValueAt(THREADS * ROUNDS), map.get(key(index)));
        }
    }

    @Test
    void addToUnderANonZeroDefaultReturnValueStartsEveryKeyFromTheDefaultExactlyOnce() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        map.defaultReturnValue(Long2DoubleEntryData.plainValueAt(1000));
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                map.addTo(key(index), one());
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Long2DoubleEntryData.plainValueAt(1000 + THREADS), map.get(key(index)));
        }
    }

    @Test
    void theFunctionOfComputeIfAbsentRunsOncePerKey() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        final AtomicIntegerArray runs = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                final int position = index;
                final LongToDoubleFunction function = given -> {
                    runs.incrementAndGet(position);
                    return Long2DoubleEntryData.derivedFrom(given);
                };
                map.computeIfAbsent(key(index), function);
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, runs.get(index), "runs for key " + index);
            assertEquals(Long2DoubleEntryData.derivedFrom(key(index)), map.get(key(index)));
        }
    }

    @Test
    void theFunctionOfTheBoxedComputeIfAbsentRunsOncePerKey() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        final AtomicIntegerArray runs = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                final int position = index;
                final Function<Long, Double> function = given -> {
                    runs.incrementAndGet(position);
                    return Double.valueOf(Long2DoubleEntryData.derivedFrom(given));
                };
                map.computeIfAbsent(boxedKey(index), function);
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(1, runs.get(index), "runs for key " + index);
        }
    }

    @Test
    void theTypedMergeCountsExactly() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        final DoubleBinaryOperator add = (old, given) -> old + given;
        ParallelRun.run(THREADS, thread -> {
            for (int round = 0; round < ROUNDS; round++) {
                for (int index = 0; index < KEY_COUNT; index++) {
                    map.mergeDouble(key(index), one(), add);
                }
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Long2DoubleEntryData.plainValueAt(THREADS * ROUNDS), map.get(key(index)));
        }
    }

    @Test
    void theBoxedMergeCountsExactly() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        final BiFunction<Double, Double, Double> add = (old, given) -> old + given;
        ParallelRun.run(THREADS, thread -> {
            for (int round = 0; round < ROUNDS; round++) {
                for (int index = 0; index < KEY_COUNT; index++) {
                    map.merge(boxedKey(index), Double.valueOf(one()), add);
                }
            }
        });
        for (int index = 0; index < KEY_COUNT; index++) {
            assertEquals(Long2DoubleEntryData.plainValueAt(THREADS * ROUNDS), map.get(key(index)));
        }
    }

    @Test
    void removingAnEntryByKeyAndValueHasOneWinnerPerKey() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(key(index), one());
        }
        final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                if (map.remove(key(index), one())) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerKey(winners);
        assertEquals(0, map.size());
    }

    @Test
    void theBoxedRemoveByKeyAndValueHasOneWinnerPerKey() {
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap();
        for (int index = 0; index < KEY_COUNT; index++) {
            map.put(key(index), one());
        }
        final AtomicIntegerArray winners = new AtomicIntegerArray(KEY_COUNT);
        ParallelRun.run(THREADS, thread -> {
            for (int index = 0; index < KEY_COUNT; index++) {
                final Object boxedKey = boxedKey(index);
                final Object boxedValue = Double.valueOf(one());
                if (map.remove(boxedKey, boxedValue)) {
                    winners.incrementAndGet(index);
                }
            }
        });
        assertOneWinnerPerKey(winners);
        assertEquals(0, map.size());
    }
}
