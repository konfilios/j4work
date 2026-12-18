package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.measurement.format.PrimitiveMapOperations;
import org.j4work.collections.measurement.format.UnsupportedOperations;
import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.PrimitiveMapBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the arms of {@link PrimitiveMapBenchmark}. The pairs are
 * {@code j4work/jdk} and {@code j4workLong/jdkLong} (the generated maps against the boxed JDK maps),
 * {@code j4work/fastutil} and {@code j4work/eclipse} (the non-concurrent floors, one thread only) and
 * {@code j4workLong/jctoolsLong} (the one concurrent third-party map). The expectation, reported and not a build gate:
 * {@code j4work/jdk} and {@code j4workLong/jdkLong} at most 1.00 on every lookup operation and on
 * {@code addAndGet}; the other operations and pairs, the steady-state operations {@code removeThenPut},
 * {@code replace}, {@code replaceIfEqual}, {@code compute} and {@code merge} included, are informational. An arm whose
 * library has no such operation does not run it ({@link UnsupportedOperations#MAP}): it is reported
 * as not run and has no ratio. The printed verdict is {@code ok}/{@code OVER} on the operations with an expectation and
 * empty elsewhere; no failure is raised.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code jdk,j4work,fastutil,eclipse,jdkLong,j4workLong,jctoolsLong}; {@code -} keeps the default), benchmark methods
 * (default all; {@code -} keeps the default), and {@code aa} to add an A/A control (a second fork of {@code j4work},
 * reported as {@code j4work/j4work}). The arms {@code fastutil} and {@code eclipse} are not thread-safe and are
 * dropped from every cell with more than one thread.
 */
public final class PrimitiveMapPairedRun implements PairedSuite {

    /**
     * The operations the run lists, the list of the results page ({@link PrimitiveMapOperations#NAMES}) with the
     * benchmark parameter of {@code putNew}: the rebuild of the map between invocations.
     */
    public static final String[] ALL_OPERATIONS = PrimitiveMapOperations.NAMES.stream()
            .map(operation -> operation.equals("putNew") ? "putNew:rebuild=true" : operation).toArray(String[]::new);

    /**
     * The operations whose expectation is at most 1.00; the other operations of the JDK pairs are informational.
     */
    private static final Map<String, Double> EXPECTED_AT_MOST_ONE = Map.of(
            "getHit", 1.00, "getHitDependent", 1.00, "getMiss", 1.00, "getMissDependent", 1.00, "addAndGet", 1.00);

    private static final String EXPECTATION_NOTE =
            "Expectation (reported, not a build gate): j4work/jdk and j4workLong/jdkLong at most 1.00 on every "
            + "lookup cell and on addAndGet; the other cells are informational.";

    @Override
    public String name() {
        return "primitive-map";
    }

    /**
     * The command {@code primitive-map} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        final int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        final int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(","))
                .mapToInt(Integer::parseInt).toArray();
        final List<String> arms = PairedRun.withControls(PairedRun.armsArgument(args,
                "jdk,j4work,fastutil,eclipse,jdkLong,j4workLong,jctoolsLong"), args, "j4work");
        final String[] operations = PairedRun.operationsArgument(args, ALL_OPERATIONS);
        PairedRun.run(PrimitiveMapBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.expected("j4work", "jdk", Double.NaN, Double.NaN, EXPECTED_AT_MOST_ONE),
                PairedRun.Ratio.expected("j4workLong", "jdkLong", Double.NaN, Double.NaN,
                        EXPECTED_AT_MOST_ONE),
                PairedRun.Ratio.reported("j4work", "fastutil"),
                PairedRun.Ratio.reported("j4work", "eclipse"),
                PairedRun.Ratio.reported("j4workLong", "jctoolsLong"),
                PairedRun.Ratio.reported("j4work", "j4work#2")), "primitive-map-paired.txt", EXPECTATION_NOTE,
                UnsupportedOperations.MAP);
    }
}
