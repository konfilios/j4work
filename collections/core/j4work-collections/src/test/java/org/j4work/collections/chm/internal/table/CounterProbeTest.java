package org.j4work.collections.chm.internal.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;

public class CounterProbeTest {

    private static int referenceXorshift(int p) {
        p ^= p << 13;
        p ^= p >>> 17;
        p ^= p << 5;
        return p;
    }

    private static int onFreshThread(java.util.function.IntSupplier body) throws InterruptedException {
        AtomicInteger result = new AtomicInteger();
        Thread thread = new Thread(() -> result.set(body.getAsInt()));
        thread.start();
        thread.join();
        return result.get();
    }

    @Test
    public void probeIsZeroUntilInitialised() throws Exception {
        assertEquals(0, onFreshThread(CounterProbe::getProbe));
    }

    @Test
    public void localInitGivesNonZeroProbe() throws Exception {
        assertNotEquals(0, onFreshThread(() -> {
            CounterProbe.localInit();
            return CounterProbe.getProbe();
        }));
    }

    @Test
    public void advanceMatchesTheXorshiftAndIsStored() throws Exception {
        for (int seed : new int[] {1, -1, 0x12345678, Integer.MIN_VALUE, 987654321}) {
            int expected = referenceXorshift(seed);
            assertEquals(expected, onFreshThread(() -> CounterProbe.advanceProbe(seed)));
            assertEquals(expected, onFreshThread(() -> {
                CounterProbe.advanceProbe(seed);
                return CounterProbe.getProbe();
            }));
        }
    }

    @Test
    public void probesArePerThread() throws Exception {
        CounterProbe.advanceProbe(12345);
        int mine = CounterProbe.getProbe();
        assertEquals(0, onFreshThread(CounterProbe::getProbe));
        assertEquals(mine, CounterProbe.getProbe());
    }
}
