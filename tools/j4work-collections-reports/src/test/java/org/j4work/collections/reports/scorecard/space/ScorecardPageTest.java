package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The committed pages are reproducible: they equal what the renderers produce from the committed inputs.
 */
class ScorecardPageTest {

    private static final Path EVALUATION = RepositoryRoot.resolve("docs", "measurements", "scorecard");
    private static final Path DATA = RepositoryRoot.resolve("data", "scorecard");
    private static final Path SPACE = EVALUATION.resolve(ScorecardMarkdown.SPACE);

    @Test
    void everyCommittedSpacePageIsTheRenderingOfTheCommittedRunFile() throws IOException {
        final List<Path> runFiles;
        try (Stream<Path> files = Files.list(DATA)) {
            runFiles = files.filter(path -> path.getFileName().toString().startsWith("space-")).toList();
        }
        assertEquals(1, runFiles.size(), "exactly one committed space run file: " + runFiles);
        final Path runFile = runFiles.get(0);
        final Object document = MiniJson.parse(LegacyNames.read(runFile));

        final ScorecardMarkdown.Site site = ScorecardMarkdown.render(document, runFile.getFileName().toString());

        for (final Map.Entry<String, String> page : site.pages().entrySet()) {
            assertEquals(Files.readString(SPACE.resolve(page.getKey()), StandardCharsets.UTF_8), page.getValue(),
                    page.getKey());
        }
        final Set<String> committed = new TreeSet<>();
        try (Stream<Path> files = Files.walk(SPACE)) {
            files.filter(file -> file.toString().endsWith(".md")).forEach(file -> committed.add(
                    SPACE.relativize(file).toString()));
        }
        assertEquals(new TreeSet<>(site.pages().keySet()), committed, "no page outside the rendered set");
    }

    private static SpaceRun committedRun() throws IOException {
        try (Stream<Path> files = Files.list(DATA)) {
            final Path runFile = files.filter(path -> path.getFileName().toString().startsWith("space-")).findFirst()
                    .orElseThrow(() -> new IllegalStateException("no committed space run file"));
            return SpaceRunReader.read(MiniJson.parse(LegacyNames.read(runFile)));
        }
    }

    private static SpaceRow committedRow(String implementation, String name) throws IOException {
        return committedRun().row(implementation, name).orElseThrow(() -> new AssertionError(
                "the committed run file has no row " + implementation + " " + name));
    }

    @Test
    void theCommittedRunFileMeasuresTheSmallPolicyRowsWithATwoSlotFirstTable() throws IOException {
        final String[][] smallRows =
                {{"ObjectObjectConcurrentHashMap(SMALL)", "object-keys", "ObjectObjectConcurrentHashMap"},
            {"ObjectConcurrentHashSet(SMALL)", "object-keys", "ObjectConcurrentHashSet"},
            {"IntObjectConcurrentHashMap(SMALL)", "int-keys", "IntObjectConcurrentHashMap"},
            {"LongObjectConcurrentHashMap(SMALL)", "long-keys", "LongObjectConcurrentHashMap"}};
        for (final String[] names : smallRows) {
            final SpaceRow small = committedRow("j4work", names[0]);
            final SpaceRow plain = committedRow("j4work", names[2]);
            final SpaceCell smallOne = small.cell(names[1], "ONE").orElseThrow();
            final SpaceCell plainOne = plain.cell(names[1], "ONE").orElseThrow();

            assertEquals(2, smallOne.slots(), names[0] + ": two slots at ONE");
            assertEquals(16, plainOne.slots(), names[2] + ": sixteen slots at ONE");
            assertTrue(smallOne.size("CURRENT").structureBytes() < plainOne.size("CURRENT").structureBytes(),
                    names[0] + " is smaller than the default at ONE");
            assertEquals("policy initialTableLength = 2", small.minCapacity());
        }
    }

    @Test
    void theCommittedRunFileMeasuresAClearedShrinkOnClearRowFarBelowItsPlainTwin() throws IOException {
        final String[][] rows =
                {{"ObjectObjectConcurrentHashMap(shrink-on-clear)", "object-keys", "ObjectObjectConcurrentHashMap"},
            {"ObjectConcurrentHashSet(shrink-on-clear)", "object-keys", "ObjectConcurrentHashSet"},
            {"IntObjectConcurrentHashMap(shrink-on-clear)", "int-keys", "IntObjectConcurrentHashMap"}};
        for (final String[] names : rows) {
            final SpaceRow shrinking = committedRow("j4work", names[0]);
            final SpaceRow plain = committedRow("j4work", names[2]);
            final long shrunk = shrinking.clearedCell("LARGE", names[1]).orElseThrow().size("CURRENT")
                    .structureBytes();
            final long kept = plain.clearedCell("LARGE", names[1]).orElseThrow().size("CURRENT").structureBytes();

            assertTrue(shrunk < kept, names[0] + " keeps less than " + names[2] + " after a clear from LARGE");
            assertTrue(shrunk * 10 < kept, names[0] + " keeps a small table, not the grown one: " + shrunk + " against "
                    + kept);
        }
    }

    @Test
    void theSmallPolicyPageStatesTheRuleAndItsVerdictFromTheCommittedRunFile() throws IOException {
        final long before = committedRow("j4work", "ObjectObjectConcurrentHashMap").cell("object-keys", "EMPTY")
                .orElseThrow().size("CURRENT").structureBytes();
        final long after = committedRow("j4work", "ViewlessConcurrentHashMap").cell("object-keys", "EMPTY")
                .orElseThrow().size("CURRENT").structureBytes();
        final long structureAtOne = committedRow("j4work", "ObjectObjectConcurrentHashMap(SMALL)")
                .cell("object-keys", "ONE").orElseThrow().size("CURRENT").structureBytes();
        final ViewlessDecision decision = new ViewlessDecision(before, after, structureAtOne);

        final String page = Files.readString(SPACE.resolve("maps/small-policy.md"), StandardCharsets.UTF_8);

        assertTrue(page.contains("**The decision rule.**"), "the rule is written on the page");
        assertTrue(page.contains(decision.met() ? "The rule is **met**." : "The rule is **not met**."),
                "the verdict on the page is the rule applied to the run file's numbers");
        assertFalse(page.contains(decision.met() ? "The rule is **not met**." : "The rule is **met**."));
    }

    @Test
    void theCommittedFactsPageIsWhatTheFactsGeneratorRenders() throws IOException {
        final String committed = Files.readString(EVALUATION.resolve("scorecard-facts.md"), StandardCharsets.UTF_8);

        assertEquals(committed, FactsMarkdown.render());
    }

    @Test
    void theCommittedHiddenDecisionsPageIsTheTemplateFilledInFromTheCommittedRunFile() throws IOException {
        final Path data = DATA;
        final Path runFile;
        try (Stream<Path> files = Files.list(data)) {
            runFile = files.filter(path -> path.getFileName().toString().startsWith("space-")).findFirst()
                    .orElseThrow(() -> new IllegalStateException("no committed space run file"));
        }
        final Object run = MiniJson.parse(LegacyNames.read(runFile));

        final String page = HiddenDecisionsMarkdown.render(run, committedAudit(), HiddenDecisionsMarkdown.template());

        assertEquals(Files.readString(EVALUATION.resolve("hidden-decisions.md"), StandardCharsets.UTF_8), page);
    }

    private static Object committedAudit() throws IOException {
        try (Stream<Path> files = Files.list(DATA)) {
            final Path auditFile = files.filter(path -> path.getFileName().toString().startsWith("narrowing-"))
                    .findFirst().orElseThrow(() -> new IllegalStateException("no committed narrowing audit file"));
            return MiniJson.parse(LegacyNames.read(auditFile));
        }
    }

    @Test
    void theCommittedNarrowingPageIsTheRenderingOfTheCommittedAuditFile() throws IOException {
        final Path auditFile;
        try (Stream<Path> files = Files.list(DATA)) {
            auditFile = files.filter(path -> path.getFileName().toString().startsWith("narrowing-")).findFirst()
                    .orElseThrow(() -> new IllegalStateException("no committed narrowing audit file"));
        }
        final Object audit = MiniJson.parse(LegacyNames.read(auditFile));

        final String page = NarrowingAuditMarkdown.render(audit, auditFile.getFileName().toString());

        assertEquals(Files.readString(EVALUATION.resolve("narrowing-audit.md"), StandardCharsets.UTF_8), page);
    }
}
