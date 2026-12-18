package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.PrimitiveCollectBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the arms of {@link PrimitiveCollectBenchmark}: collecting
 * distinct int keys into a concurrent map of key to the same key as a {@code long} with the JDK's
 * {@code Collectors.toConcurrentMap} ({@code jdkToConcurrentMap}), with the primitive collector on the boxed parallel
 * stream ({@code objectCollector}), with the primitive collector on a parallel int stream ({@code primitiveCollector})
 * and with a loop of {@code put} on one thread ({@code putLoop}), at 10,000 and at 1,000,000 keys. The ratios of the
 * other arms to {@code jdkToConcurrentMap} are reported and none is a build gate; {@code jdkToConcurrentMap} against
 * {@code jdkToConcurrentMap#2} is the A/A control that shows how far two forks of the same arm differ.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1}), arms (default all four;
 * {@code -} keeps the default), benchmark methods (default all; {@code -} keeps the default, and each method runs at
 * both sizes), and {@code aa} to add an A/A control (a second fork of {@code jdkToConcurrentMap}).
 */
public class PrimitiveCollectPairedRun implements PairedSuite {

    private static final String[] ALL_OPERATIONS = {"collectMap"};

    private static final String[] SIZES = {"10000", "1000000"};

    private static final String NOTE =
            "Reported, not a build gate: each ratio is the time of the arm over the time of the JDK's "
            + "toConcurrentMap collecting the same keys, so a value below 1 is faster than the JDK. The three "
            + "collector arms run a parallel stream on the common fork-join pool of the host; putLoop uses one "
            + "thread.";

    @Override
    public String name() {
        return "primitive-collect";
    }

    /**
     * The command {@code primitive-collect} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(
                PairedRun.armsArgument(args, "jdkToConcurrentMap,objectCollector,primitiveCollector,putLoop"),
                args, "jdkToConcurrentMap");
        final String[] operations = Arrays.stream(PairedRun.operationsArgument(args, ALL_OPERATIONS))
                .flatMap(operation -> Arrays.stream(SIZES).map(size -> operation + ":size=" + size))
                .toArray(String[]::new);
        PairedRun.run(PrimitiveCollectBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.reported("objectCollector", "jdkToConcurrentMap"),
                PairedRun.Ratio.reported("primitiveCollector", "jdkToConcurrentMap"),
                PairedRun.Ratio.reported("putLoop", "jdkToConcurrentMap"),
                PairedRun.Ratio.reported("jdkToConcurrentMap", "jdkToConcurrentMap#2")),
                "primitive-collect-paired.txt", NOTE);
    }
}
