package org.j4work.collections.reports.scorecard.space;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.ValueKind;

/**
 * Reads a parsed space run of either schema into one {@link SpaceRun}. Schema 6 keys the cells of a row by key kind
 * name ({@code OBJECT}, {@code INT}, {@code LONG}); they become the object-valued shapes of those keys. Its map rows
 * have the value kind {@code OBJECT} (the catalogue default; a set and a list have none), its {@code CURRENT} model
 * was measured on the JDK the file names and its {@code COMPACT} model was simulated on that JDK. Schema 7 keys the
 * cells by shape id and records, per model, the JDK, the vendor and whether it was measured, the control pass of the
 * compact JDK, and the cells and instance sizes that differ between the two JDKs under the default headers.
 */
public final class SpaceRunReader {

    private static final String CURRENT = "CURRENT";
    private static final String MAP_FAMILY = "map";
    private static final String NO_TEXT = "";

    private final boolean measured;
    private final Map<String, Object> document;

    private SpaceRunReader(Map<String, Object> document, boolean measured) {
        this.document = document;
        this.measured = measured;
    }

    /**
     * Reads the parsed document, or refuses it naming its schema and the two schemas this reader reads.
     */
    public static SpaceRun read(Object parsed) {
        final Map<String, Object> document = ScorecardView.asMap(parsed);
        final Object schema = document.get("schema");
        if (SchemaIds.SPACE_SCORECARD.equals(schema)) {
            return new SpaceRunReader(document, false).run(SchemaIds.SPACE_SCORECARD);
        }
        if (SchemaIds.SPACE_SCORECARD_MEASURED.equals(schema)) {
            return new SpaceRunReader(document, true).run(SchemaIds.SPACE_SCORECARD_MEASURED);
        }
        throw new IllegalArgumentException("unknown space run schema " + schema + ": this reader reads "
                + SchemaIds.SPACE_SCORECARD + " and " + SchemaIds.SPACE_SCORECARD_MEASURED);
    }

    private SpaceRun run(String schema) {
        final List<String> sizeClassIds = new ArrayList<>();
        for (final Map<String, Object> sizeClass : entries(document, "sizeClasses")) {
            sizeClassIds.add((String) sizeClass.get("id"));
        }
        final List<SpaceRow> rows = new ArrayList<>();
        for (final Map<String, Object> row : entries(document, "rows")) {
            rows.add(row(row));
        }
        return new SpaceRun((String) document.get("runId"), schema, (String) document.get("jol"),
                Boolean.TRUE.equals(document.get("hugeIncluded")), text(document, "only"),
                Boolean.TRUE.equals(document.get("builtInRowsOnly")), headerModels(),
                sizeClassIds, rows, instanceSizes(), differences(), instanceSizeDifferences());
    }

    private List<SpaceHeaderModel> headerModels() {
        final List<SpaceHeaderModel> models = new ArrayList<>();
        for (final Map<String, Object> model : entries(document, "headerModels")) {
            models.add(measured ? measuredModel(model) : legacyModel(model));
        }
        return models;
    }

    private SpaceHeaderModel measuredModel(Map<String, Object> model) {
        return new SpaceHeaderModel((String) model.get("id"), (String) model.get("label"),
                Boolean.TRUE.equals(model.get("measured")), text(model, "java"), text(model, "vendor"),
                text(model, "flag"), notCrossChecked(model), standardPass(model));
    }

    private static Optional<SpaceStandardPass> standardPass(Map<String, Object> model) {
        if (model.get("standardPass") == null) {
            return Optional.empty();
        }
        final Map<String, Object> pass = ScorecardView.asMap(model.get("standardPass"));
        return Optional.of(new SpaceStandardPass(text(pass, "java"), text(pass, "vendor"), notCrossChecked(pass)));
    }

    private static List<SpaceNotCrossChecked> notCrossChecked(Map<String, Object> model) {
        final List<SpaceNotCrossChecked> cells = new ArrayList<>();
        if (model.get("notCrossChecked") == null) {
            return cells;
        }
        for (final Object entry : ScorecardView.asList(model.get("notCrossChecked"))) {
            final Map<String, Object> cell = ScorecardView.asMap(entry);
            cells.add(new SpaceNotCrossChecked(text(cell, "row"), text(cell, "shape"), text(cell, "sizeClass"),
                    text(cell, "clearedFrom"), text(cell, "reason")));
        }
        return List.copyOf(cells);
    }

    /**
     * Schema 6 measured the default headers on the JDK of the file and simulated the compact ones on the same JDK.
     */
    private SpaceHeaderModel legacyModel(Map<String, Object> model) {
        final String id = (String) model.get("id");
        return new SpaceHeaderModel(id, (String) model.get("label"), CURRENT.equals(id), text(document, "java"),
                NO_TEXT, NO_TEXT, List.of(), Optional.empty());
    }

    private SpaceRow row(Map<String, Object> row) {
        return new SpaceRow((String) row.get("implementation"), (String) row.get("name"), (String) row.get("family"),
                Boolean.TRUE.equals(row.get("computed")), Boolean.TRUE.equals(row.get("primitiveKeys")),
                text(row, "lookupObjects"), valueKinds(row), text(row, "minCapacity"), text(row, "note"),
                text(row, "noCounterpart"), cells(row.get("cells")), cleared(row.get("cleared")));
    }

    private Set<ValueKind> valueKinds(Map<String, Object> row) {
        final Set<ValueKind> kinds = EnumSet.noneOf(ValueKind.class);
        if (!measured) {
            if (MAP_FAMILY.equals(row.get("family"))) {
                kinds.add(ValueKind.OBJECT);
            }
            return kinds;
        }
        for (final Object name : ScorecardView.asList(row.get("valueKinds"))) {
            kinds.add(ValueKind.valueOf((String) name));
        }
        return kinds;
    }

    private Map<String, Map<String, SpaceCell>> cells(Object bySlot) {
        final Map<String, Map<String, SpaceCell>> result = new LinkedHashMap<>();
        if (bySlot == null) {
            return result;
        }
        for (final Map.Entry<String, Object> shape : ScorecardView.asMap(bySlot).entrySet()) {
            final Map<String, SpaceCell> bySize = new LinkedHashMap<>();
            for (final Map.Entry<String, Object> cell : ScorecardView.asMap(shape.getValue()).entrySet()) {
                bySize.put(cell.getKey(), cell(ScorecardView.asMap(cell.getValue())));
            }
            result.put(shapeId(shape.getKey()), Collections.unmodifiableMap(bySize));
        }
        return Collections.unmodifiableMap(result);
    }

    private Map<String, Map<String, SpaceCell>> cleared(Object byOrigin) {
        final Map<String, Map<String, SpaceCell>> result = new LinkedHashMap<>();
        if (byOrigin == null) {
            return result;
        }
        for (final Map.Entry<String, Object> origin : ScorecardView.asMap(byOrigin).entrySet()) {
            final Map<String, SpaceCell> byShape = new LinkedHashMap<>();
            for (final Map.Entry<String, Object> cell : ScorecardView.asMap(origin.getValue()).entrySet()) {
                byShape.put(shapeId(cell.getKey()), cell(ScorecardView.asMap(cell.getValue())));
            }
            result.put(origin.getKey(), Collections.unmodifiableMap(byShape));
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * The shape id of a cell key: schema 7 keys are shape ids already, schema 6 keys are key kind names.
     */
    private String shapeId(String key) {
        if (measured) {
            return key;
        }
        try {
            return MapShape.keysId(KeyKind.valueOf(key));
        } catch (IllegalArgumentException refused) {
            throw new IllegalArgumentException("a cell of schema " + SchemaIds.SPACE_SCORECARD + " is keyed by "
                    + key + ", which is not a key kind", refused);
        }
    }

    private static SpaceCell cell(Map<String, Object> cell) {
        final Map<String, SpaceSize> byModel = new LinkedHashMap<>();
        for (final Map.Entry<String, Object> model : ScorecardView.asMap(cell.get("models")).entrySet()) {
            byModel.put(model.getKey(), size(ScorecardView.asList(model.getValue())));
        }
        return new SpaceCell((Long) cell.get("slots"), Collections.unmodifiableMap(byModel));
    }

    private static SpaceSize size(List<Object> numbers) {
        return new SpaceSize((Long) numbers.get(0), (Long) numbers.get(1), (Long) numbers.get(2),
                (Long) numbers.get(3));
    }

    private Map<String, Map<String, Long>> instanceSizes() {
        final Map<String, Map<String, Long>> result = new LinkedHashMap<>();
        for (final Map.Entry<String, Object> entry : ScorecardView.asMap(document.get("instanceSizes")).entrySet()) {
            final Map<String, Long> byModel = new LinkedHashMap<>();
            for (final Map.Entry<String, Object> model : ScorecardView.asMap(entry.getValue()).entrySet()) {
                byModel.put(model.getKey(), (Long) model.getValue());
            }
            result.put(entry.getKey(), Collections.unmodifiableMap(byModel));
        }
        return Collections.unmodifiableMap(result);
    }

    private List<SpaceCompactJdkDifference> differences() {
        final List<SpaceCompactJdkDifference> differences = new ArrayList<>();
        if (document.get("differsOnCompactJdk") == null) {
            return differences;
        }
        for (final Map<String, Object> entry : entries(document, "differsOnCompactJdk")) {
            final List<Object> slots = ScorecardView.asList(entry.get("slots"));
            differences.add(new SpaceCompactJdkDifference(text(entry, "row"), text(entry, "shape"),
                    text(entry, "sizeClass"), text(entry, "clearedFrom"), (Long) slots.get(0), (Long) slots.get(1),
                    size(ScorecardView.asList(entry.get("baseline"))),
                    size(ScorecardView.asList(entry.get("compactJdkStandard")))));
        }
        return List.copyOf(differences);
    }

    private List<SpaceInstanceSizeDifference> instanceSizeDifferences() {
        final List<SpaceInstanceSizeDifference> differences = new ArrayList<>();
        if (document.get("instanceSizesDifferOnCompactJdk") == null) {
            return differences;
        }
        for (final Map<String, Object> entry : entries(document, "instanceSizesDifferOnCompactJdk")) {
            differences.add(new SpaceInstanceSizeDifference(text(entry, "class"), (Long) entry.get("baseline"),
                    (Long) entry.get("compactJdkStandard")));
        }
        return List.copyOf(differences);
    }

    private static List<Map<String, Object>> entries(Map<String, Object> source, String key) {
        final List<Map<String, Object>> result = new ArrayList<>();
        for (final Object element : ScorecardView.asList(source.get(key))) {
            result.add(ScorecardView.asMap(element));
        }
        return result;
    }

    private static String text(Map<String, Object> source, String key) {
        final Object value = source.get(key);
        return value == null ? NO_TEXT : String.valueOf(value);
    }
}
