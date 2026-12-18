package org.j4work.collections.benchmarks.footprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.function.ToLongFunction;
import org.j4work.collections.benchmarks.subject.RowCatalog;
import org.junit.jupiter.api.Test;

/**
 * What a pass does when JOL, the second opinion on a cell, cannot lay out its graph, or disagrees with the walker.
 */
class ScorecardRunCrossCheckTest {

    private static final String ONLY = "^(JDK ConcurrentHashMap)$";
    private static final String RECORD_MESSAGE = "can't get field offset on a record class";

    private static Map<String, Object> pass(ToLongFunction<Object> jolMeter) {
        return new ScorecardRun(false, ONLY, false, PassModel.COMPACT, name -> { }, jolMeter)
                .run(RowCatalog.matching(ONLY));
    }

    private static long recordRefusals(Object container) {
        throw new RuntimeException("Cannot get the field offset", new UnsupportedOperationException(RECORD_MESSAGE));
    }

    private static List<?> notCrossChecked(Map<String, Object> pass) {
        return (List<?>) pass.get("notCrossChecked");
    }

    @Test
    void aPassWhereJolChecksEveryCellListsNone() {
        assertTrue(notCrossChecked(pass(JolSize::totalBytes)).isEmpty());
    }

    @Test
    void aCellWhoseGraphJolCannotLayOutBecauseOfARecordClassIsListedWithItsRowShapeAndSizeClass() {
        final List<?> listed = notCrossChecked(pass(ScorecardRunCrossCheckTest::recordRefusals));

        assertFalse(listed.isEmpty());
        for (final Object entry : listed) {
            final Map<?, ?> cell = (Map<?, ?>) entry;
            assertEquals("JDK ConcurrentHashMap", cell.get("row"));
            assertTrue(String.valueOf(cell.get("shape")).contains("keys"), String.valueOf(cell));
            assertEquals(RECORD_MESSAGE, cell.get("reason"));
            assertTrue(cell.containsKey("sizeClass") ^ cell.containsKey("clearedFrom"), String.valueOf(cell));
        }
        assertTrue(listed.stream().anyMatch(entry -> ((Map<?, ?>) entry).containsKey("sizeClass")));
    }

    @Test
    void aDisagreementOfWalkerAndJolStillFailsThePass() {
        final IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> pass(container -> -1L));

        assertTrue(failure.getMessage().contains("walker and JOL disagree"), failure.getMessage());
    }

    @Test
    void anotherFailureOfJolStillPropagatesUnchanged() {
        final RuntimeException other = new RuntimeException("not about a record class");

        final RuntimeException failure = assertThrows(RuntimeException.class, () -> pass(container -> {
            throw other;
        }));

        assertSame(other, failure);
    }
}
