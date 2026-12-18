package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.InterfaceCallBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the arms of {@link InterfaceCallBenchmark}: the same call
 * ({@code get} and {@code put} of the int-keyed map, {@code contains} of the int set) through a variable declared as
 * the class ({@code class}) and through a variable declared as the interface ({@code interface}). Both ratios are
 * reported and neither is a build gate: {@code interface/class} is the cost of the interface, {@code class/class#2} is
 * the A/A control that shows how far two forks of the same arm differ.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code class,interface}; {@code -} keeps the default), benchmark methods (default all; {@code -} keeps the default),
 * and {@code aa} to add an A/A control (a second fork of {@code class}, reported as {@code class/class#2}).
 */
public class InterfaceCallPairedRun implements PairedSuite {

    private static final String[] ALL_OPERATIONS = {"mapGet", "mapPut", "setContains"};

    private static final String NOTE =
            "Reported, not a build gate: interface/class is the cost of calling through the interface type. Only one "
            + "implementation of each interface is loaded in this run, so a call site that sees several "
            + "implementations is not measured.";

    @Override
    public String name() {
        return "interface-call";
    }

    /**
     * The command {@code interface-call} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(PairedRun.armsArgument(args, "class,interface"), args,
                "class");
        final String[] operations = PairedRun.operationsArgument(args, ALL_OPERATIONS);
        PairedRun.run(InterfaceCallBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.reported("interface", "class"),
                PairedRun.Ratio.reported("class", "class#2")), "interface-call-paired.txt", NOTE);
    }
}
