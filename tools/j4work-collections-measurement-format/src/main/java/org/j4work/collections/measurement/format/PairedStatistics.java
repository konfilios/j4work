package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The statistic of an interleaved paired run: for two arms measured in the same rounds, the ratio of their scores per
 * round, and the median, minimum and maximum of those ratios. {@code PairedRun} prints it and {@code
 * PairedResultsPage} renders it from the committed raw scores; both call this class, so the page cannot compute a
 * different median than the run printed.
 */
public final class PairedStatistics {

    /**
     * The statistic of one pair in one cell.
     *
     * @param median   the median of the per-round values
     * @param min      the smallest per-round value
     * @param max      the largest per-round value
     * @param perRound the per-round values, sorted ascending
     */
    public record Spread(double median, double min, double max, List<Double> perRound) {
    }

    private PairedStatistics() {
    }

    /**
     * The ratio {@code numerator/denominator} per round (the shorter list decides the rounds) and its spread.
     */
    public static Spread ratio(List<Double> numerator, List<Double> denominator) {
        final List<Double> perRound = new ArrayList<>();
        for (int round = 0; round < Math.min(numerator.size(), denominator.size()); round++) {
            perRound.add(numerator.get(round) / denominator.get(round));
        }
        return spread(perRound);
    }

    /**
     * The spread of the scores of one arm over the rounds (the median ns/op of the arm and its range).
     */
    public static Spread scores(List<Double> scores) {
        return spread(new ArrayList<>(scores));
    }

    private static Spread spread(List<Double> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("a spread needs at least one round");
        }
        final List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        final double median = sorted.size() % 2 == 1
                ? sorted.get(sorted.size() / 2)
                : (sorted.get(sorted.size() / 2 - 1) + sorted.get(sorted.size() / 2)) / 2;
        return new Spread(median, sorted.get(0), sorted.get(sorted.size() - 1), List.copyOf(sorted));
    }
}
