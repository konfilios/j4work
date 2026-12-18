package org.j4work.collections.chm.internal.table;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * The count of a table is a {@code long} that can be transiently negative, and a layer's {@code size()} is an
 * {@code int}: the conversion saturates at zero and at {@link Integer#MAX_VALUE} and is exact in between.
 */
class CountAsIntTest {

    @Test
    void aNegativeCountIsZero() {
        assertEquals(0, ConcurrentHashTable.countAsInt(-1L));
        assertEquals(0, ConcurrentHashTable.countAsInt(Long.MIN_VALUE));
    }

    @Test
    void aCountInRangeIsUnchanged() {
        assertEquals(0, ConcurrentHashTable.countAsInt(0L));
        assertEquals(12_345, ConcurrentHashTable.countAsInt(12_345L));
        assertEquals(Integer.MAX_VALUE, ConcurrentHashTable.countAsInt(Integer.MAX_VALUE));
    }

    @Test
    void aCountAboveTheIntRangeIsTheLargestInt() {
        assertEquals(Integer.MAX_VALUE, ConcurrentHashTable.countAsInt(Integer.MAX_VALUE + 1L));
        assertEquals(Integer.MAX_VALUE, ConcurrentHashTable.countAsInt(Long.MAX_VALUE));
    }
}
