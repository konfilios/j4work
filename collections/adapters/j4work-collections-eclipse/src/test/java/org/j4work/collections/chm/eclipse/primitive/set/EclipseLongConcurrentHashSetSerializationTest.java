// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import org.eclipse.collections.impl.set.mutable.primitive.LongHashSet;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.primitive.outside.OutsideEclipseLongSetSubclass;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the long set adapter: the class, the elements and the table policy come back; a subclass that
 * declares no serial form is refused on write; the wrappers behave as Eclipse's own over its set; a stream of
 * Eclipse's own {@code LongHashSet} is not the stream of this set, and each is read back as its own class. That the
 * two streams are compatible is not claimed.
 */
class EclipseLongConcurrentHashSetSerializationTest {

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

    private static Object roundTrip(Object value) throws IOException, ClassNotFoundException {
        return read(write(value));
    }

    private static String outcomeOfWriting(Object value) {
        try {
            write(value);
            return "written";
        } catch (NotSerializableException expected) {
            return "NotSerializableException";
        } catch (IOException unexpected) {
            return unexpected.getClass().getName();
        }
    }

    @Test
    void aSetWithANonDefaultPolicyComesBackEqualWithTheSamePolicy() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        assertNotEquals(TablePolicy.DEFAULT.initialTableLength(), policy.initialTableLength());
        final EclipseLongConcurrentHashSet set = new EclipseLongConcurrentHashSet(policy);
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            set.add(LongElementData.at(index));
        }
        final EclipseLongConcurrentHashSet restored =
                assertInstanceOf(EclipseLongConcurrentHashSet.class, roundTrip(set));
        assertEquals(EclipseLongConcurrentHashSet.class, restored.getClass());
        assertEquals(set, restored);
        assertEquals(ELEMENT_COUNT, restored.size());
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void aRestoredSetIsAnIndependentSetThatTakesWrites() throws Exception {
        final EclipseLongConcurrentHashSet set = EclipseLongConcurrentHashSet.newSetWith(1, 2, 3);
        final EclipseLongConcurrentHashSet restored =
                assertInstanceOf(EclipseLongConcurrentHashSet.class, roundTrip(set));
        assertTrue(restored.add(4));
        assertTrue(restored.remove(1));
        assertEquals(3, set.size());
        assertTrue(set.contains(1));
        assertFalse(set.contains(4));
        assertEquals(LongHashSet.newSetWith(2, 3, 4), restored);
    }

    @Test
    void anEmptySetComesBackEmpty() throws Exception {
        final EclipseLongConcurrentHashSet restored =
                assertInstanceOf(EclipseLongConcurrentHashSet.class, roundTrip(new EclipseLongConcurrentHashSet()));
        assertEquals(0, restored.size());
        assertTrue(restored.isEmpty());
    }

    @Test
    void aSubclassWithoutASerialFormIsRefusedOnWrite() {
        final OutsideEclipseLongSetSubclass subclass = new OutsideEclipseLongSetSubclass();
        subclass.add(1);
        assertThrows(NotSerializableException.class, () -> write(subclass));
    }

    @Test
    void theStreamOfEclipsesSetIsNotOursAndEachComesBackAsItsOwnClass() throws Exception {
        final LongHashSet eclipse = LongHashSet.newSetWith(1, 2, 3, 4);
        final EclipseLongConcurrentHashSet adapter = EclipseLongConcurrentHashSet.newSetWith(1, 2, 3, 4);
        assertFalse(Arrays.equals(write(eclipse), write(adapter)));
        assertEquals(LongHashSet.class, roundTrip(eclipse).getClass());
        assertEquals(EclipseLongConcurrentHashSet.class, roundTrip(adapter).getClass());
        assertEquals(eclipse, roundTrip(adapter));
        assertEquals(roundTrip(adapter), eclipse);
    }

    @Test
    void theWrappersBehaveOnWriteAsEclipsesOwnDo() {
        final LongHashSet eclipse = LongHashSet.newSetWith(1, 2);
        final EclipseLongConcurrentHashSet adapter = EclipseLongConcurrentHashSet.newSetWith(1, 2);
        assertEquals(outcomeOfWriting(eclipse.asUnmodifiable()), outcomeOfWriting(adapter.asUnmodifiable()));
        assertEquals(outcomeOfWriting(eclipse.asSynchronized()), outcomeOfWriting(adapter.asSynchronized()));
    }
}
