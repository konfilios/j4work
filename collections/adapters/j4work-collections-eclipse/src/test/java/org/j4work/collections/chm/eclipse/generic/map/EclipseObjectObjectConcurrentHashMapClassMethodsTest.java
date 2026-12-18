package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.eclipse.collections.api.block.procedure.Procedure;
import org.eclipse.collections.api.block.procedure.Procedure2;
import org.eclipse.collections.impl.map.mutable.ConcurrentHashMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The four public methods of Eclipse's own {@code ConcurrentHashMap} that its interface does not declare, each run on
 * the adapter and on Eclipse's map with the same input: {@code putIfAbsentGetIfPresent},
 * {@code parallelForEachKeyValue}, {@code parallelForEachValue} and {@code putAllInParallel}. The parallel methods run
 * on a real thread pool.
 */
class EclipseObjectObjectConcurrentHashMapClassMethodsTest {

    private static final int ENTRY_COUNT = 10_000;
    private static final int THREAD_COUNT = 4;
    private static final int CHUNKS = 4;
    private static final int OLD_ENTRY_COUNT = 100;
    private static final int OVERLAP_START = 50;
    private static final int SCATTER_FACTOR = 104_729;

    private ExecutorService executor;

    @BeforeEach
    void startExecutor() {
        executor = Executors.newFixedThreadPool(THREAD_COUNT);
    }

    @AfterEach
    void stopExecutor() {
        executor.shutdownNow();
    }

    private static String valueOf(int key) {
        return "value-" + key;
    }

    private static EclipseObjectObjectConcurrentHashMap<Integer, String> filledAdapter(int count) {
        final EclipseObjectObjectConcurrentHashMap<Integer, String> map = new EclipseObjectObjectConcurrentHashMap<>();
        for (int key = 0; key < count; key++) {
            map.put(key, valueOf(key));
        }
        return map;
    }

    private static ConcurrentHashMap<Integer, String> filledEclipse(int count) {
        final ConcurrentHashMap<Integer, String> map = new ConcurrentHashMap<>();
        for (int key = 0; key < count; key++) {
            map.put(key, valueOf(key));
        }
        return map;
    }

    private static String freshCopy(String text) {
        return new StringBuilder(text).toString();
    }

    // ---- putIfAbsentGetIfPresent ----

    @Test
    void anAbsentKeyIsPutUnderTheTransformedKeyAndNullIsReturned() {
        final AtomicReference<String> eclipseStored = new AtomicReference<>();
        final ConcurrentHashMap<String, String> eclipse = new ConcurrentHashMap<>();
        assertNull(eclipse.<Integer, String>putIfAbsentGetIfPresent(
                "key", (key, value) -> {
                    eclipseStored.set(freshCopy(key));
                    return eclipseStored.get();
                }, (first, second, key) -> first + second + key, 1, "x"));

        final AtomicReference<String> adapterStored = new AtomicReference<>();
        final EclipseObjectObjectConcurrentHashMap<String, String> adapter =
                new EclipseObjectObjectConcurrentHashMap<>();
        assertNull(adapter.<Integer, String>putIfAbsentGetIfPresent(
                "key", (key, value) -> {
                    adapterStored.set(freshCopy(key));
                    return adapterStored.get();
                }, (first, second, key) -> first + second + key, 1, "x"));

        assertEquals(eclipse.size(), adapter.size());
        assertEquals("1xkey", adapter.get("key"));
        assertEquals(eclipse.get("key"), adapter.get("key"));
        assertSame(eclipseStored.get(), eclipse.keySet().iterator().next());
        assertSame(adapterStored.get(), adapter.keySet().iterator().next());
    }

    @Test
    void aPresentKeyReturnsItsValueAndDoesNotCallTheFactoryOrTheTransformer() {
        final AtomicInteger eclipseCalls = new AtomicInteger();
        final ConcurrentHashMap<String, String> eclipse = new ConcurrentHashMap<>();
        eclipse.put("key", "present");
        final String eclipseResult = eclipse.<Integer, String>putIfAbsentGetIfPresent(
                "key", (key, value) -> {
                    eclipseCalls.incrementAndGet();
                    return key;
                }, (first, second, key) -> {
                    eclipseCalls.incrementAndGet();
                    return "created";
                }, 1, "x");

        final AtomicInteger adapterCalls = new AtomicInteger();
        final EclipseObjectObjectConcurrentHashMap<String, String> adapter =
                new EclipseObjectObjectConcurrentHashMap<>();
        adapter.put("key", "present");
        final String adapterResult = adapter.<Integer, String>putIfAbsentGetIfPresent(
                "key", (key, value) -> {
                    adapterCalls.incrementAndGet();
                    return key;
                }, (first, second, key) -> {
                    adapterCalls.incrementAndGet();
                    return "created";
                }, 1, "x");

        assertEquals("present", eclipseResult);
        assertEquals(eclipseResult, adapterResult);
        assertEquals(0, eclipseCalls.get());
        assertEquals(0, adapterCalls.get());
        assertEquals("present", adapter.get("key"));
    }

    @Test
    void aNullFromTheFactoryMeansNoMappingAndTheTransformerIsNotCalled() {
        final AtomicInteger eclipseTransforms = new AtomicInteger();
        final ConcurrentHashMap<String, String> eclipse = new ConcurrentHashMap<>();
        assertNull(eclipse.<Integer, String>putIfAbsentGetIfPresent(
                "key", (key, value) -> {
                    eclipseTransforms.incrementAndGet();
                    return key;
                }, (first, second, key) -> null, 1, "x"));

        final AtomicInteger adapterTransforms = new AtomicInteger();
        final EclipseObjectObjectConcurrentHashMap<String, String> adapter =
                new EclipseObjectObjectConcurrentHashMap<>();
        assertNull(adapter.<Integer, String>putIfAbsentGetIfPresent(
                "key", (key, value) -> {
                    adapterTransforms.incrementAndGet();
                    return key;
                }, (first, second, key) -> null, 1, "x"));

        assertTrue(eclipse.isEmpty());
        assertTrue(adapter.isEmpty());
        assertEquals(0, eclipseTransforms.get());
        assertEquals(0, adapterTransforms.get());
    }

    @Test
    void whenAnotherPutWinsDuringTheFactoryItsValueIsReturnedAndKept() {
        final ConcurrentHashMap<String, String> eclipse = new ConcurrentHashMap<>();
        final String eclipseResult = eclipse.<Integer, String>putIfAbsentGetIfPresent(
                "key", (key, value) -> key, (first, second, key) -> {
                    eclipse.put(key, "winner");
                    return "loser";
                }, 1, "x");

        final EclipseObjectObjectConcurrentHashMap<String, String> adapter =
                new EclipseObjectObjectConcurrentHashMap<>();
        final String adapterResult = adapter.<Integer, String>putIfAbsentGetIfPresent(
                "key", (key, value) -> key, (first, second, key) -> {
                    adapter.put(key, "winner");
                    return "loser";
                }, 1, "x");

        assertEquals("winner", eclipseResult);
        assertEquals(eclipseResult, adapterResult);
        assertEquals("winner", adapter.get("key"));
        assertEquals(1, adapter.size());
    }

    // ---- parallelForEachKeyValue and parallelForEachValue ----

    private static long expectedSum() {
        return (long) ENTRY_COUNT * (ENTRY_COUNT - 1) / 2;
    }

    private static void assertSeenOnceEach(List<ParallelTally> tallies) {
        long count = 0;
        long sum = 0;
        final Map<Integer, Integer> merged = new HashMap<>();
        int partsWithEntries = 0;
        for (final ParallelTally tally : tallies) {
            count += tally.count();
            sum += tally.sum();
            tally.timesSeen().forEach((key, times) -> merged.merge(key, times, Integer::sum));
            partsWithEntries += tally.count() > 0 ? 1 : 0;
        }
        assertEquals(ENTRY_COUNT, count);
        assertEquals(expectedSum(), sum);
        assertEquals(ENTRY_COUNT, merged.size());
        assertTrue(merged.values().stream().allMatch(times -> times == 1), "an entry reached more than one procedure");
        if (tallies.size() > 1) {
            assertTrue(partsWithEntries > 1, "all entries reached the same procedure");
        }
    }

    private static List<ParallelTally> tallies(int count) {
        final List<ParallelTally> tallies = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            tallies.add(new ParallelTally());
        }
        return tallies;
    }

    private static List<Procedure2<Integer, String>> keyValueProcedures(List<ParallelTally> tallies) {
        final List<Procedure2<Integer, String>> procedures = new ArrayList<>();
        for (final ParallelTally tally : tallies) {
            procedures.add((key, value) -> tally.see(key, key));
        }
        return procedures;
    }

    private static List<Procedure<String>> valueProcedures(List<ParallelTally> tallies) {
        final List<Procedure<String>> procedures = new ArrayList<>();
        for (final ParallelTally tally : tallies) {
            procedures.add(value -> {
                final int key = Integer.parseInt(value.substring(value.indexOf('-') + 1));
                tally.see(key, key);
            });
        }
        return procedures;
    }

    @Test
    void everyEntryReachesExactlyOneKeyValueProcedureForOneThreeAndEightProcedures() {
        for (final int procedureCount : new int[] {1, 3, 8}) {
            final List<ParallelTally> eclipseTallies = tallies(procedureCount);
            filledEclipse(ENTRY_COUNT).parallelForEachKeyValue(keyValueProcedures(eclipseTallies), executor);
            assertSeenOnceEach(eclipseTallies);

            final List<ParallelTally> adapterTallies = tallies(procedureCount);
            filledAdapter(ENTRY_COUNT).parallelForEachKeyValue(keyValueProcedures(adapterTallies), executor);
            assertSeenOnceEach(adapterTallies);
        }
    }

    @Test
    void everyValueReachesExactlyOneValueProcedureForOneThreeAndEightProcedures() {
        for (final int procedureCount : new int[] {1, 3, 8}) {
            final List<ParallelTally> eclipseTallies = tallies(procedureCount);
            filledEclipse(ENTRY_COUNT).parallelForEachValue(valueProcedures(eclipseTallies), executor);
            assertSeenOnceEach(eclipseTallies);

            final List<ParallelTally> adapterTallies = tallies(procedureCount);
            filledAdapter(ENTRY_COUNT).parallelForEachValue(valueProcedures(adapterTallies), executor);
            assertSeenOnceEach(adapterTallies);
        }
    }

    @Test
    void aMapWithFewEntriesStillHandsEachEntryToOneProcedure() {
        final List<ParallelTally> tallies = tallies(8);
        final EclipseObjectObjectConcurrentHashMap<Integer, String> adapter = filledAdapter(3);
        adapter.parallelForEachKeyValue(keyValueProcedures(tallies), executor);
        long count = 0;
        for (final ParallelTally tally : tallies) {
            count += tally.count();
        }
        assertEquals(3, count);
    }

    @Test
    void aFailingProcedureComesOutAsARuntimeExceptionWithTheExecutionExceptionAsItsCause() {
        final IllegalStateException boom = new IllegalStateException("boom");
        final List<Procedure2<Integer, String>> eclipseProcedures = new ArrayList<>();
        final List<Procedure2<Integer, String>> adapterProcedures = new ArrayList<>();
        for (int index = 0; index < 3; index++) {
            final boolean failing = index == 1;
            final Procedure2<Integer, String> procedure = (key, value) -> {
                if (failing) {
                    throw boom;
                }
            };
            eclipseProcedures.add(procedure);
            adapterProcedures.add(procedure);
        }
        final ConcurrentHashMap<Integer, String> eclipse = filledEclipse(ENTRY_COUNT);
        final EclipseObjectObjectConcurrentHashMap<Integer, String> adapter = filledAdapter(ENTRY_COUNT);

        final RuntimeException eclipseFailure =
                assertThrows(RuntimeException.class,
                        () -> eclipse.parallelForEachKeyValue(eclipseProcedures, executor));
        final RuntimeException adapterFailure =
                assertThrows(RuntimeException.class,
                        () -> adapter.parallelForEachKeyValue(adapterProcedures, executor));

        assertInstanceOf(ExecutionException.class, eclipseFailure.getCause());
        assertInstanceOf(ExecutionException.class, adapterFailure.getCause());
        assertSame(boom, causeOf(causeOf(eclipseFailure)));
        assertSame(boom, causeOf(causeOf(adapterFailure)));
        assertEquals("parallelForEachKeyValue failed", adapterFailure.getMessage());
    }

    @Test
    void aFailingValueProcedureNamesTheValueMethodAndAFailingSingleProcedureIsThrownAsItIs() {
        final IllegalStateException boom = new IllegalStateException("boom");
        final Procedure<String> failing = value -> {
            throw boom;
        };
        final EclipseObjectObjectConcurrentHashMap<Integer, String> adapter = filledAdapter(ENTRY_COUNT);

        final RuntimeException several = assertThrows(RuntimeException.class,
                () -> adapter.parallelForEachValue(List.of(failing, failing, failing), executor));
        assertEquals("parallelForEachValue failed", several.getMessage());
        assertSame(boom, causeOf(causeOf(several)));

        final ConcurrentHashMap<Integer, String> eclipse = filledEclipse(ENTRY_COUNT);
        assertSame(boom, assertThrows(IllegalStateException.class,
                () -> eclipse.parallelForEachValue(List.of(failing), executor)));
        assertSame(boom, assertThrows(IllegalStateException.class,
                () -> adapter.parallelForEachValue(List.of(failing), executor)));
    }

    @Test
    void anEmptyListOfProceduresIsRejectedWithTheParameterNamed() {
        final EclipseObjectObjectConcurrentHashMap<Integer, String> adapter = filledAdapter(3);
        final IllegalArgumentException failure = assertThrows(IllegalArgumentException.class,
                () -> adapter.parallelForEachKeyValue(new ArrayList<>(), executor));
        assertEquals("consumers must not be empty, but was an empty list", failure.getMessage());
    }

    // ---- putAllInParallel ----

    private static Map<Integer, String> expectedAfterPut(Map<Integer, String> incoming) {
        final Map<Integer, String> expected = new HashMap<>();
        for (int key = 0; key < OLD_ENTRY_COUNT; key++) {
            expected.put(key, "old-" + key);
        }
        expected.putAll(incoming);
        return expected;
    }

    private static void fillWithOldEntries(Map<Integer, String> target) {
        for (int key = 0; key < OLD_ENTRY_COUNT; key++) {
            target.put(key, "old-" + key);
        }
    }

    @Test
    void putAllInParallelFromAnAdapterIntoAnEmptyMapEqualsEclipsesResult() {
        final ConcurrentHashMap<Integer, String> eclipseTarget = new ConcurrentHashMap<>();
        eclipseTarget.putAllInParallel(filledEclipse(ENTRY_COUNT), CHUNKS, executor);
        final EclipseObjectObjectConcurrentHashMap<Integer, String> adapterTarget =
                new EclipseObjectObjectConcurrentHashMap<>();
        adapterTarget.putAllInParallel(filledAdapter(ENTRY_COUNT), CHUNKS, executor);

        assertEquals(ENTRY_COUNT, adapterTarget.size());
        assertEquals(filledAdapter(ENTRY_COUNT), adapterTarget);
        assertEquals(eclipseTarget, adapterTarget);
    }

    @Test
    void putAllInParallelFromAnAdapterIntoAFilledMapOverwritesAsEclipseDoes() {
        final Map<Integer, String> incoming = new HashMap<>();
        for (int key = OVERLAP_START; key < ENTRY_COUNT; key++) {
            incoming.put(key, valueOf(key));
        }
        final EclipseObjectObjectConcurrentHashMap<Integer, String> source =
                new EclipseObjectObjectConcurrentHashMap<>();
        source.putAll(incoming);
        final ConcurrentHashMap<Integer, String> eclipseSource = new ConcurrentHashMap<>();
        eclipseSource.putAll(incoming);

        final ConcurrentHashMap<Integer, String> eclipseTarget = new ConcurrentHashMap<>();
        fillWithOldEntries(eclipseTarget);
        eclipseTarget.putAllInParallel(eclipseSource, CHUNKS, executor);
        final EclipseObjectObjectConcurrentHashMap<Integer, String> adapterTarget =
                new EclipseObjectObjectConcurrentHashMap<>();
        fillWithOldEntries(adapterTarget);
        adapterTarget.putAllInParallel(source, CHUNKS, executor);

        assertEquals(expectedAfterPut(incoming), adapterTarget);
        assertEquals(eclipseTarget, adapterTarget);
        assertEquals("old-0", adapterTarget.get(0));
        assertEquals(valueOf(OVERLAP_START), adapterTarget.get(OVERLAP_START));
    }

    @Test
    void putAllInParallelFromAJavaUtilHashMapEqualsEclipsesResultIntoAnEmptyAndAFilledMap() {
        final Map<Integer, String> incoming = new HashMap<>();
        for (int key = OVERLAP_START; key < ENTRY_COUNT; key++) {
            incoming.put(key, valueOf(key));
        }
        final ConcurrentHashMap<Integer, String> eclipseEmpty = new ConcurrentHashMap<>();
        eclipseEmpty.putAllInParallel(incoming, CHUNKS, executor);
        final EclipseObjectObjectConcurrentHashMap<Integer, String> adapterEmpty =
                new EclipseObjectObjectConcurrentHashMap<>();
        adapterEmpty.putAllInParallel(incoming, CHUNKS, executor);
        assertEquals(incoming, adapterEmpty);
        assertEquals(eclipseEmpty, adapterEmpty);

        final ConcurrentHashMap<Integer, String> eclipseFilled = new ConcurrentHashMap<>();
        fillWithOldEntries(eclipseFilled);
        eclipseFilled.putAllInParallel(incoming, CHUNKS, executor);
        final EclipseObjectObjectConcurrentHashMap<Integer, String> adapterFilled =
                new EclipseObjectObjectConcurrentHashMap<>();
        fillWithOldEntries(adapterFilled);
        adapterFilled.putAllInParallel(incoming, CHUNKS, executor);
        assertEquals(expectedAfterPut(incoming), adapterFilled);
        assertEquals(eclipseFilled, adapterFilled);
    }

    @Test
    void putAllInParallelWithOneChunkIsPutAll() {
        final EclipseObjectObjectConcurrentHashMap<Integer, String> target =
                new EclipseObjectObjectConcurrentHashMap<>();
        target.putAllInParallel(filledAdapter(ENTRY_COUNT), 1, executor);
        assertEquals(filledAdapter(ENTRY_COUNT), target);
    }

    /**
     * A map whose keys fall into every range of its table. The keys 0 to 9,999 of the other tests leave the top
     * quarter of a table of 16,384 buckets empty, so a part that walks only that quarter has nothing to put and a
     * fault in it would not show.
     */
    private static EclipseObjectObjectConcurrentHashMap<Integer, String> adapterWithScatteredKeys() {
        final EclipseObjectObjectConcurrentHashMap<Integer, String> map = new EclipseObjectObjectConcurrentHashMap<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(index * SCATTER_FACTOR, valueOf(index));
        }
        return map;
    }

    @Test
    void putAllInParallelPutsTheMappingsOfEveryPartForTwoThreeFourAndEightChunks() {
        final EclipseObjectObjectConcurrentHashMap<Integer, String> source = adapterWithScatteredKeys();
        for (final int chunks : new int[] {2, 3, 4, 8}) {
            final EclipseObjectObjectConcurrentHashMap<Integer, String> target =
                    new EclipseObjectObjectConcurrentHashMap<>();
            target.putAllInParallel(source, chunks, executor);
            assertEquals(ENTRY_COUNT, target.size(), "chunks " + chunks);
            assertEquals(source, target, "chunks " + chunks);
        }
    }

    private static Throwable causeOf(Throwable failure) {
        final Throwable cause = failure.getCause();
        if (cause == null) {
            throw new AssertionError("the failure must have a cause, but had none: " + failure);
        }
        return cause;
    }
}
