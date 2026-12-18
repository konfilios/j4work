package org.j4work.collections.chm.eclipse.generic.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The round trip of the adapter through its serial form: the same class, the same mappings and the same table policy.
 */
class EclipseObjectObjectConcurrentHashMapSerializationTest {

    private static final int INITIAL_LENGTH = 64;

    @SuppressWarnings("unchecked")
    private static EclipseObjectObjectConcurrentHashMap<String, Integer> roundTrip(
            EclipseObjectObjectConcurrentHashMap<String, Integer> map) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(map);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (EclipseObjectObjectConcurrentHashMap<String, Integer>) in.readObject();
        }
    }

    @Test
    void aMapWithANonDefaultPolicyComesBackEqualWithTheSamePolicy() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withInitialTableLength(INITIAL_LENGTH)
                .withShrinkOnClear(!TablePolicy.DEFAULT.shrinkOnClear());
        assertNotEquals(TablePolicy.DEFAULT.initialTableLength(), policy.initialTableLength());
        final EclipseObjectObjectConcurrentHashMap<String, Integer> map =
                new EclipseObjectObjectConcurrentHashMap<>(policy);
        for (int count = 0; count < 100; count++) {
            map.put("key" + count, count);
        }
        final EclipseObjectObjectConcurrentHashMap<String, Integer> restored = roundTrip(map);
        assertEquals(EclipseObjectObjectConcurrentHashMap.class, restored.getClass());
        assertEquals(map, restored);
        assertEquals(policy.initialTableLength(), restored.policy().initialTableLength());
        assertEquals(policy.shrinkOnClear(), restored.policy().shrinkOnClear());
        assertEquals(policy.growthLoadFactor(), restored.policy().growthLoadFactor());
    }

    @Test
    void anEmptyMapComesBackEmpty() throws Exception {
        final EclipseObjectObjectConcurrentHashMap<String, Integer> restored =
                roundTrip(new EclipseObjectObjectConcurrentHashMap<>());
        assertEquals(0, restored.size());
    }
}
