// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.Test;

/**
 * A stress test of the cursor of the concurrent {@code long} to {@code double} map with a fixed amount of work per
 * thread (not a time). The stable keys, those divisible by four, are in the map from the start and never removed;
 * writers put and remove the others and replace the values of all keys, always with the key times a stride plus a
 * remainder below the stride. Some cursor threads walk the whole map forwards and then backwards, others turn round at
 * random places. Every walk in one direction is strictly monotonic and meets every stable key it passes exactly once,
 * and every value read lies in the interval of its key. A cursor now and then removes a key that is not stable or
 * replaces its value.
 */
class LongDoubleSkipListCursorStressTest {

    private static final int KEY_SPACE = 1_024;

    private static final int STABLE_STEP = 4;

    private static final int STABLE_KEYS = KEY_SPACE / STABLE_STEP;

    private static final int WRITERS = 3;

    private static final int OPERATIONS_PER_WRITER = 60_000;

    private static final int WRITER_KINDS = 3;

    private static final int PASSING_CURSORS = 2;

    private static final int TURNING_CURSORS = 2;

    private static final int PASSES = 30;

    private static final int TURNING_STEPS = 40_000;

    private static final int TURN_ONE_IN = 32;

    private static final int WRITE_ONE_IN = 16;

    private static final int VALUE_STRIDE = 1_000;

    private static final int TAGS = 1_000;

    private static final long TIMEOUT_SECONDS = 60L;

    private static final long SEED = 4711L;

    private static double value(long key, int tag) {
        return (double) (key * VALUE_STRIDE + tag);
    }

    private static void assertPair(long key, double value) {
        assertTrue(value >= key * VALUE_STRIDE && value < (key + 1) * VALUE_STRIDE,
                "value " + value + " read with key " + key);
    }

    private static void runTogether(List<Callable<Object>> tasks) throws Exception {
        final ExecutorService executor = Executors.newFixedThreadPool(tasks.size());
        try {
            final CountDownLatch start = new CountDownLatch(1);
            final List<Future<Object>> futures = new ArrayList<>();
            for (final Callable<Object> task : tasks) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return task.call();
                }));
            }
            start.countDown();
            for (final Future<Object> future : futures) {
                await(future);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private static void await(Future<Object> future) throws Exception {
        try {
            future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (ExecutionException failure) {
            if (failure.getCause() instanceof Error error) {
                throw error;
            }
            throw failure;
        } catch (TimeoutException timeout) {
            throw new AssertionError("a thread did not finish within " + TIMEOUT_SECONDS + " seconds", timeout);
        }
    }

    private static Callable<Object> writer(LongDoubleConcurrentSkipListMap map, int index) {
        return () -> {
            final Random random = new Random(SEED + index);
            for (int operation = 0; operation < OPERATIONS_PER_WRITER; operation++) {
                final long key = random.nextInt(KEY_SPACE);
                final int kind = random.nextInt(WRITER_KINDS);
                if (kind == 0) {
                    map.replace(key, value(key, random.nextInt(TAGS)));
                } else if (key % STABLE_STEP != 0) {
                    if (kind == 1) {
                        map.put(key, value(key, random.nextInt(TAGS)));
                    } else {
                        map.remove(key);
                    }
                }
            }
            return null;
        };
    }

    private static void writeSometimes(LongDoubleSkipListCursor cursor, Random random) {
        final long key = cursor.key();
        if (key % STABLE_STEP == 0 || random.nextInt(WRITE_ONE_IN) != 0) {
            return;
        }
        if (random.nextBoolean()) {
            cursor.remove();
            return;
        }
        final double replacement = value(key, random.nextInt(TAGS));
        if (cursor.replaceValue(replacement)) {
            assertEquals(replacement, cursor.value());
        }
    }

    private static boolean move(LongDoubleSkipListCursor cursor, boolean forward) {
        return forward ? cursor.moveNext() : cursor.movePrevious();
    }

    private static void assertPass(LongDoubleSkipListCursor cursor, boolean forward, Random random) {
        long previous = forward ? -1L : KEY_SPACE;
        int stableMet = 0;
        while (move(cursor, forward)) {
            final long key = cursor.key();
            assertTrue(forward ? key > previous : key < previous,
                    "walk not strictly monotonic: " + previous + " then " + key);
            assertPair(key, cursor.value());
            if (key % STABLE_STEP == 0) {
                stableMet++;
            }
            previous = key;
            writeSometimes(cursor, random);
        }
        assertEquals(STABLE_KEYS, stableMet, "stable keys met, forward " + forward);
    }

    private static Callable<Object> passingCursor(LongDoubleConcurrentSkipListMap map, int index) {
        return () -> {
            final Random random = new Random(SEED - 1 - index);
            final LongDoubleSkipListCursor cursor = map.newEntryCursor(Long.MIN_VALUE, Long.MAX_VALUE);
            for (int pass = 0; pass < PASSES; pass++) {
                assertPass(cursor, true, random);
                assertPass(cursor, false, random);
            }
            return null;
        };
    }

    /**
     * The farthest key that a step from the current one may reach: the nearest stable key in the direction of the
     * step, which after a turn may be the current key itself.
     */
    private static long nearestStable(long current, boolean forward, boolean turned) {
        if (forward) {
            final long from = turned ? current : current + 1;
            return Math.floorDiv(from + STABLE_STEP - 1, STABLE_STEP) * STABLE_STEP;
        }
        final long from = turned ? current : current - 1;
        return Math.floorDiv(from, STABLE_STEP) * STABLE_STEP;
    }

    private static void assertStep(long previous, long key, boolean forward, boolean turned) {
        final String step = "from " + previous + " to " + key + ", forward " + forward + ", turned " + turned;
        final long limit = nearestStable(previous, forward, turned);
        if (forward) {
            assertTrue(turned ? key >= previous : key > previous, "wrong direction " + step);
            assertTrue(key <= limit, "a stable key was passed over " + step);
        } else {
            assertTrue(turned ? key <= previous : key < previous, "wrong direction " + step);
            assertTrue(key >= limit, "a stable key was passed over " + step);
        }
    }

    private static Callable<Object> turningCursor(LongDoubleConcurrentSkipListMap map, int index) {
        return () -> {
            final Random random = new Random(SEED + WRITERS + index);
            final LongDoubleSkipListCursor cursor = map.newEntryCursor(Long.MIN_VALUE, Long.MAX_VALUE);
            long previous = -1L;
            boolean previousForward = true;
            boolean forward = true;
            for (int step = 0; step < TURNING_STEPS; step++) {
                if (random.nextInt(TURN_ONE_IN) == 0) {
                    forward = !forward;
                }
                final boolean turned = forward != previousForward;
                if (move(cursor, forward)) {
                    assertStep(previous, cursor.key(), forward, turned);
                    assertPair(cursor.key(), cursor.value());
                    previous = cursor.key();
                    previousForward = forward;
                    writeSometimes(cursor, random);
                } else {
                    final long limit = nearestStable(previous, forward, turned);
                    assertTrue(limit < 0 || limit >= KEY_SPACE, "no step although " + limit + " is stable");
                    forward = !forward;
                }
            }
            return null;
        };
    }

    @Test
    void cursorsMeetEveryStableKeyInMonotonicOrderAndReadPairsThatWereMappingsWhileWritersChurn() throws Exception {
        final LongDoubleConcurrentSkipListMap map = new LongDoubleConcurrentSkipListMap();
        for (long stable = 0; stable < KEY_SPACE; stable += STABLE_STEP) {
            map.put(stable, value(stable, 0));
        }
        final List<Callable<Object>> tasks = new ArrayList<>();
        for (int index = 0; index < WRITERS; index++) {
            tasks.add(writer(map, index));
        }
        for (int index = 0; index < PASSING_CURSORS; index++) {
            tasks.add(passingCursor(map, index));
        }
        for (int index = 0; index < TURNING_CURSORS; index++) {
            tasks.add(turningCursor(map, index));
        }
        runTogether(tasks);
    }
}
