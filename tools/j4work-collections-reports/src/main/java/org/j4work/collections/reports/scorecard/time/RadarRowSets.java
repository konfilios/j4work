package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.Anchored;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.Placed;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.RowMetadataProvider;
import org.j4work.collections.measurement.format.RowMetadataProviders;
import org.j4work.collections.measurement.format.ValueKind;
import java.util.List;

/**
 * The structures drawn on one radar chart. A radar polygon is scaled against the best structure on its chart, so which
 * structures share a chart decides what the chart says; a row set is therefore a committed list, one per family and key
 * kind, small enough to read (about seven polygons) and covering what a reader would choose between: the JDK's plain
 * and concurrent hash structures, j4work's, and the best-known third-party ones. The rows are those the catalogue marks
 * for the radar chart of the family and key kind ({@code RowSelections#radarKinds()}), in catalogue order; every entry
 * is the {@code RowMetadata.key()} of a row of the time row set. A map with primitive values has a row set of its own
 * shape ({@link RowMetadataCatalog#radarKeys(MapShape)}): the rows of that shape, at most four.
 *
 * @param family  "map" or "set"
 * @param shape   the shape: the key kind and, for a map, the value kind (a set has object values)
 * @param title   what the row set is, for the page and the chart title
 * @param rowKeys the rows, in legend order
 */
public record RadarRowSets(String family, MapShape shape, String title, List<String> rowKeys) {

    private static final String MAP = "map";
    private static final String SET = "set";

    private static final List<RadarRowSets> ALL = List.of(
            builtIn(MAP, KeyKind.OBJECT, "hash maps with object keys"),
            builtIn(MAP, KeyKind.INT, "hash maps with int keys"),
            builtIn(MAP, KeyKind.LONG, "hash maps with long keys"),
            builtIn(SET, KeyKind.OBJECT, "hash sets with object keys"),
            builtIn(SET, KeyKind.INT, "hash sets with int keys"),
            builtIn(SET, KeyKind.LONG, "hash sets with long keys"),
            primitiveValued(KeyKind.INT, ValueKind.INT), primitiveValued(KeyKind.INT, ValueKind.LONG),
            primitiveValued(KeyKind.INT, ValueKind.DOUBLE), primitiveValued(KeyKind.LONG, ValueKind.INT),
            primitiveValued(KeyKind.LONG, ValueKind.LONG), primitiveValued(KeyKind.LONG, ValueKind.DOUBLE));

    private static final List<RadarRowSets> MERGED = withProviders();

    private static RadarRowSets builtIn(String family, KeyKind kind, String title) {
        return new RadarRowSets(family, new MapShape(kind, ValueKind.OBJECT), title,
                RowMetadataCatalog.radarKeys(family, kind));
    }

    private static RadarRowSets primitiveValued(KeyKind keyKind, ValueKind valueKind) {
        final MapShape shape = new MapShape(keyKind, valueKind);
        return new RadarRowSets(MAP, shape, "hash maps with " + keyKind.label() + " and " + valueKind.label(),
                RowMetadataCatalog.radarKeys(shape));
    }

    private static List<RadarRowSets> withProviders() {
        final List<RadarRowSets> merged = new java.util.ArrayList<>();
        for (final RadarRowSets rowSet : ALL) {
            List<String> keys = rowSet.rowKeys();
            for (final RowMetadataProvider provider : RowMetadataProviders.all()) {
                final List<Placed<String>> added = provider.radarRows().stream()
                        .filter(placement -> placement.family().equals(rowSet.family())
                                && placement.kind() == rowSet.kind() && rowSet.shape().valueKind() == ValueKind.OBJECT)
                        .map(placement -> Placed.after(placement.after(), placement.rowKey())).toList();
                keys = Anchored.merge(keys, added, key -> key, "radar row");
            }
            merged.add(new RadarRowSets(rowSet.family(), rowSet.shape(), rowSet.title(), keys));
        }
        return List.copyOf(merged);
    }

    /**
     * The key kind of the shape.
     */
    public KeyKind kind() {
        return shape.keyKind();
    }

    /**
     * Every row set.
     */
    public static List<RadarRowSets> all() {
        return MERGED;
    }
}
