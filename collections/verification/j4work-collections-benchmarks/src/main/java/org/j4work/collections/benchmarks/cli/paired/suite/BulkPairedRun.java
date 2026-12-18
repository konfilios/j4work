package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.map.BulkBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the arms of {@link BulkBenchmark}. The expected ratio is
 * j4work/extracted: at most 1.05 (the bulk-task collapse must cost nothing measurable against the verbatim
 * extraction, at the parallelism thresholds {@code 1} and {@code max}). j4work/jdk is reported.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4,8}), arms (default
 * {@code j4work,extracted,jdk}), operations (default all five, each at both thresholds) and {@code aa}, which adds
 * a twin {@code extracted#2} and {@code jdk#2} for the A/A noise floor.
 */
public final class BulkPairedRun implements PairedSuite {

    private static final String[] OPERATIONS = {
        "forEachValue", "forEachMapping", "searchValues", "reduceValuesToLong", "reduceKeys"};

    @Override
    public String name() {
        return "bulk";
    }

    /**
     * The command {@code bulk} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4,8").split(",")).mapToInt(Integer::parseInt)
                .toArray();
        List<String> arms = PairedRun.withControls(
                PairedRun.armsArgument(args, "j4work,extracted,jdk"), args, "extracted", "jdk");
        String[] operations = Arrays.stream(PairedRun.operationsArgument(args, OPERATIONS))
                .flatMap(operation -> java.util.stream.Stream.of(operation + ":threshold=1",
                        operation + ":threshold=max"))
                .toArray(String[]::new);
        PairedRun.run(BulkBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.expected("j4work", "extracted", 1.05, 1.05),
                PairedRun.Ratio.reported("j4work", "jdk"),
                PairedRun.Ratio.reported("extracted", "jdk"),
                PairedRun.Ratio.reported("extracted", "extracted#2"),
                PairedRun.Ratio.reported("jdk", "jdk#2")), "bulk-paired.txt");
    }
}
