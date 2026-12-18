package org.j4work.collections.benchmarks.cli.timescorecard.segment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.RowFilter;
import org.j4work.collections.measurement.format.TimeCellResult;
import org.j4work.collections.measurement.format.TimeRawFile;
import org.j4work.collections.measurement.format.TimeSegment;
import org.j4work.collections.measurement.format.TimeSegments;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * {@code --rows} of the segment runner: the plan listing, the header and the file of a filtered run, and the command
 * line. The plan of a filter and the name of its raw file are asserted by {@code RowFilterTest} in the format module.
 */
class TimeSegmentRunRowsTest {

    private static final String TRIE = "Scala TrieMap";
    private static final String SCALA = "JDK TreeMap";
    private static final int FORKS = 2;

    @Test
    void thePlanListingShowsTheReducedCellCountAndTheRows() {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        final boolean fits = TimeSegmentRun.printPlan(true, FORKS, RowFilter.parse(TRIE), new PrintStream(bytes));
        final String plan = bytes.toString(StandardCharsets.UTF_8);

        assertTrue(fits, plan);
        assertTrue(plan.contains("only the rows: " + TRIE), plan);
        assertTrue(plan.matches("(?s).*maps-object-structure-t1 +30 .*"), plan);
        assertTrue(plan.matches("(?s).*maps-object-lookup-t1 +18 .*"), plan);
        assertFalse(plan.contains("sets-"), "a segment without a cell of the row is not listed");
    }

    @Test
    void theHeaderNamesTheRunBesideTheCommitWhenARunIdIsGiven() {
        final TimeSegment segment = TimeSegments.byId("maps-object-structure-t1", true, FORKS);

        final Map<String, Object> named = TimeSegmentRun.header(segment,
                Map.of("host", "h", "commit", "abc", "run-id", "20261128T125005Z"), FORKS, List.of("-Xmx3g"),
                RowFilter.NONE, 0L);
        final Map<String, Object> unnamed = TimeSegmentRun.header(segment, Map.of("host", "h", "commit", "abc"),
                FORKS, List.of("-Xmx3g"), RowFilter.NONE, 0L);

        assertEquals("20261128T125005Z", named.get("runId"));
        assertEquals("abc", named.get("commit"));
        assertFalse(unnamed.containsKey("runId"));
    }

    @Test
    void theRawFileOfAFilteredRunHasAnotherNameAndAHeaderThatListsTheRows() {
        final RowFilter filter = RowFilter.parse(TRIE);
        final TimeSegment segment = TimeSegments.byId("maps-object-structure-t1", true, FORKS, filter);

        final Map<String, Object> header = TimeSegmentRun.header(segment, Map.of("host", "h", "commit", "abc"), FORKS,
                List.of("-Xmx3g"), filter, 0L);
        final Map<String, Object> full = TimeSegmentRun.header(TimeSegments.byId("maps-object-structure-t1", true,
                FORKS), Map.of("host", "h", "commit", "abc"), FORKS, List.of("-Xmx3g"), RowFilter.NONE,
                35L);

        assertEquals(List.of(TRIE), header.get("rows"));
        assertEquals(35L, full.get("settleSeconds"), "the seconds the runner waited are in the header");
        assertEquals((long) segment.cells().size(), header.get("cellCount"));
        assertFalse(full.containsKey("rows"), "the header of a full run is what it always was");
    }

    @Test
    void aFilteredRunWritesOnlyItsCellsAndItsFileIsNeverResumedAsAnotherRowsOrAFullRun(@TempDir Path directory)
            throws IOException {
        final RowFilter filter = RowFilter.parse(TRIE);
        final TimeSegment segment = TimeSegments.byId("maps-object-structure-t1", true, FORKS, filter);
        final Map<String, String> options = Map.of("host", "h", "commit", "abc");
        final Map<String, Object> header = TimeSegmentRun.header(segment, options, FORKS, List.of("-Xmx3g"),
                filter, 0L);
        final Path file = directory.resolve(filter.stem(segment.id()) + ".jsonl");
        final List<String> ran = new ArrayList<>();

        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header)) {
            final TimeSegmentRun.Summary summary = TimeSegmentRun.runSegment(segment, cell -> {
                ran.add(cell.id());
                return TimeCellResult.measured(cell.id(), 1.0, 0.0, List.of(1.0), 1);
            }, writer, Set.of(), new PrintStream(new ByteArrayOutputStream()));
            writer.finish(summary.toJson(0.0, 1));
        }

        assertEquals(30, ran.size());
        assertTrue(ran.stream().allMatch(id -> id.startsWith(TRIE + "|")));
        assertEquals(List.of(TRIE), TimeRawFile.read(file).header().get("rows"));
        final Map<String, Object> other = new LinkedHashMap<>(header);
        other.put("rows", List.of(SCALA));
        final Path unfinished = directory.resolve("unfinished.jsonl");
        try (TimeRawFile.Writer writer = TimeRawFile.create(unfinished, header)) {
            assertEquals(unfinished, writer.file());
        }
        assertThrows(IllegalStateException.class, () -> TimeRawFile.resume(unfinished, other));
        final Map<String, Object> full = new LinkedHashMap<>(header);
        full.remove("rows");
        assertThrows(IllegalStateException.class, () -> TimeRawFile.resume(unfinished, full));
    }

    @Test
    void theCommandLineOfTheRemoteScriptListsTheReducedPlanAndRefusesAnUnknownRow() {
        final PrintStream console = System.out;
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(bytes, true, StandardCharsets.UTF_8));
            TimeSegmentRun.run(new String[] {"2", "1", "--list", "--operation-group", "core", "--rows", TRIE});
        } catch (Exception failure) {
            throw new AssertionError(failure);
        } finally {
            System.setOut(console);
        }

        final String listing = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(listing.contains("maps-object-structure-t1"), listing);
        assertTrue(listing.contains("only the rows: " + TRIE), listing);
        assertThrows(IllegalArgumentException.class, () -> TimeSegmentRun.run(new String[] {"2", "1", "--list",
            "--rows", "j4work NoSuchMap"}));
    }
}
