package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.Object2ObjectFunction;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The stand-in for a stored null never leaves the object map adapter. This test names the places one by one on a map
 * that holds a null key and a null value: every method that hands out a key or a value (each view and iterator, entry,
 * spliterator, stream, callback, function argument, result, text, clone and serial form) is walked and each one passed
 * through {@link StoredNullGuard}, a method of the class that takes or returns a key or a value is called with null,
 * and no public method of the class declares the stand-in's type. The guard is shown to fail on the stand-in itself.
 */
class FastutilObject2ObjectConcurrentHashMapMarkerNeverLeaksTest {

    private static final int ENTRIES = 3;

    private static FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> mapWithNulls() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>();
        map.put("a", "x");
        map.put(null, null);
        map.put("b", null);
        return map;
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
    void theNullsComeBackAsNullsFromEveryRead() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = mapWithNulls();
        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
        assertNull(map.getOrDefault(null, "the given default"));
        assertNull(map.get("b"));
        assertNull(map.put(null, null));
        assertNull(map.putIfAbsent(null, "never entered"));
        assertNull(map.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(ENTRIES - 1, map.size());
        assertNull(map.defaultReturnValue());
    }

    @Test
    void noViewIteratorEntrySpliteratorOrStreamReturnsTheStandIn() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = mapWithNulls();
        int count = 0;
        for (final String key : map.keySet()) {
            same(key);
            count++;
        }
        for (final String value : map.values()) {
            same(value);
            count++;
        }
        for (final Object2ObjectMap.Entry<@Nullable String, @Nullable String> entry : map.object2ObjectEntrySet()) {
            same(entry.getKey());
            same(entry.getValue());
            count++;
        }
        assertEquals(ENTRIES * 3, count);
        map.object2ObjectEntrySet().fastForEach(entry -> same(entry.getValue()));
        map.keySet().stream().forEach(key -> same(key));
        map.values().parallelStream().forEach(value -> same(value));
        map.entrySet().stream().forEach(entry -> same(entry.getKey()));
        map.keySet().spliterator().forEachRemaining(key -> same(key));
        for (final Object each : map.keySet().toArray()) {
            StoredNullGuard.check(each);
        }
        for (final Object each : map.values().toArray()) {
            StoredNullGuard.check(each);
        }
    }

    @Test
    void noFunctionOfAnyMethodSeesTheStandIn() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = mapWithNulls();
        final List<@Nullable String> collected = new ArrayList<>();
        final BiConsumer<@Nullable String, @Nullable String> consumer = (key, value) -> {
            collected.add(same(key));
            collected.add(same(value));
        };
        map.forEach(consumer);
        assertEquals(ENTRIES * 2, collected.size());
        map.replaceAll((key, value) -> same(value));
        assertTrue(map.values().removeIf(value -> same(value) == null));
        final Function<@Nullable String, @Nullable String> mapping = key -> same(key);
        map.computeIfAbsent(null, mapping);
        map.compute(null, (key, value) -> same(value));
        map.compute("b", (key, value) -> same(value));
        map.merge("a", "y", (old, given) -> same(old) + given);
        map.computeIfPresent("a", (key, value) -> same(value));
        map.computeIfPresent(null, (key, value) -> same(value));
        final Object2ObjectFunction<@Nullable String, @Nullable String> fastutilMapping =
                key -> StoredNullGuard.check(key) == null ? null : "mapped";
        map.computeIfAbsent("z", fastutilMapping);
    }

    @Test
    void theTextTheHashCodeAndTheEqualityNeverShowTheStandIn() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = mapWithNulls();
        final Object2ObjectOpenHashMap<@Nullable String, @Nullable String> reference = new Object2ObjectOpenHashMap<>();
        reference.put("a", "x");
        reference.put(null, null);
        reference.put("b", null);
        assertEquals(-1, map.toString().indexOf("StoredNull"));
        assertEquals(-1, map.keySet().toString().indexOf("StoredNull"));
        assertEquals(-1, map.values().toString().indexOf("StoredNull"));
        assertEquals(-1, map.entrySet().toString().indexOf("StoredNull"));
        assertEquals(reference.hashCode(), map.hashCode());
        assertEquals(reference, map);
        assertEquals(map, reference);
        assertEquals(reference.toString().length(), map.toString().length());
    }

    @Test
    void aCloneAndACopyKeepTheNullsAsNulls() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map = mapWithNulls();
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> copy = map.clone();
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> built =
                new FastutilObject2ObjectConcurrentHashMap<>(map);
        for (final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> each
                : List.of(copy, built)) {
            assertEquals(map, each);
            assertTrue(each.containsKey(null));
            each.forEach((key, value) -> {
                same(key);
                same(value);
            });
        }
    }

    @Test
    void theBytesOfASerializedMapNeverNameTheStandIn() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(mapWithNulls());
        }
        StoredNullGuard.checkBytes(bytes.toByteArray());
    }

    @Test
    void noPublicOrProtectedMethodOfTheClassDeclaresTheStandInsType() {
        for (final Method method : FastutilObject2ObjectConcurrentHashMap.class.getMethods()) {
            assertFalse(mentionsTheStandIn(method), method + " names the stand-in");
        }
        for (final Method method : FastutilObject2ObjectConcurrentHashMap.class.getDeclaredMethods()) {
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
