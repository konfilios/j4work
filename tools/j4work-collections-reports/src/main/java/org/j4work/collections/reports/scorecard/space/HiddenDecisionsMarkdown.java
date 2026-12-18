package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.measurement.format.NumberForms;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.Multiples;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.reports.MarkdownProse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Renders docs/measurements/scorecard/hidden-decisions.md from the page template and the committed run files, so that
 * every number on the page is filled in from a run and none is typed. The template is the resource {@code
 * /scorecard/hidden-decisions.template.md}; a placeholder is {@code {{function arg;arg;...}}}, where the arguments are
 * row names, key kinds, size classes and header models exactly as they appear in the run file. A placeholder that names
 * something the run does not contain fails the render. Usage: {@code SpaceScorecardTool hidden-decisions-page
 * <space-run.json> <narrowing-audit.json> <page.md>}.
 *
 * <p>Functions (model defaults to CURRENT; COMPACT selects compact headers). Numbers in prose are written as
 * multiples ({@code 160 B}, {@code 8.26 KB}); a function with the prefix {@code x} ({@code xs}, {@code xcleared})
 * gives the exact count for a reference table:
 * {@code run}; {@code s row;kind;class[;model]} structure bytes; {@code t ...} total bytes;
 * {@code slots row;kind;class};
 * {@code sdiff rowA;rowB;kind;class[;model]} structure bytes of A minus B; {@code sratio rowA;rowB;kind;class[;model]};
 * {@code per row;kind;class[;model]} structure bytes per entry; {@code pert ...} total bytes per entry;
 * {@code spe row;kind;class} slots per entry; {@code slope row;kind[;model]} and {@code icept row;kind[;model]} of the
 * structure fit; {@code tslope row;kind[;model]} of the total fit; {@code cleared row;kind;origin[;model]}
 * structure bytes after the clear, from the origin MEDIUM or LARGE; {@code inst className[;model]} instance size;
 * {@code run}, {@code java} and {@code jol} the id of the space run and the JDK and JOL versions it records,
 * {@code audit} the id of the narrowing audit; {@code narrowingvariants} the table rows of the
 * crossing narrowings that define a variant, from the narrowing audit.
 */
public final class HiddenDecisionsMarkdown {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{(\\w+)(?: ([^}]*))?}}");
    private static final String DEFAULT_MODEL = "CURRENT";
    private static final String TEMPLATE = "/scorecard/hidden-decisions.template.md";

    private static final int FIRST_VARIANT_NUMBER = 22;

    private final ScorecardQueries queries;
    private final String runId;
    private final String javaVersion;
    private final String jolVersion;
    private final Map<String, Object> narrowing;

    private HiddenDecisionsMarkdown(ScorecardView view, Object narrowing) {
        this.queries = new ScorecardQueries(view);
        this.runId = view.text("runId");
        this.javaVersion = view.run().headerModel("CURRENT").java();
        this.jolVersion = view.text("jol");
        this.narrowing = ScorecardView.asMap(narrowing);
    }

    /**
     * The command {@code hidden-decisions-page} of the {@code spacescorecard} tool.
     */
    public static void run(String[] args) throws IOException {
        if (args.length != 3) {
            throw new IllegalArgumentException(
                    "usage: SpaceScorecardTool hidden-decisions-page <space-run.json> "
                            + "<narrowing-audit.json> <page.md>");
        }
        final Object run = MiniJson.parse(LegacyNames.read(Path.of(args[0])));
        final Object audit = MiniJson.parse(LegacyNames.read(Path.of(args[1])));
        Files.writeString(Path.of(args[2]), render(run, audit, template()), StandardCharsets.UTF_8);
    }

    /**
     * The page template shipped with the generator.
     */
    public static String template() throws IOException {
        try (InputStream stream = HiddenDecisionsMarkdown.class.getResourceAsStream(TEMPLATE)) {
            if (stream == null) {
                throw new IllegalStateException("resource " + TEMPLATE + " is missing from the benchmarks classes");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static String render(Object run, Object narrowingAudit, String template) {
        final HiddenDecisionsMarkdown renderer = new HiddenDecisionsMarkdown(new ScorecardView(run), narrowingAudit);
        final Matcher matcher = PLACEHOLDER.matcher(template);
        final String filled = matcher.replaceAll(
                match -> Matcher.quoteReplacement(renderer.value(match.group(1), match.group(2))));
        return MarkdownProse.wrapPage(filled, MarkdownProse.PAGE_WIDTH);
    }

    private String value(String function, String arguments) {
        final String[] args = arguments == null ? new String[0] : arguments.split(";");
        return switch (function) {
            case "run" -> runId;
            case "java" -> javaVersion;
            case "jol" -> jolVersion;
            case "audit" -> String.valueOf(narrowing.get("runId"));
            case "s" -> Multiples.bytes(structureOf(args));
            case "xs" -> count(structureOf(args));
            case "t" -> Multiples.bytes(totalOf(args));
            case "slots" -> Multiples.count(queries.cell(args[0], args[1], args[2]).slots());
            case "sdiff" -> signed(structure(args, 0) - structure(args, 1));
            case "sratio" -> Multiples.ratio((double) structure(args, 0) / structure(args, 1));
            case "per" -> perEntry((double) structureOf(args) / queries.fill(args[2]));
            case "pert" -> perEntry((double) totalOf(args) / queries.fill(args[2]));
            case "spe" -> Multiples.significant((double) queries.cell(args[0], args[1], args[2]).slots()
                    / queries.fill(args[2]));
            case "slope" -> perEntry(fit(args, ScorecardQueries.STRUCTURE).slope());
            case "icept" -> perEntry(fit(args, ScorecardQueries.STRUCTURE).intercept());
            case "tslope" -> perEntry(fit(args, ScorecardQueries.TOTAL).slope());
            case "cleared" -> Multiples.bytes(clearedOf(args));
            case "xcleared" -> count(clearedOf(args));
            case "narrowingvariants" -> NarrowingVariants.rows(narrowing, FIRST_VARIANT_NUMBER);
            case "inst" -> Multiples.bytes(queries.instanceSize(args[0], model(args, 1)));
            default -> throw new IllegalArgumentException("unknown placeholder function " + function);
        };
    }

    private static String model(String[] args, int index) {
        return args.length > index ? args[index] : DEFAULT_MODEL;
    }

    private long structure(String[] args, int rowIndex) {
        return queries.bytes(args[rowIndex], args[2], args[3], model(args, 4), ScorecardQueries.STRUCTURE);
    }

    private long structureOf(String[] args) {
        return queries.bytes(args[0], args[1], args[2], model(args, 3), ScorecardQueries.STRUCTURE);
    }

    private long totalOf(String[] args) {
        return queries.bytes(args[0], args[1], args[2], model(args, 3), ScorecardQueries.TOTAL);
    }

    private long clearedOf(String[] args) {
        return queries.clearedBytes(args[0], args[1], args[2], model(args, 3), ScorecardQueries.STRUCTURE);
    }

    private LeastSquares fit(String[] args, int which) {
        return queries.fit(queries.row(args[0]), args[1], model(args, 2), which);
    }

    private static String count(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    /**
     * A signed difference of bytes: {@code +132 B}, {@code -4.10 KB}.
     */
    private static String signed(long value) {
        return (value < 0 ? "-" : "+") + Multiples.bytes(Math.abs(value));
    }

    /**
     * Bytes that are not whole (a fitted slope, a total over the entries): three significant digits.
     */
    private static String perEntry(double value) {
        return NumberForms.averageBytes(value);
    }
}
