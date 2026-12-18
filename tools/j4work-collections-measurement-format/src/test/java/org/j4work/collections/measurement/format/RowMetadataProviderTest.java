package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The reading-side hooks have empty defaults and the record keeps its own copy of the key kinds.
 */
class RowMetadataProviderTest {

    private static final RowMetadataProvider NOTHING = new RowMetadataProvider() { };

    @Test
    void everyHookIsEmptyByDefault() {
        assertEquals(List.of(), NOTHING.rows());
        assertEquals(List.of(), NOTHING.timeRowSetMaps());
        assertEquals(List.of(), NOTHING.timeRowSetSets());
        assertEquals(List.of(), NOTHING.radarRows());
        assertEquals(Optional.empty(), NOTHING.iterationFact(RowMetadataCatalog.all().get(0)));
    }

    @Test
    void noProviderIsFoundWhereNoModuleContributesRows() {
        assertTrue(RowMetadataProviders.all().isEmpty());
    }

    @Test
    void theRecordKeepsItsOwnUnmodifiableCopyOfTheKinds() {
        final Set<KeyKind> given = EnumSet.of(KeyKind.INT);
        final RowMetadata row = new RowMetadata(Implementation.JDK, "X", "set", given, 1, true, false, false, "-",
                "-", "");
        given.add(KeyKind.LONG);
        assertEquals(Set.of(KeyKind.INT), row.kinds());
        assertThrows(UnsupportedOperationException.class, () -> row.kinds().add(KeyKind.LONG));
        assertEquals("JDK X", row.key());
    }
}
