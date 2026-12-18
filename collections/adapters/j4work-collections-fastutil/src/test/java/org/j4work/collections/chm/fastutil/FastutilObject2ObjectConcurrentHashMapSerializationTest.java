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
 * The serial form of the object map: the class, the entries with a null key and null values, the table policy and the
 * default return value come back; an empty map comes back empty; a plain subclass is refused on write; the bytes never
 * name the stand-in for a stored null.
 */
class FastutilObject2ObjectConcurrentHashMapSerializationTest {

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
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>(policy);
        map.defaultReturnValue("the default");
        map.put(null, "value of the null key");
        for (int index = 1; index < ENTRY_COUNT; index++) {
            map.put("key-" + index, index % NULL_EVERY == 0 ? null : "value-" + index);
        }
        final byte[] bytes = write(map);
        StoredNullGuard.checkBytes(bytes);
        final FastutilObject2ObjectConcurrentHashMap<?, ?> restored =
                assertInstanceOf(FastutilObject2ObjectConcurrentHashMap.class, read(bytes));
        assertEquals(FastutilObject2ObjectConcurrentHashMap.class, restored.getClass());
        assertEquals(ENTRY_COUNT, restored.size());
        assertEquals("value of the null key", restored.get(null));
        for (int index = NULL_EVERY; index < ENTRY_COUNT; index += NULL_EVERY) {
            assertTrue(restored.containsKey("key-" + index));
            assertNull(restored.get("key-" + index));
        }
        assertEquals(map, restored);
        assertEquals("the default", restored.defaultReturnValue());
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void aNullKeyWithANullValueAndANullDefaultReturnValueComeBackAsNulls() throws Exception {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        map.put(null, null);
        final byte[] bytes = write(map);
        StoredNullGuard.checkBytes(bytes);
        final FastutilObject2ObjectConcurrentHashMap<?, ?> restored =
                assertInstanceOf(FastutilObject2ObjectConcurrentHashMap.class, read(bytes));
        assertEquals(1, restored.size());
        assertTrue(restored.containsKey(null));
        assertNull(restored.get(null));
        assertNull(restored.defaultReturnValue());
    }

    @Test
    void anEmptyMapComesBackEmpty() throws Exception {
        final FastutilObject2ObjectConcurrentHashMap<String, String> empty =
                new FastutilObject2ObjectConcurrentHashMap<>();
        final FastutilObject2ObjectConcurrentHashMap<?, ?> restored =
                assertInstanceOf(FastutilObject2ObjectConcurrentHashMap.class, read(write(empty)));
        assertEquals(0, restored.size());
    }

    @Test
    void aPlainSubclassIsRefusedOnWrite() {
        final PlainSubclass subclass = new PlainSubclass();
        subclass.put("one", "one");
        assertThrows(NotSerializableException.class, () -> write(subclass));
    }

    /**
     * A subclass that declares no serial form of its own, which writing must refuse.
     */
    private static class PlainSubclass extends FastutilObject2ObjectConcurrentHashMap<@Nullable String, String> {

        private static final long serialVersionUID = 1L;
    }
}
