// Generated; do not edit by hand.

package org.j4work.collections.skiplist.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectSortedMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.LongFunction;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * No method takes a lock: a function that changes the same key on its first run, as another thread would, is run again
 * by every method but {@code computeIfAbsent} with a primitive key, and the final value is the one computed from what
 * the key held then. {@code computeIfAbsent} with a primitive key runs its function once and discards the result.
 */
class FastutilLong2ObjectConcurrentSkipListMapRepeatedFunctionTest {

    private static final long KEY = 1;
    private static final long END = 10;
    private static final String FIRST = "first";
    private static final String BETWEEN = "between";
    private static final String GIVEN = "given";

    /**
     * An empty map, and a view of another.
     */
    private static List<Long2ObjectSortedMap<@Nullable String>> targets() {
        return List.of(new FastutilLong2ObjectConcurrentSkipListMap<@Nullable String>(),
                new FastutilLong2ObjectConcurrentSkipListMap<@Nullable String>().headMap(END));
    }

    /**
     * Writes the value through the map on the first run only, and returns how often the function has run.
     */
    private static int writeOnFirstRun(
            AtomicInteger runs, Long2ObjectSortedMap<@Nullable String> map, @Nullable String value) {
        final int run = runs.incrementAndGet();
        if (run == 1) {
            map.put(KEY, value);
        }
        return run;
    }

    @Test
    void computeRunsAgain() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            map.put(KEY, FIRST);
            final AtomicInteger runs = new AtomicInteger();
            final String result = map.compute(KEY, (key, old) -> {
                writeOnFirstRun(runs, map, BETWEEN);
                return old + "!";
            });
            assertEquals(2, runs.get());
            assertEquals(BETWEEN + "!", result);
            assertEquals(BETWEEN + "!", map.get(KEY));
        }
    }

    @Test
    void computeOfAnAbsentKeyRunsAgain() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            final AtomicInteger runs = new AtomicInteger();
            map.compute(KEY, (key, old) -> {
                writeOnFirstRun(runs, map, BETWEEN);
                return old + "!";
            });
            assertEquals(2, runs.get());
            assertEquals(BETWEEN + "!", map.get(KEY));
        }
    }

    @Test
    void computeIfPresentRunsAgain() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            map.put(KEY, FIRST);
            final AtomicInteger runs = new AtomicInteger();
            map.computeIfPresent(KEY, (key, old) -> {
                writeOnFirstRun(runs, map, BETWEEN);
                return old + "!";
            });
            assertEquals(2, runs.get());
            assertEquals(BETWEEN + "!", map.get(KEY));
        }
    }

    @Test
    void mergeRunsAgain() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            map.put(KEY, FIRST);
            final AtomicInteger runs = new AtomicInteger();
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> joined = (old, given) -> {
                writeOnFirstRun(runs, map, BETWEEN);
                return old + "+" + given;
            };
            map.merge(KEY, GIVEN, joined);
            assertEquals(2, runs.get());
            assertEquals(BETWEEN + "+" + GIVEN, map.get(KEY));
        }
    }

    @Test
    void replaceAllRunsAgain() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            map.put(KEY, FIRST);
            final AtomicInteger runs = new AtomicInteger();
            map.replaceAll((key, old) -> {
                writeOnFirstRun(runs, map, BETWEEN);
                return old + "!";
            });
            assertEquals(2, runs.get());
            assertEquals(BETWEEN + "!", map.get(KEY));
        }
    }

    @Test
    void theBoxedComputeRunsAgain() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            map.put(KEY, FIRST);
            final AtomicInteger runs = new AtomicInteger();
            map.compute(Long.valueOf(KEY), (key, old) -> {
                writeOnFirstRun(runs, map, BETWEEN);
                return old + "!";
            });
            assertEquals(2, runs.get());
            assertEquals(BETWEEN + "!", map.get(KEY));
        }
    }

    /**
     * The first run enters a null value, which still counts as absent, so the function is asked again.
     */
    @Test
    void theBoxedComputeIfAbsentRunsAgain() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            final AtomicInteger runs = new AtomicInteger();
            final Function<Long, @Nullable String> function =
                    key -> "run " + writeOnFirstRun(runs, map, null);
            map.computeIfAbsent(Long.valueOf(KEY), function);
            assertEquals(2, runs.get());
            assertEquals("run 2", map.get(KEY));
        }
    }

    @Test
    void theBoxedComputeIfPresentRunsAgain() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            map.put(KEY, FIRST);
            final AtomicInteger runs = new AtomicInteger();
            map.computeIfPresent(Long.valueOf(KEY), (key, old) -> {
                writeOnFirstRun(runs, map, BETWEEN);
                return old + "!";
            });
            assertEquals(2, runs.get());
            assertEquals(BETWEEN + "!", map.get(KEY));
        }
    }

    @Test
    void theBoxedMergeRunsAgain() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            map.put(KEY, FIRST);
            final AtomicInteger runs = new AtomicInteger();
            final BiFunction<@Nullable String, @Nullable String, @Nullable String> joined = (old, given) -> {
                writeOnFirstRun(runs, map, BETWEEN);
                return old + "+" + given;
            };
            map.merge(Long.valueOf(KEY), GIVEN, joined);
            assertEquals(2, runs.get());
            assertEquals(BETWEEN + "+" + GIVEN, map.get(KEY));
        }
    }

    @Test
    void computeIfAbsentWithAnOperatorRunsOnceAndItsResultIsDiscarded() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            final AtomicInteger runs = new AtomicInteger();
            final LongFunction<String> function = key -> "run " + writeOnFirstRun(runs, map, BETWEEN);
            assertEquals(BETWEEN, map.computeIfAbsent(KEY, function));
            assertEquals(1, runs.get());
            assertEquals(BETWEEN, map.get(KEY));
        }
    }

    @Test
    void computeIfAbsentWithAFastutilFunctionAsksOnceAndItsValueIsDiscarded() {
        for (final Long2ObjectSortedMap<@Nullable String> map : targets()) {
            final AtomicInteger runs = new AtomicInteger();
            final Long2ObjectFunction<String> function = key -> "run " + writeOnFirstRun(runs, map, BETWEEN);
            assertEquals(BETWEEN, map.computeIfAbsent(KEY, function));
            assertEquals(1, runs.get());
            assertEquals(BETWEEN, map.get(KEY));
        }
    }
}
