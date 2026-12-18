package org.j4work.collections.chm.internal.table;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.j4work.collections.chm.TablePolicy;
import java.util.function.Supplier;
import org.junit.Test;

/**
 * The rules of {@link TablePolicy}: the defaults are the JDK's constants, every rule rejects a value that breaks it
 * and names the variation point, the growth threshold of the default is the JDK's for every table length,.
 */
public class TablePolicyTest {

    private static void assertRejected(String variationPoint, Supplier<TablePolicy> build) {
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, build::get);
        assertTrue("the message names " + variationPoint + ": " + thrown.getMessage(),
                thrown.getMessage().startsWith(variationPoint));
    }

    // ---- defaults ----

    @Test
    public void theDefaultsAreTheConstantsTheCoreUsedToHave() {
        assertEquals(16, TablePolicy.DEFAULT_INITIAL_TABLE_LENGTH);
        assertEquals(0.75f, TablePolicy.DEFAULT_GROWTH_LOAD_FACTOR, 0.0f);
        assertEquals(8, TablePolicy.DEFAULT_TREEIFY_THRESHOLD);
        assertEquals(6, TableTuning.untreeifyThreshold(TablePolicy.DEFAULT));
        assertEquals(64, TableTuning.minTreeifyCapacity(TablePolicy.DEFAULT));
        assertEquals(16, TableTuning.transferStride(TablePolicy.DEFAULT));
        assertEquals(Integer.MAX_VALUE, TablePolicy.NEVER_TREEIFY);
    }

    @Test
    public void theDefaultPolicyHoldsTheDefaults() {
        final TablePolicy policy = TablePolicy.DEFAULT;
        assertEquals(TablePolicy.DEFAULT_INITIAL_TABLE_LENGTH, policy.initialTableLength());
        assertEquals(TablePolicy.DEFAULT_GROWTH_LOAD_FACTOR, policy.growthLoadFactor(), 0.0f);
        assertEquals(TablePolicy.DEFAULT_TREEIFY_THRESHOLD, policy.treeifyThreshold());
        assertEquals(6, TableTuning.untreeifyThreshold(policy));
        assertEquals(64, TableTuning.minTreeifyCapacity(policy));
        assertEquals(16, TableTuning.transferStride(policy));
        assertTrue(policy.treeBins());
    }

    @Test
    public void withoutTreeBinsSetsTheNeverThresholdAndSaysSo() {
        final TablePolicy policy = TablePolicy.DEFAULT.withoutTreeBins();
        assertEquals(TablePolicy.NEVER_TREEIFY, policy.treeifyThreshold());
        assertFalse(policy.treeBins());
        assertEquals(policy, TablePolicy.DEFAULT.withTreeifyThreshold(TablePolicy.NEVER_TREEIFY));
        assertTrue(policy.withTreeifyThreshold(TablePolicy.DEFAULT_TREEIFY_THRESHOLD).treeBins());
    }

    @Test
    public void everyWithMethodReturnsANewPolicyAndLeavesTheReceiverAlone() {
        final TablePolicy base = TablePolicy.DEFAULT;
        final TablePolicy changed = TableTuning.withTreeThresholds(
                TableTuning.withTransferStride(base.withInitialTableLength(4).withGrowthLoadFactor(0.5f), 1), 4, 2, 16);
        assertNotSame(base, changed);
        assertEquals(4, changed.initialTableLength());
        assertEquals(0.5f, changed.growthLoadFactor(), 0.0f);
        assertEquals(1, TableTuning.transferStride(changed));
        assertEquals(2, TableTuning.untreeifyThreshold(changed));
        assertEquals(4, changed.treeifyThreshold());
        assertEquals(16, TableTuning.minTreeifyCapacity(changed));
        assertEquals(TablePolicy.DEFAULT_INITIAL_TABLE_LENGTH, base.initialTableLength());
        assertEquals(TablePolicy.DEFAULT_GROWTH_LOAD_FACTOR, base.growthLoadFactor(), 0.0f);
        assertEquals(16, TableTuning.transferStride(base));
        assertEquals(TablePolicy.DEFAULT_TREEIFY_THRESHOLD, base.treeifyThreshold());
        assertSame(TablePolicy.DEFAULT, base);
    }

    @Test
    public void equalityHashCodeAndToStringCoverEveryField() {
        assertEquals(TablePolicy.DEFAULT, TableTuning.withTransferStride(TablePolicy.DEFAULT, 16));
        assertEquals(TablePolicy.DEFAULT.hashCode(),
                TablePolicy.DEFAULT.withGrowthLoadFactor(0.75f).hashCode());
        final TablePolicy[] different = {
            TablePolicy.DEFAULT.withInitialTableLength(32),
            TablePolicy.DEFAULT.withGrowthLoadFactor(0.5f),
            TablePolicy.DEFAULT.withTreeifyThreshold(9),
            TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, 5, 64),
            TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, 6, 65),
            TableTuning.withTransferStride(TablePolicy.DEFAULT, 17),
            TablePolicy.DEFAULT.withShrinkOnClear(true)};
        for (final TablePolicy other : different) {
            assertNotEquals(other.toString(), TablePolicy.DEFAULT, other);
            assertNotEquals(TablePolicy.DEFAULT.toString(), other.toString());
        }
        assertFalse(TablePolicy.DEFAULT.equals(null));
        assertFalse(TablePolicy.DEFAULT.equals("not a policy"));
        assertEquals("TablePolicy[initialTableLength=16, growthLoadFactor=0.75, treeifyThreshold=8,"
                + " untreeifyThreshold=6, minTreeifyCapacity=64, transferStride=16, shrinkOnClear=false]",
                TablePolicy.DEFAULT.toString());
    }

    @Test
    public void shrinkOnClearIsOffByDefaultAndSetByItsWithMethodAndNoPresetSetsIt() {
        assertFalse(TablePolicy.DEFAULT.shrinkOnClear());
        assertFalse(TablePolicy.SMALL.shrinkOnClear());
        final TablePolicy shrinking = TablePolicy.DEFAULT.withShrinkOnClear(true);
        assertTrue(shrinking.shrinkOnClear());
        assertFalse(TablePolicy.DEFAULT.shrinkOnClear());
        assertEquals(TablePolicy.DEFAULT, shrinking.withShrinkOnClear(false));
        assertEquals(TablePolicy.DEFAULT.hashCode(), shrinking.withShrinkOnClear(false).hashCode());
        assertNotEquals(TablePolicy.DEFAULT.hashCode(), shrinking.hashCode());
        // every other point is kept by the with method, and the flag is kept by every other with method
        assertEquals(TablePolicy.SMALL.initialTableLength(),
                TablePolicy.SMALL.withShrinkOnClear(true).initialTableLength());
        assertTrue(TableTuning.withTreeThresholds(
                TableTuning.withTransferStride(shrinking.withInitialTableLength(4).withGrowthLoadFactor(0.5f), 2),
                4, 2, 16).shrinkOnClear());
        assertTrue(shrinking.withoutTreeBins().shrinkOnClear());
    }

    @Test
    public void theSmallPresetHasATwoSlotFirstTableAndEveryOtherPointAtItsDefault() {
        assertEquals(2, TablePolicy.SMALL.initialTableLength());
        assertEquals(TablePolicy.DEFAULT.withInitialTableLength(2), TablePolicy.SMALL);
        assertEquals(TablePolicy.DEFAULT.growthLoadFactor(), TablePolicy.SMALL.growthLoadFactor(), 0.0f);
        assertEquals(TablePolicy.DEFAULT.treeifyThreshold(), TablePolicy.SMALL.treeifyThreshold());
        assertEquals(TableTuning.untreeifyThreshold(TablePolicy.DEFAULT),
                TableTuning.untreeifyThreshold(TablePolicy.SMALL));
        assertEquals(TableTuning.minTreeifyCapacity(TablePolicy.DEFAULT),
                TableTuning.minTreeifyCapacity(TablePolicy.SMALL));
        assertEquals(TableTuning.transferStride(TablePolicy.DEFAULT), TableTuning.transferStride(TablePolicy.SMALL));
        assertNotEquals(TablePolicy.DEFAULT, TablePolicy.SMALL);
    }

    // ---- validation: one test per rule ----

    @Test
    public void theInitialTableLengthMustBeAPowerOfTwo() {
        assertRejected("initialTableLength", () -> TablePolicy.DEFAULT.withInitialTableLength(3));
        assertRejected("initialTableLength", () -> TablePolicy.DEFAULT.withInitialTableLength(6));
        assertRejected("initialTableLength", () -> TablePolicy.DEFAULT.withInitialTableLength(17));
        assertRejected("initialTableLength", () -> TablePolicy.DEFAULT.withInitialTableLength(Integer.MAX_VALUE));
        for (final int accepted : new int[] {1, 2, 4, 16, 1 << 20}) {
            assertEquals(accepted, TablePolicy.DEFAULT.withInitialTableLength(accepted).initialTableLength());
        }
    }

    @Test
    public void theInitialTableLengthMustBeAtLeastOne() {
        assertRejected("initialTableLength", () -> TablePolicy.DEFAULT.withInitialTableLength(0));
        assertRejected("initialTableLength", () -> TablePolicy.DEFAULT.withInitialTableLength(-1));
        assertRejected("initialTableLength", () -> TablePolicy.DEFAULT.withInitialTableLength(-16));
        assertRejected("initialTableLength", () -> TablePolicy.DEFAULT.withInitialTableLength(Integer.MIN_VALUE));
        assertEquals(1, TablePolicy.DEFAULT.withInitialTableLength(1).initialTableLength());
    }

    @Test
    public void theInitialTableLengthMustBeAtMostTheMaximumCapacity() {
        assertRejected("initialTableLength",
                () -> TablePolicy.DEFAULT.withInitialTableLength(ConcurrentHashTable.MAXIMUM_CAPACITY + 1));
        assertRejected("initialTableLength",
                () -> TablePolicy.DEFAULT.withInitialTableLength(ConcurrentHashTable.MAXIMUM_CAPACITY << 1));
        assertEquals(ConcurrentHashTable.MAXIMUM_CAPACITY,
                TablePolicy.DEFAULT.withInitialTableLength(ConcurrentHashTable.MAXIMUM_CAPACITY).initialTableLength());
    }

    @Test
    public void theLargestInitialTableLengthThePolicyAcceptsIsTheMaximumCapacityOfTheTable() {
        assertEquals(1 << 30, ConcurrentHashTable.MAXIMUM_CAPACITY);
        assertEquals(ConcurrentHashTable.MAXIMUM_CAPACITY,
                TablePolicy.DEFAULT.withInitialTableLength(1 << 30).initialTableLength());
        // the next power of two, 2^31, cannot be expressed as an int: it overflows to a negative length
        assertRejected("initialTableLength", () -> TablePolicy.DEFAULT.withInitialTableLength(1 << 31));
    }

    @Test
    public void theGrowthLoadFactorMustBeAboveAQuarter() {
        assertRejected("growthLoadFactor", () -> TablePolicy.DEFAULT.withGrowthLoadFactor(0.25f));
        assertRejected("growthLoadFactor", () -> TablePolicy.DEFAULT.withGrowthLoadFactor(0.0f));
        assertRejected("growthLoadFactor", () -> TablePolicy.DEFAULT.withGrowthLoadFactor(-0.5f));
        assertEquals(Math.nextUp(0.25f), TablePolicy.DEFAULT.withGrowthLoadFactor(Math.nextUp(0.25f))
                .growthLoadFactor(), 0.0f);
    }

    @Test
    public void theGrowthLoadFactorMustBeAtMostOne() {
        assertRejected("growthLoadFactor", () -> TablePolicy.DEFAULT.withGrowthLoadFactor(Math.nextUp(1.0f)));
        assertRejected("growthLoadFactor", () -> TablePolicy.DEFAULT.withGrowthLoadFactor(2.0f));
        assertRejected("growthLoadFactor", () -> TablePolicy.DEFAULT.withGrowthLoadFactor(Float.POSITIVE_INFINITY));
        assertEquals(1.0f, TablePolicy.DEFAULT.withGrowthLoadFactor(1.0f).growthLoadFactor(), 0.0f);
    }

    @Test
    public void theGrowthLoadFactorMustBeANumber() {
        assertRejected("growthLoadFactor", () -> TablePolicy.DEFAULT.withGrowthLoadFactor(Float.NaN));
    }

    @Test
    public void theTreeifyThresholdMustBeAtLeastTwo() {
        assertRejected("treeifyThreshold", () -> TablePolicy.DEFAULT.withTreeifyThreshold(1));
        assertRejected("treeifyThreshold", () -> TablePolicy.DEFAULT.withTreeifyThreshold(0));
        assertRejected("treeifyThreshold", () -> TablePolicy.DEFAULT.withTreeifyThreshold(-5));
        assertRejected("treeifyThreshold", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 1, 1, 64));
        assertEquals(2, TablePolicy.DEFAULT.withTreeifyThreshold(2).treeifyThreshold());
    }

    @Test
    public void theTreeifyThresholdIsAtMostAQuarterOfTheLargestTableLengthOrNever() {
        final int largest = 268_435_456;
        final TablePolicy atBound = TablePolicy.DEFAULT.withTreeifyThreshold(largest);
        assertEquals(largest, atBound.treeifyThreshold());
        assertEquals(1_073_741_824, TableTuning.minTreeifyCapacity(atBound));
        assertEquals(6, TableTuning.untreeifyThreshold(atBound));
        for (final int tooLarge : new int[] {largest + 1, Integer.MAX_VALUE - 1}) {
            assertRejected("treeifyThreshold", () -> TablePolicy.DEFAULT.withTreeifyThreshold(tooLarge));
            assertRejected("treeifyThreshold",
                    () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, tooLarge, 6, Integer.MAX_VALUE));
        }
        assertEquals(TablePolicy.NEVER_TREEIFY, TablePolicy.DEFAULT.withTreeifyThreshold(Integer.MAX_VALUE)
                .treeifyThreshold());
    }

    @Test
    public void theTreeifyThresholdSetsTheUntreeifyThresholdAndTheMinimumTreeifyCapacityItself() {
        final int[][] thresholdUntreeifyCapacity = {
            {2, 1, 64}, {4, 3, 64}, {7, 6, 64}, {8, 6, 64}, {16, 6, 64}, {17, 6, 68}, {32, 6, 128},
            {TablePolicy.NEVER_TREEIFY, 6, 64}};
        for (final int[] row : thresholdUntreeifyCapacity) {
            final TablePolicy policy = TablePolicy.DEFAULT.withTreeifyThreshold(row[0]);
            assertEquals("threshold " + row[0], row[0], policy.treeifyThreshold());
            assertEquals("untreeify for " + row[0], row[1], TableTuning.untreeifyThreshold(policy));
            assertEquals("capacity for " + row[0], row[2], TableTuning.minTreeifyCapacity(policy));
        }
    }

    @Test
    public void theTreeifyThresholdReplacesWhatTheReceiverHeldForTheTwoDerivedValuesAndKeepsTheStride() {
        final TablePolicy tuned = TableTuning.withTransferStride(
                TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 4, 2, 16), 1);
        final TablePolicy derived = tuned.withTreeifyThreshold(8);
        assertEquals(6, TableTuning.untreeifyThreshold(derived));
        assertEquals(64, TableTuning.minTreeifyCapacity(derived));
        assertEquals(1, TableTuning.transferStride(derived));
        assertEquals(TableTuning.withTransferStride(TablePolicy.DEFAULT, 1), derived);
    }

    @Test
    public void theTreeThresholdsAreCheckedTogetherAndEachRuleNamesItsValue() {
        // the untreeify threshold is at least 1 and below the treeify threshold
        assertRejected("untreeifyThreshold", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, 0, 64));
        assertRejected("untreeifyThreshold", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, -1, 64));
        assertRejected("untreeifyThreshold", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, 8, 64));
        assertRejected("untreeifyThreshold", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, 100, 64));
        assertEquals(7, TableTuning.untreeifyThreshold(TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, 7, 64)));
        // the minimum treeify capacity is at least four times the treeify threshold
        assertRejected("minTreeifyCapacity", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, 6, 31));
        assertRejected("minTreeifyCapacity", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, 6, 0));
        assertEquals(32, TableTuning.minTreeifyCapacity(TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 8, 6, 32)));
        assertRejected("minTreeifyCapacity", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, 17, 6, 64));
    }

    @Test
    public void whenTreesNeverOccurTheUntreeifyThresholdIsOnlyBoundedBelowAndTheCapacityByFourTimesTwo() {
        final int never = TablePolicy.NEVER_TREEIFY;
        final TablePolicy policy = TableTuning.withTreeThresholds(TablePolicy.DEFAULT, never, 1_000_000, 8);
        assertEquals(1_000_000, TableTuning.untreeifyThreshold(policy));
        assertEquals(8, TableTuning.minTreeifyCapacity(policy));
        assertRejected("untreeifyThreshold", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, never, 0, 64));
        assertRejected("minTreeifyCapacity", () -> TableTuning.withTreeThresholds(TablePolicy.DEFAULT, never, 6, 7));
    }

    @Test
    public void theTransferStrideMustBeAtLeastOne() {
        assertRejected("transferStride", () -> TableTuning.withTransferStride(TablePolicy.DEFAULT, 0));
        assertRejected("transferStride", () -> TableTuning.withTransferStride(TablePolicy.DEFAULT, -16));
        assertEquals(1, TableTuning.transferStride(TableTuning.withTransferStride(TablePolicy.DEFAULT, 1)));
    }

    // ---- the growth threshold ----

    /**
     * For the default factor the threshold is the JDK's {@code n - n / 4} at every power of two table length, the two
     * smallest included: the product is rounded up, so a table of one bucket still holds one element and a table of two
     * holds two (the cast of the product to an int would give 0 and 1 there).
     */
    @Test
    public void theDefaultGrowthThresholdIsTheJdksAtEveryPowerOfTwo() {
        for (int shift = 0; shift <= 30; shift++) {
            final int length = 1 << shift;
            assertEquals("table length " + length, length - length / 4,
                    SizeControl.resizeThreshold(length, TablePolicy.DEFAULT.growthLoadFactor()));
        }
    }

    @Test
    public void theGrowthThresholdIsTheLengthTimesTheFactorRoundedUp() {
        assertEquals(8, SizeControl.resizeThreshold(16, 0.5f));
        assertEquals(1, SizeControl.resizeThreshold(2, 0.5f));
        assertEquals(1, SizeControl.resizeThreshold(1, 0.5f));
        assertEquals(16, SizeControl.resizeThreshold(16, 1.0f));
        assertEquals(1 << 30, SizeControl.resizeThreshold(1 << 30, 1.0f));
        assertEquals(2, SizeControl.resizeThreshold(4, 0.3f)); // 1.2 rounded up
        for (int shift = 0; shift <= 30; shift++) {
            final int length = 1 << shift;
            assertTrue("at least one element fits a table of " + length,
                    SizeControl.resizeThreshold(length, 0.26f) >= 1);
            assertTrue("never above the length of " + length, SizeControl.resizeThreshold(length, 1.0f) <= length);
        }
    }
}
