package org.j4work.collections.reports.scorecard.space;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LeastSquaresTest {

    private static final double TOLERANCE = 1e-9;

    @Test
    void anExactLineIsRecovered() {
        final double[] entries = {1, 4, 16, 256};
        final double[] bytes = new double[entries.length];
        for (int index = 0; index < entries.length; index++) {
            bytes[index] = 48 + 32 * entries[index];
        }

        final LeastSquares line = LeastSquares.fit(entries, bytes);

        assertEquals(48.0, line.intercept(), TOLERANCE);
        assertEquals(32.0, line.slope(), TOLERANCE);
    }

    @Test
    void aSinglePointHasNoSlope() {
        final LeastSquares line = LeastSquares.fit(new double[] {4}, new double[] {100});

        assertEquals(100.0, line.intercept(), TOLERANCE);
        assertEquals(0.0, line.slope(), TOLERANCE);
    }

    @Test
    void unequalLengthsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> LeastSquares.fit(new double[] {1, 2}, new double[] {1}));
    }
}
