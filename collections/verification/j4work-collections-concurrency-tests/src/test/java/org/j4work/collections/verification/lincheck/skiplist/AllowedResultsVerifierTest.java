package org.j4work.collections.verification.lincheck.skiplist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionResult;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionScenario;
import org.jetbrains.kotlinx.lincheck.execution.HBClock;
import org.jetbrains.kotlinx.lincheck.execution.ResultWithClock;
import org.jetbrains.kotlinx.lincheck.util.LincheckResult;
import org.jetbrains.kotlinx.lincheck.util.ValueResult;
import org.jetbrains.kotlinx.lincheck.util.VoidResult;
import org.junit.jupiter.api.Test;

/**
 * The verifier that judges an execution by a table of allowed texts, without a Lincheck run: it takes an allowed text,
 * refuses another with a message that names the text seen and the allowed ones, and the texts are written in the one
 * fixed form. This class holds the table of its own fixture scenario.
 */
public class AllowedResultsVerifierTest {
    private static final int THREADS = 2;

    private static ExecutionScenario pollsOfTheOnlyElement() {
        return new FixedScenarioBuilder()
                .initially(FixedScenarioBuilder.operation(LongSkipListSetScenarioOperations.class, "add", 5))
                .thread(FixedScenarioBuilder.operation(LongSkipListSetScenarioOperations.class, "pollFirst"))
                .thread(FixedScenarioBuilder.operation(LongSkipListSetScenarioOperations.class, "pollLast"))
                .afterwards(FixedScenarioBuilder.operation(LongSkipListSetScenarioOperations.class, "contains", 5))
                .build();
    }

    /**
     * The table the verifier reads from this class.
     */
    public static List<String> allowedTexts(ExecutionScenario scenario) {
        return List.of(
                // The first poll took the element.
                "pollFirst=5 | pollLast=absent | contains(5)=false",
                // The last poll took the element.
                "pollFirst=absent | pollLast=5 | contains(5)=false");
    }

    private static ExecutionResult results(LincheckResult first, LincheckResult last, LincheckResult after) {
        return new ExecutionResult(
                List.of(),
                List.of(List.of(withClock(first)), List.of(withClock(last))),
                List.of(after));
    }

    private static ResultWithClock withClock(LincheckResult result) {
        return new ResultWithClock(result, new HBClock(new int[THREADS]));
    }

    @Test
    void anAllowedTextPasses() {
        final AllowedResultsVerifier verifier = new AllowedResultsVerifier(AllowedResultsVerifierTest.class);

        assertTrue(verifier.verifyResults(pollsOfTheOnlyElement(),
                results(new ValueResult(5L), new ValueResult(null), new ValueResult(false))));
        assertTrue(verifier.verifyResults(pollsOfTheOnlyElement(),
                results(new ValueResult(null), new ValueResult(5L), new ValueResult(false))));
    }

    @Test
    void aTextThatIsNotAllowedFailsAndNamesTheTextSeenAndTheAllowedOnes() {
        final AllowedResultsVerifier verifier = new AllowedResultsVerifier(AllowedResultsVerifierTest.class);

        final AssertionError refused = assertThrows(AssertionError.class, () -> verifier.verifyResults(
                pollsOfTheOnlyElement(), results(new ValueResult(5L), new ValueResult(5L), new ValueResult(false))));

        assertTrue(refused.getMessage().contains("seen:    pollFirst=5 | pollLast=5 | contains(5)=false"),
                refused.getMessage());
        assertTrue(refused.getMessage().contains("pollFirst=5 | pollLast=absent | contains(5)=false"),
                refused.getMessage());
        assertTrue(refused.getMessage().contains("pollFirst=absent | pollLast=5 | contains(5)=false"),
                refused.getMessage());
    }

    @Test
    void anOperationThatReturnsNothingIsWrittenWithoutAResult() {
        final ExecutionScenario scenario = new FixedScenarioBuilder()
                .thread(FixedScenarioBuilder.operation(LongLongSkipListMapScenarioOperations.class, "put", 1, 7))
                .thread(FixedScenarioBuilder.operation(LongLongSkipListMapScenarioOperations.class, "find", 1))
                .afterwards(FixedScenarioBuilder.operation(LongLongSkipListMapScenarioOperations.class, "pollFirst"))
                .build();
        final ExecutionResult results = new ExecutionResult(
                List.of(),
                List.of(List.of(withClock(VoidResult.INSTANCE)), List.of(withClock(new ValueResult(7L)))),
                List.of(new ValueResult("(1,7)")));

        assertEquals("put(1,7) | find(1)=7 | pollFirst=(1,7)", ResultTexts.execution(scenario, results));
        assertEquals("[] put(1,7) | find(1) | pollFirst", ResultTexts.scenario(scenario));
    }
}
