package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * How a name that is not built in is looked up in the providers of the primitive-valued map arms, and how a provider
 * that supplies a name ambiguously is refused.
 */
class PrimitiveMapArmProvidersTest {

    @Test
    void theBuiltInNamesAreExactlyTheSevenThatCreateBuilds() {
        assertEquals(Set.of("jdk", "j4work", "fastutil", "eclipse", "jdkLong", "j4workLong", "jctoolsLong"),
                PrimitiveMapArm.BUILT_IN_NAMES);
        for (final String name : PrimitiveMapArm.BUILT_IN_NAMES) {
            assertEquals(0, PrimitiveMapArm.create(name, 16).count().getAsInt(), name);
        }
    }

    @Test
    void anUnknownNameIsRefused() {
        final IllegalArgumentException refused =
                assertThrows(IllegalArgumentException.class, () -> PrimitiveMapArm.create("nonsense", 16));
        assertEquals("unknown impl: nonsense", refused.getMessage());
    }

    @Test
    void aProviderThatSuppliesABuiltInNameIsRefusedWithBothNames() {
        final PrimitiveMapArmProvider shadowing =
                () -> Map.of("jdk", capacity -> PrimitiveMapArm.create("jdkLong", capacity));
        final IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> PrimitiveMapArmProviders.arms(List.of(shadowing), PrimitiveMapArm.BUILT_IN_NAMES));
        assertTrue(refused.getMessage().contains("arm jdk is supplied by"), refused.getMessage());
        assertTrue(refused.getMessage().contains("although it is built in"), refused.getMessage());
    }

    @Test
    void twoProvidersThatSupplyTheSameNameAreRefusedWithBothSuppliers() {
        final PrimitiveMapArmProvider first =
                () -> Map.of("extra", capacity -> PrimitiveMapArm.create("jdk", capacity));
        final PrimitiveMapArmProvider second =
                () -> Map.of("extra", capacity -> PrimitiveMapArm.create("j4work", capacity));
        final IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> PrimitiveMapArmProviders.arms(List.of(first, second), PrimitiveMapArm.BUILT_IN_NAMES));
        assertTrue(refused.getMessage().contains("arm extra is supplied by both"), refused.getMessage());
    }

    @Test
    void theArmsOfDistinctProvidersAreCollectedByName() {
        final PrimitiveMapArmProvider first =
                () -> Map.of("one", capacity -> PrimitiveMapArm.create("jdk", capacity));
        final PrimitiveMapArmProvider second =
                () -> Map.of("two", capacity -> PrimitiveMapArm.create("j4work", capacity));

        final Map<String, ?> arms =
                PrimitiveMapArmProviders.arms(List.of(first, second), PrimitiveMapArm.BUILT_IN_NAMES);

        assertEquals(Set.of("one", "two"), arms.keySet());
    }
}
