package org.j4work.collections.verification.lincheck.skiplist;

import static org.j4work.collections.verification.lincheck.skiplist.FixedScenarioBuilder.operation;

import java.util.List;
import java.util.Map;
import org.jetbrains.kotlinx.lincheck.Actor;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionScenario;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Fixed scenarios of the polls of the primitive int to double skip list map, judged against the results the promise of
 * a poll allows, which is weaker than linearizability: the mapping handed over was the first (last) mapping at some
 * moment during the call, it is removed, and no other call is handed it. A poll reads the end node and deletes it
 * later, so between the two another thread may add a smaller (larger) key and still see the old mapping present. Each
 * scenario has its table of allowed texts (see {@link ResultTexts}), checked by {@link AllowedResultsVerifier}.
 *
 * <ul>
 *   <li>{@code pollFirstAgainstASmallerKeyAndAReplacement} (and {@code pollLast} with a larger key): key 4 holds 1,
 *       one thread polls, the other puts key 1 (key 9) and then replaces the value of key 4 by 2. A poll that hands
 *       over (4, 2) is forbidden: when key 4 held 2, key 1 (key 9) was already in the map.
 *   <li>{@code pollFirstAgainstAReplacementOfTheOnlyKey} (and {@code pollLast}): a poll against a {@code replace} of
 *       the only key. The poll hands over the old value and the replacement finds the key gone, or the poll hands over
 *       the new value; a replacement that reports success on a mapping the poll removed is forbidden.
 *   <li>{@code twoPollFirst} (and {@code twoPollLast}): two polls of a map of two keys are handed one each.
 *   <li>{@code pollFirstAgainstPollLastOfTheOnlyKey}: exactly one of the two is handed the only mapping.
 * </ul>
 *
 * <p>Parameters: each scenario runs model checking with 1,000 invocations and stress with 10,000, one fixed scenario
 * each, no random scenario.
 */
public class IntDoubleConcurrentSkipListMapPollScenariosLincheckTest extends IntDoubleSkipListMapScenarioOperations {
    private static final int MODEL_CHECKING_INVOCATIONS = 1_000;
    private static final int STRESS_INVOCATIONS = 10_000;

    private static final Map<String, List<String>> ALLOWED = Map.of(
            ResultTexts.scenario(pollFirstAgainstASmallerKeyAndAReplacement()), List.of(
                    // Poll, then both puts: the poll took (4, 1), key 4 is entered again with 2.
                    "pollFirst=(4,1.0) | put(1,7), put(4,2) | find(1)=7.0, find(4)=2.0",
                    // put(1, 7), the poll took it as the first, then put(4, 2) replaced the value of key 4.
                    "pollFirst=(1,7.0) | put(1,7), put(4,2) | find(1)=absent, find(4)=2.0"),
            ResultTexts.scenario(pollLastAgainstALargerKeyAndAReplacement()), List.of(
                    // Poll, then both puts: the poll took (4, 1), key 4 is entered again with 2.
                    "pollLast=(4,1.0) | put(9,7), put(4,2) | find(9)=7.0, find(4)=2.0",
                    // put(9, 7), the poll took it as the last, then put(4, 2) replaced the value of key 4.
                    "pollLast=(9,7.0) | put(9,7), put(4,2) | find(9)=absent, find(4)=2.0"),
            ResultTexts.scenario(pollFirstAgainstAReplacementOfTheOnlyKey()), List.of(
                    // Poll first: it took (5, 1) and the replacement found nothing.
                    "pollFirst=(5,1.0) | replace(5,2)=false | find(5)=absent",
                    // Replacement first: the poll took (5, 2).
                    "pollFirst=(5,2.0) | replace(5,2)=true | find(5)=absent"),
            ResultTexts.scenario(pollLastAgainstAReplacementOfTheOnlyKey()), List.of(
                    // Poll first: it took (5, 1) and the replacement found nothing.
                    "pollLast=(5,1.0) | replace(5,2)=false | find(5)=absent",
                    // Replacement first: the poll took (5, 2).
                    "pollLast=(5,2.0) | replace(5,2)=true | find(5)=absent"),
            ResultTexts.scenario(twoPollFirst()), List.of(
                    // The first thread polled first.
                    "pollFirst=(1,1.0) | pollFirst=(2,2.0) | find(1)=absent, find(2)=absent",
                    // The second thread polled first.
                    "pollFirst=(2,2.0) | pollFirst=(1,1.0) | find(1)=absent, find(2)=absent"),
            ResultTexts.scenario(twoPollLast()), List.of(
                    // The first thread polled first.
                    "pollLast=(2,2.0) | pollLast=(1,1.0) | find(1)=absent, find(2)=absent",
                    // The second thread polled first.
                    "pollLast=(1,1.0) | pollLast=(2,2.0) | find(1)=absent, find(2)=absent"),
            ResultTexts.scenario(pollFirstAgainstPollLastOfTheOnlyKey()), List.of(
                    // The first poll took the mapping.
                    "pollFirst=(5,1.0) | pollLast=absent | find(5)=absent",
                    // The last poll took the mapping.
                    "pollFirst=absent | pollLast=(5,1.0) | find(5)=absent"));

    private static Actor op(String name, int... arguments) {
        return operation(IntDoubleSkipListMapScenarioOperations.class, name, arguments);
    }

    /**
     * The table of allowed texts of the scenario, which {@link AllowedResultsVerifier} reads.
     */
    public static List<String> allowedTexts(ExecutionScenario scenario) {
        return ALLOWED.get(ResultTexts.scenario(scenario));
    }

    private static ExecutionScenario pollFirstAgainstASmallerKeyAndAReplacement() {
        return new FixedScenarioBuilder()
                .initially(op("put", 4, 1))
                .thread(op("pollFirst"))
                .thread(op("put", 1, 7), op("put", 4, 2))
                .afterwards(op("find", 1), op("find", 4))
                .build();
    }

    private static ExecutionScenario pollLastAgainstALargerKeyAndAReplacement() {
        return new FixedScenarioBuilder()
                .initially(op("put", 4, 1))
                .thread(op("pollLast"))
                .thread(op("put", 9, 7), op("put", 4, 2))
                .afterwards(op("find", 9), op("find", 4))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstAReplacementOfTheOnlyKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("pollFirst"))
                .thread(op("replace", 5, 2))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario pollLastAgainstAReplacementOfTheOnlyKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("pollLast"))
                .thread(op("replace", 5, 2))
                .afterwards(op("find", 5))
                .build();
    }

    private static ExecutionScenario twoPollFirst() {
        return new FixedScenarioBuilder()
                .initially(op("put", 1, 1), op("put", 2, 2))
                .thread(op("pollFirst"))
                .thread(op("pollFirst"))
                .afterwards(op("find", 1), op("find", 2))
                .build();
    }

    private static ExecutionScenario twoPollLast() {
        return new FixedScenarioBuilder()
                .initially(op("put", 1, 1), op("put", 2, 2))
                .thread(op("pollLast"))
                .thread(op("pollLast"))
                .afterwards(op("find", 1), op("find", 2))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstPollLastOfTheOnlyKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 5, 1))
                .thread(op("pollFirst"))
                .thread(op("pollLast"))
                .afterwards(op("find", 5))
                .build();
    }

    private void modelCheck(ExecutionScenario scenario) {
        new ModelCheckingOptions()
                .iterations(0)
                .invocationsPerIteration(MODEL_CHECKING_INVOCATIONS)
                .addCustomScenario(scenario)
                .verifier(AllowedResultsVerifier.class)
                .check(getClass());
    }

    private void stress(ExecutionScenario scenario) {
        new StressOptions()
                .iterations(0)
                .invocationsPerIteration(STRESS_INVOCATIONS)
                .addCustomScenario(scenario)
                .verifier(AllowedResultsVerifier.class)
                .check(getClass());
    }

    @Test
    void pollFirstAgainstASmallerKeyAndAReplacementModelChecking() {
        modelCheck(pollFirstAgainstASmallerKeyAndAReplacement());
    }

    @Test
    void pollFirstAgainstASmallerKeyAndAReplacementStress() {
        stress(pollFirstAgainstASmallerKeyAndAReplacement());
    }

    @Test
    void pollLastAgainstALargerKeyAndAReplacementModelChecking() {
        modelCheck(pollLastAgainstALargerKeyAndAReplacement());
    }

    @Test
    void pollLastAgainstALargerKeyAndAReplacementStress() {
        stress(pollLastAgainstALargerKeyAndAReplacement());
    }

    @Test
    void pollFirstAgainstAReplacementOfTheOnlyKeyModelChecking() {
        modelCheck(pollFirstAgainstAReplacementOfTheOnlyKey());
    }

    @Test
    void pollFirstAgainstAReplacementOfTheOnlyKeyStress() {
        stress(pollFirstAgainstAReplacementOfTheOnlyKey());
    }

    @Test
    void pollLastAgainstAReplacementOfTheOnlyKeyModelChecking() {
        modelCheck(pollLastAgainstAReplacementOfTheOnlyKey());
    }

    @Test
    void pollLastAgainstAReplacementOfTheOnlyKeyStress() {
        stress(pollLastAgainstAReplacementOfTheOnlyKey());
    }

    @Test
    void twoPollFirstModelChecking() {
        modelCheck(twoPollFirst());
    }

    @Test
    void twoPollFirstStress() {
        stress(twoPollFirst());
    }

    @Test
    void twoPollLastModelChecking() {
        modelCheck(twoPollLast());
    }

    @Test
    void twoPollLastStress() {
        stress(twoPollLast());
    }

    @Test
    void pollFirstAgainstPollLastOfTheOnlyKeyModelChecking() {
        modelCheck(pollFirstAgainstPollLastOfTheOnlyKey());
    }

    @Test
    void pollFirstAgainstPollLastOfTheOnlyKeyStress() {
        stress(pollFirstAgainstPollLastOfTheOnlyKey());
    }
}
