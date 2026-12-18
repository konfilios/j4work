package org.j4work.collections.chm.generic.set;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * {@code elementCount()} of {@link ObjectConcurrentHashSet} is {@code size()} as a long, and never negative.
 */
public class ElementCountTest {

    private static final int ELEMENTS = 100;

    @Test
    public void elementCountIsTheSizeAsALongForSmallSets() {
        final ObjectConcurrentHashSet<Integer> set = new ObjectConcurrentHashSet<>();
        assertEquals(0L, set.elementCount());
        for (int element = 0; element < ELEMENTS; element++) {
            set.add(element);
            assertEquals("after adding " + element, (long) set.size(), set.elementCount());
        }
        set.remove(0);
        assertEquals((long) set.size(), set.elementCount());
        set.clear();
        assertEquals(0L, set.elementCount());
    }
}
