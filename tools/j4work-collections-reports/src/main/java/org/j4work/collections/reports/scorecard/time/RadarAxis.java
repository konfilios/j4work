package org.j4work.collections.reports.scorecard.time;

/**
 * The seven axes of the radar chart, clockwise from the top, with the cells each one reads. A measured axis is scaled
 * against the best structure on the chart on a logarithmic scale ({@link RadarScale}); the categorical axis is a tested
 * fact placed on three rings; an axis that was not measured for a structure is a gap.
 */
public enum RadarAxis {

    LOOKUP("lookup speed", false, false, "the time of a lookup of a present key, one thread: getHit for maps, "
            + "containsHit for sets, nanoseconds per operation"),
    UPDATE("update speed", false, false, "the time of an insert of an absent key followed by its removal, one "
            + "thread (putNewChurn), nanoseconds per pair"),
    BYTES("bytes per entry", false, false, "structure bytes (object keys) or total bytes (int and long keys) of the "
            + "container at the size class, divided by its entries, default header model"),
    RETENTION("memory given back after removal", false, false, "structure bytes after clear() from the size class, as "
            + "a multiple of the same structure's bytes when empty (1 is everything given back)"),
    THREADS("scaling 1 to 4 threads", true, false, "four times the one-thread time of the mixed operation (nine "
            + "lookups to one write) divided by its four-thread time: 4 is perfect, below 1 is slower in total"),
    ITERATION("iteration consistency", false, true, "what an iterator promises when its container is modified: "
            + "snapshot, weakly consistent or fail-fast (a tested or quoted fact, three rings)"),
    TAIL("tail latency", false, false, "the slowest put while the container grows from empty to the size class, the "
            + "median over the recorded runs of each run's maximum, nanoseconds");

    private final String label;
    private final boolean higherIsBetter;
    private final boolean categorical;
    private final String reads;

    RadarAxis(String label, boolean higherIsBetter, boolean categorical, String reads) {
        this.label = label;
        this.higherIsBetter = higherIsBetter;
        this.categorical = categorical;
        this.reads = reads;
    }

    /**
     * The name printed on the chart.
     */
    public String label() {
        return label;
    }

    /**
     * Whether a larger value is better (only the thread scaling).
     */
    public boolean higherIsBetter() {
        return higherIsBetter;
    }

    /**
     * Whether the axis is a categorical fact on rings, not a measured value on the logarithmic scale.
     */
    public boolean categorical() {
        return categorical;
    }

    /**
     * The cells the axis reads and what it does with them, as printed on the page.
     */
    public String reads() {
        return reads;
    }
}
