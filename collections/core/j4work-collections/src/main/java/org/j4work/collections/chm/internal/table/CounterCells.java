package org.j4work.collections.chm.internal.table;

import org.j4work.collections.chm.internal.bin.TableAccess;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import org.jspecify.annotations.Nullable;

/**
 * The operations on the map's element count: a base counter plus, once threads collide, an array of padded
 * {@link CounterCell}s that threads spread over by {@link CounterProbe}. A specialization of
 * {@code LongAdder}, kept here (rather than using a {@code LongAdder}) so that the contention the base
 * counter observes can decide when to create counter cells.
 *
 * <p>The state lives in three fields of {@link ConcurrentHashTable} ({@code baseCount}, {@code counterCellsLock},
 * {@code counterCells}), not in an object of its own, so that a map costs no more memory than the JDK's; this
 * class only holds the operations, like {@link SizeControl} and {@link TableAccess}.
 *
 * <p>An uncontended add is one compare-and-set on {@code baseCount}. If that fails, or counter cells already
 * exist, the thread adds to its own counter cell; if that also fails, {@link ContendedAdd} grows the counter cells.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a for lookups. {@link #sum(ConcurrentHashTable)} reads the base and every counter cell, so
 *       it is O(counter cells) and can thrash the cache if called often during concurrent adds.</li>
 *   <li><b>Write path:</b> no shared hot spot under contention: each thread adds to a counter cell chosen by its
 *       probe. The resize check is skipped on a contended add unless the bucket already held two or more
 *       nodes, so that few puts pay for reading all counter cells.</li>
 *   <li><b>Memory:</b> 16 bytes in the map when uncontended (the same fields as the JDK's); the counter cells and their
 *       padding only under contention.</li>
 *   <li><b>Ordering:</b> every field is volatile and changed by compare-and-set or under the counter cells lock.</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> {@link #sum(ConcurrentHashTable)} is an estimate under concurrency: it can miss adds in flight,
 *       and can be transiently negative when a removal is counted before its insertion.</li>
 *   <li><b>Resize behaviour:</b> the sum is what the map compares with the resize threshold.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>size() is an estimate under concurrency (sumCount): base plus all counter cells, read without a snapshot.</li>
 *   <li>The counter cells array, when non-null, has a power-of-two length, and is only replaced by one twice as
 *       long (or created with length 2) while the counter cells lock is held.</li>
 *   <li>The counter cells lock ({@code counterCellsLock}) is 0 when free and 1 when held; it is only held for a
 *       few instructions and never across a blocking call.</li>
 * </ul>
 */
final class CounterCells {

    /**
     * Returned by {@link #add} when it did not compute a total the caller could compare with the threshold.
     */
    static final long TOTAL_UNKNOWN = Long.MIN_VALUE;

    /**
     * Length of the counter cells array when it is first created. A power of two.
     */
    static final int INITIAL_CELLS_LENGTH = 2;

    private static final int LOCK_FREE = 0;

    private static final int LOCK_HELD = 1;

    private static final VarHandle BASE_COUNT;

    private static final VarHandle COUNTER_CELLS_LOCK;

    static {
        try {
            final MethodHandles.Lookup lookup = MethodHandles.lookup();
            BASE_COUNT = lookup.findVarHandle(ConcurrentHashTable.class, "baseCount", long.class);
            COUNTER_CELLS_LOCK = lookup.findVarHandle(ConcurrentHashTable.class, "counterCellsLock", int.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private CounterCells() {
    }

    /**
     * Adds {@code delta} to the count of {@code map}.
     *
     * @param map the map that owns the count
     * @param delta the amount to add, negative for a removal
     * @param wantsTotal whether the caller will compare the total with the resize threshold even if the add
     *     was contended, so that reading all counter cells is worth it
     * @return the new total if it is known cheaply (the base counter was updated) or if {@code wantsTotal}
     *     and a counter cell was updated; otherwise {@link #TOTAL_UNKNOWN}, meaning "do not check for a resize"
     */
    static long add(ConcurrentHashTable map, long delta, boolean wantsTotal) {
        @Nullable final CounterCell[] currentCells = map.counterCells; // volatile: read exactly once
        if (currentCells == null) {
            final long base = map.baseCount; // volatile: read exactly once
            final long newBase = base + delta;
            // while there are no counter cells the count lives in baseCount; a lost CAS means contention, so fall
            // through to the striped counter cells
            if (compareAndSetBase(map, base, newBase)) {
                return newBase;
            }
        }
        return addToCell(map, currentCells, delta, wantsTotal);
    }

    private static long addToCell(ConcurrentHashTable map, @Nullable CounterCell @Nullable [] currentCells,
            long delta,
            boolean wantsTotal) {
        final CounterCell cell = cellOfThisThread(currentCells);
        boolean uncontended = true;
        if (cell != null) {
            final long current = cell.value; // volatile: read exactly once
            // one CAS on this thread's own counter cell; failure marks it contended, and ContendedAdd then rehashes or
            // grows the counter cells
            uncontended = cell.compareAndSetValue(current, current + delta);
            if (uncontended) {
                return wantsTotal ? sum(map) : TOTAL_UNKNOWN;
            }
        }
        new ContendedAdd(map, delta, uncontended).run();
        return TOTAL_UNKNOWN;
    }

    @Nullable
    private static CounterCell cellOfThisThread(@Nullable CounterCell @Nullable [] currentCells) {
        if (currentCells == null || currentCells.length == 0) {
            return null;
        }
        return currentCells[cellIndex(CounterProbe.getProbe(), currentCells.length)];
    }

    /**
     * Returns the index in a counter cells array of the given length for a probe.
     */
    static int cellIndex(int probe, int cellsLength) {
        return CounterProbe.slotOf(probe, cellsLength);
    }

    /**
     * Returns the count of {@code map}: the base plus every counter cell. Not a snapshot, see the class comment.
     */
    static long sum(ConcurrentHashTable map) {
        @Nullable final CounterCell[] currentCells = map.counterCells; // volatile: read exactly once
        long total = map.baseCount;
        if (currentCells != null) {
            for (final CounterCell cell : currentCells) {
                if (cell != null) {
                    total += cell.value;
                }
            }
        }
        return total;
    }

    // The primitives that ContendedAdd builds the slow path from.

    /**
     * Returns whether the counter cells array of {@code map} is no longer {@code expected} (identity; may be null).
     */
    static boolean cellsDiffer(ConcurrentHashTable map, @Nullable CounterCell @Nullable [] expected) {
        return map.counterCells != expected;
    }

    /**
     * Sets the base counter to {@code updated} if it is {@code expected}.
     */
    static boolean compareAndSetBase(ConcurrentHashTable map, long expected, long updated) {
        // baseCount is the uncontended fast path of the striped counter; the total is baseCount plus all counter cells
        return BASE_COUNT.compareAndSet(map, expected, updated);
    }

    /**
     * Returns whether the counter cells lock is free (volatile read).
     */
    static boolean isCellsLockFree(ConcurrentHashTable map) {
        return map.counterCellsLock == LOCK_FREE;
    }

    /**
     * Takes the counter cells lock if it is free; returns whether it was taken.
     */
    static boolean tryLockCells(ConcurrentHashTable map) {
        // counterCellsLock is a spin lock guarding creation and growth of the counter cell array, never the increments
        // themselves
        return COUNTER_CELLS_LOCK.compareAndSet(map, LOCK_FREE, LOCK_HELD);
    }

    /**
     * Releases the counter cells lock; the caller holds it.
     */
    static void unlockCells(ConcurrentHashTable map) {
        map.counterCellsLock = LOCK_FREE;
    }
}
