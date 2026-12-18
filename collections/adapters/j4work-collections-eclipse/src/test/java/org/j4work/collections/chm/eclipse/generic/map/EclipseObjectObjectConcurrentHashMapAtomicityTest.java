package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;
import org.junit.jupiter.api.Test;

/**
 * What the base's atomic operations give through the interface: exact sums for {@code updateValue}, one run of the
 * function of {@code getIfAbsentPut} per key, and one winner of {@code putIfAbsent} per key.
 */
class EclipseObjectObjectConcurrentHashMapAtomicityTest {

    private static final int THREADS = 8;
    private static final int KEYS = 4;
    private static final int ROUNDS = 5000;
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

    private static void awaitStart(CountDownLatch start) {
        try {
            start.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted before the start", interrupted);
        }
    }

    /**
     * Runs the function of one key: counts the run, then pauses. The pause holds open the window in which a
     * non-atomic implementation (check for absence, then put) lets every thread run the function; the atomic one runs
     * it once per key, so the pause costs one pause per key.
     */
    private static Integer slowValue(AtomicInteger runs, int key) {
        final int run = runs.incrementAndGet();
        try {
            Thread.sleep(WINDOW_MILLIS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted in the function of key " + key, interrupted);
        }
        return run * 100 + key;
    }

    @Test
    void updateValueSumsAreExact() throws InterruptedException {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        runTogether(number -> {
            for (int round = 0; round < ROUNDS; round++) {
                map.updateValue(round % KEYS, () -> 0, each -> each + 1);
            }
        });
        for (int key = 0; key < KEYS; key++) {
            assertEquals(THREADS * ROUNDS / KEYS, map.get(key), "key " + key);
        }
    }

    @Test
    void theFunctionOfGetIfAbsentPutRunsOncePerKey() throws InterruptedException {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        final AtomicInteger[] runs = new AtomicInteger[KEYS];
        final Integer[][] answers = new Integer[THREADS][KEYS];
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
    void putIfAbsentHasExactlyOneWinnerPerKey() throws InterruptedException {
        final EclipseObjectObjectConcurrentHashMap<Integer, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        final AtomicInteger[] winners = new AtomicInteger[KEYS];
        for (int key = 0; key < KEYS; key++) {
            winners[key] = new AtomicInteger();
        }
        runTogether(number -> {
            for (int key = 0; key < KEYS; key++) {
                if (map.putIfAbsent(key, number) == null) {
                    winners[key].incrementAndGet();
                }
            }
        });
        for (int key = 0; key < KEYS; key++) {
            assertEquals(1, winners[key].get(), "winners of key " + key);
        }
        assertEquals(KEYS, map.size());
    }
}
