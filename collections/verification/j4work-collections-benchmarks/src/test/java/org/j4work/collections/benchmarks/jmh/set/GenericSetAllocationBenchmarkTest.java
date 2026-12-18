package org.j4work.collections.benchmarks.jmh.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Every benchmark method of the allocation benchmark of the generic set leaves the sets as it found them: every
 * element is present, as the very object that was boxed at set-up, and no element was added or lost. A method that
 * removes without adding back loses an element on its first call, which the size and the lookups show.
 */
class GenericSetAllocationBenchmarkTest {

    private static final int CALLS = 2_000;

    @Test
    void everyMethodLeavesEveryElementInPlace() {
        final GenericSetAllocationBenchmark benchmark = new GenericSetAllocationBenchmark();
        benchmark.setUp();
        for (int call = 0; call < CALLS; call++) {
            assertTrue(benchmark.containsPresent(), "containsPresent");
            assertEquals(false, benchmark.addPresent(), "addPresent answers that nothing was added");
            assertTrue(benchmark.removeThenAdd(), "removeThenAdd removes and adds");
            assertNotNull(benchmark.findPresent(), "findPresent");
            assertNotNull(benchmark.addOrGetPresent(), "addOrGetPresent");
            assertNotNull(benchmark.removeAndGetThenAdd(), "removeAndGetThenAdd");
        }
        assertEquals(benchmark.elements.length, benchmark.set.size(), "elements of the set");
        assertEquals(benchmark.elements.length, benchmark.stored.size(), "elements of the stored-instance set");
        for (final Integer element : benchmark.elements) {
            assertTrue(benchmark.set.contains(element), "the set holds " + element);
            assertSame(element, benchmark.stored.findElement(element), "the stored-instance set holds " + element);
        }
    }
}
