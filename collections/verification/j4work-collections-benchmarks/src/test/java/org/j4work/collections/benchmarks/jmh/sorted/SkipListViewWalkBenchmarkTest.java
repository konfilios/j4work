package org.j4work.collections.benchmarks.jmh.sorted;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The three methods of the view walk benchmark, for each arm: every range holds the stated number of keys, and every
 * method returns the sum of the keys of its range, for a map with their values, so both arms give the same sum for the
 * same range.
 */
class SkipListViewWalkBenchmarkTest {

    private static SkipListViewWalkBenchmark benchmark(String impl) {
        final SkipListViewWalkBenchmark benchmark = new SkipListViewWalkBenchmark();
        benchmark.impl = impl;
        benchmark.setUp();
        return benchmark;
    }

    @Test
    void everyRangeHoldsTheStatedNumberOfKeys() {
        final SkipListViewWalkBenchmark benchmark = benchmark("view");
        assertEquals(SkipListViewWalkBenchmark.KEYS, benchmark.set.size());
        assertEquals(SkipListViewWalkBenchmark.KEYS, benchmark.primitiveMap.size());
        assertEquals(SkipListViewWalkBenchmark.KEYS, benchmark.objectMap.size());
        for (final long firstKey : benchmark.rangeStarts) {
            final long lastKey = firstKey + SkipListViewWalkBenchmark.RANGE_SPAN;
            assertEquals(SkipListViewWalkBenchmark.RANGE_KEYS, benchmark.set.toArray(firstKey, lastKey).length);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"operation", "view"})
    void everyMethodReturnsTheSumOfItsRangeAndMovesToTheNextStart(String impl) {
        final SkipListViewWalkBenchmark benchmark = benchmark(impl);
        assertEquals("view".equals(impl), benchmark.viaView);
        final WalkCursor cursor = new WalkCursor();
        for (int start = 0; start < SkipListViewWalkBenchmark.RANGE_STARTS; start++) {
            final long firstKey = benchmark.rangeStarts[start];
            final long firstValue = firstKey / SkipListViewWalkBenchmark.KEY_STEP;
            long keys = 0;
            long values = 0;
            for (int offset = 0; offset < SkipListViewWalkBenchmark.RANGE_KEYS; offset++) {
                keys += firstKey + offset * SkipListViewWalkBenchmark.KEY_STEP;
                values += firstValue + offset;
            }
            cursor.position = start;
            assertEquals(keys, benchmark.setWalk(cursor));
            cursor.position = start;
            assertEquals(keys + values, benchmark.primitiveMapWalk(cursor));
            cursor.position = start;
            assertEquals(keys + values, benchmark.objectMapWalk(cursor));
            assertEquals((start + 1) % SkipListViewWalkBenchmark.RANGE_STARTS, cursor.position);
        }
    }

    @Test
    void aThreadStartsInsideTheRangeStarts() {
        final WalkCursor cursor = new WalkCursor();
        cursor.start();
        assertTrue(cursor.position >= 0 && cursor.position < SkipListViewWalkBenchmark.RANGE_STARTS);
    }

    @Test
    void anUnknownImplIsRefusedNamingTheValue() {
        final SkipListViewWalkBenchmark benchmark = new SkipListViewWalkBenchmark();
        benchmark.impl = "other";
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, benchmark::setUp);
        assertTrue(refused.getMessage().contains("other"), refused.getMessage());
    }
}
