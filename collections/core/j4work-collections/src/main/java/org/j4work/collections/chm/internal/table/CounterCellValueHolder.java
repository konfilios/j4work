package org.j4work.collections.chm.internal.table;


/**
 * Internal — not API.
 *
 * <p>Holds the counter value of a {@link CounterCell} between its two blocks of padding. See
 * {@link CounterCell}.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> the value is volatile, so {@code CounterCells#sum(ConcurrentHashTable)} sees every completed
 *       add.</li>
 *   <li><b>Write path:</b> updated by compare-and-set only.</li>
 *   <li><b>Memory:</b> 8 bytes plus the padding either side.</li>
 *   <li><b>Ordering:</b> volatile.</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> a counter cell contributes to the sum with whatever value it holds when it is read.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The field is named {@code value}: the compare-and-set handle in {@link CounterCell} looks it up by
 *       name.</li>
 * </ul>
 */
abstract class CounterCellValueHolder extends CounterCellLeadingPadding {
    public volatile long value;
}
