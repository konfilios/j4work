package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.Anchored;
import org.j4work.collections.measurement.format.Placed;
import org.j4work.collections.measurement.format.RowMetadataProviders;
import org.j4work.collections.measurement.format.TimeRowSet;
import java.util.List;
import org.junit.jupiter.api.Test;

class RowProvidersTest {

    private static List<String> merge(List<String> base, List<Placed<String>> added) {
        return Anchored.merge(base, added, key -> key, "item");
    }

    @Test
    void anItemIsInsertedRightAfterItsAnchor() {
        assertEquals(List.of("a", "x", "b", "c"),
                merge(List.of("a", "b", "c"), List.of(Placed.after("a", "x"))));
    }

    @Test
    void itemsWithOneAnchorKeepTheirGivenOrderAndANullAnchorMeansTheEnd() {
        assertEquals(List.of("a", "x", "y", "b", "z"),
                merge(List.of("a", "b"), List.of(Placed.after("a", "x"), Placed.after("a", "y"),
                        Placed.after(null, "z"))));
    }

    @Test
    void noAdditionReturnsTheBaseListItself() {
        final List<String> base = List.of("a", "b");

        assertSame(base, merge(base, List.of()));
    }

    @Test
    void anUnknownAnchorIsAnErrorAndNeverAnAppend() {
        final IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> merge(List.of("a"), List.of(Placed.after("nope", "x"))));

        assertTrue(error.getMessage().contains("nope"), error.getMessage());
    }

    @Test
    void withoutAProviderOnTheClassPathTheListsAreTheBuiltInOnes() {
        assertTrue(RowFactoryProviders.all().isEmpty());
        assertTrue(RowMetadataProviders.all().isEmpty());
        assertEquals(TimeRowSet.mapKeys().size(), RowCatalog.all().stream()
                .filter(row -> TimeRowSet.mapKeys().contains(row.key())).count());
    }

    @Test
    void everyFactoryHookIsEmptyByDefault() {
        final RowFactoryProvider nothing = new RowFactoryProvider() { };

        assertEquals(List.of(), nothing.rows());
    }
}
