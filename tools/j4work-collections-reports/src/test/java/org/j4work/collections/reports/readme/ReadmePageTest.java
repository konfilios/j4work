package org.j4work.collections.reports.readme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.reports.chart.ChartFile;
import org.junit.jupiter.api.Test;

/**
 * The README and its charts are the rendering of the template and the committed data: a figure of the text is the
 * figure of the data by construction, and one changed byte of the README, a chart or the figures folder fails here.
 * The second half shows that the render itself can fail: a directive that names nothing, and a figure or a chart that
 * the template does not use.
 */
class ReadmePageTest {

    private static final Path ROOT = RepositoryRoot.path();
    private static final String PENDING = "<!-- a comment of the template -->";

    private static ReadmeData data() throws IOException {
        return new ReadmeData(ROOT.resolve("data"));
    }

    private static String committed(String relative) throws IOException {
        return Files.readString(ROOT.resolve(relative), StandardCharsets.UTF_8);
    }

    private static RenderedReadme rendered() throws IOException {
        final ReadmeData data = data();
        return ReadmeRender.render(committed(ReadmeRender.TEMPLATE), new ReadmeFigures(data),
                new ReadmeCharts(data).all());
    }

    @Test
    void theCommittedReadmeIsTheRenderingOfTheTemplateAndTheData() throws IOException {
        assertEquals(committed(ReadmeRender.README), rendered().readme(),
                ReadmeRender.README + " is not the rendering of " + ReadmeRender.TEMPLATE + " and the data");
    }

    @Test
    void theReadmeShowsTheLongKeyLookupsAndNamesTheIntKeyLookupsAsNotShown() throws IOException {
        final String readme = committed(ReadmeRender.README);

        assertTrue(readme.contains("docs/readme/figures/readme-time-long-object-map-lookups.svg"));
        assertTrue(readme.contains("the lookups of `int` keys with object values did not meet\nthe quiet-host rule"));
        assertFalse(readme.contains("The lookups of the primitive-keyed maps are not"));
    }

    @Test
    void noDirectiveIsLeftInTheReadme() throws IOException {
        assertFalse(committed(ReadmeRender.README).contains("{{"));
    }

    @Test
    void everyCommittedChartIsTheFreshRenderAndNoOtherChartIsInTheFolder() throws IOException {
        final List<String> expected = new ArrayList<>();
        for (final ChartFile chart : rendered().charts()) {
            expected.add(chart.fileName());
            assertEquals(chart.svg(), committed(ReadmeRender.FIGURES + "/" + chart.fileName()), chart.fileName());
        }
        final List<String> found;
        try (Stream<Path> files = Files.list(ROOT.resolve(ReadmeRender.FIGURES))) {
            found = files.map(path -> path.getFileName().toString()).sorted().toList();
        }
        assertEquals(expected.stream().sorted().toList(), found);
    }

    @Test
    void everyChartIsReferencedFromTheReadmeWithItsDescriptionAsAlternativeText() throws IOException {
        final String readme = committed(ReadmeRender.README);
        for (final ChartFile chart : rendered().charts()) {
            final String alternative = chart.desc().replace("<", "&lt;").replace(">", "&gt;");
            assertTrue(readme.contains("![" + alternative + "](" + ReadmeRender.FIGURES + "/" + chart.fileName()
                    + ")"), chart.fileName());
        }
    }

    @Test
    void aDirectiveThatNamesNoFigureFailsTheRender() throws IOException {
        final ReadmeData data = data();
        final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> ReadmeRender.render("{{no-such-figure}}", new ReadmeFigures(data), List.of()));
        assertTrue(failure.getMessage().contains("no-such-figure"), failure.getMessage());
    }

    @Test
    void aDirectiveThatNamesNoChartFailsTheRender() throws IOException {
        final ReadmeData data = data();
        final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> ReadmeRender.render("{{chart:no-such-chart}}", new ReadmeFigures(data), List.of()));
        assertTrue(failure.getMessage().contains("no-such-chart"), failure.getMessage());
    }

    @Test
    void aFigureThatTheTemplateDoesNotUseFailsTheRender() throws IOException {
        final ReadmeData data = data();
        final ReadmeFigures figures = new ReadmeFigures(data);
        final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> ReadmeRender.render("a text with no directive", figures, List.of()));
        assertTrue(failure.getMessage().contains("never uses the figure"), failure.getMessage());
    }

    @Test
    void aChartThatTheTemplateDoesNotUseFailsTheRender() throws IOException {
        final ReadmeData data = data();
        final ReadmeFigures figures = new ReadmeFigures(data);
        final List<ChartFile> charts = new ReadmeCharts(data).all();
        final StringBuilder template = new StringBuilder();
        for (final String name : figures.all().keySet()) {
            template.append("{{").append(name).append("}}\n");
        }
        final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> ReadmeRender.render(template.toString(), figures, charts));
        assertTrue(failure.getMessage().contains("never uses the chart"), failure.getMessage());
    }

    @Test
    void anHtmlCommentIsCopiedAndTripsNoRule() throws IOException {
        final ReadmeData data = data();
        final ReadmeFigures figures = new ReadmeFigures(data);
        final List<ChartFile> charts = new ReadmeCharts(data).all();
        final StringBuilder template = new StringBuilder(PENDING).append('\n');
        for (final String name : figures.all().keySet()) {
            template.append("{{").append(name).append("}}\n");
        }
        for (final ChartFile chart : charts) {
            template.append("{{chart:").append(chart.name()).append("}}\n");
        }
        final String text = ReadmeRender.render(template.toString(), figures, charts).readme();
        assertTrue(text.startsWith(PENDING + "\n"));
    }
}
