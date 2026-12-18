import org.jspecify.annotations.NullMarked;

/**
 * A Jackson 2 module that writes and reads the concurrent primitive maps and sets of this library as JSON objects
 * and arrays, without boxing the keys, the elements or the primitive values.
 *
 * <p>One package is API, {@code org.j4work.collections.jackson2}, with one type,
 * {@code J4workCollectionsModule}. It is registered with a mapper explicitly, or found by {@code findAndAddModules()}
 * through the service declaration of this descriptor (the class path uses the file in {@code META-INF/services}).
 */
@NullMarked
module org.j4work.collections.jackson2 {
    requires static transitive org.jspecify;
    // J4workCollectionsModule extends com.fasterxml.jackson.databind.Module, so the databind types are in the API
    requires transitive com.fasterxml.jackson.databind;
    // the interfaces of the maps and sets that are written and read
    requires org.j4work.collections.api;
    // the classes that are constructed when a map or a set is read
    requires org.j4work.collections;

    exports org.j4work.collections.jackson2;

    provides com.fasterxml.jackson.databind.Module with org.j4work.collections.jackson2.J4workCollectionsModule;
}
