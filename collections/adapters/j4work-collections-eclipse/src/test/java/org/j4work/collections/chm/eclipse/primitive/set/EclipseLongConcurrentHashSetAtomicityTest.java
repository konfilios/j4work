// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.IntConsumer;
import org.eclipse.collections.api.iterator.MutableLongIterator;
import org.junit.jupiter.api.Test;

/**
 * What the base's atomic operations give through the interface: when several threads add the same elements exactly
 * one {@code add} of each element returns true, likewise for {@code remove}, and the {@code remove} of an iterator
 * removes the element that its {@code next()} returned, exactly once, while other threads write.
 */
class EclipseLongConcurrentHashSetAtomicityTest {

    private static final int THREADS = 8;
    private static final int ELEMENTS = 5000;
    private static final int OWNERS = 4;
    private static final int OWNED_LIMIT = 4000;
    private static final int KEPT = 3000;

    private static void runTogether(int threads, IntConsumer body) throws InterruptedException {
        final CountDownLatch start = new CountDownLatch(1);
        final List<Thread> workers = new ArrayList<>();
        for (int thread = 0; thread < threads; thread++) {
            final int number = thread;
            final Thread worker = new Thread(() -> {
                awaitStart(start);
                body.accept(number);
            });
            workers.add(worker);
            worker.start();
        }
        start.countDown();
        for (Thread worker : workers) {
            worker.join();
        }
    }

    private static void awaitStart(CountDownLatch start) {
        try {
            start.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted before the start", interrupted);
        }
    }

    private static void assertEveryElementWonOnce(AtomicIntegerArray winners, String what) {
        for (int element = 0; element < winners.length(); element++) {
            assertEquals(1, winners.get(element), "winners of " + what + " of element " + element);
        }
    }

    @Test
    void whenThreadsAddTheSameElementsExactlyOneAddOfEachReturnsTrue() throws InterruptedException {
        final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENTS);
        runTogether(THREADS, number -> {
            for (int element = 0; element < ELEMENTS; element++) {
                if (set.add(element)) {
                    winners.incrementAndGet(element);
                }
            }
        });
        assertEveryElementWonOnce(winners, "add");
        assertEquals(ELEMENTS, set.size());
    }

    @Test
    void whenThreadsRemoveTheSameElementsExactlyOneRemoveOfEachReturnsTrue() throws InterruptedException {
        final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet();
        for (int element = 0; element < ELEMENTS; element++) {
            set.add(element);
        }
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENTS);
        runTogether(THREADS, number -> {
            for (int element = 0; element < ELEMENTS; element++) {
                if (set.remove(element)) {
                    winners.incrementAndGet(element);
                }
            }
        });
        assertEveryElementWonOnce(winners, "remove");
        assertTrue(set.isEmpty());
    }

    @Test
    void whenThreadsAddAndRemoveTheSameElementsEveryReturnedTrueIsOneChangeOfTheSet() throws InterruptedException {
        final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet();
        final AtomicIntegerArray changes = new AtomicIntegerArray(ELEMENTS);
        runTogether(THREADS, number -> {
            for (int element = 0; element < ELEMENTS; element++) {
                final boolean changed = number % 2 == 0 ? set.add(element) : set.remove(element);
                if (changed) {
                    changes.addAndGet(element, number % 2 == 0 ? 1 : -1);
                }
            }
        });
        for (int element = 0; element < ELEMENTS; element++) {
            final int present = set.contains(element) ? 1 : 0;
            assertEquals(present, changes.get(element), "net changes of element " + element);
        }
    }

    @Test
    void theRemoveOfAnIteratorRemovesTheElementItsNextReturnedWhileOtherThreadsWrite() throws InterruptedException {
        final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet();
        for (int element = 0; element < OWNED_LIMIT; element++) {
            set.add(element);
        }
        final AtomicIntegerArray removals = new AtomicIntegerArray(OWNED_LIMIT);
        runTogether(OWNERS + 1, number -> {
            if (number == OWNERS) {
                for (int element = OWNED_LIMIT; element < OWNED_LIMIT + KEPT; element++) {
                    set.add(element);
                }
                return;
            }
            final MutableLongIterator iterator = set.longIterator();
            while (iterator.hasNext()) {
                final int element = Math.toIntExact(iterator.next());
                if (element < OWNED_LIMIT && element % OWNERS == number) {
                    iterator.remove();
                    removals.incrementAndGet(element);
                }
            }
        });
        assertEveryElementWonOnce(removals, "iterator removal");
        assertEquals(KEPT, set.size());
        for (int element = OWNED_LIMIT; element < OWNED_LIMIT + KEPT; element++) {
            assertTrue(set.contains(element), "element written by another thread is gone: " + element);
        }
    }

    @Test
    void theIteratorRemovesExactlyTheElementReturnedAndRejectsARemoveWithoutANext() {
        final EclipseLongConcurrentHashSet set = EclipseLongConcurrentHashSet.newSetWith(1, 2, 3);
        final MutableLongIterator iterator = set.longIterator();
        assertThrows(IllegalStateException.class, iterator::remove);
        final long returned = iterator.next();
        iterator.remove();
        assertFalse(set.contains(returned));
        assertEquals(2, set.size());
        assertThrows(IllegalStateException.class, iterator::remove);
        assertEquals(2, set.size());
        final long following = iterator.next();
        iterator.remove();
        assertFalse(set.contains(following));
        assertEquals(1, set.size());
    }
}
