package org.j4work.collections.chm.internal.table;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Whether a thread may join a resize is decided from the value of {@code sizeControl} alone: the resizer count in its
 * low bits. The truth table is the one it was when the stamp of the table length was compared, for a matching stamp,
 * and it does not change with the stamp.
 */
class SizeControlTest {

    private static final int[] LENGTHS = {1, 2, 4, 16, 1024, 1 << 20, 1 << 30};

    @Test
    void aResizeIsFullAtTheMaximumNumberOfResizersAndWhenOnlyTheFinisherIsLeft() {
        for (int length : LENGTHS) {
            final int stamp = SizeControl.shiftedResizeStamp(length);
            assertTrue(SizeControl.isResizeFull(stamp + SizeControl.MAX_RESIZERS), "length " + length);
            assertTrue(SizeControl.isResizeFull(stamp + SizeControl.LAST_RESIZER_OFFSET), "length " + length);
        }
    }

    @Test
    void aResizeWithRoomForAnotherResizerIsNotFull() {
        for (int length : LENGTHS) {
            final int stamp = SizeControl.shiftedResizeStamp(length);
            assertFalse(SizeControl.isResizeFull(SizeControl.firstResizerValue(length)), "length " + length);
            assertFalse(SizeControl.isResizeFull(stamp + SizeControl.FIRST_RESIZER_OFFSET + 1), "length " + length);
            assertFalse(SizeControl.isResizeFull(stamp + SizeControl.MAX_RESIZERS - 1), "length " + length);
        }
    }

    @Test
    void theAnswerDoesNotDependOnTheStampSoAValueLeftByAnotherLengthIsReadByItsCount() {
        for (int length : LENGTHS) {
            for (int count = SizeControl.LAST_RESIZER_OFFSET; count <= SizeControl.MAX_RESIZERS; count++) {
                final boolean full = count == SizeControl.LAST_RESIZER_OFFSET || count == SizeControl.MAX_RESIZERS;
                assertEquals(full, SizeControl.isResizeFull(SizeControl.shiftedResizeStamp(length) + count),
                        "length " + length + " count " + count);
            }
        }
    }

    @Test
    void aValueThatIsNotAResizingValueIsNeverJoinable() {
        assertTrue(SizeControl.isResizeFull(SizeControl.SIZE_CONTROL_INITIALIZING), "exclusive");
        assertTrue(SizeControl.isResizeFull(0));
        assertTrue(SizeControl.isResizeFull(1), "a threshold of 1 has the low bits of a finisher but is steady");
        assertTrue(SizeControl.isResizeFull(12));
        assertTrue(SizeControl.isResizeFull(SizeControl.MAX_RESIZERS), "a steady threshold equal to the maximum count");
        assertTrue(SizeControl.isResizeFull(Integer.MAX_VALUE), "the poisoned value");
    }
}
