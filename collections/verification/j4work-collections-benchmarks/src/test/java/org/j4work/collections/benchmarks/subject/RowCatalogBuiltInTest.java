package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.j4work.collections.measurement.format.Placed;
import org.junit.jupiter.api.Test;

/**
 * The built-in view of the catalogue never holds the rows that a provider adds.
 */
class RowCatalogBuiltInTest {

    private static final String ANCHOR = "JDK ConcurrentHashMap";
    private static final String ADDED_KEY = "other provided row";

    private static final RowFactoryProvider ADDING = new RowFactoryProvider() {
        @Override
        public List<Placed<Row>> rows() {
            return List.of(Placed.after(ANCHOR, Row.of(ADDED_KEY, keys -> new Object())));
        }
    };

    private static boolean holds(List<Row> rows, String key) {
        return rows.stream().anyMatch(row -> row.key().equals(key));
    }

    @Test
    void aProviderRowIsInTheMergedCatalogueAndNotInTheBuiltInOne() {
        assertTrue(holds(RowCatalog.withProviders(List.of(ADDING)), ADDED_KEY));
        assertFalse(holds(RowCatalog.builtIn(), ADDED_KEY));
        assertEquals(RowCatalog.builtIn().size() + 1, RowCatalog.withProviders(List.of(ADDING)).size());
    }

    @Test
    void theBuiltInCatalogueIsTheMergedOneWhenNoProviderAdds() {
        assertEquals(RowCatalog.builtIn().stream().map(Row::key).toList(),
                RowCatalog.withProviders(List.of()).stream().map(Row::key).toList());
    }

    @Test
    void theBuiltInMatchingFindsTheRowsOfTheBuiltInCatalogueByTheRegularExpression() {
        assertEquals(1, RowCatalog.matchingBuiltIn("^" + ANCHOR + "$").size());
    }
}
