package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * The arms of the stored-instance comparison on a populated set and on a seeded sequence of the three operations. The
 * result of an operation is checked as the instance answered, not only as a value: the arms {@code jdk} and
 * {@code stored} answer the instance the set stores, the arm {@code set} answers the argument, which is all that
 * boolean operations can give.
 */
class StoredInstanceArmTest {

    private static final List<String> IMPLS = List.of("jdk", "set", "stored");
    private static final List<String> STORING_IMPLS = List.of("jdk", "stored");
    private static final int DISTINCT_ELEMENTS = 200;
    private static final int STEPS = 20_000;
    /**
     * Above the range of the cached {@code Integer} objects, so that each {@code Integer.valueOf} is a new object.
     */
    private static final int FIRST_UNCACHED_VALUE = 1000;

    private static int sizeOf(Object root) {
        if (root instanceof Map<?, ?> map) {
            return map.size();
        }
        return ((Collection<?>) root).size();
    }

    @Test
    void anUnknownNameIsRefused() {
        final IllegalArgumentException refused =
                assertThrows(IllegalArgumentException.class, () -> StoredInstanceArm.create("nonsense", 16));
        assertEquals("unknown impl: nonsense", refused.getMessage());
    }

    @Test
    void theArmsAnswerAsTheModelOfTheStoredInstancesOnASeededSequence() {
        for (final String impl : IMPLS) {
            final boolean storing = STORING_IMPLS.contains(impl);
            final StoredInstanceArm arm = StoredInstanceArm.create(impl, 16);
            final Map<Integer, Integer> model = new HashMap<>();
            final Random random = new Random(42);
            for (int step = 0; step < STEPS; step++) {
                final Integer argument = Integer.valueOf(FIRST_UNCACHED_VALUE + random.nextInt(DISTINCT_ELEMENTS));
                final String where = impl + " step " + step + " element " + argument;
                switch (random.nextInt(3)) {
                    case 0 -> {
                        final Integer stored = model.get(argument);
                        final Integer expected = stored == null || storing ? stored : argument;
                        assertSame(expected, arm.find().apply(argument), where + " find");
                    }
                    case 1 -> {
                        final Integer stored = model.computeIfAbsent(argument, key -> key);
                        assertSame(storing ? stored : argument, arm.addOrGet().apply(argument), where + " addOrGet");
                    }
                    default -> {
                        final Integer stored = model.remove(argument);
                        final Integer expected = stored == null || storing ? stored : argument;
                        assertSame(expected, arm.removeAndGet().apply(argument), where + " removeAndGet");
                    }
                }
                assertEquals(model.size(), sizeOf(arm.root()), where + " size");
            }
        }
    }

    @Test
    void theStoringArmsAnswerTheStoredInstanceAndNotTheArgument() {
        for (final String impl : STORING_IMPLS) {
            final StoredInstanceArm arm = StoredInstanceArm.create(impl, 16);
            final Integer stored = Integer.valueOf(FIRST_UNCACHED_VALUE);
            final Integer equal = Integer.valueOf(FIRST_UNCACHED_VALUE);
            assertNotSame(stored, equal, "two equal objects that are not the same object");

            assertSame(stored, arm.addOrGet().apply(stored), impl + " adds the argument");
            assertSame(stored, arm.addOrGet().apply(equal), impl + " addOrGet of an equal element");
            assertSame(stored, arm.find().apply(equal), impl + " find of an equal element");
            assertSame(stored, arm.removeAndGet().apply(equal), impl + " removeAndGet of an equal element");

            assertNull(arm.find().apply(stored), impl + " nothing left after removeAndGet");
            assertNull(arm.removeAndGet().apply(stored), impl + " removeAndGet of an absent element");
            assertEquals(0, sizeOf(arm.root()), impl);
        }
    }

    @Test
    void theBooleanArmAnswersTheArgumentWhereTheElementIsPresentAndNullWhereItIsNot() {
        final StoredInstanceArm arm = StoredInstanceArm.create("set", 16);
        final Integer stored = Integer.valueOf(FIRST_UNCACHED_VALUE);
        final Integer equal = Integer.valueOf(FIRST_UNCACHED_VALUE);

        assertNull(arm.find().apply(stored));
        assertSame(stored, arm.addOrGet().apply(stored));
        assertSame(equal, arm.find().apply(equal));
        assertSame(equal, arm.removeAndGet().apply(equal));
        assertNull(arm.removeAndGet().apply(equal));
        assertEquals(0, sizeOf(arm.root()));
    }
}
