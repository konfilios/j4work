package org.j4work.collections.benchmarks.footprint;

import org.j4work.collections.measurement.format.FloorRowNames;
import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.ValueKind;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.benchmarks.subject.Keys;
import org.j4work.collections.benchmarks.subject.Row;
import org.j4work.collections.benchmarks.subject.SlotCounters;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.ToLongFunction;

/**
 * One measuring pass of the space scorecard: measures every row at every size class and shape it supports under the
 * one header model of the running JVM and returns the pass document (see {@link MiniJson}). Two passes, one on a JVM
 * with compact object headers, are merged into the run file by {@link SpacePassMerge}.
 */
public final class ScorecardRun {

    /**
     * The JOL release this generator is written against; the layouters and data models are 0.17 API.
     */
    public static final String JOL_VERSION = "0.17";
    private static final int CHECKED_AGAINST_JOL_UP_TO = SizeClass.MEDIUM.fillLevel();

    private final boolean includeHuge;
    private final String only;
    private final boolean builtInRowsOnly;
    private final PassModel passModel;
    private final Consumer<String> progress;
    private final ToLongFunction<Object> jolMeter;
    private final List<Object> notCrossChecked = new ArrayList<>();
    private final ObjectGraphMeter meter = new ObjectGraphMeter(List.of(HeaderModel.CURRENT));
    private final CowFloor floor = new CowFloor(List.of(HeaderModel.CURRENT));

    /**
     * A pass over every row, under the model the running JVM answers for.
     */
    public ScorecardRun(boolean includeHuge, Consumer<String> progress) {
        this(includeHuge, ".", false, PassModel.of(new HotSpotJvmOptions()), progress);
    }

    /**
     * A pass under this model; {@code only} is the row-key regex the pass was restricted with and
     * {@code builtInRowsOnly} whether the rows of other modules were left out, both recorded so that two passes of one
     * run can be checked to have the same rows.
     */
    public ScorecardRun(boolean includeHuge, String only, boolean builtInRowsOnly, PassModel passModel,
            Consumer<String> progress) {
        this(includeHuge, only, builtInRowsOnly, passModel, progress, JolSize::totalBytes);
    }

    /**
     * A pass whose second opinion on every cell comes from {@code jolMeter}, which answers the bytes of a container's
     * graph as JOL counts them.
     */
    public ScorecardRun(boolean includeHuge, String only, boolean builtInRowsOnly, PassModel passModel,
            Consumer<String> progress, ToLongFunction<Object> jolMeter) {
        this.builtInRowsOnly = builtInRowsOnly;
        this.jolMeter = jolMeter;
        this.includeHuge = includeHuge;
        this.only = only;
        this.passModel = passModel;
        this.progress = progress;
    }

    /**
     * Measures the rows plus the computed floor rows and returns the pass document: one model, cells keyed by shape.
     */
    public Map<String, Object> run(List<Row> rows) {
        notCrossChecked.clear();
        final List<Object> rowDocuments = new ArrayList<>();
        for (final Row row : rows) {
            progress.accept(row.metadata().name());
            rowDocuments.add(measuredRow(row));
        }
        rowDocuments.addAll(floorRows());
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("schema", SchemaIds.SPACE_PASS);
        document.put("model", passModel.name());
        document.put("java", System.getProperty("java.version"));
        document.put("vendor", System.getProperty("java.vendor"));
        document.put("jol", JOL_VERSION);
        document.put("hugeIncluded", includeHuge);
        document.put("only", only);
        document.put(SpacePassFields.BUILT_IN_ROWS_ONLY, builtInRowsOnly);
        document.put("sizeClasses", sizeClasses());
        document.put("clearedFrom", clearedFrom());
        document.put("keyKinds", keyKinds());
        document.put("valueKinds", valueKinds());
        document.put("rows", rowDocuments);
        document.put("instanceSizes", LayoutClasses.instanceSizes(passModel));
        document.put(SpacePassFields.NOT_CROSS_CHECKED, List.copyOf(notCrossChecked));
        return document;
    }

    private static Map<String, Object> described(String id, String label) {
        final Map<String, Object> described = new LinkedHashMap<>();
        described.put("id", id);
        described.put("label", label);
        return described;
    }

    private static List<Object> sizeClasses() {
        final List<Object> classes = new ArrayList<>();
        for (final SizeClass sizeClass : SizeClass.values()) {
            final Map<String, Object> entry = described(sizeClass.name(), sizeClass.name());
            entry.put("fillLevel", (long) sizeClass.fillLevel());
            classes.add(entry);
        }
        return classes;
    }

    private List<Object> clearedFrom() {
        final List<Object> origins = new ArrayList<>();
        for (final ClearedFrom origin : ClearedFrom.values()) {
            if (skipped(origin)) {
                continue;
            }
            final Map<String, Object> entry = described(origin.name(), origin.label());
            entry.put("fillLevel", (long) origin.fillLevel());
            origins.add(entry);
        }
        return origins;
    }

    /**
     * The cleared-from-HUGE origin is left out together with the HUGE class.
     */
    private boolean skipped(ClearedFrom origin) {
        return origin.origin() == SizeClass.HUGE && !includeHuge;
    }

    private static List<Object> keyKinds() {
        final List<Object> kinds = new ArrayList<>();
        for (final KeyKind kind : KeyKind.values()) {
            final Map<String, Object> entry = described(kind.name(), kind.label());
            entry.put(SchemaIds.INPUT_DATA_KEY, kind.inputData());
            kinds.add(entry);
        }
        return kinds;
    }

    private static List<Object> valueKinds() {
        final List<Object> kinds = new ArrayList<>();
        for (final ValueKind kind : ValueKind.values()) {
            final Map<String, Object> entry = described(kind.name(), kind.label());
            entry.put(SchemaIds.INPUT_DATA_KEY, kind.inputData());
            kinds.add(entry);
        }
        return kinds;
    }

    private Map<String, Object> measuredRow(Row row) {
        final RowMetadata facts = row.metadata();
        final Map<String, Object> document = rowHeader(facts, false);
        final Map<String, Object> cells = new LinkedHashMap<>();
        for (final MapShape shape : RowShapes.of(facts)) {
            cells.put(shape.id(), measuredCells(row, facts, shape));
        }
        document.put("cells", cells);
        document.put("cleared", clearedCells(row, facts));
        return document;
    }

    /**
     * Per origin, per shape: what the row retains after the clear; the origin is absent above the row's limit.
     */
    private Map<String, Object> clearedCells(Row row, RowMetadata facts) {
        final Map<String, Object> byOrigin = new LinkedHashMap<>();
        if (!facts.clearable()) {
            return byOrigin;
        }
        for (final ClearedFrom origin : ClearedFrom.values()) {
            if (skipped(origin)) {
                continue;
            }
            final Map<String, Object> byShape = new LinkedHashMap<>();
            for (final MapShape shape : RowShapes.of(facts)) {
                if (RowShapes.supports(facts, shape, origin.fillLevel())) {
                    byShape.put(shape.id(), clearedCell(row, shape, origin));
                }
            }
            if (!byShape.isEmpty()) {
                byOrigin.put(origin.name(), byShape);
            }
        }
        return byOrigin;
    }

    private static Map<String, Object> rowHeader(RowMetadata facts, boolean computed) {
        final Map<String, Object> document = new LinkedHashMap<>();
        document.put("implementation", facts.implementation().label());
        document.put("name", facts.name());
        document.put("family", facts.family());
        document.put("computed", computed);
        document.put("primitiveKeys", facts.primitiveKeyed());
        document.put("lookupObjects", facts.lookupObjects());
        document.put("valueKinds", valueKindNames(facts));
        document.put("minCapacity", facts.minCapacity());
        document.put("note", facts.note());
        document.put("noCounterpart", facts.noCounterpart());
        return document;
    }

    private static List<Object> valueKindNames(RowMetadata facts) {
        final List<Object> names = new ArrayList<>();
        for (final ValueKind kind : facts.valueKinds()) {
            names.add(kind.name());
        }
        return names;
    }

    private Map<String, Object> measuredCells(Row row, RowMetadata facts, MapShape shape) {
        final Map<String, Object> byClass = new LinkedHashMap<>();
        for (final SizeClass sizeClass : SizeClass.values()) {
            if (isMeasured(facts, sizeClass)) {
                byClass.put(sizeClass.name(), measuredCell(row, shape, sizeClass));
            }
        }
        return byClass;
    }

    private boolean isMeasured(RowMetadata facts, SizeClass sizeClass) {
        if (sizeClass == SizeClass.HUGE && !includeHuge) {
            return false;
        }
        return sizeClass.fillLevel() <= facts.maxCount();
    }

    private Map<String, Object> measuredCell(Row row, MapShape shape, SizeClass sizeClass) {
        final KeyKind kind = shape.keyKind();
        final Keys keys = row.keys(shape, sizeClass.fillLevel());
        final Object container = row.builder().apply(keys);
        final Map<HeaderModel, GraphSize> sizes = meter.measure(container, keys.payloadRoots());
        recordIfNotCrossChecked(crossCheck(row, kind, sizeClass.fillLevel(), container, sizes.get(HeaderModel.CURRENT)),
                row, shape, "sizeClass", sizeClass.name());
        return cell(row.slotCounter().applyAsLong(container), sizes);
    }

    private Map<String, Object> clearedCell(Row row, MapShape shape, ClearedFrom origin) {
        final KeyKind kind = shape.keyKind();
        final Keys keys = row.keys(shape, origin.fillLevel());
        final Object container = row.builder().apply(keys);
        row.clearer().accept(container);
        final Map<HeaderModel, GraphSize> sizes = meter.measure(container, keys.payloadRoots());
        recordIfNotCrossChecked(crossCheck(row, kind, origin.fillLevel(), container, sizes.get(HeaderModel.CURRENT)),
                row, shape, "clearedFrom", origin.name());
        return cell(row.slotCounter().applyAsLong(container), sizes);
    }

    /**
     * Compares the walker's total with JOL's. Returns empty when the cell was cross-checked (or is not one that is),
     * and the reason when JOL could not lay out the graph because it met a record class (see
     * {@link JolRecordRefusal}). A disagreement of the two numbers, and every other failure of JOL, still propagate.
     * This is the one place where a failure of JOL is caught on purpose: the walker has measured the cell, only the
     * second opinion is missing, and the pass file says so for that cell.
     */
    private Optional<String> crossCheck(Row row, KeyKind kind, int fillLevel, Object container, GraphSize current) {
        if (kind == KeyKind.ENUM || fillLevel > CHECKED_AGAINST_JOL_UP_TO) {
            return Optional.empty();
        }
        final long jolBytes;
        try {
            jolBytes = jolMeter.applyAsLong(container);
        } catch (RuntimeException failure) {
            final Optional<String> reason = JolRecordRefusal.reason(failure);
            if (reason.isEmpty()) {
                throw failure;
            }
            return reason;
        }
        if (jolBytes != current.totalBytes()) {
            throw new IllegalStateException("walker and JOL disagree for " + row.key() + " " + kind + " " + fillLevel
                    + ": walker " + current.totalBytes() + " bytes, GraphLayout " + jolBytes + " bytes");
        }
        return Optional.empty();
    }

    private void recordIfNotCrossChecked(Optional<String> reason, Row row, MapShape shape, String originField,
            String originName) {
        if (reason.isEmpty()) {
            return;
        }
        final Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("row", row.key());
        entry.put("shape", shape.id());
        entry.put(originField, originName);
        entry.put("reason", reason.get());
        notCrossChecked.add(entry);
    }

    private Map<String, Object> cell(long slots, Map<HeaderModel, GraphSize> sizes) {
        final Map<String, Object> cell = new LinkedHashMap<>();
        cell.put("slots", slots);
        final Map<String, Object> models = new LinkedHashMap<>();
        models.put(passModel.name(), asList(sizes.get(HeaderModel.CURRENT)));
        cell.put("models", models);
        return cell;
    }

    private static List<Object> asList(GraphSize size) {
        return List.of(size.totalBytes(), size.structureBytes(), size.totalObjects(), size.structureObjects());
    }

    private List<Object> floorRows() {
        final List<Object> rows = new ArrayList<>();
        for (final String family : List.of("set", "map", "list")) {
            for (final boolean primitive : List.of(false, true)) {
                if (primitive && "list".equals(family)) {
                    continue; // a list holds references: it has no primitive form
                }
                for (final boolean holderObject : List.of(false, true)) {
                    rows.add(floorRow(family, holderObject, primitive));
                }
            }
        }
        return rows;
    }

    private Map<String, Object> floorRow(String family, boolean holderObject, boolean primitive) {
        final String holder = holderObject ? "holder object" : "holder reference";
        final RowMetadata stated = new RowMetadata(Implementation.FLOOR,
                FloorRowNames.floorName(family, holderObject, primitive), family, floorKinds(family, primitive),
                Integer.MAX_VALUE, false, false, false, "1 to 2: the holder, then the array",
                "structural: exact-size arrays", "Computed, not built: " + holder + " plus exact-size "
                        + "arrays; EMPTY shares a constant empty array; reported up to MEDIUM.");
        final Map<String, Object> document = rowHeader(stated, true);
        final Map<String, Object> cells = new LinkedHashMap<>();
        for (final KeyKind kind : stated.kinds()) {
            cells.put(MapShape.keysId(kind), floorCells(family, kind, primitive, holderObject));
        }
        document.put("cells", cells);
        return document;
    }

    private static Set<KeyKind> floorKinds(String family, boolean primitive) {
        if (primitive) {
            return EnumSet.of(KeyKind.INT, KeyKind.LONG);
        }
        return "list".equals(family) ? EnumSet.of(KeyKind.OBJECT)
                : EnumSet.of(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG);
    }

    private Map<String, Object> floorCells(String family, KeyKind kind, boolean primitive, boolean holderObject) {
        final Map<String, Object> byClass = new LinkedHashMap<>();
        for (final SizeClass sizeClass : SizeClass.values()) {
            if (CowFloor.covers(kind, sizeClass)) {
                final Map<HeaderModel, GraphSize> sizes =
                        floor.floor(family, kind, primitive, sizeClass.fillLevel(), holderObject);
                byClass.put(sizeClass.name(), cell(SlotCounters.NO_SLOTS, sizes));
            }
        }
        return byClass;
    }
}
