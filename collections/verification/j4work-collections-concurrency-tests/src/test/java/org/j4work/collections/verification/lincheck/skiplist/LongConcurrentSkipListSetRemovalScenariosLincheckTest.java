package org.j4work.collections.verification.lincheck.skiplist;

import static org.j4work.collections.verification.lincheck.skiplist.FixedScenarioBuilder.operation;

import org.jetbrains.kotlinx.lincheck.Actor;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionScenario;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Fixed scenarios of a removal against a second removal and against a reinsertion of the same element, on the
 * primitive long skip list set, judged by linearizability against the sequential specification of the random test. The
 * set holds 5; one thread removes it while the other removes it too ({@code removalAgainstRemoval}: exactly one
 * removal succeeds) or adds it ({@code removalAgainstReinsertion}); afterwards the element is read.
 *
 * <p>Parameters: each scenario runs model checking with 1,000 invocations and stress with 10,000, one fixed scenario
 * each, no random scenario.
 */
public class LongConcurrentSkipListSetRemovalScenariosLincheckTest extends LongSkipListSetScenarioOperations {
    private static final int MODEL_CHECKING_INVOCATIONS = 1_000;
    private static final int STRESS_INVOCATIONS = 10_000;

    private static Actor op(String name, int... arguments) {
        return operation(LongSkipListSetScenarioOperations.class, name, arguments);
    }

    private static ExecutionScenario removalAgainstRemoval() {
        return new FixedScenarioBuilder()
                .initially(op("add", 5))
                .thread(op("remove", 5))
                .thread(op("remove", 5))
                .afterwards(op("contains", 5))
                .build();
    }

    private static ExecutionScenario removalAgainstReinsertion() {
        return new FixedScenarioBuilder()
                .initially(op("add", 5))
                .thread(op("remove", 5))
                .thread(op("add", 5))
                .afterwards(op("contains", 5))
                .build();
    }

    private void modelCheck(ExecutionScenario scenario) {
        new ModelCheckingOptions()
                .iterations(0)
                .invocationsPerIteration(MODEL_CHECKING_INVOCATIONS)
                .addCustomScenario(scenario)
                .sequentialSpecification(LongConcurrentSkipListSetLincheckTest.SequentialLongSet.class)
                .check(getClass());
    }

    private void stress(ExecutionScenario scenario) {
        new StressOptions()
                .iterations(0)
                .invocationsPerIteration(STRESS_INVOCATIONS)
                .addCustomScenario(scenario)
                .sequentialSpecification(LongConcurrentSkipListSetLincheckTest.SequentialLongSet.class)
                .check(getClass());
    }

    @Test
    void removalAgainstRemovalModelChecking() {
        modelCheck(removalAgainstRemoval());
    }

    @Test
    void removalAgainstRemovalStress() {
        stress(removalAgainstRemoval());
    }

    @Test
    void removalAgainstReinsertionModelChecking() {
        modelCheck(removalAgainstReinsertion());
    }

    @Test
    void removalAgainstReinsertionStress() {
        stress(removalAgainstReinsertion());
    }
}
