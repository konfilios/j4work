import org.jspecify.annotations.NullMarked;

/**
 * The binding of the concurrent hash maps and sets onto the interfaces of Eclipse Collections: the int-to-int map of
 * this library as a {@code MutableIntIntMap}, its object-to-object map as a {@code MutableMap}, its object set as a
 * {@code MutableSet}, and its int and long sets as a {@code MutableIntSet} and a {@code MutableLongSet}. The module is
 * compiled against the Eclipse Collections API and implementation: the wrappers, lazy adapters and tuples of the
 * implementation are used inside the module, and no type of the implementation appears in a public or protected
 * signature, which is why the requirement is not transitive.
 */
@NullMarked
module org.j4work.collections.eclipse {
    requires static transitive org.jspecify;
    requires transitive org.j4work.collections;
    requires transitive org.eclipse.collections.api;
    requires org.eclipse.collections.impl;

    exports org.j4work.collections.chm.eclipse.generic.map;
    exports org.j4work.collections.chm.eclipse.generic.set;
    exports org.j4work.collections.chm.eclipse.primitive.map;
    exports org.j4work.collections.chm.eclipse.primitive.set;
}
