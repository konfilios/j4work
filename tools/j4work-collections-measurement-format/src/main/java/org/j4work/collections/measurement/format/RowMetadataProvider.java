package org.j4work.collections.measurement.format;

import java.util.List;
import java.util.Optional;

/**
 * Row facts contributed by another module on the class path, found with {@link java.util.ServiceLoader}; the factories
 * of the same rows come from the {@code RowFactoryProvider} of the measuring side, linked by the row key. Every method
 * has an empty default, so a provider overrides only what it contributes. Each item is placed right after a named
 * item of the built-in list ({@link Placed}), so that the order of a list, and with it of every generated page, does
 * not depend on the order in which providers are found; providers are consulted in the order of their class names.
 */
public interface RowMetadataProvider {

    /**
     * Rows added to the catalogue ({@link RowMetadataCatalog}).
     */
    default List<Placed<RowMetadata>> rows() {
        return List.of();
    }

    /**
     * Row keys added to the map rows of the time row set.
     */
    default List<Placed<String>> timeRowSetMaps() {
        return List.of();
    }

    /**
     * Row keys added to the set rows of the time row set.
     */
    default List<Placed<String>> timeRowSetSets() {
        return List.of();
    }

    /**
     * Row keys added to radar row sets.
     */
    default List<RadarPlacement> radarRows() {
        return List.of();
    }

    /**
     * The iteration fact of a row of this provider, or empty when the row is not its own.
     */
    default Optional<IterationFact> iterationFact(RowMetadata row) {
        return Optional.empty();
    }
}
