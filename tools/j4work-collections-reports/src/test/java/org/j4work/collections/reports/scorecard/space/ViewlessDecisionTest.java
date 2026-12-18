package org.j4work.collections.reports.scorecard.space;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * The decision rule of the viewless map: a word saved at EMPTY and a tenth of the structure bytes of the SMALL-policy
 * map at ONE.
 */
class ViewlessDecisionTest {

    @Test
    void theRuleIsMetOnlyWhenTheInstanceLosesAWordAndTheSavingIsATenthOfTheSmallMapStructureAtOne() {
        final ViewlessDecision met = new ViewlessDecision(64, 48, 160);

        assertEquals(16, met.saved());
        assertTrue(met.savesAWord());
        assertTrue(met.savesEnough());
        assertTrue(met.met());
    }

    @Test
    void theMeasuredNumbersOfTheSmallPolicyPageMeetTheRule() {
        // 64 -> 48 at EMPTY is 16 saved; the SMALL-policy map at ONE has 120 structure bytes: 16 / 120 = 13.3%
        final ViewlessDecision measured = new ViewlessDecision(64, 48, 120);

        assertEquals(16, measured.saved());
        assertEquals(0.1333, measured.share(), 0.0001);
        assertTrue(measured.met());
    }

    @Test
    void aSavingBelowATenthDoesNotMeetTheRuleEvenWhenItIsAWord() {
        final ViewlessDecision small = new ViewlessDecision(64, 56, 160);

        assertEquals(8, small.saved());
        assertTrue(small.savesAWord());
        assertFalse(small.savesEnough());
        assertFalse(small.met());
    }

    @Test
    void aTenthExactlyMeetsTheShareAndNoSavingNeverMeetsTheRule() {
        assertTrue(new ViewlessDecision(64, 56, 80).savesEnough(), "8 of 80 is exactly a tenth");
        assertFalse(new ViewlessDecision(64, 56, 81).savesEnough(), "8 of 81 is below a tenth");
        final ViewlessDecision none = new ViewlessDecision(64, 64, 8);
        assertFalse(none.savesAWord());
        assertFalse(none.met(), "no saving at EMPTY fails the rule whatever the share");
    }
}
