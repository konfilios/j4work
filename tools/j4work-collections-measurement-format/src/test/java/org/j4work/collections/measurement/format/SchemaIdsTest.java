package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * The schema ids, pinned to the strings of the committed data files.
 */
class SchemaIdsTest {

    @Test
    void theIdsAreThoseOfTheCommittedFiles() {
        assertEquals("j4work-collections-time-raw-1", SchemaIds.TIME_RAW);
        assertEquals("j4work-collections-time-scorecard-1", SchemaIds.TIME_SCORECARD);
        assertEquals("j4work-collections-space-scorecard-6", SchemaIds.SPACE_SCORECARD);
        assertEquals("j4work-collections-space-pass-1", SchemaIds.SPACE_PASS);
        assertEquals("j4work-collections-space-scorecard-7", SchemaIds.SPACE_SCORECARD_MEASURED);
        assertEquals("j4work-collections-footprint-2", SchemaIds.FOOTPRINT);
        assertEquals("j4work-collections-narrowing-audit-1", SchemaIds.NARROWING_AUDIT);
        assertEquals("j4work-collections-results-transcription-1", SchemaIds.RESULTS_TRANSCRIPTION);
    }

    @Test
    void theOperationGroupKeyKeepsTheNameTheCommittedRawFilesUse() {
        assertEquals("tranche", SchemaIds.OPERATION_GROUP_KEY);
    }
}
