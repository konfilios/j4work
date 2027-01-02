// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Random;
import java.util.Set;
import java.util.Spliterator;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;

/**
 * The contract of the sorted map that the differential test does not pin by comparison: the order of every traversal,
 * the results on an empty map, the constructors, the refusal of a range with its bounds the wrong way round, and the
 * outcome of several threads updating one map. The concurrent tests are the ones a lost update under the monitor of a
 * node, or a deletion that races a replacement, would fail: the final sums of {@code addAndGet}, {@code merge} and
 * {@code updateValue} on shared keys must be exact.
 */
class LongLongConcurrentSkipListMapContractTest {

    private static final long ABSENT = -777;

    private static final long ABSENT_KEY = -777;

    private static final int THREADS = 4;

    private static final int SHARED_KEYS = 8;

    private static final int INCREMENTS_PER_THREAD = 20_000;

    private static final int KEYS = 4_000;

    private static final long TIMEOUT_SECONDS = 120L;

    private static LongLongConcurrentSkipListMap shuffledMap(long... keys) {
        final List<Long> boxed = new ArrayList<>();
        for (final long key : keys) {
            boxed.add(key);
        }
        Collections.shuffle(boxed, new Random(17L));
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        for (final long key : boxed) {
            map.put(key, (long) (key * 10));
        }
        return map;
    }

    @Test
    void everyTraversalIsAscendingByKey() {
        final long[] sorted = {Long.MIN_VALUE, -5, -1, 0, 3, 4, 100, Long.MAX_VALUE};
        final LongLongConcurrentSkipListMap map = shuffledMap(sorted);
        assertArrayEquals(sorted, map.keysToArray());
        final List<Long> keysSeen = new ArrayList<>();
        final List<Long> valuesSeen = new ArrayList<>();
        map.forEach((key, value) -> {
            keysSeen.add(key);
            valuesSeen.add(value);
        });
        final List<Long> expectedKeys = new ArrayList<>();
        final List<Long> expectedValues = new ArrayList<>();
        for (final long key : sorted) {
            expectedKeys.add(key);
            expectedValues.add((long) (key * 10));
        }
        assertEquals(expectedKeys, keysSeen);
        assertEquals(expectedValues, valuesSeen);
        final PrimitiveIterator.OfLong values = map.valueIterator();
        for (final long value : expectedValues) {
            assertEquals(value, values.nextLong());
        }
        assertFalse(values.hasNext());
        assertArrayEquals(sorted, map.keyStream().toArray());
        assertArrayEquals(sorted, map.keyStream().parallel().toArray());
        assertEquals(expectedValues, map.stream((key, value) -> value).toList());
        assertThrows(UnsupportedOperationException.class, () -> map.keyIterator().remove());
    }

    @Test
    void anEmptyMapHasNoEndNoNeighbourAndNothingToPoll() {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals("{}", map.toString());
        assertEquals(0, map.hashCode());
        assertEquals(OptionalLong.empty(), map.findFirstKey());
        assertEquals(OptionalLong.empty(), map.findLastKey());
        assertEquals(ABSENT_KEY, map.lastKeyOrDefault(ABSENT_KEY));
        assertEquals(OptionalLong.empty(), map.findCeilingKey(0));
        assertEquals(ABSENT_KEY, map.floorKeyOrDefault(0, ABSENT_KEY));
        assertFalse(map.pollFirst((key, value) -> {
            throw new AssertionError("the consumer must not run");
        }));
        assertFalse(map.pollLast((key, value) -> {
            throw new AssertionError("the consumer must not run");
        }));
        assertFalse(map.remove(1));
        assertFalse(map.replace(1, 2));
        assertEquals(ABSENT, map.computeIfPresent(1, ABSENT, (key, value) -> value + 1));
        assertEquals(0, map.keysToArray().length);
        assertTrue(map.isEmpty());
    }


    @Test
    void theConstructorsEnterTheirMappings() {
        final LongLongConcurrentSkipListMap fromArrays =
                new LongLongConcurrentSkipListMap(new long[] {3, 1, 3}, new long[] {30, 10, 31});
        assertEquals("{1=" + Long.valueOf(10) + ", 3=" + Long.valueOf(31) + "}", fromArrays.toString());
        assertEquals(fromArrays, new LongLongConcurrentSkipListMap(fromArrays));
        final Map<Long, Long> boxed = new HashMap<>();
        boxed.put(Long.valueOf(2), Long.valueOf(20));
        assertEquals("{2=" + Long.valueOf(20) + "}", new LongLongConcurrentSkipListMap(boxed).toString());
        boxed.put(null, Long.valueOf(1));
        assertThrows(NullPointerException.class, () -> new LongLongConcurrentSkipListMap(boxed));
        assertThrows(IllegalArgumentException.class,
                () -> new LongLongConcurrentSkipListMap(new long[] {1}, new long[0]));
        assertThrows(NullPointerException.class,
                () -> new LongLongConcurrentSkipListMap((long[]) null, new long[0]));
    }

    @Test
    void aRangeWithItsBoundsTheWrongWayRoundIsRefusedAndNamesThem() {
        final LongLongConcurrentSkipListMap map = shuffledMap(1, 2, 3, 4, 5);
        assertThrows(IllegalArgumentException.class, () -> map.keysToArray(3, 2));
        assertThrows(IllegalArgumentException.class, () -> map.keyStream(3, 2));
        assertThrows(IllegalArgumentException.class, () -> map.removeRange(3, 2));
        assertThrows(IllegalArgumentException.class, () -> map.forEach(3, 2, (key, value) -> { }));
        assertThrows(IllegalArgumentException.class, () -> map.forEachWhile(3, 2, (key, value) -> true));
        final String message = "firstKey (3) is greater than lastKey (2)";
        assertEquals(message,
                assertThrows(IllegalArgumentException.class, () -> map.keysToArray(3, 2)).getMessage());
        assertEquals(message, assertThrows(IllegalArgumentException.class, () -> map.removeRange(3, 2)).getMessage());
        assertEquals(5, map.size());
    }

    @Test
    void aRangeOfOneKeyHoldsThatKeyAndARangeIncludesBothBounds() {
        final LongLongConcurrentSkipListMap map = shuffledMap(1, 2, 3, 4, 5);
        assertArrayEquals(new long[] {3}, map.keysToArray(3, 3));
        assertArrayEquals(new long[] {3}, map.keyStream(3, 3).toArray());
        assertArrayEquals(new long[] {2, 3, 4, 5}, map.keysToArray(2, 5));
        assertEquals(0, map.keysToArray(6, 6).length);
        assertFalse(map.removeRange(6, 7));
        assertTrue(map.removeRange(3, 3));
        assertTrue(map.removeRange(2, 5));
        assertEquals("{1=" + Long.valueOf(10) + "}", map.toString());
    }

    @Test
    void aRangeThatEndsAtTheGreatestLongIncludesItAndOneThatStartsAtTheLeastLongIncludesIt() {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        map.put(Long.MIN_VALUE, 1);
        map.put(0, 2);
        map.put(Long.MAX_VALUE, 3);
        assertArrayEquals(new long[] {0, Long.MAX_VALUE}, map.keysToArray(0, Long.MAX_VALUE));
        assertArrayEquals(new long[] {Long.MAX_VALUE}, map.keyStream(Long.MAX_VALUE, Long.MAX_VALUE).toArray());
        assertArrayEquals(new long[] {Long.MIN_VALUE, 0}, map.keysToArray(Long.MIN_VALUE, 0));
        assertEquals(3, map.keysToArray(Long.MIN_VALUE, Long.MAX_VALUE).length);
        assertTrue(map.removeRange(Long.MAX_VALUE, Long.MAX_VALUE));
        assertTrue(map.removeRange(Long.MIN_VALUE, Long.MIN_VALUE));
        assertEquals("{0=" + Long.valueOf(2) + "}", map.toString());
    }

    @Test
    void aValueIsReadWithItsKeyAfterAReplacementAndNeverAfterARemoval() {
        final LongLongConcurrentSkipListMap map = shuffledMap(1, 2);
        assertTrue(map.replace(1, 99));
        assertEquals(99, map.getOrDefault(1, ABSENT));
        assertTrue(map.remove(1));
        assertFalse(map.replace(1, 5));
        assertEquals(ABSENT, map.getOrDefault(1, ABSENT));
        assertFalse(map.putIfAbsent(2, 7));
        assertEquals(20, map.getOrDefault(2, ABSENT));
        assertEquals(20, map.compute(2, ABSENT, (key, value) -> value));
        assertEquals(ABSENT, map.compute(2, ABSENT, (key, value) -> ABSENT));
        assertTrue(map.isEmpty());
    }

    @Test
    void addAndGetOnSharedKeysLosesNoUpdate() throws Exception {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        runConcurrently(THREADS, thread -> {
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                map.addAndGet(count % SHARED_KEYS, 1);
            }
            return null;
        });
        assertEveryKeyHolds(map, THREADS * INCREMENTS_PER_THREAD / SHARED_KEYS);
    }

    @Test
    void mergeOnSharedKeysLosesNoUpdate() throws Exception {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        runConcurrently(THREADS, thread -> {
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                map.merge(count % SHARED_KEYS, 1, Long::sum);
            }
            return null;
        });
        assertEveryKeyHolds(map, THREADS * INCREMENTS_PER_THREAD / SHARED_KEYS);
    }

    @Test
    void updateValueAndGetAndAddOnSharedKeysLoseNoUpdate() throws Exception {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        runConcurrently(THREADS, thread -> {
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                if (thread % 2 == 0) {
                    map.updateValue(count % SHARED_KEYS, 0, (key, value) -> value + 1);
                } else {
                    map.getAndAdd(count % SHARED_KEYS, 1);
                }
            }
            return null;
        });
        assertEveryKeyHolds(map, THREADS * INCREMENTS_PER_THREAD / SHARED_KEYS);
    }

    @Test
    void addAndGetNeverReturnsTheSameSumTwice() throws Exception {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        final List<List<Long>> returned = runConcurrently(THREADS, thread -> {
            final List<Long> sums = new ArrayList<>();
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                sums.add(map.addAndGet(0, 1));
            }
            return sums;
        });
        final Set<Long> distinct = new HashSet<>();
        for (final List<Long> sums : returned) {
            distinct.addAll(sums);
        }
        assertEquals(THREADS * INCREMENTS_PER_THREAD, distinct.size());
        assertEquals(THREADS * INCREMENTS_PER_THREAD, map.getOrDefault(0, ABSENT));
    }

    @Test
    void aRemovalAndReplacementsOfOneKeyNeverBothSucceedOnTheSameValue() throws Exception {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        final AtomicInteger rounds = new AtomicInteger();
        final List<List<Long>> returned = runConcurrently(THREADS, thread -> {
            final List<Long> removedValues = new ArrayList<>();
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                final long value = thread * INCREMENTS_PER_THREAD + count;
                if (thread == 0) {
                    final long removed = map.removeOrDefault(1, ABSENT);
                    if (removed != ABSENT) {
                        removedValues.add(removed);
                    }
                } else {
                    map.put(1, value);
                    rounds.incrementAndGet();
                }
            }
            return removedValues;
        });
        final Set<Long> removed = new HashSet<>(returned.get(0));
        assertEquals(returned.get(0).size(), removed.size(), "a value was removed twice");
        for (final long value : removed) {
            assertTrue(value >= INCREMENTS_PER_THREAD && value < THREADS * INCREMENTS_PER_THREAD,
                    "a removed value that no thread put: " + value);
        }
        assertTrue(rounds.get() > 0);
    }

    @Test
    void threadsInsertingDisjointKeysLeaveAnAscendingMapOfTheRightSize() throws Exception {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        runConcurrently(THREADS, thread -> {
            for (int key = thread; key < KEYS; key += THREADS) {
                map.put(key, key * 2);
            }
            return null;
        });
        assertEquals(KEYS, map.size());
        final long[] keys = map.keysToArray();
        for (int index = 0; index < KEYS; index++) {
            assertEquals(index, keys[index]);
            assertEquals(index * 2, map.getOrDefault(index, ABSENT));
        }
    }

    @Test
    void threadsPollingTheFirstMappingGetEachMappingExactlyOnce() throws Exception {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        for (int key = 0; key < KEYS; key++) {
            map.put(key, key * 3);
        }
        final List<List<Long>> polled = runConcurrently(THREADS, thread -> {
            final List<Long> keys = new ArrayList<>();
            boolean polledOne = true;
            while (polledOne) {
                if (thread % 2 == 0) {
                    polledOne = map.pollFirst((key, value) -> record(keys, key, value));
                } else {
                    polledOne = map.pollLast((key, value) -> record(keys, key, value));
                }
            }
            return keys;
        });
        final Set<Long> distinct = new HashSet<>();
        int total = 0;
        for (final List<Long> keys : polled) {
            total += keys.size();
            distinct.addAll(keys);
        }
        assertEquals(KEYS, total);
        assertEquals(KEYS, distinct.size());
        assertTrue(map.isEmpty());
    }

    private static void record(List<Long> keys, long key, long value) {
        assertEquals(key * 3, value, "a polled key came with another mapping's value");
        keys.add(key);
    }

    @Test
    void threadsMixingEveryUpdateLeaveAConsistentAscendingMap() throws Exception {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        runConcurrently(THREADS, thread -> {
            final Random random = new Random(thread);
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                mixedUpdate(map, random.nextInt(8), random.nextInt(64));
            }
            return null;
        });
        final long[] keys = map.keysToArray();
        for (int index = 1; index < keys.length; index++) {
            assertTrue(keys[index - 1] < keys[index], "keys not strictly ascending at " + index);
        }
        assertEquals(keys.length, map.size());
        assertEquals(keys.length, map.valuesToArray().length);
        for (final long key : keys) {
            assertTrue(map.containsKey(key));
        }
    }

    private static void mixedUpdate(LongLongConcurrentSkipListMap map, int operation, long key) {
        switch (operation) {
            case 0 -> map.put(key, (long) key);
            case 1 -> map.remove(key);
            case 2 -> map.addAndGet(key, 1);
            case 3 -> map.compute(key, ABSENT, (k, value) -> value == ABSENT ? (long) k : ABSENT);
            case 4 -> map.merge(key, 1, Long::sum);
            case 5 -> map.pollFirst((k, value) -> { });
            case 6 -> map.putIfAbsent(key, (long) key);
            default -> map.computeIfAbsent(key, k -> (long) k);
        }
    }

    private static void assertEveryKeyHolds(LongLongConcurrentSkipListMap map, long expected) {
        assertEquals(SHARED_KEYS, map.size());
        for (int key = 0; key < SHARED_KEYS; key++) {
            assertEquals(expected, map.getOrDefault(key, ABSENT), "key " + key);
        }
    }

    /**
     * Runs the task on the given number of threads, started together, and returns what each returned, in thread order.
     */
    private static <T> List<T> runConcurrently(int threads, IntFunction<T> task) throws Exception {
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            final CountDownLatch start = new CountDownLatch(1);
            final List<Future<T>> futures = new ArrayList<>();
            for (int thread = 0; thread < threads; thread++) {
                final int index = thread;
                final Callable<T> call = () -> {
                    start.await();
                    return task.apply(index);
                };
                futures.add(executor.submit(call));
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

    private static <T> T await(Future<T> future) throws InterruptedException, ExecutionException, TimeoutException {
        return future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    @Test
    void descendingRangesRunFromTheGreatestKeyOfTheRangeDownAndStopEarly() {
        final LongLongConcurrentSkipListMap map = shuffledMap(1, 2, 3, 4, 5, 6, 7, 8, 9);
        final long[] expected = {7, 6, 5, 4, 3};
        assertArrayEquals(expected, map.keysToArrayDescending(3, 7));
        assertArrayEquals(expected, map.keyStreamDescending(3, 7).toArray());
        final List<Long> seen = new ArrayList<>();
        map.forEachDescending(3, 7, (key, value) -> {
            assertEquals((long) (key * 10), value);
            seen.add(key);
        });
        assertEquals(Arrays.stream(new long[] {7, 6, 5, 4, 3}).boxed().toList(), seen);
        final List<Long> prefix = new ArrayList<>();
        assertFalse(map.forEachWhileDescending(3, 7, (key, value) -> {
            prefix.add(key);
            return key > 6;
        }));
        assertEquals(Arrays.stream(new long[] {7, 6}).boxed().toList(), prefix);
        assertTrue(map.forEachWhileDescending(3, 7, (key, value) -> true));
        assertEquals(9, map.keysToArrayDescending(Long.MIN_VALUE, Long.MAX_VALUE)[0]);
    }

    @Test
    void aDescendingRangeIncludesBothBoundsAtTheExtremesOfLong() {
        final LongLongConcurrentSkipListMap map = new LongLongConcurrentSkipListMap();
        map.put(Long.MIN_VALUE, 1);
        map.put(0, 2);
        map.put(Long.MAX_VALUE, 3);
        assertArrayEquals(new long[] {Long.MAX_VALUE, 0}, map.keysToArrayDescending(0, Long.MAX_VALUE));
        assertArrayEquals(new long[] {0, Long.MIN_VALUE}, map.keysToArrayDescending(Long.MIN_VALUE, 0));
        assertArrayEquals(new long[] {Long.MIN_VALUE},
                map.keyStreamDescending(Long.MIN_VALUE, Long.MIN_VALUE).toArray());
        assertArrayEquals(new long[] {Long.MAX_VALUE, 0, Long.MIN_VALUE},
                map.keysToArrayDescending(Long.MIN_VALUE, Long.MAX_VALUE));
        final List<Long> seen = new ArrayList<>();
        map.forEachDescending(Long.MAX_VALUE, Long.MAX_VALUE, (key, value) -> seen.add(value));
        assertEquals(List.of(Long.valueOf(3)), seen);
    }

    @Test
    void aDescendingRangeWithNoKeyIsEmptyAndOneWithTheBoundsTheWrongWayRoundIsRefused() {
        final LongLongConcurrentSkipListMap map = shuffledMap(1, 2, 3);
        assertEquals(0, map.keysToArrayDescending(6, 7).length);
        assertEquals(0, map.keyStreamDescending(-5, 0).count());
        assertTrue(map.forEachWhileDescending(6, 7, (key, value) -> false));
        final LongLongConcurrentSkipListMap empty = new LongLongConcurrentSkipListMap();
        assertEquals(0, empty.keysToArrayDescending(Long.MIN_VALUE, Long.MAX_VALUE).length);
        final String message = "firstKey (5) is greater than lastKey (3)";
        assertEquals(message, assertThrows(IllegalArgumentException.class,
                () -> map.forEachDescending(5, 3, (key, value) -> { })).getMessage());
        assertEquals(message, assertThrows(IllegalArgumentException.class,
                () -> map.forEachWhileDescending(5, 3, (key, value) -> true)).getMessage());
        assertEquals(message,
                assertThrows(IllegalArgumentException.class, () -> map.keysToArrayDescending(5, 3)).getMessage());
        assertEquals(message,
                assertThrows(IllegalArgumentException.class, () -> map.keyStreamDescending(5, 3)).getMessage());
    }

    @Test
    void thePollsHandOverTheLeastAndTheGreatestMappingWithItsCurrentValueAndRemoveIt() {
        final LongLongConcurrentSkipListMap map = shuffledMap(3, 1, 2, 5, 4);
        map.replace(1, 111);
        map.replace(5, 555);
        final long[] handed = new long[2];
        assertTrue(map.pollFirst((key, value) -> {
            handed[0] = key;
            handed[1] = value;
        }));
        assertArrayEquals(new long[] {1, 111}, handed);
        assertTrue(map.pollLast((key, value) -> {
            handed[0] = key;
            handed[1] = value;
        }));
        assertArrayEquals(new long[] {5, 555}, handed);
        assertArrayEquals(new long[] {2, 3, 4}, map.keysToArray());
        assertEquals(3, map.size());
        assertFalse(map.containsKey(1));
        assertFalse(map.containsKey(5));
    }

    @Test
    void theKeyStreamsOfAMapReportOrderedDistinctNonNullConcurrentAndNeitherSizedNorSorted() {
        final LongLongConcurrentSkipListMap map = shuffledMap(1, 2, 3);
        assertStreamCharacteristics(map.keyStream().spliterator());
        assertStreamCharacteristics(map.keyStream(1, 3).spliterator());
        assertStreamCharacteristics(map.keyStreamDescending(1, 3).spliterator());
    }

    @Test
    void theValueStreamOfAMapIsOrderedAndNotDistinctBecauseValuesRepeat() {
        final LongLongConcurrentSkipListMap map = shuffledMap(1, 2, 3);
        final int characteristics = map.valueStream().spliterator().characteristics();
        final int required = Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.CONCURRENT;
        assertEquals(required, characteristics & required, "a characteristic is missing");
        assertEquals(0, characteristics & (Spliterator.DISTINCT | Spliterator.SIZED | Spliterator.SORTED),
                "the stream claims distinct values, a size or a sort order");
    }

    @Test
    void theKeyStreamOfAMapIsDistinct() {
        final LongLongConcurrentSkipListMap map = shuffledMap(1, 2, 3);
        assertEquals(Spliterator.DISTINCT, map.keyStream().spliterator().characteristics() & Spliterator.DISTINCT);
    }

    private static void assertStreamCharacteristics(Spliterator<?> spliterator) {
        final int required = Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.CONCURRENT;
        assertEquals(required, spliterator.characteristics() & required, "a characteristic is missing");
        assertEquals(0, spliterator.characteristics() & (Spliterator.SIZED | Spliterator.SORTED),
                "the stream claims a size or a sort order");
    }
}
