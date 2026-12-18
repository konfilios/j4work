package org.j4work.collections.measurement.format;

import java.util.List;

/**
 * The scenarios of the tail-latency recorder ({@code TailLatencyRun}): what is timed operation by operation, and at
 * which size classes it is worth a chart. A resize shows up only when a container grows, so the growth scenario is the
 * one that reads the radar's tail axis; the steady scenarios give the percentiles of an operation on a full container.
 *
 * <p>The three scenarios "under snapshots" time what their namesake times while other threads work on the same
 * container: a snapshotter that takes a snapshot, drops it and parks, and, for the four-thread one, three untimed
 * writers. They exist only for the rows that take a snapshot ({@link #requiresSnapshot()}), and for such a row they
 * answer what a write costs while a reader keeps freezing the structure under it.
 */
public enum TailScenario {

    /**
     * Every put of a build from empty to the class's size: the resizes are in it.
     */
    GROWTH("tailGrowth", Shape.GROWTH, 0, false, List.of(SizeClass.MEDIUM, SizeClass.LARGE, SizeClass.HUGE)),
    /**
     * The dependent lookup chain of the full container, every lookup timed.
     */
    STEADY_LOOKUP("tailSteadyLookup", Shape.LOOKUP, 0, false, List.of(SizeClass.LARGE, SizeClass.HUGE)),
    /**
     * The put-and-remove pair on the full container, every pair timed.
     */
    STEADY_CHURN("tailSteadyChurn", Shape.CHURN, 0, false, List.of(SizeClass.LARGE, SizeClass.HUGE)),
    /**
     * As {@link #GROWTH}, while a snapshotter takes snapshots of the growing container.
     */
    GROWTH_UNDER_SNAPSHOTS("tailGrowthUnderSnapshots", Shape.GROWTH, 0, true,
            List.of(SizeClass.MEDIUM, SizeClass.LARGE, SizeClass.HUGE)),
    /**
     * As {@link #STEADY_CHURN}, while a snapshotter takes snapshots of the container.
     */
    CHURN_UNDER_SNAPSHOTS("tailChurnUnderSnapshots", Shape.CHURN, 0, true,
            List.of(SizeClass.LARGE, SizeClass.HUGE)),
    /**
     * As {@link #CHURN_UNDER_SNAPSHOTS}, with three untimed writers doing the same churn on disjoint keys.
     */
    CHURN_UNDER_SNAPSHOTS_4W("tailChurnUnderSnapshots4W", Shape.CHURN, 3, true,
            List.of(SizeClass.LARGE, SizeClass.HUGE));

    /**
     * What the timed thread does.
     */
    public enum Shape {
        /**
         * Puts into an empty container up to the class's size.
         */
        GROWTH,
        /**
         * Dependent lookups on the full container.
         */
        LOOKUP,
        /**
         * Put-and-remove pairs on the full container.
         */
        CHURN
    }

    private final String id;
    private final Shape shape;
    private final int writers;
    private final boolean snapshotter;
    private final List<SizeClass> sizeClasses;

    TailScenario(String id, Shape shape, int writers, boolean snapshotter, List<SizeClass> sizeClasses) {
        this.id = id;
        this.shape = shape;
        this.writers = writers;
        this.snapshotter = snapshotter;
        this.sizeClasses = sizeClasses;
    }

    /**
     * The operation name in a cell key.
     */
    public String id() {
        return id;
    }

    /**
     * The size classes the scenario runs at.
     */
    public List<SizeClass> sizeClasses() {
        return sizeClasses;
    }

    /**
     * What the timed thread does.
     */
    public Shape shape() {
        return shape;
    }

    /**
     * Whether the timed thread builds the container from empty, so the run's slowest put is the score.
     */
    public boolean growth() {
        return shape == Shape.GROWTH;
    }

    /**
     * Whether a snapshotter thread takes snapshots of the container beside the timed thread.
     */
    public boolean snapshotter() {
        return snapshotter;
    }

    /**
     * The untimed writers beside the timed thread, each doing the churn of the timed thread on keys of its own.
     */
    public int writers() {
        return writers;
    }

    /**
     * The threads that run beside the timed thread while the scenario is timed: its untimed writers, plus the
     * snapshotter when it has one. They load the host as much as the timed thread does.
     */
    public int companionThreads() {
        return writers + (snapshotter ? 1 : 0);
    }

    /**
     * Whether only the rows with an O(1) snapshot have the cell; the other rows have none, not a failed one.
     */
    public boolean requiresSnapshot() {
        return snapshotter;
    }

    /**
     * The scenario whose id is this, or null when the operation is a JMH method.
     */
    public static TailScenario ofId(String id) {
        for (final TailScenario scenario : values()) {
            if (scenario.id.equals(id)) {
                return scenario;
            }
        }
        return null;
    }
}
