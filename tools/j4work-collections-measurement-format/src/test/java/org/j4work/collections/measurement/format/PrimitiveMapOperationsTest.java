package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The operation list of the primitive-map suite, pinned to the operations and the order it has today.
 */
class PrimitiveMapOperationsTest {

    @Test
    void theListIsTheOneOfTheResultsPageInPageOrder() {
        assertEquals(List.of("getHit", "getHitDependent", "getMiss", "getMissDependent", "putOverwrite", "putNew",
                "addAndGet", "removeThenPut", "replace", "replaceIfEqual", "compute", "merge"),
                PrimitiveMapOperations.NAMES);
    }
}
