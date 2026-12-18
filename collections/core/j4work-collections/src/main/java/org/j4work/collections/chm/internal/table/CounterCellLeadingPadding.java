package org.j4work.collections.chm.internal.table;


/**
 * Internal — not API.
 *
 * <p>Eight unused longs (64 bytes) placed <em>before</em> the counter value, so that two counter cells never
 * share a cache line with each other's value. See {@link CounterCell}.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a.</li>
 *   <li><b>Write path:</b> avoids false sharing between counter cells updated by different threads.</li>
 *   <li><b>Memory:</b> 64 bytes of padding per counter cell: the price of not thrashing a cache line.</li>
 *   <li><b>Ordering:</b> n/a (the fields are never read or written).</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> n/a.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>It is a separate superclass because the JVM lays out superclass fields first and may reorder the
 *       fields of one class: only the hierarchy guarantees the value stays in the middle.</li>
 * </ul>
 */
abstract class CounterCellLeadingPadding {
    long before0;
    long before1;
    long before2;
    long before3;
    long before4;
    long before5;
    long before6;
    long before7;
}
