package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.LoadRule;
import org.j4work.collections.measurement.format.TailDetailKeys;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.reports.chart.Bar;
import org.j4work.collections.reports.chart.BarChart;
import org.j4work.collections.reports.chart.BarStyle;
import org.j4work.collections.reports.chart.ChartFile;
import org.j4work.collections.reports.chart.LineChart;
import org.j4work.collections.reports.chart.RadarChart;
import org.j4work.collections.measurement.format.Unit;
import org.j4work.collections.measurement.format.RowMetadata;
import org.j4work.collections.measurement.format.RowMetadataCatalog;
import org.j4work.collections.measurement.format.IterationFacts;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.measurement.format.TimeRowSet;
import org.j4work.collections.measurement.format.TimedOperation;
import org.j4work.collections.reports.MarkdownProse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Renders the time scorecard, the folder {@code docs/measurements/scorecard/time}, from the merged time document and
 * the space run: a README with what applies to every page, and per family a folder with one page per question and key
 * kind: scaling charts of the lookups, of the updates and of the structure operations, the thread scaling, the tail
 * latency and the radar charts. Maps and sets are never compared on one page. Every number comes from the two
 * documents; the same documents always render to the same text (no clock, no host name). A document marked invented
 * (the test fixture) is never written to docs: {@link #run} refuses it. Usage: {@code timescorecard render <time.json>
 * <space.json> <scorecard pages directory> <time data directory> <time-data-file-name> <space-data-file-name> [<public
 * root directory>]}; it replaces the folder of the previous run. Every link to a page or data file of the public tree
 * is computed from the page to the real target, the link to the time data file from the page to its data directory; the
 * public root is the repository root of the public tree ({@code docs} and {@code data} below it), and defaults
 * to the root above the pages directory ({@code docs/measurements/scorecard}).
 */
public final class TimeScorecardMarkdown {

    /**
     * The folder of the pages, under {@code docs/measurements/scorecard}.
     */
    public static final String TIME = "time";

    private static final String FIGURES = "figures";
    private static final String SCORECARD_PAGES = "docs/measurements/scorecard";
    private static final String SCORECARD_DATA = "data/scorecard";
    private static final List<String> FAMILIES = List.of("map", "set");
    private static final List<SizeClass> SIZES = List.of(SizeClass.ONE, SizeClass.TINY, SizeClass.SMALL,
            SizeClass.MEDIUM, SizeClass.LARGE, SizeClass.HUGE);
    private static final List<SizeClass> RADAR_SIZES = List.of(SizeClass.MEDIUM, SizeClass.LARGE, SizeClass.HUGE);
    private static final List<TimedOperation> PER_ENTRY = List.of(TimedOperation.GROW_FROM_EMPTY,
            TimedOperation.ITERATE_KEYS, TimedOperation.SNAPSHOT_ITERATE);
    private static final int THREADS = 4;

    /**
     * Everything rendered from one run.
     *
     * @param pages  the pages by path under the time folder, for example {@code maps/lookup-object-keys.md}
     * @param charts the charts by path under the time folder, for example
     *               {@code maps/figures/lookup-object-keys-get-hit.svg}
     */
    public record Site(Map<String, String> pages, Map<String, ChartFile> charts) {
    }

    private final TimeView time;
    private final RadarData radar;
    private final String timeFile;
    private final String spaceFile;
    private final Path timeFolder;
    private final Path publicRoot;
    private final Path timeData;
    private final String spaceDirectory;
    private final Map<String, String> pages = new TreeMap<>();
    private final Map<String, ChartFile> charts = new TreeMap<>();

    private TimeScorecardMarkdown(TimeView time, Object spaceDocument, String timeFile, String spaceFile,
            Path timeFolder, Path publicRoot, Path timeData, String spaceDirectory) {
        this.time = time;
        this.spaceDirectory = spaceDirectory;
        this.timeFolder = timeFolder;
        this.publicRoot = publicRoot;
        this.timeData = timeData;
        this.radar = new RadarData(time, spaceDocument);
        this.timeFile = timeFile;
        this.spaceFile = spaceFile;
    }

    /**
     * The pages and charts for the documents, laid out as in the public tree
     * ({@code docs/measurements/scorecard/time}).
     */
    public static Site render(Object timeDocument, Object spaceDocument, String timeFile, String spaceFile) {
        final Path root = Path.of("");
        return render(timeDocument, spaceDocument, timeFile, spaceFile, root.resolve(SCORECARD_PAGES).resolve(TIME),
                root, root.resolve(SCORECARD_DATA));
    }

    /**
     * The pages and charts for the documents, for pages that are written to {@code timeFolder} while the pages and
     * space data file they link to live under {@code publicRoot} (the public tree: {@code docs} and
     * {@code data}) and the time data file is in {@code timeData}: every such link is the
     * relative path from the page to its target. Both paths are only used to compute links; they need not exist.
     */
    public static Site render(Object timeDocument, Object spaceDocument, String timeFile, String spaceFile,
            Path timeFolder, Path publicRoot, Path timeData) {
        return render(timeDocument, spaceDocument, timeFile, spaceFile, timeFolder, publicRoot, timeData,
                SCORECARD_DATA);
    }

    /**
     * As above, for a space run that is not in the default directory of the space run
     * ({@code data/scorecard}): {@code spaceDirectory} is the directory that holds the space run, relative to
     * {@code publicRoot} and written with {@code /}, and the link to the space run on the README page is built from it.
     */
    public static Site render(Object timeDocument, Object spaceDocument, String timeFile, String spaceFile,
            Path timeFolder, Path publicRoot, Path timeData, String spaceDirectory) {
        final TimeScorecardMarkdown renderer = new TimeScorecardMarkdown(new TimeView(timeDocument), spaceDocument,
                timeFile, spaceFile, timeFolder, publicRoot, timeData, spaceDirectory);
        renderer.renderAll();
        return new Site(renderer.pages, renderer.charts);
    }

    /**
     * The command {@code render} of the {@code timescorecard} tool.
     */
    public static void run(String[] args) throws IOException {
        if (args.length < 6 || args.length > 8) {
            throw new IllegalArgumentException("usage: TimeScorecardTool render <time.json> <space.json> "
                    + "<scorecard pages directory> <time data directory> <time-data-file-name> "
                    + "<space-data-file-name> [<public root directory> [<directory of the space run, relative to the "
                    + "public root>]]");
        }
        final Object timeDocument = MiniJson.parse(LegacyNames.read(Path.of(args[0])));
        if (new TimeView(timeDocument).invented()) {
            throw new IllegalStateException(args[0] + " holds invented test data: no page is rendered from it");
        }
        final Object spaceDocument = MiniJson.parse(LegacyNames.read(Path.of(args[1])));
        final Path folder = Path.of(args[2]).toAbsolutePath().normalize().resolve(TIME);
        if (Files.exists(folder)) {
            try (Stream<Path> old = Files.walk(folder)) {
                for (final Path path : old.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
        final Path pages = Path.of(args[2]).toAbsolutePath().normalize();
        final Path root = args.length >= 7 ? Path.of(args[6]).toAbsolutePath().normalize()
                : pages.getParent().getParent().getParent();
        final String spaceDirectory = args.length == 8 ? args[7] : SCORECARD_DATA;
        final Site site = render(timeDocument, spaceDocument, args[4], args[5], folder, root,
                Path.of(args[3]).toAbsolutePath().normalize(), spaceDirectory);
        for (final Map.Entry<String, String> page : site.pages().entrySet()) {
            write(folder.resolve(page.getKey()), page.getValue());
        }
        for (final Map.Entry<String, ChartFile> chart : site.charts().entrySet()) {
            write(folder.resolve(chart.getKey()), chart.getValue().svg());
        }
    }

    private static void write(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    // ---- the whole site ----

    private void renderAll() {
        final List<String> linked = new ArrayList<>();
        for (final String family : FAMILIES) {
            final List<String> folderPages = new ArrayList<>();
            for (final MapShape shape : TimePageShapes.shapes(family)) {
                if (rowsOf(family, shape).isEmpty()) {
                    continue;
                }
                scalingPage(family, shape, "lookup", "Lookups", TimedOperation.Group.LOOKUP, folderPages);
                scalingPage(family, shape, "update", "Updates", TimedOperation.Group.UPDATE, folderPages);
                scalingPage(family, shape, "structure", "Size, emptiness and iteration",
                        TimedOperation.Group.STRUCTURE, folderPages);
                threadsPage(family, shape, folderPages);
                tailPage(family, shape, folderPages);
                radarPage(family, shape, folderPages);
            }
            if (!folderPages.isEmpty()) {
                familyReadme(family, folderPages);
                linked.add(family);
            }
        }
        pages.put("README.md", MarkdownProse.wrapPage(readme(linked), MarkdownProse.PAGE_WIDTH));
    }

    private List<RowMetadata> rowsOf(String family, MapShape shape) {
        final Set<String> present = new LinkedHashSet<>(time.pageRowKeys());
        return TimeRowSet.rows().stream().filter(row -> row.family().equals(family)
                && row.kinds().contains(shape.keyKind()) && present.contains(row.key())
                && time.hasShape(row.key(), shape)).toList();
    }

    private static String label(MapShape shape) {
        return TimePageShapes.label(shape);
    }

    private static String plural(String family) {
        return family + "s";
    }

    private static String slug(String text) {
        return text.replaceAll("([a-z0-9])([A-Z])", "$1-$2").replaceAll("[^A-Za-z0-9]+", "-")
                .replaceAll("(^-|-$)", "").toLowerCase(java.util.Locale.ROOT);
    }

    private void put(String family, String name, String text) {
        pages.put(plural(family) + "/" + name, MarkdownProse.wrapPage(text, MarkdownProse.PAGE_WIDTH));
    }

    /**
     * The link from a page in {@code pageFolder} (under the time folder) to a file under the public root.
     */
    private String publicLink(String pageFolder, String target) {
        return link(pageFolder, publicRoot.resolve(target));
    }

    /**
     * The link from a page in {@code pageFolder} (under the time folder) to the file {@code target}.
     */
    private String link(String pageFolder, Path target) {
        final Path from = pageFolder.isEmpty() ? timeFolder : timeFolder.resolve(pageFolder);
        return from.relativize(target).toString().replace('\\', '/');
    }

    private ChartFile chart(String family, ChartFile chart) {
        charts.put(plural(family) + "/" + FIGURES + "/" + chart.fileName(), chart);
        return chart;
    }

    // ---- cells ----

    private double value(RowMetadata row, MapShape shape, SizeClass size, TimedOperation operation, int threads) {
        final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, operation.method(), threads);
        if (cell.isEmpty() || !cell.get().measured()) {
            return Double.NaN;
        }
        return PER_ENTRY.contains(operation) ? cell.get().score() / size.fillLevel() : cell.get().score();
    }

    private String text(RowMetadata row, MapShape shape, SizeClass size, String operation, int threads,
            boolean perEntry) {
        final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, operation, threads);
        if (cell.isEmpty()) {
            return "-";
        }
        if (!cell.get().measured()) {
            return cell.get().status();
        }
        return Unit.NANOSECONDS.format(perEntry ? cell.get().score() / size.fillLevel() : cell.get().score());
    }

    private static boolean applies(TimedOperation operation, RowMetadata row) {
        return operation.appliesTo(row.family()) && (!operation.requiresSnapshot() || row.snapshotCapable());
    }

    private List<TimedOperation> operations(String family, TimedOperation.Group group) {
        final List<TimedOperation> operations = new ArrayList<>();
        for (final TimedOperation operation : TimedOperation.values()) {
            if (operation.group() == group && operation.appliesTo(family) && operation != TimedOperation.CHAIN_ONLY
                    && (operation.core(family) || operation == TimedOperation.CONTAINS_MISS)) {
                operations.add(operation);
            }
        }
        return operations;
    }

    private List<LineChart.Series> series(List<RowMetadata> rows, MapShape shape, TimedOperation operation) {
        final List<LineChart.Series> series = new ArrayList<>();
        final Map<Implementation, Integer> styles = new EnumMap<>(Implementation.class);
        for (final RowMetadata row : rows) {
            if (!applies(operation, row)) {
                continue;
            }
            final List<LineChart.Point> points = new ArrayList<>();
            boolean any = false;
            for (final SizeClass size : SIZES) {
                final double value = value(row, shape, size, operation, 1);
                any |= !Double.isNaN(value);
                points.add(new LineChart.Point(size.fillLevel(), value));
            }
            if (any) {
                series.add(new LineChart.Series(row.key(), row.implementation(),
                        styles.merge(row.implementation(), 1, Integer::sum) - 1,
                        IterationFacts.sorted(row) ? "sorted" : "unsorted", points));
            }
        }
        return series;
    }

    // ---- the scaling pages ----

    private void scalingPage(String family, MapShape shape, String stem, String title, TimedOperation.Group group,
            List<String> folderPages) {
        final List<RowMetadata> rows = rowsOf(family, shape);
        final List<TimedOperation> operations = operations(family, group);
        final String pageStem = stem + "-" + shape.id();
        final Page page = new Page(capitalise(plural(family)) + ": " + title.toLowerCase(java.util.Locale.ROOT) + ", "
                + label(shape));
        opening(page, family);
        TimePageShapes.introLines(rows, shape, group == TimedOperation.Group.UPDATE).forEach(page::line);
        page.line("How does the time of each operation scale with the number of entries, for " + label(shape)
                + "? One chart per operation, one line per structure. **Both axes are logarithmic** (this page's "
                + "scaling charts are one of the three places the [presentation rules](" + publicLink(plural(family),
                "docs/contributing/measurement-presentation.md")
                + ") allow a log axis), so a slope is a growth rate: flat is constant time, "
                + "a slope of one is linear. A gap in a line is a cell without a number, never interpolated. "
                + "Time is for one operation on a container of that many entries, one thread, with the dependent "
                + "chain of the [benchmark method](" + publicLink(plural(family),
                "docs/measurements/method.md") + "); building and walking cells are "
                + "per entry (the whole build or walk divided by the entries).");
        page.line("");
        boolean any = false;
        for (final TimedOperation operation : operations) {
            final List<LineChart.Series> lines = series(rows, shape, operation);
            if (lines.isEmpty()) {
                continue;
            }
            any = true;
            final String perEntry = PER_ENTRY.contains(operation) ? "ns per entry" : "ns per operation";
            final String name = pageStem + "-" + slug(operation.method());
            final String chartTitle = operation.method() + " time against size, " + family + "s with "
                    + label(shape) + ", " + perEntry + ", log-log axes";
            final ChartFile file = chart(family, LineChart.render(name, chartTitle,
                    "Scaling chart of " + operation.method() + ": time in nanoseconds against the number of entries "
                            + "on logarithmic axes, one line per " + family + " structure, " + label(shape) + ".",
                    Unit.NANOSECONDS, lines, floor(rows, shape), sizeLevels(), sizeNames()));
            page.line("### " + operation.method() + " (" + operation.dimension() + ")");
            page.line("");
            page.line(file.markdown());
            page.line("");
            table(page, rows, shape, operation);
            page.line("");
        }
        if (!any) {
            return;
        }
        gapNote(page, rows, shape, operations);
        TimePageShapes.absenceLines(shape, time::isOnPages).forEach(page::line);
        put(family, pageStem + ".md", page.text());
        folderPages.add(pageStem + ".md|" + title + ", " + label(shape));
    }

    private List<LineChart.Point> floor(List<RowMetadata> rows, MapShape shape) {
        for (final RowMetadata row : rows) {
            final List<LineChart.Point> points = new ArrayList<>();
            boolean any = false;
            for (final SizeClass size : SIZES) {
                final double value = value(row, shape, size, TimedOperation.CHAIN_ONLY, 1);
                any |= !Double.isNaN(value);
                points.add(new LineChart.Point(size.fillLevel(), value));
            }
            if (any) {
                return points;
            }
        }
        return List.of();
    }

    private static List<Integer> sizeLevels() {
        return SIZES.stream().map(SizeClass::fillLevel).toList();
    }

    private static List<String> sizeNames() {
        return SIZES.stream().map(SizeClass::name).toList();
    }

    private void table(Page page, List<RowMetadata> rows, MapShape shape, TimedOperation operation) {
        final StringBuilder head = new StringBuilder("| implementation | class |");
        final StringBuilder rule = new StringBuilder("|---|---|");
        for (final SizeClass size : SIZES) {
            head.append(' ').append(size.name()).append(" |");
            rule.append("--:|");
        }
        page.line(head.toString());
        page.line(rule.toString());
        for (final RowMetadata row : rows) {
            if (!applies(operation, row)) {
                continue;
            }
            final StringBuilder line = new StringBuilder("| " + row.implementation().label() + " | `" + row.name()
                    + "` |");
            for (final SizeClass size : SIZES) {
                line.append(' ').append(text(row, shape, size, operation.method(), 1, PER_ENTRY.contains(operation)))
                        .append(" |");
            }
            page.line(line.toString());
        }
    }

    private void gapNote(Page page, List<RowMetadata> rows, MapShape shape, List<TimedOperation> operations) {
        final List<String> notes = new ArrayList<>();
        for (final RowMetadata row : rows) {
            for (final TimedOperation operation : operations) {
                for (final SizeClass size : SIZES) {
                    final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, operation.method(), 1);
                    if (cell.isPresent() && !cell.get().measured()) {
                        notes.add("`" + row.key() + "` at " + size.name() + ", " + operation.method() + ": "
                                + cell.get().status() + (cell.get().reason().isEmpty() ? "" : " (" + cell.get().reason()
                                + ")"));
                    }
                }
            }
        }
        if (!notes.isEmpty()) {
            page.line("## Cells without a number");
            page.line("");
            notes.forEach(note -> page.line("- " + note));
            page.line("");
        }
    }

    // ---- threads ----

    private void threadsPage(String family, MapShape shape, List<String> folderPages) {
        final List<RowMetadata> rows = rowsOf(family, shape).stream().filter(RowMetadata::threadSafe).toList();
        if (rows.isEmpty()) {
            return;
        }
        final Page page = new Page(capitalise(plural(family)) + ": scaling from one to four threads, " + label(shape));
        opening(page, family);
        TimePageShapes.introLines(rows, shape, false).forEach(page::line);
        page.line("How much faster do four threads make a shared structure? **Speedup** is four times the one-thread "
                + "time divided by the four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 "
                + "is slower in total. Only structures that document themselves as thread-safe are run at four "
                + "threads. At ONE and TINY the four threads share one to four keys, a hot-key case.");
        page.line("");
        boolean any = false;
        for (final TimedOperation operation : TimedOperation.values()) {
            if (!operation.atFourThreads() || !operation.appliesTo(family)) {
                continue;
            }
            page.line("### " + operation.method());
            page.line("");
            final StringBuilder head = new StringBuilder("| implementation | class |");
            final StringBuilder rule = new StringBuilder("|---|---|");
            for (final SizeClass size : SIZES) {
                head.append(' ').append(size.name()).append(" |");
                rule.append("--:|");
            }
            page.line(head.toString());
            page.line(rule.toString());
            for (final RowMetadata row : rows) {
                if (!applies(operation, row)) {
                    continue;
                }
                final StringBuilder line = new StringBuilder("| " + row.implementation().label() + " | `" + row.name()
                        + "` |");
                for (final SizeClass size : SIZES) {
                    final double one = value(row, shape, size, operation, 1);
                    final double four = value(row, shape, size, operation, THREADS);
                    line.append(' ').append(Double.isNaN(one) || Double.isNaN(four) ? "-"
                            : Unit.RATIO.format(THREADS * one / four)).append(" |");
                    any |= !Double.isNaN(one) && !Double.isNaN(four);
                }
                page.line(line.toString());
            }
            page.line("");
        }
        if (any) {
            TimePageShapes.absenceLines(shape, time::isOnPages).forEach(page::line);
            put(family, "threads-" + shape.id() + ".md", page.text());
            folderPages.add("threads-" + shape.id() + ".md|Scaling from one to four threads, "
                    + label(shape));
        }
    }

    // ---- tail latency ----

    private void tailPage(String family, MapShape shape, List<String> folderPages) {
        final List<RowMetadata> rows = rowsOf(family, shape);
        final Page page = new Page(capitalise(plural(family)) + ": tail latency, " + label(shape));
        opening(page, family);
        TimePageShapes.introLines(rows, shape, false).forEach(page::line);
        page.line("How bad is the worst put while a container grows, and the slow tail of a lookup and of an insert "
                + "and remove? JMH's `SampleTime` mode times only a random subset of the invocations (a local run "
                + "kept about 10^5 samples of some 10^7 invocations), so it cannot see an event that happens once in "
                + "some 10^5 puts, such as a table resize. These cells come from a recorder that times **every** "
                + "operation of a run with `System.nanoTime()`, in a JVM of its own per cell, and reports per run the "
                + "percentiles, the slowest operation and its number: a resize is a maximum at a put number near "
                + "three quarters of a power of two. It is closed-loop (one operation at a time), so it reports the "
                + "**service time** of one operation, not the response time an open-loop client would see when a "
                + "stall delays the requests queued behind it. Collector pauses are part of a structure's tail and "
                + "are counted, not removed. Every figure in the tables below is the median over the recorded runs "
                + "of that statistic of each run (the median of the runs' p50, of their p99, of their p99.9 and of "
                + "their slowest operation), so the columns of a row are independent medians and none is read "
                + "from one run.");
        page.line("");
        boolean any = false;
        for (final SizeClass size : TailScenario.GROWTH.sizeClasses()) {
            final List<Bar> bars = new ArrayList<>();
            for (final RowMetadata row : rows) {
                final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, TailScenario.GROWTH.id(), 1);
                if (cell.isPresent() && cell.get().measured()) {
                    bars.add(new Bar(row.name(), row.implementation(), cell.get().score()));
                }
            }
            if (bars.isEmpty()) {
                continue;
            }
            any = true;
            final String name = "tail-" + shape.id() + "-growth-"
                    + size.name().toLowerCase(java.util.Locale.ROOT);
            final ChartFile file = chart(family, BarChart.ranked(name, "Slowest put while growing to " + size.name()
                    + " (" + Unit.COUNT.format(size.fillLevel()) + " entries), " + label(shape) + ", ns",
                    "Bar chart of the slowest put while a " + family + " grows from empty to " + size.name()
                            + ": the median over the recorded runs of each run's maximum.",
                    Unit.NANOSECONDS, bars, List.of(), BarStyle.CURRENT));
            page.line("### Growing to " + size.name());
            page.line("");
            page.line(file.markdown());
            page.line("");
            growthTable(page, rows, shape, size);
            page.line("");
        }
        steadyTables(page, rows, shape);
        new SnapshotTailTables(time).section(rows, shape).forEach(page::line);
        timerNote(page, rows, shape);
        if (any) {
            TimePageShapes.absenceLines(shape, time::isOnPages).forEach(page::line);
            put(family, "tail-" + shape.id() + ".md", page.text());
            folderPages.add("tail-" + shape.id() + ".md|Tail latency, " + label(shape));
        }
    }

    private void growthTable(Page page, List<RowMetadata> rows, MapShape shape, SizeClass size) {
        page.line("| implementation | class | p50 | p99 | p99.9 | p99.99 | slowest | at put number | collections |");
        page.line("|---|---|--:|--:|--:|--:|--:|--:|--:|");
        for (final RowMetadata row : rows) {
            final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, TailScenario.GROWTH.id(), 1);
            if (cell.isEmpty() || !cell.get().measured()) {
                continue;
            }
            final TimeView.Cell measured = cell.get();
            page.line("| " + row.implementation().label() + " | `" + row.name() + "` | "
                    + Unit.NANOSECONDS.format(measured.runMedian(TailDetailKeys.P50)) + " | "
                    + Unit.NANOSECONDS.format(measured.runMedian(TailDetailKeys.P99)) + " | "
                    + Unit.NANOSECONDS.format(measured.runMedian(TailDetailKeys.P999)) + " | "
                    + Unit.NANOSECONDS.format(measured.runMedian(TailDetailKeys.P9999)) + " | "
                    + Unit.NANOSECONDS.format(measured.score()) + " | "
                    + (long) measured.runMedian(TailDetailKeys.ARG_MAX) + " | "
                    + (long) measured.runMedian(TailDetailKeys.GC_COUNT) + " |");
        }
    }

    private void steadyTables(Page page, List<RowMetadata> rows, MapShape shape) {
        for (final TailScenario scenario : List.of(TailScenario.STEADY_LOOKUP, TailScenario.STEADY_CHURN)) {
            final List<String> lines = new ArrayList<>();
            for (final RowMetadata row : rows) {
                for (final SizeClass size : scenario.sizeClasses()) {
                    final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, scenario.id(), 1);
                    if (cell.isPresent() && cell.get().measured()) {
                        final TimeView.Cell measured = cell.get();
                        lines.add("| " + row.implementation().label() + " | `" + row.name() + "` | " + size.name()
                                + " | " + Unit.NANOSECONDS.format(measured.runMedian(TailDetailKeys.P50)) + " | "
                                + Unit.NANOSECONDS.format(measured.runMedian(TailDetailKeys.P99)) + " | "
                                + Unit.NANOSECONDS.format(measured.score()) + " | "
                                + Unit.NANOSECONDS.format(measured.runMedian(TailDetailKeys.MAX)) + " |");
                    }
                }
            }
            if (!lines.isEmpty()) {
                page.line("### " + (scenario == TailScenario.STEADY_LOOKUP ? "A lookup on a full container"
                        : "An insert and remove pair on a full container"));
                page.line("");
                page.line("| implementation | class | size | p50 | p99 | p99.9 | slowest |");
                page.line("|---|---|---|--:|--:|--:|--:|");
                lines.forEach(page::line);
                page.line("");
            }
        }
    }

    private void timerNote(Page page, List<RowMetadata> rows, MapShape shape) {
        for (final RowMetadata row : rows) {
            for (final SizeClass size : TailScenario.GROWTH.sizeClasses()) {
                final Optional<TimeView.Cell> cell = time.cell(row.key(), shape, size, TailScenario.GROWTH.id(), 1);
                if (cell.isPresent() && cell.get().measured()
                        && cell.get().detail().get(TailDetailKeys.TIMER_OVERHEAD_NS) instanceof Map<?, ?> overhead) {
                    page.line("The recorder's own timer, two clock reads around an empty section, cost "
                            + overhead.get(TailDetailKeys.OVERHEAD_P50_BEFORE) + " ns (median) and "
                            + overhead.get(TailDetailKeys.OVERHEAD_P99_BEFORE)
                            + " ns (99th percentile) before the first cell of this page and "
                            + overhead.get(TailDetailKeys.OVERHEAD_P50_AFTER) + " and "
                            + overhead.get(TailDetailKeys.OVERHEAD_P99_AFTER) + " ns after it. Nothing "
                            + "is subtracted from the numbers above.");
                    page.line("");
                    return;
                }
            }
        }
    }

    // ---- radar ----

    private void radarPage(String family, MapShape shape, List<String> folderPages) {
        RadarRowSets rowSet = null;
        for (final RadarRowSets candidate : RadarRowSets.all()) {
            if (candidate.family().equals(family) && candidate.shape().equals(shape)) {
                rowSet = candidate;
            }
        }
        if (rowSet == null) {
            return;
        }
        final Page page = new Page(capitalise(plural(family)) + ": radar charts, " + label(shape));
        opening(page, family);
        TimePageShapes.introLines(rowsOf(family, shape), shape, false).forEach(page::line);
        page.line("Where does each structure win? One radar chart per size class for " + rowSet.title()
                + ". Every axis is one measured cell (or a quoted fact) scaled against the **best structure on the "
                + "chart**: the outer edge is the best, and the **radius is logarithmic**, falling with how many times "
                + "worse a structure is, to the centre at a hundred times worse, the same on every axis (a value "
                + "beyond that sits at the centre with a ring round its marker). An axis that was not measured for a "
                + "structure is a gap: its outline is open there and the legend says which axes. The ordering of the "
                + "iteration-consistency rings (snapshot, then weakly consistent, then fail-fast) is a judgement made "
                + "for concurrent use, not a measurement.");
        page.line("");
        page.line("| axis | what it reads |");
        page.line("|---|---|");
        for (final RadarAxis axis : RadarAxis.values()) {
            page.line("| " + axis.label() + " | " + axis.reads() + " |");
        }
        page.line("");
        for (final SizeClass size : RADAR_SIZES) {
            final List<RadarChart.Entry> entries = radar.entries(rowSet, size);
            final List<RadarChart.Axis> axes = new ArrayList<>();
            for (final RadarAxis axis : RadarAxis.values()) {
                axes.add(new RadarChart.Axis(axis.label()));
            }
            final String name = "radar-" + shape.id() + "-" + size.name().toLowerCase(java.util.Locale.ROOT);
            final ChartFile file = chart(family, RadarChart.render(name, "Radar, " + rowSet.title() + " at "
                    + size.name() + " (" + Unit.COUNT.format(size.fillLevel())
                    + " entries), log radius, best on the outer edge",
                    "Radar chart of " + rowSet.title() + " at " + size.name() + " over seven dimensions; the radius "
                            + "is logarithmic and the best structure on each axis is on the outer edge.",
                    axes, RadarScale.rings(), entries,
                    List.of("rings: the best, 2x, 5x, 10x and 100x worse (log scale, the same on every axis)",
                            "iteration consistency: outer ring snapshot, middle weakly consistent, inner fail-fast")));
            page.line("### " + size.name());
            page.line("");
            page.line(file.markdown());
            page.line("");
            readingsTable(page, rowSet, size);
            page.line("");
        }
        TimePageShapes.absenceLines(shape, time::isOnPages).forEach(page::line);
        put(family, "radar-" + shape.id() + ".md", page.text());
        folderPages.add("radar-" + shape.id() + ".md|Radar charts, " + label(shape));
    }

    private void readingsTable(Page page, RadarRowSets rowSet, SizeClass size) {
        final StringBuilder head = new StringBuilder("| structure |");
        final StringBuilder rule = new StringBuilder("|---|");
        for (final RadarAxis axis : RadarAxis.values()) {
            head.append(' ').append(axis.label()).append(" |");
            rule.append("--:|");
        }
        page.line(head.toString());
        page.line(rule.toString());
        for (final String key : radar.pageRowKeys(rowSet)) {
            final RowMetadata row = RowMetadataCatalog.byKey(key);
            final StringBuilder line = new StringBuilder("| " + key + " |");
            for (final RadarAxis axis : RadarAxis.values()) {
                final RadarData.Reading reading = radar.reading(axis, row, rowSet.shape(), size);
                line.append(' ').append(reading.measured() ? format(axis, reading.value()) : "gap: " + reading.gap())
                        .append(" |");
            }
            page.line(line.toString());
        }
    }

    private static String format(RadarAxis axis, double value) {
        return switch (axis) {
            case LOOKUP, UPDATE, TAIL -> Unit.NANOSECONDS.format(value);
            case BYTES -> Unit.BYTES_PER_ENTRY.format(value);
            case RETENTION -> Unit.RATIO.format(value);
            case THREADS -> Unit.RATIO.format(value);
            case ITERATION -> value == 1.0 ? "snapshot" : value > 0.5 ? "weakly consistent" : "fail-fast";
        };
    }

    // ---- READMEs ----

    /**
     * The first paragraph of a page, and the line that leads up to the families and the data.
     */
    private void opening(Page page, String family) {
        page.line(TimeProvenance.sentence(time, spaceFile));
        page.line("");
        page.line(navigation(family));
        page.line("");
    }

    /**
     * The nav line of a page of a family folder: up to the folder README and the time README, the other families that
     * have pages, and the time data file.
     */
    private String navigation(String family) {
        final List<String> others = new ArrayList<>();
        for (final String other : FAMILIES) {
            if (!other.equals(family) && hasPages(other)) {
                others.add("[" + plural(other) + "](../" + plural(other) + "/README.md)");
            }
        }
        final String data = "Data: [" + timeFile + "](" + link(plural(family), timeData.resolve(timeFile)) + ").";
        final String families = others.isEmpty() ? "" : " Other families: " + String.join(", ", others) + ".";
        return "Up: [" + plural(family) + "](README.md), [time scorecard](../README.md)." + families + " " + data;
    }

    private boolean hasPages(String family) {
        return TimePageShapes.shapes(family).stream().anyMatch(shape -> !rowsOf(family, shape).isEmpty());
    }

    private static String capitalise(String text) {
        return text.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + text.substring(1);
    }

    private void familyReadme(String family, List<String> folderPages) {
        final Page page = new Page(capitalise(plural(family)) + ": time scorecard");
        page.line(TimeProvenance.sentence(time, spaceFile));
        page.line("");
        page.line(navigation(family).replace("Up: [" + plural(family) + "](README.md), ", "Up: "));
        page.line("");
        page.line("The time of the " + family + " structures in the time row set, one page per question and key kind. "
                + "Maps and sets are never compared on one page or one chart.");
        page.line("");
        final Set<String> names = folderPages.stream().map(entry -> entry.split("\\|", 2)[0])
                .collect(Collectors.toSet());
        TimePageShapes.indexTable(family, names).forEach(page::line);
        for (final String entry : folderPages) {
            final String[] parts = entry.split("\\|", 2);
            page.line("- [" + parts[1] + "](" + parts[0] + ")");
        }
        put(family, "README.md", page.text());
    }

    private String reviewedSentence() {
        if (time.namesCommits()) {
            return "The segments of this run were recorded at more than one commit. The differences between those "
                    + "commits in the code that can move a time were reviewed, and the pairs and their files are "
                    + "recorded in the run file [";
        }
        return "The segments of this run were measured from more than one build, and the pairs of runs whose "
                + "difference in the code that can move a time was reviewed are recorded in the run file [";
    }

    private String readme(List<String> families) {
        final Page page = new Page("Time scorecard");
        page.line(TimeProvenance.sentence(time, spaceFile));
        page.line("");
        page.line("Up: [scorecard](" + publicLink("", SCORECARD_PAGES + "/README.md") + ").");
        page.line("");
        if (!time.reviewedDiffs().isEmpty()) {
            page.line(reviewedSentence() + timeFile + "](" + link("", timeData.resolve(timeFile)) + ").");
            page.line("");
        }
        page.line("The time per operation of the structures of the [evaluation framework]("
                + publicLink("", SCORECARD_PAGES + "/README.md") + "), across [size classes]("
                + publicLink("", SCORECARD_PAGES + "/size-classes.md")
                + "), with thread scaling, tail latency and radar "
                + "charts that put them beside their bytes and what they give back. Every number is rendered from ["
                + timeFile
                + "](" + link("", timeData.resolve(timeFile))
                + ") (merged from the raw segment files of the run) and the space run ["
                + spaceFile + "](" + publicLink("", spaceDirectory + "/" + spaceFile) + "); none is typed by hand.");
        page.line("");
        page.line("## The families");
        page.line("");
        for (final String family : families) {
            page.line("- [" + capitalise(plural(family)) + "](" + plural(family) + "/README.md)");
        }
        page.line("");
        page.line("## How to read it");
        page.line("");
        page.line("- A time is the **average time of one operation** on a container that holds the size class's "
                + "entries, from JMH on the quiet host, two forks per cell, dependent chain (the next key depends on "
                + "the previous result), keys from pre-computed arrays and no random generator in the measured path. "
                + "Mutating operations leave the container as they found it: an insert and remove pair, a "
                + "replacement by an equal value; the pair is one score, never split into two numbers. A build or a "
                + "walk is the time of the whole build or walk, shown per entry.");
        page.line("- The dotted grey line on a scaling chart is the **floor of the harness**: the same loop without a "
                + "container call. Read a time against it.");
        page.line("- **Log axes** are used in exactly three places: the size axis and the time axis of a scaling chart "
                + "and the radius of a radar chart, and each page says so next to the chart.");
        page.line("- Rows named with a size class suffix are the policy variants of the space scorecard; the "
                + "primitive-keyed structures are driven with primitives, the generic ones with boxed keys.");
        page.line("- Structures that are not thread-safe run at one thread only; a thread-safe structure is also "
                + "run at four.");
        page.line("- A row that no segment of the run measured has no place on the pages: it is in no table, no chart "
                + "and no sentence, and the data file keeps its cells, each marked not run. A row with one measured "
                + "cell is shown, and its cells that were not run are shown as gaps.");
        page.line("- This scorecard does not cover: first insertion, collision degradation, bulk operations, copy cost "
                + "and the dependence on key cost (dimensions B14 and B16 to B19), and the extended operations "
                + "(remove and re-add, `putIfAbsent`, `merge`, `replace`, entry and value iteration, clear and "
                + "refill).");
        page.line("");
        page.line("## The segments of the run");
        page.line("");
        page.line("| segment | date | JDK | cpus | memory | " + runColumnTitle() + " | heap and collector | "
                + "own threads | load before | load after | highest load | assessed |");
        page.line("|---|---|---|--:|--:|---|---|--:|--:|--:|--:|---|");
        for (final Map<?, ?> segment : time.segments()) {
            page.line("| " + segmentLabel(segment) + " | " + segment.get("date") + " | " + segment.get("java")
                    + " | " + segment.get("cpus") + " | " + Unit.BYTES.format(((Number) segment.get("memoryBytes"))
                    .doubleValue()) + " | " + runLabel(segment) + " | " + segment.get("jvmArgs") + " | "
                    + segment.get("ownThreads") + " | " + segment.get("loadBefore") + " | "
                    + segment.get("loadAfter") + " | " + segment.get("maxLoad1")
                    + " | " + (Boolean.TRUE.equals(segment.get("assessed")) ? "yes" : "no") + " |");
        }
        page.line("");
        if (time.segments().stream().anyMatch(segment -> segment.get(TimeScorecardMerge.COMMIT_RECORDED) != null)) {
            page.line("A commit shown with \"recorded as\" was corrected after the run: the runner had labelled the "
                    + "file with the commit of the checkout and not with the commit the benchmark jar was built "
                    + "from. The first value is the jar's commit, the second the value the runner recorded.");
            page.line("");
        }
        if (time.segments().stream().anyMatch(segment -> segment.get(SUPERSEDED) != null)) {
            page.line("A segment shown with cells \"superseded by a later file\" holds them in its raw file, but a "
                    + "later file of the same segment measured those rows again, with every cell of them, and the "
                    + "page uses that file's cells; the counts of the segment leave them out.");
            if (time.segments().stream().anyMatch(TimeView::supersededWhole)) {
                page.line("A segment all of whose cells are superseded was measured again as a whole: the later "
                        + "run of the segment answers for all of it, also for a row that the earlier file has and "
                        + "the later one does not, and the earlier file is kept as it was recorded.");
            }
            page.line("");
        }
        if (!time.notAssessedSegments().isEmpty()) {
            page.line(LoadRule.ASSESSED_RULE + " The numbers of a segment that is **not assessed** are a "
                    + "smoke test and not evidence (the [benchmark method]("
                    + publicLink("", "docs/measurements/method.md") + ")). Not assessed: "
                    + String.join(", ", time.notAssessedSegments()) + ".");
        } else {
            page.line(LoadRule.ASSESSED_RULE + " Every segment is assessed.");
        }
        return page.text();
    }

    /**
     * A page under construction: a title and lines.
     */
    private static final class Page {

        private final StringBuilder text = new StringBuilder();

        Page(String title) {
            text.append("# ").append(title).append("\n\n");
        }

        void line(String line) {
            text.append(line).append('\n');
        }

        String text() {
            return text.toString();
        }
    }

    private static final String SUPERSEDED = "superseded";

    /**
     * The id of a segment, followed by the number of its cells that a later file supersedes, when there are any.
     */
    public static String segmentLabel(Map<?, ?> segment) {
        final Object superseded = segment.get(SUPERSEDED);
        if (superseded == null) {
            return String.valueOf(segment.get("segment"));
        }
        final long cells = ((Number) ((Map<?, ?>) superseded).get("cells")).longValue();
        return segment.get("segment") + " (" + cells + (cells == 1 ? " cell" : " cells")
                + " superseded by a later file)";
    }

    /**
     * The title of the run column: "run" when the segments carry run ids, and "commit" for a merged file of segments
     * that record only their commit (the internal set), whose column then shows the commits.
     */
    private String runColumnTitle() {
        return time.segments().stream().anyMatch(segment -> segment.get(TimeScorecardMerge.RUN_ID) != null)
                ? "run" : "commit";
    }

    /**
     * The run of a segment: its run id. A segment of a file that records only its commit (the internal set) shows
     * that commit, followed by the value the runner recorded when the label was corrected afterwards.
     */
    public static String runLabel(Map<?, ?> segment) {
        final Object runId = segment.get(TimeScorecardMerge.RUN_ID);
        if (runId != null) {
            return String.valueOf(runId);
        }
        final Object recorded = segment.get(TimeScorecardMerge.COMMIT_RECORDED);
        return recorded == null ? String.valueOf(segment.get("commit"))
                : segment.get("commit") + " (recorded as " + recorded + ")";
    }
}
