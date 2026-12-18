package org.j4work.collections.reports.scorecard.space;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.ValueKind;
import org.j4work.collections.reports.RepositoryRoot;
import org.junit.jupiter.api.Test;

/**
 * Both schemas of the space run are read into the one in-memory form.
 */
class SpaceRunReaderTest {

    private static final String CURRENT = "CURRENT";
    private static final String COMPACT = "COMPACT";
    private static final String OBJECT_KEYS = "object-keys";
    private static final String INT_INT = "int-keys-int-values";

    private static SpaceRun measuredFixture() throws IOException {
        final String resource = "/scorecard/space-schema-7/space-155918b4a4d2.json";
        try (InputStream stream = SpaceRunReaderTest.class.getResourceAsStream(resource)) {
            return SpaceRunReader.read(MiniJson.parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8)));
        }
    }

    private static Object fixtureDocument() throws IOException {
        final String resource = "/scorecard/space-schema-7/space-155918b4a4d2.json";
        try (InputStream stream = SpaceRunReaderTest.class.getResourceAsStream(resource)) {
            return MiniJson.parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static SpaceRun committedRun() throws IOException {
        final Object document = MiniJson.parse(LegacyNames.read(
                RepositoryRoot.resolve("data", "scorecard", "superseded", "space-5f780170e2b6.json")));
        return new ScorecardView(document).run();
    }

    private static void assertSizes(SpaceCell cell, String model, long total, long structure) {
        assertEquals(total, cell.size(model).totalBytes(), model + " total bytes");
        assertEquals(structure, cell.size(model).structureBytes(), model + " structure bytes");
    }

    private static SpaceRow measuredRow(SpaceRun run, String implementation, String name) {
        return run.row(implementation, name).orElseThrow(() -> new AssertionError(implementation + " " + name));
    }

    @Test
    void theBuiltInRowsFieldIsReadAndAbsentMeansFalse() throws IOException {
        assertFalse(measuredFixture().builtInRowsOnly());
        @SuppressWarnings("unchecked")
        final Map<String, Object> document = (Map<String, Object>) fixtureDocument();
        document.put("builtInRowsOnly", Boolean.TRUE);
        assertTrue(SpaceRunReader.read(document).builtInRowsOnly());
        document.put("builtInRowsOnly", Boolean.FALSE);
        assertFalse(SpaceRunReader.read(document).builtInRowsOnly());
    }

    @Test
    void theMeasuredFixtureHasSevenRowsAndTheirComputedFloors() throws IOException {
        final SpaceRun run = measuredFixture();

        assertEquals(SchemaIds.SPACE_SCORECARD_MEASURED, run.schema());
        assertEquals("space-155918b4a4d2", run.runId());
        assertEquals(7, run.rows().stream().filter(row -> !row.computed()).count());
        assertEquals(10, run.rows().stream().filter(SpaceRow::computed).count());
        assertFalse(run.hugeIncluded());
    }

    @Test
    void theMeasuredFixtureRecordsTheJdkOfEachModelAndTheFlag() throws IOException {
        final SpaceRun run = measuredFixture();

        final SpaceHeaderModel current = run.headerModel(CURRENT);
        assertTrue(current.measured());
        assertTrue(current.java().startsWith("21."), current.java());
        assertEquals("", current.flag());
        final SpaceHeaderModel compact = run.headerModel(COMPACT);
        assertTrue(compact.measured());
        assertFalse(compact.simulated());
        assertTrue(compact.java().startsWith("25."), compact.java());
        assertEquals("-XX:+UseCompactObjectHeaders", compact.flag());
    }

    @Test
    void theShapesOfTheRowsAreTheOnesTheyWereMeasuredIn() throws IOException {
        final SpaceRun run = measuredFixture();

        final Set<String> concurrentShapes = measuredRow(run, "JDK", "ConcurrentHashMap").shapeIds();
        assertTrue(concurrentShapes.contains(INT_INT), concurrentShapes.toString());
        assertTrue(concurrentShapes.contains(OBJECT_KEYS), concurrentShapes.toString());
        assertEquals(Set.of(INT_INT), measuredRow(run, "j4work", "IntIntConcurrentHashMap").shapeIds());
        assertEquals(Set.of(ValueKind.OBJECT), measuredRow(run, "JDK", "HashMap").valueKinds());
        assertTrue(measuredRow(run, "JDK", "ConcurrentHashMap").valueKinds().contains(ValueKind.INT));
    }

    @Test
    void theMeasuredFixtureHoldsTheCellsOfBothModels() throws IOException {
        final SpaceRun run = measuredFixture();

        final SpaceRow hashMap = measuredRow(run, "JDK", "HashMap");
        assertSizes(hashMap.cell(OBJECT_KEYS, "ONE").orElseThrow(), CURRENT, 256, 160);
        assertSizes(hashMap.cell(OBJECT_KEYS, "ONE").orElseThrow(), COMPACT, 240, 144);
        assertSizes(hashMap.cell(OBJECT_KEYS, "MEDIUM").orElseThrow(), CURRENT, 34880, 10304);
        assertSizes(hashMap.cell(OBJECT_KEYS, "MEDIUM").orElseThrow(), COMPACT, 32824, 8248);
        final SpaceRow intInt = measuredRow(run, "j4work", "IntIntConcurrentHashMap");
        assertSizes(intInt.cell(INT_INT, "ONE").orElseThrow(), CURRENT, 160, 160);
        assertSizes(intInt.cell(INT_INT, "ONE").orElseThrow(), COMPACT, 152, 152);
        final SpaceCell concurrent = measuredRow(run, "JDK", "ConcurrentHashMap").cell(INT_INT, "SMALL")
                .orElseThrow();
        assertSizes(concurrent, CURRENT, 1232, 720);
        assertSizes(concurrent, COMPACT, 1104, 592);
        assertTrue(hashMap.cell(INT_INT, "ONE").isEmpty(), "a shape that was not measured has no cell");
    }

    @Test
    void aRunWithoutTheListOfUncheckedCellsReadsItAsEmptyForEveryModelAndSchema() throws IOException {
        final Map<String, Object> document = ScorecardView.asMap(fixtureDocument());
        for (final Object model : ScorecardView.asList(document.get("headerModels"))) {
            ScorecardView.asMap(model).remove("notCrossChecked");
        }
        for (final SpaceHeaderModel model : SpaceRunReader.read(document).headerModels()) {
            assertEquals(List.of(), model.notCrossChecked(), model.id());
        }
        for (final SpaceHeaderModel model : committedRun().headerModels()) {
            assertEquals(List.of(), model.notCrossChecked(), model.id());
        }
    }

    @Test
    void theCellsAModelListsAsNotCrossCheckedAreRead() throws IOException {
        final String resource = "/scorecard/space-schema-7/space-155918b4a4d2.json";
        final Object parsed;
        try (InputStream stream = SpaceRunReaderTest.class.getResourceAsStream(resource)) {
            parsed = MiniJson.parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        }
        final Map<String, Object> cell = new LinkedHashMap<>();
        cell.put("row", "Scala TrieMap");
        cell.put("shape", OBJECT_KEYS);
        cell.put("sizeClass", "SMALL");
        cell.put("reason", "can't get field offset on a record class");
        final List<Object> models = ScorecardView.asList(ScorecardView.asMap(parsed).get("headerModels"));
        ScorecardView.asMap(models.get(1)).put("notCrossChecked", List.of(cell));

        final SpaceRun run = SpaceRunReader.read(parsed);

        assertEquals(List.of(), run.headerModels().get(0).notCrossChecked());
        assertEquals(List.of(new SpaceNotCrossChecked("Scala TrieMap", OBJECT_KEYS, "SMALL", "",
                "can't get field offset on a record class")), run.headerModels().get(1).notCrossChecked());
    }

    @Test
    void theFixtureRecordsTheWeakHashMapChangeOfTheCompactJdkAndTheControlPass() throws IOException {
        final SpaceRun run = measuredFixture();

        assertEquals(24, run.differsOnCompactJdk().size());
        for (final SpaceCompactJdkDifference difference : run.differsOnCompactJdk()) {
            assertEquals("JDK WeakHashMap", difference.row());
        }
        final SpaceCompactJdkDifference empty = run.differsOnCompactJdk().get(0);
        assertEquals(OBJECT_KEYS, empty.shape());
        assertEquals("EMPTY", empty.sizeClass());
        assertEquals(new SpaceSize(232, 232, 6, 6), empty.baseline());
        assertEquals(new SpaceSize(176, 176, 4, 4), empty.compactJdkStandard());
        assertEquals(List.of(), run.instanceSizesDifferOnCompactJdk());
        final SpaceStandardPass standardPass = run.headerModel(COMPACT).standardPass().orElseThrow();
        assertTrue(standardPass.java().startsWith("25."), standardPass.java());
        assertEquals(run.headerModel(COMPACT).java(), standardPass.java());
        assertEquals(run.headerModel(COMPACT).notCrossChecked(), standardPass.notCrossChecked());
        assertEquals(Optional.empty(), run.headerModel(CURRENT).standardPass());
        assertSizes(measuredRow(run, "JDK", "WeakHashMap").cell(OBJECT_KEYS, "EMPTY").orElseThrow(), COMPACT, 160,
                160);
        assertTrue(run.headerModel(COMPACT).notCrossChecked().stream().allMatch(
                cell -> "Scala TrieMap".equals(cell.row())));
        assertFalse(run.headerModel(COMPACT).notCrossChecked().isEmpty());
    }

    @Test
    void aRunWithoutTheThreePassListsReadsThemAsAbsentOrEmptyForEverySchema() throws IOException {
        final Map<String, Object> document = ScorecardView.asMap(fixtureDocument());
        document.remove("differsOnCompactJdk");
        document.remove("instanceSizesDifferOnCompactJdk");
        for (final Object model : ScorecardView.asList(document.get("headerModels"))) {
            ScorecardView.asMap(model).remove("standardPass");
        }
        for (final SpaceRun run : List.of(SpaceRunReader.read(document), committedRun())) {
            assertEquals(List.of(), run.differsOnCompactJdk(), run.runId());
            assertEquals(List.of(), run.instanceSizesDifferOnCompactJdk(), run.runId());
            for (final SpaceHeaderModel model : run.headerModels()) {
                assertEquals(Optional.empty(), model.standardPass(), run.runId() + " " + model.id());
            }
        }
    }

    @Test
    void theControlPassAndTheDifferencesOfTheCompactJdkAreRead() throws IOException {
        final String resource = "/scorecard/space-schema-7/space-155918b4a4d2.json";
        final Object parsed;
        try (InputStream stream = SpaceRunReaderTest.class.getResourceAsStream(resource)) {
            parsed = MiniJson.parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        }
        final Map<String, Object> document = ScorecardView.asMap(parsed);
        final Map<String, Object> standardPass = new LinkedHashMap<>();
        standardPass.put("java", "25.0.5");
        standardPass.put("vendor", "Some Vendor");
        standardPass.put("notCrossChecked", List.of());
        ScorecardView.asMap(ScorecardView.asList(document.get("headerModels")).get(1)).put("standardPass",
                standardPass);
        final Map<String, Object> filled = new LinkedHashMap<>();
        filled.put("row", "JDK WeakHashMap");
        filled.put("shape", OBJECT_KEYS);
        filled.put("sizeClass", "ONE");
        filled.put("slots", List.of(16L, 16L));
        filled.put("baseline", List.of(300L, 200L, 9L, 6L));
        filled.put("compactJdkStandard", List.of(260L, 160L, 7L, 4L));
        final Map<String, Object> cleared = new LinkedHashMap<>(filled);
        cleared.remove("sizeClass");
        cleared.put("clearedFrom", "MEDIUM");
        document.put("differsOnCompactJdk", List.of(filled, cleared));
        document.put("instanceSizesDifferOnCompactJdk",
                List.of(Map.of("class", "java.util.WeakHashMap$Entry", "baseline", 40L, "compactJdkStandard", 32L)));

        final SpaceRun run = SpaceRunReader.read(document);

        assertEquals(Optional.empty(), run.headerModels().get(0).standardPass());
        assertEquals(Optional.of(new SpaceStandardPass("25.0.5", "Some Vendor", List.of())),
                run.headerModels().get(1).standardPass());
        assertEquals(List.of(
                new SpaceCompactJdkDifference("JDK WeakHashMap", OBJECT_KEYS, "ONE", "", 16, 16,
                        new SpaceSize(300, 200, 9, 6), new SpaceSize(260, 160, 7, 4)),
                new SpaceCompactJdkDifference("JDK WeakHashMap", OBJECT_KEYS, "", "MEDIUM", 16, 16,
                        new SpaceSize(300, 200, 9, 6), new SpaceSize(260, 160, 7, 4))), run.differsOnCompactJdk());
        assertEquals(List.of(new SpaceInstanceSizeDifference("java.util.WeakHashMap$Entry", 40, 32)),
                run.instanceSizesDifferOnCompactJdk());
    }

    @Test
    void theCommittedSchemaSixFileReadsAsObjectValuedShapesWithASimulatedCompactModel() throws IOException {
        final SpaceRun run = committedRun();

        assertEquals(SchemaIds.SPACE_SCORECARD, run.schema());
        assertEquals("space-5f780170e2b6", run.runId());
        assertEquals(81, run.rows().size());
        final SpaceHeaderModel current = run.headerModel(CURRENT);
        assertTrue(current.measured());
        assertEquals("21.0.13.0.3", current.java());
        final SpaceHeaderModel compact = run.headerModel(COMPACT);
        assertTrue(compact.simulated());
        assertEquals("21.0.13.0.3", compact.java());
        for (final SpaceRow row : run.rows()) {
            assertEquals("map".equals(row.family()) ? Set.of(ValueKind.OBJECT) : Set.<ValueKind>of(), row.valueKinds(),
                    row.name());
            assertTrue(Set.of("object-keys", "int-keys", "long-keys", "enum-keys").containsAll(row.shapeIds()),
                    row.name());
        }
    }

    @Test
    void theCommittedSchemaSixFileGivesTheCellsItAlwaysGave() throws IOException {
        final SpaceRun run = committedRun();

        final SpaceRow hashMap = measuredRow(run, "JDK", "HashMap");
        final SpaceCell medium = hashMap.cell(OBJECT_KEYS, "MEDIUM").orElseThrow();
        assertEquals(512, medium.slots());
        assertSizes(medium, CURRENT, 34880, 10304);
        assertSizes(medium, COMPACT, 32824, 8248);
        assertEquals(1282, medium.size(CURRENT).totalObjects());
        assertEquals(258, medium.size(CURRENT).structureObjects());
        assertSizes(hashMap.cell("int-keys", "ONE").orElseThrow(), CURRENT, 192, 160);
        assertSizes(hashMap.cell("int-keys", "ONE").orElseThrow(), COMPACT, 176, 144);
        assertSizes(hashMap.clearedCell("MEDIUM", OBJECT_KEYS).orElseThrow(), CURRENT, 2112, 2112);
        assertSizes(measuredRow(run, "JDK", "ConcurrentHashMap").cell(OBJECT_KEYS, "MEDIUM").orElseThrow(), COMPACT,
                32848, 8272);
        assertEquals(48L, run.instanceSizes().get("java.util.HashMap").get(CURRENT));
        assertEquals(40L, run.instanceSizes().get("java.util.HashMap").get(COMPACT));
    }

    @Test
    void aRunOfAnotherSchemaIsRefusedNamingItAndTheTwoItReads() {
        for (final String schema : List.of("j4work-collections-space-scorecard-4", "j4work-collections-space-pass-1")) {
            final Object document = MiniJson.parse("{\"schema\": \"" + schema + "\", \"rows\": []}");

            final IllegalArgumentException refusal = assertThrows(IllegalArgumentException.class,
                    () -> SpaceRunReader.read(document));

            assertTrue(refusal.getMessage().contains(schema), refusal.getMessage());
            assertTrue(refusal.getMessage().contains(SchemaIds.SPACE_SCORECARD), refusal.getMessage());
            assertTrue(refusal.getMessage().contains(SchemaIds.SPACE_SCORECARD_MEASURED), refusal.getMessage());
        }
    }

    @Test
    void aDocumentWithoutASchemaIsRefused() {
        final IllegalArgumentException refusal = assertThrows(IllegalArgumentException.class,
                () -> SpaceRunReader.read(MiniJson.parse("{\"rows\": []}")));

        assertTrue(refusal.getMessage().contains("unknown space run schema null"), refusal.getMessage());
    }
}
