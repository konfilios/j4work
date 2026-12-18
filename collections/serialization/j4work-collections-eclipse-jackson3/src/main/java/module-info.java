import org.jspecify.annotations.NullMarked;

/**
 * A Jackson 3 module that writes and reads the ten concurrent hash maps and sets of the Eclipse Collections adapters
 * that have an {@code int} or {@code long} key (the maps with the values int, long, double and object, and the sets),
 * as JSON objects and arrays, without boxing the keys, the elements or the primitive values.
 *
 * <p>One package is API, {@code org.j4work.collections.eclipse.jackson3}, with one type,
 * {@code J4workCollectionsEclipseModule}. It is registered with a mapper explicitly, or found by
 * {@code findAndAddModules()} through the service declaration of this descriptor (the class path uses the file in
 * {@code META-INF/services}).
 */
@NullMarked
module org.j4work.collections.eclipse.jackson3 {
    requires static transitive org.jspecify;
    // J4workCollectionsEclipseModule extends tools.jackson.databind.JacksonModule, so the databind types are in the API
    requires transitive tools.jackson.databind;
    // the adapter classes that are written and read
    requires transitive org.j4work.collections.eclipse;

    exports org.j4work.collections.eclipse.jackson3;

    provides tools.jackson.databind.JacksonModule
            with org.j4work.collections.eclipse.jackson3.J4workCollectionsEclipseModule;
}
