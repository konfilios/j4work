package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The stand-in for a stored null never leaves the object set adapter. This test names the places one by one on a set
 * that holds a null element: every method that hands out an element (each iterator, spliterator, stream, array,
 * callback, result, text, clone and serial form) is walked and each element passed through {@link StoredNullGuard}, a
 * method of the class that takes or returns an element is called with null, and no public method of the class declares
 * the stand-in's type. The guard is shown to fail on the stand-in itself.
 */
class FastutilObjectConcurrentHashSetMarkerNeverLeaksTest {

    private static final int ELEMENTS = 3;

    private static FastutilObjectConcurrentHashSet<@Nullable String> setWithNull() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = new FastutilObjectConcurrentHashSet<>();
        set.add("a");
        set.add(null);
        set.add("b");
        return set;
    }

    @Nullable
    private static String same(@Nullable String each) {
        return StoredNullGuard.check(each);
    }

    @Test
    void theGuardFailsOnTheStandInItself() {
        final Object standIn = StoredNull.stored(null);
        assertThrows(AssertionError.class, () -> StoredNullGuard.check(standIn));
    }

    @Test
    void theNullComesBackAsNullFromEveryRead() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        assertTrue(set.contains(null));
        assertNull(set.get(null));
        assertNull(set.addOrGet(null));
        assertFalse(set.add(null));
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(ELEMENTS - 1, set.size());
    }

    @Test
    void noIteratorSpliteratorStreamOrArrayReturnsTheStandIn() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        final ObjectIterator<@Nullable String> iterator = set.iterator();
        int count = 0;
        while (iterator.hasNext()) {
            same(iterator.next());
            count++;
        }
        assertEquals(ELEMENTS, count);
        for (final @Nullable String each : set) {
            same(each);
        }
        set.stream().forEach(each -> same(each));
        set.parallelStream().forEach(each -> same(each));
        set.spliterator().forEachRemaining(each -> same(each));
        for (final Object each : set.toArray()) {
            StoredNullGuard.check(each);
        }
        for (final @Nullable String each : set.toArray(new String[0])) {
            same(each);
        }
        for (final @Nullable String each : set.toArray(String[]::new)) {
            same(each);
        }
        assertEquals(ELEMENTS, set.stream().toList().size());
    }

    @Test
    void noFunctionOfAnyMethodSeesTheStandIn() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        final List<@Nullable String> collected = new ArrayList<>();
        final Consumer<@Nullable String> consumer = each -> collected.add(same(each));
        set.forEach(consumer);
        assertEquals(ELEMENTS, collected.size());
        assertFalse(set.removeIf(each -> "never".equals(same(each))));
        assertTrue(set.removeIf(each -> same(each) == null));
        assertFalse(set.contains(null));
        assertEquals(ELEMENTS - 1, set.size());
    }

    @Test
    void theTextTheHashCodeAndTheEqualityNeverShowTheStandIn() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        final ObjectOpenHashSet<@Nullable String> reference = new ObjectOpenHashSet<>();
        reference.add("a");
        reference.add(null);
        reference.add("b");
        assertEquals(-1, set.toString().indexOf("StoredNull"));
        assertTrue(set.toString().contains("null"));
        assertEquals(reference.hashCode(), set.hashCode());
        assertEquals(reference, set);
        assertEquals(set, reference);
        assertTrue(set.containsAll(reference));
    }

    @Test
    void aCloneAndACopyKeepTheNullAsNull() {
        final FastutilObjectConcurrentHashSet<@Nullable String> set = setWithNull();
        final FastutilObjectConcurrentHashSet<@Nullable String> copy = set.clone();
        final FastutilObjectConcurrentHashSet<@Nullable String> built = new FastutilObjectConcurrentHashSet<>(set);
        for (final FastutilObjectConcurrentHashSet<@Nullable String> each : List.of(copy, built)) {
            assertEquals(set, each);
            assertTrue(each.contains(null));
            for (final @Nullable String element : each) {
                same(element);
            }
        }
    }

    @Test
    void theBytesOfASerializedSetNeverNameTheStandIn() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(setWithNull());
        }
        StoredNullGuard.checkBytes(bytes.toByteArray());
    }

    @Test
    void noPublicOrProtectedMethodOfTheClassDeclaresTheStandInsType() {
        for (final Method method : FastutilObjectConcurrentHashSet.class.getMethods()) {
            assertFalse(mentionsTheStandIn(method), method + " names the stand-in");
        }
        for (final Method method : FastutilObjectConcurrentHashSet.class.getDeclaredMethods()) {
            if (Modifier.isProtected(method.getModifiers())) {
                assertFalse(mentionsTheStandIn(method), method + " names the stand-in");
            }
        }
    }

    private static boolean mentionsTheStandIn(Method method) {
        final List<Class<?>> types = new ArrayList<>(Arrays.asList(method.getParameterTypes()));
        types.add(method.getReturnType());
        for (final Class<?> type : types) {
            if (type == StoredNull.class) {
                return true;
            }
        }
        return false;
    }
}
