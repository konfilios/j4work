package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.reports.chart.ChartFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The byte-gate of the charts under {@code figures} of every pages directory that has charts
 * ({@code docs/measurements/experiments}, and the directories a module that extends this test names): every chart is
 * what the generators render from the committed data now, the image references sit directly above their tables, and
 * the directories hold no other file.
 */
class BenchmarkFiguresTest {

    /**
     * The documentation root, from the module directory; a module that reuses this test says where its own is.
     */
    private static final Path DOCS = RepositoryRoot.docs();
    /**
     * The places that have results pages: the experiment reports of the public tree and the directories named by the
     * property {@code j4work.results.directories} (comma-separated paths, each with its data directory beside the
     * pages) of a module that extends it.
     */
    private static final List<ResultsDirectory> RESULTS = ResultsDirectories.of(DOCS,
            RepositoryRoot.resolve("data"));

    /**
     * Every chart the committed data of the place produces, by file name.
     */
    static Map<String, ChartFile> expectedCharts(ResultsDirectory directory) throws IOException {
        final Map<String, ChartFile> expected = new TreeMap<>();
        for (final String stem : ResultsFigures.pageStems(directory.data())) {
            for (final List<ChartFile> charts : ResultCharts
                    .byTable(stem, directory.formOf(stem), ResultsFigures.tables(directory.data(), stem))
                    .values()) {
                for (final ChartFile chart : charts) {
                    expected.put(chart.fileName(), chart);
                }
            }
        }
        return expected;
    }

    @Test
    void everyCommittedChartEqualsItsRegenerationByteForByte() throws IOException {
        for (final ResultsDirectory directory : RESULTS) {
            for (final ChartFile chart : expectedCharts(directory).values()) {
                assertEquals(Files.readString(directory.pages().resolve(ResultsFigures.FIGURES)
                        .resolve(chart.fileName()),
                        StandardCharsets.UTF_8), chart.svg(),
                        chart.fileName() + " differs from its regeneration: run bin/results-figures.sh");
            }
        }
    }

    @Test
    void theFiguresDirectoriesHoldExactlyTheGeneratedCharts() throws IOException {
        for (final ResultsDirectory directory : RESULTS) {
            final Set<String> found = new TreeSet<>();
            try (Stream<Path> files = Files.list(directory.pages().resolve(ResultsFigures.FIGURES))) {
                files.forEach(file -> found.add(file.getFileName().toString()));
            }
            assertEquals(new TreeSet<>(expectedCharts(directory).keySet()), found, directory.pages().toString());
        }
    }

    @Test
    void everyPageHasItsImageReferencesDirectlyAboveTheTables() throws IOException {
        for (final ResultsDirectory directory : RESULTS) {
            for (final String stem : ResultsFigures.pageStems(directory.data())) {
                final String page = Files.readString(directory.pages().resolve(stem + ".md"),
                        StandardCharsets.UTF_8);
                final Map<Integer, List<ChartFile>> charts =
                        ResultCharts.byTable(stem, directory.formOf(stem),
                                ResultsFigures.tables(directory.data(), stem));

                assertEquals(page, ResultsFigures.withReferences(page, stem, charts),
                        stem + ": run bin/results-figures.sh to put the references above their tables");
            }
        }
    }

    @Test
    void everyChartHasATitleAndAnAltTextOfAtLeastFortyCharactersAndAUniqueName() throws IOException {
        final Set<String> names = new TreeSet<>();
        for (final ResultsDirectory directory : RESULTS) {
            for (final ChartFile chart : expectedCharts(directory).values()) {
                assertEquals(true, names.add(chart.name()), "duplicate chart name " + chart.name());
                assertEquals(true, chart.desc().length() >= 40, chart.name());
                assertEquals(true, chart.svg().contains("<title>") && chart.svg().contains("<desc>"), chart.name());
            }
        }
    }
}
