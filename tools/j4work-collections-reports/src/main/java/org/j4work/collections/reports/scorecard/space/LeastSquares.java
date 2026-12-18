package org.j4work.collections.reports.scorecard.space;

/**
 * Ordinary least squares through points (entries, bytes): the intercept is the fixed overhead, the slope the marginal
 * bytes per entry (dimension A2). Over table-based structures the points are a staircase (a table doubles), so the
 * line is a summary, not a law; the size-class cells are the data.
 */
public record LeastSquares(double intercept, double slope) {

    private static final int MINIMUM_POINTS = 2;

    /**
     * Fits the line; with fewer than two distinct x values the slope is 0 and the intercept the mean.
     */
    public static LeastSquares fit(double[] xs, double[] ys) {
        if (xs.length != ys.length) {
            throw new IllegalArgumentException("xs and ys must have equal length, but were " + xs.length + " and "
                    + ys.length);
        }
        if (xs.length < MINIMUM_POINTS) {
            return new LeastSquares(xs.length == 0 ? 0 : ys[0], 0);
        }
        final double meanX = mean(xs);
        final double meanY = mean(ys);
        double covariance = 0;
        double variance = 0;
        for (int index = 0; index < xs.length; index++) {
            covariance += (xs[index] - meanX) * (ys[index] - meanY);
            variance += (xs[index] - meanX) * (xs[index] - meanX);
        }
        if (variance == 0) {
            return new LeastSquares(meanY, 0);
        }
        final double slope = covariance / variance;
        return new LeastSquares(meanY - slope * meanX, slope);
    }

    private static double mean(double[] values) {
        double sum = 0;
        for (final double value : values) {
            sum += value;
        }
        return sum / values.length;
    }
}
