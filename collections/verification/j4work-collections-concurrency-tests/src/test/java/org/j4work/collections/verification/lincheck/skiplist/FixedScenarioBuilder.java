package org.j4work.collections.verification.lincheck.skiplist;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.kotlinx.lincheck.Actor;
import org.jetbrains.kotlinx.lincheck.execution.ExecutionScenario;

/**
 * Builds a fixed Lincheck scenario (initial part, parallel threads, final part) as a script. An operation is named by
 * the method of an operations class that carries the Lincheck {@code @Operation} methods; the arguments are
 * {@code int}s.
 */
public class FixedScenarioBuilder {
    private final List<Actor> initial = new ArrayList<>();
    private final List<List<Actor>> threads = new ArrayList<>();
    private final List<Actor> post = new ArrayList<>();

    /**
     * The operation of the operations class with that name and as many parameters as there are arguments.
     */
    public static Actor operation(Class<?> operations, String name, int... arguments) {
        for (final Method method : operations.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == arguments.length) {
                final List<Object> boxed = new ArrayList<>();
                for (final int argument : arguments) {
                    boxed.add(argument);
                }
                return new Actor(method, boxed);
            }
        }
        throw new IllegalStateException("operation " + name + " with " + arguments.length + " arguments is missing in "
                + operations.getName());
    }

    public FixedScenarioBuilder initially(Actor... actors) {
        initial.addAll(List.of(actors));
        return this;
    }

    public FixedScenarioBuilder thread(Actor... actors) {
        threads.add(List.of(actors));
        return this;
    }

    public FixedScenarioBuilder afterwards(Actor... actors) {
        post.addAll(List.of(actors));
        return this;
    }

    public ExecutionScenario build() {
        return new ExecutionScenario(initial, threads, post, null);
    }
}
