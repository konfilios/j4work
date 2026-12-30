package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.sorted.SkipListViewWalkBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the arms of {@link SkipListViewWalkBenchmark}: a walk over
 * the same part of a skip list by the range operation with two bounds ({@code operation}) and through a range view with
 * the same bounds ({@code view}), for the long set, the long-to-long map and the long-to-object map. The ratio
 * {@code view/operation} is expected within its limit, and {@code operation/operation#2} is the A/A control that shows
 * how far two forks of the same arm differ.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code operation,view}; {@code -} keeps the default), benchmark methods (default all; {@code -} keeps the default),
 * and {@code aa} to add an A/A control (a second fork of {@code operation}, reported as
 * {@code operation/operation#2}).
 */
public class SkipListViewWalkPairedRun implements PairedSuite {

    /**
     * The highest {@code view/operation} ratio expected at one thread.
     */
    private static final double LIMIT_ONE_THREAD = 1.02;

    /**
     * The highest {@code view/operation} ratio expected at more threads.
     */
    private static final double LIMIT_MANY_THREADS = 1.05;

    private static final String[] ALL_OPERATIONS = {"setWalk", "primitiveMapWalk", "objectMapWalk"};

    private static final String NOTE =
            "view/operation is the time of a walk through a range view, the making of the view included, over the time "
            + "of the range operation with the same bounds. Its limit is judged only on a quiet host, with the control "
            + "operation/operation#2 beside it; it is not a build gate.";

    @Override
    public String name() {
        return "skiplist-view-walk";
    }

    /**
     * The command {@code skiplist-view-walk} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(PairedRun.armsArgument(args, "operation,view"), args,
                "operation");
        final String[] operations = PairedRun.operationsArgument(args, ALL_OPERATIONS);
        PairedRun.run(SkipListViewWalkBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.expected("view", "operation", LIMIT_ONE_THREAD, LIMIT_MANY_THREADS),
                PairedRun.Ratio.reported("operation", "operation#2")), "skiplist-view-walk-paired.txt", NOTE);
    }
}
