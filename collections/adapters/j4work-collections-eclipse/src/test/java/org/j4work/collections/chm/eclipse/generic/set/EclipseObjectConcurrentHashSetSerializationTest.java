package org.j4work.collections.chm.eclipse.generic.set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
import java.nio.charset.StandardCharsets;
import org.eclipse.collections.impl.set.mutable.UnifiedSet;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.StoredNullGuard;
import org.j4work.collections.chm.eclipse.generic.outside.OutsideEclipseObjectSetSubclass;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The serial form of the set: the same class, the same elements, a null element as a real null, and the same table
 * policy come back; the bytes never name the stand-in for a null; a stream of {@code UnifiedSet} is a stream of another
 * class and is not claimed to be compatible; a subclass without a serial form of its own is refused on write; and the
 * set's own {@code readObject} refuses a stream that holds the set itself and not its serial form.
 */
class EclipseObjectConcurrentHashSetSerializationTest {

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

    private static EclipseObjectConcurrentHashSet<@Nullable Integer> filled(TablePolicy policy) {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>(policy);
        for (int element = 0; element < ELEMENT_COUNT; element++) {
            set.add(element);
        }
        set.add(null);
        return set;
    }

    @Test
    void aSetWithANullElementAndANonDefaultPolicyComesBackEqualWithTheSamePolicy() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        assertNotEquals(TablePolicy.DEFAULT.initialTableLength(), policy.initialTableLength());
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = filled(policy);
        final byte[] bytes = write(set);
        StoredNullGuard.checkBytes(bytes);
        final EclipseObjectConcurrentHashSet<?> restored =
                assertInstanceOf(EclipseObjectConcurrentHashSet.class, read(bytes));
        assertEquals(EclipseObjectConcurrentHashSet.class, restored.getClass());
        assertEquals(set, restored);
        assertEquals(restored, set);
        assertEquals(set.hashCode(), restored.hashCode());
        assertEquals(ELEMENT_COUNT + 1, restored.size());
        assertTrue(restored.contains(null), "the null element comes back");
        assertEquals(policy, restored.policy());
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void theGrowthLoadFactorOfTheLoadFactorFormComesBack() throws Exception {
        final EclipseObjectConcurrentHashSet<@Nullable Integer> set = new EclipseObjectConcurrentHashSet<>(10, 0.5f);
        set.add(1);
        final EclipseObjectConcurrentHashSet<?> restored =
                assertInstanceOf(EclipseObjectConcurrentHashSet.class, read(write(set)));
        assertEquals(0.5f, restored.policy().growthLoadFactor());
        assertEquals(set, restored);
    }

    @Test
    void anEmptySetComesBackEmpty() throws Exception {
        final EclipseObjectConcurrentHashSet<?> restored = assertInstanceOf(
                EclipseObjectConcurrentHashSet.class, read(write(new EclipseObjectConcurrentHashSet<String>())));
        assertEquals(0, restored.size());
        assertTrue(restored.isEmpty());
    }

    @Test
    void aSetWhoseOnlyElementIsNullComesBackWithTheNullAndNoStandIn() throws Exception {
        final EclipseObjectConcurrentHashSet<@Nullable String> set = new EclipseObjectConcurrentHashSet<>();
        set.add(null);
        final byte[] bytes = write(set);
        StoredNullGuard.checkBytes(bytes);
        final EclipseObjectConcurrentHashSet<?> restored =
                assertInstanceOf(EclipseObjectConcurrentHashSet.class, read(bytes));
        assertEquals(1, restored.size());
        assertTrue(restored.contains(null));
        assertEquals("[null]", restored.toString());
    }

    @Test
    void aStreamOfUnifiedSetIsAStreamOfAnotherClassAndIsNotClaimedToBeCompatible() throws Exception {
        final UnifiedSet<@Nullable Integer> eclipse = UnifiedSet.newSetWith(1, 2, null);
        final EclipseObjectConcurrentHashSet<@Nullable Integer> ours = new EclipseObjectConcurrentHashSet<>(eclipse);
        final byte[] eclipseBytes = write(eclipse);
        final byte[] ourBytes = write(ours);
        assertEquals(UnifiedSet.class, read(eclipseBytes).getClass());
        assertEquals(EclipseObjectConcurrentHashSet.class, read(ourBytes).getClass());
        assertTrue(new String(ourBytes, StandardCharsets.ISO_8859_1).contains(
                EclipseObjectConcurrentHashSet.class.getName()));
        assertFalse(new String(eclipseBytes, StandardCharsets.ISO_8859_1).contains(
                EclipseObjectConcurrentHashSet.class.getName()));
        assertFalse(new String(ourBytes, StandardCharsets.ISO_8859_1).contains(UnifiedSet.class.getName()));
    }

    @Test
    void aSubclassWithoutASerialFormOfItsOwnIsRefusedOnWrite() {
        final OutsideEclipseObjectSetSubclass<@Nullable String> subclass = new OutsideEclipseObjectSetSubclass<>();
        subclass.add("element");
        final NotSerializableException refusal = assertThrows(NotSerializableException.class, () -> write(subclass));
        assertEquals(OutsideEclipseObjectSetSubclass.class.getName(), refusal.getMessage());
    }

    @Test
    void theSetsOwnReadObjectRefusesAStreamThatHoldsTheSetItself() throws Exception {
        final Method method =
                EclipseObjectConcurrentHashSet.class.getDeclaredMethod("readObject", ObjectInputStream.class);
        method.setAccessible(true);
        final EclipseObjectConcurrentHashSet<@Nullable String> set = new EclipseObjectConcurrentHashSet<>();
        final InvocationTargetException failure =
                assertThrows(InvocationTargetException.class, () -> method.invoke(set, new Object[] {null}));
        final Throwable refusal = failure.getCause();
        if (refusal == null) {
            throw new AssertionError("readObject failed without a cause");
        }
        assertInstanceOf(InvalidObjectException.class, refusal);
        assertEquals("a set is read through its serial form", refusal.getMessage());
    }
}
