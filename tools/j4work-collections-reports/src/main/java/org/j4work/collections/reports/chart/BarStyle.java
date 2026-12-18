package org.j4work.collections.reports.chart;

/**
 * The two optional marks of a bar chart: where its legend stands and whether a thin rule separates the title from the
 * rest. A chart made without a style is drawn as the recorded results pages were, with the legend at the left and no
 * rule; the charts of the current pages ask for the legend at the right.
 *
 * @param legendRight  whether the legend stands against the right margin instead of the left one
 * @param titleDivider whether a thin rule, in the colour of the rules between the groups, is drawn under the title
 */
public record BarStyle(boolean legendRight, boolean titleDivider) {

    /**
     * The form of the charts of recorded results pages: legend at the left, no rule under the title.
     */
    public static final BarStyle RECORDED = new BarStyle(false, false);

    /**
     * The form of the charts of the current pages: legend at the right.
     */
    public static final BarStyle CURRENT = new BarStyle(true, false);

    /**
     * The form of the README charts: legend at the right and a rule under the title.
     */
    public static final BarStyle README = new BarStyle(true, true);
}
