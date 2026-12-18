package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.reports.chart.ChartFile;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.reports.MarkdownProse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Renders the space scorecard, the folder {@code docs/measurements/scorecard/space}, from a run document: a README with
 * the text that applies to every page, and one folder per collection family ({@code maps}, {@code sets}, {@code lists})
 * with a README and one page per question (see {@link SpaceFamilyPages}). Maps, sets and lists are never compared on
 * one page or one chart. Every number comes from the document; the same document always renders to the same text (no
 * clock, no host name). Usage: {@code SpaceScorecardTool pages <run.json> <docs/measurements/scorecard directory>
 * <data-file-name>}; it replaces the folder and the charts of the previous run.
 */
public final class ScorecardMarkdown {

    /**
     * The folder of the pages, under {@code docs/measurements/scorecard}.
     */
    public static final String SPACE = "space";
    /**
     * The link from a page directly in {@code docs/measurements/scorecard} to the directory of the recorded run files,
     * {@code data/scorecard} at the top of the repository.
     */
    static final String DATA_FROM_SCORECARD = "../../../data/scorecard/";
    /**
     * The directory of a family folder's charts, beside its pages.
     */
    public static final String FIGURES = "figures";
    /**
     * The row families, one folder each: the value of a row's {@code family}.
     */
    public static final List<String> FAMILIES = List.of("map", "set", "list");

    /**
     * Everything rendered from one run.
     *
     * @param pages  the pages by path under the space folder, for example {@code maps/int-keys.md}
     * @param charts the charts by path under the space folder, for example
     *               {@code maps/figures/int-keys-total-large.svg}
     */
    public record Site(Map<String, String> pages, Map<String, ChartFile> charts) {
    }

    private ScorecardMarkdown() {
    }

    /**
     * The plural of a family, as used in folder names: {@code maps}, {@code sets}, {@code lists}.
     */
    public static String plural(String family) {
        if (!FAMILIES.contains(family)) {
            throw new IllegalArgumentException("unknown row family " + family);
        }
        return family + "s";
    }

    /**
     * The command {@code pages} of the {@code spacescorecard} tool.
     */
    public static void run(String[] args) throws IOException {
        if (args.length != 3) {
            throw new IllegalArgumentException(
                    "usage: SpaceScorecardTool pages <run.json> <docs/measurements/scorecard directory> "
                            + "<data-file-name>");
        }
        final Object document = MiniJson.parse(LegacyNames.read(Path.of(args[0])));
        final Path space = Path.of(args[1]).toAbsolutePath().resolve(SPACE);
        if (Files.exists(space)) {
            try (Stream<Path> old = Files.walk(space)) {
                for (final Path path : old.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
        final Site site = render(document, args[2]);
        for (final Map.Entry<String, String> page : site.pages().entrySet()) {
            write(space.resolve(page.getKey()), page.getValue());
        }
        for (final Map.Entry<String, ChartFile> chart : site.charts().entrySet()) {
            write(space.resolve(chart.getKey()), chart.getValue().svg());
        }
    }

    private static void write(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    /**
     * The pages and charts for the document; {@code dataFile} is the name of the committed copy of the run file.
     */
    public static Site render(Object document, String dataFile) {
        final ScorecardView view = new ScorecardView(document);
        final Map<String, String> pages = new TreeMap<>();
        final Map<String, ChartFile> charts = new TreeMap<>();
        for (final String family : FAMILIES) {
            final SpaceFamilyPages folder = new SpaceFamilyPages(view, dataFile, family);
            folder.render();
            final String directory = plural(family) + "/";
            folder.pages().forEach((name, text) -> pages.put(directory + name, text));
            folder.charts().forEach((name, chart) -> charts.put(directory + FIGURES + "/" + name, chart));
        }
        pages.put("README.md", MarkdownProse.wrapPage(readme(view, dataFile), MarkdownProse.PAGE_WIDTH));
        return new Site(pages, charts);
    }

    private static String readme(ScorecardView view, String dataFile) {
        final Lines out = new Lines();
        out.line("# Space scorecard");
        out.line("");
        out.line(view.provenance() + " These sizes are computed from object layouts, so they are the same on every "
                + "machine for that JVM and its settings.");
        out.line("");
        out.line("Up: [scorecard](../README.md).");
        out.line("");
        out.line("Heap footprint of the JDK 21, j4work and reference-library (fastutil, Eclipse Collections, JCTools, "
                + "Scala) maps, sets and lists at every [size class](../size-classes.md), under two object-header "
                + "models, both measured. "
                + "Every number is rendered from [" + dataFile + "](../" + DATA_FROM_SCORECARD + dataFile
                + "), the raw output of "
                + "`bin/scorecard-space.sh`; none is typed by hand. The pages are regenerated by that script and "
                + "identical for identical measurements. Maps, sets and lists are never compared on one page or one "
                + "chart, and every page answers one question.");
        out.line("");
        out.line("## The families");
        out.line("");
        out.line("- [Maps](maps/README.md): which map costs least, for object keys, for int and long keys "
                + "each with object, int, long and double values (primitive structures against the boxing "
                + "generic structures), for enum keys and after `clear()`.");
        out.line("- [Sets](sets/README.md): the same questions for sets.");
        out.line("- [Lists](lists/README.md): the same for lists, which store references and so have no int or long "
                + "pages.");
        out.line("");
        out.line("## How to read it");
        out.line("");
        out.line("- **Structure bytes** are the deep size of the container without the key and value objects (and "
                + "what only they reach). **Total bytes** include the payload. On the object-key pages the payload is "
                + "the same for every row, so structure bytes are the chart to compare; on the int and long pages the "
                + "boxed key objects are the cost being shown, so total bytes are the primary chart.");
        out.line("- **Boxed and primitive.** A generic structure stores references, so its structure bytes are the "
                + "same for any reference key. Ints and longs matter only as primitives: on the int and long pages the "
                + "specialised structures (j4work, fastutil, Eclipse, JCTools) are read against the generic "
                + "structures that box, and a **keys** column says `boxed` or `primitive` for every row. Keys are the "
                + "only thing that differs between those rows: every map row holds the same Integer values.");
        out.line("- A cell is **-** when the row does not support the key kind or size class (an enum map has 16 keys; "
                + "the linear-scan array structures stop at MEDIUM; copy-on-write containers stop at LARGE because "
                + "each write copies the array; an immutable copy cannot be cleared).");
        out.line("- **ONE**, **TINY**, **SMALL**, **MEDIUM**, **LARGE** and **HUGE** are 1, 4, 16, 256, 65,536 and "
                + "1,048,576 entries; **EMPTY** is none. What `clear()` leaves behind is not a size class: it is "
                + "measured from named classes, **cleared from MEDIUM (256)**, **cleared from LARGE (65,536)** and "
                + "**cleared from HUGE (1,048,576)**, on the cleared page of each family."
                + (view.flag("hugeIncluded") ? "" : " **HUGE was skipped in this run.**"));
        out.line("- **Intercept** and **slope** are an ordinary least-squares line through the structure bytes at "
                + "every measured size from ONE up. Tables double, so the points are a staircase: the line summarises, "
                + "the cells are the data. **Objects per entry** are structure objects at the largest class, minus the "
                + "EMPTY ones, per entry. **Slots at ONE** and **slots per entry** count table slots (read from the "
                + "container's table field); a - means the structure has no slot table to count.");
        out.line("- **x floor** is the row's structure bytes divided by the computed copy-on-write floor of the same "
                + "family (holder reference variant) at that class; a specialised row is read against the floor of "
                + "primitive arrays, a generic row against the floor of reference arrays. Every small-class row is "
                + "read against that floor.");
        out.line("- Rows named **COW floor ... (computed)** are not built structures: they are one holder plus "
                + "exact-size arrays, with array headers and alignment from JOL's layouters, up to MEDIUM. "
                + "Rows named **(weak floor: 2-3 objects)** are the measured JDK copy-on-write containers.");
        out.line("- **Header models.** *Default header* is the JDK 21 layout: 12-byte object header, 16-byte "
                + "array header, compressed references. *Compact headers* is the layout of JDK 25 started with "
                + "`-XX:+UseCompactObjectHeaders`: 8-byte object header, 12-byte array header. Both are measured on a "
                + "JVM that runs them. Every bytes chart shows the default header as the bar and the compact "
                + "headers as a **tick** on the bar, and the exact numbers of the compact headers follow the table of "
                + "the default header. Deep totals are summed by this generator's own graph walk "
                + "and laid out per class by JOL, and the walk is checked against JOL's own total for every cell it "
                + "can lay out.");
        out.line("- **The three passes.** " + passes(view));
        out.line("- **Reproducing it.** `bin/scorecard-space.sh` runs the three passes: the first on the JVM of "
                + "`JAVA_HOME` (JDK 21), the second and third on the JVM of `JAVA_HOME_COMPACT` (JDK 25 or later), "
                + "the third with `-XX:+UseCompactObjectHeaders`, and merges them; the script refuses to measure "
                + "without `JAVA_HOME_COMPACT`. `bin/scorecard-space.sh --render-only` renders these pages from the "
                + "committed file. The sizes, not a clock, are measured, so a repeated run gives the same file.");
        out.line("- Shared per-JVM singletons are not counted: class objects, enum constants and the enum key "
                + "universe array that `EnumMap` and `EnumSet` share.");
        return out.toString();
    }

    /**
     * The paragraph on the three passes of the run, the two JDKs and what the tick means, from the run file.
     */
    private static String passes(ScorecardView view) {
        final SpaceRun run = view.run();
        final SpaceHeaderModel current = run.headerModel("CURRENT");
        final SpaceHeaderModel compact = run.headerModel("COMPACT");
        return "The run is three passes of the same rows. The first is measured on JDK " + current.java()
                + " with the default headers and gives the bars. The second is measured on JDK " + compact.java()
                + " without compact headers, and the third on the same JDK started with `" + compact.flag()
                + "`. Only the third differs from the second in the headers: every row has the same objects and "
                + "slots in both, and no cell is larger with compact headers, which is what makes the tick the "
                + "effect of the headers and nothing else. Where the second pass differs from the first, the JDK "
                + "release laid the class out differently; those rows carry a note on their pages. The tick is the "
                + "bar's own structure on JDK 25 with compact headers, so it is read against the bar of the same "
                + "row, not against another row.";
    }

    /**
     * The text of a page under construction, one line at a time.
     */
    private static final class Lines {
        private final StringBuilder text = new StringBuilder();

        void line(String line) {
            text.append(line).append('\n');
        }

        @Override
        public String toString() {
            return text.toString();
        }
    }
}
