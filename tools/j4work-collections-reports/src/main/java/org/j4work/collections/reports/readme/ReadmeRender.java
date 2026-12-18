package org.j4work.collections.reports.readme;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.j4work.collections.reports.chart.ChartFile;

/**
 * Renders {@code README.md} from its template {@code README.md.template} (a resource file of the reports module), the
 * recorded data and the charts, and writes the README and the chart files
 * {@code docs/readme/figures/readme-*.svg}. Two directives are replaced: {@code {{name}}} by the text of the figure of
 * that name, and {@code {{chart:name}}} by the image link of the chart of that name, with the description of the chart
 * as its alternative text. A name that no figure or chart has fails the render, and so does a figure or chart that the
 * template never uses: the template and the data say the same things. Text that is not a directive, an HTML comment
 * included, is copied as it is. The render writes nothing but those files and measures nothing.
 */
public final class ReadmeRender {

    /**
     * The README, below the repository root.
     */
    public static final String README = "README.md";

    /**
     * The template of the README, below the repository root.
     */
    public static final String TEMPLATE =
            "tools/j4work-collections-reports/src/main/resources/readme/README.md.template";

    /**
     * The folder of the chart files, below the repository root.
     */
    public static final String FIGURES = "docs/readme/figures";

    private static final String CHART_PREFIX = "chart:";
    private static final String CHART_FILE_PREFIX = "readme-";
    private static final Pattern DIRECTIVE = Pattern.compile("\\{\\{([a-z0-9:-]+)\\}\\}");

    private ReadmeRender() {
    }

    /**
     * Replaces every directive of the template.
     *
     * @throws IllegalArgumentException for a directive that names nothing, and for a figure or chart that no directive
     *                                  uses
     */
    public static RenderedReadme render(String template, ReadmeFigures figures, List<ChartFile> charts) {
        final Map<String, ChartFile> chartsByName = new TreeMap<>();
        for (final ChartFile chart : charts) {
            chartsByName.put(chart.name(), chart);
        }
        final Set<String> used = new HashSet<>();
        final Matcher matcher = DIRECTIVE.matcher(template);
        final StringBuilder text = new StringBuilder();
        while (matcher.find()) {
            final String directive = matcher.group(1);
            used.add(directive);
            matcher.appendReplacement(text, Matcher.quoteReplacement(replacement(directive, figures, chartsByName)));
        }
        matcher.appendTail(text);
        requireAllUsed(figures, chartsByName, used);
        return new RenderedReadme(text.toString(), charts);
    }

    private static String replacement(String directive, ReadmeFigures figures, Map<String, ChartFile> charts) {
        if (!directive.startsWith(CHART_PREFIX)) {
            return figures.get(directive).text();
        }
        final String name = directive.substring(CHART_PREFIX.length());
        final ChartFile chart = charts.get(name);
        if (chart == null) {
            throw new IllegalArgumentException("the README has no chart named " + name + "; the charts are "
                    + charts.keySet());
        }
        return "![" + alternativeText(chart.desc()) + "](" + FIGURES + "/" + chart.fileName() + ")";
    }

    /**
     * The description of a chart as the alternative text of its image: angle brackets as HTML entities, because the
     * class names of the data hold them.
     */
    private static String alternativeText(String desc) {
        return desc.replace("<", "&lt;").replace(">", "&gt;");
    }

    private static void requireAllUsed(ReadmeFigures figures, Map<String, ChartFile> charts, Set<String> used) {
        for (final String name : figures.all().keySet()) {
            if (!used.contains(name)) {
                throw new IllegalArgumentException("the template never uses the figure " + name);
            }
        }
        for (final String name : charts.keySet()) {
            if (!used.contains(CHART_PREFIX + name)) {
                throw new IllegalArgumentException("the template never uses the chart " + name);
            }
        }
    }

    /**
     * Renders the README of the repository at {@code root} from its template and the data below
     * {@code root/data}, and writes README.md and the chart files; chart files of an earlier render that are
     * no longer charts are deleted.
     */
    public static void write(Path root) throws IOException {
        final ReadmeData data = new ReadmeData(root.resolve("data"));
        final String template = Files.readString(root.resolve(TEMPLATE), StandardCharsets.UTF_8);
        final RenderedReadme rendered = render(template, new ReadmeFigures(data), new ReadmeCharts(data).all());
        final Path figures = root.resolve(FIGURES);
        Files.createDirectories(figures);
        deleteCharts(figures);
        for (final ChartFile chart : rendered.charts()) {
            Files.writeString(figures.resolve(chart.fileName()), chart.svg(), StandardCharsets.UTF_8);
        }
        Files.writeString(root.resolve(README), rendered.readme(), StandardCharsets.UTF_8);
        System.out.println("wrote " + README + " and " + rendered.charts().size() + " charts in " + FIGURES);
    }

    private static void deleteCharts(Path figures) throws IOException {
        try (Stream<Path> old = Files.list(figures)) {
            for (final Path file : old.filter(path -> path.getFileName().toString().startsWith(CHART_FILE_PREFIX))
                    .toList()) {
                Files.delete(file);
            }
        }
    }
}
