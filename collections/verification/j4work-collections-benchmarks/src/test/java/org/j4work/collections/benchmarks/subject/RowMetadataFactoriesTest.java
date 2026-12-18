package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.RowMetadataChecks;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * The factories of the measuring side hold only the key of a row and what builds it, and the row metadata catalogue
 * states every other fact of every public built-in row once. The two catalogues are held to the same keys in the same
 * order, and the factories to the facts (every declared key kind builds, the snapshot flag is the adapter's own
 * answer). The facts against the committed time and space files are asserted by {@code RowMetadataCatalogTest} in the
 * format module. The negative controls alter one fact of a copy of the catalogue in memory, or one key of either
 * catalogue, and show that each comparison then fails, so a passing comparison is evidence and not a comparison that
 * cannot fail.
 */
class RowMetadataFactoriesTest {

    private static final List<RowMetadata> CATALOGUE = RowMetadataCatalog.builtIns();
    private static final String INT_MAP = "fastutil Int2ObjectOpenHashMap";

    @Test
    void theKeysAreThoseOfTheFactoryCatalogueInBothDirectionsAndInTheSameOrder() {
        final List<String> metadataKeys = CATALOGUE.stream().map(RowMetadata::key).toList();
        final List<String> factoryKeys = RowCatalog.all().stream().map(Row::key).toList();
        assertEquals(factoryKeys, metadataKeys);
        assertEquals(List.of(), RowFactoryChecks.keyDifferences(CATALOGUE, RowCatalog.all()));
    }

    @Test
    void everyFactoryAgreesWithTheFactsOfItsRowKindsClearerAndSnapshot() {
        assertEquals(List.of(), RowFactoryChecks.differencesToFactories(CATALOGUE, RowCatalog.all()));
    }

    @Test
    void aFactoryRowFindsItsFactsByItsKey() {
        for (final Row row : RowCatalog.all()) {
            assertEquals(row.key(), row.metadata().key());
        }
    }

    // ---- negative controls: the comparisons above can fail ----

    @ParameterizedTest
    @EnumSource(value = RowMetadataChecks.Fact.class, names = {"IMPLEMENTATION", "NAME", "CLEARABLE",
            "SNAPSHOT_CAPABLE"})
    void aFactAlteredInOneRowIsFoundAgainstTheFactories(RowMetadataChecks.Fact fact) {
        final List<RowMetadata> altered = RowMetadataChecks.withFirstRowAltered(CATALOGUE, fact);
        assertFalse(RowFactoryChecks.differencesToFactories(altered, RowCatalog.all()).isEmpty(),
                "altering " + fact + " went unnoticed");
    }

    @Test
    void aKeyKindTheFactoryCannotBuildIsFoundAgainstTheFactories() {
        final List<RowMetadata> altered = RowMetadataChecks.withRowAltered(CATALOGUE, INT_MAP,
                RowMetadataChecks.Fact.KINDS);
        final List<String> found = RowFactoryChecks.differencesToFactories(altered, RowCatalog.all());
        assertTrue(found.stream().anyMatch(line -> line.startsWith(INT_MAP + ": the factory cannot build")),
                found.toString());
    }

    @Test
    void aMissingMetadataRowAndAReorderedCatalogueAreFoundAgainstTheFactories() {
        final List<RowMetadata> missing = new ArrayList<>(CATALOGUE);
        missing.remove(0);
        assertFalse(RowFactoryChecks.keyDifferences(missing, RowCatalog.all()).isEmpty());
        assertFalse(RowFactoryChecks.differencesToFactories(missing, RowCatalog.all()).isEmpty());
        final List<RowMetadata> reordered = new ArrayList<>(CATALOGUE);
        Collections.swap(reordered, 0, 1);
        assertFalse(RowFactoryChecks.keyDifferences(reordered, RowCatalog.all()).isEmpty());
    }

    @Test
    void aFactoryRowWithoutMetadataAndAMetadataRowWithoutAFactoryAreFoundInBothDirections() {
        final List<Row> withOrphanFactory = new ArrayList<>(RowCatalog.all());
        withOrphanFactory.add(Row.of("JDK Orphan", keys -> keys));
        final List<String> orphanFactory = RowFactoryChecks.keyDifferences(CATALOGUE, withOrphanFactory);
        assertEquals(1, orphanFactory.size());
        assertTrue(orphanFactory.get(0).contains("factory-only [JDK Orphan]"), orphanFactory.get(0));

        final List<RowMetadata> withOrphanMetadata = new ArrayList<>(CATALOGUE);
        withOrphanMetadata.add(new RowMetadata(Implementation.JDK, "Orphan", "map", EnumSet.of(KeyKind.OBJECT),
                1, false, false, false, "-", "-", ""));
        final List<String> orphanMetadata = RowFactoryChecks.keyDifferences(withOrphanMetadata, RowCatalog.all());
        assertEquals(1, orphanMetadata.size());
        assertTrue(orphanMetadata.get(0).contains("metadata-only [JDK Orphan]"), orphanMetadata.get(0));
    }
}
