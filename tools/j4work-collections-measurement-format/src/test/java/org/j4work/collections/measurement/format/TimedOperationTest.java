package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TimedOperationTest {

    @Test
    void theMethodNamesAreUnique() {
        final Set<String> names = new HashSet<>();
        for (final TimedOperation operation : TimedOperation.values()) {
            assertTrue(names.add(operation.method()), operation.method());
        }
    }

    @Test
    void theCoreOperationsOfTheMapsAndTheSetsArePinned() {
        final List<String> maps = Arrays.stream(TimedOperation.Group.values())
                .flatMap(group -> TimedOperation.core("map", group).stream()).map(TimedOperation::method).toList();
        final List<String> sets = Arrays.stream(TimedOperation.Group.values())
                .flatMap(group -> TimedOperation.core("set", group).stream()).map(TimedOperation::method).toList();

        assertEquals(List.of("getHit", "getMiss", "containsHit", "chainOnly", "putNewChurn", "putExisting",
                "growFromEmpty", "mixed90To10", "size", "isEmpty", "iterateKeys", "snapshot", "snapshotIterate"),
                maps);
        assertEquals(List.of("containsHit", "containsMiss", "chainOnly", "putNewChurn", "growFromEmpty",
                "mixed90To10", "size", "isEmpty", "iterateKeys"), sets);
    }

    @Test
    void mapOnlyOperationsDoNotApplyToSetsAndTheFourThreadOperationsAreTheContendedOnes() {
        assertFalse(TimedOperation.GET_HIT.appliesTo("set"));
        assertTrue(TimedOperation.CONTAINS_HIT.appliesTo("set"));
        final List<String> atFour = Arrays.stream(TimedOperation.values()).filter(TimedOperation::atFourThreads)
                .map(TimedOperation::method).toList();
        assertEquals(List.of("getHit", "containsHit", "putNewChurn", "mixed90To10"), atFour);
    }
}
