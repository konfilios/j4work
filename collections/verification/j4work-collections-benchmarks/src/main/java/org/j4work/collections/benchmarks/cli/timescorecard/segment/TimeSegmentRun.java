package org.j4work.collections.benchmarks.cli.timescorecard.segment;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.benchmarks.jmh.scorecard.TimeScorecard;
import org.j4work.collections.benchmarks.recorder.LoadAverage;
import org.j4work.collections.benchmarks.recorder.LoadSettle;
import org.j4work.collections.benchmarks.recorder.TailLatencyRun;
import org.j4work.collections.benchmarks.recorder.Tee;
import org.j4work.collections.measurement.format.RowFilter;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import org.j4work.collections.measurement.format.TimeRawFile;
import org.j4work.collections.measurement.format.TimeSegment;
import org.j4work.collections.measurement.format.TimeSegments;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.runner.options.TimeValue;

/**
 * Runner of one segment of the time scorecard, run from the benchmarks jar. It runs the
 * cells of the segment one after another, each as its own JMH run, and appends every result to the segment's raw file
 * (see {@link TimeRawFile}) the moment it exists. A cell that throws becomes a {@code failed} record carrying the
 * reason, an unsupported operation a {@code not-applicable} record, and a fork that ran out of heap an
 * {@code out-of-memory} record; the run goes on with the next cell, so one bad cell never costs the cells measured
 * before it. {@code --resume} continues an incomplete file, skipping every cell that already ended with a verdict.
 *
 * <p>Arguments: {@code forks threads [--segment ID] [--operation-group core|extended] [--resume] [--list] [--host NAME]
 * [--commit SHA] [--run-id ID] [--jvm-args a,b,c] [--rows "name[,name...]"] [--settle-seconds N]}. The thread
 * argument is accepted for the shared command line of the suites and ignored: a segment fixes its own thread count.
 * The output directory is the system property {@code j4work.benchmarks.out}.
 *
 * <p>{@code --run-id ID} names the run in the header of a NEW raw file ({@code runId}, beside {@code commit}) and is
 * required then. A resumed file keeps the {@code runId} it was started with: the option is not compared on resume and
 * not needed.
 *
 * <p>{@code --rows} restricts the run to the cells of the named rows ({@link RowFilter}): how a row that joined the
 * time row set after the complete run is measured alone. The raw file of such a run is named
 * {@code <segment>--rows-<digest>.jsonl}, never the segment's own name, and its header lists the rows, so it cannot be
 * taken for a full run of the segment; {@code --list} shows the reduced cell count.
 *
 * <p>{@code --settle-seconds N} (default {@value #DEFAULT_SETTLE_SECONDS}, {@code 0} for no wait) is how long the run
 * waits, before it reads the load it starts at, for the one-minute load to fall to
 * {@link org.j4work.collections.measurement.format.LoadRule#QUIET_LOAD_BEFORE}
 * ({@link LoadSettle}); when the bound expires it starts anyway and says so in the log. The header of the raw file
 * records the seconds waited as {@code settleSeconds}.
 */
public final class TimeSegmentRun {

    /**
     * The heap and collector the quiet host's run passes, identically to every row.
     */
    static final String DEFAULT_JVM_ARGS = "-Xms3g,-Xmx3g,-XX:+UseG1GC,-XX:+AlwaysPreTouch";

    /**
     * Seconds a segment waits for the host to settle, unless {@code --settle-seconds} says otherwise.
     */
    static final long DEFAULT_SETTLE_SECONDS = 600;

    private static final String RUN_ID = "runId";
    private static final String RUN_ID_OPTION = "run-id";
    private static final String OUTPUT_PROPERTY = "j4work.benchmarks.out";
    private static final int FAILURE_LINES = 3;
    private static final double SECONDS_PER_HOUR = 3600.0;

    private TimeSegmentRun() {
    }

    /**
     * Runs one cell and reports its result; an exception is turned into a record by the caller.
     */
    @FunctionalInterface
    public interface CellRunner {
        TimeCellResult run(TimeCell cell) throws Exception;
    }

    /**
     * How a segment run ended.
     */
    public record Summary(int ok, int failed, int notApplicable, int outOfMemory, int skipped, double maxLoad1) {

        /**
         * The closing line of the raw file.
         */
        Map<String, Object> toJson(double loadAfter, long seconds) {
            final Map<String, Object> json = new LinkedHashMap<>();
            json.put("ok", (long) ok);
            json.put("failed", (long) failed);
            json.put("notApplicable", (long) notApplicable);
            json.put("outOfMemory", (long) outOfMemory);
            json.put("skippedSettled", (long) skipped);
            json.put("maxLoad1", maxLoad1);
            json.put("loadAfter", loadAfter);
            json.put("seconds", seconds);
            return json;
        }
    }

    /**
     * Runs the cells of the segment that are not in {@code settled}, appending each result to the writer as it ends.
     * Only the cell's own failure is caught: an error of the writer (a full disk) ends the run, loudly.
     */
    public static Summary runSegment(TimeSegment segment, CellRunner runner, TimeRawFile.Writer writer,
            Set<String> settled, PrintStream log) throws IOException {
        int ok = 0;
        int failed = 0;
        int notApplicable = 0;
        int outOfMemory = 0;
        int skipped = 0;
        double maxLoad1 = Double.NaN;
        for (final TimeCell cell : segment.cells()) {
            if (settled.contains(cell.id())) {
                skipped++;
                continue;
            }
            final TimeCellResult result = runCell(cell, runner);
            writer.append(result);
            log.println(result.status().id() + " " + cell.id() + (result.status() == TimeCellResult.Status.OK
                    ? " " + result.score() + " ns/op" : " " + result.reason()));
            switch (result.status()) {
                case OK -> ok++;
                case FAILED -> failed++;
                case NOT_APPLICABLE -> notApplicable++;
                case OUT_OF_MEMORY -> outOfMemory++;
            }
            maxLoad1 = Double.isNaN(maxLoad1) ? LoadAverage.load1() : Math.max(maxLoad1, LoadAverage.load1());
        }
        return new Summary(ok, failed, notApplicable, outOfMemory, skipped, maxLoad1);
    }

    private static TimeCellResult runCell(TimeCell cell, CellRunner runner) {
        try {
            return runner.run(cell);
        } catch (UnsupportedOperationException unsupported) {
            return TimeCellResult.unmeasured(cell.id(), TimeCellResult.Status.NOT_APPLICABLE,
                    "the operation is not supported by the structure: " + unsupported.getMessage());
        } catch (OutOfMemoryError exhausted) {
            return TimeCellResult.unmeasured(cell.id(), TimeCellResult.Status.OUT_OF_MEMORY,
                    "the heap is too small for the cell: " + exhausted.getMessage());
        } catch (Exception failure) {
            final String description = describe(failure);
            return TimeCellResult.unmeasured(cell.id(), description.contains("OutOfMemoryError")
                    ? TimeCellResult.Status.OUT_OF_MEMORY : TimeCellResult.Status.FAILED, description);
        }
    }

    /**
     * The exception class and message, with its causes, on at most a few lines: enough to find the cell's problem.
     */
    static String describe(Throwable failure) {
        final List<String> lines = new ArrayList<>();
        Throwable current = failure;
        while (current != null && lines.size() < FAILURE_LINES) {
            lines.add(current.getClass().getName() + ": " + current.getMessage());
            current = current.getCause();
        }
        return String.join(" <- ", lines).replace('\n', ' ');
    }

    /**
     * The plan: every segment with its cell count and estimated time at that many forks; false if one is too long.
     */
    public static boolean printPlan(boolean core, int forks, PrintStream out) {
        return printPlan(core, forks, RowFilter.NONE, out);
    }

    /**
     * The plan of the segments restricted to the rows of the filter, those without a cell left out.
     */
    public static boolean printPlan(boolean core, int forks, RowFilter filter, PrintStream out) {
        double total = 0;
        boolean fits = true;
        if (filter.active()) {
            out.println("only the rows: " + String.join("; ", filter.rows()));
        }
        out.printf("%-34s %7s %7s %9s%n", "segment", "cells", "forks", "hours");
        for (final TimeSegment segment : TimeSegments.all(core, forks, filter)) {
            final double seconds = segment.estimatedSeconds(forks);
            total += seconds;
            fits &= seconds <= TimeSegments.WINDOW_SECONDS;
            out.printf("%-34s %7d %7d %9.2f%s%n", segment.id(), segment.cells().size(), forks,
                    seconds / SECONDS_PER_HOUR, seconds > TimeSegments.WINDOW_SECONDS ? "  TOO LONG" : "");
        }
        out.printf("%-34s %7s %7s %9.2f%n", "total", "", "", total / SECONDS_PER_HOUR);
        return fits;
    }

    static Map<String, Object> header(TimeSegment segment, Map<String, String> options, int forks,
            List<String> jvmArgs, RowFilter filter, long settleSeconds) {
        final Warmup warmup = TimeScorecard.class.getAnnotation(Warmup.class);
        final Measurement measurement = TimeScorecard.class.getAnnotation(Measurement.class);
        final Map<String, Object> header = new LinkedHashMap<>();
        header.put("schema", SchemaIds.TIME_RAW);
        header.put("segment", segment.id());
        header.put(SchemaIds.OPERATION_GROUP_KEY, segment.core() ? "core" : "extended");
        header.put("host", options.getOrDefault("host", ""));
        header.put("date", LocalDate.now(ZoneOffset.UTC).toString());
        header.put("java", System.getProperty("java.version"));
        header.put("cpus", (long) Runtime.getRuntime().availableProcessors());
        header.put("memoryBytes", totalMemory());
        header.put("jvmArgs", String.join(" ", jvmArgs));
        if (options.containsKey(RUN_ID_OPTION)) {
            header.put(RUN_ID, options.get(RUN_ID_OPTION));
        }
        header.put("commit", options.getOrDefault("commit", ""));
        header.put("forks", (long) forks);
        header.put("warmup", warmup.iterations() + "x" + warmup.time() + "s");
        header.put("measurement", measurement.iterations() + "x" + measurement.time() + "s");
        header.put("unit", "ns/op");
        header.put("tail", TailLatencyRun.WARMUP_RUNS + " warm-up and " + TailLatencyRun.RECORDED_RUNS
                + " recorded runs per tail cell");
        header.put("cellCount", (long) segment.cells().size());
        if (filter.active()) {
            header.put("rows", filter.headerRows());
        }
        header.put("settleSeconds", settleSeconds);
        header.put("loadBefore", LoadAverage.load1());
        return header;
    }

    private static long totalMemory() {
        if (ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean os) {
            return os.getTotalMemorySize();
        }
        return -1;
    }

    /**
     * The command {@code segment} of the {@code timescorecard} tool.
     */
    public static void run(String[] args) throws Exception {
        final int forks = args.length > 0 ? Integer.parseInt(args[0]) : 2;
        final Map<String, String> options = options(args);
        final boolean core = !"extended".equals(options.getOrDefault("operation-group", "core"));
        final RowFilter filter = RowFilter.parse(options.get("rows"));
        if (options.containsKey("list")) {
            if (!printPlan(core, forks, filter, System.out)) {
                System.exit(1);
            }
            return;
        }
        final String id = options.get("segment");
        if (id == null) {
            throw new IllegalArgumentException("--segment ID is required; --list shows the segments");
        }
        final TimeSegment segment = TimeSegments.byId(id, core, forks, filter);
        final List<String> jvmArgs = List.of(options.getOrDefault("jvm-args", DEFAULT_JVM_ARGS).split(","));
        final Warmup warmup = TimeScorecard.class.getAnnotation(Warmup.class);
        final Measurement measurement = TimeScorecard.class.getAnnotation(Measurement.class);
        final JmhCellRunner jmh = new JmhCellRunner(forks, jvmArgs, warmup.iterations(),
                measurement.iterations(), TimeValue.seconds(measurement.time()));
        final TailCellRunner tail = new TailCellRunner(jvmArgs, TailLatencyRun.WARMUP_RUNS,
                TailLatencyRun.RECORDED_RUNS);
        final CellRunner runner = cell -> TailScenario.ofId(cell.operation()) == null ? jmh.run(cell)
                : tail.run(cell);
        final String stem = filter.stem(segment.id());
        final Path file = Path.of(System.getProperty(OUTPUT_PROPERTY,
                "collections/verification/j4work-collections-benchmarks/target")).resolve(stem + ".jsonl");
        final long settleSeconds = Long.parseLong(options.getOrDefault("settle-seconds",
                Long.toString(DEFAULT_SETTLE_SECONDS)));
        if (settleSeconds < 0) {
            throw new IllegalArgumentException("--settle-seconds must not be negative: " + settleSeconds);
        }
        // the run writes its own log beside the raw file, so it does not depend on the connection that started it
        final PrintStream console = System.out;
        Files.createDirectories(file.toAbsolutePath().getParent());
        try (PrintStream log = new PrintStream(new FileOutputStream(file.resolveSibling(stem + ".log")
                .toFile(), true), true, StandardCharsets.UTF_8)) {
            System.setOut(new PrintStream(new Tee(console, log), true, StandardCharsets.UTF_8));
            // the wait comes before the header is made, so that loadBefore is the load the segment starts at
            final LoadSettle.Outcome settled = LoadSettle.settle(LoadAverage::load1, LoadSettle::sleepSeconds,
                    settleSeconds, System.out);
            final Map<String, Object> header = header(segment, options, forks, jvmArgs, filter,
                    settled.waitedSeconds());
            runAndReport(segment, runner, options, file, header);
        } finally {
            System.setOut(console);
        }
    }

    private static void runAndReport(TimeSegment segment, CellRunner runner, Map<String, String> options, Path file,
            Map<String, Object> header) throws IOException {
        final long started = System.currentTimeMillis();
        final boolean resuming = options.containsKey("resume") && Files.exists(file);
        if (!resuming && options.get(RUN_ID_OPTION) == null) {
            throw new IllegalArgumentException("--run-id ID is required to write a new raw file " + file);
        }
        try (TimeRawFile.Writer writer = resuming ? TimeRawFile.resume(file, header)
                : TimeRawFile.create(file, header)) {
            final Set<String> settled = writer.existing() == null ? Set.of()
                    : writer.existing().settledCells();
            final Summary summary = runSegment(segment, runner, writer, settled, System.out);
            writer.finish(summary.toJson(LoadAverage.load1(), (System.currentTimeMillis() - started) / 1000));
            System.out.println("segment " + segment.id() + ": " + summary);
            System.out.println("jmh result: " + file.toAbsolutePath());
            if (summary.failed() > 0) {
                System.exit(2);
            }
        }
    }

    private static Map<String, String> options(String[] args) {
        final Map<String, String> options = new LinkedHashMap<>();
        for (int index = 2; index < args.length; index++) {
            final String argument = args[index];
            if (!argument.startsWith("--")) {
                throw new IllegalArgumentException("unexpected argument " + argument);
            }
            final String name = argument.substring(2);
            final boolean flag = "resume".equals(name) || "list".equals(name);
            options.put(name, flag ? "true" : args[++index]);
        }
        return options;
    }
}
