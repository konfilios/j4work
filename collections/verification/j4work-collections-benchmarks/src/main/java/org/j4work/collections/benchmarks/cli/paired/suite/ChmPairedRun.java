package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.ChmBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the {@code ConcurrentHashMap} arms of {@link ChmBenchmark}:
 * the readable map ({@code j4work}), the verbatim extraction of the JDK's class ({@code extracted}) and the JDK's own
 * class ({@code jdk}). It has no expected ratio; every ratio is reported. j4work/extracted settles whether the readable
 * rewrite costs anything over the verbatim extraction, extracted/jdk shows that the extraction is indistinguishable
 * from the class it was taken from, and the ratios against the JDK class are the (load-affected) absolute picture. The
 * A/A controls extracted/extracted#2 and jdk/jdk#2 show the noise floor of a cell.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code j4work,jdk,extracted}; {@code -} keeps the default), benchmark methods (default all; {@code -} keeps the
 * default), and {@code aa} to add an A/A control (a second fork of {@code extracted} and of {@code jdk}, reported as
 * {@code extracted/extracted#2} and {@code jdk/jdk#2}).
 */
public final class ChmPairedRun implements PairedSuite {

    static final String DEFAULT_ARMS = "j4work,jdk,extracted";

    private static final String[] ALL_OPERATIONS = {
        "getHit", "getHitDependent", "getMiss", "getMissDependent", "putExisting", "putNew", "computeIfAbsentHit",
        "computeIfAbsentHitDependent", "mixed90To10", "mixed90To10Dependent"};

    @Override
    public String name() {
        return "chm";
    }

    /**
     * The command {@code chm} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(",")).mapToInt(Integer::parseInt)
                .toArray();
        List<String> arms = PairedRun.withControls(
                PairedRun.armsArgument(args, DEFAULT_ARMS), args, "extracted", "jdk");
        String[] operations = PairedRun.operationsArgument(args, ALL_OPERATIONS);
        PairedRun.run(ChmBenchmark.class, operations, arms, rounds, threadCounts, ratios(), "chm-paired.txt");
    }

    /**
     * The ratios of the suite; all of them are reported and none is judged against a limit.
     */
    static List<PairedRun.Ratio> ratios() {
        return List.of(
                PairedRun.Ratio.reported("j4work", "extracted"),
                PairedRun.Ratio.reported("j4work", "jdk"),
                PairedRun.Ratio.reported("extracted", "jdk"),
                PairedRun.Ratio.reported("extracted", "extracted#2"),
                PairedRun.Ratio.reported("jdk", "jdk#2"));
    }
}
