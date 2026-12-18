package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;

/**
 * The {@link RowMetadataProvider}s on the class path, in the order of their class names.
 */
public final class RowMetadataProviders {

    private static final List<RowMetadataProvider> ALL = load();

    private RowMetadataProviders() {
    }

    /**
     * The providers; empty when no module contributes rows.
     */
    public static List<RowMetadataProvider> all() {
        return ALL;
    }

    private static List<RowMetadataProvider> load() {
        final List<RowMetadataProvider> found = new ArrayList<>();
        ServiceLoader.load(RowMetadataProvider.class).forEach(found::add);
        found.sort(Comparator.comparing(provider -> provider.getClass().getName()));
        return List.copyOf(found);
    }
}
