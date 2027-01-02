// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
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
import java.util.function.BiConsumer;
import java.util.function.IntFunction;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.Test;

/**
 * The contract of the sorted map to objects that the differential test does not pin by comparison: the order of every
 * traversal, the results on an empty map, the constructors, the refusal of a range with its bounds the wrong way
 * round, null as a value or a function, the comparison of values by {@code equals}, a function that returns null, and
 * the outcome of several threads updating one map. The concurrent tests are the ones a lost update or a deletion that
 * races a replacement would fail: the final counts of {@code merge}, {@code compute}, {@code computeIfPresent} and
 * {@code replace} on shared keys must be exact, and a removal and a replacement of one value never both succeed.
 */
class IntObjectConcurrentSkipListMapContractTest {

    private static final int ABSENT_KEY = -777;

    private static final int THREADS = 4;

    private static final int SHARED_KEYS = 8;

    private static final int INCREMENTS_PER_THREAD = 20_000;

    private static final int KEYS = 4_000;

    private static final String SHARED_TOTAL = String.valueOf(THREADS * INCREMENTS_PER_THREAD / SHARED_KEYS);

    private static final long TIMEOUT_SECONDS = 120L;

    private static IntObjectConcurrentSkipListMap<String> shuffledMap(int... keys) {
        final List<Integer> boxed = new ArrayList<>();
        for (final int key : keys) {
            boxed.add(key);
        }
        Collections.shuffle(boxed, new Random(17L));
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        for (final int key : boxed) {
            map.put(key, String.valueOf(key * 10));
        }
        return map;
    }

    @Test
    void everyTraversalIsAscendingByKey() {
        final int[] sorted = {Integer.MIN_VALUE, -5, -1, 0, 3, 4, 100, Integer.MAX_VALUE};
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(sorted);
        assertArrayEquals(sorted, map.keysToArray());
        final List<Integer> keysSeen = new ArrayList<>();
        final List<String> valuesSeen = new ArrayList<>();
        map.forEach((key, value) -> {
            keysSeen.add(key);
            valuesSeen.add(value);
        });
        final List<Integer> expectedKeys = new ArrayList<>();
        final List<String> expectedValues = new ArrayList<>();
        for (final int key : sorted) {
            expectedKeys.add(key);
            expectedValues.add(String.valueOf(key * 10));
        }
        assertEquals(expectedKeys, keysSeen);
        assertEquals(expectedValues, valuesSeen);
        final Iterator<String> values = map.valueIterator();
        for (final String value : expectedValues) {
            assertEquals(value, values.next());
        }
        assertFalse(values.hasNext());
        assertArrayEquals(sorted, map.keyStream().toArray());
        assertArrayEquals(sorted, map.keyStream().parallel().toArray());
        assertEquals(expectedValues, map.valueStream().toList());
        assertEquals(expectedValues, map.stream((key, value) -> value).toList());
        assertArrayEquals(expectedValues.toArray(new String[0]), map.valuesToArray(new String[0]));
        assertThrows(UnsupportedOperationException.class, () -> map.keyIterator().remove());
    }

    @Test
    void anEmptyMapHasNoEndNoNeighbourAndNothingToPoll() {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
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
        assertNull(map.get(1));
        assertEquals("none", map.getOrDefault(1, "none"));
        assertNull(map.remove(1));
        assertFalse(map.remove(1, "one"));
        assertNull(map.replace(1, "one"));
        assertFalse(map.replace(1, "one", "two"));
        assertNull(map.computeIfPresent(1, (key, value) -> value + "!"));
        assertFalse(map.containsValue("one"));
        assertEquals(0, map.keysToArray().length);
        assertEquals(0, map.valuesToArray(new String[0]).length);
        assertTrue(map.isEmpty());
    }

    /**
     * Runs an update whose function, on its first call, writes an equal but distinct object to the key, as another
     * thread could. The function must be called again with that object, or the write between would be lost.
     */
    private static void assertSeesTheEqualObjectWrittenMeanwhile(
            BiConsumer<IntObjectConcurrentSkipListMap<List<String>>, UnaryOperator<List<String>>> update) {
        final List<String> first = new ArrayList<>(List.of("same"));
        final List<String> second = new ArrayList<>(List.of("same"));
        final IntObjectConcurrentSkipListMap<List<String>> map = new IntObjectConcurrentSkipListMap<>();
        map.put(1, first);
        final List<List<String>> seen = new ArrayList<>();
        update.accept(map, old -> {
            seen.add(old);
            if (seen.size() == 1) {
                map.put(1, second);
            }
            return List.of("result");
        });
        assertEquals(2, seen.size());
        assertSame(first, seen.get(0));
        assertSame(second, seen.get(1));
        assertEquals(List.of("result"), map.get(1));
    }

    @Test
    void aComputationIsNotWrittenOverAnEqualObjectThatWasWrittenMeanwhile() {
        assertSeesTheEqualObjectWrittenMeanwhile((map, change) -> map.compute(1, (key, old) -> change.apply(old)));
        assertSeesTheEqualObjectWrittenMeanwhile(
                (map, change) -> map.computeIfPresent(1, (key, old) -> change.apply(old)));
        assertSeesTheEqualObjectWrittenMeanwhile(
                (map, change) -> map.merge(1, List.of("given"), (old, given) -> change.apply(old)));
    }

    @Test
    void theConstructorsEnterTheirMappings() {
        final IntObjectConcurrentSkipListMap<String> fromArrays =
                new IntObjectConcurrentSkipListMap<>(new int[] {3, 1, 3}, new String[] {"30", "10", "31"});
        assertEquals("{1=10, 3=31}", fromArrays.toString());
        final IntObjectConcurrentSkipListMap<String> copy = new IntObjectConcurrentSkipListMap<>(fromArrays);
        assertEquals(fromArrays, copy);
        final Map<Integer, String> boxed = new HashMap<>();
        boxed.put(Integer.valueOf(2), "20");
        assertEquals("{2=20}", new IntObjectConcurrentSkipListMap<>(boxed).toString());
        final Map<Integer, String> withNullValue = new HashMap<>();
        withNullValue.put(Integer.valueOf(5), null);
        assertThrows(NullPointerException.class, () -> new IntObjectConcurrentSkipListMap<>(withNullValue));
        boxed.put(null, "1");
        assertThrows(NullPointerException.class, () -> new IntObjectConcurrentSkipListMap<>(boxed));
        assertThrows(IllegalArgumentException.class,
                () -> new IntObjectConcurrentSkipListMap<>(new int[] {1}, new String[0]));
        assertThrows(NullPointerException.class,
                () -> new IntObjectConcurrentSkipListMap<>(new int[] {1}, new String[1]));
        assertThrows(NullPointerException.class,
                () -> new IntObjectConcurrentSkipListMap<>((int[]) null, new String[0]));
    }

    @Test
    void aRangeWithItsBoundsTheWrongWayRoundIsRefusedAndNamesThem() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2, 3, 4, 5);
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
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2, 3, 4, 5);
        assertArrayEquals(new int[] {3}, map.keysToArray(3, 3));
        assertArrayEquals(new int[] {3}, map.keyStream(3, 3).toArray());
        assertArrayEquals(new int[] {2, 3, 4, 5}, map.keysToArray(2, 5));
        assertEquals(0, map.keysToArray(6, 6).length);
        assertFalse(map.removeRange(6, 7));
        assertTrue(map.removeRange(3, 3));
        assertTrue(map.removeRange(2, 5));
        assertEquals("{1=10}", map.toString());
    }

    @Test
    void aRangeThatEndsAtTheGreatestIntIncludesItAndOneThatStartsAtTheLeastIntIncludesIt() {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        map.put(Integer.MIN_VALUE, "1");
        map.put(0, "2");
        map.put(Integer.MAX_VALUE, "3");
        assertArrayEquals(new int[] {0, Integer.MAX_VALUE}, map.keysToArray(0, Integer.MAX_VALUE));
        assertArrayEquals(new int[] {Integer.MAX_VALUE}, map.keyStream(Integer.MAX_VALUE, Integer.MAX_VALUE).toArray());
        assertArrayEquals(new int[] {Integer.MIN_VALUE, 0}, map.keysToArray(Integer.MIN_VALUE, 0));
        assertEquals(3, map.keysToArray(Integer.MIN_VALUE, Integer.MAX_VALUE).length);
        assertTrue(map.removeRange(Integer.MAX_VALUE, Integer.MAX_VALUE));
        assertTrue(map.removeRange(Integer.MIN_VALUE, Integer.MIN_VALUE));
        assertEquals("{0=2}", map.toString());
    }

    @Test
    void aValueIsReadWithItsKeyAfterAReplacementAndNeverAfterARemoval() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2);
        assertEquals("10", map.replace(1, "99"));
        assertEquals("99", map.get(1));
        assertEquals("99", map.remove(1));
        assertNull(map.replace(1, "5"));
        assertNull(map.get(1));
        assertEquals("none", map.getOrDefault(1, "none"));
        assertEquals("20", map.putIfAbsent(2, "7"));
        assertEquals("20", map.get(2));
        assertEquals("20", map.compute(2, (key, value) -> value));
        assertNull(map.compute(2, (key, value) -> null));
        assertTrue(map.isEmpty());
    }

    @Test
    void mergeOfTextsOnSharedKeysLosesNoUpdate() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        runConcurrently(THREADS, thread -> {
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                map.merge(count % SHARED_KEYS, "1", (old, added) -> plus(old, added));
            }
            return null;
        });
        assertEveryKeyHolds(map, SHARED_TOTAL);
    }

    @Test
    void computeOnSharedKeysLosesNoUpdate() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        runConcurrently(THREADS, thread -> {
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                map.compute(count % SHARED_KEYS, (key, old) -> old == null ? "1" : plus(old, "1"));
            }
            return null;
        });
        assertEveryKeyHolds(map, SHARED_TOTAL);
    }

    @Test
    void computeIfPresentOnSharedKeysLosesNoUpdate() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        for (int key = 0; key < SHARED_KEYS; key++) {
            map.put(key, "0");
        }
        runConcurrently(THREADS, thread -> {
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                map.computeIfPresent(count % SHARED_KEYS, (key, old) -> plus(old, "1"));
            }
            return null;
        });
        assertEveryKeyHolds(map, SHARED_TOTAL);
    }

    @Test
    void replaceWithTheExpectedValueOnSharedKeysLosesNoUpdate() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        for (int key = 0; key < SHARED_KEYS; key++) {
            map.put(key, "0");
        }
        runConcurrently(THREADS, thread -> {
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                final int key = count % SHARED_KEYS;
                boolean replaced = false;
                while (!replaced) {
                    final String current = map.get(key);
                    replaced = map.replace(key, current, plus(current, "1"));
                }
            }
            return null;
        });
        assertEveryKeyHolds(map, SHARED_TOTAL);
    }

    private static String plus(String first, String second) {
        return String.valueOf(Integer.parseInt(first) + Integer.parseInt(second));
    }

    @Test
    void aRemovalAndReplacementsOfOneKeyNeverBothSucceedOnTheSameValue() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final AtomicInteger rounds = new AtomicInteger();
        final List<List<String>> returned = runConcurrently(THREADS, thread -> {
            final List<String> removedValues = new ArrayList<>();
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                if (thread == 0) {
                    final String removed = map.remove(1);
                    if (removed != null) {
                        removedValues.add(removed);
                    }
                } else {
                    map.put(1, String.valueOf(thread * INCREMENTS_PER_THREAD + count));
                    rounds.incrementAndGet();
                }
            }
            return removedValues;
        });
        assertEveryRemovedValueWasPutOnceAndRemovedOnce(returned.get(0));
        assertTrue(rounds.get() > 0);
    }

    @Test
    void aRemovalWithTheExpectedValueAndReplacementsOfOneKeyNeverBothSucceedOnTheSameValue() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final List<List<String>> returned = runConcurrently(THREADS, thread -> {
            final List<String> removedValues = new ArrayList<>();
            for (int count = 0; count < INCREMENTS_PER_THREAD; count++) {
                if (thread == 0) {
                    final String seen = map.get(1);
                    if (seen != null && map.remove(1, String.valueOf(Integer.parseInt(seen)))) {
                        removedValues.add(seen);
                    }
                } else {
                    map.put(1, String.valueOf(thread * INCREMENTS_PER_THREAD + count));
                }
            }
            return removedValues;
        });
        assertEveryRemovedValueWasPutOnceAndRemovedOnce(returned.get(0));
    }

    private static void assertEveryRemovedValueWasPutOnceAndRemovedOnce(List<String> removedValues) {
        final Set<String> removed = new HashSet<>(removedValues);
        assertEquals(removedValues.size(), removed.size(), "a value was removed twice");
        for (final String value : removed) {
            final int number = Integer.parseInt(value);
            assertTrue(number >= INCREMENTS_PER_THREAD && number < THREADS * INCREMENTS_PER_THREAD,
                    "a removed value that no thread put: " + value);
        }
    }

    @Test
    void threadsInsertingDisjointKeysLeaveAnAscendingMapOfTheRightSize() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        runConcurrently(THREADS, thread -> {
            for (int key = thread; key < KEYS; key += THREADS) {
                map.put(key, String.valueOf(key * 2));
            }
            return null;
        });
        assertEquals(KEYS, map.size());
        final int[] keys = map.keysToArray();
        for (int index = 0; index < KEYS; index++) {
            assertEquals(index, keys[index]);
            assertEquals(String.valueOf(index * 2), map.get(index));
        }
    }

    @Test
    void threadsPollingTheFirstMappingGetEachMappingExactlyOnce() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        for (int key = 0; key < KEYS; key++) {
            map.put(key, String.valueOf(key * 3));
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

    private static void record(List<Integer> keys, int key, String value) {
        assertEquals(String.valueOf(key * 3), value, "a polled key came with another mapping's value");
        keys.add(key);
    }

    @Test
    void threadsMixingEveryUpdateLeaveAConsistentAscendingMap() throws Exception {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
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
        assertEquals(keys.length, map.valuesToArray(new String[0]).length);
        for (final int key : keys) {
            assertTrue(map.containsKey(key));
            assertTrue(map.get(key) != null);
        }
    }

    private static void mixedUpdate(IntObjectConcurrentSkipListMap<String> map, int operation, int key) {
        switch (operation) {
            case 0 -> map.put(key, String.valueOf(key));
            case 1 -> map.remove(key);
            case 2 -> map.compute(key, (k, value) -> value == null ? String.valueOf(k) : null);
            case 3 -> map.merge(key, "1", (old, added) -> old.length() > 3 ? null : old + added);
            case 4 -> map.pollFirst((k, value) -> { });
            case 5 -> map.putIfAbsent(key, String.valueOf(key));
            case 6 -> map.replace(key, String.valueOf(key + 1));
            default -> map.computeIfAbsent(key, k -> String.valueOf(k));
        }
    }

    private static void assertEveryKeyHolds(IntObjectConcurrentSkipListMap<String> map, String expected) {
        assertEquals(SHARED_KEYS, map.size());
        for (int key = 0; key < SHARED_KEYS; key++) {
            assertEquals(expected, map.get(key), "key " + key);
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
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2, 3, 4, 5, 6, 7, 8, 9);
        final int[] expected = {7, 6, 5, 4, 3};
        assertArrayEquals(expected, map.keysToArrayDescending(3, 7));
        assertArrayEquals(expected, map.keyStreamDescending(3, 7).toArray());
        final List<Integer> seen = new ArrayList<>();
        map.forEachDescending(3, 7, (key, value) -> {
            assertEquals(String.valueOf(key * 10), value);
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
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        map.put(Integer.MIN_VALUE, "1");
        map.put(0, "2");
        map.put(Integer.MAX_VALUE, "3");
        assertArrayEquals(new int[] {Integer.MAX_VALUE, 0}, map.keysToArrayDescending(0, Integer.MAX_VALUE));
        assertArrayEquals(new int[] {0, Integer.MIN_VALUE}, map.keysToArrayDescending(Integer.MIN_VALUE, 0));
        assertArrayEquals(new int[] {Integer.MIN_VALUE},
                map.keyStreamDescending(Integer.MIN_VALUE, Integer.MIN_VALUE).toArray());
        assertArrayEquals(new int[] {Integer.MAX_VALUE, 0, Integer.MIN_VALUE},
                map.keysToArrayDescending(Integer.MIN_VALUE, Integer.MAX_VALUE));
        final List<String> seen = new ArrayList<>();
        map.forEachDescending(Integer.MAX_VALUE, Integer.MAX_VALUE, (key, value) -> seen.add(value));
        assertEquals(List.of("3"), seen);
    }

    @Test
    void aDescendingRangeWithNoKeyIsEmptyAndOneWithTheBoundsTheWrongWayRoundIsRefused() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2, 3);
        assertEquals(0, map.keysToArrayDescending(6, 7).length);
        assertEquals(0, map.keyStreamDescending(-5, 0).count());
        assertTrue(map.forEachWhileDescending(6, 7, (key, value) -> false));
        final IntObjectConcurrentSkipListMap<String> empty = new IntObjectConcurrentSkipListMap<>();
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
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(3, 1, 2, 5, 4);
        map.replace(1, "111");
        map.replace(5, "555");
        final List<Object> handed = new ArrayList<>();
        assertTrue(map.pollFirst((key, value) -> {
            handed.add(key);
            handed.add(value);
        }));
        assertEquals(List.of(Integer.valueOf(1), "111"), handed);
        handed.clear();
        assertTrue(map.pollLast((key, value) -> {
            handed.add(key);
            handed.add(value);
        }));
        assertEquals(List.of(Integer.valueOf(5), "555"), handed);
        assertArrayEquals(new int[] {2, 3, 4}, map.keysToArray());
        assertEquals(3, map.size());
        assertFalse(map.containsKey(1));
        assertFalse(map.containsKey(5));
    }

    @Test
    void theKeyStreamsOfAMapReportOrderedDistinctNonNullConcurrentAndNeitherSizedNorSorted() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2, 3);
        assertStreamCharacteristics(map.keyStream().spliterator());
        assertStreamCharacteristics(map.keyStream(1, 3).spliterator());
        assertStreamCharacteristics(map.keyStreamDescending(1, 3).spliterator());
    }

    @Test
    void theValueStreamOfAMapIsOrderedAndNotDistinctBecauseValuesRepeat() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2, 3);
        final int characteristics = map.valueStream().spliterator().characteristics();
        final int required = Spliterator.ORDERED | Spliterator.NONNULL | Spliterator.CONCURRENT;
        assertEquals(required, characteristics & required, "a characteristic is missing");
        assertEquals(0, characteristics & (Spliterator.DISTINCT | Spliterator.SIZED | Spliterator.SORTED),
                "the stream claims distinct values, a size or a sort order");
    }

    @Test
    void theKeyStreamOfAMapIsDistinct() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2, 3);
        assertEquals(Spliterator.DISTINCT, map.keyStream().spliterator().characteristics() & Spliterator.DISTINCT);
    }

    private static void assertStreamCharacteristics(Spliterator<?> spliterator) {
        final int required = Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.CONCURRENT;
        assertEquals(required, spliterator.characteristics() & required, "a characteristic is missing");
        assertEquals(0, spliterator.characteristics() & (Spliterator.SIZED | Spliterator.SORTED),
                "the stream claims a size or a sort order");
    }

    @Test
    void aNullValueIsRefusedAndChangesNothing() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2);
        assertThrows(NullPointerException.class, () -> map.put(3, null));
        assertThrows(NullPointerException.class, () -> map.putIfAbsent(3, null));
        assertThrows(NullPointerException.class, () -> map.replace(1, null));
        assertThrows(NullPointerException.class, () -> map.replace(1, "10", null));
        assertThrows(NullPointerException.class, () -> map.replace(1, null, "11"));
        assertThrows(NullPointerException.class, () -> map.remove(1, null));
        assertThrows(NullPointerException.class, () -> map.merge(1, null, (old, added) -> added));
        assertThrows(NullPointerException.class, () -> map.merge(3, null, (old, added) -> added));
        assertThrows(NullPointerException.class, () -> map.putAll(new int[] {4}, new String[1]));
        assertEquals("{1=10, 2=20}", map.toString());
        assertEquals(2, map.size());
    }

    @Test
    void aNullFunctionIsRefusedAndChangesNothing() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2);
        assertThrows(NullPointerException.class, () -> map.computeIfAbsent(3, null));
        assertThrows(NullPointerException.class, () -> map.computeIfAbsent(1, null));
        assertThrows(NullPointerException.class, () -> map.computeIfPresent(1, null));
        assertThrows(NullPointerException.class, () -> map.compute(1, null));
        assertThrows(NullPointerException.class, () -> map.merge(1, "x", null));
        assertEquals("{1=10, 2=20}", map.toString());
    }

    @Test
    void aConditionalRemoveOrReplaceComparesTheValuesByEquals() {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final String stored = String.valueOf(10);
        final String equal = String.valueOf(10);
        assertNotSame(stored, equal);
        map.put(1, stored);
        assertFalse(map.remove(1, String.valueOf(11)));
        assertFalse(map.replace(1, String.valueOf(11), "x"));
        assertTrue(map.containsValue(equal));
        assertFalse(map.containsValue(String.valueOf(11)));
        assertTrue(map.replace(1, equal, "12"));
        assertEquals("12", map.get(1));
        assertTrue(map.remove(1, String.valueOf(12)));
        assertTrue(map.isEmpty());
    }

    @Test
    void removeHandsBackTheValueItRemovedAndNullTheSecondTime() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2, 3);
        assertEquals("20", map.remove(2));
        assertNull(map.remove(2));
        assertEquals(2, map.size());
        assertEquals("{1=10, 3=30}", map.toString());
    }

    @Test
    void computeIfAbsentWithANullResultEntersNothingAndCallsItsFunctionAtMostOnce() {
        final IntObjectConcurrentSkipListMap<String> map = new IntObjectConcurrentSkipListMap<>();
        final AtomicInteger calls = new AtomicInteger();
        assertNull(map.computeIfAbsent(5, key -> {
            calls.incrementAndGet();
            return null;
        }));
        assertFalse(map.containsKey(5));
        assertEquals(0, map.size());
        assertEquals(1, calls.get());
        assertEquals("5", map.computeIfAbsent(5, key -> {
            calls.incrementAndGet();
            return String.valueOf(key);
        }));
        assertEquals(2, calls.get());
        assertEquals("5", map.computeIfAbsent(5, key -> {
            calls.incrementAndGet();
            return "other";
        }));
        assertEquals(2, calls.get());
        assertEquals(1, map.size());
    }

    @Test
    void aFunctionThatReturnsNullRemovesTheMappingInComputeComputeIfPresentAndMerge() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2, 3);
        assertNull(map.compute(1, (key, value) -> null));
        assertFalse(map.containsKey(1));
        assertNull(map.computeIfPresent(2, (key, value) -> null));
        assertFalse(map.containsKey(2));
        assertNull(map.merge(3, "x", (old, added) -> null));
        assertFalse(map.containsKey(3));
        assertNull(map.compute(9, (key, value) -> null));
        assertFalse(map.containsKey(9));
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals("new", map.merge(4, "new", (old, added) -> "never"));
        assertEquals("new!", map.merge(4, "!", (old, added) -> old + added));
        assertEquals("new!", map.computeIfPresent(4, (key, value) -> value));
        assertEquals(1, map.size());
    }

    @Test
    void twoMapsWithEqualButNotIdenticalValuesAreEqualAndShareAHashCode() {
        final IntObjectConcurrentSkipListMap<String> first = new IntObjectConcurrentSkipListMap<>();
        final IntObjectConcurrentSkipListMap<String> second = new IntObjectConcurrentSkipListMap<>();
        first.put(1, String.valueOf(10));
        second.put(1, String.valueOf(10));
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        second.put(1, String.valueOf(11));
        assertNotEquals(first, second);
    }

    @Test
    void valuesToArrayEndsWithANullInALongerArrayAndFillsAShorterOneByAGrownCopy() {
        final IntObjectConcurrentSkipListMap<String> map = shuffledMap(1, 2);
        final String[] longer = {"a", "b", "c", "d"};
        assertSame(longer, map.valuesToArray(longer));
        assertArrayEquals(new String[] {"10", "20", null, "d"}, longer);
        final String[] shorter = new String[1];
        assertArrayEquals(new String[] {"10", "20"}, map.valuesToArray(shorter));
    }
}
