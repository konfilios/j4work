package org.j4work.collections.verification.lincheck.skiplist;

import static org.j4work.collections.verification.lincheck.skiplist.FixedScenarioBuilder.operation;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap;
import org.jetbrains.kotlinx.lincheck.Actor;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionScenario;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Fixed scenarios of the object-valued skip list map from long keys to {@link String} values, where a node is deleted
 * by writing null into its value. Every scenario has one key, and one thread removes it while the other writes its
 * value or removes it too; the removal scenarios are judged by linearizability against the sequential specification
 * {@link SequentialStringMap}, a {@link TreeMap}. The map holds key 5 with the value "1" and a final {@code find}
 * reads the key afterwards.
 *
 * <ul>
 *   <li>{@code removalAgainstReplace}, {@code removalAgainstReplaceExpected}, {@code removalAgainstPut},
 *       {@code removalAgainstCompute} and {@code removalAgainstMerge}: {@code removeValue} against each way of
 *       writing the value of an existing key. A write that finds the value already null must not report success on a
 *       mapping that is gone.
 *   <li>{@code expectedRemovalAgainstReplace}: {@code removeExpected}, which compares by {@code equals} (the
 *       expected value is a new {@link String}), against {@code replace}.
 *   <li>{@code twoRemovals}: two {@code removeValue} of one key; exactly one is handed the value.
 *   <li>{@code pollFirstAgainstPutOfASmallerKey}: key 5 holds "1", one thread polls the first mapping while the
 *       other puts key 1. A poll is not linearizable, so this scenario is judged against the table of the results the
 *       promise of a poll allows (see {@link AllowedResultsVerifier}): the poll hands over (5,1) or (1,7), and the
 *       other mapping stays.
 * </ul>
 *
 * <p>Each result is part of the scenario: the value {@code removeValue}, {@code put}, {@code replace}, {@code compute}
 * and {@code merge} return, and the boolean of {@code removeExpected} and {@code replaceExpected}. Every function
 * given to the map is pure, because the map may call it again after a lost race.
 *
 * <p>Parameters: each scenario runs model checking with 1,000 invocations and stress with 10,000, one fixed scenario
 * each, no random scenario.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:9")
@Param(name = "value", gen = IntGen.class, conf = "1:7")
public class LongObjectConcurrentSkipListMapScenariosLincheckTest {
    private static final int MODEL_CHECKING_INVOCATIONS = 1_000;
    private static final int STRESS_INVOCATIONS = 10_000;

    private static final Map<String, List<String>> ALLOWED = Map.of(
            ResultTexts.scenario(pollFirstAgainstPutOfASmallerKey()), List.of(
                    // The poll took (5,1) first, then key 1 was put.
                    "pollFirst=(5,1) | put(1,7)=absent | find(1)=7, find(5)=absent",
                    // Key 1 was put first, then the poll took it as the first mapping.
                    "pollFirst=(1,7) | put(1,7)=absent | find(1)=absent, find(5)=1"));

    private final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();

    private static Actor op(String name, int... arguments) {
        return operation(LongObjectConcurrentSkipListMapScenariosLincheckTest.class, name, arguments);
    }

    /**
     * The table of allowed texts of the scenario, which {@link AllowedResultsVerifier} reads.
     */
    public static List<String> allowedTexts(ExecutionScenario scenario) {
        return ALLOWED.get(ResultTexts.scenario(scenario));
    }

    @Operation
    public String put(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.put(key, String.valueOf(value));
    }

    @Operation
    public String find(@Param(name = "key") int key) {
        return map.get(key);
    }

    @Operation
    public String removeValue(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public boolean removeExpected(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.remove(key, String.valueOf(value));
    }

    @Operation
    public String replace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replace(key, String.valueOf(value));
    }

    @Operation
    public boolean replaceExpected(@Param(name = "key") int key, @Param(name = "value") int oldValue,
            @Param(name = "value") int newValue) {
        return map.replace(key, String.valueOf(oldValue), String.valueOf(newValue));
    }

    @Operation
    public String compute(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.compute(key, (argument, old) -> (old == null ? "" : old) + argument + "/" + value);
    }

    @Operation
    public String merge(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.merge(key, String.valueOf(value), String::concat);
    }

    @Operation
    public String pollFirst() {
        final String[] taken = new String[1];
        final boolean polled = map.pollFirst((key, value) -> {
            taken[0] = "(" + key + "," + value + ")";
        });
        return polled ? taken[0] : null;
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

    private static ExecutionScenario removalAgainstCompute() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("removeValue", 5))
                .thread(op("compute", 5, 2))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario removalAgainstMerge() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("removeValue", 5))
                .thread(op("merge", 5, 2))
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

    private static ExecutionScenario twoRemovals() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("removeValue", 5))
                .thread(op("removeValue", 5))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstPutOfASmallerKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("pollFirst"))
                .thread(op("put", 1, 7))
                .afterwards(op("find", 1), op("find", 5))
                .build();
    }

    private void modelCheck(ExecutionScenario scenario) {
        new ModelCheckingOptions()
                .iterations(0)
                .invocationsPerIteration(MODEL_CHECKING_INVOCATIONS)
                .addCustomScenario(scenario)
                .sequentialSpecification(SequentialStringMap.class)
                .check(getClass());
    }

    private void stress(ExecutionScenario scenario) {
        new StressOptions()
                .iterations(0)
                .invocationsPerIteration(STRESS_INVOCATIONS)
                .addCustomScenario(scenario)
                .sequentialSpecification(SequentialStringMap.class)
                .check(getClass());
    }

    private void modelCheckAllowed(ExecutionScenario scenario) {
        new ModelCheckingOptions()
                .iterations(0)
                .invocationsPerIteration(MODEL_CHECKING_INVOCATIONS)
                .addCustomScenario(scenario)
                .verifier(AllowedResultsVerifier.class)
                .check(getClass());
    }

    private void stressAllowed(ExecutionScenario scenario) {
        new StressOptions()
                .iterations(0)
                .invocationsPerIteration(STRESS_INVOCATIONS)
                .addCustomScenario(scenario)
                .verifier(AllowedResultsVerifier.class)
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
    void removalAgainstComputeModelChecking() {
        modelCheck(removalAgainstCompute());
    }

    @Test
    void removalAgainstComputeStress() {
        stress(removalAgainstCompute());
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
    void twoRemovalsModelChecking() {
        modelCheck(twoRemovals());
    }

    @Test
    void twoRemovalsStress() {
        stress(twoRemovals());
    }

    @Test
    void pollFirstAgainstPutOfASmallerKeyModelChecking() {
        modelCheckAllowed(pollFirstAgainstPutOfASmallerKey());
    }

    @Test
    void pollFirstAgainstPutOfASmallerKeyStress() {
        stressAllowed(pollFirstAgainstPutOfASmallerKey());
    }

    /**
     * The sequential specification: a plain {@link TreeMap} of {@link Integer} to {@link String} with the same
     * operations.
     */
    public static class SequentialStringMap {
        private final TreeMap<Integer, String> map = new TreeMap<>();

        public String put(int key, int value) {
            return map.put(key, String.valueOf(value));
        }

        public String find(int key) {
            return map.get(key);
        }

        public String removeValue(int key) {
            return map.remove(key);
        }

        public boolean removeExpected(int key, int value) {
            return map.remove(key, String.valueOf(value));
        }

        public String replace(int key, int value) {
            return map.replace(key, String.valueOf(value));
        }

        public boolean replaceExpected(int key, int oldValue, int newValue) {
            return map.replace(key, String.valueOf(oldValue), String.valueOf(newValue));
        }

        public String compute(int key, int value) {
            return map.compute(key, (argument, old) -> (old == null ? "" : old) + argument + "/" + value);
        }

        public String merge(int key, int value) {
            return map.merge(key, String.valueOf(value), String::concat);
        }
    }
}
