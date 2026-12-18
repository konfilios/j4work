package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.benchmarks.cli.paired.suite.PrimitiveMapPairedRun;
import org.j4work.collections.measurement.format.PrimitiveMapOperations;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * The paired run of the primitive maps lists the operations of its results page, in the order of the page: both read
 * {@code PrimitiveMapOperations} of the format module, and {@code PrimitiveMapResultsSuiteTest} holds the page to it.
 */
class PrimitiveMapPairedRunTest {

    private static final List<String> PAGE_OPERATIONS = PrimitiveMapOperations.NAMES;
    private static final Set<String> NEW_OPERATIONS = Set.of("removeThenPut", "replace", "replaceIfEqual", "compute",
            "merge");

    /**
     * The operations in one list and not in the other, each prefixed with the list that has it.
     */
    private static List<String> disagreement(List<String> run, List<String> page) {
        final Set<String> onlyRun = new TreeSet<>(run);
        onlyRun.removeAll(page);
        final Set<String> onlyPage = new TreeSet<>(page);
        onlyPage.removeAll(run);
        final List<String> result = new ArrayList<>();
        onlyRun.forEach(operation -> result.add("run only: " + operation));
        onlyPage.forEach(operation -> result.add("page only: " + operation));
        return result;
    }

    private static List<String> runOperations() {
        return Arrays.stream(PrimitiveMapPairedRun.ALL_OPERATIONS)
                .map(operation -> operation.replaceAll(":.*", "")).toList();
    }

    @Test
    void theOperationsOfTheRunAreThoseOfThePageInTheSameOrder() {
        assertEquals(List.of(), disagreement(runOperations(), PAGE_OPERATIONS));
        assertEquals(PAGE_OPERATIONS, runOperations(), "the order of the page is the order of the run");
        assertTrue(runOperations().containsAll(NEW_OPERATIONS));
    }

    @Test
    void theOnlyParameterOfTheRunIsTheRebuildOfPutNew() {
        final List<String> parameterised = Arrays.stream(PrimitiveMapPairedRun.ALL_OPERATIONS)
                .filter(operation -> operation.contains(":")).toList();

        assertEquals(List.of("putNew:rebuild=true"), parameterised);
    }

    @Test
    void theAgreementCheckCanFailAnOperationInOneListOnlyIsReported() {
        final List<String> pageWithoutMerge = PAGE_OPERATIONS.stream().filter(operation -> !operation.equals("merge"))
                .toList();
        final List<String> runWithAnExtra = new ArrayList<>(runOperations());
        runWithAnExtra.add("getAndSet");

        assertEquals(List.of("run only: merge"), disagreement(runOperations(), pageWithoutMerge));
        assertEquals(List.of("run only: getAndSet"), disagreement(runWithAnExtra, PAGE_OPERATIONS));
        assertEquals(List.of("page only: getAndSet"),
                disagreement(runOperations(), withExtra(PAGE_OPERATIONS, "getAndSet")));
    }

    private static List<String> withExtra(List<String> operations, String extra) {
        final List<String> all = new ArrayList<>(operations);
        all.add(extra);
        return all;
    }
}
