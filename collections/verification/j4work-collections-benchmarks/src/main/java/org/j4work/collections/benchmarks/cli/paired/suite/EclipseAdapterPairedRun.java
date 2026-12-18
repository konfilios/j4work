package org.j4work.collections.benchmarks.cli.paired.suite;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.cli.paired.suite.PairedSuite;
import org.j4work.collections.benchmarks.cli.paired.suite.PrimitiveMapPairedRun;
import org.j4work.collections.benchmarks.subject.EclipseAdapterMapArmProvider;
import org.j4work.collections.benchmarks.jmh.map.PrimitiveMapBenchmark;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the cost of the Eclipse adapter layer: the arms
 * {@code j4work} ({@code IntIntConcurrentHashMap}), {@code adapter} (the Eclipse adapter over the same map) and
 * {@code eclipseSynchronized} (Eclipse's own map, synchronized) of {@link PrimitiveMapBenchmark}, in the same loops.
 * The expectation, reported and not a build gate: {@code adapter/j4work} at most 1.05 on every operation, at one thread
 * and at four. {@code adapter/eclipseSynchronized} and {@code j4work/j4work#2} (the A/A control) are reported; so are
 * {@code adapterDirect/j4work} and {@code adapter/adapterDirect}, which print a row only when {@code --arms} names the
 * arm {@code adapterDirect} (the adapter held by its concrete class). The operations that Eclipse's maps do not have
 * are not run for the Eclipse arms ({@link EclipseAdapterMapArmProvider#unsupportedOperations()}).
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code j4work,adapter,eclipseSynchronized}; {@code -} keeps the default), benchmark methods (default all; {@code -}
 * keeps the default), and {@code aa} to add an A/A control (a second fork of {@code j4work}, reported as
 * {@code j4work/j4work}).
 */
public class EclipseAdapterPairedRun implements PairedSuite {

    private static final double LIMIT = 1.05;

    private static final String EXPECTATION_NOTE =
            "Expectation (reported, not a build gate): adapter/j4work at most 1.05 on every operation, at one thread "
            + "and at four; the other ratios are informational.";

    @Override
    public String name() {
        return "eclipse-adapter";
    }

    /**
     * The command {@code eclipse-adapter} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(PairedRun.armsArgument(args,
                "j4work,adapter,eclipseSynchronized"), args, "j4work");
        final String[] operations = PairedRun.operationsArgument(args, PrimitiveMapPairedRun.ALL_OPERATIONS);
        PairedRun.run(PrimitiveMapBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.expected("adapter", "j4work", LIMIT, LIMIT),
                PairedRun.Ratio.reported("adapter", "eclipseSynchronized"),
                PairedRun.Ratio.reported("adapterDirect", "j4work"),
                PairedRun.Ratio.reported("adapter", "adapterDirect"),
                PairedRun.Ratio.reported("j4work", "j4work#2")), "eclipse-adapter-paired.txt", EXPECTATION_NOTE,
                EclipseAdapterMapArmProvider.unsupportedOperations());
    }
}
