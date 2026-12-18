package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MultiplesTest {

    @Test
    void aByteCountBelowAThousandHasNoMultiple() {
        assertEquals("0 B", Multiples.bytes(0));
        assertEquals("48 B", Multiples.bytes(48));
        assertEquals("720 B", Multiples.bytes(720));
        assertEquals("999 B", Multiples.bytes(999));
    }

    @Test
    void aThousandBytesIsOneKilobyteWithTrailingZerosKept() {
        assertEquals("1.00 KB", Multiples.bytes(1000));
        assertEquals("2.60 MB", Multiples.bytes(2_600_000));
    }

    @Test
    void multiplesAreDecimalWithThreeSignificantDigits() {
        assertEquals("22.6 KB", Multiples.bytes(22_608));
        assertEquals("88.1 MB", Multiples.bytes(88_111_576));
        assertEquals("41.9 MB", Multiples.bytes(41_943_104));
        assertEquals("2.62 MB", Multiples.bytes(2_621_440));
        assertEquals("100 KB", Multiples.bytes(100_000));
        assertEquals("1.07 GB", Multiples.bytes(1_073_741_824L));
    }

    @Test
    void aValueThatRoundsToAThousandMovesUpOneUnit() {
        assertEquals("1.00 MB", Multiples.bytes(999_999));
        assertEquals("1.00 MB", Multiples.bytes(999_500));
        assertEquals("999 KB", Multiples.bytes(999_499));
    }

    @Test
    void timeHasTwoSignificantDigitsInNanosecondsMicrosecondsAndMilliseconds() {
        assertEquals("56 ns", Multiples.time(56.31));
        assertEquals("1.2 µs", Multiples.time(1210));
        assertEquals("4.2 ms", Multiples.time(4_200_000));
        assertEquals("0.96 ns", Multiples.time(0.9567));
    }

    @Test
    void countsAndEntriesUseTheSameMultiples() {
        assertEquals("256", Multiples.count(256));
        assertEquals("65.5K", Multiples.count(65_536));
        assertEquals("1.05M", Multiples.count(1_048_576));
        assertEquals("1.05M entries", Multiples.entries(1_048_576));
        assertEquals("256 entries", Multiples.entries(256));
        assertEquals("1 entry", Multiples.entries(1));
    }

    @Test
    void ratiosHaveThreeSignificantDigitsAndTheTimesSign() {
        assertEquals("0.96×", Multiples.ratio(0.9567));
        assertEquals("1.05×", Multiples.ratio(1.05));
        assertEquals("12.3×", Multiples.ratio(12.34));
        assertEquals("1.00×", Multiples.ratio(1.0));
    }

    @Test
    void aRatioOfOneThousandOrMoreTakesTheMultiplesOfACountAndKeepsTheTimesSign() {
        assertEquals("999×", Multiples.ratio(999));
        assertEquals("1.00K×", Multiples.ratio(1000));
        assertEquals("1.23K×", Multiples.ratio(1234));
        assertEquals("38.7K×", Multiples.ratio(38_700));
        assertEquals("689K×", Multiples.ratio(689_000));
        assertEquals("1.00M×", Multiples.ratio(999_999));
        assertEquals("1.00M×", Multiples.ratio(1_000_000));
        assertEquals("1.50M×", Multiples.ratio(1.5e6));
        assertEquals("38.7K×", Unit.RATIO.format(38_700));
    }

    @Test
    void aRatioRoundsAtTheBoundariesAsACountDoes() {
        assertEquals("1.00K×", Multiples.ratio(999.5), "999.5 reads 1000 in three digits, so it is 1.00K");
        assertEquals("999×", Multiples.ratio(999.4));
        assertEquals("1.00M×", Multiples.ratio(999_500));
        assertEquals("999K×", Multiples.ratio(999_400));
        assertEquals(Multiples.count(999_500) + "×", Multiples.ratio(999_500));
        assertEquals(Multiples.count(38_700) + "×", Multiples.ratio(38_700));
    }

    @Test
    void aRatioAboveAThousandMillionTakesTheLargestSuffixACountHasAndGrowsNoFurtherSuffix() {
        assertEquals("1.00G×", Multiples.ratio(1e9));
        assertEquals("1000G×", Multiples.ratio(1e12));
        assertEquals(Multiples.count((long) 1e12) + "×", Multiples.ratio(1e12));
    }

    @Test
    void anAverageOfBytesPerEntryIsWholeWhenWholeOtherwiseOneDecimal() {
        assertEquals("40 B", Unit.BYTES_PER_ENTRY.format(40.0));
        assertEquals("37.3 B", Unit.BYTES_PER_ENTRY.format(37.26));
    }

    @Test
    void everyUnitFormatsThroughTheSameRules() {
        assertEquals("22.6 KB", Unit.BYTES.format(22_608));
        assertEquals("56 ns", Unit.NANOSECONDS.format(56.31));
        assertEquals("0.96×", Unit.RATIO.format(0.9567));
        assertEquals("65.5K", Unit.COUNT.format(65_536));
        assertEquals("24.0 B", Unit.BYTES_PER_OPERATION.format(24.001));
        assertEquals("1.46 B", Unit.BYTES_PER_OPERATION.format(1.456));
        assertEquals("0.0100 B", Unit.BYTES_PER_OPERATION.format(0.01));
        assertEquals("< 0.01 B", Unit.BYTES_PER_OPERATION.format(0.001));
        assertEquals("0 B", Unit.BYTES_PER_OPERATION.format(0));
    }
}
