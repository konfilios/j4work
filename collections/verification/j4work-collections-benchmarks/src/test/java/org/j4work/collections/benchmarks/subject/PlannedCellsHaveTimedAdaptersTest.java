package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeSegment;
import org.j4work.collections.measurement.format.TimeSegments;
import org.junit.jupiter.api.Test;

/**
 * Every row of every planned cell has a timed adapter for the shape of the cell: the container is built with the input
 * data of that shape and is a map or a set as the family says.
 */
class PlannedCellsHaveTimedAdaptersTest {

    private static final int FORKS = 2;
    private static final int POPULATION = 4;
    /**
     * The pairs of a row and the token of a shape the plan holds: 76 of maps and 32 of sets. Maps: the JDK maps 33 (six
     * rows of three key kinds, and the ConcurrentHashMap and the ConcurrentSkipListMap in six primitive-valued shapes
     * more each), j4work 16 (8 hash maps
     * and the 8 skip list maps, one shape each), fastutil 11, Eclipse Collections 11 (each a generic map in three
     * shapes, two primitive-keyed object-valued maps, six primitive-valued maps), JCTools 4 and the Scala trie 1.
     * Sets: the six generic sets (the JDK skip list set among them) in three key kinds (18) and the int and long sets
     * of j4work, fastutil and Eclipse (12) and of the j4work skip lists (2).
     */
    private static final int PAIRS = 108;

    @Test
    void everyRowAndShapeOfThePlanBuildsItsTimedContainer() {
        final Set<String> checked = new HashSet<>();
        for (final boolean core : new boolean[] {true, false}) {
            for (final TimeSegment segment : TimeSegments.all(core, FORKS)) {
                for (final TimeCell cell : segment.cells()) {
                    if (checked.add(cell.row() + "|" + cell.kind())) {
                        check(cell);
                    }
                }
            }
        }
        assertEquals(PAIRS, checked.size(), "pairs of row and shape checked");
    }

    private static void check(TimeCell cell) {
        final MapShape shape = MapShape.fromToken(cell.kind());
        final Row row = RowCatalog.byKey(cell.row());
        final TimeInputData inputData = TimeInputData.of(row, shape.keyKind(), POPULATION, shape.valueKind());
        final TimedContainer container = TimedContainers.build(row, inputData.present());
        assertEquals("map".equals(row.metadata().family()), container.isMap(), cell.id());
        assertEquals(POPULATION, container.size(), cell.id());
    }
}
