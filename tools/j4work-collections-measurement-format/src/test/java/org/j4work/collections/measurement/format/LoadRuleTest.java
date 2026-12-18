package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * The bounds and the sentence of the load rule, pinned to the values the committed pages print.
 */
class LoadRuleTest {

    @Test
    void theBoundsAreThoseOfTheRecordedRuns() {
        assertEquals(1.0, LoadRule.QUIET_LOAD_BEFORE);
        assertEquals(1.5, LoadRule.FOREIGN_LOAD_ALLOWANCE);
    }

    @Test
    void theSentenceIsTheOneThePagesPrint() {
        assertEquals("A segment is assessed when the one-minute load before it is at most 1.0 and its highest load "
                + "and its load after are at most its own threads plus 1.5, where the own threads are the most that "
                + "run at once for a cell of the segment file, so that a tail scenario counts its untimed writers and "
                + "its snapshotter as well, and a load before above 1.0 makes the segment not assessed even though "
                + "it can be the previous segment's own decaying load, which the recorded readings cannot tell apart "
                + "from another program.", LoadRule.ASSESSED_RULE);
    }
}
