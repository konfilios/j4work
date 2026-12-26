package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UnitAxisTest {

    @Test
    void anAxisUpToFiveHundredBytesIsInBytesAndOneUpToFifteenHundredIsInKilobytes() {
        assertEquals("B", Unit.BYTES.axisSymbol(500));
        assertEquals(1.0, Unit.BYTES.axisDivisor(500), 0);
        assertEquals("KB", Unit.BYTES.axisSymbol(1500));
        assertEquals(1000.0, Unit.BYTES.axisDivisor(1500), 0);
        assertEquals("MB", Unit.BYTES_PER_ENTRY.axisSymbol(45_000_000));
        assertEquals(1_000_000.0, Unit.BYTES_PER_ENTRY.axisDivisor(45_000_000), 0);
    }

    @Test
    void aTimeAxisIsInNanosecondsMicrosecondsOrMilliseconds() {
        assertEquals("ns", Unit.NANOSECONDS.axisSymbol(900));
        assertEquals("µs", Unit.RECORDED_NANOSECONDS.axisSymbol(1000));
        assertEquals("ms", Unit.NANOSECONDS.axisSymbol(2_500_000));
    }

    @Test
    void aRatioOrCountBelowAThousandHasNoSymbolAndAbovePicksTheMultipleOfACount() {
        assertEquals("", Unit.RATIO.axisSymbol(2.5));
        assertEquals("", Unit.COUNT.axisSymbol(999));
        assertEquals("K×", Unit.RATIO.axisSymbol(38_700));
        assertEquals("K", Unit.COUNT.axisSymbol(65_000));
    }

    @Test
    void theLargestMultipleOfAUnitIsNeverExceeded() {
        assertEquals("TB", Unit.BYTES.axisSymbol(1e18));
        assertEquals("s", Unit.NANOSECONDS.axisSymbol(1e18));
    }
}
