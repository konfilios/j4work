package org.j4work.collections.chm.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.j4work.collections.chm.PlatformThreads;
import org.junit.jupiter.api.Test;

/**
 * The contract of the {@code int}-valued maps ({@link IntIntConcurrentHashMap} and
 * {@link LongIntConcurrentHashMap}) as callers rely on it: a function of the compute family runs exactly once per
 * call and not at all when the call says it must not (a {@code computeIfPresent} on an absent key, a
 * {@code computeIfAbsent} on a present one, a {@code merge} on an absent one), in every state a bucket can be in
 * (unallocated table, empty bucket, a chain); {@code addAndGet} and {@code getAndAdd} are exact under contention;
 * {@code forEachWhile} stops where its predicate says; {@code removeIf} reports whether it changed anything. Each test
 * runs for an {@code int} and for a {@code long} key.
 */
class IntValueConcurrentHashMapContractTest {

    /**
     * Keys that meet each state of the default table of 16 buckets in turn: the first an unallocated table, the second
     * an empty bucket, 17 and 33 a chain (they share bucket 1 with the first).
     */
    private static final int[] KEYS = {1, 2, 17, 33};
    private static final int THREADS = 8;
    private static final int INCREMENTS = 10_000;
    private static final int SHARED_KEYS = 16;
    private static final long JOIN_MILLIS = 120_000L;
    private static final int ONE = 1;
    private static final int TWO = 2;
    private static final int NONE = -1;

    private static boolean same(int first, int second) {
        return Integer.valueOf(first).equals(Integer.valueOf(second));
    }

    @Test
    void computeIfAbsentRunsItsFunctionOnceForAnAbsentKeyAndNotForAPresentOneForintKeys() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap();
        final int[] calls = {0};
        for (final int raw : KEYS) {
            final int key = raw;
            calls[0] = 0;
            assertTrue(same(ONE, map.computeIfAbsent(key, k -> {
                calls[0]++;
                return ONE;
            })));
            assertEquals(1, calls[0]);
            calls[0] = 0;
            assertTrue(same(ONE, map.computeIfAbsent(key, k -> {
                calls[0]++;
                return TWO;
            })));
            assertEquals(0, calls[0], "a present key is answered without calling the function");
        }
    }

    @Test
    void mergeRunsItsFunctionOnlyWhenTheKeyIsPresentForintKeys() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap();
        final int[] calls = {0};
        for (final int raw : KEYS) {
            final int key = raw;
            calls[0] = 0;
            assertTrue(same(ONE, map.merge(key, ONE, (old, added) -> {
                calls[0]++;
                return old + added;
            })));
            assertEquals(0, calls[0], "an absent key takes the value without calling the function");
            assertTrue(same(TWO, map.merge(key, ONE, (old, added) -> {
                calls[0]++;
                return old + added;
            })));
            assertEquals(1, calls[0]);
        }
    }

    @Test
    void updateValueAndTheSentinelComputesRunTheirFunctionOnceForintKeys() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap();
        final int[] calls = {0};
        final int[] seen = {NONE};
        for (final int raw : KEYS) {
            final int key = raw;
            calls[0] = 0;
            assertTrue(same(TWO, map.updateValue(key, ONE, (k, old) -> {
                calls[0]++;
                seen[0] = old;
                return old + ONE;
            })));
            assertEquals(1, calls[0]);
            assertTrue(same(ONE, seen[0]), "an absent key shows the initial value");
            calls[0] = 0;
            assertTrue(same(3, map.updateValue(key, ONE, (k, old) -> {
                calls[0]++;
                seen[0] = old;
                return old + ONE;
            })));
            assertEquals(1, calls[0]);
            assertTrue(same(TWO, seen[0]), "a present key shows its value");
        }
        map.clear();
        for (final int raw : KEYS) {
            final int key = raw;
            calls[0] = 0;
            assertTrue(same(TWO, map.compute(key, NONE, (k, old) -> {
                calls[0]++;
                seen[0] = old;
                return TWO;
            })));
            assertEquals(1, calls[0]);
            assertTrue(same(NONE, seen[0]), "an absent key shows the sentinel");
            calls[0] = 0;
            assertTrue(same(NONE, map.compute(key, NONE, (k, old) -> {
                calls[0]++;
                seen[0] = old;
                return NONE;
            })), "returning the sentinel removes the mapping");
            assertEquals(1, calls[0]);
            assertTrue(same(TWO, seen[0]), "a present key shows its value");
            assertFalse(map.containsKey(key));
        }
        assertEquals(0, map.size());
    }

    @Test
    void computeIfPresentIsNotCalledForAnAbsentKeyAndOnceForAPresentOneForintKeys() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap();
        final int[] calls = {0};
        for (final int raw : KEYS) {
            final int key = raw;
            // the table is unallocated at first, then holds other keys: every state of the bucket of an absent key
            assertTrue(same(NONE, map.computeIfPresent(key, NONE, (k, old) -> {
                calls[0]++;
                return ONE;
            })));
            assertEquals(0, calls[0], "the function ran for an absent key " + key);
            assertFalse(map.containsKey(key));
            map.put(key, ONE);
        }
        for (final int raw : KEYS) {
            final int key = raw;
            calls[0] = 0;
            assertTrue(same(TWO, map.computeIfPresent(key, NONE, (k, old) -> {
                calls[0]++;
                return TWO;
            })));
            assertEquals(1, calls[0]);
            assertTrue(same(NONE, map.computeIfPresent(key, NONE, (k, old) -> NONE)),
                    "returning the sentinel removes the mapping");
            assertFalse(map.containsKey(key));
        }
    }

    @Test
    void theOptionalComputeRunsItsFunctionOnceAndSeesAbsenceAsEmptyForintKeys() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap();
        final int[] calls = {0};
        final List<OptionalInt> seen = new ArrayList<>();
        for (final int raw : KEYS) {
            final int key = raw;
            calls[0] = 0;
            seen.clear();
            assertEquals(OptionalInt.of(ONE), map.computeOptional(key, (k, old) -> {
                calls[0]++;
                seen.add(old);
                return OptionalInt.of(ONE);
            }));
            assertEquals(1, calls[0]);
            assertEquals(List.of(OptionalInt.empty()), seen);
            calls[0] = 0;
            seen.clear();
            assertEquals(OptionalInt.empty(), map.computeOptional(key, (k, old) -> {
                calls[0]++;
                seen.add(old);
                return OptionalInt.empty();
            }));
            assertEquals(1, calls[0]);
            assertEquals(List.of(OptionalInt.of(ONE)), seen);
            assertFalse(map.containsKey(key));
            assertEquals(OptionalInt.empty(), map.find(key));
        }
        map.put(1, TWO);
        assertEquals(OptionalInt.of(TWO), map.find(1));
    }

    @Test
    void addAndGetAndGetAndAddFromEightThreadsOnSixteenKeysSumExactlyForintKeys() throws InterruptedException {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap();
        final CountDownLatch start = new CountDownLatch(1);
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final List<Thread> threads = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            final boolean returnsNew = thread % 2 == 0;
            threads.add(PlatformThreads.start(() -> {
                try {
                    start.await();
                    for (int increment = 0; increment < INCREMENTS; increment++) {
                        final int key = increment % SHARED_KEYS;
                        if (returnsNew) {
                            map.addAndGet(key, ONE);
                        } else {
                            map.getAndAdd(key, ONE);
                        }
                    }
                } catch (InterruptedException | RuntimeException interruptedOrFailed) {
                    failure.set(interruptedOrFailed);
                }
            }));
        }
        start.countDown();
        for (final Thread thread : threads) {
            thread.join(JOIN_MILLIS);
            assertFalse(thread.isAlive(), "a thread did not finish");
        }
        assertNull(failure.get());
        assertEquals(SHARED_KEYS, map.size());
        final int expectedSum = (int) (THREADS * INCREMENTS / SHARED_KEYS);
        for (int key = 0; key < SHARED_KEYS; key++) {
            assertTrue(same(expectedSum, map.getOrDefault(key, NONE)), "the sum of key " + key + " is not exact");
        }
    }

    @Test
    void forEachWhileStopsWhereThePredicateSaysAndRemoveIfReportsChangeForintKeys() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap();
        assertTrue(map.forEachWhile((key, value) -> false), "an empty map runs to the end");
        assertFalse(map.removeIf((key, value) -> true), "nothing was there to remove");
        for (int key = 0; key < 20; key++) {
            map.put(key, ONE);
        }
        for (final int limit : new int[] {1, 7, 20}) {
            final int[] seen = {0};
            final boolean ranToTheEnd = map.forEachWhile((key, value) -> ++seen[0] < limit);
            assertEquals(limit, seen[0], "the predicate was called after it said stop");
            assertFalse(ranToTheEnd);
        }
        final int[] all = {0};
        assertTrue(map.forEachWhile((key, value) -> {
            all[0]++;
            return true;
        }));
        assertEquals(20, all[0]);
        assertTrue(map.removeIf((key, value) -> key >= 10));
        assertEquals(10, map.size());
        assertFalse(map.removeIf((key, value) -> key >= 10));
        assertTrue(map.removeIf((key, value) -> true));
        assertEquals(0, map.size());
    }

    @Test
    void computeIfAbsentRunsItsFunctionOnceForAnAbsentKeyAndNotForAPresentOneForlongKeys() {
        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap();
        final int[] calls = {0};
        for (final int raw : KEYS) {
            final long key = raw;
            calls[0] = 0;
            assertTrue(same(ONE, map.computeIfAbsent(key, k -> {
                calls[0]++;
                return ONE;
            })));
            assertEquals(1, calls[0]);
            calls[0] = 0;
            assertTrue(same(ONE, map.computeIfAbsent(key, k -> {
                calls[0]++;
                return TWO;
            })));
            assertEquals(0, calls[0], "a present key is answered without calling the function");
        }
    }

    @Test
    void mergeRunsItsFunctionOnlyWhenTheKeyIsPresentForlongKeys() {
        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap();
        final int[] calls = {0};
        for (final int raw : KEYS) {
            final long key = raw;
            calls[0] = 0;
            assertTrue(same(ONE, map.merge(key, ONE, (old, added) -> {
                calls[0]++;
                return old + added;
            })));
            assertEquals(0, calls[0], "an absent key takes the value without calling the function");
            assertTrue(same(TWO, map.merge(key, ONE, (old, added) -> {
                calls[0]++;
                return old + added;
            })));
            assertEquals(1, calls[0]);
        }
    }

    @Test
    void updateValueAndTheSentinelComputesRunTheirFunctionOnceForlongKeys() {
        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap();
        final int[] calls = {0};
        final int[] seen = {NONE};
        for (final int raw : KEYS) {
            final long key = raw;
            calls[0] = 0;
            assertTrue(same(TWO, map.updateValue(key, ONE, (k, old) -> {
                calls[0]++;
                seen[0] = old;
                return old + ONE;
            })));
            assertEquals(1, calls[0]);
            assertTrue(same(ONE, seen[0]), "an absent key shows the initial value");
            calls[0] = 0;
            assertTrue(same(3, map.updateValue(key, ONE, (k, old) -> {
                calls[0]++;
                seen[0] = old;
                return old + ONE;
            })));
            assertEquals(1, calls[0]);
            assertTrue(same(TWO, seen[0]), "a present key shows its value");
        }
        map.clear();
        for (final int raw : KEYS) {
            final long key = raw;
            calls[0] = 0;
            assertTrue(same(TWO, map.compute(key, NONE, (k, old) -> {
                calls[0]++;
                seen[0] = old;
                return TWO;
            })));
            assertEquals(1, calls[0]);
            assertTrue(same(NONE, seen[0]), "an absent key shows the sentinel");
            calls[0] = 0;
            assertTrue(same(NONE, map.compute(key, NONE, (k, old) -> {
                calls[0]++;
                seen[0] = old;
                return NONE;
            })), "returning the sentinel removes the mapping");
            assertEquals(1, calls[0]);
            assertTrue(same(TWO, seen[0]), "a present key shows its value");
            assertFalse(map.containsKey(key));
        }
        assertEquals(0, map.size());
    }

    @Test
    void computeIfPresentIsNotCalledForAnAbsentKeyAndOnceForAPresentOneForlongKeys() {
        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap();
        final int[] calls = {0};
        for (final int raw : KEYS) {
            final long key = raw;
            // the table is unallocated at first, then holds other keys: every state of the bucket of an absent key
            assertTrue(same(NONE, map.computeIfPresent(key, NONE, (k, old) -> {
                calls[0]++;
                return ONE;
            })));
            assertEquals(0, calls[0], "the function ran for an absent key " + key);
            assertFalse(map.containsKey(key));
            map.put(key, ONE);
        }
        for (final int raw : KEYS) {
            final long key = raw;
            calls[0] = 0;
            assertTrue(same(TWO, map.computeIfPresent(key, NONE, (k, old) -> {
                calls[0]++;
                return TWO;
            })));
            assertEquals(1, calls[0]);
            assertTrue(same(NONE, map.computeIfPresent(key, NONE, (k, old) -> NONE)),
                    "returning the sentinel removes the mapping");
            assertFalse(map.containsKey(key));
        }
    }

    @Test
    void theOptionalComputeRunsItsFunctionOnceAndSeesAbsenceAsEmptyForlongKeys() {
        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap();
        final int[] calls = {0};
        final List<OptionalInt> seen = new ArrayList<>();
        for (final int raw : KEYS) {
            final long key = raw;
            calls[0] = 0;
            seen.clear();
            assertEquals(OptionalInt.of(ONE), map.computeOptional(key, (k, old) -> {
                calls[0]++;
                seen.add(old);
                return OptionalInt.of(ONE);
            }));
            assertEquals(1, calls[0]);
            assertEquals(List.of(OptionalInt.empty()), seen);
            calls[0] = 0;
            seen.clear();
            assertEquals(OptionalInt.empty(), map.computeOptional(key, (k, old) -> {
                calls[0]++;
                seen.add(old);
                return OptionalInt.empty();
            }));
            assertEquals(1, calls[0]);
            assertEquals(List.of(OptionalInt.of(ONE)), seen);
            assertFalse(map.containsKey(key));
            assertEquals(OptionalInt.empty(), map.find(key));
        }
        map.put(1, TWO);
        assertEquals(OptionalInt.of(TWO), map.find(1));
    }

    @Test
    void addAndGetAndGetAndAddFromEightThreadsOnSixteenKeysSumExactlyForlongKeys() throws InterruptedException {
        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap();
        final CountDownLatch start = new CountDownLatch(1);
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final List<Thread> threads = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            final boolean returnsNew = thread % 2 == 0;
            threads.add(PlatformThreads.start(() -> {
                try {
                    start.await();
                    for (int increment = 0; increment < INCREMENTS; increment++) {
                        final long key = increment % SHARED_KEYS;
                        if (returnsNew) {
                            map.addAndGet(key, ONE);
                        } else {
                            map.getAndAdd(key, ONE);
                        }
                    }
                } catch (InterruptedException | RuntimeException interruptedOrFailed) {
                    failure.set(interruptedOrFailed);
                }
            }));
        }
        start.countDown();
        for (final Thread thread : threads) {
            thread.join(JOIN_MILLIS);
            assertFalse(thread.isAlive(), "a thread did not finish");
        }
        assertNull(failure.get());
        assertEquals(SHARED_KEYS, map.size());
        final int expectedSum = (int) (THREADS * INCREMENTS / SHARED_KEYS);
        for (int key = 0; key < SHARED_KEYS; key++) {
            assertTrue(same(expectedSum, map.getOrDefault(key, NONE)), "the sum of key " + key + " is not exact");
        }
    }

    @Test
    void forEachWhileStopsWhereThePredicateSaysAndRemoveIfReportsChangeForlongKeys() {
        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap();
        assertTrue(map.forEachWhile((key, value) -> false), "an empty map runs to the end");
        assertFalse(map.removeIf((key, value) -> true), "nothing was there to remove");
        for (int key = 0; key < 20; key++) {
            map.put(key, ONE);
        }
        for (final int limit : new int[] {1, 7, 20}) {
            final int[] seen = {0};
            final boolean ranToTheEnd = map.forEachWhile((key, value) -> ++seen[0] < limit);
            assertEquals(limit, seen[0], "the predicate was called after it said stop");
            assertFalse(ranToTheEnd);
        }
        final int[] all = {0};
        assertTrue(map.forEachWhile((key, value) -> {
            all[0]++;
            return true;
        }));
        assertEquals(20, all[0]);
        assertTrue(map.removeIf((key, value) -> key >= 10));
        assertEquals(10, map.size());
        assertFalse(map.removeIf((key, value) -> key >= 10));
        assertTrue(map.removeIf((key, value) -> true));
        assertEquals(0, map.size());
    }

    @Test
    void removeIfLeavesAnEntryThatThePredicateChangedForintKeys() {
        final IntIntConcurrentHashMap map = new IntIntConcurrentHashMap();
        final int key = 5;
        map.put(key, ONE);
        assertFalse(map.removeIf((entryKey, entryValue) -> {
            map.put(key, TWO);
            return true;
        }));
        assertEquals(1, map.size());
        assertTrue(same(TWO, map.getOrDefault(key, NONE)), "the entry another thread changed must stay");
    }

    @Test
    void removeIfLeavesAnEntryThatThePredicateChangedForlongKeys() {
        final LongIntConcurrentHashMap map = new LongIntConcurrentHashMap();
        final long key = 5;
        map.put(key, ONE);
        assertFalse(map.removeIf((entryKey, entryValue) -> {
            map.put(key, TWO);
            return true;
        }));
        assertEquals(1, map.size());
        assertTrue(same(TWO, map.getOrDefault(key, NONE)), "the entry another thread changed must stay");
    }
}
