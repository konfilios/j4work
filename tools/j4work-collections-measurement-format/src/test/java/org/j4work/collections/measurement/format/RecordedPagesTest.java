package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RecordedPagesTest {

    @Test
    void aRecordedPageKeepsTheThreeDigitFormsAndAnyOtherPageGetsTheCurrentOnes() {
        final PageForm recorded = RecordedPages.formOf("results-2026-11-table-policy");
        final PageForm current = RecordedPages.formOf("results-2026-12-new-experiment");
        assertTrue(RecordedPages.isRecorded("results-2026-11-primitive-maps"));
        assertFalse(RecordedPages.isRecorded("results-2026-12-new-experiment"));
        assertEquals(PageForm.RECORDED, recorded);
        assertEquals(PageForm.CURRENT, current);
        assertEquals("0.957×", recorded.unitOf(Unit.RATIO).format(0.9566));
        assertEquals("0.96×", current.unitOf(Unit.RATIO).format(0.9566));
        assertEquals("56.3 ns", recorded.unitOf(Unit.NANOSECONDS).format(56.3));
        assertEquals("56 ns", current.unitOf(Unit.NANOSECONDS).format(56.3));
        final Unit recordedBytes = recorded.unitOf(Unit.BYTES_PER_ENTRY);
        assertEquals("37.3 B", recordedBytes.format(37.3));
        assertEquals("40.0 B", recordedBytes.format(40));
    }

    @Test
    void theInternalPagesOfThePastAreNotOnThePublicList() {
        assertEquals(19, RecordedPages.stems().size());
    }
}
