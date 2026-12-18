package org.j4work.collections.measurement.format;

/**
 * The load rule of the time scorecard: the recorder waits until the one-minute load is at most
 * {@link #QUIET_LOAD_BEFORE} before a segment, and the merge marks a segment that does not meet the rule as not
 * assessed. The two sides read the bounds here, and the pages print {@link #ASSESSED_RULE}.
 */
public final class LoadRule {

    /**
     * The one-minute load before a segment above which it is not assessed.
     */
    public static final double QUIET_LOAD_BEFORE = 1.0;

    /**
     * The load, above the segment's own threads, that the highest load and the load after may reach.
     */
    public static final double FOREIGN_LOAD_ALLOWANCE = 1.5;

    /**
     * The load rule of the time scorecard in one sentence, for the pages that print it: the readers of a page see the
     * rule that the merge applies.
     */
    public static final String ASSESSED_RULE = "A segment is assessed when the one-minute load before it is at most "
            + QUIET_LOAD_BEFORE + " and its highest load and its load after are at most its own threads plus "
            + FOREIGN_LOAD_ALLOWANCE + ", where the own threads are the most that run at once for a cell of the "
            + "segment file, so that a tail scenario counts its untimed writers and its snapshotter as well, and "
            + "a load before above " + QUIET_LOAD_BEFORE + " makes the segment not assessed even though it can be "
            + "the previous segment's own decaying load, which the recorded readings cannot tell apart from "
            + "another program.";

    private LoadRule() {
    }
}
