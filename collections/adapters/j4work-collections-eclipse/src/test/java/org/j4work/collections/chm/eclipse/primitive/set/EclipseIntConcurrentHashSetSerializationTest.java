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
import org.eclipse.collections.impl.set.mutable.primitive.IntHashSet;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.primitive.outside.OutsideEclipseIntSetSubclass;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the int set adapter: the class, the elements and the table policy come back; a subclass that
 * declares no serial form is refused on write; the wrappers behave as Eclipse's own over its set; a stream of
 * Eclipse's own {@code IntHashSet} is not the stream of this set, and each is read back as its own class. That the
 * two streams are compatible is not claimed.
 */
class EclipseIntConcurrentHashSetSerializationTest {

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
        final EclipseIntConcurrentHashSet set = new EclipseIntConcurrentHashSet(policy);
        for (int index = 0; index < ELEMENT_COUNT; index++) {
            set.add(IntElementData.at(index));
        }
        final EclipseIntConcurrentHashSet restored =
                assertInstanceOf(EclipseIntConcurrentHashSet.class, roundTrip(set));
        assertEquals(EclipseIntConcurrentHashSet.class, restored.getClass());
        assertEquals(set, restored);
        assertEquals(ELEMENT_COUNT, restored.size());
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void aRestoredSetIsAnIndependentSetThatTakesWrites() throws Exception {
        final EclipseIntConcurrentHashSet set = EclipseIntConcurrentHashSet.newSetWith(1, 2, 3);
        final EclipseIntConcurrentHashSet restored =
                assertInstanceOf(EclipseIntConcurrentHashSet.class, roundTrip(set));
        assertTrue(restored.add(4));
        assertTrue(restored.remove(1));
        assertEquals(3, set.size());
        assertTrue(set.contains(1));
        assertFalse(set.contains(4));
        assertEquals(IntHashSet.newSetWith(2, 3, 4), restored);
    }

    @Test
    void anEmptySetComesBackEmpty() throws Exception {
        final EclipseIntConcurrentHashSet restored =
                assertInstanceOf(EclipseIntConcurrentHashSet.class, roundTrip(new EclipseIntConcurrentHashSet()));
        assertEquals(0, restored.size());
        assertTrue(restored.isEmpty());
    }

    @Test
    void aSubclassWithoutASerialFormIsRefusedOnWrite() {
        final OutsideEclipseIntSetSubclass subclass = new OutsideEclipseIntSetSubclass();
        subclass.add(1);
        assertThrows(NotSerializableException.class, () -> write(subclass));
    }

    @Test
    void theStreamOfEclipsesSetIsNotOursAndEachComesBackAsItsOwnClass() throws Exception {
        final IntHashSet eclipse = IntHashSet.newSetWith(1, 2, 3, 4);
        final EclipseIntConcurrentHashSet adapter = EclipseIntConcurrentHashSet.newSetWith(1, 2, 3, 4);
        assertFalse(Arrays.equals(write(eclipse), write(adapter)));
        assertEquals(IntHashSet.class, roundTrip(eclipse).getClass());
        assertEquals(EclipseIntConcurrentHashSet.class, roundTrip(adapter).getClass());
        assertEquals(eclipse, roundTrip(adapter));
        assertEquals(roundTrip(adapter), eclipse);
    }

    @Test
    void theWrappersBehaveOnWriteAsEclipsesOwnDo() {
        final IntHashSet eclipse = IntHashSet.newSetWith(1, 2);
        final EclipseIntConcurrentHashSet adapter = EclipseIntConcurrentHashSet.newSetWith(1, 2);
        assertEquals(outcomeOfWriting(eclipse.asUnmodifiable()), outcomeOfWriting(adapter.asUnmodifiable()));
        assertEquals(outcomeOfWriting(eclipse.asSynchronized()), outcomeOfWriting(adapter.asSynchronized()));
    }
}
