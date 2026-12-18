package org.j4work.collections.chm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.internal.table.TableTuning;
import org.junit.jupiter.api.Test;

/**
 * A policy is written alone and read back equal, and a stream whose values break a rule of the policy is refused.
 */
class TablePolicySerializationTest {

    private static Object roundTrip(Object original) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return in.readObject();
        }
    }

    @Test
    void aPolicyWithEveryValueChangedComesBackEqual() throws Exception {
        final TablePolicy policy = TableTuning.withTransferStride(
                TableTuning.withTreeThresholds(
                        TablePolicy.DEFAULT.withInitialTableLength(4).withGrowthLoadFactor(0.5f), 4, 2, 16), 1)
                .withShrinkOnClear(true);

        final Object restored = roundTrip(policy);

        assertEquals(policy, restored);
        assertNotSame(policy, restored);
    }

    @Test
    void theDefaultPolicyComesBackEqual() throws Exception {
        final Object restored = roundTrip(TablePolicy.DEFAULT);

        assertEquals(TablePolicy.DEFAULT, restored);
        assertNotSame(TablePolicy.DEFAULT, restored);
    }

    @Test
    void aPolicyThatNeverTreeifiesComesBackEqual() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withoutTreeBins();

        assertEquals(policy, roundTrip(policy));
    }

    @Test
    void valuesThatBreakARuleAreRefusedWithTheCause() throws Exception {
        final int treeifyThreshold = 4;
        final int untreeifyThresholdNotBelow = 4;
        final TablePolicySerialForm form = new TablePolicySerialForm(16, 0.75f, treeifyThreshold,
                untreeifyThresholdNotBelow, 64, 16, false);

        final InvalidObjectException refused = assertThrows(InvalidObjectException.class, () -> roundTrip(form));

        assertEquals(IllegalArgumentException.class, refused.getCause().getClass());
    }

    @Test
    void aTreeifyThresholdAboveTheBoundIsRefusedWithTheCause() throws Exception {
        final int aboveTheBound = 268_435_457;
        final TablePolicySerialForm form = new TablePolicySerialForm(16, 0.75f, aboveTheBound, 6,
                Integer.MAX_VALUE, 16, false);

        final InvalidObjectException refused = assertThrows(InvalidObjectException.class, () -> roundTrip(form));

        assertEquals(IllegalArgumentException.class, refused.getCause().getClass());
    }
}
