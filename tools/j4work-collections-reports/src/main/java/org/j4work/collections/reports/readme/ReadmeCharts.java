package org.j4work.collections.reports.readme;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.Multiples;
import org.j4work.collections.measurement.format.ReadmeChart;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.Unit;
import org.j4work.collections.measurement.format.ValueKind;
import org.j4work.collections.reports.chart.Bar;
import org.j4work.collections.reports.chart.BarChart;
import org.j4work.collections.reports.chart.BarStyle;
import org.j4work.collections.reports.chart.ChartFile;
import org.j4work.collections.reports.chart.Group;
import org.j4work.collections.reports.chart.ReferenceLine;

/**
 * The charts of the "At a glance" section of the README: concurrent data structures only (the JDK's {@code
 * ConcurrentHashMap}, JCTools and j4work), one family per chart, j4work highlighted and every other bar grey. A chart
 * is added by one method that returns it and one line in {@link #all()}; the two time charts are added the same way.
 * The values are read from the recorded data through {@link ReadmeData}; nothing is typed.
 */
public final class ReadmeCharts {

    private static final String OTHER_MAPS = "other concurrent maps";
    private static final String OTHER_SETS = "other concurrent sets";
    private static final String LONG_KEYS = MapShape.keysId(KeyKind.LONG);
    private static final String MILLION_ENTRIES = Multiples.count(ReadmeFigures.MILLION) + " entries";

    private final ReadmeData data;

    /**
     * The charts over the recorded data.
     */
    public ReadmeCharts(ReadmeData data) {
        this.data = data;
    }

    /**
     * The charts in the order the README shows them.
     */
    public List<ChartFile> all() {
        final List<ChartFile> charts = new ArrayList<>();
        charts.add(primitiveMaps());
        charts.add(longObjectMaps());
        charts.add(sets());
        charts.add(smallMaps());
        charts.add(smallSets());
        charts.add(mapLookups());
        charts.add(longObjectMapLookups());
        charts.add(setContains());
        return charts;
    }

    private ChartFile primitiveMaps() {
        final List<Group> groups = List.of(
                primitiveMapGroup("long keys and long values", KeyKind.LONG, ValueKind.LONG, "<Long,Long>"),
                primitiveMapGroup("int keys and int values", KeyKind.INT, ValueKind.INT, "<Integer,Integer>"));
        final String title = "Bytes per entry of a concurrent map with primitive keys and values, at "
                + MILLION_ENTRIES + " (lower is better)";
        final String desc = "Bytes per entry at " + MILLION_ENTRIES + ", keys and values included, measured with JOL "
                + "in run " + data.spaceRunId() + ": " + describe(groups, Unit.BYTES_PER_ENTRY)
                + BarChart.TICK_ALTERNATIVE;
        return readmeChart("readme-bytes-per-entry-primitive-maps", title, desc,
                Unit.BYTES_PER_ENTRY, groups, Implementation.J4WORK, OTHER_MAPS);
    }

    /**
     * The bars of one shape of the primitive maps: every row of the chart that supports the shape. The JDK's map is
     * named with the boxed types it holds in that shape.
     */
    private Group primitiveMapGroup(String label, KeyKind keyKind, ValueKind valueKind, String boxedTypes) {
        final String shapeId = new MapShape(keyKind, valueKind).id();
        final List<Bar> bars = new ArrayList<>();
        for (final RowMetadata row : RowMetadataCatalog.readmeRows(ReadmeChart.PRIMITIVE_MAPS)) {
            if (row.supports(keyKind, valueKind, 1)) {
                final String className = row.implementation() == Implementation.JDK ? row.name() + boxedTypes
                        : row.name();
                bars.add(perEntryBar(row, className, shapeId));
            }
        }
        return new Group(label, bars);
    }

    private ChartFile longObjectMaps() {
        final List<Bar> bars = new ArrayList<>();
        for (final RowMetadata row : RowMetadataCatalog.readmeRows(ReadmeChart.LONG_OBJECT_MAPS)) {
            final String className = row.implementation() == Implementation.JDK ? row.name() + "<Long,Object>"
                    : row.name();
            bars.add(perEntryBar(row, className, LONG_KEYS));
        }
        final List<Group> groups = List.of(new Group("long keys and object values", bars));
        final String title = "Bytes per entry of a concurrent map with long keys and object values, at "
                + MILLION_ENTRIES + " (lower is better)";
        final String desc = "Bytes per entry at " + MILLION_ENTRIES + ", keys and values included (the values are "
                + "separate objects, one per entry; the JDK's map boxes the Long keys), measured with JOL in run "
                + data.spaceRunId() + ": " + describe(groups, Unit.BYTES_PER_ENTRY) + BarChart.TICK_ALTERNATIVE;
        return readmeChart("readme-bytes-per-entry-long-object-maps", title, desc, Unit.BYTES_PER_ENTRY, groups,
                Implementation.J4WORK, OTHER_MAPS);
    }

    private static ChartFile readmeChart(String name, String title, String desc, Unit unit, List<Group> groups,
            Implementation highlighted, String othersLabel) {
        return readmeChart(name, title, desc, unit, groups, List.of(), highlighted, othersLabel);
    }

    private static ChartFile readmeChart(String name, String title, String desc, Unit unit, List<Group> groups,
            List<ReferenceLine> lines, Implementation highlighted, String othersLabel) {
        return BarChart.groupedHighlighted(name, title, desc, unit, groups, lines, highlighted, othersLabel,
                BarStyle.README);
    }

    private ChartFile sets() {
        final List<Group> groups = List.of(
                setGroup("sets of Integer elements", KeyKind.OBJECT, KeyKind.INT, ""),
                setGroup("sets of int elements", KeyKind.INT, KeyKind.INT, "<Integer>"),
                setGroup("sets of long elements", KeyKind.LONG, KeyKind.LONG, "<Long>"));
        final String title = "Bytes per element of a concurrent set, at " + MILLION_ENTRIES + " (lower is better)";
        final String desc = "Bytes per element at " + MILLION_ENTRIES + ", elements included (boxed Integer elements "
                + "in the generic sets, boxed Integer or Long elements in the JDK's set where it is drawn beside the "
                + "primitive sets), measured with JOL in run " + data.spaceRunId() + ": "
                + describe(groups, Unit.BYTES_PER_ENTRY) + BarChart.TICK_ALTERNATIVE;
        return readmeChart("readme-bytes-per-element-sets", title, desc, Unit.BYTES_PER_ENTRY,
                groups, Implementation.J4WORK, OTHER_SETS);
    }

    /**
     * The bars of one group of the sets chart: the rows of {@code rowKind}, measured in the shape of {@code shapeKind}.
     * The generic sets (rows of object kind) are drawn once over boxed Integer elements, from the {@code int-keys}
     * cells. A group of a primitive kind holds the sets made for that kind and the JDK's set over the boxed type of the
     * same kind, whose name carries {@code boxedType}.
     */
    private Group setGroup(String label, KeyKind rowKind, KeyKind shapeKind, String boxedType) {
        final String shapeId = MapShape.keysId(shapeKind);
        final List<Bar> bars = new ArrayList<>();
        for (final RowMetadata row : RowMetadataCatalog.readmeRows(ReadmeChart.SET_BYTES_PER_ELEMENT)) {
            if (row.kinds().contains(rowKind) && (rowKind == KeyKind.OBJECT || row.primitiveKeyed()
                    || row.implementation() == Implementation.JDK)) {
                final String className = row.implementation() == Implementation.JDK ? row.name() + boxedType
                        : row.name();
                bars.add(perEntryBar(row, className, shapeId));
            }
        }
        return new Group(label, bars);
    }

    private Bar perEntryBar(RowMetadata row, String className, String shapeId) {
        final double bytes = data.spaceBytes(row.key(), shapeId, SizeClass.HUGE);
        final Bar bar = new Bar(named(row.implementation(), className), row.implementation(),
                bytes / ReadmeFigures.MILLION);
        final OptionalLong compact = data.spaceCompactBytes(row.key(), shapeId, SizeClass.HUGE);
        return compact.isPresent() ? bar.withTick((double) compact.getAsLong() / ReadmeFigures.MILLION) : bar;
    }

    private ChartFile smallMaps() {
        final List<Group> groups = List.of(smallMapGroup("empty", SizeClass.EMPTY),
                smallMapGroup("one entry", SizeClass.ONE));
        final String title = "Bytes of a small concurrent map, empty and holding one entry (lower is better)";
        final String desc = "Heap bytes of a map with object keys, empty and with one entry, measured with JOL in "
                + "run " + data.spaceRunId() + ": " + describe(groups, Unit.BYTES)
                + BarChart.TICK_ALTERNATIVE;
        return readmeChart("readme-bytes-small-maps", title, desc, Unit.BYTES, groups,
                Implementation.J4WORK, OTHER_MAPS);
    }

    private Group smallMapGroup(String label, SizeClass sizeClass) {
        return new Group(label, spaceBars(ReadmeChart.SMALL_MAPS, KeyKind.OBJECT, sizeClass));
    }

    private ChartFile smallSets() {
        final List<Group> groups = List.of(group("empty", SizeClass.EMPTY), group("one element", SizeClass.ONE));
        final String title = "Bytes of a small concurrent set, empty and holding one element (lower is better)";
        final String desc = "Heap bytes of a set of int keys (boxed Integer elements for the object sets), empty and "
                + "with one element, measured with JOL in run " + data.spaceRunId() + ": "
                + describe(groups, Unit.BYTES) + BarChart.TICK_ALTERNATIVE;
        return readmeChart("readme-bytes-small-sets", title, desc, Unit.BYTES, groups,
                Implementation.J4WORK, OTHER_SETS);
    }

    private ChartFile mapLookups() {
        final List<Group> groups = new ArrayList<>();
        for (final SizeClass sizeClass : List.of(SizeClass.LARGE, SizeClass.HUGE)) {
            groups.add(mapLookupGroup("getHit", "key present", sizeClass));
            groups.add(mapLookupGroup("getMiss", "key absent", sizeClass));
        }
        final String title = "Time of a lookup in a map with object keys, relative to the JDK's ConcurrentHashMap "
                + "(1.00; lower is faster)";
        final String desc = "Time of get in a map with object keys, one thread, as a multiple of the time of the JDK's "
                + "ConcurrentHashMap in the same cell, from the time run " + data.timeRunId() + ": "
                + describe(groups, Unit.RATIO);
        return readmeChart("readme-time-map-lookups", title, desc, Unit.RATIO, groups,
                List.of(new ReferenceLine(1.0, "JDK = 1.00", false)), Implementation.J4WORK, OTHER_MAPS);
    }

    private Group mapLookupGroup(String operation, String what, SizeClass sizeClass) {
        return lookupGroup(ReadmeChart.MAP_LOOKUPS, KeyKind.OBJECT, operation, what, sizeClass);
    }

    /**
     * The lookups of the maps with {@code long} keys and object values, drawn over the same three rows as the bytes per
     * entry of those maps ({@link ReadmeChart#LONG_OBJECT_MAPS}), against the JDK's map over boxed keys.
     */
    private ChartFile longObjectMapLookups() {
        final List<Group> groups = new ArrayList<>();
        for (final SizeClass sizeClass : List.of(SizeClass.LARGE, SizeClass.HUGE)) {
            groups.add(longObjectLookupGroup("getHit", "key present", sizeClass));
            groups.add(longObjectLookupGroup("getMiss", "key absent", sizeClass));
        }
        final String title = "Time of a lookup in a map with long keys and object values, relative to the JDK's "
                + "ConcurrentHashMap with boxed Long keys (1.00; lower is faster)";
        final String desc = "Time of get in a map with long keys and object values, one thread, as a multiple of the "
                + "time of the JDK's ConcurrentHashMap with boxed Long keys in the same cell, from the time run "
                + data.timeRunId() + ": " + describe(groups, Unit.RATIO);
        return readmeChart("readme-time-long-object-map-lookups", title, desc, Unit.RATIO, groups,
                List.of(new ReferenceLine(1.0, "JDK = 1.00", false)), Implementation.J4WORK, OTHER_MAPS);
    }

    private Group longObjectLookupGroup(String operation, String what, SizeClass sizeClass) {
        return lookupGroup(ReadmeChart.LONG_OBJECT_MAPS, KeyKind.LONG, operation, what, sizeClass);
    }

    private Group lookupGroup(ReadmeChart chart, KeyKind kind, String operation, String what, SizeClass sizeClass) {
        final String label = what + ", " + Multiples.count(sizeClass.fillLevel()) + " entries";
        return new Group(label, ratioBars(chart, kind, sizeClass, operation));
    }

    private ChartFile setContains() {
        final List<Group> groups = List.of(setContainsGroup("containsHit", "element present"),
                setContainsGroup("containsMiss", "element absent"));
        final String title = "Time of contains in a set, relative to the JDK's newKeySet() (1.00; lower is faster)";
        final String desc = "Time of contains in a set of int keys (boxed Integer elements for the object sets), one "
                + "thread, " + Multiples.count(ReadmeFigures.MILLION) + " elements, as a multiple of the time of the "
                + "JDK's ConcurrentHashMap.newKeySet() in the same cell, from the time run " + data.timeRunId()
                + ": " + describe(groups, Unit.RATIO);
        return readmeChart("readme-time-set-contains", title, desc, Unit.RATIO, groups,
                List.of(new ReferenceLine(1.0, "JDK = 1.00", false)), Implementation.J4WORK, OTHER_SETS);
    }

    private Group setContainsGroup(String operation, String what) {
        return new Group(what + ", " + MILLION_ENTRIES,
                ratioBars(ReadmeChart.SET_CONTAINS, KeyKind.INT, SizeClass.HUGE, operation));
    }

    /**
     * The bars of a chart of times: one per row the catalogue places on the chart, each as a multiple of the time of
     * the JDK row of the chart in the same cell.
     */
    private List<Bar> ratioBars(ReadmeChart chart, KeyKind kind, SizeClass sizeClass, String operation) {
        final List<RowMetadata> rows = RowMetadataCatalog.readmeRows(chart);
        final double baseline = data.timeCell(baselineOf(rows).key(), kind, sizeClass, operation).nanoseconds();
        final List<Bar> bars = new ArrayList<>();
        for (final RowMetadata row : rows) {
            final double value = data.timeCell(row.key(), kind, sizeClass, operation).nanoseconds();
            bars.add(new Bar(named(row.implementation(), row.name()), row.implementation(), value / baseline));
        }
        return bars;
    }

    private static RowMetadata baselineOf(List<RowMetadata> rows) {
        return rows.stream().filter(row -> row.implementation() == Implementation.JDK).findFirst()
                .orElseThrow(() -> new IllegalStateException("a chart of ratios has no JDK row to be read against"));
    }

    private List<Bar> spaceBars(ReadmeChart chart, KeyKind kind, SizeClass sizeClass) {
        return RowMetadataCatalog.readmeRows(chart).stream().map(row -> spaceBar(row, kind, sizeClass)).toList();
    }

    private Group group(String label, SizeClass sizeClass) {
        return new Group(label, spaceBars(ReadmeChart.SMALL_SETS, KeyKind.INT, sizeClass));
    }

    private Bar spaceBar(RowMetadata row, KeyKind kind, SizeClass sizeClass) {
        final String shapeId = MapShape.keysId(kind);
        final Bar bar = new Bar(named(row.implementation(), row.name()), row.implementation(),
                data.spaceBytes(row.key(), shapeId, sizeClass));
        final OptionalLong compact = data.spaceCompactBytes(row.key(), shapeId, sizeClass);
        return compact.isPresent() ? bar.withTick(compact.getAsLong()) : bar;
    }

    /**
     * The label of a bar: the library and the class, so that a reader knows whose class it is.
     */
    private static String named(Implementation implementation, String className) {
        return implementation.label() + " " + className;
    }

    private static String describe(List<Group> groups, Unit unit) {
        final List<String> parts = new ArrayList<>();
        for (final Group group : groups) {
            final List<String> bars = new ArrayList<>();
            for (final Bar bar : group.bars()) {
                bars.add(bar.label() + " " + bar.valueLabel(unit));
            }
            parts.add(group.label() + ": " + String.join(", ", bars));
        }
        return String.join("; ", parts) + ".";
    }
}
