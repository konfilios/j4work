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
 * Fixed scenarios of the polls of the primitive long skip list set, judged against the results the promise of a poll
 * allows, which is weaker than linearizability: the element handed over was the first (last) element at some moment
 * during the call, it is removed, and no other call is handed it. A poll reads the end node and deletes it later, so
 * between the two another thread may add a smaller (larger) element and still see the old one present. Each scenario
 * has its table of allowed texts (see {@link ResultTexts}), checked by {@link AllowedResultsVerifier}.
 *
 * <ul>
 *   <li>{@code pollFirstAgainstASmallerElement} (and {@code pollLast} with a larger element): the set holds 4, one
 *       thread polls, the other adds 1 (9) and then asks whether 4 is present. The poll may hand over 4 although the
 *       other thread saw 4 present after adding 1: the poll had found 4 first, and deletes it after the question.
 *       That result is what the promise allows and linearizability does not.
 *   <li>{@code twoPollFirst} (and {@code twoPollLast}): two polls of a set of two elements are handed one each.
 *   <li>{@code pollFirstAgainstPollLastOfTheOnlyElement}: exactly one of the two is handed the only element.
 * </ul>
 *
 * <p>Parameters: each scenario runs model checking with 1,000 invocations and stress with 10,000, one fixed scenario
 * each, no random scenario.
 */
public class LongConcurrentSkipListSetPollScenariosLincheckTest extends LongSkipListSetScenarioOperations {
    private static final int MODEL_CHECKING_INVOCATIONS = 1_000;
    private static final int STRESS_INVOCATIONS = 10_000;

    private static final Map<String, List<String>> ALLOWED = Map.of(
            ResultTexts.scenario(pollFirstAgainstASmallerElement()), List.of(
                    // Poll, then the other thread: the poll took 4, which is gone when 4 is asked for.
                    "pollFirst=4 | add(1)=true, contains(4)=false | contains(1)=true, contains(4)=false",
                    // add(1), the poll took it as the first, 4 stays.
                    "pollFirst=1 | add(1)=true, contains(4)=true | contains(1)=false, contains(4)=true",
                    // The poll found 4 first, add(1) and the question came before its deletion of 4.
                    "pollFirst=4 | add(1)=true, contains(4)=true | contains(1)=true, contains(4)=false"),
            ResultTexts.scenario(pollLastAgainstALargerElement()), List.of(
                    // Poll, then the other thread: the poll took 4, which is gone when 4 is asked for.
                    "pollLast=4 | add(9)=true, contains(4)=false | contains(9)=true, contains(4)=false",
                    // add(9), the poll took it as the last, 4 stays.
                    "pollLast=9 | add(9)=true, contains(4)=true | contains(9)=false, contains(4)=true",
                    // The poll found 4 last, add(9) and the question came before its deletion of 4.
                    "pollLast=4 | add(9)=true, contains(4)=true | contains(9)=true, contains(4)=false"),
            ResultTexts.scenario(twoPollFirst()), List.of(
                    // The first thread polled first.
                    "pollFirst=1 | pollFirst=2 | contains(1)=false, contains(2)=false",
                    // The second thread polled first.
                    "pollFirst=2 | pollFirst=1 | contains(1)=false, contains(2)=false"),
            ResultTexts.scenario(twoPollLast()), List.of(
                    // The first thread polled first.
                    "pollLast=2 | pollLast=1 | contains(1)=false, contains(2)=false",
                    // The second thread polled first.
                    "pollLast=1 | pollLast=2 | contains(1)=false, contains(2)=false"),
            ResultTexts.scenario(pollFirstAgainstPollLastOfTheOnlyElement()), List.of(
                    // The first poll took the element.
                    "pollFirst=5 | pollLast=absent | contains(5)=false",
                    // The last poll took the element.
                    "pollFirst=absent | pollLast=5 | contains(5)=false"));

    private static Actor op(String name, int... arguments) {
        return operation(LongSkipListSetScenarioOperations.class, name, arguments);
    }

    /**
     * The table of allowed texts of the scenario, which {@link AllowedResultsVerifier} reads.
     */
    public static List<String> allowedTexts(ExecutionScenario scenario) {
        return ALLOWED.get(ResultTexts.scenario(scenario));
    }

    private static ExecutionScenario pollFirstAgainstASmallerElement() {
        return new FixedScenarioBuilder()
                .initially(op("add", 4))
                .thread(op("pollFirst"))
                .thread(op("add", 1), op("contains", 4))
                .afterwards(op("contains", 1), op("contains", 4))
                .build();
    }

    private static ExecutionScenario pollLastAgainstALargerElement() {
        return new FixedScenarioBuilder()
                .initially(op("add", 4))
                .thread(op("pollLast"))
                .thread(op("add", 9), op("contains", 4))
                .afterwards(op("contains", 9), op("contains", 4))
                .build();
    }

    private static ExecutionScenario twoPollFirst() {
        return new FixedScenarioBuilder()
                .initially(op("add", 1), op("add", 2))
                .thread(op("pollFirst"))
                .thread(op("pollFirst"))
                .afterwards(op("contains", 1), op("contains", 2))
                .build();
    }

    private static ExecutionScenario twoPollLast() {
        return new FixedScenarioBuilder()
                .initially(op("add", 1), op("add", 2))
                .thread(op("pollLast"))
                .thread(op("pollLast"))
                .afterwards(op("contains", 1), op("contains", 2))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstPollLastOfTheOnlyElement() {
        return new FixedScenarioBuilder()
                .initially(op("add", 5))
                .thread(op("pollFirst"))
                .thread(op("pollLast"))
                .afterwards(op("contains", 5))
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
    void pollFirstAgainstASmallerElementModelChecking() {
        modelCheck(pollFirstAgainstASmallerElement());
    }

    @Test
    void pollFirstAgainstASmallerElementStress() {
        stress(pollFirstAgainstASmallerElement());
    }

    @Test
    void pollLastAgainstALargerElementModelChecking() {
        modelCheck(pollLastAgainstALargerElement());
    }

    @Test
    void pollLastAgainstALargerElementStress() {
        stress(pollLastAgainstALargerElement());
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
    void pollFirstAgainstPollLastOfTheOnlyElementModelChecking() {
        modelCheck(pollFirstAgainstPollLastOfTheOnlyElement());
    }

    @Test
    void pollFirstAgainstPollLastOfTheOnlyElementStress() {
        stress(pollFirstAgainstPollLastOfTheOnlyElement());
    }
}
