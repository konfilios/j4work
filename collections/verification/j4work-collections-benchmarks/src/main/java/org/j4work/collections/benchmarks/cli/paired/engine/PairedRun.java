package org.j4work.collections.benchmarks.cli.paired.engine;

import org.j4work.collections.measurement.format.PairedStatistics;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.openjdk.jmh.results.RunResult;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

/**
 * An interleaved, paired comparison of the arms of a benchmark class, for a host that is never quiet.
 *
 * <p>The absolute parity tables need a host with load1 below 3.0. This runner does not: for every benchmark method and
 * thread count it runs the arms back to back (so the arms of one cell meet nearly the same load), in an order that
 * rotates from round to round, and repeats that for several rounds. The ratio of two arms is then taken per round, and
 * the median, minimum and maximum over the rounds are reported, so load drift between rounds shows as spread instead of
 * as bias.
 *
 * <p>The benchmark class must have a {@code @Param} named {@code impl} that selects the arm.
 *
 * <p>This class is the harness's own engine, public for the paired-run programs of this module and of the incubator
 * module, and it carries no compatibility promise.
 */
public final class PairedRun {

    /**
     * One reported ratio {@code numerator/denominator} of two arms. A ratio with an expectation is compared with
     * {@code limitOneThread} at one thread and {@code limitManyThreads} at more, and a verdict {@code OVER} is printed
     * when its median is above the limit: it is only printed, it fails no run and no build. The others have no limit.
     */
    public record Ratio(String numerator, String denominator, double limitOneThread, double limitManyThreads,
            Map<String, Double> limitByOperation, Set<String> diagnosticOperations) {

        public static Ratio expected(String numerator, String denominator, double limitOneThread,
                double limitManyThreads) {
            return new Ratio(numerator, denominator, limitOneThread, limitManyThreads, Map.of(), Set.of());
        }

        /**
         * An expected ratio whose limit, for the named operations, is the given one at every thread count.
         */
        public static Ratio expected(String numerator, String denominator, double limitOneThread,
                double limitManyThreads, Map<String, Double> limitByOperation) {
            return new Ratio(numerator, denominator, limitOneThread, limitManyThreads, limitByOperation, Set.of());
        }

        /**
         * The same ratio, with the named operations reported as diagnostics instead of judged against the limit.
         */
        public Ratio withDiagnostic(String... operations) {
            return new Ratio(numerator, denominator, limitOneThread, limitManyThreads, limitByOperation,
                    Set.of(operations));
        }

        public static Ratio reported(String numerator, String denominator) {
            return new Ratio(numerator, denominator, Double.NaN, Double.NaN, Map.of(), Set.of());
        }

        /**
         * The arms' names without a control suffix: {@code jdk/jdk} for the pair {@code jdk}, {@code
         * jdk#2}.
         */
        String label() {
            return numerator.replaceAll("#.*", "") + "/" + denominator.replaceAll("#.*", "");
        }

        double limitFor(String operation, int threads) {
            Double override = limitByOperation.get(operation);
            if (override != null) {
                return override;
            }
            return threads == 1 ? limitOneThread : limitManyThreads;
        }
    }

    /**
     * System property naming the directory the result files go to
     * (default {@code collections/verification/j4work-collections-benchmarks/target}).
     */
    public static final String OUT_DIRECTORY_PROPERTY = "j4work.benchmarks.out";

    private PairedRun() {
    }

    public static void run(Class<?> benchmark, String[] operations, List<String> arms, int rounds, int[] threadCounts,
            List<Ratio> ratios, String resultFile) throws RunnerException, IOException {
        run(benchmark, operations, arms, rounds, threadCounts, ratios, resultFile, "");
    }

    /**
     * As above; {@code note} is printed under the load header of the table (why some rows have no expectation).
     */
    public static void run(Class<?> benchmark, String[] operations, List<String> arms, int rounds, int[] threadCounts,
            List<Ratio> ratios, String resultFile, String note) throws RunnerException, IOException {
        run(benchmark, operations, arms, rounds, threadCounts, ratios, resultFile, note, Map.of());
    }

    /**
     * As above; {@code unsupported} names, per operation, the arms that do not run it because their library has no such
     * operation. Such an operation is not run for that arm (never run as zero) and one line per operation and arm says
     * so, on the console and under the load header of the table.
     */
    public static void run(Class<?> benchmark, String[] operations, List<String> arms, int rounds, int[] threadCounts,
            List<Ratio> ratios, String resultFile, String note, Map<String, Set<String>> unsupported)
            throws RunnerException, IOException {
        final List<String> skipLines = skipNotices(operations, arms, unsupported);
        skipLines.forEach(System.out::println);
        final String fullNote = skipLines.isEmpty() ? note
                : (note.isEmpty() ? "" : note + "\n") + String.join("\n", skipLines);
        // cell key (operation|threads) -> arm -> score per round
        Map<String, Map<String, List<Double>>> scores = new TreeMap<>();
        List<String> loads = new ArrayList<>();
        for (int round = 0; round < rounds; round++) {
            double before = ChmParityTable.load1();
            for (int threads : threadCounts) {
                for (int op = 0; op < operations.length; op++) {
                    List<String> order = new ArrayList<>(arms);
                    Collections.rotate(order, round + op);
                    for (String arm : order) {
                        if (!runsWith(arm, threads) || isSkipped(operations[op], arm, unsupported)) {
                            continue;
                        }
                        double score = runOperation(benchmark, operations[op], threads, arm);
                        scores.computeIfAbsent(operations[op] + "|" + threads, k -> new TreeMap<>())
                                .computeIfAbsent(arm, k -> new ArrayList<>()).add(score);
                    }
                }
            }
            loads.add(String.format("round %d: load1 %.2f -> %.2f", round + 1, before, ChmParityTable.load1()));
        }
        Path out = Path.of(System.getProperty(OUT_DIRECTORY_PROPERTY,
                "collections/verification/j4work-collections-benchmarks/target"), resultFile);
        Files.createDirectories(out.toAbsolutePath().getParent());
        try (PrintStream file = new PrintStream(Files.newOutputStream(out))) {
            print(file, scores, rounds, loads, ratios, fullNote);
        }
        Path json = Path.of(out.toString().replaceAll("\\.txt$", "") + "-raw.json");
        Files.writeString(json, rawJson(scores));
        print(System.out, scores, rounds, loads, ratios, fullNote);
        System.out.println("paired result: " + out.toAbsolutePath() + " and " + json.toAbsolutePath());
    }

    /**
     * The raw scores, one object per run of one arm in one round: operation[:param], threads, arm, round, ns/op.
     */
    private static String rawJson(Map<String, Map<String, List<Double>>> scores) {
        StringBuilder json = new StringBuilder("[\n");
        boolean first = true;
        for (var cell : scores.entrySet()) {
            String[] key = cell.getKey().split("\\|");
            for (var arm : cell.getValue().entrySet()) {
                for (int round = 0; round < arm.getValue().size(); round++) {
                    json.append(first ? "  " : ",\n  ");
                    first = false;
                    json.append(String.format("{\"operation\": \"%s\", \"threads\": %s, \"arm\": \"%s\", "
                            + "\"round\": %d, \"score\": %.6f}", key[0], key[1], arm.getKey(), round + 1,
                            arm.getValue().get(round)));
                }
            }
        }
        return json.append("\n]\n").toString();
    }

    /**
     * Whether an arm can run with that many threads: the fastutil arm of the int-keyed maps and the fastutil and
     * Eclipse arms of the primitive suites are not thread-safe.
     */
    private static boolean runsWith(String arm, int threads) {
        final String implementation = armLabelOf(arm);
        return threads == 1 || !(implementation.equals("fastutil") || implementation.equals("eclipse"));
    }

    /**
     * An operation without its parameters: {@code putNew} for {@code putNew:rebuild=true}.
     */
    private static String operationName(String operation) {
        return operation.replaceAll(":.*", "");
    }

    /**
     * Whether the arm (or its A/A twin) does not run the operation at all: its library has no such operation.
     */
    static boolean isSkipped(String operation, String arm, Map<String, Set<String>> unsupported) {
        return unsupported.getOrDefault(operationName(operation), Set.of()).contains(armLabelOf(arm));
    }

    /**
     * One line per operation of the run that an arm does not run, in the order of the operations and arms.
     */
    static List<String> skipNotices(String[] operations, List<String> arms, Map<String, Set<String>> unsupported) {
        final List<String> lines = new ArrayList<>();
        for (String operation : operations) {
            for (String arm : arms) {
                if (isSkipped(operation, arm, unsupported) && !arm.contains("#")) {
                    lines.add("not run: arm " + arm + " on " + operationName(operation)
                            + " (its library has no such operation)");
                }
            }
        }
        return lines;
    }

    /**
     * An arm named {@code x#2} is a second fork of arm {@code x}: the A/A control of a pair.
     */
    private static String armLabelOf(String arm) {
        return arm.replaceAll("#.*", "");
    }

    /**
     * The arms from the runner's third argument; {@code -} or absent means {@code defaults}.
     */
    public static List<String> armsArgument(String[] args, String defaults) {
        return Arrays.asList((args.length > 2 && !args[2].equals("-") ? args[2] : defaults).split(","));
    }

    /**
     * The operations from the runner's fourth argument; {@code -} or absent means all of them.
     */
    public static String[] operationsArgument(String[] args, String[] all) {
        if (args.length > 3 && !args[3].equals("-")) {
            return joinParameters(args[3].split(","));
        }
        return all;
    }

    /**
     * The runner's operation list is comma separated, and so are the parameters of an operation: a piece that is a bare
     * {@code param=value} (no colon) continues the operation before it, so
     * {@code getHit:size=1000,comparator=explicit} is one operation.
     */
    static String[] joinParameters(String[] pieces) {
        List<String> operations = new ArrayList<>();
        for (String piece : pieces) {
            if (!operations.isEmpty() && piece.contains("=") && !piece.contains(":")) {
                operations.set(operations.size() - 1, operations.get(operations.size() - 1) + "," + piece);
            } else {
                operations.add(piece);
            }
        }
        return operations.toArray(new String[0]);
    }

    /**
     * The arms with an A/A control: when the runner's fifth argument is {@code aa}, each of {@code controlled} that is
     * among the arms gets a twin {@code x#2}, run interleaved exactly like a real arm.
     */
    public static List<String> withControls(List<String> arms, String[] args, String... controlled) {
        List<String> all = new ArrayList<>(arms);
        if (args.length > 4 && args[4].equals("aa")) {
            for (String arm : controlled) {
                if (arms.contains(arm)) {
                    all.add(arm + "#2");
                }
            }
        }
        return all;
    }

    /**
     * The benchmark parameters of an operation, in the order written. An operation is {@code name}, or
     * {@code name:param=value} (for example {@code forEachValue:threshold=1}), or several parameters separated by
     * commas ({@code getHit:size=1000,comparator=explicit}).
     */
    static Map<String, String> parameters(String operation) {
        Map<String, String> parameters = new LinkedHashMap<>();
        String[] parts = operation.split(":", 2);
        if (parts.length == 2) {
            for (String assignment : parts[1].split(",")) {
                String[] parameter = assignment.split("=", 2);
                parameters.put(parameter[0], parameter[1]);
            }
        }
        return parameters;
    }

    /**
     * Runs one operation of one arm at one thread count; see {@link #parameters(String)} for its written form.
     */
    private static double runOperation(Class<?> benchmark, String operation, int threads, String arm)
            throws RunnerException {
        String[] parts = operation.split(":", 2);
        OptionsBuilder builder = new OptionsBuilder();
        builder.include("\\." + benchmark.getSimpleName() + "\\." + parts[0] + "$").param("impl", armLabelOf(arm))
                .threads(threads);
        parameters(operation).forEach(builder::param);
        Options options = builder.build();
        List<RunResult> results = new ArrayList<>(new Runner(options).run());
        return results.get(0).getPrimaryResult().getScore();
    }

    private static void print(PrintStream out, Map<String, Map<String, List<Double>>> scores, int rounds,
            List<String> loads, List<Ratio> ratios, String note) {
        out.println("interleaved paired run, " + rounds + " rounds; host load1 per round:");
        loads.forEach(line -> out.println("  " + line));
        if (!note.isEmpty()) {
            out.println("\n" + note);
        }
        out.printf("%n%-20s %7s %-22s %7s %7s %7s  %s%n", "operation", "threads", "ratio", "median", "min", "max",
                "gate");
        for (var cell : scores.entrySet()) {
            String[] key = cell.getKey().split("\\|");
            int threads = Integer.parseInt(key[1]);
            for (Ratio ratio : ratios) {
                row(out, key[0], threads, ratio, cell.getValue());
            }
        }
        out.println("\nA ratio above 1 means the numerator arm is slower (average time per operation). A gated ratio"
                + " is judged on its median over the rounds.");
    }

    private static void row(PrintStream out, String operation, int threads, Ratio ratio,
            Map<String, List<Double>> byArm) {
        List<Double> top = byArm.get(ratio.numerator());
        List<Double> bottom = byArm.get(ratio.denominator());
        if (top == null || bottom == null) {
            return;
        }
        PairedStatistics.Spread spread = PairedStatistics.ratio(top, bottom);
        double median = spread.median();
        double limit = ratio.limitFor(operation, threads);
        String verdict;
        if (Double.isNaN(limit)) {
            verdict = "";
        } else if (ratio.diagnosticOperations().contains(operation)) {
            verdict = "MLP-sensitivity (not gated)";
        } else {
            verdict = median <= limit ? "ok (<= " + limit + ")" : "OVER (> " + limit + ")";
        }
        out.printf("%-20s %7d %-22s %7.3f %7.3f %7.3f  %s%n", operation, threads, ratio.label(), median,
                spread.min(), spread.max(), verdict);
    }
}
