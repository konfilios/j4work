package org.j4work.collections.reports.scorecard.time;

import org.j4work.collections.measurement.format.IterationSemantics;
import org.j4work.collections.reports.chart.RadarChart;
import java.util.List;

/**
 * The mapping from a measured value to the radius of a radar chart. The outer edge (radius 1) is the best structure on
 * the chart on that axis; the radius falls with the logarithm of how many times worse a structure is, and reaches the
 * centre at a fixed {@link #FLOOR_FACTOR} times worse (a value worse than that sits at the centre and is marked as
 * clamped). One factor serves every axis, so a radius means the same ratio to the best on every axis.
 */
public final class RadarScale {

    /**
     * A value this many times worse than the best is at the centre.
     */
    public static final double FLOOR_FACTOR = 100;

    private static final double SNAPSHOT_RADIUS = 1.0;
    private static final double WEAKLY_CONSISTENT_RADIUS = 2.0 / 3.0;
    private static final double FAIL_FAST_RADIUS = 1.0 / 3.0;

    private RadarScale() {
    }

    /**
     * The radius of {@code value} against the {@code best} of the chart on the axis, before clamping: 1 for the best,
     * 0 at {@link #FLOOR_FACTOR} times worse, negative beyond. A lower-is-better axis compares {@code value / best}, a
     * higher-is-better axis {@code best / value}.
     */
    public static double radius(double value, double best, boolean higherIsBetter) {
        if (value <= 0 || best <= 0) {
            throw new IllegalArgumentException("a logarithmic scale needs positive values, got " + value + " and "
                    + best);
        }
        final double ratio = higherIsBetter ? best / value : value / best;
        return 1 - Math.log(ratio) / Math.log(FLOOR_FACTOR);
    }

    /**
     * The radius to draw: {@link #radius} limited to the centre.
     */
    public static double drawn(double value, double best, boolean higherIsBetter) {
        return Math.max(0, radius(value, best, higherIsBetter));
    }

    /**
     * Whether the value is worse than the scale reaches.
     */
    public static boolean clamped(double value, double best, boolean higherIsBetter) {
        return radius(value, best, higherIsBetter) < 0;
    }

    /**
     * The ring of an iteration-consistency category.
     */
    public static double category(IterationSemantics semantics) {
        return switch (semantics) {
            case SNAPSHOT -> SNAPSHOT_RADIUS;
            case WEAKLY_CONSISTENT -> WEAKLY_CONSISTENT_RADIUS;
            case FAIL_FAST -> FAIL_FAST_RADIUS;
        };
    }

    /**
     * The rings of a chart: the best, then the multiples of it with their radii.
     */
    public static List<RadarChart.Ring> rings() {
        return List.of(ring(1, "best"), ring(2, "2x"), ring(5, "5x"), ring(10, "10x"), ring(FLOOR_FACTOR, "100x"));
    }

    private static RadarChart.Ring ring(double multiple, String label) {
        return new RadarChart.Ring(1 - Math.log(multiple) / Math.log(FLOOR_FACTOR), label);
    }
}
