package org.j4work.collections.chm.internal.table;

/**
 * The outcome of one pass of the contended-add retry loop in {@link ContendedAdd}.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a.</li>
 *   <li><b>Write path:</b> names the three ways a pass can end, instead of three different loop jumps.</li>
 *   <li><b>Memory:</b> three constants.</li>
 *   <li><b>Ordering:</b> n/a.</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>After {@link #ADDED} the delta is in exactly one of base count or a counter cell; after the other two it is
 *       in neither.</li>
 * </ul>
 */
enum AddStep {
    /**
     * The delta has been added; stop.
     */
    ADDED,
    /**
     * Nothing was added; try again with the same probe, because this thread has just changed the shape of the counter
     * cells (created or expanded them, or lost a race to), so its counter cell is worth looking at again before
     * rehashing.
     */
    RETRY_SAME_PROBE,
    /**
     * Nothing was added; rehash the probe, so this thread tries another counter cell, then try again.
     */
    RETRY_NEW_PROBE
}
