package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;

/**
 * The pin of the primary random seed makes the numbers that {@code ThreadLocalRandom.current()} draws on the calling
 * thread the same every time, which is what makes the structure of a primitive skip list reproducible.
 */
class RawFieldsTest {

    private static final long SEED = 0x2545F491L;
    private static final long OTHER_SEED = 0x1234ABCDL;

    @Test
    void thePrimarySeedPinMakesTheDrawsOfTheThreadRepeat() {
        RawFields.pinPrimaryRandomSeed(SEED);
        final int firstInt = ThreadLocalRandom.current().nextInt();
        final long firstLong = ThreadLocalRandom.current().nextLong();

        RawFields.pinPrimaryRandomSeed(SEED);

        assertEquals(firstInt, ThreadLocalRandom.current().nextInt());
        assertEquals(firstLong, ThreadLocalRandom.current().nextLong());
    }

    @Test
    void aDifferentPinnedSeedGivesDifferentDraws() {
        RawFields.pinPrimaryRandomSeed(SEED);
        final long first = ThreadLocalRandom.current().nextLong();

        RawFields.pinPrimaryRandomSeed(OTHER_SEED);

        assertNotEquals(first, ThreadLocalRandom.current().nextLong());
    }
}
