package org.j4work.collections.reference.chm;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Per-thread probe value used by {@link ConcurrentHashMap} to pick a counter cell.
 *
 * <p>The JDK keeps this value in a field of {@link Thread} that only {@code java.base} can reach
 * ({@code ThreadLocalRandom.getProbe()}, {@code advanceProbe()}, {@code localInit()}). Outside
 * {@code java.base} the same contract is provided here with a {@link ThreadLocal}: a thread's
 * probe is {@code 0} until {@link #localInit()} gives it a non-zero value, and
 * {@link #advanceProbe(int)} rehashes it with the same xorshift step as the JDK.
 */
final class CounterProbe {

    private static final ThreadLocal<int[]> PROBE = ThreadLocal.withInitial(() -> new int[1]);

    private CounterProbe() {
    }

    /** Returns the calling thread's probe, {@code 0} if {@link #localInit()} has not run yet. */
    static int getProbe() {
        return PROBE.get()[0];
    }

    /** Gives the calling thread a non-zero random probe. */
    static void localInit() {
        int probe = ThreadLocalRandom.current().nextInt();
        PROBE.get()[0] = probe == 0 ? 1 : probe;
    }

    /** Xorshifts {@code probe}, stores the result as the calling thread's probe and returns it. */
    static int advanceProbe(int probe) {
        probe ^= probe << 13;   // xorshift
        probe ^= probe >>> 17;
        probe ^= probe << 5;
        PROBE.get()[0] = probe;
        return probe;
    }
}
