package org.j4work.collections.chm.internal.table;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.Test;

/**
 * The start and the end of a growth, deterministically: a start that was slow and finds the table replaced puts the
 * value it replaced back and allocates nothing, and after a growth (single-threaded or with helpers) the resize state
 * is back to a steady table.
 */
class ResizeProtocolTest {

    // the resize state belongs to the core's package: a layer's class does not inherit access to it, the core's type
    // does
    private static HashNode[] nextTableOf(ConcurrentHashTable table) {
        return table.nextTable;
    }

    private static int transferIndexOf(ConcurrentHashTable table) {
        return table.transferIndex;
    }

    private static int sizeControlOf(ConcurrentHashTable table) {
        return table.sizeControl;
    }

    private static boolean casSizeControl(ConcurrentHashTable table, int expected, int updated) {
        return table.compareAndSetSizeControl(expected, updated);
    }

    private static void assertSteady(ObjectConcurrentHashSet<Integer> set) {
        assertNull(nextTableOf(set), "nextTable is null after a growth");
        assertTrue(transferIndexOf(set) <= 0, "no stride is left: " + transferIndexOf(set));
        assertEquals(SizeControl.resizeThreshold(set.table.length, set.policy().growthLoadFactor()), sizeControlOf(set),
                "sizeControl is the threshold of the table that is there");
    }

    @Test
    void aStartThatFindsTheTableReplacedPutsTheValueBackAndAllocatesNothing() {
        final ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>();
        for (int element = 0; element < 13; element++) {
            set.add(element);
        }
        final HashNode[] live = set.table;
        final HashNode[] stale = new HashNode[live.length / 2];
        final int controlRead = sizeControlOf(set);
        // the caller of start has won the compare-and-set from the value it read to the exclusive value
        assertTrue(casSizeControl(set, controlRead, SizeControl.SIZE_CONTROL_INITIALIZING));

        ResizeTransfer.start(set, stale, controlRead);

        assertEquals(controlRead, sizeControlOf(set), "the value it replaced is back");
        assertNull(nextTableOf(set), "no next table was allocated or published");
        assertSame(live, set.table, "the live table was not touched");
        assertTrue(transferIndexOf(set) <= 0, "no stride was opened: " + transferIndexOf(set));
        assertEquals(13, set.size());
    }

    @Test
    void aSingleThreadedGrowthLeavesASteadyTable() {
        final ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>();
        for (int element = 0; element < 13; element++) {
            set.add(element);
        }
        assertEquals(32, set.table.length);
        assertSteady(set);
    }

    @Test
    void aGrowthWithHelpersLeavesASteadyTable() throws InterruptedException {
        final ObjectConcurrentHashSet<Integer> set =
                new ObjectConcurrentHashSet<>(TableTuning.withTransferStride(TablePolicy.DEFAULT, 1));
        final int threads = 4;
        final CountDownLatch start = new CountDownLatch(1);
        final List<Thread> workers = new ArrayList<>();
        for (int worker = 0; worker < threads; worker++) {
            final int first = worker * 20_000;
            final Thread thread = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    return;
                }
                for (int element = first; element < first + 20_000; element++) {
                    set.add(element);
                }
            });
            workers.add(thread);
            thread.start();
        }
        start.countDown();
        for (Thread thread : workers) {
            thread.join();
        }

        assertEquals(threads * 20_000, set.size());
        assertSteady(set);
    }
}
