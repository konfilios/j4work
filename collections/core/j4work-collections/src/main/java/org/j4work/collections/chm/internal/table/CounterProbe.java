package org.j4work.collections.chm.internal.table;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Internal — not API.
 *
 * <p>A per-thread hash that chooses which {@link CounterCell} a thread adds to.
 *
 * <p>The JDK keeps this value in a field of {@code Thread}; outside {@code java.base} it lives in a
 * {@code ThreadLocal}. It is 0 until {@link #localInit()} gives the thread a non-zero random value, and
 * {@link #advanceProbe(int)} rehashes it with a xorshift step when a thread collides with another on a counter cell.
 *
 * <p><b>Trade-offs.</b>
 * <ul>
 *   <li><b>Read path:</b> n/a.</li>
 *   <li><b>Write path:</b> a {@code ThreadLocal} lookup is slower than the JDK's field read; it is paid only
 *       on the contended path (counter cells exist, or the base-count CAS failed).</li>
 *   <li><b>Memory:</b> one {@code int[1]} per thread that ever adds contended.</li>
 *   <li><b>Ordering:</b> thread-confined; no synchronization needed.</li>
 *   <li><b>Iteration consistency:</b> n/a.</li>
 *   <li><b>size():</b> it only spreads threads over counter cells; it does not change the count.</li>
 *   <li><b>Resize behaviour:</b> n/a.</li>
 * </ul>
 *
 * <p><b>Invariants.</b>
 * <ul>
 *   <li>A stored probe is never 0 once initialized: the xorshift step maps non-zero to non-zero.</li>
 * </ul>
 */
final class CounterProbe {

    /**
     * First left shift of the 32-bit xorshift generator (Marsaglia 2003, triple 13, 17, 5).
     */
    private static final int XORSHIFT_LEFT_FIRST = 13;

    /**
     * Right shift of the 32-bit xorshift generator.
     */
    private static final int XORSHIFT_RIGHT = 17;

    /**
     * Second left shift of the 32-bit xorshift generator.
     */
    private static final int XORSHIFT_LEFT_SECOND = 5;

    private static final ThreadLocal<int[]> PROBE = ThreadLocal.withInitial(() -> new int[1]);

    private CounterProbe() {
    }

    /**
     * Returns the calling thread's probe, {@code 0} if {@link #localInit()} has not run yet.
     */
    public static int getProbe() {
        return PROBE.get()[0];
    }

    /**
     * Returns the slot of {@code probe} in an array of {@code length} counter cells: the low bits of the probe, which
     * are uniformly random, selected by the mask {@code length - 1}.
     *
     * @param probe a thread's probe
     * @param length the number of counter cells, a power of two
     */
    public static int slotOf(int probe, int length) {
        return (length - 1) & probe;
    }

    /**
     * Gives the calling thread a non-zero random probe.
     */
    public static void localInit() {
        final int probe = ThreadLocalRandom.current().nextInt();
        PROBE.get()[0] = probe == 0 ? 1 : probe;
    }

    /**
     * Xorshifts {@code probe}, stores the result as the calling thread's probe and returns it.
     */
    public static int advanceProbe(int probe) {
        int step = probe;
        step ^= step << XORSHIFT_LEFT_FIRST;
        step ^= step >>> XORSHIFT_RIGHT;
        step ^= step << XORSHIFT_LEFT_SECOND;
        PROBE.get()[0] = step;
        return step;
    }
}
