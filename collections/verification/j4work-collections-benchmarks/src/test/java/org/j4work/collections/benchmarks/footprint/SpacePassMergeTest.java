package org.j4work.collections.benchmarks.footprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.j4work.collections.benchmarks.subject.RowCatalog;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.SchemaIds;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Two passes of a two-row fixture: the JDK map, which has a shape per key kind and value kind, and a map of long
 * values. The merge keeps the cells of both models, and refuses every pair of passes that is not one run.
 */
class SpacePassMergeTest {

    private static final String ONLY = "^(JDK ConcurrentHashMap|j4work IntLongConcurrentHashMap)$";
    private static final String JDK_MAP = "ConcurrentHashMap";
    private static final String LONG_MAP = "IntLongConcurrentHashMap";
    private static final String CURRENT = "CURRENT";
    private static final String COMPACT = "COMPACT";
    private static final String SMALL = "SMALL";
    private static final String LONG_SHAPE = "int-keys-long-values";
    private static final int TOTAL_BYTES = 0;
    private static final String JDK_21 = "21.0.9";
    private static final String JDK_25 = "25.0.5";

    private static String currentText;
    private static String compactText;

    @BeforeAll
    static void measureTwoPassesOfTheFixture() {
        currentText = MiniJson.write(pass(PassModel.CURRENT));
        compactText = MiniJson.write(pass(PassModel.COMPACT));
    }

    private static Map<String, Object> pass(PassModel model) {
        return new ScorecardRun(false, ONLY, false, model, name -> { }).run(RowCatalog.matching(ONLY));
    }

    private static Map<String, Object> object(Object value) {
        @SuppressWarnings("unchecked")
        final Map<String, Object> map = (Map<String, Object>) value;
        return map;
    }

    private static List<Object> array(Object value) {
        @SuppressWarnings("unchecked")
        final List<Object> list = (List<Object>) value;
        return list;
    }

    private static Map<String, Object> fresh(String text) {
        return object(MiniJson.parse(text));
    }

    private static Map<String, Object> row(Map<String, Object> document, String name) {
        for (final Object row : array(document.get("rows"))) {
            if (name.equals(object(row).get("name"))) {
                return object(row);
            }
        }
        throw new AssertionError("no row " + name);
    }

    private static Map<String, Object> cell(Map<String, Object> document, String name, String shape,
            String sizeClass) {
        return object(object(object(row(document, name).get("cells")).get(shape)).get(sizeClass));
    }

    private static long bytes(Map<String, Object> document, String name, String shape, String model) {
        final Map<String, Object> cell = cell(document, name, shape, SMALL);
        return (Long) array(object(cell.get("models")).get(model)).get(TOTAL_BYTES);
    }

    private static String refusal(Map<String, Object> baseline, Map<String, Object> standard,
            Map<String, Object> compact) {
        return assertThrows(IllegalArgumentException.class, () -> SpacePassMerge.merge(baseline, standard, compact))
                .getMessage();
    }

    private static String refusalBetween(Map<String, Object> standard, Map<String, Object> compact) {
        return refusal(fresh(currentText), standard, compact);
    }

    @Test
    void aPassRecordsWhetherItMeasuredTheBuiltInRowsAloneAndTheRunFileCarriesTheChoice() {
        assertEquals(Boolean.FALSE, fresh(currentText).get("builtInRowsOnly"));
        final Map<String, Object> builtIn = new ScorecardRun(false, ONLY, true, PassModel.CURRENT, name -> { })
                .run(RowCatalog.matchingBuiltIn(ONLY));
        assertEquals(Boolean.TRUE, builtIn.get("builtInRowsOnly"));
        final Map<String, Object> builtInCompact = new ScorecardRun(false, ONLY, true, PassModel.COMPACT,
                name -> { }).run(RowCatalog.matchingBuiltIn(ONLY));
        final Map<String, Object> merged = SpacePassMerge.merge(fresh(MiniJson.write(builtIn)),
                fresh(MiniJson.write(builtIn)), fresh(MiniJson.write(builtInCompact)));
        assertEquals(Boolean.TRUE, merged.get("builtInRowsOnly"));
    }

    @Test
    void aPassSurvivesItsOwnFileForm() {
        assertEquals(fresh(currentText), fresh(MiniJson.write(fresh(currentText))));
        assertEquals(SchemaIds.SPACE_PASS, fresh(currentText).get("schema"));
        assertEquals(CURRENT, fresh(currentText).get("model"));
        assertEquals(COMPACT, fresh(compactText).get("model"));
    }

    @Test
    void aPrimitiveValuedRowIsMeasuredInItsOwnShapeAndTheGenericMapInEveryShape() {
        final Map<String, Object> document = fresh(currentText);

        assertEquals(List.of(LONG_SHAPE), List.copyOf(object(row(document, LONG_MAP).get("cells")).keySet()));
        final List<String> genericShapes = List.copyOf(object(row(document, JDK_MAP).get("cells")).keySet());
        for (final String shape : List.of("object-keys", "int-keys", "int-keys-int-values", LONG_SHAPE,
                "int-keys-double-values", "long-keys", "long-keys-int-values", "long-keys-long-values",
                "long-keys-double-values")) {
            assertTrue(genericShapes.contains(shape), shape + " in " + genericShapes);
        }
    }

    @Test
    void theGenericMapBoxesTheValuesOfEveryValueKindAsTheirOwnObjects() {
        final Map<String, Object> document = fresh(currentText);

        assertTrue(bytes(document, JDK_MAP, "int-keys-long-values", CURRENT)
                > bytes(document, JDK_MAP, "int-keys-int-values", CURRENT), "a Long is larger than an Integer");
        assertEquals(bytes(document, JDK_MAP, "int-keys-long-values", CURRENT),
                bytes(document, JDK_MAP, "int-keys-double-values", CURRENT));
    }

    @Test
    void theMergedFileHoldsTheCellsOfBothModelsAndDescribesThemAsMeasured() {
        final Map<String, Object> merged = SpacePassMerge.merge(fresh(currentText), fresh(currentText),
                fresh(compactText));

        assertEquals(SchemaIds.SPACE_SCORECARD_MEASURED, merged.get("schema"));
        assertTrue(String.valueOf(merged.get("runId")).startsWith("space-"));
        assertEquals(List.of(CURRENT, COMPACT), List.copyOf(object(object(cell(merged, JDK_MAP, "int-keys-int-values",
                SMALL)).get("models")).keySet()));
        final List<Object> models = array(merged.get("headerModels"));
        assertEquals(CURRENT, object(models.get(0)).get("id"));
        assertEquals(true, object(models.get(1)).get("measured"));
        assertEquals("-XX:+UseCompactObjectHeaders", object(models.get(1)).get("flag"));
        assertEquals(List.of(CURRENT, COMPACT), List.copyOf(object(object(merged.get("instanceSizes"))
                .get("java.util.HashMap")).keySet()));
        assertEquals(merged, SpacePassMerge.merge(fresh(currentText), fresh(currentText), fresh(compactText)));
    }

    private static Map<String, Object> passWithNotCrossChecked(PassModel model) {
        return new ScorecardRun(false, ONLY, false, model, name -> { }, SpacePassMergeTest::recordRefusals)
                .run(RowCatalog.matching(ONLY));
    }

    private static long recordRefusals(Object container) {
        throw new RuntimeException("Cannot get the field offset",
                new UnsupportedOperationException("can't get field offset on a record class"));
    }

    @Test
    void theListOfCellsJolDidNotCheckMovesToTheHeaderModelOfItsPass() {
        final Map<String, Object> compact = fresh(MiniJson.write(passWithNotCrossChecked(PassModel.COMPACT)));
        final List<Object> listed = array(compact.get("notCrossChecked"));
        assertFalse(listed.isEmpty());

        final Map<String, Object> merged = SpacePassMerge.merge(fresh(currentText), fresh(currentText), compact);

        final List<Object> models = array(merged.get("headerModels"));
        assertEquals(List.of(), object(models.get(0)).get("notCrossChecked"));
        assertEquals(listed, object(models.get(1)).get("notCrossChecked"));
        assertFalse(merged.containsKey("notCrossChecked"), "the list is per header model, not top level");
    }

    @Test
    void aCurrentPassWithACellJolDidNotCheckIsRefused() {
        final Map<String, Object> current = fresh(MiniJson.write(passWithNotCrossChecked(PassModel.CURRENT)));

        final String message = refusal(current, fresh(currentText), fresh(compactText));

        assertTrue(message.contains("must be checked in full"), message);
        assertTrue(message.contains(JDK_MAP), message);
    }

    @Test
    void twoPassesOfTheSameModelAreRefused() {
        assertTrue(refusal(fresh(currentText), fresh(currentText), fresh(currentText))
                .contains("two passes of the same model"));
        assertTrue(refusal(fresh(compactText), fresh(currentText), fresh(compactText))
                .contains("must be a CURRENT pass"));
    }

    @Test
    void aPassThatLacksARowIsRefusedNamingTheDifference() {
        final Map<String, Object> compact = fresh(compactText);
        final List<Object> rows = array(compact.get("rows"));
        rows.remove(rows.size() - 1);

        final String message = refusalBetween(fresh(currentText), compact);
        assertTrue(message.contains("rows: the standard pass has " + (rows.size() + 1) + " entries, the compact "
                + "pass has " + rows.size()), message);
    }

    @Test
    void aPassWithAnotherShapeSizeClassSlotCountObjectCountOrOptionIsRefused() {
        final Map<String, Object> shape = fresh(compactText);
        object(row(shape, JDK_MAP).get("cells")).remove("long-keys");
        assertTrue(refusalBetween(fresh(currentText), shape).contains(JDK_MAP), "shape");

        final Map<String, Object> sizeClass = fresh(compactText);
        object(object(row(sizeClass, LONG_MAP).get("cells")).get(LONG_SHAPE)).remove(SMALL);
        assertTrue(refusalBetween(fresh(currentText), sizeClass).contains(LONG_SHAPE), "size class");

        final Map<String, Object> slots = fresh(compactText);
        cell(slots, LONG_MAP, LONG_SHAPE, SMALL).put("slots", -7L);
        assertTrue(refusalBetween(fresh(currentText), slots).contains("slots"), "slots");

        final Map<String, Object> objects = fresh(compactText);
        array(object(cell(objects, LONG_MAP, LONG_SHAPE, SMALL).get("models")).get(COMPACT)).set(2, -7L);
        assertTrue(refusalBetween(fresh(currentText), objects).contains("object counts differ"), "objects");

        for (final String option : List.of("hugeIncluded", "only", "builtInRowsOnly")) {
            final Map<String, Object> other = fresh(compactText);
            other.put(option, "only".equals(option) ? "other" : Boolean.TRUE);
            assertTrue(refusalBetween(fresh(currentText), other).startsWith("merge refused, " + option), option);
        }
    }

    @Test
    void aCompactCellLargerThanItsDefaultCellIsRefused() {
        final Map<String, Object> compact = fresh(compactText);
        final List<Object> sizes = array(object(cell(compact, LONG_MAP, LONG_SHAPE, SMALL).get("models"))
                .get(COMPACT));
        sizes.set(TOTAL_BYTES, (Long) sizes.get(TOTAL_BYTES) + 8);

        assertTrue(refusalBetween(fresh(currentText), compact).contains("is larger than the default cell"));
    }

    private static Map<String, Object> passOfJdk(String text, String java) {
        final Map<String, Object> pass = fresh(text);
        pass.put("java", java);
        return pass;
    }

    @Test
    void aStandardAndACompactPassOfDifferentJdksAreRefusedNamingBoth() {
        final String version = refusal(fresh(currentText), passOfJdk(currentText, JDK_21), passOfJdk(compactText,
                JDK_25));
        assertTrue(version.contains(JDK_21) && version.contains(JDK_25) && version.contains("java"), version);

        final Map<String, Object> vendor = fresh(compactText);
        vendor.put("vendor", "Another Vendor");
        final String message = refusalBetween(fresh(currentText), vendor);
        assertTrue(message.contains("Another Vendor") && message.contains("vendor"), message);
    }

    @Test
    void theBaselineMayComeFromAnotherJdkThanTheTwoCompactJdkPasses() {
        final Map<String, Object> merged = SpacePassMerge.merge(passOfJdk(currentText, JDK_21),
                passOfJdk(currentText, JDK_25), passOfJdk(compactText, JDK_25));

        final List<Object> models = array(merged.get("headerModels"));
        assertEquals(JDK_21, object(models.get(0)).get("java"));
        assertEquals(JDK_25, object(models.get(1)).get("java"));
        assertEquals(Map.of("java", JDK_25, "vendor", object(models.get(1)).get("vendor"), "notCrossChecked",
                List.of()), object(object(models.get(1)).get("standardPass")));
        assertEquals(List.of(), merged.get("differsOnCompactJdk"));
        assertEquals(List.of(), merged.get("instanceSizesDifferOnCompactJdk"));
    }

    @Test
    void aCellOfTheBaselineThatDiffersFromTheStandardPassIsRecordedNotRefused() {
        final Map<String, Object> baseline = fresh(currentText);
        final Map<String, Object> filled = cell(baseline, LONG_MAP, LONG_SHAPE, SMALL);
        filled.put("slots", 99L);
        array(object(filled.get("models")).get(CURRENT)).set(TOTAL_BYTES, 12345L);
        array(object(filled.get("models")).get(CURRENT)).set(2, 7L);
        final Map<String, Object> cleared = object(object(object(row(baseline, JDK_MAP).get("cleared"))
                .get("MEDIUM")).get("int-keys"));
        array(object(cleared.get("models")).get(CURRENT)).set(1, 4321L);
        object(baseline.get("instanceSizes")).put("java.util.HashMap", Map.of(CURRENT, 4242L));

        final Map<String, Object> merged = SpacePassMerge.merge(baseline, fresh(currentText), fresh(compactText));

        final List<Object> differences = array(merged.get("differsOnCompactJdk"));
        assertEquals(2, differences.size(), String.valueOf(differences));
        final Map<String, Object> filledEntry = object(differences.get(1));
        final Map<String, Object> standardFilled = cell(fresh(currentText), LONG_MAP, LONG_SHAPE, SMALL);
        assertEquals(List.of("row", "shape", "sizeClass", "slots", "baseline", "compactJdkStandard"),
                List.copyOf(filledEntry.keySet()));
        assertEquals("j4work " + LONG_MAP, filledEntry.get("row"));
        assertEquals(LONG_SHAPE, filledEntry.get("shape"));
        assertEquals(SMALL, filledEntry.get("sizeClass"));
        assertEquals(List.of(99L, standardFilled.get("slots")), filledEntry.get("slots"));
        assertEquals(array(object(filled.get("models")).get(CURRENT)), filledEntry.get("baseline"));
        assertEquals(array(object(standardFilled.get("models")).get(CURRENT)),
                filledEntry.get("compactJdkStandard"));
        final Map<String, Object> clearedEntry = object(differences.get(0));
        assertEquals("JDK " + JDK_MAP, clearedEntry.get("row"));
        assertEquals("MEDIUM", clearedEntry.get("clearedFrom"));
        assertEquals("int-keys", clearedEntry.get("shape"));
        assertFalse(clearedEntry.containsKey("sizeClass"));
        final List<Object> sizes = array(merged.get("instanceSizesDifferOnCompactJdk"));
        assertEquals(1, sizes.size());
        assertEquals("java.util.HashMap", object(sizes.get(0)).get("class"));
        assertEquals(4242L, object(sizes.get(0)).get("baseline"));
        assertEquals(object(object(fresh(currentText).get("instanceSizes")).get("java.util.HashMap")).get(CURRENT),
                object(sizes.get(0)).get("compactJdkStandard"));
    }

    @Test
    void aBaselineWithOtherRowsShapesSizeClassesOrOptionsThanTheStandardPassIsRefused() {
        final Map<String, Object> rows = fresh(currentText);
        array(rows.get("rows")).remove(0);
        assertTrue(refusal(rows, fresh(currentText), fresh(compactText)).contains("the baseline pass has"), "rows");

        final Map<String, Object> shape = fresh(currentText);
        object(row(shape, JDK_MAP).get("cells")).remove("long-keys");
        assertTrue(refusal(shape, fresh(currentText), fresh(compactText)).contains(JDK_MAP), "shape");

        final Map<String, Object> sizeClass = fresh(currentText);
        object(object(row(sizeClass, LONG_MAP).get("cells")).get(LONG_SHAPE)).remove(SMALL);
        assertTrue(refusal(sizeClass, fresh(currentText), fresh(compactText)).contains(LONG_SHAPE), "size class");

        final Map<String, Object> huge = fresh(currentText);
        huge.put("hugeIncluded", Boolean.TRUE);
        assertTrue(refusal(huge, fresh(currentText), fresh(compactText)).startsWith("merge refused, hugeIncluded"));
    }

    @Test
    void anObjectCountThatDiffersBetweenTheTwoCompactJdkPassesIsRefusedNotRecorded() {
        final Map<String, Object> standard = fresh(currentText);
        array(object(cell(standard, LONG_MAP, LONG_SHAPE, SMALL).get("models")).get(CURRENT)).set(2, -7L);

        assertTrue(refusal(fresh(currentText), standard, fresh(compactText)).contains("object counts differ"));
        assertEquals(List.of(), SpacePassMerge.merge(fresh(currentText), fresh(currentText), fresh(compactText))
                .get("differsOnCompactJdk"));
    }

    @Test
    void theCellsTheStandardPassOfTheCompactJdkDidNotCrossCheckAreCarriedAndNotRefused() {
        final Map<String, Object> standard = fresh(MiniJson.write(passWithNotCrossChecked(PassModel.CURRENT)));
        final List<Object> listed = array(standard.get("notCrossChecked"));
        assertFalse(listed.isEmpty());

        final Map<String, Object> merged = SpacePassMerge.merge(fresh(currentText), standard, fresh(compactText));

        final List<Object> models = array(merged.get("headerModels"));
        assertEquals(listed, object(object(models.get(1)).get("standardPass")).get("notCrossChecked"));
        assertEquals(List.of(), object(models.get(1)).get("notCrossChecked"));
    }

    @Test
    void theMeasuredRowsAreTheCatalogueOnesAndTheFloorRowsAreComputedOnce() {
        final List<Object> rows = array(fresh(currentText).get("rows"));
        final long measured = rows.stream().filter(row -> Boolean.FALSE.equals(object(row).get("computed"))).count();

        assertEquals(2, measured);
        assertTrue(rows.size() > measured, "the computed floor rows follow the measured rows");
    }
}
