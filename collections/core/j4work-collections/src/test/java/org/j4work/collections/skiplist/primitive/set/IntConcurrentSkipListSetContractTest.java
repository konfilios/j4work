// Generated; do not edit by hand.

package org.j4work.collections.skiplist.primitive.set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.Random;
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
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/**
 * The contract of the sorted set that the differential test does not pin by comparison: the order of every traversal,
 * the results on an empty set, the refusal of a range with its bounds the wrong way round, and the outcome of several
 * threads updating one set.
 */
class IntConcurrentSkipListSetContractTest {

    private static final int ABSENT = -777;

    private static final int THREADS = 4;

    private static final int KEYS = 4_000;

    private static final long TIMEOUT_SECONDS = 120L;

    private static IntConcurrentSkipListSet shuffledSet(int... elements) {
        final List<Integer> boxed = new ArrayList<>();
        for (final int element : elements) {
            boxed.add(element);
        }
        Collections.shuffle(boxed, new Random(17L));
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        for (final int element : boxed) {
            set.add(element);
        }
        return set;
    }

    @Test
    void everyTraversalIsAscending() {
        final int[] sorted = {Integer.MIN_VALUE, -5, -1, 0, 3, 4, 100, Integer.MAX_VALUE};
        final IntConcurrentSkipListSet set = shuffledSet(sorted);
        assertArrayEquals(sorted, set.toArray());
        final List<Integer> seen = new ArrayList<>();
        set.forEach(seen::add);
        assertEquals(Arrays.stream(sorted).boxed().toList(), seen);
        final List<Integer> iterated = new ArrayList<>();
        final PrimitiveIterator.OfInt iterator = set.iterator();
        while (iterator.hasNext()) {
            iterated.add(iterator.nextInt());
        }
        assertEquals(seen, iterated);
        assertArrayEquals(sorted, set.stream().toArray());
        assertArrayEquals(sorted, set.stream().parallel().toArray());
        assertEquals("[-2147483648, -5, -1, 0, 3, 4, 100, 2147483647]", set.toString());
    }

    @Test
    void anEmptySetHasNoEndNoNeighbourAndNothingToPoll() {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertEquals(OptionalInt.empty(), set.findFirst());
        assertEquals(OptionalInt.empty(), set.findLast());
        assertEquals(OptionalInt.empty(), set.findFloor(0));
        assertEquals(OptionalInt.empty(), set.findCeiling(0));
        assertEquals(OptionalInt.empty(), set.findLower(0));
        assertEquals(OptionalInt.empty(), set.findHigher(0));
        assertEquals(ABSENT, set.firstOrDefault(ABSENT));
        assertEquals(ABSENT, set.lastOrDefault(ABSENT));
        assertEquals(ABSENT, set.floorOrDefault(0, ABSENT));
        assertEquals(ABSENT, set.ceilingOrDefault(0, ABSENT));
        assertEquals(ABSENT, set.lowerOrDefault(0, ABSENT));
        assertEquals(ABSENT, set.higherOrDefault(0, ABSENT));
        assertEquals(OptionalInt.empty(), set.pollFirst());
        assertEquals(OptionalInt.empty(), set.pollLast());
        assertEquals(0, set.toArray().length);
        assertEquals("[]", set.toString());
        assertFalse(set.iterator().hasNext());
    }

    @Test
    void aSetThatWasEmptiedAgainIsEmptyInEveryRespect() {
        final IntConcurrentSkipListSet set = IntConcurrentSkipListSet.of(1, 2, 3);
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(OptionalInt.empty(), set.findFirst());
        assertEquals(OptionalInt.empty(), set.findLast());
        assertEquals(OptionalInt.empty(), set.pollFirst());
        assertTrue(set.add(2));
        assertEquals(OptionalInt.of(2), set.findLast());
    }

    @Test
    void aRangeWithTheBoundsTheWrongWayRoundIsRefusedAndNamesThem() {
        final IntConcurrentSkipListSet set = IntConcurrentSkipListSet.of(1, 2, 3);
        final String message = "firstElement (5) is greater than lastElement (3)";
        assertEquals(message,
                assertThrows(IllegalArgumentException.class, () -> set.forEach(5, 3, value -> { })).getMessage());
        assertEquals(message,
                assertThrows(IllegalArgumentException.class, () -> set.forEachWhile(5, 3, value -> true))
                        .getMessage());
        assertEquals(message, assertThrows(IllegalArgumentException.class, () -> set.toArray(5, 3)).getMessage());
        assertEquals(message, assertThrows(IllegalArgumentException.class, () -> set.stream(5, 3)).getMessage());
        assertEquals(message, assertThrows(IllegalArgumentException.class, () -> set.removeRange(5, 3)).getMessage());
        assertEquals(3, set.size());
    }

    @Test
    void aRangeOfOneElementHoldsThatElementAndARangeIncludesBothBounds() {
        final IntConcurrentSkipListSet set = IntConcurrentSkipListSet.of(1, 2, 3, 4, 5);
        final List<Integer> seen = new ArrayList<>();
        set.forEach(3, 3, seen::add);
        assertEquals(List.of(Integer.valueOf(3)), seen);
        assertFalse(set.forEachWhile(3, 3, value -> false));
        assertArrayEquals(new int[] {3}, set.toArray(3, 3));
        assertEquals(1L, set.stream(3, 3).count());
        assertArrayEquals(new int[] {2, 3, 4}, set.toArray(2, 4));
        assertEquals(0, set.toArray(6, 6).length);
        assertFalse(set.removeRange(6, 7));
        assertTrue(set.removeRange(3, 3));
        assertEquals(4, set.size());
        assertTrue(set.removeRange(2, 4));
        assertArrayEquals(new int[] {1, 5}, set.toArray());
    }

    @Test
    void aRangeThatEndsAtTheGreatestIntIncludesItAndOneThatStartsAtTheLeastIntIncludesIt() {
        final IntConcurrentSkipListSet set =
                IntConcurrentSkipListSet.of(Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE);
        assertArrayEquals(new int[] {1, Integer.MAX_VALUE}, set.toArray(1, Integer.MAX_VALUE));
        assertArrayEquals(new int[] {Integer.MAX_VALUE}, set.stream(Integer.MAX_VALUE, Integer.MAX_VALUE).toArray());
        assertArrayEquals(new int[] {Integer.MIN_VALUE, -1}, set.toArray(Integer.MIN_VALUE, -1));
        assertEquals(5, set.toArray(Integer.MIN_VALUE, Integer.MAX_VALUE).length);
        assertTrue(set.removeRange(Integer.MAX_VALUE, Integer.MAX_VALUE));
        assertTrue(set.removeRange(Integer.MIN_VALUE, Integer.MIN_VALUE));
        assertArrayEquals(new int[] {-1, 0, 1}, set.toArray());
    }

    @Test
    void theIteratorRemovesTheElementItReturnedLast() {
        final IntConcurrentSkipListSet set = IntConcurrentSkipListSet.of(1, 2, 3);
        final PrimitiveIterator.OfInt iterator = set.iterator();
        assertEquals(1, iterator.nextInt());
        iterator.remove();
        assertThrows(IllegalStateException.class, iterator::remove);
        assertArrayEquals(new int[] {2, 3}, set.toArray());
    }

    @Test
    void threadsAddingAndRemovingTheirOwnKeysLeaveExactlyTheKeysNotRemoved() throws Exception {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        runConcurrently(THREADS, thread -> {
            for (int key = thread; key < KEYS; key += THREADS) {
                assertTrue(set.add(key));
            }
            for (int key = thread; key < KEYS; key += THREADS) {
                if (key % 3 == 0) {
                    assertTrue(set.remove(key));
                }
            }
            return 0;
        });
        final int[] expected = IntStream.range(0, KEYS).filter(key -> key % 3 != 0).toArray();
        assertArrayEquals(expected, set.toArray());
        assertEquals(expected.length, set.size());
    }

    @Test
    void threadsAddingTheSameKeysAddEachExactlyOnceAndRemovingThemRemoveEachExactlyOnce() throws Exception {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        final int added = sum(runConcurrently(THREADS, thread -> countTrue(set, KEYS, true)));
        assertEquals(KEYS, added);
        assertEquals(KEYS, set.size());
        final int removed = sum(runConcurrently(THREADS, thread -> countTrue(set, KEYS, false)));
        assertEquals(KEYS, removed);
        assertTrue(set.isEmpty());
        assertEquals(0, set.toArray().length);
    }

    @Test
    void eachPollResultIsSeenByOneThreadOnlyAndTogetherTheyAreEveryKey() throws Exception {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        for (int key = 0; key < KEYS; key++) {
            set.add(key);
        }
        final List<List<Integer>> results = runConcurrently(THREADS, thread -> {
            final List<Integer> polled = new ArrayList<>();
            OptionalInt result = pollFrom(set, thread);
            while (result.isPresent()) {
                polled.add(result.getAsInt());
                result = pollFrom(set, thread);
            }
            return polled;
        });
        final List<Integer> all = new ArrayList<>();
        for (final List<Integer> polled : results) {
            all.addAll(polled);
        }
        Collections.sort(all);
        assertEquals(IntStream.range(0, KEYS).boxed().toList(), all);
        assertTrue(set.isEmpty());
        for (int thread = 0; thread < THREADS; thread++) {
            assertMonotonic(results.get(thread), thread % 2 == 0);
        }
    }

    @Test
    void readersSeeAscendingElementsWhileWritersUpdate() throws Exception {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        final AtomicInteger finishedWriters = new AtomicInteger();
        final List<Boolean> verdicts = runConcurrently(THREADS, thread -> {
            if (thread == 0) {
                return readAscendingUntil(set, finishedWriters, THREADS - 1);
            }
            for (int key = thread; key < KEYS; key += THREADS) {
                set.add(key);
                set.remove(key - 1);
            }
            finishedWriters.incrementAndGet();
            return true;
        });
        assertFalse(verdicts.contains(false));
    }

    private static OptionalInt pollFrom(IntConcurrentSkipListSet set, int thread) {
        if (thread % 2 == 0) {
            return set.pollFirst();
        }
        return set.pollLast();
    }

    private static void assertMonotonic(List<Integer> polled, boolean ascending) {
        for (int index = 1; index < polled.size(); index++) {
            if (ascending) {
                assertTrue(polled.get(index - 1) < polled.get(index), "pollFirst results ascend");
            } else {
                assertTrue(polled.get(index - 1) > polled.get(index), "pollLast results descend");
            }
        }
    }

    private static boolean readAscendingUntil(IntConcurrentSkipListSet set, AtomicInteger finishedWriters,
            int writers) {
        boolean ascending = true;
        while (finishedWriters.get() < writers) {
            final int[] snapshot = set.toArray();
            for (int index = 1; index < snapshot.length; index++) {
                ascending &= snapshot[index - 1] < snapshot[index];
            }
        }
        return ascending;
    }

    private static int countTrue(IntConcurrentSkipListSet set, int keys, boolean adding) {
        int count = 0;
        for (int key = 0; key < keys; key++) {
            if ((adding && set.add(key)) || (!adding && set.remove(key))) {
                count++;
            }
        }
        return count;
    }

    private static int sum(List<Integer> counts) {
        int total = 0;
        for (final int count : counts) {
            total += count;
        }
        return total;
    }

    /**
     * Runs the body once per thread number, all started together, and returns the results in the order of the thread
     * numbers; a failure in any thread is rethrown.
     */
    private static <T> List<T> runConcurrently(int threads, IntFunction<T> body) throws Exception {
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            final CountDownLatch start = new CountDownLatch(1);
            final List<Future<T>> futures = new ArrayList<>();
            for (int thread = 0; thread < threads; thread++) {
                final int number = thread;
                final Callable<T> task = () -> {
                    start.await();
                    return body.apply(number);
                };
                futures.add(executor.submit(task));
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
    void descendingRangesRunFromTheGreatestElementOfTheRangeDownAndStopEarly() {
        final IntConcurrentSkipListSet set = IntConcurrentSkipListSet.of(9, 1, 5, 3, 7, 2, 8, 4, 6);
        final int[] expected = {7, 6, 5, 4, 3};
        assertArrayEquals(expected, set.toArrayDescending(3, 7));
        assertArrayEquals(expected, set.streamDescending(3, 7).toArray());
        final List<Integer> seen = new ArrayList<>();
        set.forEachDescending(3, 7, seen::add);
        assertEquals(Arrays.stream(new int[] {7, 6, 5, 4, 3}).boxed().toList(), seen);
        final List<Integer> prefix = new ArrayList<>();
        assertFalse(set.forEachWhileDescending(3, 7, value -> {
            prefix.add(value);
            return value > 6;
        }));
        assertEquals(Arrays.stream(new int[] {7, 6}).boxed().toList(), prefix);
        assertTrue(set.forEachWhileDescending(3, 7, value -> true));
        assertEquals(9, set.toArrayDescending(Integer.MIN_VALUE, Integer.MAX_VALUE).length);
        assertEquals(9, set.toArrayDescending(Integer.MIN_VALUE, Integer.MAX_VALUE)[0]);
    }

    @Test
    void aDescendingRangeIncludesBothBoundsAtTheExtremesOfInt() {
        final IntConcurrentSkipListSet set =
                IntConcurrentSkipListSet.of(Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE);
        assertArrayEquals(new int[] {Integer.MAX_VALUE, 1}, set.toArrayDescending(1, Integer.MAX_VALUE));
        assertArrayEquals(new int[] {-1, Integer.MIN_VALUE}, set.toArrayDescending(Integer.MIN_VALUE, -1));
        assertArrayEquals(new int[] {Integer.MIN_VALUE},
                set.streamDescending(Integer.MIN_VALUE, Integer.MIN_VALUE).toArray());
        assertArrayEquals(new int[] {Integer.MAX_VALUE, 1, 0, -1, Integer.MIN_VALUE},
                set.toArrayDescending(Integer.MIN_VALUE, Integer.MAX_VALUE));
        final List<Integer> seen = new ArrayList<>();
        set.forEachDescending(Integer.MAX_VALUE, Integer.MAX_VALUE, seen::add);
        assertEquals(List.of(Integer.MAX_VALUE), seen);
    }

    @Test
    void aDescendingRangeWithNoElementIsEmptyAndOneWithTheBoundsTheWrongWayRoundIsRefused() {
        final IntConcurrentSkipListSet set = IntConcurrentSkipListSet.of(1, 2, 3);
        assertEquals(0, set.toArrayDescending(6, 7).length);
        assertEquals(0L, set.streamDescending(-5, 0).count());
        assertTrue(set.forEachWhileDescending(6, 7, value -> false));
        assertEquals(0, new IntConcurrentSkipListSet().toArrayDescending(Integer.MIN_VALUE, Integer.MAX_VALUE).length);
        final String message = "firstElement (5) is greater than lastElement (3)";
        assertEquals(message, assertThrows(IllegalArgumentException.class,
                () -> set.forEachDescending(5, 3, value -> { })).getMessage());
        assertEquals(message, assertThrows(IllegalArgumentException.class,
                () -> set.forEachWhileDescending(5, 3, value -> true)).getMessage());
        assertEquals(message,
                assertThrows(IllegalArgumentException.class, () -> set.toArrayDescending(5, 3)).getMessage());
        assertEquals(message,
                assertThrows(IllegalArgumentException.class, () -> set.streamDescending(5, 3)).getMessage());
    }

    @Test
    void theStreamsOfASetReportOrderedDistinctNonNullConcurrentAndNeitherSizedNorSorted() {
        final IntConcurrentSkipListSet set = new IntConcurrentSkipListSet();
        set.add(1);
        set.add(2);
        set.add(3);
        assertStreamCharacteristics(set.stream().spliterator());
        assertStreamCharacteristics(set.stream(1, 3).spliterator());
        assertStreamCharacteristics(set.streamDescending(1, 3).spliterator());
    }

    private static void assertStreamCharacteristics(Spliterator.OfInt spliterator) {
        final int required = Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.CONCURRENT;
        assertEquals(required, spliterator.characteristics() & required, "a characteristic is missing");
        assertEquals(0, spliterator.characteristics() & (Spliterator.SIZED | Spliterator.SORTED),
                "the stream claims a size or a sort order");
    }
}
