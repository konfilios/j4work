package org.j4work.collections.chm.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Characterisation of what a user function of the compute family does to the map it runs in, written against the
 * code before the locked regions of the compute family were rewritten and expected to pass unchanged
 * after it. Each case was derived by reading the code, not by running it; the first run decides. Keys 1, 17 and 33
 * share bucket 1 in the default table of 16 (the same arrangement as the {@code computeIfAbsent} case of
 * {@link LongDoubleConcurrentHashMapDifferentialTest}).
 *
 * <p>Two outcomes are pinned. A function that grows the chain an absent key is about to be appended to is detected
 * and fails with {@link IllegalStateException}, and a function of an empty bucket that updates the map fails the same
 * way. A function that changes the map while the key is present is NOT detected: the function's changes stay and the
 * result is stored in the node found before the function ran, even if that node is no longer linked.
 */
class LongDoubleReentrancyCharacterisationTest {

    private static final double ABSENT = -1.0;
    private static final int FIRST = 1;
    private static final int SECOND = 17;
    private static final int THIRD = 33;

    private final LongDoubleConcurrentHashMap actual = new LongDoubleConcurrentHashMap();

    private void chainOfThree() {
        actual.put(FIRST, 10);
        actual.put(SECOND, 20);
        actual.put(THIRD, 30);
    }

    // ---- recursive update: an absent key, the function grows the chain or fills the empty bucket ----

    @Test
    void updateValueAndComputeOfAnEmptyBucketRejectAnUpdateFromTheFunction() {
        assertThrows(IllegalStateException.class, () -> actual.updateValue(0, 0, (key, old) -> {
            actual.putIfAbsent(0, 1);
            return 1;
        }));
        assertFalse(actual.containsKey(0));
        assertThrows(IllegalStateException.class, () -> actual.compute(0, ABSENT, (key, old) -> {
            actual.putIfAbsent(0, 1);
            return 1;
        }));
        assertFalse(actual.containsKey(0));
        actual.put(0, 5);
        assertEquals(5, actual.getOrDefault(0, ABSENT));
    }

    @Test
    void updateValueOfAnAbsentKeyRejectsAFunctionThatGrowsTheChain() {
        actual.put(FIRST, 10);
        assertThrows(IllegalStateException.class, () -> actual.updateValue(SECOND, 0, (key, old) -> {
            actual.put(THIRD, 1);
            return 1;
        }));
        assertFalse(actual.containsKey(SECOND));
        assertTrue(actual.containsKey(THIRD)); // what the function did stays
        assertEquals(2, actual.mappingCount());
    }

    @Test
    void computeOfAnAbsentKeyRejectsAFunctionThatGrowsTheChain() {
        actual.put(FIRST, 10);
        assertThrows(IllegalStateException.class, () -> actual.compute(SECOND, ABSENT, (key, old) -> {
            actual.put(THIRD, 1);
            return 1;
        }));
        assertFalse(actual.containsKey(SECOND));
        assertTrue(actual.containsKey(THIRD));
        assertEquals(2, actual.mappingCount());
    }

    // ---- no detection: the key is present, so nothing is appended after the function ----

    @Test
    void mergeOfAPresentKeyAcceptsAFunctionThatGrowsTheChain() {
        actual.put(FIRST, 10);
        assertEquals(15, actual.merge(FIRST, 5, (old, given) -> {
            actual.put(SECOND, 2);
            return old + given;
        }));
        assertEquals(15, actual.getOrDefault(FIRST, ABSENT));
        assertEquals(2, actual.getOrDefault(SECOND, ABSENT));
        assertEquals(2, actual.mappingCount());
    }

    @Test
    void computeIfPresentAndComputeOfAPresentKeyAcceptAFunctionThatGrowsTheChain() {
        actual.put(FIRST, 10);
        assertEquals(9, actual.computeIfPresent(FIRST, ABSENT, (key, old) -> {
            actual.put(SECOND, 2);
            return 9;
        }));
        assertEquals(9, actual.getOrDefault(FIRST, ABSENT));
        assertEquals(2, actual.getOrDefault(SECOND, ABSENT));
        assertEquals(8, actual.compute(FIRST, ABSENT, (key, old) -> {
            actual.put(THIRD, 3);
            return 8;
        }));
        assertEquals(8, actual.getOrDefault(FIRST, ABSENT));
        assertEquals(3, actual.getOrDefault(THIRD, ABSENT));
        assertEquals(3, actual.mappingCount());
    }

    @Test
    void updateValueOfAPresentKeyAcceptsAFunctionThatGrowsTheChain() {
        actual.put(FIRST, 10);
        assertEquals(7, actual.updateValue(FIRST, 0, (key, old) -> {
            actual.put(SECOND, 2);
            return 7;
        }));
        assertEquals(7, actual.getOrDefault(FIRST, ABSENT));
        assertEquals(2, actual.getOrDefault(SECOND, ABSENT));
    }

    // ---- a function that removes or changes keys of its own bucket ----

    @Test
    void aFunctionThatRemovesALaterNodeBeforeTheNodeIsRemovedLeavesTheChainConsistent() {
        chainOfThree();
        assertEquals(ABSENT, actual.compute(SECOND, ABSENT, (key, old) -> {
            actual.remove(THIRD);
            return ABSENT;
        }));
        assertTrue(actual.containsKey(FIRST));
        assertFalse(actual.containsKey(SECOND));
        assertFalse(actual.containsKey(THIRD));
        assertEquals(1, actual.mappingCount());
    }

    @Test
    void aFunctionThatRemovesItsOwnKeyAndReturnsTheSentinelFailsWithANullPointerException() {
        chainOfThree();
        final NullPointerException thrown = assertThrows(NullPointerException.class,
                () -> actual.compute(SECOND, ABSENT, (key, old) -> {
                    actual.remove(SECOND);
                    return ABSENT;
                }));
        assertEquals("the node is in the chain", thrown.getMessage());
        assertTrue(actual.containsKey(FIRST));
        assertFalse(actual.containsKey(SECOND));
        assertTrue(actual.containsKey(THIRD));
        assertEquals(2, actual.mappingCount()); // the function's removal counted, the failed one did not
        actual.put(SECOND, 1); // the bucket is usable
        assertEquals(1, actual.getOrDefault(SECOND, ABSENT));
        final NullPointerException again = assertThrows(NullPointerException.class,
                () -> actual.computeIfPresent(SECOND, ABSENT, (key, old) -> {
                    actual.remove(SECOND);
                    return ABSENT;
                }));
        assertEquals("the node is in the chain", again.getMessage());
    }

    @Test
    void aFunctionThatRemovesItsOwnKeyAndReturnsAValueDoesNotRestoreIt() {
        chainOfThree();
        assertEquals(5, actual.computeIfPresent(SECOND, ABSENT, (key, old) -> {
            actual.remove(SECOND);
            return 5;
        }));
        assertFalse(actual.containsKey(SECOND));
        assertTrue(actual.containsKey(FIRST));
        assertTrue(actual.containsKey(THIRD));
        assertEquals(2, actual.mappingCount());
    }

    @Test
    void theResultOfTheFunctionOverwritesAValueTheFunctionPutForItsOwnKey() {
        chainOfThree();
        assertEquals(4, actual.compute(SECOND, ABSENT, (key, old) -> {
            actual.put(SECOND, 9);
            return 4;
        }));
        assertEquals(4, actual.getOrDefault(SECOND, ABSENT));
        assertEquals(4, actual.computeIfPresent(SECOND, ABSENT, (key, old) -> {
            actual.put(THIRD, 8);
            return 4;
        }));
        assertEquals(4, actual.getOrDefault(SECOND, ABSENT));
        assertEquals(8, actual.getOrDefault(THIRD, ABSENT));
        assertEquals(3, actual.mappingCount());
    }
}
