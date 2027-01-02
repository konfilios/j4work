package org.j4work.collections.benchmarks.cli.paired.suite;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.sorted.FastutilSortedAdapterBenchmark;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the cost of the fastutil sorted adapters: the arms
 * {@code j4work} (the library's long-to-long skip list map and long skip list set), {@code fastutilSortedAdapter} (the
 * fastutil adapters over them, held by fastutil's sorted interfaces) and {@code fastutilSynchronized} (fastutil's own
 * tree map and tree set behind its synchronized wrappers) of {@link FastutilSortedAdapterBenchmark}. The expectation,
 * reported and not a build gate: {@code fastutilSortedAdapter/j4work} at most 1.05 on every operation, at one thread
 * and at four. {@code fastutilSortedAdapter/fastutilSynchronized} and {@code j4work/j4work#2} (the A/A control) are
 * reported.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code j4work,fastutilSortedAdapter,fastutilSynchronized}; {@code -} keeps the default), benchmark methods (default
 * all; {@code -} keeps the default), and {@code aa} to add an A/A control (a second fork of {@code j4work}, reported as
 * {@code j4work/j4work}).
 */
public class FastutilSortedAdapterPairedRun implements PairedSuite {

    /**
     * The highest {@code fastutilSortedAdapter/j4work} ratio expected.
     */
    private static final double LIMIT = 1.05;

    private static final String[] ALL_OPERATIONS = {
        "mapGetHit", "mapGetMiss", "mapRemoveThenPut", "mapRangeWalk", "setRangeWalk"};

    private static final String NOTE =
            "Expectation (reported, not a build gate): fastutilSortedAdapter/j4work at most 1.05 on every operation, "
            + "at one thread and at four; the other ratios are informational. In the range walks that ratio is "
            + "everything the adapter adds over the cursor it is built on, the view included; a user of the library's "
            + "own classes walks a range with forEach of the range view, which is not compared here.";

    @Override
    public String name() {
        return "fastutil-sorted-adapter";
    }

    /**
     * The command {@code fastutil-sorted-adapter} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(PairedRun.armsArgument(args,
                "j4work,fastutilSortedAdapter,fastutilSynchronized"), args, "j4work");
        final String[] operations = PairedRun.operationsArgument(args, ALL_OPERATIONS);
        PairedRun.run(FastutilSortedAdapterBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.expected("fastutilSortedAdapter", "j4work", LIMIT, LIMIT),
                PairedRun.Ratio.reported("fastutilSortedAdapter", "fastutilSynchronized"),
                PairedRun.Ratio.reported("j4work", "j4work#2")), "fastutil-sorted-adapter-paired.txt", NOTE);
    }
}
