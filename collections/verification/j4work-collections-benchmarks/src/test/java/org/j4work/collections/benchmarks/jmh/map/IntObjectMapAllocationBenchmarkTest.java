package org.j4work.collections.benchmarks.jmh.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/**
 * Every benchmark method of the allocation benchmark of the int-to-object map leaves the map as it found it: every
 * key is present with the very object that was created for it at set-up, and no key was added or lost. A method that
 * removes without putting back loses a key on its first call, which the size and the lookups show.
 */
class IntObjectMapAllocationBenchmarkTest {

    private static final int CALLS = 2_000;

    @Test
    void everyMethodLeavesEveryKeyWithItsValue() {
        final IntObjectMapAllocationBenchmark benchmark = new IntObjectMapAllocationBenchmark();
        benchmark.setUp();
        for (int call = 0; call < CALLS; call++) {
            assertNotNull(benchmark.get(), "get");
            assertNotNull(benchmark.putOverwrite(), "putOverwrite");
            assertNotNull(benchmark.putIfAbsentPresent(), "putIfAbsentPresent");
            assertNotNull(benchmark.replace(), "replace");
            assertNotNull(benchmark.removeThenPut(), "removeThenPut");
            assertNotNull(benchmark.computeIfAbsent(), "computeIfAbsent");
            assertNotNull(benchmark.computeIfPresent(), "computeIfPresent");
            assertNotNull(benchmark.compute(), "compute");
            assertNotNull(benchmark.merge(), "merge");
        }
        assertEquals(benchmark.keys.length, benchmark.map.size(), "entries of the map");
        for (int index = 0; index < benchmark.keys.length; index++) {
            assertSame(benchmark.values[index], benchmark.map.get(benchmark.keys[index]),
                    "the value of key " + benchmark.keys[index]);
            assertEquals(benchmark.keys[index], benchmark.values[index].intValue(), "the value is the key");
        }
    }
}
