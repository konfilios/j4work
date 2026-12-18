package org.j4work.collections.chm.fastutil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import org.j4work.collections.chm.TablePolicy;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * Every constructor of the object map against fastutil's own open hash map: the same entries, a null key and a null
 * value held, a load factor inside the range of the table policy and refused outside it, arrays
 * of different lengths refused, the default return value initial in a copy and kept by {@code clone}, and
 * {@code ensureCapacity}, which does nothing.
 */
class FastutilObject2ObjectConcurrentHashMapConstructionTest {

    private static final int ENTRY_COUNT = 40;
    private static final float LOAD_FACTOR = 0.5f;
    private static final float LOAD_FACTOR_OUT_OF_RANGE = -1f;
    private static final int INITIAL_LENGTH = 64;
    private static final int CAPACITY = 1000;

    private static @Nullable String[] keys() {
        final @Nullable String[] keys = new String[ENTRY_COUNT];
        for (int index = 1; index < ENTRY_COUNT; index++) {
            keys[index] = "key-" + index;
        }
        return keys;
    }

    private static @Nullable String[] values() {
        final @Nullable String[] values = new String[ENTRY_COUNT];
        for (int index = 0; index < ENTRY_COUNT; index++) {
            values[index] = index % 5 == 0 ? null : "value-" + index;
        }
        return values;
    }

    private static Object2ObjectOpenHashMap<@Nullable String, @Nullable String> reference() {
        return new Object2ObjectOpenHashMap<>(keys(), values());
    }

    private static void assertSameAsReference(Map<@Nullable String, @Nullable String> map) {
        assertEquals(reference(), map);
        assertEquals(map, reference());
        assertEquals(reference().hashCode(), map.hashCode());
        assertEquals(ENTRY_COUNT, map.size());
        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
    }

    @Test
    void theConstructorsThatTakeNoSourceGiveEmptyUsableMaps() {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        final FastutilObject2ObjectConcurrentHashMap<?, ?>[] maps = {new FastutilObject2ObjectConcurrentHashMap<>(),
                new FastutilObject2ObjectConcurrentHashMap<>(CAPACITY),
                new FastutilObject2ObjectConcurrentHashMap<>(policy),
                new FastutilObject2ObjectConcurrentHashMap<>(CAPACITY, policy),
                new FastutilObject2ObjectConcurrentHashMap<>(CAPACITY, LOAD_FACTOR)};
        for (final FastutilObject2ObjectConcurrentHashMap<?, ?> map : maps) {
            assertTrue(map.isEmpty());
            assertNull(map.defaultReturnValue());
        }
        assertEquals(INITIAL_LENGTH, maps[2].policy().initialTableLength());
        assertEquals(LOAD_FACTOR, maps[4].policy().growthLoadFactor());
    }

    @Test
    void theConstructorsThatCopyAMapGiveTheSameEntries() {
        final Map<@Nullable String, @Nullable String> source = new HashMap<>(reference());
        final Object2ObjectMap<@Nullable String, @Nullable String> fastutilSource = reference();
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH);
        assertSameAsReference(new FastutilObject2ObjectConcurrentHashMap<>(source));
        assertSameAsReference(new FastutilObject2ObjectConcurrentHashMap<>(source, LOAD_FACTOR));
        assertSameAsReference(new FastutilObject2ObjectConcurrentHashMap<>(source, policy));
        assertSameAsReference(new FastutilObject2ObjectConcurrentHashMap<>(fastutilSource));
        assertSameAsReference(new FastutilObject2ObjectConcurrentHashMap<>(fastutilSource, LOAD_FACTOR));
        assertSameAsReference(new FastutilObject2ObjectConcurrentHashMap<>(fastutilSource, policy));
    }

    @Test
    void theConstructorsThatTakeArraysGiveTheSameEntriesAndTheLastValueOfARepeatedKey() {
        assertSameAsReference(new FastutilObject2ObjectConcurrentHashMap<>(keys(), values()));
        assertSameAsReference(new FastutilObject2ObjectConcurrentHashMap<>(keys(), values(), LOAD_FACTOR));
        final String[] twice = {"a", "a"};
        final String[] valuesOfTwice = {"first", "last"};
        assertEquals("last", new FastutilObject2ObjectConcurrentHashMap<>(twice, valuesOfTwice).get("a"));
    }

    @Test
    void aCopyHasTheInitialDefaultReturnValueAndACloneKeepsIt() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>(reference());
        map.defaultReturnValue("the default");
        assertNull(new FastutilObject2ObjectConcurrentHashMap<>(map).defaultReturnValue());
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> copy = map.clone();
        assertNotSame(map, copy);
        assertEquals(map, copy);
        assertEquals("the default", copy.defaultReturnValue());
        assertEquals(map.policy().initialTableLength(), copy.policy().initialTableLength());
        copy.put("another", "value");
        assertEquals(ENTRY_COUNT, map.size());
    }

    @Test
    void aLoadFactorOutsideTheRangeOfThePolicyAndANegativeCapacityAreRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String>(CAPACITY,
                        LOAD_FACTOR_OUT_OF_RANGE));
        assertThrows(IllegalArgumentException.class,
                () -> new FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String>(-1));
    }

    @Test
    void arraysOfDifferentLengthsAreRefusedWithBothLengthsInTheMessage() {
        final IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> new FastutilObject2ObjectConcurrentHashMap<>(new String[] {"a", "b"}, new String[] {"c"}));
        final String message = String.valueOf(refused.getMessage());
        assertTrue(message.contains("2") && message.contains("1"), message);
    }

    @Test
    void ensureCapacityChangesNothing() {
        final FastutilObject2ObjectConcurrentHashMap<@Nullable String, @Nullable String> map =
                new FastutilObject2ObjectConcurrentHashMap<>(reference());
        map.ensureCapacity(CAPACITY);
        assertSameAsReference(map);
    }
}
