package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.measurement.format.LegacyNames;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.reports.chart.ChartFile;
import org.j4work.collections.measurement.format.MiniJson;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The byte-gate of the charts under {@code docs/measurements/scorecard/space/<family>/figures}: every chart equals what
 * the generator renders from the committed run file now, every chart is referenced on a committed page of its folder,
 * no page carries more than {@value #MOST_CHARTS_PER_PAGE} charts, and a figures directory holds no other file. The
 * page text itself is gated by {@link ScorecardPageTest}.
 */
class EvaluationFiguresTest {

    private static final Path SPACE = RepositoryRoot.resolve("docs", "measurements", "scorecard",
            ScorecardMarkdown.SPACE);
    private static final int MOST_CHARTS_PER_PAGE = 14;

    private static ScorecardMarkdown.Site regenerated() throws IOException {
        final Path runFile;
        try (Stream<Path> files = Files.list(RepositoryRoot.resolve("data", "scorecard"))) {
            runFile = files.filter(path -> path.getFileName().toString().startsWith("space-")).findFirst()
                    .orElseThrow(() -> new IllegalStateException("no committed space run file"));
        }
        final Object document = MiniJson.parse(LegacyNames.read(runFile));
        return ScorecardMarkdown.render(document, runFile.getFileName().toString());
    }

    @Test
    void everyCommittedChartEqualsItsRegenerationByteForByte() throws IOException {
        for (final Map.Entry<String, ChartFile> chart : regenerated().charts().entrySet()) {
            assertEquals(Files.readString(SPACE.resolve(chart.getKey()), StandardCharsets.UTF_8),
                    chart.getValue().svg(),
                    chart.getKey() + " differs from its regeneration: run bin/scorecard-space.sh");
        }
    }

    @Test
    void theFiguresDirectoriesHoldExactlyTheGeneratedCharts() throws IOException {
        final Set<String> found = new TreeSet<>();
        try (Stream<Path> files = Files.walk(SPACE)) {
            files.filter(file -> file.toString().endsWith(".svg"))
                    .forEach(file -> found.add(SPACE.relativize(file).toString()));
        }
        assertEquals(new TreeSet<>(regenerated().charts().keySet()), found);
    }

    @Test
    void everyCommittedPageReferencesItsChartsAndNoPageIsOverloaded() throws IOException {
        final ScorecardMarkdown.Site site = regenerated();
        int total = 0;
        for (final Map.Entry<String, String> page : site.pages().entrySet()) {
            final String committed = Files.readString(SPACE.resolve(page.getKey()), StandardCharsets.UTF_8);
            final String folder = page.getKey().contains("/")
                    ? page.getKey().substring(0, page.getKey().indexOf('/') + 1) : "";
            int onPage = 0;
            for (final Map.Entry<String, ChartFile> chart : site.charts().entrySet()) {
                if (chart.getKey().startsWith(folder) && page.getValue().contains(chart.getValue().markdown() + "\n")) {
                    assertTrue(committed.contains(chart.getValue().markdown() + "\n"),
                            page.getKey() + " references " + chart.getKey());
                    onPage++;
                }
            }
            assertTrue(onPage <= MOST_CHARTS_PER_PAGE, page.getKey() + " has " + onPage + " charts");
            total += onPage;
        }
        assertEquals(site.charts().size(), total, "every chart is on exactly one page");
    }
}
