// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the Long2Double adapter: the class, the entries, the table policy and the default return value
 * come back; an empty map comes back empty; a plain subclass is refused on write.
 */
class FastutilLong2DoubleConcurrentHashMapSerializationTest {

    private static final int ENTRY_COUNT = 100;
    private static final int INITIAL_LENGTH = 64;

    private static byte[] write(Object value) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        return bytes.toByteArray();
    }

    private static Object roundTrip(Object value) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(write(value)))) {
            return in.readObject();
        }
    }

    @Test
    void aMapComesBackEqualWithItsPolicyAndItsDefaultReturnValue() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        assertNotEquals(TablePolicy.DEFAULT.initialTableLength(), policy.initialTableLength());
        final FastutilLong2DoubleConcurrentHashMap map = new FastutilLong2DoubleConcurrentHashMap(policy);
        map.defaultReturnValue(Long2DoubleEntryData.plainValueAt(1000));
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(Long2DoubleEntryData.keyAt(index), Long2DoubleEntryData.valueAt(index));
        }
        final FastutilLong2DoubleConcurrentHashMap restored =
                assertInstanceOf(FastutilLong2DoubleConcurrentHashMap.class, roundTrip(map));
        assertEquals(FastutilLong2DoubleConcurrentHashMap.class, restored.getClass());
        assertEquals(ENTRY_COUNT, restored.size());
        for (int index = 0; index < ENTRY_COUNT; index++) {
            assertEquals(Long2DoubleEntryData.valueAt(index), restored.get(Long2DoubleEntryData.keyAt(index)));
        }
        assertEquals(map, restored);
        assertEquals(Long2DoubleEntryData.plainValueAt(1000), restored.defaultReturnValue());
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void anEmptyMapComesBackEmptyWithTheInitialDefaultReturnValue() throws Exception {
        final FastutilLong2DoubleConcurrentHashMap restored = assertInstanceOf(
                FastutilLong2DoubleConcurrentHashMap.class, roundTrip(new FastutilLong2DoubleConcurrentHashMap()));
        assertEquals(0, restored.size());
        assertEquals(0, restored.defaultReturnValue());
    }

    @Test
    void aPlainSubclassIsRefusedOnWrite() {
        final PlainFastutilLong2DoubleSubclass subclass = new PlainFastutilLong2DoubleSubclass();
        subclass.put(Long2DoubleEntryData.keyAt(1), Long2DoubleEntryData.plainValueAt(1));
        assertThrows(NotSerializableException.class, () -> write(subclass));
    }
}
