package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The built-in arms of the int-keyed map comparison, and how a name that is not built in is refused.
 */
class IntMapArmTest {

    @ParameterizedTest
    @ValueSource(strings = {"primitive", "primitiveLong", "jdkLong", "jdk", "fastutil", "jctools"})
    void eachBuiltInArmStoresAndFindsAValue(String name) {
        final IntMapArm arm = IntMapArm.create(name, 16);
        assertNull(arm.lookup().apply(7), "absent before the put");
        assertNull(arm.store().put(7, 70), "previous value of a new key");
        assertEquals(70, arm.lookup().apply(7));
        assertEquals(1, arm.count().getAsInt());
    }

    @Test
    void theBuiltInNamesAreExactlyTheSixThatCreateBuilds() {
        assertEquals(Set.of("primitive", "primitiveLong", "jdkLong", "jdk", "fastutil", "jctools"),
                IntMapArm.BUILT_IN_NAMES);
    }

    @Test
    void theArmTemplatedIsNotPublicAndIsRefused() {
        final IllegalArgumentException refused =
                assertThrows(IllegalArgumentException.class, () -> IntMapArm.create("templated", 16));
        assertEquals("unknown impl: templated", refused.getMessage());
    }

    @Test
    void anUnknownNameIsRefused() {
        final IllegalArgumentException refused =
                assertThrows(IllegalArgumentException.class, () -> IntMapArm.create("nonsense", 16));
        assertEquals("unknown impl: nonsense", refused.getMessage());
    }

    @Test
    void aProviderThatSuppliesABuiltInNameIsRefusedWithBothNames() {
        final IntMapArmProvider shadowing = () -> Map.of("jdk", capacity -> IntMapArm.create("jdkLong", capacity));
        final IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> IntMapArmProviders.arms(List.of(shadowing), IntMapArm.BUILT_IN_NAMES));
        assertTrue(refused.getMessage().contains("arm jdk is supplied by"), refused.getMessage());
        assertTrue(refused.getMessage().contains("although it is built in"), refused.getMessage());
    }
}
