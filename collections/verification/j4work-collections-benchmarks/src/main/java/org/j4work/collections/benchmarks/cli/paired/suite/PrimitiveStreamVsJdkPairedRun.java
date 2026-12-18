package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.PrimitiveStreamSumBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the arms of {@link PrimitiveStreamSumBenchmark}: adding up
 * the elements of a set of distinct ints through its sequential stream, for the key set of the JDK's
 * {@code ConcurrentHashMap} of boxed integers ({@code jdkBoxed}) and for the primitive set
 * ({@code primitive}), at 10,000 and at 1,000,000 elements. The ratio of {@code primitive} to {@code jdkBoxed} is
 * reported and is no build gate; {@code jdkBoxed} against {@code jdkBoxed#2} is the A/A control that shows how far two
 * forks of the same arm differ.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1}), arms (default both;
 * {@code -} keeps the default), benchmark methods (default all; {@code -} keeps the default, and each method runs at
 * both sizes), and {@code aa} to add an A/A control (a second fork of {@code jdkBoxed}).
 */
public class PrimitiveStreamVsJdkPairedRun implements PairedSuite {

    private static final String[] ALL_OPERATIONS = {"streamSum"};

    private static final String[] SIZES = {"10000", "1000000"};

    private static final String NOTE =
            "Reported, not a build gate: the ratio is the time of the primitive set's sequential stream summed over "
            + "the time of the JDK key set's sequential stream summed, so a value below 1 is faster than the JDK.";

    @Override
    public String name() {
        return "primitive-stream-vs-jdk";
    }

    /**
     * The command {@code primitive-stream-vs-jdk} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(
                PairedRun.armsArgument(args, "jdkBoxed,primitive"), args, "jdkBoxed");
        final String[] operations = Arrays.stream(PairedRun.operationsArgument(args, ALL_OPERATIONS))
                .flatMap(operation -> Arrays.stream(SIZES).map(size -> operation + ":size=" + size))
                .toArray(String[]::new);
        PairedRun.run(PrimitiveStreamSumBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.reported("primitive", "jdkBoxed"),
                PairedRun.Ratio.reported("jdkBoxed", "jdkBoxed#2")),
                "primitive-stream-vs-jdk-paired.txt", NOTE);
    }
}
