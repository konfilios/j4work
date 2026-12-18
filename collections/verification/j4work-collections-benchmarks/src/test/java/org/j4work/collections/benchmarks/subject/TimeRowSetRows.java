package org.j4work.collections.benchmarks.subject;

import java.util.ArrayList;
import java.util.List;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.TimeRowSet;
import org.j4work.collections.measurement.format.ValueKind;

/**
 * The measuring rows of the time row set: the factories of the rows whose facts {@link TimeRowSet#rows()} gives.
 */
final class TimeRowSetRows {

    private TimeRowSetRows() {
    }

    /**
     * Every row of the time row set, maps first, as the measuring catalogue has it.
     */
    static List<Row> rows() {
        return TimeRowSet.rows().stream().map(facts -> RowCatalog.byKey(facts.key())).toList();
    }

    /**
     * Every shape the row is measured in: the shapes of a map, and the key kinds of a set with object values.
     */
    static List<MapShape> shapes(Row row) {
        if (row.metadata().family().equals("map")) {
            return row.metadata().shapes();
        }
        final List<MapShape> shapes = new ArrayList<>();
        for (final KeyKind kind : row.metadata().kinds()) {
            shapes.add(new MapShape(kind, ValueKind.OBJECT));
        }
        return shapes;
    }
}
