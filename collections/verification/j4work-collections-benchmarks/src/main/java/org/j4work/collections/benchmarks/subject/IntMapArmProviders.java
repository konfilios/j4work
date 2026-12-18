package org.j4work.collections.benchmarks.subject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.function.IntFunction;

/**
 * The {@link IntMapArmProvider}s on the class path, in the order of their class names, and the lookup of one arm by
 * name. The providers are loaded once. A provider that supplies a name that {@link IntMapArm} builds itself, or a name
 * that another provider also supplies, makes the lookup fail with an {@link IllegalStateException} that names the arm
 * and both suppliers.
 */
public class IntMapArmProviders {

    private static final String BUILT_IN = "IntMapArm";
    private static final List<IntMapArmProvider> ALL = load();

    private IntMapArmProviders() {
    }

    /**
     * The factory of the arm with the given name; empty when no provider supplies it.
     *
     * @throws IllegalStateException when the providers on the class path supply the name ambiguously
     */
    public static Optional<IntFunction<IntMapArm>> factory(String name) {
        return Optional.ofNullable(arms(ALL, IntMapArm.BUILT_IN_NAMES).get(name));
    }

    /**
     * The arms of the given providers by name, each name checked against the built-in names and against the other
     * providers. A provider is named in a message by its class.
     *
     * @throws IllegalStateException when a name is supplied by a provider although it is built in, or by two providers
     */
    public static Map<String, IntFunction<IntMapArm>> arms(
            List<IntMapArmProvider> providers, Set<String> builtInNames) {
        final Map<String, IntFunction<IntMapArm>> factories = new HashMap<>();
        final Map<String, String> suppliers = new HashMap<>();
        for (final IntMapArmProvider provider : providers) {
            final String supplier = provider.getClass().getName();
            for (final Map.Entry<String, IntFunction<IntMapArm>> arm : provider.arms().entrySet()) {
                final String name = arm.getKey();
                if (builtInNames.contains(name)) {
                    throw new IllegalStateException("int map arm " + name + " is supplied by " + supplier
                            + " although it is built in (" + BUILT_IN + ")");
                }
                if (suppliers.containsKey(name)) {
                    throw new IllegalStateException("int map arm " + name + " is supplied by both "
                            + suppliers.get(name) + " and " + supplier);
                }
                suppliers.put(name, supplier);
                factories.put(name, arm.getValue());
            }
        }
        return factories;
    }

    private static List<IntMapArmProvider> load() {
        final List<IntMapArmProvider> found = new ArrayList<>();
        ServiceLoader.load(IntMapArmProvider.class).forEach(found::add);
        found.sort(Comparator.comparing(provider -> provider.getClass().getName()));
        return List.copyOf(found);
    }
}
