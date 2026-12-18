package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TimeInputDataTest {

    private static final int COUNT = 256;

    private static Set<Object> keysOf(Keys keys) {
        final Set<Object> set = new HashSet<>();
        for (int index = 0; index < keys.count(); index++) {
            set.add(keys.primitive() ? primitiveKey(keys, index) : keys.key(index));
        }
        return set;
    }

    private static Object primitiveKey(Keys keys, int index) {
        return keys.kind() == KeyKind.INT ? (Object) keys.intKey(index) : (Object) keys.longKey(index);
    }

    @Test
    void absentKeysEqualNoPresentKeyForEveryKindBoxedAndPrimitive() {
        for (final KeyKind kind : new KeyKind[] {KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG}) {
            for (final boolean primitive : new boolean[] {false, true}) {
                if (primitive && !kind.hasPrimitiveForm()) {
                    continue;
                }
                final Keys present = Keys.createForTime(kind, COUNT, primitive, 0, TimeInputData.PRESENT_SEED);
                final Keys absent = Keys.createForTime(kind, COUNT, primitive, COUNT, TimeInputData.ABSENT_SEED);
                final Set<Object> presentKeys = keysOf(present);

                assertEquals(COUNT, presentKeys.size(), kind + " present keys are distinct");
                assertEquals(COUNT, keysOf(absent).size(), kind + " absent keys are distinct");
                for (final Object key : keysOf(absent)) {
                    assertFalse(presentKeys.contains(key), kind + " absent key " + key + " is present");
                }
            }
        }
    }

    @Test
    void theValueOfASlotNamesTheSlotAndTheOrderIsShuffledButFixed() {
        final Keys first = Keys.createForTime(KeyKind.OBJECT, COUNT, false, 0, TimeInputData.PRESENT_SEED);
        final Keys again = Keys.createForTime(KeyKind.OBJECT, COUNT, false, 0, TimeInputData.PRESENT_SEED);
        int inPlace = 0;

        for (int index = 0; index < COUNT; index++) {
            assertEquals(index, Keys.slotOfValue(first.value(index)));
            assertEquals(first.key(index), again.key(index));
            if (first.key(index).equals(String.valueOf(10_000_000 + index))) {
                inPlace++;
            }
        }
        assertTrue(inPlace < COUNT / 4, "the slots are not shuffled: " + inPlace + " keys sit at their own number");
    }

    @Test
    void presentAndAbsentUseDifferentOrders() {
        final TimeInputData inputData = TimeInputData.of(RowCatalog.byKey("JDK HashMap"), KeyKind.INT, COUNT);

        assertNotEquals(inputData.present().key(0), inputData.absent().key(0));
        assertEquals(COUNT, inputData.absent().count());
    }

    @Test
    void enumKeysHaveNoDisjointSecondSetAndAreRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> Keys.createForTime(KeyKind.ENUM, 4, false, 0, TimeInputData.PRESENT_SEED));
    }
}
