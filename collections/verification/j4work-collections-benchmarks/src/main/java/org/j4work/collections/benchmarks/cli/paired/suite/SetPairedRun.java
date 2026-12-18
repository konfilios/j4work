package org.j4work.collections.benchmarks.cli.paired.suite;

import org.j4work.collections.benchmarks.cli.paired.engine.PairedRun;
import org.j4work.collections.benchmarks.jmh.set.SetBenchmark;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.openjdk.jmh.runner.RunnerException;

/**
 * The interleaved paired comparison ({@link PairedRun}) of the set arms of {@link SetBenchmark}. The expected ratio is
 * set/jdk (the JDK's {@code newKeySet()}): at most 1.00 for {@code containsHitDependent} and
 * {@code containsMissDependent}, at most 1.05 for the others, at one thread and at more. {@code containsHit} and
 * {@code containsMiss} (independent random index, memory-level-parallelism bound) have no expectation, see
 * {@code LOOP_SHAPE_NOTE}. set/keyset (j4work's own {@code newKeySet()}) is reported.
 *
 * <p>Arguments (all optional): rounds (default 3), thread counts (default {@code 1,4}), arms (default
 * {@code set,jdk,keyset}; {@code -} keeps the default), benchmark methods (default all; {@code -} keeps the default),
 * and {@code aa} to add an A/A control (a second fork of {@code jdk} and of {@code set}, reported as {@code jdk/jdk}
 * and {@code set/set}).
 */
public final class SetPairedRun implements PairedSuite {

    private static final String[] ALL_OPERATIONS = {
        "containsHit", "containsHitDependent", "containsMiss", "containsMissDependent", "addExisting", "addNew",
        "removePresent"};

    private static final String LOOP_SHAPE_NOTE =
            "Lookups are measured in two loop shapes. The ...Dependent operations "
            + "compute the next element from the previous answer, so a\nrow measures the latency of one lookup; the "
            + "gate judges them. containsHit and containsMiss use an independent random index with a constant bound,\n"
            + "so the CPU overlaps their cache misses; their time depends on how many lookups fit in the out-of-order "
            + "window. They are reported as\nMLP-sensitivity (memory-level parallelism) and are not gated.";

    @Override
    public String name() {
        return "set";
    }

    /**
     * The command {@code set} of the {@code paired} tool.
     */
    @Override
    public void run(String[] args) throws RunnerException, IOException {
        int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        int[] threadCounts = Arrays.stream((args.length > 1 ? args[1] : "1,4").split(",")).mapToInt(Integer::parseInt)
                .toArray();
        List<String> arms = PairedRun.withControls(PairedRun.armsArgument(args, "set,jdk,keyset"), args, "jdk", "set");
        String[] operations = PairedRun.operationsArgument(args, ALL_OPERATIONS);
        PairedRun.run(SetBenchmark.class, operations, arms, rounds, threadCounts, List.of(
                PairedRun.Ratio.expected("set", "jdk", 1.05, 1.05,
                        Map.of("containsHit", 1.00, "containsMiss", 1.00, "containsHitDependent", 1.00,
                                "containsMissDependent", 1.00)).withDiagnostic("containsHit", "containsMiss"),
                PairedRun.Ratio.reported("set", "keyset"),
                PairedRun.Ratio.reported("keyset", "jdk"),
                PairedRun.Ratio.reported("jdk", "jdk#2"),
                PairedRun.Ratio.reported("set", "set#2")), "set-paired.txt", LOOP_SHAPE_NOTE);
    }
}
