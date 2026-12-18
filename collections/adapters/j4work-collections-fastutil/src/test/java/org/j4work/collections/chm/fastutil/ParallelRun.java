package org.j4work.collections.chm.fastutil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.IntConsumer;

/**
 * Runs the same body on several threads that all start together, as the concurrency tests of the adapters need it: a
 * failure in any thread, an assertion included, fails the caller with that failure as its cause. The body is not tied
 * to a key or a value type, so one copy serves every combination.
 */
public class ParallelRun {

    private static final long TIMEOUT_SECONDS = 120;

    private ParallelRun() {
    }

    /**
     * Runs {@code body} once on each of {@code threadCount} threads, given the index of its thread, and returns when
     * all are done.
     *
     * @param threadCount the number of threads
     * @param body what each thread does, called with the index of the thread
     */
    public static void run(int threadCount, IntConsumer body) {
        final CountDownLatch ready = new CountDownLatch(threadCount);
        final CountDownLatch start = new CountDownLatch(1);
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        try {
            final List<Future<?>> futures = new ArrayList<>();
            for (int index = 0; index < threadCount; index++) {
                final int threadIndex = index;
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    awaitStart(start);
                    body.accept(threadIndex);
                }));
            }
            ready.await();
            start.countDown();
            for (final Future<?> future : futures) {
                future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            }
        } catch (ExecutionException failure) {
            throw new AssertionError("a thread failed", failure.getCause());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new AssertionError("interrupted while the threads ran", interrupted);
        } catch (TimeoutException timeout) {
            throw new AssertionError("the threads did not finish in " + TIMEOUT_SECONDS + " seconds", timeout);
        } finally {
            pool.shutdownNow();
        }
    }

    private static void awaitStart(CountDownLatch start) {
        try {
            start.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new AssertionError("interrupted before the start", interrupted);
        }
    }
}
