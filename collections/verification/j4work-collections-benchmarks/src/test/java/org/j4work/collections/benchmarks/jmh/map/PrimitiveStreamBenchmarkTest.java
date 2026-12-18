package org.j4work.collections.benchmarks.jmh.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Spliterator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The four methods of the primitive-stream benchmark, for each arm: every arm returns the same sum, the sum
 * computed here from the definition of the contents, and the same sum again on a second call.
 */
class PrimitiveStreamBenchmarkTest {

    private static final int SIZE = 5_000;

    private static PrimitiveStreamBenchmark benchmark(String impl) {
        final PrimitiveStreamBenchmark benchmark = new PrimitiveStreamBenchmark();
        benchmark.impl = impl;
        benchmark.size = SIZE;
        benchmark.setUp();
        return benchmark;
    }

    private static long expectedKeySum() {
        long sum = 0;
        for (int index = 0; index < SIZE; index++) {
            sum += index * PrimitiveStreamBenchmark.KEY_STEP;
        }
        return sum;
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "iterator", "forEach", "directSpliterator", "spliterator", "streamForEach", "stream", "parallelStream"})
    void everyArmReturnsTheSameSumTwice(String impl) {
        final PrimitiveStreamBenchmark benchmark = benchmark(impl);
        assertEquals(SIZE, benchmark.set.size());
        assertEquals(SIZE, benchmark.map.size());
        final double expectedValueSum = (double) SIZE * (SIZE - 1) / 2;
        for (int call = 0; call < 2; call++) {
            assertEquals(expectedKeySum(), benchmark.setSum(), "setSum under " + impl);
            assertEquals(expectedKeySum(), benchmark.mapKeySum(), "mapKeySum under " + impl);
            assertEquals(expectedKeySum(), benchmark.jdkSetSum(), "jdkSetSum under " + impl);
            assertEquals(expectedValueSum, benchmark.mapValueSum(), "mapValueSum under " + impl);
        }
    }

    @Test
    void theStreamOfASetHandsOutItsSourceSpliteratorAsAnIntSpliterator() {
        final PrimitiveStreamBenchmark benchmark = benchmark("spliterator");
        assertInstanceOf(Spliterator.OfInt.class, benchmark.set.stream().spliterator());
        assertInstanceOf(Spliterator.OfInt.class, benchmark.map.keyStream().spliterator());
        assertInstanceOf(Spliterator.OfDouble.class, benchmark.map.valueStream().spliterator());
        assertEquals(expectedKeySum(), benchmark.setSum());
    }

    @Test
    void theSetHandsOutItsElementSpliteratorAsAnIntSpliterator() {
        final PrimitiveStreamBenchmark benchmark = benchmark("directSpliterator");
        assertInstanceOf(Spliterator.OfInt.class, benchmark.set.elementSpliterator());
        assertEquals(expectedKeySum(), benchmark.setSum());
    }

    @Test
    void anUnknownImplIsRefusedNamingTheValue() {
        final PrimitiveStreamBenchmark benchmark = new PrimitiveStreamBenchmark();
        benchmark.impl = "other";
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, benchmark::setUp);
        assertTrue(refused.getMessage().contains("other"), refused.getMessage());
    }
}
