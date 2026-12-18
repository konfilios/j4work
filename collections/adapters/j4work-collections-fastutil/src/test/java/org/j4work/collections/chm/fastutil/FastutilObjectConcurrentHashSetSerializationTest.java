package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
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
 * The serial form of the object set adapter: the class, the elements, a null element and the table policy come back;
 * an empty set comes back empty; the set that was read back is an ordinary set that can be written to; a plain
 * subclass is refused on write; the bytes never name the stand-in for null.
 */
class FastutilObjectConcurrentHashSetSerializationTest {

    private static final int ELEMENT_COUNT = 100;
    private static final int INITIAL_LENGTH = 64;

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
    void aSetComesBackEqualWithItsPolicy() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        assertNotEquals(TablePolicy.DEFAULT.initialTableLength(), policy.initialTableLength());
        final FastutilObjectConcurrentHashSet<String> set = new FastutilObjectConcurrentHashSet<>(policy);
        final ObjectOpenHashSet<String> reference = new ObjectOpenHashSet<>();
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            set.add(Int2ObjectEntryData.valueAt(index));
            reference.add(Int2ObjectEntryData.valueAt(index));
        }
        final FastutilObjectConcurrentHashSet<?> restored =
                assertInstanceOf(FastutilObjectConcurrentHashSet.class, read(write(set)));
        assertEquals(FastutilObjectConcurrentHashSet.class, restored.getClass());
        assertEquals(ELEMENT_COUNT, restored.size());
        assertEquals(reference, restored);
        assertEquals(set, restored);
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void aNullElementComesBackAsANullElement() throws Exception {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = new FastutilObjectConcurrentHashSet<>();
        set.add("a");
        set.add(null);
        set.add("b");
        final FastutilObjectConcurrentHashSet<?> restored =
                assertInstanceOf(FastutilObjectConcurrentHashSet.class, read(write(set)));
        assertEquals(3, restored.size());
        assertTrue(restored.contains(null));
        assertEquals(set, restored);
        assertEquals(set.hashCode(), restored.hashCode());
    }

    @Test
    void anEmptySetComesBackEmpty() throws Exception {
        final FastutilObjectConcurrentHashSet<String> empty = new FastutilObjectConcurrentHashSet<>();
        final FastutilObjectConcurrentHashSet<?> restored =
                assertInstanceOf(FastutilObjectConcurrentHashSet.class, read(write(empty)));
        assertTrue(restored.isEmpty());
    }

    @Test
    void theSetThatWasReadBackCanBeWrittenToAndWrittenAgain() throws Exception {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = new FastutilObjectConcurrentHashSet<>();
        set.add(Int2ObjectEntryData.valueAt(1));
        set.add(null);
        final FastutilObjectConcurrentHashSet<?> restored =
                assertInstanceOf(FastutilObjectConcurrentHashSet.class, read(write(set)));
        assertTrue(restored.remove(Int2ObjectEntryData.valueAt(1)));
        assertEquals(1, restored.size());
        final FastutilObjectConcurrentHashSet<?> again =
                assertInstanceOf(FastutilObjectConcurrentHashSet.class, read(write(restored)));
        assertEquals(restored, again);
        assertTrue(again.contains(null));
        assertEquals(2, set.size());
    }

    @Test
    void aPlainSubclassIsRefusedOnWrite() {
        final PlainFastutilObjectSetSubclass subclass = new PlainFastutilObjectSetSubclass();
        subclass.add(Int2ObjectEntryData.valueAt(1));
        assertThrows(NotSerializableException.class, () -> write(subclass));
    }

    @Test
    void theBytesOfASerializedSetNeverNameTheStandInForNull() throws IOException {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = new FastutilObjectConcurrentHashSet<>();
        set.add("a");
        set.add(null);
        StoredNullGuard.checkBytes(write(set));
    }
}
