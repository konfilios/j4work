package org.j4work.collections.benchmarks.jmh.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The stream-sum benchmark, for each arm: every arm returns the sum computed here from the definition of the
 * contents, and the same sum again on a second call.
 */
class PrimitiveStreamSumBenchmarkTest {

    private static final int SIZE = 10_000;

    private static PrimitiveStreamSumBenchmark benchmark(String impl) {
        final PrimitiveStreamSumBenchmark benchmark = new PrimitiveStreamSumBenchmark();
        benchmark.impl = impl;
        benchmark.size = SIZE;
        benchmark.setUp();
        return benchmark;
    }

    private static long expectedSum() {
        long sum = 0;
        for (int index = 0; index < SIZE; index++) {
            sum += index * PrimitiveStreamSumBenchmark.KEY_STEP;
        }
        return sum;
    }

    @ParameterizedTest
    @ValueSource(strings = {"jdkBoxed", "primitive"})
    void everyArmReturnsTheSameSumTwice(String impl) {
        final PrimitiveStreamSumBenchmark benchmark = benchmark(impl);
        assertEquals(SIZE, benchmark.jdkSet.size());
        assertEquals(SIZE, benchmark.primitiveSet.size());
        for (int call = 0; call < 2; call++) {
            assertEquals(expectedSum(), benchmark.streamSum(), "streamSum under " + impl);
        }
    }

    @Test
    void anUnknownImplIsRefusedNamingTheValue() {
        final PrimitiveStreamSumBenchmark benchmark = new PrimitiveStreamSumBenchmark();
        benchmark.impl = "other";
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, benchmark::setUp);
        assertTrue(refused.getMessage().contains("other"), refused.getMessage());
    }
}
