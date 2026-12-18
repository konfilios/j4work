// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.api.set.primitive.DoubleSet;
import org.eclipse.collections.impl.map.mutable.primitive.LongDoubleHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the long-double adapter: the class, the entries and the table policy come back; a plain
 * subclass is refused on write; the key set is written as a copy of its keys, as Eclipse's own key set is; the values
 * collection is compared with Eclipse's own.
 */
class EclipseLongDoubleConcurrentHashMapSerializationTest {

    private static final int ENTRY_COUNT = 100;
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
    void aMapWithANonDefaultPolicyComesBackEqualWithTheSamePolicy() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        assertNotEquals(TablePolicy.DEFAULT.initialTableLength(), policy.initialTableLength());
        final EclipseLongDoubleConcurrentHashMap map = new EclipseLongDoubleConcurrentHashMap(policy);
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(LongDoubleEntryData.keyAt(index), LongDoubleEntryData.valueAt(index));
        }
        final EclipseLongDoubleConcurrentHashMap restored =
                assertInstanceOf(EclipseLongDoubleConcurrentHashMap.class, roundTrip(map));
        assertEquals(EclipseLongDoubleConcurrentHashMap.class, restored.getClass());
        assertEquals(map, restored);
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void anEmptyMapComesBackEmpty() throws Exception {
        final EclipseLongDoubleConcurrentHashMap restored =
                assertInstanceOf(EclipseLongDoubleConcurrentHashMap.class,
                        roundTrip(new EclipseLongDoubleConcurrentHashMap()));
        assertEquals(0, restored.size());
    }

    @Test
    void aPlainSubclassIsRefusedOnWrite() {
        final PlainEclipseLongDoubleSubclass subclass = new PlainEclipseLongDoubleSubclass();
        subclass.put(1, 2);
        assertThrows(NotSerializableException.class, () -> write(subclass));
    }

    @Test
    void theKeySetComesBackAsAnEqualSetThatIsNotAViewAsEclipsesOwnDoes() throws Exception {
        final LongDoubleHashMap eclipse = LongDoubleHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40);
        final EclipseLongDoubleConcurrentHashMap adapter =
                EclipseLongDoubleConcurrentHashMap.newWithKeysValues(1, 10, 2, 20, 3, 30, 4, 40);
        final LongSet eclipseRestored = assertInstanceOf(LongSet.class, roundTrip(eclipse.keySet()));
        final LongSet adapterRestored = assertInstanceOf(LongSet.class, roundTrip(adapter.keySet()));
        assertEquals(eclipse.keySet(), eclipseRestored);
        assertEquals(adapter.keySet(), adapterRestored);
        assertEquals(eclipseRestored, adapterRestored);
        assertEquals(adapterRestored, eclipseRestored);
        eclipse.put(99, 1);
        adapter.put(99, 1);
        assertFalse(eclipseRestored.contains(99));
        assertFalse(adapterRestored.contains(99));
        assertEquals(4, adapterRestored.size());
        assertEquals(eclipseRestored.getClass(), adapterRestored.getClass());
    }

    @Test
    void theValuesCollectionBehavesOnWriteAsEclipsesOwnDoes() {
        final LongDoubleHashMap eclipse = LongDoubleHashMap.newWithKeysValues(1, 10, 2, 20);
        final EclipseLongDoubleConcurrentHashMap adapter =
                EclipseLongDoubleConcurrentHashMap.newWithKeysValues(1, 10, 2, 20);
        assertEquals(outcomeOfWriting(eclipse.values()), outcomeOfWriting(adapter.values()));
    }
}
