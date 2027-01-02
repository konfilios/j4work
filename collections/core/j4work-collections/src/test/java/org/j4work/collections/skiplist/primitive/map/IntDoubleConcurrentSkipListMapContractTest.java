// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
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
class IntDoubleConcurrentSkipListMapContractTest {

    private static final double ABSENT = -777;

    private static final int ABSENT_KEY = -777;

    private static final int THREADS = 4;

    private static final int SHARED_KEYS = 8;

    private static final int INCREMENTS_PER_THREAD = 20_000;

    private static final int KEYS = 4_000;

    private static final long TIMEOUT_SECONDS = 120L;

    private static IntDoubleConcurrentSkipListMap shuffledMap(int... keys) {
        final List<Integer> boxed = new ArrayList<>();
        for (final int key : keys) {
            boxed.add(key);
        }
        Collections.shuffle(boxed, new Random(17L));
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        for (final int key : boxed) {
            map.put(key, (double) (key * 10));
        }
        return map;
    }

    @Test
    void everyTraversalIsAscendingByKey() {
        final int[] sorted = {Integer.MIN_VALUE, -5, -1, 0, 3, 4, 100, Integer.MAX_VALUE};
        final IntDoubleConcurrentSkipListMap map = shuffledMap(sorted);
        assertArrayEquals(sorted, map.keysToArray());
        final List<Integer> keysSeen = new ArrayList<>();
        final List<Double> valuesSeen = new ArrayList<>();
        map.forEach((key, value) -> {
            keysSeen.add(key);
            valuesSeen.add(value);
        });
        final List<Integer> expectedKeys = new ArrayList<>();
        final List<Double> expectedValues = new ArrayList<>();
        for (final int key : sorted) {
            expectedKeys.add(key);
            expectedValues.add((double) (key * 10));
        }
        assertEquals(expectedKeys, keysSeen);
        assertEquals(expectedValues, valuesSeen);
        final PrimitiveIterator.OfDouble values = map.valueIterator();
        for (final double value : expectedValues) {
            assertEquals(value, values.nextDouble());
        }
        assertFalse(values.hasNext());
        assertArrayEquals(sorted, map.keyStream().toArray());
        assertArrayEquals(sorted, map.keyStream().parallel().toArray());
        assertEquals(expectedValues, map.stream((key, value) -> value).toList());
        assertThrows(UnsupportedOperationException.class, () -> map.keyIterator().remove());
    }

    @Test
    void anEmptyMapHasNoEndNoNeighbourAndNothingToPoll() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals("{}", map.toString());
        assertEquals(0, map.hashCode());
        assertEquals(OptionalInt.empty(), map.findFirstKey());
        assertEquals(OptionalInt.empty(), map.findLastKey());
        assertEquals(ABSENT_KEY, map.lastKeyOrDefault(ABSENT_KEY));
        assertEquals(OptionalInt.empty(), map.findCeilingKey(0));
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
        final IntDoubleConcurrentSkipListMap fromArrays =
                new IntDoubleConcurrentSkipListMap(new int[] {3, 1, 3}, new double[] {30, 10, 31});
        assertEquals("{1=" + Double.valueOf(10) + ", 3=" + Double.valueOf(31) + "}", fromArrays.toString());
        assertEquals(fromArrays, new IntDoubleConcurrentSkipListMap(fromArrays));
        final Map<Integer, Double> boxed = new HashMap<>();
        boxed.put(Integer.valueOf(2), Double.valueOf(20));
        assertEquals("{2=" + Double.valueOf(20) + "}", new IntDoubleConcurrentSkipListMap(boxed).toString());
        boxed.put(null, Double.valueOf(1));
        assertThrows(NullPointerException.class, () -> new IntDoubleConcurrentSkipListMap(boxed));
        assertThrows(IllegalArgumentException.class,
                () -> new IntDoubleConcurrentSkipListMap(new int[] {1}, new double[0]));
        assertThrows(NullPointerException.class,
                () -> new IntDoubleConcurrentSkipListMap((int[]) null, new double[0]));
    }

    @Test
    void aRangeWithItsBoundsTheWrongWayRoundIsRefusedAndNamesThem() {
        final IntDoubleConcurrentSkipListMap map = shuffledMap(1, 2, 3, 4, 5);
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
        final IntDoubleConcurrentSkipListMap map = shuffledMap(1, 2, 3, 4, 5);
        assertArrayEquals(new int[] {3}, map.keysToArray(3, 3));
        assertArrayEquals(new int[] {3}, map.keyStream(3, 3).toArray());
        assertArrayEquals(new int[] {2, 3, 4, 5}, map.keysToArray(2, 5));
        assertEquals(0, map.keysToArray(6, 6).length);
        assertFalse(map.removeRange(6, 7));
        assertTrue(map.removeRange(3, 3));
        assertTrue(map.removeRange(2, 5));
        assertEquals("{1=" + Double.valueOf(10) + "}", map.toString());
    }

    @Test
    void aRangeThatEndsAtTheGreatestIntIncludesItAndOneThatStartsAtTheLeastIntIncludesIt() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        map.put(Integer.MIN_VALUE, 1);
        map.put(0, 2);
        map.put(Integer.MAX_VALUE, 3);
        assertArrayEquals(new int[] {0, Integer.MAX_VALUE}, map.keysToArray(0, Integer.MAX_VALUE));
        assertArrayEquals(new int[] {Integer.MAX_VALUE}, map.keyStream(Integer.MAX_VALUE, Integer.MAX_VALUE).toArray());
        assertArrayEquals(new int[] {Integer.MIN_VALUE, 0}, map.keysToArray(Integer.MIN_VALUE, 0));
        assertEquals(3, map.keysToArray(Integer.MIN_VALUE, Integer.MAX_VALUE).length);
        assertTrue(map.removeRange(Integer.MAX_VALUE, Integer.MAX_VALUE));
        assertTrue(map.removeRange(Integer.MIN_VALUE, Integer.MIN_VALUE));
        assertEquals("{0=" + Double.valueOf(2) + "}", map.toString());
    }

    @Test
    void aValueIsReadWithItsKeyAfterAReplacementAndNeverAfterARemoval() {
        final IntDoubleConcurrentSkipListMap map = shuffledMap(1, 2);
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
    void aStoredNanIsTheSameValueAsAnyNanForTheMatchingRemove() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        map.put(1, Double.NaN);
        assertTrue(map.containsValue(Double.NaN));
        assertTrue(map.containsValue(Double.longBitsToDouble(0x7ff8000000000001L)));
        assertTrue(map.remove(1, Double.longBitsToDouble(0x7ff8000000000001L)));
        assertTrue(map.isEmpty());
    }

    @Test
    void aStoredNanIsReplacedWhenTheExpectedValueIsNan() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        map.put(1, Double.NaN);
        assertFalse(map.replace(1, 5, 6));
        assertTrue(map.replace(1, Double.NaN, 7));
        assertEquals(7, map.getOrDefault(1, ABSENT));
        assertFalse(map.containsValue(Double.NaN));
    }

    @Test
    void zeroAndNegativeZeroAreDifferentValues() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        map.put(1, 0.0);
        assertFalse(map.containsValue(-0.0));
        assertFalse(map.remove(1, -0.0));
        assertFalse(map.replace(1, -0.0, 5));
        assertTrue(map.containsValue(0.0));
        assertTrue(map.remove(1, 0.0));
    }

    @Test
    void twoMapsWithNanUnderTheSameKeyAreEqualAndZeroDiffersFromNegativeZero() {
        final IntDoubleConcurrentSkipListMap first = new IntDoubleConcurrentSkipListMap();
        final IntDoubleConcurrentSkipListMap second = new IntDoubleConcurrentSkipListMap();
        first.put(1, Double.NaN);
        second.put(1, Double.longBitsToDouble(0x7ff8000000000001L));
        assertEquals(first, second);
        final IntDoubleConcurrentSkipListMap positiveZero = new IntDoubleConcurrentSkipListMap();
        final IntDoubleConcurrentSkipListMap negativeZero = new IntDoubleConcurrentSkipListMap();
        positiveZero.put(1, 0.0);
        negativeZero.put(1, -0.0);
        assertNotEquals(positiveZero, negativeZero);
    }

    @Test
    void pollLastEndsAndHandsOverANanHeldByTheGreatestKey() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        map.put(1, 10);
        map.put(2, Double.NaN);
        final double[] handed = new double[2];
        final boolean polled = assertTimeoutPreemptively(Duration.ofSeconds(5), () -> map.pollLast((key, value) -> {
            handed[0] = key;
            handed[1] = value;
        }));
        assertTrue(polled);
        assertArrayEquals(new double[] {2, Double.NaN}, handed);
        assertFalse(map.containsKey(2));
    }

    @Test
    void pollFirstEndsAndHandsOverANanHeldByTheLeastKey() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        map.put(1, Double.NaN);
        map.put(2, 20);
        final double[] handed = new double[2];
        final boolean polled = assertTimeoutPreemptively(Duration.ofSeconds(5), () -> map.pollFirst((key, value) -> {
            handed[0] = key;
            handed[1] = value;
        }));
        assertTrue(polled);
        assertArrayEquals(new double[] {1, Double.NaN}, handed);
        assertFalse(map.containsKey(1));
    }

    @Test
    void addAndGetOnSharedKeysLosesNoUpdate() throws Exception {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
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
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        runConcurrently(THREADS, thread -> {
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                map.merge(count % SHARED_KEYS, 1, Double::sum);
            }
            return null;
        });
        assertEveryKeyHolds(map, THREADS * INCREMENTS_PER_THREAD / SHARED_KEYS);
    }

    @Test
    void updateValueAndGetAndAddOnSharedKeysLoseNoUpdate() throws Exception {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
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
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        final List<List<Double>> returned = runConcurrently(THREADS, thread -> {
            final List<Double> sums = new ArrayList<>();
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                sums.add(map.addAndGet(0, 1));
            }
            return sums;
        });
        final Set<Double> distinct = new HashSet<>();
        for (final List<Double> sums : returned) {
            distinct.addAll(sums);
        }
        assertEquals(THREADS * INCREMENTS_PER_THREAD, distinct.size());
        assertEquals(THREADS * INCREMENTS_PER_THREAD, map.getOrDefault(0, ABSENT));
    }

    @Test
    void aRemovalAndReplacementsOfOneKeyNeverBothSucceedOnTheSameValue() throws Exception {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        final AtomicInteger rounds = new AtomicInteger();
        final List<List<Double>> returned = runConcurrently(THREADS, thread -> {
            final List<Double> removedValues = new ArrayList<>();
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                final double value = thread * INCREMENTS_PER_THREAD + count;
                if (thread == 0) {
                    final double removed = map.removeOrDefault(1, ABSENT);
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
        final Set<Double> removed = new HashSet<>(returned.get(0));
        assertEquals(returned.get(0).size(), removed.size(), "a value was removed twice");
        for (final double value : removed) {
            assertTrue(value >= INCREMENTS_PER_THREAD && value < THREADS * INCREMENTS_PER_THREAD,
                    "a removed value that no thread put: " + value);
        }
        assertTrue(rounds.get() > 0);
    }

    @Test
    void threadsInsertingDisjointKeysLeaveAnAscendingMapOfTheRightSize() throws Exception {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        runConcurrently(THREADS, thread -> {
            for (int key = thread; key < KEYS; key += THREADS) {
                map.put(key, key * 2);
            }
            return null;
        });
        assertEquals(KEYS, map.size());
        final int[] keys = map.keysToArray();
        for (int index = 0; index < KEYS; index++) {
            assertEquals(index, keys[index]);
            assertEquals(index * 2, map.getOrDefault(index, ABSENT));
        }
    }

    @Test
    void threadsPollingTheFirstMappingGetEachMappingExactlyOnce() throws Exception {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        for (int key = 0; key < KEYS; key++) {
            map.put(key, key * 3);
        }
        final List<List<Integer>> polled = runConcurrently(THREADS, thread -> {
            final List<Integer> keys = new ArrayList<>();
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
        final Set<Integer> distinct = new HashSet<>();
        int total = 0;
        for (final List<Integer> keys : polled) {
            total += keys.size();
            distinct.addAll(keys);
        }
        assertEquals(KEYS, total);
        assertEquals(KEYS, distinct.size());
        assertTrue(map.isEmpty());
    }

    private static void record(List<Integer> keys, int key, double value) {
        assertEquals(key * 3, value, "a polled key came with another mapping's value");
        keys.add(key);
    }

    @Test
    void threadsMixingEveryUpdateLeaveAConsistentAscendingMap() throws Exception {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        runConcurrently(THREADS, thread -> {
            final Random random = new Random(thread);
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                mixedUpdate(map, random.nextInt(8), random.nextInt(64));
            }
            return null;
        });
        final int[] keys = map.keysToArray();
        for (int index = 1; index < keys.length; index++) {
            assertTrue(keys[index - 1] < keys[index], "keys not strictly ascending at " + index);
        }
        assertEquals(keys.length, map.size());
        assertEquals(keys.length, map.valuesToArray().length);
        for (final int key : keys) {
            assertTrue(map.containsKey(key));
        }
    }

    private static void mixedUpdate(IntDoubleConcurrentSkipListMap map, int operation, int key) {
        switch (operation) {
            case 0 -> map.put(key, (double) key);
            case 1 -> map.remove(key);
            case 2 -> map.addAndGet(key, 1);
            case 3 -> map.compute(key, ABSENT, (k, value) -> value == ABSENT ? (double) k : ABSENT);
            case 4 -> map.merge(key, 1, Double::sum);
            case 5 -> map.pollFirst((k, value) -> { });
            case 6 -> map.putIfAbsent(key, (double) key);
            default -> map.computeIfAbsent(key, k -> (double) k);
        }
    }

    private static void assertEveryKeyHolds(IntDoubleConcurrentSkipListMap map, double expected) {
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
        final IntDoubleConcurrentSkipListMap map = shuffledMap(1, 2, 3, 4, 5, 6, 7, 8, 9);
        final int[] expected = {7, 6, 5, 4, 3};
        assertArrayEquals(expected, map.keysToArrayDescending(3, 7));
        assertArrayEquals(expected, map.keyStreamDescending(3, 7).toArray());
        final List<Integer> seen = new ArrayList<>();
        map.forEachDescending(3, 7, (key, value) -> {
            assertEquals((double) (key * 10), value);
            seen.add(key);
        });
        assertEquals(Arrays.stream(new int[] {7, 6, 5, 4, 3}).boxed().toList(), seen);
        final List<Integer> prefix = new ArrayList<>();
        assertFalse(map.forEachWhileDescending(3, 7, (key, value) -> {
            prefix.add(key);
            return key > 6;
        }));
        assertEquals(Arrays.stream(new int[] {7, 6}).boxed().toList(), prefix);
        assertTrue(map.forEachWhileDescending(3, 7, (key, value) -> true));
        assertEquals(9, map.keysToArrayDescending(Integer.MIN_VALUE, Integer.MAX_VALUE)[0]);
    }

    @Test
    void aDescendingRangeIncludesBothBoundsAtTheExtremesOfLong() {
        final IntDoubleConcurrentSkipListMap map = new IntDoubleConcurrentSkipListMap();
        map.put(Integer.MIN_VALUE, 1);
        map.put(0, 2);
        map.put(Integer.MAX_VALUE, 3);
        assertArrayEquals(new int[] {Integer.MAX_VALUE, 0}, map.keysToArrayDescending(0, Integer.MAX_VALUE));
        assertArrayEquals(new int[] {0, Integer.MIN_VALUE}, map.keysToArrayDescending(Integer.MIN_VALUE, 0));
        assertArrayEquals(new int[] {Integer.MIN_VALUE},
                map.keyStreamDescending(Integer.MIN_VALUE, Integer.MIN_VALUE).toArray());
        assertArrayEquals(new int[] {Integer.MAX_VALUE, 0, Integer.MIN_VALUE},
                map.keysToArrayDescending(Integer.MIN_VALUE, Integer.MAX_VALUE));
        final List<Double> seen = new ArrayList<>();
        map.forEachDescending(Integer.MAX_VALUE, Integer.MAX_VALUE, (key, value) -> seen.add(value));
        assertEquals(List.of(Double.valueOf(3)), seen);
    }

    @Test
    void aDescendingRangeWithNoKeyIsEmptyAndOneWithTheBoundsTheWrongWayRoundIsRefused() {
        final IntDoubleConcurrentSkipListMap map = shuffledMap(1, 2, 3);
        assertEquals(0, map.keysToArrayDescending(6, 7).length);
        assertEquals(0, map.keyStreamDescending(-5, 0).count());
        assertTrue(map.forEachWhileDescending(6, 7, (key, value) -> false));
        final IntDoubleConcurrentSkipListMap empty = new IntDoubleConcurrentSkipListMap();
        assertEquals(0, empty.keysToArrayDescending(Integer.MIN_VALUE, Integer.MAX_VALUE).length);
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
        final IntDoubleConcurrentSkipListMap map = shuffledMap(3, 1, 2, 5, 4);
        map.replace(1, 111);
        map.replace(5, 555);
        final double[] handed = new double[2];
        assertTrue(map.pollFirst((key, value) -> {
            handed[0] = key;
            handed[1] = value;
        }));
        assertArrayEquals(new double[] {1, 111}, handed);
        assertTrue(map.pollLast((key, value) -> {
            handed[0] = key;
            handed[1] = value;
        }));
        assertArrayEquals(new double[] {5, 555}, handed);
        assertArrayEquals(new int[] {2, 3, 4}, map.keysToArray());
        assertEquals(3, map.size());
        assertFalse(map.containsKey(1));
        assertFalse(map.containsKey(5));
    }

    @Test
    void theKeyStreamsOfAMapReportOrderedDistinctNonNullConcurrentAndNeitherSizedNorSorted() {
        final IntDoubleConcurrentSkipListMap map = shuffledMap(1, 2, 3);
        assertStreamCharacteristics(map.keyStream().spliterator());
        assertStreamCharacteristics(map.keyStream(1, 3).spliterator());
        assertStreamCharacteristics(map.keyStreamDescending(1, 3).spliterator());
    }

    @Test
    void theValueStreamOfAMapIsOrderedAndNotDistinctBecauseValuesRepeat() {
        final IntDoubleConcurrentSkipListMap map = shuffledMap(1, 2, 3);
        final int characteristics = map.valueStream().spliterator().characteristics();
        final int required = Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.CONCURRENT;
        assertEquals(required, characteristics & required, "a characteristic is missing");
        assertEquals(0, characteristics & (Spliterator.DISTINCT | Spliterator.SIZED | Spliterator.SORTED),
                "the stream claims distinct values, a size or a sort order");
    }

    @Test
    void theKeyStreamOfAMapIsDistinct() {
        final IntDoubleConcurrentSkipListMap map = shuffledMap(1, 2, 3);
        assertEquals(Spliterator.DISTINCT, map.keyStream().spliterator().characteristics() & Spliterator.DISTINCT);
    }

    private static void assertStreamCharacteristics(Spliterator<?> spliterator) {
        final int required = Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.CONCURRENT;
        assertEquals(required, spliterator.characteristics() & required, "a characteristic is missing");
        assertEquals(0, spliterator.characteristics() & (Spliterator.SIZED | Spliterator.SORTED),
                "the stream claims a size or a sort order");
    }
}
