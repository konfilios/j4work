package org.j4work.collections.reports.results;

import org.j4work.collections.measurement.format.Implementation;
import org.j4work.collections.measurement.format.PrimitiveMapOperations;
import org.j4work.collections.measurement.format.UnsupportedOperations;
import org.j4work.collections.reports.MarkdownProse;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.Multiples;
import org.j4work.collections.measurement.format.NumberForms;
import org.j4work.collections.measurement.format.PairedStatistics;
import org.j4work.collections.measurement.format.RecordedPages;
import org.j4work.collections.reports.chart.ChartFile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Converts the raw paired-run data of one suite into its results page and the transcription of that page. The raw
 * data is what {@code PairedRun} wrote ({@code <suite>-paired-raw.json}: one object per run of one arm in one round,
 * with {@code operation}, {@code threads}, {@code arm}, {@code round} and {@code score}) and the {@code header.txt} of
 * the run; the prose is the page template. The page tables and the transcription
 * ({@code <data directory>/<page-stem>.json}, schema {@code j4work-collections-results-transcription-1}) are written
 * from the same {@link ResultTable} objects, so they cannot disagree, and the ratios are computed by
 * {@link PairedStatistics}, the code {@code PairedRun} prints with. Then the charts are drawn from the transcription
 * like for every other results page and their references put above their tables. Nothing on the page is typed: every
 * number is a computed table cell or a template placeholder. Usage:
 * {@code ResultsTool page <maps|sets> <pages directory> <data directory>}, for example
 * {@code docs/measurements/experiments} and {@code data/experiments}.
 *
 * <p>A placeholder is {@code {{function arguments}}}: {@code run} (the suite and a hash of the raw file),
 * {@code host} (always "a quiet host": the name stays in the header file), {@code date}, {@code rounds},
 * {@code threads} and {@code load} (from {@code header.txt}),
 * {@code cell <table title>;<operation>/<threads>;<column>} (a table cell of a table above it, as printed),
 * {@code median <pair>;<operation>;<threads>} (the median ratio as a multiple, {@code 0.740×}),
 * {@code range <pair>;<op,op>;<threads,threads>} (an operation may be {@code *} or {@code prefix*}; the lowest and the
 * highest median of those cells, {@code 0.618× to 0.909×}), and the blocks {@code setup}, {@code pairs},
 * {@code expectation}, {@code arms-ns}, {@code aa} and {@code noise}, which write the tables in the order they appear.
 * A placeholder that names something the data does not contain fails the conversion, and so does a cell the data does
 * not hold.
 */
public final class PairedResultsPage {

    /**
     * The directory of the raw files, under the data directory ({@code data/experiments}).
     */
    public static final String RAW = "raw";
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{([\\w-]+)(?: ([^}]*))?}}");
    private static final String ONE_THREAD_ONLY = "one thread only";
    private static final String DASH = "-";

    /**
     * Decimals of a ratio and of the rounds beside it on a recorded page.
     */
    private static final int RECORDED_RATIO_DECIMALS = 3;

    /**
     * Decimals of a score and of the rounds beside it on a recorded page.
     */
    private static final int RECORDED_SCORE_DECIMALS = 1;

    /**
     * One arm of the suite: its name in the raw data, who wrote it, and its class.
     */
    public record Arm(String name, Implementation implementation, String className, boolean oneThreadOnly) {
    }

    /**
     * One reported pair {@code numerator/denominator}, with the words that describe it on the page.
     */
    public record Pair(String numerator, String denominator, String description) {
        String label() {
            return numerator + "/" + denominator;
        }
    }

    /**
     * The expectation of a pair: its median ratio is at most {@code limit} on the named operations. It is reported on
     * the page, never a build gate.
     */
    public record Expectation(String pair, List<String> operations, double limit, String words) {
    }

    /**
     * One suite.
     *
     * @param stem        the page stem, {@code results-2026-11-primitive-maps}
     * @param rawPrefix   the file prefix of the raw files, {@code primitive-map}
     * @param title       the page title
     * @param template    the classpath resource of the page template
     * @param arms        the arms, in the order of the table columns
     * @param pairs       the pairs, in page order
     * @param operations  the operations, in page order, without a parameter suffix
     * @param expectations the expectations of the suite
     * @param twin        the arm that has an A/A twin ({@code <arm>#2}) when the run asked for one
     * @param unsupported the arms that do not run an operation, because their library has no such operation: operation
     *                    to the names of those arms. An operation of such an arm is not measured, and the page shows
     *                    it as not measured, never as zero
     */
    public record Suite(String stem, String rawPrefix, String title, String template, List<Arm> arms,
            List<Pair> pairs, List<String> operations, List<Expectation> expectations, String twin,
            Map<String, Set<String>> unsupported) {

        /**
         * A suite in which every arm runs every operation (at the thread counts it supports).
         */
        public Suite(String stem, String rawPrefix, String title, String template, List<Arm> arms,
                List<Pair> pairs, List<String> operations, List<Expectation> expectations, String twin) {
            this(stem, rawPrefix, title, template, arms, pairs, operations, expectations, twin, Map.of());
        }

        /**
         * Whether the arm does not run the operation at all, whatever the thread count.
         */
        public boolean isUnsupported(String arm, String operation) {
            return unsupported.getOrDefault(operation, Set.of()).contains(arm);
        }
    }

    /**
     * What a conversion produces.
     */
    public record Converted(String page, String json, List<ChartFile> charts) {
    }

    private final Suite suite;
    private final Map<String, Map<String, List<Double>>> scores;
    private final Map<String, String> header;
    private final String run;
    private final boolean recorded;
    private final List<ResultTable> tables = new ArrayList<>();

    private PairedResultsPage(Suite suite, Map<String, Map<String, List<Double>>> scores, Map<String, String> header,
            String run) {
        this.suite = suite;
        this.scores = scores;
        this.header = header;
        this.run = run;
        this.recorded = RecordedPages.formOf(suite.stem()).isRecorded();
    }

    /**
     * The suite of the primitive-valued maps.
     */
    public static Suite maps() {
        return new Suite("results-2026-11-primitive-maps", "primitive-map", "Results: primitive maps",
                "/results/results-2026-11-primitive-maps.template.md",
                List.of(new Arm("jdk", Implementation.JDK, "ConcurrentHashMap<Integer,Integer>", false),
                        new Arm("j4work", Implementation.J4WORK, "IntIntConcurrentHashMap", false),
                        new Arm("fastutil", Implementation.FASTUTIL, "Int2IntOpenHashMap", true),
                        new Arm("eclipse", Implementation.ECLIPSE, "IntIntHashMap", true),
                        new Arm("jdkLong", Implementation.JDK, "ConcurrentHashMap<Long,Long>", false),
                        new Arm("j4workLong", Implementation.J4WORK, "LongLongConcurrentHashMap", false),
                        new Arm("jctoolsLong", Implementation.JCTOOLS, "NonBlockingHashMapLong<Long>", false)),
                List.of(new Pair("j4work", "jdk", "the int map over the boxed JDK map"),
                        new Pair("j4workLong", "jdkLong", "the long map over the boxed JDK map"),
                        new Pair("j4work", "fastutil", "the int map over fastutil's open-addressing map"),
                        new Pair("j4work", "eclipse", "the int map over Eclipse's open-addressing map"),
                        new Pair("j4workLong", "jctoolsLong", "the long map over JCTools' concurrent map")),
                PrimitiveMapOperations.NAMES,
                List.of(new Expectation("j4work/jdk",
                                List.of("getHit", "getHitDependent", "getMiss", "getMissDependent", "addAndGet"), 1.00,
                                "at most 1.00 on every lookup cell and on addAndGet"),
                        new Expectation("j4workLong/jdkLong",
                                List.of("getHit", "getHitDependent", "getMiss", "getMissDependent", "addAndGet"), 1.00,
                                "at most 1.00 on every lookup cell and on addAndGet")),
                "j4work", UnsupportedOperations.MAP);
    }

    /**
     * The suite of the primitive sets.
     */
    public static Suite sets() {
        return new Suite("results-2026-11-primitive-sets", "primitive-set", "Results: primitive sets",
                "/results/results-2026-11-primitive-sets.template.md",
                List.of(new Arm("jdk", Implementation.JDK, "ConcurrentHashMap.newKeySet()<Integer>", false),
                        new Arm("j4work", Implementation.J4WORK, "IntConcurrentHashSet", false),
                        new Arm("fastutil", Implementation.FASTUTIL, "IntOpenHashSet", true),
                        new Arm("eclipse", Implementation.ECLIPSE, "IntHashSet", true),
                        new Arm("jctools", Implementation.JCTOOLS, "NonBlockingSetInt", false),
                        new Arm("jdkLong", Implementation.JDK, "ConcurrentHashMap.newKeySet()<Long>", false),
                        new Arm("j4workLong", Implementation.J4WORK, "LongConcurrentHashSet", false)),
                List.of(new Pair("j4work", "jdk", "the int set over the boxed JDK key set"),
                        new Pair("j4workLong", "jdkLong", "the long set over the boxed JDK key set"),
                        new Pair("j4work", "jctools", "the int set over JCTools' concurrent bit set"),
                        new Pair("j4work", "fastutil", "the int set over fastutil's open-addressing set"),
                        new Pair("j4work", "eclipse", "the int set over Eclipse's open-addressing set")),
                List.of("containsHit", "containsHitDependent", "containsMiss", "containsMissDependent", "addExisting",
                        "addNew", "removePresent"),
                List.of(new Expectation("j4work/jdk",
                        List.of("containsHit", "containsHitDependent", "containsMiss", "containsMissDependent"), 1.00,
                        "at most 1.00 on the contains cells")),
                "j4work");
    }

    public static void run(String[] args) throws IOException {
        if (args.length != 3) {
            throw new IllegalArgumentException(
                    "usage: ResultsTool page <maps|sets> <pages directory> <data directory>");
        }
        final Suite suite = switch (args[0]) {
            case "maps" -> maps();
            case "sets" -> sets();
            default -> throw new IllegalArgumentException("unknown suite " + args[0] + ": maps or sets");
        };
        final Path pages = Path.of(args[1]);
        final Path data = Path.of(args[2]);
        final Path raw = data.resolve(RAW);
        final Converted converted = convert(suite,
                Files.readString(raw.resolve(suite.rawPrefix() + "-paired-raw.json"), StandardCharsets.UTF_8),
                Files.readString(raw.resolve(suite.rawPrefix() + "-header.txt"), StandardCharsets.UTF_8),
                template(suite));
        Files.writeString(pages.resolve(suite.stem() + ".md"), converted.page(), StandardCharsets.UTF_8);
        writeTranscriptionUnlessRecorded(data.resolve(suite.stem() + ".json"), converted.json());
        final Path figures = pages.resolve(ResultsFigures.FIGURES);
        Files.createDirectories(figures);
        try (Stream<Path> existing = Files.list(figures)) {
            for (final Path file : existing.filter(path -> path.getFileName().toString()
                    .startsWith(suite.stem() + "-t")).toList()) {
                Files.delete(file);
            }
        }
        for (final ChartFile chart : converted.charts()) {
            Files.writeString(figures.resolve(chart.fileName()), chart.svg(), StandardCharsets.UTF_8);
        }
        System.out.println("wrote " + suite.stem() + ".md and its charts from "
                + suite.rawPrefix() + "-paired-raw.json");
    }

    /**
     * Writes the transcription of a results page when the file is absent. A transcription that exists is recorded data
     * and is left byte for byte, because the conversion spells the names of today where the recorded file keeps the
     * names of its date. One line says which of the two happened.
     */
    static void writeTranscriptionUnlessRecorded(Path file, String json) throws IOException {
        if (Files.exists(file)) {
            System.out.println("kept the recorded transcription " + file.getFileName());
            return;
        }
        Files.writeString(file, json, StandardCharsets.UTF_8);
        System.out.println("wrote the transcription " + file.getFileName());
    }

    /**
     * The page template of a suite shipped with the generator.
     */
    public static String template(Suite suite) throws IOException {
        try (InputStream stream = PairedResultsPage.class.getResourceAsStream(suite.template())) {
            if (stream == null) {
                throw new IllegalStateException(
                        "resource " + suite.template() + " is missing from the benchmarks classes");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /**
     * The page (with the chart references above its tables), the transcription and the charts for the raw data.
     *
     * @param rawJson    the contents of {@code <suite>-paired-raw.json}
     * @param headerText the contents of the run's {@code header.txt}
     * @param template   the page template
     */
    public static Converted convert(Suite suite, String rawJson, String headerText, String template) {
        // the run id is the hash of the text as recorded: it is taken before the names are mapped
        final String runName = suite.rawPrefix() + "-" + contentHash(rawJson);
        final Map<String, String> header = parseHeader(LegacyNames.map(headerText));
        final Map<String, Map<String, List<Double>>> scores = parseRaw(LegacyNames.map(rawJson));
        final PairedResultsPage page = new PairedResultsPage(suite, scores, header, runName);
        page.check();
        final String filled = PLACEHOLDER.matcher(template).replaceAll(
                match -> Matcher.quoteReplacement(page.value(match.group(1), match.group(2))));
        final String wrapped = reflow(filled);
        final Map<Integer, List<ChartFile>> charts = ResultCharts.byTable(suite.stem(), page.tables);
        final List<ChartFile> flat = new ArrayList<>();
        charts.values().forEach(flat::addAll);
        return new Converted(ResultsFigures.withReferences(wrapped, suite.stem(), charts),
                ResultsJson.write(suite.stem() + ".md", page.tables), flat);
    }

    private static String contentHash(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8))).substring(0, 12);
        } catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException("SHA-256 is required by the JDK specification, but missing", missing);
        }
    }

    /**
     * Fills every prose paragraph at 120 columns. The numbers of the placeholders are shorter than the placeholders,
     * so a hand-wrapped template would render ragged; tables, headings, lists, images and the rule are untouched.
     */
    private static String reflow(String page) {
        final List<String> out = new ArrayList<>();
        for (final String block : page.split("\n\n", -1)) {
            final boolean prose = !block.isEmpty() && !block.startsWith("#") && !block.startsWith("|")
                    && !block.startsWith("-") && !block.startsWith("!") && !block.startsWith("*");
            out.add(prose ? MarkdownProse.wrap(block, MarkdownProse.PAGE_WIDTH) : block);
        }
        return String.join("\n\n", out);
    }

    // ---- reading the raw data and the header -----------------------------------------------------------------

    /**
     * Cell key {@code operation|threads} to arm to the score of every round, in round order.
     */
    private static Map<String, Map<String, List<Double>>> parseRaw(String rawJson) {
        final Map<String, Map<String, TreeMap<Long, Double>>> byRound = new TreeMap<>();
        for (final Object entry : (List<?>) MiniJson.parse(rawJson)) {
            final Map<?, ?> run = (Map<?, ?>) entry;
            final String operation = ((String) run.get("operation")).replaceAll(":.*", "");
            final String cell = operation + "|" + run.get("threads");
            final double score = ((Number) run.get("score")).doubleValue();
            byRound.computeIfAbsent(cell, key -> new TreeMap<>())
                    .computeIfAbsent((String) run.get("arm"), key -> new TreeMap<>())
                    .put(((Number) run.get("round")).longValue(), score);
        }
        final Map<String, Map<String, List<Double>>> result = new TreeMap<>();
        byRound.forEach((cell, arms) -> {
            final Map<String, List<Double>> byArm = new LinkedHashMap<>();
            arms.forEach((arm, rounds) -> byArm.put(arm, new ArrayList<>(rounds.values())));
            result.put(cell, byArm);
        });
        return result;
    }

    private static Map<String, String> parseHeader(String text) {
        final Map<String, String> header = new LinkedHashMap<>();
        for (final String line : text.split("\n")) {
            final int colon = line.indexOf(':');
            if (colon > 0) {
                header.put(line.substring(0, colon).strip(), line.substring(colon + 1).strip());
            }
        }
        return header;
    }

    private String headerValue(String key) {
        final String value = header.get(key);
        if (value == null) {
            throw new IllegalArgumentException("header.txt has no " + key + " line");
        }
        return value;
    }

    private int rounds() {
        return Integer.parseInt(headerValue("rounds"));
    }

    private List<Integer> threadCounts() {
        final List<Integer> counts = new ArrayList<>();
        for (final String count : headerValue("threads").split(",")) {
            counts.add(Integer.parseInt(count.strip()));
        }
        return counts;
    }

    /**
     * The operations of the suite that the raw data holds at least one cell of, in page order. An operation with no
     * data at all was not part of the run (a suite that has grown since): it is left out of every table.
     */
    private List<String> measuredOperations() {
        return suite.operations().stream()
                .filter(operation -> scores.keySet().stream().anyMatch(cell -> cell.startsWith(operation + "|")))
                .toList();
    }

    /**
     * Every cell of every arm that runs there must hold every round: a missing cell fails the conversion, and so does
     * a raw cell of an operation the suite does not list. An operation with no cell at all is skipped, see
     * {@link #measuredOperations()}.
     */
    private void check() {
        for (final String cell : scores.keySet()) {
            final String operation = cell.substring(0, cell.indexOf('|'));
            if (!suite.operations().contains(operation)) {
                throw new IllegalArgumentException("the raw data has cell " + cell + ", of an operation the suite "
                        + "does not list");
            }
        }
        for (final String operation : measuredOperations()) {
            for (final int threads : threadCounts()) {
                final Map<String, List<Double>> cell = scores.get(operation + "|" + threads);
                if (cell == null) {
                    throw new IllegalArgumentException("the raw data has no cell " + operation + " at " + threads
                            + " threads");
                }
                for (final Arm arm : suite.arms()) {
                    if (!runs(arm.name(), operation, threads)) {
                        continue;
                    }
                    final List<Double> rounds = cell.get(arm.name());
                    if (rounds == null || rounds.size() != rounds()) {
                        throw new IllegalArgumentException("the raw data has " + (rounds == null ? 0 : rounds.size())
                                + " of " + rounds() + " rounds for arm " + arm.name() + " in " + operation + " at "
                                + threads + " threads");
                    }
                }
            }
        }
    }

    // ---- placeholders ----------------------------------------------------------------------------------------

    private String value(String function, String arguments) {
        final String[] args = arguments == null ? new String[0] : arguments.split(";");
        return switch (function) {
            case "run" -> run;
            case "host" -> quietHost();
            case "date" -> headerValue("date");
            case "rounds" -> String.valueOf(rounds());
            case "threads" -> headerValue("threads");
            case "load" -> load();
            case "cell" -> cell(args);
            case "median" -> ratioText(ratio(args[0], args[1], Integer.parseInt(args[2])).median());
            case "range" -> range(args);
            case "setup" -> setupBlock();
            case "pairs" -> pairsBlock();
            case "expectation" -> expectationBlock();
            case "noise" -> noiseBlock();
            case "arms-ns" -> nanosecondsBlock();
            case "aa" -> twinBlock();
            default -> throw new IllegalArgumentException("unknown placeholder function " + function);
        };
    }

    /**
     * {@code range pair;op,op;threads,threads}: the lowest and highest median ratio of those cells, as multiples.
     */
    private String range(String[] args) {
        double low = Double.POSITIVE_INFINITY;
        double high = Double.NEGATIVE_INFINITY;
        for (final String operation : operations(args[1])) {
            for (final String threads : args[2].split(",")) {
                final double median = ratio(args[0], operation, Integer.parseInt(threads.strip())).median();
                low = Math.min(low, median);
                high = Math.max(high, median);
            }
        }
        return ratioText(low) + " to " + ratioText(high);
    }

    /**
     * The operations of a range: names, {@code *} for all of them, {@code prefix*} for those with that prefix.
     */
    private List<String> operations(String list) {
        final List<String> result = new ArrayList<>();
        for (final String name : list.split(",")) {
            final String token = name.strip();
            if (token.endsWith("*")) {
                final String prefix = token.substring(0, token.length() - 1);
                final List<String> matching = measuredOperations().stream()
                        .filter(op -> op.startsWith(prefix)).toList();
                if (matching.isEmpty()) {
                    throw new IllegalArgumentException("no operation starts with " + prefix);
                }
                result.addAll(matching);
            } else {
                result.add(token);
            }
        }
        return result;
    }

    /**
     * The host as the pages name it: a quiet host. The raw header file carries the host's neutral label, because the
     * documentation never names a machine of ours; the header must still carry one.
     */
    private String quietHost() {
        headerValue("host");
        return "a quiet host";
    }

    private String load() {
        return "load1 " + firstField(headerValue("loadavg before")) + " before and "
                + firstField(headerValue("loadavg after")) + " after";
    }

    private static String firstField(String loadavg) {
        return loadavg.split("\\s+")[0];
    }

    private String cell(String[] args) {
        for (final ResultTable table : tables) {
            if (table.title().equals(args[0]) || table.title().startsWith("Pair " + args[0] + ":")) {
                final int column = table.columns().indexOf(args[2]);
                if (column < 0) {
                    throw new IllegalArgumentException("table " + args[0] + " has no column " + args[2]);
                }
                for (final List<String> row : table.rows()) {
                    if (rowKey(table, row).equals(args[1])) {
                        return row.get(column);
                    }
                }
                throw new IllegalArgumentException("table " + args[0] + " has no row " + args[1]);
            }
        }
        throw new IllegalArgumentException("no table titled " + args[0] + " above the placeholder");
    }

    /**
     * {@code operation/threads} for a table with a threads column, else the first table cell.
     */
    private static String rowKey(ResultTable table, List<String> row) {
        return table.columns().size() > 1 && "threads".equals(table.columns().get(1))
                ? row.get(0) + "/" + row.get(1) : row.get(0);
    }

    private PairedStatistics.Spread ratio(String pair, String operation, int threads) {
        final String[] arms = pair.split("/");
        final Map<String, List<Double>> cell = scores.get(operation + "|" + threads);
        if (cell == null || arms.length != 2 || !cell.containsKey(arms[0]) || !cell.containsKey(arms[1])) {
            throw new IllegalArgumentException("the raw data has no cell for " + pair + " in " + operation + " at "
                    + threads + " threads");
        }
        return PairedStatistics.ratio(cell.get(arms[0]), cell.get(arms[1]));
    }

    // ---- tables ----------------------------------------------------------------------------------------------

    private String setupBlock() {
        final List<List<String>> rows = new ArrayList<>();
        for (final Arm arm : suite.arms()) {
            rows.add(List.of("`" + arm.name() + "`", arm.implementation().label(), "`" + arm.className() + "`",
                    arm.oneThreadOnly() ? ONE_THREAD_ONLY : "any"));
        }
        return render(table("Setup", "text", "", List.of("arm", "implementation", "class", "threads"), rows), "##");
    }

    private String pairsBlock() {
        final StringBuilder text = new StringBuilder();
        for (final Pair pair : suite.pairs()) {
            text.append(render(pairTable(pair), "##")).append("\n\n");
        }
        return text.toString().stripTrailing();
    }

    private ResultTable pairTable(Pair pair) {
        final Expectation expectation = expectationOf(pair);
        final List<String> columns = new ArrayList<>(List.of("operation", "threads", pair.label()));
        if (expectation != null) {
            columns.add("expectation");
        }
        final List<List<String>> rows = new ArrayList<>();
        for (final String operation : measuredOperations()) {
            for (final int threads : threadCounts()) {
                if (!runs(pair.numerator(), operation, threads) || !runs(pair.denominator(), operation, threads)) {
                    continue;
                }
                final PairedStatistics.Spread spread = ratio(pair.label(), operation, threads);
                final List<String> row = new ArrayList<>(List.of(operation, String.valueOf(threads),
                        gateCell(spread, expectation)));
                if (expectation != null) {
                    row.add(expectation.operations().contains(operation)
                            ? (spread.median() <= expectation.limit() ? "ok" : "OVER") + " ("
                            + (spread.median() <= expectation.limit() ? "<= " : "> ")
                            + String.format(Locale.ROOT, "%.2f", expectation.limit()) + ")"
                            : DASH);
                }
                rows.add(row);
            }
        }
        return table("Pair " + pair.label() + ": " + pair.description(), "ratio", "", columns, rows);
    }

    private Expectation expectationOf(Pair pair) {
        for (final Expectation expectation : suite.expectations()) {
            if (expectation.pair().equals(pair.label())) {
                return expectation;
            }
        }
        return null;
    }

    /**
     * Whether the arm runs the operation at that thread count: it supports the operation and the thread count.
     */
    private boolean runs(String armName, String operation, int threads) {
        for (final Arm arm : suite.arms()) {
            if (arm.name().equals(armName)) {
                return (threads == 1 || !arm.oneThreadOnly()) && !suite.isUnsupported(armName, operation);
            }
        }
        throw new IllegalArgumentException("the suite has no arm " + armName);
    }

    private String expectationBlock() {
        final List<List<String>> rows = new ArrayList<>();
        for (final Expectation expectation : suite.expectations()) {
            final List<String> failures = new ArrayList<>();
            int cells = 0;
            for (final String operation : expectation.operations()) {
                if (!measuredOperations().contains(operation)) {
                    continue;
                }
                for (final int threads : threadCounts()) {
                    cells++;
                    final double median = ratio(expectation.pair(), operation, threads).median();
                    if (median > expectation.limit()) {
                        failures.add(operation + " at " + threads + (threads == 1 ? " thread " : " threads ")
                                + ratioText(median));
                    }
                }
            }
            rows.add(List.of(expectation.pair(), expectation.words(),
                    failures.isEmpty() ? "pass: " + cells + " of " + cells + " cells"
                            : "fail: " + (cells - failures.size()) + " of " + cells + " cells; over: "
                            + String.join(", ", failures)));
        }
        return render(table("Expectation", "text", "", List.of("pair", "expected", "result"), rows), "##");
    }

    private String nanosecondsBlock() {
        final List<String> arms = new ArrayList<>();
        for (final Arm arm : suite.arms()) {
            arms.add(arm.name());
        }
        if (hasTwin()) {
            arms.add(suite.twin() + "#2");
        }
        final List<String> columns = new ArrayList<>(List.of("operation", "threads"));
        columns.addAll(arms);
        final List<List<String>> rows = new ArrayList<>();
        for (final String operation : measuredOperations()) {
            for (final int threads : threadCounts()) {
                final List<String> row = new ArrayList<>(List.of(operation, String.valueOf(threads)));
                final Map<String, List<Double>> cell = scores.get(operation + "|" + threads);
                for (final String arm : arms) {
                    row.add(cell.containsKey(arm) ? scoreSpreadCell(PairedStatistics.scores(cell.get(arm))) : DASH);
                }
                rows.add(row);
            }
        }
        return render(table("Nanoseconds per operation (medians)", "ns", "", columns, rows), "##");
    }

    /**
     * The cells whose ratio is not distinguishable from noise. The A/A twin of a cell is the arm against its own
     * second fork, so its largest deviation from 1.0 over the rounds is the noise floor of that cell; a pair whose
     * median is within that floor of 1.0 shows nothing the run could tell from noise.
     */
    private String noiseBlock() {
        if (!hasTwin()) {
            return "No A/A control was run, so no cell can be compared with a noise floor.";
        }
        final List<List<String>> rows = new ArrayList<>();
        for (final Pair pair : suite.pairs()) {
            final List<String> within = new ArrayList<>();
            for (final String operation : measuredOperations()) {
                for (final int threads : threadCounts()) {
                    if (!runs(pair.numerator(), operation, threads) || !runs(pair.denominator(), operation, threads)) {
                        continue;
                    }
                    final PairedStatistics.Spread twin = ratio(suite.twin() + "/" + suite.twin() + "#2", operation,
                            threads);
                    final double floor = Math.max(Math.abs(twin.min() - 1), Math.abs(twin.max() - 1));
                    final double median = ratio(pair.label(), operation, threads).median();
                    if (Math.abs(median - 1) <= floor) {
                        within.add(operation + " at " + threads + (threads == 1 ? " thread" : " threads") + " ("
                                + ratioText(median) + ", floor " + floorText(floor) + ")");
                    }
                }
            }
            rows.add(List.of(pair.label(), within.isEmpty() ? "none" : String.join("; ", within)));
        }
        final String rendered = render(table("Cells not distinguishable from noise", "text", "",
                List.of("pair", "cells within the noise floor of 1.0"), rows), "##");
        final String rule = "\n\nThe A/A twin runs the same arm against its own second fork, so its largest deviation "
                + "from 1.0 over the rounds is the noise floor of that cell. A cell is not distinguishable from noise "
                + "when its median ratio is within that floor of 1.0; the floor is printed after each cell.\n\n|";
        return rendered.replaceFirst("\n\n\\|", Matcher.quoteReplacement(rule));
    }

    private boolean hasTwin() {
        return scores.values().stream().anyMatch(cell -> cell.containsKey(suite.twin() + "#2"));
    }

    /**
     * The A/A twin: the arm against its own second fork, the noise floor of every cell above.
     */
    private String twinBlock() {
        if (!hasTwin()) {
            return "No A/A control was run: the run was made without `aa`.";
        }
        final String pair = suite.twin() + "/" + suite.twin() + "#2";
        final List<String> columns = new ArrayList<>(List.of("operation"));
        for (final int threads : threadCounts()) {
            columns.add(threads + (threads == 1 ? " thread" : " threads"));
        }
        final List<List<String>> rows = new ArrayList<>();
        for (final String operation : measuredOperations()) {
            final List<String> row = new ArrayList<>(List.of(operation));
            for (final int threads : threadCounts()) {
                row.add(ratioSpreadCell(ratio(pair, operation, threads)));
            }
            rows.add(row);
        }
        return render(table("Noise reference: " + suite.twin() + " over " + suite.twin() + " (A/A)", "ratio",
                suite.twin() + " / " + suite.twin(), columns, rows), "##");
    }

    /**
     * The ratio cell of a pair table. Beside a gate a page in the current forms writes a third decimal where two would
     * read as the limit while the verdict was decided on the exact value.
     */
    private String gateCell(PairedStatistics.Spread spread, Expectation expectation) {
        if (recorded || expectation == null) {
            return ratioSpreadCell(spread);
        }
        return NumberForms.gateSpread(spread.median(), spread.min(), spread.max(), expectation.limit());
    }

    private String ratioSpreadCell(PairedStatistics.Spread spread) {
        if (recorded) {
            return recordedSpreadCell(spread, RECORDED_RATIO_DECIMALS);
        }
        return NumberForms.spread(spread.median(), spread.min(), spread.max());
    }

    private String scoreSpreadCell(PairedStatistics.Spread spread) {
        if (recorded) {
            return recordedSpreadCell(spread, RECORDED_SCORE_DECIMALS);
        }
        return NumberForms.measuredSpread(spread.median(), spread.min(), spread.max());
    }

    private static String recordedSpreadCell(PairedStatistics.Spread spread, int digits) {
        return String.format(Locale.ROOT, "%." + digits + "f [%." + digits + "f, %." + digits + "f]", spread.median(),
                spread.min(), spread.max());
    }

    /**
     * A ratio as a multiple in the form of this page.
     */
    private String ratioText(double ratio) {
        return recorded ? Multiples.recordedRatio(ratio) : NumberForms.factor(ratio);
    }

    private String floorText(double floor) {
        return recorded ? Multiples.significant(floor) : NumberForms.ratio(floor);
    }

    private ResultTable table(String title, String kind, String arms, List<String> columns,
            List<List<String>> rows) {
        final ResultTable table = new ResultTable(tables.size(), title, kind, arms, columns, rows);
        tables.add(table);
        return table;
    }

    private static String render(ResultTable table, String heading) {
        final StringBuilder text = new StringBuilder(heading).append(' ').append(table.title()).append("\n\n| ");
        text.append(String.join(" | ", table.columns())).append(" |\n|");
        for (int column = 0; column < table.columns().size(); column++) {
            text.append(column == 0 || "text".equals(table.kind()) ? "---|" : "---:|");
        }
        for (final List<String> row : table.rows()) {
            text.append("\n| ").append(String.join(" | ", row)).append(" |");
        }
        return text.toString();
    }

}
