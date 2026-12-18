package org.j4work.collections.chm.internal.table;


/**
 * Internal — not API.
 *
 * <p>The number of processors, read once, that bounds two sizing decisions: how many counter cells are worth
 * having ({@code CounterCells}) and how finely a resize is divided ({@code ResizeTransfer}).
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a.</li>
 *   <li><b>Write path:</b> n/a.</li>
 *   <li><b>Memory:</b> one static int.</li>
 *   <li><b>Ordering:</b> n/a (immutable after class initialization).</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> a stride of buckets per resizer thread is derived from it.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>{@link #AVAILABLE} is at least 1 and does not change while the JVM runs (a later change of the
 *       processor count is ignored, which only affects tuning, never correctness).</li>
 * </ul>
 */
final class CpuCount {

    /**
     * The number of processors available to the JVM when this class was initialized.
     */
    public static final int AVAILABLE = Runtime.getRuntime().availableProcessors();

    private CpuCount() {
    }
}
