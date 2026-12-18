package org.j4work.collections.reports.results;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.j4work.collections.measurement.format.PrimitiveMapOperations;
import org.junit.jupiter.api.Test;

/**
 * The operations of the results page of the primitive maps. The paired run that produces its raw file lists the same
 * operations in the same order (both read {@code PrimitiveMapOperations} of the format module, and
 * {@code PrimitiveMapPairedRunTest} holds the run to it), so that every
 * operation of the run has a row on the page and the page has no row the run does not measure.
 */
class PrimitiveMapResultsSuiteTest {

    private static final Set<String> NEW_OPERATIONS = Set.of("removeThenPut", "replace", "replaceIfEqual", "compute",
            "merge");

    @Test
    void theSuiteListsTheOperationsOfThePairedRunInTheOrderOfTheRun() {
        final List<String> page = PairedResultsPage.maps().operations();

        assertEquals(PrimitiveMapOperations.NAMES, page);
        assertTrue(page.containsAll(NEW_OPERATIONS));
    }

    @Test
    void theNewOperationsHaveNoExpectationAndEveryUnsupportedArmIsASuiteArm() {
        final PairedResultsPage.Suite suite = PairedResultsPage.maps();
        final List<String> arms = suite.arms().stream().map(PairedResultsPage.Arm::name).toList();

        for (final PairedResultsPage.Expectation expectation : suite.expectations()) {
            assertFalse(expectation.operations().stream().anyMatch(NEW_OPERATIONS::contains),
                    "the new operations are reported only");
        }
        suite.unsupported().forEach((operation, armNames) -> {
            assertTrue(suite.operations().contains(operation), operation);
            assertTrue(arms.containsAll(armNames), armNames.toString());
        });
    }
}
