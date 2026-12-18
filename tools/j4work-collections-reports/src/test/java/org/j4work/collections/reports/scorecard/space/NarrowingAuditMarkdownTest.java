package org.j4work.collections.reports.scorecard.space;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.reports.RepositoryRoot;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.reports.scorecard.space.ScorecardView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Which changes the narrowing audit page marks as flipping between the two header models, read from the COMMITTED audit
 * document: a change flips when it shrinks the instance under one model and not under the other. The audit itself
 * (every field covered, the sizes it computes) is asserted by {@code NarrowingAuditTest} over a fresh run.
 */
class NarrowingAuditMarkdownTest {

    private static final Path DATA = RepositoryRoot.resolve("data", "scorecard");
    private static final String SET = "org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet";
    private static final String MAP = "org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap";
    private static final String BASE_COUNT = "narrow ConcurrentHashTable.baseCount to int";
    private static final String CURRENT = "CURRENT";
    private static final String COMPACT = "COMPACT";

    private static Map<String, Object> audit;

    @BeforeAll
    static void readTheCommittedAudit() throws IOException {
        try (Stream<Path> files = Files.list(DATA)) {
            final List<Path> found = files.filter(path -> path.getFileName().toString().startsWith("narrowing-")
                    && path.getFileName().toString().endsWith(".json")).toList();
            assertEquals(1, found.size(), "exactly one committed narrowing audit file: " + found);
            audit = ScorecardView.asMap(MiniJson.parse(LegacyNames.read(found.get(0))));
        }
    }

    private static Map<String, Object> candidate(String className, String change) {
        for (final Object audited : ScorecardView.asList(audit.get("classes"))) {
            if (className.equals(ScorecardView.asMap(audited).get("name"))) {
                for (final Object entry : ScorecardView.asList(ScorecardView.asMap(audited).get("candidates"))) {
                    if (change.equals(ScorecardView.asMap(entry).get("change"))) {
                        return ScorecardView.asMap(entry);
                    }
                }
            }
        }
        throw new IllegalStateException("no candidate '" + change + "' of " + className);
    }

    private static long saved(Map<String, Object> candidate, String model) {
        return (Long) ScorecardView.asMap(candidate.get("saved")).get(model);
    }

    @Test
    void anIntCountFlipsInTheSetBecauseItSavesAWordOnlyUnderCompactHeaders() {
        final Map<String, Object> narrowing = candidate(SET, BASE_COUNT);

        assertEquals(0, saved(narrowing, CURRENT));
        assertEquals(8, saved(narrowing, COMPACT));
        assertTrue(NarrowingAuditMarkdown.flips(narrowing));
    }

    @Test
    void theMapObjectIsTheOppositeCaseAndFlipsToo() {
        final Map<String, Object> narrowing = candidate(MAP, BASE_COUNT);

        assertEquals(8, saved(narrowing, CURRENT));
        assertEquals(0, saved(narrowing, COMPACT));
        assertTrue(NarrowingAuditMarkdown.flips(narrowing));
    }

    @Test
    void aChangeThatSavesTheSameWordUnderBothModelsDoesNotFlip() {
        // negative control: the three narrowed fields of the set save 8 bytes under both models
        final Map<String, Object> all = candidate(SET, "narrow ConcurrentHashTable.sizeControl to short; "
                + "narrow ConcurrentHashTable.transferIndex to short; narrow ConcurrentHashTable.baseCount to int");

        assertEquals(8, saved(all, CURRENT));
        assertEquals(8, saved(all, COMPACT));
        assertFalse(NarrowingAuditMarkdown.flips(all));
    }

    @Test
    void theAuditKeepsItsSimulationAndSaysThatTheSpacePagesMeasureCompactHeaders() {
        final String page = NarrowingAuditMarkdown.render(audit, "narrowing-test.json").replaceAll("\\s+", " ");

        assertTrue(page.contains("the default model on this page is the running JDK 21 and its compact figures are "
                + "JOL's simulation"));
        assertTrue(page.contains("show compact headers measured on JDK 25"));
        assertTrue(page.contains("(space/maps/README.md)"), "the link to the space pages stays");
    }
}
