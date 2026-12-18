package org.j4work.collections.benchmarks.footprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.j4work.collections.benchmarks.subject.Row;
import org.j4work.collections.benchmarks.subject.RowFactoryProvider;
import org.j4work.collections.measurement.format.Placed;
import org.junit.jupiter.api.Test;

/**
 * The option {@code --built-in-rows} of the measuring command reaches the selection of the rows: with it a row that a
 * provider contributes is not measured, without it the row is.
 */
class SpaceScorecardRowSelectionTest {

    private static final String ANCHOR = "JDK ConcurrentHashMap";
    private static final String ADDED_KEY = "other provided row";
    private static final String EVERY_ROW = ".";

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
    void withTheOptionTheRowOfAProviderIsLeftOut() {
        final List<Row> rows = SpaceScorecard.selectRows(true, EVERY_ROW, List.of(ADDING));

        assertFalse(holds(rows, ADDED_KEY));
        assertTrue(holds(rows, ANCHOR));
    }

    @Test
    void withoutTheOptionTheRowOfAProviderIsMeasured() {
        final List<Row> rows = SpaceScorecard.selectRows(false, EVERY_ROW, List.of(ADDING));

        assertTrue(holds(rows, ADDED_KEY));
        assertTrue(holds(rows, ANCHOR));
    }

    @Test
    void theRegularExpressionStillNarrowsTheRowsInBothWays() {
        final String exactly = "^" + ADDED_KEY + "$";

        assertEquals(1, SpaceScorecard.selectRows(false, exactly, List.of(ADDING)).size());
        assertEquals(0, SpaceScorecard.selectRows(true, exactly, List.of(ADDING)).size());
    }
}
