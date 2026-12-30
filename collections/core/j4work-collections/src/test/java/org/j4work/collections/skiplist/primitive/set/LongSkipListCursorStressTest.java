// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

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
 * A stress test of the cursor of the concurrent long set with a fixed amount of work per thread (not a time). The
 * stable elements, those divisible by four, are in the set from the start and never removed; writers put and remove
 * the others. Some cursor threads walk the whole set forwards and then backwards, others turn round at random places.
 * Every walk in one direction is strictly monotonic and meets every stable element it passes exactly once. A cursor
 * now and then removes an element that is not stable.
 */
class LongSkipListCursorStressTest {

    private static final int KEY_SPACE = 1_024;

    private static final int STABLE_STEP = 4;

    private static final int STABLE_KEYS = KEY_SPACE / STABLE_STEP;

    private static final int WRITERS = 3;

    private static final int OPERATIONS_PER_WRITER = 60_000;

    private static final int PASSING_CURSORS = 2;

    private static final int TURNING_CURSORS = 2;

    private static final int PASSES = 30;

    private static final int TURNING_STEPS = 40_000;

    private static final int TURN_ONE_IN = 32;

    private static final int REMOVE_ONE_IN = 16;

    private static final long TIMEOUT_SECONDS = 60L;

    private static final long SEED = 4711L;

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

    private static Callable<Object> writer(LongConcurrentSkipListSet set, int index) {
        return () -> {
            final Random random = new Random(SEED + index);
            for (int operation = 0; operation < OPERATIONS_PER_WRITER; operation++) {
                final long element = random.nextInt(KEY_SPACE);
                if (element % STABLE_STEP == 0) {
                    continue;
                }
                if (random.nextBoolean()) {
                    set.add(element);
                } else {
                    set.remove(element);
                }
            }
            return null;
        };
    }

    private static void removeSometimes(LongSkipListCursor cursor, Random random) {
        if (cursor.element() % STABLE_STEP != 0 && random.nextInt(REMOVE_ONE_IN) == 0) {
            cursor.remove();
        }
    }

    private static boolean move(LongSkipListCursor cursor, boolean forward) {
        return forward ? cursor.moveNext() : cursor.movePrevious();
    }

    private static void assertPass(LongSkipListCursor cursor, boolean forward, Random random) {
        long previous = forward ? -1L : KEY_SPACE;
        int stableMet = 0;
        while (move(cursor, forward)) {
            final long element = cursor.element();
            assertTrue(forward ? element > previous : element < previous,
                    "walk not strictly monotonic: " + previous + " then " + element);
            if (element % STABLE_STEP == 0) {
                stableMet++;
            }
            previous = element;
            removeSometimes(cursor, random);
        }
        assertEquals(STABLE_KEYS, stableMet, "stable elements met, forward " + forward);
    }

    private static Callable<Object> passingCursor(LongConcurrentSkipListSet set, int index) {
        return () -> {
            final Random random = new Random(SEED - 1 - index);
            final LongSkipListCursor cursor = set.newElementCursor(Long.MIN_VALUE, Long.MAX_VALUE);
            for (int pass = 0; pass < PASSES; pass++) {
                assertPass(cursor, true, random);
                assertPass(cursor, false, random);
            }
            return null;
        };
    }

    /**
     * The farthest element that a step from the current one may reach: the nearest stable element in the direction of
     * the step, which after a turn may be the current element itself.
     */
    private static long nearestStable(long current, boolean forward, boolean turned) {
        if (forward) {
            final long from = turned ? current : current + 1;
            return Math.floorDiv(from + STABLE_STEP - 1, STABLE_STEP) * STABLE_STEP;
        }
        final long from = turned ? current : current - 1;
        return Math.floorDiv(from, STABLE_STEP) * STABLE_STEP;
    }

    private static void assertStep(long previous, long element, boolean forward, boolean turned) {
        final String step = "from " + previous + " to " + element + ", forward " + forward + ", turned " + turned;
        final long limit = nearestStable(previous, forward, turned);
        if (forward) {
            assertTrue(turned ? element >= previous : element > previous, "wrong direction " + step);
            assertTrue(element <= limit, "a stable element was passed over " + step);
        } else {
            assertTrue(turned ? element <= previous : element < previous, "wrong direction " + step);
            assertTrue(element >= limit, "a stable element was passed over " + step);
        }
    }

    private static Callable<Object> turningCursor(LongConcurrentSkipListSet set, int index) {
        return () -> {
            final Random random = new Random(SEED + WRITERS + index);
            final LongSkipListCursor cursor = set.newElementCursor(Long.MIN_VALUE, Long.MAX_VALUE);
            long previous = -1L;
            boolean previousForward = true;
            boolean forward = true;
            for (int step = 0; step < TURNING_STEPS; step++) {
                if (random.nextInt(TURN_ONE_IN) == 0) {
                    forward = !forward;
                }
                final boolean turned = forward != previousForward;
                if (move(cursor, forward)) {
                    assertStep(previous, cursor.element(), forward, turned);
                    previous = cursor.element();
                    previousForward = forward;
                    removeSometimes(cursor, random);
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
    void cursorsMeetEveryStableElementInMonotonicOrderWhileWritersChurn() throws Exception {
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        for (long stable = 0; stable < KEY_SPACE; stable += STABLE_STEP) {
            set.add(stable);
        }
        final List<Callable<Object>> tasks = new ArrayList<>();
        for (int index = 0; index < WRITERS; index++) {
            tasks.add(writer(set, index));
        }
        for (int index = 0; index < PASSING_CURSORS; index++) {
            tasks.add(passingCursor(set, index));
        }
        for (int index = 0; index < TURNING_CURSORS; index++) {
            tasks.add(turningCursor(set, index));
        }
        runTogether(tasks);
    }
}
