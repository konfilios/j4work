package org.j4work.collections.chm.readable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.j4work.collections.chm.TablePolicy;
import org.junit.jupiter.api.Test;

/**
 * The plain map comes back from a stream with its table policy, the part of the policy tests of the hash map module
 * that the public surface can state (the table itself is probed in that module, for the viewless map, whose table is
 * the same).
 */
class PolicySerializationTest {

    @SuppressWarnings("unchecked")
    private static <T> T roundTrip(T original) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (T) in.readObject();
        }
    }

    @Test
    void aMapComesBackWithItsPolicy() throws Exception {
        final TablePolicy[] policies = {TablePolicy.DEFAULT, TablePolicy.SMALL,
                TablePolicy.DEFAULT.withShrinkOnClear(true)};
        for (final TablePolicy policy : policies) {
            final ObjectObjectConcurrentHashMap<Integer, String> map = new ObjectObjectConcurrentHashMap<>(policy);
            for (int key = 0; key < 100; key++) {
                map.put(key, "v" + key);
            }

            final ObjectObjectConcurrentHashMap<Integer, String> restored = roundTrip(map);

            assertEquals(policy, restored.policy());
            assertEquals(map, restored);
            assertEquals(100, restored.size());
        }
    }

    @Test
    void anEmptyMapComesBackWithItsPolicy() throws Exception {
        final TablePolicy policy = TablePolicy.DEFAULT.withShrinkOnClear(true);

        final ObjectObjectConcurrentHashMap<Integer, String> restored =
                roundTrip(new ObjectObjectConcurrentHashMap<Integer, String>(policy));

        assertEquals(policy, restored.policy());
        assertTrue(restored.isEmpty());
        restored.put(1, "one");
        assertEquals("one", restored.get(1));
    }
}
