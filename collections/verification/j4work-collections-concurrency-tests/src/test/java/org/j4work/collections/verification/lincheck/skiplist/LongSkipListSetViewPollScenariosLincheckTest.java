package org.j4work.collections.verification.lincheck.skiplist;

import static org.j4work.collections.verification.lincheck.skiplist.FixedScenarioBuilder.operation;

import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import org.j4work.collections.primitive.set.ConcurrentSortedLongSet;
import org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet;
import org.jetbrains.kotlinx.lincheck.Actor;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionScenario;
import org.jetbrains.kotlinx.lincheck.paramgen.IntGen;
import org.jetbrains.lincheck.datastructures.ModelCheckingOptions;
import org.jetbrains.lincheck.datastructures.Operation;
import org.jetbrains.lincheck.datastructures.Param;
import org.jetbrains.lincheck.datastructures.StressOptions;
import org.junit.jupiter.api.Test;

/**
 * Fixed scenarios of the polls through a range view of the primitive long skip list set, judged against the results
 * the promise of a poll allows, which is weaker than linearizability: the element handed over was the first (last)
 * element of the view at some moment during the call and it is removed; a poll hands over nothing only if the view was
 * empty at some moment; an element outside the bounds is never handed over or removed. Each scenario has its table of
 * allowed texts (see {@link ResultTexts}), checked by {@link AllowedResultsVerifier}.
 *
 * <p>The view is {@code range(3, 6)}. The polls go through the view; {@code add}, {@code remove} and {@code contains}
 * go to the set. The elements 2 and 7 lie just outside the view.
 *
 * <ul>
 *   <li>{@code pollFirstAgainstASmallerElement} (and {@code pollLast} with a larger element): the view holds one
 *       element, one thread polls, the other adds an element before it (after it) within the bounds and then asks for
 *       the old one. The poll may hand over the old element although the other thread saw it present after the
 *       addition.
 *   <li>{@code pollFirstAgainstARemovalOfTheFirstElement} (and {@code pollLast} of the last): the view holds two
 *       elements and the one the poll looks for is removed; the poll or the removal gets it, and a poll that loses it
 *       hands over the other.
 *   <li>{@code pollFirstAgainstARemovalOfTheOnlyElement} (and {@code pollLast}): a poll that loses the only element of
 *       the view hands over nothing, not the element outside.
 *   <li>{@code pollFirstAgainstAnAdditionIntoAnEmptyView} (and {@code pollLast}): the poll hands over the added element
 *       or nothing.
 *   <li>{@code pollFirstAgainstChangesJustOutside} (and {@code pollLast}): an addition on the near side of the view and
 *       a removal on the far side do not change what the poll hands over.
 * </ul>
 *
 * <p>Parameters: each scenario runs model checking with 1,000 invocations and stress with 10,000, one fixed scenario
 * each, no random scenario.
 */
@Param(name = "element", gen = IntGen.class, conf = "1:9")
public class LongSkipListSetViewPollScenariosLincheckTest {
    private static final int FIRST_ELEMENT = 3;
    private static final int LAST_ELEMENT = 6;
    private static final int MODEL_CHECKING_INVOCATIONS = 1_000;
    private static final int STRESS_INVOCATIONS = 10_000;

    private static final Map<String, List<String>> ALLOWED = Map.of(
            ResultTexts.scenario(pollFirstAgainstASmallerElement()), List.of(
                    // Poll, then the other thread: the poll took 5, which is gone when 5 is asked for.
                    "pollFirst=5 | add(3)=true, contains(5)=false"
                            + " | contains(2)=true, contains(7)=true, contains(3)=true, contains(5)=false",
                    // add(3), the poll took it as the first, 5 stays.
                    "pollFirst=3 | add(3)=true, contains(5)=true"
                            + " | contains(2)=true, contains(7)=true, contains(3)=false, contains(5)=true",
                    // The poll found 5 first, add(3) and the question came before its deletion of 5.
                    "pollFirst=5 | add(3)=true, contains(5)=true"
                            + " | contains(2)=true, contains(7)=true, contains(3)=true, contains(5)=false"),
            ResultTexts.scenario(pollLastAgainstALargerElement()), List.of(
                    // Poll, then the other thread: the poll took 4, which is gone when 4 is asked for.
                    "pollLast=4 | add(6)=true, contains(4)=false"
                            + " | contains(2)=true, contains(7)=true, contains(6)=true, contains(4)=false",
                    // add(6), the poll took it as the last, 4 stays.
                    "pollLast=6 | add(6)=true, contains(4)=true"
                            + " | contains(2)=true, contains(7)=true, contains(6)=false, contains(4)=true",
                    // The poll found 4 last, add(6) and the question came before its deletion of 4.
                    "pollLast=4 | add(6)=true, contains(4)=true"
                            + " | contains(2)=true, contains(7)=true, contains(6)=true, contains(4)=false"),
            ResultTexts.scenario(pollFirstAgainstARemovalOfTheFirstElement()), List.of(
                    // The poll took 3.
                    "pollFirst=3 | remove(3)=false"
                            + " | contains(2)=true, contains(7)=true, contains(3)=false, contains(5)=true",
                    // The removal took 3, the poll took the next one.
                    "pollFirst=5 | remove(3)=true"
                            + " | contains(2)=true, contains(7)=true, contains(3)=false, contains(5)=false"),
            ResultTexts.scenario(pollLastAgainstARemovalOfTheLastElement()), List.of(
                    // The poll took 6.
                    "pollLast=6 | remove(6)=false"
                            + " | contains(2)=true, contains(7)=true, contains(6)=false, contains(4)=true",
                    // The removal took 6, the poll took the one before.
                    "pollLast=4 | remove(6)=true"
                            + " | contains(2)=true, contains(7)=true, contains(6)=false, contains(4)=false"),
            ResultTexts.scenario(pollFirstAgainstARemovalOfTheOnlyElement()), List.of(
                    // The poll took the element.
                    "pollFirst=5 | remove(5)=false | contains(2)=true, contains(7)=true, contains(5)=false",
                    // The removal took the element and left the view empty.
                    "pollFirst=absent | remove(5)=true | contains(2)=true, contains(7)=true, contains(5)=false"),
            ResultTexts.scenario(pollLastAgainstARemovalOfTheOnlyElement()), List.of(
                    // The poll took the element.
                    "pollLast=4 | remove(4)=false | contains(2)=true, contains(7)=true, contains(4)=false",
                    // The removal took the element and left the view empty.
                    "pollLast=absent | remove(4)=true | contains(2)=true, contains(7)=true, contains(4)=false"),
            ResultTexts.scenario(pollFirstAgainstAnAdditionIntoAnEmptyView()), List.of(
                    // The poll saw the view empty.
                    "pollFirst=absent | add(4)=true | contains(2)=true, contains(7)=true, contains(4)=true",
                    // The poll took the added element.
                    "pollFirst=4 | add(4)=true | contains(2)=true, contains(7)=true, contains(4)=false"),
            ResultTexts.scenario(pollLastAgainstAnAdditionIntoAnEmptyView()), List.of(
                    // The poll saw the view empty.
                    "pollLast=absent | add(5)=true | contains(2)=true, contains(7)=true, contains(5)=true",
                    // The poll took the added element.
                    "pollLast=5 | add(5)=true | contains(2)=true, contains(7)=true, contains(5)=false"),
            ResultTexts.scenario(pollFirstAgainstChangesJustOutside()), List.of(
                    // Whatever the order, the only element of the view is handed over.
                    "pollFirst=4 | add(2)=true, remove(7)=true"
                            + " | contains(2)=true, contains(4)=false, contains(7)=false"),
            ResultTexts.scenario(pollLastAgainstChangesJustOutside()), List.of(
                    // Whatever the order, the only element of the view is handed over.
                    "pollLast=5 | add(7)=true, remove(2)=true"
                            + " | contains(2)=false, contains(5)=false, contains(7)=true"));

    private final LongConcurrentSkipListSet set = new LongConcurrentSkipListSet();
    private final ConcurrentSortedLongSet view = set.range(FIRST_ELEMENT, LAST_ELEMENT);

    private static Long boxed(OptionalLong result) {
        return result.isPresent() ? result.getAsLong() : null;
    }

    private static Actor op(String name, int... arguments) {
        return operation(LongSkipListSetViewPollScenariosLincheckTest.class, name, arguments);
    }

    /**
     * The table of allowed texts of the scenario, which {@link AllowedResultsVerifier} reads.
     */
    public static List<String> allowedTexts(ExecutionScenario scenario) {
        return ALLOWED.get(ResultTexts.scenario(scenario));
    }

    private static ExecutionScenario pollFirstAgainstASmallerElement() {
        return new FixedScenarioBuilder()
                .initially(op("add", 2), op("add", 5), op("add", 7))
                .thread(op("pollFirst"))
                .thread(op("add", 3), op("contains", 5))
                .afterwards(op("contains", 2), op("contains", 7), op("contains", 3), op("contains", 5))
                .build();
    }

    private static ExecutionScenario pollLastAgainstALargerElement() {
        return new FixedScenarioBuilder()
                .initially(op("add", 2), op("add", 4), op("add", 7))
                .thread(op("pollLast"))
                .thread(op("add", 6), op("contains", 4))
                .afterwards(op("contains", 2), op("contains", 7), op("contains", 6), op("contains", 4))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstARemovalOfTheFirstElement() {
        return new FixedScenarioBuilder()
                .initially(op("add", 2), op("add", 3), op("add", 5), op("add", 7))
                .thread(op("pollFirst"))
                .thread(op("remove", 3))
                .afterwards(op("contains", 2), op("contains", 7), op("contains", 3), op("contains", 5))
                .build();
    }

    private static ExecutionScenario pollLastAgainstARemovalOfTheLastElement() {
        return new FixedScenarioBuilder()
                .initially(op("add", 2), op("add", 4), op("add", 6), op("add", 7))
                .thread(op("pollLast"))
                .thread(op("remove", 6))
                .afterwards(op("contains", 2), op("contains", 7), op("contains", 6), op("contains", 4))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstARemovalOfTheOnlyElement() {
        return new FixedScenarioBuilder()
                .initially(op("add", 2), op("add", 5), op("add", 7))
                .thread(op("pollFirst"))
                .thread(op("remove", 5))
                .afterwards(op("contains", 2), op("contains", 7), op("contains", 5))
                .build();
    }

    private static ExecutionScenario pollLastAgainstARemovalOfTheOnlyElement() {
        return new FixedScenarioBuilder()
                .initially(op("add", 2), op("add", 4), op("add", 7))
                .thread(op("pollLast"))
                .thread(op("remove", 4))
                .afterwards(op("contains", 2), op("contains", 7), op("contains", 4))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstAnAdditionIntoAnEmptyView() {
        return new FixedScenarioBuilder()
                .initially(op("add", 2), op("add", 7))
                .thread(op("pollFirst"))
                .thread(op("add", 4))
                .afterwards(op("contains", 2), op("contains", 7), op("contains", 4))
                .build();
    }

    private static ExecutionScenario pollLastAgainstAnAdditionIntoAnEmptyView() {
        return new FixedScenarioBuilder()
                .initially(op("add", 2), op("add", 7))
                .thread(op("pollLast"))
                .thread(op("add", 5))
                .afterwards(op("contains", 2), op("contains", 7), op("contains", 5))
                .build();
    }

    private static ExecutionScenario pollFirstAgainstChangesJustOutside() {
        return new FixedScenarioBuilder()
                .initially(op("add", 4), op("add", 7))
                .thread(op("pollFirst"))
                .thread(op("add", 2), op("remove", 7))
                .afterwards(op("contains", 2), op("contains", 4), op("contains", 7))
                .build();
    }

    private static ExecutionScenario pollLastAgainstChangesJustOutside() {
        return new FixedScenarioBuilder()
                .initially(op("add", 2), op("add", 5))
                .thread(op("pollLast"))
                .thread(op("add", 7), op("remove", 2))
                .afterwards(op("contains", 2), op("contains", 5), op("contains", 7))
                .build();
    }

    @Operation
    public boolean add(@Param(name = "element") int element) {
        return set.add(element);
    }

    @Operation
    public boolean remove(@Param(name = "element") int element) {
        return set.remove(element);
    }

    @Operation
    public boolean contains(@Param(name = "element") int element) {
        return set.contains(element);
    }

    @Operation
    public Long pollFirst() {
        return boxed(view.pollFirst());
    }

    @Operation
    public Long pollLast() {
        return boxed(view.pollLast());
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
    void pollFirstAgainstARemovalOfTheFirstElementModelChecking() {
        modelCheck(pollFirstAgainstARemovalOfTheFirstElement());
    }

    @Test
    void pollFirstAgainstARemovalOfTheFirstElementStress() {
        stress(pollFirstAgainstARemovalOfTheFirstElement());
    }

    @Test
    void pollLastAgainstARemovalOfTheLastElementModelChecking() {
        modelCheck(pollLastAgainstARemovalOfTheLastElement());
    }

    @Test
    void pollLastAgainstARemovalOfTheLastElementStress() {
        stress(pollLastAgainstARemovalOfTheLastElement());
    }

    @Test
    void pollFirstAgainstARemovalOfTheOnlyElementModelChecking() {
        modelCheck(pollFirstAgainstARemovalOfTheOnlyElement());
    }

    @Test
    void pollFirstAgainstARemovalOfTheOnlyElementStress() {
        stress(pollFirstAgainstARemovalOfTheOnlyElement());
    }

    @Test
    void pollLastAgainstARemovalOfTheOnlyElementModelChecking() {
        modelCheck(pollLastAgainstARemovalOfTheOnlyElement());
    }

    @Test
    void pollLastAgainstARemovalOfTheOnlyElementStress() {
        stress(pollLastAgainstARemovalOfTheOnlyElement());
    }

    @Test
    void pollFirstAgainstAnAdditionIntoAnEmptyViewModelChecking() {
        modelCheck(pollFirstAgainstAnAdditionIntoAnEmptyView());
    }

    @Test
    void pollFirstAgainstAnAdditionIntoAnEmptyViewStress() {
        stress(pollFirstAgainstAnAdditionIntoAnEmptyView());
    }

    @Test
    void pollLastAgainstAnAdditionIntoAnEmptyViewModelChecking() {
        modelCheck(pollLastAgainstAnAdditionIntoAnEmptyView());
    }

    @Test
    void pollLastAgainstAnAdditionIntoAnEmptyViewStress() {
        stress(pollLastAgainstAnAdditionIntoAnEmptyView());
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
    void pollLastAgainstChangesJustOutsideModelChecking() {
        modelCheck(pollLastAgainstChangesJustOutside());
    }

    @Test
    void pollLastAgainstChangesJustOutsideStress() {
        stress(pollLastAgainstChangesJustOutside());
    }
}
