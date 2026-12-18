package org.j4work.collections.chm.eclipse.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.IntConsumer;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * What the base's atomic operations give through the interface of the set: of several threads that add or remove the
 * same element exactly one gets {@code true}, of several threads that put equal but distinct instances all get the one
 * instance that the set stores, of several threads that remove an element from the pool exactly one gets the stored
 * instance, and the {@code remove()} of an iterator removes exactly the element that it returned, whatever the other
 * threads do. Each assertion holds for every interleaving of the threads, and no thread waits for time to pass.
 */
class EclipseObjectConcurrentHashSetAtomicityTest {

    private static final int THREADS = 8;
    private static final int ELEMENTS = 500;
    private static final int REMOVING_THREADS = 2;
    private static final int RESIDUE_CLASSES = 4;

    private static void runTogether(IntConsumer body) throws InterruptedException {
        final CountDownLatch start = new CountDownLatch(1);
        final Queue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final List<Thread> threads = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            final int number = thread;
            final Thread worker = new Thread(() -> {
                try {
                    start.await();
                    body.accept(number);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    failures.add(interrupted);
                } catch (RuntimeException | Error failure) {
                    failures.add(failure);
                }
            });
            threads.add(worker);
            worker.start();
        }
        start.countDown();
        for (Thread worker : threads) {
            worker.join();
        }
        assertEquals(0, failures.size(), "a thread failed: " + failures.peek());
    }

    /**
     * The element with the given index: the indexes below {@link #ELEMENTS} are the integers of that value, the index
     * {@link #ELEMENTS} is the null element, which the set stores as a marker.
     */
    private static @Nullable Integer elementAt(int index) {
        return index == ELEMENTS ? null : Integer.valueOf(index);
    }

    private static String distinctKey(int index) {
        return new StringBuilder("key").append(index).toString();
    }

    private static EclipseObjectConcurrentHashSet<@Nullable Integer> filledWithEveryElement() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        for (int index = 0; index <= ELEMENTS; index++) {
            set.add(elementAt(index));
        }
        return set;
    }

    @Test
    void ofSeveralThreadsThatAddTheSameElementsExactlyOneAddReturnsTrueForEachElement() throws InterruptedException {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENTS + 1);
        runTogether(number -> {
            for (int index = 0; index <= ELEMENTS; index++) {
                if (set.add(elementAt(index))) {
                    winners.incrementAndGet(index);
                }
            }
        });
        for (int index = 0; index <= ELEMENTS; index++) {
            assertEquals(1, winners.get(index), "winners of element " + elementAt(index));
        }
        assertEquals(ELEMENTS + 1, set.size());
        assertTrue(set.contains(null));
    }

    @Test
    void ofSeveralThreadsThatRemoveTheSameElementsExactlyOneRemoveReturnsTrueForEachElement()
            throws InterruptedException {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = filledWithEveryElement();
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENTS + 1);
        runTogether(number -> {
            for (int index = 0; index <= ELEMENTS; index++) {
                if (set.remove(elementAt(index))) {
                    winners.incrementAndGet(index);
                }
            }
        });
        for (int index = 0; index <= ELEMENTS; index++) {
            assertEquals(1, winners.get(index), "winners of element " + elementAt(index));
        }
        assertTrue(set.isEmpty());
    }

    @Test
    void putOfEqualButDistinctInstancesGivesEveryThreadTheOneInstanceThatTheSetStores() throws InterruptedException {
        final EclipseObjectConcurrentHashSet<String> set = new EclipseObjectConcurrentHashSet<>();
        final String[][] offered = new String[THREADS][ELEMENTS];
        final String[][] answers = new String[THREADS][ELEMENTS];
        runTogether(number -> {
            for (int index = 0; index < ELEMENTS; index++) {
                offered[number][index] = distinctKey(index);
                answers[number][index] = set.put(offered[number][index]);
            }
        });
        assertEquals(ELEMENTS, set.size());
        for (int index = 0; index < ELEMENTS; index++) {
            final String stored = set.get(distinctKey(index));
            int threadsWhoseInstanceWasStored = 0;
            for (int number = 0; number < THREADS; number++) {
                assertSame(stored, answers[number][index], "answer of thread " + number + " for key " + index);
                if (offered[number][index] == stored) {
                    threadsWhoseInstanceWasStored++;
                }
            }
            assertEquals(1, threadsWhoseInstanceWasStored, "threads whose own instance is stored for key " + index);
        }
    }

    @Test
    void removeFromPoolGivesExactlyOneThreadTheStoredInstanceAndTheOthersNull() throws InterruptedException {
        final EclipseObjectConcurrentHashSet<@Nullable String> set = new EclipseObjectConcurrentHashSet<>();
        final String[] stored = new String[ELEMENTS];
        for (int index = 0; index < ELEMENTS; index++) {
            stored[index] = distinctKey(index);
            set.add(stored[index]);
        }
        final AtomicIntegerArray winners = new AtomicIntegerArray(ELEMENTS);
        runTogether(number -> {
            for (int index = 0; index < ELEMENTS; index++) {
                final String removed = set.removeFromPool(distinctKey(index));
                if (removed != null) {
                    assertSame(stored[index], removed, "the instance removed for key " + index);
                    winners.incrementAndGet(index);
                }
            }
        });
        for (int index = 0; index < ELEMENTS; index++) {
            assertEquals(1, winners.get(index), "winners of key " + index);
        }
        assertTrue(set.isEmpty());
        assertNull(set.removeFromPool(distinctKey(0)));
    }

    @Test
    void theRemoveOfAnIteratorRemovesExactlyTheElementItReturnedInOneThread() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = filledWithEveryElement();
        final Iterator<@Nullable Integer> iterator = set.iterator();
        int removedCount = 0;
        while (iterator.hasNext()) {
            final Integer element = iterator.next();
            if (element == null || element % 2 == 0) {
                iterator.remove();
                removedCount++;
            }
        }
        assertEquals(ELEMENTS / 2 + 1, removedCount);
        assertEquals(ELEMENTS / 2, set.size());
        assertFalse(set.contains(null));
        for (int index = 0; index < ELEMENTS; index++) {
            assertEquals(index % 2 == 1, set.contains(index), "element " + index);
        }
    }

    @Test
    void theRemoveOfAnIteratorRemovesExactlyTheElementItReturnedWhileOtherThreadsRemoveTheirOwn()
            throws InterruptedException {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        for (int index = 0; index < ELEMENTS; index++) {
            set.add(index);
        }
        runTogether(number -> {
            final Iterator<@Nullable Integer> iterator = set.iterator();
            while (iterator.hasNext()) {
                final Integer element = iterator.next();
                if (number < REMOVING_THREADS && element != null && element % RESIDUE_CLASSES == number) {
                    iterator.remove();
                }
            }
        });
        for (int index = 0; index < ELEMENTS; index++) {
            final boolean removedByAThread = index % RESIDUE_CLASSES < REMOVING_THREADS;
            assertEquals(!removedByAThread, set.contains(index), "element " + index);
        }
    }
}
