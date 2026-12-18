package org.j4work.collections.benchmarks.footprint;

import java.util.ArrayList;
import java.util.List;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.ValueKind;

/**
 * The shapes a row is measured in. A map is measured in every shape of its key kinds and value kinds; a set and a list
 * have no value kind and are measured in the object-valued shape of each of their key kinds, which names their cells
 * as the key kind does.
 */
public final class RowShapes {

    private static final String MAP = "map";

    private RowShapes() {
    }

    /**
     * The shapes of the row, in a fixed order.
     */
    public static List<MapShape> of(RowMetadata facts) {
        if (MAP.equals(facts.family())) {
            return facts.shapes();
        }
        final List<MapShape> shapes = new ArrayList<>();
        for (final KeyKind kind : facts.kinds()) {
            shapes.add(new MapShape(kind, ValueKind.OBJECT));
        }
        return List.copyOf(shapes);
    }

    /**
     * Whether the row is measured in this shape at this entry count.
     */
    public static boolean supports(RowMetadata facts, MapShape shape, int count) {
        if (MAP.equals(facts.family())) {
            return facts.supports(shape.keyKind(), shape.valueKind(), count);
        }
        return facts.supports(shape.keyKind(), count);
    }
}
