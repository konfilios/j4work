package org.j4work.collections.chm.internal.table;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * Internal — not API.
 *
 * <p>One slot of the striped counter: a long that threads add to by compare-and-set, padded onto its own
 * cache lines. Adapted from {@code LongAdder} and {@code Striped64}; see their documentation for the
 * technique.
 *
 * <p>Outside {@code java.base} the JVM ignores {@code @Contended}, which is what the JDK uses to pad the
 * counter cell, so the padding is explicit: {@link CounterCellLeadingPadding} (8 longs), then
 * {@link CounterCellValueHolder} (the value), then 8 longs here. {@code CounterCellLayoutTest} checks the
 * resulting layout with JOL.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (only {@code CounterCells#sum(ConcurrentHashTable)} reads it).</li>
 *   <li><b>Write path:</b> a compare-and-set on the value; a failed CAS is the contention signal that makes
 *       {@code CounterCells} add more counter cells.</li>
 *   <li><b>Memory:</b> at least 128 bytes per counter cell; counter cells exist only under contention and never more
 *       than the number of processors rounded up to a power of two.</li>
 *   <li><b>Ordering:</b> volatile compare-and-set.</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> the map's size is the base count plus the sum of the counter cell values, so it is an
 *       estimate while adds are in flight.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>The value sits at least one cache line (64 bytes) from either end of the object.</li>
 * </ul>
 */
final class CounterCell extends CounterCellValueHolder {

    private static final VarHandle VALUE;

    static {
        try {
            VALUE = MethodHandles.lookup().findVarHandle(CounterCell.class, "value", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    long after0;
    long after1;
    long after2;
    long after3;
    long after4;
    long after5;
    long after6;
    long after7;

    public CounterCell(long initialValue) {
        value = initialValue;
    }

    /**
     * Atomically sets the value to {@code updated} if it is {@code expected}.
     */
    public boolean compareAndSetValue(long expected, long updated) {
        // CAS on the counter cell's volatile value; the counter cell is padded so counter cells updated by different
        // threads do not share a cache line
        return VALUE.compareAndSet(this, expected, updated);
    }
}
