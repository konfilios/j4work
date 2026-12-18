package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The library-gap table of the map suite, pinned to the arms and operations it names today.
 */
class UnsupportedOperationsTest {

    @Test
    void theMapTableNamesTheSameOperationsAndArmsAsBefore() {
        assertEquals(Map.of("replace", Set.of("eclipse"), "replaceIfEqual", Set.of("eclipse", "jctoolsLong"),
                "compute", Set.of("fastutil"), "merge", Set.of("eclipse")), UnsupportedOperations.MAP);
    }
}
