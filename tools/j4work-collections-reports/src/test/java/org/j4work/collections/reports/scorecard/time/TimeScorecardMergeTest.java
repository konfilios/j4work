package org.j4work.collections.reports.scorecard.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.RowFilter;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeCellResult;
import org.j4work.collections.measurement.format.TimeRawFile;
import org.j4work.collections.measurement.format.TimeRowSet;
import org.j4work.collections.measurement.format.TimeSegment;
import org.j4work.collections.measurement.format.TimeSegments;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TimeScorecardMergeTest {

    private static Map<String, Object> merged() throws IOException {
        return TimeScorecardMerge.merge(TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED));
    }

    private static TimeView view() throws IOException {
        return new TimeView(MiniJson.parse(MiniJson.write(merged())));
    }

    @Test
    void theMergeOfTheFixtureIsMarkedInventedAndNamedByItsContent() throws IOException {
        final Map<String, Object> document = merged();

        assertEquals(Boolean.TRUE, document.get("invented"));
        assertTrue(((String) document.get("runId")).matches("time-[0-9a-f]{12}"), (String) document.get("runId"));
        assertEquals(document.get("runId"), merged().get("runId"), "the merge is deterministic");
        assertEquals(SchemaIds.TIME_SCORECARD, document.get("schema"));
        assertEquals(List.of("fixture"), document.get("commits"));
    }

    @Test
    void gapsKeepTheirStatusAndReasonAndACellThatNeverRanIsNotRun() throws IOException {
        final TimeView view = view();

        final TimeView.Cell failed = view.cell("Eclipse UnifiedMap", KeyKind.OBJECT, SizeClass.ONE, "getMiss", 1)
                .orElseThrow();
        final TimeView.Cell exhausted = view.cell("fastutil Object2ObjectOpenHashMap", KeyKind.OBJECT,
                SizeClass.HUGE, "putNewChurn", 1).orElseThrow();
        final TimeView.Cell notRun = view.cell("JDK HashMap", KeyKind.OBJECT, SizeClass.SMALL, "getHit", 1)
                .orElseThrow();

        assertEquals("failed", failed.status());
        assertTrue(failed.reason().contains("invented failure"));
        assertEquals("out-of-memory", exhausted.status());
        assertEquals("not-run", notRun.status());
        assertFalse(notRun.measured());
        assertTrue(Double.isNaN(notRun.score()));
    }

    @Test
    void aCellOfASegmentThatWasNotRunHasNoEntryAndAMeasuredCellHasItsForksAndSegment() throws IOException {
        final TimeView view = view();

        assertTrue(view.cell("JDK HashMap", KeyKind.INT, SizeClass.SMALL, "getHit", 1).isEmpty(),
                "int keys are not in the fixture");
        final TimeView.Cell hit = view.cell("JDK HashMap", KeyKind.OBJECT, SizeClass.MEDIUM, "getHit", 1)
                .orElseThrow();
        assertTrue(hit.measured());
        assertEquals(2, hit.forkScores().size());
        assertEquals("maps-object-lookup-t1", hit.segment());
        assertTrue(hit.score() > 0);
        final TimeView.Cell tail = view.cell("JDK HashMap", KeyKind.OBJECT, SizeClass.LARGE, "tailGrowth", 1)
                .orElseThrow();
        assertEquals(7, tail.forkScores().size());
        assertEquals(7, ((List<?>) tail.detail().get("max")).size());
    }

    @Test
    void aSegmentThatBreaksTheLoadRuleIsCarriedAndMarkedNotAssessed() throws IOException {
        final TimeView view = view();

        assertEquals(List.of("maps-object-structure-t1"), view.notAssessedSegments());
        assertTrue(view.cell("JDK HashMap", KeyKind.OBJECT, SizeClass.MEDIUM, "iterateKeys", 1).orElseThrow()
                .measured(), "the numbers are still there");
        assertTrue(TimeScorecardMerge.assessed(0.4, 0.5, 2.5, 1), "the highest load at one thread plus 1.5");
        assertFalse(TimeScorecardMerge.assessed(0.4, 0.5, 2.51, 1));
        assertFalse(TimeScorecardMerge.assessed(0.4, null, 1.0, 1), "an unknown load is not assessed");
    }

    @Test
    void anIncompleteFileAForeignCellAndASegmentTwiceAreRefused(@TempDir Path directory) throws IOException {
        final String id = "maps-object-lookup-t4";
        final Path source = TimeFixture.COMMITTED.resolve(id + ".jsonl");
        final List<String> lines = Files.readAllLines(source);

        final Path incomplete = directory.resolve("incomplete.jsonl");
        Files.write(incomplete, lines.subList(0, lines.size() - 1), StandardCharsets.UTF_8);
        assertTrue(assertThrows(IllegalStateException.class, () -> TimeScorecardMerge.merge(List.of(incomplete)))
                .getMessage().contains("not complete"));

        final Path foreign = directory.resolve("foreign.jsonl");
        final List<String> withForeign = new java.util.ArrayList<>(lines);
        withForeign.add(lines.size() - 1, "{\"cell\":\"JDK HashMap|OBJECT|ONE|size|1\",\"status\":\"failed\","
                + "\"reason\":\"x\"}");
        Files.write(foreign, withForeign, StandardCharsets.UTF_8);
        assertTrue(assertThrows(IllegalStateException.class, () -> TimeScorecardMerge.merge(List.of(foreign)))
                .getMessage().contains("not in the segment"));

        final Path copy = directory.resolve("copy.jsonl");
        Files.copy(source, copy);
        assertTrue(assertThrows(IllegalStateException.class, () -> TimeScorecardMerge.merge(List.of(source, copy)))
                .getMessage().contains("two raw files for the segment"));
    }

    @Test
    void aChangedCellChangesTheRunId(@TempDir Path directory) throws IOException {
        final String id = "maps-object-lookup-t4";
        final List<String> lines = Files.readAllLines(TimeFixture.COMMITTED.resolve(id + ".jsonl"));
        lines.set(1, lines.get(1).replaceFirst("\"score\":[0-9.]+", "\"score\":1.0"));
        final Path changed = directory.resolve(id + ".jsonl");
        Files.write(changed, lines, StandardCharsets.UTF_8);

        assertNotEquals(TimeScorecardMerge.merge(List.of(TimeFixture.COMMITTED.resolve(id + ".jsonl"))).get("runId"),
                TimeScorecardMerge.merge(List.of(changed)).get("runId"));
    }

    @Test
    void theToolWritesOneContentNamedFileAndDeletesNothing(@TempDir Path directory) throws IOException {
        final Path data = directory.resolve("data");
        Files.createDirectories(data);
        Files.writeString(data.resolve("time-000000000000.json"), "{\"old\":true}");
        Files.writeString(data.resolve("space-keep.json"), "{}");

        TimeScorecardMerge.run(new String[] {TimeFixture.COMMITTED.toString(), data.toString()});

        try (java.util.stream.Stream<Path> files = Files.list(data)) {
            final List<String> names = files.map(file -> file.getFileName().toString()).sorted().toList();
            assertEquals(3, names.size(), names.toString());
            assertTrue(names.contains("space-keep.json"));
            assertTrue(names.contains("time-000000000000.json"), "the old merged file survives");
            assertTrue(names.stream().anyMatch(name -> name.matches("time-[0-9a-f]{12}\\.json")
                    && !name.equals("time-000000000000.json")));
        }
        assertEquals("{\"old\":true}", Files.readString(data.resolve("time-000000000000.json")),
                "the old file is byte-identical");
    }

    @Test
    void theRemovedKeepOptionIsAnUnexpectedArgument(@TempDir Path directory) {
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> TimeScorecardMerge.run(new String[] {TimeFixture.COMMITTED.toString(), directory.toString(),
                    "--keep", "time-111111111111.json"}));

        assertTrue(refused.getMessage().contains("--keep"), refused.getMessage());
    }

    private static final String STRUCTURE = "maps-object-structure-t1";
    private static final String TRIE = "Scala TrieMap";
    private static final String SCALA = "JDK TreeMap";

    /**
     * A raw file of the segment holding the invented result of every cell of the plan that the predicate keeps, under
     * the header of the committed fixture file with another commit and, for a filtered file, its rows.
     */
    private static Path rawFile(Path directory, String name, String commit, List<String> rows,
            Predicate<TimeCell> keeps) throws IOException {
        return rawFile(directory, name, commit, rows, keeps, 1.0);
    }

    /**
     * As above, a measured cell of a JMH operation scaled by {@code scale}, so that two files differ in values.
     */
    private static Path rawFile(Path directory, String name, String commit, List<String> rows,
            Predicate<TimeCell> keeps, double scale) throws IOException {
        return rawFile(directory, name, commit, null, rows, keeps, scale);
    }

    /**
     * As above, with the header date set when {@code date} is not null.
     */
    private static Path rawFile(Path directory, String name, String commit, String date, List<String> rows,
            Predicate<TimeCell> keeps, double scale) throws IOException {
        final TimeSegment whole = TimeSegments.byId(STRUCTURE, true, 2);
        final TimeRawFile.Contents committed = TimeRawFile.read(TimeFixture.COMMITTED.resolve(STRUCTURE + ".jsonl"));
        final Map<String, Object> header = new LinkedHashMap<>(committed.header());
        header.put("commit", commit);
        if (date != null) {
            header.put("date", date);
        }
        if (!rows.isEmpty()) {
            header.put("rows", new ArrayList<Object>(rows));
        }
        final Path file = directory.resolve(name);
        try (TimeRawFile.Writer writer = TimeRawFile.create(file, header)) {
            for (final TimeCell cell : whole.cells()) {
                if (keeps.test(cell)) {
                    writer.append(scaled(TimeFixture.result(cell), scale));
                }
            }
            writer.finish(Map.of("ok", 1L, "failed", 0L, "notApplicable", 0L, "outOfMemory", 0L,
                    "skippedSettled", 0L, "maxLoad1", 1.0, "loadAfter", 0.5, "seconds", 1L));
        }
        return file;
    }

    private static TimeCellResult scaled(TimeCellResult result, double scale) {
        if (result.status() != TimeCellResult.Status.OK || !result.detail().isEmpty()) {
            return result;
        }
        return TimeCellResult.measured(result.cell(), result.score() * scale, result.error() * scale,
                result.forkScores().stream().map(score -> score * scale).toList(), result.iterations());
    }

    private static Path completeRunFileWithoutTheTrie(Path directory) throws IOException {
        return rawFile(directory, STRUCTURE + ".jsonl", "completecommit", List.of(), cell -> !cell.row().equals(TRIE));
    }

    private static Path trieFile(Path directory) throws IOException {
        final String name = RowFilter.parse(TRIE).stem(STRUCTURE) + ".jsonl";
        return rawFile(directory, name, "triecommit", List.of(TRIE), cell -> cell.row().equals(TRIE), TRIE_SCALE);
    }

    /**
     * A complete run's file that holds every cell of the plan, the cells of the trie among them.
     */
    private static Path completeRunFile(Path directory) throws IOException {
        return rawFile(directory, STRUCTURE + ".jsonl", "completecommit", List.of(), cell -> true);
    }

    private static Path filteredFile(Path directory, String name, String commit, List<String> rows)
            throws IOException {
        return rawFile(directory, name, commit, rows, cell -> rows.contains(cell.row()), TRIE_SCALE);
    }

    private static final double TRIE_SCALE = 2.0;

    @Test
    void theCompleteRunsFileAndTheFilteredFileOfAnotherRowMergeIntoTheUnionOfTheirCells(@TempDir Path directory)
            throws IOException {
        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(completeRunFileWithoutTheTrie(directory),
                trieFile(directory)));
        final TimeView view = new TimeView(MiniJson.parse(MiniJson.write(document)));

        for (final TimeCell cell : TimeSegments.byId(STRUCTURE, true, 2).cells()) {
            final TimeView.Cell merged = view.cell(cell.row(), KeyKind.valueOf(cell.kind()),
                    SizeClass.valueOf(cell.sizeClass()), cell.operation(), cell.threads()).orElseThrow();
            assertEquals("ok", merged.status(), cell.id() + " is measured, in one file or the other");
            assertEquals(STRUCTURE, merged.segment(), cell.id());
        }
        assertTrue(view.cell(TRIE, KeyKind.OBJECT, SizeClass.MEDIUM, "snapshot", 1).orElseThrow().measured());
        assertTrue(view.cell(TRIE, KeyKind.OBJECT, SizeClass.MEDIUM, "snapshotIterate", 1).orElseThrow().measured());
        assertEquals(List.of("completecommit", "triecommit"), document.get("commits"));
    }

    @Test
    void everyRowRecordsTheCommitItWasMeasuredAtAndEachFileHasItsOwnSegmentDocument(@TempDir Path directory)
            throws IOException {
        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(completeRunFileWithoutTheTrie(directory),
                trieFile(directory)));

        final Map<String, List<?>> commitsOfRows = new LinkedHashMap<>();
        for (final Object row : (List<?>) document.get("rows")) {
            final Map<?, ?> rowDocument = (Map<?, ?>) row;
            commitsOfRows.put((String) rowDocument.get("key"), (List<?>) rowDocument.get("commits"));
        }
        assertEquals(List.of("triecommit"), commitsOfRows.get(TRIE));
        assertEquals(List.of("completecommit"), commitsOfRows.get(SCALA));
        final List<?> segments = (List<?>) document.get("segments");
        assertEquals(2, segments.size());
        final Map<?, ?> completeRun = (Map<?, ?>) segments.get(0);
        final Map<?, ?> filtered = (Map<?, ?>) segments.get(1);
        assertEquals(STRUCTURE, completeRun.get("segment"));
        assertEquals("completecommit", completeRun.get("commit"));
        assertEquals(null, completeRun.get("rows"));
        assertEquals(STRUCTURE, filtered.get("segment"));
        assertEquals("triecommit", filtered.get("commit"));
        assertEquals(List.of(TRIE), filtered.get("rows"));
        assertEquals(0L, ((Map<?, ?>) completeRun.get("cells")).get("not-run"),
                "the cells of the claimed row are not missing from the complete run's file");
        assertEquals(0L, ((Map<?, ?>) filtered.get("cells")).get("not-run"));
        assertEquals(30L, ((Map<?, ?>) filtered.get("cells")).get("ok"));
    }

    @Test
    void aCorrectedCommitLabelKeepsTheRecordedValueAndTheReasonInTheSegmentDocument(@TempDir Path directory)
            throws IOException {
        final Path corrected = completeRunFileWithoutTheTrie(directory);
        final List<String> lines = new ArrayList<>(Files.readAllLines(corrected));
        final Map<String, Object> header = new LinkedHashMap<>();
        ((Map<?, ?>) MiniJson.parse(lines.get(0))).forEach((key, value) -> header.put((String) key, value));
        header.put("commitRecorded", "checkoutcommit");
        header.put("commitCorrection", "labelled from the checkout");
        lines.set(0, MiniJson.writeLine(header));
        Files.write(corrected, lines);

        final List<?> segments = (List<?>) TimeScorecardMerge.merge(List.of(corrected, trieFile(directory)))
                .get("segments");

        final Map<?, ?> completeRun = (Map<?, ?>) segments.get(0);
        assertEquals("completecommit", completeRun.get("commit"));
        assertEquals("checkoutcommit", completeRun.get("commitRecorded"));
        assertEquals("labelled from the checkout", completeRun.get("commitCorrection"));
        assertEquals("completecommit (recorded as checkoutcommit)", TimeScorecardMarkdown.runLabel(completeRun));
        final Map<?, ?> untouched = (Map<?, ?>) segments.get(1);
        assertFalse(untouched.containsKey("commitRecorded"), "a file whose label was never corrected gains no field");
        assertEquals("triecommit", TimeScorecardMarkdown.runLabel(untouched));
    }

    @Test
    void theOrderOfTheFilesDoesNotChangeTheCellsOrTheRowCommits(@TempDir Path directory) throws IOException {
        final Path completeRun = completeRunFileWithoutTheTrie(directory);
        final Path trie = trieFile(directory);

        final Map<String, Object> one = TimeScorecardMerge.merge(List.of(completeRun, trie));
        final Map<String, Object> other = TimeScorecardMerge.merge(List.of(trie, completeRun));

        assertEquals(MiniJson.write(one.get("cells")), MiniJson.write(other.get("cells")));
        assertEquals(MiniJson.write(one.get("rows")), MiniJson.write(other.get("rows")));
    }

    private static TimeView.Cell sizeCell(Map<String, Object> document, String row) throws IOException {
        return new TimeView(MiniJson.parse(MiniJson.write(document))).cell(row, KeyKind.OBJECT, SizeClass.MEDIUM,
                "size", 1).orElseThrow();
    }

    @Test
    void aFilteredFileSupersedesTheCompleteRunsCellsOfItsRowsWhateverTheirStatus(@TempDir Path directory)
            throws IOException {
        final Path completeRun = completeRunFile(directory);
        final Path trie = trieFile(directory);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(completeRun, trie));

        final TimeView.Cell fromFiltered = sizeCell(document, TRIE);
        final double completeRunScore = TimeFixture.result(TimeCell.parse(TRIE + "|OBJECT|MEDIUM|size|1")).score();
        assertEquals(completeRunScore * TRIE_SCALE, fromFiltered.score(), 1e-9,
                "the filtered file's value is the one kept");
        assertNotEquals(completeRunScore, fromFiltered.score());
        assertEquals("ok", fromFiltered.status());
        assertEquals(TimeFixture.result(TimeCell.parse(SCALA + "|OBJECT|MEDIUM|size|1")).score(),
                sizeCell(document, SCALA).score(), 1e-9, "another row is the complete run's");
        final Map<?, ?> segment = (Map<?, ?>) ((List<?>) document.get("segments")).get(0);
        assertEquals("completecommit", segment.get("commit"));
        final long trieCells = TimeSegments.byId(STRUCTURE, true, 2).cells().stream()
                .filter(cell -> cell.row().equals(TRIE)).count();
        assertEquals(Map.of("cells", trieCells, "rows", List.of(TRIE), "by", List.of(filteredName(TRIE))),
                segment.get("superseded"));
        final List<TimeCell> others = TimeSegments.byId(STRUCTURE, true, 2).cells().stream()
                .filter(cell -> !cell.row().equals(TRIE)).toList();
        final Map<?, ?> counts = (Map<?, ?>) segment.get("cells");
        for (final TimeCellResult.Status status : TimeCellResult.Status.values()) {
            assertEquals(others.stream().filter(cell -> TimeFixture.result(cell).status() == status).count(),
                    counts.get(status.id()), status.id());
        }
        assertEquals(0L, counts.get("not-run"));
        final Map<?, ?> filtered = (Map<?, ?>) ((List<?>) document.get("segments")).get(1);
        assertFalse(filtered.containsKey("superseded"), "only the file that lost cells says so");
        assertEquals(List.of("triecommit"), rowCommits(document).get(TRIE),
                "the complete run's commit is not listed for the superseded row");
        assertEquals(List.of("completecommit"), rowCommits(document).get(SCALA));
    }

    private static String filteredName(String... rows) {
        return RowFilter.parse(String.join(",", rows)).stem(STRUCTURE) + ".jsonl";
    }

    private static Map<String, List<?>> rowCommits(Map<String, Object> document) {
        final Map<String, List<?>> commitsOfRows = new LinkedHashMap<>();
        for (final Object row : (List<?>) document.get("rows")) {
            commitsOfRows.put((String) ((Map<?, ?>) row).get("key"), (List<?>) ((Map<?, ?>) row).get("commits"));
        }
        return commitsOfRows;
    }

    @Test
    void aSupersededCellOfAnyStatusIsNotAnErrorAndANonSupersededSegmentHasNoSupersededField(@TempDir Path directory)
            throws IOException {
        final Path trie = trieFile(directory);
        final Map<String, Object> plain = TimeScorecardMerge.merge(
                List.of(completeRunFileWithoutTheTrie(directory), trie));
        for (final Object segment : (List<?>) plain.get("segments")) {
            assertFalse(((Map<?, ?>) segment).containsKey("superseded"));
        }
        final Path completeRun = completeRunFile(Files.createDirectories(directory.resolve("whole")));
        final List<String> lines = new ArrayList<>(Files.readAllLines(completeRun));
        final String snapshot = lines.stream().filter(line -> line.contains(TRIE + "|OBJECT|MEDIUM|snapshot|1"))
                .findFirst().orElseThrow();
        lines.set(lines.indexOf(snapshot), "{\"cell\":\"" + TRIE + "|OBJECT|MEDIUM|snapshot|1\","
                + "\"status\":\"failed\",\"reason\":\"invented, superseded\"}");
        Files.write(completeRun, lines, StandardCharsets.UTF_8);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(completeRun, trie));

        assertEquals("ok", new TimeView(MiniJson.parse(MiniJson.write(document))).cell(TRIE, KeyKind.OBJECT,
                SizeClass.MEDIUM, "snapshot", 1).orElseThrow().status(), "the filtered file's cell, not the failure");
    }

    @Test
    void theOrderOfTheFilesDoesNotChangeTheMergeWhenCellsAreSuperseded(@TempDir Path directory) throws IOException {
        final Path completeRun = completeRunFile(directory);
        final Path trie = trieFile(directory);
        final Path scala = filteredFile(directory, filteredName(SCALA), "scalacommit", List.of(SCALA));

        final String one = MiniJson.write(TimeScorecardMerge.merge(List.of(completeRun, trie, scala)));
        assertEquals(one, MiniJson.write(TimeScorecardMerge.merge(List.of(scala, trie, completeRun))));
        assertEquals(one, MiniJson.write(TimeScorecardMerge.merge(List.of(trie, completeRun, scala))));
        final Map<?, ?> segment = (Map<?, ?>) ((List<?>) TimeScorecardMerge.merge(List.of(trie, scala, completeRun))
                .get("segments")).get(0);
        final Map<?, ?> superseded = (Map<?, ?>) segment.get("superseded");
        assertEquals(List.of(SCALA, TRIE), superseded.get("rows"), "in the order of the complete run");
        final List<String> names = List.of(filteredName(SCALA), filteredName(TRIE));
        assertEquals(names.stream().sorted().toList(), superseded.get("by"), "by file name");
    }

    @Test
    void theClaimOfARowIsWhatSupersedesItAndWithoutItTheCellsAreKeptOrRefused(@TempDir Path directory)
            throws IOException {
        final Path completeRun = completeRunFile(directory);
        final Path trie = trieFile(directory);
        final Path scala = filteredFile(directory, filteredName(SCALA), "scalacommit", List.of(SCALA));
        final Path claimsBoth = filteredFile(directory, filteredName(SCALA, TRIE), "bothcommit",
                List.of(SCALA, TRIE));

        // the control: with the claim of the second file, the row is superseded; without it, the complete run's cells
        // stay
        final Map<?, ?> withClaim = (Map<?, ?>) ((List<?>) TimeScorecardMerge.merge(List.of(completeRun, trie, scala))
                .get("segments")).get(0);
        assertEquals(List.of(SCALA, TRIE), ((Map<?, ?>) withClaim.get("superseded")).get("rows"));
        final Map<String, Object> withoutClaim = TimeScorecardMerge.merge(List.of(completeRun, trie));
        assertEquals(List.of(TRIE), ((Map<?, ?>) ((Map<?, ?>) ((List<?>) withoutClaim.get("segments")).get(0))
                .get("superseded")).get("rows"));
        assertEquals(List.of("completecommit"), rowCommits(withoutClaim).get(SCALA),
                "the complete run's cells are kept");

        // a file that holds cells of a row its header does not name is refused as foreign, not merged
        final Path unclaimed = rawFile(directory, "unclaimed.jsonl", "scalacommit", List.of(SCALA),
                cell -> cell.row().equals(SCALA) || cell.row().equals(TRIE));
        final IllegalStateException foreign = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(completeRun, unclaimed)));
        assertTrue(foreign.getMessage().contains("not in the segment " + STRUCTURE + " for the rows [" + SCALA + "]"),
                foreign.getMessage());

        // two filtered files that claim the same row stay an error, whatever the complete run's file holds
        final IllegalStateException twice = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(completeRun, trie, claimsBoth)));
        assertTrue(twice.getMessage().contains("is in two raw files") && twice.getMessage().contains(trie.toString())
                && twice.getMessage().contains(claimsBoth.toString()) && twice.getMessage().contains(TRIE + "|OBJECT|"),
                twice.getMessage());
        assertFalse(twice.getMessage().contains(completeRun.toString()), "the superseded file is not the culprit");
    }

    @Test
    void twoFilteredFilesThatShareARowAreRefusedAndBothAreNamed(@TempDir Path directory) throws IOException {
        final Path first = trieFile(directory);
        final Path second = rawFile(directory, "again.jsonl", "latercommit", List.of(TRIE),
                cell -> cell.row().equals(TRIE));

        final IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(completeRunFileWithoutTheTrie(directory), first, second)));

        assertTrue(refused.getMessage().contains(first.toString()) && refused.getMessage().contains(second.toString()),
                refused.getMessage());
    }

    @Test
    void aFilteredFilesCellOfAnotherRowAndAnUnknownRowInItsHeaderAreRefused(@TempDir Path directory)
            throws IOException {
        final Path stray = rawFile(directory, "stray.jsonl", "triecommit", List.of(TRIE),
                cell -> cell.row().equals(TRIE) || cell.row().equals(SCALA));
        final IllegalStateException foreign = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(stray)));
        assertTrue(foreign.getMessage().contains("not in the segment " + STRUCTURE + " for the rows [" + TRIE + "]"),
                foreign.getMessage());

        final Path unknown = rawFile(directory, "unknown.jsonl", "triecommit", List.of("j4work NoSuchMap"),
                cell -> false);
        assertTrue(assertThrows(IllegalArgumentException.class, () -> TimeScorecardMerge.merge(List.of(unknown)))
                .getMessage().contains("j4work NoSuchMap"));
    }

    @Test
    void aFilteredFileThatIsNotCompleteIsRefusedLikeAnyOther(@TempDir Path directory) throws IOException {
        final Path trie = trieFile(directory);
        final List<String> lines = Files.readAllLines(trie);
        final Path cut = directory.resolve("cut.jsonl");
        Files.write(cut, lines.subList(0, lines.size() - 1), StandardCharsets.UTF_8);

        assertTrue(assertThrows(IllegalStateException.class, () -> TimeScorecardMerge.merge(List.of(cut)))
                .getMessage().contains("not complete"));
    }

    @Test
    void aSegmentWithoutAFilteredFileStillRecordsWhatNeverRanAsNotRun(@TempDir Path directory) throws IOException {
        final Path completeRun = completeRunFileWithoutTheTrie(directory);

        final TimeView view = new TimeView(
                MiniJson.parse(MiniJson.write(TimeScorecardMerge.merge(List.of(completeRun)))));

        assertEquals("not-run", view.cell(TRIE, KeyKind.OBJECT, SizeClass.MEDIUM, "snapshot", 1).orElseThrow().status(),
                "no file answers for the row: the cell did not run");
        final Set<String> measuredRows = TimeSegments.byId(STRUCTURE, true, 2).cells().stream()
                .filter(cell -> !cell.row().equals(TRIE)).map(TimeCell::row).collect(Collectors.toSet());
        assertTrue(measuredRows.contains(SCALA));
        assertTrue(view.cell(SCALA, KeyKind.OBJECT, SizeClass.MEDIUM, "size", 1).orElseThrow().measured());
    }

    @Test
    void theToolMergesADirectoryHoldingTheCompleteRunsFileAndAFilteredFile(@TempDir Path directory) throws IOException {
        final Path raw = Files.createDirectories(directory.resolve("raw"));
        completeRunFileWithoutTheTrie(raw);
        trieFile(raw);
        final Path data = directory.resolve("data");

        TimeScorecardMerge.run(new String[] {raw.toString(), data.toString()});

        try (java.util.stream.Stream<Path> files = Files.list(data)) {
            assertEquals(1, files.count());
        }
    }

    private static final String EARLIER = "2026-11-19";
    private static final String LATER = "2026-11-24";
    private static final String CHM = "j4work ObjectObjectConcurrentHashMap";

    private static Path rowFile(Path directory, String name, String commit, String date, List<String> rows,
            double scale) throws IOException {
        return rawFile(directory, name, commit, date, rows, cell -> rows.contains(cell.row()), scale);
    }

    private static long cellsOf(String... rows) {
        final List<String> wanted = List.of(rows);
        return TimeSegments.byId(STRUCTURE, true, 2).cells().stream().filter(cell -> wanted.contains(cell.row()))
                .count();
    }

    private static Map<?, ?> segmentOf(Map<String, Object> document, String commit) {
        return ((List<?>) document.get("segments")).stream().map(segment -> (Map<?, ?>) segment)
                .filter(segment -> commit.equals(segment.get("commit"))).findFirst().orElseThrow();
    }

    private static double baseScore(String row) {
        return TimeFixture.result(TimeCell.parse(row + "|OBJECT|MEDIUM|size|1")).score();
    }

    private static void assertNoCells(Map<?, ?> segment) {
        final Map<?, ?> counts = (Map<?, ?>) segment.get("cells");
        for (final TimeCellResult.Status status : TimeCellResult.Status.values()) {
            assertEquals(0L, counts.get(status.id()), status.id());
        }
        assertEquals(0L, counts.get("not-run"));
    }

    @Test
    void aLaterFilteredFileSupersedesAnEarlierOneOfTheSameRowsInEveryOrder(@TempDir Path directory)
            throws IOException {
        final Path earlier = rowFile(directory, "earlier.jsonl", "commit1", EARLIER, List.of(TRIE), 1.5);
        final Path later = rowFile(directory, "later.jsonl", "commit2", LATER, List.of(TRIE), 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(earlier, later));

        assertEquals(MiniJson.write(document), MiniJson.write(TimeScorecardMerge.merge(List.of(later, earlier))));
        assertEquals(baseScore(TRIE) * 3.0, sizeCell(document, TRIE).score(), 1e-9, "the later file's value");
        final Map<?, ?> lost = segmentOf(document, "commit1");
        assertEquals(Map.of("cells", cellsOf(TRIE), "rows", List.of(TRIE), "by", List.of("later.jsonl")),
                lost.get("superseded"));
        assertNoCells(lost);
        assertEquals(List.of(TRIE), lost.get("rows"));
        assertFalse(segmentOf(document, "commit2").containsKey("superseded"));
        assertEquals(List.of("commit2"), rowCommits(document).get(TRIE), "only the commit of the file that answers");
    }

    @Test
    void anEarlierFilteredFileKeepsAnsweringForTheRowsTheLaterOneDoesNotList(@TempDir Path directory)
            throws IOException {
        final Path earlier = rowFile(directory, "earlier.jsonl", "commit1", EARLIER, List.of(TRIE, SCALA), 1.5);
        final Path later = rowFile(directory, "later.jsonl", "commit2", LATER, List.of(TRIE), 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(later, earlier));

        assertEquals(baseScore(TRIE) * 3.0, sizeCell(document, TRIE).score(), 1e-9, "A is the later file's");
        assertEquals(baseScore(SCALA) * 1.5, sizeCell(document, SCALA).score(), 1e-9, "B is the earlier file's");
        final Map<?, ?> lost = segmentOf(document, "commit1");
        assertEquals(Map.of("cells", cellsOf(TRIE), "rows", List.of(TRIE), "by", List.of("later.jsonl")),
                lost.get("superseded"));
        final Map<?, ?> counts = (Map<?, ?>) lost.get("cells");
        for (final TimeCellResult.Status status : TimeCellResult.Status.values()) {
            assertEquals(TimeSegments.byId(STRUCTURE, true, 2).cells().stream()
                    .filter(cell -> cell.row().equals(SCALA) && TimeFixture.result(cell).status() == status).count(),
                    counts.get(status.id()), status.id());
        }
        assertEquals(0L, counts.get("not-run"));
        assertEquals(List.of("commit2"), rowCommits(document).get(TRIE));
        assertEquals(List.of("commit1"), rowCommits(document).get(SCALA));
    }

    @Test
    void theCompleteRunsCellsAreSupersededAsBeforeWhenTwoFilteredFilesListTheRow(@TempDir Path directory)
            throws IOException {
        final Path completeRun = completeRunFile(directory);
        final Path earlier = rowFile(directory, "earlier.jsonl", "commit1", EARLIER, List.of(TRIE), 1.5);
        final Path later = rowFile(directory, "later.jsonl", "commit2", LATER, List.of(TRIE), 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(later, completeRun, earlier));

        assertEquals(MiniJson.write(document),
                MiniJson.write(TimeScorecardMerge.merge(List.of(completeRun, earlier, later))));
        assertEquals(baseScore(TRIE) * 3.0, sizeCell(document, TRIE).score(), 1e-9);
        assertEquals(baseScore(SCALA), sizeCell(document, SCALA).score(), 1e-9, "another row is the complete run's");
        assertEquals(Map.of("cells", cellsOf(TRIE), "rows", List.of(TRIE), "by", List.of("later.jsonl")),
                segmentOf(document, "completecommit").get("superseded"), "only the file that answers is named");
        assertEquals(Map.of("cells", cellsOf(TRIE), "rows", List.of(TRIE), "by", List.of("later.jsonl")),
                segmentOf(document, "commit1").get("superseded"));
        assertEquals(List.of("commit2"), rowCommits(document).get(TRIE));
    }

    @Test
    void twoFilesOfTheLatestDateAreAmbiguousAndAnUnorderableFileIsRefusedBothNamed(@TempDir Path directory)
            throws IOException {
        final Path one = rowFile(directory, "one.jsonl", "commit1", LATER, List.of(TRIE), 1.5);
        final Path two = rowFile(directory, "two.jsonl", "commit2", LATER, List.of(TRIE), 3.0);

        final IllegalStateException same = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(two, one)));
        assertTrue(same.getMessage().contains(TRIE) && same.getMessage().contains(STRUCTURE)
                && same.getMessage().contains(one.toString()) && same.getMessage().contains(two.toString())
                && same.getMessage().contains("same date " + LATER)
                && same.getMessage().contains("remove the ambiguity"), same.getMessage());

        // the control: the same two files under an earlier date for one of them merge, and a tie among the EARLIER
        // files is no ambiguity because a later file answers
        final Path older = rowFile(directory, "older.jsonl", "commit3", EARLIER, List.of(TRIE), 4.0);
        final Path oldest = rowFile(directory, "oldest.jsonl", "commit4", EARLIER, List.of(TRIE), 5.0);
        final Map<String, Object> tied = TimeScorecardMerge.merge(List.of(older, oldest, two));
        assertEquals(baseScore(TRIE) * 3.0, sizeCell(tied, TRIE).score(), 1e-9);
        assertEquals(List.of("two.jsonl"), ((Map<?, ?>) segmentOf(tied, "commit3").get("superseded")).get("by"));
        assertEquals(List.of("two.jsonl"), ((Map<?, ?>) segmentOf(tied, "commit4").get("superseded")).get("by"));

        final Path undated = rowFile(directory, "undated.jsonl", "commit5", EARLIER, List.of(TRIE), 1.5);
        Files.writeString(undated, Files.readString(undated).replaceFirst("\"date\":\"[^\"]*\",", ""));
        final IllegalStateException missing = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(undated, two)));
        assertTrue(missing.getMessage().contains(undated.toString()) && missing.getMessage().contains(TRIE)
                && missing.getMessage().contains(STRUCTURE), missing.getMessage());
        final Path malformed = rowFile(directory, "malformed.jsonl", "commit6", "19/11/2026", List.of(TRIE), 1.5);
        assertTrue(assertThrows(IllegalStateException.class, () -> TimeScorecardMerge.merge(List.of(two, malformed)))
                .getMessage().contains(malformed.toString()));
    }

    @Test
    void aFileWithoutADateIsNotRefusedWhenNoOtherFileListsItsRows(@TempDir Path directory) throws IOException {
        final Path undated = rowFile(directory, "undated.jsonl", "commit1", EARLIER, List.of(TRIE), 1.5);
        Files.writeString(undated, Files.readString(undated).replaceFirst("\"date\":\"[^\"]*\",", ""));
        final Path other = rowFile(directory, "other.jsonl", "commit2", LATER, List.of(SCALA), 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(other, undated));

        assertEquals(baseScore(TRIE) * 1.5, sizeCell(document, TRIE).score(), 1e-9);
        assertEquals(baseScore(SCALA) * 3.0, sizeCell(document, SCALA).score(), 1e-9);
        assertFalse(segmentOf(document, "commit1").containsKey("superseded"), "disjoint rows merge as before");
    }

    @Test
    void aRowUnderItsLegacyNameInAnEarlierFileIsTheSameRowAsUnderItsCurrentName(@TempDir Path directory)
            throws IOException {
        final Path earlier = rowFile(directory, "earlier.jsonl", "commit1", EARLIER, List.of(CHM), 1.5);
        Files.writeString(earlier, Files.readString(earlier).replace(CHM, "javakit ConcurrentHashMap"));
        final Path later = rowFile(directory, "later.jsonl", "commit2", LATER, List.of(CHM), 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(earlier, later));

        assertEquals(baseScore(CHM) * 3.0, sizeCell(document, CHM).score(), 1e-9);
        assertEquals(Map.of("cells", cellsOf(CHM), "rows", List.of(CHM), "by", List.of("later.jsonl")),
                segmentOf(document, "commit1").get("superseded"));
        // the control: on one date the two names are one row, so the pair is ambiguous and refused
        final Path sameDate = rowFile(directory, "same.jsonl", "commit3", EARLIER, List.of(CHM), 2.0);
        final IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(earlier, sameDate)));
        assertTrue(refused.getMessage().contains(CHM) && refused.getMessage().contains("same date"),
                refused.getMessage());
    }

    private static Path completeFileOf(Path directory, String name, String commit, String date, double scale)
            throws IOException {
        return rawFile(directory, name, commit, date, List.of(), cell -> true, scale);
    }

    private static Path withRunId(Path file, String runId) throws IOException {
        final List<String> lines = new ArrayList<>(Files.readAllLines(file));
        final Map<String, Object> header = new LinkedHashMap<>();
        ((Map<?, ?>) MiniJson.parse(lines.get(0))).forEach((key, value) -> header.put(String.valueOf(key), value));
        header.put("runId", runId);
        lines.set(0, MiniJson.writeLine(header));
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    private static List<String> rowsOfThePlan() {
        final Set<String> present = TimeSegments.byId(STRUCTURE, true, 2).cells().stream().map(TimeCell::row)
                .collect(Collectors.toSet());
        return TimeRowSet.rows().stream().map(RowMetadata::key).filter(present::contains).toList();
    }

    @Test
    void theLaterCompleteFileAnswersForTheSegmentAndTheEarlierOneIsSupersededWithAllItsCells(
            @TempDir Path directory) throws IOException {
        final Path older = rawFile(directory, STRUCTURE + ".jsonl", "commit1", EARLIER, List.of(),
                cell -> !cell.row().equals(CHM), 1.5);
        final Path newer = completeFileOf(directory, STRUCTURE + "--run-later.jsonl", "commit2", LATER, 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(older, newer));

        assertEquals(MiniJson.write(document), MiniJson.write(TimeScorecardMerge.merge(List.of(newer, older))));
        assertEquals(baseScore(TRIE) * 3.0, sizeCell(document, TRIE).score(), 1e-9, "the later file's value");
        assertEquals(baseScore(SCALA) * 3.0, sizeCell(document, SCALA).score(), 1e-9, "every row is the later file's");
        final Map<?, ?> lost = segmentOf(document, "commit1");
        final List<String> rowsOfTheOlderFile = rowsOfThePlan().stream().filter(row -> !row.equals(CHM)).toList();
        assertEquals(Map.of("cells", TimeSegments.byId(STRUCTURE, true, 2).cells().size() - cellsOf(CHM),
                "rows", rowsOfTheOlderFile, "by", List.of(STRUCTURE + "--run-later.jsonl")), lost.get("superseded"));
        assertNoCells(lost);
        assertEquals(baseScore(CHM) * 3.0, sizeCell(document, CHM).score(), 1e-9,
                "a row only the later run has is its own; the earlier file does not count it as not run");
        assertTrue(TimeView.supersededWhole(lost));
        assertFalse(segmentOf(document, "commit2").containsKey("superseded"));
        assertFalse(TimeView.supersededWhole(segmentOf(document, "commit2")));
        assertEquals(List.of("commit2"), rowCommits(document).get(TRIE), "only the commit of the file that answers");
    }

    @Test
    void theCellsOfASegmentWithTwoCompleteFilesAreThoseOfTheLaterFile(@TempDir Path directory) throws IOException {
        final Path older = completeFileOf(directory, STRUCTURE + ".jsonl", "commit1", EARLIER, 1.5);
        final Path newer = completeFileOf(directory, STRUCTURE + "--run-later.jsonl", "commit2", LATER, 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(older, newer));

        assertEquals(baseScore(TRIE) * 3.0, sizeCell(document, TRIE).score(), 1e-9, "the later file's value");
        assertEquals(baseScore(SCALA) * 3.0, sizeCell(document, SCALA).score(), 1e-9, "the later file's value");
    }

    @Test
    void theEarlierCompleteFileIsMarkedSupersededWholeByTheLaterOneAndTheLaterIsNot(@TempDir Path directory)
            throws IOException {
        final Path older = completeFileOf(directory, STRUCTURE + ".jsonl", "commit1", EARLIER, 1.5);
        final Path newer = completeFileOf(directory, STRUCTURE + "--run-later.jsonl", "commit2", LATER, 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(older, newer));

        assertTrue(segmentOf(document, "commit1").containsKey("superseded"));
        assertEquals(List.of(STRUCTURE + "--run-later.jsonl"),
                ((Map<?, ?>) segmentOf(document, "commit1").get("superseded")).get("by"));
        assertTrue(TimeView.supersededWhole(segmentOf(document, "commit1")));
        assertFalse(segmentOf(document, "commit2").containsKey("superseded"));
    }

    @Test
    void aTieOfTheDateAndTheRunIdOfTwoCompleteFilesIsRefusedWithBothFilesNamed(@TempDir Path directory)
            throws IOException {
        final Path first = withRunId(completeFileOf(directory, "first.jsonl", "commit1", LATER, 1.5), "run-a");
        final Path second = withRunId(completeFileOf(directory, "same.jsonl", "commit2", LATER, 3.0), "run-a");

        final IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(first, second)));

        assertTrue(refused.getMessage().contains("first.jsonl") && refused.getMessage().contains("same.jsonl"),
                refused.getMessage());
    }

    @Test
    void theRunIdBreaksATieInTheDateAndATieInBothIsRefusedWithBothFilesNamed(@TempDir Path directory)
            throws IOException {
        final Path first = withRunId(completeFileOf(directory, "first.jsonl", "commit1", LATER, 1.5), "run-a");
        final Path second = withRunId(completeFileOf(directory, "second.jsonl", "commit2", LATER, 3.0), "run-b");

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(second, first));

        assertEquals(baseScore(TRIE) * 3.0, sizeCell(document, TRIE).score(), 1e-9, "the later run id answers");
        assertEquals(List.of("second.jsonl"), ((Map<?, ?>) segmentOf(document, "commit1").get("superseded")).get("by"));

        final Path sameRun = withRunId(completeFileOf(directory, "same.jsonl", "commit3", LATER, 2.0), "run-b");
        final IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(second, sameRun)));
        assertTrue(refused.getMessage().contains("second.jsonl") && refused.getMessage().contains("same.jsonl"),
                refused.getMessage());
        final IllegalStateException withoutRunIds = assertThrows(IllegalStateException.class,
                () -> TimeScorecardMerge.merge(List.of(completeFileOf(directory, "a.jsonl", "commit4", LATER, 1.0),
                        completeFileOf(directory, "b.jsonl", "commit5", LATER, 2.0))));
        assertTrue(withoutRunIds.getMessage().contains("a.jsonl") && withoutRunIds.getMessage().contains("b.jsonl"),
                withoutRunIds.getMessage());
    }

    @Test
    void aFilteredFileEarlierThanTheCompleteFileIsSupersededForTheRowsItHoldsAndALaterOneSupersedesAsBefore(
            @TempDir Path directory) throws IOException {
        final Path complete = completeFileOf(directory, STRUCTURE + ".jsonl", "completecommit", LATER, 1.0);
        final Path earlier = rowFile(directory, "earlier.jsonl", "commit1", EARLIER, List.of(TRIE), 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(earlier, complete));

        assertEquals(baseScore(TRIE), sizeCell(document, TRIE).score(), 1e-9, "the complete file's value");
        final Map<?, ?> lost = segmentOf(document, "commit1");
        assertEquals(Map.of("cells", cellsOf(TRIE), "rows", List.of(TRIE), "by", List.of(STRUCTURE + ".jsonl")),
                lost.get("superseded"));
        assertNoCells(lost);
        assertFalse(segmentOf(document, "completecommit").containsKey("superseded"),
                "the complete file does not lose the rows of a file that is earlier than it");
        assertEquals(List.of("completecommit"), rowCommits(document).get(TRIE));

        final Path later = rowFile(directory, "later.jsonl", "commit2", "2026-12-01", List.of(TRIE), 2.0);
        final Map<String, Object> withLater = TimeScorecardMerge.merge(List.of(earlier, complete, later));
        assertEquals(baseScore(TRIE) * 2.0, sizeCell(withLater, TRIE).score(), 1e-9, "a later filtered file answers");
        assertEquals(List.of("later.jsonl"),
                ((Map<?, ?>) segmentOf(withLater, "completecommit").get("superseded")).get("by"));
    }

    @Test
    void aFilteredFileEarlierThanTheCompleteFileKeepsAnsweringForARowTheCompleteFileLacks(@TempDir Path directory)
            throws IOException {
        final Path complete = rawFile(directory, STRUCTURE + ".jsonl", "completecommit", LATER, List.of(),
                cell -> !cell.row().equals(TRIE), 1.0);
        final Path earlier = rowFile(directory, "earlier.jsonl", "commit1", EARLIER, List.of(TRIE), 3.0);

        final Map<String, Object> document = TimeScorecardMerge.merge(List.of(complete, earlier));

        assertEquals(baseScore(TRIE) * 3.0, sizeCell(document, TRIE).score(), 1e-9, "the row only the filtered has");
        assertFalse(segmentOf(document, "commit1").containsKey("superseded"));
    }
}
