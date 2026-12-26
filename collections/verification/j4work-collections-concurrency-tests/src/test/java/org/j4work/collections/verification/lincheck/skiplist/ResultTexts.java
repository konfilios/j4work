package org.j4work.collections.verification.lincheck.skiplist;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.jetbrains.kotlinx.lincheck.Actor;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionResult;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionScenario;
import org.jetbrains.kotlinx.lincheck.execution.ResultWithClock;
import org.jetbrains.kotlinx.lincheck.util.LincheckResult;
import org.jetbrains.kotlinx.lincheck.util.ValueResult;
import org.jetbrains.kotlinx.lincheck.util.VoidResult;

/**
 * The fixed texts of a scenario and of an execution of it, which the tables of allowed results are written in.
 *
 * <p>The text of an execution is the operations of each parallel thread in order with their results, the threads
 * separated by {@code " | "}, then the final part after one more {@code " | "}; the initial part is the same in every
 * execution and is not in it. An operation is its name, its arguments in parentheses if it has any, and
 * {@code =result} unless it returns nothing; a result that is null is written {@code absent}. For example
 * {@code pollFirst=(4,1) | put(1,7), put(4,2) | find(1)=7, find(4)=2}. The text of a scenario is the same without the
 * results, with the initial part in square brackets in front.
 */
public class ResultTexts {
    private static final String ABSENT = "absent";
    private static final String THREAD_SEPARATOR = " | ";
    private static final String OPERATION_SEPARATOR = ", ";

    private ResultTexts() {
    }

    public static String scenario(ExecutionScenario scenario) {
        final List<String> parts = new ArrayList<>();
        parts.add(operations(scenario.getInitExecution()));
        for (final List<Actor> thread : scenario.getParallelExecution()) {
            parts.add(operations(thread));
        }
        parts.add(operations(scenario.getPostExecution()));
        return "[" + parts.get(0) + "] " + String.join(THREAD_SEPARATOR, parts.subList(1, parts.size()));
    }

    public static String execution(ExecutionScenario scenario, ExecutionResult results) {
        final List<String> parts = new ArrayList<>();
        for (int thread = 0; thread < scenario.getParallelExecution().size(); thread++) {
            final List<Actor> actors = scenario.getParallelExecution().get(thread);
            final List<LincheckResult> threadResults = new ArrayList<>();
            for (final ResultWithClock withClock : results.getParallelResultsWithClock().get(thread)) {
                threadResults.add(withClock.getResult());
            }
            parts.add(operationsWithResults(actors, threadResults));
        }
        parts.add(operationsWithResults(scenario.getPostExecution(), results.getPostResults()));
        return String.join(THREAD_SEPARATOR, parts);
    }

    private static String operations(List<Actor> actors) {
        return actors.stream().map(ResultTexts::operation).collect(Collectors.joining(OPERATION_SEPARATOR));
    }

    private static String operationsWithResults(List<Actor> actors, List<LincheckResult> results) {
        final List<String> texts = new ArrayList<>();
        for (int index = 0; index < actors.size(); index++) {
            texts.add(operation(actors.get(index)) + result(results.get(index)));
        }
        return String.join(OPERATION_SEPARATOR, texts);
    }

    private static String operation(Actor actor) {
        if (actor.getArguments().isEmpty()) {
            return actor.getMethod().getName();
        }
        final String arguments = actor.getArguments().stream().map(String::valueOf).collect(Collectors.joining(","));
        return actor.getMethod().getName() + "(" + arguments + ")";
    }

    private static String result(LincheckResult result) {
        if (result == null || result == VoidResult.INSTANCE) {
            return "";
        }
        if (result instanceof ValueResult valueResult) {
            return "=" + (valueResult.getValue() == null ? ABSENT : valueResult.getValue());
        }
        return "=" + result;
    }
}
