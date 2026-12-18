package org.j4work.collections.reports.chart;

import java.util.List;

/**
 * A generated page with the charts it references.
 *
 * @param markdown the page text
 * @param charts   the figures the page references, in the order they appear
 */
public record RenderedPage(String markdown, List<ChartFile> charts) {
}
