package org.j4work.collections.reports.chart;

import java.util.List;
import java.util.Set;
import org.j4work.collections.measurement.format.Implementation;

/**
 * How a bar chart colours its bars, which labels it writes in bold and what its legend says. {@link
 * ImplementationPalette} is the colouring of every chart of the documentation; {@link HighlightPalette} shows one
 * implementation in a strong colour and every other one in grey.
 */
interface BarPalette {

    /**
     * The fill colour of the bars of the implementation, a lower-case {@code #rrggbb} string.
     */
    String colour(Implementation implementation);

    /**
     * Whether the row label and the value label of the bars of the implementation are written in bold.
     */
    boolean bold(Implementation implementation);

    /**
     * The legend entries for the implementations that have a bar in the chart, in the order they are drawn.
     */
    List<LegendEntry> legend(Set<Implementation> present);
}
