package org.j4work.collections.reports.chart;

import org.j4work.collections.measurement.format.Unit;

/**
 * A vertical line across a chart: 1.0 on a ratio chart, or a gate limit.
 *
 * @param at     the value the line stands at, in the chart's {@link Unit}
 * @param label  the text above the line
 * @param dashed whether the line is dashed (a limit) rather than solid (the unit ratio)
 */
public record ReferenceLine(double at, String label, boolean dashed) {
}
