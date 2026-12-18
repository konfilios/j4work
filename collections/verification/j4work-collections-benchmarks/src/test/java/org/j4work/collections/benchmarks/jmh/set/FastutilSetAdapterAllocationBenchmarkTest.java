package org.j4work.collections.benchmarks.jmh.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Every benchmark method of the allocation benchmark of the fastutil set adapters leaves its set as it found it: every
 * element is present, the object set holds the very objects boxed at set-up, and no element was added or lost. A
 * remove-then-add method that does not add back loses an element on its first call, which the sizes and the lookups
 * show.
 */
class FastutilSetAdapterAllocationBenchmarkTest {

    private static final int CALLS = 2_000;

    @Test
    void everyMethodLeavesEveryElementInPlace() {
        final FastutilSetAdapterAllocationBenchmark benchmark = new FastutilSetAdapterAllocationBenchmark();
        benchmark.setUp();
        for (int call = 0; call < CALLS; call++) {
            assertTrue(benchmark.intContains(), "intContains");
            assertEquals(false, benchmark.intAddPresent(), "intAddPresent answers that nothing was added");
            assertTrue(benchmark.intRemoveThenAdd(), "intRemoveThenAdd removes and adds");
            assertTrue(benchmark.objectContains(), "objectContains");
            assertEquals(false, benchmark.objectAddPresent(), "objectAddPresent answers that nothing was added");
            assertTrue(benchmark.objectRemoveThenAdd(), "objectRemoveThenAdd removes and adds");
            assertNotNull(benchmark.objectGet(), "objectGet");
            assertNotNull(benchmark.objectAddOrGetPresent(), "objectAddOrGetPresent");
            assertNotNull(benchmark.objectRemoveThenAddOrGet(), "objectRemoveThenAddOrGet");
        }
        assertEquals(benchmark.elements.length, benchmark.intSet.size(), "elements of the int set");
        assertEquals(benchmark.elements.length, benchmark.objectSet.size(), "elements of the object set");
        for (int index = 0; index < benchmark.elements.length; index++) {
            assertTrue(benchmark.intSet.contains(benchmark.elements[index]), "the int set holds " + index);
            assertSame(benchmark.boxedElements[index], benchmark.objectSet.get(benchmark.boxedElements[index]),
                    "the object set holds the stored instance of " + index);
        }
    }
}
