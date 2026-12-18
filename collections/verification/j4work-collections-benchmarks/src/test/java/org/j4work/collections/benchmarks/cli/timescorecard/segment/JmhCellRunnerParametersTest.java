package org.j4work.collections.benchmarks.cli.timescorecard.segment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;
import java.util.Map;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeSegment;
import org.j4work.collections.measurement.format.TimeSegments;
import org.junit.jupiter.api.Test;

/**
 * The runner turns the second part of a cell id, the token of its shape, into the two parameters of the JMH class: the
 * key kind and the value kind.
 */
class JmhCellRunnerParametersTest {

    private static final int FORKS = 2;

    @Test
    void aCellOfAPrimitiveValuedSegmentRoundTripsAndIsSplitIntoKeyKindAndValueKind() {
        final TimeSegment segment = TimeSegments.byId("maps-long-double-update-t4", true, FORKS);
        assertFalse(segment.cells().isEmpty());
        for (final TimeCell cell : segment.cells()) {
            assertEquals(cell, TimeCell.parse(cell.id()));
            assertEquals("LONG-DOUBLE", cell.kind(), cell.id());
            assertEquals(Map.of("impl", cell.row(), "keyKind", "LONG", "valueKind", "DOUBLE", "sizeClass",
                    cell.sizeClass()), JmhCellRunner.parameters(cell), cell.id());
        }
    }

    @Test
    void aCellOfAnObjectValuedSegmentKeepsItsKeyKindAndGetsTheDefaultValueKind() {
        final List<TimeCell> cells = TimeSegments.byId("maps-int-lookup-t1", true, FORKS).cells();
        for (final TimeCell cell : cells) {
            final Map<String, String> parameters = JmhCellRunner.parameters(cell);
            assertEquals("INT", parameters.get("keyKind"), cell.id());
            assertEquals("OBJECT", parameters.get("valueKind"), cell.id());
            assertNotEquals("INT-INT", parameters.get("keyKind"), cell.id());
        }
    }

    @Test
    void aSetCellHasObjectValues() {
        final TimeCell cell = TimeSegments.byId("sets-long-lookup-t1", true, FORKS).cells().get(0);
        assertEquals("OBJECT", JmhCellRunner.parameters(cell).get("valueKind"));
        assertEquals("LONG", JmhCellRunner.parameters(cell).get("keyKind"));
    }
}
