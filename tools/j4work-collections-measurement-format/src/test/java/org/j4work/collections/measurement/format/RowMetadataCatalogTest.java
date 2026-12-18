package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * The row metadata catalogue states every fact of every public built-in row once, and the facts are held to the
 * committed time and space files. The comparison with the factories of the measuring side is
 * {@code RowMetadataFactoriesTest} in the benchmarks module. The negative controls alter one fact of a copy of the
 * catalogue in memory, or one key, and show that each comparison then fails, so a passing comparison is evidence and
 * not a comparison that cannot fail.
 */
class RowMetadataCatalogTest {

    private static final List<RowMetadata> CATALOGUE = RowMetadataCatalog.builtIns();

    @Test
    void everyKeyIsListedOnceAndTheCatalogueIsNotEmpty() {
        final List<String> metadataKeys = CATALOGUE.stream().map(RowMetadata::key).toList();
        assertEquals(CATALOGUE.size(), new HashSet<>(metadataKeys).size(), "a key is listed twice");
        assertFalse(metadataKeys.isEmpty());
    }

    @Test
    void theCatalogueWithoutProvidersIsTheBuiltIns() {
        assertEquals(CATALOGUE, RowMetadataCatalog.all());
    }

    @Test
    void theRowsOfTheCommittedTimeFileAreTheCatalogueFactsTheFileCarries() throws IOException {
        assertEquals(List.of(), RowMetadataChecks.differencesToTimeFile(CATALOGUE));
    }

    @Test
    void theMeasuredRowsOfTheCommittedSpaceFileAreTheCatalogueFactsTheFileCarries() throws IOException {
        assertEquals(List.of(), RowMetadataChecks.differencesToSpaceFile(CATALOGUE));
    }

    @Test
    void aKeyLookupFindsTheRowAndAnUnknownKeyIsRefused() {
        final RowMetadata first = CATALOGUE.get(0);
        assertEquals(first, RowMetadataCatalog.byKey(first.key()));
        final IllegalArgumentException refused = assertThrows(
                IllegalArgumentException.class, () -> RowMetadataCatalog.byKey("no such row"));
        assertTrue(refused.getMessage().contains("no such row"));
    }

    @Test
    void theKeyIsTheImplementationLabelASpaceAndTheName() {
        assertEquals("JDK HashMap", RowMetadata.keyOf("JDK", "HashMap"));
        assertEquals("j4work ObjectObjectConcurrentHashMap",
                RowMetadataCatalog.byKey("j4work ObjectObjectConcurrentHashMap").key());
    }

    @Test
    void aNewCatalogueRowThatIsNotInTheSpaceFileIsFound() throws IOException {
        final List<RowMetadata> withNewRow = new ArrayList<>(CATALOGUE);
        withNewRow.add(RowMetadataChecks.altered(CATALOGUE.get(0), RowMetadataChecks.Fact.NAME));
        assertFalse(RowMetadataChecks.differencesToSpaceFile(withNewRow).isEmpty());
    }

    // ---- negative controls: the comparisons above can fail ----

    @ParameterizedTest
    @EnumSource(value = RowMetadataChecks.Fact.class, names = {"IMPLEMENTATION", "NAME", "FAMILY", "KINDS",
            "MAX_COUNT", "CLEARABLE", "LOOKUP_OBJECTS", "MIN_CAPACITY", "NOTE"})
    void aFactAlteredInOneRowIsFoundAgainstTheSpaceFile(RowMetadataChecks.Fact fact) throws IOException {
        final List<RowMetadata> altered = RowMetadataChecks.withFirstRowAltered(CATALOGUE, fact);
        assertFalse(RowMetadataChecks.differencesToSpaceFile(altered).isEmpty(),
                "altering " + fact + " went unnoticed");
    }

    @ParameterizedTest
    @EnumSource(value = RowMetadataChecks.Fact.class, names = {"IMPLEMENTATION", "NAME", "FAMILY", "KINDS",
            "THREAD_SAFE"})
    void aFactAlteredInATimeRowIsFoundAgainstTheTimeFile(RowMetadataChecks.Fact fact) throws IOException {
        final List<RowMetadata> altered = RowMetadataChecks.withFirstRowAltered(CATALOGUE, fact);
        assertFalse(RowMetadataChecks.differencesToTimeFile(altered).isEmpty(),
                "altering " + fact + " went unnoticed");
    }

    @Test
    void aMissingMetadataRowAndAReorderedCatalogueAreFoundAgainstTheSpaceFile() throws IOException {
        final List<RowMetadata> missing = new ArrayList<>(CATALOGUE);
        missing.remove(0);
        assertFalse(RowMetadataChecks.differencesToSpaceFile(missing).isEmpty());
        final List<RowMetadata> reordered = new ArrayList<>(CATALOGUE);
        Collections.swap(reordered, 0, 1);
        assertFalse(RowMetadataChecks.differencesToSpaceFile(reordered).isEmpty());
    }
}
