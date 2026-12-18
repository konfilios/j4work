package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.PrimitiveStreamBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the arms of {@link PrimitiveStreamBenchmark}: adding up
 * the elements of an int set and the keys and the values of an int-to-double map through the primitive iterator
 * ({@code iterator}), the {@code forEach} of the class ({@code forEach}), the spliterator of the set traversed
 * directly ({@code directSpliterator}), the spliterator of the stream traversed directly ({@code spliterator}), the
 * stream with a {@code forEach} and no summation stage ({@code streamForEach}), the enhanced primitive stream
 * ({@code stream}) and the parallel stream ({@code parallelStream}), each at 10,000 and at 1,000,000 entries; the
 * operation {@code jdkSetSum} does the same for the key set of the JDK's {@code ConcurrentHashMap}. The ratios of the
 * other arms to {@code iterator} are reported and none is a build
 * gate; {@code iterator/iterator#2} is the A/A control that shows how far two forks of the same arm differ.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1}), arms (default all seven;
 * {@code -} keeps the default), benchmark methods (default all; {@code -} keeps the default, and each method runs at
 * both sizes), and {@code aa} to add an A/A control (a second fork of {@code iterator}).
 */
public class PrimitiveStreamPairedRun implements PairedSuite {

    private static final String[] ALL_OPERATIONS = {"setSum", "mapKeySum", "mapValueSum", "jdkSetSum"};

    private static final String[] SIZES = {"10000", "1000000"};

    private static final String NOTE =
            "Reported, not a build gate: each ratio is the time of the arm over the time of the primitive iterator "
            + "visiting the same contents on one thread, so a value below 1 is faster than the iterator. The parallel "
            + "stream uses the common fork-join pool of the host.";

    @Override
    public String name() {
        return "primitive-stream";
    }

    /**
     * The command {@code primitive-stream} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(
                PairedRun.armsArgument(args,
                        "iterator,forEach,directSpliterator,spliterator,streamForEach,stream,parallelStream"),
                args, "iterator");
        final String[] operations = Arrays.stream(PairedRun.operationsArgument(args, ALL_OPERATIONS))
                .flatMap(operation -> Arrays.stream(SIZES).map(size -> operation + ":size=" + size))
                .toArray(String[]::new);
        PairedRun.run(PrimitiveStreamBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.reported("stream", "iterator"),
                PairedRun.Ratio.reported("forEach", "iterator"),
                PairedRun.Ratio.reported("spliterator", "iterator"),
                PairedRun.Ratio.reported("directSpliterator", "iterator"),
                PairedRun.Ratio.reported("streamForEach", "iterator"),
                PairedRun.Ratio.reported("parallelStream", "iterator"),
                PairedRun.Ratio.reported("iterator", "iterator#2")), "primitive-stream-paired.txt", NOTE);
    }
}
