package org.j4work.collections.verification.lincheck.skiplist;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionResult;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionScenario;
import org.jetbrains.lincheck.datastructures.verifier.Verifier;

/**
 * A Lincheck verifier that accepts an execution exactly when its text (see {@link ResultTexts}) is in the table of
 * allowed texts of its scenario. It is for results that a promise weaker than linearizability allows, such as those of
 * a poll.
 *
 * <p>Lincheck makes a verifier from a class and hands it the class of the sequential specification, which is the test
 * class when none is set. The table is read from that class: it declares
 * {@code public static List<String> allowedTexts(ExecutionScenario)}, which gives the allowed texts of the scenario.
 * A text that is not allowed fails with an error that names the text seen and every text allowed.
 */
public class AllowedResultsVerifier implements Verifier {
    private static final String TABLE_METHOD = "allowedTexts";

    private final Method table;

    public AllowedResultsVerifier(Class<?> testClass) {
        try {
            this.table = testClass.getMethod(TABLE_METHOD, ExecutionScenario.class);
        } catch (NoSuchMethodException problem) {
            throw new IllegalStateException(testClass.getName() + " declares no public static " + TABLE_METHOD
                    + "(ExecutionScenario) that gives the table of allowed results", problem);
        }
    }

    @Override
    public boolean verifyResults(ExecutionScenario scenario, ExecutionResult results) {
        final String seen = ResultTexts.execution(scenario, results);
        final List<String> allowed = allowedTexts(scenario);
        if (allowed.contains(seen)) {
            return true;
        }
        throw new AssertionError("results not allowed for the scenario " + ResultTexts.scenario(scenario)
                + System.lineSeparator() + "seen:    " + seen + System.lineSeparator() + "allowed: "
                + String.join(System.lineSeparator() + "         ", allowed));
    }

    private List<String> allowedTexts(ExecutionScenario scenario) {
        try {
            @SuppressWarnings("unchecked") // The table method is declared to return List<String>
            final List<String> allowed = (List<String>) table.invoke(null, scenario);
            return allowed;
        } catch (IllegalAccessException | InvocationTargetException problem) {
            throw new IllegalStateException("the table of allowed results could not be read", problem);
        }
    }
}
