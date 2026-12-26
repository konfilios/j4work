// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
 * A stress test of the concurrent {@code int} to {@code String} map with a fixed number of operations per thread
 * (not a time).
 *
 * <p>Two families of keys never meet. The shared keys are never removed: several threads add 1 to the number inside
 * their text with {@code merge}, {@code compute}, {@code computeIfPresent} and {@code replace} with the expected value,
 * so each final value must equal the number of increments the threads logged for that key, and a value seen while the
 * threads run only ever grows. The churn keys are removed and entered again, each thread owning a residue class of
 * them, always with the text {@code valueOf(key)}: every value ever seen for a churn key is that one, and the final
 * key set equals the replay of the logs. A reader traverses with {@code forEach} while all of them run: keys strictly
 * ascending, no key twice, and every value one that a writer wrote. A second and a third test hand out the mappings
 * from both ends by several threads, each mapping to exactly one of them. Two more tests race the polls against the
 * insertion of a smaller key, and {@code computeIfAbsent} against itself on the same keys.
 */
class IntObjectConcurrentSkipListMapStressTest {

    private static final int ADDERS = 4;

    private static final int CHURNERS = 2;

    private static final int OPERATIONS_PER_THREAD = 30_000;

    private static final int SHARED_KEYS = 16;

    private static final int CHURN_BASE = 1_000;

    private static final int CHURN_KEYS = 64;

    private static final int POLL_THREADS = 4;

    private static final int POLLED_MAPPINGS = 20_000;

    private static final long TIMEOUT_SECONDS = 60L;

    private static final long SEED = 4711L;

    private static final int DESCENDING_KEYS = 40_000;

    private static final String INSERTED_VALUE = "1";

    private static final String REPLACED_VALUE = "2";

    /**
     * The driver enters the keys -1, -2, ... in descending order, each with {@code INSERTED_VALUE}, and right after
     * entering key -n replaces the value of key -(n-1) by {@code REPLACED_VALUE}: so a key holds the replaced value
     * only once the next smaller key is in the map. A single thread polls the first mapping until the driver is done
     * and the map is empty. A mapping with the replaced value was the first mapping at some moment only if the next
     * smaller key had been polled before it (it must have left the map for this key to be first); a poll that finds
     * a key first, loses the race to the driver, and hands over the value the key took afterwards, breaks that.
     */
    @Test
    void aPollNeverHandsOverAValueTheMappingTookAfterItStoppedBeingFirst() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final AtomicBoolean driverDone = new AtomicBoolean(false);
        final Callable<Object> driver = () -> {
            for (int number = 1; number <= DESCENDING_KEYS; number++) {
                map.put(-number, INSERTED_VALUE);
                map.replace(-(number - 1), REPLACED_VALUE);
            }
            driverDone.set(true);
            return null;
        };
        final Callable<Object> poller = () -> {
            final Set<Long> polledKeys = new HashSet<>();
            boolean finishing = false;
            while (true) {
                final long[] polledKey = new long[1];
                final String[] polledValue = new String[1];
                if (map.pollFirst((key, value) -> {
                    polledKey[0] = key;
                    polledValue[0] = value;
                })) {
                    checkPolledPair(polledKey[0], polledValue[0], polledKeys);
                    continue;
                }
                if (finishing) {
                    return polledKeys.size();
                }
                finishing = driverDone.get();
            }
        };
        final List<Callable<Object>> tasks = new ArrayList<>();
        tasks.add(driver);
        tasks.add(poller);
        final List<Object> results = runTogether(tasks);
        assertEquals(DESCENDING_KEYS, results.get(1), "every key polled exactly once");
        assertTrue(map.isEmpty());
    }

    private static void checkPolledPair(long key, String value, Set<Long> polledKeys) {
        assertTrue(polledKeys.add(key), "key polled twice: " + key);
        if (REPLACED_VALUE.equals(value)) {
            assertTrue(polledKeys.contains(key - 1),
                    "key " + key + " handed over with the replaced value while the next smaller key was in the map");
        } else {
            assertEquals(INSERTED_VALUE, value, "value handed over with key " + key);
        }
    }

    private static String valueOf(int key) {
        return String.valueOf(key * 7 + 3);
    }

    private static String plus(String first, String second) {
        return String.valueOf(Long.parseLong(first) + Long.parseLong(second));
    }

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

    /**
     * One traversal with {@code forEach}: keys strictly ascending, shared values never below the last traversal's and
     * never above the number of increments there can have been, churn values equal to {@code valueOf(key)}. Returns
     * the number of mappings seen.
     */
    private static int checkTraversal(IntObjectConcurrentSkipListMap<String> map, long[] lastShared) {
        final int[] count = new int[1];
        final long[] previous = new long[1];
        final long maximum = (long) ADDERS * OPERATIONS_PER_THREAD;
        map.forEach((key, value) -> {
            if (count[0] > 0) {
                assertTrue(key > previous[0], "traversal not strictly ascending: " + previous[0] + " then " + key);
            }
            previous[0] = key;
            count[0]++;
            if (key < SHARED_KEYS) {
                final long number = Long.parseLong(value);
                assertTrue(number >= 0 && number <= maximum, "shared key " + key + " holds " + value);
                assertTrue(number >= lastShared[(int) key],
                        "shared key " + key + " went down from " + lastShared[(int) key] + " to " + value);
                lastShared[(int) key] = number;
            } else {
                assertEquals(valueOf(key), value, "churn key " + key);
            }
        });
        return count[0];
    }

    private static Callable<long[]> adder(IntObjectConcurrentSkipListMap<String> map, int index) {
        return () -> {
            final Random random = new Random(SEED + index);
            final long[] increments = new long[SHARED_KEYS];
            for (int operation = 0; operation < OPERATIONS_PER_THREAD; operation++) {
                final int key = random.nextInt(SHARED_KEYS);
                switch (operation % 4) {
                    case 0 -> map.merge(key, "1", (old, added) -> plus(old, added));
                    case 1 -> map.compute(key, (ignoredKey, old) -> old == null ? "1" : plus(old, "1"));
                    case 2 -> {
                        map.putIfAbsent(key, "0");
                        map.computeIfPresent(key, (ignoredKey, old) -> plus(old, "1"));
                    }
                    default -> replaceByOne(map, key);
                }
                increments[key]++;
            }
            return increments;
        };
    }

    private static void replaceByOne(IntObjectConcurrentSkipListMap<String> map, int key) {
        map.putIfAbsent(key, "0");
        boolean replaced = false;
        while (!replaced) {
            final String current = map.get(key);
            replaced = map.replace(key, current, plus(current, "1"));
        }
    }

    private static Callable<SortedSet<Integer>> churner(IntObjectConcurrentSkipListMap<String> map, int index) {
        return () -> {
            final Random random = new Random(SEED + 100 + index);
            final TreeSet<Integer> present = new TreeSet<>();
            for (int operation = 0; operation < OPERATIONS_PER_THREAD; operation++) {
                final int key = CHURN_BASE + random.nextInt(CHURN_KEYS / CHURNERS) * CHURNERS + index;
                switch (random.nextInt(4)) {
                    case 0 -> {
                        map.put(key, valueOf(key));
                        present.add(key);
                    }
                    case 1 -> assertEquals(present.add(key), map.putIfAbsent(key, valueOf(key)) == null,
                            "putIfAbsent " + key);
                    case 2 -> assertEquals(present.remove(key), map.remove(key) != null, "remove " + key);
                    default -> assertEquals(present.remove(key), map.remove(key, valueOf(key)), "remove pair " + key);
                }
            }
            return present;
        };
    }

    @Test
    void sharedKeysAddUpExactlyAndChurnKeysReplayTheirLogs() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final AtomicBoolean writersDone = new AtomicBoolean(false);
        final ExecutorService observerExecutor = Executors.newSingleThreadExecutor();
        final long[] lastShared = new long[SHARED_KEYS];
        final Future<Integer> observer = observerExecutor.submit(() -> {
            int traversals = 0;
            while (!writersDone.get()) {
                checkTraversal(map, lastShared);
                traversals++;
            }
            return traversals;
        });
        final List<Callable<Object>> writers = new ArrayList<>();
        for (int index = 0; index < ADDERS; index++) {
            writers.add(adder(map, index)::call);
        }
        for (int index = 0; index < CHURNERS; index++) {
            writers.add(churner(map, index)::call);
        }
        final List<Object> logs;
        try {
            logs = runTogether(writers);
        } finally {
            writersDone.set(true);
        }
        assertTrue(await(observer) > 0, "the reader made no traversal");
        observerExecutor.shutdownNow();

        final long[] expectedShared = new long[SHARED_KEYS];
        final TreeSet<Integer> expectedChurn = new TreeSet<>();
        for (int index = 0; index < ADDERS; index++) {
            final long[] increments = (long[]) logs.get(index);
            for (int key = 0; key < SHARED_KEYS; key++) {
                expectedShared[key] += increments[key];
            }
        }
        for (int index = 0; index < CHURNERS; index++) {
            @SuppressWarnings("unchecked") // The churners return their sorted set of present keys
            final SortedSet<Integer> present = (SortedSet<Integer>) logs.get(ADDERS + index);
            expectedChurn.addAll(present);
        }
        final long[] finalShared = new long[SHARED_KEYS];
        final TreeSet<Integer> finalChurn = new TreeSet<>();
        map.forEach((key, value) -> {
            if (key < SHARED_KEYS) {
                finalShared[(int) key] = Long.parseLong(value);
            } else {
                assertEquals(valueOf(key), value, "final churn key " + key);
                finalChurn.add(key);
            }
        });
        for (int key = 0; key < SHARED_KEYS; key++) {
            assertEquals(expectedShared[key], finalShared[key], "the sum of the increments of shared key " + key);
        }
        assertEquals(expectedChurn, finalChurn, "the churn keys replayed from the logs");
        assertEquals(finalChurn.size() + countNonZero(expectedShared), checkTraversal(map, new long[SHARED_KEYS]),
                "size of the traversal");
        assertEquals(finalChurn.size() + countNonZero(expectedShared), map.size(), "size()");
    }

    private static int countNonZero(long[] values) {
        int count = 0;
        for (final long value : values) {
            if (value != 0) {
                count++;
            }
        }
        return count;
    }

    private static Callable<List<Integer>> poller(IntObjectConcurrentSkipListMap<String> map, boolean fromFirst) {
        return () -> {
            final List<Integer> handedOut = new ArrayList<>();
            boolean more = true;
            while (more) {
                more = pollOne(map, fromFirst, handedOut);
            }
            return handedOut;
        };
    }

    private static boolean pollOne(IntObjectConcurrentSkipListMap<String> map,
            boolean fromFirst, List<Integer> handedOut) {
        return fromFirst
                ? map.pollFirst((key, value) -> record(handedOut, key, value))
                : map.pollLast((key, value) -> record(handedOut, key, value));
    }

    private static void record(List<Integer> handedOut, int key, String value) {
        assertEquals(valueOf(key), value, "value handed out with key " + key);
        handedOut.add(key);
    }

    @Test
    void everyPolledMappingGoesToExactlyOneThread() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final Set<Integer> filled = new HashSet<>();
        for (int index = 0; index < POLLED_MAPPINGS; index++) {
            final int key = index * 3 - 1_000;
            map.put(key, valueOf(key));
            filled.add(key);
        }
        final List<Callable<List<Integer>>> pollers = new ArrayList<>();
        for (int index = 0; index < POLL_THREADS; index++) {
            pollers.add(poller(map, index % 2 == 0));
        }
        final List<List<Integer>> handedOut = runTogether(pollers);

        final Set<Integer> seen = new HashSet<>();
        int total = 0;
        for (final List<Integer> perThread : handedOut) {
            for (final int key : perThread) {
                assertTrue(seen.add(key), "mapping handed to two polls: " + key);
                total++;
            }
        }
        assertEquals(filled.size(), total, "number of mappings handed out");
        assertEquals(filled, seen, "the keys handed out");
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(0, checkTraversal(map, new long[SHARED_KEYS]));
    }

    @Test
    void pollersAndInsertersTogetherLoseNoMapping() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final AtomicBoolean insertersDone = new AtomicBoolean(false);
        final List<Callable<List<Integer>>> inserters = new ArrayList<>();
        for (int index = 0; index < ADDERS; index++) {
            final int owner = index;
            inserters.add(() -> {
                final List<Integer> inserted = new ArrayList<>();
                for (int count = 0; count < OPERATIONS_PER_THREAD / ADDERS; count++) {
                    final int key = CHURN_BASE + count * ADDERS + owner;
                    assertTrue(map.putIfAbsent(key, valueOf(key)) == null, "insertion of a fresh key " + key);
                    inserted.add(key);
                }
                return inserted;
            });
        }
        final ExecutorService executor = Executors.newFixedThreadPool(POLL_THREADS);
        final List<Future<List<Integer>>> pollFutures = new ArrayList<>();
        try {
            for (int index = 0; index < POLL_THREADS; index++) {
                pollFutures.add(executor.submit(pollUntilDone(map, index % 2 == 0, insertersDone)));
            }
            final List<List<Integer>> inserted = runTogether(inserters);
            insertersDone.set(true);
            final Set<Integer> expected = new HashSet<>();
            for (final List<Integer> perThread : inserted) {
                expected.addAll(perThread);
            }
            final Set<Integer> seen = new HashSet<>();
            int total = 0;
            for (final Future<List<Integer>> future : pollFutures) {
                for (final int key : await(future)) {
                    assertTrue(seen.add(key), "mapping handed to two polls: " + key);
                    total++;
                }
            }
            final List<Integer> rest = new ArrayList<>();
            map.forEach((key, value) -> record(rest, key, value));
            for (final int key : rest) {
                assertTrue(seen.add(key), "mapping both polled and still in the map: " + key);
                total++;
            }
            assertEquals(expected.size(), total, "polled plus remaining");
            assertEquals(expected, seen);
        } finally {
            executor.shutdownNow();
        }
    }

    private static Callable<List<Integer>> pollUntilDone(IntObjectConcurrentSkipListMap<String> map, boolean fromFirst,
            AtomicBoolean insertersDone) {
        return () -> {
            final List<Integer> handedOut = new ArrayList<>();
            boolean finishing = false;
            while (true) {
                if (pollOne(map, fromFirst, handedOut)) {
                    continue;
                }
                if (finishing) {
                    return handedOut;
                }
                finishing = insertersDone.get();
            }
        };
    }

    private static final int DESCENDING_KEY_SPACE = 2_000;

    private static final int STABLE_STEP = 10;

    private static final int DESCENDING_WRITERS = 2;

    private static final int DESCENDING_WRITER_OPERATIONS = 60_000;

    private static Callable<Integer> churnOutsideTheStableKeys(IntObjectConcurrentSkipListMap<String> map, int index,
            AtomicInteger finishedWriters) {
        return () -> {
            try {
                final Random random = new Random(4711L + index);
                for (int operation = 0; operation < DESCENDING_WRITER_OPERATIONS; operation++) {
                    final int key = random.nextInt(DESCENDING_KEY_SPACE);
                    if (key % STABLE_STEP != 0) {
                        if (random.nextBoolean()) {
                            map.put(key, valueOf(key));
                        } else {
                            map.remove(key);
                        }
                    }
                }
                return 0;
            } finally {
                finishedWriters.incrementAndGet();
            }
        };
    }

    private static void checkDescendingWalk(List<Integer> keys, int firstKey, int lastKey) {
        for (int index = 1; index < keys.size(); index++) {
            assertTrue(keys.get(index) < keys.get(index - 1),
                    "walk not strictly descending: " + keys.get(index - 1) + " then " + keys.get(index));
        }
        final Set<Integer> seenSet = new HashSet<>(keys);
        for (final int key : keys) {
            assertTrue(key >= firstKey && key <= lastKey, "outside the range: " + key);
        }
        for (int stable = 0; stable < DESCENDING_KEY_SPACE; stable += STABLE_STEP) {
            if (stable >= firstKey && stable <= lastKey) {
                assertTrue(seenSet.contains(stable), "the walk missed the stable key " + stable);
            }
        }
    }

    private static List<Integer> boxed(int[] keys) {
        final List<Integer> boxedKeys = new ArrayList<>();
        for (final int key : keys) {
            boxedKeys.add(key);
        }
        return boxedKeys;
    }

    private static Callable<Integer> descendingWalker(IntObjectConcurrentSkipListMap<String> map,
            AtomicInteger finishedWriters) {
        return () -> {
            int walks = 0;
            while (finishedWriters.get() < DESCENDING_WRITERS) {
                checkDescendingWalk(boxed(map.keysToArrayDescending(0, DESCENDING_KEY_SPACE - 1)), 0,
                        DESCENDING_KEY_SPACE - 1);
                checkDescendingWalk(boxed(map.keyStreamDescending(500, 1_500).toArray()), 500, 1_500);
                final List<Integer> collected = new ArrayList<>();
                map.forEachDescending(500, 1_500, (key, value) -> {
                    assertEquals(valueOf(key), value, "the value of key " + key);
                    collected.add(key);
                });
                checkDescendingWalk(collected, 500, 1_500);
                walks++;
            }
            return walks;
        };
    }

    @Test
    void aDescendingWalkSeesEveryKeyPresentThroughoutAndInStrictlyDescendingOrderWhileWritersChurn()
            throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        for (int stable = 0; stable < DESCENDING_KEY_SPACE; stable += STABLE_STEP) {
            map.put(stable, valueOf(stable));
        }
        final AtomicInteger finishedWriters = new AtomicInteger();
        final List<Callable<Integer>> tasks = new ArrayList<>();
        for (int index = 0; index < DESCENDING_WRITERS; index++) {
            tasks.add(churnOutsideTheStableKeys(map, index, finishedWriters));
        }
        tasks.add(descendingWalker(map, finishedWriters));
        final List<Integer> results = runTogether(tasks);
        assertTrue(results.get(DESCENDING_WRITERS) > 0, "the walker made no walk");
    }

    private static final int LEAST_KEY = 10;

    private static final int SMALLER_KEY = 5;

    private static final String FIRST_VALUE = "100";

    private static final String SECOND_VALUE = "200";

    private static final String SMALLER_VALUE = "7";

    private static final int LEAST_KEY_POLLERS = 2;

    private static final int LEAST_KEY_WRITERS = 2;

    private static final int COUNTS = 2;

    /**
     * One key, {@code LEAST_KEY}, is the least key of the map except while the second writer holds the smaller key
     * {@code SMALLER_KEY}; the first writer enters it if it is absent and flips its value between two values; pollers
     * call {@code pollFirst}. Every mapping handed over for the least key must carry one of its two values, the
     * smaller key must carry its one value, and for each key the insertions must equal the removals and polls plus
     * what is left in the map, so no mapping is handed over twice and none is lost. This exercises the race that a
     * poll which checks first-ness before it reads the value can lose (the least key polled with a value it
     * held only while a smaller key was in the map), but it cannot prove the pair promise: the interleaving is rare
     * and the test can pass on a faulty poll.
     */
    @Test
    void aPollHandsOverTheLeastKeyOnlyWithAValueItHeldWhileASmallerKeyComesAndGoes() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final AtomicInteger runningWriters = new AtomicInteger(LEAST_KEY_WRITERS);
        final List<Callable<long[]>> tasks = new ArrayList<>();
        tasks.add(leastKeyFlipper(map, runningWriters));
        tasks.add(smallerKeyChurner(map, runningWriters));
        for (int index = 0; index < LEAST_KEY_POLLERS; index++) {
            tasks.add(leastKeyPoller(map, runningWriters));
        }
        final List<long[]> counts = runTogether(tasks);
        final long insertedLeast = counts.get(0)[0];
        final long insertedSmaller = counts.get(1)[0];
        final long removedSmaller = counts.get(1)[1];
        long polledLeast = 0;
        long polledSmaller = 0;
        for (int index = 2; index < counts.size(); index++) {
            polledLeast += counts.get(index)[0];
            polledSmaller += counts.get(index)[1];
        }
        final int[] left = map.keysToArray();
        long leastLeft = 0;
        long smallerLeft = 0;
        for (final int key : left) {
            if (key == LEAST_KEY) {
                leastLeft++;
            } else {
                assertEquals(SMALLER_KEY, key, "a key nobody entered");
                smallerLeft++;
            }
        }
        assertEquals(insertedLeast, polledLeast + leastLeft,
                "insertions of the least key against polls and what is left");
        assertEquals(insertedSmaller, removedSmaller + polledSmaller + smallerLeft,
                "insertions of the smaller key against removals, polls and what is left");
        assertEquals(left.length, map.size(), "size()");
    }

    private static Callable<long[]> leastKeyFlipper(IntObjectConcurrentSkipListMap<String> map,
            AtomicInteger runningWriters) {
        return () -> {
            long inserted = 0;
            try {
                for (int operation = 0; operation < OPERATIONS_PER_THREAD; operation++) {
                    if (map.putIfAbsent(LEAST_KEY, FIRST_VALUE) == null) {
                        inserted++;
                    } else if (operation % 2 == 0) {
                        map.replace(LEAST_KEY, SECOND_VALUE);
                    } else {
                        map.replace(LEAST_KEY, FIRST_VALUE);
                    }
                }
            } finally {
                runningWriters.decrementAndGet();
            }
            return new long[] {inserted};
        };
    }

    private static Callable<long[]> smallerKeyChurner(
            IntObjectConcurrentSkipListMap<String> map, AtomicInteger runningWriters) {
        return () -> {
            long inserted = 0;
            long removed = 0;
            try {
                for (int operation = 0; operation < OPERATIONS_PER_THREAD; operation++) {
                    if (map.putIfAbsent(SMALLER_KEY, SMALLER_VALUE) == null) {
                        inserted++;
                    }
                    if (map.remove(SMALLER_KEY) != null) {
                        removed++;
                    }
                }
            } finally {
                runningWriters.decrementAndGet();
            }
            return new long[] {inserted, removed};
        };
    }

    private static Callable<long[]> leastKeyPoller(IntObjectConcurrentSkipListMap<String> map,
            AtomicInteger runningWriters) {
        return () -> {
            final long[] polled = new long[COUNTS];
            final long[] polledKey = new long[1];
            final String[] polledValue = new String[1];
            while (true) {
                final boolean writersDone = runningWriters.get() == 0;
                if (map.pollFirst((key, value) -> {
                    polledKey[0] = key;
                    polledValue[0] = value;
                })) {
                    countLeastKeyPoll(polledKey[0], polledValue[0], polled);
                } else if (writersDone) {
                    return polled;
                }
            }
        };
    }

    private static void countLeastKeyPoll(long key, String value, long[] polled) {
        if (key == LEAST_KEY) {
            assertTrue(FIRST_VALUE.equals(value) || SECOND_VALUE.equals(value),
                    "the least key came with the value " + value);
            polled[0]++;
        } else {
            assertEquals(SMALLER_KEY, key, "a key nobody entered");
            assertEquals(SMALLER_VALUE, value, "the smaller key came with the value " + value);
            polled[1]++;
        }
    }

    private static final int COMPUTED_KEYS = 2_000;

    @Test
    void computeIfAbsentOnTheSameKeysHandsEveryThreadTheValueThatStays() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final List<Callable<Map<Integer, String>>> tasks = new ArrayList<>();
        for (int index = 0; index < ADDERS; index++) {
            final int owner = index;
            tasks.add(() -> {
                final Map<Integer, String> returned = new HashMap<>();
                for (int key = 0; key < COMPUTED_KEYS; key++) {
                    returned.put(Integer.valueOf(key), map.computeIfAbsent(key, ignoredKey -> "thread " + owner));
                }
                return returned;
            });
        }
        final List<Map<Integer, String>> allReturned = runTogether(tasks);

        assertEquals(COMPUTED_KEYS, map.size());
        for (final Map<Integer, String> returned : allReturned) {
            for (final Map.Entry<Integer, String> entry : returned.entrySet()) {
                assertEquals(map.get(entry.getKey()), entry.getValue(), "the value returned for key " + entry.getKey());
            }
        }
    }
}
