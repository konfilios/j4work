// Generated; do not edit by hand.

package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the long set adapter: the class, the elements and the table policy come back; an empty set
 * comes back empty; the set that was read back is an ordinary set that can be written to; a plain subclass is refused
 * on write.
 */
class FastutilLongConcurrentHashSetSerializationTest {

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
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet(policy);
        final LongOpenHashSet reference = new LongOpenHashSet();
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            set.add(Long2ObjectEntryData.keyAt(index));
            reference.add(Long2ObjectEntryData.keyAt(index));
        }
        final FastutilLongConcurrentHashSet restored =
                assertInstanceOf(FastutilLongConcurrentHashSet.class, read(write(set)));
        assertEquals(FastutilLongConcurrentHashSet.class, restored.getClass());
        assertEquals(ELEMENT_COUNT, restored.size());
        assertEquals(reference, restored);
        assertEquals(set, restored);
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void anEmptySetComesBackEmpty() throws Exception {
        final FastutilLongConcurrentHashSet empty = new FastutilLongConcurrentHashSet();
        final FastutilLongConcurrentHashSet restored =
                assertInstanceOf(FastutilLongConcurrentHashSet.class, read(write(empty)));
        assertTrue(restored.isEmpty());
    }

    @Test
    void theSetThatWasReadBackCanBeWrittenToAndWrittenAgain() throws Exception {
        final FastutilLongConcurrentHashSet set = new FastutilLongConcurrentHashSet();
        set.add(Long2ObjectEntryData.keyAt(1));
        final FastutilLongConcurrentHashSet restored =
                assertInstanceOf(FastutilLongConcurrentHashSet.class, read(write(set)));
        assertTrue(restored.add(Long2ObjectEntryData.keyAt(2)));
        assertEquals(2, restored.size());
        final FastutilLongConcurrentHashSet again =
                assertInstanceOf(FastutilLongConcurrentHashSet.class, read(write(restored)));
        assertEquals(restored, again);
        assertEquals(1, set.size());
    }

    @Test
    void aPlainSubclassIsRefusedOnWrite() {
        final PlainFastutilLongSetSubclass subclass = new PlainFastutilLongSetSubclass();
        subclass.add(Long2ObjectEntryData.keyAt(1));
        assertThrows(NotSerializableException.class, () -> write(subclass));
    }
}
