package org.j4work.collections.benchmarks.cli.paired.suite;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.PrimitiveMapBenchmark;
import org.j4work.collections.benchmarks.subject.FastutilAdapterMapArmProvider;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the cost of the fastutil adapter layer: the arms
 * {@code j4work} ({@code IntIntConcurrentHashMap}), {@code fastutilAdapter} (the fastutil adapter over the same map,
 * held by fastutil's {@code Int2IntMap}) and {@code fastutilSynchronized} (fastutil's own map behind its synchronized
 * wrapper) of {@link PrimitiveMapBenchmark}, in the same loops. The expectation, reported and not a build gate:
 * {@code fastutilAdapter/j4work} at most 1.05 on every operation, at one thread and at four.
 * {@code fastutilAdapter/fastutilSynchronized} and {@code j4work/j4work#2} (the A/A control) are reported; so are
 * {@code fastutilAdapterDirect/j4work} and {@code fastutilAdapter/fastutilAdapterDirect}, which print a row only when
 * {@code --arms} names the arm {@code fastutilAdapterDirect} (the adapter held by its concrete class). The operations
 * that fastutil's maps do not have unboxed are not run for the fastutil arms
 * ({@link FastutilAdapterMapArmProvider#unsupportedOperations()}).
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code j4work,fastutilAdapter,fastutilSynchronized}; {@code -} keeps the default), benchmark methods (default all;
 * {@code -} keeps the default), and {@code aa} to add an A/A control (a second fork of {@code j4work}, reported as
 * {@code j4work/j4work}).
 */
public class FastutilAdapterPairedRun implements PairedSuite {

    private static final double LIMIT = 1.05;

    private static final String EXPECTATION_NOTE =
            "Expectation (reported, not a build gate): fastutilAdapter/j4work at most 1.05 on every operation, at one "
            + "thread and at four; the other ratios are informational. The counter is mergeInt(key, 1, sum) for "
            + "fastutilAdapter and fastutilSynchronized, which hold fastutil's interface type, and addTo for "
            + "fastutilAdapterDirect, which holds the class.";

    @Override
    public String name() {
        return "fastutil-adapter";
    }

    /**
     * The command {@code fastutil-adapter} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(PairedRun.armsArgument(args,
                "j4work,fastutilAdapter,fastutilSynchronized"), args, "j4work");
        final String[] operations = PairedRun.operationsArgument(args, PrimitiveMapPairedRun.ALL_OPERATIONS);
        PairedRun.run(PrimitiveMapBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.expected("fastutilAdapter", "j4work", LIMIT, LIMIT),
                PairedRun.Ratio.reported("fastutilAdapter", "fastutilSynchronized"),
                PairedRun.Ratio.reported("fastutilAdapterDirect", "j4work"),
                PairedRun.Ratio.reported("fastutilAdapter", "fastutilAdapterDirect"),
                PairedRun.Ratio.reported("j4work", "j4work#2")), "fastutil-adapter-paired.txt", EXPECTATION_NOTE,
                FastutilAdapterMapArmProvider.unsupportedOperations());
    }
}
