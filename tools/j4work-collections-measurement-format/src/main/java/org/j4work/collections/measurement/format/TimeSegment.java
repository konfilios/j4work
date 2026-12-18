package org.j4work.collections.measurement.format;

import java.util.List;

/**
 * A run of cells that fits one window on the quiet host and is written to one raw file.
 *
 * @param id      the segment id, the name of its raw file: {@code maps-object-lookup-t1} or, for a primitive-valued
 *                shape, {@code maps-int-int-lookup-t1}
 * @param family  "map" or "set"
 * @param shape   the shape of the cells: the key kind and, for a map, the value kind (a set has the key kind with
 *                object values); the second part of every cell id is its {@link MapShape#toToken() token}
 * @param group   the question of its operations
 * @param threads 1 or 4
 * @param core    whether it holds the core operations (false: the extended operation group)
 * @param cells   the cells in run order
 */
public record TimeSegment(String id, String family, MapShape shape, TimedOperation.Group group, int threads,
        boolean core, List<TimeCell> cells) {

    /**
     * Seconds one fork takes: three one-second warm-up and five one-second measurement iterations, and the start.
     */
    static final int FORK_SECONDS = 9;

    /**
     * Seconds the build of a million-entry container adds to a fork.
     */
    static final int HUGE_SETUP_SECONDS = 5;

    /**
     * The key kind of the cells.
     */
    public KeyKind kind() {
        return shape.keyKind();
    }

    /**
     * The estimated wall time of the segment at that many forks per cell.
     */
    public double estimatedSeconds(int forks) {
        double seconds = 0;
        for (final TimeCell cell : cells) {
            seconds += cellCost(cell, forks);
        }
        return seconds;
    }

    /**
     * The estimated seconds of the cell: a JMH cell is {@code forks} forks, a tail cell one child JVM.
     */
    static double cellCost(TimeCell cell, int forks) {
        return TailScenario.ofId(cell.operation()) == null ? (double) forks * cellSeconds(cell)
                : cellSeconds(cell);
    }

    /**
     * The estimated seconds of one fork of the cell (of the child JVM of a tail cell, which takes about as long).
     */
    static int cellSeconds(TimeCell cell) {
        return FORK_SECONDS + (SizeClass.HUGE.name().equals(cell.sizeClass()) ? HUGE_SETUP_SECONDS : 0);
    }
}
