package org.j4work.collections.benchmarks.cli.timescorecard.segment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import org.j4work.collections.measurement.format.TimeRawFile;
import org.j4work.collections.measurement.format.TimeSegment;
import org.j4work.collections.measurement.format.TimeSegments;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TimeSegmentRunTest {

    private static final TimeSegment SEGMENT = TimeSegments.byId("maps-object-lookup-t1", true, 2);

    private static Map<String, Object> header() {
        final Map<String, Object> header = new LinkedHashMap<>();
        header.put("schema", "j4work-collections-time-raw-1");
        header.put("segment", SEGMENT.id());
        header.put("forks", 2L);
        return header;
    }

    private static PrintStream quiet() {
        return new PrintStream(new ByteArrayOutputStream());
    }

    @Test
    void aThrowingCellBecomesAFailedRecordAndTheNextCellStillRuns(@TempDir Path directory) throws IOException {
        final Path file = directory.resolve("segment.jsonl");
        final List<String> ran = new ArrayList<>();
        final TimeSegmentRun.CellRunner runner = cell -> {
            ran.add(cell.id());
            if (ran.size() == 2) {
                throw new IllegalStateException("setUp blew up for " + cell.row());
            }
            return TimeCellResult.measured(cell.id(), 5.0, 0.1, List.of(5.0, 5.0), 10);
        };
        final TimeSegmentRun.Summary summary;
        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header())) {
            summary = TimeSegmentRun.runSegment(SEGMENT, runner, writer, Set.of(), quiet());
        }

        final TimeRawFile.Contents contents = TimeRawFile.read(file);
        assertEquals(SEGMENT.cells().size(), ran.size(), "every cell was tried, none was skipped after the failure");
        assertEquals(1, summary.failed());
        assertEquals(SEGMENT.cells().size() - 1, summary.ok());
        assertEquals(SEGMENT.cells().size(), contents.cells().size());
        assertEquals(TimeCellResult.Status.FAILED, contents.cells().get(1).status());
        assertTrue(contents.cells().get(1).reason().contains("IllegalStateException"), "the class is in the reason");
        assertTrue(contents.cells().get(1).reason().contains("setUp blew up"), "the message is in the reason");
        assertEquals(TimeCellResult.Status.OK, contents.cells().get(2).status());
    }

    @Test
    void anUnsupportedOperationAndAnExhaustedHeapAreRecordedWithTheirOwnStatus(@TempDir Path directory)
            throws IOException {
        final Path file = directory.resolve("segment.jsonl");
        final int[] calls = {0};
        final TimeSegmentRun.CellRunner runner = cell -> {
            calls[0]++;
            if (calls[0] == 1) {
                throw new UnsupportedOperationException("a set has no values");
            }
            if (calls[0] == 2) {
                throw new OutOfMemoryError("Java heap space");
            }
            if (calls[0] == 3) {
                throw new java.io.IOException("fork", new RuntimeException("java.lang.OutOfMemoryError: heap"));
            }
            return TimeCellResult.measured(cell.id(), 5.0, 0.1, List.of(5.0), 5);
        };
        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header())) {
            TimeSegmentRun.runSegment(SEGMENT, runner, writer, Set.of(), quiet());
        }

        final List<TimeCellResult> cells = TimeRawFile.read(file).cells();
        assertEquals(TimeCellResult.Status.NOT_APPLICABLE, cells.get(0).status());
        assertEquals(TimeCellResult.Status.OUT_OF_MEMORY, cells.get(1).status());
        assertEquals(TimeCellResult.Status.OUT_OF_MEMORY, cells.get(2).status());
        assertEquals(TimeCellResult.Status.OK, cells.get(3).status());
    }

    @Test
    void settledCellsAreSkippedAndTheRunCanBeCompletedInAnotherProcess(@TempDir Path directory) throws IOException {
        final Path file = directory.resolve("segment.jsonl");
        final int cut = 5;
        final TimeSegmentRun.CellRunner firstProcess = new TimeSegmentRun.CellRunner() {
            private int count;

            @Override
            public TimeCellResult run(TimeCell cell) {
                if (++count > cut) {
                    throw new Error("the window ended");
                }
                return TimeCellResult.measured(cell.id(), 1.0, 0.0, List.of(1.0), 1);
            }
        };
        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header())) {
            org.junit.jupiter.api.Assertions.assertThrows(Error.class,
                    () -> TimeSegmentRun.runSegment(SEGMENT, firstProcess, writer, Set.of(), quiet()));
        }
        assertEquals(null, TimeRawFile.read(file).end());
        assertEquals(cut, TimeRawFile.read(file).cells().size(), "what was measured before the kill is on disk");

        final List<String> secondRan = new ArrayList<>();
        try (TimeRawFile.Writer writer = TimeRawFile.resume(file, header())) {
            final TimeSegmentRun.Summary summary = TimeSegmentRun.runSegment(SEGMENT, cell -> {
                secondRan.add(cell.id());
                return TimeCellResult.measured(cell.id(), 2.0, 0.0, List.of(2.0), 1);
            }, writer, writer.existing().settledCells(), quiet());
            writer.finish(summary.toJson(0.0, 1));
            assertEquals(cut, summary.skipped());
        }

        assertEquals(SEGMENT.cells().size() - cut, secondRan.size());
        final TimeRawFile.Contents contents = TimeRawFile.read(file);
        assertNotNull(contents.end());
        assertEquals(SEGMENT.cells().size(), contents.cells().size());
    }

    @Test
    void thePlanListsEverySegmentWithItsHoursAndFitsTheWindow() {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        final boolean fits = TimeSegmentRun.printPlan(true, 2, new PrintStream(bytes));
        final String plan = bytes.toString();

        assertTrue(fits, plan);
        assertTrue(plan.contains("maps-object-lookup-t1"), plan);
        assertTrue(plan.contains("total"), plan);
    }
}
