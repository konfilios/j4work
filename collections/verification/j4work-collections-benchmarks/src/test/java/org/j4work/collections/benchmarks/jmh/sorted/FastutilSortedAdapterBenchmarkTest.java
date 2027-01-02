package org.j4work.collections.benchmarks.jmh.sorted;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The methods of the sorted adapter benchmark, for each arm: what the lookups and the removal return, that the size
 * stays, and that a range walk of every arm, whose upper bound is written differently, sees the same keys.
 */
class FastutilSortedAdapterBenchmarkTest {

    private static FastutilSortedAdapterBenchmark benchmark(String impl) {
        final FastutilSortedAdapterBenchmark benchmark = new FastutilSortedAdapterBenchmark();
        benchmark.impl = impl;
        benchmark.setUp();
        return benchmark;
    }

    private static FastutilSortedAdapterThread thread() {
        final FastutilSortedAdapterThread thread = new FastutilSortedAdapterThread();
        thread.begin(0, 1);
        return thread;
    }

    @ParameterizedTest
    @ValueSource(strings = {"j4work", "fastutilSortedAdapter", "fastutilSynchronized"})
    void lookupsAndRemovalsSeeTheKeysAndKeepTheSize(String impl) {
        final FastutilSortedAdapterBenchmark benchmark = benchmark(impl);
        final FastutilSortedAdapterThread hits = thread();
        final FastutilSortedAdapterThread misses = thread();
        final FastutilSortedAdapterThread removals = thread();
        for (int place = 0; place < FastutilSortedAdapterBenchmark.KEYS; place++) {
            final long value = benchmark.presentKeys[place] + FastutilSortedAdapterBenchmark.VALUE_OFFSET;
            assertEquals(value, benchmark.mapGetHit(hits));
            assertEquals(0, benchmark.mapGetMiss(misses));
            benchmark.mapRemoveThenPut(removals);
            assertEquals(value, benchmark.arm.get(benchmark.presentKeys[place]));
        }
        assertEquals(FastutilSortedAdapterBenchmark.KEYS, benchmark.arm.mapSize());
        assertEquals(FastutilSortedAdapterBenchmark.KEYS, benchmark.arm.setSize());
    }

    @Test
    void everyAbsentKeyLiesBetweenTwoPresentKeys() {
        final FastutilSortedAdapterBenchmark benchmark = benchmark("j4work");
        final long lastKey = (FastutilSortedAdapterBenchmark.KEYS - 1) * FastutilSortedAdapterBenchmark.KEY_STEP;
        for (final long absentKey : benchmark.absentKeys) {
            assertTrue(absentKey > 0 && absentKey < lastKey);
            assertTrue(absentKey % FastutilSortedAdapterBenchmark.KEY_STEP != 0);
        }
    }

    @Test
    void theThreeArmsWalkTheSameKeys() {
        final FastutilSortedAdapterBenchmark library = benchmark("j4work");
        final FastutilSortedAdapterBenchmark adapter = benchmark("fastutilSortedAdapter");
        final FastutilSortedAdapterBenchmark synchronizedTree = benchmark("fastutilSynchronized");
        assertArrayEquals(library.rangeStarts, adapter.rangeStarts);
        assertArrayEquals(library.rangeStarts, synchronizedTree.rangeStarts);
        for (final long firstKey : library.rangeStarts) {
            final long lastKey = firstKey + FastutilSortedAdapterBenchmark.RANGE_SPAN;
            long keys = 0;
            for (int offset = 0; offset < FastutilSortedAdapterBenchmark.RANGE_KEYS; offset++) {
                keys += firstKey + offset * FastutilSortedAdapterBenchmark.KEY_STEP;
            }
            final long entries = 2 * keys
                    + FastutilSortedAdapterBenchmark.RANGE_KEYS * FastutilSortedAdapterBenchmark.VALUE_OFFSET;
            assertEquals(entries, library.arm.walkMap(firstKey, lastKey));
            assertEquals(entries, adapter.arm.walkMap(firstKey, lastKey));
            assertEquals(entries, synchronizedTree.arm.walkMap(firstKey, lastKey));
            assertEquals(keys, library.arm.walkSet(firstKey, lastKey));
            assertEquals(keys, adapter.arm.walkSet(firstKey, lastKey));
            assertEquals(keys, synchronizedTree.arm.walkSet(firstKey, lastKey));
        }
    }

    @Test
    void theThreadsTakeKeysOfTheirOwn() {
        final int threadCount = 3;
        final boolean[] taken = new boolean[FastutilSortedAdapterBenchmark.KEYS];
        for (int index = 0; index < threadCount; index++) {
            final FastutilSortedAdapterThread thread = new FastutilSortedAdapterThread();
            thread.begin(index, threadCount);
            int place = thread.nextKey();
            while (!taken[place]) {
                assertEquals(index, place % threadCount);
                taken[place] = true;
                place = thread.nextKey();
            }
            assertEquals(index, place);
        }
        for (final boolean used : taken) {
            assertTrue(used);
        }
    }

    @Test
    void anUnknownImplIsRefusedNamingTheValue() {
        final FastutilSortedAdapterBenchmark benchmark = new FastutilSortedAdapterBenchmark();
        benchmark.impl = "other";
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, benchmark::setUp);
        assertTrue(refused.getMessage().contains("other"), refused.getMessage());
    }
}
