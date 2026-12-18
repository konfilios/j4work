package org.j4work.collections.measurement.format;

/**
 * The place of a row on a chart of the README: which chart, and the position of its bar among the bars of that chart,
 * counted from 1.
 *
 * @param chart    the chart
 * @param position the position of the bar, from 1
 */
public record ReadmeSlot(ReadmeChart chart, int position) {

    /**
     * Refuses a position below 1.
     */
    public ReadmeSlot {
        if (position < 1) {
            throw new IllegalArgumentException("the position of a bar on " + chart + " starts at 1, not "
                    + position);
        }
    }
}
