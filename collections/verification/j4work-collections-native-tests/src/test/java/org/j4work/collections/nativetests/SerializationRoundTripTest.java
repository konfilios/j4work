package org.j4work.collections.nativetests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Writes one instance of every serializable class that a user can obtain, reads it back and compares. It runs on the
 * JVM in every build and as native code in the native profile, where a class missing from the reachability metadata
 * fails here with a {@link ClassNotFoundException} naming it. Every class is tried, and the failures are reported
 * together, one line per class.
 */
class SerializationRoundTripTest {

    @Test
    void everyInstanceIsReadBackEqual() {
        final List<String> failures = new ArrayList<>();
        for (final Object original : RoundTripInstances.create()) {
            final String className = original.getClass().getName();
            try {
                if (!isEqualAfterRoundTrip(original)) {
                    failures.add(className + ": read back different");
                }
            } catch (IOException | ClassNotFoundException | RuntimeException failure) {
                failures.add(className + ": " + failure);
            }
        }

        assertTrue(failures.isEmpty(), "round trip failed for " + failures.size() + " classes:\n"
                + String.join("\n", failures));
    }

    private static boolean isEqualAfterRoundTrip(final Object original) throws IOException, ClassNotFoundException {
        final Object restored = roundTrip(original);
        if (original instanceof Collection<?> collection && !(original instanceof Set<?>)) {
            return new HashSet<>(collection).equals(new HashSet<>((Collection<?>) restored));
        }
        return original.equals(restored);
    }

    private static Object roundTrip(final Object original) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return in.readObject();
        }
    }
}
