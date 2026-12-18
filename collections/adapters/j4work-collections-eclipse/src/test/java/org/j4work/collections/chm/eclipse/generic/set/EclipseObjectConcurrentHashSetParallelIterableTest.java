package org.j4work.collections.chm.eclipse.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.block.predicate.Predicate;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.set.ParallelUnsortedSetIterable;
import org.eclipse.collections.impl.lazy.parallel.set.RootUnsortedSetBatch;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

/**
 * The parallel iterable of the set, run by a real executor over a set of some thousand integers and a null element,
 * with batches of one element, of seven and of more than the set holds: {@code forEach}, {@code anySatisfy},
 * {@code allSatisfy}, {@code detect}, {@code select}, {@code collect}, {@code count} and {@code toArray} give what the
 * sequential methods of the set give, every element is in exactly one batch, and an executor that is null and a batch
 * size below 1 are rejected with the parameter named.
 */
class EclipseObjectConcurrentHashSetParallelIterableTest {

    private static final int INTEGER_COUNT = 3000;
    private static final int THE_ONE = 1234;
    private static final int EXECUTOR_THREADS = 4;
    private static final int[] BATCH_SIZES = {1, 7, INTEGER_COUNT + 2000};

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(EXECUTOR_THREADS);

    private static final Predicate<@Nullable Integer> IS_NULL = each -> each == null;
    private static final Predicate<@Nullable Integer> IS_EVEN_NUMBER = each -> each != null && each % 2 == 0;
    private static final Predicate<@Nullable Integer> IS_THE_ONE = each -> each != null && each == THE_ONE;
    private static final Predicate<@Nullable Integer> IS_NOT_THE_ONE = each -> each == null || each != THE_ONE;
    private static final Predicate<@Nullable Integer> IS_NO_NEGATIVE = each -> each == null || each >= 0;
    private static final Predicate<@Nullable Integer> IS_NEGATIVE = each -> each != null && each < 0;
    private static final Predicate<@Nullable Integer> IS_NOT_NULL = each -> each != null;
    private static final Function<@Nullable Integer, Integer> LAST_DIGIT = each -> each == null ? -1 : each % 10;

    @AfterAll
    static void shutDownTheExecutor() {
        EXECUTOR.shutdownNow();
    }

    private static EclipseObjectConcurrentHashSet<@Nullable Integer> setOfIntegersAndNull() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        for (int element = 0; element < INTEGER_COUNT; element++) {
            set.add(element);
        }
        set.add(null);
        return set;
    }

    private static Set<@Nullable Integer> expectedElements() {
        final Set<@Nullable Integer> expected = new HashSet<>();
        for (int element = 0; element < INTEGER_COUNT; element++) {
            expected.add(element);
        }
        expected.add(null);
        return expected;
    }

    @Test
    void forEachVisitsEveryElementExactlyOnceWhateverTheBatchSize() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        for (int batchSize : BATCH_SIZES) {
            final List<@Nullable Integer> visited = Collections.synchronizedList(new ArrayList<>());
            set.asParallel(EXECUTOR, batchSize).forEach(each -> visited.add(each));
            assertEquals(INTEGER_COUNT + 1, visited.size(), "visits with batch size " + batchSize);
            assertEquals(expectedElements(), new HashSet<>(visited), "visited with batch size " + batchSize);
        }
    }

    @Test
    void anySatisfyAndAllSatisfyAnswerAsTheSequentialMethodsDo() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        final List<Predicate<@Nullable Integer>> predicates = List.of(IS_NULL, IS_EVEN_NUMBER, IS_THE_ONE,
                IS_NOT_THE_ONE, IS_NO_NEGATIVE, IS_NEGATIVE, IS_NOT_NULL);
        for (int batchSize : BATCH_SIZES) {
            final ParallelUnsortedSetIterable<@Nullable Integer> parallel = set.asParallel(EXECUTOR, batchSize);
            for (int index = 0; index < predicates.size(); index++) {
                final Predicate<@Nullable Integer> predicate = predicates.get(index);
                final String where = "predicate " + index + " with batch size " + batchSize;
                assertEquals(set.anySatisfy(predicate), parallel.anySatisfy(predicate), "anySatisfy, " + where);
                assertEquals(set.allSatisfy(predicate), parallel.allSatisfy(predicate), "allSatisfy, " + where);
            }
        }
    }

    @Test
    void detectFindsTheElementThatSatisfiesAndNullWhenNoneDoes() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        for (int batchSize : BATCH_SIZES) {
            final ParallelUnsortedSetIterable<@Nullable Integer> parallel = set.asParallel(EXECUTOR, batchSize);
            assertEquals(THE_ONE, parallel.detect(IS_THE_ONE), "the one, batch size " + batchSize);
            assertNull(parallel.detect(IS_NULL), "the null element, batch size " + batchSize);
            assertNull(parallel.detect(IS_NEGATIVE), "no element, batch size " + batchSize);
            final Integer even = parallel.detect(IS_EVEN_NUMBER);
            assertTrue(even != null && even % 2 == 0, "an even element, batch size " + batchSize);
        }
    }

    @Test
    void selectAndRejectGiveTheElementsThatTheSequentialMethodsGive() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        for (int batchSize : BATCH_SIZES) {
            final ParallelUnsortedSetIterable<@Nullable Integer> parallel = set.asParallel(EXECUTOR, batchSize);
            final List<@Nullable Integer> selected = parallel.select(IS_EVEN_NUMBER).toList();
            assertEquals(set.select(IS_EVEN_NUMBER).size(), selected.size(), "selected, batch size " + batchSize);
            assertEquals(set.select(IS_EVEN_NUMBER), new HashSet<>(selected), "selected, batch size " + batchSize);
            final List<@Nullable Integer> rejected = parallel.reject(IS_EVEN_NUMBER).toList();
            assertEquals(set.reject(IS_EVEN_NUMBER).size(), rejected.size(), "rejected, batch size " + batchSize);
            assertEquals(set.reject(IS_EVEN_NUMBER), new HashSet<>(rejected), "rejected, batch size " + batchSize);
        }
    }

    @Test
    void collectGivesTheBagOfResultsThatTheSequentialMethodGives() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        final MutableBag<Integer> expected = Bags.mutable.withAll(set.toList().collect(LAST_DIGIT));
        assertEquals(INTEGER_COUNT + 1, expected.size());
        for (int batchSize : BATCH_SIZES) {
            final MutableBag<Integer> collected =
                    Bags.mutable.withAll(set.asParallel(EXECUTOR, batchSize).collect(LAST_DIGIT).toList());
            assertEquals(expected, collected, "collected, batch size " + batchSize);
        }
    }

    @Test
    void countGivesTheNumberThatTheSequentialMethodGives() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        final List<Predicate<@Nullable Integer>> predicates =
                List.of(IS_NULL, IS_EVEN_NUMBER, IS_THE_ONE, IS_NEGATIVE, IS_NOT_NULL);
        for (int batchSize : BATCH_SIZES) {
            final ParallelUnsortedSetIterable<@Nullable Integer> parallel = set.asParallel(EXECUTOR, batchSize);
            for (int index = 0; index < predicates.size(); index++) {
                final Predicate<@Nullable Integer> predicate = predicates.get(index);
                assertEquals((long) set.count(predicate), (long) parallel.count(predicate),
                        "predicate " + index + " with batch size " + batchSize);
            }
        }
    }

    @Test
    void toArrayGivesTheElementsOfTheSet() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        for (int batchSize : BATCH_SIZES) {
            final ParallelUnsortedSetIterable<@Nullable Integer> parallel = set.asParallel(EXECUTOR, batchSize);
            final Object[] array = parallel.toArray();
            assertEquals(INTEGER_COUNT + 1, array.length, "length, batch size " + batchSize);
            assertEquals(expectedElements(), new HashSet<>(Arrays.asList(array)), "elements, batch size " + batchSize);
            final Integer[] typed = parallel.toArray(new Integer[0]);
            assertEquals(expectedElements(), new HashSet<>(Arrays.asList(typed)), "typed, batch size " + batchSize);
        }
    }

    @Test
    void anEmptySetGivesAnEmptyParallelIterable() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>();
        final ParallelUnsortedSetIterable<@Nullable Integer> parallel = set.asParallel(EXECUTOR, 7);
        parallel.forEach(each -> {
            throw new AssertionError("an element of an empty set: " + each);
        });
        assertFalse(parallel.anySatisfy(IS_NULL));
        assertTrue(parallel.allSatisfy(IS_NEGATIVE));
        assertNull(parallel.detect(IS_NULL));
        assertEquals(0L, (long) parallel.count(IS_NULL));
        assertEquals(0, parallel.toArray().length);
    }

    @Test
    void everyElementIsInExactlyOneBatchAndTheBatchesFollowTheBatchSize() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        for (int batchSize : BATCH_SIZES) {
            final ConcurrentHashSetParallelIterable<?> parallel =
                    assertInstanceOf(ConcurrentHashSetParallelIterable.class, set.asParallel(EXECUTOR, batchSize));
            final List<@Nullable Object> shown = new ArrayList<>();
            int batchCount = 0;
            for (RootUnsortedSetBatch<?> batch : parallel.split()) {
                batchCount++;
                batch.forEach(each -> shown.add(each));
            }
            assertEquals(INTEGER_COUNT + 1, shown.size(), "elements shown by all batches, batch size " + batchSize);
            assertEquals(expectedElements(), new HashSet<>(shown), "elements, batch size " + batchSize);
            if (batchSize > INTEGER_COUNT) {
                assertEquals(1, batchCount, "a batch size above the set gives one batch");
            } else {
                assertTrue(batchCount > 1, "a batch size below the set gives several batches, not " + batchCount);
            }
        }
    }

    @Test
    void aNullExecutorIsRejectedWithTheParameterNamed() throws Exception {
        final Method asParallel =
                EclipseObjectConcurrentHashSet.class.getMethod("asParallel", ExecutorService.class, int.class);
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        final InvocationTargetException failure =
                assertThrows(InvocationTargetException.class, () -> asParallel.invoke(set, null, 1));
        final Throwable cause = failure.getCause();
        if (cause == null) {
            throw new AssertionError("asParallel failed without a cause");
        }
        assertInstanceOf(NullPointerException.class, cause);
        assertEquals("executorService must not be null", cause.getMessage());
    }

    @Test
    void aBatchSizeBelowOneIsRejectedWithTheParameterNamedAndTheValue() {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = setOfIntegersAndNull();
        final IllegalArgumentException zero =
                assertThrows(IllegalArgumentException.class, () -> set.asParallel(EXECUTOR, 0));
        final IllegalArgumentException negative =
                assertThrows(IllegalArgumentException.class, () -> set.asParallel(EXECUTOR, -3));
        assertEquals("batchSize must be at least 1, but was 0", zero.getMessage());
        assertEquals("batchSize must be at least 1, but was -3", negative.getMessage());
    }
}
