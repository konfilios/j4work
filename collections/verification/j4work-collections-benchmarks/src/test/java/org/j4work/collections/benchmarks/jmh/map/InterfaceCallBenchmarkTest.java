package org.j4work.collections.benchmarks.jmh.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The three methods of the interface-call benchmark, for each arm: the state holds the same content under the class
 * type and the interface type, the interface-typed fields refer to the classes named, and every method finds its key
 * present, returns the value of that key and leaves the size as it was.
 */
class InterfaceCallBenchmarkTest {

    private static InterfaceCallBenchmark benchmark(String impl) {
        final InterfaceCallBenchmark benchmark = new InterfaceCallBenchmark();
        benchmark.impl = impl;
        benchmark.setUp();
        return benchmark;
    }

    @ParameterizedTest
    @ValueSource(strings = {"class", "interface"})
    void theFieldsHoldTheSameContentAndTheInterfaceFieldsReferToTheClasses(String impl) {
        final InterfaceCallBenchmark benchmark = benchmark(impl);
        assertEquals("interface".equals(impl), benchmark.viaInterface);
        assertEquals(InterfaceCallBenchmark.KEYS, benchmark.classMap.size());
        assertEquals(InterfaceCallBenchmark.KEYS, benchmark.classSet.size());
        assertSame(IntObjectConcurrentHashMap.class, benchmark.interfaceMap.getClass());
        assertSame(IntConcurrentHashSet.class, benchmark.interfaceSet.getClass());
        for (int index = 0; index < InterfaceCallBenchmark.KEYS; index++) {
            final int key = benchmark.keys[index];
            assertEquals(index * InterfaceCallBenchmark.KEY_STEP, key);
            assertEquals(index, benchmark.classMap.get(key));
            assertEquals(index, benchmark.interfaceMap.get(key));
            assertTrue(benchmark.classSet.contains(key));
            assertTrue(benchmark.interfaceSet.contains(key));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"class", "interface"})
    void everyMethodFindsItsKeyPresentWalksTheKeysAndKeepsTheSize(String impl) {
        final InterfaceCallBenchmark benchmark = benchmark(impl);
        final KeyCursor getCursor = new KeyCursor();
        final KeyCursor putCursor = new KeyCursor();
        final KeyCursor containsCursor = new KeyCursor();
        getCursor.start();
        putCursor.start();
        containsCursor.start();
        int previousGet = -1;
        int previousPut = -1;
        for (int call = 0; call < 2 * InterfaceCallBenchmark.KEYS; call++) {
            final int got = benchmark.mapGet(getCursor);
            final int replaced = benchmark.mapPut(putCursor);
            assertTrue(benchmark.setContains(containsCursor), "setContains finds its element");
            if (previousGet >= 0) {
                assertEquals((previousGet + 1) % InterfaceCallBenchmark.KEYS, got, "mapGet walks the keys");
                assertEquals((previousPut + 1) % InterfaceCallBenchmark.KEYS, replaced, "mapPut walks the keys");
            }
            previousGet = got;
            previousPut = replaced;
        }
        assertEquals(InterfaceCallBenchmark.KEYS, benchmark.classMap.size());
        assertEquals(InterfaceCallBenchmark.KEYS, benchmark.classSet.size());
    }

    @Test
    void anUnknownImplIsRefusedNamingTheValue() {
        final InterfaceCallBenchmark benchmark = new InterfaceCallBenchmark();
        benchmark.impl = "other";
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, benchmark::setUp);
        assertTrue(refused.getMessage().contains("other"), refused.getMessage());
    }
}
