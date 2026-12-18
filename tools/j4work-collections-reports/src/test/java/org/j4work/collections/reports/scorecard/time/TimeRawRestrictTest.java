package org.j4work.collections.reports.scorecard.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.RowFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Restricting a raw file to the rows of the time row set: the measured lines stay byte for byte, the header says what
 * was done, and the merge of the restricted files is the merge of a run that never had the other rows. The other row of
 * these tests is a name that is no row of the time row set.
 */
class TimeRawRestrictTest {

    private static final String SEGMENT = "maps-object-update-t1";
    private static final String FOREIGN = "Foreign Row";
    private static final Set<String> UNIVERSE = TimeRawRestrict.universeOnClassPath();

    private static RunLedger ledger(Path directory) throws IOException {
        final Path file = directory.resolve("runs.tsv");
        Files.writeString(file, "run-id\tdate\tcommit\tsuite\twhat\tpublic\n"
                + "20000101-fixture\t2000-01-01\tfixture\tscorecard\tthe fixture run\tyes\n");
        return RunLedger.read(file);
    }

    private static TimeRawRestrict.Outcome restrictWithLedger(Path file, Path output, Path directory,
            boolean overwrite) throws IOException {
        return TimeRawRestrict.restrict(file, output, UNIVERSE, ledger(directory), overwrite);
    }

    private static String publicHeader(String text) {
        return text.replaceFirst("\"commit\":\"fixture\"", "\"runId\":\"20000101-fixture\"");
    }

    private static List<String> lines(Path file) throws IOException {
        return Files.readAllLines(file, StandardCharsets.UTF_8);
    }

    private static String foreignLine(String operation) {
        return "{\"cell\":\"" + FOREIGN + "|OBJECT|ONE|" + operation + "|1\",\"status\":\"ok\",\"score\":1.5,"
                + "\"error\":0.015,\"forkScores\":[1.5,1.5],\"iterations\":10}";
    }

    /**
     * The committed fixture file of the segment with lines of the foreign row between the cells and the end line.
     */
    private static Path longerRun(Path directory, String name, String rowsHeaderOrNull) throws IOException {
        final List<String> source = lines(TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl"));
        final List<String> out = new ArrayList<>(source.subList(0, source.size() - 1));
        out.add(1, foreignLine("putExisting"));
        out.add(foreignLine("putNewChurn"));
        out.add(source.get(source.size() - 1));
        if (rowsHeaderOrNull != null) {
            out.set(0, out.get(0).replaceFirst("}$", ",\"rows\":" + rowsHeaderOrNull + "}"));
        }
        final Path file = directory.resolve(name);
        Files.createDirectories(file.getParent());
        Files.write(file, (String.join("\n", out) + "\n").getBytes(StandardCharsets.UTF_8));
        return file;
    }

    @Test
    void aFileWithNoCellToLeaveOutIsCopiedWithTheRunIdInPlaceOfTheCommit(@TempDir Path directory) throws IOException {
        final Path source = TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl");

        final TimeRawRestrict.Outcome outcome = restrictWithLedger(source, directory, directory, false);

        assertFalse(outcome.unchanged(), "the commit is left out");
        assertEquals(0, outcome.cellsOmitted());
        final String published = Files.readString(directory.resolve(SEGMENT + ".jsonl"));
        assertEquals(publicHeader(Files.readString(source)), published);
        assertFalse(published.contains("\"commit"), "no commit field in the public file");
        assertTrue(published.startsWith("{\"schema\":\"j4work-collections-time-raw-1\""));
    }

    @Test
    void aFileRecordedUnderTheOldProjectNamesIsRestrictedOnTheCurrentNamesAndKeepsItsRecordedLines(
            @TempDir Path directory) throws IOException {
        final String recorded = Files.readString(TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl"))
                .replace("\"cell\":\"j4work ", "\"cell\":\"javakit ");
        assertTrue(recorded.contains("\"cell\":\"javakit ObjectObjectConcurrentHashMap|"),
                "the file holds the old name");
        final Path old = directory.resolve("in/" + SEGMENT + ".jsonl");
        Files.createDirectories(old.getParent());
        Files.writeString(old, recorded);

        final TimeRawRestrict.Outcome whole = restrictWithLedger(old, directory.resolve("copy"), directory, false);
        assertEquals(0, whole.cellsOmitted(), "no row is left out only because it is recorded under its old name");
        assertEquals(publicHeader(recorded), Files.readString(whole.output()));

        final List<String> withForeign = new ArrayList<>(List.of(recorded.split("\n")));
        withForeign.add(withForeign.size() - 1, foreignLine("putExisting"));
        Files.writeString(old, String.join("\n", withForeign) + "\n");
        final TimeRawRestrict.Outcome cut = restrictWithLedger(old, directory.resolve("cut"), directory, false);
        assertEquals(1, cut.cellsOmitted(), "only the foreign row is left out");
        assertTrue(Files.readString(cut.output()).contains("\"cell\":\"javakit ObjectObjectConcurrentHashMap|"),
                "the kept lines are the recorded ones, under the old name");
    }

    @Test
    void theRestrictionKeepsEveryMeasuredLineVerbatimAndMarksTheHeader(@TempDir Path directory) throws IOException {
        final Path full = longerRun(directory, "in/" + SEGMENT + ".jsonl", null);
        final List<String> original = lines(TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl"));
        final Path out = directory.resolve("out");

        final TimeRawRestrict.Outcome outcome = restrictWithLedger(full, out, directory, false);

        assertFalse(outcome.unchanged());
        assertEquals(2, outcome.cellsOmitted());
        final List<String> restricted = lines(outcome.output());
        assertEquals(original.subList(1, original.size()), restricted.subList(1, restricted.size()),
                "the cell lines and the end line are those of a run that never had the other row");
        final Map<?, ?> header = (Map<?, ?>) MiniJson.parse(restricted.get(0));
        final Map<?, ?> expected = (Map<?, ?>) MiniJson.parse(publicHeader(original.get(0)));
        final Map<Object, Object> withoutMark = new LinkedHashMap<>(header);
        final Map<?, ?> origin = (Map<?, ?>) withoutMark.remove(TimeRawRestrict.RESTRICTED_FROM);
        assertEquals(List.copyOf(expected.entrySet()), List.copyOf(withoutMark.entrySet()),
                "every other field in its place");
        assertEquals(2L, origin.get("cellsOmitted"));
        assertEquals(64, String.valueOf(origin.get("sha256")).length());
        assertTrue(Files.readString(full).length() > Files.readString(outcome.output()).length());
    }

    @Test
    void theMergeOfTheRestrictedFileIsTheMergeOfTheRunThatNeverHadTheOtherRow(@TempDir Path directory)
            throws IOException {
        final Path full = longerRun(directory, "in/" + SEGMENT + ".jsonl", null);
        final Path out = directory.resolve("out");
        restrictWithLedger(full, out, directory, false);

        final Map<String, Object> restricted = TimeScorecardMerge.merge(TimeScorecardMerge.rawFilesIn(out));
        final Map<String, Object> plain = TimeScorecardMerge.merge(List.of(
                TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl")));

        assertEquals(MiniJson.write(plain.get("cells")), MiniJson.write(restricted.get("cells")));
        assertEquals(List.of("20000101-fixture"), restricted.get("runIds"));
        assertFalse(restricted.containsKey("commits"), "the merge of the public set names no commit");
    }

    @Test
    void anExistingOutputWithOtherContentIsRefusedUnlessAskedAndTheSameContentIsLeftAlone(@TempDir Path directory)
            throws IOException {
        final Path full = longerRun(directory, "in/" + SEGMENT + ".jsonl", null);
        final Path out = directory.resolve("out");
        final Path written = restrictWithLedger(full, out, directory, false).output();
        restrictWithLedger(full, out, directory, false);
        Files.writeString(written, "changed\n");

        assertThrows(IllegalStateException.class, () -> restrictWithLedger(full, out, directory, false));
        restrictWithLedger(full, out, directory, true);
        assertTrue(Files.readString(written).startsWith("{\"schema\""));
    }

    @Test
    void aFilteredFileListsOnlyTheRowsKeptAndTakesTheNameTheRunnerWouldGiveIt(@TempDir Path directory)
            throws IOException {
        final String rows = "[\"" + FOREIGN + "\",\"Scala TrieMap\"]";
        final Path full = longerRun(directory, "in/filtered.jsonl", rows);
        final Path out = directory.resolve("out");

        final TimeRawRestrict.Outcome outcome = restrictWithLedger(full, out, directory, false);

        assertEquals(RowFilter.parse("Scala TrieMap").stem(SEGMENT) + ".jsonl", outcome.output().getFileName()
                .toString());
        final Map<?, ?> header = (Map<?, ?>) MiniJson.parse(lines(outcome.output()).get(0));
        assertEquals(List.of("Scala TrieMap"), header.get("rows"));
    }

    @Test
    void aCompleteFileOfALaterRunOfTheSegmentKeepsItsRunNameWhenRestricted(@TempDir Path directory)
            throws IOException {
        final String name = SEGMENT + "--run-20000101-fixture.jsonl";
        final Path source = longerRun(directory.resolve("in"), name, null);
        final Path out = directory.resolve("out");

        final TimeRawRestrict.Outcome outcome = restrictWithLedger(source, out, directory, false);

        assertEquals(out.resolve(name), outcome.output());
        assertTrue(Files.exists(out.resolve(name)));
        assertFalse(Files.exists(out.resolve(SEGMENT + ".jsonl")), "not the name of the earlier run of the segment");
        assertEquals(2, outcome.cellsOmitted());
    }

    @Test
    void aFilteredFileWithNoRowKeptWritesNothing(@TempDir Path directory) throws IOException {
        final Path full = longerRun(directory, "in/filtered.jsonl", "[\"" + FOREIGN + "\"]");
        final Path out = directory.resolve("out");

        final TimeRawRestrict.Outcome outcome = restrictWithLedger(full, out, directory, false);

        assertNull(outcome.output());
        assertFalse(Files.exists(out));
    }

    @Test
    void aFileWhoseCommitIsInNoLedgerRowIsRefusedNamingTheLedgerAndTheCommit(@TempDir Path directory)
            throws IOException {
        final Path source = TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl");
        final Path other = directory.resolve("other.tsv");
        Files.writeString(other, "run-id\tdate\tcommit\tsuite\twhat\tpublic\n"
                + "20000102-other\t2000-01-02\tsomethingelse\tscorecard\tanother run\tyes\n");

        final IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> TimeRawRestrict.restrict(source, directory.resolve("o"), UNIVERSE, RunLedger.read(other), false));

        assertTrue(refused.getMessage().contains(other.toString()) && refused.getMessage().contains("fixture"),
                refused.getMessage());
        assertFalse(Files.exists(directory.resolve("o")));
    }

    @Test
    void aFileOfARunThatIsNotPublicIsLeftOutAndTheFileOfAPublicRunIsRestricted(@TempDir Path directory)
            throws IOException {
        final Path source = TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl");
        final Path ledgerFile = directory.resolve("closed.tsv");
        Files.writeString(ledgerFile, "run-id\tdate\tcommit\tsuite\twhat\tpublic\n"
                + "20000101-fixture\t2000-01-01\tfixture\tscorecard\tthe fixture run\tno\n");

        final TimeRawRestrict.Outcome left = TimeRawRestrict.restrict(source, directory.resolve("left"), UNIVERSE,
                RunLedger.read(ledgerFile), false);
        final TimeRawRestrict.Outcome kept = restrictWithLedger(source, directory.resolve("kept"), directory, false);

        assertNull(left.output());
        assertFalse(Files.exists(directory.resolve("left")));
        assertNotNull(kept.output());
        Files.writeString(ledgerFile, "run-id\tdate\tcommit\tsuite\twhat\tpublic\n"
                + "20000101-fixture\t2000-01-01\tfixture\tscorecard\tthe fixture run\tmaybe\n");
        assertThrows(IllegalStateException.class, () -> RunLedger.read(ledgerFile));
    }

    private static final String LEDGER_HEADER = "run-id\tdate\tcommit\tsuite\twhat\tpublic\n";

    private static Path withOwnRunId(Path directory, String runId) throws IOException {
        final Path file = directory.resolve("own/" + SEGMENT + ".jsonl");
        Files.createDirectories(file.getParent());
        Files.writeString(file, Files.readString(TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl"))
                .replaceFirst("\"commit\":\"fixture\"", "\"commit\":\"fixture\",\"runId\":\"" + runId + "\""));
        return file;
    }

    private static RunLedger rowOfTheCommit(Path directory, String publicValue) throws IOException {
        final Path file = directory.resolve("row.tsv");
        Files.writeString(file, LEDGER_HEADER
                + "20000103-row\t2000-01-03\tfixture\tscorecard\tthe row of the commit\t" + publicValue + "\n");
        return RunLedger.read(file);
    }

    @Test
    void aFileWhoseOwnRunIdIsInNoLedgerRowTakesTheRunIdOfTheRowOfItsCommit(@TempDir Path directory)
            throws IOException {
        final Path source = withOwnRunId(directory, "20000101T000000Z");

        final TimeRawRestrict.Outcome outcome = TimeRawRestrict.restrict(source, directory.resolve("o"), UNIVERSE,
                rowOfTheCommit(directory, "yes"), false);

        final String published = Files.readString(outcome.output());
        assertEquals(Files.readString(TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl"))
                .replaceFirst("\"commit\":\"fixture\"", "\"runId\":\"20000103-row\""), published);
        assertFalse(published.contains("\"commit"), "no commit field in the public file");
        assertFalse(published.contains("20000101T000000Z"), "the own run id is replaced by the one of the row");
    }

    @Test
    void aFileWhoseOwnRunIdIsInNoLedgerRowIsLeftOutWhenTheRowOfItsCommitIsNotPublic(@TempDir Path directory)
            throws IOException {
        final Path source = withOwnRunId(directory, "20000101T000000Z");

        final TimeRawRestrict.Outcome outcome = TimeRawRestrict.restrict(source, directory.resolve("o"), UNIVERSE,
                rowOfTheCommit(directory, "no"), false);

        assertNull(outcome.output());
        assertFalse(Files.exists(directory.resolve("o")));
    }

    @Test
    void aFileWhoseOwnRunIdIsInTheLedgerKeepsItAndItsCommitRowIsNotConsulted(@TempDir Path directory)
            throws IOException {
        final Path source = withOwnRunId(directory, "20000101-fixture");
        final Path ledgerFile = directory.resolve("both.tsv");
        Files.writeString(ledgerFile, LEDGER_HEADER
                + "20000101-fixture\t2000-01-01\telsewhere\tscorecard\tthe own run\tyes\n"
                + "20000103-row\t2000-01-03\tfixture\tscorecard\tthe row of the commit\tno\n");

        final TimeRawRestrict.Outcome outcome = TimeRawRestrict.restrict(source, directory.resolve("o"), UNIVERSE,
                RunLedger.read(ledgerFile), false);

        assertEquals(publicHeader(Files.readString(TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl"))),
                Files.readString(outcome.output()));
    }

    @Test
    void aFileWhoseOwnRunIdAndCommitAreInNoLedgerRowIsRefusedNamingTheLedgerAndTheCommit(@TempDir Path directory)
            throws IOException {
        final Path source = withOwnRunId(directory, "20000101T000000Z");
        final Path other = directory.resolve("other.tsv");
        Files.writeString(other, LEDGER_HEADER
                + "20000102-other\t2000-01-02\tsomethingelse\tscorecard\tanother run\tyes\n");

        final IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> TimeRawRestrict.restrict(source, directory.resolve("o"), UNIVERSE, RunLedger.read(other), false));

        assertTrue(refused.getMessage().contains(other.toString()) && refused.getMessage().contains("fixture"),
                refused.getMessage());
        assertFalse(Files.exists(directory.resolve("o")));
    }

    @Test
    void aFileWithoutAnEndLineIsRefused(@TempDir Path directory) throws IOException {
        final List<String> source = lines(TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl"));
        final Path file = directory.resolve("torn.jsonl");
        Files.write(file, (String.join("\n", source.subList(0, source.size() - 1)) + "\n")
                .getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalStateException.class,
                () -> restrictWithLedger(file, directory.resolve("o"), directory, false));
    }

    @Test
    void aCompleteRunFileAndAFilteredFileThatHoldAPublicAndANonPublicRowMergeWithThePublicRowSuperseded(
            @TempDir Path directory) throws IOException {
        final String publicRow = "JDK HashMap";
        final Path completeRun = longerRun(directory, "in/" + SEGMENT + ".jsonl", null);
        final List<String> source = lines(TimeFixture.COMMITTED.resolve(SEGMENT + ".jsonl"));
        final List<String> filtered = new ArrayList<>();
        filtered.add(source.get(0).replaceFirst("}$", ",\"rows\":[\"" + FOREIGN + "\",\"" + publicRow + "\"]}"));
        final long publicCells = source.stream().skip(1).filter(line -> line.contains("\"" + publicRow + "|"))
                .peek(filtered::add).count();
        filtered.add(foreignLine("putExisting"));
        filtered.add(source.get(source.size() - 1));
        final Path later = directory.resolve("in/later.jsonl");
        Files.write(later, (String.join("\n", filtered) + "\n").getBytes(StandardCharsets.UTF_8));
        final Path out = directory.resolve("out");

        restrictWithLedger(completeRun, out, directory, false);
        restrictWithLedger(later, out, directory, false);
        final Map<String, Object> merged = TimeScorecardMerge.merge(TimeScorecardMerge.rawFilesIn(out));

        assertTrue(publicCells > 0);
        final Map<?, ?> segment = (Map<?, ?>) ((List<?>) merged.get("segments")).get(0);
        assertEquals(Map.of("cells", publicCells, "rows", List.of(publicRow),
                "by", List.of(RowFilter.parse(publicRow).stem(SEGMENT) + ".jsonl")), segment.get("superseded"));
        assertFalse(MiniJson.write(merged).contains(FOREIGN), "the non-public row is in neither file any more");
    }
}
