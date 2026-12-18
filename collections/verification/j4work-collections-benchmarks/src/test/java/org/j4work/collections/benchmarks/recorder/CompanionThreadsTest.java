package org.j4work.collections.benchmarks.recorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class CompanionThreadsTest {

    @Test
    void everyThreadRunsItsStepUntilStoppedAndIsJoinedWhenStopAndJoinReturns() {
        final AtomicLong first = new AtomicLong();
        final AtomicLong second = new AtomicLong();
        final CompanionThreads companions = CompanionThreads.start(List.of(first::incrementAndGet,
                second::incrementAndGet));

        final long[] steps = companions.stopAndJoin();

        assertEquals(2, steps.length);
        assertEquals(first.get(), steps[0], "the steps the thread reports are the steps it ran");
        assertEquals(second.get(), steps[1]);
        assertTrue(steps[0] >= 1 && steps[1] >= 1);
        for (final Thread thread : companions.threads()) {
            assertFalse(thread.isAlive(), thread.getName());
        }
    }

    @Test
    void aStepRunsAtLeastOnceEvenWhenTheStopComesAtOnce() {
        final AtomicLong ran = new AtomicLong();

        final long[] steps = CompanionThreads.start(List.of(ran::incrementAndGet)).stopAndJoin();

        assertTrue(steps[0] >= 1);
        assertEquals(ran.get(), steps[0]);
    }

    @Test
    void startReturnsWithEveryThreadStartedAndStopAndJoinWaitsForAStepThatIsStillRunning() throws Exception {
        final CountDownLatch release = new CountDownLatch(1);
        final CountDownLatch inStep = new CountDownLatch(2);
        final Runnable blocked = () -> {
            inStep.countDown();
            try {
                release.await();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(interrupted);
            }
        };
        final CompanionThreads companions = CompanionThreads.start(List.of(blocked, blocked));

        inStep.await();
        for (final Thread thread : companions.threads()) {
            assertTrue(thread.isAlive(), thread.getName());
        }
        release.countDown();
        companions.stopAndJoin();

        for (final Thread thread : companions.threads()) {
            assertFalse(thread.isAlive(), thread.getName());
        }
    }

    @Test
    void aThreadThatFailedFailsTheRunWithItsOwnExceptionAndTheOthersAreStillJoined() {
        final UnsupportedOperationException boom = new UnsupportedOperationException("boom");
        final AtomicLong healthy = new AtomicLong();
        final CompanionThreads companions = CompanionThreads.start(List.of(healthy::incrementAndGet, () -> {
            throw boom;
        }));

        final IllegalStateException failure = assertThrows(IllegalStateException.class, companions::stopAndJoin);

        assertSame(boom, failure.getCause());
        assertTrue(failure.getMessage().contains("tail-companion-1") && failure.getMessage().contains("boom"),
                failure.getMessage());
        for (final Thread thread : companions.threads()) {
            assertFalse(thread.isAlive(), thread.getName());
        }
    }

    @Test
    void abandonJoinsEveryThreadAndSaysNothingOfAFailure() {
        final CompanionThreads companions = CompanionThreads.start(List.of(() -> {
            throw new IllegalStateException("ignored");
        }, new AtomicLong()::incrementAndGet));

        companions.abandon();

        for (final Thread thread : companions.threads()) {
            assertFalse(thread.isAlive(), thread.getName());
        }
    }
}
