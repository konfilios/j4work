package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NumberFormsTest {

    @Test
    void aRatioHasAtMostTwoDecimalsAndThreeSignificantDigitsWithTrailingZerosKept() {
        assertEquals("0.73", NumberForms.ratio(0.726));
        assertEquals("1.00", NumberForms.ratio(1.0));
        assertEquals("0.05", NumberForms.ratio(0.05));
        assertEquals("0.84", NumberForms.ratio(0.841));
        assertEquals("9.87", NumberForms.ratio(9.8749));
        assertEquals("12.3", NumberForms.ratio(12.34));
        assertEquals("123", NumberForms.ratio(123.4));
        assertEquals("0.00", NumberForms.ratio(0.0));
    }

    @Test
    void aRatioRoundsHalfUpOnTheDecimalTextAtEveryBoundary() {
        assertEquals("0.99", NumberForms.ratio(0.994));
        assertEquals("1.00", NumberForms.ratio(0.995));
        assertEquals("9.99", NumberForms.ratio(9.994));
        assertEquals("10.0", NumberForms.ratio(9.995));
        assertEquals("99.9", NumberForms.ratio(99.94));
        assertEquals("100", NumberForms.ratio(99.95));
        assertEquals("999", NumberForms.ratio(999.4));
        assertEquals("1.00K", NumberForms.ratio(999.5));
        assertEquals("1.23K", NumberForms.ratio(1234));
    }

    @Test
    void aRatioThatIsNotZeroButBelowHalfAHundredthIsWrittenBelowTheSmallestAndZeroIsZero() {
        assertEquals("< 0.01", NumberForms.ratio(0.004));
        assertEquals("< 0.01", NumberForms.ratio(0.0049));
        assertEquals("0.01", NumberForms.ratio(0.005));
        assertEquals("0.00", NumberForms.ratio(0.0));
        assertEquals("< 0.01×", NumberForms.factor(0.004));
    }

    @Test
    void aGateCellShowsAThirdDecimalWhenTwoDecimalsWouldEqualTheLimitButTheExactValueDoesNot() {
        assertEquals("1.004 [0.998, 1.012]", NumberForms.gateSpread(1.004, 0.998, 1.012, 1.00));
        assertEquals("1.096 [1.080, 1.104]", NumberForms.gateSpread(1.096, 1.08, 1.104, 1.10));
        assertEquals("0.84 [0.80, 0.91]", NumberForms.gateSpread(0.841, 0.803, 0.907, 1.10));
        assertEquals("1.00 [0.99, 1.01]", NumberForms.gateSpread(1.0, 0.99, 1.01, 1.00));
    }

    @Test
    void aFactorAddsTheTimesSignAndASpreadIsWrittenInTheFormOfTheMedian() {
        assertEquals("0.73×", NumberForms.factor(0.726));
        assertEquals("0.84 [0.80, 0.91]", NumberForms.spread(0.841, 0.803, 0.907));
    }

    @Test
    void aTimeHasTwoSignificantDigitsInTheUnitThatKeepsItBelowAThousand() {
        assertEquals("1.3 ns", NumberForms.time(1.26));
        assertEquals("12 ns", NumberForms.time(12.4));
        assertEquals("450 ns", NumberForms.time(450.0));
        assertEquals("460 ns", NumberForms.time(456.0));
        assertEquals("1.2 µs", NumberForms.time(1234));
        assertEquals("0.96 ns", NumberForms.time(0.957));
        assertEquals("0 ns", NumberForms.time(0.0));
    }

    @Test
    void aTimeRoundsAtTheBoundariesAndMovesUpOneUnitWhenItWouldReadAThousand() {
        assertEquals("9.9 ns", NumberForms.time(9.94));
        assertEquals("10 ns", NumberForms.time(9.95));
        assertEquals("99 ns", NumberForms.time(99.4));
        assertEquals("100 ns", NumberForms.time(99.5));
        assertEquals("990 ns", NumberForms.time(994));
        assertEquals("1.0 µs", NumberForms.time(995));
        assertEquals("1.0 µs", NumberForms.time(999));
        assertEquals("4.2 ms", NumberForms.time(4_200_000));
    }

    @Test
    void aRateHasTwoSignificantDigitsWithTheMultiple() {
        assertEquals("4.5M", NumberForms.rate(4_512_000));
        assertEquals("450K", NumberForms.rate(450_000));
        assertEquals("12", NumberForms.rate(12));
        assertEquals("1.0K", NumberForms.rate(999.5));
    }

    @Test
    void theBytesOfOneStructureAreWholeBelowAThousandAndAMultipleFromThere() {
        assertEquals("48 B", NumberForms.structureBytes(48));
        assertEquals("104 B", NumberForms.structureBytes(104));
        assertEquals("999 B", NumberForms.structureBytes(999));
        assertEquals("1.00 KB", NumberForms.structureBytes(1000));
        assertEquals("1.08 KB", NumberForms.structureBytes(1080));
    }

    @Test
    void wholeBytesKeepEveryDigitWithGrouping() {
        assertEquals("48 B", NumberForms.wholeBytes(48));
        assertEquals("50,331,816 B", NumberForms.wholeBytes(50_331_816L));
    }

    @Test
    void anAverageOfBytesIsWholeWhenWholeOtherwiseOneDecimal() {
        assertEquals("40 B", NumberForms.averageBytes(40.0));
        assertEquals("40 B", NumberForms.averageBytes(40.04));
        assertEquals("37.3 B", NumberForms.averageBytes(37.26));
        assertEquals("0.5 B", NumberForms.averageBytes(0.5));
        assertEquals("999.9 B", NumberForms.averageBytes(999.94));
        assertEquals("1.00 KB", NumberForms.averageBytes(999.96));
        assertEquals("1.00 KB", NumberForms.averageBytes(1000.0));
    }
}
