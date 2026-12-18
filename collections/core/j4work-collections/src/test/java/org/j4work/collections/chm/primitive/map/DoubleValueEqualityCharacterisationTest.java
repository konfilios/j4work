package org.j4work.collections.chm.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Characterisation of the value comparison of the conditional remove and replace and of the sentinel of the compute
 * family for double values, single-threaded, for the two double maps: values are equal by bit pattern after
 * {@link Double#doubleToLongBits}, so every NaN equals every NaN whatever its payload, and +0.0 differs from -0.0.
 * Written against the code before the comparison was inlined and expected to pass unchanged after it.
 */
class DoubleValueEqualityCharacterisationTest {

    private static final long QUIET_NAN_PAYLOAD_ONE = 0x7ff8000000000001L;
    private static final long QUIET_NAN_PAYLOAD_TWO = 0x7ff8000000000002L;
    private static final long NEGATIVE_NAN = 0xfff8000000000000L;
    private static final double NAN_ONE = Double.longBitsToDouble(QUIET_NAN_PAYLOAD_ONE);
    private static final double NAN_TWO = Double.longBitsToDouble(QUIET_NAN_PAYLOAD_TWO);
    private static final double NAN_NEGATIVE = Double.longBitsToDouble(NEGATIVE_NAN);
    private static final double ABSENT = -1.0;

    private static boolean sameBits(double first, double second) {
        return Double.doubleToLongBits(first) == Double.doubleToLongBits(second);
    }

    @Test
    void theNanValuesAreDifferentRawBitPatternsButEqualValues() {
        assertTrue(Double.isNaN(NAN_ONE));
        assertTrue(Double.isNaN(NAN_TWO));
        assertTrue(Double.isNaN(NAN_NEGATIVE));
        assertEquals(Double.doubleToLongBits(NAN_ONE), Double.doubleToLongBits(NAN_TWO));
        assertEquals(Double.doubleToLongBits(NAN_ONE), Double.doubleToLongBits(NAN_NEGATIVE));
    }

    // ---- IntDouble ----

    @Test
    void intKeyedConditionalRemoveComparesByBitPattern() {
        final IntDoubleConcurrentHashMap map = new IntDoubleConcurrentHashMap();
        map.put(1, NAN_ONE);
        assertFalse(map.remove(1, 1.0));
        assertTrue(map.remove(1, NAN_TWO));
        assertFalse(map.containsKey(1));
        map.put(2, NAN_ONE);
        assertTrue(map.remove(2, NAN_NEGATIVE));
        map.put(3, 0.0);
        assertFalse(map.remove(3, -0.0));
        assertTrue(map.containsKey(3));
        assertTrue(map.remove(3, 0.0));
        map.put(4, -0.0);
        assertFalse(map.remove(4, 0.0));
        assertTrue(map.remove(4, -0.0));
        assertFalse(map.remove(5, 0.0)); // absent key
        assertEquals(0, map.size());
    }

    @Test
    void intKeyedConditionalReplaceComparesByBitPattern() {
        final IntDoubleConcurrentHashMap map = new IntDoubleConcurrentHashMap();
        map.put(1, NAN_ONE);
        assertFalse(map.replace(1, 0.0, 2.0));
        assertTrue(map.replace(1, NAN_TWO, 2.0));
        assertEquals(2.0, map.getOrDefault(1, ABSENT));
        map.put(2, 0.0);
        assertFalse(map.replace(2, -0.0, 5.0));
        assertTrue(sameBits(0.0, map.getOrDefault(2, ABSENT)));
        assertTrue(map.replace(2, 0.0, -0.0));
        assertTrue(sameBits(-0.0, map.getOrDefault(2, ABSENT)));
        assertTrue(map.replace(2, -0.0, NAN_ONE));
        assertTrue(map.replace(2, NAN_NEGATIVE, 4.0));
        assertEquals(4.0, map.getOrDefault(2, ABSENT));
        assertFalse(map.replace(9, 0.0, 1.0)); // absent key
        assertEquals(2, map.size());
    }

    @Test
    void intKeyedSentinelOfTheComputeFamilyComparesByBitPattern() {
        final IntDoubleConcurrentHashMap map = new IntDoubleConcurrentHashMap();
        map.put(1, 2.0);
        // a NaN of another payload is the sentinel: the mapping is removed, the result is the sentinel given
        assertTrue(sameBits(NAN_ONE, map.compute(1, NAN_ONE, (key, old) -> NAN_TWO)));
        assertFalse(map.containsKey(1));
        map.put(2, 2.0);
        // 0.0 is not the sentinel -0.0: the mapping is kept with 0.0
        assertTrue(sameBits(0.0, map.compute(2, -0.0, (key, old) -> 0.0)));
        assertTrue(sameBits(0.0, map.getOrDefault(2, ABSENT)));
        assertTrue(sameBits(-0.0, map.compute(2, -0.0, (key, old) -> -0.0)));
        assertFalse(map.containsKey(2));
        map.put(3, 2.0);
        assertTrue(sameBits(NAN_ONE, map.computeIfPresent(3, NAN_ONE, (key, old) -> NAN_NEGATIVE)));
        assertFalse(map.containsKey(3));
        map.put(4, 2.0);
        assertTrue(sameBits(0.0, map.computeIfPresent(4, -0.0, (key, old) -> 0.0)));
        assertTrue(map.containsKey(4));
        // an absent key: the function gets the sentinel, a result equal to it makes no mapping
        assertTrue(sameBits(NAN_ONE, map.compute(5, NAN_ONE, (key, old) -> {
            assertTrue(sameBits(NAN_ONE, old));
            return NAN_TWO;
        })));
        assertFalse(map.containsKey(5));
        assertEquals(1, map.size());
    }

    // ---- LongDouble ----

    @Test
    void longKeyedConditionalRemoveComparesByBitPattern() {
        final LongDoubleConcurrentHashMap map = new LongDoubleConcurrentHashMap();
        map.put(1L, NAN_ONE);
        assertFalse(map.remove(1L, 1.0));
        assertTrue(map.remove(1L, NAN_TWO));
        assertFalse(map.containsKey(1L));
        map.put(2L, NAN_ONE);
        assertTrue(map.remove(2L, NAN_NEGATIVE));
        map.put(3L, 0.0);
        assertFalse(map.remove(3L, -0.0));
        assertTrue(map.containsKey(3L));
        assertTrue(map.remove(3L, 0.0));
        map.put(4L, -0.0);
        assertFalse(map.remove(4L, 0.0));
        assertTrue(map.remove(4L, -0.0));
        assertFalse(map.remove(5L, 0.0));
        assertEquals(0L, map.mappingCount());
    }

    @Test
    void longKeyedConditionalReplaceComparesByBitPattern() {
        final LongDoubleConcurrentHashMap map = new LongDoubleConcurrentHashMap();
        map.put(1L, NAN_ONE);
        assertFalse(map.replace(1L, 0.0, 2.0));
        assertTrue(map.replace(1L, NAN_TWO, 2.0));
        assertEquals(2.0, map.getOrDefault(1L, ABSENT));
        map.put(2L, 0.0);
        assertFalse(map.replace(2L, -0.0, 5.0));
        assertTrue(sameBits(0.0, map.getOrDefault(2L, ABSENT)));
        assertTrue(map.replace(2L, 0.0, -0.0));
        assertTrue(sameBits(-0.0, map.getOrDefault(2L, ABSENT)));
        assertTrue(map.replace(2L, -0.0, NAN_ONE));
        assertTrue(map.replace(2L, NAN_NEGATIVE, 4.0));
        assertEquals(4.0, map.getOrDefault(2L, ABSENT));
        assertFalse(map.replace(9L, 0.0, 1.0));
        assertEquals(2L, map.mappingCount());
    }

    @Test
    void longKeyedSentinelOfTheComputeFamilyComparesByBitPattern() {
        final LongDoubleConcurrentHashMap map = new LongDoubleConcurrentHashMap();
        map.put(1L, 2.0);
        assertTrue(sameBits(NAN_ONE, map.compute(1L, NAN_ONE, (key, old) -> NAN_TWO)));
        assertFalse(map.containsKey(1L));
        map.put(2L, 2.0);
        assertTrue(sameBits(0.0, map.compute(2L, -0.0, (key, old) -> 0.0)));
        assertTrue(sameBits(0.0, map.getOrDefault(2L, ABSENT)));
        assertTrue(sameBits(-0.0, map.compute(2L, -0.0, (key, old) -> -0.0)));
        assertFalse(map.containsKey(2L));
        map.put(3L, 2.0);
        assertTrue(sameBits(NAN_ONE, map.computeIfPresent(3L, NAN_ONE, (key, old) -> NAN_NEGATIVE)));
        assertFalse(map.containsKey(3L));
        map.put(4L, 2.0);
        assertTrue(sameBits(0.0, map.computeIfPresent(4L, -0.0, (key, old) -> 0.0)));
        assertTrue(map.containsKey(4L));
        assertTrue(sameBits(NAN_ONE, map.compute(5L, NAN_ONE, (key, old) -> {
            assertTrue(sameBits(NAN_ONE, old));
            return NAN_TWO;
        })));
        assertFalse(map.containsKey(5L));
        assertEquals(1L, map.mappingCount());
    }
}
