package org.j4work.collections.chm.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntFunction;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.extension.OutsideStoredInstanceSet;
import org.junit.jupiter.api.Test;

/**
 * The three operations of {@link AbstractObjectConcurrentHashSet} that return the stored instance, called through a
 * subclass of another package: on an empty table, on the head node of a bucket, inside a chain of colliding elements
 * and inside a tree bucket, and by several threads at once. Every result is compared with {@code assertSame} against
 * the instance that was stored first, never against an equal second instance.
 */
class StoredInstanceOperationsTest {

    private static final int COLLIDING_HASH = 7;

    // below the default treeify threshold of 8: a plain chain
    private static final int CHAIN_LENGTH = 5;

    // above the threshold, in a table of at least the minimum treeify capacity (64): a tree bucket
    private static final int TREE_SIZE = 24;
    private static final int TREE_TABLE_LENGTH = 64;

    private static final int THREADS = 8;
    private static final int KEYS = 200;
    private static final int ROUNDS = 200;

    @Test
    void anEmptyTableHasNothingToFindOrRemoveAndStoresWhatItIsGiven() {
        final OutsideStoredInstanceSet<CollidingKey> set = new OutsideStoredInstanceSet<>();
        assertNull(set.find(new CollidingKey(1, 1)));
        assertNull(set.removeAndGet(new CollidingKey(1, 1)));
        final CollidingKey stored = new CollidingKey(1, 1);
        assertSame(stored, set.addOrGet(stored));
        assertSame(stored, set.addOrGet(new CollidingKey(1, 1)));
    }

    @Test
    void aHeadNodeIsFoundAddedAgainAndRemovedAsTheStoredInstance() {
        checkEveryOperation(new OutsideStoredInstanceSet<>(), id -> new CollidingKey(id, COLLIDING_HASH), 1);
    }

    @Test
    void aChainOfCollidingElementsKeepsTheStoredInstanceOfEveryElement() {
        checkEveryOperation(new OutsideStoredInstanceSet<>(), id -> new CollidingKey(id, COLLIDING_HASH),
                CHAIN_LENGTH);
    }

    @Test
    void aTreeBucketOfNonComparableElementsKeepsTheStoredInstanceOfEveryElement() {
        checkEveryOperation(treeSet(), id -> new CollidingKey(id, COLLIDING_HASH), TREE_SIZE);
    }

    @Test
    void aTreeBucketOfComparableElementsKeepsTheStoredInstanceOfEveryElement() {
        checkEveryOperation(treeSet(), id -> new ComparableCollidingKey(id, COLLIDING_HASH), TREE_SIZE);
    }

    @Test
    void aNullArgumentIsRejected() {
        final OutsideStoredInstanceSet<CollidingKey> set = new OutsideStoredInstanceSet<>();
        assertThrows(NullPointerException.class, () -> set.find(null));
        assertThrows(NullPointerException.class, () -> set.addOrGet(null));
        assertThrows(NullPointerException.class, () -> set.removeAndGet(null));
    }

    @Test
    void concurrentAddersOfEqualElementsAllGetTheOneStoredInstancePerKey() throws Exception {
        final OutsideStoredInstanceSet<CollidingKey> set = new OutsideStoredInstanceSet<>();
        final CyclicBarrier start = new CyclicBarrier(THREADS);
        final ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        try {
            final List<Future<CollidingKey[]>> futures = new ArrayList<>();
            for (int thread = 0; thread < THREADS; thread++) {
                futures.add(executor.submit(addEveryKey(set, start)));
            }
            final List<CollidingKey[]> results = new ArrayList<>();
            for (final Future<CollidingKey[]> future : futures) {
                results.add(future.get());
            }
            for (int key = 0; key < KEYS; key++) {
                final CollidingKey stored = set.find(new CollidingKey(key, key));
                for (final CollidingKey[] result : results) {
                    assertSame(stored, result[key], "the instance returned for key " + key);
                }
            }
            assertEquals(KEYS, set.count());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentRemoversOfOneElementLetExactlyOneGetTheStoredInstance() throws Exception {
        final ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        try {
            for (int round = 0; round < ROUNDS; round++) {
                final OutsideStoredInstanceSet<CollidingKey> set = new OutsideStoredInstanceSet<>();
                final CollidingKey stored = new CollidingKey(round, COLLIDING_HASH);
                set.addOrGet(new CollidingKey(round + 1, COLLIDING_HASH));
                set.addOrGet(stored);
                assertEquals(1, countWinners(executor, set, stored, round));
                assertNull(set.find(new CollidingKey(round, COLLIDING_HASH)));
                assertEquals(1L, set.count());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private static OutsideStoredInstanceSet<Object> treeSet() {
        return new OutsideStoredInstanceSet<>(TablePolicy.DEFAULT.withInitialTableLength(TREE_TABLE_LENGTH));
    }

    private static Callable<CollidingKey[]> addEveryKey(
            final OutsideStoredInstanceSet<CollidingKey> set, final CyclicBarrier start) {
        return () -> {
            final CollidingKey[] results = new CollidingKey[KEYS];
            start.await();
            for (int key = 0; key < KEYS; key++) {
                results[key] = set.addOrGet(new CollidingKey(key, key));
            }
            return results;
        };
    }

    private static int countWinners(final ExecutorService executor, final OutsideStoredInstanceSet<CollidingKey> set,
            final CollidingKey stored, final int round) throws Exception {
        final CyclicBarrier start = new CyclicBarrier(THREADS);
        final List<Future<CollidingKey>> futures = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            futures.add(executor.submit(() -> {
                start.await();
                return set.removeAndGet(new CollidingKey(round, COLLIDING_HASH));
            }));
        }
        int winners = 0;
        for (final Future<CollidingKey> future : futures) {
            final CollidingKey removed = future.get();
            if (removed != null) {
                assertSame(stored, removed);
                winners++;
            }
        }
        return winners;
    }

    /**
     * Stores {@code count} equal-hash elements through {@code addOrGet}, then checks each operation on each of them
     * against the stored instance, then removes them one by one.
     */
    private static <E> void checkEveryOperation(
            final OutsideStoredInstanceSet<E> set, final IntFunction<E> factory, final int count) {
        final List<E> stored = new ArrayList<>();
        for (int id = 0; id < count; id++) {
            final E original = factory.apply(id);
            stored.add(original);
            assertSame(original, set.addOrGet(original));
        }
        assertEquals(count, set.count());
        for (int id = 0; id < count; id++) {
            assertSame(stored.get(id), set.addOrGet(factory.apply(id)), "addOrGet of an equal element " + id);
            assertSame(stored.get(id), set.find(factory.apply(id)), "find of an equal element " + id);
        }
        assertEquals(count, set.count());
        assertNull(set.find(factory.apply(count)));
        assertNull(set.removeAndGet(factory.apply(count)));
        assertEquals(count, set.count(), "the removal of an absent element must not change the size");
        for (int id = count - 1; id >= 0; id--) {
            assertSame(stored.get(id), set.removeAndGet(factory.apply(id)), "removeAndGet of an equal element " + id);
            assertEquals(id, set.count(), "the removal of element " + id + " must count exactly once");
            assertNull(set.removeAndGet(factory.apply(id)));
            assertEquals(id, set.count(), "the removal of an absent element must not change the size");
            assertNull(set.find(factory.apply(id)));
        }
        assertEquals(0L, set.count());
    }
}
