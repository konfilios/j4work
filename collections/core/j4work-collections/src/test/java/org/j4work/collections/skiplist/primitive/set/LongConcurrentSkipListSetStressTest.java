// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Random;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/**
 * A stress test of the concurrent long set with a fixed number of operations per thread (not a time): writers that
 * each own a residue class of the keys, a reader that traverses while they run, and threads that poll both ends until
 * the set is empty. The invariants are checked during the run (every traversal ascending and without a repeat) and
 * at the end (the content equals the replay of the per-thread logs, {@code size()} equals the count of a traversal,
 * each polled element was handed to exactly one thread).
 */
class LongConcurrentSkipListSetStressTest {

    private static final int WRITERS = 4;

    private static final int OPERATIONS_PER_WRITER = 40_000;

    private static final int KEY_SPACE = 512;

    private static final int POLL_THREADS = 4;

    private static final int POLLED_ELEMENTS = 20_000;

    private static final long TIMEOUT_SECONDS = 60L;

    private static final long SEED = 4711L;

    private static <T> List<T> runTogether(List<Callable<T>> tasks) throws Exception {
        final ExecutorService executor = Executors.newFixedThreadPool(tasks.size());
        try {
            final CountDownLatch start = new CountDownLatch(1);
            final List<Future<T>> futures = new ArrayList<>();
            for (final Callable<T> task : tasks) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return task.call();
                }));
            }
            start.countDown();
            final List<T> results = new ArrayList<>();
            for (final Future<T> future : futures) {
                results.add(await(future));
            }
            return results;
        } finally {
            executor.shutdownNow();
        }
    }

    private static <T> T await(Future<T> future) throws Exception {
        try {
            return future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (ExecutionException failure) {
            if (failure.getCause() instanceof Error error) {
                throw error;
            }
            throw failure;
        } catch (TimeoutException timeout) {
            throw new AssertionError("a thread did not finish within " + TIMEOUT_SECONDS + " seconds", timeout);
        }
    }

    private static int checkTraversal(LongConcurrentSkipListSet set) {
        final PrimitiveIterator.OfLong iterator = set.iterator();
        int count = 0;
        long previous = 0;
        while (iterator.hasNext()) {
            final long element = iterator.nextLong();
            if (count > 0) {
                assertTrue(element > previous, "traversal not strictly ascending: " + previous + " then " + element);
            }
            previous = element;
            count++;
        }
        return count;
    }

    private static Callable<SortedSet<Long>> writer(LongConcurrentSkipListSet set, int index) {
        return () -> {
            final Random random = new Random(SEED + index);
            final TreeSet<Long> log = new TreeSet<>();
            for (int operation = 0; operation < OPERATIONS_PER_WRITER; operation++) {
                final long key = random.nextInt(KEY_SPACE / WRITERS) * WRITERS + index;
                if (random.nextBoolean()) {
                    assertEquals(log.add(key), set.add(key), "add of own key " + key);
                } else {
                    assertEquals(log.remove(key), set.remove(key), "remove of own key " + key);
                }
            }
            return log;
        };
    }

    private static Callable<Integer> reader(LongConcurrentSkipListSet set, AtomicBoolean writersDone) {
        return () -> {
            int traversals = 0;
            while (!writersDone.get()) {
                checkTraversal(set);
                traversals++;
            }
            return traversals;
        };
    }

    @Test
    void writersOwningTheirKeysLeaveTheReplayOfTheirLogs() throws Exception {
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        final AtomicBoolean writersDone = new AtomicBoolean(false);
        final List<Callable<SortedSet<Long>>> writers = new ArrayList<>();
        for (int index = 0; index < WRITERS; index++) {
            writers.add(writer(set, index));
        }
        final ExecutorService observerExecutor = Executors.newSingleThreadExecutor();
        final Future<Integer> observer = observerExecutor.submit(reader(set, writersDone));
        final List<SortedSet<Long>> logs;
        try {
            logs = runTogether(writers);
        } finally {
            writersDone.set(true);
        }
        final int traversals = await(observer);
        observerExecutor.shutdownNow();
        assertTrue(traversals > 0, "the reader made no traversal");

        final TreeSet<Long> expected = new TreeSet<>();
        for (final SortedSet<Long> log : logs) {
            expected.addAll(log);
        }
        assertEquals(expected.size(), checkTraversal(set), "size of the traversal");
        assertEquals(expected.size(), set.size(), "size()");
        final PrimitiveIterator.OfLong iterator = set.iterator();
        for (final long element : expected) {
            assertTrue(iterator.hasNext(), "the set lacks " + element);
            assertEquals(element, iterator.nextLong());
        }
        assertFalse(iterator.hasNext(), "the set holds more than the logs replayed");
    }

    private static Callable<List<Long>> poller(LongConcurrentSkipListSet set, boolean fromFirst) {
        return () -> {
            final List<Long> handedOut = new ArrayList<>();
            while (true) {
                final OptionalLong polled = fromFirst ? set.pollFirst() : set.pollLast();
                if (polled.isEmpty()) {
                    return handedOut;
                }
                handedOut.add(polled.getAsLong());
            }
        };
    }

    @Test
    void everyPolledElementGoesToExactlyOneThread() throws Exception {
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        final Set<Long> filled = new HashSet<>();
        for (long element = 0; element < POLLED_ELEMENTS; element++) {
            set.add(element * 3 - 1_000);
            filled.add(element * 3 - 1_000);
        }
        final List<Callable<List<Long>>> pollers = new ArrayList<>();
        for (int index = 0; index < POLL_THREADS; index++) {
            pollers.add(poller(set, index % 2 == 0));
        }
        final List<List<Long>> handedOut = runTogether(pollers);

        final Set<Long> seen = new HashSet<>();
        int total = 0;
        for (final List<Long> perThread : handedOut) {
            for (final long element : perThread) {
                assertTrue(seen.add(element), "element handed to two polls: " + element);
                total++;
            }
        }
        assertEquals(filled.size(), total, "number of elements handed out");
        assertEquals(filled, seen, "the elements handed out");
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertEquals(0, checkTraversal(set));
    }

    @Test
    void pollersAndAddersTogetherLoseNoElement() throws Exception {
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        final AtomicBoolean addersDone = new AtomicBoolean(false);
        final List<Callable<List<Long>>> tasks = new ArrayList<>();
        for (int index = 0; index < WRITERS; index++) {
            final int owner = index;
            tasks.add(() -> {
                final List<Long> added = new ArrayList<>();
                for (int count = 0; count < OPERATIONS_PER_WRITER / WRITERS; count++) {
                    final long key = count * WRITERS + owner;
                    assertTrue(set.add(key), "add of a fresh key " + key);
                    added.add(key);
                }
                return added;
            });
        }
        final List<Callable<List<Long>>> polls = new ArrayList<>();
        for (int index = 0; index < POLL_THREADS; index++) {
            polls.add(pollUntilDone(set, index % 2 == 0, addersDone));
        }
        final ExecutorService executor = Executors.newFixedThreadPool(POLL_THREADS);
        final List<Future<List<Long>>> pollFutures = new ArrayList<>();
        try {
            for (final Callable<List<Long>> poll : polls) {
                pollFutures.add(executor.submit(poll));
            }
            final List<List<Long>> added = runTogether(tasks);
            addersDone.set(true);
            final Set<Long> expected = new HashSet<>();
            for (final List<Long> perThread : added) {
                expected.addAll(perThread);
            }
            final Set<Long> seen = new HashSet<>();
            int total = 0;
            for (final Future<List<Long>> future : pollFutures) {
                for (final long element : await(future)) {
                    assertTrue(seen.add(element), "element handed to two polls: " + element);
                    total++;
                }
            }
            final PrimitiveIterator.OfLong rest = set.iterator();
            while (rest.hasNext()) {
                assertTrue(seen.add(rest.nextLong()), "element both polled and still in the set");
                total++;
            }
            assertEquals(expected.size(), total, "polled plus remaining");
            assertEquals(expected, seen);
        } finally {
            executor.shutdownNow();
        }
    }

    private static Callable<List<Long>> pollUntilDone(LongConcurrentSkipListSet set, boolean fromFirst,
            AtomicBoolean addersDone) {
        return () -> {
            final List<Long> handedOut = new ArrayList<>();
            boolean finishing = false;
            while (true) {
                final OptionalLong polled = fromFirst ? set.pollFirst() : set.pollLast();
                if (polled.isPresent()) {
                    handedOut.add(polled.getAsLong());
                } else if (finishing) {
                    return handedOut;
                } else {
                    finishing = addersDone.get();
                }
            }
        };
    }

    private static final int DESCENDING_KEY_SPACE = 2_000;

    private static final int STABLE_STEP = 10;

    private static final int DESCENDING_WRITERS = 2;

    private static final int DESCENDING_WRITER_OPERATIONS = 60_000;

    private static Callable<Integer> churnOutsideTheStableKeys(LongConcurrentSkipListSet set, int index,
            AtomicInteger finishedWriters) {
        return () -> {
            try {
                final Random random = new Random(SEED + index);
                for (int operation = 0; operation < DESCENDING_WRITER_OPERATIONS; operation++) {
                    final long key = random.nextInt(DESCENDING_KEY_SPACE);
                    if (key % STABLE_STEP != 0) {
                        if (random.nextBoolean()) {
                            set.add(key);
                        } else {
                            set.remove(key);
                        }
                    }
                }
                return 0;
            } finally {
                finishedWriters.incrementAndGet();
            }
        };
    }

    private static void checkDescendingWalk(long[] seen, long firstElement, long lastElement) {
        for (int index = 1; index < seen.length; index++) {
            assertTrue(seen[index] < seen[index - 1],
                    "walk not strictly descending: " + seen[index - 1] + " then " + seen[index]);
        }
        final Set<Long> seenSet = new HashSet<>();
        for (final long element : seen) {
            assertTrue(element >= firstElement && element <= lastElement, "outside the range: " + element);
            seenSet.add(element);
        }
        for (long stable = 0; stable < DESCENDING_KEY_SPACE; stable += STABLE_STEP) {
            if (stable >= firstElement && stable <= lastElement) {
                assertTrue(seenSet.contains(stable), "the walk missed the stable element " + stable);
            }
        }
    }

    private static Callable<Integer> descendingWalker(LongConcurrentSkipListSet set, AtomicInteger finishedWriters) {
        return () -> {
            int walks = 0;
            while (finishedWriters.get() < DESCENDING_WRITERS) {
                checkDescendingWalk(set.toArrayDescending(0, DESCENDING_KEY_SPACE - 1), 0,
                        DESCENDING_KEY_SPACE - 1);
                checkDescendingWalk(set.streamDescending(500, 1_500).toArray(), 500, 1_500);
                final List<Long> collected = new ArrayList<>();
                set.forEachDescending(500, 1_500, collected::add);
                checkDescendingWalk(collected.stream().mapToLong(Long::longValue).toArray(), 500, 1_500);
                walks++;
            }
            return walks;
        };
    }

    @Test
    void aDescendingWalkSeesEveryElementPresentThroughoutAndInStrictlyDescendingOrderWhileWritersChurn()
            throws Exception {
        final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
        for (long stable = 0; stable < DESCENDING_KEY_SPACE; stable += STABLE_STEP) {
            set.add(stable);
        }
        final AtomicInteger finishedWriters = new AtomicInteger();
        final List<Callable<Integer>> tasks = new ArrayList<>();
        for (int index = 0; index < DESCENDING_WRITERS; index++) {
            tasks.add(churnOutsideTheStableKeys(set, index, finishedWriters));
        }
        tasks.add(descendingWalker(set, finishedWriters));
        final List<Integer> results = runTogether(tasks);
        assertTrue(results.get(DESCENDING_WRITERS) > 0, "the walker made no walk");
    }
}
