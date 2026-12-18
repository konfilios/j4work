package org.j4work.collections.benchmarks.recorder;

import org.j4work.collections.benchmarks.jmh.scorecard.ScorecardChain;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.benchmarks.subject.TimeInputData;
import org.j4work.collections.benchmarks.subject.TimedContainer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntConsumer;

/**
 * One run of an "under snapshots" tail scenario ({@link TailScenario#snapshotter()}): the timed thread does what the
 * scenario of the same shape does ({@link TailLatencyRun#record}) while a snapshotter takes snapshots of the same
 * container and, for the four-thread scenario, three untimed writers churn it on keys of their own. The other threads
 * are running before the first timed operation and are joined after the last, inside the run.
 *
 * <p>The timed region is exactly that of the plain scenario: for growth one {@code putExisting} of the slot into the
 * empty container, for churn one {@code putAndRemove} of an absent key followed by the chain's advance. The four-thread
 * churn takes its key from the chain's lane (thread 0 of 4) so that the four threads never touch the same key; with
 * one thread the lane slot is the chain's index, as in {@code tailSteadyChurn}.
 */
final class UnderSnapshotsRun {

    private UnderSnapshotsRun() {
    }

    /**
     * Records {@code operations} timed operations of the scenario on the container, beside its other threads.
     *
     * @param container  empty for a growth scenario, holding every present key of the input data for a churn scenario
     * @param population the size class's fill level, a power of two
     */
    static TailLatencyRun.Run run(TailScenario scenario, TimedContainer container, TimeInputData inputData,
            int population, int operations, long[] buffer) {
        final Snapshotter snapshotter = new Snapshotter(container, System::nanoTime);
        final List<Runnable> work = new ArrayList<>();
        work.add(snapshotter);
        final int lanes = scenario.writers() + 1;
        for (int lane = 1; lane < lanes; lane++) {
            work.add(churn(container, inputData, chain(population, lane, lanes)));
        }
        final IntConsumer timed = scenario.growth()
                ? slot -> container.putExisting(inputData.present(), slot)
                : churn(container, inputData, chain(population, 0, lanes));
        final CompanionThreads companions = CompanionThreads.start(work);
        final AtomicReference<long[]> stepsDone = new AtomicReference<>();
        final TailLatencyRun.RunStatistics statistics;
        try {
            statistics = TailLatencyRun.record(operations, timed, System::nanoTime, buffer,
                    () -> stepsDone.set(companions.stopAndJoin()));
        } catch (RuntimeException | Error failure) {
            companions.abandon();
            throw failure;
        }
        final long[] steps = stepsDone.get();
        long writerOperations = 0;
        for (int index = 1; index < steps.length; index++) {
            writerOperations += steps[index];
        }
        return new TailLatencyRun.Run(statistics, SnapshotReport.of(snapshotter.sortedLatencies(), writerOperations));
    }

    private static ScorecardChain chain(int population, int lane, int lanes) {
        final ScorecardChain chain = new ScorecardChain();
        chain.configure(population, lane, lanes);
        return chain;
    }

    /**
     * One put-and-remove pair of an absent key of the chain's lane, then the chain's advance.
     */
    private static ChurnStep churn(TimedContainer container, TimeInputData inputData, ScorecardChain chain) {
        return new ChurnStep(container, inputData, chain);
    }

    /**
     * The churn of the timed thread and of a writer: one pair per call, as {@code tailSteadyChurn}.
     */
    private record ChurnStep(TimedContainer container, TimeInputData inputData, ScorecardChain chain)
            implements Runnable, IntConsumer {

        @Override
        public void run() {
            chain.advance(container.putAndRemove(inputData.absent(), chain.laneSlot()) ? 0 : 1);
        }

        @Override
        public void accept(int number) {
            run();
        }
    }
}
