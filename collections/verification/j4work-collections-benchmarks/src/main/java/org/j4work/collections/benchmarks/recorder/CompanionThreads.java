package org.j4work.collections.benchmarks.recorder;

import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * The threads that work beside the timed thread of a tail scenario. Each runs its step over and over, at least once,
 * until it is told to stop. {@link #start} returns only when every thread is running (a latch, not a sleep), so the
 * first timed operation happens beside all of them; {@link #stopAndJoin} stops them and waits for each, so no thread of
 * one run survives into the next, and a thread that failed fails the run with its own exception instead of dying
 * unnoticed. The threads are daemons only as a safety net: a run that returns has joined every one.
 */
final class CompanionThreads {

    private final String[] names;
    private final Thread[] threads;
    private final long[] steps;
    private final Throwable[] failures;
    private final CountDownLatch running;
    private volatile boolean stopRequested;

    private CompanionThreads(List<Runnable> work) {
        names = new String[work.size()];
        threads = new Thread[work.size()];
        steps = new long[work.size()];
        failures = new Throwable[work.size()];
        running = new CountDownLatch(work.size());
        for (int index = 0; index < threads.length; index++) {
            final int own = index;
            final Runnable step = work.get(index);
            names[index] = "tail-companion-" + index;
            threads[index] = new Thread(() -> loop(own, step), names[index]);
            threads[index].setDaemon(true);
        }
    }

    /**
     * Starts one thread per step and returns when all of them are running.
     */
    static CompanionThreads start(List<Runnable> work) {
        final CompanionThreads companions = new CompanionThreads(work);
        for (final Thread thread : companions.threads) {
            thread.start();
        }
        try {
            companions.running.await();
        } catch (InterruptedException interrupted) {
            companions.joinAll();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while the companion threads were starting", interrupted);
        }
        return companions;
    }

    private void loop(int index, Runnable step) {
        long done = 0;
        try {
            running.countDown();
            do {
                step.run();
                done++;
            } while (!stopRequested);
        } catch (RuntimeException | Error failure) {
            failures[index] = failure;
        } finally {
            steps[index] = done;
        }
    }

    /**
     * Stops every thread and waits for it. The steps each completed, in the order of the work list; an exception that
     * ended a thread is rethrown as the cause of an {@link IllegalStateException} that names the thread.
     */
    long[] stopAndJoin() {
        stopRequested = true;
        joinAll();
        for (int index = 0; index < failures.length; index++) {
            if (failures[index] != null) {
                throw new IllegalStateException(names[index] + " failed: " + failures[index], failures[index]);
            }
        }
        return steps.clone();
    }

    /**
     * Stops every thread and waits for it, for a run that ended in an exception of its own: no thread is left.
     */
    void abandon() {
        stopRequested = true;
        joinAll();
    }

    private void joinAll() {
        boolean interrupted = false;
        for (final Thread thread : threads) {
            boolean joined = false;
            while (!joined) {
                try {
                    thread.join();
                    joined = true;
                } catch (InterruptedException interrupt) {
                    interrupted = true;
                }
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * The threads, for a test that proves none of them is left alive.
     */
    List<Thread> threads() {
        return List.of(threads);
    }
}
