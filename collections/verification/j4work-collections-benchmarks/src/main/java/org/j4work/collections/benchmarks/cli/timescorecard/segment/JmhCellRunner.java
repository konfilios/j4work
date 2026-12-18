package org.j4work.collections.benchmarks.cli.timescorecard.segment;

import org.j4work.collections.benchmarks.jmh.scorecard.TimeScorecard;
import org.j4work.collections.benchmarks.recorder.Tee;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openjdk.jmh.results.BenchmarkResult;
import org.openjdk.jmh.results.RunResult;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.format.OutputFormatFactory;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.openjdk.jmh.runner.options.TimeValue;
import org.openjdk.jmh.runner.options.VerboseMode;

/**
 * Runs one cell as one JMH run of {@link TimeScorecard}: the row, key kind, value kind (the cell's shape token is
 * split into the two) and size class as parameters, the thread
 * count, {@code forks} forked JVMs with the given JVM arguments (the heap and the collector are chosen by the caller
 * and the same for every row). One run per cell, so a failing cell is one failed run and the next cell starts clean.
 */
final class JmhCellRunner implements TimeSegmentRun.CellRunner {

    private static final Pattern EXCEPTION_LINE = Pattern.compile("(?m)^[\\w.$]+(?:Exception|Error): .*$");

    private final int forks;
    private final List<String> jvmArgs;
    private final int warmupIterations;
    private final int measurementIterations;
    private final TimeValue iterationTime;

    /**
     * A runner with the iteration counts of the {@link TimeScorecard} annotations (pass the annotation's values; a test
     * passes a shorter schedule).
     */
    JmhCellRunner(int forks, List<String> jvmArgs, int warmupIterations, int measurementIterations,
            TimeValue iterationTime) {
        this.forks = forks;
        this.jvmArgs = List.copyOf(jvmArgs);
        this.warmupIterations = warmupIterations;
        this.measurementIterations = measurementIterations;
        this.iterationTime = iterationTime;
    }

    @Override
    public TimeCellResult run(TimeCell cell) throws RunnerException {
        final OptionsBuilder builder = new OptionsBuilder();
        for (final Map.Entry<String, String> parameter : parameters(cell).entrySet()) {
            builder.param(parameter.getKey(), parameter.getValue());
        }
        builder.include(TimeScorecard.class.getSimpleName() + "\\." + cell.operation() + "$")
                .forks(forks).threads(cell.threads()).warmupIterations(warmupIterations)
                .warmupTime(iterationTime).measurementIterations(measurementIterations)
                .measurementTime(iterationTime).shouldFailOnError(true);
        if (!jvmArgs.isEmpty()) {
            builder.jvmArgs(jvmArgs.toArray(String[]::new));
        }
        final Options options = builder.build();
        final ByteArrayOutputStream captured = new ByteArrayOutputStream();
        final Collection<RunResult> results;
        try {
            results = new Runner(options, OutputFormatFactory.createFormatInstance(
                    new PrintStream(new Tee(System.out, captured), true, StandardCharsets.UTF_8),
                    VerboseMode.NORMAL)).run();
        } catch (RunnerException failure) {
            return failed(cell, failure, captured.toString(StandardCharsets.UTF_8));
        }
        if (results.size() != 1) {
            return TimeCellResult.unmeasured(cell.id(), TimeCellResult.Status.FAILED,
                    "JMH returned " + results.size() + " results for the cell, one was expected");
        }
        final RunResult result = results.iterator().next();
        final List<Double> forkScores = new ArrayList<>();
        int iterations = 0;
        for (final BenchmarkResult fork : result.getBenchmarkResults()) {
            forkScores.add(fork.getPrimaryResult().getScore());
            iterations += fork.getIterationResults().size();
        }
        return TimeCellResult.measured(cell.id(), result.getPrimaryResult().getScore(),
                result.getPrimaryResult().getScoreError(), forkScores, iterations);
    }

    /**
     * The parameters of the cell for {@link TimeScorecard}: the second part of the cell id is the token of its shape,
     * which is split into the key kind and the value kind, so that the key kind is never a token.
     */
    static Map<String, String> parameters(TimeCell cell) {
        final MapShape shape = MapShape.fromToken(cell.kind());
        final Map<String, String> parameters = new LinkedHashMap<>();
        parameters.put("impl", cell.row());
        parameters.put("keyKind", shape.keyKind().name());
        parameters.put("valueKind", shape.valueKind().name());
        parameters.put("sizeClass", cell.sizeClass());
        return parameters;
    }

    /**
     * The record of a cell whose JMH run threw. The exception of a forked JVM reaches the parent only as text in the
     * run's output, so the output is searched: an out-of-memory error is its own status (the cell does not fit the
     * heap the run was given), anything else is a failure with the first exception line as its reason.
     */
    private static TimeCellResult failed(TimeCell cell, RunnerException failure, String output) {
        final Matcher exception = EXCEPTION_LINE.matcher(output);
        final String first = exception.find() ? exception.group() : TimeSegmentRun.describe(failure);
        final boolean exhausted = output.contains("OutOfMemoryError");
        return TimeCellResult.unmeasured(cell.id(), exhausted ? TimeCellResult.Status.OUT_OF_MEMORY
                : TimeCellResult.Status.FAILED, first);
    }
}
