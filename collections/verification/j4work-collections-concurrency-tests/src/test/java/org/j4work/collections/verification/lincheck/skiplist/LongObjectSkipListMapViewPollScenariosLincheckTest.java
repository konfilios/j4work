package org.j4work.collections.verification.lincheck.skiplist;

import static org.j4work.collections.verification.lincheck.skiplist.FixedScenarioBuilder.operation;

import java.util.List;
import java.util.Map;
import org.j4work.collections.primitive.map.ConcurrentSortedLongObjectMap;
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
 * Fixed scenarios of the polls through a range view of the primitive long to object skip list map, judged against the
 * results the promise of a poll through a view allows, which is weaker than linearizability: the mapping handed over
 * was the first (last) mapping of the view at some moment during the call, and it is removed; a poll hands over nothing
 * only if the view was empty at some moment; a key outside the bounds is never handed over or removed. Each scenario
 * has its table of allowed texts (see {@link ResultTexts}), checked by {@link AllowedResultsVerifier}.
 *
 * <p>The view is {@code range(3, 6)}. The polls go through the view; {@code put}, {@code remove}, {@code replace} and
 * {@code find} go to the map. The keys 2 and 7 lie just outside the view. The values are the decimal texts of the
 * numbers.
 *
 * <ul>
 *   <li>{@code pollFirstAgainstASmallerKeyAndAReplacement} (and {@code pollLast} with a larger key): the view holds one
 *       key, one thread polls, the other puts a key before it (after it) within the bounds and then replaces the value
 *       of the old one. A poll that hands over the old key with the new value is forbidden: when the old key held it,
 *       the new key was already in the view.
 *   <li>{@code pollFirstAgainstAReplacementOfTheOnlyKey} (and {@code pollLast}): the value handed over is the one
 *       that was removed; a replacement that reports success is never lost.
 *   <li>{@code pollFirstAgainstARemovalOfTheFirstKey} (and {@code pollLast} of the last): the view holds two keys
 *       and the one the poll looks for is removed; the poll or the removal gets it, and a poll that loses it hands over
 *       the other.
 *   <li>{@code pollFirstAgainstARemovalOfTheOnlyKey} (and {@code pollLast}): a poll that loses the only mapping of
 *       the view hands over nothing, not a mapping outside.
 *   <li>{@code pollFirstAgainstAPutIntoAnEmptyView} (and {@code pollLast}): the poll hands over the new mapping or
 *       nothing.
 *   <li>{@code pollFirstAgainstChangesJustOutside} (and {@code pollLast}): a new key on the near side of the view,
 *       and a replacement and a removal on the far side, do not change what the poll hands over.
 * </ul>
 *
 * <p>Parameters: each scenario runs model checking with 1,000 invocations and stress with 10,000, one fixed scenario
 * each, no random scenario.
 */
@Param(name = "key", gen = IntGen.class, conf = "1:9")
@Param(name = "value", gen = IntGen.class, conf = "1:7")
public class LongObjectSkipListMapViewPollScenariosLincheckTest {
    private static final int FIRST_KEY = 3;
    private static final int LAST_KEY = 6;
    private static final int MODEL_CHECKING_INVOCATIONS = 1_000;
    private static final int STRESS_INVOCATIONS = 10_000;

    private static final Map<String, List<String>> ALLOWED = Map.ofEntries(
            Map.entry(ResultTexts.scenario(pollFirstAgainstASmallerKeyAndAReplacement()), List.of(
                    // The poll took (5,1) before the replacement, which entered key 5 again.
                    "pollFirst=(5,1) | put(3,4)=absent, put(5,2)=absent"
                            + " | find(2)=1, find(7)=1, find(3)=4, find(5)=2",
                    // put(3, 4), the poll took it, then put(5, 2) replaced the value of key 5.
                    "pollFirst=(3,4) | put(3,4)=absent, put(5,2)=1"
                            + " | find(2)=1, find(7)=1, find(3)=absent, find(5)=2")),
            Map.entry(ResultTexts.scenario(pollFirstAgainstAReplacementOfTheOnlyKey()), List.of(
                    // The poll was first and the replacement found nothing.
                    "pollFirst=(5,1) | replace(5,2)=absent | find(2)=1, find(7)=1, find(5)=absent",
                    // The replacement was first and the poll took the new value.
                    "pollFirst=(5,2) | replace(5,2)=1 | find(2)=1, find(7)=1, find(5)=absent")),
            Map.entry(ResultTexts.scenario(pollFirstAgainstARemovalOfTheFirstKey()), List.of(
                    // The poll took key 3.
                    "pollFirst=(3,1) | remove(3)=absent | find(2)=1, find(7)=1, find(3)=absent, find(5)=1",
                    // The removal took key 3, the poll took the next one.
                    "pollFirst=(5,1) | remove(3)=1 | find(2)=1, find(7)=1, find(3)=absent, find(5)=absent")),
            Map.entry(ResultTexts.scenario(pollFirstAgainstARemovalOfTheOnlyKey()), List.of(
                    // The poll took the mapping.
                    "pollFirst=(5,1) | remove(5)=absent | find(2)=1, find(7)=1, find(5)=absent",
                    // The removal took the mapping and left the view empty.
                    "pollFirst=absent | remove(5)=1 | find(2)=1, find(7)=1, find(5)=absent")),
            Map.entry(ResultTexts.scenario(pollFirstAgainstAPutIntoAnEmptyView()), List.of(
                    // The poll saw the view empty.
                    "pollFirst=absent | put(5,2)=absent | find(2)=1, find(7)=1, find(5)=2",
                    // The poll took the new mapping.
                    "pollFirst=(5,2) | put(5,2)=absent | find(2)=1, find(7)=1, find(5)=absent")),
            Map.entry(ResultTexts.scenario(pollFirstAgainstChangesJustOutside()), List.of(
                    // Whatever the order, the only mapping of the view is handed over.
                    "pollFirst=(4,1) | put(2,3)=absent, replace(7,2)=1, remove(7)=2"
                            + " | find(2)=3, find(4)=absent, find(7)=absent")),
            Map.entry(ResultTexts.scenario(pollLastAgainstALargerKeyAndAReplacement()), List.of(
                    // The poll took (4,1) before the replacement, which entered key 4 again.
                    "pollLast=(4,1) | put(6,4)=absent, put(4,2)=absent | find(2)=1, find(7)=1, find(6)=4, find(4)=2",
                    // put(6, 4), the poll took it, then put(4, 2) replaced the value of key 4.
                    "pollLast=(6,4) | put(6,4)=absent, put(4,2)=1 | find(2)=1, find(7)=1, find(6)=absent, find(4)=2")),
            Map.entry(ResultTexts.scenario(pollLastAgainstAReplacementOfTheOnlyKey()), List.of(
                    // The poll was first and the replacement found nothing.
                    "pollLast=(4,1) | replace(4,2)=absent | find(2)=1, find(7)=1, find(4)=absent",
                    // The replacement was first and the poll took the new value.
                    "pollLast=(4,2) | replace(4,2)=1 | find(2)=1, find(7)=1, find(4)=absent")),
            Map.entry(ResultTexts.scenario(pollLastAgainstARemovalOfTheLastKey()), List.of(
                    // The poll took key 6.
                    "pollLast=(6,1) | remove(6)=absent | find(2)=1, find(7)=1, find(6)=absent, find(4)=1",
                    // The removal took key 6, the poll took the next one.
                    "pollLast=(4,1) | remove(6)=1 | find(2)=1, find(7)=1, find(6)=absent, find(4)=absent")),
            Map.entry(ResultTexts.scenario(pollLastAgainstARemovalOfTheOnlyKey()), List.of(
                    // The poll took the mapping.
                    "pollLast=(4,1) | remove(4)=absent | find(2)=1, find(7)=1, find(4)=absent",
                    // The removal took the mapping and left the view empty.
                    "pollLast=absent | remove(4)=1 | find(2)=1, find(7)=1, find(4)=absent")),
            Map.entry(ResultTexts.scenario(pollLastAgainstAPutIntoAnEmptyView()), List.of(
                    // The poll saw the view empty.
                    "pollLast=absent | put(4,2)=absent | find(2)=1, find(7)=1, find(4)=2",
                    // The poll took the new mapping.
                    "pollLast=(4,2) | put(4,2)=absent | find(2)=1, find(7)=1, find(4)=absent")),
            Map.entry(ResultTexts.scenario(pollLastAgainstChangesJustOutside()), List.of(
                    // Whatever the order, the only mapping of the view is handed over.
                    "pollLast=(5,1) | put(7,3)=absent, replace(2,2)=1, remove(2)=2"
                            + " | find(7)=3, find(5)=absent, find(2)=absent")));

    private final LongObjectConcurrentSkipListMap<String> map = new LongObjectConcurrentSkipListMap<>();
    private final ConcurrentSortedLongObjectMap<String> view = map.range(FIRST_KEY, LAST_KEY);

    private static Actor op(String name, int... arguments) {
        return operation(LongObjectSkipListMapViewPollScenariosLincheckTest.class, name, arguments);
    }

    /**
     * The table of allowed texts of the scenario, which {@link AllowedResultsVerifier} reads.
     */
    public static List<String> allowedTexts(ExecutionScenario scenario) {
        return ALLOWED.get(ResultTexts.scenario(scenario));
    }

    private static ExecutionScenario pollFirstAgainstASmallerKeyAndAReplacement() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 5, 1), op("put", 7, 1))
                .thread(op("pollFirst"))
                .thread(op("put", 3, 4), op("put", 5, 2))
                .afterwards(op("find", 2), op("find", 7), op("find", 3), op("find", 5))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstAReplacementOfTheOnlyKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 5, 1), op("put", 7, 1))
                .thread(op("pollFirst"))
                .thread(op("replace", 5, 2))
                .afterwards(op("find", 2), op("find", 7), op("find", 5))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstARemovalOfTheFirstKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 3, 1), op("put", 5, 1), op("put", 7, 1))
                .thread(op("pollFirst"))
                .thread(op("remove", 3))
                .afterwards(op("find", 2), op("find", 7), op("find", 3), op("find", 5))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstARemovalOfTheOnlyKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 5, 1), op("put", 7, 1))
                .thread(op("pollFirst"))
                .thread(op("remove", 5))
                .afterwards(op("find", 2), op("find", 7), op("find", 5))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstAPutIntoAnEmptyView() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 7, 1))
                .thread(op("pollFirst"))
                .thread(op("put", 5, 2))
                .afterwards(op("find", 2), op("find", 7), op("find", 5))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstChangesJustOutside() {
        return new FixedScenarioBuilder()
                .initially(op("put", 4, 1), op("put", 7, 1))
                .thread(op("pollFirst"))
                .thread(op("put", 2, 3), op("replace", 7, 2), op("remove", 7))
                .afterwards(op("find", 2), op("find", 4), op("find", 7))
                .build();
    }

    private static ExecutionScenario pollLastAgainstALargerKeyAndAReplacement() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 4, 1), op("put", 7, 1))
                .thread(op("pollLast"))
                .thread(op("put", 6, 4), op("put", 4, 2))
                .afterwards(op("find", 2), op("find", 7), op("find", 6), op("find", 4))
                .build();
    }

    private static ExecutionScenario pollLastAgainstAReplacementOfTheOnlyKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 4, 1), op("put", 7, 1))
                .thread(op("pollLast"))
                .thread(op("replace", 4, 2))
                .afterwards(op("find", 2), op("find", 7), op("find", 4))
                .build();
    }

    private static ExecutionScenario pollLastAgainstARemovalOfTheLastKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 4, 1), op("put", 6, 1), op("put", 7, 1))
                .thread(op("pollLast"))
                .thread(op("remove", 6))
                .afterwards(op("find", 2), op("find", 7), op("find", 6), op("find", 4))
                .build();
    }

    private static ExecutionScenario pollLastAgainstARemovalOfTheOnlyKey() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 4, 1), op("put", 7, 1))
                .thread(op("pollLast"))
                .thread(op("remove", 4))
                .afterwards(op("find", 2), op("find", 7), op("find", 4))
                .build();
    }

    private static ExecutionScenario pollLastAgainstAPutIntoAnEmptyView() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 7, 1))
                .thread(op("pollLast"))
                .thread(op("put", 4, 2))
                .afterwards(op("find", 2), op("find", 7), op("find", 4))
                .build();
    }

    private static ExecutionScenario pollLastAgainstChangesJustOutside() {
        return new FixedScenarioBuilder()
                .initially(op("put", 2, 1), op("put", 5, 1))
                .thread(op("pollLast"))
                .thread(op("put", 7, 3), op("replace", 2, 2), op("remove", 2))
                .afterwards(op("find", 7), op("find", 5), op("find", 2))
                .build();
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
    public String remove(@Param(name = "key") int key) {
        return map.remove(key);
    }

    @Operation
    public String replace(@Param(name = "key") int key, @Param(name = "value") int value) {
        return map.replace(key, String.valueOf(value));
    }

    @Operation
    public String pollFirst() {
        final String[] taken = new String[1];
        final boolean polled = view.pollFirst((key, value) -> {
            taken[0] = "(" + key + "," + value + ")";
        });
        return polled ? taken[0] : null;
    }

    @Operation
    public String pollLast() {
        final String[] taken = new String[1];
        final boolean polled = view.pollLast((key, value) -> {
            taken[0] = "(" + key + "," + value + ")";
        });
        return polled ? taken[0] : null;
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
    void pollFirstAgainstAReplacementOfTheOnlyKeyModelChecking() {
        modelCheck(pollFirstAgainstAReplacementOfTheOnlyKey());
    }

    @Test
    void pollFirstAgainstAReplacementOfTheOnlyKeyStress() {
        stress(pollFirstAgainstAReplacementOfTheOnlyKey());
    }

    @Test
    void pollFirstAgainstARemovalOfTheFirstKeyModelChecking() {
        modelCheck(pollFirstAgainstARemovalOfTheFirstKey());
    }

    @Test
    void pollFirstAgainstARemovalOfTheFirstKeyStress() {
        stress(pollFirstAgainstARemovalOfTheFirstKey());
    }

    @Test
    void pollFirstAgainstARemovalOfTheOnlyKeyModelChecking() {
        modelCheck(pollFirstAgainstARemovalOfTheOnlyKey());
    }

    @Test
    void pollFirstAgainstARemovalOfTheOnlyKeyStress() {
        stress(pollFirstAgainstARemovalOfTheOnlyKey());
    }

    @Test
    void pollFirstAgainstAPutIntoAnEmptyViewModelChecking() {
        modelCheck(pollFirstAgainstAPutIntoAnEmptyView());
    }

    @Test
    void pollFirstAgainstAPutIntoAnEmptyViewStress() {
        stress(pollFirstAgainstAPutIntoAnEmptyView());
    }

    @Test
    void pollFirstAgainstChangesJustOutsideModelChecking() {
        modelCheck(pollFirstAgainstChangesJustOutside());
    }

    @Test
    void pollFirstAgainstChangesJustOutsideStress() {
        stress(pollFirstAgainstChangesJustOutside());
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
    void pollLastAgainstAReplacementOfTheOnlyKeyModelChecking() {
        modelCheck(pollLastAgainstAReplacementOfTheOnlyKey());
    }

    @Test
    void pollLastAgainstAReplacementOfTheOnlyKeyStress() {
        stress(pollLastAgainstAReplacementOfTheOnlyKey());
    }

    @Test
    void pollLastAgainstARemovalOfTheLastKeyModelChecking() {
        modelCheck(pollLastAgainstARemovalOfTheLastKey());
    }

    @Test
    void pollLastAgainstARemovalOfTheLastKeyStress() {
        stress(pollLastAgainstARemovalOfTheLastKey());
    }

    @Test
    void pollLastAgainstARemovalOfTheOnlyKeyModelChecking() {
        modelCheck(pollLastAgainstARemovalOfTheOnlyKey());
    }

    @Test
    void pollLastAgainstARemovalOfTheOnlyKeyStress() {
        stress(pollLastAgainstARemovalOfTheOnlyKey());
    }

    @Test
    void pollLastAgainstAPutIntoAnEmptyViewModelChecking() {
        modelCheck(pollLastAgainstAPutIntoAnEmptyView());
    }

    @Test
    void pollLastAgainstAPutIntoAnEmptyViewStress() {
        stress(pollLastAgainstAPutIntoAnEmptyView());
    }

    @Test
    void pollLastAgainstChangesJustOutsideModelChecking() {
        modelCheck(pollLastAgainstChangesJustOutside());
    }

    @Test
    void pollLastAgainstChangesJustOutsideStress() {
        stress(pollLastAgainstChangesJustOutside());
    }
}
