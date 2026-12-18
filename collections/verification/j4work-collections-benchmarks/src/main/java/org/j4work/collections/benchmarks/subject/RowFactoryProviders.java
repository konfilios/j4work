package org.j4work.collections.benchmarks.subject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;

/**
 * The {@link RowFactoryProvider}s on the class path, in the order of their class names.
 */
public final class RowFactoryProviders {

    private static final List<RowFactoryProvider> ALL = load();

    private RowFactoryProviders() {
    }

    /**
     * The providers; empty when no module contributes rows.
     */
    public static List<RowFactoryProvider> all() {
        return ALL;
    }

    private static List<RowFactoryProvider> load() {
        final List<RowFactoryProvider> found = new ArrayList<>();
        ServiceLoader.load(RowFactoryProvider.class).forEach(found::add);
        found.sort(Comparator.comparing(provider -> provider.getClass().getName()));
        return List.copyOf(found);
    }
}
