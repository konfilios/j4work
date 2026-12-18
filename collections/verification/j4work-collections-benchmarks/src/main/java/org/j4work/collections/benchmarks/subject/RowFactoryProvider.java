package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.measurement.format.Placed;
import java.util.List;

/**
 * The measuring half of the rows contributed by another module on the class path, found with
 * {@link java.util.ServiceLoader}: what builds the containers. The facts of those rows come
 * from the {@code RowMetadataProvider} of the same module and are linked to the factories by the row key. Every
 * method has an empty default, so a provider overrides only what it contributes. Each item is placed right after a
 * named item of the built-in list ({@link Placed}), so that the order of a list does not depend on the order in
 * which providers are found; providers are consulted in the order of their class names.
 */
public interface RowFactoryProvider {

    /**
     * Rows added to the catalogue ({@link RowCatalog}).
     */
    default List<Placed<Row>> rows() {
        return List.of();
    }
}
