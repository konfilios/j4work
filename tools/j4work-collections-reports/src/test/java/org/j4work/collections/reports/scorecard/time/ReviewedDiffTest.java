package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A reviewed diff between two commits of a run: the merge records it and the README prints it. The guard that lifts
 * the refusal lives in the internal area and is tested there.
 */
class ReviewedDiffTest {

    private static final String CHM_MAIN = "collections/core/j4work-collections/src/main/A.java";
    private static final String BENCHMARKS_MAIN =
            "collections/verification/j4work-collections-benchmarks/src/main/java/org/j4work/collections/benchmarks/";
    private static final String CHM_TEST = "collections/core/j4work-collections/src/test/ATest.java";

    @Test
    void theMergeRecordsTheReviewedPairAndANormalMergeIsUnchanged() throws IOException {
        final List<Path> files = TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED);
        final Map<String, Object> plain = TimeScorecardMerge.merge(files);
        final Map<String, Object> reviewed = TimeScorecardMerge.merge(files,
                List.of(ReviewedDiff.parse("aaa..bbb=x/A.java,x/B.java")));

        assertFalse(plain.containsKey("reviewedDiffs"));
        assertEquals(plain.get("runId"), TimeScorecardMerge.merge(files, List.of()).get("runId"));
        assertEquals("[{\"from\":\"aaa\",\"to\":\"bbb\",\"files\":[\"x/A.java\",\"x/B.java\"]}]",
                MiniJson.write(reviewed.get("reviewedDiffs")).replaceAll("\\s+", ""));
        assertEquals(List.of("x/A.java", "x/B.java"), ReviewedDiff.parse("aaa..bbb=x/A.java,x/B.java").files());
        assertThrows(IllegalArgumentException.class, () -> ReviewedDiff.parse("nonsense"));
    }

    @Test
    void theReadmeSaysTheDifferencesWereReviewedAndPointsAtTheRunFileAndAPlainRunPrintsNothingNew() throws IOException {
        final Path space;
        final Path data = RepositoryRoot.resolve("data", "scorecard");
        try (java.util.stream.Stream<Path> files = Files.list(data)) {
            space = files.filter(path -> path.getFileName().toString().startsWith("space-")).findFirst().orElseThrow();
        }
        final Object spaceDocument = MiniJson.parse(LegacyNames.read(space));
        final List<Path> files = TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED);

        final Object plainDocument = MiniJson.parse(MiniJson.write(TimeScorecardMerge.merge(files)));
        final String plain = TimeScorecardMarkdown.render(plainDocument, spaceDocument, "time-fixture.json",
                space.getFileName().toString()).pages().get("README.md");
        final String reviewed = TimeScorecardMarkdown.render(MiniJson.parse(MiniJson.write(
                TimeScorecardMerge.merge(files, List.of(ReviewedDiff.parse("aaa..bbb=x/A.java"))))),
                spaceDocument, "time-fixture.json", space.getFileName().toString()).pages().get("README.md");

        assertFalse(plain.contains("reviewed"));
        assertTrue(reviewed.replace("\n", " ").contains("The segments of this run were recorded at more than one "
                + "commit. The differences between those commits in the code that can move a time were reviewed, and "
                + "the pairs and their files are recorded in the run file [time-fixture.json]"), reviewed);
        assertFalse(reviewed.contains("x/A.java"), "the README does not print the files of a reviewed difference");
        assertFalse(reviewed.contains("```"), reviewed);
        assertEquals(List.of("x/A.java"), recordedFiles(TimeScorecardMerge.merge(files,
                List.of(ReviewedDiff.parse("aaa..bbb=x/A.java")))), "the run file still holds the files");
    }

    @Test
    void aMergeOfRunsRecordsAReviewedPairOfRunIdsAndRefusesAPairOfCommits(@TempDir Path directory) throws IOException {
        final List<Path> files = runIdFiles(directory);

        final Map<String, Object> merged = TimeScorecardMerge.merge(files,
                List.of(ReviewedDiff.parse("run-a..run-b=x/A.java")));

        assertFalse(merged.containsKey("commits"));
        assertEquals("[{\"from\":\"run-a\",\"to\":\"run-b\",\"files\":[\"x/A.java\"]}]",
                MiniJson.write(merged.get("reviewedDiffs")).replaceAll("\\s+", ""));
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> TimeScorecardMerge.merge(files, List.of(ReviewedDiff.parse("feedfacecafe..run-b=x/A.java"))));
        assertTrue(refused.getMessage().contains("feedfacecafe..run-b"), refused.getMessage());
    }

    private static List<Path> runIdFiles(Path directory) throws IOException {
        final List<Path> written = new ArrayList<>();
        int index = 0;
        for (final Path file : TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED)) {
            final String runId = index++ % 2 == 0 ? "run-a" : "run-b";
            final String text = Files.readString(file)
                    .replaceFirst("\"commit\":\"fixture\"", "\"runId\":\"" + runId + "\"");
            written.add(Files.writeString(directory.resolve(file.getFileName()), text));
        }
        return written;
    }

    private static List<?> recordedFiles(Map<String, Object> merged) {
        final Object diffs = MiniJson.parse(MiniJson.write(merged.get("reviewedDiffs")));
        return (List<?>) ((Map<?, ?>) ((List<?>) diffs).get(0)).get("files");
    }
}
