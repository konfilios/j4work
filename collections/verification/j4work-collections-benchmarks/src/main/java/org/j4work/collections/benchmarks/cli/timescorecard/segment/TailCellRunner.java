package org.j4work.collections.benchmarks.cli.timescorecard.segment;

import org.j4work.collections.benchmarks.recorder.TailLatencyRun;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runs a tail cell in a child JVM of its own, with the same heap and collector flags as the forks of the JMH cells, and
 * reads the one result line it prints. A child that dies is a failed cell (an out-of-memory error its own status), so
 * one bad cell never costs the cells measured before it, exactly as for the JMH cells.
 */
public final class TailCellRunner implements TimeSegmentRun.CellRunner {

    private static final int OUTPUT_LINES_KEPT = 400;
    private static final Pattern EXCEPTION = Pattern.compile("[\\w.$]+(?:Exception|Error): .*");

    private final List<String> jvmArgs;
    private final int warmupRuns;
    private final int recordedRuns;

    public TailCellRunner(List<String> jvmArgs, int warmupRuns, int recordedRuns) {
        this.jvmArgs = List.copyOf(jvmArgs);
        this.warmupRuns = warmupRuns;
        this.recordedRuns = recordedRuns;
    }

    @Override
    public TimeCellResult run(TimeCell cell) throws IOException, InterruptedException {
        final List<String> command = new ArrayList<>();
        command.add(System.getProperty("java.home") + "/bin/java");
        command.addAll(jvmArgs);
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(TailLatencyRun.class.getName());
        command.add("--cell");
        command.add(cell.id());
        command.add("--warmups");
        command.add(Integer.toString(warmupRuns));
        command.add("--runs");
        command.add(Integer.toString(recordedRuns));
        final Process child = new ProcessBuilder(command).redirectErrorStream(true).start();
        final List<String> output = new ArrayList<>();
        String resultLine = null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(child.getInputStream(),
                StandardCharsets.UTF_8))) {
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                if (line.startsWith(TailLatencyRun.RESULT_MARKER)) {
                    resultLine = line.substring(TailLatencyRun.RESULT_MARKER.length());
                } else {
                    if (output.size() < OUTPUT_LINES_KEPT) {
                        output.add(line);
                    }
                }
            }
        }
        final int exit = child.waitFor();
        if (exit == 0 && resultLine != null) {
            return TimeCellResult.fromJson((java.util.Map<?, ?>) MiniJson.parse(resultLine));
        }
        final String text = String.join("\n", output);
        final TimeCellResult.Status status = text.contains("OutOfMemoryError")
                ? TimeCellResult.Status.OUT_OF_MEMORY : TimeCellResult.Status.FAILED;
        return TimeCellResult.unmeasured(cell.id(), status, "child JVM exit " + exit + ": "
                + firstExceptionLine(output));
    }

    private static String firstExceptionLine(List<String> output) {
        for (final String line : output) {
            final Matcher exception = EXCEPTION.matcher(line);
            if (exception.find()) {
                return exception.group();
            }
        }
        return output.isEmpty() ? "no output" : output.get(output.size() - 1);
    }
}
