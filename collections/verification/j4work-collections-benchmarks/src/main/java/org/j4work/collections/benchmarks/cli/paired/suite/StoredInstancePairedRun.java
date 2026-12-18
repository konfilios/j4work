package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.set.StoredInstanceBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the arms of {@link StoredInstanceBenchmark}: the three
 * stored-instance operations of the generic set ({@code findElement}, {@code addElementOrGet},
 * {@code removeElementAndGet}) against the boolean operations of the same set. The expectation, reported and not a
 * build gate: {@code stored/set} at most 1.05 on every operation, at one thread and at four, except
 * {@code findHitDependent}, which is reported only: there the next index is computed from the instance found, a data
 * dependence that the boolean answer of the {@code set} arm does not have, so the two arms do not run the same loop.
 * {@code stored/jdk} (the JDK map used as a pool, which has that dependence too) and {@code set/set#2} (the A/A
 * control) are reported.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code jdk,set,stored}; {@code -} keeps the default), benchmark methods (default all; {@code -} keeps the default),
 * and {@code aa} to add an A/A control (a second fork of {@code set}, reported as {@code set/set}).
 */
public final class StoredInstancePairedRun implements PairedSuite {

    private static final double LIMIT = 1.05;

    private static final String[] ALL_OPERATIONS = {
        "findHit", "findHitDependent", "findMiss", "findMissDependent", "addPresent", "addNew", "removePresent"};

    private static final String EXPECTATION_NOTE =
            "Expectation (reported, not a build gate): stored/set at most 1.05 on every operation but "
            + "findHitDependent, at one thread and at four; the other ratios are informational.";

    @Override
    public String name() {
        return "stored-instance";
    }

    /**
     * The command {@code stored-instance} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(PairedRun.armsArgument(args, "jdk,set,stored"), args, "set");
        final String[] operations = PairedRun.operationsArgument(args, ALL_OPERATIONS);
        PairedRun.run(StoredInstanceBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.expected("stored", "set", LIMIT, LIMIT).withDiagnostic("findHitDependent"),
                PairedRun.Ratio.reported("stored", "jdk"),
                PairedRun.Ratio.reported("set", "set#2")), "stored-instance-paired.txt", EXPECTATION_NOTE);
    }
}
