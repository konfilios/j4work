package org.j4work.collections.measurement.format;


/**
 * The size classes of the evaluation framework (docs/measurements/scorecard/size-classes.md). Each class is measured at
 * the upper edge of its range, the worst case of the class: the container is filled with exactly {@link #fillLevel()}
 * entries. What a container retains after {@code clear()} is not a size class; see {@code ClearedFrom}.
 */
public enum SizeClass {
    EMPTY(0),
    ONE(1),
    TINY(4),
    SMALL(16),
    MEDIUM(256),
    LARGE(65_536),
    HUGE(1_048_576);

    private final int fillLevel;

    SizeClass(int fillLevel) {
        this.fillLevel = fillLevel;
    }

    /**
     * The entry count the container holds when it is measured.
     */
    public int fillLevel() {
        return fillLevel;
    }

    /**
     * True for the classes whose cells enter the least-squares fit of intercept and slope.
     */
    public boolean entersFit() {
        return fillLevel > 0;
    }
}
