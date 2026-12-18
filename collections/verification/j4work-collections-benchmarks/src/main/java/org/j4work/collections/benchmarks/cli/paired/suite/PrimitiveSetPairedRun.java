package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.set.PrimitiveSetBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the arms of {@link PrimitiveSetBenchmark}. The pairs are
 * {@code j4work/jdk} and {@code j4workLong/jdkLong} (the generated sets against the boxed JDK key sets),
 * {@code j4work/jctools} (the one concurrent third-party set), and {@code j4work/fastutil} and
 * {@code j4work/eclipse} (the non-concurrent floors, one thread only). The expectation, reported and not a build gate:
 * {@code j4work/jdk} at most 1.00 on the contains cells; the other cells and pairs are informational. The printed
 * verdict is {@code ok}/{@code OVER} on those cells and empty elsewhere; no failure is raised.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code jdk,j4work,fastutil,eclipse,jctools,jdkLong,j4workLong}; {@code -} keeps the default), benchmark methods
 * (default all; {@code -} keeps the default), and {@code aa} to add an A/A control (a second fork of {@code j4work},
 * reported as {@code j4work/j4work}). The arms {@code fastutil} and {@code eclipse} are not thread-safe and are
 * dropped from every cell with more than one thread.
 */
public final class PrimitiveSetPairedRun implements PairedSuite {

    private static final String[] ALL_OPERATIONS = {
        "containsHit", "containsHitDependent", "containsMiss", "containsMissDependent", "addExisting", "addNew",
        "removePresent"};

    /**
     * The cells whose expectation is at most 1.00.
     */
    private static final Map<String, Double> EXPECTED_AT_MOST_ONE = Map.of(
            "containsHit", 1.00, "containsMiss", 1.00, "containsHitDependent", 1.00, "containsMissDependent", 1.00);

    private static final String EXPECTATION_NOTE =
            "Expectation (reported, not a build gate): j4work/jdk at most 1.00 on the contains cells; the other "
            + "cells are informational.";

    @Override
    public String name() {
        return "primitive-set";
    }

    /**
     * The command {@code primitive-set} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(PairedRun.armsArgument(args,
                "jdk,j4work,fastutil,eclipse,jctools,jdkLong,j4workLong"), args, "j4work");
        final String[] operations = PairedRun.operationsArgument(args, ALL_OPERATIONS);
        PairedRun.run(PrimitiveSetBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.expected("j4work", "jdk", Double.NaN, Double.NaN, EXPECTED_AT_MOST_ONE),
                PairedRun.Ratio.reported("j4workLong", "jdkLong"),
                PairedRun.Ratio.reported("j4work", "jctools"),
                PairedRun.Ratio.reported("j4work", "fastutil"),
                PairedRun.Ratio.reported("j4work", "eclipse"),
                PairedRun.Ratio.reported("j4work", "j4work#2")), "primitive-set-paired.txt", EXPECTATION_NOTE);
    }
}
