// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;

/**
 * What the base's atomic operations give through the interface: exact sums, one run of a function per key, and every
 * value put by {@code getAndPut} accounted for once.
 */
class EclipseLongDoubleConcurrentHashMapAtomicityTest {

    private static final int THREADS = 8;
    private static final int KEYS = 4;
    private static final int ROUNDS = 5000;
    private static final double MARKER = -1;
    private static final long WINDOW_MILLIS = 20;

    private static void runTogether(IntConsumer body) throws InterruptedException {
        final CountDownLatch start = new CountDownLatch(1);
        final List<Thread> threads = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            final int number = thread;
            final Thread worker = new Thread(() -> {
                awaitStart(start);
                body.accept(number);
            });
            threads.add(worker);
            worker.start();
        }
        start.countDown();
        for (Thread worker : threads) {
            worker.join();
        }
    }

    /**
     * Runs the function of one key: counts the run, then pauses. The pause holds open the window in which a
     * non-atomic implementation (check for absence, then put) lets every thread run the function; the atomic one runs
     * it once per key, so the pause costs one pause per key.
     */
    private static int slowValue(AtomicInteger runs, int key) {
        final int run = runs.incrementAndGet();
        try {
            Thread.sleep(WINDOW_MILLIS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted in the function of key " + key, interrupted);
        }
        return run * 100 + key;
    }

    private static void awaitStart(CountDownLatch start) {
        try {
            start.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted before the start", interrupted);
        }
    }

    @Test
    void addToValueSumsAreExact() throws InterruptedException {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        runTogether(number -> {
            for (int round = 0; round < ROUNDS; round++) {
                map.addToValue(round % KEYS, 1);
            }
        });
        for (int key = 0; key < KEYS; key++) {
            assertEquals(THREADS * ROUNDS / KEYS, map.get(key), "key " + key);
        }
    }

    @Test
    void theFunctionOfGetIfAbsentPutRunsOncePerKey() throws InterruptedException {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        final AtomicInteger[] runs = new AtomicInteger[KEYS];
        final double[][] answers = new double[THREADS][KEYS];
        for (int key = 0; key < KEYS; key++) {
            runs[key] = new AtomicInteger();
        }
        runTogether(number -> {
            for (int key = 0; key < KEYS; key++) {
                final int target = key;
                answers[number][key] = map.getIfAbsentPut(key, () -> slowValue(runs[target], target));
            }
        });
        for (int key = 0; key < KEYS; key++) {
            assertEquals(1, runs[key].get(), "runs of the function of key " + key);
            for (int number = 0; number < THREADS; number++) {
                assertEquals(100 + key, answers[number][key], "answer of thread " + number + " for key " + key);
            }
        }
    }

    @Test
    void everyValueOfGetAndPutIsReturnedOnceOrIsTheFinalValue() throws InterruptedException {
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        final List<Double> returned = Collections.synchronizedList(new ArrayList<>());
        runTogether(number -> {
            for (int round = 0; round < ROUNDS; round++) {
                returned.add(map.getAndPut(0, number * ROUNDS + round, MARKER));
            }
        });
        returned.add(map.get(0));
        final List<Double> expected = new ArrayList<>();
        expected.add(MARKER);
        for (double value = 0; value < THREADS * ROUNDS; value++) {
            expected.add(value);
        }
        Collections.sort(returned);
        Collections.sort(expected);
        assertEquals(expected, returned);
    }

    @Test
    void concurrentCallsOfValuesRemoveLeaveNoEntryWithTheValueAndTheOthersStay() throws InterruptedException {
        final int holders = 3;
        final double shared = 7;
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap();
        for (int key = 0; key < holders; key++) {
            map.put(key, shared);
        }
        map.put(holders, shared + 1);
        final AtomicInteger succeeded = new AtomicInteger();
        runTogether(number -> {
            if (map.values().remove(shared)) {
                succeeded.incrementAndGet();
            }
        });
        assertEquals(true, succeeded.get() >= 1, "at least one call removed entries");
        assertEquals(false, map.containsValue(shared), "an entry still holds the value");
        assertEquals(1, map.size(), "the entry of another value stays");
        assertEquals(shared + 1, map.get(holders), "the value of the other entry");
    }
}
