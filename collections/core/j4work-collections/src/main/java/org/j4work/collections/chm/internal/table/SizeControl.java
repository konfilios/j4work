package org.j4work.collections.chm.internal.table;

import org.j4work.collections.chm.TablePolicy;

/**
 * Encoding of the map's {@code sizeControl} field, one {@code int} that says in which of four states the
 * table is.
 *
 * <table>
 *   <caption>The four states of sizeControl</caption>
 *   <tr><th>state</th><th>value</th><th>meaning</th></tr>
 *   <tr><td>not yet allocated</td><td>&gt;= 0 (table is null)</td>
 *       <td>the initial capacity to allocate, or 0 for the policy's initial table length</td></tr>
 *   <tr><td>initializing</td><td>{@link #SIZE_CONTROL_INITIALIZING} (-1)</td>
 *       <td>one thread holds the table exclusively: it allocates the table, or starts a resize</td></tr>
 *   <tr><td>resizing</td><td>&lt; -1</td>
 *       <td>high bits: {@link #resizeStamp(int)} of the old table length shifted left by
 *           {@link #RESIZE_STAMP_SHIFT}; low bits: the number of threads transferring, plus one</td></tr>
 *   <tr><td>steady</td><td>&gt;= 0 (table exists)</td>
 *       <td>the element count at which the table must grow: {@link #resizeThreshold(int, float)}</td></tr>
 * </table>
 *
 * <p>A negative value always means "someone is initializing or resizing". The resize stamp makes the
 * value unique to one growth step (the table length determines it), so a thread that read a stale
 * negative value cannot join the wrong resize: its compare-and-set fails.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a (lookups never read it).</li>
 *   <li><b>Write path:</b> one volatile int doubles as initialization lock, resize generation, helper
 *       counter and threshold, so a compare-and-set on it is the only synchronization the resize
 *       protocol needs; the price is that its meaning must be decoded here.</li>
 *   <li><b>Memory:</b> 4 bytes per map.</li>
 *   <li><b>Ordering:</b> volatile; it is read once per decision into a local.</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> n/a ({@link CounterCells} owns the count; this holds only the threshold it is
 *       compared with).</li>
 *   <li><b>Resize behaviour:</b> the first resizer installs the shifted stamp plus 2 (one resizer), each
 *       helper adds one, each thread that runs out of buckets subtracts one. The thread that finds the
 *       shifted stamp plus 2 before its subtraction is the last: it sweeps the table once more and then
 *       commits the new table and threshold.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>sizeControl negative = initializing or resizing; in the resizing case the resize stamp is in the
 *       high bits and the resizer count in the low bits.</li>
 *   <li>The stamp has its top stamp bit set, so every resizing value is negative.</li>
 *   <li>Resizers never exceed {@link #MAX_RESIZERS}, so the count never overflows into the stamp.</li>
 * </ul>
 */
final class SizeControl {

    /**
     * sizeControl while one thread holds the table exclusively: it is allocating the first table (or a presized one),
     * or it has just won the right to start a resize and is publishing the next table. No thread can join this value,
     * because a join is a compare-and-set from a resizing value ({@code < -1}), and no start or allocation can win
     * from it, because each needs a non-negative value. The name is the one it has always had, from the first
     * allocation; the role is the exclusive hold, and the value of {@code table} changes only while it is held or by
     * the last counted resizer.
     */
    static final int SIZE_CONTROL_INITIALIZING = -1;

    /**
     * Number of bits of sizeControl that hold the resize stamp. At least 6 for 32-bit arrays.
     */
    static final int RESIZE_STAMP_BITS = 16;

    /**
     * Left shift that moves a resize stamp into the high bits of sizeControl.
     */
    static final int RESIZE_STAMP_SHIFT = Integer.SIZE - RESIZE_STAMP_BITS;

    /**
     * Largest number of threads that can take part in one resize; the count must fit the low bits.
     */
    static final int MAX_RESIZERS = (1 << (Integer.SIZE - RESIZE_STAMP_BITS)) - 1;

    /**
     * Added to the shifted stamp by the thread that starts a resize: the resizer count is stored plus
     * one, so that "stamp, no resizers left" is distinguishable from the initial value.
     */
    static final int FIRST_RESIZER_OFFSET = 2;

    /**
     * Added to the shifted stamp when the last resizer has finished its sweep.
     */
    static final int LAST_RESIZER_OFFSET = 1;

    private SizeControl() {
    }

    /**
     * Returns whether {@code sizeControl} says a thread is allocating the table.
     */
    static boolean isInitializing(int sizeControl) {
        return sizeControl == SIZE_CONTROL_INITIALIZING;
    }

    /**
     * Returns whether {@code sizeControl} says that a thread is initializing or resizing the table.
     */
    static boolean isTableBusy(int sizeControl) {
        return sizeControl < 0;
    }

    /**
     * Returns whether {@code sizeControl} says a resize is in progress.
     */
    static boolean isResizing(int sizeControl) {
        return sizeControl < SIZE_CONTROL_INITIALIZING;
    }

    /**
     * Returns the capacity to allocate when the table is first created.
     *
     * @param sizeControl the value read while the table is null: the requested capacity, or 0 if none
     * @param initialTableLength the {@linkplain TablePolicy#initialTableLength() initial table length} of the table's
     *     policy, used only when no capacity was requested
     */
    static int pendingInitialCapacity(int sizeControl, int initialTableLength) {
        return sizeControl > 0 ? sizeControl : initialTableLength;
    }

    /**
     * Returns the element count at which a table of {@code tableLength} buckets grows: the length times the growth load
     * factor of the table's policy, rounded up. For the default factor of 0.75 and a table length that is a power of
     * two this is {@code tableLength - tableLength / 4}, the JDK's threshold, also for the lengths 1 and 2.
     *
     * @param tableLength the table length, a power of two
     * @param growthLoadFactor the growth load factor of the table's {@link TablePolicy}
     */
    static int resizeThreshold(int tableLength, float growthLoadFactor) {
        // rounded up so that a table of one or two buckets still holds an element before it grows; the product is
        // exact in a double for the factor 0.75f and every power of two, so the result for the default policy is the
        // JDK's
        return (int) Math.ceil(tableLength * (double) growthLoadFactor);
    }

    /**
     * Returns the stamp that identifies the growth step from a table of {@code tableLength} buckets.
     * It is the number of leading zeros of the length (a function of the length) with the stamp's top
     * bit set, so shifted into sizeControl it is always negative.
     */
    static int resizeStamp(int tableLength) {
        return Integer.numberOfLeadingZeros(tableLength) | (1 << (RESIZE_STAMP_BITS - 1));
    }

    /**
     * Returns the stamp of {@code tableLength} already shifted into the high bits of sizeControl.
     */
    static int shiftedResizeStamp(int tableLength) {
        return resizeStamp(tableLength) << RESIZE_STAMP_SHIFT;
    }

    /**
     * Returns sizeControl as set by the thread that starts a resize of a table of {@code tableLength}.
     */
    static int firstResizerValue(int tableLength) {
        return shiftedResizeStamp(tableLength) + FIRST_RESIZER_OFFSET;
    }

    /**
     * Returns whether a thread may not join the state {@code sizeControl} describes: it is not a resizing value (the
     * table is steady, being allocated, or held exclusively while a resize is being started), or the resizer count is
     * at its maximum, or all resizers but the finisher have left. It is decided from the resizer count in the low bits
     * alone: a thread compares no stamp made from a table length it read earlier, because after a table has shrunk and
     * grown again the same stamp can belong to a different table, so a length read earlier proves nothing.
     */
    static boolean isResizeFull(int sizeControl) {
        if (!isResizing(sizeControl)) {
            return true;
        }
        final int resizerCount = sizeControl & MAX_RESIZERS;
        return resizerCount == MAX_RESIZERS || resizerCount == LAST_RESIZER_OFFSET;
    }

    /**
     * Returns whether the thread that has just subtracted itself from the resizer count was the last
     * resizer: before the subtraction sizeControl was the shifted stamp plus {@link #FIRST_RESIZER_OFFSET},
     * the value for exactly one resizer.
     *
     * @param sizeControlBeforeLeaving the value the subtraction was applied to
     * @param tableLength the length of the table being transferred (the old table)
     */
    static boolean isLastResizerLeaving(int sizeControlBeforeLeaving, int tableLength) {
        return sizeControlBeforeLeaving - FIRST_RESIZER_OFFSET == shiftedResizeStamp(tableLength);
    }

    /**
     * Returns the smallest power of two that is at least {@code requestedCapacity}, or {@code maximum} if that is
     * larger; 1 for a request of 0 or 1. The same bit smearing as Hacker's Delight, section 3.2: the number of
     * leading zeros of {@code requestedCapacity - 1} says how many low bits are needed, and the all-ones mask of
     * that many bits plus one is the power of two.
     *
     * @param requestedCapacity the desired capacity, not negative
     * @param maximum the largest table length, a power of two
     */
    static int roundUpToPowerOfTwo(int requestedCapacity, int maximum) {
        final int mask = -1 >>> Integer.numberOfLeadingZeros(requestedCapacity - 1);
        if (mask < 0) {
            return 1; // requestedCapacity - 1 is negative (a request of 0): the shift above did not narrow the mask
        }
        return mask >= maximum ? maximum : mask + 1;
    }
}
