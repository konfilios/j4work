package org.j4work.collections.verification.lincheck.skiplist;

import static org.j4work.collections.verification.lincheck.skiplist.FixedScenarioBuilder.operation;

import org.jetbrains.kotlinx.lincheck.Actor;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionScenario;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Fixed scenarios of a removal against each operation that writes the value of an existing key, on the primitive int
 * to double skip list map, judged by linearizability against the sequential specification of the random test. The map
 * holds key 5 with value 1; one thread removes key 5 while the other replaces its value in one of five ways
 * ({@code replace}, {@code replaceExpected}, {@code put}, {@code addAndGet}, {@code merge}); afterwards the key
 * is read. A write that finds the node under its monitor already deleted must search again and not report success on a
 * mapping that is gone. A sixth scenario removes the key only if it holds the value 1, against {@code replace}.
 *
 * <p>Three more scenarios pin the value equality of the map, which compares values by their bit pattern: a NaN is the
 * same value as itself, and 0.0 differs from -0.0. {@code nanRemovalAgainstNanReplacement}: key 5 holds NaN, and
 * {@code remove(5, NaN)} runs against {@code replace(5, NaN, 1.0)}; exactly one of the two succeeds.
 * {@code zeroReplacementAgainstNegativeZeroReplacement}: key 5 holds -0.0, and {@code replace(5, 0.0, 1.0)} runs
 * against {@code replace(5, -0.0, 2.0)}; the first always fails, the second succeeds and the key holds 2.0.
 * {@code negativeZeroRemovalAgainstZeroPut}: key 5 holds -0.0, and {@code remove(5, -0.0)} runs against
 * {@code put(5, 0.0)}; the removal succeeds if it came first and fails if the put came first, and the key holds 0.0
 * at the end either way. Each result is part of the scenario and the sequential specification decides, with the
 * values compared as boxed doubles, which compare the bit patterns and equal a NaN to itself.
 *
 * <p>The remover reports the value it removed ({@code removeValue}), not a boolean. A write that reports success on a
 * mapping that is already deleted is visible only when the removal says which value it removed: with a boolean the
 * execution reads as the write followed by the removal, and no scenario could fail. With the removed value, a removal
 * that returns the old value together with a write that reports success and a final read that finds nothing has no
 * sequential explanation.
 *
 * <p>Parameters: each scenario runs model checking with 1,000 invocations and stress with 10,000, one fixed scenario
 * each, no random scenario.
 */
public class IntDoubleConcurrentSkipListMapRemovalScenariosLincheckTest extends IntDoubleSkipListMapScenarioOperations {
    private static final int MODEL_CHECKING_INVOCATIONS = 1_000;
    private static final int STRESS_INVOCATIONS = 10_000;

    private static Actor op(String name, int... arguments) {
        return operation(IntDoubleSkipListMapScenarioOperations.class, name, arguments);
    }

    private static ExecutionScenario removalAgainstReplace() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("removeValue", 5))
                .thread(op("replace", 5, 2))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario removalAgainstReplaceExpected() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("removeValue", 5))
                .thread(op("replaceExpected", 5, 1, 2))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario removalAgainstPut() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("removeValue", 5))
                .thread(op("put", 5, 2))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario removalAgainstAddAndGet() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("removeValue", 5))
                .thread(op("addAndGet", 5, 1))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario removalAgainstMerge() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("removeValue", 5))
                .thread(op("merge", 5, 1))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario expectedRemovalAgainstReplace() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("removeExpected", 5, 1))
                .thread(op("replace", 5, 2))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario nanRemovalAgainstNanReplacement() {
        return new FixedScenarioBuilder()
                .initially(op("putNaN", 5))
                .thread(op("removeNaN", 5))
                .thread(op("replaceNaN", 5, 1))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario zeroReplacementAgainstNegativeZeroReplacement() {
        return new FixedScenarioBuilder()
                .initially(op("putNegativeZero", 5))
                .thread(op("replaceZero", 5, 1))
                .thread(op("replaceNegativeZero", 5, 2))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario negativeZeroRemovalAgainstZeroPut() {
        return new FixedScenarioBuilder()
                .initially(op("putNegativeZero", 5))
                .thread(op("removeNegativeZero", 5))
                .thread(op("putZero", 5))
                .afterwards(op("find", 5))
                .build();
    }

    private void modelCheck(ExecutionScenario scenario) {
        new ModelCheckingOptions()
                .iterations(0)
                .invocationsPerIteration(MODEL_CHECKING_INVOCATIONS)
                .addCustomScenario(scenario)
                .sequentialSpecification(IntDoubleConcurrentSkipListMapLincheckTest.SequentialIntDoubleMap.class)
                .check(getClass());
    }

    private void stress(ExecutionScenario scenario) {
        new StressOptions()
                .iterations(0)
                .invocationsPerIteration(STRESS_INVOCATIONS)
                .addCustomScenario(scenario)
                .sequentialSpecification(IntDoubleConcurrentSkipListMapLincheckTest.SequentialIntDoubleMap.class)
                .check(getClass());
    }

    @Test
    void removalAgainstReplaceModelChecking() {
        modelCheck(removalAgainstReplace());
    }

    @Test
    void removalAgainstReplaceStress() {
        stress(removalAgainstReplace());
    }

    @Test
    void removalAgainstReplaceExpectedModelChecking() {
        modelCheck(removalAgainstReplaceExpected());
    }

    @Test
    void removalAgainstReplaceExpectedStress() {
        stress(removalAgainstReplaceExpected());
    }

    @Test
    void removalAgainstPutModelChecking() {
        modelCheck(removalAgainstPut());
    }

    @Test
    void removalAgainstPutStress() {
        stress(removalAgainstPut());
    }

    @Test
    void removalAgainstAddAndGetModelChecking() {
        modelCheck(removalAgainstAddAndGet());
    }

    @Test
    void removalAgainstAddAndGetStress() {
        stress(removalAgainstAddAndGet());
    }

    @Test
    void removalAgainstMergeModelChecking() {
        modelCheck(removalAgainstMerge());
    }

    @Test
    void removalAgainstMergeStress() {
        stress(removalAgainstMerge());
    }

    @Test
    void expectedRemovalAgainstReplaceModelChecking() {
        modelCheck(expectedRemovalAgainstReplace());
    }

    @Test
    void expectedRemovalAgainstReplaceStress() {
        stress(expectedRemovalAgainstReplace());
    }

    @Test
    void nanRemovalAgainstNanReplacementModelChecking() {
        modelCheck(nanRemovalAgainstNanReplacement());
    }

    @Test
    void nanRemovalAgainstNanReplacementStress() {
        stress(nanRemovalAgainstNanReplacement());
    }

    @Test
    void zeroReplacementAgainstNegativeZeroReplacementModelChecking() {
        modelCheck(zeroReplacementAgainstNegativeZeroReplacement());
    }

    @Test
    void zeroReplacementAgainstNegativeZeroReplacementStress() {
        stress(zeroReplacementAgainstNegativeZeroReplacement());
    }

    @Test
    void negativeZeroRemovalAgainstZeroPutModelChecking() {
        modelCheck(negativeZeroRemovalAgainstZeroPut());
    }

    @Test
    void negativeZeroRemovalAgainstZeroPutStress() {
        stress(negativeZeroRemovalAgainstZeroPut());
    }
}
