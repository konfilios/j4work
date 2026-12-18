package org.j4work.collections.benchmarks.jmh.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.j4work.collections.primitive.map.IntLongMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The collect benchmark, for each arm: every arm returns a map of the same entries, each key mapped to itself as a
 * {@code long}, compared here as a boxed map, and the same map again on a second call.
 */
class PrimitiveCollectBenchmarkTest {

    private static final int SIZE = 10_000;

    private static PrimitiveCollectBenchmark benchmark(String impl) {
        final PrimitiveCollectBenchmark benchmark = new PrimitiveCollectBenchmark();
        benchmark.impl = impl;
        benchmark.size = SIZE;
        benchmark.setUp();
        return benchmark;
    }

    private static Map<Integer, Long> expectedEntries() {
        final Map<Integer, Long> expected = new HashMap<>();
        for (int index = 0; index < SIZE; index++) {
            final int key = index * PrimitiveCollectBenchmark.KEY_STEP;
            expected.put(key, (long) key);
        }
        return expected;
    }

    private static Map<Integer, Long> boxed(Object result) {
        final Map<Integer, Long> entries = new HashMap<>();
        final IntLongMap map = assertInstanceOf(IntLongMap.class, result);
        map.forEach((key, value) -> entries.put(key, value));
        return entries;
    }

    @ParameterizedTest
    @ValueSource(strings = {"jdkToConcurrentMap", "objectCollector", "primitiveCollector", "putLoop"})
    void everyArmReturnsTheSameEntriesTwice(String impl) {
        final PrimitiveCollectBenchmark benchmark = benchmark(impl);
        assertEquals(SIZE, expectedEntries().size());
        for (int call = 0; call < 2; call++) {
            final Object result = benchmark.collectMap();
            if (result instanceof Map) {
                assertEquals(expectedEntries(), result, "collectMap under " + impl);
            } else {
                assertEquals(expectedEntries(), boxed(result), "collectMap under " + impl);
            }
        }
    }

    @Test
    void anUnknownImplIsRefusedNamingTheValue() {
        final PrimitiveCollectBenchmark benchmark = new PrimitiveCollectBenchmark();
        benchmark.impl = "other";
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, benchmark::setUp);
        assertTrue(refused.getMessage().contains("other"), refused.getMessage());
    }
}
