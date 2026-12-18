package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.ValueKind;
import org.junit.jupiter.api.Test;

/**
 * The time input data per value kind: the value of slot {@code i} is 3,000,000 plus {@code i} in the value kind,
 * primitive for primitive-keyed data and boxed for generic data, and the default value kind changes nothing.
 */
class TimeInputDataValueKindTest {

    private static final int COUNT = 128;
    private static final long VALUE_BASE = 3_000_000;
    private static final KeyKind[] PRIMITIVE_KEY_KINDS = {KeyKind.INT, KeyKind.LONG};
    private static final ValueKind[] PRIMITIVE_VALUE_KINDS = {ValueKind.INT, ValueKind.LONG, ValueKind.DOUBLE};

    @Test
    void thePrimitiveValueOfEverySlotIsTheValueBasePlusTheSlotAndTurnsBackIntoTheSlot() {
        for (final KeyKind keyKind : PRIMITIVE_KEY_KINDS) {
            for (final ValueKind valueKind : PRIMITIVE_VALUE_KINDS) {
                final Keys keys = Keys.createForTime(keyKind, COUNT, true, 0, TimeInputData.PRESENT_SEED, valueKind);
                for (int slot = 0; slot < COUNT; slot++) {
                    final String label = keyKind + " " + valueKind + " slot " + slot;
                    switch (valueKind) {
                        case INT -> {
                            assertEquals(VALUE_BASE + slot, keys.intValue(slot), label);
                            assertEquals(slot, Keys.slotOfIntValue(keys.intValue(slot)), label);
                        }
                        case LONG -> {
                            assertEquals(VALUE_BASE + slot, keys.longValue(slot), label);
                            assertEquals(slot, Keys.slotOfLongValue(keys.longValue(slot)), label);
                        }
                        case DOUBLE -> {
                            assertEquals((double) (VALUE_BASE + slot), keys.doubleValue(slot), label);
                            assertEquals(slot, Keys.slotOfDoubleValue(keys.doubleValue(slot)), label);
                        }
                        case OBJECT -> throw new IllegalStateException(label);
                    }
                }
            }
        }
    }

    @Test
    void theBoxedValueOfEverySlotIsOfTheValueKindForPrimitiveAndGenericData() {
        for (final boolean primitive : new boolean[] {false, true}) {
            for (final KeyKind keyKind : PRIMITIVE_KEY_KINDS) {
                final Keys ints = Keys.createForTime(keyKind, COUNT, primitive, 0, 1, ValueKind.INT);
                final Keys longs = Keys.createForTime(keyKind, COUNT, primitive, 0, 1, ValueKind.LONG);
                final Keys doubles = Keys.createForTime(keyKind, COUNT, primitive, 0, 1, ValueKind.DOUBLE);
                for (int slot = 0; slot < COUNT; slot++) {
                    assertEquals(Integer.valueOf((int) VALUE_BASE + slot), ints.value(slot));
                    assertEquals(Long.valueOf(VALUE_BASE + slot), longs.value(slot));
                    assertEquals(Double.valueOf((double) (VALUE_BASE + slot)), doubles.value(slot));
                    assertEquals(slot, Keys.slotOfValue(ints.value(slot)));
                    assertEquals(slot, Keys.slotOfValue(longs.value(slot)));
                    assertEquals(slot, Keys.slotOfValue(doubles.value(slot)));
                }
            }
        }
    }

    @Test
    void theObjectValueKindIsTheDataOfTheFiveArgumentFactoryObjectForObject() {
        for (final KeyKind keyKind : new KeyKind[] {KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG}) {
            final Keys plain = Keys.createForTime(keyKind, COUNT, false, 0, TimeInputData.PRESENT_SEED);
            final Keys objectValued =
                    Keys.createForTime(keyKind, COUNT, false, 0, TimeInputData.PRESENT_SEED, ValueKind.OBJECT);
            for (int slot = 0; slot < COUNT; slot++) {
                assertEquals(plain.key(slot), objectValued.key(slot));
                assertEquals(Integer.valueOf((int) VALUE_BASE + slot), objectValued.value(slot));
                assertEquals(plain.value(slot), objectValued.value(slot));
            }
        }
    }

    @Test
    void aPrimitiveValueKindWithObjectKeysIsRefusedAndAForeignValueIsRefusedNamed() {
        assertThrows(IllegalArgumentException.class,
                () -> Keys.createForTime(KeyKind.OBJECT, COUNT, false, 0, 1, ValueKind.INT));
        final IllegalArgumentException refused =
                assertThrows(IllegalArgumentException.class, () -> Keys.slotOfValue("text"));
        assertTrue(refused.getMessage().contains("text"), refused.getMessage());
    }
}
