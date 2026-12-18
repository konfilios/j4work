// Generated; do not edit by hand.

package org.j4work.collections.chm.eclipse.primitive.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.eclipse.collections.api.set.primitive.LongSet;
import org.eclipse.collections.impl.map.mutable.primitive.LongObjectHashMap;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.StoredNullGuard;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the long-object adapter: the class, the entries with their null values and the table policy come
 * back; the bytes never name the stand-in for a null; a plain subclass is refused on write; the map's own
 * {@code writeObject} and {@code readObject} refuse; the key set is written as a copy of its keys, as Eclipse's own key
 * set is; the values collection is compared with Eclipse's own.
 */
class EclipseLongObjectConcurrentHashMapSerializationTest {

    private static final int ENTRY_COUNT = 100;
    private static final int INITIAL_LENGTH = 64;
    private static final int FIRST_KEY = 1;
    private static final int SECOND_KEY = 2;
    private static final int THIRD_KEY = 3;
    private static final int FOURTH_KEY = 4;
    private static final int ADDED_KEY = 99;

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

    private static EclipseLongObjectConcurrentHashMap<@Nullable String> filled(TablePolicy policy) {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>(policy);
        for (int index = 0; index < ENTRY_COUNT; index++) {
            map.put(LongObjectEntryData.keyAt(index), LongObjectEntryData.valueAt(index));
        }
        return map;
    }

    @Test
    void aMapWithNullValuesAndANonDefaultPolicyComesBackEqualWithTheSamePolicy() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        assertNotEquals(TablePolicy.DEFAULT.initialTableLength(), policy.initialTableLength());
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map = filled(policy);
        final byte[] bytes = write(map);
        StoredNullGuard.checkBytes(bytes);
        final EclipseLongObjectConcurrentHashMap<?> restored =
                assertInstanceOf(EclipseLongObjectConcurrentHashMap.class, read(bytes));
        assertEquals(EclipseLongObjectConcurrentHashMap.class, restored.getClass());
        assertEquals(map, restored);
        assertEquals(restored, map);
        assertEquals(ENTRY_COUNT, restored.size());
        final long nullKey = LongObjectEntryData.keyAt(0);
        assertTrue(restored.containsKey(nullKey), "the key of a null value comes back");
        assertNull(restored.get(nullKey));
        assertTrue(restored.containsValue(null), "a null value comes back");
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void theRestoredMapEqualsEclipsesMapOfTheSameEntriesBothWays() throws Exception {
        final LongObjectHashMap<@Nullable String> eclipse = new LongObjectHashMap<>();
        final EclipseLongObjectConcurrentHashMap<@Nullable String> adapter =
                new EclipseLongObjectConcurrentHashMap<>();
        for (int index = 0; index < ENTRY_COUNT; index++) {
            eclipse.put(LongObjectEntryData.keyAt(index), LongObjectEntryData.valueAt(index));
            adapter.put(LongObjectEntryData.keyAt(index), LongObjectEntryData.valueAt(index));
        }
        final EclipseLongObjectConcurrentHashMap<?> restored =
                assertInstanceOf(EclipseLongObjectConcurrentHashMap.class, roundTrip(adapter));
        assertEquals(eclipse, restored);
        assertEquals(restored, eclipse);
        assertEquals(eclipse.hashCode(), restored.hashCode());
    }

    @Test
    void anEmptyMapComesBackEmpty() throws Exception {
        final EclipseLongObjectConcurrentHashMap<?> restored = assertInstanceOf(
                EclipseLongObjectConcurrentHashMap.class, roundTrip(new EclipseLongObjectConcurrentHashMap<>()));
        assertEquals(0, restored.size());
    }

    @Test
    void aMapWhoseOnlyValueIsNullComesBackWithTheKeyAndNoStandIn() throws Exception {
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        map.put(FIRST_KEY, null);
        final byte[] bytes = write(map);
        StoredNullGuard.checkBytes(bytes);
        final EclipseLongObjectConcurrentHashMap<?> restored =
                assertInstanceOf(EclipseLongObjectConcurrentHashMap.class, read(bytes));
        assertEquals(1, restored.size());
        assertTrue(restored.containsKey(FIRST_KEY));
        assertNull(restored.get(FIRST_KEY));
        assertEquals("{1=null}", restored.toString());
    }

    @Test
    void aPlainSubclassIsRefusedOnWrite() {
        final PlainEclipseLongObjectSubclass<@Nullable String> subclass =
                new PlainEclipseLongObjectSubclass<>();
        subclass.put(FIRST_KEY, null);
        final NotSerializableException refusal = assertThrows(NotSerializableException.class, () -> write(subclass));
        assertEquals(PlainEclipseLongObjectSubclass.class.getName(), refusal.getMessage());
    }

    private static Throwable failureOfInvoking(String methodName, Class<?> parameterType) throws Exception {
        final Method method = EclipseLongObjectConcurrentHashMap.class.getDeclaredMethod(methodName, parameterType);
        method.setAccessible(true);
        final EclipseLongObjectConcurrentHashMap<@Nullable String> map =
                new EclipseLongObjectConcurrentHashMap<>();
        final InvocationTargetException failure =
                assertThrows(InvocationTargetException.class, () -> method.invoke(map, new Object[] {null}));
        final Throwable cause = failure.getCause();
        if (cause == null) {
            throw new AssertionError(methodName + " failed without a cause");
        }
        return cause;
    }

    @Test
    void theMapsOwnWriteObjectRefusesNamingTheClass() throws Exception {
        final Throwable refusal = failureOfInvoking("writeObject", ObjectOutputStream.class);
        assertInstanceOf(NotSerializableException.class, refusal);
        assertEquals(EclipseLongObjectConcurrentHashMap.class.getName(), refusal.getMessage());
    }

    @Test
    void theMapsOwnReadObjectRefusesAStreamThatHoldsTheMapItself() throws Exception {
        final Throwable refusal = failureOfInvoking("readObject", ObjectInputStream.class);
        assertInstanceOf(InvalidObjectException.class, refusal);
        assertEquals("this map is read through its serial form", refusal.getMessage());
    }

    @Test
    void theKeySetComesBackAsAnEqualSetThatIsNotAViewAsEclipsesOwnDoes() throws Exception {
        final LongObjectHashMap<@Nullable String> eclipse = LongObjectHashMap.newWithKeysValues(
                FIRST_KEY, "a", SECOND_KEY, null, THIRD_KEY, "c", FOURTH_KEY, null);
        final EclipseLongObjectConcurrentHashMap<@Nullable String> adapter =
                EclipseLongObjectConcurrentHashMap.newWithKeysValues(
                        FIRST_KEY, "a", SECOND_KEY, null, THIRD_KEY, "c", FOURTH_KEY, null);
        final LongSet eclipseRestored = assertInstanceOf(LongSet.class, roundTrip(eclipse.keySet()));
        final byte[] adapterBytes = write(adapter.keySet());
        StoredNullGuard.checkBytes(adapterBytes);
        final LongSet adapterRestored = assertInstanceOf(LongSet.class, read(adapterBytes));
        assertEquals(eclipse.keySet(), eclipseRestored);
        assertEquals(adapter.keySet(), adapterRestored);
        assertEquals(eclipseRestored, adapterRestored);
        assertEquals(adapterRestored, eclipseRestored);
        eclipse.put(ADDED_KEY, "added");
        adapter.put(ADDED_KEY, "added");
        assertFalse(eclipseRestored.contains(ADDED_KEY));
        assertFalse(adapterRestored.contains(ADDED_KEY));
        assertEquals(4, adapterRestored.size());
        assertEquals(eclipseRestored.getClass(), adapterRestored.getClass());
    }

    @Test
    void theValuesCollectionBehavesOnWriteAsEclipsesOwnDoes() {
        final LongObjectHashMap<@Nullable String> eclipse =
                LongObjectHashMap.newWithKeysValues(FIRST_KEY, "a", SECOND_KEY, null);
        final EclipseLongObjectConcurrentHashMap<@Nullable String> adapter =
                EclipseLongObjectConcurrentHashMap.newWithKeysValues(FIRST_KEY, "a", SECOND_KEY, null);
        assertEquals(outcomeOfWriting(eclipse.values()), outcomeOfWriting(adapter.values()));
    }
}
