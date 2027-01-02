package org.j4work.collections.reports.results;

import org.j4work.collections.measurement.format.Multiples;
import org.j4work.collections.measurement.format.NumberForms;
import org.j4work.collections.measurement.format.PageForm;
import org.j4work.collections.measurement.format.RecordedPages;
import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.Unit;
import org.j4work.collections.reports.chart.Bar;
import org.j4work.collections.reports.chart.BarChart;
import org.j4work.collections.reports.chart.ChartFile;
import org.j4work.collections.reports.chart.Group;
import org.j4work.collections.reports.chart.ReferenceLine;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Draws the charts of a benchmark results page from its transcription. A ratio table gives one chart per thread count
 * and ratio column, bars by operation with a reference line at 1.0 and, where the table has a gate column, the gate
 * limit as a dashed line. A nanosecond table gives one chart per thread count with the arms as bars grouped by
 * operation. A bytes-per-entry table gives one chart per entry count and header model; a per-round table one grouped
 * chart; a summary of pairs and a list of medians one ranked chart each; an allocation table one ranked chart with a
 * bar per operation in bytes per operation; an allocation-arms table one such chart per thread count. A cell that is
 * {@code -} is left out.
 */
public final class ResultCharts {

    /**
     * The charts drawn for one table of the page, in the order they are referenced.
     */
    public record TableCharts(int tableIndex, List<ChartFile> charts) {
    }

    private static final Pattern NUMBER = Pattern.compile("^-?\\d+(\\.\\d+)?");
    private static final Pattern BELOW_SMALLEST = Pattern.compile("^< 0\\.01×?$");
    /**
     * Where the bar of a ratio too small to be written as a number is drawn: at the smallest ratio that is written.
     */
    private static final double SMALLEST_RATIO = 0.01;
    private static final String FACTOR_SIGN = "×";
    private static final Pattern WIDE_THREADS = Pattern.compile("^(\\d+) threads?$");
    private static final Pattern LIMIT = Pattern.compile("(?:<=|>|over)\\s*(\\d+(?:\\.\\d+)?)");
    private static final Set<String> KEY_HEADERS = Set.of("operation", "cell", "threshold", "arm", "round", "pair");
    private static final String RATIO = "ratio";
    private static final String NS = "ns";
    private static final Map<String, Implementation> ARMS = Map.ofEntries(
            Map.entry("jdk", Implementation.JDK), Map.entry("jdklong", Implementation.JDK),
            Map.entry("j4work", Implementation.J4WORK), Map.entry("pretask", Implementation.J4WORK),
            Map.entry("templated", Implementation.J4WORK), Map.entry("generic", Implementation.J4WORK),
            Map.entry("primitive", Implementation.J4WORK), Map.entry("primitivelong", Implementation.J4WORK),
            Map.entry("j4worklong", Implementation.J4WORK), Map.entry("jctoolslong", Implementation.JCTOOLS),
            Map.entry("eclipse", Implementation.ECLIPSE),
            Map.entry("keyset", Implementation.J4WORK), Map.entry("set", Implementation.J4WORK),
            Map.entry("stored", Implementation.J4WORK), Map.entry("adapter", Implementation.J4WORK),
            Map.entry("operation", Implementation.J4WORK), Map.entry("view", Implementation.J4WORK),
            Map.entry("base", Implementation.J4WORK), Map.entry("class", Implementation.J4WORK),
            Map.entry("interface", Implementation.J4WORK), Map.entry("iterator", Implementation.J4WORK),
            Map.entry("foreach", Implementation.J4WORK), Map.entry("stream", Implementation.J4WORK),
            Map.entry("parallelstream", Implementation.J4WORK), Map.entry("spliterator", Implementation.J4WORK),
            Map.entry("directspliterator", Implementation.J4WORK), Map.entry("streamforeach", Implementation.J4WORK),
            Map.entry("objectcollector", Implementation.J4WORK), Map.entry("primitivecollector", Implementation.J4WORK),
            Map.entry("putloop", Implementation.J4WORK), Map.entry("jdktoconcurrentmap", Implementation.JDK),
            Map.entry("jdkboxed", Implementation.JDK),
            Map.entry("adapterdirect", Implementation.J4WORK),
            Map.entry("eclipsesynchronized", Implementation.ECLIPSE),
            Map.entry("fastutiladapter", Implementation.J4WORK),
            Map.entry("fastutiladapterdirect", Implementation.J4WORK),
            Map.entry("fastutilsortedadapter", Implementation.J4WORK),
            Map.entry("fastutilsynchronized", Implementation.FASTUTIL),
            Map.entry("extracted", Implementation.EXTRACTED), Map.entry("fastutil", Implementation.FASTUTIL),
            Map.entry("jctools", Implementation.JCTOOLS), Map.entry("hashmap", Implementation.JDK));

    private final String stem;
    private final PageForm form;
    private final ResultTable table;
    private final List<ChartFile> charts = new ArrayList<>();

    private ResultCharts(String stem, PageForm form, ResultTable table) {
        this.stem = stem;
        this.form = form;
        this.table = table;
    }

    /**
     * The charts of every charted table of the page whose file name stem is {@code pageStem}, in the form {@code form}
     * of the page.
     */
    public static List<TableCharts> render(String pageStem, PageForm form, List<ResultTable> tables) {
        final List<TableCharts> result = new ArrayList<>();
        for (final ResultTable table : tables) {
            final ResultCharts drawing = new ResultCharts(pageStem, form, table);
            drawing.draw();
            if (!drawing.charts.isEmpty()) {
                result.add(new TableCharts(table.index(), List.copyOf(drawing.charts)));
            }
        }
        return result;
    }

    /**
     * The implementation an arm name stands for ({@code jdk}, {@code pretask#2}, {@code primitiveLong}).
     */
    public static Implementation implementationOfArm(String arm) {
        final String key = arm.replace("`", "").replaceAll("\\(.*\\)", "").replaceAll("#\\d+", "").strip()
                .toLowerCase(Locale.ROOT);
        final Implementation implementation = ARMS.get(key);
        if (implementation == null) {
            throw new IllegalArgumentException("no implementation is known for the arm " + arm);
        }
        return implementation;
    }

    private void draw() {
        switch (table.kind()) {
            case RATIO -> measured(Unit.RATIO);
            case NS -> measured(Unit.NANOSECONDS);
            case "bytes" -> bytes();
            case "rounds" -> rounds();
            case "summary" -> summary();
            case "arm-ns" -> armNanoseconds();
            case "allocation" -> allocation();
            case AllocationArmsCharts.KIND -> charts.addAll(AllocationArmsCharts.draw(stem, form, table));
            case ComparisonCharts.KIND -> charts.addAll(ComparisonCharts.draw(stem, form, table));
            default -> {
                // a table of no measurement: nothing to chart
            }
        }
    }

    // ---- ratio and nanosecond tables -------------------------------------------------------------------------

    private void measured(Unit unit) {
        final List<String> headers = table.columns();
        final int threads = indexOfHeader("threads");
        final List<Integer> wide = wideColumns();
        final int keyEnd = threads >= 0 ? threads : leadingKeyColumns();
        final int firstValue = threads >= 0 ? threads + 1 : keyEnd;
        final List<Integer> values = new ArrayList<>();
        int gateColumn = -1;
        for (int column = firstValue; column < headers.size(); column++) {
            if (isDroppedSpread(column)) {
                continue;
            }
            if (isNumeric(column)) {
                values.add(column);
            } else {
                gateColumn = column;
            }
        }
        if (!wide.isEmpty()) {
            for (final int column : wide) {
                final int count = Integer.parseInt(wideMatcher(column).group(1));
                ratioChart(unit, column, -1, count, -1, keyEnd);
            }
            return;
        }
        for (final int count : threadCounts(threads)) {
            if (unit == Unit.NANOSECONDS) {
                groupedChart(values, threads, count, keyEnd);
            } else {
                for (final int column : values) {
                    ratioChart(unit, column, gateColumn, count, threads, keyEnd);
                }
            }
        }
    }

    private void ratioChart(Unit unit, int column, int gateColumn, int count, int threads, int keyEnd) {
        final String name = ratioName(column);
        final List<Bar> bars = new ArrayList<>();
        final Set<Double> limits = new LinkedHashSet<>();
        if (gateColumn >= 0 && isGatedColumn(column, gateColumn)) {
            final Matcher stated = LIMIT.matcher(table.columns().get(gateColumn));
            if (stated.find()) {
                limits.add(Double.parseDouble(stated.group(1)));
            }
        }
        for (final List<String> row : table.rows()) {
            if (threads >= 0 && Integer.parseInt(row.get(threads)) != count) {
                continue;
            }
            final OptionalDouble value = number(row.get(column));
            if (value.isPresent()) {
                bars.add(ratioBar(keyLabel(row, keyEnd), implementationOfArm(numerator(name)), row.get(column)));
            }
            if (gateColumn >= 0 && isGatedColumn(column, gateColumn)) {
                final Matcher limit = LIMIT.matcher(row.get(gateColumn));
                if (limit.find()) {
                    limits.add(Double.parseDouble(limit.group(1)));
                }
            }
        }
        if (bars.isEmpty()) {
            return;
        }
        final String title = name + " by operation" + threadSuffix(count);
        final List<ReferenceLine> lines = new ArrayList<>();
        lines.add(new ReferenceLine(1.0, "1.0", false));
        if (limits.size() == 1) {
            final double limit = limits.iterator().next();
            lines.add(new ReferenceLine(limit, "gate " + gateLabel(limit), true));
        }
        add(slug(name) + (count > 0 ? "-" + count + "t" : ""), title, unit, bars, lines);
    }

    private void groupedChart(List<Integer> values, int threads, int count, int keyEnd) {
        final List<Group> groups = new ArrayList<>();
        for (final List<String> row : table.rows()) {
            if (threads >= 0 && Integer.parseInt(row.get(threads)) != count) {
                continue;
            }
            final List<Bar> bars = new ArrayList<>();
            for (final int column : values) {
                final OptionalDouble value = number(row.get(column));
                if (value.isPresent()) {
                    final String arm = table.columns().get(column).replace("`", "");
                    bars.add(new Bar(arm, implementationOfArm(arm), value.getAsDouble()));
                }
            }
            if (!bars.isEmpty()) {
                groups.add(new Group(keyLabel(row, keyEnd), bars));
            }
        }
        if (groups.isEmpty()) {
            return;
        }
        final String title = "Nanoseconds per operation by arm" + threadSuffix(count);
        final String name = "ns" + (count > 0 ? "-" + count + "t" : "");
        final String desc = title + ": " + groups.size() + " operations with one bar per arm, "
                + describeRange(groups.stream().flatMap(group -> group.bars().stream()).toList(),
                        form(Unit.NANOSECONDS));
        charts.add(BarChart.grouped(chartName(name), title, desc, form(Unit.NANOSECONDS), groups, List.of()));
    }

    // ---- the other kinds -------------------------------------------------------------------------------------

    private void bytes() {
        final List<String> headers = table.columns();
        final int entriesColumn = indexOfHeader("entries");
        final Set<String> entries = new LinkedHashSet<>();
        for (final List<String> row : table.rows()) {
            entries.add(row.get(entriesColumn));
        }
        for (final String count : entries) {
            for (int column = entriesColumn + 1; column < headers.size(); column++) {
                final List<Bar> bars = new ArrayList<>();
                for (final List<String> row : table.rows()) {
                    if (row.get(entriesColumn).equals(count) && number(row.get(column)).isPresent()) {
                        bars.add(new Bar(row.get(0), implementationOfArm(row.get(0)),
                                number(row.get(column)).getAsDouble()));
                    }
                }
                if (!bars.isEmpty()) {
                    final String title = "Structure bytes per entry at " + String.format(Locale.ROOT, "%,d",
                            Long.parseLong(count)) + " entries, " + headers.get(column);
                    add(count + "-" + slug(headers.get(column)), title, Unit.BYTES_PER_ENTRY, bars, List.of());
                }
            }
        }
    }

    private void rounds() {
        final List<Group> groups = new ArrayList<>();
        for (final List<String> row : table.rows()) {
            if (row.get(0).contains("spread")) {
                continue;
            }
            final List<Bar> bars = new ArrayList<>();
            for (int column = 1; column < row.size(); column++) {
                final OptionalDouble value = number(row.get(column));
                if (value.isPresent()) {
                    final String header = table.columns().get(column).replace("`", "");
                    bars.add(ratioBar(header, implementationOfArm(numerator(normalise(header))), row.get(column)));
                }
            }
            final String label = row.get(0).matches("\\d+")
                    ? table.columns().get(0).toLowerCase(Locale.ROOT) + " " + row.get(0) : row.get(0);
            groups.add(new Group(label, bars));
        }
        final String title = plainTitle() + ": ratio per round";
        final String desc = title + ", " + groups.size() + " groups with one bar per pair, "
                + describeRange(groups.stream().flatMap(group -> group.bars().stream()).toList(), form(Unit.RATIO));
        charts.add(BarChart.grouped(chartName("rounds"), title, desc, form(Unit.RATIO), groups,
                List.of(new ReferenceLine(1.0, "1.0", false))));
    }

    private void summary() {
        final List<Bar> bars = new ArrayList<>();
        for (final List<String> row : table.rows()) {
            bars.add(ratioBar(row.get(0).replace("`", ""), implementationOfArm(numerator(normalise(row.get(0)))),
                    row.get(1)));
        }
        add("pairs", plainTitle() + ": median ratio by pair", Unit.RATIO, bars,
                List.of(new ReferenceLine(1.0, "1.0", false)));
    }

    private void armNanoseconds() {
        final List<Bar> bars = new ArrayList<>();
        final int value = table.columns().size() - 1;
        for (final List<String> row : table.rows()) {
            bars.add(new Bar(row.get(0), implementationOfArm(row.get(0)), number(row.get(value)).orElseThrow()));
        }
        add("arms", plainTitle() + ": median ns per operation by arm", Unit.NANOSECONDS, bars, List.of());
    }

    /**
     * One ranked chart of the bytes allocated per operation: one bar per row, the operation in the first column and the
     * value in the last.
     */
    private void allocation() {
        final List<Bar> bars = new ArrayList<>();
        final int value = table.columns().size() - 1;
        for (final List<String> row : table.rows()) {
            bars.add(new Bar(row.get(0), Implementation.J4WORK, number(row.get(value)).orElseThrow()));
        }
        add("allocation", "Bytes allocated per operation, generic map writes, 1 thread", Unit.BYTES_PER_OPERATION,
                bars, List.of());
    }

    // ---- helpers ---------------------------------------------------------------------------------------------

    private void add(String series, String title, Unit unit, List<Bar> bars, List<ReferenceLine> lines) {
        final Unit form = form(unit);
        final String desc = title + ": " + bars.size() + " bars, " + describeRange(bars, form);
        charts.add(BarChart.ranked(chartName(series), title, desc, form, bars, lines));
    }

    /**
     * The unit in the form of this page: the recorded form for a recorded page.
     */
    private Unit form(Unit unit) {
        return form.unitOf(unit);
    }

    private String gateLabel(double limit) {
        return form.isRecorded() ? Multiples.significant(limit) : NumberForms.ratio(limit);
    }

    private String plainTitle() {
        return table.title().replace("`", "");
    }

    private String chartName(String series) {
        return stem + "-t" + table.index() + "-" + series;
    }

    static String describeRange(List<Bar> bars, Unit unit) {
        final Bar low = bars.stream().min(java.util.Comparator.comparingDouble(Bar::value)).orElseThrow();
        final Bar high = bars.stream().max(java.util.Comparator.comparingDouble(Bar::value)).orElseThrow();
        return "from " + low.valueLabel(unit) + " (" + low.label() + ") to " + high.valueLabel(unit) + " ("
                + high.label() + ")";
    }

    static String threadSuffix(int count) {
        if (count <= 0) {
            return "";
        }
        return ", " + count + (count == 1 ? " thread" : " threads");
    }

    private int indexOfHeader(String name) {
        for (int column = 0; column < table.columns().size(); column++) {
            if (table.columns().get(column).equalsIgnoreCase(name)) {
                return column;
            }
        }
        return -1;
    }

    private List<Integer> wideColumns() {
        final List<Integer> columns = new ArrayList<>();
        for (int column = 0; column < table.columns().size(); column++) {
            if (WIDE_THREADS.matcher(table.columns().get(column)).matches()) {
                columns.add(column);
            }
        }
        return columns;
    }

    private Matcher wideMatcher(int column) {
        final Matcher matcher = WIDE_THREADS.matcher(table.columns().get(column));
        matcher.matches();
        return matcher;
    }

    private int leadingKeyColumns() {
        int count = 0;
        while (count < table.columns().size()
                && KEY_HEADERS.contains(table.columns().get(count).toLowerCase(Locale.ROOT))) {
            count++;
        }
        return count;
    }

    private List<Integer> threadCounts(int threads) {
        final Set<Integer> counts = new LinkedHashSet<>();
        if (threads < 0) {
            counts.add(-1);
        } else {
            for (final List<String> row : table.rows()) {
                counts.add(Integer.parseInt(row.get(threads)));
            }
        }
        return List.copyOf(counts);
    }

    /**
     * The Min and Max columns that sit beside a Median column are its spread, not series of their own.
     */
    private boolean isDroppedSpread(int column) {
        final String header = table.columns().get(column).toLowerCase(Locale.ROOT);
        return (header.equals("min") || header.equals("max")) && indexOfHeader("median") >= 0;
    }

    private boolean isNumeric(int column) {
        for (final List<String> row : table.rows()) {
            if (number(row.get(column)).isPresent()) {
                return true;
            }
        }
        return false;
    }

    /**
     * A gate column limits the ratio column it names ("gate on a/b"), or the first ratio column.
     */
    private boolean isGatedColumn(int valueColumn, int gateColumn) {
        final String gate = normalise(table.columns().get(gateColumn));
        final int on = gate.indexOf("gate on ");
        if (on < 0) {
            return valueColumn == firstValueColumn();
        }
        return normalise(table.columns().get(valueColumn)).startsWith(gate.substring(on + "gate on ".length()));
    }

    private int firstValueColumn() {
        final int threads = indexOfHeader("threads");
        for (int column = threads >= 0 ? threads + 1 : leadingKeyColumns(); column < table.columns().size();
                column++) {
            if (isNumeric(column) && !isDroppedSpread(column)) {
                return column;
            }
        }
        return -1;
    }

    /**
     * The ratio a value column shows: its own header if that names two arms, else the table's arms and the header.
     */
    private String ratioName(int column) {
        final String header = normalise(table.columns().get(column));
        if (header.contains(" / ")) {
            return header;
        }
        final String arms = table.arms() == null ? "" : table.arms();
        if (arms.isEmpty()) {
            return header;
        }
        final boolean plain = header.equalsIgnoreCase("median") || WIDE_THREADS.matcher(header).matches();
        return plain ? arms : arms + " (" + header + ")";
    }

    /**
     * Header text without code marks, the range note after a colon, and with "a/b" spaced as "a / b".
     */
    private static String normalise(String header) {
        String text = header.replace("`", "").replace("**", "");
        final int colon = text.indexOf(':');
        if (colon >= 0) {
            text = text.substring(0, colon);
        }
        if (text.startsWith("A/A ")) {
            text = text.substring("A/A ".length()).strip() + " (A/A)";
        }
        return text.replaceAll("\\s*/\\s*", " / ").replace("(A / A)", "(A/A)").strip();
    }

    private static String numerator(String ratio) {
        final String first = ratio.split(" / ")[0];
        return first.replaceAll("^gate on ", "").strip();
    }

    static String keyLabel(List<String> row, int keyEnd) {
        final List<String> parts = new ArrayList<>();
        for (int column = 0; column < keyEnd; column++) {
            parts.add(row.get(column).replace("`", ""));
        }
        if (keyEnd == 2 && parts.get(1).matches("\\d+|max")) {
            return parts.get(0) + ", threshold " + parts.get(1);
        }
        return String.join(", ", parts);
    }

    /**
     * The number a table cell holds; a cell {@code < 0.01} (a ratio too small to be written as a number) holds the
     * smallest ratio that is written, and a cell of anything else holds none.
     */
    static OptionalDouble number(String cell) {
        if (BELOW_SMALLEST.matcher(plain(cell)).matches()) {
            return OptionalDouble.of(SMALLEST_RATIO);
        }
        final Matcher matcher = NUMBER.matcher(plain(cell));
        return matcher.find() ? OptionalDouble.of(Double.parseDouble(matcher.group())) : OptionalDouble.empty();
    }

    private static String plain(String cell) {
        return cell.replace("**", "").replace("`", "").strip();
    }

    /**
     * The bar of a ratio cell that holds a number (see {@link #number(String)}): a cell {@code < 0.01} is drawn at
     * 0.01 and labelled with its own text and the factor sign.
     */
    static Bar ratioBar(String label, Implementation implementation, String cell) {
        final double value = number(cell).orElseThrow();
        final String text = plain(cell);
        if (BELOW_SMALLEST.matcher(text).matches()) {
            return new Bar(label, implementation, value,
                    Optional.of(text.endsWith(FACTOR_SIGN) ? text : text + FACTOR_SIGN));
        }
        return new Bar(label, implementation, value);
    }

    static String slug(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    /**
     * The charts of every table of a page of the public tree, whose form is the one {@link RecordedPages} gives.
     */
    public static Map<Integer, List<ChartFile>> byTable(String pageStem, List<ResultTable> tables) {
        return byTable(pageStem, RecordedPages.formOf(pageStem), tables);
    }

    /**
     * The charts of every table, keyed by table index, for the tests and the writer.
     */
    public static Map<Integer, List<ChartFile>> byTable(String pageStem, PageForm form, List<ResultTable> tables) {
        final Map<Integer, List<ChartFile>> result = new LinkedHashMap<>();
        for (final TableCharts charts : render(pageStem, form, tables)) {
            result.put(charts.tableIndex(), charts.charts());
        }
        return result;
    }
}
