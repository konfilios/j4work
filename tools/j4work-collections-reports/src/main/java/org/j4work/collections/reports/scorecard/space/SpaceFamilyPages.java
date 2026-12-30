package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.NumberForms;
import org.j4work.collections.measurement.format.FloorRowNames;
import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.ValueKind;
import org.j4work.collections.measurement.format.SchemaIds;
import org.j4work.collections.reports.chart.Bar;
import org.j4work.collections.reports.chart.BarChart;
import org.j4work.collections.reports.chart.BarStyle;
import org.j4work.collections.reports.chart.ChartFile;
import org.j4work.collections.measurement.format.Multiples;
import org.j4work.collections.measurement.format.Unit;
import org.j4work.collections.measurement.format.AuditedClasses;
import org.j4work.collections.reports.MarkdownProse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * The folder of one collection family under {@code docs/measurements/scorecard/space}: a README that names the question
 * of every page, one page per comparison (one key kind, what {@code clear()} leaves behind, the map built
 * for many small tables, the hand-stated facts, the instance sizes), and the charts of the folder. Every page presents
 * one question; the numbers all come from the run document.
 */
public final class SpaceFamilyPages {

    private static final String DASH = "-";
    private static final String CURRENT = "CURRENT";
    private static final String COMPACT = "COMPACT";
    private static final String README = "README.md";
    private static final String FLOOR_PREFIX = "COW floor: ";
    private static final String VIEWLESS = "ViewlessConcurrentHashMap";
    /**
     * The packages whose every class serves one family, also a class whose name does not say which.
     */
    private static final String SKIP_LIST_MAP_PACKAGE = "org.j4work.collections.skiplist.primitive.map.";
    private static final String SKIP_LIST_SET_PACKAGE = "org.j4work.collections.skiplist.primitive.set.";
    private static final int TOTAL = 0;
    private static final int STRUCTURE = 1;
    private static final int OBJECTS = 3;
    private static final String[] RATIO_CLASSES = {"ONE", "TINY", "SMALL"};
    private static final List<String> SMALL_POLICY_CLASSES = List.of("EMPTY", "ONE", "TINY", "SMALL");
    private static final List<KeyKind> PAGE_KEY_KINDS =
            List.of(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG, KeyKind.ENUM);
    private static final String OBJECT_KEYS = "object-keys";
    private static final String VALUES_SUFFIX = "; values (maps)";
    private static final String SIZE_CLASSES_LINK = "[size class](../../size-classes.md)";
    private static final String NOTES_HEADING = "## Notes on the JDK 25 figures";

    /**
     * One page under construction: its text and the charts it references.
     */
    private static final class Page {
        private final StringBuilder out = new StringBuilder();
        private final List<ChartFile> charts = new ArrayList<>();

        void line(String text) {
            out.append(text).append('\n');
        }
    }

    private final ScorecardView view;
    private final SpaceRun run;
    private final ScorecardQueries queries;
    private final String dataFile;
    private final String family;
    private final String plural;
    private final SpaceJdkNotes notes;
    private final List<String> classIds = new ArrayList<>();
    private final Map<String, String> pages = new LinkedHashMap<>();
    private final Map<String, ChartFile> charts = new LinkedHashMap<>();
    /**
     * The pages in reading order: file name, short title, the question the page answers.
     */
    private final List<String[]> toc = new ArrayList<>();

    public SpaceFamilyPages(ScorecardView view, String dataFile, String family) {
        this.view = view;
        this.queries = new ScorecardQueries(view);
        this.run = queries.run();
        this.dataFile = dataFile;
        this.family = family;
        this.plural = ScorecardMarkdown.plural(family);
        for (final Map<String, Object> sizeClass : view.entries("sizeClasses")) {
            final String id = (String) sizeClass.get("id");
            if (!"HUGE".equals(id) || view.flag("hugeIncluded")) {
                classIds.add(id);
            }
        }
        final List<String> clearedIds = new ArrayList<>();
        for (final Map<String, Object> origin : view.entries("clearedFrom")) {
            clearedIds.add((String) origin.get("id"));
        }
        this.notes = new SpaceJdkNotes(run, classIds, clearedIds);
    }

    /**
     * Pages of the folder by file name, README last so that it can list the others.
     */
    public Map<String, String> pages() {
        return pages;
    }

    /**
     * Charts of the folder by file name (under the folder's {@code figures} directory).
     */
    public Map<String, ChartFile> charts() {
        return charts;
    }

    /**
     * Renders the whole folder.
     */
    public void render() {
        for (final MapShape shape : pageShapes()) {
            if (hasShapePage(shape)) {
                shapePage(shape);
            }
        }
        clearedPage("cleared.md", "", clearedShapes(shape -> !primitiveValued(shape)));
        for (final KeyKind keyKind : List.of(KeyKind.INT, KeyKind.LONG)) {
            clearedPage("cleared-" + slug(keyKind.name()) + "-keys-primitive-values.md",
                    ", " + keyKind.label() + " with primitive values",
                    clearedShapes(shape -> shape.keyKind() == keyKind && primitiveValued(shape)));
        }
        smallPolicyPage();
        objectsPage();
        factsPage();
        readmePage();
    }

    /**
     * The shapes of the family in the order of the pages: per key kind the object values first, then, for a map with
     * primitive keys, each primitive value kind.
     */
    private List<MapShape> pageShapes() {
        final List<MapShape> shapes = new ArrayList<>();
        for (final KeyKind keyKind : PAGE_KEY_KINDS) {
            for (final ValueKind valueKind : ValueKind.values()) {
                final boolean valueKindsApply = "map".equals(family) || valueKind == ValueKind.OBJECT;
                if (valueKindsApply && MapShape.isAllowed(keyKind, valueKind)) {
                    shapes.add(new MapShape(keyKind, valueKind));
                }
            }
        }
        return shapes;
    }

    // ---- shared helpers ----

    private List<SpaceRow> familyRows() {
        return run.rows().stream().filter(row -> family.equals(row.family())).toList();
    }

    private List<SpaceRow> rowsFor(MapShape shape) {
        return familyRows().stream().filter(row -> row.shapeIds().contains(shape.id())).toList();
    }

    private static boolean isComputed(SpaceRow row) {
        return row.computed();
    }

    /**
     * An int or long page exists only if some specialised structure of the family takes that kind as primitive.
     */
    private boolean hasShapePage(MapShape shape) {
        final List<SpaceRow> rows = rowsFor(shape);
        if (rows.isEmpty()) {
            return false;
        }
        if (shape.keyKind().hasPrimitiveForm()) {
            return rows.stream().anyMatch(row -> !isComputed(row) && row.primitiveKeys());
        }
        return rows.stream().anyMatch(row -> !isComputed(row));
    }

    private static boolean hasKeysColumn(MapShape shape) {
        return shape.keyKind().hasPrimitiveForm();
    }

    private static boolean primitiveValued(MapShape shape) {
        return shape.valueKind() != ValueKind.OBJECT;
    }

    /**
     * The words of a page for its shape: the keys, and for a map with int or long keys also the values.
     */
    private String shapeLabel(MapShape shape) {
        if ("map".equals(family) && shape.keyKind().hasPrimitiveForm()) {
            return shape.keyKind().label() + ", " + shape.valueKind().label();
        }
        return shape.keyKind().label();
    }

    private String kindInputData(MapShape shape) {
        String text = shape.keyKind().inputData();
        for (final Map<String, Object> kind : view.entries("keyKinds")) {
            if (shape.keyKind().name().equals(kind.get("id"))) {
                text = (String) kind.get(SchemaIds.INPUT_DATA_KEY);
            }
        }
        if (primitiveValued(shape) && text.contains(VALUES_SUFFIX)) {
            text = text.substring(0, text.indexOf(VALUES_SUFFIX));
        }
        return text;
    }

    private String modelLabel(String modelId) {
        return run.headerModel(modelId).label();
    }

    private static String slug(String id) {
        return id.toLowerCase(Locale.ROOT).replace('_', '-');
    }

    private static String capitalise(String text) {
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }

    private static String cellText(Object value) {
        final String text = String.valueOf(value);
        return text.isEmpty() ? DASH : text.replace("|", "/");
    }

    private static String keysOf(SpaceRow row) {
        return row.primitiveKeys() ? "primitive" : "boxed";
    }

    /**
     * The leading table cells of a table row, with the trailing bar: implementation, class and, on int/long pages,
     * keys.
     */
    private static String rowLabel(SpaceRow row, MapShape shape) {
        return "| " + row.implementation() + " | " + row.name() + " |"
                + (hasKeysColumn(shape) ? " " + keysOf(row) + " |" : "");
    }

    private static String tableHead(MapShape shape) {
        return "| implementation | class |" + (hasKeysColumn(shape) ? " keys |" : "");
    }

    private static String tableRule(MapShape shape) {
        return "|----------------|-------|" + (hasKeysColumn(shape) ? "------|" : "");
    }

    private static String entries(Object fillLevel) {
        final long count = (Long) fillLevel;
        return count == 1 ? "1 entry" : String.format(Locale.ROOT, "%,d entries", count);
    }

    private static String count(long value) {
        return value < 0 ? DASH : String.format(Locale.ROOT, "%,d", value);
    }

    private static String decimal(double value) {
        return String.format(Locale.ROOT, "%,.1f", value);
    }

    private Page newPage(String title, String question) {
        final Page page = new Page();
        page.line("# " + title);
        page.line("");
        page.line(view.provenance());
        page.line("");
        page.line("**" + question + "**");
        page.line("");
        page.line(navigation());
        page.line("");
        return page;
    }

    /**
     * The nav line: up to the folder README and the space README, and the sibling families.
     */
    private String navigation() {
        final List<String> others = new ArrayList<>();
        for (final String other : ScorecardMarkdown.FAMILIES) {
            if (!other.equals(family)) {
                others.add("[" + ScorecardMarkdown.plural(other) + "](../" + ScorecardMarkdown.plural(other) + "/"
                        + README + ")");
            }
        }
        return "Up: [" + plural + "](" + README + "), [space scorecard](../" + README + "). Other families: "
                + String.join(", ", others) + ". Data: [" + dataFile + "](../../"
                + ScorecardMarkdown.DATA_FROM_SCORECARD + dataFile + ").";
    }

    private void finish(String fileName, Page page, String title, String question) {
        pages.put(fileName, MarkdownProse.wrapPage(page.out.toString().stripTrailing() + "\n",
                MarkdownProse.PAGE_WIDTH));
        for (final ChartFile chart : page.charts) {
            charts.put(chart.fileName(), chart);
        }
        toc.add(new String[] {fileName, title, question});
    }

    /**
     * One chart: bars sorted by value; the file is named {@code <page>-<section>}.
     */
    private ChartFile chart(Page page, String name, String title, List<Bar> bars) {
        final List<Bar> sorted = new ArrayList<>(bars);
        sorted.sort(Comparator.comparingDouble(Bar::value));
        final Bar first = sorted.get(0);
        final Bar last = sorted.get(sorted.size() - 1);
        final String desc = title + ": " + sorted.size() + " rows, from " + Multiples.bytes(Math.round(first.value()))
                + " (" + first.label() + ") to " + Multiples.bytes(Math.round(last.value())) + " (" + last.label()
                + ")" + (bars.stream().anyMatch(bar -> bar.tick().isPresent()) ? "." + BarChart.TICK_ALTERNATIVE
                : "");
        final ChartFile file = BarChart.ranked(name, title, desc, Unit.BYTES, bars, List.of(),
                BarStyle.CURRENT);
        page.charts.add(file);
        return file;
    }

    /**
     * The bar with a tick at the compact figure of the cell, where the cell has one that applies to the number.
     */
    private static Bar ticked(Bar bar, SpaceCell cell, int which) {
        final SpaceSize compact = cell.byModel().get(COMPACT);
        if (compact == null || compact.number(which) < 0) {
            return bar;
        }
        return bar.withTick(compact.number(which));
    }

    private static String barLabel(SpaceRow row, MapShape shape) {
        if (hasKeysColumn(shape) && !isComputed(row) && !row.primitiveKeys()) {
            return row.name() + " (boxed)";
        }
        return row.name();
    }

    // ---- the shape pages ----

    private void shapePage(MapShape shape) {
        final String label = shapeLabel(shape);
        final String stem = shape.id();
        final List<SpaceRow> rows = rowsFor(shape);
        final boolean totalFirst = hasKeysColumn(shape);
        final String question = shapeQuestion(shape);
        final Page page = newPage(capitalise(plural) + ": " + label, question);
        page.line("Input data: " + kindInputData(shape) + ". " + valueInputData(shape) + "How to read the tables and "
                + "charts is explained once in the [space scorecard](../" + README + "#how-to-read-it). The tick on a "
                + "bar is the figure under compact object headers; its exact bytes are in the run file linked as "
                + "Data above.");
        page.line("");
        if (hasKeysColumn(shape)) {
            page.line(boxingParagraph(shape));
            page.line("");
        }
        measureSection(page, shape, rows, totalFirst ? TOTAL : STRUCTURE, true);
        measureSection(page, shape, rows, totalFirst ? STRUCTURE : TOTAL, false);
        growthSection(page, shape, rows);
        jdkNotes(page, NOTES_HEADING, rows, shape.id(), false);
        absenceSection(page, shape);
        finish(stem + ".md", page, label, question);
    }

    private static String valueInputData(MapShape shape) {
        return primitiveValued(shape) ? "Values: " + shape.valueKind().inputData() + ". " : "";
    }

    private String boxingParagraph(MapShape shape) {
        final String boxed = "INT".equals(shape.keyKind().name()) ? "Integer" : "Long";
        final String values = primitiveValued(shape)
                ? ShapeSentences.genericAlternative(shape, genericKeys(shape))
                : "Keys are the only thing that differs between them: every map row holds the same Integer values.";
        return "Rows with **boxed** keys are the generic structures, which store references: they hold distinct "
                + boxed + " objects and are the boxing baseline. Rows with **primitive** keys are the specialised "
                + "structures. " + values + " The primary measure is therefore **total bytes**, because the boxed key "
                + "objects are the cost this page exists to show; structure bytes follow.";
    }

    /**
     * The rows of the page that box their keys, named as the alternative one would use otherwise.
     */
    private List<String> genericKeys(MapShape shape) {
        final List<String> keys = new ArrayList<>();
        for (final SpaceRow row : rowsFor(shape)) {
            if (!row.computed() && !row.primitiveKeys()) {
                keys.add(row.implementation() + " " + row.name());
            }
        }
        return keys;
    }

    private String shapeQuestion(MapShape shape) {
        final String one = family;
        if (shape.keyKind() == KeyKind.OBJECT) {
            return "Which " + one + " costs least for object keys, at each size?";
        }
        if (shape.keyKind() == KeyKind.ENUM) {
            return "Which " + one + " costs least for enum keys?";
        }
        return "Which " + one + " costs least for " + shapeLabel(shape) + ", boxed or primitive, at each size?";
    }

    /**
     * One sentence per row of the family that has no counterpart for the key kind of the page.
     */
    private void absenceSection(Page page, MapShape shape) {
        final List<String> sentences = new ArrayList<>();
        for (final SpaceRow row : familyRows()) {
            ShapeSentences.absence(row.implementation() + " " + row.name(), row.noCounterpart(), shape.keyKind())
                    .ifPresent(sentences::add);
        }
        if (sentences.isEmpty()) {
            return;
        }
        page.line("## Rows that are absent");
        page.line("");
        for (final String sentence : sentences) {
            page.line(sentence);
            page.line("");
        }
    }

    /**
     * The notes of the rows about the JDK 25 figures, one list item each; nothing if no row has one.
     */
    private void jdkNotes(Page page, String heading, List<SpaceRow> rows, String shapeId, boolean cleared) {
        final List<String> sentences = new ArrayList<>();
        for (final SpaceRow row : rows) {
            sentences.addAll(notes.sentences(row, shapeId, cleared));
        }
        if (sentences.isEmpty()) {
            return;
        }
        page.line(heading);
        page.line("");
        for (final String sentence : sentences) {
            page.line("- " + sentence);
        }
        page.line("");
    }

    private void measureSection(Page page, MapShape shape, List<SpaceRow> rows, int which, boolean primary) {
        final String measure = which == TOTAL ? "Total bytes" : "Structure bytes";
        final String section = which == TOTAL ? "total" : "structure";
        page.line("## " + measure);
        page.line("");
        page.line(which == TOTAL
                ? "Keys and values included. A chart per " + SIZE_CLASSES_LINK + " with a tick at the compact figure, "
                        + "then the exact numbers under the default header."
                : "The container without the key and value objects. A chart per " + SIZE_CLASSES_LINK
                        + " with a tick at the compact figure, then the exact numbers under the default header.");
        page.line("");
        classCharts(page, section, shape, rows, CURRENT, which, measure, !primary);
        classTable(page, shape, rows, CURRENT, which);
    }

    private void classCharts(Page page, String section, MapShape shape, List<SpaceRow> rows, String modelId,
            int which, String measure, boolean skipEmpty) {
        final String stem = shape.id();
        for (final Map<String, Object> sizeClass : view.entries("sizeClasses")) {
            final String classId = (String) sizeClass.get("id");
            if (!classIds.contains(classId) || skipEmpty && "EMPTY".equals(classId)) {
                continue;
            }
            final List<Bar> bars = new ArrayList<>();
            for (final SpaceRow row : rows) {
                final Optional<SpaceCell> cell = row.cell(stem, classId);
                if (cell.isPresent() && !(which == TOTAL && isComputed(row))
                        && cell.get().size(modelId).number(which) >= 0) {
                    bars.add(ticked(new Bar(barLabel(row, shape), Implementation.ofLabel(row.implementation()),
                            cell.get().size(modelId).number(which)), cell.get(), which));
                }
            }
            if (!bars.isEmpty()) {
                final String title = measure + " at " + classId + " (" + entries(sizeClass.get("fillLevel")) + "), "
                        + shapeLabel(shape) + ", " + modelLabel(modelId);
                page.line(chart(page, stem + "-" + section + "-" + classId.toLowerCase(Locale.ROOT), title, bars)
                        .markdown());
                page.line("");
            }
        }
    }

    private void classTable(Page page, MapShape shape, List<SpaceRow> rows, String modelId, int which) {
        final StringBuilder head = new StringBuilder(tableHead(shape));
        final StringBuilder rule = new StringBuilder(tableRule(shape));
        for (final String classId : classIds) {
            head.append(' ').append(classId).append(" |");
            rule.append("------:|");
        }
        page.line(head.toString());
        page.line(rule.toString());
        for (final SpaceRow row : rows) {
            if (which == TOTAL && isComputed(row)) {
                continue;
            }
            final StringBuilder text = new StringBuilder(rowLabel(row, shape));
            for (final String classId : classIds) {
                final Optional<SpaceCell> cell = row.cell(shape.id(), classId);
                text.append(' ').append(cell.isEmpty() ? DASH : sizeText(cell.get(), modelId, which)).append(" |");
            }
            page.line(text.toString());
        }
        page.line("");
    }

    /**
     * The number of the cell under the model, or a dash where the cell was not measured under that model.
     */
    private static String sizeText(SpaceCell cell, String modelId, int which) {
        final SpaceSize size = cell.byModel().get(modelId);
        return size == null ? DASH : count(size.number(which));
    }

    private void growthSection(Page page, MapShape shape, List<SpaceRow> rows) {
        page.line("## Growth with entries and ratio to the floor");
        page.line("");
        page.line("Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default "
                + "header.");
        page.line("");
        page.line(tableHead(shape) + " Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | "
                + "Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | "
                + "x floor at SMALL |");
        page.line(tableRule(shape) + "--------------:|----------------:|------------------------------:|"
                + "------------------:|-------------:|----------------:|---------------:|----------------:|"
                + "-----------------:|");
        for (final SpaceRow row : rows) {
            page.line(rowLabel(row, shape) + " " + shapeCells(row, rows, shape) + " |");
        }
        page.line("");
    }

    private String shapeCells(SpaceRow row, List<SpaceRow> rows, MapShape shape) {
        final List<String> cells = new ArrayList<>();
        final String shapeId = shape.id();
        final LeastSquares structure = queries.fit(row, shapeId, CURRENT, STRUCTURE);
        cells.add(decimal(structure.intercept()));
        cells.add(decimal(structure.slope()));
        cells.add(isComputed(row) ? DASH : decimal(queries.fit(row, shapeId, CURRENT, TOTAL).slope()));
        cells.add(objectsPerEntry(row, shapeId));
        cells.add(slotsAt(row, shapeId, "ONE"));
        cells.add(slotsPerEntry(row, shapeId));
        for (final String classId : RATIO_CLASSES) {
            cells.add(floorRatio(row, rows, shapeId, classId));
        }
        return String.join(" | ", cells);
    }

    private String largestClass(SpaceRow row, String shapeId) {
        String largest = null;
        for (final Map<String, Object> sizeClass : view.entries("sizeClasses")) {
            final String id = (String) sizeClass.get("id");
            if ((Long) sizeClass.get("fillLevel") > 0 && row.cell(shapeId, id).isPresent()) {
                largest = id;
            }
        }
        return largest;
    }

    private String objectsPerEntry(SpaceRow row, String shapeId) {
        final String largest = largestClass(row, shapeId);
        final Optional<SpaceCell> empty = row.cell(shapeId, "EMPTY");
        if (largest == null || empty.isEmpty()) {
            return DASH;
        }
        final long objects = row.cell(shapeId, largest).orElseThrow().size(CURRENT).number(OBJECTS)
                - empty.get().size(CURRENT).number(OBJECTS);
        return decimal((double) objects / queries.fill(largest));
    }

    private static String slotsAt(SpaceRow row, String shapeId, String classId) {
        final Optional<SpaceCell> cell = row.cell(shapeId, classId);
        if (cell.isEmpty() || cell.get().slots() < 0) {
            return DASH;
        }
        return count(cell.get().slots());
    }

    private String slotsPerEntry(SpaceRow row, String shapeId) {
        final String largest = largestClass(row, shapeId);
        if (largest == null) {
            return DASH;
        }
        final long slots = row.cell(shapeId, largest).orElseThrow().slots();
        if (slots < 0) {
            return DASH;
        }
        return decimal((double) slots / queries.fill(largest)) + " (" + largest + ")";
    }

    private String floorRatio(SpaceRow row, List<SpaceRow> rows, String shapeId, String classId) {
        if (isComputed(row)) {
            return DASH;
        }
        final Optional<SpaceRow> floorRow = floorRow(rows, row.primitiveKeys());
        final Optional<SpaceCell> cell = row.cell(shapeId, classId);
        final Optional<SpaceCell> floorCell = floorRow.flatMap(floor -> floor.cell(shapeId, classId));
        if (cell.isEmpty() || floorCell.isEmpty()) {
            return DASH;
        }
        final double ratio = (double) cell.get().size(CURRENT).structureBytes()
                / floorCell.get().size(CURRENT).structureBytes();
        return NumberForms.ratio(ratio);
    }

    /**
     * The holder-reference floor of the row's keying: the primitive floor for a specialised row.
     */
    private Optional<SpaceRow> floorRow(List<SpaceRow> rows, boolean primitive) {
        final String wanted = FloorRowNames.floorName(family, false, primitive);
        return rows.stream().filter(row -> wanted.equals(row.name())).findFirst();
    }

    // ---- what clear() leaves behind ----

    /**
     * One cleared page: the file name, the words that follow the page title and the question for the key kinds the
     * page is about, and the shapes of its sections.
     */
    private void clearedPage(String fileName, String titleSuffix, List<MapShape> shapes) {
        final boolean primitiveValues = !titleSuffix.isEmpty();
        final String question = "How much does a " + family + " keep after clear(), for "
                + (primitiveValues ? titleSuffix.substring(2) : "each key kind") + "?";
        final Page page = newPage(capitalise(plural) + ": what clear() leaves behind" + titleSuffix, question);
        page.line("Structure bytes of the container after it was filled to the named class and cleared, default "
                + "header, with a tick at the figure under compact object headers. A table that is kept shows up "
                + "here; read it against the same implementation at EMPTY on "
                + "the key-kind pages. A - means the row stops below that class. A fixed number of inserts followed "
                + "by clear() is no size class, so this is measured from named classes: **cleared from MEDIUM (256)**, "
                + "**cleared from LARGE (65,536)** and **cleared from HUGE (1,048,576)**.");
        if (hasShrinkOnClearRows(shapes)) {
            page.line("");
            page.line("A row named (shrink-on-clear) is built with the default policy and its shrink-on-clear field "
                    + "set: its table goes back to the initial table length at the clear, so it is read against the "
                    + "same implementation without the field, which keeps the table of the size class it was cleared "
                    + "from.");
        }
        page.line("");
        boolean any = false;
        for (final MapShape shape : shapes) {
            final List<SpaceRow> cleared = clearedRows(shape);
            if (cleared.isEmpty()) {
                continue;
            }
            any = true;
            clearedSection(page, shape, cleared);
        }
        if (any) {
            finish(fileName, page, "what clear() leaves behind" + titleSuffix, question);
        }
    }

    private void clearedSection(Page page, MapShape shape, List<SpaceRow> cleared) {
        page.line("## " + capitalise(clearedLabel(shape)));
        page.line("");
        for (final Map<String, Object> origin : view.entries("clearedFrom")) {
            final String originId = (String) origin.get("id");
            final List<Bar> bars = new ArrayList<>();
            for (final SpaceRow row : cleared) {
                final Optional<SpaceCell> cell = row.clearedCell(originId, shape.id());
                if (cell.isPresent()) {
                    bars.add(ticked(new Bar(barLabel(row, shape), Implementation.ofLabel(row.implementation()),
                            cell.get().size(CURRENT).structureBytes()), cell.get(), STRUCTURE));
                }
            }
            if (!bars.isEmpty()) {
                final String title = "Retained after clear() from " + originId + " ("
                        + entries(origin.get("fillLevel")) + "), " + clearedLabel(shape) + ", "
                        + modelLabel(CURRENT);
                page.line(chart(page, clearedChartName(shape, originId), title, bars).markdown());
                page.line("");
            }
        }
        clearedTable(page, shape, cleared);
        jdkNotes(page, "Notes on the JDK 25 figures of " + clearedLabel(shape) + ":", cleared, shape.id(), true);
    }

    /**
     * The words of a cleared section: the key kind of an object-valued shape, the whole shape otherwise.
     */
    private String clearedLabel(MapShape shape) {
        return primitiveValued(shape) ? shapeLabel(shape) : shape.keyKind().label();
    }

    private static String clearedChartName(MapShape shape, String originId) {
        final String stem = primitiveValued(shape) ? shape.id() : slug(shape.keyKind().name());
        return "cleared-" + stem + "-" + slug(originId);
    }

    /**
     * Returns whether a row of this family that can be cleared is built with the shrink-on-clear policy field.
     */
    private boolean hasShrinkOnClearRows(List<MapShape> shapes) {
        for (final MapShape shape : shapes) {
            for (final SpaceRow row : clearedRows(shape)) {
                if (row.name().endsWith("(shrink-on-clear)")) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * The shapes of the family in page order that a cleared page is about.
     */
    private List<MapShape> clearedShapes(Predicate<MapShape> selected) {
        return pageShapes().stream().filter(selected).toList();
    }

    private List<SpaceRow> clearedRows(MapShape shape) {
        final List<SpaceRow> cleared = new ArrayList<>();
        for (final SpaceRow row : rowsFor(shape)) {
            if (!isComputed(row) && hasClearedCell(row, shape)) {
                cleared.add(row);
            }
        }
        return cleared;
    }

    private boolean hasClearedCell(SpaceRow row, MapShape shape) {
        for (final Map<String, Object> origin : view.entries("clearedFrom")) {
            if (row.clearedCell((String) origin.get("id"), shape.id()).isPresent()) {
                return true;
            }
        }
        return false;
    }

    private void clearedTable(Page page, MapShape shape, List<SpaceRow> cleared) {
        final List<Map<String, Object>> origins = view.entries("clearedFrom");
        final StringBuilder head = new StringBuilder(tableHead(shape));
        final StringBuilder rule = new StringBuilder(tableRule(shape));
        for (final Map<String, Object> origin : origins) {
            head.append(' ').append(origin.get("label")).append(" |");
            rule.append("------:|");
        }
        page.line(head.toString());
        page.line(rule.toString());
        for (final SpaceRow row : cleared) {
            final StringBuilder text = new StringBuilder(rowLabel(row, shape));
            for (final Map<String, Object> origin : origins) {
                final Optional<SpaceCell> cell = row.clearedCell((String) origin.get("id"), shape.id());
                text.append(' ').append(cell.isEmpty() ? DASH : count(cell.get().size(CURRENT).structureBytes()))
                        .append(" |");
            }
            page.line(text.toString());
        }
        page.line("");
    }

    // ---- the map built for many small tables ----

    /**
     * One line of the small-policy page: a measured or computed row.
     */
    private record SmallPolicyLine(String implementation, String name, SpaceRow row) {

        /**
         * The structure bytes of the line under the model at the size class; -1 if the row has no such cell.
         */
        long structure(String modelId, String classId) {
            return row.cell(OBJECT_KEYS, classId).map(cell -> cell.size(modelId).structureBytes()).orElse(-1L);
        }
    }

    private boolean hasRow(String implementation, String name) {
        return run.row(implementation, name).isPresent();
    }

    private void smallPolicyPage() {
        if (!"map".equals(family) || !hasRow("j4work", VIEWLESS)) {
            return;
        }
        final String question = "What does a map built for many small tables cost at EMPTY, ONE, TINY and SMALL, and "
                + "what does dropping the cached views save?";
        final Page page = newPage(capitalise(plural) + ": built for many small tables", question);
        page.line("The `SMALL` policy gives the first table two slots instead of sixteen. This page measures what that "
                + "buys for object keys, next to what dropping the three cached view references of the map "
                + "(`keySet`, `values`, `entrySet`) saves: `ViewlessConcurrentHashMap` builds its views on every call "
                + "and has no field for them, and the rule that decides whether it is worth having is written below. "
                + "The measure is **structure bytes**, because the copy-on-write floor is defined only for "
                + "structure. The map rows are measured; the floor rows are computed.");
        page.line("");
        page.line("Reading the charts: each is one " + SIZE_CLASSES_LINK + ", one header model; the first section is "
                + "the running JDK 21 layout and the second is the same rows measured on JDK 25 with compact object "
                + "headers (`-XX:+UseCompactObjectHeaders`); the charts of the first carry a tick at the figure of "
                + "the second.");
        page.line("");
        final List<SmallPolicyLine> lines = smallPolicyLines();
        for (final String modelId : List.of(CURRENT, COMPACT)) {
            page.line("## Structure bytes, " + modelLabel(modelId));
            page.line("");
            smallPolicyCharts(page, lines, modelId);
            smallPolicyTable(page, lines, modelId);
        }
        smallPolicyDecision(page);
        smallPolicySets(page);
        finish("small-policy.md", page, "built for many small tables", question);
    }

    private List<SmallPolicyLine> smallPolicyLines() {
        final List<SmallPolicyLine> lines = new ArrayList<>();
        for (final String name : List.of("ObjectObjectConcurrentHashMap", "ObjectObjectConcurrentHashMap(SMALL)",
                VIEWLESS,
                VIEWLESS + "(SMALL)")) {
            lines.add(new SmallPolicyLine("j4work", name, rowOf("j4work", name)));
        }
        for (final boolean holderObject : List.of(false, true)) {
            final String name = FloorRowNames.floorName("map", holderObject, false);
            lines.add(new SmallPolicyLine("floor", name, rowOf("floor", name)));
        }
        return lines;
    }

    /**
     * The row of the implementation and class name; the page cannot be drawn without it.
     */
    private SpaceRow rowOf(String implementation, String name) {
        return run.row(implementation, name).orElseThrow(() -> new IllegalStateException(
                "the small-policy page needs the row " + implementation + " " + name
                        + ", which the run file does not hold"));
    }

    private void smallPolicyCharts(Page page, List<SmallPolicyLine> lines, String modelId) {
        for (final Map<String, Object> sizeClass : view.entries("sizeClasses")) {
            final String classId = (String) sizeClass.get("id");
            if (!SMALL_POLICY_CLASSES.contains(classId)) {
                continue;
            }
            final List<Bar> bars = new ArrayList<>();
            for (final SmallPolicyLine line : lines) {
                final Bar bar = new Bar(line.name(), Implementation.ofLabel(line.implementation()),
                        line.structure(modelId, classId));
                final long compact = line.structure(COMPACT, classId);
                bars.add(CURRENT.equals(modelId) && compact >= 0 ? bar.withTick(compact) : bar);
            }
            final String title = "Structure bytes at " + classId + " (" + entries(sizeClass.get("fillLevel"))
                    + "), object keys, " + modelLabel(modelId);
            page.line(chart(page, "small-policy-" + slug(modelId) + "-" + classId.toLowerCase(Locale.ROOT), title,
                    bars).markdown());
            page.line("");
        }
    }

    private void smallPolicyTable(Page page, List<SmallPolicyLine> lines, String modelId) {
        final StringBuilder head = new StringBuilder("| implementation | class |");
        final StringBuilder rule = new StringBuilder("|----------------|-------|");
        for (final String classId : SMALL_POLICY_CLASSES) {
            head.append(' ').append(classId).append(" |");
            rule.append("------:|");
        }
        page.line(head.toString());
        page.line(rule.toString());
        for (final SmallPolicyLine line : lines) {
            final StringBuilder text = new StringBuilder("| " + line.implementation() + " | " + line.name() + " |");
            for (final String classId : SMALL_POLICY_CLASSES) {
                text.append(' ').append(count(line.structure(modelId, classId))).append(" |");
            }
            page.line(text.toString());
        }
        page.line("");
    }

    /**
     * The structure bytes of the named j4work row at the size class, under the header model.
     */
    private long structureOf(String name, String classId, String modelId) {
        return rowOf("j4work", name).cell(OBJECT_KEYS, classId).orElseThrow().size(modelId).structureBytes();
    }

    /**
     * The decision of the rule under the header model, from the measured rows.
     */
    private ViewlessDecision decisionUnder(String modelId) {
        return new ViewlessDecision(structureOf("ObjectObjectConcurrentHashMap", "EMPTY", modelId),
                structureOf(VIEWLESS, "EMPTY", modelId), structureOf("ObjectObjectConcurrentHashMap(SMALL)", "ONE",
                        modelId));
    }

    private void smallPolicyDecision(Page page) {
        final ViewlessDecision current = decisionUnder(CURRENT);
        final ViewlessDecision compact = decisionUnder(COMPACT);
        page.line("## Dropping the three cached views");
        page.line("");
        page.line("The map object carries three transient references to its cached views, one 4-byte field each. They "
                + "are null until a view method is first called, so a map that never asks for a view pays them and "
                + "gets nothing. `ViewlessConcurrentHashMap` has no such fields. The table gives the instance size "
                + "of the two map objects, measured, and what the saving is of the structure of the map built "
                + "with the `SMALL` policy and holding one entry.");
        page.line("");
        page.line("| measure | default header | compact headers (JDK 25) |");
        page.line("|---------|---------------:|-------------------------:|");
        page.line("| instance of ObjectObjectConcurrentHashMap (B) | " + current.instanceBefore() + " | "
                + compact.instanceBefore() + " |");
        page.line("| instance of " + VIEWLESS + " (B) | " + current.instanceAfter() + " | "
                + compact.instanceAfter() + " |");
        page.line("| bytes saved per map (B) | " + current.saved() + " | " + compact.saved() + " |");
        page.line("| ObjectObjectConcurrentHashMap(SMALL) holding one entry, structure bytes (B) | "
                + current.smallPolicyStructureAtOne() + " | " + compact.smallPolicyStructureAtOne() + " |");
        page.line("| saving as a share of that structure | " + percent(current.share()) + " | "
                + percent(compact.share()) + " |");
        page.line("");
        page.line("**The decision rule.** The viewless map is built only if, under the default header (12 bytes), it "
                + "saves at least one 8-byte alignment word at EMPTY (the instance is strictly smaller after "
                + "alignment) **and** the saving is at least 10% of the structure bytes of the SMALL-policy map "
                + "holding one entry. The rule first named the total bytes, keys and values included; it was "
                + "re-ruled on the structure bytes, which are what the map owns and what the copy-on-write floor is "
                + "defined in.");
        page.line("");
        page.line("**Verdict.** The instance " + (current.savesAWord()
                ? "shrinks by " + Multiples.bytes(current.saved()) + ", at least one alignment word"
                : "does not shrink by an alignment word (" + Multiples.bytes(current.saved()) + ")")
                + ", and the saving is " + percent(current.share()) + " of the structure of the SMALL-policy map at "
                + "ONE (" + Multiples.bytes(current.smallPolicyStructureAtOne()) + "), "
                + (current.savesEnough() ? "at least" : "below") + " the 10% the rule asks. The rule is "
                + (current.met() ? "**met**. The class is built, and the viewless rows above are the real class."
                : "**not met**."));
        page.line("");
    }

    private void smallPolicySets(Page page) {
        page.line("## The set, for comparison");
        page.line("");
        page.line("The set has no cached view fields: it is what a layer without them costs. It is a different family "
                + "from the maps above and is shown as numbers only, never on a chart with them. Structure bytes, "
                + "object keys.");
        page.line("");
        page.line("| implementation | class | header | EMPTY | ONE | TINY | SMALL |");
        page.line("|----------------|-------|--------|------:|------:|------:|------:|");
        for (final String name : List.of("ObjectConcurrentHashSet", "ObjectConcurrentHashSet(SMALL)")) {
            final SpaceRow row = rowOf("j4work", name);
            for (final String modelId : List.of(CURRENT, COMPACT)) {
                final StringBuilder text = new StringBuilder("| j4work | " + name + " | " + modelId.toLowerCase(
                        Locale.ROOT) + " |");
                for (final String classId : SMALL_POLICY_CLASSES) {
                    final SpaceCell cell = row.cell(OBJECT_KEYS, classId).orElseThrow();
                    text.append(' ').append(count(cell.size(modelId).structureBytes())).append(" |");
                }
                page.line(text.toString());
            }
        }
        page.line("");
    }

    private static String percent(double share) {
        return String.format(Locale.ROOT, "%.1f%%", share * 100);
    }

    // ---- instance sizes ----

    private void objectsPage() {
        final Map<String, Map<String, Long>> mine = new LinkedHashMap<>();
        for (final Map.Entry<String, Map<String, Long>> entry : run.instanceSizes().entrySet()) {
            if (belongsToPage(entry.getKey())) {
                mine.put(entry.getKey(), entry.getValue());
            }
        }
        if (mine.isEmpty()) {
            return;
        }
        final String question = "How many bytes is each object a " + family + " allocates?";
        final Page page = newPage(capitalise(plural) + ": instance sizes", question);
        page.line("Bytes of one instance, from JOL's layout of the class (alignment padding included): under the "
                + "default header on JDK 21, and measured on JDK 25 with compact object headers "
                + "(`-XX:+UseCompactObjectHeaders`), which is the tick on each bar. "
                + "Classes that serve both maps and sets, such as the shared table core, are listed on both "
                + "families' pages.");
        page.line("");
        final List<Bar> bars = new ArrayList<>();
        for (final Map.Entry<String, Map<String, Long>> entry : mine.entrySet()) {
            final String label = entry.getKey()
                    .replaceFirst("^(org\\.j4work\\.collections\\.|java\\.util\\.)", "");
            final Bar bar = new Bar(label, AuditedClasses.implementationOf(entry.getKey()),
                    entry.getValue().get(CURRENT));
            bars.add(entry.getValue().containsKey(COMPACT) ? bar.withTick(entry.getValue().get(COMPACT)) : bar);
        }
        if (bars.size() > 1) {
            final List<Bar> sorted = new ArrayList<>(bars);
            sorted.sort(Comparator.comparingDouble(Bar::value));
            final String title = "Instance size of one object, default header, " + bars.size() + " classes";
            final String desc = title + ": from " + Multiples.bytes(Math.round(sorted.get(0).value())) + " ("
                    + sorted.get(0).label() + ") to "
                    + Multiples.bytes(Math.round(sorted.get(sorted.size() - 1).value())) + " ("
                    + sorted.get(sorted.size() - 1).label() + ")." + BarChart.TICK_ALTERNATIVE;
            final ChartFile file = BarChart.ranked("objects-instance-sizes", title, desc, Unit.BYTES, bars,
                    List.of(), BarStyle.CURRENT);
            page.charts.add(file);
            page.line(file.markdown());
            page.line("");
        }
        page.line("| implementation | class | Default header | Compact headers (JDK 25) |");
        page.line("|----------------|-------|---------------:|-------------------------:|");
        for (final Map.Entry<String, Map<String, Long>> entry : mine.entrySet()) {
            final Map<String, Long> bytes = entry.getValue();
            page.line("| " + AuditedClasses.implementationOf(entry.getKey()).label() + " | `" + entry.getKey() + "` | "
                    + bytes.get(CURRENT) + " | " + (bytes.containsKey(COMPACT) ? bytes.get(COMPACT) : DASH) + " |");
        }
        page.line("");
        finish("objects.md", page, "instance sizes", question);
    }

    /**
     * Whether an audited class is listed on this family's page. A class is of the family its name says: a name with
     * {@code ArrayList} is a list, one with {@code Set} (the key-set views included) a set, one with {@code Map} a map.
     * A class whose name says none of those is of the family of its skip list package, where it is in one (the
     * cursors). Every other such class (the shared table core, the counter cell, the traverser and the shared bin
     * classes) serves both maps and sets and is listed on both pages, never on the list page.
     */
    private boolean belongsToPage(String className) {
        final String name = className.substring(className.lastIndexOf('.') + 1);
        final String classFamily;
        if (name.contains("ArrayList")) {
            classFamily = "list";
        } else if (name.contains("Set")) {
            classFamily = "set";
        } else if (name.contains("Map")) {
            classFamily = "map";
        } else if (className.startsWith(SKIP_LIST_SET_PACKAGE)) {
            classFamily = "set";
        } else if (className.startsWith(SKIP_LIST_MAP_PACKAGE)) {
            classFamily = "map";
        } else {
            return !"list".equals(family);
        }
        return classFamily.equals(family);
    }

    // ---- hand-stated facts ----

    private void factsPage() {
        final String question = "What does a lookup touch in each " + family + ", and what decides its bytes at ONE?";
        final Page page = newPage(capitalise(plural) + ": hand-stated facts per row", question);
        page.line("Not measured. **Lookup objects** is the number of objects a successful lookup touches, container "
                + "and key included (dimension A5). **Minimum** names the constant or parameter that decides the bytes "
                + "at ONE (dimension A9); the number itself is in the ONE column of the key-kind pages. The "
                + "semantic facts about the JDK rows are in [scorecard facts](../../scorecard-facts.md).");
        page.line("");
        page.line("| implementation | class | Lookup objects | Minimum (A9) | Note |");
        page.line("|----------------|-------|----------------|--------------|------|");
        for (final SpaceRow row : familyRows()) {
            page.line("| " + row.implementation() + " | " + row.name() + " | " + cellText(row.lookupObjects())
                    + " | " + cellText(row.minCapacity()) + " | " + cellText(row.note()) + " |");
        }
        page.line("");
        finish("facts.md", page, "hand-stated facts per row", question);
    }

    // ---- the folder README ----

    /**
     * The map pages by key kind and value kind, each linked; a dash where the combination has no page.
     */
    private void mapTable(Page page) {
        page.line("## The map pages by key kind and value kind");
        page.line("");
        final StringBuilder head = new StringBuilder("| keys |");
        final StringBuilder rule = new StringBuilder("|------|");
        for (final ValueKind valueKind : ValueKind.values()) {
            head.append(' ').append(valueKind.label()).append(" |");
            rule.append("------|");
        }
        page.line(head.toString());
        page.line(rule.toString());
        for (final KeyKind keyKind : PAGE_KEY_KINDS) {
            final StringBuilder text = new StringBuilder("| " + keyKind.label() + " |");
            for (final ValueKind valueKind : ValueKind.values()) {
                text.append(' ').append(mapTableCell(keyKind, valueKind)).append(" |");
            }
            page.line(text.toString());
        }
        page.line("");
    }

    private String mapTableCell(KeyKind keyKind, ValueKind valueKind) {
        if (!MapShape.isAllowed(keyKind, valueKind)) {
            return DASH;
        }
        final String file = new MapShape(keyKind, valueKind).id() + ".md";
        return pages.containsKey(file) ? "[" + file.replace(".md", "") + "](" + file + ")" : DASH;
    }

    private void readmePage() {
        final String question = "Which " + family + " is cheapest in memory, and what decides it?";
        final Page page = new Page();
        page.line("# Space scorecard: " + plural);
        page.line("");
        page.line(view.provenance());
        page.line("");
        page.line("**" + question + "** One page per comparison, each with one question.");
        page.line("");
        page.line(navigation().replace("Up: [" + plural + "](" + README + "), ", "Up: "));
        page.line("");
        page.line("## The pages");
        page.line("");
        for (final String[] entry : toc) {
            page.line("- [" + entry[1] + "](" + entry[0] + "): " + entry[2]);
        }
        page.line("");
        if ("map".equals(family)) {
            mapTable(page);
        }
        if (!"list".equals(family)) {
            page.line("Int and long keys are compared as primitives against boxing: the specialised structures take "
                    + "the key as a primitive, the generic structures box it, and both are rows of the same page. "
                    + "The boxing baseline is a row, not a group.");
        } else {
            page.line("A list stores references, and no specialised primitive list is measured, so there is no int or "
                    + "long page: reference keys cost the same as on the object keys page.");
        }
        page.line("");
        page.line("## What this means for the code");
        page.line("");
        page.line("- A new container is added as a row, its metadata in `org.j4work.collections.measurement.format` "
                + "and its factories in `org.j4work.collections.benchmarks.subject`, and regenerated here in the "
                + "same commit.");
        pages.put(README, MarkdownProse.wrapPage(page.out.toString(), MarkdownProse.PAGE_WIDTH));
    }
}
