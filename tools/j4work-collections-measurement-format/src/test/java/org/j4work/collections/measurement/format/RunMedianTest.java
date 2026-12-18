package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The one aggregation of the tail cells: the median over the recorded runs.
 */
class RunMedianTest {

    private static final double EXACT = 0.0;

    @Test
    void theMedianOfAnOddNumberOfRunsIsTheMiddleValueInAscendingOrder() {
        assertEquals(30.0, RunMedian.of(List.of(50, 10, 30)), EXACT);
        assertEquals(600.0, RunMedian.of(List.of(900, 100, 700, 50_000, 200, 600, 300)), EXACT);
        assertEquals(7.0, RunMedian.of(List.of(7)), EXACT);
    }

    @Test
    void theMedianOfAnEvenNumberOfRunsIsTheMeanOfTheTwoMiddleValues() {
        assertEquals(25.0, RunMedian.of(List.of(40, 10, 30, 20)), EXACT);
        assertEquals(1.5, RunMedian.of(List.of(2, 1)), EXACT);
        assertEquals(5.0, RunMedian.of(List.of(5, 5)), EXACT);
    }

    @Test
    void theRunOrderDoesNotMatterAndTheInputIsNotChanged() {
        final List<Double> runs = List.of(9.0, 1.0, 5.0);

        assertEquals(RunMedian.of(List.of(1.0, 5.0, 9.0)), RunMedian.of(runs), EXACT);
        assertEquals(List.of(9.0, 1.0, 5.0), runs);
    }

    @Test
    void noRunsHaveNoMedian() {
        assertThrows(IllegalArgumentException.class, () -> RunMedian.of(List.of()));
    }
}
