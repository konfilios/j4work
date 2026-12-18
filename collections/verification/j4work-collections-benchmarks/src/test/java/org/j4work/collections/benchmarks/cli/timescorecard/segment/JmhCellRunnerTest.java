package org.j4work.collections.benchmarks.cli.timescorecard.segment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import org.j4work.collections.measurement.format.TimeRawFile;
import org.j4work.collections.measurement.format.TimeSegment;
import org.j4work.collections.measurement.format.TimedOperation;
import org.j4work.collections.measurement.format.ValueKind;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openjdk.jmh.runner.options.TimeValue;

/**
 * A few seconds of real JMH: one good cell and one cell whose set-up throws, in one segment, one raw file.
 */
class JmhCellRunnerTest {

    @Test
    void aFailingCellIsARecordAndTheCellAfterItIsMeasuredByRealJmh(@TempDir Path directory) throws IOException {
        final TimeCell bad = new TimeCell("JDK NoSuchRow", "OBJECT", "SMALL", "getHit", 1);
        final TimeCell good = new TimeCell("JDK HashMap", "OBJECT", "SMALL", "getHit", 1);
        final TimeSegment segment = new TimeSegment("smoke", "map", new MapShape(KeyKind.OBJECT, ValueKind.OBJECT),
                TimedOperation.Group.LOOKUP, 1, true, List.of(bad, good));
        final Map<String, Object> header = new LinkedHashMap<>();
        header.put("schema", "j4work-collections-time-raw-1");
        header.put("segment", "smoke");
        final JmhCellRunner runner = new JmhCellRunner(1, List.of("-Xmx256m", "-XX:+UseG1GC"), 1, 2,
                TimeValue.milliseconds(200));
        final Path file = directory.resolve("smoke.jsonl");

        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header)) {
            final TimeSegmentRun.Summary summary = TimeSegmentRun.runSegment(segment, runner, writer, Set.of(),
                    new PrintStream(new ByteArrayOutputStream()));
            assertEquals(1, summary.failed(), summary.toString());
            assertEquals(1, summary.ok(), summary.toString());
        }

        final List<TimeCellResult> cells = TimeRawFile.read(file).cells();
        assertEquals(TimeCellResult.Status.FAILED, cells.get(0).status(), cells.get(0).toString());
        assertTrue(cells.get(0).reason().contains("no scorecard row with the key JDK NoSuchRow"),
                cells.get(0).reason());
        assertEquals(TimeCellResult.Status.OK, cells.get(1).status(), cells.get(1).toString());
        assertTrue(cells.get(1).score() > 0 && cells.get(1).score() < 1_000_000, "score " + cells.get(1).score());
        assertEquals(1, cells.get(1).forkScores().size());
    }

    @Test
    void aCellThatDoesNotFitTheHeapIsRecordedAsOutOfMemoryAndNotAsAFailure() throws Exception {
        final JmhCellRunner runner = new JmhCellRunner(1, List.of("-Xmx32m"), 1, 1, TimeValue.milliseconds(100));

        final TimeCellResult result = runner.run(new TimeCell("JDK HashMap", "OBJECT", "HUGE", "getHit", 1));

        assertEquals(TimeCellResult.Status.OUT_OF_MEMORY, result.status(), result.toString());
    }
}
