package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The one aggregation of the tail cells: every statistic of a cell that records several runs is shown as the median
 * over the recorded runs of that statistic's per-run values. The median of an odd number of runs is the middle one in
 * ascending order; of an even number, the mean of the two middle ones. No statistic is taken from one selected run, so
 * the columns of a table are independent medians.
 */
public final class RunMedian {

    private RunMedian() {
    }

    /**
     * The median of the per-run values.
     *
     * @param values the value of the statistic in each recorded run, in any order, at least one
     * @return the middle value of an odd count, the mean of the two middle values of an even count
     * @throws IllegalArgumentException when there is no value
     */
    public static double of(List<? extends Number> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("no recorded run to take a median of");
        }
        final List<Double> sorted = new ArrayList<>(values.size());
        for (final Number value : values) {
            sorted.add(value.doubleValue());
        }
        Collections.sort(sorted);
        final int middle = sorted.size() / 2;
        return sorted.size() % 2 == 1 ? sorted.get(middle) : (sorted.get(middle - 1) + sorted.get(middle)) / 2;
    }
}
