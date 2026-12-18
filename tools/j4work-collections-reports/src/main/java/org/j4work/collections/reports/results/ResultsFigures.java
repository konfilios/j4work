package org.j4work.collections.reports.results;

import org.j4work.collections.measurement.format.PageForm;
import org.j4work.collections.measurement.format.RecordedPages;
import org.j4work.collections.reports.chart.ChartFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Writes the charts of the benchmark results pages from their committed transcriptions and puts each chart's image
 * reference directly above its table. Usage:
 * {@code ResultsTool figures [--recorded] <pages directory> <data directory>}, repeated for each place that has
 * results pages (for example {@code docs/measurements/experiments} with
 * {@code data/experiments}): the pages directory holds the pages and, beside them, the {@code figures}
 * directory; the data directory holds the transcriptions. The transcription of a page is
 * {@code <data directory>/<page-stem>.json}; the footprint data file ({@code footprint-*.json}) is not one, and the
 * raw data files under {@code <data directory>/raw} are not transcriptions.
 * A pair that is preceded by {@code --recorded} holds pages that were recorded: all of them are
 * rendered in the recorded form; the pages of any other pair take the form {@link RecordedPages} gives their stem.
 * Only the reference lines directly above a table are touched; the page is otherwise hand-written.
 */
public final class ResultsFigures {

    /**
     * The directory of the charts, beside the pages.
     */
    public static final String FIGURES = "figures";

    private static final String RECORDED_OPTION = "--recorded";
    private static final String USAGE = "usage: ResultsTool figures ([" + RECORDED_OPTION
            + "] <pages directory> <data directory>)...";

    private ResultsFigures() {
    }

    public static void run(String[] args) throws IOException {
        int index = 0;
        if (args.length == 0) {
            throw new IllegalArgumentException(USAGE);
        }
        while (index < args.length) {
            final boolean recorded = args[index].equals(RECORDED_OPTION);
            final int first = recorded ? index + 1 : index;
            if (first + 1 >= args.length) {
                throw new IllegalArgumentException(USAGE);
            }
            write(Path.of(args[first]), Path.of(args[first + 1]), recorded);
            index = first + 2;
        }
    }

    /**
     * Writes the charts and the image references of every page in {@code pages} that has a transcription in
     * {@code data}; {@code recorded} says that every page is in the recorded form.
     */
    private static void write(Path pages, Path data, boolean recorded) throws IOException {
        Files.createDirectories(pages.resolve(FIGURES));
        for (final String stem : pageStems(data)) {
            final List<ResultTable> tables = tables(data, stem);
            final PageForm form = recorded ? PageForm.RECORDED : RecordedPages.formOf(stem);
            final Map<Integer, List<ChartFile>> charts = ResultCharts.byTable(stem, form, tables);
            try (Stream<Path> existing = Files.list(pages.resolve(FIGURES))) {
                for (final Path file : existing.filter(path -> isChartOf(stem, path)).toList()) {
                    Files.delete(file);
                }
            }
            for (final List<ChartFile> list : charts.values()) {
                for (final ChartFile chart : list) {
                    Files.writeString(pages.resolve(FIGURES).resolve(chart.fileName()), chart.svg(),
                            StandardCharsets.UTF_8);
                }
            }
            final Path page = pages.resolve(stem + ".md");
            Files.writeString(page, withReferences(Files.readString(page, StandardCharsets.UTF_8), stem, charts),
                    StandardCharsets.UTF_8);
        }
    }

    /**
     * The page stems that have a transcription in the data directory {@code data}, sorted.
     */
    public static List<String> pageStems(Path data) throws IOException {
        final List<String> stems = new ArrayList<>();
        try (Stream<Path> files = Files.list(data)) {
            for (final Path file : files.filter(Files::isRegularFile).sorted().toList()) {
                final String name = file.getFileName().toString();
                if (name.endsWith(".json") && !name.startsWith("footprint-")) {
                    stems.add(name.substring(0, name.length() - ".json".length()));
                }
            }
        }
        return stems;
    }

    /**
     * The transcribed tables of the page, read from {@code <data>/<stem>.json}.
     */
    public static List<ResultTable> tables(Path data, String stem) throws IOException {
        return ResultsJson.read(Files.readString(data.resolve(stem + ".json"), StandardCharsets.UTF_8));
    }

    /**
     * The page with the image references of {@code charts} directly above their tables, replacing older ones.
     */
    public static String withReferences(String page, String stem, Map<Integer, List<ChartFile>> charts) {
        final List<String> lines = new ArrayList<>(List.of(page.split("\n", -1)));
        final List<MarkdownTables.PageTable> tables = MarkdownTables.parse(lines);
        for (int index = tables.size() - 1; index >= 0; index--) {
            int start = tables.get(index).line();
            while (start >= 2 && lines.get(start - 1).isEmpty() && isReferenceTo(lines.get(start - 2), stem)) {
                start -= 2;
            }
            for (int line = tables.get(index).line() - 1; line >= start; line--) {
                lines.remove(line);
            }
            final List<ChartFile> own = charts.getOrDefault(index, List.of());
            final List<String> block = new ArrayList<>();
            for (final ChartFile chart : own) {
                block.add(chart.markdown());
                block.add("");
            }
            lines.addAll(start, block);
        }
        return String.join("\n", lines);
    }

    private static boolean isReferenceTo(String line, String stem) {
        return line.startsWith("![") && line.contains("](" + FIGURES + "/" + stem + "-t");
    }

    private static boolean isChartOf(String stem, Path file) {
        final String name = file.getFileName().toString();
        return name.startsWith(stem + "-t") && name.endsWith(".svg");
    }
}
