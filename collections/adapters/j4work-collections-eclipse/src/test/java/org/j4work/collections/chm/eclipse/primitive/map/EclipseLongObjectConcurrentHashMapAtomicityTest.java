// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;
import org.eclipse.collections.impl.map.mutable.primitive.LongObjectHashMap;
import org.j4work.collections.chm.eclipse.StoredNullGuard;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * What the base's atomic operations give through the interface for object values: the function of
 * {@code getIfAbsentPut}, {@code getIfAbsentPutWithKey} and {@code getIfAbsentPutWith} runs once per key however many
 * threads ask, also when its result is null and for a key whose stored value is null; {@code updateValue} and
 * {@code updateValueWith} are one atomic step each, so that no update of several threads is lost, also when the value
 * starts as a null; and concurrent removals of a value, null among them, leave no entry holding it.
 */
class EclipseLongObjectConcurrentHashMapAtomicityTest {

    private static final int THREADS = 8;
    private static final int KEYS = 4;
    private static final int ROUNDS = 5000;
    private static final long WINDOW_MILLIS = 20;
    private static final int NULL_KEY = 3;
    private static final int REPETITIONS = 300;

    private static void runTogether(IntConsumer body) throws InterruptedException {
        final CountDownLatch start = new CountDownLatch(1);
        final List<Thread> threads = new ArrayList<>();
        for (int thread = 0; thread < THREADS; thread++) {
            final int number = thread;
            final Thread worker = new Thread(() -> {
                awaitStart(start);
                body.accept(number);
            });
            threads.add(worker);
            worker.start();
        }
        start.countDown();
        for (Thread worker : threads) {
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

    /**
     * Runs the function of one key: counts the run, then pauses. The pause holds open the window in which a
     * non-atomic implementation (check for absence, then put) lets every thread run the function; the atomic one runs
     * it once per key, so the pause costs one pause per key.
     */
    private static String slowValue(AtomicInteger runs, int key) {
        final int run = runs.incrementAndGet();
        pause(key);
        return "run " + run + " of key " + key;
    }

    private static String slowValueOfKey(AtomicInteger[] runs, long key) {
        final int index = Math.toIntExact(key);
        return slowValue(runs[index], index);
    }

    @Nullable
    private static String slowNull(AtomicInteger runs, int key) {
        runs.incrementAndGet();
        pause(key);
        return null;
    }

    private static void pause(int key) {
        try {
            Thread.sleep(WINDOW_MILLIS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted in the function of key " + key, interrupted);
        }
    }

    private static AtomicInteger[] counters() {
        final AtomicInteger[] runs = new AtomicInteger[KEYS];
        for (int key = 0; key < KEYS; key++) {
            runs[key] = new AtomicInteger();
        }
        return runs;
    }

    private static void assertOneRunAndOneAnswerPerKey(AtomicInteger[] runs, List<String> answers) {
        assertEquals(THREADS * KEYS, answers.size());
        for (int key = 0; key < KEYS; key++) {
            assertEquals(1, runs[key].get(), "runs of the function of key " + key);
            assertEquals(THREADS, Collections.frequency(answers, answer(key, "run 1 of key " + key)),
                    "threads that got the one answer of key " + key);
        }
    }

    private static String answer(int key, @Nullable String answered) {
        return key + ": " + answered;
    }

    @Test
    void theFunctionOfGetIfAbsentPutRunsOncePerKey() throws InterruptedException {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        final AtomicInteger[] runs = counters();
        final List<String> answers = Collections.synchronizedList(new ArrayList<>());
        runTogether(number -> {
            for (int key = 0; key < KEYS; key++) {
                final int target = key;
                answers.add(answer(key, map.getIfAbsentPut(key, () -> slowValue(runs[target], target))));
            }
        });
        assertOneRunAndOneAnswerPerKey(runs, answers);
    }

    @Test
    void theFunctionOfGetIfAbsentPutWithKeyRunsOncePerKey() throws InterruptedException {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        final AtomicInteger[] runs = counters();
        final List<String> answers = Collections.synchronizedList(new ArrayList<>());
        runTogether(number -> {
            for (int key = 0; key < KEYS; key++) {
                answers.add(answer(key, map.getIfAbsentPutWithKey(key, given -> slowValueOfKey(runs, given))));
            }
        });
        assertOneRunAndOneAnswerPerKey(runs, answers);
    }

    @Test
    void theFunctionOfGetIfAbsentPutWithRunsOncePerKey() throws InterruptedException {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        final AtomicInteger[] runs = counters();
        final List<String> answers = Collections.synchronizedList(new ArrayList<>());
        runTogether(number -> {
            for (int key = 0; key < KEYS; key++) {
                final int target = key;
                answers.add(answer(key,
                        map.getIfAbsentPutWith(key, parameter -> slowValue(runs[parameter], parameter), target)));
            }
        });
        assertOneRunAndOneAnswerPerKey(runs, answers);
    }

    @Test
    void aFunctionThatReturnsNullRunsOncePerKeyAndLeavesTheKeyPresentWithANull() throws InterruptedException {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        final AtomicInteger[] runs = counters();
        final AtomicInteger nonNullAnswers = new AtomicInteger();
        runTogether(number -> {
            for (int key = 0; key < KEYS; key++) {
                final int target = key;
                final String answer = map.getIfAbsentPut(key, () -> slowNull(runs[target], target));
                if (answer != null) {
                    nonNullAnswers.incrementAndGet();
                }
            }
        });
        for (int key = 0; key < KEYS; key++) {
            assertEquals(1, runs[key].get(), "runs of the function of key " + key);
            assertTrue(map.containsKey(key), "key " + key + " is present");
            assertNull(map.get(key));
        }
        assertEquals(0, nonNullAnswers.get());
        assertEquals(KEYS, map.size());
    }

    @Test
    void aKeyWhoseStoredValueIsNullIsPresentSoTheFunctionNeverRunsAsEclipsesMapDoes() throws InterruptedException {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        final LongObjectHashMap<@Nullable String> eclipse = new LongObjectHashMap<>();
        map.put(NULL_KEY, null);
        eclipse.put(NULL_KEY, null);
        final AtomicInteger eclipseRuns = new AtomicInteger();
        assertNull(eclipse.getIfAbsentPut(NULL_KEY, () -> slowValue(eclipseRuns, NULL_KEY)));
        final AtomicInteger runs = new AtomicInteger();
        final AtomicInteger nonNullAnswers = new AtomicInteger();
        runTogether(number -> {
            if (map.getIfAbsentPut(NULL_KEY, () -> slowValue(runs, NULL_KEY)) != null) {
                nonNullAnswers.incrementAndGet();
            }
        });
        assertEquals(eclipseRuns.get(), runs.get(), "runs of the function, as Eclipse's map");
        assertEquals(0, runs.get());
        assertEquals(0, nonNullAnswers.get());
        assertNull(map.get(NULL_KEY));
        assertTrue(map.containsKey(NULL_KEY));
    }

    @Nullable
    private static Integer increment(@Nullable Integer current) {
        StoredNullGuard.check(current);
        return current == null ? 1 : current + 1;
    }

    @Nullable
    private static Integer incrementBy(@Nullable Integer current, Integer step) {
        StoredNullGuard.check(current);
        return current == null ? step : current + step;
    }

    @Nullable
    private static Integer nothing() {
        return null;
    }

    @Test
    void updateValueIsOneAtomicStepSoNoUpdateIsLost() throws InterruptedException {
        final EclipseLongObjectConcurrentHashMap<@Nullable Integer> map =
                new EclipseLongObjectConcurrentHashMap<>();
        final AtomicInteger factoryRuns = new AtomicInteger();
        runTogether(number -> {
            for (int round = 0; round < ROUNDS; round++) {
                map.updateValue(round % KEYS, () -> {
                    factoryRuns.incrementAndGet();
                    return 0;
                }, EclipseLongObjectConcurrentHashMapAtomicityTest::increment);
            }
        });
        for (int key = 0; key < KEYS; key++) {
            assertEquals(THREADS * ROUNDS / KEYS, map.get(key), "key " + key);
        }
        assertEquals(KEYS, factoryRuns.get(), "the factory runs once per absent key");
    }

    @Test
    void updateValueStartingFromANullValueLosesNoUpdate() throws InterruptedException {
        final EclipseLongObjectConcurrentHashMap<@Nullable Integer> map =
                new EclipseLongObjectConcurrentHashMap<>();
        for (int key = 0; key < KEYS; key++) {
            map.put(key, null);
        }
        runTogether(number -> {
            for (int round = 0; round < ROUNDS; round++) {
                map.updateValue(round % KEYS, EclipseLongObjectConcurrentHashMapAtomicityTest::nothing,
                        EclipseLongObjectConcurrentHashMapAtomicityTest::increment);
            }
        });
        for (int key = 0; key < KEYS; key++) {
            assertEquals(THREADS * ROUNDS / KEYS, map.get(key), "key " + key);
        }
    }

    @Test
    void updateValueWithIsOneAtomicStepSoNoUpdateIsLost() throws InterruptedException {
        final EclipseLongObjectConcurrentHashMap<@Nullable Integer> map =
                new EclipseLongObjectConcurrentHashMap<>();
        final Integer step = 2;
        runTogether(number -> {
            for (int round = 0; round < ROUNDS; round++) {
                map.updateValueWith(round % KEYS, EclipseLongObjectConcurrentHashMapAtomicityTest::nothing,
                        EclipseLongObjectConcurrentHashMapAtomicityTest::incrementBy, step);
            }
        });
        for (int key = 0; key < KEYS; key++) {
            assertEquals(THREADS * ROUNDS / KEYS * step, map.get(key), "key " + key);
        }
    }

    @Test
    void concurrentCallsOfValuesRemoveAnswerTrueExactlyOncePerHolderOfTheValue() throws InterruptedException {
        assertEachHolderIsRemovedByExactlyOneCall("shared");
    }

    @Test
    void concurrentCallsOfValuesRemoveOfNullAnswerTrueExactlyOncePerHolderOfNull() throws InterruptedException {
        assertEachHolderIsRemovedByExactlyOneCall(null);
    }

    /**
     * Every thread calls {@code values().remove(value)} once on a map with three holders of the value and one other
     * entry. The threads outnumber the holders, so some calls lose; exactly three calls must answer true and no entry
     * may keep the value. A call that answered true without having removed an entry would show as a fourth true in
     * some repetition: the threads start together and walk the entries in the same order, so they meet the first
     * holder together, and the scenario is repeated to make a lucky staggering of the threads vanishingly unlikely.
     */
    private static void assertEachHolderIsRemovedByExactlyOneCall(@Nullable String value)
            throws InterruptedException {
        final int holders = 3;
        for (int repetition = 0; repetition < REPETITIONS; repetition++) {
            final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                    new EclipseLongObjectConcurrentHashMap<>();
            for (int key = 0; key < holders; key++) {
                map.put(key, value);
            }
            map.put(holders, "other");
            final AtomicInteger succeeded = new AtomicInteger();
            runTogether(number -> {
                if (map.values().remove(value)) {
                    succeeded.incrementAndGet();
                }
            });
            final String round = "repetition " + repetition;
            assertEquals(holders, succeeded.get(), "calls that answered true, " + round);
            assertFalse(map.containsValue(value), "an entry still holds the value, " + round);
            assertEquals(1, map.size(), "the entry of another value stays, " + round);
            assertEquals("other", map.get(holders), "the value of the other entry, " + round);
        }
    }
}
