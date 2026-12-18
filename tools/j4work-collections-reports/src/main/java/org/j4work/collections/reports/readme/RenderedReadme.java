package org.j4work.collections.reports.readme;

import java.util.List;
import org.j4work.collections.reports.chart.ChartFile;

/**
 * The rendered README text and the chart files that go with it.
 *
 * @param readme the content of README.md
 * @param charts the chart files, which {@link ReadmeRender#write} puts into the figures folder
 */
public record RenderedReadme(String readme, List<ChartFile> charts) {
}
