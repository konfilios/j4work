package org.j4work.collections.reports.scorecard.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.IterationSemantics;
import org.j4work.collections.reports.chart.RadarChart;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.ValueKind;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.TimeRowSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RadarScaleTest {

    /**
     * The most polygons one radar chart carries.
     */
    private static final int MOST_POLYGONS = 9;

    @Test
    void theBestIsOnTheOuterEdgeAndAHundredTimesWorseIsAtTheCentre() {
        assertEquals(1.0, RadarScale.radius(5, 5, false), 1e-12);
        assertEquals(0.0, RadarScale.radius(500, 5, false), 1e-12);
        assertEquals(0.5, RadarScale.radius(50, 5, false), 1e-12, "ten times worse is half way on a log scale");
        assertEquals(1 - Math.log(2) / Math.log(100), RadarScale.radius(10, 5, false), 1e-12);
    }

    @Test
    void aHigherIsBetterAxisComparesTheBestToTheValue() {
        assertEquals(1.0, RadarScale.radius(4, 4, true), 1e-12);
        assertEquals(0.5, RadarScale.radius(0.4, 4, true), 1e-12);
        assertEquals(1 - Math.log(2) / Math.log(100), RadarScale.radius(2, 4, true), 1e-12);
    }

    @Test
    void aValueWorseThanTheScaleReachesSitsAtTheCentreAndIsMarked() {
        assertEquals(0.0, RadarScale.drawn(5_000, 5, false));
        assertTrue(RadarScale.clamped(5_000, 5, false));
        assertFalse(RadarScale.clamped(500, 5, false), "exactly at the floor is not beyond it");
        assertFalse(RadarScale.clamped(5, 5, false));
        assertEquals(0.5, RadarScale.drawn(50, 5, false), 1e-12);
    }

    @Test
    void aLogarithmicScaleRefusesAValueThatIsNotPositive() {
        assertThrows(IllegalArgumentException.class, () -> RadarScale.radius(0, 5, false));
        assertThrows(IllegalArgumentException.class, () -> RadarScale.radius(5, -1, false));
    }

    @Test
    void theThreeIterationCategoriesSitOnThreeRingsInTheRulingOrder() {
        assertEquals(1.0, RadarScale.category(IterationSemantics.SNAPSHOT));
        assertEquals(2.0 / 3.0, RadarScale.category(IterationSemantics.WEAKLY_CONSISTENT), 1e-12);
        assertEquals(1.0 / 3.0, RadarScale.category(IterationSemantics.FAIL_FAST), 1e-12);
    }

    @Test
    void theRingsAreTheBestAndItsMultiplesAtTheirRadii() {
        final List<RadarChart.Ring> rings = RadarScale.rings();

        assertEquals(List.of("best", "2x", "5x", "10x", "100x"), rings.stream().map(RadarChart.Ring::label).toList());
        assertEquals(1.0, rings.get(0).radius(), 1e-12);
        assertEquals(0.5, rings.get(3).radius(), 1e-12);
        assertEquals(0.0, rings.get(4).radius(), 1e-12);
        for (final RadarChart.Ring ring : rings) {
            assertEquals(ring.radius(), RadarScale.radius(Double.parseDouble(ring.label().replace("best", "1")
                    .replace("x", "")), 1, false), 1e-12);
        }
    }

    @Test
    void everyAxisNamesTheCellsItReadsAndOnlyTheThreadScalingIsHigherIsBetter() {
        for (final RadarAxis axis : RadarAxis.values()) {
            assertTrue(axis.reads().length() > 40, axis.name());
        }
        assertEquals(7, RadarAxis.values().length);
        assertEquals(Set.of(RadarAxis.THREADS), java.util.Arrays.stream(RadarAxis.values())
                .filter(RadarAxis::higherIsBetter).collect(java.util.stream.Collectors.toSet()));
        assertEquals(Set.of(RadarAxis.ITERATION), java.util.Arrays.stream(RadarAxis.values())
                .filter(RadarAxis::categorical).collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void everyRowOfTheRowSetExistsIsInTheTimeRowSetAndSupportsTheRowSetsKey() {
        final Set<String> timed = new HashSet<>();
        TimeRowSet.rows().forEach(row -> timed.add(row.key()));
        for (final RadarRowSets rowSet : RadarRowSets.all()) {
            final int fewest = rowSet.shape().valueKind() == ValueKind.OBJECT ? 6 : 2;
            assertTrue(rowSet.rowKeys().size() >= fewest && rowSet.rowKeys().size() <= MOST_POLYGONS, rowSet.title());
            for (final String key : rowSet.rowKeys()) {
                final RowMetadata row = RowMetadataCatalog.byKey(key);
                assertTrue(timed.contains(key), key + " is not in the time row set");
                assertEquals(rowSet.family(), row.family(), key);
                assertTrue(row.kinds().contains(rowSet.kind()), key + " has no " + rowSet.kind() + " keys");
            }
            assertEquals(rowSet.rowKeys().size(), new HashSet<>(rowSet.rowKeys()).size(), rowSet.title());
        }
        assertEquals(12, RadarRowSets.all().size());
    }
}
