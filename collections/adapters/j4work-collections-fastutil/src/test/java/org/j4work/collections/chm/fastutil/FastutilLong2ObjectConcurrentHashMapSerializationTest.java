// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the Long2Object adapter: the class, the entries with their null values, the table policy and
 * the default return value come back; an empty map comes back empty; a plain subclass is refused on write; the bytes
 * never name the stand-in for a stored null.
 */
class FastutilLong2ObjectConcurrentHashMapSerializationTest {

    private static final int ENTRY_COUNT = 100;
    private static final int INITIAL_LENGTH = 64;
    private static final int NULL_EVERY = 4;

    private static byte[] write(Object value) throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        return bytes.toByteArray();
    }

    private static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return in.readObject();
        }
    }

    @Test
    void aMapComesBackEqualWithItsNullsItsPolicyAndItsDefaultReturnValue() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        assertNotEquals(TablePolicy.DEFAULT.initialTableLength(), policy.initialTableLength());
        final FastutilLong2ObjectConcurrentHashMap<@Nullable String> map =
                new FastutilLong2ObjectConcurrentHashMap<>(policy);
        map.defaultReturnValue("the default");
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(Long2ObjectEntryData.keyAt(index),
                    index % NULL_EVERY == 0 ? null : Long2ObjectEntryData.valueAt(index));
        }
        final byte[] bytes = write(map);
        StoredNullGuard.checkBytes(bytes);
        final FastutilLong2ObjectConcurrentHashMap<?> restored =
                assertInstanceOf(FastutilLong2ObjectConcurrentHashMap.class, read(bytes));
        assertEquals(FastutilLong2ObjectConcurrentHashMap.class, restored.getClass());
        assertEquals(ENTRY_COUNT, restored.size());
        for (int index = 0; index < ENTRY_COUNT; index += NULL_EVERY) {
            assertTrue(restored.containsKey(Long2ObjectEntryData.keyAt(index)));
            assertNull(restored.get(Long2ObjectEntryData.keyAt(index)));
        }
        assertEquals(map, restored);
        assertEquals("the default", restored.defaultReturnValue());
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void anEmptyMapComesBackEmptyWithANullDefaultReturnValue() throws Exception {
        final FastutilLong2ObjectConcurrentHashMap<String> empty = new FastutilLong2ObjectConcurrentHashMap<>();
        final FastutilLong2ObjectConcurrentHashMap<?> restored =
                assertInstanceOf(FastutilLong2ObjectConcurrentHashMap.class, read(write(empty)));
        assertEquals(0, restored.size());
        assertNull(restored.defaultReturnValue());
    }

    @Test
    void aPlainSubclassIsRefusedOnWrite() {
        final PlainFastutilLong2ObjectSubclass<String> subclass = new PlainFastutilLong2ObjectSubclass<>();
        subclass.put(Long2ObjectEntryData.keyAt(1), "one");
        assertThrows(NotSerializableException.class, () -> write(subclass));
    }
}
