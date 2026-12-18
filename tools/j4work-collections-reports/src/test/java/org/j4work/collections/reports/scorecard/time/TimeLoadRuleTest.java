package org.j4work.collections.reports.scorecard.time;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.j4work.collections.measurement.format.LoadRule;
import org.j4work.collections.measurement.format.MiniJson;
import org.j4work.collections.measurement.format.TailScenario;
import org.j4work.collections.measurement.format.TimeCell;
import org.j4work.collections.measurement.format.TimeSegments;
import org.junit.jupiter.api.Test;

/**
 * The load rule of the time scorecard: the own threads of a segment file and the bounds of each clause.
 */
class TimeLoadRuleTest {

    private static TimeCell cell(String operation, int threads) {
        return new TimeCell("row", "OBJECT", "LARGE", operation, threads);
    }

    @Test
    void theOwnThreadsOfAPlainSegmentAreItsThreadCount() {
        assertEquals(1, TimeScorecardMerge.ownThreads(List.of(cell("getHit", 1), cell("tailGrowth", 1))));
        assertEquals(4, TimeScorecardMerge.ownThreads(List.of(cell("getHit", 4))));
    }

    @Test
    void theOwnThreadsOfAnUnderSnapshotsFileCountTheSnapshotterAndOfA4WFileTheWritersToo() {
        assertEquals(2, TimeScorecardMerge.ownThreads(List.of(cell("tailChurnUnderSnapshots", 1))));
        assertEquals(5, TimeScorecardMerge.ownThreads(List.of(cell("tailChurnUnderSnapshots4W", 1))));
        assertEquals(5, TimeScorecardMerge.ownThreads(List.of(cell("tailGrowth", 1),
                cell("tailChurnUnderSnapshots", 1), cell("tailChurnUnderSnapshots4W", 1))),
                "the largest of the cells the file answers for");
    }

    @Test
    void theCompanionThreadsOfEachTailScenarioAreItsWritersAndItsSnapshotter() {
        assertEquals(0, TailScenario.GROWTH.companionThreads());
        assertEquals(0, TailScenario.STEADY_LOOKUP.companionThreads());
        assertEquals(0, TailScenario.STEADY_CHURN.companionThreads());
        assertEquals(1, TailScenario.GROWTH_UNDER_SNAPSHOTS.companionThreads());
        assertEquals(1, TailScenario.CHURN_UNDER_SNAPSHOTS.companionThreads());
        assertEquals(4, TailScenario.CHURN_UNDER_SNAPSHOTS_4W.companionThreads());
    }

    @Test
    void aSegmentWithNoCellHasNoOwnThreads() {
        assertEquals(0, TimeScorecardMerge.ownThreads(List.of()));
    }

    @Test
    void theLoadBeforeIsAssessedUpToOneAndNotAbove() {
        for (final int own : new int[] {1, 4, 5}) {
            assertTrue(TimeScorecardMerge.assessed(1.0, 0.5, 0.5, own), "1.0 before, own " + own);
            assertFalse(TimeScorecardMerge.assessed(1.01, 0.5, 0.5, own), "1.01 before, own " + own);
        }
    }

    @Test
    void theHighestLoadAndTheLoadAfterAreAssessedUpToTheOwnThreadsPlusOneAndAHalf() {
        for (final int own : new int[] {1, 4, 5}) {
            final double limit = own + 1.5;
            assertTrue(TimeScorecardMerge.assessed(0.5, limit, limit, own), "at the limit, own " + own);
            assertFalse(TimeScorecardMerge.assessed(0.5, 0.5, limit + 0.01, own),
                    "the highest load just above, own " + own);
            assertFalse(TimeScorecardMerge.assessed(0.5, limit + 0.01, 0.5, own),
                    "the load after just above, own " + own);
        }
    }

    @Test
    void aFourThreadSegmentIsNotFailedByItsOwnThreads() {
        assertTrue(TimeScorecardMerge.assessed(0.9, 4.2, 5.5, 4));
        assertFalse(TimeScorecardMerge.assessed(0.9, 4.2, 5.5, 1), "the same load is foreign load at one thread");
    }

    @Test
    void anUnknownReadingIsNotAssessed() {
        assertFalse(TimeScorecardMerge.assessed(null, 0.5, 0.5, 1));
        assertFalse(TimeScorecardMerge.assessed(0.5, null, 0.5, 1));
        assertFalse(TimeScorecardMerge.assessed(0.5, 0.5, null, 1));
        assertFalse(TimeScorecardMerge.assessed(Double.NaN, 0.5, 0.5, 1));
        assertFalse(TimeScorecardMerge.assessed(0.5, Double.NaN, 0.5, 1));
        assertFalse(TimeScorecardMerge.assessed(0.5, 0.5, Double.NaN, 1));
        assertFalse(TimeScorecardMerge.assessed("0.5", 0.5, 0.5, 1), "not a number");
    }

    @Test
    void theMergedSegmentDocumentsCarryTheirOwnThreadsBeforeTheAssessedField() throws IOException {
        final TimeView view = new TimeView(MiniJson.parse(MiniJson.write(
                TimeScorecardMerge.merge(TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED)))));

        for (final Map<?, ?> segment : view.segments()) {
            final String id = String.valueOf(segment.get("segment"));
            final int expected = TimeScorecardMerge.ownThreads(TimeSegments.byId(id, true, 2).cells());
            assertEquals((long) expected, ((Number) segment.get("ownThreads")).longValue(), id);
            final List<String> fields = segment.keySet().stream().map(String::valueOf).toList();
            assertTrue(fields.indexOf("ownThreads") + 1 == fields.indexOf("assessed"), id + ": " + fields);
        }
        final Map<?, ?> four = view.segments().stream()
                .filter(segment -> "maps-object-lookup-t4".equals(segment.get("segment"))).findFirst().orElseThrow();
        assertEquals(4L, ((Number) four.get("ownThreads")).longValue());
    }

    @Test
    void aHeaderWithoutSettleSecondsGivesASegmentWithoutIt() throws IOException {
        final TimeView view = new TimeView(MiniJson.parse(MiniJson.write(
                TimeScorecardMerge.merge(TimeScorecardMerge.rawFilesIn(TimeFixture.COMMITTED)))));

        for (final Map<?, ?> segment : view.segments()) {
            assertFalse(segment.containsKey("settleSeconds"), String.valueOf(segment.get("segment")));
        }
    }

    @Test
    void theSentenceOfTheRuleNamesEachClauseAndTheDecayingLoadOfThePreviousSegment() {
        final String rule = LoadRule.ASSESSED_RULE;

        assertTrue(rule.contains("before it is at most 1.0"), rule);
        assertTrue(rule.contains("own threads plus 1.5"), rule);
        assertTrue(rule.contains("untimed writers and its snapshotter"), rule);
        assertTrue(rule.contains("previous segment's own decaying load"), rule);
        assertTrue(rule.endsWith("."), rule);
        assertFalse(rule.contains(". "), "one sentence: " + rule);
    }
}
