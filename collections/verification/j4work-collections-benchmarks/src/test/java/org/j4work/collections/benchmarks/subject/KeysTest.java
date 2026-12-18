package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.measurement.format.KeyKind;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import org.junit.jupiter.api.Test;

class KeysTest {

    private static final int COUNT = 300;
    private static final int BOX_CACHE_HIGH = 127;

    @Test
    void boxedIntKeysAreDistinctObjectsOutsideTheBoxCache() {
        final Keys keys = Keys.create(KeyKind.INT, COUNT);
        final Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());

        for (int index = 0; index < COUNT; index++) {
            assertTrue((Integer) keys.key(index) > BOX_CACHE_HIGH, "key " + index + " is inside the box cache");
            assertTrue(seen.add(keys.key(index)), "key " + index + " is not a distinct object");
            assertNotSame(keys.key(index), keys.value(index));
        }
    }

    @Test
    void stringKeysAllHaveTheSameLength() {
        final Keys keys = Keys.create(KeyKind.OBJECT, COUNT);

        for (int index = 0; index < COUNT; index++) {
            assertEquals(8, ((String) keys.key(index)).length());
        }
    }

    @Test
    void payloadRootsHoldEveryKeyAndValueOnce() {
        final Keys keys = Keys.create(KeyKind.LONG, COUNT);

        assertEquals(2 * COUNT, keys.payloadRoots().size());
    }

    @Test
    void keyKindHasExactlyFourConstantsBecauseBoxedKeysAreNoKeyKind() {
        assertEquals(java.util.List.of("OBJECT", "INT", "LONG", "ENUM"),
                java.util.Arrays.stream(KeyKind.values()).map(Enum::name).toList());
    }

    @Test
    void primitiveKeysLiveInArraysAndBoxedKeysInObjectsWithTheSameValues() {
        final Keys boxed = Keys.create(KeyKind.LONG, COUNT, false);
        final Keys primitive = Keys.create(KeyKind.LONG, COUNT, true);

        for (int index = 0; index < COUNT; index++) {
            assertEquals(primitive.longKey(index), ((Long) boxed.key(index)).longValue());
            assertEquals(Integer.class, boxed.value(index).getClass(), "values are Integer objects for every row");
            assertEquals(boxed.value(index), primitive.value(index));
        }
        assertEquals(COUNT, primitive.payloadRoots().size(), "primitive input data has only its values as payload");
        assertThrows(IllegalArgumentException.class, () -> Keys.create(KeyKind.OBJECT, COUNT, true));
    }
}
