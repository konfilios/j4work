package org.j4work.collections.chm.internal.table;

import java.util.Arrays;
import org.jspecify.annotations.Nullable;

/**
 * The slow path of {@link CounterCells#add}: one thread's attempt to add a delta when the cheap ways (the
 * base counter, its own counter cell) have failed. It creates the counter cells, creates a missing counter cell, or
 * doubles the counter cells (up to the processor count) when threads keep colliding, rehashing the thread's probe
 * between passes. See {@code LongAdder} / {@code Striped64} for the technique.
 *
 * <p>One instance lives for one slow add and belongs to one thread; its fields are the state that survives
 * from pass to pass of the retry loop.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a.</li>
 *   <li><b>Write path:</b> may spin, but only on compare-and-set failures and on the counter cells lock, which is
 *       held for a few instructions; counter cell growth is damped by requiring two consecutive collisions.</li>
 *   <li><b>Memory:</b> a short-lived object per contended add; the counter cells it creates are permanent.</li>
 *   <li><b>Ordering:</b> reads the volatile counter cells and lock once per decision and re-validates under the
 *       lock.</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> every pass either adds the delta exactly once or adds nothing.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>Counter cells are created and the array is replaced only while holding the counter cells lock, after
 *       re-checking under the lock that the array is still the one that was read.</li>
 *   <li>The counter cells array only ever grows, by doubling, and never beyond the first power of two at or above
 *       the processor count.</li>
 *   <li>The lock is always released in a {@code finally} block.</li>
 * </ul>
 */
final class ContendedAdd {

    private final ConcurrentHashTable owner;
    private final long delta;
    private int probe;
    /**
     * Whether the previous counter cell was already occupied when this thread last collided (damps growth).
     */
    private boolean collided;
    /**
     * False when the caller's CAS on its counter cell already failed: skip one retry on that counter cell.
     */
    private boolean wasUncontended;

    ContendedAdd(ConcurrentHashTable owner, long delta, boolean wasUncontended) {
        this.owner = owner;
        this.delta = delta;
        this.wasUncontended = wasUncontended;
    }

    /**
     * Adds the delta, retrying until it has been added.
     */
    void run() {
        initializeProbe();
        boolean added = false;
        while (!added) {
            final AddStep step = attempt();
            if (step == AddStep.RETRY_NEW_PROBE) {
                probe = CounterProbe.advanceProbe(probe);
            }
            added = step == AddStep.ADDED;
        }
    }

    private void initializeProbe() {
        probe = CounterProbe.getProbe();
        if (probe == 0) {
            CounterProbe.localInit(); // force initialization
            probe = CounterProbe.getProbe();
            wasUncontended = true;
        }
    }

    private AddStep attempt() {
        @Nullable final CounterCell[] cells = owner.counterCells; // volatile: read exactly once per pass
        if (cells != null && cells.length > 0) {
            return attemptWithCells(cells);
        }
        // no counter cells yet: create them under the counter cells lock unless another thread already did, else fall
        // back on baseCount
        if (CounterCells.isCellsLockFree(owner) && !CounterCells.cellsDiffer(owner,
        cells) && CounterCells.tryLockCells(owner)) {
            return createCells(cells);
        }
        final long base = owner.baseCount; // volatile: read exactly once
        if (CounterCells.compareAndSetBase(owner, base, base + delta)) {
            return AddStep.ADDED; // fall back on the base counter
        }
        return AddStep.RETRY_SAME_PROBE;
    }

    private AddStep attemptWithCells(@Nullable CounterCell[] cells) {
        final int length = cells.length;
        final CounterCell cell = cells[CounterCells.cellIndex(probe, length)];
        if (cell == null) {
            return fillEmptySlot();
        }
        if (!wasUncontended) {
            wasUncontended = true; // the CAS on this counter cell is already known to have failed: rehash first
            return AddStep.RETRY_NEW_PROBE;
        }
        final long current = cell.value; // volatile: read exactly once
        // increments go to a counter cell by CAS on its volatile value; which counter cell receives a delta does not
        // matter because the total is the sum of all counter cells and baseCount
        if (cell.compareAndSetValue(current, current + delta)) {
            return AddStep.ADDED;
        }
        return handleCollision(cells, length);
    }

    /**
     * The counter cell at this thread's index does not exist yet: create it under the counter cells lock.
     */
    private AddStep fillEmptySlot() {
        if (CounterCells.isCellsLockFree(owner)) {
            final CounterCell fresh = new CounterCell(delta); // optimistic create, before taking the lock
            if (CounterCells.isCellsLockFree(owner) && CounterCells.tryLockCells(owner)) {
                return placeUnderLock(fresh) ? AddStep.ADDED : AddStep.RETRY_SAME_PROBE;
            }
        }
        collided = false;
        return AddStep.RETRY_NEW_PROBE;
    }

    /**
     * Stores {@code fresh} in this thread's slot if the slot is still empty. Holds, then releases, the lock.
     */
    private boolean placeUnderLock(CounterCell fresh) {
        try {
            @Nullable final CounterCell[] current = owner.counterCells; // re-check under the lock
            if (current == null || current.length == 0) {
                return false;
            }
            final int index = CounterCells.cellIndex(probe, current.length);
            if (current[index] != null) {
                return false; // the slot is now occupied
            }
            current[index] = fresh;
            return true;
        } finally {
            CounterCells.unlockCells(owner);
        }
    }

    /**
     * The CAS on an existing counter cell failed: decide whether to rehash or to grow the counter cells.
     */
    private AddStep handleCollision(@Nullable CounterCell[] cells, int length) {
        if (CounterCells.cellsDiffer(owner, cells) || length >= CpuCount.AVAILABLE) {
            collided = false; // the counter cells are stale, or already as many as there are processors
            return AddStep.RETRY_NEW_PROBE;
        }
        if (!collided) {
            collided = true;
            return AddStep.RETRY_NEW_PROBE;
        }
        if (CounterCells.isCellsLockFree(owner) && CounterCells.tryLockCells(owner)) {
            expandCells(cells, length);
            collided = false;
            return AddStep.RETRY_SAME_PROBE; // retry with the expanded counter cells
        }
        return AddStep.RETRY_NEW_PROBE;
    }

    /**
     * Doubles the counter cells unless another thread replaced them. Holds, then releases, the lock.
     */
    private void expandCells(@Nullable CounterCell[] cells, int length) {
        try {
            if (!CounterCells.cellsDiffer(owner, cells)) {
                owner.counterCells = Arrays.copyOf(cells, length * 2);
            }
        } finally {
            CounterCells.unlockCells(owner);
        }
    }

    /**
     * There are no counter cells yet: create them, containing the delta. Holds, then releases, the lock.
     */
    private AddStep createCells(@Nullable CounterCell @Nullable [] seenCells) {
        boolean created = false;
        try {
            if (!CounterCells.cellsDiffer(owner, seenCells)) {
                final CounterCell[] newCells = new CounterCell[CounterCells.INITIAL_CELLS_LENGTH];
                newCells[CounterCells.cellIndex(probe, newCells.length)] = new CounterCell(delta);
                owner.counterCells = newCells;
                created = true;
            }
        } finally {
            CounterCells.unlockCells(owner);
        }
        return created ? AddStep.ADDED : AddStep.RETRY_SAME_PROBE;
    }
}
