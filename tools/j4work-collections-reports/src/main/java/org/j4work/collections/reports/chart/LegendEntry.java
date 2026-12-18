package org.j4work.collections.reports.chart;

/**
 * One entry of the legend of a bar chart: a colour swatch and its label.
 *
 * @param label  the text next to the swatch
 * @param colour the swatch colour, a lower-case {@code #rrggbb} string
 */
record LegendEntry(String label, String colour) {
}
