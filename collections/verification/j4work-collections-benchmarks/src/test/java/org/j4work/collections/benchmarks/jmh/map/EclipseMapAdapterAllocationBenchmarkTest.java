package org.j4work.collections.benchmarks.jmh.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/**
 * Every benchmark method of the allocation benchmark of the Eclipse map adapters leaves its map as it found it: every
 * key is present with its value, which is the key, and no key was added or lost. A remove-then-put method that does
 * not put back loses a key on its first call, which the sizes and the lookups show.
 */
class EclipseMapAdapterAllocationBenchmarkTest {

    private static final int CALLS = 2_000;
    private static final int ABSENT = -1;

    @Test
    void everyMethodLeavesEveryKeyWithItsValue() {
        final EclipseMapAdapterAllocationBenchmark benchmark = new EclipseMapAdapterAllocationBenchmark();
        benchmark.setUp();
        for (int call = 0; call < CALLS; call++) {
            callEveryIntIntMethod(benchmark);
            callEveryIntObjectMethod(benchmark);
            callEveryObjectObjectMethod(benchmark);
        }
        assertEquals(benchmark.keys.length, benchmark.intInt.size(), "entries of the int-int map");
        assertEquals(benchmark.keys.length, benchmark.intObject.size(), "entries of the int-object map");
        assertEquals(benchmark.keys.length, benchmark.objectObject.size(), "entries of the object-object map");
        for (int index = 0; index < benchmark.keys.length; index++) {
            final int key = benchmark.keys[index];
            assertEquals(key, benchmark.intInt.getIfAbsent(key, ABSENT), "int-int value of key " + key);
            assertSame(benchmark.boxedKeys[index], benchmark.intObject.get(key), "int-object value of key " + key);
            assertSame(benchmark.boxedKeys[index], benchmark.objectObject.get(benchmark.boxedKeys[index]),
                    "object-object value of key " + key);
        }
    }

    private static void callEveryIntIntMethod(EclipseMapAdapterAllocationBenchmark benchmark) {
        assertNotEquals(ABSENT, benchmark.intIntGet(), "intIntGet finds a key");
        assertNotEquals(ABSENT, benchmark.intIntPutOverwrite(), "intIntPutOverwrite");
        assertNotEquals(ABSENT, benchmark.intIntGetIfAbsentPutPresent(), "intIntGetIfAbsentPutPresent");
        assertNotEquals(ABSENT, benchmark.intIntUpdateValue(), "intIntUpdateValue");
        assertNotEquals(ABSENT, benchmark.intIntRemoveThenPut(), "intIntRemoveThenPut");
        assertNotEquals(ABSENT, benchmark.intIntAddToValue(), "intIntAddToValue");
    }

    private static void callEveryIntObjectMethod(EclipseMapAdapterAllocationBenchmark benchmark) {
        assertNotNull(benchmark.intObjectGet(), "intObjectGet");
        assertNotNull(benchmark.intObjectPutOverwrite(), "intObjectPutOverwrite");
        assertNotNull(benchmark.intObjectGetIfAbsentPutPresent(), "intObjectGetIfAbsentPutPresent");
        assertNotNull(benchmark.intObjectUpdateValue(), "intObjectUpdateValue");
        assertNotNull(benchmark.intObjectRemoveThenPut(), "intObjectRemoveThenPut");
    }

    private static void callEveryObjectObjectMethod(EclipseMapAdapterAllocationBenchmark benchmark) {
        assertNotNull(benchmark.objectObjectGet(), "objectObjectGet");
        assertNotNull(benchmark.objectObjectPutOverwrite(), "objectObjectPutOverwrite");
        assertNotNull(benchmark.objectObjectGetIfAbsentPutPresent(), "objectObjectGetIfAbsentPutPresent");
        assertNotNull(benchmark.objectObjectUpdateValue(), "objectObjectUpdateValue");
        assertNotNull(benchmark.objectObjectRemoveThenPut(), "objectObjectRemoveThenPut");
    }
}
