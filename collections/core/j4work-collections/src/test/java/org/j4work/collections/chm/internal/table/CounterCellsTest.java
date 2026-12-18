package org.j4work.collections.chm.internal.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.j4work.collections.chm.generic.map.MapSibling;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ConcurrentMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/**
 * The striped counter adds exactly, however many threads collide, and reports totals as documented.
 */
@RunWith(Parameterized.class)
public class CounterCellsTest {

    @Parameters(name = "{0}")
    public static List<MapSibling> siblings() {
        return List.of(MapSibling.values());
    }

    private final MapSibling sibling;

    public CounterCellsTest(MapSibling sibling) {
        this.sibling = sibling;
    }

    @Test
    public void uncontendedAddReturnsTheNewTotalWhateverWantsTotalSays() {
        ConcurrentMap<String, String> counter = sibling.create();
        assertEquals(1L, CounterCells.add(TableProbe.core(counter), 1L, false));
        assertEquals(3L, CounterCells.add(TableProbe.core(counter), 2L, true));
        assertEquals(3L, CounterCells.sum(TableProbe.core(counter)));
    }

    @Test
    public void negativeDeltasSubtract() {
        ConcurrentMap<String, String> counter = sibling.create();
        CounterCells.add(TableProbe.core(counter), 5L, false);
        CounterCells.add(TableProbe.core(counter), -2L, false);
        assertEquals(3L, CounterCells.sum(TableProbe.core(counter)));
    }

    @Test
    public void contendedAddsFromManyThreadsSumExactly() throws InterruptedException {
        int threads = 16;
        int addsPerThread = 200_000;
        ConcurrentMap<String, String> counter = sibling.create();
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> workers = new ArrayList<>();
        for (int worker = 0; worker < threads; worker++) {
            Thread thread = new Thread(() -> {
                await(start);
                for (int add = 0; add < addsPerThread; add++) {
                    CounterCells.add(TableProbe.core(counter), 1L, false);
                }
            });
            workers.add(thread);
            thread.start();
        }
        start.countDown();
        for (Thread worker : workers) {
            worker.join();
        }
        assertEquals((long) threads * addsPerThread, CounterCells.sum(TableProbe.core(counter)));
    }

    @Test
    public void contentionCreatesCellsWithinTheProcessorBound() throws InterruptedException {
        ConcurrentMap<String, String> counter = sibling.create();
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> workers = new ArrayList<>();
        for (int worker = 0; worker < 8; worker++) {
            Thread thread = new Thread(() -> {
                await(start);
                for (int add = 0; add < 500_000; add++) {
                    CounterCells.add(TableProbe.core(counter), 1L, false);
                }
            });
            workers.add(thread);
            thread.start();
        }
        start.countDown();
        for (Thread worker : workers) {
            worker.join();
        }
        // counterCells is package-private to the table, not inherited by the map
        ConcurrentHashTable table = TableProbe.core(counter);
        CounterCell[] cells = table.counterCells;
        if (cells != null) {
            assertTrue("cells are a power of two: " + cells.length, Integer.bitCount(cells.length) == 1);
            assertTrue("cells exceed the processor bound: " + cells.length,
                    cells.length < 2 * Math.max(CounterCells.INITIAL_CELLS_LENGTH, CpuCount.AVAILABLE));
        }
        assertNotEquals(CounterCells.TOTAL_UNKNOWN, CounterCells.sum(TableProbe.core(counter)));
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while waiting for the start signal", e);
        }
    }
}
